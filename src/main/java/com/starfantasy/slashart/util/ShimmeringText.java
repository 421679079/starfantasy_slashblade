package com.starfantasy.slashart.util;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.StringDecomposer;
import net.minecraftforge.fml.util.thread.EffectiveSide;

public final class ShimmeringText {
    private ShimmeringText() {}

    public static Component bubbles(Component name) {
        return gradient(name, 0xFFFF98CA, 0xFFFFFFFF, 0xFFABE1FF);
    }

    public static Component banquet(Component name) {
        return gradient(name, 0xFF86BDFF, 0xFFAD80F3, 0xFFFFB6DF);
    }

    public static Component gradient(Component name, int startColor, int endColor, int highlight) {
        if (EffectiveSide.get().isServer()) return name;
        String text = name.getString();
        String visible = text.indexOf('§') >= 0 ? ChatFormatting.stripFormatting(text) : text;
        int lastGlyph = Math.max(1, visible.codePointCount(0, visible.length()) - 1);
        double wave = (Util.getMillis() % 2200L) / 2200.0 * 1.9 - .45;
        var result = Component.empty();
        StringDecomposer.iterateFormatted(text, name.getStyle(), (index, style, codePoint) -> {
            float position = (float)result.getSiblings().size() / lastGlyph;
            int base = FastColor.ARGB32.lerp(position, startColor, endColor);
            float glow = (float)Math.max(0, 1 - Math.abs(position - wave) / .30);
            int color = FastColor.ARGB32.lerp(glow * glow * (3 - 2 * glow), base, highlight);
            result.append(Component.literal(Character.toString(codePoint)).setStyle(style.withColor(color & 0xFFFFFF)));
            return true;
        });
        return result;
    }
}
