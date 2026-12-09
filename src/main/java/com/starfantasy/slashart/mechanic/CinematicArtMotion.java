package com.starfantasy.slashart.mechanic;

import com.starfantasy.slashart.entity.CinematicSlashEntity;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.CinematicMotionMessage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.init.DefaultResources;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import mods.flammpfeil.slashblade.event.BladeMotionEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class CinematicArtMotion {
    public static final Clip A4 = new Clip("cinematic_a4", 800, 894, "slashblade:combo_a4ex");
    public static final Clip A5 = new Clip("cinematic_a5", 900, 1061, "slashblade:combo_a5ex");
    public static final Clip CURTAIN = new Clip("cinematic_curtain", 1900, 1963, "slashblade:judgement_cut");
    public static final Clip VOID = new Clip("cinematic_void", 2200, 2299, "slashblade:void_slash");
    public static final Clip X_DRIVE_WINDUP = new Clip("x_drive_ex_super_windup", 1900, 1963, "slashblade:judgement_cut");
    public static final Clip X_DRIVE_RAPID = new Clip("x_drive_ex_super_rapid", 2000, 2073, "slashblade:rapid_slash");
    public static final Clip BEAR_SLOW = new Clip("bear_slow",900,1061,"slashblade:combo_a5ex",.1F,2000);
    public static final Clip BEAR_FAST = new Clip("bear_fast",910,1061,"slashblade:combo_a5ex",1F,39);
    public static final Clip BEAR_SPIN = new Clip("bear_spin",725,787,"slashblade:circle_slash",1F,16);
    public static final List<Clip> CLIPS = List.of(A4, A5, CURTAIN, VOID, X_DRIVE_WINDUP, X_DRIVE_RAPID,BEAR_SLOW,BEAR_FAST,BEAR_SPIN);
    private static final UUID MOVEMENT_LOCK = UUID.fromString("4ea8a2a0-9789-4a4e-a6b1-1037af819789");
    private static final Map<UUID, Session> ACTIVE = new HashMap<>();
    private static final ThreadLocal<LivingEntity> SCRIPTED_MOVER = new ThreadLocal<>();
    private static final String BACKSTEP_TICK = "star_fantasy.cinematic.backstep_tick";

    public record Clip(String name, int startFrame, int endFrame, String ysmName, float speed, int cancelOverride) {
        public Clip(String name,int startFrame,int endFrame,String ysmName) { this(name,startFrame,endFrame,ysmName,1F,-1); }
        public float bodyProgress(float age) {
            if(this==BEAR_SLOW || this==BEAR_FAST) return Math.max(0,Math.min(1,(startFrame-900+age*1.5F*speed)/161F));
            return Math.max(0,Math.min(1,age/ticks()));
        }
        public ResourceLocation id() { return new ResourceLocation("star_fantasy", name); }
        public int ticks() { return (int)Math.ceil((endFrame - startFrame) / (1.5D * speed)); }
        public int cancelTick() { return cancelOverride >= 0 ? cancelOverride : this == A5 ? 22 : this == VOID ? 52 : this == X_DRIVE_RAPID ? 36 : ticks(); }
        public int sheathTick(){
            int frame=this==BEAR_SPIN?764:this==A4?877:(this==A5||this==BEAR_FAST)?1013:-1;
            return frame<0?-1:(int)Math.ceil((frame-startFrame)/(1.5D*speed));
        }
    }
    public static Clip clip(ResourceLocation id) {
        for (var clip : CLIPS) if (clip.id().equals(id)) return clip;
        return null;
    }
    public static void register(DeferredRegister<ComboState> registry) {
        for (var clip : CLIPS) registry.register(clip.name(), () -> ComboState.Builder.newInstance()
                .startAndEnd(clip.startFrame(), clip.endFrame()).speed(clip.speed()).motionLoc(DefaultResources.ExMotionLocation)
                .priority(45).timeout(60000)
                .clickAction(user -> { if (clip == X_DRIVE_WINDUP) com.starfantasy.slashart.art.XDriveExSuperArt.begin(user); })
                .next(user -> ComboState.getElapsed(user) >= clip.cancelTick() ? ComboStateRegistry.NONE.getId() : clip.id())
                .nextOfTimeout(user -> ComboStateRegistry.NONE.getId())
                .addTickAction(CinematicArtMotion::tickPose).build());
    }
    public static void play(LivingEntity user, Clip clip) {
        if (!(user.level() instanceof ServerLevel level)) return;
        var blade = user.getMainHandItem();
        var state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) return;
        var previous = ACTIVE.get(user.getUUID());
        Vec3 anchor = previous != null && previous.valid() ? previous.anchor : user.position();
        boolean grounded = previous != null && previous.valid() ? previous.grounded : user.onGround();
        if (clip == CURTAIN && !level.noCollision(user, user.getBoundingBox().move(0, -.05, 0))) grounded = true;
        var session = new Session(level, user, blade, clip, level.getGameTime(), anchor, grounded);
        session.movementReleased = clip == BEAR_SPIN;
        ACTIVE.put(user.getUUID(), session);
        if (!session.movementReleased) lockMovement(user, clip.cancelTick());
        else if (user instanceof ServerPlayer player) SlashArtActionLock.startActionLock(player,clip.cancelTick());
        state.setOnClick(false);
        state.setComboSeq(clip.id()); state.setLastActionTime(level.getGameTime());
        sync(user, clip.id());
        if (!session.movementReleased) {
            lockPosition(user, anchor);
            user.setOnGround(grounded);
        }
        user.getPersistentData().remove(BACKSTEP_TICK);
        tickPose(user);
    }
    public static void lockMovement(LivingEntity user, int ticks) {
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(MOVEMENT_LOCK) == null)
            speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "Cinematic SA movement lock", -1,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        if (user instanceof ServerPlayer player) SlashArtActionLock.startActionLock(player, ticks);
    }
    public static boolean isMovementLocked(LivingEntity user) {
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed != null && speed.getModifier(MOVEMENT_LOCK) != null;
    }
    public static boolean isScriptedMover(LivingEntity user) { return SCRIPTED_MOVER.get() == user; }
    public static void unlockMovement(LivingEntity user) {
        var session = ACTIVE.get(user.getUUID());
        if (session != null) session.movementReleased = true;
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(MOVEMENT_LOCK);
    }
    public static void setInvulnerable(LivingEntity user, boolean value) {
        var session = ACTIVE.get(user.getUUID());
        if (session != null) session.invulnerable = value;
    }
    public static boolean isInvulnerable(LivingEntity user) {
        var session = ACTIVE.get(user.getUUID());
        return session != null && session.invulnerable && session.valid()
                && session.level.getGameTime() - session.started < session.clip.ticks();
    }
    public static boolean canCancel(LivingEntity user) {
        var session = ACTIVE.get(user.getUUID());
        return session != null && session.level.getGameTime() - session.started >= session.clip.cancelTick();
    }
    public static void cancel(LivingEntity user) {
        if (!canCancel(user)) return;
        com.starfantasy.slashart.art.BearTheirNames.cancelMotion(user);
        com.starfantasy.slashart.art.XDriveFinalSuperArt.cancelMotion(user);
        com.starfantasy.slashart.art.XDriveExSuperArt.cancelMotion(user);
        com.starfantasy.slashart.art.DimensionalSlashArt.tickActiveDimensionalSlash(user);
        com.starfantasy.slashart.art.SectorSlashDriveFinalArt.tickActiveSectorSlashDriveFinal(user);
        stop(user);
    }
    public static void cancelForDodge(LivingEntity user){
        if(com.starfantasy.slashart.art.BearTheirNames.isNormalActive(user)){
            com.starfantasy.slashart.art.BearTheirNames.cancelMotion(user);
            stop(user);
        }else cancel(user);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void protect(LivingAttackEvent event) {
        if (!event.getEntity().level().isClientSide() && (isInvulnerable(event.getEntity())
                || com.starfantasy.slashart.art.XDriveFinalSuperArt.hasEntryProtection(event.getEntity())
                || com.starfantasy.slashart.art.XDriveExSuperArt.entryProtection(event.getEntity())
                || com.starfantasy.slashart.art.BearTheirNames.entryProtection(event.getEntity()))) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMotion(BladeMotionEvent event) {
        var user = event.getEntity();
        if (user.level().isClientSide()) return;
        var session = ACTIVE.get(user.getUUID());
        if (session == null || session.clip.id().equals(event.getCombo())) return;
        if (!canCancel(user)) { event.setCanceled(true); return; }
        cancel(user);
        sync(user, event.getCombo());
    }
    public static boolean isPlaying(LivingEntity user, Clip clip) {
        return user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE)
                .map(state -> clip.id().equals(state.getComboSeq())).orElse(false);
    }
    public static void stopIfOwnedBy(LivingEntity user, Clip... clips) {
        var session = ACTIVE.get(user.getUUID());
        if (session != null && java.util.Arrays.asList(clips).contains(session.clip)) stop(user);
    }
    public static void stop(LivingEntity user) {
        var session = ACTIVE.remove(user.getUUID());
        if (session == null && !isMovementLocked(user)) return;
        var speed = user.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(MOVEMENT_LOCK);
        SlashArtActionLock.clear(user);
        UserPoseOverrider.resetRot(user);
        var blade = session != null ? session.blade : user.getMainHandItem();
        blade.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            if (clip(state.getComboSeq()) == null) return;
            state.setComboSeq(ComboStateRegistry.NONE.getId());
            if (user.getMainHandItem() == blade) sync(user, ComboStateRegistry.NONE.getId());
        });
    }
    private static void sync(LivingEntity user, ResourceLocation combo) {
        CSANetwork.INSTANCE.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> user),
                new CinematicMotionMessage(user.getId(), combo, user.level().getGameTime()));
    }
    public static void clearRuntimeState() { for (var session : List.copyOf(ACTIVE.values())) stop(session.user); }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        for (var session : List.copyOf(ACTIVE.values())) {
            if (!session.valid()) {stop(session.user);continue;}
            long age=session.level.getGameTime()-session.started;
            if(!session.sheathPlayed&&session.clip.sheathTick()>=0&&age>=session.clip.sheathTick()){
                session.sheathPlayed=true;
                mods.flammpfeil.slashblade.util.AttackManager.playQuickSheathSoundAction(session.user);
            }
            if (age >= session.clip.ticks()) {
                stop(session.user); continue;
            }
            if (!session.movementReleased) {
                lockPosition(session.user, session.anchor);
                session.user.setOnGround(session.grounded);
            }
        }
    }
    public static void moveAnchor(LivingEntity user, Vec3 destination) {
        var session=ACTIVE.get(user.getUUID());if(session==null)return;
        SCRIPTED_MOVER.set(user);
        try { user.move(net.minecraft.world.entity.MoverType.SELF,destination.subtract(user.position())); } finally { SCRIPTED_MOVER.remove(); }
        session.anchor=user.position();session.grounded=user.onGround();
        user.setDeltaMovement(Vec3.ZERO);user.fallDistance=0;user.hurtMarked=true;
        if(user instanceof ServerPlayer player)player.connection.teleport(user.getX(),user.getY(),user.getZ(),user.getYRot(),user.getXRot());
    }
    private static void lockPosition(LivingEntity user, Vec3 anchor) {
        user.setDeltaMovement(Vec3.ZERO); user.fallDistance = 0; user.hurtMarked = true;
        if (user.position().distanceToSqr(anchor) > 1.0E-8) user.teleportTo(anchor.x, anchor.y, anchor.z);
    }
    public static void tickPose(LivingEntity user) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            var clip = clip(state.getComboSeq());
            long age = user.level().getGameTime() - state.getLastActionTime();
            if (clip == CURTAIN && age <= 3 && (!user.getPersistentData().contains(BACKSTEP_TICK)
                    || user.getPersistentData().getLong(BACKSTEP_TICK) != user.level().getGameTime())) {
                user.getPersistentData().putLong(BACKSTEP_TICK, user.level().getGameTime());
                SCRIPTED_MOVER.set(user);
                try { ComboStateRegistry.JUDGEMENT_CUT.get().tickAction(user); }
                finally { SCRIPTED_MOVER.remove(); }
                if (!user.level().isClientSide()) {
                    var session = ACTIVE.get(user.getUUID());
                    if (session != null) session.anchor = user.position();
                }
            }
            if (clip == VOID) UserPoseOverrider.setRot(user,
                    -36F * Math.max(0, Math.min(5, age - 15)) + 18F * Math.max(0, Math.min(10, age - 56)), false);
            else if (clip == A5 && age >= 13 && age <= 17) UserPoseOverrider.setRot(user, 72F * (age - 12), false);
            else if (clip == BEAR_SPIN && age >= 4 && age <= 11) UserPoseOverrider.setRot(user,45F*(age-3),false);
            else UserPoseOverrider.resetRot(user);
        });
    }
    public static void slashVisual(LivingEntity user, float roll, float scale, boolean mirrored) {
        slashVisual(user, roll, scale, mirrored, false, false);
    }
    public static void slashVisual(LivingEntity user, float roll, float scale, boolean mirrored, boolean mute, boolean critical) {
        if (user.level().isClientSide()) return;
        user.level().addFreshEntity(new CinematicSlashEntity(user, roll, scale, mirrored, mute, critical));
    }
    private static final class Session {
        final ServerLevel level;
        final LivingEntity user;
        final ItemStack blade;
        final Clip clip;
        final long started;
        boolean grounded;
        Vec3 anchor;
        boolean movementReleased, invulnerable = true,sheathPlayed;
        Session(ServerLevel level, LivingEntity user, ItemStack blade, Clip clip, long started, Vec3 anchor, boolean grounded) {
            this.level = level; this.user = user; this.blade = blade; this.clip = clip; this.started = started; this.anchor = anchor;
            this.grounded = grounded;
        }
        boolean valid() {
            return user.isAlive() && !user.isRemoved() && user.level() == level && user.getMainHandItem() == blade
                    && blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> !state.isBroken() && !state.isSealed()
                    && clip.id().equals(state.getComboSeq())).orElse(false);
        }
    }
    private CinematicArtMotion() {}
}
