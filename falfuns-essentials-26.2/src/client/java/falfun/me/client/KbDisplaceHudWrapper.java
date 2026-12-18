package falfun.me.client;

import falfun.me.FalfunsEssentials;
import org.polyfrost.oneconfig.api.hud.v1.OneConfigHudWrapper;

/**
 * OneConfigHudWrapper for the KB Displacement Training HUD.
 * Bridges the Fabric HudElement into OneConfig's HUD editor so it appears
 * in OneClient's HUD editor as a movable, scalable element.
 */
public class KbDisplaceHudWrapper implements OneConfigHudWrapper {
    public static final HudPosition POSITION = new HudPosition(10, 10);

    private float x = 10;
    private float y = 10;
    private float scale = 1.0f;
    private boolean hidden = false;
    private float scaledWidth = 200;
    private float scaledHeight = 80;

    @Override
    public String getId() {
        return "falfuns-essentials/kb-displace";
    }

    @Override
    public String getName() {
        return "KB Displace Trainer";
    }

    @Override
    public String getModId() {
        return FalfunsEssentials.MOD_ID;
    }

    @Override
    public float getX() { return x; }

    @Override
    public void setX(float x) {
        this.x = x;
        POSITION.setX(x);
    }

    @Override
    public float getY() { return y; }

    @Override
    public void setY(float y) {
        this.y = y;
        POSITION.setY(y);
    }

    @Override
    public float getScale() { return scale; }

    @Override
    public void setScale(float scale) {
        this.scale = scale;
        POSITION.setScale(scale);
    }

    @Override
    public float getScaledWidth() { return scaledWidth; }

    @Override
    public void setScaledWidth(float scaledWidth) { this.scaledWidth = scaledWidth; }

    @Override
    public float getScaledHeight() { return scaledHeight; }

    @Override
    public void setScaledHeight(float scaledHeight) { this.scaledHeight = scaledHeight; }

    @Override
    public boolean isHidden() { return hidden; }

    @Override
    public void setHidden(boolean hidden) {
        this.hidden = hidden;
        POSITION.setHidden(hidden);
    }
}
