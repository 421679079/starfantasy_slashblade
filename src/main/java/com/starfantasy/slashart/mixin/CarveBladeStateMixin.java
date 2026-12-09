package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.specialeffects.CarveMyForms;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.capability.slashblade.SlashBladeState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=SlashBladeState.class,remap=false)
public abstract class CarveBladeStateMixin implements ISlashBladeState {
    @Override public ResourceLocation doChargeAction(LivingEntity user,int elapsed) {
        CarveMyForms.beginArt(user,this);
        boolean success=false;
        try {var combo=ISlashBladeState.super.doChargeAction(user,elapsed);success=true;return combo;}
        finally {CarveMyForms.endArt(user,this,success);}
    }
    @Override public void updateComboSeq(LivingEntity user,ResourceLocation combo) {
        CarveMyForms.beginTransition(user,this);
        boolean success=false;
        try {ISlashBladeState.super.updateComboSeq(user,combo);success=true;}
        finally {CarveMyForms.endTransition(user,this,success);}
    }
    @Inject(method="setComboSeq",at=@At("RETURN"))
    private void starFantasy$carveCommittedCombo(ResourceLocation combo,CallbackInfo ci) {
        CarveMyForms.transitionWritten(this);
    }
}
