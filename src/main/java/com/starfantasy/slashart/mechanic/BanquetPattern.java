package com.starfantasy.slashart.mechanic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BanquetPattern {
    public static final double RADIUS=7;
    public static final double MAX_TRIGGER_DISTANCE = RADIUS * 3;
    public static final int LIFETIME=26;
    public static final float CLAW_SCALE=1.5F;
    public static final double CLAW_FORWARD=2, CLAW_HEIGHT=1.9;
    private BanquetPattern() {}
    public static int hitDelay(int mode){return mode==3?8:5;}
    public static float damageScale(int mode){return mode==3?1.5F:1F;}
    public static double pullMinDistance(int mode){return mode==3?3:2;}
    public static double pullMaxDistance(int mode){return mode==3?6:5;}
    public static Vec3 forward(float yaw){return Vec3.directionFromRotation(0,yaw);}
    public static Vec3 pullPoint(Vec3 origin,float yaw,int mode,Vec3 target){
        Vec3 direction=forward(yaw+(mode==1?-30:mode==2?30:0));
        double distance=Mth.clamp(target.subtract(origin).dot(direction),pullMinDistance(mode),pullMaxDistance(mode));
        return origin.add(direction.scale(distance));
    }
    public static boolean intersectsSector(AABB box,Vec3 origin,float yaw){
        Vec3 forward=forward(yaw);
        List<Vec3> rectangle=List.of(new Vec3(box.minX,0,box.minZ),new Vec3(box.maxX,0,box.minZ),
                new Vec3(box.maxX,0,box.maxZ),new Vec3(box.minX,0,box.maxZ));
        var clipped=new ArrayList<Vec3>(5);
        for(int i=0;i<4;i++){
            Vec3 a=rectangle.get(i),b=rectangle.get((i+1)%4);
            double da=(a.x-origin.x)*forward.x+(a.z-origin.z)*forward.z;
            double db=(b.x-origin.x)*forward.x+(b.z-origin.z)*forward.z;
            if(da>=0)clipped.add(a);
            if((da<0)!=(db<0))clipped.add(a.lerp(b,da/(da-db)));
        }
        if(clipped.isEmpty())return false;
        if(origin.x>=box.minX&&origin.x<=box.maxX&&origin.z>=box.minZ&&origin.z<=box.maxZ)return true;
        for(int i=0;i<clipped.size();i++){
            Vec3 a=clipped.get(i),b=clipped.get((i+1)%clipped.size()),edge=b.subtract(a);
            Vec3 relative=new Vec3(origin.x-a.x,0,origin.z-a.z);
            double t=edge.lengthSqr()<1e-12?0:Mth.clamp(relative.dot(edge)/edge.lengthSqr(),0,1);
            Vec3 nearest=a.add(edge.scale(t));
            if(Math.pow(nearest.x-origin.x,2)+Math.pow(nearest.z-origin.z,2)<=RADIUS*RADIUS+1e-7)return true;
        }
        return false;
    }
}
