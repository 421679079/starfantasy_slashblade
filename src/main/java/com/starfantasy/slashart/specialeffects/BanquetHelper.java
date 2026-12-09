package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.entity.BanquetHandEntity;
import com.starfantasy.slashart.mechanic.BanquetPattern;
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
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class BanquetHelper {
    private record Sequence(long readyAt, int nextNormal, int nextEx) {
        private static final Sequence START = new Sequence(0, 1, 1);

        Sequence after(boolean ex, long nextReadyAt) {
            return ex ? new Sequence(nextReadyAt, nextNormal, nextEx % 3 + 1)
                      : new Sequence(nextReadyAt, nextNormal % 2 + 1, nextEx);
        }
    }
    private static final Map<UUID,Sequence> SEQUENCES=new HashMap<>();
    private BanquetHelper() {}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onDamage(LivingHurtEvent event){
        if(event.getAmount()<=0||event.getSource().getDirectEntity() instanceof BanquetHandEntity
                ||!event.getSource().is(DamageTypes.PLAYER_ATTACK)
                ||!(event.getSource().getEntity() instanceof Player player))return;
        trigger(player,event.getEntity());
    }
    public static BanquetHandEntity trigger(Player player,LivingEntity target){
        if(!(player.level() instanceof ServerLevel level)||!player.isAlive()||player.isRemoved()
                ||target.level()!=level||target==player||target.isRemoved()||player.isAlliedTo(target))return null;
        double distanceSquared = player.distanceToSqr(target);
        if (distanceSquared > BanquetPattern.MAX_TRIGGER_DISTANCE * BanquetPattern.MAX_TRIGGER_DISTANCE) return null;
        var state = HeldBladeState.resolve(player);
        if (state == null) return null;
        boolean ex = state.hasSpecialEffect(CSASpecialEffectRegistry.BANQUET_EX.getId())
                && player.experienceLevel >= SpecialEffectConfig.BANQUET_EX_REQUIRED_LEVEL.get();
        if (!ex && !state.hasSpecialEffect(CSASpecialEffectRegistry.BANQUET.getId())) return null;
        var tuning = ex ? SpecialEffectConfig.banquetEx() : SpecialEffectConfig.banquet();
        if (player.experienceLevel < tuning.requiredLevel()) return null;

        long now = level.getServer().overworld().getGameTime();
        Sequence previous = SEQUENCES.getOrDefault(player.getUUID(), Sequence.START);
        if (now < previous.readyAt()) return null;
        int mode = ex ? previous.nextEx() : previous.nextNormal();
        float damage=(float)DamageScalingHelper.applyGlobalDamageMultipliers(player,
                player.getAttributeValue(Attributes.ATTACK_DAMAGE)*tuning.damageMultiplier());
        var hand=new BanquetHandEntity(level, player, mode, damage, tuning);
        if (distanceSquared > BanquetPattern.RADIUS * BanquetPattern.RADIUS) {
            hand.placeForDistantTarget(target.position());
        }
        SEQUENCES.put(player.getUUID(),previous.after(ex, now + Math.max(1, tuning.cooldownTicks())));
        if(!level.addFreshEntity(hand)){
            if (previous == Sequence.START) SEQUENCES.remove(player.getUUID());
            else SEQUENCES.put(player.getUUID(),previous);
            return null;
        }
        return hand;
    }
    public static void clearRuntimeState(){SEQUENCES.clear();}
}
