package com.starfantasy.slashart.art;

import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class CrossDriveArt {
    private static final Vec3 CENTER_OFFSET = Vec3.ZERO;
    private static final float DIAGONAL_FIRST_ROLL = 45.0f;
    private static final float DIAGONAL_SECOND_ROLL = -45.0f;

    private CrossDriveArt() {
    }

    public static ResourceLocation activateEx(LivingEntity user) {
        return XDriveExSuperArt.activate(user);
    }

    public static ResourceLocation activateFinal(LivingEntity user) {
        if(user.onGround() && SlashArtRankHelper.getDisplayedRankLevel(user)+1e-6>=AddonConfig.xDriveFinalSuper().superRequiredRank())
            return CSAComboRegistry.X_DRIVE_FINAL_SUPER_ENTRY.getId();
        return CSAComboRegistry.X_DRIVE_FINAL.getId();
    }

    public static void beginFinalSuper(LivingEntity user) {
        if(XDriveFinalSuperArt.tryStartSuper(user,new XDriveFinalSuperArt.DriveBase(.8,8,false))
                && user instanceof net.minecraft.world.entity.player.Player player)
            com.starfantasy.slashart.event.SlashArtEvents.applySlashArtCooldown(player,user.getMainHandItem());
    }

    public static void spawnOneDrive(LivingEntity user) {
        if (user.level().isClientSide()) {
            return;
        }
        AddonConfig.DriveTuning tuning = AddonConfig.oneDrive();
        CrossDriveArt.performSingleFrontSlash(user, tuning.contactSlashDamage());
        float bladeRoll = tuning.xShape() ? 90.0f : 0.0f;
        CrossDriveArt.spawnLegacyOneBlade(user, tuning, bladeRoll);
        if (!SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.oneDriveSuperRequiredRank(), AddonConfig.oneDriveSuperRankCost())) {
            return;
        }
        float crossRoll = tuning.xShape() ? 0.0f : 90.0f;
        CrossDriveArt.spawnLegacyOneBlade(user, tuning, crossRoll);
    }

    public static void spawnXDrive(LivingEntity user) {
        if (user.level().isClientSide()) {
            return;
        }
        AddonConfig.DriveTuning tuning = AddonConfig.xDrive();
        CrossDriveArt.performDiagonalFrontSlashes(user, tuning.contactSlashDamage());
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.xDriveSuperRequiredRank(), AddonConfig.xDriveSuperRankCost());
        double size = superMode ? 2.0D : 1.0D;
        CrossDriveArt.spawnVanillaBlade(user, tuning, 40.0f, size);
        CrossDriveArt.spawnVanillaBlade(user, tuning, -40.0f, size);
        if (superMode) {
            CrossDriveArt.spawnVanillaBlade(user, tuning, 50.0f, 2.0D);
            CrossDriveArt.spawnVanillaBlade(user, tuning, -50.0f, 2.0D);
        }
    }

    private static void performSingleFrontSlash(LivingEntity user, double damage) {
        if (damage <= 0.0) {
            return;
        }
        AttackManager.doSlash((LivingEntity)user, (float)0.0f, (Vec3)CENTER_OFFSET, (boolean)false, (boolean)false, (double)damage);
    }

    private static void performDiagonalFrontSlashes(LivingEntity user, double damage) {
        if (damage <= 0.0) {
            return;
        }
        AttackManager.doSlash((LivingEntity)user, (float)DIAGONAL_FIRST_ROLL, (Vec3)CENTER_OFFSET, (boolean)false, (boolean)false, (double)damage);
        AttackManager.doSlash((LivingEntity)user, (float)DIAGONAL_SECOND_ROLL, (Vec3)CENTER_OFFSET, (boolean)false, (boolean)false, (double)damage);
    }

    public static void spawnXDriveFinal(LivingEntity user) {
        if (user.level().isClientSide()) {
            return;
        }
        AddonConfig.DriveTuning tuning = AddonConfig.xDriveFinal();
        CrossDriveArt.performDiagonalFrontSlashes(user, tuning.contactSlashDamage());
        CrossDriveArt.spawnVanillaBlade(user, tuning, 40.0f);
        CrossDriveArt.spawnVanillaBlade(user, tuning, -40.0f);
        if (SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.xDriveFinalEnhancedRequiredRank(), AddonConfig.xDriveFinalEnhancedRankCost())) {
            CrossDriveArt.spawnVanillaBlade(user, tuning, 50.0f);
            CrossDriveArt.spawnVanillaBlade(user, tuning, -50.0f);
        }
    }

    private static void spawnLegacyOneBlade(LivingEntity user, AddonConfig.DriveTuning tuning, float roll) {
        spawnConfiguredBlade(user, CrossDriveEntity.BladeVariant.SCALED_DRIVE, roll,
                tuning.bladeDamage(), tuning.physicalBladeDamage(), tuning.visualScale(),
                tuning.hitboxScale(), tuning.lifetime(), tuning.speed(), false);
    }

    private static void spawnVanillaBlade(LivingEntity user, AddonConfig.DriveTuning tuning, float roll) {
        CrossDriveArt.spawnVanillaBlade(user, tuning, roll, 1.0D);
    }

    private static void spawnVanillaBlade(LivingEntity user, AddonConfig.DriveTuning tuning, float roll, double sizeMultiplier) {
        CrossDriveArt.spawnConfiguredBlade(user, CrossDriveEntity.BladeVariant.SCALED_DRIVE, roll, tuning.bladeDamage(), tuning.physicalBladeDamage(), tuning.visualScale() * sizeMultiplier, tuning.hitboxScale() * sizeMultiplier, tuning.lifetime(), tuning.speed());
    }

    private static void spawnConfiguredBlade(LivingEntity user, CrossDriveEntity.BladeVariant variant, float roll, double damage, boolean physicalBladeDamage, double visualScale, double hitboxScale, double lifetime, double speed) {
        spawnConfiguredBlade(user, variant, roll, damage, physicalBladeDamage, visualScale, hitboxScale, lifetime, speed, true);
    }

    private static void spawnConfiguredBlade(LivingEntity user, CrossDriveEntity.BladeVariant variant, float roll, double damage, boolean physicalBladeDamage, double visualScale, double hitboxScale, double lifetime, double speed, boolean libraryVisual) {
        Vec3 lookAngle = user.getLookAngle();
        Vec3 pos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(lookAngle.scale(0.3));
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), user.level());
        drive.setPos(pos.x, pos.y, pos.z);
        drive.setOwner((Entity)user);
        drive.setBladeVariant(variant);
        drive.setColor(CrossDriveArt.readColor(user.getMainHandItem()));
        drive.setVisualScale((float)visualScale);
        drive.starFantasy$setLibraryVisual(libraryVisual);
        drive.setHitboxScale((float)hitboxScale);
        drive.setBaseSize((float)hitboxScale);
        drive.setLifetime((float)lifetime);
        drive.setRotationRoll(roll);
        drive.setSpeed((float)speed);
        drive.setDamage(damage);
        drive.setDamageKind(physicalBladeDamage ? CrossDriveEntity.DamageKind.PHYSICAL : CrossDriveEntity.DamageKind.ORIGINAL);
        drive.setIsCritical(false);
        drive.setKnockBack(KnockBacks.cancel);
        drive.shoot(lookAngle.x, lookAngle.y, lookAngle.z, drive.getSpeed(), 0.0f);
        user.level().addFreshEntity((Entity)drive);
    }

    private static int readColor(ItemStack stack) {
        return stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getColorCode()).orElse(65520);
    }
}
