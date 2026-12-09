package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.blade.PhantomSwordMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.CarvedSwordEntity;
import com.starfantasy.slashart.mechanic.CarvedSwordAnimation;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade",value=Dist.CLIENT)
public final class CarvedSwordBaseExit {
    private static final Map<CarvedSwordEntity,Entry> BASES=new IdentityHashMap<>();
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new BufferBuilder(1024));
    private static final PhantomSwordMeshRenderer MESH=new PhantomSwordMeshRenderer();
    private static final class Entry {
        Vec3 position;
        final int color;
        long closing=-1;
        float initialScale;
        float groundYaw,fallHeight;
        Entry(CarvedSwordEntity sword,int color){position=sword.position();this.color=color;}
    }
    static void track(CarvedSwordEntity sword,int color){
        var entry=BASES.computeIfAbsent(sword,e->new Entry(e,color));
        if(entry.closing<0)entry.position=sword.position();
        if(entry.closing<0){entry.groundYaw=sword.groundYaw();entry.fallHeight=CarvedSwordAnimation.swordHeight(sword.age(0));}
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        var level=Minecraft.getInstance().level;
        if(level==null){BASES.clear();return;}
        for(var entity:level.entitiesForRendering())if(entity instanceof CarvedSwordEntity sword&&!sword.carried()&&!sword.isRemoved())track(sword,CarvedSwordRecallVisuals.color(sword.kind()));
        var iterator=BASES.entrySet().iterator();
        while(iterator.hasNext()){
            var pair=iterator.next();var sword=pair.getKey();var entry=pair.getValue();
            if(sword.level()!=level){iterator.remove();continue;}
            if(entry.closing<0&&(sword.isRemoved()||sword.carried())){
                entry.closing=level.getGameTime();entry.initialScale=CarvedSwordAnimation.baseScale(sword.age(0));
                if(sword.carried())CarvedSwordRecallVisuals.recall(sword,entry.position.add(0,1.5,0),entry.color);
            }
            if(entry.closing>=0&&level.getGameTime()-entry.closing>=CarvedSwordAnimation.BASE_SCALE_TICKS)iterator.remove();
        }
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||BASES.isEmpty())return;
        var level=Minecraft.getInstance().level;if(level==null)return;
        var camera=event.getCamera().getPosition();var pose=event.getPoseStack();
        for(var pair:BASES.entrySet()){
            var sword=pair.getKey();var entry=pair.getValue();
            if(entry.closing<0||sword.level()!=level||entry.position.distanceToSqr(camera)>128*128)continue;
            float elapsed=level.getGameTime()-entry.closing+event.getPartialTick();
            float scale=CarvedSwordAnimation.baseExitScale(elapsed,entry.initialScale);
            pose.pushPose();pose.translate(entry.position.x-camera.x,entry.position.y-camera.y,entry.position.z-camera.z);
            if(scale>.001F)CarvedSwordAura.renderBase(pose,BUFFERS,entry.color,sword.age(event.getPartialTick()),scale);
            pose.pushPose();pose.translate(0,1.25+entry.fallHeight,0);pose.mulPose(Axis.YP.rotationDegrees(entry.groundYaw));pose.mulPose(Axis.XP.rotationDegrees(90));
            MESH.render(pose,BUFFERS,entry.color,CarvedSwordAnimation.exitAlpha(elapsed),true,0,sword.age(event.getPartialTick()));
            CarvedSwordOrbit.render(pose,BUFFERS,sword.kind(),entry.color,sword.age(event.getPartialTick()),CarvedSwordAnimation.exitAlpha(elapsed));
            pose.popPose();
            pose.popPose();
        }
        BUFFERS.endBatch(CarvedSwordBaseRenderType.BASE);
        BUFFERS.endBatch(SwordEffectRenderTypes.slashRibbon(CarvedSwordAura.ATLAS));
        BUFFERS.endBatch(SwordEffectRenderTypes.phantomSwordMesh(PhantomSwordMeshRenderer.TEXTURE));
        BUFFERS.endBatch(net.minecraft.client.renderer.RenderType.lightning());
    }
    private CarvedSwordBaseExit(){}
}
