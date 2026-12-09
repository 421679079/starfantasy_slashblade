package com.starfantasy.slashart.entity.bear;

import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BearBladeCombat {
    public static final double LENGTH = 100, HEIGHT = 15, DAMAGE_WIDTH = 15, BREAK_WIDTH = .5, BREAK_HEIGHT = 50;
    private BearBladeCombat() {}

    public static void burst(BearBladeEntity effect) {
        if (!(effect.level() instanceof ServerLevel level)) return;
        Footprint damage = new Footprint(effect.position(), effect.facing(), DAMAGE_WIDTH);
        var caster = effect.casterId().map(level::getEntity).orElse(null);
        var source = caster instanceof Player player ? level.damageSources().playerAttack(player)
            : level.damageSources().indirectMagic(effect, caster);
        var attackable = TargetSelector.getAreaAttackPredicate(0);
        var targets = level.getEntitiesOfClass(LivingEntity.class,
            damage.bounds(effect.getY(), effect.getY() + HEIGHT),
            target -> target.isAlive() && !effect.belongsTo(target.getUUID())
                && caster instanceof LivingEntity livingCaster && attackable.test(livingCaster, target));
        for (LivingEntity target : targets) {
            if (damage.intersects(target.getBoundingBox()) && (caster == null || !caster.isAlliedTo(target)))
                for (int i=0;i<effect.hitCount && target.isAlive();i++) mods.flammpfeil.slashblade.util.AttackManager.doAttackWith(source, effect.totalDamage/effect.hitCount,target,true,true);
        }

        if (effect.surfaceMode()) return;
        Footprint cut = new Footprint(effect.position(), effect.facing(), BREAK_WIDTH);
        AABB bounds = cut.bounds(effect.getY(), effect.getY() + BREAK_HEIGHT);
        int bottom = Math.max(level.getMinBuildHeight(), (int)Math.ceil(effect.getY()));
        int top = Math.min(level.getMaxBuildHeight(), (int)Math.ceil(effect.getY() + BREAK_HEIGHT));
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = (int)Math.floor(bounds.minX); x < Math.ceil(bounds.maxX); x++) {
            for (int z = (int)Math.floor(bounds.minZ); z < Math.ceil(bounds.maxZ); z++) {
                if (!cut.intersects(new AABB(x, bottom, z, x + 1, top, z + 1))) continue;
                pos.set(x, bottom, z);
                if (!level.hasChunkAt(pos)) continue;
                for (int y = bottom; y < top; y++) {
                    pos.setY(y);
                    var state = level.getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(level, pos) < 0
                        || !state.canEntityDestroy(level, pos, effect)
                        || (caster instanceof LivingEntity living
                            && !net.minecraftforge.event.ForgeEventFactory.onEntityDestroyBlock(living, pos, state))) continue;
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
    }

    public static final class Footprint {
        private final double fx, fz, rx, rz, cx, cz, halfWidth, extentX, extentZ;
        public Footprint(Vec3 origin, float yaw, double width) {
            double a = Math.toRadians(yaw);
            fx = -Math.sin(a); fz = Math.cos(a); rx = fz; rz = -fx;
            cx = origin.x + fx * LENGTH / 2; cz = origin.z + fz * LENGTH / 2;
            halfWidth = width / 2;
            extentX = Math.abs(fx) * LENGTH / 2 + Math.abs(rx) * halfWidth;
            extentZ = Math.abs(fz) * LENGTH / 2 + Math.abs(rz) * halfWidth;
        }
        public AABB bounds(double minY, double maxY) {
            return new AABB(cx - extentX, minY, cz - extentZ, cx + extentX, maxY, cz + extentZ);
        }
        public boolean intersects(AABB box) {
            double x = (box.minX + box.maxX) / 2 - cx, z = (box.minZ + box.maxZ) / 2 - cz;
            double ex = (box.maxX - box.minX) / 2, ez = (box.maxZ - box.minZ) / 2;
            double epsilon = 1e-7;
            return Math.abs(x) < extentX + ex - epsilon && Math.abs(z) < extentZ + ez - epsilon
                && Math.abs(x * fx + z * fz) < LENGTH / 2 + ex * Math.abs(fx) + ez * Math.abs(fz) - epsilon
                && Math.abs(x * rx + z * rz) < halfWidth + ex * Math.abs(rx) + ez * Math.abs(rz) - epsilon;
        }
    }
}
