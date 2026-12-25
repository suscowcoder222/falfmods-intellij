package falfun.me.client.notes;

/**
 * A single note with title, content, and metadata.
 */
public class NoteData {
    public String title;
    public String content;
    public long lastModified;
    public boolean isNew;

    public NoteData() {
        this("", "", System.currentTimeMillis(), true);
    }

    public NoteData(String title, String content, long lastModified, boolean isNew) {
        this.title = title;
        this.content = content;
        this.lastModified = lastModified;
        this.isNew = isNew;
    }

    public NoteData copy() {
        return new NoteData(title, content, lastModified, isNew);
    }
}