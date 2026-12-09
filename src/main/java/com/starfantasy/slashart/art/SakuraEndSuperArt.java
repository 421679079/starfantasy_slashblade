package com.starfantasy.slashart.art;

import com.starfantasy.library.vfx.StarFantasyCageGeometry;

import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.config.SakuraEndSuperSettings.SuperTuning;
import com.starfantasy.slashart.entity.*;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.network.*;
import com.starfantasy.slashart.registry.*;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.*;
import mods.flammpfeil.slashblade.ability.Untouchable;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class SakuraEndSuperArt {
    private static final Map<UUID, Cast> ACTIVE = new HashMap<>();
    private static final int SHAKE_TICKS = 30;
    private static final int SHAKE_HOLD_TICKS = StarFantasyCageGeometry.FINAL_TICK - StarFantasyCageGeometry.FIRST_BURST_TICK;
    private static final int SHAKE_FADE_TICKS = SHAKE_TICKS - SHAKE_HOLD_TICKS;
    private SakuraEndSuperArt() {}

    public static boolean isActive(LivingEntity user) { return ACTIVE.containsKey(user.getUUID()); }
    public static boolean tryStart(LivingEntity user) {
        if (!(user.level() instanceof ServerLevel level) || !user.isAlive()) return false;
        if (isActive(user)) return true;
        if (!SakuraEndArt.hasGround(user)) return false;
        SuperTuning tuning = AddonConfig.sakuraEndSuper();
        if (SlashArtRankHelper.getDisplayedRankLevel(user) < tuning.superRequiredRank()) return false;
        ItemStack blade = user.getMainHandItem();
        ISlashBladeState state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) return false;
        Vec3 center = user.position().add(Vec3.directionFromRotation(0, user.getYRot()).scale(10));
        SakuraCageEntity visual = CSAEntityRegistry.SAKURA_CAGE.get().create(level);
        visual.configure(center, user.getYRot(), state.getColorCode());
        if (!level.addFreshEntity(visual)) return false;
        Cast cast = new Cast(level, user, visual, tuning);
        ACTIVE.put(user.getUUID(), cast);
        cast.controlTargets();
        cast.protectCaster();
        level.playSound(null, user.getX(), user.getY(), user.getZ(), CSASoundRegistry.SAKURA_END_1.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 1F, 1F);
        level.playSound(null, center.x, center.y, center.z, CSASoundRegistry.SAKURA_END_2.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 2F, 1F);
        return true;
    }
    public static void clearRuntimeState() {
        ACTIVE.values().forEach(cast -> { cast.clearControl(); cast.visual.discard(); }); ACTIVE.clear();
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        for (var entry : new ArrayList<>(ACTIVE.entrySet())) {
            Cast cast = entry.getValue();
            long elapsed = cast.level.getGameTime() - cast.started;
            if (elapsed < StarFantasyCageGeometry.FINAL_TICK) {
                cast.controlTargets();
                cast.protectCaster();
            }
            while (cast.impacts < StarFantasyCageGeometry.BLOOMS
                    && elapsed >= StarFantasyCageGeometry.burstTick(cast.impacts)) cast.impact(cast.impacts++);
            if (elapsed >= StarFantasyCageGeometry.FINAL_TICK) {
                ACTIVE.remove(entry.getKey());
                try { cast.finish(); } finally { cast.clearControl(); }
            }
        }
    }

    private static final class Cast {
        final ServerLevel level;
        final LivingEntity user;
        final SakuraCageEntity visual;
        final SuperTuning tuning;
        final Vec3 center;
        final float totalDamage;
        final long started;
        final Set<LivingEntity> controlled = new HashSet<>();
        int impacts;

        Cast(ServerLevel level, LivingEntity user, SakuraCageEntity visual, SuperTuning tuning) {
            this.level = level; this.user = user;
            this.visual = visual; this.tuning = tuning; center = visual.position();
            started = level.getGameTime();
            totalDamage = (float) DamageScalingHelper.applyGlobalDamageMultipliers(user,
                    user.getAttributeValue(Attributes.ATTACK_DAMAGE) * tuning.superBurstDamageMultiplier());
        }
        List<LivingEntity> targets() {
            var targets = new ArrayList<LivingEntity>();
            var ids = new HashSet<Integer>();
            double radius = StarFantasyCageGeometry.DAMAGE_RADIUS;
            var predicate = TargetSelector.getAreaAttackPredicate(0);
            for (Entity candidate : level.getEntities(user, new AABB(center, center).inflate(radius), Entity::isAlive)) {
                Entity resolved = candidate instanceof PartEntity<?> part ? part.getParent() : candidate;
                if (resolved instanceof LivingEntity target && target != user && target.isAlive()
                        && target.position().distanceToSqr(center) <= radius * radius && ids.add(target.getId())
                        && predicate.test(user, target)) targets.add(target);
            }
            return targets;
        }
        void controlTargets() {
            for (LivingEntity target : targets()) {
                controlled.add(target);
                if (!target.hasEffect(CSAMobEffectRegistry.IMMOBILIZE.get()))
                    target.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(), 60, 0, false, false, false));
            }
        }
        void protectCaster() {
            if (user.isAlive() && !user.isRemoved() && user.level() == level) Untouchable.setUntouchable(user, 2);
        }
        void clearControl() {
            for (LivingEntity target : controlled) target.removeEffect(CSAMobEffectRegistry.IMMOBILIZE.get());
            controlled.clear();
        }
        void damage(int segments) {
            if (totalDamage <= 0) return;
            var source = new net.minecraft.world.damagesource.DamageSource(
                    level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(net.minecraft.world.damagesource.DamageTypes.WITHER), visual, user);
            float perHit = totalDamage / tuning.superBurstHitCount();
            for (LivingEntity target : targets()) for (int i = 0; i < segments && target.isAlive(); i++)
                AttackManager.doAttackWith(source, perHit, target, true, true);
        }
        void impact(int index) {
            if (index == 0) playExplosionSound(visual.worldPoint(StarFantasyCageGeometry.finalBurstCenter()));
            damage(1);
            if (index == 0) playShake(new ScreenShakeMessage(0, SHAKE_HOLD_TICKS, SHAKE_FADE_TICKS, .4F));
        }
        void playExplosionSound(Vec3 point) {
            level.playSound(null, point.x, point.y, point.z, CSASoundRegistry.SAKURA_END_BURST.get(),
                    net.minecraft.sounds.SoundSource.PLAYERS, 3F, 1F);
        }
        void finish() {
            playShake(new ScreenShakeMessage(0, 0, SHAKE_FADE_TICKS, .6F));
            controlled.addAll(targets());
            clearControl();
            damage(tuning.superBurstHitCount() - StarFantasyCageGeometry.BLOOMS);
            if (user.isAlive() && !user.isRemoved()) SlashArtRankHelper.setDisplayedRankLevel(user, tuning.postBurstRank());
        }
        void playShake(ScreenShakeMessage message) {
            for (ServerPlayer player : level.players()) {
                if (player == user || player.distanceToSqr(center) <= 64 * 64) {
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
                }
            }
        }
    }
}
