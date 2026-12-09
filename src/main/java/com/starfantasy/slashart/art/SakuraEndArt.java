package com.starfantasy.slashart.art;

import com.starfantasy.slashart.entity.SharedBladeVisual;

import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.concentrationrank.ConcentrationRankCapabilityProvider;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.slasharts.SakuraEnd;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class SakuraEndArt {
    public static boolean isSakuraArt(ResourceLocation id) {
        return id != null && "star_fantasy".equals(id.getNamespace()) && switch (id.getPath()) {
            case "sakura_start", "sakura_end", "sakura_end_ex", "sakura_end_final", "sakura_end_super" -> true;
            default -> false;
        };
    }

    public static boolean hasGround(LivingEntity user) {
        return user.onGround() || !user.level().noCollision(user, user.getBoundingBox().move(0, -.05, 0));
    }

    public static boolean shouldBlockAirborneCast(LivingEntity user, ResourceLocation art) {
        return isSakuraArt(art) && !hasGround(user);
    }
    private static final String START_SUPER_PATH = "star_fantasy.sakura_start.super";
    private static final String BASE_SUPER_PATH = "star_fantasy.sakura_end.super";
    private static final String EX_SUPER_PATH = "star_fantasy.sakura_end_ex.super";
    private static final String FINAL_DAMAGE_PATH = "star_fantasy.sakura_final.damage";
    private static final String FINAL_SUPER_PATH = "star_fantasy.sakura_end_final.super";
    private static final float SAKURA_LEFT_ROLL = 22.5f;
    private static final float SAKURA_RIGHT_ROLL = 157.5f;
    private static final float CROSS_HORIZONTAL_ROLL = 0.0f;
    private static final float CROSS_VERTICAL_ROLL = 90.0f;
    private static final float SAKURA_FINISHER_ROLL = 0.0f;
    private static final float EX_FINISHER_FIRST_ROLL = 45.0f;
    private static final float EX_FINISHER_SECOND_ROLL = 135.0f;
    private static final float EX_SUPER_LEFT_EXTRA_ROLL = -22.5f;
    private static final float EX_SUPER_RIGHT_EXTRA_ROLL = -157.5f;
    private static final float EX_SUPER_CROSS_HORIZONTAL_EXTRA_ROLL = 180.0f;
    private static final float EX_SUPER_CROSS_VERTICAL_EXTRA_ROLL = -90.0f;
    private static final float FINAL_SUPER_FINISHER_YAW_OFFSET = 180.0f;
    private static final float[] FINAL_ROLLS = new float[]{-30.0f, 30.0f, -50.0f, 50.0f, -70.0f, 70.0f, 90.0f, -90.0f, 180.0f, 90.0f};
    private static final float[] FINAL_SUPER_EXTRA_ROLLS = new float[]{-15.0f, 15.0f, -35.0f, 35.0f, -55.0f, 55.0f, 75.0f, -75.0f, 135.0f, -135.0f};

    private SakuraEndArt() {
    }

    public static ResourceLocation activateStart(LivingEntity user) {
        if (!hasGround(user)) return ComboStateRegistry.NONE.getId();
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.sakuraStartSuperRequiredRank(), AddonConfig.sakuraStartSuperRankCost());
        user.getPersistentData().putBoolean(START_SUPER_PATH, superMode);
        return CSAComboRegistry.SAKURA_START_STAGE_1.getId();
    }

    public static void spawnSakuraStartLeft(LivingEntity user) {
        SakuraEnd.doSlash(user, 22.5f, Vec3.ZERO, false, false, (float)AddonConfig.sakuraStartSlashDamage());
    }

    public static void spawnSakuraStartRight(LivingEntity user) {
        SakuraEnd.doSlash(user, 157.5f, Vec3.ZERO, false, true, (float)AddonConfig.sakuraStartSlashDamage());
    }

    public static void spawnSakuraStartAlf(LivingEntity user) {
        AttackManager.doSlash(user, 0.0f, Vec3.ZERO, false, false, (float)AddonConfig.sakuraStartSlashDamage());
        user.getPersistentData().remove(START_SUPER_PATH);
    }

    public static boolean isSakuraStartSuper(LivingEntity user) {
        return user.getPersistentData().getBoolean(START_SUPER_PATH);
    }

    public static ResourceLocation activate(LivingEntity user) {
        if (!hasGround(user)) return ComboStateRegistry.NONE.getId();
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.sakuraEndSuperRequiredRank(), AddonConfig.sakuraEndSuperRankCost());
        user.getPersistentData().putBoolean(BASE_SUPER_PATH, superMode);
        return CSAComboRegistry.SAKURA_END_STAGE_1.getId();
    }

    public static ResourceLocation activateEx(LivingEntity user) {
        if (!hasGround(user)) return ComboStateRegistry.NONE.getId();
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.sakuraEndExSuperRequiredRank(), AddonConfig.sakuraEndExSuperRankCost());
        user.getPersistentData().putBoolean(EX_SUPER_PATH, superMode);
        return CSAComboRegistry.SAKURA_END_EX_STAGE_1.getId();
    }

    public static ResourceLocation activateSuper(LivingEntity user) {
        if (!hasGround(user)) return ComboStateRegistry.NONE.getId();
        if (SakuraEndSuperArt.tryStart(user)) return CSAComboRegistry.SAKURA_END_SUPER.getId();
        user.getPersistentData().putBoolean(FINAL_SUPER_PATH, false);
        user.getPersistentData().putDouble(FINAL_DAMAGE_PATH, AddonConfig.sakuraEndSuperSlashDamage());
        return CSAComboRegistry.SAKURA_END_FINAL.getId();
    }

    public static ResourceLocation activateFinal(LivingEntity user) {
        if (!hasGround(user)) return ComboStateRegistry.NONE.getId();
        user.getPersistentData().putDouble(FINAL_DAMAGE_PATH, AddonConfig.sakuraEndFinalSlashDamage());
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.sakuraEndFinalSuperRequiredRank(), AddonConfig.sakuraEndFinalSuperRankCost());
        user.getPersistentData().putBoolean(FINAL_SUPER_PATH, superMode);
        return CSAComboRegistry.SAKURA_END_FINAL.getId();
    }

    public static void spawnSakuraEndLeft(LivingEntity user) {
        SakuraEndArt.spawnSakuraSlash(user, 22.5f, false, false, (float)AddonConfig.sakuraEndSlashDamage());
    }

    public static void spawnSakuraEndRight(LivingEntity user) {
        SakuraEndArt.spawnSakuraSlash(user, 157.5f, false, true, (float)AddonConfig.sakuraEndSlashDamage());
    }

    public static void spawnSakuraEndAlf(LivingEntity user) {
        SakuraEndArt.spawnNormalSlash(user, 0.0f, (float)AddonConfig.sakuraEndSlashDamage());
        user.getPersistentData().remove(BASE_SUPER_PATH);
    }

    public static void spawnSakuraEndSuperCrossHorizontal(LivingEntity user) {
        SakuraEndArt.spawnSakuraSlash(user, 0.0f, false, false, (float)AddonConfig.sakuraEndSlashDamage());
    }

    public static void spawnSakuraEndSuperCrossVertical(LivingEntity user) {
        SakuraEndArt.spawnSakuraSlash(user, 90.0f, false, false, (float)AddonConfig.sakuraEndSlashDamage());
    }

    public static void spawnSakuraEndExLeft(LivingEntity user) {
        SakuraEndArt.spawnSakuraEndExPairedSlash(user, 22.5f, -22.5f, false);
    }

    public static void spawnSakuraEndExRight(LivingEntity user) {
        SakuraEndArt.spawnSakuraEndExPairedSlash(user, 157.5f, -157.5f, true);
    }

    public static void spawnSakuraEndExCrossHorizontal(LivingEntity user) {
        SakuraEndArt.spawnSakuraEndExPairedSlash(user, 0.0f, 180.0f, false);
    }

    public static void spawnSakuraEndExCrossVertical(LivingEntity user) {
        SakuraEndArt.spawnSakuraEndExPairedSlash(user, 90.0f, -90.0f, false);
        user.getPersistentData().remove(EX_SUPER_PATH);
    }

    public static void spawnSakuraEndExAlfFirst(LivingEntity user) {
        SakuraEndArt.spawnNormalSlash(user, 45.0f, (float)AddonConfig.sakuraEndExSlashDamage());
    }

    public static void spawnSakuraEndExAlfSecond(LivingEntity user) {
        SakuraEndArt.spawnNormalSlash(user, 135.0f, (float)AddonConfig.sakuraEndExSlashDamage());
    }

    public static boolean isSakuraEndSuper(LivingEntity user) {
        return user.getPersistentData().getBoolean(BASE_SUPER_PATH);
    }

    public static void spawnSakuraEndFinal(LivingEntity user, int index) {
        if (index < 0 || index >= FINAL_ROLLS.length) {
            return;
        }
        float damage = (float)(user.getPersistentData().contains(FINAL_DAMAGE_PATH)
                ? user.getPersistentData().getDouble(FINAL_DAMAGE_PATH) : AddonConfig.sakuraEndFinalSlashDamage());
        SakuraEndArt.spawnNormalSlash(user, FINAL_ROLLS[index], damage);
    }

    public static void spawnSakuraEndFinalExtra(LivingEntity user, int index) {
        if (!user.getPersistentData().getBoolean(FINAL_SUPER_PATH) || index < 0 || index >= FINAL_SUPER_EXTRA_ROLLS.length) {
            return;
        }
        if (index >= FINAL_SUPER_EXTRA_ROLLS.length - 1) {
            SakuraEndArt.spawnSakuraEndFinalCircleFinisher(user, (float)AddonConfig.sakuraEndFinalSlashDamage());
        } else {
            SakuraEndArt.spawnNormalSlash(user, FINAL_SUPER_EXTRA_ROLLS[index], (float)AddonConfig.sakuraEndFinalSlashDamage());
        }
        if (index >= FINAL_SUPER_EXTRA_ROLLS.length - 1) {
            user.getPersistentData().remove(FINAL_SUPER_PATH);
        }
    }

    private static void spawnSakuraSlash(LivingEntity user, float roll, boolean critical, boolean mute, float damage) {
        SharedBladeVisual.enable(SakuraEnd.doSlash((LivingEntity)user, (float)roll, (Vec3)Vec3.ZERO, (boolean)critical, (boolean)mute, (double)damage));
    }

    private static void spawnSakuraEndExPairedSlash(LivingEntity user, float normalRoll, float superExtraRoll, boolean muteNormal) {
        float damage = (float)AddonConfig.sakuraEndExSlashDamage();
        SakuraEndArt.spawnSakuraSlash(user, normalRoll, false, muteNormal, damage);
        if (user.getPersistentData().getBoolean(EX_SUPER_PATH)) {
            SakuraEndArt.spawnSakuraSlash(user, superExtraRoll, false, true, damage);
        }
    }

    private static void spawnNormalSlash(LivingEntity user, float roll, float damage) {
        SharedBladeVisual.enable(AttackManager.doSlash((LivingEntity)user, (float)roll, (Vec3)Vec3.ZERO, (boolean)false, (boolean)false, (double)damage));
    }

    private static void spawnSakuraEndFinalCircleFinisher(LivingEntity user, float damage) {
        if (user.level().isClientSide()) {
            return;
        }
        ItemStack blade = user.getMainHandItem();
        ISlashBladeState state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) {
            return;
        }
        int colorCode = state.getColorCode();
        Vec3 pos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(user.getLookAngle().scale(0.3));
        EntitySlashEffect slashEffect = new EntitySlashEffect(SlashBlade.RegistryEvents.SlashEffect, user.level());
        SharedBladeVisual.enable(slashEffect);
        slashEffect.setPos(pos.x, pos.y, pos.z);
        slashEffect.setOwner((Entity)user);
        slashEffect.setRotationRoll(0.0f);
        slashEffect.setYRot(user.getYRot() - 22.5f + FINAL_SUPER_FINISHER_YAW_OFFSET);
        slashEffect.setXRot(0.0f);
        slashEffect.setColor(colorCode);
        slashEffect.setMute(false);
        slashEffect.setIsCritical(true);
        slashEffect.setDamage((double)damage);
        slashEffect.setKnockBack(KnockBacks.cancel);
        slashEffect.setBaseSize(1.0F);
        user.getCapability(ConcentrationRankCapabilityProvider.RANK_POINT).ifPresent(rank -> slashEffect.setRank(rank.getRankLevel(user.level().getGameTime())));
        user.level().addFreshEntity((Entity)slashEffect);
    }

}
