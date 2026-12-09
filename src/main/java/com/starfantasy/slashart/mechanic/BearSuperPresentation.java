package com.starfantasy.slashart.mechanic;

public final class BearSuperPresentation {
    public static final double DOWNSTROKE_SECONDS=3.34;
    public static final int BLEND=5,DOWNSTROKE=(int)Math.ceil(DOWNSTROKE_SECONDS*20),RETURN_END=DOWNSTROKE+BLEND;
    public static final int POSE_END=com.starfantasy.slashart.art.BearTheirNames.RELEASE;
    public static double smooth(double value){double t=Math.max(0,Math.min(1,value));return t*t*(3-2*t);}
    public static double cameraDistance(double age,double original){
        if(age<BLEND)return original+(14-original)*smooth(age/BLEND);
        return 14+(original-14)*smooth((age-DOWNSTROKE)/BLEND);
    }
    private BearSuperPresentation(){}
}
