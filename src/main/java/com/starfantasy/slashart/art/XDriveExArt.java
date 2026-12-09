package com.starfantasy.slashart.art;

import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.mechanic.SlashHitWindow;
import com.starfantasy.slashart.util.HeldBladeState;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAAttributeRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.capability.inputstate.CapabilityInputState;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.event.BladeMotionEvent;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.InputCommand;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class XDriveExArt {
    public static final ResourceLocation ART_ID = new ResourceLocation("star_fantasy", "x_drive_ex");
    private static final ResourceLocation B1 = combo("combo_b1");
    private static final ResourceLocation END = combo("combo_b_end");
    private static final ResourceLocation END2 = combo("combo_b_end2");
    private static final ResourceLocation END3 = combo("combo_b_end3");
    private static final ResourceLocation NONE = combo("none");
    private static final UUID CAST_MARKER = UUID.fromString("7bcb5667-0e4e-4a5a-99be-e7221f6eb152");
    private static final ThreadLocal<Entity> NO_KNOCKBACK_TARGET = new ThreadLocal<>();
    private static final Map<UUID, Cast> ACTIVE = new HashMap<>();

    private XDriveExArt() {}

    public static void begin(LivingEntity user) {
        if (user.level().isClientSide() || !user.onGround()) return;
        ItemStack blade = user.getMainHandItem();
        ISlashBladeState state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null || !ART_ID.equals(state.getSlashArtsKey())) return;
        clear(user);
        Cast cast = new Cast(user, blade, AddonConfig.xDriveEx());
        ACTIVE.put(user.getUUID(), cast);
        addMovementMarker(user, CAST_MARKER, "X Drive Ex Cast");
        restrictMovement(cast);
        refreshCooldown(cast);
        state.updateComboSeq(user, B1);
    }

    public static boolean isActive(LivingEntity user) {
        return validCast(user) != null;
    }

    public static boolean isMovementLimited(LivingEntity user) {
        AttributeInstance limit = user.getAttribute(CSAAttributeRegistry.X_DRIVE_EX_MOVEMENT_LIMIT.get());
        return limit != null && limit.getValue() >= 0;
    }

    public static boolean isComboInputLocked(LivingEntity user) {
        Cast cast = validCast(user);
        AttributeInstance speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        return (cast != null && (cast.looping || END.equals(cast.combo)))
                || (speed != null && speed.getModifier(CAST_MARKER) != null);
    }

    public static Vec3 limitHorizontalMovement(LivingEntity user, Vec3 movement) {
        AttributeInstance limit = user.getAttribute(CSAAttributeRegistry.X_DRIVE_EX_MOVEMENT_LIMIT.get());
        if (limit == null || limit.getValue() < 0) return movement;
        double maxSpeed = limit.getValue();
        double length = movement.horizontalDistance();
        if (length <= maxSpeed) return movement;
        double scale = maxSpeed / length;
        return new Vec3(movement.x * scale, movement.y, movement.z * scale);
    }

    public static boolean tickCombo(LivingEntity user, ComboState comboState) {
        Cast cast = validCast(user);
        if (cast == null || !cast.combo.equals(ComboState.getRegistryKey(comboState))) return false;
        if (!cast.looping && !END.equals(cast.combo)) return false;
        long now = user.level().getGameTime();
        if (cast.lastTick == now) return true;
        cast.lastTick = now;
        long elapsed = now - cast.stageStarted;
        if (cast.looping) {
            restrictMovement(cast);
            if (B1.equals(cast.combo)) {
                if (elapsed == 6) {
                    spawnSlash(cast, -30F, Vec3.ZERO, false, false, cast.tuning.slashDamageMultiplier() / 9.0);
                    spawnSlash(cast, 145F, Vec3.ZERO, true, false, cast.tuning.slashDamageMultiplier() / 9.0);
                } else if (elapsed >= 7 && elapsed <= 13) {
                    spawnFlurrySlash(cast, elapsed % 2 == 0, cast.tuning.slashDamageMultiplier() / 9.0);
                }
            } else if (elapsed >= 0 && elapsed <= 6) {
                spawnFlurrySlash(cast, elapsed % 2 != 0, cast.tuning.slashDamageMultiplier() / 7.0);
            }
        } else {
            if (elapsed == 9 || elapsed == 10) {
                spawnSlash(cast, elapsed == 9 ? 0F : 5F,
                        new Vec3(user.getRandom().nextFloat() - 0.5F, 0.8D, 0),
                        elapsed == 10, elapsed == 9, cast.tuning.finisherDamageMultiplier() / 2.0);
            }
            if (elapsed >= 9 && elapsed <= 13) UserPoseOverrider.setRot(user, 72F, true);
            if (elapsed == 14) UserPoseOverrider.resetRot(user);
        }
        return true;
    }

    private static void spawnFlurrySlash(Cast cast, boolean reverse, double multiplier) {
        float roll = (reverse ? 90F : -90F) + cast.user.getRandom().nextFloat() * 180F;
        spawnSlash(cast, roll, AttackManager.genRushOffset(cast.user), reverse, false, multiplier);
    }

    private static void spawnSlash(Cast cast, float roll, Vec3 offset, boolean mute, boolean critical, double multiplier) {
        RoundReward reward=cast.looping&&!cast.round.firstSlashAssigned?cast.round:null;
        if(reward!=null)reward.firstSlashAssigned=true;
        double damage = cast.user.getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplier;
        var window = SlashHitWindow.spawn(cast.user, roll, offset, mute, critical,
                DamageScalingHelper.applyGlobalDamageMultipliers(cast.user, damage), null);
        if (window != null) cast.slashes.add(new PendingSlash(window, cast.looping, reward));
    }

    public static boolean isFlurryHit(Entity target) { return NO_KNOCKBACK_TARGET.get() == target; }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide) return;
        for (Cast cast : List.copyOf(ACTIVE.values())) {
            if (cast.level != event.level || validCast(cast.user) != cast) continue;
            cast.slashes.removeIf(pending -> pending.window.finished());
            for (var pending : List.copyOf(cast.slashes)) {
                if (validCast(cast.user) != cast) break;
                if (pending.window.poll()) hitSlash(cast, pending);
            }
        }
    }

    private static void hitSlash(Cast cast, PendingSlash pending) {
        var owner = cast.user;
        var window = pending.window;
        if (window.damage <= 0) return;
        for (Entity target : TargetSelector.getTargettableEntitiesWithinAABB(owner.level(), owner)) {
            if (validCast(owner) != cast) break;
            if (!window.firstHit(target)) continue;
            if (!pending.flurry) {
                if (target instanceof LivingEntity living) window.beforeHit.accept(living);
                attack(cast,pending,target);
                continue;
            }
            Entity previousTarget = NO_KNOCKBACK_TARGET.get();
            Vec3 previousMotion = target.getDeltaMovement();
            NO_KNOCKBACK_TARGET.set(target);
            try {
                attack(cast,pending,target);
            } finally {
                target.setDeltaMovement(previousMotion);
                if (previousTarget == null) NO_KNOCKBACK_TARGET.remove();
                else NO_KNOCKBACK_TARGET.set(previousTarget);
            }
        }
    }

    private static void attack(Cast cast,PendingSlash pending,Entity target){
        LivingEntity owner=cast.user;
        var source=owner instanceof net.minecraft.world.entity.player.Player player
                ?owner.damageSources().playerAttack(player):owner.damageSources().mobAttack(owner);
        AttackManager.doManagedAttack(victim->{
            boolean hit=victim.hurt(source,(float)pending.window.damage);
            RoundReward reward=pending.reward;
            if(hit&&victim instanceof LivingEntity&&reward!=null&&!reward.granted&&cast.tuning.roundRankGain()>0){
                reward.granted=true;
                SlashArtRankHelper.addDisplayedRankUnits(owner,cast.tuning.roundRankGain());
            }
        },target,true,false);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() == NO_KNOCKBACK_TARGET.get()) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTimeout(SlashBladeEvent.NextOfTimeOutComboEvent event) {
        Cast cast = validCast(event.getUser());
        if (cast == null || event.isCanceled() || !cast.combo.equals(event.getSlashBladeState().getComboSeq())) return;
        ResourceLocation next;
        if (cast.looping) {
            boolean keepSlashing = cast.rounds < cast.tuning.minimumRounds();
            if (!keepSlashing && isHoldingRightClick(cast.user)) {
                double gain=cast.tuning.roundRankGain();
                keepSlashing=gain>=0 || SlashArtRankHelper.tryConsumeDisplayedRankUnits(cast.user,-gain,-gain);
            }
            if (keepSlashing) {
                cast.rounds++;
                cast.round=new RoundReward();
                cast.loopIndex = cast.loopIndex >= 6 ? 2 : cast.loopIndex + 1;
                next = combo("combo_b" + cast.loopIndex);
                refreshCooldown(cast);
            } else {
                cast.looping = false;
                unlockMovement(cast.user);
                next = END;
            }
        } else if (END.equals(cast.combo)) {
            next = END2;
            unlockComboInput(cast.user);
        } else if (END2.equals(cast.combo)) {
            next = END3;
        } else {
            clear(cast.user);
            event.setNextCombo(NONE);
            return;
        }
        cast.combo = next;
        cast.expectedMotion = next;
        cast.stageStarted = cast.user.level().getGameTime();
        cast.lastTick = Long.MIN_VALUE;
        event.setNextCombo(next);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onNextCombo(SlashBladeEvent.NextComboEvent event) {
        if (isComboInputLocked(event.getUser())) {
            event.setNextCombo(event.getSlashBladeState().getComboSeq());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMotion(BladeMotionEvent event) {
        Cast cast = validCast(event.getEntity());
        if (cast == null) return;
        if (!event.isCanceled() && event.getCombo().equals(cast.expectedMotion)) {
            cast.expectedMotion = null;
        } else {
            clear(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.player.level().isClientSide()) {
            event.player.setDeltaMovement(limitHorizontalMovement(event.player, event.player.getDeltaMovement()));
            return;
        }
        Cast cast = validCast(event.player);
        if (cast == null) return;
        ResourceLocation current = cast.blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getComboSeq).orElse(NONE);
        if (!cast.combo.equals(current)) {
            clear(event.player);
        } else if (cast.looping) {
            restrictMovement(cast);
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity user = event.getEntity();
        if (!isMovementLimited(user)) return;
        Vec3 velocity = limitHorizontalMovement(user, user.getDeltaMovement());
        user.setDeltaMovement(velocity.x, Math.min(0, velocity.y), velocity.z);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) { clear(event.getEntity()); }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) { clear(event.getEntity()); }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) { clear(event.getEntity()); }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) { clear(event.getEntity()); }

    public static void clear(LivingEntity user) {
        if (user.level().isClientSide()) return;
        Cast cast = ACTIVE.remove(user.getUUID());
        unlockMovement(user);
        unlockComboInput(user);
        if (cast != null) {
            cast.blade.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
                if (cast.combo.equals(state.getComboSeq())) {
                    state.setComboSeq(NONE);
                    state.setLastActionTime(user.level().getGameTime());
                }
            });
            UserPoseOverrider.resetRot(user);
        }
    }

    public static void clearRuntimeState() {
        for (Cast cast : new ArrayList<>(ACTIVE.values())) clear(cast.user);
    }

    private static Cast validCast(LivingEntity user) {
        if (user == null || user.level().isClientSide()) return null;
        Cast cast = ACTIVE.get(user.getUUID());
        if (cast == null) return null;
        ISlashBladeState state = HeldBladeState.resolve(user);
        if (!user.isAlive() || user.isRemoved() || user.level() != cast.level || user.getMainHandItem() != cast.blade
                || state == null || state.isBroken() || state.isSealed() || !ART_ID.equals(state.getSlashArtsKey())) {
            clear(user);
            return null;
        }
        return cast;
    }

    private static boolean isHoldingRightClick(LivingEntity user) {
        return user.getCapability(CapabilityInputState.INPUT_STATE)
                .map(input -> input.getCommands().contains(InputCommand.R_DOWN)).orElse(false);
    }

    private static void refreshCooldown(Cast cast) {
        int ticks = cast.tuning.cooldownTicks();
        SlashArtCooldownHelper.setCooldown(cast.blade, cast.user.level().getGameTime() + ticks, ticks);
    }

    private static void restrictMovement(Cast cast) {
        AttributeInstance limit = cast.user.getAttribute(CSAAttributeRegistry.X_DRIVE_EX_MOVEMENT_LIMIT.get());
        if (limit != null && limit.getBaseValue() != cast.tuning.movementSpeedLimit()) {
            limit.setBaseValue(cast.tuning.movementSpeedLimit());
        }
        cast.user.setDeltaMovement(limitHorizontalMovement(cast.user, cast.user.getDeltaMovement()));
    }

    private static void addMovementMarker(LivingEntity user, UUID id, String name) {
        AttributeInstance speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(id) == null) {
            speed.addTransientModifier(new AttributeModifier(id, name, 0, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void unlockMovement(LivingEntity user) {
        AttributeInstance limit = user.getAttribute(CSAAttributeRegistry.X_DRIVE_EX_MOVEMENT_LIMIT.get());
        if (limit != null && limit.getBaseValue() != -1) limit.setBaseValue(-1);
    }

    private static void unlockComboInput(LivingEntity user) {
        AttributeInstance speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(CAST_MARKER);
    }

    private static ResourceLocation combo(String path) { return new ResourceLocation("slashblade", path); }

    private record PendingSlash(SlashHitWindow window, boolean flurry, RoundReward reward) {}
    private static final class RoundReward { boolean firstSlashAssigned,granted; }

    private static final class Cast {
        final List<PendingSlash> slashes = new ArrayList<>();
        final LivingEntity user;
        final net.minecraft.world.level.Level level;
        final ItemStack blade;
        final AddonConfig.XDriveExTuning tuning;
        ResourceLocation combo = B1;
        ResourceLocation expectedMotion = B1;
        long stageStarted;
        long lastTick = Long.MIN_VALUE;
        RoundReward round=new RoundReward();
        int rounds = 1;
        int loopIndex = 1;
        boolean looping = true;

        Cast(LivingEntity user, ItemStack blade, AddonConfig.XDriveExTuning tuning) {
            this.user = user;
            this.level = user.level();
            this.blade = blade;
            this.tuning = tuning;
            this.stageStarted = user.level().getGameTime();
        }
    }
}
