package com.starfantasy.slashart.entity;

import com.starfantasy.slashart.registry.CSAEntityRegistry;
import mods.flammpfeil.slashblade.entity.EntityDrive;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages;

public final class SlashDriveEntity extends EntityDrive {
    public SlashDriveEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    public SlashDriveEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(CSAEntityRegistry.SLASH_DRIVE.get(), level);
    }
}
