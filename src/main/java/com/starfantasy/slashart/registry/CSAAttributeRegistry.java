package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = StarFantasySlashArtMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CSAAttributeRegistry {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, StarFantasySlashArtMod.MODID);
    public static final RegistryObject<Attribute> X_DRIVE_EX_MOVEMENT_LIMIT = ATTRIBUTES.register("x_drive_ex_movement_limit",
            () -> new RangedAttribute("attribute.starfantasy_slashblade.x_drive_ex_movement_limit", -1, -1, Double.MAX_VALUE).setSyncable(true));

    private CSAAttributeRegistry() {}

    @SubscribeEvent
    public static void addPlayerAttribute(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, X_DRIVE_EX_MOVEMENT_LIMIT.get());
    }
}
