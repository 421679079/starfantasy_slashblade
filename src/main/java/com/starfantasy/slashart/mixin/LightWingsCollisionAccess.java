package com.starfantasy.slashart.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface LightWingsCollisionAccess {
    @Invoker("collide") Vec3 starFantasy$clipFlight(Vec3 motion);
}
