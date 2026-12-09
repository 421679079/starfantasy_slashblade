package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.potion.ImmobilizeEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CSAMobEffectRegistry {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "star_fantasy");
    public static final RegistryObject<MobEffect> IMMOBILIZE = MOB_EFFECTS.register("immobilize", ImmobilizeEffect::new);

    private CSAMobEffectRegistry() {
    }
}
