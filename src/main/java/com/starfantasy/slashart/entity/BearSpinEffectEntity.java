package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.mechanic.BearSpinPattern;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class BearSpinEffectEntity extends Entity {
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(BearSpinEffectEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> SIZE=SynchedEntityData.defineId(BearSpinEffectEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANGLE=SynchedEntityData.defineId(BearSpinEffectEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(BearSpinEffectEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HITS=SynchedEntityData.defineId(BearSpinEffectEntity.class,EntityDataSerializers.INT);
    public BearSpinEffectEntity(EntityType<? extends BearSpinEffectEntity> type,Level level){
        super(type,level);noPhysics=true;setNoGravity(true);
    }
    @Override protected void defineSynchedData(){entityData.define(START,0L);entityData.define(SIZE,6F);entityData.define(ANGLE,0F);entityData.define(COLOR,0x62DCFF);entityData.define(HITS,0);}
    public void configure(Vec3 center,long start,float yaw,float size,int color){
        setPos(center);entityData.set(START,start);entityData.set(ANGLE,yaw);entityData.set(SIZE,size);entityData.set(COLOR,color&0xFFFFFF);
    }
    public float age(float partial){return level().getGameTime()-entityData.get(START)+partial;}
    public float size(){return entityData.get(SIZE);}
    public float yaw(){return entityData.get(ANGLE);}
    public int color(){return entityData.get(COLOR);}
    public int hits(){return entityData.get(HITS);}
    public void commit(int hits){entityData.set(HITS,Math.min(BearSpinPattern.HITS,Math.max(hits(),hits)));}
    @Override public void tick(){super.tick();if(!level().isClientSide&&age(0)>=BearSpinPattern.END+1)discard();}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isAttackable(){return false;}
    @Override public boolean shouldRenderAtSqrDistance(double distance){return distance<128*128;}
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(size()*1.5,20,size()*1.5);}
    @Override protected void readAdditionalSaveData(CompoundTag tag){}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
