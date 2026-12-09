package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class CSASoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"star_fantasy");
    public static final RegistryObject<SoundEvent> BANQUET_CLAW = SOUNDS.register("banquet_claw", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("banquet_claw")));
    public static final RegistryObject<SoundEvent> DEFIER_THORN_SWORD_FALL = SOUNDS.register("defier_thorn_sword_fall", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("defier_thorn_sword_fall")));
    public static final RegistryObject<SoundEvent> DIMENSIONALSLASH_1 = SOUNDS.register("dimensionalslash_1", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("dimensionalslash_1")));
    public static final RegistryObject<SoundEvent> DIMENSIONALSLASH_2 = SOUNDS.register("dimensionalslash_2", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("dimensionalslash_2")));
    public static final RegistryObject<SoundEvent> EXOSTRIDER_SUMMON = SOUNDS.register("exostrider_summon", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("exostrider_summon")));
    public static final RegistryObject<SoundEvent> EXOSTRIDER_CAST = SOUNDS.register("exostrider_cast", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("exostrider_cast")));
    public static final RegistryObject<SoundEvent> BLACK_HOLE_1 = SOUNDS.register("black_hole_1", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("black_hole_1")));
    public static final RegistryObject<SoundEvent> BLACK_HOLE_2 = SOUNDS.register("black_hole_2", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("black_hole_2")));
    public static final RegistryObject<SoundEvent> SAKURA_END_1 = SOUNDS.register("sakura_end_1", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("sakura_end_1")));
    public static final RegistryObject<SoundEvent> SAKURA_END_2 = SOUNDS.register("sakura_end_2", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("sakura_end_2")));
    public static final RegistryObject<SoundEvent> SAKURA_END_3 = SOUNDS.register("sakura_end_3", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("sakura_end_3")));
    public static final RegistryObject<SoundEvent> SAKURA_END_BURST = SOUNDS.register("sakura_end_burst", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("sakura_end_burst")));
    public static final RegistryObject<SoundEvent> X_DRIVE_FINAL_SUPER_1 = SOUNDS.register("x_drive_final_super_1", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("x_drive_final_super_1")));
    public static final RegistryObject<SoundEvent> X_DRIVE_FINAL_SUPER_2 = SOUNDS.register("x_drive_final_super_2", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("x_drive_final_super_2")));
    public static final RegistryObject<SoundEvent> X_DRIVE_FINAL_SUPER_3 = SOUNDS.register("x_drive_final_super_3", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("x_drive_final_super_3"), 30.0F));
    public static final RegistryObject<SoundEvent> SECTOR_SLASH_DRIVE = SOUNDS.register("sector_slash_drive", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("sector_slash_drive")));
    public static final RegistryObject<SoundEvent> LIGHTNING_SLASH = SOUNDS.register("lightning_slash", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("lightning_slash")));
    public static final RegistryObject<SoundEvent> SWORD_ATTACK_1 = SOUNDS.register("sword_attack_1", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("sword_attack_1")));
    public static final RegistryObject<SoundEvent> SWORD_ATTACK_2 = SOUNDS.register("sword_attack_2", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)StarFantasySlashArtMod.id("sword_attack_2")));

    public static final RegistryObject<SoundEvent> FIREFLY_BURST = SOUNDS.register("firefly_burst", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("firefly_burst")));
    public static final RegistryObject<SoundEvent> FIREFLY_SLASH = SOUNDS.register("firefly_slash", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("firefly_slash")));

    public static final RegistryObject<SoundEvent> FIREFLY_SLASH_COMBO = SOUNDS.register("firefly_slash_combo", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("firefly_slash_combo")));

    public static final RegistryObject<SoundEvent> BEAR_CAST = SOUNDS.register("bear_cast", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("bear_cast")));

    public static final RegistryObject<SoundEvent> BEAR_BURST = SOUNDS.register("bear_burst", () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("bear_burst")));

    public static final RegistryObject<SoundEvent> CURTAIN_COLLAPSE = SOUNDS.register("curtain_collapse",
            () -> SoundEvent.createVariableRangeEvent(StarFantasySlashArtMod.id("curtain_collapse")));
    private CSASoundRegistry() {
    }
}
