package falfun.me.client.mending;

import falfun.me.client.MendHudWrapper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Mend IQ HUD overlay - shows each armor piece's durability
 * and how many XP bottles are needed to fully mend it.
 * Position controlled by OneConfig HUD editor via MendHudWrapper.
 *
 * Layout:
 * ┌─────────────┐
 * │ Helm  ██░░░ 3│
 * │ Chest █████ 0│
 * │ Legs  ██░░░ 5│
 * │ Boots █░░░░ 8│
 * └─────────────┘
 */
public class MendHudOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "mend_iq_hud");

    private static final int COLOR_WHITE = 0xFFFFFF;
    private static final int COLOR_GREEN = 0x55FF55;
    private static final int COLOR_YELLOW = 0xFFAA00;
    private static final int COLOR_RED = 0xFF5555;
    private static final int COLOR_GRAY = 0x888888;
    private static final int COLOR_BG = 0x88000000;

    private static final int BAR_WIDTH = 60;
    private static final int BAR_HEIGHT = 6;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new MendHudOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (MendHudWrapper.POSITION.isHidden()) return;

        Font font = client.font;
        MendTracker.ArmorPiece[] armor = MendTracker.INSTANCE.getArmorData();

        // Position from OneConfig HUD editor
        int x = (int) MendHudWrapper.POSITION.getX();
        int y = (int) MendHudWrapper.POSITION.getY();
        int lineHeight = 14;

        // Title
        extractor.text(font, "Mend IQ", x + 10, y, COLOR_WHITE, true);
        y += lineHeight + 2;

        // Background box
        int boxWidth = 130;
        int boxHeight = 4 * lineHeight + 4;
        extractor.fill(x, y - 2, x + boxWidth, y + boxHeight, COLOR_BG);

        for (int i = 0; i < 4; i++) {
            var piece = armor[i];
            if (piece == null || !piece.isEquipped()) continue;

            String slotName = MendTracker.slotName(i);

            if (!piece.hasMending()) {
                // No Mending - dimmed
                extractor.text(font, slotName, x + 4, y, COLOR_GRAY, true);
                extractor.text(font, "no Mending", x + 40, y, COLOR_GRAY, true);
                y += lineHeight;
                continue;
            }

            // Slot name
            int nameColor = piece.needsMending() ? COLOR_WHITE : COLOR_GREEN;
            extractor.text(font, slotName, x + 4, y, nameColor, true);

            // Durability bar
            drawDurabilityBar(extractor, x + 40, y + 2, piece);

            // Bottles needed
            String bottleText = piece.bottlesNeeded() > 0 ? String.valueOf(piece.bottlesNeeded()) : "✓";
            int bottleColor = piece.bottlesNeeded() > 5 ? COLOR_RED
                : piece.bottlesNeeded() > 0 ? COLOR_YELLOW
                : COLOR_GREEN;
            extractor.text(font, bottleText, x + boxWidth - 14, y, bottleColor, true);

            y += lineHeight;
        }
    }

    private void drawDurabilityBar(GuiGraphicsExtractor extractor, int x, int y, MendTracker.ArmorPiece piece) {
        // Background
        extractor.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0xFF333333);

        // Fill
        float pct = piece.getDamagePercent();
        int fillW = (int) (BAR_WIDTH * (1.0f - pct));
        if (fillW > 0) {
            int fillColor;
            if (pct > 0.7f) fillColor = COLOR_RED;
            else if (pct > 0.4f) fillColor = COLOR_YELLOW;
            else fillColor = COLOR_GREEN;
            extractor.fill(x, y, x + fillW, y + BAR_HEIGHT, fillColor);
        }
    }
}
