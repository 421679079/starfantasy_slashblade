package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import java.util.HashSet;
import java.util.Set;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.PlayMessages;

public final class CrossDriveEntity
extends EntityDrive implements SharedBladeVisual {
    private static final float BASE_TRACE_RADIUS = 0.45f;
    private static final EntityDataAccessor<Boolean> LIBRARY_VISUAL = SynchedEntityData.defineId(CrossDriveEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> VISUAL_ONLY = SynchedEntityData.defineId(CrossDriveEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BLADE_VARIANT = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> VISUAL_SCALE = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HITBOX_SCALE = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DAMAGE_KIND = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PHASE_THROUGH_BLOCKS = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RINGS_ACTIVE = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SLOW_ON_HIT = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> RING_LAUNCH_TICK = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RING_ORIGIN_X = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RING_ORIGIN_Y = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RING_ORIGIN_Z = SynchedEntityData.defineId(CrossDriveEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private final Set<Integer> hitTargetIds = new HashSet<Integer>();

    public CrossDriveEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public CrossDriveEntity(PlayMessages.SpawnEntity packet, Level level) {
        this((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), level);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LIBRARY_VISUAL, false);
        this.entityData.define(VISUAL_ONLY, false);
        this.entityData.define(BLADE_VARIANT, Integer.valueOf(BladeVariant.SCALED_DRIVE.id()));
        this.entityData.define(VISUAL_SCALE, Float.valueOf(1.0f));
        this.entityData.define(HITBOX_SCALE, Float.valueOf(1.0f));
        this.entityData.define(DAMAGE_KIND, Integer.valueOf(DamageKind.NORMAL.id()));
        this.entityData.define(PHASE_THROUGH_BLOCKS, Boolean.valueOf(false));
        this.entityData.define(RINGS_ACTIVE, Boolean.valueOf(false));
        this.entityData.define(SLOW_ON_HIT, Boolean.valueOf(false));
        this.entityData.define(RING_LAUNCH_TICK, Integer.valueOf(0));
        this.entityData.define(RING_ORIGIN_X, Float.valueOf(0.0f));
        this.entityData.define(RING_ORIGIN_Y, Float.valueOf(0.0f));
        this.entityData.define(RING_ORIGIN_Z, Float.valueOf(0.0f));
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("StarFantasyLibraryVisual", starFantasy$usesLibraryVisual());
        tag.putBoolean("VisualOnly", isVisualOnly());
        tag.putInt("BladeVariant", this.getBladeVariant().id());
        tag.putFloat("VisualScale", this.getVisualScale());
        tag.putFloat("HitboxScale", this.getHitboxScale());
        tag.putInt("DamageKind", this.getDamageKind().id());
        tag.putBoolean("PhaseThroughBlocks", this.phaseThroughBlocks());
        tag.putBoolean("RingsActive", this.ringsActive());
        tag.putBoolean("SlowOnHit", this.slowOnHit());
        tag.putInt("RingLaunchTick", this.getRingLaunchTick());
        tag.putDouble("RingOriginX", this.getRingOrigin().x);
        tag.putDouble("RingOriginY", this.getRingOrigin().y);
        tag.putDouble("RingOriginZ", this.getRingOrigin().z);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        starFantasy$setLibraryVisual(tag.getBoolean("StarFantasyLibraryVisual"));
        setVisualOnly(tag.getBoolean("VisualOnly"));
        this.setBladeVariant(BladeVariant.byId(tag.getInt("BladeVariant")));
        this.setVisualScale(tag.contains("VisualScale") ? tag.getFloat("VisualScale") : 1.0f);
        this.setHitboxScale(tag.contains("HitboxScale") ? tag.getFloat("HitboxScale") : 1.0f);
        this.setDamageKind(DamageKind.byId(tag.contains("DamageKind") ? tag.getInt("DamageKind") : 0));
        this.setPhaseThroughBlocks(tag.contains("PhaseThroughBlocks") && tag.getBoolean("PhaseThroughBlocks"));
        this.setRingsActive(tag.contains("RingsActive") && tag.getBoolean("RingsActive"));
        this.setSlowOnHit(tag.contains("SlowOnHit") && tag.getBoolean("SlowOnHit"));
        this.setRingLaunchTick(tag.contains("RingLaunchTick") ? tag.getInt("RingLaunchTick") : 0);
        this.setRingOrigin(new Vec3(tag.contains("RingOriginX") ? tag.getDouble("RingOriginX") : 0.0D, tag.contains("RingOriginY") ? tag.getDouble("RingOriginY") : 0.0D, tag.contains("RingOriginZ") ? tag.getDouble("RingOriginZ") : 0.0D));
    }

    public BladeVariant getBladeVariant() {
        return BladeVariant.byId((Integer)this.entityData.get(BLADE_VARIANT));
    }

    public void setBladeVariant(BladeVariant variant) {
        this.entityData.set(BLADE_VARIANT, Integer.valueOf(variant.id()));
    }

    public DamageKind getDamageKind() {
        return DamageKind.byId((Integer)this.entityData.get(DAMAGE_KIND));
    }

    public void setDamageKind(DamageKind damageKind) {
        this.entityData.set(DAMAGE_KIND, Integer.valueOf(damageKind.id()));
    }

    @Override public boolean starFantasy$usesLibraryVisual() { return this.entityData.get(LIBRARY_VISUAL); }
    @Override public void starFantasy$setLibraryVisual(boolean enabled) { this.entityData.set(LIBRARY_VISUAL, enabled); }

    public boolean isVisualOnly() { return this.entityData.get(VISUAL_ONLY); }

    public void setVisualOnly(boolean enabled) {
        this.entityData.set(VISUAL_ONLY, enabled);
        this.noPhysics = enabled;
    }

    @Override public void tick() {
        if (!isVisualOnly()) { super.tick(); return; }
        baseTick();
        Vec3 motion = getDeltaMovement();
        setPos(position().add(motion));
        setDeltaMovement(motion.scale(.99D));
        if (!level().isClientSide && tickCount >= getLifetime()) discard();
    }

    public float getVisualScale() {
        try {
            return ((Float)this.entityData.get(VISUAL_SCALE)).floatValue();
        }
        catch (IllegalStateException ignored) {
            return 1.0f;
        }
    }

    public void setVisualScale(float scale) {
        this.entityData.set(VISUAL_SCALE, Float.valueOf(scale));
    }

    public float getHitboxScale() {
        try {
            return ((Float)this.entityData.get(HITBOX_SCALE)).floatValue();
        }
        catch (IllegalStateException ignored) {
            return 1.0f;
        }
    }

    public void setHitboxScale(float scale) {
        this.entityData.set(HITBOX_SCALE, Float.valueOf(scale));
        this.refreshDimensions();
    }

    public boolean phaseThroughBlocks() {
        return (Boolean)this.entityData.get(PHASE_THROUGH_BLOCKS);
    }

    public void setPhaseThroughBlocks(boolean phaseThrough) {
        this.entityData.set(PHASE_THROUGH_BLOCKS, Boolean.valueOf(phaseThrough));
    }

    public boolean ringsActive() {
        return (Boolean)this.entityData.get(RINGS_ACTIVE);
    }

    public void setRingsActive(boolean ringsActive) {
        this.entityData.set(RINGS_ACTIVE, Boolean.valueOf(ringsActive));
    }

    public int getRingLaunchTick() {
        return (Integer)this.entityData.get(RING_LAUNCH_TICK);
    }

    public void setRingLaunchTick(int launchTick) {
        this.entityData.set(RING_LAUNCH_TICK, Integer.valueOf(launchTick));
    }

    public Vec3 getRingOrigin() {
        return new Vec3((Double)(double)(Float)this.entityData.get(RING_ORIGIN_X), (Double)(double)(Float)this.entityData.get(RING_ORIGIN_Y), (Double)(double)(Float)this.entityData.get(RING_ORIGIN_Z));
    }

    public void setRingOrigin(Vec3 origin) {
        this.entityData.set(RING_ORIGIN_X, Float.valueOf((float)origin.x));
        this.entityData.set(RING_ORIGIN_Y, Float.valueOf((float)origin.y));
        this.entityData.set(RING_ORIGIN_Z, Float.valueOf((float)origin.z));
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (VISUAL_ONLY.equals(key)) this.noPhysics = isVisualOnly();
        if (HITBOX_SCALE.equals(key)) {
            this.refreshDimensions();
        }
    }

    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(this.getHitboxScale());
    }

    @Override public AABB getBoundingBoxForCulling() {
        return isVisualOnly() && starFantasy$usesLibraryVisual()
                ? getBoundingBox().inflate((getBladeVariant() == BladeVariant.SCALED_DRIVE ? 12D : 5D) * getVisualScale())
                : super.getBoundingBoxForCulling();
    }

    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (!isVisualOnly() && !this.phaseThroughBlocks()) {
            super.onHitBlock(blockHitResult);
        }
    }

    public EntityHitResult getRayTrace(Vec3 startVec, Vec3 endVec) {
        if (isVisualOnly()) return null;
        float traceRadius = this.getTraceRadius();
        AABB searchBox = this.getActualHitboxEnvelope(startVec, endVec);
        EntityHitResult tracedHit = ProjectileUtil.getEntityHitResult((Level)this.level(), (Entity)this, (Vec3)startVec, (Vec3)endVec, (AABB)searchBox, this::canHitCandidate, (float)traceRadius);
        if (tracedHit != null) {
            return tracedHit;
        }
        return this.findOverlappingHit(startVec, searchBox, traceRadius);
    }

    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (isVisualOnly()) return;
        this.hitTargetIds.add(this.getTrackedTargetId(entityHitResult.getEntity()));
        if (this.slowOnHit() && entityHitResult.getEntity() instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(), 60, 0, false, false, false));
        }
        super.onHitEntity(entityHitResult);
    }

    public boolean slowOnHit() {
        return (Boolean)this.entityData.get(SLOW_ON_HIT);
    }

    public void setSlowOnHit(boolean slowOnHit) {
        this.entityData.set(SLOW_ON_HIT, Boolean.valueOf(slowOnHit));
    }

    public float getTraceRadius() {
        return 0.45f * this.getHitboxScale();
    }

    public AABB getActualHitboxEnvelope() {
        return this.getActualHitboxEnvelope(this.position(), this.position().add(this.getDeltaMovement()));
    }

    public AABB getActualHitboxEnvelope(Vec3 startVec, Vec3 endVec) {
        return new AABB(startVec, endVec).inflate((double)this.getTraceRadius());
    }

    private EntityHitResult findOverlappingHit(Vec3 startVec, AABB searchBox, float traceRadius) {
        EntityHitResult closestHit = null;
        double closestDistance = Double.MAX_VALUE;
        for (Entity entity : this.level().getEntities((Entity)this, searchBox, this::canHitCandidate)) {
            double distance;
            AABB inflatedBox = entity.getBoundingBox().inflate((double)traceRadius);
            if (!inflatedBox.contains(startVec) || (distance = startVec.distanceToSqr(entity.position())) >= closestDistance) continue;
            closestDistance = distance;
            closestHit = new EntityHitResult(entity, startVec);
        }
        return closestHit;
    }

    private boolean canHitCandidate(Entity entity) {
        if (entity.isSpectator() || !entity.isAlive() || !entity.isPickable() || entity == this.getShooter()) {
            return false;
        }
        return !this.hitTargetIds.contains(this.getTrackedTargetId(entity));
    }

    private int getTrackedTargetId(Entity entity) {
        if (entity instanceof PartEntity) {
            PartEntity partEntity = (PartEntity)entity;
            return partEntity.getParent().getId();
        }
        return entity.getId();
    }

    public static enum BladeVariant {
        VANILLA_DRIVE(0),
        SCALED_DRIVE(1);

        private final int id;

        private BladeVariant(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }

        public static BladeVariant byId(int id) {
            for (BladeVariant variant : BladeVariant.values()) {
                if (variant.id != id) continue;
                return variant;
            }
            return SCALED_DRIVE;
        }
    }

    public static enum DamageKind {
        NORMAL(0),
        WITHER(1),
        PHYSICAL(2),
        ORIGINAL(3);

        private final int id;

        private DamageKind(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }

        public static DamageKind byId(int id) {
            for (DamageKind damageKind : DamageKind.values()) {
                if (damageKind.id != id) continue;
                return damageKind;
            }
            return NORMAL;
        }
    }
}
