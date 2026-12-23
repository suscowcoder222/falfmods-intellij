package falfun.me.client;

/**
 * Configuration for Falfun's Essentials HUDs and features.
 * All fields are public instance fields read by the HUD overlays via {@link #INSTANCE}.
 */
public class HudConfig {
    public static HudConfig INSTANCE;

    // ==================== Armor HUD — Layout ====================
    public boolean armorEnabled = true;
    public int armorOrientation = 0; // 0=horizontal, 1=vertical
    public float hudScale = 1.0f;
    public float rotationDeg = 0f;
    public float slotSpacing = 4f;
    public float slotPadding = 2f;

    // Armor slot toggles
    public boolean showHelmet = true;
    public boolean showChestplate = true;
    public boolean showLeggings = true;
    public boolean showBoots = true;

    // Background & outline
    public boolean itemBackground = true;
    public float backgroundOpacity = 0.5f;
    public boolean vanillaStyle = false;

    // ==================== Armor HUD — Durability ====================
    public int durabilityMode = 0; // 0=%, 1=numeric, 2=ratio, 3=hidden
    public boolean showDurabilityBar = true;
    public boolean hideAtFullDurability = false;
    public float lowDurabilityThreshold = 70f;
    public float mediumDurabilityThreshold = 40f;
    public int lowDurabilityColor = 0xFFFF5555;
    public int mediumDurabilityColor = 0xFFFFAA00;
    public int highDurabilityColor = 0xFF55FF55;
    public int barBackgroundColor = 0xFF333333;
    public float barHeight = 4f;

    // ==================== Armor HUD — Hand Slots ====================
    public boolean showMainhand = false;
    public boolean showOffhand = false;

    // ==================== Armor HUD — Warnings ====================
    public boolean lowDuraWarning = true;
    public float warningThreshold = 20f;
    public float warningInterval = 10f;
    public int warningIterations = 3;

    // ==================== Armor HUD — Extras ====================
    public boolean hideVanillaArmor = false;
    public boolean hideInSpectator = true;

    // ==================== KB Displace ====================
    public boolean kbDisplaceEnabled = true;
    public float fadeDurationMs = 2000f;
    public boolean showOnGoodHit = true;
    public boolean showOffsetOnBadHit = true;
    public int goodHitColor = 0xFF55FF55;
    public int badHitColor = 0xFFFF5555;
    public float fontScale = 1.0f;
    public boolean kbTextShadow = true;
    public float minFlickDegrees = 15f;
    public int attemptWindowTicks = 8;
    public int idealTicks = 2;

    // ==================== Auto Clicker ====================
    public boolean autoClickerEnabled = false;
    public float autoClickerInterval = 5f;

    // ==================== Power Mode ====================
    public boolean powerModeEnabled = false;

    // ==================== No Block Break Particles ====================
    public boolean noBreakParticles = false;

    // ==================== Redstone / 0-Tick QoL ====================
    public boolean autoDownHopper = false;
    public boolean autoTopSlab = false;
    public boolean noRedstoneDrops = false;
    public boolean noRedstoneDropsToggle = false; // set by keybind

    // ==================== Cookie Spear Mace Optimizer ====================
    public boolean smoothSpearLunge = false;
    public boolean smoothSpearEquip = false;
    public boolean instantLungeSound = false;
    public boolean smoothMaceEquip = false;
    public boolean smoothMaceSwing = false;
    public boolean smoothAxeEquip = false;
    public boolean smoothShieldDisable = false;
    public boolean instantShieldDisable = false;
    public boolean instantShieldMaceSounds = false;

    public HudConfig() {
        INSTANCE = this;
    }
}