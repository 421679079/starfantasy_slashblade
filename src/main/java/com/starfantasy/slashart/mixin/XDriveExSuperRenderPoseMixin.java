package com.starfantasy.slashart.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.slashart.client.XDriveExSuperPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class XDriveExSuperRenderPoseMixin {
    @Unique private final java.util.Deque<float[]> starFantasy$poseStack=new java.util.ArrayDeque<>();
    @Unique private final java.util.Deque<Entity> starFantasy$owners=new java.util.ArrayDeque<>();
    @Inject(method="render",at=@At("HEAD"))
    private void starFantasy$lock(Entity entity,double x,double y,double z,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light,CallbackInfo ci){
        float[] old=XDriveExSuperPose.lock(entity,partial);if(old==null)return;
        starFantasy$poseStack.push(old);starFantasy$owners.push(entity);
        var offset=XDriveExSuperPose.offset(entity,partial);
        poses.pushPose();poses.translate(offset.x,offset.y,offset.z);
    }
    @Inject(method="render",at=@At("RETURN"))
    private void starFantasy$restore(Entity entity,double x,double y,double z,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light,CallbackInfo ci){
        if(starFantasy$owners.peek()!=entity)return;
        starFantasy$owners.pop();poses.popPose();XDriveExSuperPose.restore(entity,starFantasy$poseStack.pop());
    }
}
