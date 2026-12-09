package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.art.CrossDriveArt;
import com.starfantasy.slashart.art.XDriveExArt;
import com.starfantasy.slashart.art.HeavenfallArt;
import com.starfantasy.slashart.art.HeavenfallSuperArt;
import com.starfantasy.slashart.art.SakuraEndArt;
import com.starfantasy.slashart.art.SectorSlashDriveArt;
import com.starfantasy.slashart.art.SwordAttackArt;
import java.util.function.Consumer;
import java.util.function.Function;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.init.DefaultResources;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CSAComboRegistry {
    private static final int SAKURA_END_LEFT_START = 1816;
    private static final int SAKURA_END_LEFT_END = 1859;
    private static final int SAKURA_END_RIGHT_START = 204;
    private static final int SAKURA_END_RIGHT_END = 218;
    private static final int SAKURA_END_FINISH2_START = 281;
    private static final int SAKURA_END_FINISH2_END = 314;
    public static final DeferredRegister<ComboState> COMBO_STATES = DeferredRegister.create((ResourceKey)ComboState.REGISTRY_KEY, (String)"star_fantasy");
    static { com.starfantasy.slashart.mechanic.CinematicArtMotion.register(COMBO_STATES); }
    public static final RegistryObject<ComboState> X_DRIVE = COMBO_STATES.register("x_drive", () -> ComboState.Builder.newInstance().startAndEnd(1600, 1659).priority(50).motionLoc(DefaultResources.ExMotionLocation).next((Function)ComboState.TimeoutNext.buildFromFrame((int)15, entity -> SlashBlade.prefix((String)"none"))).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(3, CrossDriveArt::spawnXDrive).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> X_DRIVE_FINAL = COMBO_STATES.register("x_drive_final", () -> ComboState.Builder.newInstance().startAndEnd(1600, 1659).priority(50).motionLoc(DefaultResources.ExMotionLocation).next((Function)ComboState.TimeoutNext.buildFromFrame((int)15, entity -> SlashBlade.prefix((String)"none"))).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(3, CrossDriveArt::spawnXDriveFinal).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> ONE_DRIVE = COMBO_STATES.register("one_drive", () -> ComboState.Builder.newInstance().startAndEnd(1600, 1659).priority(50).motionLoc(DefaultResources.ExMotionLocation).next((Function)ComboState.TimeoutNext.buildFromFrame((int)15, entity -> SlashBlade.prefix((String)"none"))).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(3, CrossDriveArt::spawnOneDrive).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> CURTAIN_COLLAPSE = COMBO_STATES.register("curtain_collapse",
            () -> ComboState.Builder.newInstance().startAndEnd(400, 419).priority(0).motionLoc(DefaultResources.ExMotionLocation)
                    .clickAction(com.starfantasy.slashart.art.FinalArt::releaseBlackHole)
                    .next(user -> SlashBlade.prefix("none")).nextOfTimeout(user -> SlashBlade.prefix("none")).build());
    public static final RegistryObject<ComboState> X_DRIVE_FINAL_SUPER_ENTRY = COMBO_STATES.register("x_drive_final_super_entry", () -> ComboState.Builder.newInstance()
            .startAndEnd(1600,1659).priority(50).motionLoc(DefaultResources.ExMotionLocation)
            .clickAction(CrossDriveArt::beginFinalSuper).next(entity -> SlashBlade.prefix("none")).nextOfTimeout(entity -> SlashBlade.prefix("none")).build());
    public static final RegistryObject<ComboState> X_DRIVE_EX_COMBO_B = COMBO_STATES.register("x_drive_ex_combo_b", () -> ComboState.Builder.newInstance().startAndEnd(700, 720).priority(50).clickAction(XDriveExArt::begin).next(entity -> SlashBlade.prefix("none")).nextOfTimeout(entity -> SlashBlade.prefix("none")).build());
    public static final RegistryObject<ComboState> SECTOR_SLASH_DRIVE_VERTICAL = COMBO_STATES.register("sector_slash_drive_vertical", () -> ComboState.Builder.newInstance().startAndEnd(1600, 1659).priority(50).motionLoc(DefaultResources.ExMotionLocation).next((Function)ComboState.TimeoutNext.buildFromFrame((int)15, entity -> CSAComboRegistry.id("sector_slash_drive_vertical_end"))).nextOfTimeout(entity -> CSAComboRegistry.id("sector_slash_drive_vertical_end")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(2, SectorSlashDriveArt::spawnSectorSlashDrive).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> SECTOR_SLASH_DRIVE_VERTICAL_END = COMBO_STATES.register("sector_slash_drive_vertical_end", () -> ComboState.Builder.newInstance().startAndEnd(1659, 1693).priority(50).motionLoc(DefaultResources.ExMotionLocation).next(entity -> SlashBlade.prefix((String)"none")).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction(ComboState.TimeLineTickAction.getBuilder().put(0, AttackManager::playQuickSheathSoundAction).build()).build());
    public static final RegistryObject<ComboState> SECTOR_SLASH_DRIVE_HORIZONTAL = COMBO_STATES.register("sector_slash_drive_horizontal", () -> ComboState.Builder.newInstance().startAndEnd(400, 459).priority(50).motionLoc(DefaultResources.ExMotionLocation).next((Function)ComboState.TimeoutNext.buildFromFrame((int)15, entity -> CSAComboRegistry.id("sector_slash_drive_horizontal_end"))).nextOfTimeout(entity -> CSAComboRegistry.id("sector_slash_drive_horizontal_end")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(2, SectorSlashDriveArt::spawnSectorSlashDrive).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> SECTOR_SLASH_DRIVE_HORIZONTAL_END = COMBO_STATES.register("sector_slash_drive_horizontal_end", () -> ComboState.Builder.newInstance().startAndEnd(459, 488).priority(50).motionLoc(DefaultResources.ExMotionLocation).next(entity -> SlashBlade.prefix((String)"none")).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction(ComboState.TimeLineTickAction.getBuilder().put(0, AttackManager::playQuickSheathSoundAction).build()).build());
    public static final RegistryObject<ComboState> CIRCLE_SLASH_STAGE_1 = COMBO_STATES.register("circle_slash_stage_1", () -> ComboState.Builder.newInstance().startAndEnd(725, 743).priority(50).next(entity -> CSAComboRegistry.id("circle_slash_stage_2")).nextOfTimeout(entity -> CSAComboRegistry.id("circle_slash_stage_2")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(4, entity -> UserPoseOverrider.setRot((Entity)entity, (float)72.0f, (boolean)true)).put(5, entity -> UserPoseOverrider.setRot((Entity)entity, (float)72.0f, (boolean)true)).put(6, entity -> UserPoseOverrider.setRot((Entity)entity, (float)72.0f, (boolean)true)).put(7, entity -> UserPoseOverrider.setRot((Entity)entity, (float)72.0f, (boolean)true)).put(8, entity -> UserPoseOverrider.setRot((Entity)entity, (float)72.0f, (boolean)true)).put(9, entity -> UserPoseOverrider.setRot((Entity)entity, (float)72.0f, (boolean)true)).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> CIRCLE_SLASH_STAGE_2 = COMBO_STATES.register("circle_slash_stage_2", () -> ComboState.Builder.newInstance().startAndEnd(743, 764).priority(100).next(entity -> CSAComboRegistry.id("circle_slash_stage_3")).nextOfTimeout(entity -> CSAComboRegistry.id("circle_slash_stage_3")).build());
    public static final RegistryObject<ComboState> CIRCLE_SLASH_STAGE_3 = COMBO_STATES.register("circle_slash_stage_3", () -> ComboState.Builder.newInstance().startAndEnd(764, 787).priority(100).next(entity -> SlashBlade.prefix((String)"none")).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).build());
    public static final RegistryObject<ComboState> SAKURA_START_STAGE_1 = COMBO_STATES.register("sakura_start_stage_1", () -> CSAComboRegistry.buildSakuraStage(1, 10, 4, CSAComboRegistry.id("sakura_start_stage_2"), SakuraEndArt::spawnSakuraStartLeft));
    public static final RegistryObject<ComboState> SAKURA_START_STAGE_2 = COMBO_STATES.register("sakura_start_stage_2", () -> CSAComboRegistry.buildSakuraStage(100, 115, 4, (LivingEntity entity) -> SakuraEndArt.isSakuraStartSuper(entity) ? CSAComboRegistry.id("sakura_start_stage_3") : SlashBlade.prefix((String)"none"), SakuraEndArt::spawnSakuraStartRight));
    public static final RegistryObject<ComboState> SAKURA_START_STAGE_3 = COMBO_STATES.register("sakura_start_stage_3", () -> CSAComboRegistry.buildSakuraStage(400, 459, 4, SlashBlade.prefix((String)"none"), SakuraEndArt::spawnSakuraStartAlf));
    public static final RegistryObject<ComboState> SAKURA_END_STAGE_1 = COMBO_STATES.register("sakura_end_stage_1", () -> CSAComboRegistry.buildSakuraStage(1816, 1859, 4, CSAComboRegistry.id("sakura_end_stage_2"), SakuraEndArt::spawnSakuraEndLeft));
    public static final RegistryObject<ComboState> SAKURA_END_STAGE_2 = COMBO_STATES.register("sakura_end_stage_2", () -> CSAComboRegistry.buildSakuraStage(204, 218, 4, (LivingEntity entity) -> SakuraEndArt.isSakuraEndSuper(entity) ? CSAComboRegistry.id("sakura_end_super_stage_3") : CSAComboRegistry.id("sakura_end_stage_3"), SakuraEndArt::spawnSakuraEndRight));
    public static final RegistryObject<ComboState> SAKURA_END_SUPER_STAGE_3 = COMBO_STATES.register("sakura_end_super_stage_3", () -> CSAComboRegistry.buildSakuraStage(218, 236, 4, CSAComboRegistry.id("sakura_end_super_stage_4"), SakuraEndArt::spawnSakuraEndSuperCrossHorizontal));
    public static final RegistryObject<ComboState> SAKURA_END_SUPER_STAGE_4 = COMBO_STATES.register("sakura_end_super_stage_4", () -> CSAComboRegistry.buildSakuraStage(236, 254, 4, CSAComboRegistry.id("sakura_end_stage_3"), SakuraEndArt::spawnSakuraEndSuperCrossVertical));
    public static final RegistryObject<ComboState> SAKURA_END_STAGE_3 = COMBO_STATES.register("sakura_end_stage_3", () -> CSAComboRegistry.buildSakuraStage(281, 314, 4, SlashBlade.prefix((String)"none"), SakuraEndArt::spawnSakuraEndAlf));
    public static final RegistryObject<ComboState> SAKURA_END_EX_STAGE_1 = COMBO_STATES.register("sakura_end_ex_stage_1", () -> CSAComboRegistry.buildSakuraStage(1816, 1859, 2, CSAComboRegistry.id("sakura_end_ex_stage_2"), SakuraEndArt::spawnSakuraEndExLeft));
    public static final RegistryObject<ComboState> SAKURA_END_EX_STAGE_2 = COMBO_STATES.register("sakura_end_ex_stage_2", () -> CSAComboRegistry.buildSakuraStage(204, 218, 2, CSAComboRegistry.id("sakura_end_ex_stage_3"), SakuraEndArt::spawnSakuraEndExRight));
    public static final RegistryObject<ComboState> SAKURA_END_EX_STAGE_3 = COMBO_STATES.register("sakura_end_ex_stage_3", () -> CSAComboRegistry.buildSakuraStage(218, 236, 2, CSAComboRegistry.id("sakura_end_ex_stage_4"), SakuraEndArt::spawnSakuraEndExCrossHorizontal));
    public static final RegistryObject<ComboState> SAKURA_END_EX_STAGE_4 = COMBO_STATES.register("sakura_end_ex_stage_4", () -> CSAComboRegistry.buildSakuraStage(236, 254, 2, CSAComboRegistry.id("sakura_end_ex_stage_5"), SakuraEndArt::spawnSakuraEndExCrossVertical));
    public static final RegistryObject<ComboState> SAKURA_END_EX_STAGE_5 = COMBO_STATES.register("sakura_end_ex_stage_5", () -> CSAComboRegistry.buildSakuraStage(254, 272, 2, CSAComboRegistry.id("sakura_end_ex_stage_6"), SakuraEndArt::spawnSakuraEndExAlfFirst));
    public static final RegistryObject<ComboState> SAKURA_END_EX_STAGE_6 = COMBO_STATES.register("sakura_end_ex_stage_6", () -> CSAComboRegistry.buildSakuraStage(281, 299, 2, SlashBlade.prefix((String)"none"), SakuraEndArt::spawnSakuraEndExAlfSecond));
    public static final RegistryObject<ComboState> SAKURA_END_FINAL = COMBO_STATES.register("sakura_end_final", () -> ComboState.Builder.newInstance().startAndEnd(400, 459).priority(50).motionLoc(DefaultResources.ExMotionLocation).next((Function)ComboState.TimeoutNext.buildFromFrame((int)15, entity -> SlashBlade.prefix((String)"none"))).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(1, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 0)).put(2, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 0)).put(3, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 1)).put(4, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 1)).put(5, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 2)).put(6, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 2)).put(7, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 3)).put(8, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 3)).put(9, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 4)).put(10, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 4)).put(11, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 5)).put(12, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 5)).put(13, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 6)).put(14, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 6)).put(15, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 7)).put(16, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 7)).put(17, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 8)).put(18, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 8)).put(19, entity -> SakuraEndArt.spawnSakuraEndFinal(entity, 9)).put(20, entity -> SakuraEndArt.spawnSakuraEndFinalExtra(entity, 9)).build()).addHitEffect(StunManager::setStun).build());
    public static final RegistryObject<ComboState> SWORD_ATTACK = COMBO_STATES.register("sword_attack", () -> ComboState.Builder.newInstance().startAndEnd(2100, 2101).priority(1000).clickAction(SwordAttackArt::beginSwordAttackEntry).next(entity -> SlashBlade.prefix((String)"none")).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).build());
    public static final RegistryObject<ComboState> SWORD_ATTACK_END = COMBO_STATES.register("sword_attack_end", () -> ComboState.Builder.newInstance().startAndEnd(2137, 2147).priority(70).next(entity -> SlashBlade.prefix((String)"none")).nextOfTimeout(entity -> SlashBlade.prefix((String)"none")).addTickAction(SwordAttackArt::tickSwordAttackEnd).build());

    public static final RegistryObject<ComboState> BEAR_ENTRY = COMBO_STATES.register("bear_entry", () -> ComboState.Builder.newInstance().startAndEnd(900,901).priority(40).timeout(60000).clickAction(com.starfantasy.slashart.art.BearTheirNames::begin).next(e -> new net.minecraft.resources.ResourceLocation("star_fantasy","bear_entry")).nextOfTimeout(e -> new net.minecraft.resources.ResourceLocation("slashblade","none")).build());

    private CSAComboRegistry() {
    }

    public static final RegistryObject<ComboState> HEAVENFALL_SLASH = COMBO_STATES.register("heavenfall_slash",
            () -> ComboState.Builder.newInstance().startAndEnd(725, 743).priority(50).timeout(0)
                    .clickAction(HeavenfallArt::begin).addTickAction(HeavenfallArt::tickSlashPose)
                    .next(entity -> id("heavenfall_slash"))
                    .nextOfTimeout(entity -> id("heavenfall_pause")).build());
    public static final RegistryObject<ComboState> HEAVENFALL_PAUSE = COMBO_STATES.register("heavenfall_pause",
            () -> ComboState.Builder.newInstance().startAndEnd(743, 764).priority(100).timeout(0)
                    .clickAction(UserPoseOverrider::resetRot)
                    .next(entity -> id("heavenfall_pause")).nextOfTimeout(entity -> id("heavenfall_sheath")).build());
    public static final RegistryObject<ComboState> HEAVENFALL_SHEATH = COMBO_STATES.register("heavenfall_sheath",
            () -> ComboState.Builder.newInstance().startAndEnd(764, 787).priority(100).timeout(0)
                    .clickAction(UserPoseOverrider::resetRot)
                    .next(entity -> id("heavenfall_sheath")).nextOfTimeout(entity -> SlashBlade.prefix("none")).build());

    public static final RegistryObject<ComboState> SAKURA_END_SUPER = COMBO_STATES.register("sakura_end_super",
            () -> ComboState.Builder.newInstance().startAndEnd(0, 1).priority(0)
                    .next(entity -> SlashBlade.prefix("none"))
                    .nextOfTimeout(entity -> SlashBlade.prefix("none")).build());

    public static final RegistryObject<ComboState> HEAVENFALL_SUPER = COMBO_STATES.register("heavenfall_super",
            () -> ComboState.Builder.newInstance().startAndEnd(HeavenfallSuperArt.MOTION_START_FRAME, HeavenfallSuperArt.SLASH_END_FRAME).priority(50).timeout(0)
                    .clickAction(HeavenfallSuperArt::begin).addTickAction(HeavenfallSuperArt::tickPose)
                    .next(entity -> id("heavenfall_super")).nextOfTimeout(entity -> id("heavenfall_super_sheath")).build());
    public static final RegistryObject<ComboState> HEAVENFALL_SUPER_SHEATH = COMBO_STATES.register("heavenfall_super_sheath",
            () -> ComboState.Builder.newInstance().startAndEnd(HeavenfallSuperArt.SHEATH_FRAME, HeavenfallSuperArt.MOTION_END_FRAME).priority(100).timeout(0)
                    .clickAction(AttackManager::playQuickSheathSoundAction).addTickAction(HeavenfallSuperArt::tickPose)
                    .next(entity -> SlashBlade.prefix("none")).nextOfTimeout(entity -> SlashBlade.prefix("none")).build());

    private static ComboState buildSakuraStage(int startFrame, int endFrame, int durationTicks, ResourceLocation nextState, Consumer<LivingEntity> attackAction) {
        return CSAComboRegistry.buildSakuraStage(startFrame, endFrame, durationTicks, (LivingEntity entity) -> nextState, attackAction);
    }

    private static ComboState buildSakuraStage(int startFrame, int endFrame, int durationTicks, Function<LivingEntity, ResourceLocation> nextStateResolver, Consumer<LivingEntity> attackAction) {
        return ComboState.Builder.newInstance().startAndEnd(startFrame, endFrame).speed(CSAComboRegistry.calculateSpeed(startFrame, endFrame, durationTicks)).priority(50).next(nextStateResolver::apply).nextOfTimeout(nextStateResolver::apply).addTickAction((Consumer)ComboState.TimeLineTickAction.getBuilder().put(0, attackAction).build()).addHitEffect(StunManager::setStun).build();
    }

    private static float calculateSpeed(int startFrame, int endFrame, int durationTicks) {
        double frameLength = Math.max(1, endFrame - startFrame);
        double ticks = Math.max(1, durationTicks);
        return (float)(frameLength / 1.5 / ticks);
    }

    private static ResourceLocation id(String path) {
        return StarFantasySlashArtMod.id(path);
    }
}
