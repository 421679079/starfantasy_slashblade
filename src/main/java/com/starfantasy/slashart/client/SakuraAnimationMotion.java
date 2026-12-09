package com.starfantasy.slashart.client;

import com.starfantasy.slashart.art.SakuraEndArt;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import java.util.Map;
import java.util.WeakHashMap;
import mods.flammpfeil.slashblade.event.BladeMotionEvent;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class SakuraAnimationMotion {
    public static final String YSM_NAME = "slashblade:combo_a3";
    public static final int START_FRAME = 200, END_FRAME = 306;
    private static final Map<LivingEntity, Motion> ACTIVE = new WeakHashMap<>();
    public record Motion(ResourceLocation art, int slot, long started) {}

    public static boolean isPart(ResourceLocation combo) {
        if (!"star_fantasy".equals(combo.getNamespace())) return false;
        String path = combo.getPath();
        return path.startsWith("sakura_start_stage_") || path.startsWith("sakura_end_stage_")
                || path.startsWith("sakura_end_ex_stage_") || path.startsWith("sakura_end_super_stage_")
                || CSAComboRegistry.SAKURA_END_FINAL.getId().equals(combo);
    }
    public static boolean isEntry(ResourceLocation combo) {
        return CSAComboRegistry.SAKURA_START_STAGE_1.getId().equals(combo)
                || CSAComboRegistry.SAKURA_END_STAGE_1.getId().equals(combo)
                || CSAComboRegistry.SAKURA_END_EX_STAGE_1.getId().equals(combo)
                || CSAComboRegistry.SAKURA_END_FINAL.getId().equals(combo);
    }
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMotion(BladeMotionEvent event) {
        LivingEntity user = event.getEntity();
        if (!user.level().isClientSide()) return;
        if (isPart(event.getCombo())) {
            if (isEntry(event.getCombo())) {
                var art = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getSlashArtsKey()).orElse(null);
                ACTIVE.put(user, new Motion(art, selectedSlot(user), event.getActionTime()));
            }
        } else if (!"none".equals(event.getCombo().getPath())) {
            ACTIVE.remove(user);
        }
    }
    public static Motion current(LivingEntity user) {
        var motion = ACTIVE.get(user);
        var art = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getSlashArtsKey()).orElse(null);
        if (motion != null && (!user.isAlive() || selectedSlot(user) != motion.slot()
                || !SakuraEndArt.isSakuraArt(art) || !art.equals(motion.art())
                || user.level().getGameTime() - motion.started() >= 200)) {
            ACTIVE.remove(user); return null;
        }
        return motion;
    }
    public static void finish(LivingEntity user) { ACTIVE.remove(user); }
    private static int selectedSlot(LivingEntity user) { return user instanceof Player player ? player.getInventory().selected : -1; }
    private SakuraAnimationMotion() {}
}
