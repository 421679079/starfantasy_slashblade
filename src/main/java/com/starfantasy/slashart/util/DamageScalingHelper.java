package com.starfantasy.slashart.util;
import mods.flammpfeil.slashblade.SlashBladeConfig;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
public final class DamageScalingHelper {
    private DamageScalingHelper() {}
    public static DamageSource meleeDamageSource(LivingEntity attacker) {
        return attacker instanceof Player player ? attacker.damageSources().playerAttack(player)
                : attacker.damageSources().mobAttack(attacker);
    }
    public static double resolveSlashBladeDamageMultiplier(LivingEntity attacker) {
        return AttackManager.getSlashBladeDamageScale(attacker) * SlashBladeConfig.SLASHBLADE_DAMAGE_MULTIPLIER.get();
    }
    public static double applyGlobalDamageMultipliers(LivingEntity attacker, double damage) {
        return damage * resolveSlashBladeDamageMultiplier(attacker);
    }
}
