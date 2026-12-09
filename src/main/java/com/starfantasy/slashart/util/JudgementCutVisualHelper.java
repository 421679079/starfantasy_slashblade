package com.starfantasy.slashart.util;

public final class JudgementCutVisualHelper {
    private static final double SUPER_VISUAL_Y_OFFSET_RANGE_BASE = 2.0;

    private JudgementCutVisualHelper() {
    }

    public static double superVisualYOffset(double range) {
        return Math.max(0.0, range - SUPER_VISUAL_Y_OFFSET_RANGE_BASE);
    }
}
