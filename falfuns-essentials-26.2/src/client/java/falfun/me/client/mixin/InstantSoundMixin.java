package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Instant Lunge Sound — plays attack sound immediately on client when attacking,
 * without waiting for server confirmation. Helps with high-ping PvP.
 */
@Mixin(MultiPlayerGameMode.class)
public class InstantSoundMixin {

    @Inject(
        method = "attack",
        at = @At("HEAD")
    )
    private void onAttack(Entity target, CallbackInfo ci) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;
        if (!cfg.instantLungeSound) return;

        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        // Play attack sound immediately on client
        var soundManager = Minecraft.getInstance().getSoundManager();
        soundManager.play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_STRONG, 1.0f));
    }
}