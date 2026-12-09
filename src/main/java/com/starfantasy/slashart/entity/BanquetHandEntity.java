package com.starfantasy.slashart.entity;

import com.starfantasy.library.vfx.api.LongHandAttack;
import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.config.SwordBuffSetting;
import com.starfantasy.slashart.mechanic.BanquetPattern;
import com.starfantasy.slashart.mechanic.PullTargetRules;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class BanquetHandEntity extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Long> BIRTH=SynchedEntityData.defineId(BanquetHandEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> IMPACT=SynchedEntityData.defineId(BanquetHandEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> MODE=SynchedEntityData.defineId(BanquetHandEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> FACING=SynchedEntityData.defineId(BanquetHandEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Optional<UUID>> CASTER=SynchedEntityData.defineId(BanquetHandEntity.class,EntityDataSerializers.OPTIONAL_UUID);
    private static final List<LongHandAttack> STAGES = List.of(LongHandAttack.LEFT, LongHandAttack.RIGHT, LongHandAttack.CROSS);
    private static final List<RawAnimation> CLIPS = STAGES.stream()
            .map(attack -> RawAnimation.begin().thenPlayAndHold(attack.clip())).toList();
    private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
    private Player owner;
    private float damage;
    private List<SwordBuffSetting.Effect> hitEffects=List.of();
    private int effectDurationTicks;
    public BanquetHandEntity(EntityType<? extends BanquetHandEntity> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
    public BanquetHandEntity(ServerLevel level,Player owner,int mode,float damage){
        this(level, owner, mode, damage, SpecialEffectConfig.banquet());
    }
    public BanquetHandEntity(ServerLevel level, Player owner, int mode, float damage, SpecialEffectConfig.BanquetTuning tuning) {
        this(CSAEntityRegistry.BANQUET_HAND.get(),level);this.owner=owner;this.damage=damage;
        hitEffects=tuning.hitEffects();effectDurationTicks=tuning.effectDurationTicks();
        moveTo(owner.getX(),owner.getY(),owner.getZ(),owner.getYRot(),0);yRotO=getYRot();
        entityData.set(BIRTH,level.getGameTime());entityData.set(MODE,Math.max(1,Math.min(3,mode)));
        entityData.set(FACING,owner.getYRot());entityData.set(CASTER,Optional.of(owner.getUUID()));
    }
    public int mode(){return entityData.get(MODE);}
    public LongHandAttack attack() { return STAGES.get(mode() - 1); }
    public void placeForDistantTarget(Vec3 target) {
        double dx = target.x - getX();
        double dz = target.z - getZ();
        float yaw = dx == 0 && dz == 0 ? facing() : (float) Math.toDegrees(Math.atan2(-dx, dz));
        Vec3 center = target.subtract(BanquetPattern.forward(yaw).scale(BanquetPattern.RADIUS * 0.5));
        moveTo(center.x, target.y, center.z, yaw, 0);
        yRotO = yaw;
        entityData.set(FACING, yaw);
    }
    public float facing(){return entityData.get(FACING);}
    public long birth(){return entityData.get(BIRTH);}
    public float age(float partial){return Math.max(0,level().getGameTime()-birth()+partial);}
    public float clawAge(float partial){long impact=entityData.get(IMPACT);return impact<0?-1:level().getGameTime()-impact+partial;}
    public boolean hasStruck(){return entityData.get(IMPACT)>=0;}
    public Optional<UUID> casterId(){return entityData.get(CASTER);}
    @Override protected void defineSynchedData(){entityData.define(BIRTH,-1L);entityData.define(IMPACT,-1L);entityData.define(MODE,1);entityData.define(FACING,0F);entityData.define(CASTER,Optional.empty());}
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel level))return;
        if(owner==null||!owner.isAlive()||owner.isRemoved()||owner.level()!=level||age(0)>=BanquetPattern.LIFETIME){discard();return;}
        if(!hasStruck()&&age(0)>=BanquetPattern.hitDelay(mode()))strike(level);
    }
    private void strike(ServerLevel level){
        entityData.set(IMPACT,level.getGameTime());
        level.playSound(null, getX(), getY() + 1.5, getZ(), attack().sound(),
                SoundSource.PLAYERS, 1.5F, 0.92F + random.nextFloat() * 0.16F);
        if(damage<=0)return;
        double radius=BanquetPattern.RADIUS;
        var area=new AABB(getX()-radius,getY()-.5,getZ()-radius,getX()+radius,getY()+owner.getBbHeight()+.5,getZ()+radius);
        var source=new net.minecraft.world.damagesource.DamageSource(damageSources().playerAttack(owner).typeHolder(),this,owner);
        var attackable=TargetSelector.getAreaAttackPredicate(0);
        var targets=level.getEntitiesOfClass(LivingEntity.class,area,target->target.isAlive()&&!target.isRemoved()
                &&target!=owner&&!owner.isAlliedTo(target)&&(!(target instanceof Player p)||!p.isCreative()&&!p.isSpectator())
                &&attackable.test(owner,target));
        for(var target:targets){
            if(!BanquetPattern.intersectsSector(target.getBoundingBox(),position(),facing()))continue;
            boolean[] accepted={false};
            Vec3 motion=target.getDeltaMovement();
            AttackManager.doManagedAttack(entity->accepted[0]=entity.hurt(source,damage*BanquetPattern.damageScale(mode())),target,true,true);
            target.setDeltaMovement(motion);target.hurtMarked=true;
            if(accepted[0]&&target.isAlive()&&!target.isRemoved()&&effectDurationTicks>0)
                for(var effect:hitEffects)target.addEffect(new MobEffectInstance(effect.type(),effectDurationTicks,effect.amplifier(),false,false,true));
            if(accepted[0]&&PullTargetRules.canPull(target)){
                Vec3 destination=BanquetPattern.pullPoint(position(),facing(),mode(),target.position());
                target.teleportTo(destination.x,destination.y,destination.z);
                target.setDeltaMovement(Vec3.ZERO);target.hurtMarked=true;target.hasImpulse=true;target.fallDistance=0;
            }
        }
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){
        controllers.add(new AnimationController<BanquetHandEntity>(this,"hand",0,state->state.setAndContinue(CLIPS.get(mode()-1))){
            @Override protected double adjustTick(double tick){shouldResetTick=false;tickOffset=0;return Math.max(0,tick);}
        });
    }
    @Override public double getTick(Object related){return age(0);}
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
    @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(24);}
    @Override public boolean shouldRenderAtSqrDistance(double distance){return distance<128*128;}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isAttackable(){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag tag){}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
