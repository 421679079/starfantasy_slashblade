package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.specialeffects.FireBladeHelper;
import java.util.HashSet;
import java.util.Set;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

public final class LightningSlashEntity extends Projectile {
    private static final EntityDataAccessor<Boolean> JUDGEMENT_SEQUENCE = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.BOOLEAN);
    public static final float BASE_VISUAL_SCALE = 3.5F;
    private static final EntityDataAccessor<Float> VISUAL_SIZE = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEED = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RANGE = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HIT_COUNT = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CRITICAL = SynchedEntityData.defineId(LightningSlashEntity.class, EntityDataSerializers.BOOLEAN);

    public LightningSlashEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    public LightningSlashEntity(PlayMessages.SpawnEntity packet, Level level) {
        this((EntityType<? extends Projectile>) CSAEntityRegistry.LIGHTNING_SLASH.get(), level);
    }

    public static LightningSlashEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new LightningSlashEntity(packet, level);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(JUDGEMENT_SEQUENCE, false);
        this.entityData.define(VISUAL_SIZE, BASE_VISUAL_SCALE);
        this.entityData.define(LIFETIME, 5);
        this.entityData.define(SEED, 0);
        this.entityData.define(DAMAGE, 0.0F);
        this.entityData.define(RANGE, 0.0F);
        this.entityData.define(HIT_COUNT, 0);
        this.entityData.define(CRITICAL, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount < 8 && this.tickCount % 2 == 0) {
            this.playSound(SoundEvents.WITHER_HURT, 0.2F, 0.5F + 0.25F * this.random.nextFloat());
        }
        if (this.isCritical() && this.tickCount >= 3 && this.tickCount <= 5) {
            this.playSound(SoundEvents.TRIDENT_THROW, 0.8F, 0.625F + 0.1F * this.random.nextFloat());
            this.playSound(SoundEvents.WITHER_HURT, 0.2F, 0.4F + 0.25F * this.random.nextFloat());
        }
        if (!this.level().isClientSide() && this.tickCount >= 1 && this.tickCount <= this.getHitCount()) {
            this.dealAreaDamage();
        }
        if (!this.level().isClientSide() && this.tickCount > this.getLifetime()) {
            this.discard();
        }
    }

    public void configureDamage(float damage, double range, int hitCount) {
        this.entityData.set(DAMAGE, damage);
        this.entityData.set(RANGE, (float)range);
        this.entityData.set(HIT_COUNT, Math.max(1, hitCount));
    }

    public int getHitCount() {
        return this.entityData.get(HIT_COUNT);
    }

    public boolean isCritical() {
        return this.entityData.get(CRITICAL);
    }

    public void setCritical(boolean critical) {
        this.entityData.set(CRITICAL, critical);
    }

    private void dealAreaDamage() {
        Entity shooter = this.getOwner();
        if (shooter == null || !shooter.isAlive()) {
            return;
        }
        float perHitDamage = this.entityData.get(DAMAGE);
        if (perHitDamage <= 0.0F) {
            return;
        }
        Vec3 center = this.position();
        double range = this.entityData.get(RANGE);
        AABB searchBox = new AABB(center, center).inflate(range);
        DamageSource source = shooter != null ? this.damageSources().indirectMagic(shooter, shooter) : this.damageSources().magic();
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
            KnockBacks.cancel.action.accept(target);
            AttackManager.doAttackWith(source, perHitDamage, target, true, true);
        }
    }

    private boolean canHitCandidate(Entity entity) {
        if (entity == this || entity == this.getOwner() || entity.isSpectator() || !entity.isAlive() || !entity.isPickable()) {
            return false;
        }
        LivingEntity target = this.resolveLivingTarget(entity);
        return target != null && target != this.getOwner() && this.passesSlashBladeTargetFilter(target);
    }

    private LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof net.minecraftforge.entity.PartEntity<?> partEntity) {
            resolved = partEntity.getParent();
        }
        return resolved instanceof LivingEntity living ? living : null;
    }

    private boolean passesSlashBladeTargetFilter(LivingEntity target) {
        Entity shooter = this.getOwner();
        if (shooter instanceof LivingEntity livingShooter) {
            TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
            return attackable.test(livingShooter, target);
        }
        return true;
    }

    private boolean isInRange(AABB box, Vec3 center, double range) {
        double dx = this.distanceToInterval(center.x, box.minX, box.maxX);
        double dy = this.distanceToInterval(center.y, box.minY, box.maxY);
        double dz = this.distanceToInterval(center.z, box.minZ, box.maxZ);
        return dx * dx + dy * dy + dz * dz <= range * range;
    }

    private double distanceToInterval(double point, double min, double max) {
        return point < min ? min - point : point > max ? point - max : 0.0D;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    public boolean isJudgementSequence() { return this.entityData.get(JUDGEMENT_SEQUENCE); }
    public void setJudgementSequence(boolean enabled) { this.entityData.set(JUDGEMENT_SEQUENCE, enabled); }

    public float getVisualSize() {
        return this.entityData.get(VISUAL_SIZE);
    }

    public void setVisualSize(float size) {
        this.entityData.set(VISUAL_SIZE, Math.max(0.1F, size));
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

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("JudgementSequence", this.isJudgementSequence());
        tag.putFloat("VisualSize", this.getVisualSize());
        tag.putInt("Lifetime", this.getLifetime());
        tag.putInt("Seed", this.getSeed());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setJudgementSequence(tag.getBoolean("JudgementSequence"));
        this.setVisualSize(tag.contains("VisualSize") ? tag.getFloat("VisualSize") : 1.0F);
        this.setLifetime(tag.contains("Lifetime") ? tag.getInt("Lifetime") : 12);
        this.setSeed(tag.contains("Seed") ? tag.getInt("Seed") : this.random.nextInt(360));
    }
}
