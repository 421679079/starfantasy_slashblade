package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.config.DayBreakConfig;
import com.starfantasy.slashart.entity.DayBreakWaveEntity;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.util.HeldBladeState;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class DayBreakHelper {
    private record Sequence(long readyAt, int nextMode) {}
    private static final Map<UUID, Sequence> SEQUENCES = new HashMap<>();
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingHurtEvent event) {
        if (event.getAmount() <= 0 || !(event.getSource().getEntity() instanceof Player player)
                || !(player.level() instanceof ServerLevel)
                || !event.getSource().is(DamageTypes.PLAYER_ATTACK)) return;
        var state = HeldBladeState.resolve(player);
        if (state != null) trigger(player, event.getEntity(), state.getColorCode());
    }

    public static DayBreakWaveEntity trigger(Player player, LivingEntity target, int color) {
        if (!(player.level() instanceof ServerLevel level) || target.level() != level || target == player
                || target.isRemoved() || player.isAlliedTo(target)) return null;
        var state = HeldBladeState.resolve(player);
        if (state == null || !state.hasSpecialEffect(CSASpecialEffectRegistry.DAY_BREAK.getId())
                || player.experienceLevel < CSASpecialEffectRegistry.DAY_BREAK.get().getRequestLevel()) return null;
        long now = level.getServer().overworld().getGameTime();
        Sequence sequence = SEQUENCES.getOrDefault(player.getUUID(), new Sequence(Long.MIN_VALUE, 1));
        if (now < sequence.readyAt()) return null;
        var tuning = DayBreakConfig.snapshot();
        SEQUENCES.put(player.getUUID(), new Sequence(now + tuning.cooldownTicks(), sequence.nextMode() % 3 + 1));
        Vec3 landing = target.position().add(0, .5, 0);
        Vec3 origin = player.getEyePosition();
        if (sequence.nextMode() == 1) {
            double yaw = Math.toRadians(player.getYRot());
            origin = origin.add(Math.sin(yaw), 0, -Math.cos(yaw));
        }
        double damage = DamageScalingHelper.applyGlobalDamageMultipliers(player,
                player.getAttributeValue(Attributes.ATTACK_DAMAGE) * tuning.damageMultiplier());
        var wave = new DayBreakWaveEntity(level, player, origin, landing,
                sequence.nextMode(), color, (float) damage, tuning.radius());
        level.addFreshEntity(wave);
        wave.launch();
        return wave;
    }

    public static void clearRuntimeState() { SEQUENCES.clear(); }
    private DayBreakHelper() {}
}
