package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Auto Top Slab: when looking at the bottom of a block, places the slab in the top half.
 */
@Mixin(BlockItem.class)
public class AutoTopSlabMixin {

    @Inject(
        method = "updatePlacementContext",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onUpdatePlacement(BlockPos pos, Level level, BlockState state, Direction direction, ItemStack stack, CallbackInfoReturnable<BlockState> cir) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.autoTopSlab) return;

        Block block = state.getBlock();
        if (block instanceof SlabBlock && direction == Direction.DOWN) {
            // Place slab in top half
            cir.setReturnValue(state.setValue(SlabBlock.TYPE, SlabType.TOP));
        }
    }
}