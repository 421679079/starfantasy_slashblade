package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.art.XDriveExSuperArt;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class XDriveExSuperEntity extends Entity {
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> BURST=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> YAW=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RADIUS=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> POSE=SynchedEntityData.defineId(XDriveExSuperEntity.class,EntityDataSerializers.BOOLEAN);
    public XDriveExSuperEntity(EntityType<? extends XDriveExSuperEntity> type,Level level) {super(type,level); noPhysics=true;setNoGravity(true);}
    public XDriveExSuperEntity(ServerLevel level,LivingEntity user,Vec3 origin,float yaw,int color,double radius,long start) {
        this(CSAEntityRegistry.X_DRIVE_EX_SUPER_EFFECT.get(),level);setPos(origin);
        entityData.set(OWNER,user.getId());entityData.set(YAW,yaw);entityData.set(COLOR,color&0xFFFFFF);
        entityData.set(RADIUS,(float)radius);entityData.set(START,start);
    }
    public double age(float partial) {return level().getGameTime()-entityData.get(START)+partial;}
    public double burstAge(float partial) {return entityData.get(BURST)<0?-1:level().getGameTime()-entityData.get(BURST)+partial;}
    public int ownerId(){return entityData.get(OWNER);} public int color(){return entityData.get(COLOR);}
    public float castYaw(){return entityData.get(YAW);} public float radius(){return entityData.get(RADIUS);}
    public boolean poseLocked(){return entityData.get(POSE)&&age(0)<XDriveExSuperArt.END;}
    public Vec3 endpoint(){return position().add(Vec3.directionFromRotation(0,castYaw()).scale(XDriveExSuperArt.DISTANCE));}
    public void burst(long tick){entityData.set(BURST,tick);} public void releasePose(){entityData.set(POSE,false);}
    @Override public void tick(){super.tick();if(!level().isClientSide&&(age(0)>130||burstAge(0)>52))discard();}
    @Override public AABB getBoundingBoxForCulling(){return new AABB(position(),endpoint()).inflate(radius()*2+12);}
    @Override public boolean shouldRenderAtSqrDistance(double d){return d<256*256;}
    @Override public boolean isPickable(){return false;}
    @Override protected void defineSynchedData(){entityData.define(START,0L);entityData.define(BURST,-1L);entityData.define(OWNER,-1);entityData.define(COLOR,0x34EDC5);entityData.define(YAW,0F);entityData.define(RADIUS,20F);entityData.define(POSE,true);}
    @Override protected void readAdditionalSaveData(CompoundTag tag){} @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
