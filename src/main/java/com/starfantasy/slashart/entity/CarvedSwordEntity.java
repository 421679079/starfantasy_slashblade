package com.starfantasy.slashart.entity;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class CarvedSwordEntity extends Entity {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(CarvedSwordEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CARRIED = SynchedEntityData.defineId(CarvedSwordEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(CarvedSwordEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> GROUND_YAW = SynchedEntityData.defineId(CarvedSwordEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(CarvedSwordEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    public long expires;
    public CarvedSwordEntity(EntityType<? extends CarvedSwordEntity> type, Level level) { super(type, level); noPhysics=true; setNoGravity(true); }
    @Override protected void defineSynchedData() { entityData.define(KIND,0); entityData.define(CARRIED,false); entityData.define(START,0L); entityData.define(GROUND_YAW,0F); entityData.define(OWNER,Optional.empty()); }
    public void configure(LivingEntity owner, int kind, Vec3 ground) {
        entityData.set(OWNER,Optional.of(owner.getUUID())); entityData.set(KIND,kind);
        entityData.set(START,level().getGameTime()); setPos(ground);
        entityData.set(GROUND_YAW,owner.getRandom().nextFloat()*360F);
        expires=level().getGameTime()+com.starfantasy.slashart.config.CarveMyFormsConfig.SWORD_DURATION.get();
    }
    public int kind() { return entityData.get(KIND); }
    public boolean carried() { return entityData.get(CARRIED); }
    public float groundYaw() { return entityData.get(GROUND_YAW); }
    public Optional<UUID> ownerId() { return entityData.get(OWNER); }
    public float age(float partial) { return level().getGameTime()-entityData.get(START)+partial; }
    public void recall() { entityData.set(CARRIED,true); expires=level().getGameTime()+com.starfantasy.slashart.config.CarveMyFormsConfig.SWORD_DURATION.get(); }
    public static Vec3 carriedOffset(float yaw, int kind) {
        double angle=Math.toRadians(yaw);
        return new Vec3(Math.cos(angle)*.85+Math.sin(angle)*.5,1.8-kind*.55,Math.sin(angle)*.85-Math.cos(angle)*.5);
    }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance<128*128; }
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(3,16,3); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
