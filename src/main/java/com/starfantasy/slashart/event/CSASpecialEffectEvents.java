package com.starfantasy.slashart.event;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import com.starfantasy.slashart.specialeffects.ExplosionSwordHelper;
import com.starfantasy.slashart.specialeffects.FireBladeHelper;
import com.starfantasy.slashart.specialeffects.FollowUpSlashHelper;
import com.starfantasy.slashart.specialeffects.SlashDriveHelper;
import com.starfantasy.slashart.specialeffects.SomanySwordHelper;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.util.HeldBladeState;
import com.starfantasy.slashart.entity.SakuraCageEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class CSASpecialEffectEvents {
    private static final List<ScheduledTask> PENDING_TASKS = new ArrayList<ScheduledTask>();
    private static final Map<ResourceLocation, Map<UUID, Long>> COOLDOWNS = new HashMap<ResourceLocation, Map<UUID, Long>>();
    private static final Map<UUID, Sheath> LAST_DETONATIONS = new HashMap<>();

    public static void clearRuntimeState() {
        PENDING_TASKS.clear();
        COOLDOWNS.clear();
        LAST_DETONATIONS.clear();
    }

    private CSASpecialEffectEvents() {
    }

    @SubscribeEvent
    public static void onDoSlash(SlashBladeEvent.DoSlashEvent event) {
        Player player;
        LivingEntity livingEntity = event.getUser();
        if (!(livingEntity instanceof Player) || (player = (Player)livingEntity).level().isClientSide()) {
            return;
        }
        ISlashBladeState state = event.getSlashBladeState();
        if (state == null) {
            return;
        }
        CSASpecialEffectEvents.enqueueFollowUpSlashes(player, event, state, CSASpecialEffectRegistry.DOUBLE_SLASH, SpecialEffectConfig.doubleSlash());
        CSASpecialEffectEvents.enqueueFollowUpSlashes(player, event, state, CSASpecialEffectRegistry.DOUBLE_SLASH_EX, SpecialEffectConfig.doubleSlashEx());
        CSASpecialEffectEvents.enqueueSlashDrive(player, event, state, CSASpecialEffectRegistry.SLASH_DRIVE_EX, SpecialEffectConfig.slashDriveEx());
        CSASpecialEffectEvents.enqueueWitherDrive(player, event, state, CSASpecialEffectRegistry.WITHER_DRIVE, SpecialEffectConfig.witherDrive());
        CSASpecialEffectEvents.enqueueWitherDrive(player, event, state, CSASpecialEffectRegistry.WITHER_DRIVE_EX, SpecialEffectConfig.witherDriveEx());
        CSASpecialEffectEvents.enqueueBladeDrive(player, event, state, CSASpecialEffectRegistry.BLADE_DRIVE, SpecialEffectConfig.bladeDrive());
        CSASpecialEffectEvents.enqueueBladeDrive(player, event, state, CSASpecialEffectRegistry.BLADE_DRIVE_EX, SpecialEffectConfig.bladeDriveEx());
        CSASpecialEffectEvents.enqueueSomanySwords(player, state, CSASpecialEffectRegistry.SOMANY_SWORD, SpecialEffectConfig.somanySword());
        CSASpecialEffectEvents.enqueueSomanySwords(player, state, CSASpecialEffectRegistry.SOMANY_SWORD_EX, SpecialEffectConfig.somanySwordEx());
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        Player player;
        LivingEntity target = event.getEntity();
        Entity entity = event.getSource().getEntity();
        if (!(entity instanceof Player) || (player = (Player)entity).level().isClientSide()) {
            return;
        }
        ISlashBladeState state = HeldBladeState.resolve(player);
        if (state == null) {
            return;
        }
        CSASpecialEffectEvents.enqueuePercentHpDamage(player, target, event, state, CSASpecialEffectRegistry.PERCENT_HP_DAMAGE, SpecialEffectConfig.percentHpDamage());
        CSASpecialEffectEvents.enqueuePercentHpDamage(player, target, event, state, CSASpecialEffectRegistry.PERCENT_HP_DAMAGE_EX, SpecialEffectConfig.percentHpDamageEx());
        CSASpecialEffectEvents.enqueueExplosionSword(player, target, event, state, CSASpecialEffectRegistry.EXPLOSION_SWORD, SpecialEffectConfig.explosionSword());
        CSASpecialEffectEvents.enqueueExplosionSword(player, target, event, state, CSASpecialEffectRegistry.EXPLOSION_SWORD_EX, SpecialEffectConfig.explosionSwordEx());
        CSASpecialEffectEvents.enqueueFireBlade(player, target, event, state, CSASpecialEffectRegistry.FIRE_BLADE, SpecialEffectConfig.fireBlade());
        CSASpecialEffectEvents.enqueueFireBlade(player, target, event, state, CSASpecialEffectRegistry.FIRE_BLADE_EX, SpecialEffectConfig.fireBladeEx());
        CSASpecialEffectEvents.enqueueFireBlade(player, target, event, state, CSASpecialEffectRegistry.WE_WHO_QUESTION, SpecialEffectConfig.weWhoQuestion());
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (!target.level().isClientSide()) {
            FireBladeHelper.detonateMarksForTarget(target);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING_TASKS.isEmpty()) {
            return;
        }
        long gameTime = event.getServer().overworld().getGameTime();
        Iterator<ScheduledTask> iterator = PENDING_TASKS.iterator();
        while (iterator.hasNext()) {
            ScheduledTask scheduled = iterator.next();
            if (scheduled.server() != event.getServer() || scheduled.runAt() > gameTime) continue;
            scheduled.action().run();
            iterator.remove();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side.isServer()) {
            tickExplosionSwordCombo(event.player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CSASpecialEffectEvents.clearPlayerCooldowns(event.getEntity().getUUID());
        LAST_DETONATIONS.remove(event.getEntity().getUUID());
        FireBladeHelper.discardMarksForOwner(event.getEntity());
    }

    private static void enqueueFollowUpSlashes(Player player, SlashBladeEvent.DoSlashEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.FollowUpSlashTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.extraSlashCount() <= 0 || tuning.damageScale() <= 0.0 || tuning.triggerChance() <= 0.0) {
            return;
        }
        int playerLevel = player.experienceLevel;
        if (((SpecialEffect)effect.get()).getRequestLevel() > playerLevel) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        float roll = event.getRoll();
        boolean critical = event.isCritical();
        KnockBacks knockBack = event.getKnockback();
        double damage = event.getDamage() * tuning.damageScale();
        for (int i = 1; i <= tuning.extraSlashCount(); ++i) {
            long runAt = server.overworld().getGameTime() + (long)tuning.intervalTicks() * (long)i;
            CSASpecialEffectEvents.schedule(server, runAt, () -> {
                if (player.isRemoved() || !player.isAlive()) {
                    return;
                }
                FollowUpSlashHelper.spawnFollowUpSlash((LivingEntity)player, roll, critical, damage, knockBack);
            });
        }
    }

    private static void enqueueSomanySwords(Player player, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.ManySwordTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.baseDamage() <= 0.0 && tuning.weaponAttackScale() <= 0.0 || tuning.swordCount() <= 0 || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (((SpecialEffect)effect.get()).getRequestLevel() > player.experienceLevel) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long gameTime = server.overworld().getGameTime();
        if (CSASpecialEffectEvents.isCoolingDown(player, effectId, gameTime)) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        if (tuning.cooldownTicks() > 0) {
            CSASpecialEffectEvents.setCooldown(player, effectId, gameTime + (long)tuning.cooldownTicks());
        }
        SomanySwordHelper.spawnStandbyFormation(player, tuning);
    }

    private static void enqueueSlashDrive(Player player, SlashBladeEvent.DoSlashEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.SlashDriveTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (((SpecialEffect)effect.get()).getRequestLevel() > player.experienceLevel) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long gameTime = server.overworld().getGameTime();
        if (CSASpecialEffectEvents.isCoolingDown(player, effectId, gameTime)) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        if (tuning.cooldownTicks() > 0) {
            CSASpecialEffectEvents.setCooldown(player, effectId, gameTime + (long)tuning.cooldownTicks());
        }
        double driveDamage = event.getDamage() * tuning.damageScale() + tuning.baseDamageOffset();
        SlashDriveHelper.spawnSlashDrive(player, event.getRoll(), event.isCritical(), driveDamage, tuning.lifetime(), (float)tuning.speed());
    }

    private static void enqueuePercentHpDamage(Player player, LivingEntity target, LivingHurtEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.PercentHpDamageTuning tuning) {
        double healthBase;
        double bonusDamage;
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (!CSASpecialEffectEvents.shouldApplyPercentHpDamage(player, event, state, tuning)) {
            return;
        }
        if (((SpecialEffect)effect.get()).getRequestLevel() > player.experienceLevel) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long gameTime = server.overworld().getGameTime();
        if (CSASpecialEffectEvents.isCoolingDown(player, effectId, gameTime)) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        if (tuning.cooldownTicks() > 0) {
            CSASpecialEffectEvents.setCooldown(player, effectId, gameTime + (long)tuning.cooldownTicks());
        }
        if ((bonusDamage = (healthBase = tuning.useMaxHealth() ? (double)target.getMaxHealth() : (double)target.getHealth()) * tuning.healthRatioDamage() + tuning.flatBonusDamage()) == 0.0) {
            return;
        }
        bonusDamage = DamageScalingHelper.applyGlobalDamageMultipliers((LivingEntity)player, bonusDamage);
        event.setAmount((float)((double)event.getAmount() + bonusDamage));
    }

    private static boolean shouldApplyPercentHpDamage(Player player, LivingHurtEvent event, ISlashBladeState state, SpecialEffectConfig.PercentHpDamageTuning tuning) {
        if (tuning.playerAttackOnly()) {
            return CSASpecialEffectEvents.isPlayerAttack(event) && !CSASpecialEffectEvents.isSakuraEndFinalDamage(player, event, state);
        }
        return CSASpecialEffectEvents.isSakuraEndFinalDamage(player, event, state) || CSASpecialEffectEvents.isSlashDriveDamage(event)
                || event.getSource().getDirectEntity() instanceof SakuraCageEntity;
    }

    private static boolean isSakuraEndFinalDamage(Player player, LivingHurtEvent event, ISlashBladeState state) {
        return CSASpecialEffectEvents.isPlayerAttack(event) && CSAComboRegistry.SAKURA_END_FINAL.getId().equals(state.resolvCurrentComboState((LivingEntity)player));
    }

    private static boolean isPlayerAttack(LivingHurtEvent event) {
        return event.getSource().is(DamageTypes.PLAYER_ATTACK);
    }

    private static boolean isSlashDriveDamage(LivingHurtEvent event) {
        return event.getSource().getDirectEntity() instanceof EntityDrive;
    }

    private static void enqueueExplosionSword(Player player, LivingEntity target, LivingHurtEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.ExplosionSwordTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (!event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            return;
        }
        if (((SpecialEffect)effect.get()).getRequestLevel() > player.experienceLevel) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long gameTime = server.overworld().getGameTime();
        if (CSASpecialEffectEvents.isCoolingDown(player, effectId, gameTime)) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        ExplosionSwordHelper.spawnExplosionSword(player, target, tuning);
        if (tuning.cooldownTicks() > 0) {
            CSASpecialEffectEvents.schedule(server, gameTime + 1L, () -> {
                if (!player.isRemoved() && player.isAlive()) {
                    CSASpecialEffectEvents.setCooldown(player, effectId, server.overworld().getGameTime() + (long)tuning.cooldownTicks());
                }
            });
        }
    }

    private static void enqueueFireBlade(Player player, LivingEntity target, LivingHurtEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.FireBladeTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (!event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            return;
        }
        FireBladeHelper.tryApplyConfiguredStack(player, target, state, effect, tuning);
    }

    private static void enqueueWitherDrive(Player player, SlashBladeEvent.DoSlashEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.WitherDriveTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (((SpecialEffect)effect.get()).getRequestLevel() > player.experienceLevel) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long gameTime = server.overworld().getGameTime();
        if (CSASpecialEffectEvents.isCoolingDown(player, effectId, gameTime)) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        if (tuning.cooldownTicks() > 0) {
            CSASpecialEffectEvents.setCooldown(player, effectId, gameTime + (long)tuning.cooldownTicks());
        }
        double driveDamage = event.getDamage() * tuning.damageScale() + tuning.baseDamageOffset();
        SlashDriveHelper.spawnWitherDrive(player, event.getRoll(), event.isCritical(), driveDamage, tuning.lifetime(), (float)tuning.speed(), (float)tuning.visualScale(), (float)tuning.hitboxScale());
    }

    private static void enqueueBladeDrive(Player player, SlashBladeEvent.DoSlashEvent event, ISlashBladeState state, RegistryObject<SpecialEffect> effect, SpecialEffectConfig.WitherDriveTuning tuning) {
        ResourceLocation effectId = effect.getId();
        if (!state.hasSpecialEffect(effectId) || tuning.triggerChance() <= 0.0) {
            return;
        }
        if (((SpecialEffect)effect.get()).getRequestLevel() > player.experienceLevel) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long gameTime = server.overworld().getGameTime();
        if (CSASpecialEffectEvents.isCoolingDown(player, effectId, gameTime)) {
            return;
        }
        if (tuning.triggerChance() < 1.0 && player.getRandom().nextDouble() >= tuning.triggerChance()) {
            return;
        }
        if (tuning.cooldownTicks() > 0) {
            CSASpecialEffectEvents.setCooldown(player, effectId, gameTime + (long)tuning.cooldownTicks());
        }
        double driveDamage = event.getDamage() * tuning.damageScale() + tuning.baseDamageOffset();
        SlashDriveHelper.spawnBladeDrive(player, event.getRoll(), event.isCritical(), driveDamage, tuning.lifetime(), (float)tuning.speed(), (float)tuning.visualScale(), (float)tuning.hitboxScale());
    }

    private static void tickExplosionSwordCombo(Player player) {
        UUID playerId = player.getUUID();
        ISlashBladeState state = HeldBladeState.resolve(player);
        if (state == null || !player.isAlive()) {
            LAST_DETONATIONS.remove(playerId);
            return;
        }
        long startedAt = state.getLastActionTime();
        long elapsed = player.level().getGameTime() - startedAt;
        if (elapsed < 0 || elapsed > 1) {
            LAST_DETONATIONS.remove(playerId);
            return;
        }
        ResourceLocation combo = state.getComboSeq();
        if ((!state.hasSpecialEffect(CSASpecialEffectRegistry.EXPLOSION_SWORD.getId())
                && !state.hasSpecialEffect(CSASpecialEffectRegistry.EXPLOSION_SWORD_EX.getId()))
                || !ExplosionSwordHelper.shouldTriggerOnQuickSheath(combo, state.getSlashArtsKey())) {
            return;
        }
        ItemStack blade = player.getMainHandItem();
        Sheath previous = LAST_DETONATIONS.get(playerId);
        if (previous != null && previous.blade() == blade && previous.combo().equals(combo)
                && previous.startedAt() == startedAt) {
            return;
        }
        LAST_DETONATIONS.put(playerId, new Sheath(blade, combo, startedAt));
        ExplosionSwordHelper.triggerOwnedExplosions(player);
    }

    private static void schedule(MinecraftServer server, long runAt, Runnable action) {
        PENDING_TASKS.add(new ScheduledTask(server, runAt, action));
    }

    private static boolean isCoolingDown(Player player, ResourceLocation effectId, long gameTime) {
        Map<UUID, Long> cooldownByPlayer = COOLDOWNS.get(effectId);
        if (cooldownByPlayer == null) {
            return false;
        }
        UUID playerId = player.getUUID();
        long readyAt = cooldownByPlayer.getOrDefault(playerId, 0L);
        if (readyAt <= gameTime) {
            cooldownByPlayer.remove(playerId);
            if (cooldownByPlayer.isEmpty()) {
                COOLDOWNS.remove(effectId);
            }
            return false;
        }
        return true;
    }

    private static void setCooldown(Player player, ResourceLocation effectId, long readyAt) {
        COOLDOWNS.computeIfAbsent(effectId, key -> new HashMap()).put(player.getUUID(), readyAt);
    }

    private static void clearPlayerCooldowns(UUID playerId) {
        Iterator<Map.Entry<ResourceLocation, Map<UUID, Long>>> iterator = COOLDOWNS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map<UUID, Long> cooldownByPlayer = iterator.next().getValue();
            cooldownByPlayer.remove(playerId);
            if (!cooldownByPlayer.isEmpty()) continue;
            iterator.remove();
        }
    }

    private record ScheduledTask(MinecraftServer server, long runAt, Runnable action) {
    }

    private record Sheath(ItemStack blade, ResourceLocation combo, long startedAt) {
    }
}
