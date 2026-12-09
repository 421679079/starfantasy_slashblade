package com.starfantasy.slashart.client;

import com.starfantasy.slashart.registry.CSAComboRegistry;
import java.util.List;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

public final class SlashArtAnimationMappings {
    public record Clip(RegistryObject<ComboState> combo, String ysmName, int sourceStart, int sourceEnd,
                       int bodyEnd) {
        public int endFrame() { return bodyEnd < 0 ? combo.get().getEndFrame() : bodyEnd; }

        public float progress(float elapsedTicks) {
            var state = combo.get();
            float frame = Math.min(endFrame(), state.getStartFrame() + Math.max(0, elapsedTicks) * 1.5F * state.getSpeed());
            return Math.max(0, Math.min(1, (frame - sourceStart) / (sourceEnd - (float)sourceStart)));
        }
    }

    public static final List<Clip> CLIPS = List.of(
            full(CSAComboRegistry.X_DRIVE, "drive_vertical", 1600, 1693),
            full(CSAComboRegistry.X_DRIVE_FINAL, "drive_vertical", 1600, 1693),
            full(CSAComboRegistry.ONE_DRIVE, "drive_vertical", 1600, 1693),
            full(CSAComboRegistry.X_DRIVE_EX_COMBO_B, "combo_b1", 700, 787));

    public static Clip clip(ResourceLocation id) {
        for (var clip : CLIPS) if (clip.combo().getId().equals(id)) return clip;
        return null;
    }

    private static Clip full(RegistryObject<ComboState> combo, String name, int start, int end) {
        return new Clip(combo, "slashblade:" + name, start, end, end);
    }
    private SlashArtAnimationMappings() {}
}
