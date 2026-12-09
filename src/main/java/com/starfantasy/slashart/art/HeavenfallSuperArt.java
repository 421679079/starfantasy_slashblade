package com.starfantasy.slashart.art;

import com.starfantasy.library.api.StarFantasySkyApi;
import com.starfantasy.library.network.ScreenEffectMessage;
import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.library.vfx.ImpactAlgorithm;
import com.starfantasy.library.vfx.StarFantasyScreenEffects;
import com.starfantasy.library.vfx.TimeStopOptions;
import com.starfantasy.library.vfx.entity.FinalExplosionEntity;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.config.HeavenfallConfig;
import com.starfantasy.slashart.entity.HeavenfallEffectEntity;
import com.starfantasy.slashart.entity.HeavenfallExostriderEntity;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.mechanic.SlashArtActionLock;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.ExostriderSoundMessage;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.util.StarFantasyScreenShake;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import mods.flammpfeil.slashblade.util.TimeValueHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class HeavenfallSuperArt {
    public static final int MOTION_START_FRAME = 2200, SLASH_FRAME = 2224, SLASH_END_FRAME = 2277;
    public static final int SHEATH_FRAME = 2278, MOTION_END_FRAME = 2299;
    public static final int VOID_MOTION_TICKS = motionTick(MOTION_END_FRAME);
    public static final int RADIAL_TICKS = 22, FLASH_TICKS = 10, FADE_TICKS = 20;
    public static final int FLASH_TICK = 12, SUMMON_TICK = 22;
    public static final int ROOT_TICKS = 40;
    public static final int BURST_TICK = 52, VANISH_TICK = BURST_TICK + FADE_TICKS;
    public static final int MOTION_END_TICK = VOID_MOTION_TICKS, END_TICK = Math.max(MOTION_END_TICK, VANISH_TICK);
    public static final int SKY_TICKS = VANISH_TICK - FLASH_TICK, SHAKE_TICKS = 40;
    public static final int SHAKE_HOLD_TICKS = 20;
    public static final float SHAKE_INTENSITY = 3F;
    public static final int INTRO_SHAKE_TICKS = 10;
    public static final float NUCLEAR_RADIUS = 30, NUCLEAR_SPEED = 2;
    public static final int SUMMON_COLOR = 0xFFFFFF, BURST_COLOR = 0xFF5A16;
    public static final int BURST_BLADE_COUNT = 18, BURST_BLADE_LIFETIME = 20;
    public static final int BURST_BLADE_COLOR = 0xFFFF00;
    public static final float BURST_BLADE_SCALE = 6, BURST_BLADE_SPEED = 1;
    public static final double SUMMON_DISTANCE = 30, FRONT_DISTANCE = 10, DAMAGE_RADIUS = 30;
    public static final double SOUND_RANGE = 30;
    private static final UUID MOVEMENT_LOCK = UUID.fromString("b9750334-ef36-44bb-8634-26e8ae3f074c");
    private static final Map<UUID, Cast> ACTIVE = new HashMap<>();
    private static int motionTick(int frame) { return (int)Math.ceil(TimeValueHelper.getTicksFromFrames(frame - MOTION_START_FRAME)); }

    public static boolean isActive(LivingEntity user) { return ACTIVE.containsKey(user.getUUID()); }
    public static boolean isMovementLocked(LivingEntity user) {
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed != null && speed.getModifier(MOVEMENT_LOCK) != null;
    }
    public static boolean isCombo(ResourceLocation id) {
        return isVoidCombo(id);
    }
    public static boolean isVoidCombo(ResourceLocation id) {
        return CSAComboRegistry.HEAVENFALL_SUPER.getId().equals(id) || CSAComboRegistry.HEAVENFALL_SUPER_SHEATH.getId().equals(id);
    }
    public static void begin(LivingEntity user) {
        UserPoseOverrider.resetRot(user);
        if (!(user.level() instanceof ServerLevel level) || !user.isAlive() || !user.onGround() || HeavenfallArt.isActive(user)) return;
        ItemStack blade = user.getMainHandItem();
        var state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        var tuning = HeavenfallConfig.superSnapshot();
        if (state == null || state.isBroken() || state.isSealed() || !HeavenfallArt.ART_ID.equals(state.getSlashArtsKey())
                || SlashArtRankHelper.getDisplayedRankLevel(user) < tuning.superRequiredRank()
                || SlashArtCooldownHelper.hasActiveCooldown(blade, level.getGameTime())) return;
        var cast = new Cast(level, user, blade, tuning);
        ACTIVE.put(user.getUUID(), cast);
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "Heavenfall super motion lock", 0, AttributeModifier.Operation.ADDITION));
        if (user instanceof ServerPlayer player) SlashArtActionLock.startActionLock(player, BURST_TICK);
        cast.stopMotion();
        int cooldown = tuning.superCooldownTicks();
        SlashArtCooldownHelper.setCooldown(blade, level.getGameTime() + cooldown, cooldown);
        cast.startRadial();
        cast.playSound(false);
    }
    public static void tickPose(LivingEntity user) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            long elapsed = user.level().getGameTime() - state.getLastActionTime();
            if (CSAComboRegistry.HEAVENFALL_SUPER.getId().equals(state.getComboSeq())) {
                if (elapsed >= 16 && elapsed <= 21) UserPoseOverrider.setRot(user, -36F * (elapsed - 15), false);
            } else if (elapsed >= 12) UserPoseOverrider.resetRot(user);
            else if (elapsed >= 5) UserPoseOverrider.setRot(user, -216F + 18F * (elapsed - 4), false);
        });
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void protectCaster(LivingAttackEvent event) {
        var cast = ACTIVE.get(event.getEntity().getUUID());
        if (!event.getEntity().level().isClientSide && cast != null && !cast.motionCancelled && cast.valid()
                && cast.level.getGameTime() - cast.started < MOTION_END_TICK) event.setCanceled(true);
    }
    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        for (var cast : List.copyOf(ACTIVE.values())) {
            long age = cast.level.getGameTime() - cast.started;
            if (!cast.valid() || age >= END_TICK) { clear(cast.user); continue; }
            if (age < BURST_TICK && !cast.motionCancelled) cast.stopMotion();
            else unlockMovement(cast.user);
            if (!cast.skyStarted && age >= FLASH_TICK) cast.startSky();
            if (!cast.summoned && age >= SUMMON_TICK) cast.summon();
            if (!cast.burst && age >= BURST_TICK) cast.burst();
        }
    }
    public static boolean canCancel(LivingEntity user) {
        var cast = ACTIVE.get(user.getUUID());
        return cast != null && !cast.motionCancelled && cast.level.getGameTime() - cast.started >= BURST_TICK;
    }
    public static void cancelMotion(LivingEntity user) {
        var cast = ACTIVE.get(user.getUUID());
        if (!canCancel(user)) return;
        if (!cast.burst) cast.burst();
        cast.motionCancelled = true;
        unlockMovement(user);
        SlashArtActionLock.clear(user); UserPoseOverrider.resetRot(user);
        cast.blade.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            if (isCombo(state.getComboSeq())) state.setComboSeq(ComboStateRegistry.NONE.getId());
        });
        com.starfantasy.slashart.network.CSANetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> user),
                new com.starfantasy.slashart.network.CinematicMotionMessage(user.getId(), ComboStateRegistry.NONE.getId(), user.level().getGameTime()));
    }
    private static void unlockMovement(LivingEntity user) {
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(MOVEMENT_LOCK);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMotion(mods.flammpfeil.slashblade.event.BladeMotionEvent event) {
        var user = event.getEntity();
        if (user.level().isClientSide() || !canCancel(user) || isCombo(event.getCombo())) return;
        cancelMotion(user);
        CSANetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> user),
                new com.starfantasy.slashart.network.CinematicMotionMessage(user.getId(), event.getCombo(), user.level().getGameTime()));
    }
    public static void clear(LivingEntity user) {
        var cast = ACTIVE.remove(user.getUUID());
        if (cast == null) return;
        if (cast.visual != null) cast.visual.discard();
        if (cast.nuclear != null) cast.nuclear.discard();
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(MOVEMENT_LOCK);
        if (!cast.motionCancelled) { SlashArtActionLock.clear(user); UserPoseOverrider.resetRot(user); }
        for (var player : cast.effectRecipients) {
            if (player.level() != cast.level) continue;
            SlashArtScreenEffects.clear(player, cast.radialId);
            SlashArtScreenEffects.clear(player, cast.flashId);
            if (cast.skyRecipients.contains(player)) StarFantasySkyApi.clearTemporarySky(player);
        }
    }
    public static void clearRuntimeState() { new ArrayList<>(ACTIVE.values()).forEach(cast -> clear(cast.user)); }
    public static Vec3 summonPosition(LivingEntity user) { return user.position().add(Vec3.directionFromRotation(0, user.getYRot()).scale(SUMMON_DISTANCE)); }
    public static Vec3 damageCenter(LivingEntity user) { return user.position().add(Vec3.directionFromRotation(0, user.getYRot()).scale(SUMMON_DISTANCE - FRONT_DISTANCE)); }

    private static final class Cast {
        final ServerLevel level;
        final LivingEntity user;
        final ItemStack blade;
        final HeavenfallConfig.SuperTuning tuning;
        final long started;
        final float totalDamage;
        final Vec3 summon, center;
        final UUID flashId = UUID.randomUUID();
        final UUID radialId = UUID.randomUUID();
        final List<ServerPlayer> skyRecipients = new ArrayList<>();
        final List<ServerPlayer> effectRecipients = new ArrayList<>();
        HeavenfallExostriderEntity visual;
        FinalExplosionEntity nuclear;
        boolean skyStarted, summoned, burst, motionCancelled;
        Cast(ServerLevel level, LivingEntity user, ItemStack blade, HeavenfallConfig.SuperTuning tuning) {
            this.level = level; this.user = user; this.blade = blade; this.tuning = tuning;
            started = level.getGameTime();
            summon = summonPosition(user); center = damageCenter(user);
            totalDamage = (float)DamageScalingHelper.applyGlobalDamageMultipliers(user,
                    user.getAttributeValue(Attributes.ATTACK_DAMAGE) * tuning.superBurstDamageMultiplier());
        }
        boolean valid() {
            return user.isAlive() && !user.isRemoved() && user.level() == level && user.getMainHandItem() == blade
                    && blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> !state.isBroken() && !state.isSealed()
                    && HeavenfallArt.ART_ID.equals(state.getSlashArtsKey()) && (motionCancelled || isCombo(state.getComboSeq())
                    || ComboStateRegistry.NONE.getId().equals(state.getComboSeq())
                    && level.getGameTime() - started >= MOTION_END_TICK)).orElse(false);
        }
        void stopMotion() { user.setDeltaMovement(Vec3.ZERO); user.setOnGround(true); user.fallDistance = 0; user.hurtMarked = true; }
        Iterable<ServerPlayer> recipients() {
            var sync = AddonConfig.sectorSlashDriveFinal();
            return StarFantasyScreenShake.collectRecipients(user, level, user.position(),
                    sync.syncScreenEffectsToNearbyPlayers(), sync.screenEffectSyncRange());
        }
        void playSound(boolean casting) {
            Vec3 origin = summon.add(0, HeavenfallExostriderEntity.RENDER_Y_OFFSET, 0);
            var message = new ExostriderSoundMessage(casting, origin.x, origin.y, origin.z);
            for (var player : StarFantasyScreenShake.collectRecipients(user, level, origin, true, SOUND_RANGE)) {
                CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
            }
        }
        void flash(ServerPlayer player, int tick) {
            SlashArtScreenEffects.send(player,
                    new ScreenEffectMessage(level.dimension().location(), flashId, StarFantasyScreenEffects.IMPACT,
                            started + tick, FLASH_TICKS, 1F, ImpactAlgorithm.LUMINANCE));
        }
        void startRadial() {
            var radial = new TimeStopOptions(0, RADIAL_TICKS, 0, .3136F, .025F, 0, 4);
            for (var player : recipients()) {
                effectRecipients.add(player);
                SlashArtScreenEffects.radial(player, radialId, summon.add(0, 4, 0), started, radial);
            }
        }
        void startSky() {
            skyStarted = true;
            for (var target : targets()) {
                target.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(), ROOT_TICKS, 0, false, false, true));
                StunManager.setStun(target, ROOT_TICKS);
                target.setDeltaMovement(Vec3.ZERO); target.hurtMarked = true;
            }
            nuclear = spawnNuclear(summon, SUMMON_COLOR, NUCLEAR_SPEED);
            for (var player : recipients()) {
                if (!effectRecipients.contains(player)) effectRecipients.add(player);
                skyRecipients.add(player);
                StarFantasySkyApi.showTemporarySky(player, "hope", SKY_TICKS);
                flash(player, FLASH_TICK);
                SlashArtScreenEffects.impactShake(player, 0, 0, INTRO_SHAKE_TICKS, 1F);
            }
        }
        void summon() {
            summoned = true;
            visual = new HeavenfallExostriderEntity(level, summon, user.position(), started + SUMMON_TICK, started + VANISH_TICK);
            level.addFreshEntity(visual);
            playSound(true);
        }
        void burst() {
            burst = true;
            spawnNuclear(center, BURST_COLOR, 1F);
            for (int i = 0; i < BURST_BLADE_COUNT; i++) {
                float yaw = i * (360F / BURST_BLADE_COUNT);
                Vec3 direction = Vec3.directionFromRotation(0, yaw);
                var drive = CSAEntityRegistry.CROSS_DRIVE.get().create(level);
                drive.setPos(center);
                drive.setOwner(user);
                drive.setVisualOnly(true);
                drive.starFantasy$setLibraryVisual(true);
                drive.setBladeVariant(CrossDriveEntity.BladeVariant.VANILLA_DRIVE);
                drive.setColor(BURST_BLADE_COLOR);
                drive.setVisualScale(BURST_BLADE_SCALE);
                drive.setRotationRoll(90F);
                drive.setDamage(0);
                drive.setLifetime(BURST_BLADE_LIFETIME);
                drive.shoot(direction.x, direction.y, direction.z, BURST_BLADE_SPEED, 0);
                level.addFreshEntity(drive);
            }
            for (var player : recipients()) {
                SlashArtScreenEffects.impactShake(player, 0, SHAKE_HOLD_TICKS,
                        SHAKE_TICKS - SHAKE_HOLD_TICKS, SHAKE_INTENSITY);
            }
            var targets = targets();
            var source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(DamageTypes.SONIC_BOOM), visual, user);
            float damage = totalDamage / tuning.superBurstHitCount();
            if (damage > 0) for (var target : targets) for (int hit = 0; hit < tuning.superBurstHitCount() && target.isAlive(); hit++) {
                Vec3 motion = target.getDeltaMovement();
                AttackManager.doAttackWith(source, damage, target, true, true);
                target.setDeltaMovement(motion); target.hurtMarked = true;
            }
            SlashArtRankHelper.setDisplayedRankLevel(user, tuning.postBurstRank());
        }
        List<LivingEntity> targets() {
            var predicate = TargetSelector.getAreaAttackPredicate(0);
            return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(DAMAGE_RADIUS),
                    target -> target != user && target.isAlive() && !target.isRemoved() && predicate.test(user, target)
                            && HeavenfallEffectEntity.intersectsSphere(target.getBoundingBox(), center, DAMAGE_RADIUS));
        }
        FinalExplosionEntity spawnNuclear(Vec3 position, int color, float speed) {
            float size = 2 * NUCLEAR_RADIUS / FinalExplosionEntity.DEFAULT_SPHERE_SIZE;
            int duration = (int)Math.ceil(FinalExplosionEntity.DEFAULT_LIFETIME_TICKS / speed);
            var effect = new FinalExplosionEntity(level, position, color, FinalExplosionEntity.DEFAULT_ALPHA, size, true, duration);
            effect.setPlaybackSpeed(speed);
            level.addFreshEntity(effect);
            return effect;
        }
    }
    private HeavenfallSuperArt() {}
}
