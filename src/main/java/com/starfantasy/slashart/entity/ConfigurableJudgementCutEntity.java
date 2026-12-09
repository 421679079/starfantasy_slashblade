package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.specialeffects.FireBladeHelper;
import java.util.HashSet;
import java.util.Set;
import mods.flammpfeil.slashblade.entity.IShootable;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

public final class ConfigurableJudgementCutEntity extends Projectile implements IShootable {
    private static final int CRITICAL_SLASH_SOUND_START_TICK = 3;
    private static final int CRITICAL_SLASH_SOUND_END_TICK = 5;

    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RANK = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RANGE = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HIT_COUNT = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TOTAL_DAMAGE = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> VISUAL_SIZE = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEED = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CRITICAL = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> NO_CLIP = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SUPER_MODE = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHROMATIC_ENABLED = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> UPWARD_KNOCKBACK = SynchedEntityData.defineId(ConfigurableJudgementCutEntity.class, EntityDataSerializers.BOOLEAN);

    private double damage;

    public ConfigurableJudgementCutEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public ConfigurableJudgementCutEntity(PlayMessages.SpawnEntity packet, Level level) {
        this((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CONFIGURABLE_JUDGEMENT_CUT.get()), level);
    }

    public static ConfigurableJudgementCutEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new ConfigurableJudgementCutEntity(packet, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(COLOR, 0x00FFF0);
        this.entityData.define(RANK, 0.0F);
        this.entityData.define(RANGE, 4.0F);
        this.entityData.define(HIT_COUNT, 3);
        this.entityData.define(TOTAL_DAMAGE, 3.0F);
        this.entityData.define(VISUAL_SIZE, 2.0F);
        this.entityData.define(LIFETIME, 10);
        this.entityData.define(SEED, this.random.nextInt(360));
        this.entityData.define(CRITICAL, false);
        this.entityData.define(NO_CLIP, true);
        this.entityData.define(SUPER_MODE, false);
        this.entityData.define(CHROMATIC_ENABLED, true);
        this.entityData.define(UPWARD_KNOCKBACK, false);
    }

    public void configure(double range, int hitCount, double totalDamage, boolean superMode) {
        int safeHitCount = Math.max(1, hitCount);
        float safeRange = (float)Math.max(0.1, range);
        float safeTotalDamage = (float)Math.max(0.0, totalDamage);
        this.setRange(safeRange);
        this.setHitCount(safeHitCount);
        this.setTotalDamage(safeTotalDamage);
        this.setDamage(safeTotalDamage / (double)safeHitCount);
        this.setVisualSize(Math.max(0.1F, superMode ? safeRange * 2.0F : safeRange / 2.0F));
        this.setLifetime(Math.max(10, safeHitCount + 1));
        this.setSuperMode(superMode);
    }

    @Override
    public void tick() {
        this.baseTick();
        this.noPhysics = this.isNoClip();
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        if (this.tickCount < 8 && this.tickCount % 2 == 0) {
            this.playSound(SoundEvents.WITHER_HURT, 0.2F, 0.5F + 0.25F * this.random.nextFloat());
        }
        if (this.getIsCritical() && this.tickCount >= CRITICAL_SLASH_SOUND_START_TICK && this.tickCount <= CRITICAL_SLASH_SOUND_END_TICK) {
            this.playCriticalSlashEffectSounds();
        }
        if (!this.level().isClientSide() && this.tickCount >= 1 && this.tickCount <= this.getHitCount()) {
            this.dealAreaDamage();
        }
        if (!this.level().isClientSide() && this.tickCount > this.getLifetime()) {
            this.burst();
        }
    }

    public void burst() {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY(), this.getZ(), 16, 0.5, 0.5, 0.5, 0.25);
        }
        this.discard();
    }

    private void playCriticalSlashEffectSounds() {
        this.playSound(SoundEvents.TRIDENT_THROW, 0.8F, 0.625F + 0.1F * this.random.nextFloat());
        this.playSound(SoundEvents.WITHER_HURT, 0.2F, 0.4F + 0.25F * this.random.nextFloat());
    }

    private void dealAreaDamage() {
        Entity shooter = this.getShooter();
        if (shooter == null || !shooter.isAlive()) {
            return;
        }
        float perHitDamage = (float)this.getDamage();
        if (perHitDamage <= 0.0F) {
            return;
        }
        Vec3 center = this.position();
        double range = this.getRange();
        AABB searchBox = new AABB(center, center).inflate(range);
        DamageSource source = this.resolveDamageSource(shooter);
        KnockBacks knockBack = this.hasUpwardKnockback() ? KnockBacks.toss : KnockBacks.cancel;
        Set<Integer> damagedTargetIds = new HashSet<>();
        for (Entity candidate : this.level().getEntities(this, searchBox, this::canHitCandidate)) {
            LivingEntity target = this.resolveLivingTarget(candidate);
            if (target == null || target == shooter || !target.isAlive() || !damagedTargetIds.add(target.getId())) {
                continue;
            }
            if (!this.isInRange(target.getBoundingBox(), center, range)) {
                continue;
            }
            if (shooter instanceof LivingEntity livingShooter) {
                FireBladeHelper.tryApplyStacksFromSkillDamage(livingShooter, target);
                if (!target.isAlive()) {
                    continue;
                }
            }
            knockBack.action.accept(target);
            AttackManager.doAttackWith(source, perHitDamage, target, true, true);
        }
    }

    private boolean canHitCandidate(Entity entity) {
        if (entity == this || entity == this.getShooter() || entity.isSpectator() || !entity.isAlive() || !entity.isPickable()) {
            return false;
        }
        LivingEntity target = this.resolveLivingTarget(entity);
        return target != null && target != this.getShooter() && this.passesSlashBladeTargetFilter(target);
    }

    private boolean passesSlashBladeTargetFilter(LivingEntity target) {
        Entity shooter = this.getShooter();
        if (shooter instanceof LivingEntity livingShooter) {
            TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
            return attackable.test(livingShooter, target);
        }
        return true;
    }

    private LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof PartEntity<?> partEntity) {
            resolved = partEntity.getParent();
        }
        return resolved instanceof LivingEntity living ? living : null;
    }

    private boolean isInRange(AABB box, Vec3 center, double range) {
        double dx = distanceToInterval(center.x, box.minX, box.maxX);
        double dy = distanceToInterval(center.y, box.minY, box.maxY);
        double dz = distanceToInterval(center.z, box.minZ, box.maxZ);
        return dx * dx + dy * dy + dz * dz <= range * range;
    }

    private static double distanceToInterval(double value, double min, double max) {
        if (value < min) {
            return min - value;
        }
        if (value > max) {
            return value - max;
        }
        return 0.0;
    }

    private DamageSource resolveDamageSource(Entity shooter) {
        if (shooter != null) {
            return this.damageSources().indirectMagic(shooter, shooter);
        }
        return this.damageSources().magic();
    }

    public int getColor() {
        return this.entityData.get(COLOR);
    }

    public void setColor(int color) {
        this.entityData.set(COLOR, color);
    }

    public float getRank() {
        return this.entityData.get(RANK);
    }

    public void setRank(float rank) {
        this.entityData.set(RANK, rank);
    }

    public double getRange() {
        return this.entityData.get(RANGE);
    }

    public void setRange(float range) {
        this.entityData.set(RANGE, Math.max(0.1F, range));
    }

    public int getHitCount() {
        return this.entityData.get(HIT_COUNT);
    }

    public void setHitCount(int hitCount) {
        this.entityData.set(HIT_COUNT, Math.max(1, hitCount));
    }

    public float getTotalDamage() {
        return this.entityData.get(TOTAL_DAMAGE);
    }

    public void setTotalDamage(float totalDamage) {
        this.entityData.set(TOTAL_DAMAGE, Math.max(0.0F, totalDamage));
    }

    public float getVisualSize() {
        try {
            return this.entityData.get(VISUAL_SIZE);
        } catch (IllegalStateException ignored) {
            return 2.0F;
        }
    }

    public void setVisualSize(float visualSize) {
        this.entityData.set(VISUAL_SIZE, Math.max(0.1F, visualSize));
        this.refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (VISUAL_SIZE.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float size = this.getVisualSize();
        return EntityDimensions.scalable(size, size);
    }

    public int getLifetime() {
        return this.entityData.get(LIFETIME);
    }

    public void setLifetime(int lifetime) {
        this.entityData.set(LIFETIME, Math.max(1, lifetime));
    }

    public int getSeed() {
        return this.entityData.get(SEED);
    }

    public void setSeed(int seed) {
        this.entityData.set(SEED, seed);
    }

    public boolean getIsCritical() {
        return this.entityData.get(CRITICAL);
    }

    public void setIsCritical(boolean critical) {
        this.entityData.set(CRITICAL, critical);
    }

    public boolean isNoClip() {
        return this.entityData.get(NO_CLIP);
    }

    public void setNoClip(boolean noClip) {
        this.entityData.set(NO_CLIP, noClip);
        this.noPhysics = noClip;
    }

    public boolean isSuperMode() {
        return this.entityData.get(SUPER_MODE);
    }

    public boolean isChromaticEnabled() {
        return this.entityData.get(CHROMATIC_ENABLED);
    }

    public void setChromaticEnabled(boolean chromaticEnabled) {
        this.entityData.set(CHROMATIC_ENABLED, chromaticEnabled);
    }

    public void setSuperMode(boolean superMode) {
        this.entityData.set(SUPER_MODE, superMode);
    }

    public boolean hasUpwardKnockback() {
        return this.entityData.get(UPWARD_KNOCKBACK);
    }

    public void setUpwardKnockback(boolean upwardKnockback) {
        this.entityData.set(UPWARD_KNOCKBACK, upwardKnockback);
    }

    @Override
    public Entity getShooter() {
        return this.getOwner();
    }

    @Override
    public void setShooter(Entity shooter) {
        this.setOwner(shooter);
    }

    public void setDamage(double damage) {
        this.damage = Math.max(0.0, damage);
    }

    @Override
    public double getDamage() {
        return this.damage;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double visibleDistance = 96.0 * this.getVisualSize();
        return distance < visibleDistance * visibleDistance;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Color", this.getColor());
        tag.putFloat("Rank", this.getRank());
        tag.putFloat("Range", (float)this.getRange());
        tag.putInt("HitCount", this.getHitCount());
        tag.putFloat("TotalDamage", this.getTotalDamage());
        tag.putFloat("VisualSize", this.getVisualSize());
        tag.putInt("Lifetime", this.getLifetime());
        tag.putInt("Seed", this.getSeed());
        tag.putBoolean("Critical", this.getIsCritical());
        tag.putBoolean("NoClip", this.isNoClip());
        tag.putBoolean("SuperMode", this.isSuperMode());
        tag.putBoolean("ChromaticEnabled", this.isChromaticEnabled());
        tag.putBoolean("UpwardKnockback", this.hasUpwardKnockback());
        tag.putDouble("Damage", this.getDamage());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setColor(tag.contains("Color") ? tag.getInt("Color") : 0x00FFF0);
        this.setRank(tag.contains("Rank") ? tag.getFloat("Rank") : 0.0F);
        this.setRange(tag.contains("Range") ? tag.getFloat("Range") : 4.0F);
        this.setHitCount(tag.contains("HitCount") ? tag.getInt("HitCount") : 3);
        this.setTotalDamage(tag.contains("TotalDamage") ? tag.getFloat("TotalDamage") : 3.0F);
        this.setSuperMode(tag.getBoolean("SuperMode"));
        this.setChromaticEnabled(!tag.contains("ChromaticEnabled") || tag.getBoolean("ChromaticEnabled"));
        this.setVisualSize(tag.contains("VisualSize") ? tag.getFloat("VisualSize") : (this.isSuperMode() ? (float)this.getRange() * 2.0F : (float)this.getRange() / 2.0F));
        this.setLifetime(tag.contains("Lifetime") ? tag.getInt("Lifetime") : 10);
        this.setSeed(tag.contains("Seed") ? tag.getInt("Seed") : this.random.nextInt(360));
        this.setIsCritical(tag.getBoolean("Critical"));
        this.setNoClip(!tag.contains("NoClip") || tag.getBoolean("NoClip"));
        this.setUpwardKnockback(tag.contains("UpwardKnockback") && tag.getBoolean("UpwardKnockback"));
        this.setDamage(tag.contains("Damage") ? tag.getDouble("Damage") : this.getTotalDamage() / (double)this.getHitCount());
    }
}
