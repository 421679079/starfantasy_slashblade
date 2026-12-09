package com.starfantasy.slashart.mechanic;

import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class FireflyBladeMigration {
    private static final String DONE="StarFantasyFireflyNova";
    public static void migrate(ItemStack blade){
        if(blade.isEmpty()||!(blade.getItem() instanceof ItemSlashBlade))return;
        if(blade.getTag()!=null&&blade.getTag().getBoolean(DONE))return;
        String key=blade.getDescriptionId();
        if(!key.matches("item\\.slashblade\\.fire_fly_[1-4](_ex)?"))return;
        blade.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(s->{
            if((s.getColorCode()&0xFFFFFF)==65500)s.setColorCode(0x34EDC5);
            blade.getOrCreateTag().putBoolean(DONE,true);
        });
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.START||e.player.level().isClientSide||e.player.tickCount%20!=0)return;
        for(var stack:e.player.getInventory().items)migrate(stack);
        migrate(e.player.getOffhandItem());
    }
    private FireflyBladeMigration(){}
}
