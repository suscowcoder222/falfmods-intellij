package falfun.me.client.blockhighlight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import falfun.me.client.HudConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockHighlightOverlay {
    public static void register() {
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outlineContext) -> {
            HudConfig config = HudConfig.INSTANCE;
            if (!config.blockHighlightEnabled) return true;

            HitResult hitResult = outlineContext.blockHitResult();
            if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) return false;

            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = context.world().getBlockState(pos);

            if (state.isAir()) return false;

            VoxelShape shape = state.getShape(context.world(), pos);
            if (shape.isEmpty()) return false;

            Camera camera = context.camera();
            double camX = camera.getPosition().x;
            double camY = camera.getPosition().y;
            double camZ = camera.getPosition().z;

            PoseStack poseStack = context.matrixStack();
            poseStack.pushPose();
            poseStack.translate(pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ);

            int color = config.blockHighlightColor;
            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            float a = config.blockHighlightOpacity;

            String mode = config.blockHighlightMode;

            if (mode.equals("filled") || mode.equals("both")) {
                VertexConsumer filledConsumer = context.consumers().getBuffer(RenderType.translucent());
                LevelRenderer.renderShape(poseStack, filledConsumer, shape, 0, 0, 0, r, g, b, a * 0.5f);
            }

            if (mode.equals("outline") || mode.equals("both")) {
                VertexConsumer lineConsumer = context.consumers().getBuffer(RenderType.lines());
                shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    LevelRenderer.renderLineBox(poseStack, lineConsumer,
                        minX, minY, minZ, maxX, maxY, maxZ,
                        r, g, b, a)
                );
            }

            poseStack.popPose();

            return false;
        });
    }
}