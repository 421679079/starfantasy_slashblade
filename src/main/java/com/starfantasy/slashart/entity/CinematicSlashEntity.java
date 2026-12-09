package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.registry.CSAEntityRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public final class CinematicSlashEntity extends Entity {
    public static final int LIFETIME = 10;
    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(CinematicSlashEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(CinematicSlashEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(CinematicSlashEntity.class, EntityDataSerializers.INT);
    private boolean mute, critical, circleSound;

    public CinematicSlashEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public CinematicSlashEntity(LivingEntity user, float roll, float scale, boolean mirrored, boolean mute, boolean critical) {
        this(CSAEntityRegistry.CINEMATIC_SLASH.get(), user.level());
        setPos(user.position().add(0, user.getBbHeight() * .75, 0).add(user.getLookAngle().scale(.3)));
        setYRot(user.getYRot() + (mirrored ? 180 : 0));
        yRotO = getYRot();
        entityData.set(ROLL, roll);
        entityData.set(SCALE, scale);
        this.mute = mute;
        this.critical = critical;
    }

    @Override protected void defineSynchedData() {
        entityData.define(ROLL, 0F);
        entityData.define(SCALE, 1F);
        entityData.define(COLOR, 0x555555);
    }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount == 2) {
            if(!circleSound)playSound(mute ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEvents.TRIDENT_THROW,
                    mute ? .5F : .8F, mute ? .4F / (.8F + random.nextFloat() * .4F) : .625F + random.nextFloat() * .1F);
            if (critical) playSound(SoundEvents.WITHER_HURT, .2F, .4F + random.nextFloat() * .25F);
        }
        if (tickCount > LIFETIME) discard();
    }

    public float roll() { return entityData.get(ROLL); }
    public static CinematicSlashEntity circleVisual(LivingEntity user,float yaw,int color){
        var slash=new CinematicSlashEntity(user,0,1,false,false,true);
        slash.setYRot(yaw);slash.yRotO=yaw;slash.setXRot(0);slash.xRotO=0;
        slash.setColor(color);slash.circleSound=true;
        return slash;
    }
    public float scale() { return entityData.get(SCALE); }
    public int color() { return entityData.get(COLOR); }
    public void setColor(int color) { entityData.set(COLOR, color & 0xFFFFFF); }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isAttackable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 128 * 128; }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Roll", roll()); tag.putFloat("Scale", scale());
        tag.putInt("Color", color());
        tag.putBoolean("Mute", mute); tag.putBoolean("Critical", critical);tag.putBoolean("CircleSound",circleSound);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(ROLL, tag.getFloat("Roll")); entityData.set(SCALE, tag.getFloat("Scale"));
        if (tag.contains("Color")) setColor(tag.getInt("Color"));
        mute = tag.getBoolean("Mute"); critical = tag.getBoolean("Critical");circleSound=tag.getBoolean("CircleSound");
    }
}
