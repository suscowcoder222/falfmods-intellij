package falfun.me.client;

import net.fabricmc.api.ClientModInitializer;

public class KbdisplacehudClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Register the KB displacement training HUD overlay
		KbDisplaceHudOverlay.register();

		KbDisplaceTracker.INSTANCE.reset();
	}
}