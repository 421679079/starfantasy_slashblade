package com.starfantasy.slashart.client.particle;

import com.starfantasy.library.vfx.StarFantasyCageGeometry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.AABB;

public final class QuestionBurstParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    private QuestionBurstParticle(ClientLevel level, double x, double y, double z, double radius, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = StarFantasyCageGeometry.BLACK_FIRE_FRAMES * StarFantasyCageGeometry.BLACK_FIRE_FRAME_TICKS;
        this.quadSize = (float)radius;
        this.hasPhysics = false;
        this.setBoundingBox(new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        this.setSprite(sprites.get(0, StarFantasyCageGeometry.BLACK_FIRE_FRAMES - 1));
    }

    @Override
    public void tick() {
        if (++age >= lifetime) {
            remove();
            return;
        }
        int frame = age / StarFantasyCageGeometry.BLACK_FIRE_FRAME_TICKS;
        setSprite(sprites.get(frame, StarFantasyCageGeometry.BLACK_FIRE_FRAMES - 1));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public QuestionBurstParticle createParticle(SimpleParticleType type, ClientLevel level, double x, double y,
                                                    double z, double xSpeed, double ySpeed, double zSpeed) {
            return new QuestionBurstParticle(level, x, y, z, xSpeed > 0 ? xSpeed : 2.0, sprites);
        }
    }
}
