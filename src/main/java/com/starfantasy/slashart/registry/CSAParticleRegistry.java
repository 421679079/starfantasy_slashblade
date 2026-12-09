package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CSAParticleRegistry {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, StarFantasySlashArtMod.CONTENT_NAMESPACE);
    public static final RegistryObject<SimpleParticleType> SWORD_EXPLOSION = PARTICLES.register("sword_explosion", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> YELLOW_RING = PARTICLES.register("yellow_ring", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> QUESTION_BURST = PARTICLES.register("question_burst", () -> new SimpleParticleType(true));

    private CSAParticleRegistry() {
    }
}
