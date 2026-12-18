package falfun.me.client;

import falfun.me.client.kbdisplace.KbDisplaceHudOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.mending.MendHudOverlay;
import net.fabricmc.api.ClientModInitializer;

public class FalfunsEssentialsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Register KB displacement training HUD
        KbDisplaceHudOverlay.register();
        KbDisplaceTracker.INSTANCE.reset();

        // Register Mend IQ HUD
        MendHudOverlay.register();
    }
}
