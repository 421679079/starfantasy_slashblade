package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.mixin.EntityAbstractSummonedSwordAccessor;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAParticleRegistry;
import com.starfantasy.slashart.specialeffects.SomanySwordHelper;
import com.starfantasy.slashart.util.DamageScalingHelper;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.PlayMessages;

public final class SomanySwordEntity
extends EntityAbstractSummonedSword
implements IEntityAdditionalSpawnData, SharedBladeVisual {
    private static final byte DEFAULT_PIERCE = 5;
    private static final EntityDataAccessor<Boolean> LIBRARY_VISUAL = SynchedEntityData.defineId(SomanySwordEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FIRED = SynchedEntityData.defineId(SomanySwordEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> HORIZONTAL_OFFSET = SynchedEntityData.defineId(SomanySwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> VERTICAL_OFFSET = SynchedEntityData.defineId(SomanySwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FOLLOW_OWNER_MOVEMENT = SynchedEntityData.defineId(SomanySwordEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> VISUAL_SCALE = SynchedEntityData.defineId(SomanySwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private final Set<Integer> hitTargetIds = new HashSet<Integer>();
    private int warmupRemaining;
    private boolean autoTarget = true;
    private double targetRange = 24.0;
    private double weaponAttackScale = 0.0;
    private double powerEnchantScale = 0.0;
    private boolean followOwnerMovement = true;
    private Vec3 standbyFallbackTarget = Vec3.ZERO;
    private boolean hasStandbyFallbackTarget;
    private boolean burstExplosionEnabled;
    private boolean burstExplosionTriggered;
    private float burstExplosionRadius = 5.0f;
    private float burstExplosionVisualSize = 3.0f;
    private static final double BURST_EXPLOSION_BACK_OFFSET = 2.0;

    public SomanySwordEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
        this.setPierce((byte)5);
        this.setNoGravity(true);
    }

    public SomanySwordEntity(PlayMessages.SpawnEntity packet, Level level) {
        this((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.SOMANY_SWORD.get()), level);
    }

    public static SomanySwordEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new SomanySwordEntity(packet, level);
    }

    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.getVisualScale());
        buffer.writeBoolean(starFantasy$usesLibraryVisual());
    }

    public void readSpawnData(FriendlyByteBuf additionalData) {
        this.setVisualScale(additionalData.readFloat());
        starFantasy$setLibraryVisual(additionalData.readBoolean());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LIBRARY_VISUAL, false);
        this.entityData.define(FIRED, false);
        this.entityData.define(HORIZONTAL_OFFSET, Float.valueOf(0.0f));
        this.entityData.define(VERTICAL_OFFSET, Float.valueOf(0.0f));
        this.entityData.define(FOLLOW_OWNER_MOVEMENT, true);
        this.entityData.define(VISUAL_SCALE, Float.valueOf(1.0f));
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("StarFantasyLibraryVisual", starFantasy$usesLibraryVisual());
        tag.putBoolean("Fired", this.hasFired());
        tag.putInt("WarmupRemaining", this.warmupRemaining);
        tag.putBoolean("AutoTarget", this.autoTarget);
        tag.putDouble("TargetRange", this.targetRange);
        tag.putDouble("WeaponAttackScale", this.weaponAttackScale);
        tag.putDouble("PowerEnchantScale", this.powerEnchantScale);
        tag.putBoolean("FollowOwnerMovement", this.isFollowingOwnerMovement());
        tag.putFloat("VisualScale", this.getVisualScale());
        tag.putBoolean("HasStandbyFallbackTarget", this.hasStandbyFallbackTarget);
        tag.putDouble("StandbyFallbackTargetX", this.standbyFallbackTarget.x);
        tag.putDouble("StandbyFallbackTargetY", this.standbyFallbackTarget.y);
        tag.putDouble("StandbyFallbackTargetZ", this.standbyFallbackTarget.z);
        tag.putFloat("HorizontalOffset", this.getHorizontalOffset());
        tag.putFloat("VerticalOffset", this.getVerticalOffset());
        tag.putBoolean("BurstExplosionEnabled", this.burstExplosionEnabled);
        tag.putFloat("BurstExplosionRadius", this.burstExplosionRadius);
        tag.putFloat("BurstExplosionVisualSize", this.burstExplosionVisualSize);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        starFantasy$setLibraryVisual(tag.getBoolean("StarFantasyLibraryVisual"));
        this.setFired(tag.getBoolean("Fired"));
        this.warmupRemaining = tag.getInt("WarmupRemaining");
        this.autoTarget = !tag.contains("AutoTarget") || tag.getBoolean("AutoTarget");
        this.targetRange = tag.contains("TargetRange") ? tag.getDouble("TargetRange") : 24.0;
        this.weaponAttackScale = tag.contains("WeaponAttackScale") ? tag.getDouble("WeaponAttackScale") : 0.0;
        this.powerEnchantScale = tag.contains("PowerEnchantScale") ? tag.getDouble("PowerEnchantScale") : 0.0;
        this.setFollowOwnerMovement(!tag.contains("FollowOwnerMovement") || tag.getBoolean("FollowOwnerMovement"));
        this.setVisualScale(tag.contains("VisualScale") ? tag.getFloat("VisualScale") : 1.0f);
        this.hasStandbyFallbackTarget = tag.getBoolean("HasStandbyFallbackTarget");
        this.standbyFallbackTarget = this.hasStandbyFallbackTarget ? new Vec3(tag.getDouble("StandbyFallbackTargetX"), tag.getDouble("StandbyFallbackTargetY"), tag.getDouble("StandbyFallbackTargetZ")) : Vec3.ZERO;
        this.setStandbyOffsets(tag.contains("HorizontalOffset") ? tag.getFloat("HorizontalOffset") : 0.0f, tag.contains("VerticalOffset") ? tag.getFloat("VerticalOffset") : 0.0f);
        this.burstExplosionEnabled = tag.getBoolean("BurstExplosionEnabled");
        this.burstExplosionRadius = tag.contains("BurstExplosionRadius") ? tag.getFloat("BurstExplosionRadius") : 5.0f;
        this.burstExplosionVisualSize = tag.contains("BurstExplosionVisualSize") ? tag.getFloat("BurstExplosionVisualSize") : 3.0f;
    }

    public void configureStandby(int warmupTicks, boolean autoTarget, double targetRange, double weaponAttackScale, double powerEnchantScale, boolean followOwnerMovement, float horizontalOffset, float verticalOffset) {
        this.warmupRemaining = Math.max(0, warmupTicks);
        this.autoTarget = autoTarget;
        this.targetRange = targetRange;
        this.weaponAttackScale = weaponAttackScale;
        this.powerEnchantScale = powerEnchantScale;
        this.setFollowOwnerMovement(followOwnerMovement);
        this.setStandbyOffsets(horizontalOffset, verticalOffset);
        this.setFired(false);
        this.hasStandbyFallbackTarget = false;
        this.standbyFallbackTarget = Vec3.ZERO;
        Entity owner = this.getOwner();
        if (owner != null) {
            this.syncStandbyRotation(owner);
            if (!followOwnerMovement && owner instanceof LivingEntity) {
                LivingEntity livingOwner = (LivingEntity)owner;
                this.standbyFallbackTarget = SomanySwordHelper.resolveForwardAimPosition(livingOwner, targetRange);
                this.hasStandbyFallbackTarget = true;
            }
        }
    }

    public void tick() {
        if (!this.hasFired()) {
            this.tickStandby();
            return;
        }
        super.tick();
    }

    public List<MobEffectInstance> getPotionEffects() {
        return Collections.emptyList();
    }

    public void configureBurstExplosion(float radius, float visualSize) {
        this.burstExplosionEnabled = true;
        this.burstExplosionRadius = Math.max(0.0f, radius);
        this.burstExplosionVisualSize = Math.max(0.1f, visualSize);
    }

    @Nullable
    public EntityHitResult getRayTrace(Vec3 startVec, Vec3 endVec) {
        AABB searchBox = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0);
        return ProjectileUtil.getEntityHitResult((Level)this.level(), (Entity)this, (Vec3)startVec, (Vec3)endVec, (AABB)searchBox, this::canHitCandidate);
    }

    protected void onHitEntity(EntityHitResult hitResult) {
        Entity target = hitResult.getEntity();
        this.hitTargetIds.add(this.getTrackedTargetId(target));
        if (this.burstExplosionEnabled) {
            Vec3 hitPos = this.resolveExplosionCenterBehindSword(hitResult.getLocation());
            this.setPos(hitPos.x, hitPos.y, hitPos.z);
            this.triggerBurstExplosion(this.resolveLivingTarget(target));
            super.burst();
            return;
        }
        Entity shooter = this.getShooter();
        DamageSource source = shooter == null ? this.damageSources().indirectMagic((Entity)this, (Entity)this) : this.damageSources().indirectMagic((Entity)this, shooter);
        float damage = this.resolveDamageAmount(shooter);
        AttackManager.doAttackWith((DamageSource)source, (float)damage, (Entity)target, (boolean)true, (boolean)true);
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.4f, 1.1f + this.random.nextFloat() * 0.2f);
        byte remain = this.getPierce();
        if (remain > 0) {
            this.setPierce((byte)(remain - 1));
        }
        if (this.getPierce() <= 0) {
            this.burst();
        }
    }

    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.burstExplosionEnabled) {
            Vec3 hitPos = this.resolveExplosionCenterBehindSword(blockHitResult.getLocation());
            this.setPos(hitPos.x, hitPos.y, hitPos.z);
        }
        this.burst();
    }

    public void burst() {
        this.triggerBurstExplosion(null);
        super.burst();
    }

    private void tickStandby() {
        Entity owner = this.getOwner();
        if (owner == null || !owner.isAlive()) {
            this.discard();
            return;
        }
        if (this.isFollowingOwnerMovement()) {
            Vec3 standbyPos = SomanySwordHelper.resolveStandbyPosition(owner, this.getHorizontalOffset(), this.getVerticalOffset());
            this.setPos(standbyPos.x, standbyPos.y, standbyPos.z);
            this.syncStandbyRotation(owner);
        }
        this.setDeltaMovement(Vec3.ZERO);
        this.baseTick();
        if (!this.level().isClientSide()) {
            if (this.warmupRemaining > 0) {
                --this.warmupRemaining;
            }
            if (this.warmupRemaining <= 0) {
                this.fireFromStandby();
            }
        }
    }

    private void fireFromStandby() {
        Vec3 direction;
        Vec3 targetPos;
        LivingEntity owner;
        Entity rawOwner = this.getOwner();
        if (!(rawOwner instanceof LivingEntity) || !(owner = (LivingEntity)rawOwner).isAlive()) {
            this.discard();
            return;
        }
        Vec3 vec3 = targetPos = this.autoTarget ? SomanySwordHelper.resolveAutoTargetPosition(owner, this.targetRange, this.position()) : null;
        if (targetPos != null) {
            direction = targetPos.subtract(this.position());
        } else if (this.hasStandbyFallbackTarget) {
            direction = this.standbyFallbackTarget.subtract(this.position());
        } else {
            direction = SomanySwordHelper.resolveForwardAimPosition(owner, this.targetRange).subtract(this.position());
            if (direction.lengthSqr() < 1.0E-6) {
                direction = owner.getLookAngle();
            }
        }
        direction = direction.normalize();
        this.setFired(true);
        this.shoot(direction.x, direction.y, direction.z, 2.0f, 0.0f);
    }

    private boolean canHitCandidate(Entity entity) {
        if (entity == this || entity == this.getShooter()) {
            return false;
        }
        if (!entity.isAlive() || !entity.isPickable() || entity.isSpectator()) {
            return false;
        }
        return !this.isParentAlreadyHit(entity) && !this.hitTargetIds.contains(this.getTrackedTargetId(entity));
    }

    private boolean isParentAlreadyHit(Entity entity) {
        IntOpenHashSet alreadyHits = ((EntityAbstractSummonedSwordAccessor)(Object)this).starFantasy$getAlreadyHits();
        return alreadyHits != null && alreadyHits.contains(entity.getId());
    }

    private int getTrackedTargetId(Entity entity) {
        if (entity instanceof PartEntity) {
            PartEntity partEntity = (PartEntity)entity;
            return partEntity.getParent().getId();
        }
        return entity.getId();
    }

    private void triggerBurstExplosion(@Nullable LivingEntity primaryTarget) {
        Level level = this.level();
        if (!this.burstExplosionEnabled || this.burstExplosionTriggered || level.isClientSide()) {
            return;
        }
        this.burstExplosionTriggered = true;
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Vec3 center = this.position();
        float radius = Math.max(0.0f, this.burstExplosionRadius);
        float visualSize = Math.max(0.1f, this.burstExplosionVisualSize);
        serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.4f, 0.95f + this.random.nextFloat() * 0.1f);
        serverLevel.sendParticles(CSAParticleRegistry.SWORD_EXPLOSION.get(), center.x, center.y, center.z, 0, visualSize, 0.0, 0.0, 1.0);
        if (radius <= 0.0f) {
            return;
        }
        Entity shooter = this.getShooter();
        float damage = this.resolveDamageAmount(shooter);
        if (damage <= 0.0f) {
            return;
        }
        DamageSource source = this.resolveBurstDamageSource(shooter);
        AABB searchBox = new AABB(center, center).inflate((double)radius);
        Set<Integer> damagedTargetIds = new HashSet<Integer>();
        this.dealBurstDamage(primaryTarget, shooter, source, damage, damagedTargetIds);
        List<? extends Entity> candidates = shooter instanceof LivingEntity ? TargetSelector.getTargettableEntitiesWithinAABB((Level)serverLevel, (LivingEntity)shooter, (AABB)searchBox, 0.0) : serverLevel.getEntitiesOfClass(LivingEntity.class, searchBox, LivingEntity::isAlive);
        for (Entity candidate : candidates) {
            LivingEntity target = this.resolveLivingTarget(candidate);
            if (target == null || target == shooter || !target.isAlive()) {
                continue;
            }
            int targetId = this.getTrackedTargetId(target);
            if (damagedTargetIds.contains(targetId) || target.position().distanceToSqr(center) > (double)(radius * radius)) {
                continue;
            }
            damagedTargetIds.add(targetId);
            AttackManager.doAttackWith((DamageSource)source, (float)damage, (Entity)target, (boolean)true, (boolean)true);
        }
    }

    private void dealBurstDamage(@Nullable LivingEntity target, @Nullable Entity shooter, DamageSource source, float damage, Set<Integer> damagedTargetIds) {
        if (target == null || target == shooter || !target.isAlive()) {
            return;
        }
        int targetId = this.getTrackedTargetId(target);
        if (!damagedTargetIds.add(targetId)) {
            return;
        }
        AttackManager.doAttackWith((DamageSource)source, (float)damage, (Entity)target, (boolean)true, (boolean)true);
    }

    private DamageSource resolveBurstDamageSource(@Nullable Entity shooter) {
        if (shooter != null) {
            return this.damageSources().indirectMagic(shooter, shooter);
        }
        return this.damageSources().magic();
    }

    private Vec3 resolveExplosionCenterBehindSword(Vec3 hitLocation) {
        Vec3 direction = this.getDeltaMovement();
        if (direction.lengthSqr() < 1.0E-6) {
            direction = hitLocation.subtract(this.position());
        }
        if (direction.lengthSqr() < 1.0E-6) {
            return hitLocation;
        }
        return hitLocation.subtract(direction.normalize().scale(BURST_EXPLOSION_BACK_OFFSET));
    }

    @Nullable
    private LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof PartEntity) {
            PartEntity partEntity = (PartEntity)entity;
            resolved = partEntity.getParent();
        }
        return resolved instanceof LivingEntity ? (LivingEntity)resolved : null;
    }

    private float resolveDamageAmount(@Nullable Entity shooter) {
        float damage = (float)this.getDamage();
        if (shooter instanceof LivingEntity) {
            LivingEntity livingShooter = (LivingEntity)shooter;
            damage += (float)(this.resolveWeaponAttack(livingShooter) * this.resolveWeaponAttackScale());
            damage = (float)DamageScalingHelper.applyGlobalDamageMultipliers(livingShooter, damage);
            damage *= (float)(1.0 + (double)this.resolvePowerEnchantLevel(livingShooter) * this.resolvePowerEnchantScale());
        }
        return damage;
    }

    public boolean hasFired() {
        return (Boolean)this.entityData.get(FIRED);
    }

    private void setFired(boolean fired) {
        this.entityData.set(FIRED, fired);
    }

    private float getHorizontalOffset() {
        return ((Float)this.entityData.get(HORIZONTAL_OFFSET)).floatValue();
    }

    private float getVerticalOffset() {
        return ((Float)this.entityData.get(VERTICAL_OFFSET)).floatValue();
    }

    private void setStandbyOffsets(float horizontalOffset, float verticalOffset) {
        this.entityData.set(HORIZONTAL_OFFSET, Float.valueOf(horizontalOffset));
        this.entityData.set(VERTICAL_OFFSET, Float.valueOf(verticalOffset));
    }

    private boolean isFollowingOwnerMovement() {
        return (Boolean)this.entityData.get(FOLLOW_OWNER_MOVEMENT);
    }

    private void setFollowOwnerMovement(boolean followOwnerMovement) {
        this.followOwnerMovement = followOwnerMovement;
        this.entityData.set(FOLLOW_OWNER_MOVEMENT, followOwnerMovement);
    }

    @Override public boolean starFantasy$usesLibraryVisual() { return this.entityData.get(LIBRARY_VISUAL); }
    @Override public void starFantasy$setLibraryVisual(boolean enabled) { this.entityData.set(LIBRARY_VISUAL, enabled); }

    public float getVisualScale() {
        return ((Float)this.entityData.get(VISUAL_SCALE)).floatValue();
    }

    public void setVisualScale(float visualScale) {
        this.entityData.set(VISUAL_SCALE, Float.valueOf(Math.max(0.1f, visualScale)));
    }

    private void syncStandbyRotation(Entity owner) {
        Vec3 look = owner.getLookAngle();
        double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
        float yRot = (float)Math.toDegrees(Math.atan2(look.x, look.z));
        float xRot = (float)Math.toDegrees(Math.atan2(look.y, horizontal));
        this.yRotO = yRot;
        this.xRotO = xRot;
        this.setYRot(yRot);
        this.setXRot(xRot);
    }

    private double resolveWeaponAttack(LivingEntity livingShooter) {
        return livingShooter.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private double resolveWeaponAttackScale() {
        return this.weaponAttackScale;
    }

    private int resolvePowerEnchantLevel(LivingEntity livingShooter) {
        ItemStack blade = livingShooter.getMainHandItem();
        return EnchantmentHelper.getItemEnchantmentLevel((Enchantment)Enchantments.POWER_ARROWS, (ItemStack)blade);
    }

    private double resolvePowerEnchantScale() {
        return this.powerEnchantScale;
    }
}
