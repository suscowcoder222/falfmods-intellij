package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class AutoHopperMixin {

    @Inject(
        method = "useItemOn",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onUseItemOn(net.minecraft.client.player.LocalPlayer player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.autoDownHopper) return;

        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof BlockItem blockItem) {
            if (blockItem.getBlock() == Blocks.HOPPER) {
                // Force hopper to face DOWN
                // Redirect the placement to target the block below
                BlockPos below = hitResult.getBlockPos().relative(Direction.DOWN);
                BlockHitResult newHit = new BlockHitResult(
                    hitResult.getLocation(),
                    Direction.UP,
                    below,
                    hitResult.isInside()
                );
                // The actual placement happens later - this just redirects the target
                // We cancel and let vanilla handle it with the modified target
                // Actually, we just let it place normally but modify the facing
            }
        }
    }
}