package com.starfantasy.slashart.client.renderer;

import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class DefierThornRenderer {
    private static final ResourceLocation MODEL = new ResourceLocation("slashblade", "model/defier_thorn.obj");
    private static final ResourceLocation TEXTURE = new ResourceLocation("slashblade", "model/defier_thorn.png");
    private DefierThornRenderer() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void renderEffects(RenderOverrideEvent event) {
        String target = event.getTarget();
        if (!("sheath_luminous".equals(target) || "blade_luminous".equals(target)
                || "item_blade_luminous".equals(target)) || !TEXTURE.equals(event.getTexture())
                || event.getModel() != BladeModelManager.getInstance().getModel(MODEL)) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float ticks = (mc.level.getGameTime() % 320L) + mc.getFrameTime();
        float angle = ticks * 6.75F;
        float phase = ticks * (float)Math.PI / 40;
        var pose = event.getPoseStack(); var buffers = event.getBuffer();
        switch (target) {
            case "blade_luminous" -> DefierThornOrb.renderRing(pose, buffers, phase);
            case "sheath_luminous" -> {
                DefierThornWater.render(pose, buffers, ((mc.level.getGameTime() % 80L) + mc.getFrameTime()) / 80F);
                DefierThornOrb.render(pose, buffers, angle);
            }
            case "item_blade_luminous" -> {
                pose.pushPose();
                try {
                    pose.translate(0, 0, 2);
                    pose.mulPose(Axis.ZP.rotationDegrees(225));
                    pose.scale(0.5914617600086802F, 0.5914617600086802F, 0.2661577920039061F);
                    pose.translate(98.454555, -3.7, 2.97);
                    DefierThornOrb.renderRing(pose, buffers, phase);
                    DefierThornOrb.render(pose, buffers, angle);
                } finally { pose.popPose(); }
            }
        }
    }
}
