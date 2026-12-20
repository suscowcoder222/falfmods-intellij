package falfun.me.client;

import falfun.me.FalfunsEssentials;
import falfun.me.client.armor.ArmorHudOverlay;
import falfun.me.client.autoclicker.AutoClicker;
import falfun.me.client.blockhighlight.BlockHighlightOverlay;
import falfun.me.client.kbdisplace.KbDisplacePopupOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import net.fabricmc.api.ClientModInitializer;

public class FalfunsEssentialsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new HudConfig();

        ArmorHudOverlay.register();
        KbDisplacePopupOverlay.register();
        BlockHighlightOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();
        AutoClicker.INSTANCE.reset();

        FalfunsEssentials.LOGGER.info("Falfun's Essentials initialized");
    }
}