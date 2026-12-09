package com.starfantasy.slashart.art;

import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.SomanySwordEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.mechanic.SlashArtActionLock;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.specialeffects.SomanySwordHelper;
import mods.flammpfeil.slashblade.ability.Untouchable;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class SwordAttackArt {
    private static final String ACTIVE_START_TICK_PATH = "star_fantasy.sword_attack.start_tick";
    private static final String ACTIVE_UNTIL_TICK_PATH = "star_fantasy.sword_attack.until_tick";
    private static final String ACTIVE_VARIANT_PATH = "star_fantasy.sword_attack.variant";
    private static final String ACTIVE_SUPER_PATH = "star_fantasy.sword_attack.super";
    private static final int ACTIVE_TOTAL_TICKS = 32;
    private static final long BACKSTEP_ASSIST_TICKS = 5L;
    private static final long COMBO_FORCE_DELAY_TICKS = 1L;
    private static final long COMBO_FORCE_RETRY_TICKS = 3L;
    private static final long COMBO_TRANSITION_GRACE_TICKS = 4L;
    private static final int SWORD_DELAY_MIN_TICKS = 10;
    private static final int SWORD_DELAY_MAX_TICKS = 19;
    private static final double SWORD_TARGET_RANGE = 20.0;
    private static final int BASE_SUPER_SWORD_COUNT = 2;
    private static final int EX_SUPER_SWORD_COUNT = 5;
    private static final byte SUPER_SWORD_PIERCE = 2;
    private static final byte FINAL_SUPER_SWORD_PIERCE = 1;
    private static final float DEFAULT_SWORD_VISUAL_SCALE = 1.0f;
    private static final float SUPER_SWORD_VISUAL_SCALE = 2.0f;
    private static final double EXPLOSION_VISUAL_SIZE_PER_RADIUS = 1.0;
    private static final double RISING_STAR_SLASH_MULTIPLIER = 0.6;
    private static final Vec3 ZERO_OFFSET = Vec3.ZERO;
    private static final float OPENING_ROLL = -57.0f;
    private static final float FINISHER_ROLL = -30.0f;
    private static final float ACTIVE_POSE_ROT = 90.0f;
    private static final float END_POSE_ROT = 72.0f;

    private SwordAttackArt() {
    }

    public static void beginSwordAttackEntry(LivingEntity user) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> state.updateComboSeq(user, SwordAttackArt.activate(user)));
    }

    public static ResourceLocation activate(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.swordAttackSuperRequiredRank(), AddonConfig.swordAttackSuperRankCost());
        return SwordAttackArt.activate(user, SwordAttackVariant.BASE, superMode);
    }

    public static ResourceLocation activateEx(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.swordAttackExSuperRequiredRank(), AddonConfig.swordAttackExSuperRankCost());
        return SwordAttackArt.activate(user, SwordAttackVariant.EX, superMode);
    }

    public static ResourceLocation activateFinal(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.swordAttackFinalSuperRequiredRank(), AddonConfig.swordAttackFinalSuperRankCost());
        return SwordAttackArt.activate(user, SwordAttackVariant.FINAL, superMode);
    }

    public static ResourceLocation activateSuper(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.getDisplayedRankLevel(user) + 1.0E-6 >= AddonConfig.swordAttackSuper().superRequiredRank();
        if (superMode && !user.level().isClientSide()) {
            user.level().playSound(null, user.getX(), user.getY() + (double)user.getBbHeight() * 0.5D, user.getZ(), CSASoundRegistry.SWORD_ATTACK_1.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return SwordAttackArt.activate(user, SwordAttackVariant.SUPER, superMode);
    }

    private static ResourceLocation activate(LivingEntity user, SwordAttackVariant variant, boolean superMode) {
        AddonConfig.SwordAttackTuning tuning = SwordAttackArt.resolveTuning(variant);
        SwordAttackArt.interruptCurrentCombo(user);
        SwordAttackArt.markActivated(user, variant, superMode);
        SwordAttackArt.applyBackstepMotion(user, tuning);
        if (!user.level().isClientSide()) {
            SwordAttackArt.beginVanillaRisingStarOverride(user, tuning);
            if (user instanceof ServerPlayer) {
                ServerPlayer sender = (ServerPlayer)user;
                SlashArtActionLock.startActionLock(sender);
            }
        }
        return ComboStateRegistry.RISING_STAR.getId();
    }

    public static void tickActiveSwordAttack(LivingEntity user) {
        if (!SwordAttackArt.isMarkedActive(user)) {
            return;
        }
        long elapsed = user.level().getGameTime() - user.getPersistentData().getLong(ACTIVE_START_TICK_PATH);
        AddonConfig.SwordAttackTuning tuning = SwordAttackArt.resolveActiveTuning(user);
        ResourceLocation comboId = SwordAttackArt.getCurrentCombo(user);
        if (SwordAttackArt.shouldForceRisingStar(elapsed, comboId)) {
            SwordAttackArt.forceRisingStar(user);
            comboId = SwordAttackArt.getCurrentCombo(user);
        }
        if (ComboStateRegistry.RISING_STAR.getId().equals((Object)comboId)) {
            if (elapsed <= 5L) {
                SwordAttackArt.applyBackstepMotion(user, tuning);
            }
            user.fallDistance = 0.0f;
            return;
        }
        if (ComboStateRegistry.RISING_STAR_END.getId().equals((Object)comboId)) {
            user.fallDistance = 0.0f;
            return;
        }
        if (elapsed <= 4L) {
            SwordAttackArt.applyBackstepMotion(user, tuning);
            user.fallDistance = 0.0f;
            return;
        }
        SwordAttackArt.clearActivation(user);
    }

    public static void beginSwordAttack(LivingEntity user) {
        AddonConfig.SwordAttackTuning tuning = SwordAttackArt.resolveActiveTuning(user);
        SwordAttackArt.applyBackstepMotion(user, tuning);
        if (user instanceof ServerPlayer) {
            ServerPlayer sender = (ServerPlayer)user;
            SlashArtActionLock.startActionLock(sender);
        }
        if (!user.level().isClientSide()) {
            SwordAttackArt.startSwordAttack(user, tuning);
        }
    }

    public static void tickSwordAttackPose(LivingEntity user) {
        long elapsed = ComboState.getElapsed((LivingEntity)user);
        if (elapsed <= 5L) {
            SwordAttackArt.applyBackstepMotion(user, SwordAttackArt.resolveActiveTuning(user));
        }
        user.fallDistance = 0.0f;
        SwordAttackArt.updateActivePose(user, elapsed);
    }

    public static void spawnSwordAttackSlash(LivingEntity user) {
        SwordAttackArt.spawnSwordAttackSlash(user, false);
    }

    public static void spawnSwordAttackFinisher(LivingEntity user) {
        SwordAttackArt.spawnSwordAttackSlash(user, true);
    }

    public static void tickSwordAttackEnd(LivingEntity user) {
        if (ComboState.getElapsed((LivingEntity)user) <= 2L) {
            UserPoseOverrider.setRot((Entity)user, (float)72.0f, (boolean)true);
            return;
        }
        UserPoseOverrider.resetRot((Entity)user);
    }

    private static void beginVanillaRisingStarOverride(LivingEntity user, AddonConfig.SwordAttackTuning tuning) {
        SwordAttackArt.playActivationSound(user);
        if (tuning.untouchableTicks() > 0) {
            Untouchable.setUntouchable((LivingEntity)user, (int)tuning.untouchableTicks());
        }
        SwordAttackArt.spawnPhantomSwords(user, tuning);
    }

    private static void startSwordAttack(LivingEntity user, AddonConfig.SwordAttackTuning tuning) {
        SwordAttackArt.playActivationSound(user);
        if (tuning.untouchableTicks() > 0) {
            Untouchable.setUntouchable((LivingEntity)user, (int)tuning.untouchableTicks());
        }
        AttackManager.doSlash(user, OPENING_ROLL, ZERO_OFFSET, false, false, RISING_STAR_SLASH_MULTIPLIER, KnockBacks.cancel);
        SwordAttackArt.spawnPhantomSwords(user, tuning);
    }

    private static void updateActivePose(LivingEntity user, long elapsed) {
        if (elapsed >= 7L && elapsed <= 10L) {
            UserPoseOverrider.setRot((Entity)user, (float)90.0f, (boolean)true);
            return;
        }
        UserPoseOverrider.resetRot((Entity)user);
    }

    private static void applyBackstepMotion(LivingEntity user, AddonConfig.SwordAttackTuning tuning) {
        Vec3 backward = SwordAttackArt.resolveBackwardDirection(user);
        Vec3 motion = user.getDeltaMovement();
        double currentBackwardSpeed = motion.x * backward.x + motion.z * backward.z;
        double neededBackwardSpeed = Math.max(0.0, tuning.backwardSpeed() - currentBackwardSpeed);
        Vec3 adjustedMotion = neededBackwardSpeed > 0.0 ? motion.add(backward.scale(neededBackwardSpeed)) : motion;
        double verticalSpeed = Math.max(adjustedMotion.y, tuning.upwardSpeed());
        user.setDeltaMovement(adjustedMotion.x, verticalSpeed, adjustedMotion.z);
        user.setOnGround(false);
        user.hasImpulse = true;
        user.hurtMarked = true;
        user.fallDistance = 0.0f;
    }

    private static Vec3 resolveBackwardDirection(LivingEntity user) {
        Vec3 look = user.getLookAngle();
        Vec3 horizontalLook = new Vec3(look.x, 0.0, look.z);
        if (horizontalLook.lengthSqr() < 1.0E-6) {
            horizontalLook = Vec3.directionFromRotation((float)0.0f, (float)user.getYRot());
        }
        return horizontalLook.normalize().scale(-1.0);
    }

    private static void spawnSwordAttackSlash(LivingEntity user, boolean finisher) {
        if (user.level().isClientSide()) {
            return;
        }
        float roll = finisher ? -30.0f : (user.getRandom().nextBoolean() ? -1.0f : 1.0f) * (42.0f + user.getRandom().nextFloat() * 24.0f);
        AttackManager.doSlash(user, roll, AttackManager.genRushOffset(user), false, false, RISING_STAR_SLASH_MULTIPLIER, KnockBacks.cancel);
    }

    private static void spawnPhantomSwords(LivingEntity user, AddonConfig.SwordAttackTuning tuning) {
        boolean superStarArrowMode = SwordAttackArt.getActiveVariant(user) == SwordAttackVariant.SUPER && SwordAttackArt.isActiveSuper(user);
        int swordCount = SwordAttackArt.resolveActiveSwordCount(user, tuning);
        float visualScale = (SwordAttackArt.isActiveSuper(user) || SwordAttackArt.getActiveVariant(user) == SwordAttackVariant.SUPER) ? 2.0f : 1.0f;
        if (!superStarArrowMode) {
            for (SomanySwordHelper.FormationSlot slot : SomanySwordHelper.resolveSlots(swordCount)) {
                SwordAttackArt.spawnPhantomSword(user, tuning, slot.horizontalOffset(), slot.verticalOffset(), visualScale);
            }
        }
        if (SwordAttackArt.getActiveVariant(user) == SwordAttackVariant.FINAL && SwordAttackArt.isActiveSuper(user)) {
            for (SomanySwordHelper.FormationSlot slot : SomanySwordHelper.resolveSlots(tuning.swordCount())) {
                SwordAttackArt.spawnPhantomSword(user, tuning, slot.horizontalOffset() * 2.0, slot.verticalOffset() * 2.0, visualScale);
            }
        }
        if (SwordAttackArt.getActiveVariant(user) == SwordAttackVariant.SUPER && SwordAttackArt.isActiveSuper(user)) {
            SwordAttackArt.spawnStarArrows(user);
        }
    }

    private static void spawnStarArrows(LivingEntity user) {
        StarArrowRain.spawn(user, AddonConfig.swordAttackSuper());
    }

    private static Vec3 resolveHorizontalLook(LivingEntity user) {
        return Vec3.directionFromRotation(0.0F, user.getYRot());
    }

    private static int resolveActiveSwordCount(LivingEntity user, AddonConfig.SwordAttackTuning tuning) {
        if (!SwordAttackArt.isActiveSuper(user)) {
            return tuning.swordCount();
        }
        return switch (SwordAttackArt.getActiveVariant(user)) {
            case BASE -> 2;
            case EX -> 5;
            case FINAL -> tuning.swordCount();
            case SUPER -> 5;
        };
    }

    private static void spawnPhantomSword(LivingEntity user, AddonConfig.SwordAttackTuning tuning, double horizontalOffset, double verticalOffset, float visualScale) {
        Vec3 spawnPos = SomanySwordHelper.resolveStandbyPosition((Entity)user, horizontalOffset, verticalOffset);
        SomanySwordEntity sword = new SomanySwordEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.SOMANY_SWORD.get()), user.level());
        boolean superMode = SwordAttackArt.isActiveSuper(user);
        SwordAttackVariant variant = SwordAttackArt.getActiveVariant(user);
        boolean superStyle = superMode || variant == SwordAttackVariant.SUPER;
        sword.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        sword.setOwner((Entity)user);
        sword.setDamage(0.0);
        sword.setColor(superStyle ? SwordAttackArt.resolveRandomSwordColor(user) : SwordAttackArt.resolveSwordColor(user.getMainHandItem(), tuning));
        sword.setRoll(-90.0f);
        sword.setVisualScale(visualScale);
        sword.starFantasy$setLibraryVisual(true);
        if (superStyle) {
            double radius = AddonConfig.swordAttackFinalSuperExplosionRadius();
            sword.setPierce(variant == SwordAttackVariant.FINAL ? FINAL_SUPER_SWORD_PIERCE : SUPER_SWORD_PIERCE);
            sword.configureBurstExplosion((float)radius, (float)(radius * EXPLOSION_VISUAL_SIZE_PER_RADIUS));
        }
        sword.configureStandby(SwordAttackArt.resolveWarmup(user), true, 20.0, SwordAttackArt.resolvePhantomSwordWeaponAttackScale(tuning, superStyle), 0.0, false, (float)horizontalOffset, (float)verticalOffset);
        user.level().addFreshEntity((Entity)sword);
    }

    private static double resolvePhantomSwordWeaponAttackScale(AddonConfig.SwordAttackTuning tuning, boolean superMode) {
        return superMode ? tuning.superWeaponAttackScale() : tuning.weaponAttackScale();
    }

    private static int resolveWarmup(LivingEntity user) {
        return 10 + user.getRandom().nextInt(10);
    }

    private static int resolveSwordColor(ItemStack blade, AddonConfig.SwordAttackTuning tuning) {
        if (!tuning.inheritBladeColor()) {
            return 0xFFFFFF;
        }
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(0xFFFFFF);
    }

    private static int resolveRandomSwordColor(LivingEntity user) {
        float hue = user.getRandom().nextFloat();
        float saturation = 0.75f + user.getRandom().nextFloat() * 0.25f;
        float value = 0.9f + user.getRandom().nextFloat() * 0.1f;
        return Mth.hsvToRgb((float)hue, (float)saturation, (float)value);
    }

    private static ResourceLocation getCurrentCombo(LivingEntity user) {
        return user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getComboSeq).orElse(null);
    }

    private static AddonConfig.SwordAttackTuning resolveActiveTuning(LivingEntity user) {
        return SwordAttackArt.resolveTuning(SwordAttackArt.getActiveVariant(user));
    }

    private static AddonConfig.SwordAttackTuning resolveTuning(SwordAttackVariant variant) {
        if (variant == SwordAttackVariant.SUPER) {
            AddonConfig.SwordAttackSuperTuning superTuning = AddonConfig.swordAttackSuper();
            return new AddonConfig.SwordAttackTuning(0.8, 0.0, 10, 5, superTuning.weaponAttackScale(), superTuning.weaponAttackScale(), false, superTuning.cooldownTicks());
        }
        return switch (variant) {
            case EX -> AddonConfig.swordAttackEx();
            case FINAL -> AddonConfig.swordAttackFinal();
            default -> AddonConfig.swordAttack();
        };
    }

    private static SwordAttackVariant getActiveVariant(LivingEntity user) {
        if (!user.getPersistentData().contains(ACTIVE_VARIANT_PATH)) {
            return SwordAttackVariant.BASE;
        }
        return SwordAttackVariant.fromSerialized(user.getPersistentData().getString(ACTIVE_VARIANT_PATH));
    }

    private static boolean shouldForceRisingStar(long elapsed, ResourceLocation comboId) {
        return elapsed >= 1L && elapsed <= 3L && !ComboStateRegistry.RISING_STAR.getId().equals((Object)comboId) && !ComboStateRegistry.RISING_STAR_END.getId().equals((Object)comboId);
    }

    private static void interruptCurrentCombo(LivingEntity user) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            state.setOnClick(false);
            state.setComboSeq(ComboStateRegistry.NONE.getId());
            state.setLastActionTime(user.level().getGameTime());
        });
    }

    private static void forceRisingStar(LivingEntity user) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            state.setOnClick(false);
            state.updateComboSeq(user, ComboStateRegistry.RISING_STAR.getId());
        });
    }

    private static void markActivated(LivingEntity user, SwordAttackVariant variant, boolean superMode) {
        long now = user.level().getGameTime();
        user.getPersistentData().putLong(ACTIVE_START_TICK_PATH, now);
        user.getPersistentData().putLong(ACTIVE_UNTIL_TICK_PATH, now + 32L);
        user.getPersistentData().putString(ACTIVE_VARIANT_PATH, variant.serializedName);
        user.getPersistentData().putBoolean(ACTIVE_SUPER_PATH, superMode);
    }

    private static boolean isMarkedActive(LivingEntity user) {
        long until;
        if (!user.getPersistentData().contains(ACTIVE_UNTIL_TICK_PATH)) {
            return false;
        }
        long now = user.level().getGameTime();
        if (now <= (until = user.getPersistentData().getLong(ACTIVE_UNTIL_TICK_PATH))) {
            return true;
        }
        SwordAttackArt.clearActivation(user);
        return false;
    }

    private static void clearActivation(LivingEntity user) {
        user.getPersistentData().remove(ACTIVE_START_TICK_PATH);
        user.getPersistentData().remove(ACTIVE_UNTIL_TICK_PATH);
        user.getPersistentData().remove(ACTIVE_VARIANT_PATH);
        user.getPersistentData().remove(ACTIVE_SUPER_PATH);
    }

    private static boolean isActiveSuper(LivingEntity user) {
        return user.getPersistentData().getBoolean(ACTIVE_SUPER_PATH);
    }

    private static void playActivationSound(LivingEntity user) {
        float pitch = 1.15f + user.getRandom().nextFloat() * 0.2f;
        user.level().playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.7f, pitch);
    }

    private static enum SwordAttackVariant {
        BASE("sword_attack"),
        EX("sword_attack_ex"),
        FINAL("sword_attack_final"),
        SUPER("sword_attack_super");

        private final String serializedName;

        private SwordAttackVariant(String serializedName) {
            this.serializedName = serializedName;
        }

        private static SwordAttackVariant fromSerialized(String serializedName) {
            for (SwordAttackVariant variant : SwordAttackVariant.values()) {
                if (!variant.serializedName.equals(serializedName)) continue;
                return variant;
            }
            return BASE;
        }
    }
}
