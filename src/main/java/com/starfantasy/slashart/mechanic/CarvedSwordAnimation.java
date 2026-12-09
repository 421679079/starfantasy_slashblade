package com.starfantasy.slashart.mechanic;

import net.minecraft.util.Mth;

public final class CarvedSwordAnimation {
    public static final int BASE_SCALE_TICKS=10, SWORD_FALL_TICKS=3, RUNE_HOLD_TICKS=10, RUNE_FADE_TICKS=10;
    public static final int CASCADE_COUNT=6, CASCADE_INTERVAL=3, CASCADE_FALL_TICKS=6;
    public static float baseScale(float age){return Mth.clamp(age/BASE_SCALE_TICKS,0,1);}
    public static float baseExitScale(float age,float initialScale){return initialScale*(1-baseScale(age));}
    public static float exitAlpha(float age){return 1-Mth.clamp(age/10F,0,1);}
    public static net.minecraft.world.phys.Vec3 recallStep(net.minecraft.world.phys.Vec3 from,net.minecraft.world.phys.Vec3 target,int remaining){return from.lerp(target,1D/Math.max(1,remaining));}
    public static float swordHeight(float age){return 12F*(1-Mth.clamp(age/SWORD_FALL_TICKS,0,1));}
    public static float runeAlpha(float age){return 1-Mth.clamp((age-RUNE_HOLD_TICKS)/RUNE_FADE_TICKS,0,1);}
    public static float cascadeHeight(float age,int index){
        float elapsed=age-index*CASCADE_INTERVAL;
        return elapsed<0||elapsed>=CASCADE_FALL_TICKS?-1:2*(1-elapsed/CASCADE_FALL_TICKS);
    }
    private CarvedSwordAnimation(){}
}
