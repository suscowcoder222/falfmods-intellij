package falfun.me.client.armor;

import falfun.me.client.ArmorHudWrapper;
import falfun.me.client.HudConfig;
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
 * All visual options read from {@link HudConfig}.
 */
public class ArmorHudOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "armor_hud");

    private static final int COLOR_GREEN = 0x55FF55;
    private static final int COLOR_YELLOW = 0xFFAA00;
    private static final int COLOR_RED = 0xFF5555;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new ArmorHudOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (ArmorHudWrapper.POSITION.isHidden()) return;

        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        Font font = client.font;
        MendTracker.ArmorPiece[] armor = MendTracker.INSTANCE.getArmorData();

        int baseX = (int) ArmorHudWrapper.POSITION.getX();
        int baseY = (int) ArmorHudWrapper.POSITION.getY();

        int barW = (int) cfg.barWidth;
        int barH = (int) cfg.barHeight;
        int gap = (int) cfg.pieceGap;
        int pieceWidth = barW + 4; // 2px padding on each side

        for (int i = 0; i < 4; i++) {
            var piece = armor[i];
            if (piece == null || !piece.isEquipped()) continue;

            int colX = baseX + i * (pieceWidth + gap);

            // --- Item label ---
            if (cfg.showLabels) {
                String label = MendTracker.slotName(i);
                int labelWidth = font.width(label);
                extractor.text(font, label, colX + (pieceWidth - labelWidth) / 2, baseY, cfg.labelColor, cfg.armorTextShadow);
            }

            // Skip bar if not damaged and "show only when damaged" is on
            if (cfg.showBarOnlyWhenDamaged && piece.getDamagePercent() <= 0f) continue;

            // --- Durability bar ---
            int barY = baseY + 10;
            drawDurabilityBar(extractor, colX + (pieceWidth - barW) / 2, barY, barW, barH, piece, cfg);

            // --- Bottle count below bar ---
            if (cfg.showBottleCounts) {
                int bottleY = barY + barH + 2;
                String bottleText;
                int bottleColor;
                if (!piece.hasMending()) {
                    bottleText = "-";
                    bottleColor = 0x888888;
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
                extractor.text(font, bottleText, colX + (pieceWidth - bottleWidth) / 2, bottleY, bottleColor, cfg.armorTextShadow);
            }
        }
    }

    private void drawDurabilityBar(GuiGraphicsExtractor extractor, int x, int y, int barW, int barH, MendTracker.ArmorPiece piece, HudConfig cfg) {
        // Background
        extractor.fill(x, y, x + barW, y + barH, cfg.barBackgroundColor);

        // Fill
        float pct = piece.getDamagePercent();
        int fillW = (int) (barW * (1.0f - pct));
        if (fillW > 0) {
            int fillColor;
            float lowThresh = cfg.lowDurabilityThreshold / 100f;
            float medThresh = cfg.mediumDurabilityThreshold / 100f;
            if (pct > lowThresh) fillColor = COLOR_RED;
            else if (pct > medThresh) fillColor = COLOR_YELLOW;
            else fillColor = COLOR_GREEN;
            extractor.fill(x, y, x + fillW, y + barH, fillColor);
        }
    }
}