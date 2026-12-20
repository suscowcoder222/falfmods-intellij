package falfun.me.client.armor;

import falfun.me.client.HudConfig;
import falfun.me.client.HudPosition;
import falfun.me.client.mending.MendTracker;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * CleanArmor-style armor HUD overlay.
 * Renders a compact row of 4 armor pieces (boots → helmet):
 * - Colored 16x16 box per slot (armor-type tint)
 * - Durability bar (green → yellow → red) below each box
 * - Numerical durability text below each bar
 * No labels, no item names, no bottle counts.
 */
public class ArmorHudOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "armor_hud");
    public static final HudPosition POSITION = new HudPosition(10, 10);

    // Slot colors — CleanArmor-style armor-type tints (boots, legs, chest, helm)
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
    private static final int COLOR_TEXT   = 0xFFFFFFFF;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new ArmorHudOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (POSITION.isHidden()) return;

        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        Font font = client.font;
        MendTracker.ArmorPiece[] armor = MendTracker.INSTANCE.getArmorData();

        float scale = cfg.hudScale;
        int baseX = (int) POSITION.getX();
        int baseY = (int) POSITION.getY();

        int boxSize = Math.max(8, (int) (16 * scale));
        int barW   = Math.max(16, (int) (32 * scale));
        int barH   = Math.max(2, (int) (4 * scale));
        int gap    = Math.max(2, (int) (4 * scale));
        int pad    = Math.max(1, (int) (2 * scale));

        for (int i = 0; i < 4; i++) {
            int cx = baseX + i * (barW + gap);
            boolean equipped = armor[i] != null && armor[i].isEquipped();

            // --- Colored box (armor icon area) ---
            int bx = cx + (barW - boxSize) / 2;
            extractor.fill(bx, baseY, bx + boxSize, baseY + boxSize,
                equipped ? SLOT_COLORS[i] : COLOR_BG);

            if (!equipped) continue;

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

            // --- Numerical durability ---
            String text = (armor[i].maxDamage() - armor[i].currentDamage())
                + "/" + armor[i].maxDamage();
            int tx = cx + (barW - font.width(text)) / 2;
            int textY = barY + barH + 1;
            extractor.text(font, text, tx, textY, COLOR_TEXT, true);
        }
    }
}