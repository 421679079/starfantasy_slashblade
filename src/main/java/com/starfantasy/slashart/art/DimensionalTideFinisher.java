package com.starfantasy.slashart.art;

import com.starfantasy.library.vfx.api.DimensionalTide;
import com.starfantasy.library.vfx.entity.DimensionalTideEntity;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.mechanic.PullTargetRules;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.specialeffects.FireBladeHelper;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class DimensionalTideFinisher {
    private static final double PULL_RADIUS = 20.0;
    private static final double CHARGE_DAMAGE_SHARE = 0.20;
    private static final String SUPER_READY_AT = "StarFantasyBubblesAndBaitsSuperReadyAt";
    private static final ThreadLocal<LivingEntity> SUPPRESS_KNOCKBACK = new ThreadLocal<>();
    private static final Set<DimensionalTideFinisher> ACTIVE = new LinkedHashSet<>();
    private final ServerLevel level;
    private final LivingEntity caster;
    private final DimensionalTideEntity tide;
    private final AddonConfig.BubblesAndBaitsTuning tuning;
    private final double comboMultiplier;
    private long lastAge = -1;

    private DimensionalTideFinisher(ServerLevel level, LivingEntity caster, DimensionalTideEntity tide,
                                   AddonConfig.BubblesAndBaitsTuning tuning, double comboMultiplier) {
        this.level = level;
        this.caster = caster;
        this.tide = tide;
        this.tuning = tuning;
        this.comboMultiplier = comboMultiplier;
    }

    static boolean isOnCooldown(ItemStack blade, long gameTime) {
        var tag = blade.getTag();
        return tag != null && gameTime < tag.getLong(SUPER_READY_AT);
    }

    static boolean start(ServerLevel level, LivingEntity caster, ItemStack blade, Vec3 floor,
                         AddonConfig.BubblesAndBaitsTuning tuning, double comboMultiplier) {
        blade.getOrCreateTag().putLong(SUPER_READY_AT, level.getGameTime() + DimensionalTide.burstDelayTicks(tuning.pullTicks()) + 1);
        var tide = DimensionalTide.play(level, floor, tuning.pullTicks(), (float)(PULL_RADIUS * .25));
        if (tide == null) {
            blade.removeTagKey(SUPER_READY_AT);
            return false;
        }
        var cast = new DimensionalTideFinisher(level, caster, tide, tuning, comboMultiplier);
        ACTIVE.add(cast);
        tide.playChargeSound(3F);
        cast.tick();
        return true;
    }

    static void clear() { ACTIVE.clear(); }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || ACTIVE.isEmpty()) return;
        for (var cast : List.copyOf(ACTIVE)) {
            if (cast.level == level && ACTIVE.contains(cast)) cast.tick();
        }
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) ACTIVE.removeIf(cast -> cast.level == level);
    }

    private boolean valid() {
        return caster.isAlive() && !caster.isRemoved() && caster.level() == level && !tide.isRemoved();
    }

    private void tick() {
        long age = tide.elapsedTicks(), burst = tide.burstTick();
        if (!valid() || age > burst) {
            ACTIVE.remove(this);
            return;
        }
        if (lastAge == age) return;
        lastAge = age;
        if (age == burst) {
            int hits = tuning.superHitCount();
            hitTargets(targets(PULL_RADIUS * .60), hits, phaseDamage(1.0 - CHARGE_DAMAGE_SHARE) / hits, true);
            if (valid()) SlashArtRankHelper.setDisplayedRankLevel(caster, tuning.postBurstRank());
        } else if (age % 2 == 0) {
            int extraTicks = tuning.pullTicks() - DimensionalTide.MIN_CHARGE_TICKS;
            var targets = targets(PULL_RADIUS);
            Vec3 core = tide.corePosition();
            for (LivingEntity target : targets) {
                if (PullTargetRules.canPull(target)) {
                    target.teleportTo(core.x, core.y - target.getBbHeight() * .5, core.z);
                    target.setDeltaMovement(Vec3.ZERO);
                    target.hurtMarked = true;
                }
            }
            if (age <= extraTicks) hitTargets(targets, 1, phaseDamage(CHARGE_DAMAGE_SHARE) / (1 + extraTicks / 2), false);
        }
    }

    private double phaseDamage(double share) {
        return DimensionalSlashArt.resolveScaledDamage(caster, tuning.superTotalDamage() * comboMultiplier * share);
    }

    private Set<LivingEntity> targets(double radius) {
        Vec3 core = tide.corePosition();
        Set<LivingEntity> result = new LinkedHashSet<>();
        for (Entity candidate : level.getEntities(caster, new AABB(core, core).inflate(radius),
                e -> e instanceof LivingEntity || e instanceof PartEntity<?>)) {
            var target = DimensionalSlashArt.resolveLivingTarget(candidate);
            if (target != null && target != caster && target.isAlive()
                    && DimensionalSlashArt.isInRange(target.getBoundingBox(), core, radius)
                    && DimensionalSlashArt.passesSlashBladeTargetFilter(caster, target)) result.add(target);
        }
        return result;
    }

    private void hitTargets(Set<LivingEntity> targets, int hits, double damage, boolean burst) {
        if (damage <= 0) return;
        var source = caster.damageSources().indirectMagic(caster, caster);
        for (LivingEntity target : targets) {
            if (!valid()) return;
            if (!target.isAlive() || target.level() != level) continue;
            FireBladeHelper.tryApplyStacksFromSkillDamage(caster, target);
            for (int i = 0; i < hits && target.isAlive() && target.level() == level && valid(); i++) {
                hit(source, (float)damage, target, burst && i == 0);
            }
        }
    }

    private static void hit(DamageSource source, float damage, LivingEntity target, boolean allowKnockback) {
        LivingEntity previous = SUPPRESS_KNOCKBACK.get();
        SUPPRESS_KNOCKBACK.set(allowKnockback ? null : target);
        try {
            AttackManager.doAttackWith(source, damage, target, true, true);
        } finally {
            if (previous == null) SUPPRESS_KNOCKBACK.remove();
            else SUPPRESS_KNOCKBACK.set(previous);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKnockback(LivingKnockBackEvent event) {
        if (event.getEntity() == SUPPRESS_KNOCKBACK.get()) event.setCanceled(true);
    }
}
