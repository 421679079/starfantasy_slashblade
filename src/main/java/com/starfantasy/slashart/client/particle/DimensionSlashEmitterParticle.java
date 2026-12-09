package com.starfantasy.slashart.client.particle;

import com.starfantasy.slashart.client.DimensionalSlashScreenShakeHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public final class DimensionSlashEmitterParticle extends NoRenderParticle {
    private static final int FINE_LINE_COUNT = 26;
    private static final int HERO_LINE_COUNT = 5;
    private static final int LINE_SPAWN_TICKS = 9;
    private static final float ENDPOINT_EXTENSION = 0.2F;
    private static final int TOTAL_TICKS = 78;

    private final int color;
    private final int releaseTick;
    private final float baseYawRadians;
    private boolean released;
    private int fineLinesSpawned;
    private int heroLinesSpawned;
    private double anchorSumX;
    private double anchorSumY;
    private double anchorSumZ;
    private int anchorSamples;
    private Vec3 releaseAnchor;

    public DimensionSlashEmitterParticle(ClientLevel level, double x, double y, double z, float yawDegrees, int lifetimeTicks, int color) {
        super(level, x, y, z);
        this.baseYawRadians = yawDegrees * Mth.DEG_TO_RAD;
        this.lifetime = Mth.clamp(lifetimeTicks, 48, 200);
        this.releaseTick = Math.max(24, this.lifetime - 25);
        this.color = color;
        this.hasPhysics = false;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public void tick() {
        spawnSlashLinesForTick();

        if (this.age < this.releaseTick) {
        } else if (!this.released) {
            this.released = true;
            this.releaseAnchor = resolveSlashAnchor();
            spawnReleaseBurst(this.releaseAnchor);
        }

        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    private void spawnSlashLinesForTick() {
        int fineDue = Math.min(FINE_LINE_COUNT, (this.age + 1) * FINE_LINE_COUNT / LINE_SPAWN_TICKS);
        int heroDue = Math.min(HERO_LINE_COUNT, (this.age + 3) * HERO_LINE_COUNT / LINE_SPAWN_TICKS);

        while (this.fineLinesSpawned < fineDue) {
            spawnLine(false, Mth.nextInt(this.random, 0, 3), this.fineLinesSpawned % 4);
            ++this.fineLinesSpawned;
        }
        while (this.heroLinesSpawned < heroDue) {
            spawnLine(true, Mth.nextInt(this.random, 0, 2), this.heroLinesSpawned % 4);
            ++this.heroLinesSpawned;
        }
    }

    private void spawnLine(boolean heroLine, int delay, int family) {
        float yaw = familyYaw(family) + Mth.nextFloat(this.random, -0.22F, 0.22F);
        Vector3f flat = new Vector3f(Mth.sin(yaw), 0.0F, Mth.cos(yaw)).normalize();
        Vector3f side = new Vector3f(flat.z(), 0.0F, -flat.x()).normalize();
        float halfSpan = Mth.nextFloat(this.random, heroLine ? 10.0F : 7.5F, heroLine ? 17.0F : 14.0F);
        float topLateral = Mth.nextFloat(this.random, heroLine ? -7.5F : -9.5F, heroLine ? 7.5F : 9.5F);
        float bottomLateral = Mth.nextFloat(this.random, heroLine ? -7.5F : -9.5F, heroLine ? 7.5F : 9.5F);
        float topForward = Mth.nextFloat(this.random, -4.5F, 4.5F);
        float bottomForward = Mth.nextFloat(this.random, -4.5F, 4.5F);
        float skyHeight = Mth.nextFloat(this.random, heroLine ? 9.0F : 7.0F, heroLine ? 15.0F : 13.0F);
        float groundDepth = Mth.nextFloat(this.random, heroLine ? 6.0F : 4.2F, heroLine ? 10.0F : 8.0F);
        Vec3 origin = currentOrigin();

        double startX = origin.x - flat.x() * halfSpan + side.x() * topLateral + flat.x() * topForward;
        double startY = origin.y + skyHeight;
        double startZ = origin.z - flat.z() * halfSpan + side.z() * topLateral + flat.z() * topForward;
        double endX = origin.x + flat.x() * halfSpan + side.x() * bottomLateral + flat.x() * bottomForward;
        double endY = origin.y - groundDepth;
        double endZ = origin.z + flat.z() * halfSpan + side.z() * bottomLateral + flat.z() * bottomForward;

        if (this.random.nextBoolean()) {
            double tx = startX;
            double ty = startY;
            double tz = startZ;
            startX = endX;
            startY = endY;
            startZ = endZ;
            endX = tx;
            endY = ty;
            endZ = tz;
        }

        double baseDirX = endX - startX;
        double baseDirY = endY - startY;
        double baseDirZ = endZ - startZ;
        startX -= baseDirX * ENDPOINT_EXTENSION;
        startY -= baseDirY * ENDPOINT_EXTENSION;
        startZ -= baseDirZ * ENDPOINT_EXTENSION;
        endX += baseDirX * ENDPOINT_EXTENSION;
        endY += baseDirY * ENDPOINT_EXTENSION;
        endZ += baseDirZ * ENDPOINT_EXTENSION;
        recordSlashAnchor((startX + endX) * 0.5D, (startY + endY) * 0.5D, (startZ + endZ) * 0.5D);

        Vector3f dir = new Vector3f((float)(endX - startX), (float)(endY - startY), (float)(endZ - startZ));
        float holdWidth = Mth.nextFloat(this.random, heroLine ? 0.026F : 0.012F, heroLine ? 0.042F : 0.024F);
        float appearWidth = holdWidth * Mth.nextFloat(this.random, heroLine ? 5.5F : 3.4F, heroLine ? 8.2F : 5.6F);
        float burstWidth = holdWidth * Mth.nextFloat(this.random, heroLine ? 7.0F : 2.2F, heroLine ? 11.0F : 4.2F);
        int lineReleaseTick = Math.max(8, this.releaseTick - this.age);
        Particle line = new DimensionSlashLineParticle(
                this.level,
                startX,
                startY,
                startZ,
                dir.x(),
                dir.y(),
                dir.z(),
                delay,
                lineReleaseTick,
                holdWidth,
                appearWidth,
                burstWidth,
                heroLine,
                this.color);
        Minecraft.getInstance().particleEngine.add(line);
    }

    private float familyYaw(int family) {
        return this.baseYawRadians + switch (family & 3) {
            case 0 -> 0.62F;
            case 1 -> 2.38F;
            case 2 -> -0.82F;
            default -> -2.15F;
        };
    }

    private Vec3 currentOrigin() {
        return new Vec3(this.x, this.y, this.z);
    }

    private void recordSlashAnchor(double x, double y, double z) {
        this.anchorSumX += x;
        this.anchorSumY += y;
        this.anchorSumZ += z;
        ++this.anchorSamples;
    }

    private Vec3 resolveSlashAnchor() {
        if (this.releaseAnchor != null) {
            return this.releaseAnchor;
        }
        if (this.anchorSamples <= 0) {
            return currentOrigin();
        }
        return new Vec3(
                this.anchorSumX / this.anchorSamples,
                this.anchorSumY / this.anchorSamples,
                this.anchorSumZ / this.anchorSamples);
    }

    private Vector3f randomDirection(float pitchLimit) {
        float yaw = Mth.nextFloat(this.random, 0.0F, Mth.TWO_PI);
        float pitch = Mth.nextFloat(this.random, -pitchLimit, pitchLimit);
        float flat = Mth.cos(pitch);
        return new Vector3f(Mth.sin(yaw) * flat, Mth.sin(pitch), Mth.cos(yaw) * flat).normalize();
    }


    private void spawnReleaseBurst(Vec3 origin) {
        DimensionalSlashScreenShakeHandler.trigger(10);
        this.level.addParticle(ParticleTypes.FLASH, origin.x, origin.y + 0.3D, origin.z, 0.0D, 0.0D, 0.0D);

        for (int i = 0; i < 51; ++i) {
            Vector3f dir = randomDirection(0.85F);
            float length = Mth.nextFloat(this.random, 4.5F, 12.6F);
            float width = Mth.nextFloat(this.random, 0.12F, 0.38F);
            Particle ray = new DimensionSlashBurstRayParticle(
                    this.level,
                    origin.x,
                    origin.y + Mth.nextFloat(this.random, -0.3F, 1.2F),
                    origin.z,
                    dir.x() * length,
                    dir.y() * length,
                    dir.z() * length,
                    width,
                    this.color);
            Minecraft.getInstance().particleEngine.add(ray);
        }
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.NO_RENDER;
    }
}
