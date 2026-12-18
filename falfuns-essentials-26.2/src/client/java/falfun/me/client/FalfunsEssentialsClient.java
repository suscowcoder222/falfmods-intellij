package falfun.me.client;

import falfun.me.FalfunsEssentials;
import falfun.me.client.kbdisplace.KbDisplaceHudOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.mending.MendHudOverlay;
import net.fabricmc.api.ClientModInitializer;

public class FalfunsEssentialsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KbDisplaceHudOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();
        MendHudOverlay.register();

        try {
            new KbDisplaceHudWrapper().register();
            new MendHudWrapper().register();
            FalfunsEssentials.LOGGER.info("Registered HUDs with OneConfig editor");
        } catch (Exception e) {
            FalfunsEssentials.LOGGER.warn("OneConfig not available, HUDs will use default positions");
        }
    }
}