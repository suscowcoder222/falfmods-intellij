package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Smooth Spear Lunge & Mace Swing — smooths the attack animation
 * for tridents (spear lunge) and maces (mace swing).
 */
@Mixin(LocalPlayer.class)
public class SmoothAttackMixin {

    private float smoothAttackStrength = 1.0f;

    @Inject(
        method = "getAttackStrengthScale",
        at = @At("RETURN"),
        cancellable = true
    )
    private void onAttackStrength(float tickDelta, CallbackInfoReturnable<Float> cir) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        var player = Minecraft.getInstance().player;
        if (player == null) return;

        var held = player.getMainHandItem();
        boolean shouldSmooth = false;

        if (held.is(Items.TRIDENT) && cfg.smoothSpearLunge) shouldSmooth = true;
        if (held.is(Items.MACE) && cfg.smoothMaceSwing) shouldSmooth = true;

        if (!shouldSmooth) {
            smoothAttackStrength = cir.getReturnValue();
            return;
        }

        float raw = cir.getReturnValue();
        // Smooth the attack strength using exponential moving average
        float factor = 0.25f; // Lower = smoother
        smoothAttackStrength = smoothAttackStrength * (1 - factor) + raw * factor;
        cir.setReturnValue(smoothAttackStrength);
    }
}