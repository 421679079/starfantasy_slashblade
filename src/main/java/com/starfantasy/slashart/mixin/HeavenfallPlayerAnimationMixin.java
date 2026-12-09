package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.registry.CSAComboRegistry;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import java.util.function.Supplier;
import java.util.List;
import java.util.Map;
import mods.flammpfeil.slashblade.compat.playerAnim.VmdAnimation;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "mods.flammpfeil.slashblade.compat.playerAnim.PlayerAnimationOverrider", remap = false)
public abstract class HeavenfallPlayerAnimationMixin {
    @Inject(method = "onBladeAnimationStart", at = @At("HEAD"), cancellable = true)
    private void starFantasy$sakuraBody(mods.flammpfeil.slashblade.event.BladeMotionEvent event, CallbackInfo callback) {
        if (!com.starfantasy.slashart.client.SakuraAnimationMotion.isPart(event.getCombo())) return;
        if (event.getEntity() instanceof net.minecraft.client.player.AbstractClientPlayer player
                && com.starfantasy.slashart.client.SakuraAnimationMotion.isEntry(event.getCombo())) {
            var stack = dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAnimLayer(player);
            stack.removeLayer(0);
            var animation = new VmdAnimation(new ResourceLocation("slashblade", "model/pa/player_motion.vmd"),
                    com.starfantasy.slashart.client.SakuraAnimationMotion.START_FRAME,
                    com.starfantasy.slashart.client.SakuraAnimationMotion.END_FRAME, false);
            animation.bindEntity(player);
            animation.play(Math.max(0L, player.level().getGameTime() - event.getActionTime()));
            stack.addAnimLayer(0, animation);
        }
        callback.cancel();
    }
    @Inject(method = "initAnimations", at = @At("RETURN"))
    private void starFantasy$heavenfallBodyMotions(CallbackInfoReturnable<Map<ResourceLocation, Supplier<IAnimation>>> cir) {
        var playerMotion = new ResourceLocation("slashblade", "model/pa/player_motion.vmd");
        for (var clip : com.starfantasy.slashart.client.SlashArtAnimationMappings.CLIPS) {
            var combo = clip.combo().get();
            cir.getReturnValue().put(clip.combo().getId(), () -> new VmdAnimation(
                    playerMotion, combo.getStartFrame(), clip.endFrame(), false));
        }
        for (var clip : com.starfantasy.slashart.mechanic.CinematicArtMotion.CLIPS)
            cir.getReturnValue().put(clip.id(), () -> new VmdAnimation(playerMotion,
                    clip.startFrame(), clip.endFrame(), false).setBlendLegs(false));
        for (var entry : List.of(CSAComboRegistry.HEAVENFALL_SLASH, CSAComboRegistry.HEAVENFALL_PAUSE,
                CSAComboRegistry.HEAVENFALL_SHEATH)) {
            var combo = entry.get();
            cir.getReturnValue().put(entry.getId(), () -> new VmdAnimation(playerMotion,
                    combo.getStartFrame(), combo.getEndFrame(), false));
        }
        cir.getReturnValue().put(CSAComboRegistry.HEAVENFALL_SUPER.getId(),
                () -> new VmdAnimation(playerMotion, CSAComboRegistry.HEAVENFALL_SUPER.get().getStartFrame(),
                        CSAComboRegistry.HEAVENFALL_SUPER_SHEATH.get().getEndFrame(), false).setBlendLegs(false));
    }
}
