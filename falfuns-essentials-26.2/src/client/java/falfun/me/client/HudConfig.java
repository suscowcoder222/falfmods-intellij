package falfun.me.client;

import cc.polyfrost.oneconfig.api.config.v1.Category;
import cc.polyfrost.oneconfig.api.config.v1.Config;
import cc.polyfrost.oneconfig.api.config.v1.annotations.Color;
import cc.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import cc.polyfrost.oneconfig.api.config.v1.annotations.KeyBind;
import cc.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import cc.polyfrost.oneconfig.api.config.v1.annotations.Switch;

/**
 * OneConfig configuration for Falfun's Essentials HUDs.
 * Options are split into "Armor HUD" and "KB Displace" categories.
 * All fields are instance fields read by the HUD overlays via {@link #INSTANCE}.
 */
public class HudConfig extends Config {
    public static HudConfig INSTANCE;

    public enum Orientation {
        HORIZONTAL,
        VERTICAL
    }

    public enum BarColorMode {
        GRADIENT,
        CUSTOM
    }

    // ==================== Armor HUD ====================

    @Dropdown(
            title = "Orientation",
            description = "Horizontal (row) or vertical (column) layout",
            category = "Armor HUD",
            subcategory = "Layout"
    )
    public Orientation orientation = Orientation.HORIZONTAL;

    @Slider(
            title = "Scale",
            description = "Scale multiplier for the entire HUD",
            category = "Armor HUD",
            subcategory = "Layout",
            min = 0.5f, max = 3.0f, step = 0.1f
    )
    public float hudScale = 1.0f;

    @Slider(
            title = "Bar Width",
            description = "Width of each durability bar in pixels",
            category = "Armor HUD",
            subcategory = "Dimensions",
            min = 10f, max = 100f, step = 1f
    )
    public float barWidth = 40f;

    @Slider(
            title = "Bar Height",
            description = "Height of each durability bar in pixels",
            category = "Armor HUD",
            subcategory = "Dimensions",
            min = 2f, max = 16f, step = 1f
    )
    public float barHeight = 5f;

    @Slider(
            title = "Gap Between Pieces",
            description = "Space between adjacent armor piece slots in pixels",
            category = "Armor HUD",
            subcategory = "Dimensions",
            min = 0f, max = 30f, step = 1f
    )
    public float pieceGap = 4f;

    // ==================== Toggles ====================

    @Switch(
            title = "Show Labels",
            description = "Show Boots / Legs / Chest / Helm text above each bar",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showLabels = true;

    @Switch(
            title = "Show Durability Bar",
            description = "Show the durability bar for each armor piece",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showDurabilityBar = true;

    @Switch(
            title = "Show Bottle Counts",
            description = "Show XP bottle count below each durability bar",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showBottleCounts = true;

    @Switch(
            title = "Show Item Names",
            description = "Show the item registry name (e.g. diamond_boots) below each bar",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showItemNames = false;

    @Switch(
            title = "Show Durability Numbers",
            description = "Show current/max durability as text (e.g. 321/450)",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showDurabilityNumbers = false;

    @Switch(
            title = "Show Durability Percentage",
            description = "Show numeric durability percentage on the bar",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showDurabilityPercent = false;

    @Switch(
            title = "Show Empty Slots",
            description = "Show slots even when no armor is equipped",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showEmptySlots = false;

    @Switch(
            title = "Show Bar Only When Damaged",
            description = "Only draw the durability bar when the item has taken damage",
            category = "Armor HUD",
            subcategory = "Toggles"
    )
    public boolean showBarOnlyWhenDamaged = false;

    // ==================== Colors ====================

    @Dropdown(
            title = "Bar Color Mode",
            description = "Gradient (green→yellow→red based on damage) or custom single color",
            category = "Armor HUD",
            subcategory = "Colors"
    )
    public BarColorMode barColorMode = BarColorMode.GRADIENT;

    @Color(
            title = "Custom Bar Color",
            description = "Fill color when Bar Color Mode is set to CUSTOM",
            category = "Armor HUD",
            subcategory = "Colors"
    )
    public int customBarColor = 0xFF55FF55;

    @Color(
            title = "Label Color",
            description = "Color of the armor piece labels",
            category = "Armor HUD",
            subcategory = "Colors"
    )
    public int labelColor = 0xFFFFFFFF;

    @Color(
            title = "Bar Background Color",
            description = "Background color of the durability bars",
            category = "Armor HUD",
            subcategory = "Colors"
    )
    public int barBackgroundColor = 0xFF333333;

    // ==================== Thresholds ====================

    @Slider(
            title = "Low Durability Threshold",
            description = "Damage fraction above which the bar turns red (0–100%)",
            category = "Armor HUD",
            subcategory = "Thresholds",
            min = 0f, max = 100f, step = 1f
    )
    public float lowDurabilityThreshold = 70f;

    @Slider(
            title = "Medium Durability Threshold",
            description = "Damage fraction above which the bar turns yellow (0–100%)",
            category = "Armor HUD",
            subcategory = "Thresholds",
            min = 0f, max = 100f, step = 1f
    )
    public float mediumDurabilityThreshold = 40f;

    // ==================== Behavior ====================

    @Switch(
            title = "Text Shadow",
            description = "Draw labels and bottle counts with a drop shadow",
            category = "Armor HUD",
            subcategory = "Behavior"
    )
    public boolean armorTextShadow = true;

    // ==================== KB Displace ====================

    @Slider(
            title = "Fade Duration",
            description = "How long the popup takes to fade out, in milliseconds",
            category = "KB Displace",
            subcategory = "Timing",
            min = 500f, max = 5000f, step = 100f
    )
    public float fadeDurationMs = 2000f;

    @Switch(
            title = "Show on Good Hit",
            description = "Show the check mark when you take a good (0-block) hit",
            category = "KB Displace",
            subcategory = "Display"
    )
    public boolean showOnGoodHit = true;

    @Switch(
            title = "Show Offset on Bad Hit",
            description = "Show the knockback offset number on a bad hit",
            category = "KB Displace",
            subcategory = "Display"
    )
    public boolean showOffsetOnBadHit = true;

    @Color(
            title = "Good Hit Color",
            description = "Color of the check mark for good hits",
            category = "KB Displace",
            subcategory = "Colors"
    )
    public int goodHitColor = 0xFF55FF55;

    @Color(
            title = "Bad Hit Color",
            description = "Color of the cross mark for bad hits",
            category = "KB Displace",
            subcategory = "Colors"
    )
    public int badHitColor = 0xFFFF5555;

    @Slider(
            title = "Font Scale",
            description = "Scale multiplier for popup text",
            category = "KB Displace",
            subcategory = "Display",
            min = 0.5f, max = 3.0f, step = 0.1f
    )
    public float fontScale = 1.0f;

    @Switch(
            title = "Text Shadow",
            description = "Draw popup text with a drop shadow",
            category = "KB Displace",
            subcategory = "Display"
    )
    public boolean kbTextShadow = true;

    // ==================== Auto Clicker ====================

    @Switch(
            title = "Auto Clicker",
            description = "Automatically attack at a set interval (AFK mob farm)",
            category = "Auto Clicker",
            subcategory = "Behavior"
    )
    public boolean autoClickerEnabled = false;

    @Slider(
            title = "Interval",
            description = "Seconds between each automatic attack",
            category = "Auto Clicker",
            subcategory = "Behavior",
            min = 0.5f, max = 30f, step = 0.5f
    )
    public float autoClickerInterval = 5f;

    // ==================== Power Mode ====================

    @Switch(
            title = "Power Mode",
            description = "When enabled and in creative mode, right-clicking a piston toggles its extended state",
            category = "Power Mode",
            subcategory = "Behavior"
    )
    public boolean powerModeEnabled = false;

    @KeyBind(
            title = "Power Mode Key",
            description = "Key to toggle Power Mode on/off",
            category = "Power Mode",
            subcategory = "Keybinds"
    )
    public int powerModeKey = 0;

    // ==================== Block Highlight ====================

    public enum BlockHighlightMode {
        OUTLINE,
        FILLED,
        BOTH
    }

    @Switch(
            title = "Block Highlight",
            description = "Highlight the block you are looking at with a custom outline",
            category = "Block Highlight",
            subcategory = "Behavior"
    )
    public boolean blockHighlightEnabled = true;

    @Color(
            title = "Highlight Color",
            description = "Color of the block highlight outline",
            category = "Block Highlight",
            subcategory = "Appearance"
    )
    public int blockHighlightColor = 0xFFFF5555;

    @Slider(
            title = "Line Width",
            description = "Thickness of the outline lines",
            category = "Block Highlight",
            subcategory = "Appearance",
            min = 1f, max = 5f, step = 1f
    )
    public float blockHighlightWidth = 2f;

    @Switch(
            title = "Show Through Walls",
            description = "Show the highlight even when the block is occluded",
            category = "Block Highlight",
            subcategory = "Behavior"
    )
    public boolean blockHighlightThroughWalls = false;

    @Dropdown(
            title = "Render Mode",
            description = "OUTLINE = wireframe, FILLED = translucent fill, BOTH = wireframe + fill",
            category = "Block Highlight",
            subcategory = "Appearance"
    )
    public BlockHighlightMode blockHighlightMode = BlockHighlightMode.OUTLINE;

    @Slider(
            title = "Opacity",
            description = "Opacity of the highlight (0 = invisible, 100 = fully opaque)",
            category = "Block Highlight",
            subcategory = "Appearance",
            min = 0f, max = 100f, step = 1f
    )
    public float blockHighlightOpacity = 100f;

    public HudConfig() {
        super("falfuns-essentials.json", "Falfun's Essentials", Category.QOL);
        INSTANCE = this;
    }
}