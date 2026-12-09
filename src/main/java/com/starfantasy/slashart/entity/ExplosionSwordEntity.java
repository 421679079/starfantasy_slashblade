package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.LightningSlashSoundMessage;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.specialeffects.ExplosionSwordHelper;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.UUID;
import javax.annotation.Nullable;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.PlayMessages;

public final class ExplosionSwordEntity
extends EntityAbstractSummonedSword implements SharedBladeVisual {
    public static final int RING_POINT_COUNT = 16;
    private static final float RING_RADIUS = 1.0f;
    private static final double DEFAULT_RING_HEIGHT = 3.0;
    private static final double FINAL_RING_HEIGHT = 6.0;
    private static final EntityDataAccessor<Integer> TARGET_ID = SynchedEntityData.defineId(ExplosionSwordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> STUCK = SynchedEntityData.defineId(ExplosionSwordEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> OFFSET_X = SynchedEntityData.defineId(ExplosionSwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> OFFSET_Y = SynchedEntityData.defineId(ExplosionSwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> OFFSET_Z = SynchedEntityData.defineId(ExplosionSwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> VISUAL_SCALE = SynchedEntityData.defineId(ExplosionSwordEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final int APPROACH_TICKS = 4;
    private static final EntityDataAccessor<Boolean> LIBRARY_VISUAL = SynchedEntityData.defineId(ExplosionSwordEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HIDE_MODEL = SynchedEntityData.defineId(ExplosionSwordEntity.class, EntityDataSerializers.BOOLEAN);
    private static final String DEFAULT_SOURCE_TAG = "explosion_sword";
    @Nullable
    private UUID ownerUuid;
    @Nullable
    private UUID targetUuid;
    private String sourceTag = "explosion_sword";
    private int approachTicksRemaining = 4;
    private int stickTicksRemaining = 100;
    private double impactDamage = 2.0;
    private double explosionDamage = 6.0;
    private int explosionSplitHits = 3;
    @Nullable
    private UUID refreshSwordUuid;
    private boolean refreshOnly;
    private boolean impacted;
    private boolean exploded;
    private boolean indexRegistered;

    public ExplosionSwordEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.setPierce((byte)1);
    }

    public ExplosionSwordEntity(PlayMessages.SpawnEntity packet, Level level) {
        this((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.EXPLOSION_SWORD.get()), level);
    }

    public static ExplosionSwordEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new ExplosionSwordEntity(packet, level);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LIBRARY_VISUAL, false);
        this.entityData.define(HIDE_MODEL, false);
        this.entityData.define(TARGET_ID, -1);
        this.entityData.define(STUCK, false);
        this.entityData.define(OFFSET_X, Float.valueOf(0.0f));
        this.entityData.define(OFFSET_Y, Float.valueOf(0.0f));
        this.entityData.define(OFFSET_Z, Float.valueOf(0.0f));
        this.entityData.define(VISUAL_SCALE, Float.valueOf(1.0f));
    }

    public void configure(LivingEntity owner, LivingEntity target, int stickTicks, double impactDamage, double explosionDamage, int explosionSplitHits, int color, int swordIndex, int swordCount, String sourceTag, float visualScale) {
        this.setOwner((Entity)owner);
        this.ownerUuid = owner.getUUID();
        this.targetUuid = target.getUUID();
        this.setTargetId(target.getId());
        this.sourceTag = sourceTag == null || sourceTag.isBlank() ? DEFAULT_SOURCE_TAG : sourceTag;
        starFantasy$setLibraryVisual(DEFAULT_SOURCE_TAG.equals(this.sourceTag));
        this.entityData.set(HIDE_MODEL, ExplosionSwordHelper.SECTOR_SLASH_DRIVE_FINAL_SOURCE.equals(this.sourceTag));
        this.stickTicksRemaining = Math.max(1, stickTicks);
        this.impactDamage = Math.max(0.0, impactDamage);
        this.explosionDamage = Math.max(0.0, explosionDamage);
        this.explosionSplitHits = Math.max(0, explosionSplitHits);
        this.refreshSwordUuid = null;
        this.refreshOnly = false;
        this.approachTicksRemaining = 4;
        this.impacted = false;
        this.exploded = false;
        this.indexRegistered = false;
        this.setStuck(false);
        this.setColor(color);
        this.setDamage(0.0);
        this.setVisualScale(visualScale);
        double insertAngle = owner.getRandom().nextDouble() * Math.PI * 2.0;
        double radiusOffset = 0.16 + owner.getRandom().nextDouble() * 0.24;
        float offsetX = (float)(Math.cos(insertAngle) * radiusOffset);
        float offsetZ = (float)(Math.sin(insertAngle) * radiusOffset);
        float offsetY = (float)((double)target.getBbHeight() * (0.42 + owner.getRandom().nextDouble() * 0.24));
        this.setOffsets(offsetX, offsetY, offsetZ);
        Vec3 anchorPos = target.position().add((double)offsetX, (double)offsetY, (double)offsetZ);
        Vec3 targetPos = target.getEyePosition();
        double ringAngle = swordCount <= 1 ? insertAngle : (double)swordIndex * (Math.PI * 2 / (double)swordCount);
        double ringHeight = "sector_slash_drive_final".equals(this.sourceTag) ? 6.0 : 3.0;
        Vec3 spawnPos = new Vec3(targetPos.x + 1.0 * Math.cos(ringAngle), targetPos.y + ringHeight, targetPos.z + 1.0 * Math.sin(ringAngle));
        this.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        Vec3 direction = anchorPos.subtract(spawnPos).normalize();
        this.shoot(direction.x, direction.y, direction.z, 3.0f, 0.0f);
        this.setDeltaMovement(Vec3.ZERO);
        this.setRoll(-30.0f + owner.getRandom().nextFloat() * 60.0f);
    }

    public void configureRefreshOnly(LivingEntity owner, LivingEntity target, int stickTicks, double impactDamage, double explosionDamage, int explosionSplitHits, int color, int swordIndex, int swordCount, String sourceTag, float visualScale, @Nullable UUID refreshSwordUuid) {
        this.configure(owner, target, stickTicks, impactDamage, explosionDamage, explosionSplitHits, color, swordIndex, swordCount, sourceTag, visualScale);
        this.refreshOnly = true;
        this.refreshSwordUuid = refreshSwordUuid;
    }

    public boolean isOwnedBy(Player player) {
        return player.equals((Object)this.getOwner());
    }

    public boolean isOwnedBy(LivingEntity owner) {
        return owner != null && owner.equals((Object)this.getOwner());
    }

    public boolean hasSourceTag(String expectedSourceTag) {
        return this.sourceTag.equals(expectedSourceTag);
    }

    public String getSourceTag() {
        return this.sourceTag;
    }

    @Nullable
    public UUID getIndexedOwnerUuid() {
        Entity owner = this.getOwner();
        if (owner != null) {
            return owner.getUUID();
        }
        return this.ownerUuid;
    }

    @Nullable
    public UUID getTrackedTargetUuid() {
        return this.targetUuid;
    }

    public void markIndexRegistered() {
        this.indexRegistered = true;
    }

    public void markIndexUnregistered() {
        this.indexRegistered = false;
    }

    public int getTrackedTargetId() {
        return this.getTargetId();
    }

    public double getExplosionDamageValue() {
        return this.explosionDamage;
    }

    public int getRemainingAttachmentTicks() {
        return this.isStuck() ? this.stickTicksRemaining : this.approachTicksRemaining + this.stickTicksRemaining;
    }

    public void refreshAttachment(int stickTicks, double impactDamage, double explosionDamage, int explosionSplitHits) {
        this.stickTicksRemaining = Math.max(1, stickTicks);
        this.impactDamage = Math.max(0.0, impactDamage);
        this.explosionDamage = Math.max(0.0, explosionDamage);
        this.explosionSplitHits = Math.max(0, explosionSplitHits);
    }

    public Vec3 getExplosionPosition() {
        return this.position();
    }

    @Nullable
    public LivingEntity getTrackedTarget() {
        LivingEntity livingTarget;
        Entity target = this.resolveTarget();
        return target instanceof LivingEntity && (livingTarget = (LivingEntity)target).isAlive() ? livingTarget : null;
    }

    public void playExplosionEffect() {
        this.playExplosionEffect(1, 1.0f);
    }

    public void playExplosionEffect(int effectCopies) {
        this.playExplosionEffect(effectCopies, 1.0f);
    }

    public void playExplosionEffect(int effectCopies, float visualScale) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Vec3 pos = this.position();
        int swordCount = Math.max(1, effectCopies);
        float scale = LightningSlashEntity.BASE_VISUAL_SCALE * (1.0F + 0.1F * (float)(swordCount - 1)) * visualScale;
        LightningSlashEntity slash = new LightningSlashEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.LIGHTNING_SLASH.get()), (Level)serverLevel);
        slash.setPos(pos.x, pos.y, pos.z);
        slash.setVisualSize(scale);
        slash.setLifetime(5);
        slash.setSeed(this.random.nextInt(360));
        serverLevel.addFreshEntity((Entity)slash);
        float pitch = 0.9F + this.random.nextFloat() * 0.2F;
        CSANetwork.INSTANCE.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(pos.x, pos.y, pos.z, 64.0D, serverLevel.dimension())), (Object)new LightningSlashSoundMessage(pos.x, pos.y, pos.z, pitch));
    }

    public void dealGroupedExplosionDamage(int swordCount) {
        if (this.level().isClientSide() || this.exploded) {
            return;
        }
        LivingEntity target = this.getTrackedTarget();
        if (target == null) {
            return;
        }
        this.exploded = true;
        if (this.explosionSplitHits <= 0) {
            this.explosionSplitHits = Math.max(1, swordCount);
        }
        float damage = (float)this.resolveScaledAttackDamage(this.explosionDamage * (double)Math.max(1, swordCount));
        this.dealSplitDamage(target, damage);
    }

    public void dealFixedExplosionDamage(double attackScale) {
        if (this.level().isClientSide() || this.exploded) {
            return;
        }
        LivingEntity target = this.getTrackedTarget();
        if (target == null) {
            return;
        }
        this.exploded = true;
        float damage = (float)this.resolveScaledAttackDamage(attackScale);
        this.dealSplitDamage(target, damage);
    }

    public void tick() {
        LivingEntity livingTarget;
        Entity target;
        this.baseTick();
        this.setDeltaMovement(Vec3.ZERO);
        if (!(this.level().isClientSide() || this.indexRegistered || this.refreshOnly)) {
            ExplosionSwordHelper.registerSword(this);
        }
        if (!((target = this.resolveTarget()) instanceof LivingEntity) || !(livingTarget = (LivingEntity)target).isAlive()) {
            if (!this.level().isClientSide()) this.discard();
            return;
        }
        Vec3 anchorPos = this.resolveAnchorPosition(livingTarget);
        if (this.isStuck()) {
            this.setPos(anchorPos.x, anchorPos.y, anchorPos.z);
            if (!this.level().isClientSide()) {
                --this.stickTicksRemaining;
                if (this.stickTicksRemaining <= 0) {
                    this.discard();
                }
            }
            return;
        }
        Vec3 nextPos = this.position().lerp(anchorPos, 0.6);
        this.setPos(nextPos.x, nextPos.y, nextPos.z);
        if (!this.level().isClientSide()) {
            --this.approachTicksRemaining;
            if (this.approachTicksRemaining <= 0 || nextPos.distanceToSqr(anchorPos) <= 0.01) {
                this.setStuck(true);
                this.setPos(anchorPos.x, anchorPos.y, anchorPos.z);
                this.applyImpactDamage(livingTarget);
                if (this.refreshOnly) {
                    this.refreshExistingSword(livingTarget);
                    this.discard();
                }
            }
        }
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("StarFantasyLibraryVisual", starFantasy$usesLibraryVisual());
        tag.putBoolean("HideModel", this.isModelHidden());
        if (this.ownerUuid != null) {
            tag.putUUID("OwnerUuid", this.ownerUuid);
        }
        if (this.targetUuid != null) {
            tag.putUUID("TargetUuid", this.targetUuid);
        }
        tag.putInt("TargetId", this.getTargetId());
        tag.putBoolean("Stuck", this.isStuck());
        tag.putFloat("OffsetX", this.getOffsetX());
        tag.putFloat("OffsetY", this.getOffsetY());
        tag.putFloat("OffsetZ", this.getOffsetZ());
        tag.putFloat("VisualScale", this.getVisualScale());
        tag.putInt("ApproachTicksRemaining", this.approachTicksRemaining);
        tag.putInt("StickTicksRemaining", this.stickTicksRemaining);
        tag.putDouble("ImpactDamage", this.impactDamage);
        tag.putDouble("ExplosionDamage", this.explosionDamage);
        tag.putInt("ExplosionSplitHits", this.explosionSplitHits);
        if (this.refreshSwordUuid != null) {
            tag.putUUID("RefreshSwordUuid", this.refreshSwordUuid);
        }
        tag.putBoolean("RefreshOnly", this.refreshOnly);
        tag.putString("SourceTag", this.sourceTag);
        tag.putBoolean("Impacted", this.impacted);
        tag.putBoolean("Exploded", this.exploded);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        starFantasy$setLibraryVisual(tag.getBoolean("StarFantasyLibraryVisual"));
        this.entityData.set(HIDE_MODEL, tag.getBoolean("HideModel"));
        this.ownerUuid = tag.hasUUID("OwnerUuid") ? tag.getUUID("OwnerUuid") : null;
        this.targetUuid = tag.hasUUID("TargetUuid") ? tag.getUUID("TargetUuid") : null;
        this.setTargetId(tag.getInt("TargetId"));
        this.setStuck(tag.getBoolean("Stuck"));
        this.setOffsets(tag.getFloat("OffsetX"), tag.getFloat("OffsetY"), tag.getFloat("OffsetZ"));
        this.setVisualScale(tag.contains("VisualScale") ? tag.getFloat("VisualScale") : 1.0f);
        this.approachTicksRemaining = tag.getInt("ApproachTicksRemaining");
        this.stickTicksRemaining = tag.getInt("StickTicksRemaining");
        this.impactDamage = tag.contains("ImpactDamage") ? tag.getDouble("ImpactDamage") : 2.0;
        this.explosionDamage = tag.contains("ExplosionDamage") ? tag.getDouble("ExplosionDamage") : 6.0;
        this.explosionSplitHits = tag.contains("ExplosionSplitHits") ? tag.getInt("ExplosionSplitHits") : 3;
        this.refreshSwordUuid = tag.hasUUID("RefreshSwordUuid") ? tag.getUUID("RefreshSwordUuid") : null;
        this.refreshOnly = tag.getBoolean("RefreshOnly");
        this.sourceTag = tag.contains("SourceTag") ? tag.getString("SourceTag") : DEFAULT_SOURCE_TAG;
        this.impacted = tag.getBoolean("Impacted");
        this.exploded = tag.getBoolean("Exploded");
        this.indexRegistered = false;
    }

    public void remove(Entity.RemovalReason reason) {
        if (!this.level().isClientSide() && this.indexRegistered) {
            ExplosionSwordHelper.unregisterSword(this);
        }
        super.remove(reason);
    }

    private void applyImpactDamage(LivingEntity target) {
        if (this.impacted) {
            return;
        }
        this.impacted = true;
        float damage = (float)this.resolveScaledAttackDamage(this.impactDamage);
        if (damage > 0.0f) {
            AttackManager.doAttackWith((DamageSource)this.resolveDamageSource(), (float)damage, (Entity)target, (boolean)true, (boolean)true);
        }
    }

    private void refreshExistingSword(LivingEntity target) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Entity entity = this.getOwner();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity owner = (LivingEntity)entity;
        ExplosionSwordEntity sword = ExplosionSwordHelper.resolveRefreshTarget(serverLevel, owner, target.getUUID(), this.sourceTag, this.refreshSwordUuid);
        if (sword != null && sword != this) {
            sword.refreshAttachment(this.stickTicksRemaining, this.impactDamage, this.explosionDamage, this.explosionSplitHits);
        }
    }

    private void dealSplitDamage(LivingEntity target, float totalDamage) {
        if (totalDamage <= 0.0f) {
            return;
        }
        int splitHits = Math.max(1, this.explosionSplitHits);
        float splitDamage = totalDamage / (float)splitHits;
        for (int i = 0; i < splitHits; ++i) {
            AttackManager.doAttackWith((DamageSource)this.resolveDamageSource(), (float)splitDamage, (Entity)target, (boolean)true, (boolean)true);
        }
    }

    private double resolveAttackPower() {
        Entity owner = this.getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity)owner;
            return livingOwner.getAttributeValue(Attributes.ATTACK_DAMAGE);
        }
        return 0.0;
    }

    private double resolveScaledAttackDamage(double attackScale) {
        Entity owner = this.getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity)owner;
            double baseDamage = livingOwner.getAttributeValue(Attributes.ATTACK_DAMAGE) * attackScale;
            return DamageScalingHelper.applyGlobalDamageMultipliers(livingOwner, baseDamage);
        }
        return 0.0;
    }

    private DamageSource resolveDamageSource() {
        Entity owner = this.getOwner();
        if (owner != null) {
            return this.damageSources().indirectMagic(owner, owner);
        }
        return this.damageSources().magic();
    }

    @Nullable
    private Entity resolveTarget() {
        Level level;
        Entity directTarget = this.level().getEntity(this.getTargetId());
        if (directTarget != null) {
            return directTarget;
        }
        if (this.targetUuid == null || !((level = this.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Entity uuidTarget = serverLevel.getEntity(this.targetUuid);
        if (uuidTarget != null) {
            this.setTargetId(uuidTarget.getId());
        }
        return uuidTarget;
    }

    private Vec3 resolveAnchorPosition(LivingEntity target) {
        return target.position().add((double)this.getOffsetX(), (double)this.getOffsetY(), (double)this.getOffsetZ());
    }

    private int getTargetId() {
        return (Integer)this.entityData.get(TARGET_ID);
    }

    private void setTargetId(int targetId) {
        this.entityData.set(TARGET_ID, targetId);
    }

    public boolean isStuck() {
        return (Boolean)this.entityData.get(STUCK);
    }

    private void setStuck(boolean stuck) {
        this.entityData.set(STUCK, stuck);
    }

    private float getOffsetX() {
        return ((Float)this.entityData.get(OFFSET_X)).floatValue();
    }

    private float getOffsetY() {
        return ((Float)this.entityData.get(OFFSET_Y)).floatValue();
    }

    private float getOffsetZ() {
        return ((Float)this.entityData.get(OFFSET_Z)).floatValue();
    }

    private void setOffsets(float offsetX, float offsetY, float offsetZ) {
        this.entityData.set(OFFSET_X, Float.valueOf(offsetX));
        this.entityData.set(OFFSET_Y, Float.valueOf(offsetY));
        this.entityData.set(OFFSET_Z, Float.valueOf(offsetZ));
    }

    public float getVisualScale() {
        return ((Float)this.entityData.get(VISUAL_SCALE)).floatValue();
    }

    public void setVisualScale(float visualScale) {
        this.entityData.set(VISUAL_SCALE, Float.valueOf(Math.max(0.1f, visualScale)));
    }

    @Override public boolean starFantasy$usesLibraryVisual() { return this.entityData.get(LIBRARY_VISUAL); }
    public boolean isModelHidden() { return this.entityData.get(HIDE_MODEL); }
    @Override public void starFantasy$setLibraryVisual(boolean enabled) { this.entityData.set(LIBRARY_VISUAL, enabled); }

    public Vec3 getAttachmentRenderOffset(float partialTick) {
        LivingEntity target = this.isStuck() ? this.getTrackedTarget() : null;
        if (target == null) return Vec3.ZERO;
        return new Vec3(
                Mth.lerp(partialTick, target.xOld, target.getX()) + this.getOffsetX() - Mth.lerp(partialTick, this.xOld, this.getX()),
                Mth.lerp(partialTick, target.yOld, target.getY()) + this.getOffsetY() - Mth.lerp(partialTick, this.yOld, this.getY()),
                Mth.lerp(partialTick, target.zOld, target.getZ()) + this.getOffsetZ() - Mth.lerp(partialTick, this.zOld, this.getZ()));
    }
}
