package com.starfantasy.slashart.entity;

import com.starfantasy.library.registry.StarFantasyLibraryParticleRegistry;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.util.ArrayList;
import java.util.List;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class DayBreakWaveEntity extends Entity {
    public static final int ARROWS = 9, HIT_TICKS = 10;
    private final List<DayBreakArrowEntity> arrows = new ArrayList<>();
    private Player owner;
    private Vec3 origin = Vec3.ZERO;
    private long birth;
    private int mode, color;
    private float damage;
    private double radius;
    private boolean launched, exploded;

    public DayBreakWaveEntity(EntityType<? extends DayBreakWaveEntity> type, Level level) {
        super(type, level); noPhysics = true; setNoGravity(true);
    }
    public DayBreakWaveEntity(ServerLevel level, Player owner, Vec3 origin, Vec3 landing,
                              int mode, int color, float damage, double radius) {
        this(CSAEntityRegistry.DAY_BREAK_WAVE.get(), level);
        this.owner = owner; this.origin = origin; this.mode = mode; this.color = color & 0xFFFFFF;
        this.damage = damage; this.radius = radius; birth = level.getGameTime(); setPos(landing);
    }
    public int mode() { return mode; }
    public int hitTick() { return HIT_TICKS; }
    public long age() { return level().getGameTime() - birth; }
    public boolean exploded() { return exploded; }
    public double radius() { return radius; }
    public double explosionSize() { return radius * 2; }
    public List<DayBreakArrowEntity> arrows() { return List.copyOf(arrows); }

    public void launch() {
        if (launched || !(level() instanceof ServerLevel level)) return;
        launched = true;
        Vec3 delta = position().subtract(origin);
        Vec3 forward = new Vec3(delta.x, 0, delta.z).normalize();
        if (forward.lengthSqr() < 1e-12) {
            double yaw = Math.toRadians(owner.getYRot()); forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        }
        for (int i = 0; i < ARROWS; i++) {
            List<Vec3> path;
            if (mode == 1) path = DayBreakArrowEntity.turningTrajectory(origin, position(), upperRadial(forward, i));
            else {
                double angle = i * Math.PI * 2 / ARROWS;
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 start = position().add(radial.scale(mode == 2 ? 6 : 10)).add(0, mode == 2 ? 20 : 1, 0);
                Vec3 end = mode == 2 ? position().add(radial) : position();
                path = DayBreakArrowEntity.straightTrajectory(start, end, hitTick());
            }
            var arrow = new DayBreakArrowEntity(level, this, path, color, birth);
            arrows.add(arrow); level.addFreshEntity(arrow);
        }
    }
    public static Vec3 upperRadial(Vec3 forward, int index) {
        double angle = Math.toRadians(10 + index * 20);
        return new Vec3(forward.z * Math.cos(angle), Math.sin(angle), -forward.x * Math.cos(angle));
    }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (owner == null || owner.isRemoved() || owner.level() != level) { discard(); return; }
        if (!exploded && age() >= hitTick()) { exploded = true; explode(level); }
        if (age() >= hitTick() + 10) discard();
    }
    private void explode(ServerLevel level) {
        for (var player : level.players()) level.sendParticles(player, StarFantasyLibraryParticleRegistry.SWORD_EXPLOSION.get(),
                true, getX(), getY(), getZ(), 0, explosionSize(), 0, 0, 1);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.4F, 1F);
        var source = damageSources().indirectMagic(this, owner);
        var attackable = TargetSelector.getAreaAttackPredicate(0);
        for (var victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(radius),
                e -> e.isAlive() && !e.isRemoved() && e != owner && !owner.isAlliedTo(e)
                        && (!(e instanceof Player p) || !p.isCreative() && !p.isSpectator())
                        && attackable.test(owner, e))) {
            var box = victim.getBoundingBox();
            Vec3 nearest = new Vec3(Mth.clamp(getX(), box.minX, box.maxX), Mth.clamp(getY(), box.minY, box.maxY),
                    Mth.clamp(getZ(), box.minZ, box.maxZ));
            if (nearest.distanceToSqr(position()) > radius * radius) continue;
            AttackManager.doAttackWith(source, damage, victim, true, true);
        }
    }
    @Override public void remove(RemovalReason reason) {
        if (!isRemoved() && !level().isClientSide) arrows.forEach(Entity::discard);
        super.remove(reason);
    }
    @Override public boolean isPickable() { return false; }
    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
