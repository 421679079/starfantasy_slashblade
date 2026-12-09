package com.starfantasy.slashart.compat.cataclysm.v331;

import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.logging.Level;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class WadjetMixinPlugin implements IMixinConfigPlugin {
    private static final String LEGACY_MIXIN = "com/starfantasy/cataclysmtweaks/mixin/WadjetMixin.class";

    @Override
    public List<String> getMixins() {
        var loadingMods = LoadingModList.get();
        var cataclysm = loadingMods == null ? null : loadingMods.getModFileById("cataclysm");
        String version = cataclysm == null ? "missing" : cataclysm.getMods().stream()
                .filter(mod -> "cataclysm".equals(mod.getModId()))
                .map(mod -> mod.getVersion().toString())
                .findFirst().orElse("missing");

        var logger = MixinService.getService().getLogger("starfantasy_slashblade");
        boolean apply = "3.31".equals(version);
        var tweaks = apply ? loadingMods.getModFileById("cataclysm_tweaks") : null;
        if (tweaks != null && Files.isRegularFile(tweaks.getFile().findResource(LEGACY_MIXIN))) {
            logger.log(Level.INFO, "Cataclysm {}: Wadjet targeting fix supplied by cataclysm_tweaks.", version);
            return List.of();
        }
        logger.log(Level.INFO,
                "Cataclysm {}: Wadjet targeting fix {}.", version, apply ? "enabled" : "skipped");
        return apply ? List.of("WadjetMixin") : List.of();
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
