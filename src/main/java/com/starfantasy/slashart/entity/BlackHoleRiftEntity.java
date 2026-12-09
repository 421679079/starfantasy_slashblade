package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

public final class BlackHoleRiftEntity extends Entity {
    public static final int FORM_GROUND = 0;
    public static final int FORM_AIR = 1;

    private static final int NO_FADE_START_TICK = -1;
    private static final int DEFAULT_FADE_TICKS = 5;

    private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GROW_TICKS = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SEED = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PULL_RANGE = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PULL_STRENGTH = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> FADE_START_TICK = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FADE_TICKS = SynchedEntityData.defineId(BlackHoleRiftEntity.class, EntityDataSerializers.INT);

    private UUID ownerId;

    public BlackHoleRiftEntity(EntityType<? extends BlackHoleRiftEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public BlackHoleRiftEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(CSAEntityRegistry.BLACK_HOLE_RIFT.get(), level);
    }

    public static BlackHoleRiftEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new BlackHoleRiftEntity(packet, level);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(FORM, FORM_AIR);
        this.entityData.define(SIZE, 3.6F);
        this.entityData.define(LIFETIME, 60);
        this.entityData.define(GROW_TICKS, 5);
        this.entityData.define(SEED, this.random.nextFloat() * 1000.0F);
        this.entityData.define(PULL_RANGE, 8.0F);
        this.entityData.define(PULL_STRENGTH, 1.0F);
        this.entityData.define(FADE_START_TICK, NO_FADE_START_TICK);
        this.entityData.define(FADE_TICKS, DEFAULT_FADE_TICKS);
    }

    public void configure(int form, float size, int lifetimeTicks, int growTicks, double pullRange, double pullStrength, LivingEntity owner) {
        this.setForm(form);
        this.setRiftSize(size);
        this.setLifetime(lifetimeTicks);
        this.setGrowTicks(growTicks);
        this.setPullRange(pullRange);
        this.setPullStrength(pullStrength);
        this.setSeed(this.random.nextFloat() * 1000.0F);
        this.entityData.set(FADE_START_TICK, NO_FADE_START_TICK);
        this.entityData.set(FADE_TICKS, DEFAULT_FADE_TICKS);
        this.setOwner(owner);
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        if (!this.level().isClientSide()) {
            if (this.isFading()) {
                if (this.getFadeAge(0.0F) >= (float)this.getFadeTicks()) {
                    this.discard();
                }
                return;
            }
            if (this.getLifetime() > 0 && this.tickCount > this.getLifetime()) {
                this.startFadeOut(DEFAULT_FADE_TICKS);
                return;
            }
            this.pullTargets();
        }
    }

    public int getForm() {
        return this.entityData.get(FORM);
    }

    public void setForm(int form) {
        this.entityData.set(FORM, form == FORM_GROUND ? FORM_GROUND : FORM_AIR);
        this.refreshDimensions();
    }

    public float getRiftSize() {
        return this.entityData.get(SIZE);
    }

    public double getFrameCenterYOffset() {
        return getForm() == FORM_AIR ? -getRiftSize() / 6.0 : getRiftSize() * 0.5 - 3.0;
    }

    public void setRiftSize(float size) {
        this.entityData.set(SIZE, Math.max(0.5F, size));
        this.refreshDimensions();
    }

    public int getLifetime() {
        return this.entityData.get(LIFETIME);
    }

    public void setLifetime(int lifetimeTicks) {
        this.entityData.set(LIFETIME, Math.max(1, lifetimeTicks));
    }

    public int getGrowTicks() {
        return this.entityData.get(GROW_TICKS);
    }

    public void setGrowTicks(int growTicks) {
        this.entityData.set(GROW_TICKS, Math.max(1, growTicks));
    }

    public float getSeed() {
        return this.entityData.get(SEED);
    }

    public void setSeed(float seed) {
        this.entityData.set(SEED, seed);
    }

    public double getPullRange() {
        return this.entityData.get(PULL_RANGE);
    }

    public void setPullRange(double pullRange) {
        this.entityData.set(PULL_RANGE, (float)Math.max(0.0D, pullRange));
    }

    public double getPullStrength() {
        return this.entityData.get(PULL_STRENGTH);
    }

    public void setPullStrength(double pullStrength) {
        this.entityData.set(PULL_STRENGTH, (float)Math.max(0.0D, pullStrength));
    }

    public void setOwner(LivingEntity owner) {
        this.ownerId = owner == null ? null : owner.getUUID();
    }

    public LivingEntity getLivingOwner() {
        if (this.ownerId == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity owner = serverLevel.getEntity(this.ownerId);
        return owner instanceof LivingEntity living ? living : null;
    }

    public float getLifeProgress(float partialTick) {
        int lifetime = Math.max(1, this.getLifetime());
        return Math.min(1.0F, ((float)this.tickCount + partialTick) / (float)lifetime);
    }

    public void startFadeOut(int fadeTicks) {
        if (this.isFading()) {
            return;
        }
        this.entityData.set(FADE_TICKS, Math.max(1, fadeTicks));
        this.entityData.set(FADE_START_TICK, this.tickCount);
    }

    public boolean isFading() {
        return this.getFadeStartTick() >= 0;
    }

    public int getFadeStartTick() {
        return this.entityData.get(FADE_START_TICK);
    }

    public int getFadeTicks() {
        return Math.max(1, this.entityData.get(FADE_TICKS));
    }

    public float getFadeAlpha(float partialTick) {
        if (!this.isFading()) {
            return 1.0F;
        }
        float progress = this.getFadeAge(partialTick) / (float)this.getFadeTicks();
        return Math.max(0.0F, Math.min(1.0F, 1.0F - progress));
    }

    private float getFadeAge(float partialTick) {
        return Math.max(0.0F, (float)this.tickCount + partialTick - (float)this.getFadeStartTick());
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float size = this.getRiftSize();
        return EntityDimensions.scalable(size, size);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        Vec3 center = position().add(0, getFrameCenterYOffset(), 0);
        double halfDiagonal = getRiftSize() * Math.sqrt(0.5);
        return super.getBoundingBoxForCulling().minmax(new AABB(center, center).inflate(halfDiagonal));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FORM.equals(key) || SIZE.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setForm(tag.getInt("Form"));
        this.setRiftSize(tag.contains("Size") ? tag.getFloat("Size") : 3.6F);
        this.setLifetime(tag.contains("Lifetime") ? tag.getInt("Lifetime") : 60);
        this.setGrowTicks(tag.contains("GrowTicks") ? tag.getInt("GrowTicks") : 5);
        this.setSeed(tag.contains("Seed") ? tag.getFloat("Seed") : this.random.nextFloat() * 1000.0F);
        this.setPullRange(tag.contains("PullRange") ? tag.getFloat("PullRange") : 8.0F);
        this.setPullStrength(tag.contains("PullStrength") ? tag.getFloat("PullStrength") : 1.0F);
        this.entityData.set(FADE_START_TICK, tag.contains("FadeStartTick") ? tag.getInt("FadeStartTick") : NO_FADE_START_TICK);
        this.entityData.set(FADE_TICKS, tag.contains("FadeTicks") ? Math.max(1, tag.getInt("FadeTicks")) : DEFAULT_FADE_TICKS);
        if (tag.hasUUID("Owner")) {
            this.ownerId = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Form", this.getForm());
        tag.putFloat("Size", this.getRiftSize());
        tag.putInt("Lifetime", this.getLifetime());
        tag.putInt("GrowTicks", this.getGrowTicks());
        tag.putFloat("Seed", this.getSeed());
        tag.putFloat("PullRange", (float)this.getPullRange());
        tag.putFloat("PullStrength", (float)this.getPullStrength());
        tag.putInt("FadeStartTick", this.getFadeStartTick());
        tag.putInt("FadeTicks", this.getFadeTicks());
        if (this.ownerId != null) {
            tag.putUUID("Owner", this.ownerId);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double visibleDistance = 96.0D + (double)this.getRiftSize() * 32.0D;
        return distance < visibleDistance * visibleDistance;
    }

    private void pullTargets() {
        LivingEntity owner = this.getLivingOwner();
        double range = Math.max(0.0D, this.getPullRange());
        double pullStrengthMultiplier = Math.max(0.0D, this.getPullStrength());
        if (owner == null || range <= 0.0D || pullStrengthMultiplier <= 0.0D || !owner.isAlive()) {
            return;
        }
        Vec3 center = this.position();
        AABB searchBox = new AABB(center, center).inflate(range);
        Set<Integer> seen = new HashSet<>();
        for (Entity candidate : TargetSelector.getTargettableEntitiesWithinAABB(this.level(), owner, searchBox, range)) {
            LivingEntity target = BlackHoleRiftEntity.resolveLivingTarget(candidate);
            if (target == null || target == owner || !target.isAlive() || !seen.add(target.getId())) {
                continue;
            }
            if (!BlackHoleRiftEntity.isInRange(target.getBoundingBox(), center, range)
                    || !com.starfantasy.slashart.mechanic.PullTargetRules.canPull(target)) {
                continue;
            }
            Vec3 targetCenter = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
            Vec3 offset = center.subtract(targetCenter);
            double distance = Math.sqrt(offset.lengthSqr());
            if (distance < 1.0E-4D) {
                continue;
            }
            double closeness = 1.0D - Math.min(1.0D, distance / range);
            double strength = (0.08D + closeness * 0.22D) * pullStrengthMultiplier;
            Vec3 pull = offset.normalize().scale(strength);
            target.setDeltaMovement(target.getDeltaMovement().scale(0.55D).add(pull));
            target.hasImpulse = true;
            target.hurtMarked = true;
        }
    }

    private static LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof PartEntity<?> partEntity) {
            resolved = partEntity.getParent();
        }
        return resolved instanceof LivingEntity living ? living : null;
    }

    private static boolean isInRange(AABB box, Vec3 center, double range) {
        double dx = BlackHoleRiftEntity.distanceToInterval(center.x, box.minX, box.maxX);
        double dy = BlackHoleRiftEntity.distanceToInterval(center.y, box.minY, box.maxY);
        double dz = BlackHoleRiftEntity.distanceToInterval(center.z, box.minZ, box.maxZ);
        return dx * dx + dy * dy + dz * dz <= range * range;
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
