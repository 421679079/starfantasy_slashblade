package com.starfantasy.slashart.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class YellowRingParticle extends TextureSheetParticle {
    private static final int DEFAULT_LIFETIME = 6;
    private static final double DEFAULT_SCALE_PER_RANGE = 2.0D;
    private final SpriteSet sprites;
    private final float maxHalfSize;

    private YellowRingParticle(ClientLevel level, double x, double y, double z, double radius, double scalePerRange, double lifetimeTicks, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = Mth.clamp((int)Math.round(lifetimeTicks), 1, 200);
        this.maxHalfSize = (float)(Math.max(0.1D, radius) * Math.max(0.1D, scalePerRange) * 0.5D);
        this.hasPhysics = false;
        this.alpha = 1.0F;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTick) {
        float progress = Mth.clamp(((float)this.age + partialTick) / (float)Math.max(1, this.lifetime), 0.0F, 1.0F);
        float easeOut = 1.0F - (1.0F - progress) * (1.0F - progress);
        float halfSize = Math.max(0.02F, this.maxHalfSize * easeOut);
        float alpha = Mth.clamp(1.0F - progress, 0.0F, 1.0F);
        Vec3 cameraPosition = camera.getPosition();
        float x = (float)(Mth.lerp(partialTick, this.xo, this.x) - cameraPosition.x());
        float y = (float)(Mth.lerp(partialTick, this.yo, this.y) - cameraPosition.y());
        float z = (float)(Mth.lerp(partialTick, this.zo, this.z) - cameraPosition.z());
        int light = this.getLightColor(partialTick);
        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        consumer.vertex(x - halfSize, y, z - halfSize).uv(u0, v1).color(1.0F, 1.0F, 1.0F, alpha).uv2(light).endVertex();
        consumer.vertex(x - halfSize, y, z + halfSize).uv(u0, v0).color(1.0F, 1.0F, 1.0F, alpha).uv2(light).endVertex();
        consumer.vertex(x + halfSize, y, z + halfSize).uv(u1, v0).color(1.0F, 1.0F, 1.0F, alpha).uv2(light).endVertex();
        consumer.vertex(x + halfSize, y, z - halfSize).uv(u1, v1).color(1.0F, 1.0F, 1.0F, alpha).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 15728880;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            double radius = xSpeed > 0.0D ? xSpeed : 1.0D;
            double scalePerRange = ySpeed > 0.0D ? ySpeed : DEFAULT_SCALE_PER_RANGE;
            double lifetimeTicks = zSpeed > 0.0D ? zSpeed : DEFAULT_LIFETIME;
            return new YellowRingParticle(level, x, y, z, radius, scalePerRange, lifetimeTicks, this.sprites);
        }
    }
}
