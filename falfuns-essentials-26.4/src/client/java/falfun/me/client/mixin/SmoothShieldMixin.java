package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Smooth Shield Disable — when a shield is disabled by an axe hit,
 * smoothly transition the blocking animation instead of snapping instantly.
 */
@Mixin(LivingEntity.class)
public class SmoothShieldMixin {
    private long shieldDisableTime = 0;
    private boolean wasBlocking = false;

    @Inject(
        method = "isBlocking",
        at = @At("RETURN"),
        cancellable = true
    )
    private void onIsBlocking(CallbackInfoReturnable<Boolean> cir) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.smoothShieldDisable) return;

        boolean currentlyBlocking = cir.getReturnValue();

        // Detect transition from blocking to not blocking
        if (wasBlocking && !currentlyBlocking) {
            shieldDisableTime = System.currentTimeMillis();
        }

        wasBlocking = currentlyBlocking;

        // If we were recently disabled, keep reporting as blocking briefly
        if (!currentlyBlocking && shieldDisableTime > 0) {
            long elapsed = System.currentTimeMillis() - shieldDisableTime;
            // Smooth transition over 500ms
            if (elapsed < 500) {
                cir.setReturnValue(true);
            } else {
                shieldDisableTime = 0;
            }
        }
    }
}