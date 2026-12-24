package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Smooth Spear Equip — smooths the first-person equip animation when switching to a spear/mace/axe.
 * Uses a configurable smoothing factor applied to the equip progress.
 */
@Mixin(ItemInHandRenderer.class)
public class SmoothEquipMixin {
    @Shadow private float mainHandHeight;
    @Shadow private float offHandHeight;

    private float smoothMainHand = 0f;
    private float smoothOffHand = 0f;

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void onTick(CallbackInfo ci) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        boolean shouldSmooth = cfg.smoothSpearEquip || cfg.smoothMaceEquip || cfg.smoothAxeEquip;
        if (!shouldSmooth) {
            smoothMainHand = mainHandHeight;
            smoothOffHand = offHandHeight;
            return;
        }

        // Check if holding a relevant weapon
        LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) return;

        var held = player.getMainHandItem();
        boolean isRelevant = false;
        if (held.is(Items.TRIDENT) && cfg.smoothSpearEquip) isRelevant = true;
        if (held.is(Items.MACE) && cfg.smoothMaceEquip) isRelevant = true;
        if (held.is(Items.NETHERITE_AXE) && cfg.smoothAxeEquip) isRelevant = true;

        if (isRelevant) {
            // Smooth the equip height using exponential moving average
            float factor = 0.3f; // Smoothing factor (lower = smoother)
            smoothMainHand = smoothMainHand * (1 - factor) + mainHandHeight * factor;
            smoothOffHand = smoothOffHand * (1 - factor) + offHandHeight * factor;
            mainHandHeight = smoothMainHand;
            offHandHeight = smoothOffHand;
        } else {
            smoothMainHand = mainHandHeight;
            smoothOffHand = offHandHeight;
        }
    }
}