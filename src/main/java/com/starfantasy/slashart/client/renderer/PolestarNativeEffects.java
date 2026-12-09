package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import java.io.IOException;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class PolestarNativeEffects extends RenderType {
    public static final int PANEL_COUNT = 12, ORBIT_TICKS = 240;
    private static final double PANEL_SCALE = 1.5, PANEL_TWIST = Math.toRadians(15);
    private static final float TAU = (float) (Math.PI * 2);
    private static ShaderInstance panelShader, sheathShader;
    private static final RenderType PANELS = material("polestar_orbit_panels", () -> panelShader);
    private static final RenderType SHEATH_GLOW = material("polestar_sheath_glow", () -> sheathShader);
    private static final float[] PANEL_VERTICES = panels();
    private static final float[] SHEATH_VERTICES = sheathGlow();

    private PolestarNativeEffects() {
        super("polestar_native_effects", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS,
                65536, false, false, () -> {}, () -> {});
    }

    private static RenderType material(String name, java.util.function.Supplier<ShaderInstance> shader) {
        return create(name, DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 65536, false, false,
                CompositeState.builder().setShaderState(new ShaderStateShard(shader)).setCullState(NO_CULL)
                        .setTransparencyState(new TransparencyStateShard("polestar_native_additive", () -> {
                            RenderSystem.enableBlend();
                            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                        }, () -> { RenderSystem.disableBlend(); RenderSystem.defaultBlendFunc(); }))
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }

    @Mod.EventBusSubscriber(modid = "starfantasy_slashblade", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class NativeShaders {
        @SubscribeEvent public static void registerNativeShaders(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), new ResourceLocation("star_fantasy", "polestar_orbit_panels"),
                    DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> panelShader = loaded);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), new ResourceLocation("star_fantasy", "polestar_sheath_glow"),
                    DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> sheathShader = loaded);
        }
    }

    public static boolean hasPanels(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade && "item.slashblade.everbright_polestar".equals(stack.getDescriptionId());
    }

    public static boolean hasSheathFlow(ItemStack stack) { return hasPanels(stack) || PolestarLightWings.isLightWings(stack); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(RenderOverrideEvent event) {
        if (StarFantasyShaderCompat.isRenderingShaderShadowPass()) return;
        String target = event.getTarget();
        boolean blade = panelShader != null && ("blade_luminous".equals(target) || "blade_damaged_luminous".equals(target)) && hasPanels(event.getStack());
        boolean sheath = sheathShader != null && "sheath_luminous".equals(target) && hasSheathFlow(event.getStack());
        if (!blade && !sheath) return;
        var mc = Minecraft.getInstance();
        float ticks = mc.level == null ? 0 : (mc.level.getGameTime() % 240000L) + mc.getFrameTime();
        var state = event.getStack().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) return;
        int color = state.getColorCode();
        PolestarEffectPass.render(event.getPoseStack(), event.getBuffer(), (p, b) -> draw(p, b, ticks, blade, color));
    }

    private static void draw(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, float ticks, boolean blade, int color) {
        pose.pushPose();
        try {
            if (blade) {
                pose.translate(-39.5, 3.7, -2.97216);
                pose.mulPose(Axis.XP.rotation((ticks % ORBIT_TICKS) * TAU / ORBIT_TICKS));
                var matrix = pose.last().pose(); var out = buffers.getBuffer(PANELS);
                for (int i = 0; i < PANEL_VERTICES.length; i += 5)
                    out.vertex(matrix, PANEL_VERTICES[i], PANEL_VERTICES[i + 1], PANEL_VERTICES[i + 2])
                            .color(color >> 16 & 255, color >> 8 & 255, color & 255, 255)
                            .uv(PANEL_VERTICES[i + 3], PANEL_VERTICES[i + 4]).endVertex();
            } else {
                var matrix = pose.last().pose(); var out = buffers.getBuffer(SHEATH_GLOW);
                for (int i = 0; i < SHEATH_VERTICES.length; i += 5)
                    out.vertex(matrix, SHEATH_VERTICES[i], SHEATH_VERTICES[i + 1], SHEATH_VERTICES[i + 2])
                            .color(255, 255, 255, 255).uv(SHEATH_VERTICES[i + 3], SHEATH_VERTICES[i + 4]).endVertex();
            }
        } finally { pose.popPose(); }
    }

    private static float[] sheathGlow() {
        float[][] profile = {
                {-289.5442F, 0, 0, 3.712F},
                {-281.5442F, 3F, 5.1F, 3.712F},
                {-252.416F, 6.5F, 6.6F, 3.712F},
                {-80.64F, 10F, 6.6F, 3.712F},
                {-47.36F, 11.5F, 8.2F, 3.712F},
                {-25.469F, 21.8F, 4.5F, 2.7353F},
                {-17.469F, 0, 0, 2.7353F}
        };
        float[] mesh = new float[4 * (profile.length - 1) * 4 * 5];
        int next = 0;
        for (int face = 0; face < 4; face++) for (int segment = 0; segment < profile.length - 1; segment++) for (int corner = 0; corner < 4; corner++) {
            float[] row = profile[segment + (corner == 1 || corner == 2 ? 1 : 0)];
            float v = corner >= 2 ? 1 : 0, across = v * 2 - 1;
            boolean broad = face < 2;
            float side = (face & 1) == 0 ? -1 : 1;
            mesh[next++] = row[0];
            mesh[next++] = row[3] + (broad ? across * row[1] : side * Math.max(0, row[1] - 2.6F));
            mesh[next++] = -2.97216F + (broad ? side * Math.max(0, row[2] - 1.6F) : across * row[2]);
            mesh[next++] = (row[0] + 281.5442F) / 256.0752F;
            mesh[next++] = v;
        }
        return mesh;
    }

    private static float[] panels() {
        float[] mesh = new float[PANEL_COUNT * 5 * 4 * 5];
        int next = 0;
        double tilt = Math.toRadians(-15), ca = Math.cos(tilt), sa = Math.sin(tilt);
        double ct = Math.cos(PANEL_TWIST), st = Math.sin(PANEL_TWIST);
        for (int p = 0; p < PANEL_COUNT; p++) {
            double a = p * Math.PI * 2 / PANEL_COUNT, ry = Math.cos(a), rz = Math.sin(a);
            double ny = rz * .125 * PANEL_SCALE, nz = -ry * .125 * PANEL_SCALE;
            for (int face = 0; face < 5; face++) for (int c = 0; c < 4; c++) {
                float u, v; double depth = 0;
                if (face == 0) {
                    u = c == 1 || c == 2 ? 1.13F : -.13F;
                    v = c >= 2 ? 1.5F : -.5F;
                } else {
                    int corner = ((face - 1) + (c == 1 || c == 2 ? 1 : 0)) % 4;
                    u = corner == 1 || corner == 2 ? 1 : 0;
                    v = corner >= 2 ? 1 : 0;
                    depth = c >= 2 ? 1 : -1;
                }
                double along = (u - .5) * 22.5 * PANEL_SCALE, across = (v - .5) * 5.8 * PANEL_SCALE;
                double radial = sa * along + ca * across;
                double y = ry * radial + ny * depth, z = rz * radial + nz * depth;
                mesh[next++] = (float) (-5 - ca * along + sa * across);
                mesh[next++] = (float) (ry * 20 + ct * y - st * z);
                mesh[next++] = (float) (rz * 20 + st * y + ct * z);
                mesh[next++] = u; mesh[next++] = v;
            }
        }
        return mesh;
    }
}
