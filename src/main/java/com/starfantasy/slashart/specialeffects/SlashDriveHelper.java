package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.entity.SlashDriveEntity;
import com.starfantasy.slashart.art.SectorSlashDriveArt;
import com.starfantasy.slashart.art.SectorSlashDriveFinalArt;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import mods.flammpfeil.slashblade.capability.concentrationrank.ConcentrationRankCapabilityProvider;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class SlashDriveHelper {
    private SlashDriveHelper() {
    }

    public static EntityDrive spawnSlashDrive(Player player, float roll, boolean critical, double damage, int lifetime, float speed) {
        if (player.level().isClientSide()) {
            return null;
        }
        if (SectorSlashDriveArt.shouldCancelVanillaDriveBlade(player)
                || SectorSlashDriveFinalArt.shouldCancelVanillaDriveBlade(player)) {
            return null;
        }
        Vec3 direction = player.getLookAngle();
        Vec3 position = player.position().add(0, player.getEyeHeight() * 0.75D, 0).add(direction.scale(0.3F));
        SlashDriveEntity drive = new SlashDriveEntity(CSAEntityRegistry.SLASH_DRIVE.get(), player.level());
        drive.setPos(position.x, position.y, position.z);
        drive.setDamage(damage);
        drive.setSpeed(speed);
        drive.shoot(direction.x, direction.y, direction.z, drive.getSpeed(), 0);
        drive.setOwner(player);
        drive.setRotationRoll(roll);
        drive.setColor(player.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE)
                .map(ISlashBladeState::getColorCode).orElse(0xFF3333FF));
        drive.setIsCritical(critical);
        drive.setKnockBack(KnockBacks.cancel);
        drive.setLifetime(lifetime);
        player.getCapability(ConcentrationRankCapabilityProvider.RANK_POINT)
                .ifPresent(rank -> drive.setRank(rank.getRankLevel(player.level().getGameTime())));
        player.level().addFreshEntity(drive);
        return drive;
    }

    public static CrossDriveEntity spawnWitherDrive(Player player, float roll, boolean critical, double damage, int lifetime, float speed, float visualScale, float hitboxScale) {
        if (player.level().isClientSide()) {
            return null;
        }
        Vec3 lookAngle = player.getLookAngle();
        Vec3 pos = player.position().add(0.0, (double)player.getBbHeight() * 0.75, 0.0).add(lookAngle.scale(0.3));
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), player.level());
        drive.setPos(pos.x, pos.y, pos.z);
        drive.setOwner((Entity)player);
        drive.setBladeVariant(CrossDriveEntity.BladeVariant.VANILLA_DRIVE);
        drive.setDamageKind(CrossDriveEntity.DamageKind.WITHER);
        drive.starFantasy$setLibraryVisual(true);
        drive.setColor(SlashDriveHelper.readColor(player.getMainHandItem()));
        drive.setVisualScale(visualScale);
        drive.setHitboxScale(hitboxScale);
        drive.setBaseSize(hitboxScale);
        drive.setLifetime(lifetime);
        drive.setRotationRoll(roll);
        drive.setSpeed(speed);
        drive.setDamage(damage);
        drive.setIsCritical(critical);
        drive.setKnockBack(KnockBacks.cancel);
        drive.shoot(lookAngle.x, lookAngle.y, lookAngle.z, drive.getSpeed(), 0.0f);
        player.level().addFreshEntity((Entity)drive);
        return drive;
    }

    public static CrossDriveEntity spawnBladeDrive(Player player, float roll, boolean critical, double damage, int lifetime, float speed, float visualScale, float hitboxScale) {
        if (player.level().isClientSide()) {
            return null;
        }
        Vec3 lookAngle = player.getLookAngle();
        Vec3 pos = player.position().add(0.0, (double)player.getBbHeight() * 0.75, 0.0).add(lookAngle.scale(0.3));
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), player.level());
        drive.setPos(pos.x, pos.y, pos.z);
        drive.setOwner((Entity)player);
        drive.setBladeVariant(CrossDriveEntity.BladeVariant.VANILLA_DRIVE);
        drive.setDamageKind(CrossDriveEntity.DamageKind.PHYSICAL);
        drive.starFantasy$setLibraryVisual(true);
        drive.setColor(SlashDriveHelper.readColor(player.getMainHandItem()));
        drive.setVisualScale(visualScale);
        drive.setHitboxScale(hitboxScale);
        drive.setBaseSize(hitboxScale);
        drive.setLifetime(lifetime);
        drive.setRotationRoll(roll);
        drive.setSpeed(speed);
        drive.setDamage(damage);
        drive.setIsCritical(critical);
        drive.setKnockBack(KnockBacks.cancel);
        drive.shoot(lookAngle.x, lookAngle.y, lookAngle.z, drive.getSpeed(), 0.0f);
        player.level().addFreshEntity((Entity)drive);
        return drive;
    }

    private static int readColor(ItemStack stack) {
        return stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getColorCode()).orElse(65520);
    }
}
