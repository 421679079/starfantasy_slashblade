package com.starfantasy.slashart.network;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.network.BladeSwitchMessage;
import com.starfantasy.slashart.network.DimensionalSlashVfxMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import java.util.Optional;
import net.minecraftforge.network.simple.SimpleChannel;

public final class CSANetwork {
    private static final String PROTOCOL_VERSION = "19";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel((ResourceLocation)new ResourceLocation("starfantasy_slashblade", "main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    private CSANetwork() {
    }

    public static void register() {
        INSTANCE.registerMessage(17, BladeSwitchPairsMessage.class, BladeSwitchPairsMessage::encode, BladeSwitchPairsMessage::decode, BladeSwitchPairsMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(15, LightWingsInputMessage.class, LightWingsInputMessage::encode, LightWingsInputMessage::decode, LightWingsInputMessage::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        INSTANCE.registerMessage(16, LightWingsStateMessage.class, LightWingsStateMessage::encode, LightWingsStateMessage::decode, LightWingsStateMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(0, BladeSwitchMessage.class, BladeSwitchMessage::encode, BladeSwitchMessage::decode, BladeSwitchMessage::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        INSTANCE.registerMessage(3, DimensionalSlashVfxMessage.class, DimensionalSlashVfxMessage::encode, DimensionalSlashVfxMessage::decode, DimensionalSlashVfxMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(5, XDriveFinalSuperSoundMessage.class, XDriveFinalSuperSoundMessage::encode, XDriveFinalSuperSoundMessage::decode, XDriveFinalSuperSoundMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(6, ScreenShakeMessage.class, ScreenShakeMessage::encode, ScreenShakeMessage::decode, ScreenShakeMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(7, SectorSlashDriveSoundMessage.class, SectorSlashDriveSoundMessage::encode, SectorSlashDriveSoundMessage::decode, SectorSlashDriveSoundMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(8, SwordAttackSoundMessage.class, SwordAttackSoundMessage::encode, SwordAttackSoundMessage::decode, SwordAttackSoundMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(9, LightningSlashSoundMessage.class, LightningSlashSoundMessage::encode, LightningSlashSoundMessage::decode, LightningSlashSoundMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(10, ExostriderSoundMessage.class, ExostriderSoundMessage::encode, ExostriderSoundMessage::decode, ExostriderSoundMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(11, CinematicMotionMessage.class, CinematicMotionMessage::encode, CinematicMotionMessage::decode, CinematicMotionMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(12, SlashArtScreenEffectMessage.class, SlashArtScreenEffectMessage::encode, SlashArtScreenEffectMessage::decode, SlashArtScreenEffectMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(13, SlashArtImpactShakeMessage.class, SlashArtImpactShakeMessage::encode, SlashArtImpactShakeMessage::decode, SlashArtImpactShakeMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        INSTANCE.registerMessage(14, SlashArtRadialMessage.class, SlashArtRadialMessage::encode, SlashArtRadialMessage::decode, SlashArtRadialMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
}
