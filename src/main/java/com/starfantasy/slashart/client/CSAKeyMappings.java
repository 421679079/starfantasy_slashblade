package com.starfantasy.slashart.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;

public final class CSAKeyMappings {
    public static final KeyMapping KEY_SWITCH_BLADE = new KeyMapping("key.star_fantasy.switch_blade", (IKeyConflictContext)KeyConflictContext.IN_GAME, KeyModifier.NONE, InputConstants.Type.KEYSYM, 90, "key.category.star_fantasy");

    private CSAKeyMappings() {
    }
}
