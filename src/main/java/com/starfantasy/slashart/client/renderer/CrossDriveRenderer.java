package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.blade.DriveRibbonMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class CrossDriveRenderer<T extends CrossDriveEntity>
extends EntityRenderer<T> {
    private final DriveRibbonMeshRenderer libraryMesh = new DriveRibbonMeshRenderer();
    private static final float TAU = (float)(Math.PI * 2.0D);
    private static final ResourceLocation VANILLA_DRIVE_TEXTURE = SlashBlade.prefix((String)"model/util/ss.png");
    private static final ResourceLocation VANILLA_DRIVE_MODEL = SlashBlade.prefix((String)"model/util/drive.obj");
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation("star_fantasy_library", "textures/particle/high_rank_star.png");
    private static final float SCALED_DRIVE_SCALE_X = 7.7698808F;
    private static final float SCALED_DRIVE_SCALE_Y = 1.6899694F;
    private static final float SCALED_DRIVE_SCALE_Z = 2.8344491F;
    private static final int[] RING_SPAWN_TICKS = new int[]{0, 2, 4, 6, 8, 10, 12, 14, 16, 18};
    private static final int RING_EXPAND_TICKS = 30;
    private static final int RING_FADE_START_TICK = 25;
    private static final int RING_FADE_END_TICK = 30;
    private static final int RING_PARTICLE_COUNT = 30;
    private static final double RING_START_RADIUS = 1.2D;
    private static final double RING_MAX_RADIUS = 5.0D;
    private static final float RING_PARTICLE_SIZE = 0.5F;

    public CrossDriveRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public ResourceLocation getTextureLocation(T entity) {
        return entity.starFantasy$usesLibraryVisual() ? DriveRibbonMeshRenderer.TEXTURE : CrossDriveRenderer.getTexture(entity);
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.starFantasy$usesLibraryVisual()) {
            renderLibraryDrive(entity, partialTicks, poseStack, buffer);
            CrossDriveRenderer.renderReleaseRings(entity, partialTicks, poseStack, buffer);
            return;
        }
        ResourceLocation modelLocation = CrossDriveRenderer.getModel(entity);
        ResourceLocation textureLocation = CrossDriveRenderer.getTexture(entity);
        WavefrontObject model = BladeModelManager.getInstance().getModel(modelLocation);
        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix((PoseStack)poseStack);){
            float lifetime = entity.getLifetime();
            double remaining = Math.min(lifetime, Math.max(0.0f, lifetime - (float)((CrossDriveEntity)((Object)entity)).tickCount));
            double alphaCurve = lifetime <= 0.0f ? 0.0 : remaining / (double)lifetime;
            alphaCurve = Math.max(0.0, -Math.pow(alphaCurve - 1.0, 4.0) + 0.75);
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp((float)partialTicks, (float)((CrossDriveEntity)((Object)entity)).yRotO, (float)entity.getYRot()) - 90.0f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp((float)partialTicks, (float)((CrossDriveEntity)((Object)entity)).xRotO, (float)entity.getXRot())));
            poseStack.mulPose(Axis.XP.rotationDegrees(entity.getRotationRoll()));
            float scale = 0.015f * ((CrossDriveEntity)((Object)entity)).getVisualScale();
            poseStack.scale(scale, scale, scale);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0f));
            if (entity.getBladeVariant() == CrossDriveEntity.BladeVariant.SCALED_DRIVE) {
                poseStack.scale(SCALED_DRIVE_SCALE_X, SCALED_DRIVE_SCALE_Y, SCALED_DRIVE_SCALE_Z);
            }
            int color = entity.getColor() & 0xFFFFFF;
            int alpha = (0xFF & (int)(255.0 * alphaCurve)) << 24;
            BladeRenderState.setCol((int)(color | alpha));
            BladeRenderState.renderOverridedLuminous((ItemStack)ItemStack.EMPTY, (WavefrontObject)model, (String)"base", (ResourceLocation)textureLocation, (PoseStack)poseStack, (MultiBufferSource)buffer, (int)packedLight);
        }
        CrossDriveRenderer.renderReleaseRings(entity, partialTicks, poseStack, buffer);
    }

    private void renderLibraryDrive(T entity, float partialTick, PoseStack poses, MultiBufferSource buffers) {
        float age = entity.tickCount + partialTick;
        boolean near = entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) < 1024;
        boolean moving = entity.getDeltaMovement().lengthSqr() > 0.0004D;
        float wakeAge = entity.ringsActive() ? Math.max(0, age - entity.getRingLaunchTick()) : age;
        poses.pushPose();
        BladeVisualTransforms.drive(poses.last().pose(), Mth.lerp(partialTick, entity.yRotO, entity.getYRot()),
                Mth.lerp(partialTick, entity.xRotO, entity.getXRot()), entity.getRotationRoll(),
                entity.getVisualScale(), entity.getBladeVariant() == CrossDriveEntity.BladeVariant.SCALED_DRIVE);
        boolean visualOnly = entity.isVisualOnly();
        RenderType material = visualOnly ? JudgementCutEffectRenderTypes.particle(DriveRibbonMeshRenderer.TEXTURE)
                : SwordEffectRenderTypes.slashRibbon(DriveRibbonMeshRenderer.TEXTURE);
        if (visualOnly) {
            libraryMesh.renderWithProvidedMaterial(buffers.getBuffer(material), poses.last().pose(),
                    entity.getColor(), near, age, entity.getLifetime(), (entity.getId() * 0.618034F) % 1,
                    .45F, moving ? .4F : 0F, wakeAge);
        } else {
            libraryMesh.render(buffers.getBuffer(material), poses.last().pose(),
                    entity.getColor(), near, age, entity.getLifetime(), (entity.getId() * 0.618034F) % 1,
                    1F, moving ? 1F : 0F, wakeAge);
        }
        poses.popPose();
    }

    private static void renderReleaseRings(CrossDriveEntity entity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {
        if (!entity.ringsActive()) {
            return;
        }
        float age = (float)entity.tickCount + partialTicks;
        float releaseAge = age - (float)entity.getRingLaunchTick();
        int fadeEndTick = RING_FADE_END_TICK;
        if (releaseAge < 0.0F || releaseAge > (float)(fadeEndTick + 8)) {
            return;
        }
        Vec3 motion = entity.getDeltaMovement();
        Vec3 dir = motion.lengthSqr() < 1.0E-6D ? Vec3.directionFromRotation(0.0F, entity.getYRot()) : motion.normalize();
        Vec3 right = CrossDriveRenderer.perpendicularRight(dir);
        Vec3 up = right.cross(dir);
        if (up.lengthSqr() < 1.0E-6D) {
            up = new Vec3(0.0D, 1.0D, 0.0D);
        } else {
            up = up.normalize();
        }
        Vec3 origin = entity.getRingOrigin();
        Vec3 base = origin.subtract(entity.getPosition(partialTicks));
        int color = entity.getColor() & 0xFFFFFF;
        Vec3 cameraLocal = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(entity.getPosition(partialTicks));
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(GLOW_TEXTURE));
        com.starfantasy.slashart.config.AddonConfig.XDriveFinalSuperTuning tuning = com.starfantasy.slashart.config.AddonConfig.xDriveFinalSuper();
        for (int spawnTick : RING_SPAWN_TICKS) {
            float ringAge = releaseAge - (float)spawnTick;
            if (ringAge < 0.0F || ringAge > (float)fadeEndTick) {
                continue;
            }
            float moveProgress = CrossDriveRenderer.easeOutCubic(Mth.clamp(ringAge / (float)RING_EXPAND_TICKS, 0.0F, 1.0F));
            float fade = ringAge <= (float)RING_FADE_START_TICK
                    ? 1.0F
                    : 1.0F - Mth.clamp((ringAge - (float)RING_FADE_START_TICK) / (float)(RING_FADE_END_TICK - RING_FADE_START_TICK), 0.0F, 1.0F);
            float ringRadius = (float)Mth.lerp(moveProgress, RING_START_RADIUS, RING_MAX_RADIUS);
            float alpha = fade;
            if (alpha <= 0.01F || ringRadius <= 0.01F) {
                continue;
            }
            Vec3 ringCenter = base.add(dir.scale(CrossDriveRenderer.travelDistance(spawnTick, tuning)));
            float angleOffset = (float)Math.toRadians((double)((entity.getId() * 137 + spawnTick * 47) % 360));
            for (int i = 0; i < RING_PARTICLE_COUNT; ++i) {
                float angle = TAU * (float)i / (float)RING_PARTICLE_COUNT + angleOffset;
                Vec3 radial = right.scale((double)Mth.cos(angle)).add(up.scale((double)Mth.sin(angle)));
                Vec3 point = ringCenter.add(radial.scale((double)ringRadius));
                float particleRotation = (float)((entity.getId() * 137 + spawnTick * 47 + i * 67) % 360);
                CrossDriveRenderer.renderGlowParticleFacingCamera(consumer, pose, point, cameraLocal, RING_PARTICLE_SIZE * fade, color, alpha, particleRotation);
            }
        }
    }

    private static double travelDistance(int tick, com.starfantasy.slashart.config.AddonConfig.XDriveFinalSuperTuning tuning) {
        double v0 = tuning.bladeSpeed();
        int decelTicks = Math.max(1, tuning.bladeDecelTicks());
        double decel = v0 / (double)decelTicks;
        double t = Math.min(tick, decelTicks);
        double distance = v0 * t - 0.5D * decel * t * t;
        if (tick > decelTicks) {
            distance += 0.01D * (double)(tick - decelTicks);
        }
        return distance;
    }

    private static void renderGlowParticleFacingCamera(VertexConsumer consumer, PoseStack.Pose pose, Vec3 center,
                                                       Vec3 cameraLocal, float size, int color, float alpha, float rotationDegrees) {
        if (size <= 0.01F || alpha <= 0.01F) {
            return;
        }
        Vec3 toCamera = cameraLocal.subtract(center);
        if (toCamera.lengthSqr() < 1.0E-6D) {
            toCamera = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            toCamera = toCamera.normalize();
        }
        Vec3 worldUp = Math.abs(toCamera.y) > 0.96D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = worldUp.cross(toCamera);
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        Vec3 up = toCamera.cross(right).normalize();
        Vec3 a = right.scale((double)(size * 0.5F));
        Vec3 b = up.scale((double)(size * 0.5F));
        double rad = Math.toRadians((double)rotationDegrees);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        Vec3 ra = a.scale(cos).add(b.scale(sin));
        Vec3 rb = a.scale(-sin).add(b.scale(cos));
        CrossDriveRenderer.putTexturedVertex(consumer, pose, center.subtract(ra).subtract(rb), 0.0F, 1.0F, color, alpha, toCamera);
        CrossDriveRenderer.putTexturedVertex(consumer, pose, center.add(ra).subtract(rb), 1.0F, 1.0F, color, alpha, toCamera);
        CrossDriveRenderer.putTexturedVertex(consumer, pose, center.add(ra).add(rb), 1.0F, 0.0F, color, alpha, toCamera);
        CrossDriveRenderer.putTexturedVertex(consumer, pose, center.subtract(ra).add(rb), 0.0F, 0.0F, color, alpha, toCamera);
    }

    private static void putTexturedVertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 position,
                                          float u, float v, int color, float alpha, Vec3 normal) {
        CrossDriveRenderer.putTexturedVertex(consumer, pose, (float)position.x, (float)position.y, (float)position.z, u, v,
                color, alpha, (float)normal.x, (float)normal.y, (float)normal.z);
    }

    private static void putTexturedVertex(VertexConsumer consumer, PoseStack.Pose pose,
                                          float x, float y, float z, float u, float v, int color, float alpha,
                                          float nx, float ny, float nz) {
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        consumer.vertex(matrix, x, y, z)
                .color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, Mth.clamp((int)(alpha * 255.0F), 0, 255))
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(normal, nx, ny, nz)
                .endVertex();
    }

    private static Vec3 perpendicularRight(Vec3 direction) {
        Vec3 up = Math.abs(direction.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = direction.cross(up);
        return right.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
    }

    private static float easeOutCubic(float progress) {
        float inverse = 1.0F - Mth.clamp(progress, 0.0F, 1.0F);
        return 1.0F - inverse * inverse * inverse;
    }

    private static ResourceLocation getModel(CrossDriveEntity entity) {
        return switch (entity.getBladeVariant()) {
            case VANILLA_DRIVE -> VANILLA_DRIVE_MODEL;
            case SCALED_DRIVE -> VANILLA_DRIVE_MODEL;
        };
    }

    private static ResourceLocation getTexture(CrossDriveEntity entity) {
        return switch (entity.getBladeVariant()) {
            case VANILLA_DRIVE -> VANILLA_DRIVE_TEXTURE;
            case SCALED_DRIVE -> VANILLA_DRIVE_TEXTURE;
        };
    }
}
