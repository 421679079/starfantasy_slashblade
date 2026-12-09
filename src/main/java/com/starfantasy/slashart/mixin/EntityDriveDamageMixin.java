package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.entity.CrossDriveEntity;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={EntityDrive.class})
public abstract class EntityDriveDamageMixin {
    private static final String PHYSICAL_DRIVE_DAMAGE_PATH = "star_fantasy.physical_drive_damage";

    @ModifyArg(method="onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;)V", at=@At(value="INVOKE",
            target="Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"), index=0)
    private DamageSource starFantasy$applyDriveDamageSource(DamageSource originalSource) {
        EntityDrive self = (EntityDrive)((Object)this);
        Entity shooter = self.getShooter();
        if (self instanceof CrossDriveEntity crossDrive) {
            if (crossDrive.getDamageKind() == CrossDriveEntity.DamageKind.WITHER) {
                return starFantasy$createEntityDamageSource(DamageTypes.WITHER, self, shooter);
            }
            if (crossDrive.getDamageKind() == CrossDriveEntity.DamageKind.ORIGINAL && !EntityDriveDamageMixin.starFantasy$isPhysicalDriveDamage(self)) {
                return originalSource;
            }
            return starFantasy$createEntityDamageSource(DamageTypes.ARROW, self, shooter);
        }
        if (EntityDriveDamageMixin.starFantasy$isPhysicalDriveDamage(self)) {
            return starFantasy$createEntityDamageSource(DamageTypes.ARROW, self, shooter);
        }
        return originalSource;
    }

    private static boolean starFantasy$isPhysicalDriveDamage(EntityDrive drive) {
        return drive.getPersistentData().getBoolean(PHYSICAL_DRIVE_DAMAGE_PATH);
    }

    private static DamageSource starFantasy$createEntityDamageSource(ResourceKey<DamageType> damageType, EntityDrive projectile, Entity shooter) {
        Entity owner = shooter == null ? projectile : shooter;
        return new DamageSource(projectile.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageType), projectile, owner);
    }
}
