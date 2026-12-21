package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class NoBreakParticlesMixin {

    @Inject(
        method = "addDestroyBlockEffect",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onDestroyEffect(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (HudConfig.INSTANCE != null && HudConfig.INSTANCE.noBreakParticles) {
            ci.cancel();
        }
    }
}