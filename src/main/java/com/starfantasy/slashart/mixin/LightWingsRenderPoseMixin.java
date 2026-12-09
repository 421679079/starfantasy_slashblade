package com.starfantasy.slashart.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.slashart.client.LightWingsClient;
import com.starfantasy.slashart.mechanic.LightWingsFlight;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class LightWingsRenderPoseMixin {
    @Unique private final Deque<Entity> starFantasy$wingRolls=new ArrayDeque<>();
    @Inject(method="render",at=@At("HEAD"))
    private void starFantasy$roll(Entity entity,double x,double y,double z,float yaw,float partial,PoseStack pose,MultiBufferSource buffer,int light,CallbackInfo ci){
        if(entity instanceof Player p&&LightWingsFlight.active(p)){
            starFantasy$wingRolls.push(p);pose.pushPose();LightWingsClient.rotate(p,pose,partial);
        }
    }
    @Inject(method="render",at=@At("RETURN"))
    private void starFantasy$unroll(Entity entity,double x,double y,double z,float yaw,float partial,PoseStack pose,MultiBufferSource buffer,int light,CallbackInfo ci){
        if(starFantasy$wingRolls.peek()==entity){starFantasy$wingRolls.pop();pose.popPose();}
    }
}
