package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DefierThornOrb extends RenderType {
    private static final RenderType GLASS = create("defier_orb_glass", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 4096, false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL).setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final RenderType GLOW = create("defier_orb_glow", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 16384, false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER).setCullState(NO_CULL)
                    .setTransparencyState(new TransparencyStateShard("defier_orb_additive", () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                    }, () -> { RenderSystem.disableBlend(); RenderSystem.defaultBlendFunc(); }))
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));
    private static final int[][] FACES = {{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};

    private DefierThornOrb() {
        super("defier_orb", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                16384, false, true, () -> {}, () -> {});
    }

    public static void render(PoseStack pose, MultiBufferSource buffers, float angle) {
        pose.pushPose();
        try {
            pose.translate(44.41342263321416, 3.7, -2.97);
            Matrix4f haloMatrix = new Matrix4f(pose.last().pose());
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            pose.mulPose(Axis.XP.rotationDegrees(angle * .5F));
            for (int cube = 0; cube < 2; cube++) {
                pose.pushPose();
                if (cube == 0) pose.mulPose(Axis.ZP.rotationDegrees(45));
                else { pose.mulPose(Axis.YP.rotationDegrees(45)); pose.mulPose(Axis.XP.rotationDegrees(45)); }
                cube(buffers.getBuffer(GLASS), pose.last().pose(), 3.2F, 44, 198, 255, 42);
                pose.popPose();
            }
            var glow = buffers.getBuffer(GLOW);
            for (int cube = 0; cube < 2; cube++) {
                pose.pushPose();
                if (cube == 0) pose.mulPose(Axis.ZP.rotationDegrees(45));
                else { pose.mulPose(Axis.YP.rotationDegrees(45)); pose.mulPose(Axis.XP.rotationDegrees(45)); }
                cube(glow, pose.last().pose(), 3.21F, 50, 211, 255, 28);
                cube(glow, pose.last().pose(), 1.35F, 185, 250, 255, 110);
                pose.popPose();
            }
            halo(glow, haloMatrix);
        } finally { pose.popPose(); }
    }

    private static void cube(VertexConsumer out, Matrix4f matrix, float radius, int r, int g, int b, int alpha) {
        for (int[] face : FACES) for (int corner : face)
            out.vertex(matrix, (corner & 1) == 0 ? -radius : radius,
                            (corner & 2) == 0 ? -radius : radius, (corner & 4) == 0 ? -radius : radius)
                    .color(r, g, b, alpha).endVertex();
    }

    public static void renderRing(PoseStack pose, MultiBufferSource buffers, float phase) {
        pose.pushPose();
        try {
            pose.translate(37.5, 3.7, -2.97);
            var out = buffers.getBuffer(GLOW);
            var matrix = pose.last().pose();
            for (int layer = 0; layer < 4; layer++) {
                for (int i = 0; i < 64; i++) for (int corner = 0; corner < 4; corner++) {
                    float angle = (float)((i + (corner >= 2 ? 1 : 0)) * Math.PI / 32);
                    boolean edge = corner == 0 || corner == 3;
                    float x, radius;
                    if (layer < 2) {
                        x = (edge ? -1 : 1) * (layer == 0 ? 2.6F : 2F);
                        radius = layer == 0 ? 12.55F : 12.5F;
                    } else {
                        x = layer == 2 ? -2F : 2F;
                        radius = 12.5F + (edge ? -.16F : .16F);
                    }
                    float pulse = .75F + .25F * (float)Math.cos(angle - phase);
                    out.vertex(matrix, x, radius * (float)Math.cos(angle), radius * (float)Math.sin(angle))
                            .color(layer < 2 ? 48 : 170, layer < 2 ? 200 : 245, 255,
                                    Math.round((layer == 0 ? 18 : layer == 1 ? 66 : 170) * pulse)).endVertex();
                }
            }
        } finally { pose.popPose(); }
    }

    private static void halo(VertexConsumer out, Matrix4f matrix) {
        var inverse = new Matrix4f(matrix).invert();
        var right = inverse.transformDirection(new Vector3f(1,0,0)).normalize();
        var up = inverse.transformDirection(new Vector3f(0,1,0)).normalize();
        float[] radii = {0, 2.8F, 5.2F, 9F};
        int[] opacity = {75, 46, 15, 0};
        for (int ring = 0; ring < radii.length - 1; ring++) for (int sector = 0; sector < 32; sector++) {
            float a = (float) (sector * Math.PI / 16), b = (float) ((sector + 1) * Math.PI / 16);
            haloVertex(out, matrix, right, up, radii[ring], a, opacity[ring]);
            haloVertex(out, matrix, right, up, radii[ring+1], a, opacity[ring+1]);
            haloVertex(out, matrix, right, up, radii[ring+1], b, opacity[ring+1]);
            haloVertex(out, matrix, right, up, radii[ring], b, opacity[ring]);
        }
    }

    private static void haloVertex(VertexConsumer out, Matrix4f matrix, Vector3f right, Vector3f up,
                                   float radius, float angle, int alpha) {
        var point = new Vector3f(right).mul((float)Math.cos(angle) * radius)
                .fma((float)Math.sin(angle) * radius, up);
        out.vertex(matrix, point.x, point.y, point.z).color(68, 210, 255, alpha).endVertex();
    }
}
