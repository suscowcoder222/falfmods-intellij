package falfun.me.client;

import falfun.me.client.notes.FalfunDocsScreen;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;
import org.polyfrost.oneconfig.api.config.v1.annotations.*;

/**
 * Registers the Falfun's Essentials config screen in OneConfig.
 * Uses annotated fields for auto-generated GUI.
 */
public class OneConfigSetup implements ConfigEntrypoint {

    @Override
    public void registerConfigs(ConfigEntrypoint.Context context) {
        context.register(new FalfunsEssentialsConfig());
    }

    public static class FalfunsEssentialsConfig extends Config {
        public static FalfunsEssentialsConfig INSTANCE;

        public FalfunsEssentialsConfig() {
            super("falfuns-essentials", "/assets/falfuns-essentials/icon.png",
                "Falfun's Essentials", null);
            INSTANCE = this;
        }

        // ==================== Armor HUD ====================
        @Switch(category = "armor", title = "Enabled", description = "Show armor HUD")
        public boolean armorEnabled = true;

        @Switch(category = "armor", title = "Helmet")
        public boolean showHelmet = true;

        @Switch(category = "armor", title = "Chestplate")
        public boolean showChestplate = true;

        @Switch(category = "armor", title = "Leggings")
        public boolean showLeggings = true;

        @Switch(category = "armor", title = "Boots")
        public boolean showBoots = true;

        @Switch(category = "armor", title = "Mainhand", description = "Show main hand item")
        public boolean showMainhand = false;

        @Switch(category = "armor", title = "Offhand", description = "Show offhand item")
        public boolean showOffhand = false;

        @Dropdown(category = "armor", title = "Orientation", options = {"Horizontal", "Vertical"})
        public int armorOrientation = 0;

        @Dropdown(category = "armor", title = "Durability Mode", options = {"%", "Numeric", "Ratio", "Hidden"})
        public int durabilityMode = 0;

        @Switch(category = "armor", title = "Durability Bar")
        public boolean showDurabilityBar = true;

        @Switch(category = "armor", title = "Hide at Full", description = "Hide bar when item is full durability")
        public boolean hideAtFullDurability = false;

        @Slider(category = "armor", title = "Scale", min = 0.5f, max = 2.0f)
        public float hudScale = 1.0f;

        @Slider(category = "armor", title = "Slot Spacing", min = 0f, max = 12f)
        public float slotSpacing = 4f;

        @Switch(category = "armor", title = "Item Background")
        public boolean itemBackground = true;

        @Slider(category = "armor", title = "Opacity", min = 0f, max = 1f)
        public float backgroundOpacity = 0.5f;

        // ==================== KB Displace ====================
        @Switch(category = "kb", title = "Enabled", description = "Show KB displacement feedback")
        public boolean kbDisplaceEnabled = true;

        @Slider(category = "kb", title = "Fade Duration (ms)", min = 500f, max = 5000f)
        public float fadeDurationMs = 2000f;

        @Color(category = "kb", title = "Good Hit Color")
        public int goodHitColor = 0xFF55FF55;

        @Color(category = "kb", title = "Bad Hit Color")
        public int badHitColor = 0xFFFF5555;

        @Slider(category = "kb", title = "Font Scale", min = 0.5f, max = 3.0f)
        public float fontScale = 1.0f;

        @Switch(category = "kb", title = "Text Shadow")
        public boolean kbTextShadow = true;

        @Slider(category = "kb", title = "Min Flick Degrees", min = 5f, max = 45f)
        public float minFlickDegrees = 15f;

        @Slider(category = "kb", title = "Window (ticks)", min = 2f, max = 20f)
        public int attemptWindowTicks = 8;

        // ==================== Mend IQ ====================
        @Switch(category = "mend", title = "Enabled", description = "Show Mend IQ HUD")
        public boolean mendIqEnabled = true;

        // ==================== Auto Clicker ====================
        @Switch(category = "clicker", title = "Enabled")
        public boolean autoClickerEnabled = false;

        @Slider(category = "clicker", title = "Interval (ms)", min = 10f, max = 200f)
        public float autoClickerInterval = 50f;

        // ==================== 0-Tick QoL ====================
        @Switch(category = "qol", title = "Auto Downward Hopper",
            description = "Forces hopper placement facing down")
        public boolean autoDownHopper = false;

        @Switch(category = "qol", title = "Auto Top Slab",
            description = "Places slab in top half when looking at block bottom")
        public boolean autoTopSlab = false;

        @Switch(category = "qol", title = "No Redstone Drops",
            description = "Prevents redstone dust/components from dropping")
        public boolean noRedstoneDrops = false;

        @Switch(category = "qol", title = "No Block Break Particles")
        public boolean noBreakParticles = false;

        // ==================== Falfun Docs ====================
        @Button(category = "docs", title = "Falfun Docs",
            text = "Open Falfun Docs",
            description = "Opens the in-game notes editor")
        public void openFalfunDocs() {
            FalfunDocsScreen.open();
        }

        // ==================== Sign & Banner Hitbox ====================
        @Switch(category = "signbanner", title = "Enabled", description = "Show hitbox shading for signs and banners, and exclude from block highlight")
        public boolean signBannerEnabled = true;

        @Switch(category = "signbanner", title = "Show Sign Hitboxes")
        public boolean signBannerShowSigns = true;

        @Switch(category = "signbanner", title = "Show Banner Hitboxes")
        public boolean signBannerShowBanners = true;

        @Color(category = "signbanner", title = "Shading Color")
        public int signBannerColor = 0x44FF0000;

        // ==================== Optimizer ====================
        @Switch(category = "opt", title = "Smooth Spear Lunge")
        public boolean smoothSpearLunge = false;

        @Switch(category = "opt", title = "Smooth Spear Equip")
        public boolean smoothSpearEquip = false;

        @Switch(category = "opt", title = "Instant Lunge Sound")
        public boolean instantLungeSound = false;

        @Switch(category = "opt", title = "Smooth Mace Equip")
        public boolean smoothMaceEquip = false;

        @Switch(category = "opt", title = "Smooth Mace Swing")
        public boolean smoothMaceSwing = false;

        @Switch(category = "opt", title = "Smooth Axe Equip")
        public boolean smoothAxeEquip = false;

        @Switch(category = "opt", title = "Smooth Shield Disable")
        public boolean smoothShieldDisable = false;

        @Switch(category = "opt", title = "Instant Shield Disable")
        public boolean instantShieldDisable = false;

        @Switch(category = "opt", title = "Instant Mace Sounds")
        public boolean instantShieldMaceSounds = false;
    }
}