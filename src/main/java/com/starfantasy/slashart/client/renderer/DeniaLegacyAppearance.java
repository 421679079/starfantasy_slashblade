package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class DeniaLegacyAppearance {
    private static final ResourceLocation SANGE = asset("named/sange/sange.obj");
    private static final ResourceLocation DENIA = asset("named/denia/denia.obj");
    private static final ResourceLocation FIVE_MODEL = asset("named/denia/denia_5.obj");
    private static final ResourceLocation FIVE = asset("named/denia/denia_5.png");
    private static final ResourceLocation EX_MODEL = asset("named/denia/denia_5_ex.obj");
    private static final ResourceLocation EX = asset("named/denia/denia_5_ex.png");
    private static final ResourceLocation RETIRED_EX_TEXTURE = asset("named/denia/denia_4_ex.png");
    private static final ResourceLocation OLD_FOUR = asset("denia_4.png");
    private static final ResourceLocation FOUR = asset("named/denia/denia_4.png");
    private static final Map<ResourceLocation, ResourceLocation> INVENTORY_ICONS = Map.of(
            FOUR, asset("named/denia/denia_4_icon.png"),
            EX, asset("named/denia/denia_5_ex_icon.png"),
            FIVE, asset("named/denia/denia_5_icon.png"));
    private static final Map<ResourceLocation, ResourceLocation> RESTORED = Map.of(
            asset("named/denia/denia_1.png"), asset("denia_1.png"),
            asset("named/denia/denia_2.png"), asset("denia_2.png"),
            asset("named/denia/denia_3.png"), asset("denia_3.png"),
            RETIRED_EX_TEXTURE, asset("denia_4_ex.png"));

    private DeniaLegacyAppearance() {}

    private static ResourceLocation asset(String path) {
        return new ResourceLocation("slashblade", "model/" + path);
    }

    @SubscribeEvent
    public static void worldPass(net.minecraftforge.client.event.RenderLevelStageEvent event) {
        DeniaRibbonModel.worldPass(event);
        DeniaFiveSparkles.renderWorld(event);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void renderExistingBlade(RenderOverrideEvent event) {
        var texture = event.getTexture();
        if (texture == null) return;
        var models = BladeModelManager.getInstance();
        var restored = RESTORED.get(texture);
        if (restored != null && (RETIRED_EX_TEXTURE.equals(texture) || event.getModel() == models.getModel(DENIA))) {
            event.setModel(models.getModel(SANGE));
            event.setTexture(restored);
            return;
        }
        if (OLD_FOUR.equals(texture) && event.getModel() == models.getModel(SANGE)) {
            event.setModel(models.getModel(DENIA));
            event.setTexture(FOUR);
        }
        var icon = INVENTORY_ICONS.get(event.getTexture());
        if (icon == null) return;
        boolean five = FIVE.equals(event.getTexture());
        boolean ex = EX.equals(event.getTexture());
        var expectedModel = models.getModel(ex ? EX_MODEL : five ? FIVE_MODEL : DENIA);
        if (five && event.getModel() == models.getModel(DENIA)) event.setModel(expectedModel);
        if (event.getModel() != expectedModel) return;
        String target = event.getTarget();
        boolean orthographic = Math.abs(RenderSystem.getProjectionMatrix().m33()) > 0.5F;
        if ((five || ex) && !orthographic && ("blade_luminous".equals(target) || "blade_damaged_luminous".equals(target))) {
            DeniaFiveSparkles.render(event, "blade_damaged_luminous".equals(target), ex);
        }
        switch (target) {
            case "item_blade", "item_bladens", "item_damaged" -> {
                if (orthographic) {
                    event.setTarget("inventory_icon");
                    event.setTexture(icon);
                    event.setGetRenderType(DeniaInventoryMaterial::get);
                    event.setEnableEffect(false);
                }
            }
            case "sheath_luminous", "handle_luminous", "blade_luminous", "blade_damaged_luminous" -> {
                if (ex && !orthographic) event.setModel(DeniaRibbonModel.forStack(event.getStack(), expectedModel, true));
            }
            case "blade", "blade_damaged", "handle", "sheath" -> {
                if (!orthographic) event.setModel(DeniaRibbonModel.forStack(event.getStack(), event.getModel(), ex));
            }
        }
    }
}
