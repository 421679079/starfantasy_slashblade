package com.starfantasy.slashart.art;

import com.starfantasy.library.api.StarFantasySkyApi;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.config.DimensionalSlashExSettings.Shape;
import com.starfantasy.slashart.entity.BlackHoleRiftEntity;
import com.starfantasy.slashart.entity.ConfigurableJudgementCutEntity;
import com.starfantasy.slashart.entity.FinalCurtainRiftEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.specialeffects.FireBladeHelper;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.util.JudgementCutVisualHelper;
import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.slashart.util.StarFantasyScreenShake;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.RayTraceHelper;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.entity.PartEntity;

public final class DimensionalSlashArt {
    private static final ResourceLocation ART_ID = StarFantasySlashArtMod.id("dimensional_slash");
    private static final ResourceLocation EX_ART_ID = StarFantasySlashArtMod.id("dimensional_slash_ex");
    private static final int SUPER_BLACK_HOLE_LIFETIME_TICKS = 60;
    private static final int SUPER_BLACK_HOLE_GROW_TICKS = 5;
    private static final int SUPER_BLACK_HOLE_FADE_TICKS = 5;
    private static final int SUPER_BURST_SEQUENCE_VISUAL_TICKS = 12;
    private static final float SUPER_A5_SLASH_SIZE_SCALE = 3.0F;
    private static final double VANILLA_AIR_REACH = 5.0;
    private static final double VANILLA_ENTITY_REACH = 7.0;
    private static final double FINAL_CURTAIN_TARGET_DISTANCE = 7.0D;
    private static final double FINAL_CURTAIN_FALLBACK_DROP_DISTANCE = 5.0D;
    static final Map<UUID, RecastState> BUBBLES_RECASTS = new ConcurrentHashMap<>();
    private static final Map<UUID, RecastState> RECAST_STATES = new ConcurrentHashMap<>();
    private static final Map<UUID, PreparedCast> PREPARED_CASTS = new ConcurrentHashMap<>();
    private static final Map<UUID, SuperState> SUPER_STATES = new ConcurrentHashMap<>();

    public static void clearRuntimeState() {
        RECAST_STATES.clear();
        BUBBLES_RECASTS.clear();
        PREPARED_CASTS.clear();
        SUPER_STATES.clear();
        DimensionalTideFinisher.clear();
    }

    private DimensionalSlashArt() {
    }

    public static ResourceLocation activate(LivingEntity user) {
        return DimensionalSlashArt.normalJudgementCutCombo(user, false);
    }

    public static ResourceLocation activateJust(LivingEntity user) {
        return DimensionalSlashArt.normalJudgementCutCombo(user, true);
    }

    public static ResourceLocation activateEx(LivingEntity user) {
        return DimensionalSlashArt.prepareExActivation(user, false);
    }

    public static ResourceLocation activateExJust(LivingEntity user) {
        return DimensionalSlashArt.prepareExActivation(user, true);
    }

    public static boolean isDimensionalSlashArt(ResourceLocation slashArtId) {
        return ART_ID.equals(slashArtId) || isCurtainArt(slashArtId) || BubblesAndBaitsArt.ID.equals(slashArtId);
    }

    public static boolean isConfiguredDimensionalSlash(LivingEntity user) {
        return user != null && DimensionalSlashArt.isDimensionalSlashBlade(user.getMainHandItem());
    }

    public static boolean shouldBlockAirborneCast(LivingEntity user, ResourceLocation slashArtId) {
        return isCurtainArt(slashArtId) && !user.onGround()
                && user.level().noCollision(user, user.getBoundingBox().move(0, -.05, 0));
    }

    public static boolean isSuperActive(LivingEntity user) {
        return user != null && SUPER_STATES.containsKey(user.getUUID());
    }

    public static ConfigurableJudgementCutEntity spawnNormalDimensionalSlash(LivingEntity user, boolean critical) {
        if (user != null && isBubblesBlade(user.getMainHandItem())) {
            return BubblesAndBaitsArt.spawn(user, critical);
        }
        if (DimensionalSlashArt.isConfiguredDimensionalSlashEx(user)) {
            return DimensionalSlashArt.spawnNormalDimensionalSlashEx(user);
        }
        if (DimensionalSlashArt.isConfiguredDimensionalSlashBase(user)) {
            return DimensionalSlashArt.spawnSimpleDimensionalSlash(user, critical);
        }
        return null;
    }

    private static ConfigurableJudgementCutEntity spawnNormalDimensionalSlashEx(LivingEntity user) {
        if (!DimensionalSlashArt.isConfiguredDimensionalSlashEx(user) || user.level().isClientSide()) {
            return null;
        }
        PreparedCast prepared = PREPARED_CASTS.remove(user.getUUID());
        if (prepared == null || prepared.blade() != user.getMainHandItem() || prepared.superMode()) {
            return null;
        }
        if (!(user.level() instanceof ServerLevel level)) {
            return null;
        }
        AddonConfig.DimensionalSlashExTuning tuning = prepared.tuning();
        double pullDamage = DimensionalSlashArt.resolveScaledDamage(user, tuning.pullDamageMultiplier());
        double explosionDamage = DimensionalSlashArt.resolveScaledDamage(user, tuning.explosionDamageMultiplier());
        FinalCurtainRiftEntity.spawn(level, user, prepared.targetPosition(), pullDamage, explosionDamage, tuning.shape());
        return null;
    }

    private static ConfigurableJudgementCutEntity spawnSimpleDimensionalSlash(LivingEntity user, boolean critical) {
        if (!DimensionalSlashArt.isConfiguredDimensionalSlashBase(user) || user.level().isClientSide()) {
            return null;
        }
        ItemStack blade = user.getMainHandItem();
        AddonConfig.DimensionalSlashTuning tuning = AddonConfig.dimensionalSlash();
        int castCount = recordSuccessfulCast(user, blade, tuning, RECAST_STATES);
        if (castCount <= 0) {
            return null;
        }

        DimensionalSlashArt.addRecastRankReward(user, tuning, castCount);
        Vec3 targetPosition = resolveTargetPosition(user, lockedTarget(user, blade));
        int color = DimensionalSlashArt.readColor(blade);
        double rankBeforeConsume = SlashArtRankHelper.getDisplayedRankLevel(user);
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, tuning.superRequiredRank(), tuning.superRankCost());
        double range = superMode ? tuning.superRange() : tuning.range();
        double baseDamageMultiplier = superMode ? tuning.superTotalDamage() : tuning.totalDamage();
        double totalDamageMultiplier = baseDamageMultiplier * (1.0 + DimensionalSlashArt.resolveRecastDamageBonus(tuning, castCount));
        double totalDamage = DimensionalSlashArt.resolveScaledDamage(user, totalDamageMultiplier);
        int hitCount = superMode ? tuning.superHitCount() : tuning.hitCount();

        if (superMode) {
            DimensionalSlashArt.pullTargetsToVisualCenter(user, targetPosition, range, tuning.superPullRange());
        }

        return spawnCut(user, targetPosition, color, rankBeforeConsume, critical, superMode, range, hitCount, totalDamage);
    }

    static ConfigurableJudgementCutEntity spawnCut(LivingEntity user, Vec3 targetPosition, int color, double rank,
                                                   boolean critical, boolean enhanced, double range, int hitCount, double totalDamage) {
        ConfigurableJudgementCutEntity cut = new ConfigurableJudgementCutEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CONFIGURABLE_JUDGEMENT_CUT.get()), user.level());
        cut.setPos(targetPosition.x, targetPosition.y, targetPosition.z);
        cut.setShooter(user);
        cut.setColor(color);
        cut.setRank((float)rank);
        cut.setIsCritical(critical);
        cut.setUpwardKnockback(enhanced);
        cut.setNoClip(true);
        cut.configure(range, hitCount, totalDamage, true);
        cut.setChromaticEnabled(enhanced);
        user.level().addFreshEntity(cut);
        DimensionalSlashArt.playVanillaSpawnSound(user, cut.position());
        if (enhanced) {
            DimensionalSlashArt.playSuperSound(user.level(), targetPosition);
        }
        return cut;
    }

    public static boolean shouldDeferCooldown(Player player, ItemStack blade) {
        if (player == null || blade.isEmpty() || !DimensionalSlashArt.isDimensionalSlashBlade(blade)) {
            return false;
        }
        return isBubblesBlade(blade) || (isDimensionalSlashBaseBlade(blade) && AddonConfig.dimensionalSlash().maxRecastCount() > 0);
    }

    public static void tickRecastWindow(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        tickRecastWindow(player, RECAST_STATES);
        tickRecastWindow(player, BUBBLES_RECASTS);
    }

    private static void tickRecastWindow(Player player, Map<UUID, RecastState> recasts) {
        RecastState state = recasts.get(player.getUUID());
        if (state == null) {
            return;
        }
        long now = player.level().getGameTime();
        if (now > state.graceUntilTick()) {
            DimensionalSlashArt.applyConfiguredCooldown(player, DimensionalSlashArt.resolveCooldownBlade(player, state));
            recasts.remove(player.getUUID());
        }
    }

    public static void clearRecastState(LivingEntity entity) {
        if (entity != null) {
            RECAST_STATES.remove(entity.getUUID());
            BUBBLES_RECASTS.remove(entity.getUUID());
            PREPARED_CASTS.remove(entity.getUUID());
        }
    }

    public static void applyConfiguredCooldown(Player player, ItemStack blade) {
        if (player == null || player.level().isClientSide() || blade.isEmpty()) {
            return;
        }
        int cooldownTicks = DimensionalSlashArt.resolveCooldownTicks(blade);
        if (cooldownTicks <= 0) {
            return;
        }
        SlashArtCooldownHelper.setCooldown(blade, player.level().getGameTime() + (long)cooldownTicks, cooldownTicks);
    }

    public static void tickActiveDimensionalSlash(LivingEntity user) {
        if (user == null || user.level().isClientSide()) return;
        SuperState cast = SUPER_STATES.get(user.getUUID());
        if (cast == null) return;
        long now = user.level().getGameTime();
        ISlashBladeState bladeState = resolveBladeState(user);
        if (bladeState == null || !user.isAlive() || user.isRemoved() || user.level() != cast.level
                || user.getMainHandItem() != cast.blade || bladeState.isBroken() || bladeState.isSealed()) {
            clearActivation(user, true); return;
        }
        if (cast.a5Started() && now - cast.a5StartedTick >= CinematicArtMotion.A5.ticks()) {
            clearActivation(user, false); return;
        }
        if (!CinematicArtMotion.isPlaying(user, cast.a5Started() ? CinematicArtMotion.A5 : cast.windup)) {
            clearActivation(user, true); return;
        }
        applySuperLock(user, cast, bladeState);
        if (!cast.a5Started()) {
            if (now - cast.startedTick() >= cast.tuning.superA5TransitionTicks() + 1L) {
                cast.markA5Started(now);
                CinematicArtMotion.play(user, CinematicArtMotion.A5);
            }
            return;
        }
        long age = now - cast.a5StartedTick;
        while (cast.visualCount < 3 && age >= 15 + cast.visualCount * 2) {
            float roll = cast.visualCount == 0 ? 35 : cast.visualCount == 1 ? 40 : 30;
            CinematicArtMotion.slashVisual(user, roll, SUPER_A5_SLASH_SIZE_SCALE, false, true, cast.visualCount > 0);
            CinematicArtMotion.slashVisual(user, roll, SUPER_A5_SLASH_SIZE_SCALE, true, true, cast.visualCount > 0);
            cast.visualCount++;
            if (!cast.burstTriggered()) triggerBlackHoleBurstPhase(user, cast);
        }
    }

    public static void clearActivation(LivingEntity user, boolean clearControlledEffects) {
        if (user == null) {
            return;
        }
        SuperState superState = SUPER_STATES.remove(user.getUUID());
        if (superState != null) {
            CinematicArtMotion.stop(user);
            DimensionalSlashArt.discardBlackHole(user, superState);
        }
        PREPARED_CASTS.remove(user.getUUID());
    }

    private static ResourceLocation prepareExActivation(LivingEntity user, boolean just) {
        if (!DimensionalSlashArt.isConfiguredDimensionalSlashEx(user)) {
            return DimensionalSlashArt.normalJudgementCutCombo(user, just);
        }
        if (shouldBlockAirborneCast(user, EX_ART_ID)) return ComboStateRegistry.NONE.getId();
        if (!user.onGround()) user.setOnGround(true);
        ResourceLocation normalCombo = DimensionalSlashArt.normalJudgementCutCombo(user, just);
        if (user.level().isClientSide()) {
            return normalCombo;
        }
        PreparedCast prepared = DimensionalSlashArt.prepareCast(user);
        if (prepared == null) {
            return ComboStateRegistry.NONE.getId();
        }
        if (prepared.superMode()) {
            var windup = CinematicArtMotion.CURTAIN;
            DimensionalSlashArt.startSuperCast(user, prepared, windup);
            return windup.id();
        }
        PREPARED_CASTS.put(user.getUUID(), prepared);
        return normalCombo;
    }

    private static PreparedCast prepareCast(LivingEntity user) {
        if (!DimensionalSlashArt.isConfiguredDimensionalSlashEx(user) || user.level().isClientSide()) {
            return null;
        }
        ItemStack blade = user.getMainHandItem();
        AddonConfig.DimensionalSlashExTuning tuning = curtainTuning(blade);
        double rankBeforeDrop = SlashArtRankHelper.getDisplayedRankLevel(user);
        boolean superMode = rankBeforeDrop + 1.0E-6 >= tuning.superRequiredRank();
        Vec3 targetPosition = superMode
                ? resolveSuperBlackHoleCenter(user, blade, tuning)
                : DimensionalSlashArt.resolveFinalCurtainActivationPoint((ServerLevel) user.level(), user);
        return new PreparedCast(blade, targetPosition, tuning, superMode);
    }

    static int recordSuccessfulCast(LivingEntity user, ItemStack blade, AddonConfig.RecastTuning tuning,
                                    Map<UUID, RecastState> recasts) {
        if (!(user instanceof Player player)) {
            return 1;
        }
        int maxRecastCount = Math.max(0, tuning.maxRecastCount());
        if (maxRecastCount <= 0) {
            return 1;
        }
        UUID playerId = player.getUUID();
        long now = player.level().getGameTime();
        RecastState previous = recasts.get(playerId);
        if (previous != null) {
            if (now > previous.graceUntilTick() || previous.castCount() >= 1 + maxRecastCount) {
                DimensionalSlashArt.applyConfiguredCooldown(player, DimensionalSlashArt.resolveCooldownBlade(player, previous));
                recasts.remove(playerId);
                return 0;
            }
            int nextCastCount = previous.castCount() + 1;
            recasts.put(playerId, new RecastState(blade, nextCastCount, now + DimensionalSlashArt.resolveGraceTicks(tuning, nextCastCount)));
            return nextCastCount;
        }
        recasts.put(playerId, new RecastState(blade, 1, now + DimensionalSlashArt.resolveGraceTicks(tuning, 1)));
        return 1;
    }

    static double resolveRecastDamageBonus(AddonConfig.RecastTuning tuning, int castCount) {
        int completedRecasts = Math.max(0, castCount - 1);
        if (completedRecasts <= 0) {
            return 0.0;
        }
        double perCast = Math.max(0.0, tuning.recastDamageBonusPerCast());
        double cap = Math.max(0.0, tuning.recastDamageBonusCap());
        return Math.min(cap, perCast * (double)completedRecasts);
    }

    static void addRecastRankReward(LivingEntity user, AddonConfig.RecastTuning tuning, int castCount) {
        double reward = DimensionalSlashArt.resolveRecastRankReward(tuning, castCount);
        if (reward > 0.0) {
            SlashArtRankHelper.addDisplayedRankUnits(user, reward);
        }
    }

    private static double resolveRecastRankReward(AddonConfig.RecastTuning tuning, int castCount) {
        int completedRecasts = Math.max(0, castCount - 1);
        if (completedRecasts <= 0) {
            return 0.0;
        }
        double base = Math.max(0.0, tuning.recastRankRewardBase());
        double step = Math.max(0.0, tuning.recastRankRewardStep());
        double cap = Math.max(0.0, tuning.recastRankRewardCap());
        return Math.min(cap, base + step * (double)(completedRecasts - 1));
    }

    private static int resolveGraceTicks(AddonConfig.RecastTuning tuning, int castCount) {
        int completedRecasts = Math.max(0, castCount - 1);
        int baseGrace = Math.max(1, tuning.recastGraceTicks());
        int decay = Math.max(0, tuning.recastGraceDecayTicks());
        int minimum = Math.max(1, tuning.minimumRecastGraceTicks());
        return Math.max(minimum, baseGrace - completedRecasts * decay);
    }

    private static int resolveCooldownTicks(ItemStack blade) {
        if (isBubblesBlade(blade)) return AddonConfig.bubblesAndBaits().cooldownTicks();
        return isDimensionalSlashExBlade(blade) ? curtainTuning(blade).cooldownTicks() : AddonConfig.dimensionalSlash().cooldownTicks();
    }

    private static ItemStack resolveCooldownBlade(Player player, RecastState state) {
        ItemStack current = DimensionalSlashArt.resolveCurrentDimensionalSlashBlade(player, isBubblesBlade(state.blade()));
        if (!current.isEmpty()) {
            return current;
        }
        return state.blade();
    }

    private static ItemStack resolveCurrentDimensionalSlashBlade(Player player, boolean bubbles) {
        ItemStack usingItem = player.getUseItem();
        if (isDimensionalSlashBlade(usingItem) && isBubblesBlade(usingItem) == bubbles) {
            return usingItem;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (isDimensionalSlashBlade(mainHand) && isBubblesBlade(mainHand) == bubbles) {
            return mainHand;
        }
        ItemStack offHand = player.getOffhandItem();
        return (isDimensionalSlashBlade(offHand) && isBubblesBlade(offHand) == bubbles) ? offHand : ItemStack.EMPTY;
    }

    private static void startSuperCast(LivingEntity user, PreparedCast prepared, CinematicArtMotion.Clip windup) {
        DimensionalSlashArt.clearActivation(user, true);
        AddonConfig.DimensionalSlashExTuning tuning = prepared.tuning();
        Vec3 blackHoleCenter = prepared.targetPosition();
        UUID blackHoleId = DimensionalSlashArt.spawnSuperBlackHole(user, blackHoleCenter, tuning);
        SuperState superState = new SuperState(user, blackHoleCenter, tuning, blackHoleId, windup);
        SUPER_STATES.put(user.getUUID(), superState);
        CinematicArtMotion.play(user, windup);
        if (user instanceof ServerPlayer serverPlayer) {
            StarFantasySkyApi.showTemporarySky(serverPlayer, "starfield", 30);
        }
    }

    private static UUID spawnSuperBlackHole(LivingEntity user, Vec3 center, AddonConfig.DimensionalSlashExTuning tuning) {
        if (user.level().isClientSide()) {
            return null;
        }
        BlackHoleRiftEntity blackHole = new BlackHoleRiftEntity(CSAEntityRegistry.BLACK_HOLE_RIFT.get(), user.level());
        blackHole.setPos(center.x, center.y, center.z);
        float visualSize = DimensionalSlashArt.resolveSuperJudgementCutVisualSize(tuning.superRange());
        blackHole.configure(BlackHoleRiftEntity.FORM_AIR, visualSize, SUPER_BLACK_HOLE_LIFETIME_TICKS, SUPER_BLACK_HOLE_GROW_TICKS, tuning.shape().superPullRadius, tuning.superBlackHolePullStrength(), user);
        user.level().addFreshEntity(blackHole);
        user.level().playSound(null, center.x, center.y, center.z, CSASoundRegistry.BLACK_HOLE_1.get(), SoundSource.PLAYERS, 2F, 1.0F);
        return blackHole.getUUID();
    }

    private static float resolveSuperJudgementCutVisualSize(double superRange) {
        return (float)Math.max(0.1D, superRange * 1.5D);
    }

    private static Vec3 resolveSuperBlackHoleCenter(LivingEntity user, ItemStack blade, AddonConfig.DimensionalSlashExTuning tuning) {
        Vec3 forward = Vec3.directionFromRotation(0, user.getYRot());
        Vec3 point = user.position().add(forward.scale(tuning.shape().superBlackHoleForwardDistance));
        double probeY = user.getEyeY();
        double minY = user.level().getMinBuildHeight() - 1;
        double groundY = user.getY();
        if (tuning.shape() == Shape.STANDARD) {
            probeY = resolveTargetPosition(user, lockedTarget(user, blade)).y;
            minY = probeY - 12.0;
            groundY = probeY;
        }
        double startY = probeY + 2.0;
        Vec3 end = new Vec3(point.x, minY, point.z);
        BlockHitResult floor;
        do {
            Vec3 start = new Vec3(point.x, startY, point.z);
            floor = user.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
            startY++;
        } while (tuning.shape() == Shape.FINAL_ART && floor.isInside() && startY <= user.level().getMaxBuildHeight() + 1);
        if (floor.getType() == HitResult.Type.BLOCK) groundY = floor.getLocation().y;
        return new Vec3(point.x, groundY + tuning.superBlackHoleYOffset(), point.z);
    }

    private static void triggerBlackHoleBurstPhase(LivingEntity user, SuperState superState) {
        if (superState.burstTriggered()) {
            return;
        }
        Vec3 center = superState.targetPosition();
        DimensionalSlashArt.discardBlackHole(user, superState);
        SlashArtScreenEffects.playSectorSlashDriveFinalBurstImpact(user);
        StarFantasyScreenShake.playImpactShake(user, center);
        DimensionalSlashArt.spawnBurstSequenceVisual(user, center, superState.range());
        user.level().playSound(null, center.x, center.y, center.z, CSASoundRegistry.BLACK_HOLE_2.get(), SoundSource.PLAYERS, 2F, 1.0F);
        List<LivingEntity> targets = DimensionalSlashArt.findTargetsInRange(user, center, superState.range());
        dealBlackHoleBurstDamage(user, targets, center, superState.range(),
                resolveScaledDamage(user, superState.totalDamageMultiplier()), superState.hitCount());
        SlashArtRankHelper.setDisplayedRankLevel(user, superState.tuning.postBurstRank());
        superState.setBurstTriggered(true);
        CinematicArtMotion.unlockMovement(user);
    }

    public static void dealBlackHoleBurstDamage(LivingEntity user, Vec3 center, double range, double totalDamage, int hits) {
        var targets = user.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(range + 1.0E-6));
        dealBlackHoleBurstDamage(user, targets, center, range, totalDamage, hits);
    }

    public static boolean isBlackHoleTarget(LivingEntity user, LivingEntity target, Vec3 center, double range) {
        return target != user && target.isAlive() && isInRange(target.getBoundingBox(), center, range)
                && passesSlashBladeTargetFilter(user, target);
    }

    private static void dealBlackHoleBurstDamage(LivingEntity user, List<LivingEntity> targets, Vec3 center,
                                                double range, double totalDamage, int hits) {
        if (targets.isEmpty() || totalDamage <= 0.0) {
            return;
        }
        int splitHits = Math.max(1, hits);
        float perHitDamage = (float)(totalDamage / splitHits);
        if (perHitDamage <= 0.0F) {
            return;
        }
        DamageSource source = DamageScalingHelper.meleeDamageSource(user);
        Set<Integer> damagedTargetIds = new HashSet<>();
        for (LivingEntity target : targets) {
            if (!damagedTargetIds.add(target.getId()) || !isBlackHoleTarget(user, target, center, range)) {
                continue;
            }
            FireBladeHelper.tryApplyStacksFromSkillDamage(user, target);
            if (!target.isAlive()) {
                continue;
            }
            KnockBacks.toss.action.accept(target);
            for (int i = 0; i < splitHits; ++i) {
                AttackManager.doAttackWith(source, perHitDamage, target, true, true);
            }
        }
    }

    private static void discardBlackHole(LivingEntity user, SuperState superState) {
        if (!(superState.level instanceof ServerLevel serverLevel) || superState.blackHoleId() == null) {
            return;
        }
        Entity entity = serverLevel.getEntity(superState.blackHoleId());
        if (entity instanceof BlackHoleRiftEntity blackHole) {
            blackHole.startFadeOut(SUPER_BLACK_HOLE_FADE_TICKS);
        }
    }

    static double resolveScaledDamage(LivingEntity user, double totalDamageMultiplier) {
        return DamageScalingHelper.applyGlobalDamageMultipliers(user, user.getAttributeValue(Attributes.ATTACK_DAMAGE) * totalDamageMultiplier);
    }

    private static void spawnBurstSequenceVisual(LivingEntity user, Vec3 visualCenter, double range) {
        if (user.level().isClientSide()) {
            return;
        }
        Vec3 entityPosition = visualCenter.subtract(0.0D, JudgementCutVisualHelper.superVisualYOffset(range), 0.0D);
        ConfigurableJudgementCutEntity visual = new ConfigurableJudgementCutEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CONFIGURABLE_JUDGEMENT_CUT.get()), user.level());
        visual.setPos(entityPosition.x, entityPosition.y, entityPosition.z);
        visual.setShooter(user);
        visual.setColor(DimensionalSlashArt.readColor(user.getMainHandItem()));
        visual.setRank((float)SlashArtRankHelper.getDisplayedRankLevel(user));
        visual.setIsCritical(false);
        visual.setNoClip(true);
        visual.configure(range, 1, 0.0D, true);
        visual.setLifetime(SUPER_BURST_SEQUENCE_VISUAL_TICKS);
        user.level().addFreshEntity(visual);
    }

    private static List<LivingEntity> findTargetsInRange(LivingEntity user, Vec3 center, double range) {
        double safeRange = Math.max(1.0, range);
        AABB searchBox = new AABB(center, center).inflate(safeRange);
        Set<Integer> seen = new HashSet<>();
        return TargetSelector.getTargettableEntitiesWithinAABB(user.level(), user, searchBox, safeRange).stream()
                .map(DimensionalSlashArt::resolveLivingTarget)
                .filter(Objects::nonNull)
                .filter(candidate -> candidate != user && candidate.isAlive())
                .filter(candidate -> seen.add(candidate.getId()))
                .filter(candidate -> DimensionalSlashArt.isInRange(candidate.getBoundingBox(), center, safeRange))
                .sorted(Comparator.comparingDouble(candidate -> candidate.position().distanceToSqr(center)))
                .toList();
    }

    private static void applySuperLock(LivingEntity user, SuperState cast, ISlashBladeState state) {
        state.setOnClick(false);
        if (!CinematicArtMotion.isMovementLocked(user)) return;
        user.setYRot(cast.lockedYRot);
        user.setXRot(cast.lockedXRot);
        user.yRotO = user.yHeadRot = user.yBodyRot = user.yHeadRotO = user.yBodyRotO = cast.lockedYRot;
        user.xRotO = cast.lockedXRot;
    }

    private static ISlashBladeState resolveBladeState(LivingEntity user) {
        return user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
    }

    private static boolean isDimensionalSlashBlade(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemSlashBlade && stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> DimensionalSlashArt.isDimensionalSlashArt(state.getSlashArtsKey())).orElse(false);
    }

    private static boolean isConfiguredDimensionalSlashBase(LivingEntity user) {
        return user != null && DimensionalSlashArt.isDimensionalSlashBaseBlade(user.getMainHandItem());
    }

    private static boolean isConfiguredDimensionalSlashEx(LivingEntity user) {
        return user != null && DimensionalSlashArt.isDimensionalSlashExBlade(user.getMainHandItem());
    }

    private static boolean isDimensionalSlashBaseBlade(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemSlashBlade && stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> ART_ID.equals(state.getSlashArtsKey())).orElse(false);
    }

    private static boolean isDimensionalSlashExBlade(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemSlashBlade && stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> isCurtainArt(state.getSlashArtsKey())).orElse(false);
    }

    private static boolean isCurtainArt(ResourceLocation id) {
        return EX_ART_ID.equals(id) || FinalArt.ID.equals(id);
    }

    public static AddonConfig.DimensionalSlashExTuning curtainTuning(ItemStack blade) {
        boolean finalArt = blade.getCapability(ItemSlashBlade.BLADESTATE)
                .map(state -> FinalArt.ID.equals(state.getSlashArtsKey())).orElse(false);
        return finalArt ? AddonConfig.finalArt() : AddonConfig.dimensionalSlashEx();
    }

    static ResourceLocation normalJudgementCutCombo(LivingEntity user, boolean just) {
        if (just) {
            return ComboStateRegistry.JUDGEMENT_CUT_SLASH_JUST.getId();
        }
        return user.onGround() ? ComboStateRegistry.JUDGEMENT_CUT.getId() : ComboStateRegistry.JUDGEMENT_CUT_SLASH_AIR.getId();
    }

    private static void pullTargetsToVisualCenter(LivingEntity user, Vec3 targetPosition, double range, double pullRange) {
        double safePullRange = Math.max(0.0, pullRange);
        if (safePullRange <= 0.0) {
            return;
        }
        Vec3 visualCenter = targetPosition.add(0.0, JudgementCutVisualHelper.superVisualYOffset(range), 0.0);
        AABB searchBox = new AABB(visualCenter, visualCenter).inflate(safePullRange);
        Set<Integer> seen = new HashSet<>();
        TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
        for (Entity candidate : user.level().getEntities(user, searchBox, entity -> entity instanceof LivingEntity || entity instanceof PartEntity<?>)) {
            LivingEntity target = DimensionalSlashArt.resolveLivingTarget(candidate);
            if (target == null || target == user || !target.isAlive() || seen.contains(target.getId())) {
                continue;
            }
            if (!attackable.test(user, target)
                    || !DimensionalSlashArt.isInRange(target.getBoundingBox(), visualCenter, safePullRange)
                    || !com.starfantasy.slashart.mechanic.PullTargetRules.canPull(target)) {
                continue;
            }
            seen.add(target.getId());
            double feetY = visualCenter.y - (double)target.getBbHeight() * 0.5;
            target.teleportTo(visualCenter.x, feetY, visualCenter.z);
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;
        }
    }

    private static boolean isBubblesBlade(ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE)
                .map(state -> BubblesAndBaitsArt.ID.equals(state.getSlashArtsKey())).orElse(false);
    }

    static Entity lockedTarget(LivingEntity user, ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE)
                .resolve().map(state -> state.getTargetEntity(user.level())).orElse(null);
    }

    static Vec3 resolveTargetPosition(LivingEntity user, Entity lockedTarget) {
        Level level = user.level();
        Vec3 eye = user.getEyePosition(1.0F);
        if (lockedTarget != null) {
            return lockedTarget.getEyePosition(1.0F);
        }
        return RayTraceHelper.rayTrace(level, user, eye, user.getLookAngle(), VANILLA_AIR_REACH, VANILLA_ENTITY_REACH, entity -> DimensionalSlashArt.canTarget(user, entity))
                .map(DimensionalSlashArt::positionFromHit)
                .orElseGet(() -> eye.add(user.getLookAngle().scale(VANILLA_AIR_REACH)));
    }

    private static Vec3 resolveFinalCurtainActivationPoint(ServerLevel level, LivingEntity user) {
        Vec3 eye = user.getEyePosition(1.0F);
        Vec3 rayEnd = eye.add(user.getLookAngle().scale(FINAL_CURTAIN_TARGET_DISTANCE));
        BlockHitResult hit = level.clip(new ClipContext(
                eye,
                rayEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                user
        ));

        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 directGround = DimensionalSlashArt.directGroundHit(level, hit);
            if (directGround != null) {
                return directGround;
            }
            Vec3 grounded = DimensionalSlashArt.findGroundBelow(level, hit.getLocation());
            if (grounded != null) {
                return grounded;
            }
        } else {
            Vec3 grounded = DimensionalSlashArt.findGroundBelow(level, rayEnd);
            if (grounded != null) {
                return grounded;
            }
        }

        return rayEnd.add(0.0D, -FINAL_CURTAIN_FALLBACK_DROP_DISTANCE, 0.0D);
    }

    private static Vec3 directGroundHit(ServerLevel level, BlockHitResult hit) {
        if (hit.getDirection() != Direction.UP) {
            return null;
        }
        BlockPos blockPos = hit.getBlockPos();
        BlockState state = level.getBlockState(blockPos);
        if (!state.isFaceSturdy(level, blockPos, Direction.UP)) {
            return null;
        }
        return hit.getLocation().add(0.0D, 0.01D, 0.0D);
    }

    static Vec3 findGroundBelow(ServerLevel level, Vec3 probe) {
        int x = Mth.floor(probe.x);
        int z = Mth.floor(probe.z);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(probe.y));
        int minY = level.getMinBuildHeight();
        for (int y = maxY; y >= minY; y--) {
            BlockPos surfacePos = new BlockPos(x, y, z);
            BlockState state = level.getBlockState(surfacePos);
            VoxelShape shape = state.getCollisionShape(level, surfacePos);
            if (shape.isEmpty() || !state.isFaceSturdy(level, surfacePos, Direction.UP)) {
                continue;
            }
            double surfaceY = y + shape.max(Direction.Axis.Y);
            if (surfaceY > probe.y + 1.0E-4D) {
                continue;
            }
            return new Vec3(probe.x, surfaceY + 0.01D, probe.z);
        }
        return null;
    }

    private static Vec3 positionFromHit(HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY && hitResult instanceof EntityHitResult entityHitResult) {
            Entity entity = entityHitResult.getEntity();
            return entity.position().add(0.0, (double)entity.getBbHeight() / 2.0, 0.0);
        }
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            return hitResult.getLocation();
        }
        return null;
    }

    private static boolean canTarget(LivingEntity user, Entity entity) {
        return !entity.isSpectator() && entity.isAlive() && entity.isPickable() && entity != user;
    }

    static LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof PartEntity<?> partEntity) {
            resolved = partEntity.getParent();
        }
        return resolved instanceof LivingEntity living ? living : null;
    }

    static boolean passesSlashBladeTargetFilter(LivingEntity user, LivingEntity target) {
        TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
        return attackable.test(user, target);
    }

    static boolean isInRange(AABB box, Vec3 center, double range) {
        double dx = DimensionalSlashArt.distanceToInterval(center.x, box.minX, box.maxX);
        double dy = DimensionalSlashArt.distanceToInterval(center.y, box.minY, box.maxY);
        double dz = DimensionalSlashArt.distanceToInterval(center.z, box.minZ, box.maxZ);
        return dx * dx + dy * dy + dz * dz <= range * range;
    }

    private static double distanceToInterval(double value, double min, double max) {
        if (value < min) {
            return min - value;
        }
        if (value > max) {
            return value - max;
        }
        return 0.0;
    }

    static int readColor(ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(0x00FFF0);
    }

    private static void playVanillaSpawnSound(LivingEntity user, Vec3 position) {
        user.level().playSound(null, position.x, position.y, position.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5F, 0.8F / (user.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    private static void playSuperSound(Level level, Vec3 position) {
        level.playSound(null, position.x, position.y, position.z, CSASoundRegistry.DIMENSIONALSLASH_2.get(), SoundSource.PLAYERS, 1.3F, 1.0F);
    }

    private record PreparedCast(ItemStack blade, Vec3 targetPosition, AddonConfig.DimensionalSlashExTuning tuning, boolean superMode) {
    }

    record RecastState(ItemStack blade, int castCount, long graceUntilTick) {
    }

    private static final class SuperState {
        private final Vec3 targetPosition, lockedPosition;
        private final AddonConfig.DimensionalSlashExTuning tuning;
        private final long startedTick;
        private final UUID blackHoleId;
        private final float lockedYRot, lockedXRot;
        private final net.minecraft.world.level.Level level;
        private final ItemStack blade;
        private final CinematicArtMotion.Clip windup;
        private boolean burstTriggered, a5Started;
        private long a5StartedTick;
        private int visualCount;

        private SuperState(LivingEntity user, Vec3 targetPosition, AddonConfig.DimensionalSlashExTuning tuning,
                UUID blackHoleId, CinematicArtMotion.Clip windup) {
            this.targetPosition = targetPosition;
            this.tuning = tuning;
            this.startedTick = user.level().getGameTime();
            this.blackHoleId = blackHoleId;
            this.lockedPosition = user.position();
            this.lockedYRot = user.getYRot();
            this.lockedXRot = user.getXRot();
            this.level = user.level();
            this.blade = user.getMainHandItem();
            this.windup = windup;
        }
        private Vec3 targetPosition() { return targetPosition; }
        private double range() { return tuning.superRange(); }
        private double totalDamageMultiplier() { return tuning.superTotalDamage(); }
        private int hitCount() { return tuning.superHitCount(); }
        private long startedTick() { return startedTick; }
        private UUID blackHoleId() { return blackHoleId; }
        private boolean burstTriggered() { return burstTriggered; }
        private void setBurstTriggered(boolean value) { burstTriggered = value; }
        private boolean a5Started() { return a5Started; }
        private void markA5Started(long now) { a5Started = true; a5StartedTick = now; }
    }
}
