package com.starfantasy.slashart.config;

import com.starfantasy.library.vfx.StarFantasyScreenEffects;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLPaths;

public final class ClientConfig {
    public static final String PATH = "starfantasy_slashblade/client.toml";
    public static final ForgeConfigSpec SPEC;
    private record Preferences(boolean chromatic, boolean impactFlash, boolean screenShake, boolean cameraMotion) {}
    private static Preferences current = new Preferences(true, true, true, true);
    private static long nextCheck;
    private static FileTime lastModified;
    private static long lastSize = -1;

    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("screen_effects");
        builder.comment("是否开启色散效果").define("chromatic", true);
        builder.comment("是否开启黑白闪效果").define("impact_flash", true);
        builder.comment("是否开启震屏效果").define("screen_shake", true);
        builder.comment("是否开启运镜（超SA镜头拉远；不影响角色朝向锁定）").define("camera_motion", true);
        builder.pop();
        SPEC = builder.build();
    }

    public static boolean screenShake() { return preferences().screenShake(); }
    public static boolean cameraMotion() { return preferences().cameraMotion(); }
    public static boolean allowsScreenEffect(int kind) {
        return switch (kind) {
            case StarFantasyScreenEffects.CHROMATIC -> preferences().chromatic();
            case StarFantasyScreenEffects.IMPACT -> preferences().impactFlash();
            default -> true;
        };
    }

    private static synchronized Preferences preferences() {
        long now = System.nanoTime();
        if (now < nextCheck) return current;
        nextCheck = now + 250_000_000L;
        var path = FMLPaths.CONFIGDIR.get().resolve(PATH);
        try {
            var attributes = Files.readAttributes(path, BasicFileAttributes.class);
            if (attributes.lastModifiedTime().equals(lastModified) && attributes.size() == lastSize) return current;
            try (var file = CommentedFileConfig.builder(path).sync().build()) {
                file.load();
                Object chromatic = file.get("screen_effects.chromatic");
                Object flash = file.get("screen_effects.impact_flash");
                Object shake = file.get("screen_effects.screen_shake");
                Object camera = file.get("screen_effects.camera_motion");
                if (camera == null) camera = true;
                if (!(chromatic instanceof Boolean) || !(flash instanceof Boolean) || !(shake instanceof Boolean) || !(camera instanceof Boolean))
                    throw new IllegalArgumentException("Screen effect preferences must be booleans");
                current = new Preferences((Boolean)chromatic, (Boolean)flash, (Boolean)shake, (Boolean)camera);
            }
            lastModified = attributes.lastModifiedTime(); lastSize = attributes.size();
        } catch (Exception error) {
            nextCheck = now + 1_000_000_000L;
            StarFantasySlashArtMod.LOGGER.debug("Could not reload client screen preferences; retaining previous values", error);
        }
        return current;
    }
    private ClientConfig() {}
}
