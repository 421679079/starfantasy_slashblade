package com.starfantasy.slashart.mechanic;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BearSpinPattern {
    public static final int HITS=8,FIRST_HIT=4,CASCADES=3,CASCADE_INTERVAL=5,SWORD_FADE=20;
    public static final int END=FIRST_HIT+HITS-1+CarvedSwordAnimation.SWORD_FALL_TICKS+SWORD_FADE;
    public static float yaw(float initial,int hit){return initial-hit*45F;}
    public static float runeAlpha(float castAge,int orientation,int hits){
        if(orientation<0||orientation>=2||hits<=orientation||castAge<FIRST_HIT+orientation)return 0;
        int last=orientation+2*((Math.min(hits,HITS)-1-orientation)/2);
        return CarvedSwordAnimation.runeAlpha(castAge-FIRST_HIT-last);
    }
    public static Vec3 corner(double size,float yaw){
        double a=Math.toRadians(yaw),c=Math.cos(a),s=Math.sin(a),d=size*.45;
        return new Vec3(d*(c+s),0,d*(s-c));
    }
    public static float swordAlpha(float age){
        return age<0?0:1-Mth.clamp((age-CarvedSwordAnimation.SWORD_FALL_TICKS)/SWORD_FADE,0,1);
    }
    public static float cascadeHeight(float age,int index){
        float elapsed=age-index*CASCADE_INTERVAL;
        return elapsed<0||elapsed>=CarvedSwordAnimation.CASCADE_FALL_TICKS?-1:2*(1-elapsed/CarvedSwordAnimation.CASCADE_FALL_TICKS);
    }
    private BearSpinPattern(){}
}
