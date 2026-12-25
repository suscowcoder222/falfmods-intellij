package falfun.me.client.signbanner;

import falfun.me.client.HudConfig;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashSet;
import java.util.Set;

/**
 * Sign &amp; Banner Hitbox Shading + Block Highlight Exclusion.
 *
 * Uses Fabric level render events to:
 * 1. Cancel the default block outline for signs and banners (BeforeBlockOutline)
 * 2. Render a translucent filled cuboid over every visible sign and banner (EndMain)
 */
public class SignBannerHitbox {

    private static final Set<Class<?>> SIGN_BANNER_CLASSES = new HashSet<>();
    private static boolean registered = false;

    static {
        SIGN_BANNER_CLASSES.add(SignBlock.class);
        SIGN_BANNER_CLASSES.add(WallSignBlock.class);
        SIGN_BANNER_CLASSES.add(BannerBlock.class);
        SIGN_BANNER_CLASSES.add(WallBannerBlock.class);
    }

    /** Call once during client init. */
    public static void register() {
        if (registered) return;
        registered = true;

        // --- Block Highlight Exclusion ---
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(
            (LevelRenderEvents.BeforeBlockOutline) (context, outlineState) -> {
                HudConfig cfg = HudConfig.INSTANCE;
                if (cfg == null) return true;
                if (!cfg.signBannerEnabled) return true;

                BlockPos pos = outlineState.pos();
                if (pos == null) return true;
                Minecraft mc = Minecraft.getInstance();
                if (mc.level == null) return true;

                BlockState state = mc.level.getBlockState(pos);
                Block block = state.getBlock();

                if (isSignOrBanner(block)) {
                    // Cancel the default block outline so the model-fit highlight doesn't show
                    return false;
                }
                return true;
            }
        );

        // --- Always-On Hitbox Shading ---
        LevelRenderEvents.END_MAIN.register(
            (LevelRenderEvents.EndMain) context -> {
                HudConfig cfg = HudConfig.INSTANCE;
                if (cfg == null) return;
                if (!cfg.signBannerEnabled) return;
                if (!cfg.signBannerShowSigns && !cfg.signBannerShowBanners) return;

                Minecraft mc = Minecraft.getInstance();
                if (mc.level == null || mc.player == null) return;

                // Only render within a reasonable radius of the player
                BlockPos playerPos = mc.player.blockPosition();
                int radius = 32;

                int shadeColor = cfg.signBannerColor;
                // Ensure some alpha so it's translucent
                if ((shadeColor & 0xFF000000) == 0) {
                    shadeColor = shadeColor | 0x44000000;
                }

                // Check blocks in a cube around the player
                for (int dx = -radius; dx <= radius; dx += 1) {
                    for (int dz = -radius; dz <= radius; dz += 1) {
                        // Only check every few Y levels to reduce cost — signs/banners are mostly at eye level ±4
                        int minY = Math.max(mc.level.getMinY(), playerPos.getY() - 4);
                        int maxY = Math.min(mc.level.getMaxY(), playerPos.getY() + 4);
                        for (int dy = minY; dy <= maxY; dy++) {
                            BlockPos checkPos = new BlockPos(playerPos.getX() + dx, dy, playerPos.getZ() + dz);
                            BlockState state = mc.level.getBlockState(checkPos);
                            Block block = state.getBlock();

                            boolean isSign = cfg.signBannerShowSigns && isSign(block);
                            boolean isBanner = cfg.signBannerShowBanners && isBanner(block);
                            if (!isSign && !isBanner) continue;

                            // Get the block's shape and render a cuboid around it
                            VoxelShape shape = state.getShape(mc.level, checkPos);
                            if (shape == null || shape.isEmpty()) {
                                // Fallback to full block if shape is empty
                                AABB aabb = new AABB(checkPos);
                                Gizmos.cuboid(aabb, GizmoStyle.fill(shadeColor));
                            } else {
                                AABB aabb = shape.bounds().move(checkPos);
                                Gizmos.cuboid(aabb, GizmoStyle.fill(shadeColor));
                            }
                        }
                    }
                }
            }
        );
    }

    private static boolean isSignOrBanner(Block block) {
        return isSign(block) || isBanner(block);
    }

    private static boolean isSign(Block block) {
        return block instanceof SignBlock || block instanceof WallSignBlock;
    }

    private static boolean isBanner(Block block) {
        return block instanceof BannerBlock || block instanceof WallBannerBlock;
    }
}