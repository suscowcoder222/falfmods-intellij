package falfun.me.client.mixin;

import falfun.me.client.kbdisplace.KbDisplaceTracker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Detects when the player attacks an entity to track KB displacement timing.
 */
@Mixin(MultiPlayerGameMode.class)
public class AttackDetectMixin {

    @Inject(
        method = "attack",
        at = @At("HEAD")
    )
    private void onAttack(Player player, Entity target, CallbackInfo ci) {
        KbDisplaceTracker.INSTANCE.onAttack();
    }
}
