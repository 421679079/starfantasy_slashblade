package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.*;
import com.starfantasy.slashart.entity.CarvedSwordEntity;
import com.starfantasy.slashart.mechanic.CarvedSwordAnimation;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade",value=Dist.CLIENT)
public final class CarvedSwordRecallVisuals {
    private record Key(UUID owner,int kind){}
    private static final class Slot {
        CarvedSwordEntity sword;final long born;long seen;boolean burstPlayed;
        Slot(CarvedSwordEntity sword,long now){this.sword=sword;born=now;seen=now;}
    }
    private static final Map<Key,Slot> SLOTS=new HashMap<>();
    private record Spark(Vec3 position,Vec3 velocity,float size){}
    private record Burst(long born,int color,List<Spark> sparks){}
    private static final List<Burst> BURSTS=new ArrayList<>();
    private static ClientLevel world;
    private static final RenderType TYPE=CarvedSwordBaseRenderType.PARTICLES;
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new BufferBuilder(2048));
    public static int color(int kind){return switch(kind){case 0->0x62DCFF;case 1->0xB58AFF;default->0x74FF9C;};}
    private static boolean world(ClientLevel level){if(world!=level){SLOTS.clear();BURSTS.clear();world=level;}return level!=null;}
    private static Key key(CarvedSwordEntity sword){return sword.ownerId().map(owner->new Key(owner,sword.kind())).orElse(null);}
    public static Vec3 anchor(Player owner,int kind,float partial){float yaw=Mth.rotLerp(partial,owner.yBodyRotO,owner.yBodyRot);return owner.getPosition(partial).add(CarvedSwordEntity.carriedOffset(yaw,kind));}
    static void recall(CarvedSwordEntity sword,Vec3 from,int color){
        var level=Minecraft.getInstance().level;if(!world(level)||sword.level()!=level)return;
        Key key=key(sword);if(key==null)return;
        var owner=level.getPlayerByUUID(key.owner);if(owner==null||owner.isRemoved()||!owner.isAlive()||from.distanceToSqr(anchor(owner,key.kind,1))>32*32)return;
        long now=level.getGameTime();
        var slot=SLOTS.computeIfAbsent(key,k->new Slot(sword,now));slot.sword=sword;slot.seen=now;
        var matrix=new Matrix4f().rotateY((float)Math.toRadians(sword.groundYaw())).rotateX((float)(Math.PI/2));
        burst(from.add(0,-.25,0),matrix,color,owner.getRandom(),now,2.45F);
    }
    public static float carriedScale(CarvedSwordEntity sword,float partial){
        var level=Minecraft.getInstance().level;if(!world(level)||sword.level()!=level)return 1;
        Key key=key(sword);if(key==null)return 1;long now=level.getGameTime();
        var slot=SLOTS.computeIfAbsent(key,k->new Slot(sword,now));slot.sword=sword;slot.seen=now;
        return CarvedSwordAnimation.baseScale(now-slot.born+partial);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var level=Minecraft.getInstance().level;if(!world(level))return;
        long now=level.getGameTime();
        for(var entity:level.entitiesForRendering())if(entity instanceof CarvedSwordEntity sword&&sword.carried()&&!sword.isRemoved()){
            Key key=key(sword);if(key==null||level.getPlayerByUUID(key.owner)==null)continue;
            var slot=SLOTS.computeIfAbsent(key,k->new Slot(sword,now));slot.sword=sword;slot.seen=now;
        }
        for(var pair:SLOTS.entrySet()){
            var slot=pair.getValue();if(slot.burstPlayed||!slot.sword.isRemoved())continue;
            var owner=level.getPlayerByUUID(pair.getKey().owner);if(owner==null||!owner.isAlive())continue;
            boolean superMode=owner.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(s->{String combo=s.getComboSeq().toString();return combo.equals("star_fantasy:bear_slow")||combo.equals("star_fantasy:bear_fast");}).orElse(false);
            if(superMode){slot.burstPlayed=true;burst(owner,pair.getKey().kind,now);}
        }
        BURSTS.removeIf(b->now-b.born>=12);
        SLOTS.entrySet().removeIf(e->now-e.getValue().seen>2||level.getPlayerByUUID(e.getKey().owner)==null);

    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||BURSTS.isEmpty())return;
        var level=Minecraft.getInstance().level;if(level==null||world!=level)return;
        var pose=event.getPoseStack();var camera=event.getCamera().getPosition();pose.pushPose();
        var out=BUFFERS.getBuffer(TYPE);var matrix=pose.last().pose();
        var cameraRight=new org.joml.Vector3f(1,0,0).rotate(event.getCamera().rotation());
        var cameraUp=new org.joml.Vector3f(0,1,0).rotate(event.getCamera().rotation());
        Vec3 right=new Vec3(cameraRight.x,cameraRight.y,cameraRight.z),up=new Vec3(cameraUp.x,cameraUp.y,cameraUp.z);
        for(var burst:BURSTS){
            float age=level.getGameTime()-burst.born+event.getPartialTick(),alpha=.7F*(1-age/12)*(1-age/12);
            if(age<0||age>=12)continue;
            for(var spark:burst.sparks){
                Vec3 center=spark.position.add(spark.velocity.scale(age)).add(0,-.004*age*age,0).subtract(camera);
                if(center.lengthSqr()>128*128)continue;
                Vec3 r=right.scale(spark.size),u=up.scale(spark.size);
                emit(out,matrix,center.subtract(r).subtract(u),burst.color,alpha,0,1);
                emit(out,matrix,center.add(r).subtract(u),burst.color,alpha,1,1);
                emit(out,matrix,center.add(r).add(u),burst.color,alpha,1,0);
                emit(out,matrix,center.subtract(r).add(u),burst.color,alpha,0,0);
            }
        }
        pose.popPose();BUFFERS.endBatch(TYPE);
    }
    private static void burst(Player owner,int kind,long now){
        var random=owner.getRandom();Vec3 anchor=anchor(owner,kind,1);
        var matrix=new Matrix4f().rotateY((float)Math.toRadians(-owner.yBodyRot+90)).rotateX((float)Math.toRadians(-25+kind*25)).rotateZ((float)(Math.PI/2)).scale(.3F);
        burst(anchor,matrix,color(kind),random,now,3.45F);
    }
    private static void burst(Vec3 anchor,Matrix4f matrix,int color,RandomSource random,long now,float length){
        var sparks=new ArrayList<Spark>(20);
        for(int i=0;i<20;i++){
            var local=new org.joml.Vector3f((random.nextFloat()-.5F)*.18F,(random.nextFloat()-.5F)*.18F,-1.2F+random.nextFloat()*length);matrix.transformPosition(local);
            Vec3 direction=new Vec3(random.nextDouble()*2-1,random.nextDouble()*2-1,random.nextDouble()*2-1).normalize();
            sparks.add(new Spark(anchor.add(local.x,local.y,local.z),direction.scale(.06+random.nextDouble()*.09),.045F+random.nextFloat()*.04F));
        }
        BURSTS.add(new Burst(now,color,sparks));
    }
    private static void emit(VertexConsumer out,Matrix4f matrix,Vec3 p,int color,float alpha,float u,float v){out.vertex(matrix,(float)p.x,(float)p.y,(float)p.z).color((color>>16&255)/255F,(color>>8&255)/255F,(color&255)/255F,alpha).uv(u,v).uv2(LightTexture.FULL_BRIGHT).endVertex();}
    private CarvedSwordRecallVisuals(){}
}
