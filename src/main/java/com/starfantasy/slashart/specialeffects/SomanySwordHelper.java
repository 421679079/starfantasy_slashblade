package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.entity.SomanySwordEntity;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public final class SomanySwordHelper {
    public static final int DEFAULT_COLOR = 0xFFFFFF;
    public static final float DEFAULT_SPEED = 2.0f;
    public static final float DEFAULT_ROLL = -90.0f;
    private static final double HORIZONTAL_DISTANCE = 2.0;
    private static final double VERTICAL_DISTANCE = 2.5;

    private SomanySwordHelper() {
    }

    public static List<FormationSlot> resolveSlots(int swordCount) {
        return switch (Math.max(1, Math.min(5, swordCount))) {
            case 1 -> List.of(FormationSlot.TOP);
            case 2 -> List.of(FormationSlot.MIDDLE_LEFT, FormationSlot.MIDDLE_RIGHT);
            case 3 -> List.of(FormationSlot.TOP, FormationSlot.MIDDLE_LEFT, FormationSlot.MIDDLE_RIGHT);
            case 4 -> List.of(FormationSlot.MIDDLE_LEFT, FormationSlot.MIDDLE_RIGHT, FormationSlot.LOWER_LEFT, FormationSlot.LOWER_RIGHT);
            default -> List.of(FormationSlot.TOP, FormationSlot.MIDDLE_LEFT, FormationSlot.MIDDLE_RIGHT, FormationSlot.LOWER_LEFT, FormationSlot.LOWER_RIGHT);
        };
    }

    public static void spawnStandbyFormation(LivingEntity user, SpecialEffectConfig.ManySwordTuning tuning) {
        if (user.level().isClientSide() || user.isRemoved() || !user.isAlive()) return;
        double angle = user.getRandom().nextDouble() * Math.PI * 2.0;
        double distance = user.getRandom().nextDouble();
        double horizontal = Math.cos(angle) * distance;
        double vertical = Math.sin(angle) * distance;
        for (FormationSlot slot : resolveSlots(tuning.swordCount())) {
            spawnStandbySword(user, tuning, slot, horizontal, vertical);
        }
    }

    public static void spawnStandbySword(LivingEntity user, SpecialEffectConfig.ManySwordTuning tuning, FormationSlot slot) {
        spawnStandbySword(user, tuning, slot, 0, 0);
    }

    private static void spawnStandbySword(LivingEntity user, SpecialEffectConfig.ManySwordTuning tuning,
                                          FormationSlot slot, double anchorHorizontal, double anchorVertical) {
        if (user.level().isClientSide() || user.isRemoved() || !user.isAlive()) {
            return;
        }
        float horizontal = (float)(slot.horizontalOffset() + anchorHorizontal);
        float vertical = (float)(slot.verticalOffset() + anchorVertical);
        Vec3 spawnPos = SomanySwordHelper.resolveStandbyPosition((Entity)user, horizontal, vertical);
        SomanySwordEntity sword = new SomanySwordEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.SOMANY_SWORD.get()), user.level());
        sword.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        sword.setOwner((Entity)user);
        sword.setDamage(tuning.baseDamage());
        sword.setColor(SomanySwordHelper.resolveSwordColor(user, tuning));
        sword.setRoll(-90.0f);
        sword.starFantasy$setLibraryVisual(true);
        sword.configureStandby(tuning.baseDelay() + (tuning.randomDelay() > 0 ? user.getRandom().nextInt(tuning.randomDelay() + 1) : 0), tuning.autoTarget(), tuning.targetRange(), tuning.weaponAttackScale(), tuning.powerEnchantScale(), tuning.followOwnerMovement(), horizontal, vertical);
        user.level().addFreshEntity((Entity)sword);
    }

    public static Vec3 resolveStandbyPosition(Entity owner, double horizontalOffset, double verticalOffset) {
        Vec3 base = owner.position();
        Vec3 right = Vec3.directionFromRotation((float)0.0f, (float)(owner.getYRot() + 90.0f)).normalize();
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        return base.add(right.scale(horizontalOffset)).add(up.scale(verticalOffset));
    }

    public static Vec3 resolveTargetPosition(LivingEntity user, boolean autoTarget, double targetRange, Vec3 origin) {
        Vec3 targetPos;
        if (autoTarget && (targetPos = SomanySwordHelper.resolveAutoTargetPosition(user, targetRange, origin)) != null) {
            return targetPos;
        }
        return SomanySwordHelper.resolveForwardAimPosition(user, targetRange);
    }

    @Nullable
    public static Vec3 resolveAutoTargetPosition(LivingEntity user, double targetRange, Vec3 origin) {
        LivingEntity target = SomanySwordHelper.findTarget(user, origin, targetRange);
        if (target == null) {
            return null;
        }
        return target.position().add(0.0, (double)target.getEyeHeight() * 0.5, 0.0);
    }

    public static Vec3 resolveForwardAimPosition(LivingEntity user, double targetRange) {
        Vec3 start = user.getEyePosition(1.0f);
        Vec3 end = start.add(user.getLookAngle().scale(Math.max(40.0, targetRange)));
        BlockHitResult result = user.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)user));
        return result.getLocation();
    }

    @Nullable
    private static LivingEntity findTarget(LivingEntity user, Vec3 origin, double range) {
        return TargetSelector.getTargettableEntitiesWithinAABB((Level)user.level(), (LivingEntity)user, (AABB)new AABB(origin, origin).inflate(range), (double)range).stream().map(entity -> {
            Entity entity2;
            if (entity instanceof PartEntity) {
                PartEntity part = (PartEntity)entity;
                entity2 = part.getParent();
            } else {
                entity2 = entity;
            }
            return entity2;
        }).filter(Objects::nonNull).filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast).filter(candidate -> candidate != user && candidate.isAlive()).min(Comparator.comparingDouble(candidate -> candidate.position().distanceToSqr(origin))).orElse(null);
    }

    private static int resolveSwordColor(LivingEntity user, SpecialEffectConfig.ManySwordTuning tuning) {
        if (!tuning.inheritBladeColor()) {
            return 0xFFFFFF;
        }
        ItemStack blade = user.getMainHandItem();
        return blade.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(0xFFFFFF);
    }

    public static enum FormationSlot {
        TOP(0.0, 3.75),
        MIDDLE_LEFT(-2.0, 2.0),
        MIDDLE_RIGHT(2.0, 2.0),
        LOWER_LEFT(-3.0, 0.75),
        LOWER_RIGHT(3.0, 0.75);

        private final double horizontalOffset;
        private final double verticalOffset;

        private FormationSlot(double horizontalOffset, double verticalOffset) {
            this.horizontalOffset = horizontalOffset;
            this.verticalOffset = verticalOffset;
        }

        public double horizontalOffset() {
            return this.horizontalOffset;
        }

        public double verticalOffset() {
            return this.verticalOffset;
        }
    }
}
