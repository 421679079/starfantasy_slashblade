package com.starfantasy.slashart.art;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.HeavenfallConfig;
import com.starfantasy.slashart.entity.HeavenfallEffectEntity;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StarFantasySlashArtMod.MODID)
public final class HeavenfallArt {
    public static final ResourceLocation ART_ID = StarFantasySlashArtMod.id("heavenfall");
    private static final ResourceLocation NONE = new ResourceLocation("slashblade", "none");
    private static final Map<UUID, HeavenfallEffectEntity> ACTIVE = new HashMap<>();
    private static final ThreadLocal<LivingEntity> CURRENT_SLASH_OWNER = new ThreadLocal<>();

    public static LivingEntity currentSlashOwner() { return CURRENT_SLASH_OWNER.get(); }

    public static ResourceLocation activate(LivingEntity user) {
        if (!user.isAlive() || !user.onGround() || isActive(user)
                || SlashArtCooldownHelper.hasActiveCooldown(user.getMainHandItem(), user.level().getGameTime())) return NONE;
        return SlashArtRankHelper.getDisplayedRankLevel(user) >= HeavenfallConfig.SUPER_REQUIRED_RANK.get()
                ? CSAComboRegistry.HEAVENFALL_SUPER.getId() : CSAComboRegistry.HEAVENFALL_SLASH.getId();
    }
    public static void begin(LivingEntity user) {
        if (!(user.level() instanceof ServerLevel level) || !user.onGround() || isActive(user)) return;
        var blade = user.getMainHandItem();
        var state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null || state.isBroken() || state.isSealed() || !ART_ID.equals(state.getSlashArtsKey())) return;
        var tuning = HeavenfallConfig.snapshot();
        var effect = new HeavenfallEffectEntity(level, user, blade, anchor(user), state.getColorCode(), tuning);
        if (!level.addFreshEntity(effect)) return;
        ACTIVE.put(user.getUUID(), effect);
        SlashArtCooldownHelper.setCooldown(blade, level.getGameTime() + tuning.cooldownTicks(), tuning.cooldownTicks());
        effect.captureTargets();
        var anchor = effect.position();
        level.playSound(null, anchor.x, anchor.y, anchor.z, CSASoundRegistry.X_DRIVE_FINAL_SUPER_2.get(), SoundSource.PLAYERS, 1.5F, 1F);
    }
    public static Vec3 anchor(LivingEntity user) {
        double yaw = Math.toRadians(user.getYRot());
        return user.position().add(-Math.sin(yaw) * 4, 0, Math.cos(yaw) * 4);
    }
    public static void tickSlashPose(LivingEntity user) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            long elapsed = user.level().getGameTime() - state.getLastActionTime();
            if (elapsed >= 4 && elapsed <= 8) UserPoseOverrider.setRot(user, (elapsed - 3) * 72F, false);
            else if (elapsed >= 9) UserPoseOverrider.resetRot(user);
        });
    }
    public static boolean isActive(LivingEntity user) {
        var effect = ACTIVE.get(user.getUUID());
        return effect != null && !effect.isRemoved() && effect.validOwner() || HeavenfallSuperArt.isActive(user);
    }
    public static HeavenfallEffectEntity activeEffect(LivingEntity user) { return ACTIVE.get(user.getUUID()); }
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide) return;
        for (var effect : List.copyOf(ACTIVE.values())) {
            if (effect.level() == event.level) effect.tickHorizontalSlash();
        }
    }
    public static void withSlashHit(LivingEntity owner, Runnable attack) {
        var previous = CURRENT_SLASH_OWNER.get();
        CURRENT_SLASH_OWNER.set(owner);
        try {
            attack.run();
        } finally {
            if (previous == null) CURRENT_SLASH_OWNER.remove(); else CURRENT_SLASH_OWNER.set(previous);
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rootSlashedTarget(LivingDamageEvent event) {
        var owner = currentSlashOwner();
        if (event.getAmount() <= 0 || owner == null
                || event.getSource().getEntity() != owner || event.getEntity().level().isClientSide) return;
        var target = event.getEntity();
        target.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(), HeavenfallEffectEntity.ROOT_TICKS, 0, false, false, true));
        StunManager.setStun(target, HeavenfallEffectEntity.ROOT_TICKS);
    }
    public static boolean isCombo(ResourceLocation combo) {
        return CSAComboRegistry.HEAVENFALL_SLASH.getId().equals(combo)
                || CSAComboRegistry.HEAVENFALL_PAUSE.getId().equals(combo)
                || CSAComboRegistry.HEAVENFALL_SHEATH.getId().equals(combo);
    }
    public static void finish(LivingEntity user, HeavenfallEffectEntity effect) {
        if (user != null && ACTIVE.remove(user.getUUID(), effect)) UserPoseOverrider.resetRot(user);
    }
    public static void clearRuntimeState() {
        CURRENT_SLASH_OWNER.remove();
        List.copyOf(ACTIVE.values()).forEach(HeavenfallEffectEntity::discard);
        ACTIVE.clear();
        HeavenfallSuperArt.clearRuntimeState();
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void lockComboInput(SlashBladeEvent.NextComboEvent event) {
        if (isActive(event.getUser())) event.setNextCombo(event.getSlashBladeState().getComboSeq());
    }
    private HeavenfallArt() {}
}
