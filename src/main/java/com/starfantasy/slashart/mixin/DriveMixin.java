package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.art.SectorSlashDriveArt;
import com.starfantasy.slashart.art.SectorSlashDriveFinalArt;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import mods.flammpfeil.slashblade.slasharts.Drive;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Drive.class})
public abstract class DriveMixin {
    @Inject(method={"doSlash(Lnet/minecraft/world/entity/LivingEntity;FFIILnet/minecraft/world/phys/Vec3;ZDLmods/flammpfeil/slashblade/util/KnockBacks;F)Lmods/flammpfeil/slashblade/entity/EntityDrive;"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private static void starFantasy$cancelVanillaDriveForSectorSlashDrive(LivingEntity user, float roll, float rotationOffset, int lifetime, int color, Vec3 offset, boolean critical, double damage, KnockBacks knockBack, float speed, CallbackInfoReturnable<EntityDrive> cir) {
        if (SectorSlashDriveArt.shouldCancelVanillaDriveBlade(user) || SectorSlashDriveFinalArt.shouldCancelVanillaDriveBlade(user)) {
            cir.setReturnValue(null);
        }
    }
}
