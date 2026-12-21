package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Toggles piston extension in creative mode when Power Mode is enabled.
 */
@Mixin(MultiPlayerGameMode.class)
public class PistonInteractMixin {

    @Inject(
        method = "useItemOn",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onUseItemOn(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> ci) {
        if (!HudConfig.INSTANCE.powerModeEnabled) return;
        if (!player.getAbilities().instabuild) return;

        BlockPos pos = hitResult.getBlockPos();
        BlockState state = player.level().getBlockState(pos);

        if (state.is(Blocks.PISTON) || state.is(Blocks.STICKY_PISTON)) {
            BlockState newState = state.cycle(PistonBaseBlock.EXTENDED);
            player.level().setBlock(pos, newState, 3);
            ci.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}