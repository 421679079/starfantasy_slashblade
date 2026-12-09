package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.entity.SharedBladeVisual;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySlashEffect.class)
public abstract class SlashEffectVisualMixin implements SharedBladeVisual {
    @Unique private static final EntityDataAccessor<Boolean> starFantasy$LIBRARY_VISUAL =
            SynchedEntityData.defineId(EntitySlashEffect.class, EntityDataSerializers.BOOLEAN);

    @Inject(method="defineSynchedData", at=@At("RETURN"))
    private void starFantasy$defineVisual(CallbackInfo ci) {
        ((EntitySlashEffect)(Object)this).getEntityData().define(starFantasy$LIBRARY_VISUAL, false);
    }

    @Override public boolean starFantasy$usesLibraryVisual() {
        return ((EntitySlashEffect)(Object)this).getEntityData().get(starFantasy$LIBRARY_VISUAL);
    }

    @Override public void starFantasy$setLibraryVisual(boolean enabled) {
        ((EntitySlashEffect)(Object)this).getEntityData().set(starFantasy$LIBRARY_VISUAL, enabled);
    }

    @Inject(method="addAdditionalSaveData", at=@At("RETURN"))
    private void starFantasy$saveVisual(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("StarFantasyLibraryVisual", starFantasy$usesLibraryVisual());
    }

    @Inject(method="readAdditionalSaveData", at=@At("RETURN"))
    private void starFantasy$loadVisual(CompoundTag tag, CallbackInfo ci) {
        starFantasy$setLibraryVisual(tag.getBoolean("StarFantasyLibraryVisual"));
    }
}
