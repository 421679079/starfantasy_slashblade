package com.starfantasy.slashart.network;

import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import java.util.function.Supplier;
import mods.flammpfeil.slashblade.event.BladeMotionEvent;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record CinematicMotionMessage(int entityId, ResourceLocation combo, long started) {
    public static void encode(CinematicMotionMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId); buffer.writeResourceLocation(message.combo); buffer.writeLong(message.started);
    }
    public static CinematicMotionMessage decode(FriendlyByteBuf buffer) {
        return new CinematicMotionMessage(buffer.readVarInt(), buffer.readResourceLocation(), buffer.readLong());
    }
    public static void handle(CinematicMotionMessage message, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.apply(message)));
        context.setPacketHandled(true);
    }
    private static final class ClientHandler {
        static void apply(CinematicMotionMessage message) {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null || !(level.getEntity(message.entityId) instanceof net.minecraft.world.entity.LivingEntity user)) return;
            user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
                if (ComboStateRegistry.REGISTRY.get().getValue(message.combo) == null) return;
                state.setComboSeq(message.combo); state.setLastActionTime(message.started); state.setOnClick(false);
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new BladeMotionEvent(user, message.combo, message.started));
                if (ComboStateRegistry.NONE.getId().equals(message.combo)) {
                    mods.flammpfeil.slashblade.event.client.UserPoseOverrider.resetRot(user);
                    if (net.minecraftforge.fml.ModList.get().isLoaded("playeranimator")
                            && user instanceof net.minecraft.client.player.AbstractClientPlayer player)
                        dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAnimLayer(player).removeLayer(0);
                }
            });
        }
    }
}
