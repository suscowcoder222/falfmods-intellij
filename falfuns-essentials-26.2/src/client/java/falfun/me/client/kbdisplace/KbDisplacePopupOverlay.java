package falfun.me.client.kbdisplace;

import falfun.me.client.HudConfig;
import falfun.me.client.KbDisplaceHudWrapper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * KB Displace timing indicator — similar to jump reset mods.
 * Shows a persistent indicator when recently hit:
 * - Green ✓ + streak count for good hits
 * - Red ✗ (+offset) "N ticks" for bad hits
 * Fades over configurable duration.
 */
public class KbDisplacePopupOverlay implements HudElement {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("falfuns-essentials", "kb_displace_popup");

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, new KbDisplacePopupOverlay());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (KbDisplaceHudWrapper.POSITION.isHidden()) return;

        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        KbDisplaceTracker tracker = KbDisplaceTracker.INSTANCE;
        if (!tracker.isRecentlyHit()) return;

        Font font = client.font;
        int x = (int) KbDisplaceHudWrapper.POSITION.getX();
        int y = (int) KbDisplaceHudWrapper.POSITION.getY();

        long elapsed = System.currentTimeMillis() - tracker.getLastHitTime();
        int alpha = (int) (255 * Math.max(0, 1.0f - (float) elapsed / cfg.fadeDurationMs));
        if (alpha <= 4) return;

        int colorAlpha = (alpha << 24) & 0xFF000000;

        if (tracker.wasLastHitGood()) {
            if (!cfg.showOnGoodHit) return;
            String text = "✓ " + tracker.getHitStreak();
            int textColor = colorAlpha | (cfg.goodHitColor & 0x00FFFFFF);
            extractor.text(font, text, x, y, textColor, cfg.kbTextShadow);
        } else {
            String offset = cfg.showOffsetOnBadHit
                ? " (+" + tracker.getLastHitOffset() + ")"
                : "";
            String text = "✗" + offset + " " + tracker.getLastNTicks() + "t";
            int textColor = colorAlpha | (cfg.badHitColor & 0x00FFFFFF);
            extractor.text(font, text, x, y, textColor, cfg.kbTextShadow);
        }
    }
}