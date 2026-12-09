package com.starfantasy.slashart.art;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.ConfigurableJudgementCutEntity;
import com.starfantasy.slashart.entity.LightningSlashEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.LightningSlashSoundMessage;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.util.RayTraceHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class JudgementCutArt {
    private static final ResourceLocation ART_ID = StarFantasySlashArtMod.id("judgement_cut");
    private static final ResourceLocation EX_ART_ID = StarFantasySlashArtMod.id("judgement_cut_ex");
    private static final ResourceLocation FINAL_ART_ID = StarFantasySlashArtMod.id("judgement_cut_final");
    private static final double VANILLA_AIR_REACH = 5.0;
    private static final double VANILLA_ENTITY_REACH = 7.0;
    private static final Map<UUID, RecastState> RECAST_STATES = new ConcurrentHashMap<>();

    public static void clearRuntimeState() {
        RECAST_STATES.clear();
    }

    private JudgementCutArt() {
    }

    public static ResourceLocation activate(LivingEntity user) {
        return user.onGround() ? ComboStateRegistry.JUDGEMENT_CUT.getId() : ComboStateRegistry.JUDGEMENT_CUT_SLASH_AIR.getId();
    }

    public static ResourceLocation activateJust(LivingEntity user) {
        return ComboStateRegistry.JUDGEMENT_CUT_SLASH_JUST.getId();
    }

    public static boolean isJudgementCutArt(ResourceLocation slashArtId) {
        return ART_ID.equals((Object)slashArtId) || EX_ART_ID.equals((Object)slashArtId) || FINAL_ART_ID.equals((Object)slashArtId);
    }

    public static boolean isConfiguredJudgementCut(LivingEntity user) {
        return user != null && JudgementCutArt.isJudgementCutBlade(user.getMainHandItem());
    }

    public static ConfigurableJudgementCutEntity spawnConfiguredJudgementCut(LivingEntity user, boolean critical) {
        if (!JudgementCutArt.isConfiguredJudgementCut(user)) {
            return null;
        }
        if (user.level().isClientSide()) {
            return null;
        }
        ItemStack blade = user.getMainHandItem();
        int castCount = JudgementCutArt.recordSuccessfulCast(user, blade);
        if (castCount <= 0) {
            return null;
        }

        AddonConfig.JudgementCutTuning tuning = JudgementCutArt.resolveTuning(blade);
        JudgementCutArt.addRecastRankReward(user, tuning, castCount);
        Vec3 targetPosition = JudgementCutArt.resolveTargetPosition(user, blade);
        int color = JudgementCutArt.readColor(blade);
        double rankBeforeConsume = SlashArtRankHelper.getDisplayedRankLevel(user);
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, tuning.superRequiredRank(), tuning.superRankCost());
        double range = superMode ? tuning.superRange() : tuning.range();
        double baseDamageMultiplier = superMode ? tuning.superTotalDamage() : tuning.totalDamage();
        double totalDamageMultiplier = baseDamageMultiplier * (1.0 + JudgementCutArt.resolveRecastDamageBonus(tuning, castCount));
        double totalDamage = DamageScalingHelper.applyGlobalDamageMultipliers(user, user.getAttributeValue(Attributes.ATTACK_DAMAGE) * totalDamageMultiplier);
        int hitCount = superMode ? tuning.superHitCount() : tuning.hitCount();

        boolean visualSuperMode = superMode || FINAL_ART_ID.equals((Object)JudgementCutArt.resolveSlashArtId(blade));

        ResourceLocation slashArtId = JudgementCutArt.resolveSlashArtId(blade);
        if (!superMode && (ART_ID.equals((Object)slashArtId) || EX_ART_ID.equals((Object)slashArtId))) {
            LightningSlashEntity slash = new LightningSlashEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.LIGHTNING_SLASH.get()), user.level());
            slash.setPos(targetPosition.x, targetPosition.y + 1.0D, targetPosition.z);
            slash.setOwner((Entity)user);
            slash.setVisualSize((float)Math.max(0.1D, range * 2.0D));
            slash.setJudgementSequence(true);
            slash.setLifetime(5);
            slash.setSeed(user.getRandom().nextInt(360));
            slash.configureDamage((float)totalDamage, range, hitCount);
            slash.setCritical(critical);
            user.level().addFreshEntity((Entity)slash);
            JudgementCutArt.playVanillaSpawnSound(user, targetPosition);
            return null;
        }

        ConfigurableJudgementCutEntity cut = new ConfigurableJudgementCutEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CONFIGURABLE_JUDGEMENT_CUT.get()), user.level());
        cut.setPos(targetPosition.x, targetPosition.y, targetPosition.z);
        cut.setShooter((Entity)user);
        cut.setColor(color);
        cut.setRank((float)rankBeforeConsume);
        cut.setIsCritical(critical);
        cut.setNoClip(true);
        cut.configure(range, hitCount, totalDamage, visualSuperMode);
        cut.setChromaticEnabled(superMode);
        user.level().addFreshEntity((Entity)cut);
        JudgementCutArt.playVanillaSpawnSound(user, cut.position());
        if (superMode) {
            JudgementCutArt.playSuperSound(user.level(), targetPosition);
        }
        return cut;
    }

    public static boolean shouldDeferCooldown(Player player, ItemStack blade) {
        if (player == null || blade.isEmpty() || !JudgementCutArt.isJudgementCutBlade(blade)) {
            return false;
        }
        return JudgementCutArt.resolveTuning(blade).maxRecastCount() > 0;
    }

    public static void tickRecastWindow(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        RecastState state = RECAST_STATES.get(player.getUUID());
        if (state == null) {
            return;
        }
        long now = player.level().getGameTime();
        if (now > state.graceUntilTick()) {
            JudgementCutArt.applyConfiguredCooldown(player, JudgementCutArt.resolveCooldownBlade(player, state));
            RECAST_STATES.remove(player.getUUID());
        }
    }

    public static void clearRecastState(LivingEntity entity) {
        if (entity != null) {
            RECAST_STATES.remove(entity.getUUID());
        }
    }

    public static void applyConfiguredCooldown(Player player, ItemStack blade) {
        if (player == null || player.level().isClientSide() || blade.isEmpty()) {
            return;
        }
        int cooldownTicks = JudgementCutArt.resolveCooldownTicks(blade);
        if (cooldownTicks <= 0) {
            return;
        }
        SlashArtCooldownHelper.setCooldown(blade, player.level().getGameTime() + (long)cooldownTicks, cooldownTicks);
    }

    private static int recordSuccessfulCast(LivingEntity user, ItemStack blade) {
        if (!(user instanceof Player player)) {
            return 1;
        }
        AddonConfig.JudgementCutTuning tuning = JudgementCutArt.resolveTuning(blade);
        int maxRecastCount = Math.max(0, tuning.maxRecastCount());
        if (maxRecastCount <= 0) {
            return 1;
        }
        UUID playerId = player.getUUID();
        long now = player.level().getGameTime();
        RecastState previous = RECAST_STATES.get(playerId);
        if (previous != null) {
            if (now > previous.graceUntilTick() || previous.castCount() >= 1 + maxRecastCount) {
                JudgementCutArt.applyConfiguredCooldown(player, JudgementCutArt.resolveCooldownBlade(player, previous));
                RECAST_STATES.remove(playerId);
                return 0;
            }
            int nextCastCount = previous.castCount() + 1;
            RECAST_STATES.put(playerId, new RecastState(blade, nextCastCount, now + JudgementCutArt.resolveGraceTicks(tuning, nextCastCount)));
            return nextCastCount;
        }
        RECAST_STATES.put(playerId, new RecastState(blade, 1, now + JudgementCutArt.resolveGraceTicks(tuning, 1)));
        return 1;
    }

    private static double resolveRecastDamageBonus(AddonConfig.JudgementCutTuning tuning, int castCount) {
        int completedRecasts = Math.max(0, castCount - 1);
        if (completedRecasts <= 0) {
            return 0.0;
        }
        double perCast = Math.max(0.0, tuning.recastDamageBonusPerCast());
        double cap = Math.max(0.0, tuning.recastDamageBonusCap());
        return Math.min(cap, perCast * (double)completedRecasts);
    }

    private static void addRecastRankReward(LivingEntity user, AddonConfig.JudgementCutTuning tuning, int castCount) {
        double reward = JudgementCutArt.resolveRecastRankReward(tuning, castCount);
        if (reward > 0.0) {
            SlashArtRankHelper.addDisplayedRankUnits(user, reward);
        }
    }

    private static double resolveRecastRankReward(AddonConfig.JudgementCutTuning tuning, int castCount) {
        int completedRecasts = Math.max(0, castCount - 1);
        if (completedRecasts <= 0) {
            return 0.0;
        }
        double base = Math.max(0.0, tuning.recastRankRewardBase());
        double step = Math.max(0.0, tuning.recastRankRewardStep());
        double cap = Math.max(0.0, tuning.recastRankRewardCap());
        return Math.min(cap, base + step * (double)(completedRecasts - 1));
    }

    private static int resolveGraceTicks(AddonConfig.JudgementCutTuning tuning, int castCount) {
        int completedRecasts = Math.max(0, castCount - 1);
        int baseGrace = Math.max(1, tuning.recastGraceTicks());
        int decay = Math.max(0, tuning.recastGraceDecayTicks());
        int minimum = Math.max(1, tuning.minimumRecastGraceTicks());
        return Math.max(minimum, baseGrace - completedRecasts * decay);
    }

    private static int resolveCooldownTicks(ItemStack blade) {
        int cooldownTicks = JudgementCutArt.resolveTuning(blade).cooldownTicks();
        return cooldownTicks;
    }

    private static ItemStack resolveCooldownBlade(Player player, RecastState state) {
        ItemStack current = JudgementCutArt.resolveCurrentJudgementCutBlade(player);
        if (!current.isEmpty()) {
            return current;
        }
        return state.blade();
    }

    private static ItemStack resolveCurrentJudgementCutBlade(Player player) {
        ItemStack usingItem = player.getUseItem();
        if (JudgementCutArt.isJudgementCutBlade(usingItem)) {
            return usingItem;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (JudgementCutArt.isJudgementCutBlade(mainHand)) {
            return mainHand;
        }
        ItemStack offHand = player.getOffhandItem();
        return JudgementCutArt.isJudgementCutBlade(offHand) ? offHand : ItemStack.EMPTY;
    }

    private static boolean isJudgementCutBlade(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemSlashBlade && stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> JudgementCutArt.isJudgementCutArt(state.getSlashArtsKey())).orElse(false);
    }

    private static AddonConfig.JudgementCutTuning resolveTuning(ItemStack blade) {
        ResourceLocation slashArtId = JudgementCutArt.resolveSlashArtId(blade);
        if (EX_ART_ID.equals((Object)slashArtId)) {
            return AddonConfig.judgementCutEx();
        }
        if (FINAL_ART_ID.equals((Object)slashArtId)) {
            return AddonConfig.judgementCutFinal();
        }
        return AddonConfig.judgementCut();
    }

    private static ResourceLocation resolveSlashArtId(ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getSlashArtsKey).orElse(ART_ID);
    }

    private static Vec3 resolveTargetPosition(LivingEntity user, ItemStack blade) {
        Level level = user.level();
        Vec3 eye = user.getEyePosition(1.0F);
        Vec3 bladeTarget = blade.getCapability(ItemSlashBlade.BLADESTATE)
                .filter(state -> state.getTargetEntity(level) != null)
                .map(state -> state.getTargetEntity(level).getEyePosition(1.0F))
                .orElse(null);
        if (bladeTarget != null) {
            return bladeTarget;
        }
        Optional<HitResult> traced = RayTraceHelper.rayTrace(level, user, eye, user.getLookAngle(), VANILLA_AIR_REACH, VANILLA_ENTITY_REACH, entity -> JudgementCutArt.canTarget(user, entity));
        return traced.map(JudgementCutArt::positionFromHit).orElseGet(() -> eye.add(user.getLookAngle().scale(VANILLA_AIR_REACH)));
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

    private static int readColor(ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(0x00FFF0);
    }

    private static void playVanillaSpawnSound(LivingEntity user, Vec3 position) {
        user.level().playSound(null, position.x, position.y, position.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5F, 0.8F / (user.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    private static void playLightningSlashSound(Level level, Vec3 position) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        float pitch = 0.9F + serverLevel.random.nextFloat() * 0.2F;
        CSANetwork.INSTANCE.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(position.x, position.y, position.z, 64.0D, serverLevel.dimension())), (Object)new LightningSlashSoundMessage(position.x, position.y, position.z, pitch));
    }

    private static void playSuperSound(Level level, Vec3 position) {
        level.playSound(null, position.x, position.y, position.z, CSASoundRegistry.DIMENSIONALSLASH_2.get(), SoundSource.PLAYERS, 1.3F, 1.0F);
    }

    private record RecastState(ItemStack blade, int castCount, long graceUntilTick) {
    }
}
