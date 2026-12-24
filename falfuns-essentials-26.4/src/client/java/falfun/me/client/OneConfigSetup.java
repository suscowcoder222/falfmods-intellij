package falfun.me.client;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;
import org.polyfrost.oneconfig.api.config.v1.annotations.*;

/**
 * Registers the Falfun's Essentials config screen in OneConfig.
 * Delegates to FalfunsEssentialsConfig which has all annotated options.
 */
public class OneConfigSetup implements ConfigEntrypoint {

    @Override
    public void registerConfigs(ConfigEntrypoint.Context context) {
        context.register(new FalfunsEssentialsConfig());
    }

    @Category(name = "Armor HUD", description = "Configure the armor HUD display")
    private static final String ARMOR = "armor";

    @Category(name = "KB Displace", description = "KB displacement detection settings")
    private static final String KB = "kb";

    @Category(name = "Mend IQ", description = "Smart mending assistant")
    private static final String MEND = "mend";

    @Category(name = "Auto Clicker", description = "Automatic clicker settings")
    private static final String CLICKER = "clicker";

    @Category(name = "0-Tick QoL", description = "Zero-tick building utilities")
    private static final String QOL = "qol";

    @Category(name = "Optimizer", description = "Spear/Mace animation & sound optimizations")
    private static final String OPT = "opt";

    public static class FalfunsEssentialsConfig extends Config {
        public static FalfunsEssentialsConfig INSTANCE;

        public FalfunsEssentialsConfig() {
            super("falfuns-essentials", "/assets/falfuns-essentials/icon.png",
                "Falfun's Essentials", null);
            INSTANCE = this;
        }

        // ==================== Armor HUD ====================
        @Switch(category = "armor", name = "Enabled", description = "Show armor HUD")
        public boolean armorEnabled = true;

        @Switch(category = "armor", name = "Helmet")
        public boolean showHelmet = true;

        @Switch(category = "armor", name = "Chestplate")
        public boolean showChestplate = true;

        @Switch(category = "armor", name = "Leggings")
        public boolean showLeggings = true;

        @Switch(category = "armor", name = "Boots")
        public boolean showBoots = true;

        @Switch(category = "armor", name = "Mainhand", description = "Show main hand item")
        public boolean showMainhand = false;

        @Switch(category = "armor", name = "Offhand", description = "Show offhand item")
        public boolean showOffhand = false;

        @Dropdown(category = "armor", name = "Orientation", options = {"Horizontal", "Vertical"})
        public int armorOrientation = 0;

        @Dropdown(category = "armor", name = "Durability Mode", options = {"%", "Numeric", "Ratio", "Hidden"})
        public int durabilityMode = 0;

        @Switch(category = "armor", name = "Durability Bar")
        public boolean showDurabilityBar = true;

        @Switch(category = "armor", name = "Hide at Full", description = "Hide bar when item is full durability")
        public boolean hideAtFullDurability = false;

        @Slider(category = "armor", name = "Scale", min = 0.5f, max = 2.0f)
        public float hudScale = 1.0f;

        @Slider(category = "armor", name = "Slot Spacing", min = 0f, max = 12f)
        public float slotSpacing = 4f;

        @Switch(category = "armor", name = "Item Background")
        public boolean itemBackground = true;

        @Slider(category = "armor", name = "Opacity", min = 0f, max = 1f)
        public float backgroundOpacity = 0.5f;

        // ==================== KB Displace ====================
        @Switch(category = "kb", name = "Enabled", description = "Show KB displacement feedback")
        public boolean kbDisplaceEnabled = true;

        @Slider(category = "kb", name = "Fade Duration (ms)", min = 500f, max = 5000f)
        public float fadeDurationMs = 2000f;

        @Color(category = "kb", name = "Good Hit Color")
        public int goodHitColor = 0xFF55FF55;

        @Color(category = "kb", name = "Bad Hit Color")
        public int badHitColor = 0xFFFF5555;

        @Slider(category = "kb", name = "Font Scale", min = 0.5f, max = 3.0f)
        public float fontScale = 1.0f;

        @Switch(category = "kb", name = "Text Shadow")
        public boolean kbTextShadow = true;

        @Slider(category = "kb", name = "Min Flick Degrees", min = 5f, max = 45f)
        public float minFlickDegrees = 15f;

        @Slider(category = "kb", name = "Window (ticks)", min = 2f, max = 20f)
        public int attemptWindowTicks = 8;

        // ==================== Mend IQ ====================
        @Switch(category = "mend", name = "Enabled", description = "Show Mend IQ HUD")
        public boolean mendIqEnabled = true;

        // ==================== Auto Clicker ====================
        @Switch(category = "clicker", name = "Enabled")
        public boolean autoClickerEnabled = false;

        @Slider(category = "clicker", name = "Interval (ms)", min = 10f, max = 200f)
        public float autoClickerInterval = 50f;

        // ==================== 0-Tick QoL ====================
        @Switch(category = "qol", name = "Auto Downward Hopper",
            description = "Forces hopper placement facing down")
        public boolean autoDownHopper = false;

        @Switch(category = "qol", name = "Auto Top Slab",
            description = "Places slab in top half when looking at block bottom")
        public boolean autoTopSlab = false;

        @Switch(category = "qol", name = "No Redstone Drops",
            description = "Prevents redstone dust/components from dropping")
        public boolean noRedstoneDrops = false;

        @Switch(category = "qol", name = "No Block Break Particles")
        public boolean noBreakParticles = false;

        // ==================== Optimizer ====================
        @Switch(category = "opt", name = "Smooth Spear Lunge")
        public boolean smoothSpearLunge = false;

        @Switch(category = "opt", name = "Smooth Spear Equip")
        public boolean smoothSpearEquip = false;

        @Switch(category = "opt", name = "Instant Lunge Sound")
        public boolean instantLungeSound = false;

        @Switch(category = "opt", name = "Smooth Mace Equip")
        public boolean smoothMaceEquip = false;

        @Switch(category = "opt", name = "Smooth Mace Swing")
        public boolean smoothMaceSwing = false;

        @Switch(category = "opt", name = "Smooth Axe Equip")
        public boolean smoothAxeEquip = false;

        @Switch(category = "opt", name = "Smooth Shield Disable")
        public boolean smoothShieldDisable = false;

        @Switch(category = "opt", name = "Instant Shield Disable")
        public boolean instantShieldDisable = false;

        @Switch(category = "opt", name = "Instant Mace Sounds")
        public boolean instantShieldMaceSounds = false;
    }
}