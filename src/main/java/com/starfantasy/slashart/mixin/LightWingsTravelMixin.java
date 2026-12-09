package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.mechanic.LightWingsFlight;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LightWingsTravelMixin {
    @Inject(method="travel",at=@At("HEAD"),cancellable=true)
    private void starFantasy$flightTravel(Vec3 input,CallbackInfo ci){
        if((Object)this instanceof Player p&&LightWingsFlight.active(p)){
            if(p.isControlledByLocalInstance())LightWingsFlight.travel(p);
            ci.cancel();
        }
    }
    @Inject(method="updateFallFlying",at=@At("HEAD"),cancellable=true)
    private void starFantasy$keepFlightWithoutChestArmor(CallbackInfo ci){
        if((Object)this instanceof Player p&&LightWingsFlight.active(p)){p.startFallFlying();ci.cancel();}
    }
}
