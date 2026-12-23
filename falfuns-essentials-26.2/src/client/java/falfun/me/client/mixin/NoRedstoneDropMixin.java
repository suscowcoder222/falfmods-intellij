package falfun.me.client.mixin;

import falfun.me.client.HudConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * Prevents redstone components from dropping items when broken.
 * Useful for redstone testing to avoid clutter.
 */
@Mixin(Block.class)
public class NoRedstoneDropMixin {

    private static final Set<Block> REDSTONE_BLOCKS = Set.of(
        Blocks.REDSTONE_WIRE,
        Blocks.REPEATER,
        Blocks.COMPARATOR,
        Blocks.LEVER,
        Blocks.STONE_BUTTON,
        Blocks.OAK_BUTTON,
        Blocks.SPRUCE_BUTTON,
        Blocks.BIRCH_BUTTON,
        Blocks.JUNGLE_BUTTON,
        Blocks.ACACIA_BUTTON,
        Blocks.DARK_OAK_BUTTON,
        Blocks.CHERRY_BUTTON,
        Blocks.MANGROVE_BUTTON,
        Blocks.BAMBOO_BUTTON,
        Blocks.CRIMSON_BUTTON,
        Blocks.WARPED_BUTTON,
        Blocks.REDSTONE_TORCH,
        Blocks.REDSTONE_BLOCK,
        Blocks.REDSTONE_LAMP,
        Blocks.TARGET,
        Blocks.OBSERVER,
        Blocks.PISTON,
        Blocks.STICKY_PISTON,
        Blocks.DISPENSER,
        Blocks.DROPPER,
        Blocks.DAYLIGHT_DETECTOR,
        Blocks.TRIPWIRE_HOOK,
        Blocks.TRIPWIRE,
        Blocks.SCULK_SENSOR,
        Blocks.CALIBRATED_SCULK_SENSOR
    );

    @Inject(
        method = "dropResources",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void onDropResources(BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.noRedstoneDrops) return;

        if (REDSTONE_BLOCKS.contains(state.getBlock())) {
            ci.cancel();
        }
    }
}