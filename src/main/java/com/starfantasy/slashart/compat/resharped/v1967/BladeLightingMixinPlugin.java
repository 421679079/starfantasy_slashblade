package com.starfantasy.slashart.compat.resharped.v1967;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.logging.Level;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class BladeLightingMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        var loadingMods = LoadingModList.get();
        var slashBlade = loadingMods == null ? null : loadingMods.getModFileById("slashblade");
        String version = slashBlade == null ? "missing" : slashBlade.getMods().stream()
                .filter(mod -> "slashblade".equals(mod.getModId()))
                .map(mod -> mod.getVersion().toString())
                .findFirst().orElse("missing");

        boolean apply = "1.9.67".equals(version);
        MixinService.getService().getLogger("starfantasy_slashblade").log(Level.INFO,
                "SlashBlade {}: blade lighting fix {}.", version, apply ? "enabled" : "skipped");
        return apply;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
