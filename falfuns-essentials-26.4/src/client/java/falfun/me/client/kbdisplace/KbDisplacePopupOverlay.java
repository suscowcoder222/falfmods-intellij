package falfun.me.client.kbdisplace;

import falfun.me.client.HudConfig;
import falfun.me.client.HudPosition;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * KB Displace popup overlay.
 * Shows flick-to-hit timing: green for success, red for failure,
 * with tick slowness readout (e.g. "+2t").
 */
public class KbDisplacePopupOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "kb_displace");
    public static final HudPosition POSITION = new HudPosition(10, 50);

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new KbDisplacePopupOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (POSITION.isHidden()) return;

        KbDisplaceTracker tracker = KbDisplaceTracker.INSTANCE;
        if (tracker.getState() != KbDisplaceTracker.State.DISPLAYING) return;

        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.kbDisplaceEnabled) return;

        Font font = client.font;
        float scale = cfg.fontScale;

        boolean success = tracker.wasLastAttemptSuccess();
        int ticksSlow = tracker.getLastTicksSlow();
        int flickTicks = tracker.getLastFlickToHitTicks();

        int color = success ? cfg.goodHitColor : cfg.badHitColor;
        String label = success ? "KB" : "MISS";
        String timing;

        if (ticksSlow == 0) {
            timing = "+0t";
        } else {
            timing = "+" + ticksSlow + "t";
        }

        // Build display text
        String displayText = label + " " + timing;

        int baseX = (int) POSITION.getX();
        int baseY = (int) POSITION.getY();

        // Draw background
        int textWidth = font.width(displayText);
        int pad = (int)(2 * scale);
        extractor.fill(baseX - pad, baseY - pad,
            baseX + textWidth + pad * 2, baseY + (int)(10 * scale) + pad * 2,
            0x88000000);

        // Draw text
        extractor.text(font, displayText, baseX, baseY, color, cfg.kbTextShadow);
    }
}