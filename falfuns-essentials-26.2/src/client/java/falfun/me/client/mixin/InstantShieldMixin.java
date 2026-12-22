package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Instant Shield Disable — when hitting a shield-blocking entity with an axe,
 * immediately play shield-break feedback on the client without waiting for server.
 */
@Mixin(MultiPlayerGameMode.class)
public class InstantShieldMixin {

    @Inject(
        method = "attack",
        at = @At("HEAD")
    )
    private void onAttack(Entity target, CallbackInfo ci) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        var player = Minecraft.getInstance().player;
        if (player == null || target == null) return;

        var held = player.getMainHandItem();
        boolean isAxe = held.getItem() instanceof AxeItem;

        if (isAxe && target instanceof LivingEntity living && living.isBlocking()) {
            // Instant shield disable sound
            if (cfg.instantShieldDisable || cfg.instantShieldMaceSounds) {
                var soundManager = Minecraft.getInstance().getSoundManager();
                soundManager.play(SimpleSoundInstance.forUI(SoundEvents.SHIELD_BREAK, 1.0f));
            }
        }
    }
}