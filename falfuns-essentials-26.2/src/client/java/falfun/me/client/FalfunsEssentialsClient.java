package falfun.me.client;

import falfun.me.FalfunsEssentials;
import falfun.me.client.armor.ArmorHudOverlay;
import falfun.me.client.armor.ArmorHudWrapper;
import falfun.me.client.autoclicker.AutoClicker;

import falfun.me.client.kbdisplace.KbDisplaceHudWrapper;
import falfun.me.client.kbdisplace.KbDisplacePopupOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.mending.MendIqOverlay;
import falfun.me.client.notes.FalfunDocsScreen;
import falfun.me.client.signbanner.SignBannerHitbox;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class FalfunsEssentialsClient implements ClientModInitializer {
    public static KeyMapping noRedstoneDropsKey;
    public static KeyMapping toggleHudsKey;
    public static KeyMapping toggleSignBannerKey;
    public static KeyMapping openFalfunDocsKey;

    @Override
    public void onInitializeClient() {
        new HudConfig();

        // Register keybinds
        noRedstoneDropsKey = new KeyMapping(
            "key.falfuns-essentials.noRedstoneDrops",
            GLFW.GLFW_KEY_UNKNOWN,
            KeyMapping.Category.MISC
        );
        toggleHudsKey = new KeyMapping(
            "key.falfuns-essentials.toggleHuds",
            GLFW.GLFW_KEY_UNKNOWN,
            KeyMapping.Category.MISC
        );
        toggleSignBannerKey = new KeyMapping(
            "key.falfuns-essentials.toggleSignBanner",
            GLFW.GLFW_KEY_UNKNOWN,
            KeyMapping.Category.MISC
        );
        openFalfunDocsKey = new KeyMapping(
            "key.falfuns-essentials.openFalfunDocs",
            GLFW.GLFW_KEY_F8,
            KeyMapping.Category.MISC
        );
        ArmorHudOverlay.register();
        MendIqOverlay.register();
        KbDisplacePopupOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();
        AutoClicker.INSTANCE.reset();
        SignBannerHitbox.register();

        // Register OneConfig HUD wrappers for the HUD editor
        registerOneConfigWrappers();

        FalfunsEssentials.LOGGER.info("Falfun's Essentials initialized");
    }

    private void registerOneConfigWrappers() {
        try {
            new ArmorHudWrapper().register();
            new MendIqHudWrapper().register();
            new KbDisplaceHudWrapper().register();
            FalfunsEssentials.LOGGER.info("Registered OneConfig HUD wrappers");
        } catch (NoClassDefFoundError | Exception e) {
            FalfunsEssentials.LOGGER.warn("OneConfig not present — HUD editor unavailable");
        }
    }
}