package falfun.me.client;

import falfun.me.FalfunsEssentials;
import falfun.me.client.armor.ArmorHudOverlay;
import falfun.me.client.kbdisplace.KbDisplacePopupOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import net.fabricmc.api.ClientModInitializer;

public class FalfunsEssentialsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArmorHudOverlay.register();
        KbDisplacePopupOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();

        try {
            new ArmorHudWrapper().register();
            new KbDisplaceHudWrapper().register();
            FalfunsEssentials.LOGGER.info("Registered HUDs with OneConfig editor");
        } catch (Exception e) {
            FalfunsEssentials.LOGGER.warn("OneConfig not available, HUDs will use default positions");
        }
    }
}