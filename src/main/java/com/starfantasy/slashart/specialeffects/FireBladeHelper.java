package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.entity.FireBladeMarkEntity;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import com.starfantasy.slashart.util.HeldBladeState;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

public final class FireBladeHelper {
    private static final Map<UUID, Map<String, Map<UUID, UUID>>> MARKS_BY_OWNER = new HashMap<>();
    private static final Map<UUID, Set<UUID>> MARKS_BY_TARGET = new HashMap<>();
    private static final Map<UUID, Integer> EXPLOSION_DAMAGE_HITS_BY_TARGET = new HashMap<>();
    private static long explosionDamageHitTick = Long.MIN_VALUE;

    public static void clearRuntimeState() {
        MARKS_BY_OWNER.clear();
        MARKS_BY_TARGET.clear();
        EXPLOSION_DAMAGE_HITS_BY_TARGET.clear();
    }

    private FireBladeHelper() {
    }

    public static void tryApplyStacksFromSkillDamage(LivingEntity attacker, LivingEntity target) {
        if (!(attacker instanceof Player player) || target == null || !target.isAlive() || player.level().isClientSide()) {
            return;
        }
        ISlashBladeState state = HeldBladeState.resolve(player);
        if (state == null) {
            return;
        }
        FireBladeHelper.tryApplyConfiguredStack(player, target, state, CSASpecialEffectRegistry.FIRE_BLADE, SpecialEffectConfig.fireBlade());
        FireBladeHelper.tryApplyConfiguredStack(player, target, state, CSASpecialEffectRegistry.FIRE_BLADE_EX, SpecialEffectConfig.fireBladeEx());
        FireBladeHelper.tryApplyConfiguredStack(player, target, state, CSASpecialEffectRegistry.WE_WHO_QUESTION, SpecialEffectConfig.weWhoQuestion());
    }

    public static boolean tryApplyConfiguredStack(Player player, LivingEntity target, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.FireBladeTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (player == null || target == null || state == null || HeldBladeState.resolve(player) != state
                || effectId == null || !state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return false;
        }
        if (effect.get().getRequestLevel() > player.experienceLevel) {
            return false;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return false;
        }
        return FireBladeHelper.applyStack(player, target, tuning, effectId.getPath(), state.getColorCode());
    }

    public static boolean applyStack(Player player, LivingEntity target, SpecialEffectConfig.FireBladeTuning tuning, String sourceTag, int bubbleColor) {
        Level level = player.level();
        if (!(level instanceof ServerLevel serverLevel) || target == null || !target.isAlive()) {
            return false;
        }
        String normalizedSourceTag = FireBladeMarkEntity.normalizeSourceTag(sourceTag);
        FireBladeMarkEntity existing = FireBladeHelper.resolveIndexedMark(serverLevel, player.getUUID(), target.getUUID(), normalizedSourceTag);
        if (existing != null) {
            return existing.tryAddStack(player, target, tuning, normalizedSourceTag, bubbleColor, serverLevel.getGameTime());
        }
        FireBladeMarkEntity mark = new FireBladeMarkEntity(CSAEntityRegistry.FIRE_BLADE_MARK.get(), serverLevel);
        mark.configure(player, target, tuning, normalizedSourceTag, bubbleColor, serverLevel.getGameTime());
        serverLevel.addFreshEntity(mark);
        FireBladeHelper.registerMark(mark);
        return true;
    }

    public static boolean tryCountExplosionDamageHit(LivingEntity target, int maxHitsPerTargetPerTick) {
        if (target == null || maxHitsPerTargetPerTick <= 0) {
            return true;
        }
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return true;
        }
        long gameTime = serverLevel.getGameTime();
        if (gameTime != explosionDamageHitTick) {
            EXPLOSION_DAMAGE_HITS_BY_TARGET.clear();
            explosionDamageHitTick = gameTime;
        }
        UUID targetUuid = target.getUUID();
        int currentHits = EXPLOSION_DAMAGE_HITS_BY_TARGET.getOrDefault(targetUuid, 0);
        if (currentHits >= maxHitsPerTargetPerTick) {
            return false;
        }
        EXPLOSION_DAMAGE_HITS_BY_TARGET.put(targetUuid, currentHits + 1);
        return true;
    }

    public static void registerMark(FireBladeMarkEntity mark) {
        UUID ownerUuid = mark.getIndexedOwnerUuid();
        UUID targetUuid = mark.getTrackedTargetUuid();
        if (ownerUuid == null || targetUuid == null) {
            return;
        }
        MARKS_BY_OWNER.computeIfAbsent(ownerUuid, ignored -> new HashMap<>()).computeIfAbsent(mark.getSourceTag(), ignored -> new HashMap<>()).put(targetUuid, mark.getUUID());
        MARKS_BY_TARGET.computeIfAbsent(targetUuid, ignored -> new HashSet<>()).add(mark.getUUID());
        mark.markIndexRegistered();
    }

    public static void unregisterMark(FireBladeMarkEntity mark) {
        UUID ownerUuid = mark.getIndexedOwnerUuid();
        UUID targetUuid = mark.getTrackedTargetUuid();
        if (ownerUuid != null) {
            Map<String, Map<UUID, UUID>> bySource = MARKS_BY_OWNER.get(ownerUuid);
            Map<UUID, UUID> byTarget = bySource == null ? null : bySource.get(mark.getSourceTag());
            if (byTarget != null) {
                byTarget.remove(targetUuid);
                if (byTarget.isEmpty()) {
                    bySource.remove(mark.getSourceTag());
                }
                if (bySource.isEmpty()) {
                    MARKS_BY_OWNER.remove(ownerUuid);
                }
            }
        }
        if (targetUuid != null) {
            Set<UUID> markIds = MARKS_BY_TARGET.get(targetUuid);
            if (markIds != null) {
                markIds.remove(mark.getUUID());
                if (markIds.isEmpty()) {
                    MARKS_BY_TARGET.remove(targetUuid);
                }
            }
        }
        mark.markIndexUnregistered();
    }

    public static void detonateMarksForTarget(LivingEntity target) {
        if (target == null || !(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Set<UUID> markIds = MARKS_BY_TARGET.get(target.getUUID());
        if (markIds == null || markIds.isEmpty()) {
            return;
        }
        for (UUID markId : new ArrayList<>(markIds)) {
            Entity entity = serverLevel.getEntity(markId);
            if (entity instanceof FireBladeMarkEntity mark && mark.matchesTarget(target)) {
                mark.detonateBecauseTargetDied();
            } else {
                markIds.remove(markId);
            }
        }
        if (markIds.isEmpty()) {
            MARKS_BY_TARGET.remove(target.getUUID());
        }
    }

    public static void discardMarksForOwner(LivingEntity owner) {
        if (owner == null || !(owner.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Map<String, Map<UUID, UUID>> bySource = MARKS_BY_OWNER.get(owner.getUUID());
        if (bySource == null || bySource.isEmpty()) {
            return;
        }
        for (Map<UUID, UUID> byTarget : new ArrayList<>(bySource.values())) {
            for (UUID markId : new ArrayList<>(byTarget.values())) {
                Entity entity = serverLevel.getEntity(markId);
                if (entity instanceof FireBladeMarkEntity mark && mark.matchesOwner(owner)) {
                    mark.discard();
                }
            }
        }
        MARKS_BY_OWNER.remove(owner.getUUID());
    }

    private static FireBladeMarkEntity resolveIndexedMark(ServerLevel serverLevel, UUID ownerUuid, UUID targetUuid, String sourceTag) {
        Map<String, Map<UUID, UUID>> bySource = MARKS_BY_OWNER.get(ownerUuid);
        Map<UUID, UUID> byTarget = bySource == null ? null : bySource.get(sourceTag);
        if (byTarget == null) {
            return null;
        }
        UUID markId = byTarget.get(targetUuid);
        if (markId == null) {
            return null;
        }
        Entity entity = serverLevel.getEntity(markId);
        if (entity instanceof FireBladeMarkEntity mark && mark.isAlive() && mark.matchesOwnerTargetAndSource(ownerUuid, targetUuid, sourceTag)) {
            return mark;
        }
        FireBladeHelper.removeIndexedMark(ownerUuid, sourceTag, targetUuid, markId);
        return null;
    }

    private static void removeIndexedMark(UUID ownerUuid, String sourceTag, UUID targetUuid, UUID markId) {
        Map<String, Map<UUID, UUID>> bySource = MARKS_BY_OWNER.get(ownerUuid);
        Map<UUID, UUID> byTarget = bySource == null ? null : bySource.get(sourceTag);
        if (byTarget != null) {
            byTarget.remove(targetUuid);
            if (byTarget.isEmpty()) {
                bySource.remove(sourceTag);
            }
            if (bySource.isEmpty()) {
                MARKS_BY_OWNER.remove(ownerUuid);
            }
        }
        Set<UUID> markIds = MARKS_BY_TARGET.get(targetUuid);
        if (markIds != null) {
            markIds.remove(markId);
            if (markIds.isEmpty()) {
                MARKS_BY_TARGET.remove(targetUuid);
            }
        }
    }

    public static void clearRemovedMarks() {
        MARKS_BY_OWNER.entrySet().removeIf(ownerEntry -> {
            Map<String, Map<UUID, UUID>> bySource = ownerEntry.getValue();
            bySource.entrySet().removeIf(sourceEntry -> {
                Map<UUID, UUID> byTarget = sourceEntry.getValue();
                byTarget.entrySet().removeIf(entry -> entry.getValue() == null);
                return byTarget.isEmpty();
            });
            return bySource.isEmpty();
        });
        MARKS_BY_TARGET.entrySet().removeIf(entry -> {
            Set<UUID> markIds = entry.getValue();
            markIds.removeIf(markId -> markId == null);
            return markIds.isEmpty();
        });
    }
}
