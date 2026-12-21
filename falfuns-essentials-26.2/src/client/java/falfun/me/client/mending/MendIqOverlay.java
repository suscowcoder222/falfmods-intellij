package falfun.me.client.mending;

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
 * Mend IQ HUD overlay — matches the Disproven Mend IQ mod.
 * Shows per-piece bottle counts needed to fully mend each armor slot.
 * Color coded: white (≤5), yellow (>5), red (>10), green ✓ when full.
 */
public class MendIqOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "mend_iq");
    public static final HudPosition POSITION = new HudPosition(10, 90);

    private static final int[] SLOT_COLORS = {
        0xFFFF8888, // boots
        0xFF88FF88, // legs
        0xFF8888FF, // chest
        0xFFFF8888  // helm
    };

    private static final int COLOR_GREEN  = 0xFF55FF55;
    private static final int COLOR_YELLOW = 0xFFFFAA00;
    private static final int COLOR_RED    = 0xFFFF5555;
    private static final int COLOR_BG     = 0xFF333333;
    private static final int COLOR_WHITE  = 0xFFFFFFFF;
    private static final int COLOR_GRAY   = 0xFF888888;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new MendIqOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (POSITION.isHidden()) return;

        Font font = client.font;
        MendTracker.ArmorPiece[] armor = MendTracker.INSTANCE.getArmorData();

        float scale = HudConfig.INSTANCE != null ? HudConfig.INSTANCE.hudScale : 1.0f;
        int baseX = (int) POSITION.getX();
        int baseY = (int) POSITION.getY();

        int boxSize = Math.max(8, (int) (16 * scale));
        int barW   = Math.max(16, (int) (28 * scale));
        int barH   = Math.max(2, (int) (4 * scale));
        int gap    = Math.max(2, (int) (4 * scale));
        int pad    = Math.max(1, (int) (2 * scale));

        for (int i = 0; i < 4; i++) {
            int cx = baseX + i * (barW + gap);
            boolean equipped = armor[i] != null && armor[i].isEquipped();

            // --- Colored box (slot indicator) ---
            int bx = cx + (barW - boxSize) / 2;
            extractor.fill(bx, baseY, bx + boxSize, baseY + boxSize,
                equipped ? SLOT_COLORS[i] : COLOR_BG);

            if (!equipped) {
                // Show empty slot indicator
                String empty = "-";
                int ex = cx + (barW - font.width(empty)) / 2;
                extractor.text(font, empty, ex, baseY + boxSize + pad + barH + 1, COLOR_GRAY, true);
                continue;
            }

            // --- Durability bar ---
            int barY = baseY + boxSize + pad;
            extractor.fill(cx, barY, cx + barW, barY + barH, COLOR_BG);

            float pct = armor[i].getDamagePercent();
            int fillW = (int) (barW * (1.0f - pct));
            if (fillW > 0) {
                int barColor;
                if (pct > 0.7f)      barColor = COLOR_RED;
                else if (pct > 0.4f) barColor = COLOR_YELLOW;
                else                 barColor = COLOR_GREEN;
                extractor.fill(cx, barY, cx + fillW, barY + barH, barColor);
            }

            // --- Bottle count / status ---
            int textY = barY + barH + 1;

            if (armor[i].hasMending() && armor[i].currentDamage() == 0) {
                // Fully mended — green checkmark
                String check = "\u2713";
                int tx = cx + (barW - font.width(check)) / 2;
                extractor.text(font, check, tx, textY, COLOR_GREEN, true);
            } else if (!armor[i].hasMending()) {
                // No Mending enchantment — show dash
                String noMend = "-";
                int tx = cx + (barW - font.width(noMend)) / 2;
                extractor.text(font, noMend, tx, textY, COLOR_GRAY, true);
            } else {
                int bottles = armor[i].bottlesNeeded();
                String text = String.valueOf(bottles);
                int textColor;
                if (bottles == 0) {
                    textColor = COLOR_WHITE;
                } else if (bottles <= 5) {
                    textColor = COLOR_WHITE;
                } else if (bottles <= 10) {
                    textColor = COLOR_YELLOW;
                } else {
                    textColor = COLOR_RED;
                }
                int tx = cx + (barW - font.width(text)) / 2;
                extractor.text(font, text, tx, textY, textColor, true);
            }
        }
    }
}