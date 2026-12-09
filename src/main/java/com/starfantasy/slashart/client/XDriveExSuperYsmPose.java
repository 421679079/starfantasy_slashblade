package com.starfantasy.slashart.client;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.entity.Entity;

public final class XDriveExSuperYsmPose {
    private static Access access;
    private static boolean unavailable;
    public static void align(Object context){
        if(unavailable||!XDriveExSuperPose.hasVisuals()&&!BearSuperClient.hasVisuals())return;
        try{
            if(access==null)access=new Access(context.getClass());
            Object model=access.model.invoke(context);
            if(!(access.entity.invoke(model) instanceof Entity entity))return;
            float partial=((Number)access.partial.invoke(context)).floatValue();
            var angle=XDriveExSuperPose.lockedYaw(entity,partial);if(angle==null)return;
            Object state=access.state.invoke(context);
            access.body.setFloat(state,angle);
            for(Field field:access.look)field.setFloat(state,0);
        }catch(ReflectiveOperationException|RuntimeException error){
            unavailable=true;
            StarFantasySlashArtMod.LOGGER.warn("Cannot align X Drive's YSM render context",error);
        }
    }
    private static final class Access {
        final Method model,entity,partial,state;
        final Field body;
        final Field[] look;
        Access(Class<?> context)throws ReflectiveOperationException{
            model=context.getMethod("o0OOooo0o0OO00OoOOOo0o0O");
            entity=model.getReturnType().getMethod("OO00OOOOo0Ooo0oo0o0Oo0OO");
            partial=context.getMethod("oo0OoO00oOoo000O0000o0oo");
            state=context.getMethod("O0OooOo0oOOoOoOoOooO000o");
            Class<?> fields=state.getReturnType();
            body=fields.getField("oooooooOOoOOoO00OooOo00O");
            look=new Field[]{fields.getField("oOOOo0OOO0ooooo0O00OO0o0"),fields.getField("O00OOOooOoooOoo0o0o0oO0O"),
                    fields.getField("Ooooo0oooO0oooOOOoO0000O"),fields.getField("OOOOo0O0oO0OOo0O0O0Oo0O0")};
        }
    }
    private XDriveExSuperYsmPose(){}
}
