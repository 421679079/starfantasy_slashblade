package com.starfantasy.slashart.entity;

import com.starfantasy.library.vfx.api.BlackHoleVisual;
import com.starfantasy.slashart.art.DimensionalSlashArt;
import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import mods.flammpfeil.slashblade.util.AttackManager;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkHooks;

public final class CurtainBlackHoleEntity extends Entity implements BlackHoleVisual {
    public static final int IMPACT_TICK = 200;
    public static final int LIFETIME = IMPACT_TICK + 34;
    private static final TicketType<UUID> ANCHOR_TICKET = TicketType.create(
            "curtain_black_hole", Comparator.<UUID>naturalOrder(), LIFETIME + 1);
    private static final int TICKET_RADIUS = 2;
    private static final double VIEWER_RADIUS = 40;
    private static final double CAST_DISTANCE = 15;
    private static final double GROUND_CLEARANCE = 10;
    public static final float PULL_RADIUS = 30F;
    private static final double IMPACT_RADIUS = 15;
    private static final double CORE_RADIUS = 15;
    private static final int CORE_DAMAGE_INTERVAL = 20;
    private static final double CORE_DAMAGE_FRACTION = .02;
    private static final Scales VISUAL_SCALES = new Scales(1F, 1F, 1F, 1.5F);
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(
            CurtainBlackHoleEntity.class, EntityDataSerializers.LONG);

    private ServerPlayer caster;
    private double totalDamage;
    private int hits;
    private boolean exploded;
    private ChunkPos heldChunk;

    public CurtainBlackHoleEntity(EntityType<? extends CurtainBlackHoleEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static boolean open(ServerPlayer caster, double totalDamage, int hits) {
        ServerLevel level = caster.serverLevel();
        CurtainBlackHoleEntity hole = CSAEntityRegistry.CURTAIN_BLACK_HOLE.get().create(level);
        if (hole == null) return false;
        hole.setPos(castCenter(caster));
        hole.setYRot(caster.getYRot());
        hole.caster = caster;
        hole.totalDamage = totalDamage;
        hole.hits = hits;
        long now = level.getGameTime();
        hole.entityData.set(START, now);
        if (!level.addFreshEntity(hole)) return false;
        level.playSound(null, hole.getX(), hole.getY(), hole.getZ(), SoundEvents.END_PORTAL_SPAWN,
                SoundSource.PLAYERS, 3F, 1F);
        hole.heldChunk = hole.chunkPosition();
        level.getChunkSource().addRegionTicket(ANCHOR_TICKET, hole.heldChunk, TICKET_RADIUS, hole.getUUID());
        return true;
    }

    private static Vec3 castCenter(ServerPlayer caster) {
        Vec3 forward = Vec3.directionFromRotation(0, caster.getYRot());
        Vec3 point = caster.getEyePosition().add(forward.scale(CAST_DISTANCE));
        var floor = caster.level().clip(new ClipContext(point,
                new Vec3(point.x, caster.level().getMinBuildHeight() - 1, point.z),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double groundY = floor.getType() == HitResult.Type.BLOCK ? floor.getLocation().y : caster.getY();
        return new Vec3(point.x, groundY + GROUND_CLEARANCE, point.z);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(START, -1L);
    }

    @Override
    public Scales blackHoleScales() {
        return VISUAL_SCALES;
    }

    @Override
    public int blackHoleImpactTick() {
        return IMPACT_TICK;
    }

    @Override
    public float age(float partialTick) {
        long start = entityData.get(START);
        return start < 0 ? 0 : Math.max(0, level().getGameTime() - start + partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        int age = (int) age(0);
        if (age > 0 && age <= IMPACT_TICK && age % CORE_DAMAGE_INTERVAL == 0 && hasCaster(level)) {
            damageCore(level);
        }
        if (age >= LIFETIME) {
            discard();
        } else if (age >= IMPACT_TICK) {
            if (!exploded) {
                exploded = true;
                explode(level);
            }
        } else if (hasCaster(level)) {
            Vec3 center = position();
            AABB area = new AABB(center, center).inflate(PULL_RADIUS + 1.0E-6);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                    target -> DimensionalSlashArt.isBlackHoleTarget(caster, target, center, PULL_RADIUS))) {
                attract(target);
            }
        }
    }

    private void damageCore(ServerLevel level) {
        float damage = (float)(totalDamage * CORE_DAMAGE_FRACTION);
        if (damage <= 0) return;
        Vec3 center = position();
        AABB area = new AABB(center, center).inflate(CORE_RADIUS + 1.0E-6);
        var source = DamageScalingHelper.meleeDamageSource(caster);
        for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, area,
                target -> DimensionalSlashArt.isBlackHoleTarget(caster, target, center, CORE_RADIUS))) {
            AttackManager.doAttackWith(source, damage, enemy, true, true);
        }
    }

    private boolean hasCaster(ServerLevel level) {
        return caster != null && caster.level() == level && caster.isAlive() && !caster.isRemoved();
    }

    private void attract(LivingEntity target) {
        if (!target.isPushable()) return;
        var movement = target.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null && movement.getBaseValue() <= 1.0E-6) return;
        double susceptibility = 1 - Mth.clamp(target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1);
        if (susceptibility <= 0) return;
        Vec3 inward = position().subtract(target.getBoundingBox().getCenter());
        double distance = inward.length();
        Vec3 desired = inward.scale(susceptibility * Math.min(.50, .95 / Math.max(.001, distance)));
        target.setDeltaMovement(target.getDeltaMovement().lerp(desired, .40 * susceptibility));
        target.hurtMarked = true;
        target.hasImpulse = true;
    }

    private void explode(ServerLevel level) {
        level.playSound(null, getX(), getY(), getZ(), CSASoundRegistry.CURTAIN_COLLAPSE.get(),
                SoundSource.PLAYERS, 5F, 1F);
        ServerPlayer owner = hasCaster(level) ? caster : null;
        if (owner != null) {
            DimensionalSlashArt.dealBlackHoleBurstDamage(owner, position(), IMPACT_RADIUS, totalDamage, hits);
        }
        for (ServerPlayer player : level.players()) {
            double x = player.getX() - getX(), z = player.getZ() - getZ();
            if ((owner == null || !player.getUUID().equals(owner.getUUID()))
                    && x*x + z*z <= VIEWER_RADIUS*VIEWER_RADIUS) impactScreen(player);
        }
        if (owner != null) impactScreen(owner);
    }

    private static boolean hasClient(ServerPlayer player) {
        return !(player instanceof FakePlayer) && player.connection != null;
    }

    private void impactScreen(ServerPlayer player) {
        if (!hasClient(player)) return;
        SlashArtScreenEffects.impact(player, getUUID());
        SlashArtScreenEffects.impactShake(player, 0, 20, 20, 3F);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return blackHoleCullingBounds(position());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return blackHoleInRenderRange(distance);
    }

    @Override public boolean isAttackable() { return false; }
    @Override
    public void remove(RemovalReason reason) {
        if (heldChunk != null && level() instanceof ServerLevel level) {
            level.getChunkSource().removeRegionTicket(ANCHOR_TICKET, heldChunk, TICKET_RADIUS, getUUID());
            heldChunk = null;
        }
        super.remove(reason);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
