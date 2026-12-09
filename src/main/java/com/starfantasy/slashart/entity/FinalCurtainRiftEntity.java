package com.starfantasy.slashart.entity;

import com.starfantasy.library.vfx.api.FinalCurtainVisual;
import com.starfantasy.slashart.config.DimensionalSlashExSettings.Shape;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.library.registry.StarFantasyLibrarySoundRegistry;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import mods.flammpfeil.slashblade.util.TargetSelector;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

public final class FinalCurtainRiftEntity extends Entity implements FinalCurtainVisual {
    public static final int ACTIVE_DURATION_TICKS = Shape.STANDARD.activeTicks;

    private static final int PULL_INTERVAL_TICKS = 60;
    private static final int PULL_DURATION_TICKS = 5;
    private static final int FADE_OUT_TICKS = 10;
    private static final float SOUND_VOLUME = 3.0F;

    private static final EntityDataAccessor<Float> SCALE =
            SynchedEntityData.defineId(FinalCurtainRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DEPTH_SCALE =
            SynchedEntityData.defineId(FinalCurtainRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SEED =
            SynchedEntityData.defineId(FinalCurtainRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Long> PULL_PULSE_START_TIME =
            SynchedEntityData.defineId(FinalCurtainRiftEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> FADE_START_TIME =
            SynchedEntityData.defineId(FinalCurtainRiftEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> FADE_DURATION_TICKS =
            SynchedEntityData.defineId(FinalCurtainRiftEntity.class, EntityDataSerializers.INT);

    private UUID ownerUuid;
    private Shape shape = Shape.STANDARD;
    private int activeDurationTicks = ACTIVE_DURATION_TICKS;
    private double pullDamage;
    private double explosionDamage;
    private boolean explosionResolved;
    private final Set<UUID> pullGuardTargets = new HashSet<>();

    public FinalCurtainRiftEntity(EntityType<? extends FinalCurtainRiftEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public FinalCurtainRiftEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(CSAEntityRegistry.FINAL_CURTAIN_RIFT.get(), level);
    }

    public static FinalCurtainRiftEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new FinalCurtainRiftEntity(packet, level);
    }

    public static FinalCurtainRiftEntity spawn(ServerLevel level, LivingEntity owner, Vec3 position,
                                                double pullDamage, double explosionDamage) {
        return spawn(level, owner, position, pullDamage, explosionDamage, Shape.STANDARD);
    }

    public static FinalCurtainRiftEntity spawn(ServerLevel level, LivingEntity owner, Vec3 position,
                                                double pullDamage, double explosionDamage, Shape shape) {
        FinalCurtainRiftEntity rift = new FinalCurtainRiftEntity(
                CSAEntityRegistry.FINAL_CURTAIN_RIFT.get(), level);
        rift.ownerUuid = owner.getUUID();
        rift.shape = shape;
        rift.activeDurationTicks = shape.activeTicks;
        rift.pullDamage = Math.max(0.0D, pullDamage);
        rift.explosionDamage = Math.max(0.0D, explosionDamage);
        rift.setPos(position);
        rift.setYRot(owner.getYRot());
        rift.yRotO = owner.getYRot();
        rift.entityData.set(SCALE, shape.riftScale);
        rift.entityData.set(SEED, level.random.nextFloat() * 1000.0F);
        rift.refreshDimensions();
        level.addFreshEntity(rift);
        level.playSound(null, position.x, position.y, position.z,
                StarFantasyLibrarySoundRegistry.FINAL_ART_START.get(), SoundSource.PLAYERS, SOUND_VOLUME, 1.0F);
        return rift;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SCALE, Shape.STANDARD.riftScale);
        this.entityData.define(DEPTH_SCALE, FinalCurtainVisual.DEFAULT_DEPTH_SCALE);
        this.entityData.define(SEED, this.random.nextFloat() * 1000.0F);
        this.entityData.define(PULL_PULSE_START_TIME, Long.MIN_VALUE);
        this.entityData.define(FADE_START_TIME, Long.MIN_VALUE);
        this.entityData.define(FADE_DURATION_TICKS, 1);
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.explosionResolved) {
            if (this.getLifeProgress(0.0F) >= 1.0F) {
                this.discard();
            }
            return;
        }

        int activeAge = this.tickCount - FinalCurtainVisual.SPAWN_TOTAL_TICKS;
        if (activeAge < 0) {
            return;
        }
        if (activeAge >= this.activeDurationTicks) {
            this.resolveExplosion(level);
            return;
        }

        int pullAge = activeAge % PULL_INTERVAL_TICKS;
        if (pullAge == 0) {
            this.triggerPullShockwave();
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    StarFantasyLibrarySoundRegistry.FINAL_ART_LOOP.get(), SoundSource.PLAYERS, SOUND_VOLUME, 1.0F);
            this.damageTargets(level, this.shape.pullRadius, this.pullDamage);
        }
        if (pullAge < PULL_DURATION_TICKS) {
            this.applyPullMovement(level, PULL_DURATION_TICKS - pullAge);
        }
        this.guardPulledTargets(level);
    }

    private void resolveExplosion(ServerLevel level) {
        this.explosionResolved = true;
        this.beginFadeOut(FADE_OUT_TICKS);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                StarFantasyLibrarySoundRegistry.FINAL_ART_END.get(), SoundSource.PLAYERS, SOUND_VOLUME, 1.0F);
        this.damageTargets(level, this.shape.explosionRadius, this.explosionDamage);
    }

    private void damageTargets(ServerLevel level, double radius, double damage) {
        if (damage <= 0.0D) {
            return;
        }
        LivingEntity owner = this.livingOwner(level);
        if (owner == null) {
            return;
        }
        TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
        AABB bounds = new AABB(this.position(), this.position()).inflate(radius);
        var source = DamageScalingHelper.meleeDamageSource(owner);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds,
                candidate -> candidate != owner
                        && candidate.isAlive()
                        && attackable.test(owner, candidate)
                        && intersectsSphere(candidate.getBoundingBox(), this.position(), radius))) {
            AttackManager.doAttackWith(source, (float) damage, target, true, true);
        }
    }

    private void applyPullMovement(ServerLevel level, int remainingTicks) {
        LivingEntity owner = this.livingOwner(level);
        if (owner == null) {
            return;
        }
        TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
        AABB bounds = new AABB(this.position(), this.position()).inflate(this.shape.pullRadius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds,
                candidate -> candidate != owner
                        && candidate.isAlive()
                        && attackable.test(owner, candidate)
                        && intersectsSphere(candidate.getBoundingBox(), this.position(), this.shape.pullRadius)
                        && com.starfantasy.slashart.mechanic.PullTargetRules.canPull(candidate))) {
            Vec3 toCenter = this.position().subtract(target.position());
            double distance = toCenter.length();
            if (distance <= 1.0E-6D) {
                target.setDeltaMovement(Vec3.ZERO);
                target.hurtMarked = true;
                target.hasImpulse = true;
                continue;
            }
            target.setDeltaMovement(toCenter.scale(1.0D / Math.max(1, remainingTicks)));
            target.hurtMarked = true;
            target.hasImpulse = true;
            this.pullGuardTargets.add(target.getUUID());
        }
    }

    private void guardPulledTargets(ServerLevel level) {
        Iterator<UUID> iterator = this.pullGuardTargets.iterator();
        while (iterator.hasNext()) {
            Entity entity = level.getEntity(iterator.next());
            if (!(entity instanceof LivingEntity target) || !com.starfantasy.slashart.mechanic.PullTargetRules.canPull(target)) {
                iterator.remove();
                continue;
            }

            Vec3 toCenter = this.position().subtract(target.position());
            double distance = toCenter.length();
            if (distance <= 1.0E-6D) {
                target.setDeltaMovement(Vec3.ZERO);
                target.hurtMarked = true;
                target.hasImpulse = true;
                iterator.remove();
                continue;
            }

            Vec3 direction = toCenter.scale(1.0D / distance);
            Vec3 velocity = target.getDeltaMovement();
            double inwardSpeed = velocity.dot(direction);
            if (inwardSpeed <= 0.0D) {
                iterator.remove();
                continue;
            }

            Vec3 clampedVelocity = clampInwardVelocity(velocity, direction, distance);
            if (!clampedVelocity.equals(velocity)) {
                target.setDeltaMovement(clampedVelocity);
                target.hurtMarked = true;
                target.hasImpulse = true;
            }
        }
    }

    private LivingEntity livingOwner(ServerLevel level) {
        if (this.ownerUuid == null) {
            return null;
        }
        Entity owner = level.getEntity(this.ownerUuid);
        return owner instanceof LivingEntity living && living.isAlive() && living.level() == level ? living : null;
    }

    private void triggerPullShockwave() {
        this.entityData.set(PULL_PULSE_START_TIME, this.level().getGameTime());
    }

    private void beginFadeOut(int durationTicks) {
        this.entityData.set(FADE_DURATION_TICKS, Math.max(1, durationTicks));
        this.entityData.set(FADE_START_TIME, this.level().getGameTime());
    }

    @Override
    public float pullShockwaveAge(float partialTick) {
        long start = this.entityData.get(PULL_PULSE_START_TIME);
        return start == Long.MIN_VALUE
                ? Float.POSITIVE_INFINITY
                : Math.max(0.0F, this.level().getGameTime() + partialTick - start);
    }

    @Override
    public float getRiftScale() {
        return this.entityData.get(SCALE);
    }

    @Override
    public float getDepthScale() {
        return this.entityData.get(DEPTH_SCALE);
    }

    @Override
    public float getSeed() {
        return this.entityData.get(SEED);
    }

    @Override
    public float getLifeProgress(float partialTick) {
        long fadeStartTime = this.entityData.get(FADE_START_TIME);
        if (fadeStartTime == Long.MIN_VALUE) {
            return 0.0F;
        }
        float elapsed = this.level().getGameTime() - fadeStartTime + partialTick;
        return Mth.clamp(elapsed / this.entityData.get(FADE_DURATION_TICKS), 0.0F, 1.0F);
    }

    public boolean isExplosionVisualActive() {
        return this.entityData.get(FADE_START_TIME) != Long.MIN_VALUE;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float scale = this.getRiftScale();
        return EntityDimensions.scalable(
                FinalCurtainVisual.BASE_WIDTH * scale,
                FinalCurtainVisual.BASE_WIDTH * 0.5F * scale);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double scale = this.getRiftScale();
        double width = FinalCurtainVisual.BASE_WIDTH * scale;
        double halfDiagonal = width * Math.sqrt(2.0D) * 0.5D;
        double worldDepth = Math.max(1.5D, FinalCurtainVisual.BASE_WIDTH * this.getDepthScale()) * scale;
        double topHeight = Math.max(FinalCurtainVisual.BASE_WIDTH * 0.5D,
                FinalCurtainVisual.SPAWN_DROP_HEIGHT + 3.0D) * scale;
        return new AABB(
                this.getX() - halfDiagonal, this.getY() - worldDepth, this.getZ() - halfDiagonal,
                this.getX() + halfDiagonal, this.getY() + topHeight, this.getZ() + halfDiagonal);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double visibleDistance = 160.0D + FinalCurtainVisual.BASE_WIDTH * this.getRiftScale() * 24.0D;
        return distance < visibleDistance * visibleDistance;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
        this.shape = tag.getBoolean("FinalArt") ? Shape.FINAL_ART : Shape.STANDARD;
        this.entityData.set(SCALE, this.shape.riftScale);
        this.refreshDimensions();
        this.activeDurationTicks = Math.max(1,
                tag.contains("ActiveDuration") ? tag.getInt("ActiveDuration") : this.shape.activeTicks);
        this.pullDamage = Math.max(0.0D, tag.getDouble("PullDamage"));
        this.explosionDamage = Math.max(0.0D, tag.getDouble("ExplosionDamage"));
        this.explosionResolved = tag.getBoolean("ExplosionResolved");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
        tag.putBoolean("FinalArt", this.shape == Shape.FINAL_ART);
        tag.putInt("ActiveDuration", this.activeDurationTicks);
        tag.putDouble("PullDamage", this.pullDamage);
        tag.putDouble("ExplosionDamage", this.explosionDamage);
        tag.putBoolean("ExplosionResolved", this.explosionResolved);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private static Vec3 clampInwardVelocity(Vec3 velocity, Vec3 direction, double maxInwardSpeed) {
        double inwardSpeed = velocity.dot(direction);
        if (inwardSpeed <= maxInwardSpeed) {
            return velocity;
        }
        return velocity.subtract(direction.scale(inwardSpeed - maxInwardSpeed));
    }

    private static boolean intersectsSphere(AABB box, Vec3 center, double radius) {
        double dx = distanceToInterval(center.x, box.minX, box.maxX);
        double dy = distanceToInterval(center.y, box.minY, box.maxY);
        double dz = distanceToInterval(center.z, box.minZ, box.maxZ);
        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }

    private static double distanceToInterval(double value, double min, double max) {
        if (value < min) {
            return min - value;
        }
        if (value > max) {
            return value - max;
        }
        return 0.0D;
    }
}
