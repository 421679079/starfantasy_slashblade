package com.starfantasy.slashart.art;

import com.starfantasy.library.vfx.StarFantasyVfx;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.StarArrowEntity;
import com.starfantasy.slashart.entity.StarBurstRibbonEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.network.*;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.*;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.*;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class StarArrowRain {
    public static final int ARROW_COUNT=36, FIRST_IMPACT_TICK=30, IMPACT_INTERVAL=1, IMPACT_COUNT=10,
            FINAL_DELAY=10;
    private static final Map<UUID,Rain> ACTIVE=new LinkedHashMap<>();
    private static final int[] PALETTE={0x66DFFF,0x829DFF,0xB096FF,0xED99EB};
    private StarArrowRain() { }
    public static void clearRuntimeState(){ ACTIVE.values().forEach(Rain::discard);ACTIVE.clear(); }
    public static void spawn(LivingEntity user,AddonConfig.SwordAttackSuperTuning tuning) {
        if(!(user.level() instanceof ServerLevel level) || !user.isAlive())return;
        Vec3 forward=Vec3.directionFromRotation(0,user.getYRot());
        Vec3 right=new Vec3(-forward.z,0,forward.x);
        Vec3 direction=forward.scale(25).add(0,-10,0).normalize();
        Vec3 up=direction.cross(right).normalize();
        Vec3 center=user.position().add(forward.scale(15));
        Rain rain=new Rain(level,user,center,tuning);
        int[] impactSlots=new int[IMPACT_COUNT];
        for(int i=0;i<IMPACT_COUNT;i++)impactSlots[i]=i;
        for(int i=IMPACT_COUNT-1;i>0;i--) {
            int other=user.getRandom().nextInt(i+1),slot=impactSlots[i];
            impactSlots[i]=impactSlots[other];impactSlots[other]=slot;
        }
        for(int i=0;i<ARROW_COUNT;i++) {
            double x,y,depth;
            int travel;
            if(i<IMPACT_COUNT) {
                x=(impactSlots[i]-(IMPACT_COUNT-1)*.5)*2;y=0;
                travel=FIRST_IMPACT_TICK+i*IMPACT_INTERVAL;
                depth=30+i*3.0/(IMPACT_COUNT-1);
            } else {
                int slot=i-IMPACT_COUNT;
                x=((slot%6)-2.5)*3.5+(user.getRandom().nextDouble()-.5)*.8;
                y=((slot/6)-2)*1.65+(user.getRandom().nextDouble()-.5)*.65;
                travel=FIRST_IMPACT_TICK+FINAL_DELAY+2+user.getRandom().nextInt(8);
                depth=35+user.getRandom().nextDouble()*3;
            }
            Vec3 end=center.add(right.scale(x)).add(up.scale(y));
            Vec3 start=end.subtract(direction.scale(depth));
            int color=paletteColor(user.getRandom().nextFloat());
            StarArrowEntity arrow=CSAEntityRegistry.STAR_ARROW.get().create(level);
            arrow.configure(start,end,travel,color);level.addFreshEntity(arrow);rain.arrows.add(arrow);
            if(i<IMPACT_COUNT){rain.impacts[i]=end;rain.colors[i]=color;}
        }
        ACTIVE.put(UUID.randomUUID(),rain);
    }
    public static int paletteColor(float t) {
        float position=Math.max(0,Math.min(.999999F,t))*(PALETTE.length-1);
        int index=(int)position;float f=position-index;
        int a=PALETTE[index],b=PALETTE[index+1],result=0;
        for(int shift:new int[]{16,8,0})result|=(int)(((a>>shift)&255)*(1-f)+((b>>shift)&255)*f)<<shift;
        return result;
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        for(var entry:new ArrayList<>(ACTIVE.entrySet())) {
            Rain rain=entry.getValue();
            if(!rain.user.isAlive() || rain.user.isRemoved() || rain.user.level()!=rain.level) {
                rain.discard();ACTIVE.remove(entry.getKey());continue;
            }
            long elapsed=rain.level.getGameTime()-rain.started;
            if(!rain.level.hasChunkAt(net.minecraft.core.BlockPos.containing(rain.center))) {
                rain.discard();ACTIVE.remove(entry.getKey());continue;
            }
            while(rain.hits<IMPACT_COUNT && elapsed>=FIRST_IMPACT_TICK+rain.hits*IMPACT_INTERVAL) rain.impact(rain.hits++);
            if(elapsed>=FIRST_IMPACT_TICK+FINAL_DELAY) {
                ACTIVE.remove(entry.getKey());
                try { rain.finish(); } catch (RuntimeException exception) { rain.discard(); throw exception; }
            }
        }
    }
    private static final class Rain {
        final ServerLevel level;final LivingEntity user;final Vec3 center;final AddonConfig.SwordAttackSuperTuning tuning;
        final long started;final List<StarArrowEntity> arrows=new ArrayList<>();
        final Vec3[] impacts=new Vec3[IMPACT_COUNT];final int[] colors=new int[IMPACT_COUNT];int hits;
        Rain(ServerLevel level,LivingEntity user,Vec3 center,AddonConfig.SwordAttackSuperTuning tuning) {
            this.level=level;this.user=user;this.center=center;this.tuning=tuning;started=level.getGameTime();
        }
        void discard(){arrows.forEach(Entity::discard);}
        void impact(int index) {
            if (index < arrows.size()) arrows.get(index).explode();
            var sword=CSAEntityRegistry.SOMANY_SWORD.get().create(level);
            sword.setOwner(user);sword.setPos(impacts[index]);sword.setDamage(0);sword.setColor(colors[index]);
            sword.configureStandby(0,false,24,tuning.weaponAttackScale(),0,true,0,0);
            float radius=(float)AddonConfig.swordAttackFinalSuperExplosionRadius();
            sword.configureBurstExplosion(radius,radius);sword.burst();
        }
        void finish() {
            for (StarArrowEntity arrow : arrows) {
                if (!arrow.isRemoved() && !arrow.isExploded()) {
                    arrow.explode();
                    StarFantasyVfx.swordExplosion(user, arrow.position(), AddonConfig.swordAttackFinalSuperExplosionRadius());
                }
            }
            StarFantasyVfx.finalExplosion(user,center,0xACA2FF,.75D,true);
            StarBurstRibbonEntity.spawn(level,center,0x91CFFF,true);
            double radius=Math.max(1,tuning.superBurstRadius());
            var ids=new HashSet<Integer>();
            float total=(float)DamageScalingHelper.applyGlobalDamageMultipliers(user,user.getAttributeValue(Attributes.ATTACK_DAMAGE)*tuning.superBurstDamageMultiplier());
            for(Entity candidate:level.getEntities(user,new AABB(center,center).inflate(radius),Entity::isAlive)) {
                Entity resolved=candidate instanceof PartEntity<?> part?part.getParent():candidate;
                if(!(resolved instanceof LivingEntity target) || target==user || !target.isAlive()
                        || target.position().distanceToSqr(center)>radius*radius || !ids.add(target.getId())
                        || !TargetSelector.getAreaAttackPredicate(0).test(user,target))continue;
                if(total>0)for(int i=0;i<tuning.superBurstHitCount();i++)
                    AttackManager.doAttackWith(user.damageSources().indirectMagic(user,user),total/tuning.superBurstHitCount(),target,true,true);
            }
            SlashArtRankHelper.setDisplayedRankLevel(user,tuning.postBurstRank());
            for(ServerPlayer player:level.players()) {
                if(player==user || player.distanceToSqr(center)<=40*40)
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(()->player),new SwordAttackSoundMessage(center.x,center.y,center.z));
                if(player==user || player.distanceToSqr(center)<=64*64)
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(()->player),new ScreenShakeMessage(40));
            }
        }
    }
}
