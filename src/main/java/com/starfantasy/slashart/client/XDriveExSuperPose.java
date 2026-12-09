package com.starfantasy.slashart.client;

import com.starfantasy.slashart.art.XDriveExSuperArt;
import com.starfantasy.slashart.entity.XDriveExSuperEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade", value=Dist.CLIENT)
public final class XDriveExSuperPose {
    private static final Map<Integer,XDriveExSuperEntity> VISUALS=new HashMap<>();
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){if(e.getLevel().isClientSide()&&e.getEntity() instanceof XDriveExSuperEntity v)VISUALS.put(v.getId(),v);}
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent e){if(e.getLevel().isClientSide()&&e.getEntity() instanceof XDriveExSuperEntity v)VISUALS.remove(v.getId(),v);}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel().isClientSide())VISUALS.clear();}
    public static boolean hasVisuals(){return !VISUALS.isEmpty();}
    public static XDriveExSuperEntity current(Entity player){
        if(!(player instanceof net.minecraft.client.player.AbstractClientPlayer))return null;
        for(var v:VISUALS.values()) if(v.level()==player.level()&&!v.isRemoved()&&v.ownerId()==player.getId()&&v.poseLocked()){
            if(!(player instanceof LivingEntity user))continue;
            var state=com.starfantasy.slashart.util.HeldBladeState.resolve(user);
            if(state!=null&&(com.starfantasy.slashart.mechanic.CinematicArtMotion.X_DRIVE_WINDUP.id().equals(state.getComboSeq())
                    ||com.starfantasy.slashart.mechanic.CinematicArtMotion.X_DRIVE_RAPID.id().equals(state.getComboSeq())))return v;
        }
        return null;
    }
    public static double displacement(double age){
        double p=(age-XDriveExSuperArt.WINDUP)/XDriveExSuperArt.DASH;
        return p>0&&p<1?Math.sin(p*Math.PI)*XDriveExSuperArt.DISTANCE:0;
    }
    public static Vec3 offset(Entity player,float partial){
        var v=current(player);return v==null?Vec3.ZERO:Vec3.directionFromRotation(0,v.castYaw()).scale(displacement(v.age(partial)));
    }
    public static float yaw(XDriveExSuperEntity v,float partial){
        return v.castYaw()+(v.age(partial)>=XDriveExSuperArt.WINDUP+XDriveExSuperArt.DASH/2.0?180:0);
    }
    public static float[] lock(Entity entity,float partial){
        Float locked=lockedYaw(entity,partial);if(locked==null||!(entity instanceof LivingEntity e))return null;
        float[] old={e.getYRot(),e.yRotO,e.yBodyRot,e.yBodyRotO,e.yHeadRot,e.yHeadRotO,e.getXRot(),e.xRotO};
        float angle=locked;
        e.setYRot(angle);e.yRotO=angle;e.yBodyRot=e.yBodyRotO=e.yHeadRot=e.yHeadRotO=angle;e.setXRot(0);e.xRotO=0;
        return old;
    }
    public static Float lockedYaw(Entity entity,float partial){var cast=current(entity);if(cast!=null)return yaw(cast,partial);return BearSuperClient.yaw(entity);}
    public static void restore(Entity entity,float[] old){
        if(old==null||!(entity instanceof LivingEntity e))return;
        e.setYRot(old[0]);e.yRotO=old[1];e.yBodyRot=old[2];e.yBodyRotO=old[3];e.yHeadRot=old[4];e.yHeadRotO=old[5];e.setXRot(old[6]);e.xRotO=old[7];
    }
    private XDriveExSuperPose(){}
}
