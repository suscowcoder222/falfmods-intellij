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
 * CleanArmor-style fully customizable armor HUD overlay.
 * Supports horizontal and vertical orientation with 18+ config options
 * read from {@link HudConfig}. All visual aspects — colors, sizes, spacing,
 * labels, durability bars, bottle counts — are configurable.
 */
public class ArmorHudOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "armor_hud");

    private static final int COLOR_GREEN  = 0xFF55FF55;
    private static final int COLOR_YELLOW = 0xFFFFAA00;
    private static final int COLOR_RED    = 0xFFFF5555;

    private static final String[] SLOT_LABELS = { "Boots", "Legs", "Chest", "Helm" };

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

        float scale = cfg.hudScale;
        int baseX = (int) ArmorHudWrapper.POSITION.getX();
        int baseY = (int) ArmorHudWrapper.POSITION.getY();

        if (cfg.orientation == HudConfig.Orientation.VERTICAL) {
            renderVertical(extractor, font, armor, baseX, baseY, scale, cfg);
        } else {
            renderHorizontal(extractor, font, armor, baseX, baseY, scale, cfg);
        }
    }

    // ========== HORIZONTAL LAYOUT ==========

    private void renderHorizontal(GuiGraphicsExtractor extractor, Font font, MendTracker.ArmorPiece[] armor,
                                  int baseX, int baseY, float scale, HudConfig cfg) {
        int barW  = (int) (cfg.barWidth * scale);
        int barH  = (int) (cfg.barHeight * scale);
        int gap   = (int) (cfg.pieceGap * scale);
        int fontH = font.lineHeight;

        // Uniform column width: widest content (bar or label or item name)
        int colContentW = barW;
        if (cfg.showLabels) {
            for (String lbl : SLOT_LABELS) {
                int lw = font.width(lbl);
                if (lw > colContentW) colContentW = lw;
            }
        }
        if (cfg.showItemNames) {
            for (int i = 0; i < 4; i++) {
                var p = armor[i];
                if (p != null && p.isEquipped()) {
                    int nw = font.width(p.itemName());
                    if (nw > colContentW) colContentW = nw;
                }
            }
        }
        int colWidth = colContentW + 4;

        int y = baseY;

        // --- Row 1: Slot labels ---
        if (cfg.showLabels) {
            for (int i = 0; i < 4; i++) {
                if (skipSlot(armor[i], cfg)) continue;
                int cx = baseX + i * (colWidth + gap);
                String lbl = SLOT_LABELS[i];
                int lx = cx + (colWidth - font.width(lbl)) / 2;
                extractor.text(font, lbl, lx, y, cfg.labelColor, cfg.armorTextShadow);
            }
            y += fontH + 2;
        }

        // --- Row 2: Item names ---
        if (cfg.showItemNames) {
            for (int i = 0; i < 4; i++) {
                if (skipSlot(armor[i], cfg)) continue;
                int cx = baseX + i * (colWidth + gap);
                String name = (armor[i] != null && armor[i].isEquipped()) ? armor[i].itemName() : "";
                int nx = cx + (colWidth - font.width(name)) / 2;
                extractor.text(font, name, nx, y, cfg.labelColor, cfg.armorTextShadow);
            }
            y += fontH + 2;
        }

        // --- Row 3: Durability bars ---
        if (cfg.showDurabilityBar) {
            for (int i = 0; i < 4; i++) {
                if (skipSlot(armor[i], cfg)) continue;
                int cx = baseX + i * (colWidth + gap);
                int bx = cx + (colWidth - barW) / 2;

                if (armor[i] == null || !armor[i].isEquipped()) {
                    // Empty slot background
                    extractor.fill(bx, y, bx + barW, y + barH, cfg.barBackgroundColor);
                } else if (cfg.showBarOnlyWhenDamaged && armor[i].getDamagePercent() <= 0f) {
                    // Skip bar — item pristine
                } else {
                    drawDurabilityBar(extractor, bx, y, barW, barH, armor[i], cfg);
                }
            }
            y += barH + 2;
        }

        // --- Row 4: Durability numbers / percentage ---
        boolean showDurText = cfg.showDurabilityNumbers || cfg.showDurabilityPercent;
        if (showDurText) {
            for (int i = 0; i < 4; i++) {
                if (skipSlot(armor[i], cfg)) continue;
                int cx = baseX + i * (colWidth + gap);
                String text = durabilityText(armor[i], cfg);
                if (text.isEmpty()) continue;
                int tx = cx + (colWidth - font.width(text)) / 2;
                int color = armor[i] != null && armor[i].isEquipped()
                    ? getDurabilityTextColor(armor[i], cfg) : cfg.labelColor;
                extractor.text(font, text, tx, y, color, cfg.armorTextShadow);
            }
            y += fontH + 2;
        }

        // --- Row 5: Bottle counts ---
        if (cfg.showBottleCounts) {
            for (int i = 0; i < 4; i++) {
                if (skipSlot(armor[i], cfg)) continue;
                int cx = baseX + i * (colWidth + gap);
                BottleInfo bi = bottleInfo(armor[i]);
                int bx = cx + (colWidth - font.width(bi.text)) / 2;
                extractor.text(font, bi.text, bx, y, bi.color, cfg.armorTextShadow);
            }
        }
    }

    // ========== VERTICAL LAYOUT ==========

    private void renderVertical(GuiGraphicsExtractor extractor, Font font, MendTracker.ArmorPiece[] armor,
                                int baseX, int baseY, float scale, HudConfig cfg) {
        int barW  = (int) (cfg.barWidth * scale);
        int barH  = (int) (cfg.barHeight * scale);
        int gap   = (int) (cfg.pieceGap * scale);
        int fontH = font.lineHeight;

        // Widest label for alignment
        int maxLabelW = 0;
        for (String lbl : SLOT_LABELS) {
            int lw = font.width(lbl);
            if (lw > maxLabelW) maxLabelW = lw;
        }

        int rowHeight = Math.max(fontH, barH) + 2;

        for (int i = 0; i < 4; i++) {
            if (skipSlot(armor[i], cfg)) continue;

            boolean equipped = armor[i] != null && armor[i].isEquipped();
            int ry = baseY + i * (rowHeight + gap);
            int cx = baseX;

            // --- Label ---
            if (cfg.showLabels) {
                extractor.text(font, SLOT_LABELS[i], cx, ry, cfg.labelColor, cfg.armorTextShadow);
            }
            cx += maxLabelW + 4;

            // --- Durability bar ---
            if (cfg.showDurabilityBar) {
                boolean skipBar = cfg.showBarOnlyWhenDamaged && equipped && armor[i].getDamagePercent() <= 0f;
                if (!skipBar) {
                    if (!equipped) {
                        extractor.fill(cx, ry, cx + barW, ry + barH, cfg.barBackgroundColor);
                    } else {
                        drawDurabilityBar(extractor, cx, ry, barW, barH, armor[i], cfg);
                    }
                }
                cx += barW + 4;
            }

            // --- Durability text ---
            boolean showDurText = cfg.showDurabilityNumbers || cfg.showDurabilityPercent;
            if (showDurText && equipped) {
                String text = durabilityText(armor[i], cfg);
                if (!text.isEmpty()) {
                    int color = getDurabilityTextColor(armor[i], cfg);
                    extractor.text(font, text, cx, ry, color, cfg.armorTextShadow);
                    cx += font.width(text) + 4;
                }
            }

            // --- Bottle count ---
            if (cfg.showBottleCounts) {
                BottleInfo bi = bottleInfo(armor[i]);
                extractor.text(font, bi.text, cx, ry, bi.color, cfg.armorTextShadow);
            }
        }
    }

    // ========== SHARED HELPERS ==========

    private void drawDurabilityBar(GuiGraphicsExtractor extractor, int x, int y, int barW, int barH,
                                    MendTracker.ArmorPiece piece, HudConfig cfg) {
        // Background
        extractor.fill(x, y, x + barW, y + barH, cfg.barBackgroundColor);

        // Fill
        float pct = piece.getDamagePercent();
        int fillW = (int) (barW * (1.0f - pct));
        if (fillW > 0) {
            int fillColor;
            if (cfg.barColorMode == HudConfig.BarColorMode.CUSTOM) {
                fillColor = cfg.customBarColor;
            } else {
                float lowThresh = cfg.lowDurabilityThreshold / 100f;
                float medThresh = cfg.mediumDurabilityThreshold / 100f;
                if (pct > lowThresh)      fillColor = COLOR_RED;
                else if (pct > medThresh) fillColor = COLOR_YELLOW;
                else                      fillColor = COLOR_GREEN;
            }
            extractor.fill(x, y, x + fillW, y + barH, fillColor);
        }
    }

    private int getDurabilityTextColor(MendTracker.ArmorPiece piece, HudConfig cfg) {
        if (cfg.barColorMode == HudConfig.BarColorMode.CUSTOM) {
            return cfg.customBarColor;
        }
        float pct = piece.getDamagePercent();
        float lowThresh = cfg.lowDurabilityThreshold / 100f;
        float medThresh = cfg.mediumDurabilityThreshold / 100f;
        if (pct > lowThresh)      return COLOR_RED;
        else if (pct > medThresh) return COLOR_YELLOW;
        else                      return COLOR_GREEN;
    }

    private String durabilityText(MendTracker.ArmorPiece piece, HudConfig cfg) {
        if (piece == null || !piece.isEquipped()) return "";
        StringBuilder sb = new StringBuilder();
        if (cfg.showDurabilityNumbers) {
            int cur = piece.maxDamage() - piece.currentDamage();
            sb.append(cur).append('/').append(piece.maxDamage());
        }
        if (cfg.showDurabilityPercent) {
            if (!sb.isEmpty()) sb.append(' ');
            int pct = Math.round((1f - piece.getDamagePercent()) * 100f);
            sb.append(pct).append('%');
        }
        return sb.toString();
    }

    private record BottleInfo(String text, int color) {}

    private BottleInfo bottleInfo(MendTracker.ArmorPiece piece) {
        if (piece == null || !piece.isEquipped()) {
            return new BottleInfo("-", 0xFF888888);
        }
        if (!piece.hasMending()) {
            return new BottleInfo("-", 0xFF888888);
        }
        if (piece.bottlesNeeded() > 0) {
            int color = piece.bottlesNeeded() > 5 ? COLOR_RED
                      : piece.bottlesNeeded() > 2 ? COLOR_YELLOW
                      : COLOR_GREEN;
            return new BottleInfo(String.valueOf(piece.bottlesNeeded()), color);
        }
        return new BottleInfo("\u2714", COLOR_GREEN);
    }

    /**
     * Returns true if this slot should be completely skipped (not rendered).
     * When showEmptySlots is enabled, only truly null pieces are skipped.
     */
    private boolean skipSlot(MendTracker.ArmorPiece piece, HudConfig cfg) {
        if (cfg.showEmptySlots) return false;
        return piece == null || !piece.isEquipped();
    }
}