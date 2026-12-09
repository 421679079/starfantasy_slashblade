package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.art.CircleSlashArt;
import mods.flammpfeil.slashblade.slasharts.CircleSlash;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={CircleSlash.class})
public abstract class CircleSlashMixin {
    @Inject(method={"doCircleSlashAttack"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private static void starFantasy$replaceVanillaCircleSlashAttack(LivingEntity user, float yawOffset, CallbackInfo ci) {
        if (CircleSlashArt.shouldReplaceVanillaCircleSlash(user)) {
            ci.cancel();
        }
    }
}
