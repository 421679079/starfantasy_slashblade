package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.util.stream.Collectors;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.SlashBladeCreativeGroup;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = StarFantasySlashArtMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CSACreativeTabRegistry {
    public static final ResourceLocation TAB_ID = StarFantasySlashArtMod.id("slashblade");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB, StarFantasySlashArtMod.CONTENT_NAMESPACE);
    public static final RegistryObject<CreativeModeTab> SLASHBLADE = TABS.register("slashblade", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.star_fantasy.slashblade"))
            .icon(CSACreativeTabRegistry::polestarIcon)
            .withTabsAfter(SlashBladeCreativeGroup.SLASHBLADE_GROUP.getId())
            .displayItems((parameters, output) -> SlashBlade.getSlashBladeDefinitionRegistry(parameters.holders())
                    .listElements()
                    .filter(holder -> TAB_ID.equals(holder.value().getCreativeGroup()))
                    .sorted(SlashBladeDefinition.COMPARATOR)
                    .forEach(holder -> {
                        ItemStack blade = holder.value().getBlade();
                        if (!blade.isEmpty()) output.accept(blade);
                    }))
            .build());

    private static ItemStack polestarIcon() {
        ItemStack icon = new ItemStack(SlashBladeItems.SLASHBLADE.get());
        icon.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            state.setTranslationKey("item.slashblade.everbright_polestar");
            state.setModel(new ResourceLocation("slashblade", "model/everbright_polestar.obj"));
            state.setTexture(new ResourceLocation("slashblade", "model/everbright_polestar.png"));
            state.setColorCode(13668570);
        });
        return icon;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void removeFromDefaultTab(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().location().equals(SlashBladeCreativeGroup.SLASHBLADE_GROUP.getId())) return;
        var names = SlashBlade.getSlashBladeDefinitionRegistry(event.getParameters().holders()).listElements()
                .filter(holder -> TAB_ID.equals(holder.value().getCreativeGroup()))
                .map(holder -> holder.value().getTranslationKey()).collect(Collectors.toSet());
        var entries = event.getEntries().iterator();
        while (entries.hasNext()) {
            ItemStack stack = entries.next().getKey();
            if (stack.getItem() instanceof ItemSlashBlade && names.contains(stack.getDescriptionId())) entries.remove();
        }
    }

    private CSACreativeTabRegistry() {}
}
