package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.art.XDriveExArt;
import com.starfantasy.slashart.art.HeavenfallSuperArt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class XDriveExMovementMixin {
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 starFantasy$limitComboMovement(Vec3 movement) {
        if ((Object)this instanceof LivingEntity user && com.starfantasy.slashart.mechanic.CinematicArtMotion.isScriptedMover(user)) return movement;
        if ((Object)this instanceof LivingEntity living && (HeavenfallSuperArt.isMovementLocked(living)
                || com.starfantasy.slashart.mechanic.CinematicArtMotion.isMovementLocked(living))) return Vec3.ZERO;
        return (Object)this instanceof Player player ? XDriveExArt.limitHorizontalMovement(player, movement) : movement;
    }
}
