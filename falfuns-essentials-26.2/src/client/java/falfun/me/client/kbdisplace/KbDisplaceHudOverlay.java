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
 * Renders the KB displacement training HUD overlay.
 * Green = hit timing was optimal, Red = off tick range.
 * Position controlled by OneConfig HUD editor via KbDisplaceHudWrapper.
 */
public class KbDisplaceHudOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "kb_displace_hud");

    private static final int COLOR_GREEN = 0x00FF00;
    private static final int COLOR_RED = 0xFF3333;
    private static final int COLOR_WHITE = 0xFFFFFF;
    private static final int COLOR_YELLOW = 0xFFAA00;
    private static final int COLOR_GRAY = 0x888888;

    private static final KbDisplaceTracker tracker = KbDisplaceTracker.INSTANCE;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new KbDisplaceHudOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (KbDisplaceHudWrapper.POSITION.isHidden()) return;

        Font font = client.font;
        int x = (int) KbDisplaceHudWrapper.POSITION.getX();
        int y = (int) KbDisplaceHudWrapper.POSITION.getY();
        int lineHeight = 12;

        // Current tick counter
        int ticks = tracker.getTicksSinceLastAttack();
        String tickText = "Tick: " + ticks;
        int tickColor = ticks <= 20 ? COLOR_WHITE : COLOR_YELLOW;
        extractor.text(font, tickText, x, y, tickColor, true);
        y += lineHeight;

        // Show hit feedback if we've hit
        if (tracker.hasEverHit()) {
            int offset = tracker.getLastHitOffset();
            boolean good = tracker.wasLastHitGood();

            // Status text
            String statusText = good ? "GREEN" : "RED";
            int statusColor = good ? COLOR_GREEN : COLOR_RED;
            extractor.text(font, statusText, x, y, statusColor, true);
            y += lineHeight;

            // Offset text
            String offsetText = "Offset: " + (offset > 0 ? "+" : "") + offset;
            if (good) offsetText = "✓ " + offsetText;
            else offsetText = "✗ " + offsetText;
            extractor.text(font, offsetText, x, y, statusColor, true);
            y += lineHeight;

            // Optimal tick marker info
            String optimalText = "Optimal: tick " + KbDisplaceTracker.OPTIMAL_TICK
                    + " (±" + KbDisplaceTracker.GOOD_WINDOW + ")";
            extractor.text(font, optimalText, x, y, COLOR_WHITE, true);
            y += lineHeight;

            // Visual tick bar
            drawTickBar(extractor, x, y + 4, ticks, good);
        } else {
            // Waiting for first hit
            extractor.text(font, "Hit an entity to begin...", x, y, COLOR_GRAY, true);
        }
    }

    /**
     * Draws a visual bar showing the optimal tick range vs current position.
     */
    private void drawTickBar(GuiGraphicsExtractor extractor, int x, int y, int currentTick, boolean good) {
        int barWidth = 130;
        int barHeight = 8;
        int tickScale = 6; // pixels per tick

        // Background bar
        extractor.fill(x, y, x + barWidth, y + barHeight, 0x66000000);

        // Optimal range highlight (ticks 8-12, centered on 10)
        int optStart = x + (KbDisplaceTracker.OPTIMAL_TICK - KbDisplaceTracker.GOOD_WINDOW) * tickScale;
        int optEnd = x + (KbDisplaceTracker.OPTIMAL_TICK + KbDisplaceTracker.GOOD_WINDOW) * tickScale;
        extractor.fill(optStart, y, optEnd, y + barHeight, 0x4400FF00);

        // Current tick indicator
        int tickPos = Math.min(x + currentTick * tickScale, x + barWidth - 2);
        int indicatorColor = good ? COLOR_GREEN : COLOR_RED;
        extractor.fill(tickPos, y - 2, tickPos + 3, y + barHeight + 2, 0xFF000000 | indicatorColor);

        // Tick markers every 5 ticks
        Font font = Minecraft.getInstance().font;
        for (int t = 0; t <= 20; t += 5) {
            int markerX = x + t * tickScale;
            extractor.fill(markerX, y + barHeight, markerX + 1, y + barHeight + 3, COLOR_GRAY);
            extractor.text(font, String.valueOf(t), markerX - 3, y + barHeight + 4, COLOR_GRAY, true);
        }
    }
}
