package falfun.me.client;

/**
 * Configuration for Falfun's Essentials HUDs and features.
 * All fields are public instance fields read by the HUD overlays via {@link #INSTANCE}.
 * When OneConfig is present at runtime, these are surfaced through its GUI.
 */
public class HudConfig {
    public static HudConfig INSTANCE;

    // ==================== Armor HUD ====================
    public float barWidth = 40f;
    public float barHeight = 5f;
    public float pieceGap = 4f;
    public float hudScale = 1.0f;
    public boolean showLabels = true;
    public boolean showBottleCounts = true;
    public boolean showItemNames = false;
    public boolean showDurabilityBar = true;
    public boolean showDurabilityNumbers = false;
    public boolean showDurabilityPercent = false;
    public boolean showEmptySlots = false;
    public boolean showBarOnlyWhenDamaged = false;
    public boolean armorTextShadow = true;
    public int labelColor = 0xFFFFFFFF;
    public int barBackgroundColor = 0xFF333333;
    public int customBarColor = 0xFF55FF55;
    public float lowDurabilityThreshold = 70f;
    public float mediumDurabilityThreshold = 40f;
    public int armorOrientation = 0; // 0=horizontal, 1=vertical
    public int barColorMode = 0; // 0=gradient, 1=custom

    // ==================== KB Displace ====================
    public float fadeDurationMs = 2000f;
    public boolean showOnGoodHit = true;
    public boolean showOffsetOnBadHit = true;
    public int goodHitColor = 0xFF55FF55;
    public int badHitColor = 0xFFFF5555;
    public float fontScale = 1.0f;
    public boolean kbTextShadow = true;

    // ==================== Auto Clicker ====================
    public boolean autoClickerEnabled = false;
    public float autoClickerInterval = 5f;

    // ==================== Power Mode ====================
    public boolean powerModeEnabled = false;

    // ==================== Block Highlight ====================
    public boolean blockHighlightEnabled = true;
    public int blockHighlightColor = 0xFFFF5555;
    public float blockHighlightWidth = 2f;
    public boolean blockHighlightThroughWalls = false;
    public int blockHighlightMode = 0; // 0=outline, 1=filled, 2=both
    public float blockHighlightOpacity = 100f;

    public HudConfig() {
        INSTANCE = this;
    }
}