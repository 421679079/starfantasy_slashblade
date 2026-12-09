package com.starfantasy.slashart.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class CarvePlungeEffectEntity extends Entity {
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(CarvePlungeEffectEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> SIZE=SynchedEntityData.defineId(CarvePlungeEffectEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANGLE=SynchedEntityData.defineId(CarvePlungeEffectEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(CarvePlungeEffectEntity.class,EntityDataSerializers.INT);
    public CarvePlungeEffectEntity(EntityType<? extends CarvePlungeEffectEntity> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
    @Override protected void defineSynchedData(){entityData.define(START,0L);entityData.define(SIZE,2F);entityData.define(ANGLE,0F);entityData.define(COLOR,0x62DCFF);}
    public void configure(Vec3 center,long start,float yaw,float diagonal,int color){setPos(center);entityData.set(START,start);entityData.set(ANGLE,yaw);entityData.set(SIZE,diagonal);entityData.set(COLOR,color&0xFFFFFF);}
    public float age(float partial){return level().getGameTime()-entityData.get(START)+partial;}
    public float size(){return entityData.get(SIZE);}
    public float yaw(){return entityData.get(ANGLE);}
    public int color(){return entityData.get(COLOR);}
    @Override public void tick(){super.tick();if(!level().isClientSide&&age(0)>=24)discard();}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isAttackable(){return false;}
    @Override public boolean shouldRenderAtSqrDistance(double distance){return distance<128*128;}
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(size(),size()*3+14,size());}
    @Override protected void readAdditionalSaveData(CompoundTag tag){}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
