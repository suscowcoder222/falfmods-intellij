package falfun.me.client.mending;

import falfun.me.client.HudPosition;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Mend IQ HUD overlay.
 * Renders a horizontal row of 4 armor pieces (boots → helmet):
 * - Colored 16x16 box per slot (armor-type tint)
 * - Durability bar (green → yellow → red) below each box
 * - Bottle count number below each bar
 * Matches the Disproven Mend IQ mod visual style.
 */
public class MendIqOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "mend_iq");
    public static final HudPosition POSITION = new HudPosition(10, 90);

    // Slot colors — same tints as ArmorHud (boots, legs, chest, helm)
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

    // Layout constants (fixed, compact)
    private static final int BOX_SIZE = 16;
    private static final int BAR_W = 28;
    private static final int BAR_H = 4;
    private static final int GAP   = 4;
    private static final int PAD   = 2;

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

        int baseX = (int) POSITION.getX();
        int baseY = (int) POSITION.getY();

        for (int i = 0; i < 4; i++) {
            int cx = baseX + i * (BAR_W + GAP);
            boolean equipped = armor[i] != null && armor[i].isEquipped();

            // --- Colored box (slot indicator) ---
            int bx = cx + (BAR_W - BOX_SIZE) / 2;
            extractor.fill(bx, baseY, bx + BOX_SIZE, baseY + BOX_SIZE,
                equipped ? SLOT_COLORS[i] : COLOR_BG);

            if (!equipped) continue;

            // --- Durability bar ---
            int barY = baseY + BOX_SIZE + PAD;
            extractor.fill(cx, barY, cx + BAR_W, barY + BAR_H, COLOR_BG);

            float pct = armor[i].getDamagePercent();
            int fillW = (int) (BAR_W * (1.0f - pct));
            if (fillW > 0) {
                int barColor;
                if (pct > 0.7f)      barColor = COLOR_RED;
                else if (pct > 0.4f) barColor = COLOR_YELLOW;
                else                 barColor = COLOR_GREEN;
                extractor.fill(cx, barY, cx + fillW, barY + BAR_H, barColor);
            }

            // --- Bottle count / checkmark ---
            int textY = barY + BAR_H + 1;

            if (armor[i].hasMending() && armor[i].currentDamage() == 0) {
                // Fully mended — green checkmark
                String check = "\u2713";
                int tx = cx + (BAR_W - font.width(check)) / 2;
                extractor.text(font, check, tx, textY, COLOR_GREEN, true);
            } else {
                int bottles = armor[i].bottlesNeeded();
                String text = String.valueOf(bottles);
                int textColor;
                if (bottles == 0) {
                    textColor = COLOR_WHITE; // no mending or undamaged
                } else if (bottles <= 5) {
                    textColor = COLOR_WHITE;
                } else if (bottles <= 10) {
                    textColor = COLOR_YELLOW;
                } else {
                    textColor = COLOR_RED;
                }
                int tx = cx + (BAR_W - font.width(text)) / 2;
                extractor.text(font, text, tx, textY, textColor, true);
            }
        }
    }
}