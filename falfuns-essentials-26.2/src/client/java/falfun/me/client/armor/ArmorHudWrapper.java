package falfun.me.client.armor;

import falfun.me.client.HudConfig;
import org.polyfrost.oneconfig.api.hud.v1.HudResize;
import org.polyfrost.oneconfig.api.hud.v1.OneConfigHudWrapper;

/**
 * OneConfig HUD wrapper for the Armor HUD overlay.
 * Bridges OneConfig's HUD editor to the existing Fabric HudElement.
 */
public class ArmorHudWrapper implements OneConfigHudWrapper {
    private String id = "falfuns-essentials-armor";
    private String name = "Armor HUD";
    private float x = 10f;
    private float y = 10f;
    private float scale = 1.0f;
    private float scaledWidth = 152f;
    private float scaledHeight = 36f;
    private boolean hidden = false;

    @Override
    public String getId() { return id; }
    @Override
    public void setId(String id) { this.id = id; }

    @Override
    public String getName() { return name; }
    @Override
    public void setName(String name) { this.name = name; }

    @Override
    public String getModId() { return "falfuns-essentials"; }

    @Override
    public float getX() { return x; }
    @Override
    public void setX(float x) {
        this.x = x;
        ArmorHudOverlay.POSITION.setX(x);
    }

    @Override
    public float getY() { return y; }
    @Override
    public void setY(float y) {
        this.y = y;
        ArmorHudOverlay.POSITION.setY(y);
    }

    @Override
    public float getScale() { return scale; }
    @Override
    public void setScale(float scale) {
        this.scale = scale;
        if (HudConfig.INSTANCE != null) {
            HudConfig.INSTANCE.hudScale = scale;
        }
    }

    @Override
    public float getScaledWidth() { return scaledWidth; }
    @Override
    public void setScaledWidth(float w) { this.scaledWidth = w; }

    @Override
    public float getScaledHeight() { return scaledHeight; }
    @Override
    public void setScaledHeight(float h) { this.scaledHeight = h; }

    @Override
    public boolean getHidden() { return hidden; }
    @Override
    public void setHidden(boolean hidden) {
        this.hidden = hidden;
        ArmorHudOverlay.POSITION.setHidden(hidden);
    }

    @Override
    public HudResize getResizeAxes() { return HudResize.Both; }
}