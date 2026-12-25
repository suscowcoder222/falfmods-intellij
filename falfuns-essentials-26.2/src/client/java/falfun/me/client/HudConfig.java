package falfun.me.client;

import falfun.me.client.OneConfigSetup.FalfunsEssentialsConfig;

/**
 * Configuration for Falfun's Essentials HUDs and features.
 * All fields are kept; overlays read from these values.
 * OneConfig changes are synced to this every 40 ticks via ClientTickMixin.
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

    // ==================== No Block Break Particles ====================
    public boolean noBreakParticles = false;

    // ==================== Redstone / 0-Tick QoL ====================
    public boolean autoDownHopper = false;
    public boolean autoTopSlab = false;
    public boolean noRedstoneDrops = false;
    public boolean noRedstoneDropsToggle = false; // set by keybind

    // ==================== Sign & Banner Hitbox ====================
    public boolean signBannerEnabled = true;
    public boolean signBannerShowSigns = true;
    public boolean signBannerShowBanners = true;
    public int signBannerColor = 0x44FF0000;
    public boolean signBannerToggle = false; // set by keybind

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
        syncFromOneConfig();
    }

    /** Copies values from the OneConfig GUI config into this object so overlays see changes. */
    public void syncFromOneConfig() {
        FalfunsEssentialsConfig cfg = FalfunsEssentialsConfig.INSTANCE;
        if (cfg == null) return;
        this.armorEnabled = cfg.armorEnabled;
        this.showHelmet = cfg.showHelmet;
        this.showChestplate = cfg.showChestplate;
        this.showLeggings = cfg.showLeggings;
        this.showBoots = cfg.showBoots;
        this.showMainhand = cfg.showMainhand;
        this.showOffhand = cfg.showOffhand;
        this.armorOrientation = cfg.armorOrientation;
        this.durabilityMode = cfg.durabilityMode;
        this.showDurabilityBar = cfg.showDurabilityBar;
        this.hideAtFullDurability = cfg.hideAtFullDurability;
        this.hudScale = cfg.hudScale;
        this.slotSpacing = cfg.slotSpacing;
        this.itemBackground = cfg.itemBackground;
        this.backgroundOpacity = cfg.backgroundOpacity;
        this.kbDisplaceEnabled = cfg.kbDisplaceEnabled;
        this.fadeDurationMs = cfg.fadeDurationMs;
        this.goodHitColor = cfg.goodHitColor;
        this.badHitColor = cfg.badHitColor;
        this.fontScale = cfg.fontScale;
        this.kbTextShadow = cfg.kbTextShadow;
        this.minFlickDegrees = cfg.minFlickDegrees;
        this.attemptWindowTicks = cfg.attemptWindowTicks;
        this.autoClickerEnabled = cfg.autoClickerEnabled;
        this.autoClickerInterval = cfg.autoClickerInterval;
        this.autoDownHopper = cfg.autoDownHopper;
        this.autoTopSlab = cfg.autoTopSlab;
        this.noRedstoneDrops = cfg.noRedstoneDrops;
        this.noBreakParticles = cfg.noBreakParticles;
        this.signBannerEnabled = cfg.signBannerEnabled;
        this.signBannerShowSigns = cfg.signBannerShowSigns;
        this.signBannerShowBanners = cfg.signBannerShowBanners;
        this.signBannerColor = cfg.signBannerColor;
        this.smoothSpearLunge = cfg.smoothSpearLunge;
        this.smoothSpearEquip = cfg.smoothSpearEquip;
        this.instantLungeSound = cfg.instantLungeSound;
        this.smoothMaceEquip = cfg.smoothMaceEquip;
        this.smoothMaceSwing = cfg.smoothMaceSwing;
        this.smoothAxeEquip = cfg.smoothAxeEquip;
        this.smoothShieldDisable = cfg.smoothShieldDisable;
        this.instantShieldDisable = cfg.instantShieldDisable;
        this.instantShieldMaceSounds = cfg.instantShieldMaceSounds;
    }
}