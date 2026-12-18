package falfun.me.client;

/**
 * Shared position state for a HUD element controlled by OneConfig's HUD editor.
 * The OneConfigHudWrapper reads/writes these values; the HudElement reads them for rendering.
 */
public class HudPosition {
    private float x;
    private float y;
    private float scale = 1.0f;
    private boolean hidden = false;
    private float width = 0f;
    private float height = 0f;

    public HudPosition(float defaultX, float defaultY) {
        this.x = defaultX;
        this.y = defaultY;
    }

    public synchronized float getX() { return x; }
    public synchronized void setX(float x) { this.x = x; }

    public synchronized float getY() { return y; }
    public synchronized void setY(float y) { this.y = y; }

    public synchronized float getScale() { return scale; }
    public synchronized void setScale(float scale) { this.scale = scale; }

    public synchronized boolean isHidden() { return hidden; }
    public synchronized void setHidden(boolean hidden) { this.hidden = hidden; }

    public synchronized float getWidth() { return width; }
    public synchronized void setWidth(float width) { this.width = width; }

    public synchronized float getHeight() { return height; }
    public synchronized void setHeight(float height) { this.height = height; }
}
