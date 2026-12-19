package falfun.me.client.armor;

import falfun.me.client.ArmorHudWrapper;
import falfun.me.client.mending.MendTracker;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Armor HUD overlay — CleanArmor-style horizontal display.
 * Shows 4 armor pieces in a row, each with a durability bar (green→yellow→red)
 * and a small XP bottle count below.
 * No background box. Position controlled by OneConfig HUD editor.
 */
public class ArmorHudOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "armor_hud");

    private static final int COLOR_GREEN = 0x55FF55;
    private static final int COLOR_YELLOW = 0xFFAA00;
    private static final int COLOR_RED = 0xFF5555;
    private static final int COLOR_WHITE = 0xFFFFFF;
    private static final int COLOR_GRAY = 0x888888;

    private static final int PIECE_WIDTH = 44;
    private static final int BAR_WIDTH = 40;
    private static final int BAR_HEIGHT = 5;
    private static final int GAP = 4;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new ArmorHudOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (ArmorHudWrapper.POSITION.isHidden()) return;

        Font font = client.font;
        MendTracker.ArmorPiece[] armor = MendTracker.INSTANCE.getArmorData();

        int baseX = (int) ArmorHudWrapper.POSITION.getX();
        int baseY = (int) ArmorHudWrapper.POSITION.getY();

        for (int i = 0; i < 4; i++) {
            var piece = armor[i];
            if (piece == null || !piece.isEquipped()) continue;

            int colX = baseX + i * (PIECE_WIDTH + GAP);

            // Item label
            String label = MendTracker.slotName(i);
            int labelWidth = font.width(label);
            extractor.text(font, label, colX + (PIECE_WIDTH - labelWidth) / 2, baseY, COLOR_WHITE, true);

            // Durability bar
            int barY = baseY + 10;
            drawDurabilityBar(extractor, colX + (PIECE_WIDTH - BAR_WIDTH) / 2, barY, piece);

            // Bottle count below bar
            int bottleY = barY + BAR_HEIGHT + 2;
            String bottleText;
            int bottleColor;
            if (!piece.hasMending()) {
                bottleText = "-";
                bottleColor = COLOR_GRAY;
            } else if (piece.bottlesNeeded() > 0) {
                bottleText = String.valueOf(piece.bottlesNeeded());
                bottleColor = piece.bottlesNeeded() > 5 ? COLOR_RED
                    : piece.bottlesNeeded() > 2 ? COLOR_YELLOW
                    : COLOR_GREEN;
            } else {
                bottleText = "\u2714"; // check mark
                bottleColor = COLOR_GREEN;
            }
            int bottleWidth = font.width(bottleText);
            extractor.text(font, bottleText, colX + (PIECE_WIDTH - bottleWidth) / 2, bottleY, bottleColor, true);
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