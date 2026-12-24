package falfun.me.client;

/**
 * Position state for a HUD element.
 * Stores x, y and visibility; read by the overlay during rendering.
 */
public class HudPosition {
    private float x;
    private float y;
    private boolean hidden = false;

    public HudPosition(float defaultX, float defaultY) {
        this.x = defaultX;
        this.y = defaultY;
    }

    public synchronized float getX() { return x; }
    public synchronized void setX(float x) { this.x = x; }
    public synchronized float getY() { return y; }
    public synchronized void setY(float y) { this.y = y; }
    public synchronized boolean isHidden() { return hidden; }
    public synchronized void setHidden(boolean hidden) { this.hidden = hidden; }
}