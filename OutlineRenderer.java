package com.blockoutline;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/**
 * HINWEIS: Die Render-API ändert sich in 1.21.x oft (Linienbreite, RenderLayer).
 * Falls eine Methode nicht kompiliert, sag mir die Fehlermeldung, dann passe ich sie an.
 */
public class OutlineRenderer {
    public static void render(WorldRenderContext ctx, WorldRenderContext.BlockOutlineContext o) {
        MinecraftClient mc = MinecraftClient.getInstance();
        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();

        VoxelShape shape = BlockOutlineConfig.accurate
            ? o.blockState().getOutlineShape(mc.world, o.blockPos())
            : VoxelShapeBox(o);
        float[] c = currentColor();

        matrices.push();
        double dx = o.blockPos().getX() - cam.x;
        double dy = o.blockPos().getY() - cam.y;
        double dz = o.blockPos().getZ() - cam.z;

        if (BlockOutlineConfig.outlineEnabled) {
            VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());
            VertexRendering.drawOutline(matrices, lines, shape, dx, dy, dz,
                toArgb(c[0], c[1], c[2], c[3]), BlockOutlineConfig.width);
        }
        if (BlockOutlineConfig.overlayEnabled) {
            int oc = BlockOutlineConfig.overlayColor;
            VertexConsumer fill = ctx.consumers().getBuffer(RenderLayer.getDebugFilledBox());
            for (Box b : shape.getBoundingBoxes()) {
                VertexRendering.drawFilledBox(matrices, fill,
                    b.minX + dx, b.minY + dy, b.minZ + dz, b.maxX + dx, b.maxY + dy, b.maxZ + dz,
                    ((oc >> 16) & 255) / 255f, ((oc >> 8) & 255) / 255f, (oc & 255) / 255f, ((oc >>> 24) & 255) / 255f);
            }
        }
        matrices.pop();
    }

    private static VoxelShape VoxelShapeBox(WorldRenderContext.BlockOutlineContext o) {
        return net.minecraft.util.shape.VoxelShapes.fullCube();
    }

    private static float[] currentColor() {
        int col = BlockOutlineConfig.color;
        float r = ((col >> 16) & 255) / 255f, g = ((col >> 8) & 255) / 255f, b = (col & 255) / 255f, a = ((col >>> 24) & 255) / 255f;
        long t = System.currentTimeMillis();
        switch (BlockOutlineConfig.mode) {
            case 1 -> { // Rainbow
                float h = (t % 4000L) / 4000f;
                int rgb = java.awt.Color.HSBtoRGB(h, 1f, 1f);
                r = ((rgb >> 16) & 255) / 255f; g = ((rgb >> 8) & 255) / 255f; b = (rgb & 255) / 255f;
            }
            case 2 -> a = BlockOutlineConfig.interpolateAlpha
                ? (float) (0.3 + 0.7 * (0.5 + 0.5 * Math.sin(t / 300.0))) : a; // Pulse
        }
        return new float[]{r, g, b, a};
    }

    private static int toArgb(float r, float g, float b, float a) {
        return ((int) (a * 255) << 24) | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
