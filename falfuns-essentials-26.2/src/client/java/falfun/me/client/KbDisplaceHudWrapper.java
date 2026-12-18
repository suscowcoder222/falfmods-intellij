package falfun.me.client;

import falfun.me.FalfunsEssentials;
import org.polyfrost.oneconfig.api.hud.v1.OneConfigHudWrapper;

public class KbDisplaceHudWrapper implements OneConfigHudWrapper {
    public static final HudPosition POSITION = new HudPosition(10, 10);

    private String id = "falfuns-essentials/kb-displace";
    private String name = "KB Displace Trainer";
    private float x = 10;
    private float y = 10;
    private float scale = 1.0f;
    private boolean hidden = false;
    private float scaledWidth = 200;
    private float scaledHeight = 80;

    @Override public String getId() { return id; }
    @Override public void setId(String id) { this.id = id; }
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = name; }
    @Override public String getModId() { return FalfunsEssentials.MOD_ID; }
    @Override public float getX() { return x; }
    @Override public void setX(float x) { this.x = x; POSITION.setX(x); }
    @Override public float getY() { return y; }
    @Override public void setY(float y) { this.y = y; POSITION.setY(y); }
    @Override public float getScale() { return scale; }
    @Override public void setScale(float scale) { this.scale = scale; POSITION.setScale(scale); }
    @Override public float getScaledWidth() { return scaledWidth; }
    @Override public void setScaledWidth(float w) { this.scaledWidth = w; }
    @Override public float getScaledHeight() { return scaledHeight; }
    @Override public void setScaledHeight(float h) { this.scaledHeight = h; }
    @Override public boolean getHidden() { return hidden; }
    @Override public void setHidden(boolean hidden) { this.hidden = hidden; POSITION.setHidden(hidden); }
}