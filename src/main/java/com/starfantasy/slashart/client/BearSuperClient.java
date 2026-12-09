package com.starfantasy.slashart.client;

import com.starfantasy.slashart.entity.bear.BearBladeEntity;
import com.starfantasy.slashart.mechanic.*;
import com.starfantasy.slashart.util.HeldBladeState;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade",value=Dist.CLIENT)
public final class BearSuperClient {
    private static final Map<Integer,BearBladeEntity> VISUALS=new HashMap<>();
    private static BearBladeEntity cameraCast,completed;
    private static ClientLevel cameraWorld;
    private static CameraType originalMode,appliedMode;
    private static double originalDistance,lastDistance,recoveryFrom;
    private static long recovery=-1;
    @SubscribeEvent public static void join(EntityJoinLevelEvent event){if(event.getLevel().isClientSide()&&event.getEntity() instanceof BearBladeEntity blade)VISUALS.put(blade.getId(),blade);}
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event){if(event.getLevel().isClientSide()&&event.getEntity() instanceof BearBladeEntity blade)VISUALS.remove(blade.getId(),blade);}
    @SubscribeEvent public static void unload(LevelEvent.Unload event){if(event.getLevel().isClientSide()){VISUALS.clear();reset(true);completed=null;}}
    public static boolean hasVisuals(){return !VISUALS.isEmpty();}
    public static BearBladeEntity current(Entity entity){
        if(!(entity instanceof net.minecraft.client.player.AbstractClientPlayer player)||!player.isAlive()||player.isRemoved())return null;
        var state=HeldBladeState.resolve(player);if(state==null||!(CinematicArtMotion.BEAR_SLOW.id().equals(state.getComboSeq())||CinematicArtMotion.BEAR_FAST.id().equals(state.getComboSeq())))return null;
        for(var blade:VISUALS.values())if(blade.level()==player.level()&&!blade.isRemoved()&&blade.belongsTo(player.getUUID())
                &&player.level().getGameTime()-blade.startTick()<BearSuperPresentation.POSE_END)return blade;
        return null;
    }
    public static Float yaw(Entity entity){var cast=current(entity);return cast==null?null:cast.facing();}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||cameraWorld!=null&&cameraWorld!=mc.level){reset(true);completed=null;}
        if(mc.level==null||mc.player==null)return;
        var cast=mc.getCameraEntity()==mc.player?current(mc.player):null;
        if((cast!=null||cameraCast!=null)&&!com.starfantasy.slashart.config.ClientConfig.cameraMotion()){
            completed=cast!=null?cast:cameraCast;reset(true);return;
        }
        if(cameraCast!=null){
            if(mc.options.getCameraType()!=appliedMode){completed=cameraCast;reset(false);return;}
            if(cast!=cameraCast&&recovery<0){recovery=mc.level.getGameTime();recoveryFrom=lastDistance;}
            double age=mc.level.getGameTime()-cameraCast.startTick();
            if(recovery>=0&&mc.level.getGameTime()-recovery>=BearSuperPresentation.BLEND||recovery<0&&age>=BearSuperPresentation.RETURN_END){completed=cameraCast;reset(true);return;}
            lastDistance=distance(0);return;
        }
        if(cast==null){completed=null;return;}
        if(cast==completed||mc.level.getGameTime()-cast.startTick()>=BearSuperPresentation.RETURN_END)return;
        cameraCast=cast;cameraWorld=mc.level;originalMode=mc.options.getCameraType();
        originalDistance=originalMode.isFirstPerson()?0:4;lastDistance=originalDistance;recovery=-1;
        appliedMode=originalMode.isFirstPerson()?CameraType.THIRD_PERSON_BACK:originalMode;
        mc.options.setCameraType(appliedMode);
    }
    public static double cameraDistance(double vanilla,float partial){return cameraCast==null?vanilla:distance(partial);}
    private static double distance(float partial){
        var level=Minecraft.getInstance().level;if(level==null)return originalDistance;
        if(recovery>=0)return recoveryFrom+(originalDistance-recoveryFrom)*BearSuperPresentation.smooth((level.getGameTime()-recovery+partial)/BearSuperPresentation.BLEND);
        return BearSuperPresentation.cameraDistance(level.getGameTime()-cameraCast.startTick()+partial,originalDistance);
    }
    private static void reset(boolean restore){
        var mc=Minecraft.getInstance();if(restore&&originalMode!=null&&mc.options.getCameraType()==appliedMode)mc.options.setCameraType(originalMode);
        cameraCast=null;cameraWorld=null;originalMode=appliedMode=null;recovery=-1;
    }
    private BearSuperClient(){}
}
