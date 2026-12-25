package falfun.me.client.notes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Manages persistent note storage in .minecraft/config/falfuns-essentials/notes/
 * Auto-saves with debouncing.
 */
public class NoteManager {
    private static final NoteManager INSTANCE = new NoteManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path notesDir;
    private final List<NoteData> notes = new ArrayList<>();
    private final Map<String, ScheduledFuture<?>> pendingSaves = new HashMap<>();
    private final ScheduledExecutorService saveExecutor = Executors.newSingleThreadScheduledExecutor();
    private int nextId = 1;
    private boolean loaded = false;

    private NoteManager() {
        Minecraft mc = Minecraft.getInstance();
        // Use gameDir if available, otherwise default to config
        File gameDir = mc.gameDirectory;
        if (gameDir != null) {
            notesDir = gameDir.toPath().resolve("config/falfuns-essentials/notes");
        } else {
            notesDir = Paths.get("config/falfuns-essentials/notes");
        }
    }

    public static NoteManager getInstance() {
        return INSTANCE;
    }

    /** Load all notes from disk. */
    public void load() {
        if (loaded) return;
        loaded = true;
        notes.clear();
        nextId = 1;
        try {
            Files.createDirectories(notesDir);
            // Read the index file
            Path indexFile = notesDir.resolve("index.json");
            if (Files.exists(indexFile)) {
                String json = Files.readString(indexFile, StandardCharsets.UTF_8);
                List<NoteData> loaded = GSON.fromJson(json, new TypeToken<List<NoteData>>(){}.getType());
                if (loaded != null) {
                    for (NoteData n : loaded) {
                        // Load full content from separate file
                        Path contentFile = notesDir.resolve(sanitizeFilename(n.title) + ".txt");
                        if (Files.exists(contentFile)) {
                            n.content = Files.readString(contentFile, StandardCharsets.UTF_8);
                        }
                        n.isNew = false;
                        notes.add(n);
                    }
                    nextId = notes.size() + 1;
                }
            }
        } catch (Exception e) {
            // If loading fails, start fresh
            notes.clear();
        }
        if (notes.isEmpty()) {
            createDefaultNote();
        }
    }

    private void createDefaultNote() {
        NoteData defaultNote = new NoteData("Welcome!", 
            "Welcome to Falfun Docs!\n\n" +
            "• Use the toolbar above to format text\n" +
            "• Press Ctrl+S to save\n" +
            "• Press Ctrl+N for a new note\n" +
            "• Press Ctrl+Shift+N to delete the current note\n\n" +
            "Notes are saved automatically to:\n" +
            ".minecraft/config/falfuns-essentials/notes/\n\n" +
            "They persist across servers and worlds.",
            System.currentTimeMillis(), false);
        notes.add(defaultNote);
        scheduleSave(defaultNote);
    }

    public List<NoteData> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public NoteData getNote(int index) {
        if (index < 0 || index >= notes.size()) return null;
        return notes.get(index);
    }

    public int getNoteCount() {
        return notes.size();
    }

    /** Create a new empty note. */
    public NoteData createNote() {
        NoteData note = new NoteData("Untitled " + nextId, "", System.currentTimeMillis(), false);
        nextId++;
        notes.add(note);
        scheduleSave(note);
        return note;
    }

    /** Delete a note by index. */
    public void deleteNote(int index) {
        if (index < 0 || index >= notes.size()) return;
        NoteData removed = notes.remove(index);
        // Remove content file
        try {
            Path contentFile = notesDir.resolve(sanitizeFilename(removed.title) + ".txt");
            Files.deleteIfExists(contentFile);
        } catch (Exception ignored) {}
        // Save index without this note
        saveIndex();
    }

    /** Rename a note. */
    public void renameNote(int index, String newTitle) {
        if (index < 0 || index >= notes.size()) return;
        NoteData note = notes.get(index);
        // Delete old content file
        try {
            Path oldFile = notesDir.resolve(sanitizeFilename(note.title) + ".txt");
            Files.deleteIfExists(oldFile);
        } catch (Exception ignored) {}
        note.title = newTitle;
        note.lastModified = System.currentTimeMillis();
        scheduleSave(note);
    }

    /** Mark a note as needing save (debounced). */
    public void markDirty(NoteData note) {
        note.lastModified = System.currentTimeMillis();
        scheduleSave(note);
    }

    private void scheduleSave(NoteData note) {
        String key = sanitizeFilename(note.title);
        // Cancel pending save for this note
        ScheduledFuture<?> existing = pendingSaves.remove(key);
        if (existing != null) {
            existing.cancel(false);
        }
        // Schedule save after 1 second debounce
        pendingSaves.put(key, saveExecutor.schedule(() -> doSave(note), 1, TimeUnit.SECONDS));
    }

    private void doSave(NoteData note) {
        try {
            Files.createDirectories(notesDir);
            // Save content to separate file
            Path contentFile = notesDir.resolve(sanitizeFilename(note.title) + ".txt");
            Files.writeString(contentFile, note.content != null ? note.content : "", StandardCharsets.UTF_8);
            // Update index
            saveIndex();
            // Remove from pending
            pendingSaves.remove(sanitizeFilename(note.title));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Force-save everything immediately. */
    public void saveAll() {
        for (NoteData note : notes) {
            doSave(note);
        }
    }

    private void saveIndex() {
        try {
            // Create a serializable copy without full content for the index
            List<NoteData> indexList = notes.stream()
                .map(n -> new NoteData(n.title, "", n.lastModified, false))
                .collect(Collectors.toList());
            Path indexFile = notesDir.resolve("index.json");
            Files.writeString(indexFile, GSON.toJson(indexList), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String sanitizeFilename(String name) {
        if (name == null || name.isEmpty()) return "untitled";
        return name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }
}