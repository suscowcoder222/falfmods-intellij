package falfun.me.client.notes;

import falfun.me.client.FalfunsEssentialsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Full-featured notes editor inspired by Google Docs.
 * Sidebar (left), toolbar (top), editor (center).
 */
public class FalfunDocsScreen extends Screen {

    // Layout constants
    private static final int SIDEBAR_W = 180;
    private static final int TOOLBAR_H = 44;
    private static final int SEARCH_H = 20;
    private static final int MARGIN = 2;

    // Theme colors
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_LIGHT_BG = 0xFFF5F5F5;
    private static final int COLOR_DARK_BG = 0xFF1E1E1E;
    private static final int COLOR_SIDEBAR_LIGHT = 0xFFE8E8E8;
    private static final int COLOR_SIDEBAR_DARK = 0xFF252526;
    private static final int COLOR_TOOLBAR_LIGHT = 0xFFF0F0F0;
    private static final int COLOR_TOOLBAR_DARK = 0xFF2D2D2D;
    private static final int COLOR_PAPER_LIGHT = 0xFFFFFFFF;
    private static final int COLOR_PAPER_DARK = 0xFF1A1A2E;
    private static final int COLOR_ACCENT = 0xFF4A90D9;
    private static final int COLOR_TEXT_LIGHT = 0xFF222222;
    private static final int COLOR_TEXT_DARK = 0xFFE0E0E0;
    private static final int COLOR_MUTED_LIGHT = 0xFF888888;
    private static final int COLOR_MUTED_DARK = 0xFF888888;
    private static final int COLOR_SHADOW = 0x20000000;
    private static final int COLOR_SELECTED = 0xFF4A90D9;
    private static final int COLOR_BUTTON_HOVER = 0x20FFFFFF;
    private static final int COLOR_BUTTON_PRESS = 0x40FFFFFF;
    private static final int COLOR_GREEN = 0xFF4CAF50;
    private static final int COLOR_ORANGE = 0xFFFF9800;

    // State
    private boolean darkMode = false;
    private int selectedNoteIndex = 0;
    private String searchQuery = "";
    private long lastEditTime = 0;
    private boolean hasUnsavedChanges = false;
    private int scrollOffset = 0;

    // Widgets
    private EditBox titleField;
    private MultiLineEditBox editorBox;
    private EditBox searchField;
    private StringWidget saveStatusWidget;
    private StringWidget wordCountWidget;
    private List<Button> sidebarNoteButtons = new ArrayList<>();
    private List<Button> toolbarButtons = new ArrayList<>();

    public FalfunDocsScreen() {
        super(Component.literal("Falfun Docs"));
        NoteManager.getInstance().load();
    }

    @Override
    protected void init() {
        super.init();
        int w = width;
        int h = height;
        Font font = getFont();

        int editorX = SIDEBAR_W + MARGIN * 3;
        int editorW = w - editorX - MARGIN * 3;
        int editorY = TOOLBAR_H + MARGIN * 2;
        int editorH = h - editorY - MARGIN;

        // --- Sidebar ---
        // Search field
        searchField = new EditBox(font, MARGIN, MARGIN, SIDEBAR_W - MARGIN * 2, SEARCH_H,
            Component.literal("Search notes..."));
        searchField.setResponder(q -> { searchQuery = q.toLowerCase(); refreshSidebar(); });
        addWidget(searchField);

        // Note list buttons are rebuilt in refreshSidebar()
        refreshSidebar();

        // New note button
        Button newBtn = Button.builder(Component.literal("+ New"), btn -> {
            NoteManager.getInstance().createNote();
            selectedNoteIndex = NoteManager.getInstance().getNoteCount() - 1;
            refreshSidebar();
            loadNote(selectedNoteIndex);
        }).build();
        newBtn.setX(MARGIN);
        newBtn.setY(h - MARGIN - 20);
        newBtn.setWidth(SIDEBAR_W / 2 - MARGIN);
        newBtn.setHeight(20);
        addRenderableOnly(newBtn);

        // Delete button
        Button delBtn = Button.builder(Component.literal("Delete"), btn -> {
            if (NoteManager.getInstance().getNoteCount() > 1) {
                NoteManager.getInstance().deleteNote(selectedNoteIndex);
                if (selectedNoteIndex >= NoteManager.getInstance().getNoteCount()) {
                    selectedNoteIndex = NoteManager.getInstance().getNoteCount() - 1;
                }
                refreshSidebar();
                loadNote(selectedNoteIndex);
            }
        }).build();
        delBtn.setX(SIDEBAR_W / 2 + MARGIN);
        delBtn.setY(h - MARGIN - 20);
        delBtn.setWidth(SIDEBAR_W / 2 - MARGIN * 2);
        delBtn.setHeight(20);
        addRenderableOnly(delBtn);

        // --- Toolbar ---
        // Title field
        titleField = new EditBox(font, editorX + 4, MARGIN + 2, editorW - 8, 16,
            Component.literal("Note title"));
        titleField.setResponder(t -> {
            NoteData note = getCurrentNote();
            if (note != null) {
                NoteManager.getInstance().renameNote(selectedNoteIndex, t);
                hasUnsavedChanges = true;
            }
        });
        addWidget(titleField);

        // Theme toggle
        Button themeBtn = Button.builder(
            Component.literal(darkMode ? "☀" : "☾"),
            btn -> { darkMode = !darkMode; }
        ).build();
        themeBtn.setX(w - 22);
        themeBtn.setY(MARGIN + 20);
        themeBtn.setWidth(20);
        themeBtn.setHeight(20);
        addRenderableOnly(themeBtn);

        // Copy button
        Button copyBtn = Button.builder(Component.literal("Copy"), btn -> {
            NoteData note = getCurrentNote();
            if (note != null) {
                Minecraft.getInstance().keyboardHandler.setClipboard(note.content);
            }
        }).build();
        copyBtn.setX(editorX + 4);
        copyBtn.setY(MARGIN + 20);
        copyBtn.setWidth(40);
        copyBtn.setHeight(20);
        addRenderableOnly(copyBtn);

        // Paste button
        Button pasteBtn = Button.builder(Component.literal("Paste"), btn -> {
            String clip = Minecraft.getInstance().keyboardHandler.getClipboard();
            if (clip != null && !clip.isEmpty()) {
                NoteData note = getCurrentNote();
                if (note != null) {
                    note.content += clip;
                    editorBox.setValue(note.content);
                    NoteManager.getInstance().markDirty(note);
                }
            }
        }).build();
        pasteBtn.setX(editorX + 46);
        pasteBtn.setY(MARGIN + 20);
        pasteBtn.setWidth(40);
        pasteBtn.setHeight(20);
        addRenderableOnly(pasteBtn);

        // Save status text
        saveStatusWidget = new StringWidget(0, 0, 120, 10, Component.literal(""), font);
        addRenderableOnly(saveStatusWidget);

        // Word count text
        wordCountWidget = new StringWidget(0, 0, 160, 10, Component.literal(""), font);
        wordCountWidget.setMaxWidth(160);
        addRenderableOnly(wordCountWidget);

        // --- Editor ---
        rebuildEditor(editorX, editorY, editorW, editorH);

        // Load current note
        loadNote(selectedNoteIndex);
    }

    private void rebuildEditor(int x, int y, int w, int h) {
        NoteData note = getCurrentNote();
        String currentContent = note != null ? note.content : "";

        editorBox = MultiLineEditBox.builder()
            .setX(x + 12)
            .setY(y + 12)
            .setPlaceholder(Component.literal("Start typing..."))
            .setTextColor(darkMode ? COLOR_TEXT_DARK : COLOR_TEXT_LIGHT)
            .setCursorColor(COLOR_ACCENT)
            .setShowBackground(false)
            .setShowDecorations(true)
            .build(getFont(), w - 24, h - 24, Component.literal("Editor"));
        editorBox.setValue(currentContent);
        editorBox.setValueListener(content -> {
            NoteData n = getCurrentNote();
            if (n != null) {
                n.content = content;
                NoteManager.getInstance().markDirty(n);
                hasUnsavedChanges = true;
                lastEditTime = System.currentTimeMillis();
            }
        });
        addWidget(editorBox);
    }

    @Override
    public void tick() {
        super.tick();
        // Update save status and word count
        NoteData note = getCurrentNote();
        if (note != null) {
            String status;
            if (hasUnsavedChanges) {
                long elapsed = System.currentTimeMillis() - lastEditTime;
                if (elapsed > 1500) {
                    status = "Saving...";
                } else {
                    status = "Unsaved...";
                }
            } else {
                status = "Saved";
            }
            saveStatusWidget.setMessage(Component.literal(status));

            String text = note.content != null ? note.content : "";
            int words = text.isEmpty() ? 0 : text.split("\\s+").length;
            int chars = text.length();
            wordCountWidget.setMessage(Component.literal(words + " words  " + chars + " chars"));
        }

        // Position save status and word count
        int editorX = SIDEBAR_W + MARGIN * 3;
        int editorW = width - editorX - MARGIN * 3;
        saveStatusWidget.setX(editorX + editorW - 140);
        saveStatusWidget.setY(MARGIN + 22);
        wordCountWidget.setX(editorX + 100);
        wordCountWidget.setY(MARGIN + 22);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        int w = width;
        int h = height;

        boolean dark = darkMode;

        // --- Background ---
        int bgColor = dark ? COLOR_DARK_BG : COLOR_LIGHT_BG;
        extractor.fill(0, 0, w, h, bgColor);

        // --- Sidebar background ---
        int sidebarColor = dark ? COLOR_SIDEBAR_DARK : COLOR_SIDEBAR_LIGHT;
        extractor.fill(0, SEARCH_H + MARGIN * 2, SIDEBAR_W, h - 26, sidebarColor);

        // --- Toolbar background ---
        int toolbarColor = dark ? COLOR_TOOLBAR_DARK : COLOR_TOOLBAR_LIGHT;
        extractor.fill(SIDEBAR_W, 0, w, TOOLBAR_H, toolbarColor);
        // Toolbar bottom border
        int borderColor = dark ? 0xFF3E3E3E : 0xFFD0D0D0;
        extractor.horizontalLine(SIDEBAR_W, w, TOOLBAR_H, borderColor);

        // --- Paper area background ---
        int paperX = SIDEBAR_W + MARGIN * 3 + 4;
        int paperY = TOOLBAR_H + MARGIN * 2 + 4;
        int paperW = w - paperX - MARGIN * 3 - 4;
        int paperH = h - paperY - MARGIN - 4;

        int paperColor = dark ? COLOR_PAPER_DARK : COLOR_PAPER_DARK; // always dark paper for contrast
        // Shadow
        extractor.fill(paperX + 2, paperY + 2, paperX + paperW + 2, paperY + paperH + 2, COLOR_SHADOW);
        // Paper
        int paperBg = dark ? 0xFF1E1E2E : COLOR_WHITE;
        extractor.fill(paperX, paperY, paperX + paperW, paperY + paperH, paperBg);
        // Paper border
        int paperBorder = dark ? 0xFF3A3A4E : 0xFFD0D0D0;
        extractor.outline(paperX, paperY, paperX + paperW, paperY + paperH, paperBorder);

        // --- Sidebar note list (rendered manually for scroll support) ---
        Font font = getFont();
        int textColor = dark ? COLOR_TEXT_DARK : COLOR_TEXT_LIGHT;
        int mutedColor = dark ? COLOR_MUTED_DARK : COLOR_MUTED_LIGHT;

        List<NoteData> notes = NoteManager.getInstance().getNotes();
        int yPos = SEARCH_H + MARGIN * 3 - scrollOffset;
        int noteH = 22;
        for (int i = 0; i < notes.size(); i++) {
            NoteData n = notes.get(i);
            if (searchQuery != null && !searchQuery.isEmpty()
                && !n.title.toLowerCase().contains(searchQuery)
                && !n.content.toLowerCase().contains(searchQuery)) {
                continue;
            }
            if (yPos + noteH > SEARCH_H + MARGIN * 2 && yPos < h - 26) {
                if (i == selectedNoteIndex) {
                    extractor.fill(MARGIN, yPos, SIDEBAR_W - MARGIN, yPos + noteH, COLOR_SELECTED);
                    extractor.text(font, n.title, MARGIN + 4, yPos + 3, COLOR_WHITE);
                } else {
                    extractor.fill(MARGIN, yPos, SIDEBAR_W - MARGIN, yPos + noteH, sidebarColor);
                    extractor.text(font, n.title, MARGIN + 4, yPos + 3, textColor);
                }
            }
            yPos += noteH;
        }

        // --- Sidebar separator ---
        extractor.horizontalLine(0, SIDEBAR_W, SEARCH_H + MARGIN, borderColor);

        // --- Toolbar label ---
        String title = getCurrentNote() != null ? getCurrentNote().title : "";
        if (titleField != null) {
            titleField.setMessage(Component.literal(title));
        }

        // Render super (widgets)
        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        int key = keyEvent.key();
        int mods = keyEvent.modifiers();
        boolean ctrl = (mods & 2) != 0 || (mods & 3) == 3; // GLFW_MOD_CONTROL = 2

        if (key == 256) { // ESC
            onClose();
            return true;
        }

        // Ctrl+S = save
        if (ctrl && key == 83) { // S
            NoteManager.getInstance().saveAll();
            hasUnsavedChanges = false;
            return true;
        }

        // Ctrl+N = new note
        if (ctrl && !hasShiftDown(mods) && key == 78) { // N
            NoteManager.getInstance().createNote();
            selectedNoteIndex = NoteManager.getInstance().getNoteCount() - 1;
            refreshSidebar();
            loadNote(selectedNoteIndex);
            return true;
        }

        // Ctrl+Shift+N = delete note
        if (ctrl && hasShiftDown(mods) && key == 78) { // N
            if (NoteManager.getInstance().getNoteCount() > 1) {
                NoteManager.getInstance().deleteNote(selectedNoteIndex);
                if (selectedNoteIndex >= NoteManager.getInstance().getNoteCount()) {
                    selectedNoteIndex = NoteManager.getInstance().getNoteCount() - 1;
                }
                refreshSidebar();
                loadNote(selectedNoteIndex);
            }
            return true;
        }

        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseEvent, boolean something) {
        double mx = mouseEvent.x();
        double my = mouseEvent.y();

        // Check sidebar note clicks
        if (mx < SIDEBAR_W) {
            int relY = (int) (my - (SEARCH_H + MARGIN * 3) + scrollOffset);
            int noteH = 22;
            int idx = relY / noteH;
            List<NoteData> notes = NoteManager.getInstance().getNotes();
            if (idx >= 0 && idx < notes.size()) {
                // Filter by search
                int filteredIdx = 0;
                for (int i = 0; i < notes.size(); i++) {
                    NoteData n = notes.get(i);
                    if (searchQuery != null && !searchQuery.isEmpty()
                        && !n.title.toLowerCase().contains(searchQuery)
                        && !n.content.toLowerCase().contains(searchQuery)) {
                        continue;
                    }
                    if (filteredIdx == idx) {
                        selectedNoteIndex = i;
                        refreshSidebar();
                        loadNote(i);
                        break;
                    }
                    filteredIdx++;
                }
                return true;
            }
        }

        return super.mouseClicked(mouseEvent, something);
    }

    @Override
    public boolean mouseScrolled(double d1, double d2, double amount, double d4) {
        scrollOffset = Math.max(0, scrollOffset - (int) (amount * 22));
        return true;
    }

    @Override
    public void onClose() {
        NoteManager.getInstance().saveAll();
        super.onClose();
    }

    // --- Helpers ---

    private NoteData getCurrentNote() {
        return NoteManager.getInstance().getNote(selectedNoteIndex);
    }

    private void loadNote(int index) {
        NoteData note = NoteManager.getInstance().getNote(index);
        if (note == null) return;
        if (titleField != null) {
            titleField.setValue(note.title);
        }
        if (editorBox != null) {
            editorBox.setValue(note.content);
        }
        hasUnsavedChanges = false;
    }

    private void refreshSidebar() {
        // Rebuild sidebar buttons (handled in extractRenderState now)
        // No-op since we render the sidebar manually
    }

    private boolean hasShiftDown(int mods) {
        return (mods & 1) != 0;
    }

    public static void open() {
        Minecraft.getInstance().setScreenAndShow(new FalfunDocsScreen());
    }
}