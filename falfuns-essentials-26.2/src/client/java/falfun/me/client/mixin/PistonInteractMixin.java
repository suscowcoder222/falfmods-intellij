package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts right-click on pistons in creative mode when Power Mode is enabled.
 * Toggles the EXTENDED state of the piston block.
 */
@Mixin(MultiPlayerGameMode.class)
public class PistonInteractMixin {

    @Inject(
            method = "useItemOn",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onUseItemOn(Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> ci) {
        HudConfig config = HudConfig.INSTANCE;
        if (config == null || !config.powerModeEnabled) return;
        if (!player.getAbilities().instabuild) return;

        BlockPos pos = hitResult.getBlockPos();
        Level level = player.level();
        BlockState state = level.getBlockState(pos);

        if (!state.is(Blocks.PISTON) && !state.is(Blocks.STICKY_PISTON)) return;

        // Toggle the EXTENDED property
        boolean currentExtended = state.getValue(PistonBaseBlock.EXTENDED);
        BlockState newState = state.setValue(PistonBaseBlock.EXTENDED, !currentExtended);
        level.setBlock(pos, newState, 3);

        ci.setReturnValue(InteractionResult.SUCCESS);
    }
}