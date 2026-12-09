package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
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
public final class PolestarLightWings extends RenderType {
    public static final float SIZE = 1.4F, GLOW_STRENGTH = 2F;
    public static final ResourceLocation TEXTURE = new ResourceLocation("star_fantasy", "textures/effect/everbright_polestar/light_wing.png");
    private static final ResourceLocation SHADER = new ResourceLocation("star_fantasy", "polestar_light_wings");
    private static ShaderInstance shader;
    private static final RenderType GLOW = create("polestar_light_wings", DefaultVertexFormat.POSITION_COLOR_TEX,
            VertexFormat.Mode.QUADS, 1024, false, true, CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> shader))
                    .setTextureState(new TextureStateShard(TEXTURE, true, false)).setCullState(NO_CULL)
                    .setTransparencyState(new TransparencyStateShard("polestar_wings_additive", () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                    }, () -> { RenderSystem.disableBlend(); RenderSystem.defaultBlendFunc(); }))
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private PolestarLightWings() {
        super("polestar_wings", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS,
                1024, false, true, () -> {}, () -> {});
    }

    @Mod.EventBusSubscriber(modid = "starfantasy_slashblade", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Shaders {
        @SubscribeEvent public static void register(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> {
                shader = loaded;
                shader.safeGetUniform("GlowStrength").set(GLOW_STRENGTH);
            });
        }
    }

    public static boolean isLightWings(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade
                && "item.slashblade.everbright_polestar_light_wings".equals(stack.getDescriptionId());
    }

    public static float flapRadians(float ticks) {
        return (float) (Math.toRadians(15) * (1 + .5 * (1 - Math.cos(ticks * (Math.PI * 2 / 40)))));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(RenderOverrideEvent event) {
        if (shader == null || StarFantasyShaderCompat.isRenderingShaderShadowPass()
                || !("blade_luminous".equals(event.getTarget()) || "blade_damaged_luminous".equals(event.getTarget()))
                || !isLightWings(event.getStack())) return;
        var state = event.getStack().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) return;
        int color = state.getColorCode();
        var mc = Minecraft.getInstance();
        float angle = flapRadians(mc.level == null ? 0 : (mc.level.getGameTime() % 40L) + mc.getFrameTime());
        PolestarEffectPass.render(event.getPoseStack(), event.getBuffer(), (p, b) -> draw(p, b, color, angle));
    }

    private static void draw(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int color, float angle) {
        float sin = (float) Math.sin(angle), cos = (float) Math.cos(angle);
        pose.pushPose();
        try {
            pose.translate(-39.5, 3.7, -2.97216);
            pose.scale(SIZE, SIZE, SIZE);
            var out = buffers.getBuffer(GLOW);
            var matrix = pose.last().pose();
            final float low = -.1F, high = 1.1F;
            for (int side : new int[]{-1, 1}) for (int corner = 0; corner < 4; corner++) {
                float u = corner == 1 || corner == 2 ? high : low;
                float v = corner >= 2 ? high : low;
                float span = (u - .08F) * 62;
                out.vertex(matrix, (.5F - v) * 72, side * span * cos, 1 + span * sin)
                        .color(color >> 16 & 255, color >> 8 & 255, color & 255, 255).uv(u, v).endVertex();
            }
        } finally { pose.popPose(); }
    }
}
