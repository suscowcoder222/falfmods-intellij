package falfun.me.client;

import falfun.me.client.kbdisplace.KbDisplaceHudOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.mending.MendHudOverlay;
import net.fabricmc.api.ClientModInitializer;

public class FalfunsEssentialsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Register KB displacement training HUD (Fabric rendering)
        KbDisplaceHudOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();

        // Register Mend IQ HUD (Fabric rendering)
        MendHudOverlay.register();

        // Register OneConfig HUD wrappers for OneClient HUD editor
        // These make the HUDs movable, scalable, and searchable in the editor
        try {
            new KbDisplaceHudWrapper().register();
            new MendHudWrapper().register();
            FalfunsEssentials.LOGGER.info("Registered HUDs with OneConfig editor");
        } catch (Exception e) {
            FalfunsEssentials.LOGGER.warn("OneConfig not available, HUDs will use default positions");
        }
    }
}
