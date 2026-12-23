package falfun.me.client;

import falfun.me.FalfunsEssentials;
import falfun.me.client.armor.ArmorHudOverlay;
import falfun.me.client.armor.ArmorHudWrapper;
import falfun.me.client.autoclicker.AutoClicker;

import falfun.me.client.kbdisplace.KbDisplaceHudWrapper;
import falfun.me.client.kbdisplace.KbDisplacePopupOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.mending.MendIqOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class FalfunsEssentialsClient implements ClientModInitializer {
    public static KeyMapping noRedstoneDropsKey;
    public static KeyMapping toggleHudsKey;

    @Override
    public void onInitializeClient() {
        new HudConfig();

        // Register keybinds
        noRedstoneDropsKey = new KeyMapping(
            "key.falfuns-essentials.noRedstoneDrops",
            KeyMapping.Category.MISC,
            GLFW.GLFW_KEY_UNKNOWN
        );
        toggleHudsKey = new KeyMapping(
            "key.falfuns-essentials.toggleHuds",
            KeyMapping.Category.MISC,
            GLFW.GLFW_KEY_UNKNOWN
        );

        ArmorHudOverlay.register();
        MendIqOverlay.register();
        KbDisplacePopupOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();
        AutoClicker.INSTANCE.reset();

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