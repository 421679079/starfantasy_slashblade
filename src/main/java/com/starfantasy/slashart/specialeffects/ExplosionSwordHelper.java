package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.entity.ExplosionSwordEntity;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSASlashArtRegistry;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class ExplosionSwordHelper {
    public static final String SPECIAL_EFFECT_SOURCE = "explosion_sword";
    public static final String SECTOR_SLASH_DRIVE_FINAL_SOURCE = "sector_slash_drive_final";
    private static final ResourceLocation COMBO_C_END = new ResourceLocation("slashblade", "combo_c_end");
    private static final ResourceLocation COMBO_A3_END3 = new ResourceLocation("slashblade", "combo_a3_end3");
    private static final ResourceLocation COMBO_A4_END = new ResourceLocation("slashblade", "combo_a4_end");
    private static final ResourceLocation COMBO_A4_EX_END2 = new ResourceLocation("slashblade", "combo_a4_ex_end2");
    private static final ResourceLocation COMBO_A5EX_END = new ResourceLocation("slashblade", "combo_a5ex_end");
    private static final Map<UUID, Map<String, Map<UUID, List<UUID>>>> SWORD_INDEX = new HashMap<UUID, Map<String, Map<UUID, List<UUID>>>>();

    public static void clearRuntimeState() {
        SWORD_INDEX.clear();
    }

    private ExplosionSwordHelper() {
    }

    public static void spawnExplosionSword(Player player, LivingEntity target, SpecialEffectConfig.ExplosionSwordTuning tuning) {
        ExplosionSwordHelper.spawnExplosionSword((LivingEntity)player, target, tuning.stickDurationTicks(), tuning.swordCount(), tuning.impactDamage(), tuning.explosionDamage(), tuning.maxAttachedSwordsPerTarget(), tuning.explosionSplitHits(), SPECIAL_EFFECT_SOURCE);
    }

    public static void spawnExplosionSword(LivingEntity owner, LivingEntity target, int stickDurationTicks, int swordCount, double impactDamage, double explosionDamage, String sourceTag) {
        ExplosionSwordHelper.spawnExplosionSword(owner, target, stickDurationTicks, swordCount, impactDamage, explosionDamage, 0, 3, sourceTag, 1.0);
    }

    public static void spawnExplosionSword(LivingEntity owner, LivingEntity target, int stickDurationTicks, int swordCount, double impactDamage, double explosionDamage, String sourceTag, double visualScale) {
        ExplosionSwordHelper.spawnExplosionSword(owner, target, stickDurationTicks, swordCount, impactDamage, explosionDamage, 0, 3, sourceTag, visualScale);
    }

    public static void spawnExplosionSword(LivingEntity owner, LivingEntity target, int stickDurationTicks, int swordCount, double impactDamage, double explosionDamage, int maxAttachedSwordsPerTarget, int explosionSplitHits, String sourceTag) {
        ExplosionSwordHelper.spawnExplosionSword(owner, target, stickDurationTicks, swordCount, impactDamage, explosionDamage, maxAttachedSwordsPerTarget, explosionSplitHits, sourceTag, 1.0);
    }

    public static void spawnExplosionSword(LivingEntity owner, LivingEntity target, int stickDurationTicks, int swordCount, double impactDamage, double explosionDamage, int maxAttachedSwordsPerTarget, int explosionSplitHits, String sourceTag, double visualScale) {
        int i;
        int i2;
        Level level = owner.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        int safeSwordCount = Math.max(1, Math.min(swordCount, 16));
        List<ExplosionSwordEntity> existingSwords = ExplosionSwordHelper.collectIndexedSwordsForTarget(serverLevel, owner, target.getUUID(), sourceTag);
        int swordCap = maxAttachedSwordsPerTarget > 0 ? maxAttachedSwordsPerTarget : Integer.MAX_VALUE;
        int availableSlots = Math.max(0, swordCap - existingSwords.size());
        int swordsToSpawn = Math.min(safeSwordCount, availableSlots);
        int swordsToRefresh = safeSwordCount - swordsToSpawn;
        if (swordsToSpawn <= 0 && swordsToRefresh <= 0) {
            return;
        }
        int bladeColor = ExplosionSwordHelper.resolveBladeColor(owner.getMainHandItem());
        ArrayList<Integer> ringSlots = new ArrayList<Integer>();
        for (i2 = 0; i2 < 16; ++i2) {
            ringSlots.add(i2);
        }
        for (i2 = ringSlots.size() - 1; i2 > 0; --i2) {
            int j = owner.getRandom().nextInt(i2 + 1);
            Collections.swap(ringSlots, i2, j);
        }
        ArrayList<ExplosionSwordEntity> refreshTargets = new ArrayList<ExplosionSwordEntity>(existingSwords);
        refreshTargets.sort((left, right) -> Integer.compare(left.getRemainingAttachmentTicks(), right.getRemainingAttachmentTicks()));
        for (i = 0; i < swordsToSpawn; ++i) {
            ExplosionSwordEntity sword = new ExplosionSwordEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.EXPLOSION_SWORD.get()), (Level)serverLevel);
            sword.configure(owner, target, stickDurationTicks, impactDamage, explosionDamage, explosionSplitHits, bladeColor, (Integer)ringSlots.get(i), 16, sourceTag, (float)visualScale);
            serverLevel.addFreshEntity((Entity)sword);
            ExplosionSwordHelper.registerSword(sword);
        }
        for (i = 0; i < swordsToRefresh && !refreshTargets.isEmpty(); ++i) {
            ExplosionSwordEntity targetSword = refreshTargets.get(i % refreshTargets.size());
            ExplosionSwordEntity sword = new ExplosionSwordEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.EXPLOSION_SWORD.get()), (Level)serverLevel);
            sword.configureRefreshOnly(owner, target, stickDurationTicks, impactDamage, explosionDamage, explosionSplitHits, bladeColor, (Integer)ringSlots.get((swordsToSpawn + i) % ringSlots.size()), 16, sourceTag, (float)visualScale, targetSword.getUUID());
            serverLevel.addFreshEntity((Entity)sword);
        }
    }

    public static void registerSword(ExplosionSwordEntity sword) {
        UUID swordUuid;
        UUID ownerUuid = sword.getIndexedOwnerUuid();
        UUID targetUuid = sword.getTrackedTargetUuid();
        if (ownerUuid == null || targetUuid == null) {
            return;
        }
        Map<String, Map<UUID, List<UUID>>> bySource = SWORD_INDEX.computeIfAbsent(ownerUuid, ignored -> new HashMap<String, Map<UUID, List<UUID>>>());
        Map<UUID, List<UUID>> byTarget = bySource.computeIfAbsent(sword.getSourceTag(), ignored -> new LinkedHashMap<UUID, List<UUID>>());
        List<UUID> swordIds = byTarget.computeIfAbsent(targetUuid, ignored -> new ArrayList<UUID>());
        if (!swordIds.contains(swordUuid = sword.getUUID())) {
            swordIds.add(swordUuid);
        }
        sword.markIndexRegistered();
    }

    public static void unregisterSword(ExplosionSwordEntity sword) {
        UUID ownerUuid = sword.getIndexedOwnerUuid();
        UUID targetUuid = sword.getTrackedTargetUuid();
        if (ownerUuid == null || targetUuid == null) {
            sword.markIndexUnregistered();
            return;
        }
        Map<String, Map<UUID, List<UUID>>> bySource = SWORD_INDEX.get(ownerUuid);
        if (bySource == null) {
            sword.markIndexUnregistered();
            return;
        }
        Map<UUID, List<UUID>> byTarget = bySource.get(sword.getSourceTag());
        if (byTarget == null) {
            sword.markIndexUnregistered();
            return;
        }
        List<UUID> swordIds = byTarget.get(targetUuid);
        if (swordIds != null) {
            swordIds.remove(sword.getUUID());
            if (swordIds.isEmpty()) {
                byTarget.remove(targetUuid);
            }
        }
        if (byTarget.isEmpty()) {
            bySource.remove(sword.getSourceTag());
        }
        if (bySource.isEmpty()) {
            SWORD_INDEX.remove(ownerUuid);
        }
        sword.markIndexUnregistered();
    }

    public static void triggerOwnedExplosions(Player player) {
        ExplosionSwordHelper.triggerOwnedExplosions((LivingEntity)player, SPECIAL_EFFECT_SOURCE, 1, ExplosionSwordHelper.resolveSpecialEffectDetonationRange(player));
    }

    public static void triggerOwnedExplosions(LivingEntity owner, String sourceTag, int effectCopies) {
        ExplosionSwordHelper.triggerOwnedExplosions(owner, sourceTag, effectCopies, 0.0);
    }

    public static void triggerOwnedExplosions(LivingEntity owner, String sourceTag, int effectCopies, double detonationRange) {
        Level level = owner.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Map<UUID, List<ExplosionSwordEntity>> swordsByTarget = ExplosionSwordHelper.collectIndexedSwords(serverLevel, owner, sourceTag);
        for (List<ExplosionSwordEntity> swords : swordsByTarget.values()) {
            ExplosionSwordEntity primary;
            LivingEntity target;
            if (swords.isEmpty() || !ExplosionSwordHelper.isTargetWithinDetonationRange(owner, target = (primary = swords.get(0)).getTrackedTarget(), detonationRange)) continue;
            primary.playExplosionEffect(swords.size());
            primary.dealGroupedExplosionDamage(swords.size());
            for (ExplosionSwordEntity sword : swords) {
                sword.discard();
            }
        }
    }

    public static void triggerOwnedExplosionsFixedDamage(LivingEntity owner, String sourceTag, double attackScale) {
        Level level = owner.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Map<UUID, List<ExplosionSwordEntity>> swordsByTarget = ExplosionSwordHelper.collectIndexedSwords(serverLevel, owner, sourceTag);
        for (List<ExplosionSwordEntity> swords : swordsByTarget.values()) {
            if (swords.isEmpty()) continue;
            ExplosionSwordEntity primary = swords.get(0);
            primary.dealFixedExplosionDamage(attackScale);
            for (ExplosionSwordEntity sword : swords) {
                sword.discard();
            }
        }
    }

    public static void discardOwnedSwords(LivingEntity owner, String sourceTag) {
        Level level = owner.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        for (List<ExplosionSwordEntity> list : ExplosionSwordHelper.collectIndexedSwords(serverLevel, owner, sourceTag).values()) {
            for (ExplosionSwordEntity sword : list) {
                sword.discard();
            }
        }
    }

    public static boolean shouldTriggerOnQuickSheath(ResourceLocation comboId) {
        return COMBO_C_END.equals(comboId) || COMBO_A3_END3.equals(comboId)
                || COMBO_A4_END.equals(comboId) || COMBO_A4_EX_END2.equals(comboId) || COMBO_A5EX_END.equals(comboId)
                || CSAComboRegistry.SECTOR_SLASH_DRIVE_VERTICAL_END.getId().equals(comboId)
                || CSAComboRegistry.SECTOR_SLASH_DRIVE_HORIZONTAL_END.getId().equals(comboId);
    }

    public static boolean shouldTriggerOnQuickSheath(ResourceLocation comboId, ResourceLocation slashArtId) {
        if (shouldTriggerOnQuickSheath(comboId)) return true;
        boolean driveSheath = ComboStateRegistry.DRIVE_HORIZONTAL_END.getId().equals(comboId)
                || ComboStateRegistry.DRIVE_VERTICALL_END.getId().equals(comboId);
        return driveSheath && (CSASlashArtRegistry.SECTOR_SLASH_DRIVE.getId().equals(slashArtId)
                || CSASlashArtRegistry.SECTOR_SLASH_DRIVE_EX.getId().equals(slashArtId)
                || CSASlashArtRegistry.SECTOR_SLASH_DRIVE_FINAL.getId().equals(slashArtId));
    }

    public static ExplosionSwordEntity resolveRefreshTarget(ServerLevel serverLevel, LivingEntity owner, UUID targetUuid, String sourceTag, UUID preferredSwordUuid) {
        ExplosionSwordEntity sword;
        Entity preferred;
        if (preferredSwordUuid != null && (preferred = serverLevel.getEntity(preferredSwordUuid)) instanceof ExplosionSwordEntity && (sword = (ExplosionSwordEntity)preferred).isAlive() && owner.equals((Object)sword.getOwner()) && sourceTag.equals(sword.getSourceTag()) && targetUuid.equals(sword.getTrackedTargetUuid())) {
            return sword;
        }
        List<ExplosionSwordEntity> swords = ExplosionSwordHelper.collectIndexedSwordsForTarget(serverLevel, owner, targetUuid, sourceTag);
        if (swords.isEmpty()) {
            return null;
        }
        swords.sort((left, right) -> Integer.compare(left.getRemainingAttachmentTicks(), right.getRemainingAttachmentTicks()));
        return swords.get(0);
    }

    private static int resolveBladeColor(ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(0xFFFFFF);
    }

    private static List<ExplosionSwordEntity> collectIndexedSwordsForTarget(ServerLevel serverLevel, LivingEntity owner, UUID targetUuid, String sourceTag) {
        Map<UUID, List<ExplosionSwordEntity>> swordsByTarget = ExplosionSwordHelper.collectIndexedSwords(serverLevel, owner, sourceTag);
        return new ArrayList<ExplosionSwordEntity>(swordsByTarget.getOrDefault(targetUuid, Collections.emptyList()));
    }

    private static Map<UUID, List<ExplosionSwordEntity>> collectIndexedSwords(ServerLevel serverLevel, LivingEntity owner, String sourceTag) {
        LinkedHashMap<UUID, List<ExplosionSwordEntity>> result = new LinkedHashMap<UUID, List<ExplosionSwordEntity>>();
        Map<String, Map<UUID, List<UUID>>> bySource = SWORD_INDEX.get(owner.getUUID());
        if (bySource == null) {
            return result;
        }
        Map<UUID, List<UUID>> byTarget = bySource.get(sourceTag);
        if (byTarget == null) {
            return result;
        }
        Iterator<Map.Entry<UUID, List<UUID>>> targetIterator = byTarget.entrySet().iterator();
        while (targetIterator.hasNext()) {
            Map.Entry<UUID, List<UUID>> targetEntry = targetIterator.next();
            UUID targetUuid = targetEntry.getKey();
            List<UUID> swordIds = targetEntry.getValue();
            ArrayList<ExplosionSwordEntity> swords = new ArrayList<ExplosionSwordEntity>();
            Iterator<UUID> swordIterator = swordIds.iterator();
            while (swordIterator.hasNext()) {
                ExplosionSwordEntity sword;
                UUID swordUuid = swordIterator.next();
                Entity entity = serverLevel.getEntity(swordUuid);
                if (!(entity instanceof ExplosionSwordEntity && (sword = (ExplosionSwordEntity)entity).isAlive() && owner.equals((Object)sword.getOwner()) && sword.hasSourceTag(sourceTag) && targetUuid.equals(sword.getTrackedTargetUuid()))) {
                    swordIterator.remove();
                    continue;
                }
                LivingEntity target = sword.getTrackedTarget();
                if (target == null) {
                    sword.markIndexUnregistered();
                    swordIterator.remove();
                    sword.discard();
                    continue;
                }
                swords.add(sword);
            }
            if (swordIds.isEmpty()) {
                targetIterator.remove();
                continue;
            }
            if (swords.isEmpty()) continue;
            result.put(targetUuid, swords);
        }
        if (byTarget.isEmpty()) {
            bySource.remove(sourceTag);
        }
        if (bySource.isEmpty()) {
            SWORD_INDEX.remove(owner.getUUID());
        }
        return result;
    }

    private static double resolveSpecialEffectDetonationRange(Player player) {
        return player.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(state -> {
            boolean hasEx = state.hasSpecialEffect(CSASpecialEffectRegistry.EXPLOSION_SWORD_EX.getId());
            boolean hasNormal = state.hasSpecialEffect(CSASpecialEffectRegistry.EXPLOSION_SWORD.getId());
            double range = 0.0;
            if (hasNormal) {
                range = Math.max(range, SpecialEffectConfig.explosionSword().detonationRange());
            }
            if (hasEx) {
                range = Math.max(range, SpecialEffectConfig.explosionSwordEx().detonationRange());
            }
            return range;
        }).orElse(0.0);
    }

    private static boolean isTargetWithinDetonationRange(LivingEntity owner, LivingEntity target, double detonationRange) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (detonationRange <= 0.0) {
            return true;
        }
        double allowedDistanceSqr = detonationRange * detonationRange;
        return owner.distanceToSqr((Entity)target) <= allowedDistanceSqr;
    }
}
