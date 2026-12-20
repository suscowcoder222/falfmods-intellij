package falfun.me.client.blockhighlight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import falfun.me.client.HudConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockHighlightOverlay {
    public static void register() {
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outlineState) -> {
            HudConfig config = HudConfig.INSTANCE;
            if (config == null || !config.blockHighlightEnabled) return true;

            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return true;

            HitResult hit = mc.hitResult;
            if (hit == null || hit.getType() != HitResult.Type.BLOCK) return true;

            BlockHitResult blockHit = (BlockHitResult) hit;
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = mc.level.getBlockState(pos);
            if (state.isAir()) return false;

            VoxelShape shape = state.getShape(mc.level, pos);
            if (shape.isEmpty()) return false;

            PoseStack poseStack = context.matrixStack();
            poseStack.pushPose();
            poseStack.translate(pos.getX() - context.camera().getPosition().x,
                pos.getY() - context.camera().getPosition().y,
                pos.getZ() - context.camera().getPosition().z);

            int color = config.blockHighlightColor;
            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            float a = config.blockHighlightOpacity / 100f;
            int mode = config.blockHighlightMode;

            if (mode == 1 || mode == 2) {
                VertexConsumer filled = outlineState.consumers().getBuffer(RenderType.translucent());
                LevelRenderer.renderShape(poseStack, filled, shape, 0, 0, 0, r, g, b, a * 0.5f);
            }

            if (mode == 0 || mode == 2) {
                VertexConsumer lines = outlineState.consumers().getBuffer(RenderType.lines());
                shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    LevelRenderer.renderLineBox(poseStack, lines,
                        (float) minX, (float) minY, (float) minZ,
                        (float) maxX, (float) maxY, (float) maxZ,
                        r, g, b, a)
                );
            }

            poseStack.popPose();
            return false;
        });
    }
}