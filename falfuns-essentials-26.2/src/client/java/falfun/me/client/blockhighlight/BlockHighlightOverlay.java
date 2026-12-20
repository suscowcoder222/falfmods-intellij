package falfun.me.client.blockhighlight;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import falfun.me.client.HudConfig;
import net.fabricmc.fabric.api.client.rendering.v1.worldrender.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.worldrender.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Custom block highlight overlay rendered via WorldRenderEvents.BEFORE_BLOCK_OUTLINE.
 * Cancels the default vanilla outline and draws a configurable wireframe / fill
 * that follows the actual VoxelShape of the targeted block.
 */
public class BlockHighlightOverlay {

    public static void register() {
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(BlockHighlightOverlay::onBeforeBlockOutline);
    }

    private static boolean onBeforeBlockOutline(WorldRenderContext context) {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.blockHighlightEnabled) {
            return true; // fall through to vanilla
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return true;

        HitResult hitResult = mc.hitResult;
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) return true;

        BlockHitResult blockHit = (BlockHitResult) hitResult;
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = mc.level.getBlockState(pos);

        VoxelShape shape = state.getShape(mc.level, pos);
        if (shape.isEmpty()) return false; // no shape to draw, cancel default

        PoseStack poseStack = context.matrixStack();
        MultiBufferSource consumers = context.consumers();
        if (poseStack == null || consumers == null) return false;

        Camera camera = context.camera();
        double camX = camera.getPosition().x;
        double camY = camera.getPosition().y;
        double camZ = camera.getPosition().z;

        int color = cfg.blockHighlightColor;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        float alpha = cfg.blockHighlightOpacity / 100f;

        float lineWidth = cfg.blockHighlightWidth;
        HudConfig.BlockHighlightMode mode = cfg.blockHighlightMode;

        // Set line width for outline rendering
        RenderSystem.lineWidth(lineWidth);

        poseStack.pushPose();

        List<AABB> boxes = shape.toAabbs();

        for (AABB box : boxes) {
            double x1 = box.minX + pos.getX();
            double y1 = box.minY + pos.getY();
            double z1 = box.minZ + pos.getZ();
            double x2 = box.maxX + pos.getX();
            double y2 = box.maxY + pos.getY();
            double z2 = box.maxZ + pos.getZ();

            // Translate to camera-relative coordinates
            double rx1 = x1 - camX;
            double ry1 = y1 - camY;
            double rz1 = z1 - camZ;
            double rx2 = x2 - camX;
            double ry2 = y2 - camY;
            double rz2 = z2 - camZ;

            if (mode == HudConfig.BlockHighlightMode.OUTLINE || mode == HudConfig.BlockHighlightMode.BOTH) {
                VertexConsumer lineConsumer = consumers.getBuffer(RenderType.LINES);
                WorldRenderer.renderLineBox(poseStack, lineConsumer,
                        rx1, ry1, rz1, rx2, ry2, rz2,
                        r, g, b, alpha);
            }

            if (mode == HudConfig.BlockHighlightMode.FILLED || mode == HudConfig.BlockHighlightMode.BOTH) {
                VertexConsumer fillConsumer = consumers.getBuffer(RenderType.TRANSLUCENT);
                renderFilledBox(fillConsumer, poseStack.last().pose(),
                        (float) rx1, (float) ry1, (float) rz1,
                        (float) rx2, (float) ry2, (float) rz2,
                        r, g, b, alpha * 0.35f);
            }
        }

        poseStack.popPose();

        // Restore default line width
        RenderSystem.lineWidth(1f);

        return false; // cancel vanilla outline
    }

    /**
     * Renders a filled, translucent box using quads (all 6 faces).
     * Faces are wound counter-clockwise for correct culling with TRANSLUCENT.
     */
    private static void renderFilledBox(VertexConsumer consumer, Matrix4f matrix,
                                        float x1, float y1, float z1,
                                        float x2, float y2, float z2,
                                        float r, float g, float b, float a) {
        // Bottom face (y = y1, normal pointing down)
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a);

        // Top face (y = y2, normal pointing up)
        consumer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a);

        // North face (z = z1, normal pointing -z)
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a);

        // South face (z = z2, normal pointing +z)
        consumer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a);

        // West face (x = x1, normal pointing -x)
        consumer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);

        // East face (x = x2, normal pointing +x)
        consumer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a);
    }
}