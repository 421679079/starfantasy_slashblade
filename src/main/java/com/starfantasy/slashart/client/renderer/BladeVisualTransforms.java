package com.starfantasy.slashart.client.renderer;

import com.starfantasy.library.vfx.client.blade.DriveRibbonGeometry;
import com.starfantasy.library.vfx.client.blade.PhantomSwordGeometry;
import org.joml.Matrix4f;

public final class BladeVisualTransforms {
    private static final float SLASH_MESH_PHASE = 112.5F;
    private BladeVisualTransforms() {}

    public static void slash(Matrix4f pose, float yaw, float pitch, float roll,
                             float offset, float progress, float baseSize) {
        pose.rotateY((float)Math.toRadians(-yaw)).rotateX((float)Math.toRadians(-pitch))
                .rotateZ((float)Math.toRadians(roll)).rotateY((float)Math.toRadians(offset + SLASH_MESH_PHASE - 135.0F * progress))
                .scale(baseSize, 1.0F, baseSize);
    }

    public static void drive(Matrix4f pose, float yaw, float pitch, float roll, float scale, boolean stretched) {
        if (stretched) DriveRibbonGeometry.applyGiantTransform(pose, yaw, pitch, roll, scale);
        else {
            DriveRibbonGeometry.applyTransform(pose, yaw, pitch, roll, 1.0F);
            pose.scale(scale);
        }
    }

    public static void sword(Matrix4f pose, float yaw, float pitch, float roll, float scale,
                             boolean attached, float targetYaw, float offsetYaw) {
        float renderYaw = attached ? 180.0F - targetYaw - offsetYaw : yaw;
        PhantomSwordGeometry.applyTransform(pose, renderYaw, pitch, roll, scale);
        if (attached) pose.translate(0, 0, -0.75F);
    }
}
