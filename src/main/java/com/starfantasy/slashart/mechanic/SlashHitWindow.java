package com.starfantasy.slashart.mechanic;

import com.starfantasy.slashart.entity.CinematicSlashEntity;
import com.starfantasy.slashart.util.HeldBladeState;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import mods.flammpfeil.slashblade.capability.concentrationrank.CapabilityConcentrationRank;
import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.VectorHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;

public final class SlashHitWindow {
    public final CinematicSlashEntity visual;
    public final double damage;
    public final Consumer<LivingEntity> beforeHit;
    private final Set<Entity> hit = new HashSet<>();
    private int lastAge;

    private SlashHitWindow(CinematicSlashEntity visual, double damage, Consumer<LivingEntity> beforeHit) {
        this.visual = visual; this.damage = damage; this.beforeHit = beforeHit;
    }

    public static SlashHitWindow spawn(LivingEntity owner, float roll, Vec3 offset,
                                       boolean mute, boolean critical, double damage, Integer color) {
        var state = HeldBladeState.resolve(owner);
        if (owner.level().isClientSide || state == null) return null;
        var event = new SlashBladeEvent.DoSlashEvent(owner.getMainHandItem(), state, owner, roll, critical, 0, KnockBacks.cancel);
        if (MinecraftForge.EVENT_BUS.post(event)) return null;
        var visual = new CinematicSlashEntity(owner, event.getRoll(), 1, false, mute, event.isCritical());
        visual.setPos(visual.position()
                .add(VectorHelper.getVectorForRotation(-90, owner.getViewYRot(0)).scale(offset.y))
                .add(VectorHelper.getVectorForRotation(0, owner.getViewYRot(0) + 90).scale(offset.z))
                .add(owner.getLookAngle().scale(offset.z)));
        float rank = owner.getCapability(CapabilityConcentrationRank.RANK_POINT)
                .map(value -> value.getRankLevel(owner.level().getGameTime())).orElse(0F);
        visual.setColor(color != null ? color : IConcentrationRank.ConcentrationRanks.getRankFromLevel(rank).level
                < IConcentrationRank.ConcentrationRanks.C.level ? 0x555555 : state.getColorCode());
        return owner.level().addFreshEntity(visual)
                ? new SlashHitWindow(visual, damage, event.getKnockback().action) : null;
    }

    public boolean finished() { return visual.isRemoved() || visual.tickCount > CinematicSlashEntity.LIFETIME; }
    public boolean poll() {
        int age = visual.tickCount;
        if (finished() || age <= 0 || age % 2 != 0 || age == lastAge) return false;
        lastAge = age;
        return true;
    }
    public boolean firstHit(Entity target) { return hit.add(target); }
}
