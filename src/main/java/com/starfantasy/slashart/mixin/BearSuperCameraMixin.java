package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.client.BearSuperClient;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class BearSuperCameraMixin {
    @Unique private float starFantasy$partial;
    @Inject(method="setup",at=@At("HEAD"))
    private void starFantasy$frame(BlockGetter level,Entity entity,boolean detached,boolean mirrored,float partial,CallbackInfo callback){starFantasy$partial=partial;}
    @ModifyArg(method="setup",at=@At(value="INVOKE",target="Lnet/minecraft/client/Camera;getMaxZoom(D)D"),index=0)
    private double starFantasy$distance(double original){return BearSuperClient.cameraDistance(original,starFantasy$partial);}
}
