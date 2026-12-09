package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.registry.CSAParticleRegistry;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import com.starfantasy.slashart.specialeffects.FireBladeHelper;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

public final class FireBladeMarkEntity extends Entity {
    private static final String DEFAULT_SOURCE_TAG = "fire_blade";
    private static final int DEFAULT_BUBBLE_COLOR = 0xFF66DD;
    private static final int RING_LIFETIME_TICKS = 6;
    private static final double RING_SCALE_PER_RANGE = 2.5D;
    private static final EntityDataAccessor<String> SOURCE_TAG = SynchedEntityData.defineId(FireBladeMarkEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> TARGET_ID = SynchedEntityData.defineId(FireBladeMarkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STACKS = SynchedEntityData.defineId(FireBladeMarkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_STACKS = SynchedEntityData.defineId(FireBladeMarkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BUBBLE_COLOR = SynchedEntityData.defineId(FireBladeMarkEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;
    @Nullable
    private UUID targetUuid;
    private int fuseTicksRemaining = 120;
    private int stackIntervalTicks = 20;
    private long nextStackGameTime;
    private double damagePerStack = 0.5D;
    private double fullStackDamageBonus = 1.0D;
    private double baseExplosionRange = 1.0D;
    private double fullStackExplosionRange = 2.0D;
    private int maxExplosionHitsPerTargetPerTick = 3;
    private boolean indexRegistered;
    private boolean detonated;

    public FireBladeMarkEntity(EntityType<? extends FireBladeMarkEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    public FireBladeMarkEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(com.starfantasy.slashart.registry.CSAEntityRegistry.FIRE_BLADE_MARK.get(), level);
    }

    public static FireBladeMarkEntity createInstance(PlayMessages.SpawnEntity packet, Level level) {
        return new FireBladeMarkEntity(packet, level);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SOURCE_TAG, DEFAULT_SOURCE_TAG);
        this.entityData.define(TARGET_ID, -1);
        this.entityData.define(STACKS, 0);
        this.entityData.define(MAX_STACKS, 5);
        this.entityData.define(BUBBLE_COLOR, DEFAULT_BUBBLE_COLOR);
    }

    public void configure(LivingEntity owner, LivingEntity target, SpecialEffectConfig.FireBladeTuning tuning, String sourceTag, int bubbleColor, long gameTime) {
        this.ownerUuid = owner.getUUID();
        this.targetUuid = target.getUUID();
        this.entityData.set(SOURCE_TAG, normalizeSourceTag(sourceTag));
        this.setTargetId(target.getId());
        this.setStacks(1);
        this.setBubbleColor(bubbleColor);
        this.updateTuning(tuning, true);
        this.nextStackGameTime = gameTime + (long)this.stackIntervalTicks;
        this.moveToTarget(target);
    }

    public boolean tryAddStack(LivingEntity owner, LivingEntity target, SpecialEffectConfig.FireBladeTuning tuning, String sourceTag, int bubbleColor, long gameTime) {
        if (this.level().isClientSide() || this.detonated || !this.matchesOwnerTargetAndSource(owner.getUUID(), target.getUUID(), sourceTag)) {
            return false;
        }
        this.updateTuning(tuning, false);
        if (gameTime < this.nextStackGameTime) {
            return false;
        }
        this.setBubbleColor(bubbleColor);
        int maxStacks = this.getMaxStacks();
        int nextStacks = Math.min(maxStacks, this.getStacks() + 1);
        this.setStacks(nextStacks);
        this.nextStackGameTime = gameTime + (long)this.stackIntervalTicks;
        this.moveToTarget(target);
        if (nextStacks >= maxStacks) {
            this.detonate();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        LivingEntity target = this.resolveTargetEntity();
        if (target != null) {
            this.moveToTarget(target);
        }
        if (this.level().isClientSide()) {
            return;
        }
        if (!this.indexRegistered) {
            FireBladeHelper.registerMark(this);
        }
        if (target == null) {
            this.detonate(false);
            return;
        }
        if (!target.isAlive()) {
            this.detonateBecauseTargetDied();
            return;
        }
        --this.fuseTicksRemaining;
        if (this.fuseTicksRemaining <= 0) {
            this.detonate();
        }
    }

    public void detonate() {
        this.detonate(true);
    }

    public void detonateBecauseTargetDied() {
        this.setStacks(this.getMaxStacks());
        this.detonate(false);
    }

    private void detonate(boolean damagePrimaryTarget) {
        if (this.level().isClientSide() || this.detonated) {
            return;
        }
        this.detonated = true;
        int stacks = Math.max(0, this.getStacks());
        if (stacks <= 0) {
            this.discard();
            return;
        }
        boolean fullStack = stacks >= this.getMaxStacks();
        LivingEntity target = this.resolveTargetEntity();
        Vec3 center = this.resolveExplosionCenter(target);
        double groundY = target == null ? this.getY() : target.getY();
        double range = Math.max(0.0D, fullStack ? this.fullStackExplosionRange : this.baseExplosionRange);
        this.setStacks(0);
        this.playExplosionVisual(center, groundY, range);
        this.dealExplosionDamage(target, center, range, stacks, fullStack, damagePrimaryTarget);
        this.discard();
    }

    @Nullable
    public UUID getIndexedOwnerUuid() {
        return this.ownerUuid;
    }

    @Nullable
    public UUID getTrackedTargetUuid() {
        return this.targetUuid;
    }

    public String getSourceTag() {
        return this.entityData.get(SOURCE_TAG);
    }

    public int getTrackedTargetId() {
        return this.entityData.get(TARGET_ID);
    }

    public int getStacks() {
        return this.entityData.get(STACKS);
    }

    public int getMaxStacks() {
        return Math.max(1, this.entityData.get(MAX_STACKS));
    }

    public int getBubbleColor() {
        return this.entityData.get(BUBBLE_COLOR) & 0xFFFFFF;
    }

    @Nullable
    public LivingEntity getRenderTarget() {
        return this.resolveTargetEntity();
    }

    public boolean matchesOwner(LivingEntity owner) {
        return owner != null && this.ownerUuid != null && this.ownerUuid.equals(owner.getUUID());
    }

    public boolean matchesTarget(LivingEntity target) {
        return target != null && this.targetUuid != null && this.targetUuid.equals(target.getUUID());
    }

    public boolean matchesOwnerAndTarget(UUID ownerUuid, UUID targetUuid) {
        return this.ownerUuid != null && this.targetUuid != null && this.ownerUuid.equals(ownerUuid) && this.targetUuid.equals(targetUuid);
    }

    public boolean matchesOwnerTargetAndSource(UUID ownerUuid, UUID targetUuid, String sourceTag) {
        return this.matchesOwnerAndTarget(ownerUuid, targetUuid) && this.getSourceTag().equals(FireBladeMarkEntity.normalizeSourceTag(sourceTag));
    }

    public void markIndexRegistered() {
        this.indexRegistered = true;
    }

    public void markIndexUnregistered() {
        this.indexRegistered = false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.ownerUuid != null) {
            tag.putUUID("OwnerUuid", this.ownerUuid);
        }
        if (this.targetUuid != null) {
            tag.putUUID("TargetUuid", this.targetUuid);
        }
        tag.putString("SourceTag", this.getSourceTag());
        tag.putInt("TargetId", this.getTrackedTargetId());
        tag.putInt("Stacks", this.getStacks());
        tag.putInt("MaxStacks", this.getMaxStacks());
        tag.putInt("BubbleColor", this.getBubbleColor());
        tag.putInt("FuseTicksRemaining", this.fuseTicksRemaining);
        tag.putInt("StackIntervalTicks", this.stackIntervalTicks);
        tag.putLong("NextStackGameTime", this.nextStackGameTime);
        tag.putDouble("DamagePerStack", this.damagePerStack);
        tag.putDouble("FullStackDamageBonus", this.fullStackDamageBonus);
        tag.putDouble("BaseExplosionRange", this.baseExplosionRange);
        tag.putDouble("FullStackExplosionRange", this.fullStackExplosionRange);
        tag.putInt("MaxExplosionHitsPerTargetPerTick", this.maxExplosionHitsPerTargetPerTick);
        tag.putBoolean("Detonated", this.detonated);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.ownerUuid = tag.hasUUID("OwnerUuid") ? tag.getUUID("OwnerUuid") : null;
        this.targetUuid = tag.hasUUID("TargetUuid") ? tag.getUUID("TargetUuid") : null;
        this.entityData.set(SOURCE_TAG, normalizeSourceTag(tag.getString("SourceTag")));
        this.setTargetId(tag.getInt("TargetId"));
        this.setStacks(tag.contains("Stacks") ? tag.getInt("Stacks") : 1);
        this.setMaxStacks(tag.contains("MaxStacks") ? tag.getInt("MaxStacks") : 5);
        this.setBubbleColor(tag.contains("BubbleColor") ? tag.getInt("BubbleColor") : DEFAULT_BUBBLE_COLOR);
        this.fuseTicksRemaining = tag.contains("FuseTicksRemaining") ? tag.getInt("FuseTicksRemaining") : 120;
        this.stackIntervalTicks = tag.contains("StackIntervalTicks") ? tag.getInt("StackIntervalTicks") : 20;
        this.nextStackGameTime = tag.getLong("NextStackGameTime");
        this.damagePerStack = tag.contains("DamagePerStack") ? tag.getDouble("DamagePerStack") : 0.5D;
        this.fullStackDamageBonus = tag.contains("FullStackDamageBonus") ? tag.getDouble("FullStackDamageBonus") : 1.0D;
        this.baseExplosionRange = tag.contains("BaseExplosionRange") ? tag.getDouble("BaseExplosionRange") : 1.0D;
        this.fullStackExplosionRange = tag.contains("FullStackExplosionRange") ? tag.getDouble("FullStackExplosionRange") : 2.0D;
        this.maxExplosionHitsPerTargetPerTick = tag.contains("MaxExplosionHitsPerTargetPerTick") ? Math.max(0, tag.getInt("MaxExplosionHitsPerTargetPerTick")) : 3;
        this.detonated = tag.getBoolean("Detonated");
        this.indexRegistered = false;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && this.indexRegistered) {
            FireBladeHelper.unregisterMark(this);
        }
        super.remove(reason);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(0.1F, 0.1F);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0D;
    }

    private void updateTuning(SpecialEffectConfig.FireBladeTuning tuning, boolean resetFuse) {
        this.stackIntervalTicks = Math.max(0, tuning.stackIntervalTicks());
        this.setMaxStacks(tuning.maxStacks());
        if (resetFuse) {
            this.fuseTicksRemaining = Math.max(1, tuning.fuseTicks());
        }
        this.damagePerStack = Math.max(0.0D, tuning.damagePerStack());
        this.fullStackDamageBonus = Math.max(0.0D, tuning.fullStackDamageBonus());
        this.baseExplosionRange = Math.max(0.0D, tuning.baseExplosionRange());
        this.fullStackExplosionRange = Math.max(0.0D, tuning.fullStackExplosionRange());
        this.maxExplosionHitsPerTargetPerTick = Math.max(0, tuning.maxExplosionHitsPerTargetPerTick());
    }

    private void dealExplosionDamage(@Nullable LivingEntity primaryTarget, Vec3 center, double range, int stacks, boolean fullStack, boolean damagePrimaryTarget) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float damage = this.resolveDamageAmount(stacks, fullStack);
        if (damage <= 0.0F || range <= 0.0D) {
            return;
        }
        LivingEntity owner = this.resolveOwner();
        DamageSource source = this.resolveDamageSource(owner);
        AABB searchBox = new AABB(center, center).inflate(range);
        Set<Integer> damagedTargetIds = new HashSet<>();
        int skippedPrimaryTargetId = primaryTarget == null || damagePrimaryTarget ? -1 : primaryTarget.getId();
        if (damagePrimaryTarget && primaryTarget != null && primaryTarget.isAlive() && primaryTarget != owner && this.isInRange(primaryTarget.getBoundingBox(), center, range)) {
            damagedTargetIds.add(primaryTarget.getId());
            if (FireBladeHelper.tryCountExplosionDamageHit(primaryTarget, this.maxExplosionHitsPerTargetPerTick)) {
                AttackManager.doAttackWith(source, damage, primaryTarget, true, true);
            }
        }
        TargetingConditions attackable = owner == null ? null : TargetSelector.getAreaAttackPredicate(0.0D);
        Iterable<? extends Entity> candidates = serverLevel.getEntitiesOfClass(Entity.class, searchBox, entity -> entity instanceof LivingEntity || entity instanceof PartEntity<?>);
        for (Entity candidate : candidates) {
            LivingEntity target = this.resolveLivingTarget(candidate);
            if (target == null || target == owner || target.getId() == skippedPrimaryTargetId || !target.isAlive() || damagedTargetIds.contains(target.getId())) {
                continue;
            }
            if (owner != null && !attackable.test(owner, target)) {
                continue;
            }
            if (!this.isInRange(target.getBoundingBox(), center, range)) {
                continue;
            }
            if (!FireBladeHelper.tryCountExplosionDamageHit(target, this.maxExplosionHitsPerTargetPerTick)) {
                continue;
            }
            damagedTargetIds.add(target.getId());
            AttackManager.doAttackWith(source, damage, target, true, true);
        }
    }

    private void playExplosionVisual(Vec3 center, double groundY, double range) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float pitch = 0.92F + this.random.nextFloat() * 0.16F;
        serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.1F, pitch);
        if (isQuestionBubble()) {
            serverLevel.sendParticles(CSAParticleRegistry.QUESTION_BURST.get(), center.x, center.y, center.z, 0, range, 0.0D, 0.0D, 1.0D);
            return;
        }
        double explosionVisualSize = Math.max(0.1D, range * 1.5D);
        double ringRange = Math.max(0.1D, range);
        serverLevel.sendParticles(CSAParticleRegistry.SWORD_EXPLOSION.get(), center.x, center.y, center.z, 0, explosionVisualSize, 0.0D, 0.0D, 1.0D);
        serverLevel.sendParticles(CSAParticleRegistry.YELLOW_RING.get(), center.x, groundY + 1.0D, center.z, 0, ringRange, RING_SCALE_PER_RANGE, RING_LIFETIME_TICKS, 1.0D);
    }

    private float resolveDamageAmount(int stacks, boolean fullStack) {
        LivingEntity owner = this.resolveOwner();
        if (owner == null) {
            return 0.0F;
        }
        double scale = this.damagePerStack * (double)Math.max(1, stacks);
        if (fullStack) {
            scale *= 1.0D + this.fullStackDamageBonus;
        }
        double damage = owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * scale;
        return (float)DamageScalingHelper.applyGlobalDamageMultipliers(owner, damage);
    }

    private DamageSource resolveDamageSource(@Nullable LivingEntity owner) {
        if (owner != null) {
            return this.damageSources().indirectMagic(this, owner);
        }
        return this.damageSources().magic();
    }

    @Nullable
    private LivingEntity resolveOwner() {
        if (this.ownerUuid == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity owner = serverLevel.getEntity(this.ownerUuid);
        return owner instanceof LivingEntity living ? living : null;
    }

    @Nullable
    private LivingEntity resolveTargetEntity() {
        Entity directTarget = this.level().getEntity(this.getTrackedTargetId());
        if (directTarget instanceof LivingEntity living) {
            return living;
        }
        if (this.targetUuid == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity uuidTarget = serverLevel.getEntity(this.targetUuid);
        if (uuidTarget instanceof LivingEntity living) {
            this.setTargetId(living.getId());
            return living;
        }
        return null;
    }

    @Nullable
    private LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof PartEntity<?> partEntity) {
            resolved = partEntity.getParent();
        }
        return resolved instanceof LivingEntity living ? living : null;
    }

    private Vec3 resolveExplosionCenter(@Nullable LivingEntity target) {
        if (target == null) {
            return this.position().add(0.0D, 0.5D, 0.0D);
        }
        return target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
    }

    private void moveToTarget(LivingEntity target) {
        this.setPos(target.getX(), target.getY(), target.getZ());
    }

    private boolean isInRange(AABB box, Vec3 center, double range) {
        double dx = FireBladeMarkEntity.distanceToInterval(center.x, box.minX, box.maxX);
        double dy = FireBladeMarkEntity.distanceToInterval(center.y, box.minY, box.maxY);
        double dz = FireBladeMarkEntity.distanceToInterval(center.z, box.minZ, box.maxZ);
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

    private void setTargetId(int targetId) {
        this.entityData.set(TARGET_ID, targetId);
    }

    private void setStacks(int stacks) {
        this.entityData.set(STACKS, Math.max(0, stacks));
    }

    private void setMaxStacks(int maxStacks) {
        this.entityData.set(MAX_STACKS, Math.max(1, maxStacks));
    }

    private void setBubbleColor(int bubbleColor) {
        this.entityData.set(BUBBLE_COLOR, bubbleColor & 0xFFFFFF);
    }

    public static String normalizeSourceTag(@Nullable String sourceTag) {
        return sourceTag == null || sourceTag.isBlank() ? DEFAULT_SOURCE_TAG : sourceTag;
    }

    public boolean isQuestionBubble() {
        return CSASpecialEffectRegistry.WE_WHO_QUESTION.getId().getPath().equals(getSourceTag());
    }
}
