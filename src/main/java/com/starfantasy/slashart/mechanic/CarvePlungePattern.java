package com.starfantasy.slashart.mechanic;

import net.minecraft.world.phys.Vec3;

public final class CarvePlungePattern {
    public static Vec3 center(Vec3 feet,float yaw,double size){double a=Math.toRadians(yaw);return feet.add(-Math.sin(a)*size*.5,0,Math.cos(a)*size*.5);}
    public static float squareYaw(float yaw){return yaw+45;}
    public static double squareSide(double size){return size;}
    private CarvePlungePattern(){}
}
