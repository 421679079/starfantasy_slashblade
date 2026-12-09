package com.starfantasy.slashart.entity;

import net.minecraft.world.entity.Entity;

public interface SharedBladeVisual {
    boolean starFantasy$usesLibraryVisual();
    void starFantasy$setLibraryVisual(boolean enabled);

    static void enable(Entity entity) {
        if (entity != null) ((SharedBladeVisual) entity).starFantasy$setLibraryVisual(true);
    }
}
