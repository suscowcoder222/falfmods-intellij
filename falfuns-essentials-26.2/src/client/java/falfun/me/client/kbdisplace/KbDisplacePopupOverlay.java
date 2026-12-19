package falfun.me.client.kbdisplace;

import falfun.me.client.KbDisplaceHudWrapper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Transient KB displacement popup overlay.
 * Shows briefly on hit then fades after ~2 seconds.
 * Green "✓" for good hit (tick 8-12), Red "✗ (+7)" for bad hit showing offset.
 */
public class KbDisplacePopupOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "kb_displace_popup");

    private static final int COLOR_GREEN = 0x55FF55;
    private static final int COLOR_RED = 0xFF5555;

    private static final long FADE_DURATION_MS = 2000;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new KbDisplacePopupOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (KbDisplaceHudWrapper.POSITION.isHidden()) return;

        KbDisplaceTracker tracker = KbDisplaceTracker.INSTANCE;

        if (!tracker.isRecentlyHit()) return;

        Font font = client.font;
        int x = (int) KbDisplaceHudWrapper.POSITION.getX();
        int y = (int) KbDisplaceHudWrapper.POSITION.getY();

        long elapsed = System.currentTimeMillis() - tracker.getLastHitTime();
        int alpha = (int) (255 * Math.max(0, 1.0f - (float) elapsed / FADE_DURATION_MS));
        if (alpha <= 4) return; // fully faded

        int colorAlpha = (alpha << 24) & 0xFF000000;

        if (tracker.wasLastHitGood()) {
            String text = "\u2714"; // check mark
            int textColor = colorAlpha | (COLOR_GREEN & 0x00FFFFFF);
            extractor.text(font, text, x, y, textColor, true);
        } else {
            int offset = tracker.getLastHitOffset();
            String text = "\u2717 (+" + offset + ")"; // cross mark with offset
            int textColor = colorAlpha | (COLOR_RED & 0x00FFFFFF);
            extractor.text(font, text, x, y, textColor, true);
        }
    }
}