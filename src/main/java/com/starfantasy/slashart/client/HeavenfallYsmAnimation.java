package com.starfantasy.slashart.client;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.art.HeavenfallArt;
import com.starfantasy.slashart.art.HeavenfallSuperArt;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.world.entity.LivingEntity;

public final class HeavenfallYsmAnimation {
    private static volatile Access access;
    private static volatile boolean unavailable;
    private static final java.util.Map<Object, String> MOTIONS = new java.util.WeakHashMap<>();
    private static final java.util.Map<Object, MappedFrame> MAPPED_FRAMES = new java.util.WeakHashMap<>();
    private record MappedFrame(String name, float progress, float now, float absoluteTicks) {}

    public static float mappedTrackFrame(Object track, float original) {
        var frame = MAPPED_FRAMES.get(track);
        if (frame == null || unavailable || access == null) return original;
        try {
            Object clip = access.clip.get(track);
            if (clip == null || !frame.name().equals(access.clipName.get(clip))) return original;
            float duration = access.duration.getFloat(clip);
            float playback = Math.min(frame.absoluteTicks() >= 0 ? frame.absoluteTicks() : duration * frame.progress(), Math.max(0, duration - .01F));
            access.started.setFloat(track, frame.now() - playback);
            access.trackState.set(track, access.playingState);
            return playback;
        } catch (ReflectiveOperationException | RuntimeException error) {
            unavailable = true;
            StarFantasySlashArtMod.LOGGER.warn("Cannot seek the mapped YSM SlashBlade track", error);
            return original;
        }
    }
    public static String replaceMotion(Object context) {
        if (unavailable) return null;
        try {
            Object controller = context.getClass().getMethod("o0OOO0o0o0OOo000oO00o00O").invoke(context);
            if (controller == null) return null;
            if (access == null) access = new Access(controller.getClass(), context.getClass());
            Object model = access.model.invoke(context);
            if (!(access.entity.invoke(model) instanceof LivingEntity user)) return null;
            var state = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
            var sakura = SakuraAnimationMotion.current(user);
            if (sakura != null) {
                Object clip = access.clip.get(access.track.get(controller));
                float age = user.level().getGameTime() - sakura.started() + ((Number)access.partial.invoke(context)).floatValue();
                if (clip != null && SakuraAnimationMotion.YSM_NAME.equals(access.clipName.get(clip))
                        && age >= access.duration.getFloat(clip)) {
                    SakuraAnimationMotion.finish(user); sakura = null;
                }
            }
            var cinematic = state == null ? null : com.starfantasy.slashart.mechanic.CinematicArtMotion.clip(state.getComboSeq());
            var mapped = state == null ? null : SlashArtAnimationMappings.clip(state.getComboSeq());
            boolean voidCast = state != null && HeavenfallSuperArt.isVoidCombo(state.getComboSeq());
            if (cinematic == null && mapped == null && !voidCast && sakura == null) {
                if (MOTIONS.remove(controller) != null) access.reset.invoke(access.track.get(controller));
                return null;
            }
            long start = state.getLastActionTime();
            if (CSAComboRegistry.HEAVENFALL_SUPER_SHEATH.getId().equals(state.getComboSeq())
                    && MOTIONS.getOrDefault(controller, "").startsWith(user.getUUID() + ":void:")) return null;
            String key = user.getUUID() + ":" + (sakura != null ? "sakura" : voidCast ? "void" : state.getComboSeq()) + ":" + (sakura != null ? sakura.started() : start);
            if (!key.equals(MOTIONS.put(controller, key))) access.reset.invoke(access.track.get(controller));
            return sakura != null ? SakuraAnimationMotion.YSM_NAME : null;
        } catch (ReflectiveOperationException | RuntimeException error) {
            unavailable = true;
            StarFantasySlashArtMod.LOGGER.warn("Cannot replace the selected SlashBlade motion in this YSM animation API", error);
        }
        return null;
    }
    public static void align(Object controller, Object context) {
        if (unavailable) return;
        try {
            if (access == null) access = new Access(controller.getClass(), context.getClass());
            Object track = access.track.get(controller);
            MAPPED_FRAMES.remove(track);
            Object model = access.model.invoke(context);
            if (!(access.entity.invoke(model) instanceof LivingEntity user)) return;
            var state = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
            if (state == null) return;
            var cinematic = com.starfantasy.slashart.mechanic.CinematicArtMotion.clip(state.getComboSeq());
            var mapped = SlashArtAnimationMappings.clip(state.getComboSeq());
            var sakura = SakuraAnimationMotion.current(user);
            if (cinematic == null && mapped == null && sakura == null && !HeavenfallArt.isCombo(state.getComboSeq()) && !HeavenfallSuperArt.isCombo(state.getComboSeq())) return;
            boolean superCast = HeavenfallSuperArt.isVoidCombo(state.getComboSeq());
            boolean sheath = CSAComboRegistry.HEAVENFALL_SUPER_SHEATH.getId().equals(state.getComboSeq());
            String clipName = sakura != null ? SakuraAnimationMotion.YSM_NAME : cinematic != null ? cinematic.ysmName() : mapped != null ? mapped.ysmName() : superCast ? "slashblade:void_slash" : "slashblade:circle_slash";
            ComboState combo = ComboStateRegistry.REGISTRY.get().getValue(state.getComboSeq());
            float partial = ((Number)access.partial.invoke(context)).floatValue();
            float now = access.contextTime.getFloat(context);
            float elapsed = user.level().getGameTime() - state.getLastActionTime() + partial;
            if (sakura != null) {
                float age = user.level().getGameTime() - sakura.started() + partial;
                MAPPED_FRAMES.put(track, new MappedFrame(clipName, 0, now, Math.max(0, age)));
                return;
            }
            if (mapped != null) {
                MAPPED_FRAMES.put(track, new MappedFrame(clipName, mapped.progress(elapsed), now, -1));
                return;
            }
            Object clip = access.clip.get(track);
            if (clip == null || !clipName.equals(access.clipName.get(clip))) return;
            float duration = access.duration.getFloat(clip);
            if (duration <= 0) return;
            float playback;
            if (cinematic != null) {
                playback = duration * Math.max(0, Math.min(1, cinematic.bodyProgress(elapsed)));
            } else if (superCast) {
                float precedingTicks = sheath ? (float)Math.ceil(CSAComboRegistry.HEAVENFALL_SUPER.get().getTimeoutMS() / 50D) : 0;
                float progress = Math.max(0, Math.min(1, (elapsed + precedingTicks) / HeavenfallSuperArt.VOID_MOTION_TICKS));
                playback = duration * progress;
            } else {
                float frame = combo.getStartFrame() + elapsed * 1.5F;
                float progress = Math.max(0, Math.min(1, (frame - 725) / 62F));
                playback = duration * progress;
            }
            access.started.setFloat(track, now - Math.min(playback, Math.max(0, duration - .01F)));
        } catch (ReflectiveOperationException | RuntimeException error) {
            unavailable = true;
            StarFantasySlashArtMod.LOGGER.warn("Cannot align the mapped SlashBlade motion with this YSM animation API", error);
        }
    }
    private static final class Access {
        final Method model, entity, partial, reset;
        final Field track, clip, clipName, duration, started, contextTime, trackState;
        final Object playingState;
        Access(Class<?> controller, Class<?> context) throws ReflectiveOperationException {
            model = context.getMethod("o0OOooo0o0OO00OoOOOo0o0O");
            entity = model.getReturnType().getMethod("OO00OOOOo0Ooo0oo0o0Oo0OO");
            partial = context.getMethod("oo0OoO00oOoo000O0000o0oo");
            contextTime = context.getField("Oo0Oo0o00O00Oo0OOoOOoooo");
            track = field(controller, "O00OOOooOoooOoo0o0o0oO0O");
            reset = track.getType().getMethod("o0OOO0o0o0OOo000oO00o00O");
            clip = field(track.getType(), "OOOo0OOOoOO0O00Oo00ooOOO");
            started = field(track.getType(), "oooooooOOoOOoO00OooOo00O");
            trackState = field(track.getType(), "oo0OoO00oOoo000O0000o0oo");
            playingState = trackState.getType().getField("O00OOOooOoooOoo0o0o0oO0O").get(null);
            clipName = clip.getType().getField("Oo0Oo0o00O00Oo0OOoOOoooo");
            duration = clip.getType().getField("o0OOooo0o0OO00OoOOOo0o0O");
        }
        private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
            Field field = owner.getDeclaredField(name); field.setAccessible(true); return field;
        }
    }
    private HeavenfallYsmAnimation() {}
}
