package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DefierThornWater extends RenderType {
    private static final int SEGMENTS = 64;
    private static final float TAU = (float) (Math.PI * 2);
    private static final RenderType FLOW = create("defier_thorn_water_helix", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 131072, false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER).setCullState(NO_CULL)
                    .setTransparencyState(new TransparencyStateShard("defier_water_additive", () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                    }, () -> {
                        RenderSystem.disableBlend(); RenderSystem.defaultBlendFunc();
                    }))
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private DefierThornWater() {
        super("defier_water", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                131072, false, true, () -> {}, () -> {});
    }

    public static void render(PoseStack pose, MultiBufferSource buffers, float cycle) {
        var vertices = buffers.getBuffer(FLOW);
        var matrix = pose.last().pose();
        for (int strand = 0; strand < 2; strand++) {
            Ring previous = ring(0, cycle, strand);
            for (int segment = 1; segment <= SEGMENTS; segment++) {
                Ring next = ring(segment / (float) SEGMENTS, cycle, strand);
                tube(vertices, matrix, previous, next, 6, 1F, 0.16F, 45, 174, 255);
                tube(vertices, matrix, previous, next, 4, 0.32F, 0.52F, 171, 247, 255);
                previous = next;
            }
        }
    }

    private static Ring ring(float t, float cycle, int strand) {
        var center = center(t, cycle, strand);
        var tangent = center(Math.min(1F, t + .001F), cycle, strand)
                .sub(center(Math.max(0F, t - .001F), cycle, strand)).normalize();
        float angle = TAU * (2.25F * t - cycle) + strand * (float) Math.PI;
        var radial = new Vector3f(0, (float) Math.cos(angle), (float) Math.sin(angle));
        radial.fma(-radial.dot(tangent), tangent).normalize();
        var binormal = new Vector3f(tangent).cross(radial).normalize();
        float pulse = .5F + .5F * (float) Math.cos(TAU * (t - cycle));
        float envelope = (float) Math.pow(Math.max(0, Math.sin(Math.PI * t)), .65);
        float width = (.3F + 1.6F * envelope) * (.84F + .16F * pulse);
        float fade = smooth(Math.min(t / .07F, (1F - t) / .09F));
        return new Ring(center, radial, binormal, width, fade * (.6F + .4F * pulse));
    }

    private static Vector3f center(float t, float cycle, int strand) {
        float angle = TAU * (2.25F * t - cycle) + strand * (float) Math.PI;
        float radiusY = 1.1F + 9.4F * (float) Math.pow(t, .62);
        float radiusZ = 1.0F + 6.0F * (float) Math.pow(t, .85);
        return new Vector3f(-246.8F + 217.3F * t,
                3.7F + radiusY * (float) Math.cos(angle), -2.97F + radiusZ * (float) Math.sin(angle));
    }

    private static float smooth(float v) {
        v = Math.max(0F, Math.min(1F, v));
        return v * v * (3F - 2F * v);
    }

    private static void tube(VertexConsumer out, Matrix4f matrix, Ring a, Ring b, int sides,
                             float radius, float alpha, int red, int green, int blue) {
        for (int side = 0; side < sides; side++) {
            float p = TAU * side / sides, q = TAU * (side + 1) / sides;
            vertex(out, matrix, a, p, radius, alpha, red, green, blue);
            vertex(out, matrix, b, p, radius, alpha, red, green, blue);
            vertex(out, matrix, b, q, radius, alpha, red, green, blue);
            vertex(out, matrix, a, q, radius, alpha, red, green, blue);
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, Ring ring, float angle,
                               float radius, float alpha, int red, int green, int blue) {
        float u = (float) Math.cos(angle) * ring.width * radius;
        float v = (float) Math.sin(angle) * ring.width * radius;
        out.vertex(matrix, ring.center.x + ring.radial.x * u + ring.binormal.x * v,
                        ring.center.y + ring.radial.y * u + ring.binormal.y * v,
                        ring.center.z + ring.radial.z * u + ring.binormal.z * v)
                .color(red, green, blue, Math.round(255 * alpha * ring.opacity)).endVertex();
    }

    private record Ring(Vector3f center, Vector3f radial, Vector3f binormal, float width, float opacity) {}
}
