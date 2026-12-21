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
 * Clean Armor HUD — full implementation matching Clean Armor mod features.
 * Renders armor pieces, hand slots, durability bars, and text with
 * extensive customization options from HudConfig.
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

    private static final int COLOR_BG     = 0xFF333333;
    private static final int COLOR_TEXT   = 0xFFFFFFFF;

    private long warningStartTime = 0;

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new ArmorHudOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (POSITION.isHidden()) return;

        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.armorEnabled) return;

        // Hide in spectator
        if (cfg.hideInSpectator && client.player.isSpectator()) return;

        Font font = client.font;
        MendTracker.ArmorPiece[] armor = MendTracker.INSTANCE.getArmorData();

        float scale = cfg.hudScale;
        int baseX = (int) POSITION.getX();
        int baseY = (int) POSITION.getY();
        float rotation = cfg.rotationDeg;

        int boxSize = Math.max(8, (int) (16 * scale));
        int barH   = Math.max(2, (int) (cfg.barHeight * scale));
        int gap    = Math.max(1, (int) (cfg.slotSpacing * scale));
        int pad    = Math.max(1, (int) (cfg.slotPadding * scale));
        int barW   = Math.max(16, (int) (32 * scale));

        boolean horizontal = cfg.armorOrientation == 0;

        // Track which slots to show
        boolean[] showSlot = {
            cfg.showBoots,       // 0 = boots
            cfg.showLeggings,    // 1 = legs
            cfg.showChestplate,  // 2 = chest
            cfg.showHelmet       // 3 = helm
        };

        // Collect visible slots
        java.util.List<Integer> visibleSlots = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (showSlot[i]) visibleSlots.add(i);
        }
        if (cfg.showMainhand) visibleSlots.add(4);
        if (cfg.showOffhand) visibleSlots.add(5);

        // Draw background if enabled
        if (cfg.itemBackground) {
            int totalW = horizontal ? visibleSlots.size() * (barW + gap) - gap : barW + pad * 2;
            int totalH = horizontal ? boxSize + pad + barH + (cfg.durabilityMode < 3 ? 10 : 0) + pad
                                    : visibleSlots.size() * (boxSize + pad + barH + (cfg.durabilityMode < 3 ? 10 : 0) + gap) - gap;
            if (!horizontal) {
                totalW = barW + pad * 2;
                totalH = 0;
                for (int si = 0; si < visibleSlots.size(); si++) {
                    totalH += boxSize + pad + barH + 10 + gap;
                }
                totalH -= gap;
            }
            int bgColor = (COLOR_BG & 0x00FFFFFF) | ((int)(cfg.backgroundOpacity * 255) << 24);
            if (!cfg.vanillaStyle) {
                extractor.fill(baseX - pad, baseY - pad, baseX + totalW + pad, baseY + totalH + pad, bgColor);
            }
        }

        for (int vi = 0; vi < visibleSlots.size(); vi++) {
            int si = visibleSlots.get(vi);
            boolean isHand = si >= 4;
            int cx, cy;

            if (horizontal) {
                cx = baseX + vi * (barW + gap);
                cy = baseY;
            } else {
                cx = baseX;
                int yOff = 0;
                for (int j = 0; j < vi; j++) {
                    yOff += boxSize + pad + barH + 10 + gap;
                }
                cy = baseY + yOff;
            }

            // Get item data
            boolean equipped = false;
            String durText = "";
            float pct = 0f;
            int maxDmg = 0, curDmg = 0;

            if (isHand) {
                var stack = si == 4 ? client.player.getMainHandItem() : client.player.getOffhandItem();
                if (!stack.isEmpty()) {
                    equipped = true;
                    maxDmg = stack.getMaxDamage();
                    curDmg = stack.getDamageValue();
                    pct = maxDmg > 0 ? (float) curDmg / maxDmg : 0;
                    durText = si == 4 ? "Main" : "Off";
                }
            } else if (si < 4 && armor != null && armor[si] != null && armor[si].isEquipped()) {
                equipped = true;
                maxDmg = armor[si].maxDamage();
                curDmg = armor[si].currentDamage();
                pct = armor[si].getDamagePercent();
                durText = armor[si].itemName() != null ? armor[si].itemName() : "";
            }

            // --- Colored box (slot background) ---
            int boxColor = equipped ? (isHand ? 0xFFAAAAAA : SLOT_COLORS[si]) : 0x55FFFFFF;
            extractor.fill(cx, cy, cx + boxSize, cy + boxSize, boxColor);

            if (!equipped) continue;

            // Durability text
            int durDispMode = cfg.durabilityMode;
            String dispText = "";
            int textColor = COLOR_TEXT;

            if (durDispMode == 0) { // %
                dispText = (int)((1.0f - pct) * 100) + "%";
            } else if (durDispMode == 1) { // numeric (current)
                dispText = String.valueOf(maxDmg - curDmg);
            } else if (durDispMode == 2) { // ratio
                dispText = (maxDmg - curDmg) + "/" + maxDmg;
            }

            // Dynamic color thresholds
            int healthPct = (int)((1.0f - pct) * 100);
            if (healthPct <= cfg.lowDurabilityThreshold && healthPct <= cfg.mediumDurabilityThreshold) {
                textColor = cfg.lowDurabilityColor;
            } else if (healthPct <= cfg.mediumDurabilityThreshold) {
                textColor = cfg.mediumDurabilityColor;
            } else {
                textColor = cfg.highDurabilityColor;
            }

            // Low durability warning (blink)
            boolean showWarning = false;
            if (cfg.lowDuraWarning && healthPct <= cfg.warningThreshold) {
                long now = System.currentTimeMillis();
                if (warningStartTime == 0) warningStartTime = now;
                long elapsed = now - warningStartTime;
                long cycleMs = (long)(cfg.warningInterval * 1000f);
                if (cycleMs > 0 && (elapsed / cycleMs) % 2 == 0) {
                    showWarning = true;
                }
                if (elapsed > cycleMs * cfg.warningIterations * 2) {
                    warningStartTime = 0;
                }
            } else {
                warningStartTime = 0;
            }

            // --- Durability bar ---
            int barY = cy + boxSize + pad;
            if (cfg.showDurabilityBar && !(cfg.hideAtFullDurability && curDmg == 0)) {
                extractor.fill(cx, barY, cx + barW, barY + barH, cfg.barBackgroundColor);
                int fillW = (int) (barW * (1.0f - pct));
                if (fillW > 0) {
                    int barColor = cfg.highDurabilityColor;
                    if (healthPct <= cfg.lowDurabilityThreshold) barColor = cfg.lowDurabilityColor;
                    else if (healthPct <= cfg.mediumDurabilityThreshold) barColor = cfg.mediumDurabilityColor;
                    extractor.fill(cx, barY, cx + fillW, barY + barH, barColor);
                }
            }

            // --- Durability text ---
            if (durDispMode < 3 && !dispText.isEmpty()) {
                int textY = barY + barH + 1;
                int tx = cx + (barW - font.width(dispText)) / 2;
                int finalColor = showWarning ? 0xFFFF0000 : textColor;
                extractor.text(font, dispText, tx, textY, finalColor, true);
            }

            // --- Hand slot label ---
            if (isHand) {
                int labelY = barY + barH + (durDispMode < 3 ? 11 : 1);
                extractor.text(font, durText, cx + (barW - font.width(durText)) / 2, labelY, COLOR_TEXT, true);
            }
        }
    }
}