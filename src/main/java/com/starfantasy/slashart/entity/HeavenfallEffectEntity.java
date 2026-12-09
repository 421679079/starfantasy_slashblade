package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.art.HeavenfallArt;
import com.starfantasy.slashart.config.HeavenfallConfig;
import com.starfantasy.slashart.mechanic.SlashHitWindow;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.ArrayList;
import java.util.List;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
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
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class HeavenfallEffectEntity extends Entity {
    public static final int PULL_TICKS = 4, PULL_ROOT_TICKS = 30, ROOT_TICKS = 20;
    public static final int CENTER_STAR_TICKS = 10;
    public static final float CENTER_STAR_ROTATION = 9F, CENTER_STAR_BASE_SIZE = 2.7F * .65F;
    public static final double DAMAGE_RADIUS = 4, BURST_SCALE = .75, BURST_SPEED = 2;
    public record Cut(float yaw, float pitch, float roll, float birth) {}
    public static final List<Cut> CUTS = List.of(
            new Cut(0, 0, 0, 0), new Cut(180, 0, 65, 0),
            new Cut(90, 20, -65, 1), new Cut(270, -20, 90, 1),
            new Cut(60, 30, 35, 4), new Cut(240, -30, -35, 4),
            new Cut(150, 10, 80, 5), new Cut(330, -10, -80, 5),
            new Cut(30, 35, -25, 8), new Cut(210, -35, 25, 8),
            new Cut(120, 15, 75, 9), new Cut(300, -15, -75, 9));
    private static final EntityDataAccessor<Long> BIRTH = SynchedEntityData.defineId(HeavenfallEffectEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> BURST = SynchedEntityData.defineId(HeavenfallEffectEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(HeavenfallEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(HeavenfallEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> CENTER_STAR = SynchedEntityData.defineId(HeavenfallEffectEntity.class, EntityDataSerializers.BOOLEAN);
    private final List<Pulled> pulled = new ArrayList<>();
    private LivingEntity owner;
    private ItemStack blade;
    private float hitDamage;
    private double slashDamage;
    private SlashHitWindow horizontalSlash;
    private int nextHit;
    private boolean captured, slashed;
    private record Pulled(LivingEntity target, Vec3 start) {}

    public HeavenfallEffectEntity(EntityType<? extends HeavenfallEffectEntity> type, Level level) {
        super(type, level); noPhysics = true; setNoGravity(true);
    }
    public HeavenfallEffectEntity(ServerLevel level, LivingEntity owner, ItemStack blade, Vec3 anchor,
                                  int color, HeavenfallConfig.Tuning tuning) {
        this(CSAEntityRegistry.HEAVENFALL_EFFECT.get(), level);
        this.owner = owner; this.blade = blade; setPos(anchor);
        entityData.set(BIRTH, level.getGameTime()); entityData.set(COLOR, color & 0xFFFFFF);
        entityData.set(RADIUS, (float)tuning.pullRadius());
        hitDamage = (float)DamageScalingHelper.applyGlobalDamageMultipliers(owner,
                owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * tuning.damageMultiplier() / CUTS.size());
        slashDamage = DamageScalingHelper.applyGlobalDamageMultipliers(owner,
                owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * tuning.slashDamageMultiplier());
    }
    public boolean centerStar() { return entityData.get(CENTER_STAR); }
    public float centerStarScale(float partial) {
        float age = (float)age(partial);
        return 3 * Mth.clamp(Math.min(age, CENTER_STAR_TICKS - age) / (CENTER_STAR_TICKS / 2F), 0, 1);
    }
    public int color() { return entityData.get(COLOR); }
    public float pullRadius() { return entityData.get(RADIUS); }
    public double age(float partial) { return level().getGameTime() - entityData.get(BIRTH) + partial; }
    public double burstAge(float partial) {
        return entityData.get(BURST) < 0 ? -1 : level().getGameTime() - entityData.get(BURST) + partial;
    }
    public float ringRadius(float partial) { return pullRadius() * (1 - Mth.clamp((float)age(partial) / PULL_TICKS, 0, 1)); }
    public Vec3 burstCenter() { return position().add(0, 2, 0); }
    public int hitsDispatched() { return nextHit; }
    public int pulledCount() { return pulled.size(); }
    public boolean validOwner() {
        if (owner == null || !owner.isAlive() || owner.isRemoved() || owner.level() != level()
                || owner.getMainHandItem() != blade || blade.isEmpty()) return false;
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> !state.isBroken() && !state.isSealed()
                && HeavenfallArt.ART_ID.equals(state.getSlashArtsKey())).orElse(false);
    }
    public void captureTargets() {
        if (captured || !(level() instanceof ServerLevel level) || !validOwner()) return;
        captured = true;
        for (var target : targets(level, position(), pullRadius())) {
            if (!canPull(target)) continue;
            pulled.add(new Pulled(target, target.position()));
            target.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(), PULL_ROOT_TICKS, 0, false, false, true));
            StunManager.setStun(target, PULL_ROOT_TICKS);
        }
    }
    private static boolean canPull(LivingEntity target) {
        return com.starfantasy.slashart.mechanic.PullTargetRules.canPull(target);
    }
    private List<LivingEntity> targets(ServerLevel level, Vec3 center, double radius) {
        var predicate = TargetSelector.getAreaAttackPredicate(0);
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                target -> target != owner && target.isAlive() && !target.isRemoved()
                        && predicate.test(owner, target) && intersectsSphere(target.getBoundingBox(), center, radius));
    }
    public static boolean intersectsSphere(AABB box, Vec3 center, double radius) {
        return new Vec3(Mth.clamp(center.x, box.minX, box.maxX), Mth.clamp(center.y, box.minY, box.maxY),
                Mth.clamp(center.z, box.minZ, box.maxZ)).distanceToSqr(center) <= radius * radius;
    }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (centerStar()) { if (age(0) >= CENTER_STAR_TICKS) discard(); return; }
        if (!validOwner()) { discard(); return; }
        var combo = blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getComboSeq()).orElse(null);
        if (!HeavenfallArt.isCombo(combo)) { discard(); return; }
        double age = age(0);
        if (age > 0 && age <= PULL_TICKS) {
            double progress = age / PULL_TICKS;
            for (var entry : pulled) {
                var target = entry.target();
                if (!target.isAlive() || target.isRemoved() || target.level() != level || !canPull(target)) continue;
                Vec3 next = entry.start().lerp(position(), progress);
                target.move(MoverType.SELF, next.subtract(target.position()));
                target.setDeltaMovement(Vec3.ZERO); target.hurtMarked = true; target.hasImpulse = true;
                target.fallDistance = 0;
            }
        }
        if (!slashed && age >= PULL_TICKS) { slashed = true; spawnHorizontalSlash(level); }
        if (CSAComboRegistry.HEAVENFALL_SHEATH.getId().equals(combo) && entityData.get(BURST) < 0) {
            entityData.set(BURST, level.getGameTime()); AttackManager.playQuickSheathSoundAction(owner);
            var center = burstCenter();
            level.playSound(null, center.x, center.y, center.z, CSASoundRegistry.DIMENSIONALSLASH_2.get(), SoundSource.PLAYERS, 1.5F, 1F);
            spawnCenterStar(level, center);
        }
        double burstAge = burstAge(0);
        if (burstAge >= 0) {
            while (nextHit < CUTS.size() && burstAge >= Math.ceil(CUTS.get(nextHit).birth() / BURST_SPEED)) {
                nextHit++; damageCut(level);
            }
        }
        if (age >= 70) discard();
    }
    private void spawnHorizontalSlash(ServerLevel level) {
        horizontalSlash = SlashHitWindow.spawn(owner, 0, Vec3.ZERO, true, false, slashDamage, color());
        if (horizontalSlash == null) return;
        var slash = horizontalSlash.visual;
        slash.setPos(owner.position().add(0, .8, 0));
        slash.setYRot(owner.getYRot()); slash.setXRot(owner.getXRot());
        level.playSound(null, owner.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1, 1);
    }
    public void tickHorizontalSlash() {
        if (level().isClientSide || isRemoved() || !validOwner() || HeavenfallArt.activeEffect(owner) != this) return;
        var combo = blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getComboSeq()).orElse(null);
        if (!HeavenfallArt.isCombo(combo) || horizontalSlash == null) return;
        if (horizontalSlash.finished()) { horizontalSlash = null; return; }
        if (!horizontalSlash.poll() || horizontalSlash.damage <= 0) return;
        var box = TargetSelector.getResolvedAxisAligned(owner.getBoundingBox(), owner.getLookAngle(), 4);
        var source = owner instanceof Player player ? damageSources().playerAttack(player) : damageSources().mobAttack(owner);
        HeavenfallArt.withSlashHit(owner, () -> {
            for (var target : TargetSelector.getTargettableEntitiesWithinAABB(level(), owner, box, 4)) {
                if (isRemoved() || !validOwner() || HeavenfallArt.activeEffect(owner) != this) break;
                if (!horizontalSlash.firstHit(target)) continue;
                if (target instanceof LivingEntity living) horizontalSlash.beforeHit.accept(living);
                AttackManager.doAttackWith(source, (float) horizontalSlash.damage, target, true, false);
            }
        });
    }
    private void damageCut(ServerLevel level) {
        if (hitDamage <= 0) return;
        for (var target : targets(level, burstCenter(), DAMAGE_RADIUS)) {
            Vec3 motion = target.getDeltaMovement();
            AttackManager.doAttackWith(damageSources().indirectMagic(this, owner), hitDamage, target, true, true);
            target.setDeltaMovement(motion); target.hurtMarked = true;
        }
    }
    private void spawnCenterStar(ServerLevel level, Vec3 center) {
        var star = new HeavenfallEffectEntity(CSAEntityRegistry.HEAVENFALL_EFFECT.get(), level);
        star.entityData.set(CENTER_STAR, true); star.entityData.set(BIRTH, level.getGameTime());
        star.entityData.set(COLOR, color()); star.setPos(center); level.addFreshEntity(star);
    }
    @Override public void remove(RemovalReason reason) {
        if (!level().isClientSide && !centerStar()) HeavenfallArt.finish(owner, this);
        super.remove(reason);
    }
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(centerStar() ? 5 : Math.max(pullRadius(), 6)); }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 256 * 256; }
    @Override public boolean isPickable() { return false; }
    @Override protected void defineSynchedData() {
        entityData.define(BIRTH, 0L); entityData.define(BURST, -1L); entityData.define(COLOR, 0xFFFFFF);
        entityData.define(RADIUS, 10F);
        entityData.define(CENTER_STAR, false);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
