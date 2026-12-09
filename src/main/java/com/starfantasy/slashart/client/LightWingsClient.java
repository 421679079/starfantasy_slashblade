package com.starfantasy.slashart.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.StarFantasyDeferredWorldRenderer;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import com.starfantasy.slashart.client.renderer.XDriveExSuperMesh;
import com.starfantasy.slashart.mechanic.LightWingsFlight;
import com.starfantasy.slashart.network.*;
import java.util.*;
import mods.flammpfeil.slashblade.client.SlashBladeKeyMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade",value=Dist.CLIENT)
public final class LightWingsClient {
    private static final Map<UUID,LightWingsStateMessage> STATES=new HashMap<>();
    private static boolean special,use,jump;private static Object world;
    private static long retryAt;
    private LightWingsClient() {}
    public static void accept(LightWingsStateMessage message){
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        if(world!=mc.level){clear();world=mc.level;}
        boolean was=STATES.containsKey(message.owner());
        LightWingsFlight.clientState(message.owner(),message.state());
        var entity=mc.level.getEntity(message.entityId());
        if(message.state().active()){
            STATES.put(message.owner(),message);
            if(!was&&mc.player!=null&&message.owner().equals(mc.player.getUUID()))use=false;
            if(entity instanceof Player p){p.stopUsingItem();p.startFallFlying();}
        }else{
            STATES.remove(message.owner());
            if(was&&entity instanceof Player p){p.stopFallFlying();p.setDeltaMovement(Vec3.ZERO);}
            if(mc.player!=null&&message.owner().equals(mc.player.getUUID()))retryAt=mc.level.getGameTime()+20;
        }
    }
    public static void clear(){STATES.clear();LightWingsFlight.clearClientState();special=use=jump=false;retryAt=0;}
    @SubscribeEvent public static void leave(net.minecraftforge.event.entity.EntityLeaveLevelEvent e){
        if(e.getLevel()==world&&e.getLevel().isClientSide()&&e.getEntity() instanceof Player p){
            STATES.remove(p.getUUID());
            LightWingsFlight.clientState(p.getUUID(),new LightWingsFlight.Snapshot(false,0,-100,false,0));
        }
    }
    private static void send(int action){CSANetwork.INSTANCE.sendToServer(new LightWingsInputMessage(action));}
    private static void stopLocal(Player p){
        send(LightWingsInputMessage.STOP);LightWingsFlight.clientState(p.getUUID(),new LightWingsFlight.Snapshot(false,0,-100,false,0));
        STATES.remove(p.getUUID());p.stopFallFlying();p.setDeltaMovement(Vec3.ZERO);retryAt=p.level().getGameTime()+20;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.START)return;
        var mc=Minecraft.getInstance();if(world!=mc.level){clear();world=mc.level;}
        var p=mc.player;if(p==null)return;
        boolean s=SlashBladeKeyMappings.KEY_SPECIAL_MOVE.isDown(),u=mc.options.keyUse.isDown(),j=mc.options.keyJump.isDown();
        boolean active=LightWingsFlight.active(p);
        if(active&&(!LightWingsFlight.eligible(p)||!p.isAlive()||p.isPassenger()||p.onGround()
                ||(mc.screen==null&&(j&&!jump||s&&!special))
                ||LightWingsFlight.blocked(p,p.getLookAngle().scale(LightWingsFlight.speed(LightWingsFlight.snapshot(p),mc.level.getGameTime()))))){
            stopLocal(p);active=false;
        }else if(!active&&mc.screen==null&&s&&!special&&!p.onGround()&&!mc.options.keyShift.isDown()
                &&LightWingsFlight.eligible(p)&&mc.level.getGameTime()>=retryAt){send(LightWingsInputMessage.TOGGLE);}
        if(active){
            if(mc.screen!=null&&use){send(LightWingsInputMessage.RELEASE);use=false;}
            else if(mc.screen==null&&u!=use)send(u?LightWingsInputMessage.PRESS:LightWingsInputMessage.RELEASE);
        }
        special=s;use=mc.screen==null&&u;jump=j;
        STATES.entrySet().removeIf(entry->{
            var entity=mc.level.getEntity(entry.getValue().entityId());
            if(entity!=null&&!entity.getUUID().equals(entry.getKey())){LightWingsFlight.clientState(entry.getKey(),new LightWingsFlight.Snapshot(false,0,-100,false,0));return true;}
            return false;
        });
    }
    @SubscribeEvent public static void interaction(InputEvent.InteractionKeyMappingTriggered e){
        var p=Minecraft.getInstance().player;
        if(p!=null&&LightWingsFlight.active(p)&&e.isUseItem()){e.setCanceled(true);e.setSwingHand(false);}
    }
    public static float roll(Player p,float partial){
        if(!LightWingsFlight.active(p))return 0;
        double t=(p.level().getGameTime()-LightWingsFlight.snapshot(p).dash()+partial)/10;
        if(t<=0||t>=1)return 0;return (float)(360*t*t*(3-2*t));
    }
    public static void rotate(Player p,PoseStack pose,float partial){
        float angle=roll(p,partial);if(angle==0)return;
        Vec3 axis=p.getLookAngle();pose.translate(0,p.getBbHeight()*.5,0);
        pose.mulPose(new Quaternionf().rotationAxis((float)Math.toRadians(angle),new Vector3f((float)axis.x,(float)axis.y,(float)axis.z)));
        pose.translate(0,-p.getBbHeight()*.5,0);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||StarFantasyShaderCompat.isRenderingShaderShadowPass())return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        var pose=e.getPoseStack();var buffer=mc.renderBuffers().bufferSource();var camera=e.getCamera().getPosition();
        for(var message:List.copyOf(STATES.values())){
            Entity entity=mc.level.getEntity(message.entityId());
            if(!(entity instanceof Player p)||!p.getUUID().equals(message.owner())||!p.isAlive()||!LightWingsFlight.active(p))continue;
            float partial=e.getPartialTick();Vec3 position=p.getPosition(partial);
            pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);
            pose.translate(position.x,position.y,position.z);renderWings(p,partial,pose,buffer);pose.popPose();
        }
    }
    public static void renderWings(Player p,float partial,PoseStack pose,MultiBufferSource buffers){
        float yaw=Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot),pitch=p.getXRot();
        float flight=p.getFallFlyingTicks()+partial,blend=Mth.clamp(flight*flight/100F,0,1);
        Vec3 view=p.getViewVector(partial),velocity=p instanceof net.minecraft.client.player.AbstractClientPlayer client
                ?client.getDeltaMovementLerped(partial):p.getDeltaMovement();float bank=0;
        double lengths=velocity.horizontalDistanceSqr()*view.horizontalDistanceSqr();
        if(lengths>1e-8){double dot=(velocity.x*view.x+velocity.z*view.z)/Math.sqrt(lengths);
            bank=(float)(Math.signum(velocity.x*view.z-velocity.z*view.x)*Math.acos(Mth.clamp(dot,-1,1)));}
        float age=(float)(p.level().getGameTime()-LightWingsFlight.snapshot(p).started()+partial);
        pose.pushPose();rotate(p,pose,partial);
        drawWings(pose,buffers,yaw,pitch,blend,bank,age,LightWingsFlight.snapshot(p).color());pose.popPose();
    }
    public static void wingPose(PoseStack pose,float yaw,float pitch,float blend,float bank){
        pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(blend*(-90-pitch)));pose.mulPose(Axis.YP.rotation(bank));
        pose.scale(-.9375F,-.9375F,.9375F);pose.translate(0,-1.501,0);
        pose.translate(0,-.20,.22);
        pose.scale(1/.9375F,1/.9375F,-1/.9375F);
    }
    private static void drawWings(PoseStack pose,MultiBufferSource buffers,float yaw,float pitch,float blend,float bank,float age,int color){
        if(StarFantasyDeferredWorldRenderer.shouldDefer()){
            StarFantasyDeferredWorldRenderer.defer(pose,(restored,deferred)->drawWings(restored,deferred,yaw,pitch,blend,bank,age,color));return;
        }
        pose.pushPose();wingPose(pose,yaw,pitch,blend,bank);
        XDriveExSuperMesh.drawFlightWings(pose.last().pose(),age,color);pose.popPose();
    }
}
