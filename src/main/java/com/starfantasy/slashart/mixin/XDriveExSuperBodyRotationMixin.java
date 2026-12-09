package com.starfantasy.slashart.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.slashart.client.XDriveExSuperPose;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntityRenderer.class)
public abstract class XDriveExSuperBodyRotationMixin {
    @ModifyVariable(method="setupRotations",at=@At("HEAD"),argsOnly=true,ordinal=1)
    private float starFantasy$bodyYaw(float original,LivingEntity entity,PoseStack poses,float age,float yaw,float partial){
        var angle=XDriveExSuperPose.lockedYaw(entity,partial);
        return angle==null?original:angle;
    }
}
