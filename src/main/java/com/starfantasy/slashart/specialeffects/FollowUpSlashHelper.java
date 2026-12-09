package com.starfantasy.slashart.specialeffects;

import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.concentrationrank.ConcentrationRankCapabilityProvider;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.VectorHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class FollowUpSlashHelper {
    private FollowUpSlashHelper() {
    }

    public static EntitySlashEffect spawnFollowUpSlash(LivingEntity user, float roll, boolean critical, double damage, KnockBacks knockBack) {
        if (user.level().isClientSide()) {
            return null;
        }
        ItemStack blade = user.getMainHandItem();
        if (!blade.getCapability(ItemSlashBlade.BLADESTATE).isPresent()) {
            return null;
        }
        int colorCode = blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(0xFFFFFF);
        Vec3 centerOffset = Vec3.ZERO;
        Vec3 pos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(user.getLookAngle().scale(0.3));
        pos = pos.add(VectorHelper.getVectorForRotation((float)-90.0f, (float)user.getViewYRot(0.0f)).scale(centerOffset.y)).add(VectorHelper.getVectorForRotation((float)0.0f, (float)(user.getViewYRot(0.0f) + 90.0f)).scale(centerOffset.z)).add(user.getLookAngle().scale(centerOffset.z));
        EntitySlashEffect slashEffect = new EntitySlashEffect(SlashBlade.RegistryEvents.SlashEffect, user.level());
        slashEffect.setPos(pos.x, pos.y, pos.z);
        slashEffect.setOwner((Entity)user);
        slashEffect.setRotationRoll(-roll);
        slashEffect.setYRot(user.getYRot());
        slashEffect.setXRot(0.0f);
        slashEffect.setColor(colorCode);
        slashEffect.setMute(false);
        slashEffect.setIsCritical(critical);
        slashEffect.setDamage(damage);
        slashEffect.setKnockBack(knockBack);
        user.getCapability(ConcentrationRankCapabilityProvider.RANK_POINT).ifPresent(rank -> slashEffect.setRank(rank.getRankLevel(user.level().getGameTime())));
        user.level().addFreshEntity((Entity)slashEffect);
        return slashEffect;
    }

}
