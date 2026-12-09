package com.starfantasy.slashart.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import net.minecraftforge.common.ForgeConfigSpec;

public final class BladeConfigMigration {
    private static final String OLD_CROWN="starfantasy_slashblade/defier_thorn.toml";
    private static final String OLD_WINGS="starfantasy_slashblade/special_effect/light_wings.toml";
    private record Plan(Path target,Path staged,byte[] original,ForgeConfigSpec spec) {}

    public static void migrate(Path configDirectory) {
        Path root=configDirectory.toAbsolutePath().normalize();
        Map<Path,Map<List<String>,Object>> sources=new LinkedHashMap<>();
        List<Plan> plans=new ArrayList<>();
        List<Plan> committed=new ArrayList<>();
        Map<Path,Path> retired=new LinkedHashMap<>();
        Set<Path> reusedBackups=new HashSet<>();
        try {
            for (var group:BladeConfigLayout.groups())
                for (String old:group.legacyPaths()) readLegacy(root.resolve(old),sources);
            readLegacy(root.resolve(OLD_CROWN),sources);
            readLegacy(root.resolve(OLD_WINGS),sources);
            boolean insertQuestion = needsQuestionSection(root.resolve("starfantasy_slashblade/special_effect/denia.toml"));
            if (sources.isEmpty() && !insertQuestion) return;

            for (var group:BladeConfigLayout.groups()) {
                boolean orderQuestion = insertQuestion && group.spec() == SpecialEffectConfig.FIRE_BLADE_SPEC;
                boolean crown=group.path().endsWith("/defier_thorn.toml");
                boolean wings=group.spec()==DayBreakConfig.SPEC;
                if (group.legacyPaths().stream().noneMatch(p->sources.containsKey(root.resolve(p)))
                        && !(crown&&sources.containsKey(root.resolve(OLD_CROWN)))
                        && !(wings&&sources.containsKey(root.resolve(OLD_WINGS))) && !orderQuestion) continue;
                Path target=root.resolve(group.path());
                if (Files.exists(target)&&!Files.isRegularFile(target)) throw new IOException("Config target is not a file: "+target);
                byte[] original=Files.exists(target)?Files.readAllBytes(target):null;
                Files.createDirectories(target.getParent());
                Path staged=Files.createTempFile(target.getParent(),"blade-layout-",".tmp.toml");
                plans.add(new Plan(target,staged,original,group.spec()));
                if (original!=null) Files.write(staged,original);
                var configBuilder = CommentedFileConfig.builder(staged).sync();
                if (orderQuestion) configBuilder.preserveInsertionOrder();
                try (var output=configBuilder.build()) {
                    output.load();
                    for (String old:group.legacyPaths())
                        mergeMissing(output,group.spec(),sources.get(root.resolve(old)));
                    if (crown) mergeMissing(output,group.spec(),oldCrown(sources.get(root.resolve(OLD_CROWN))));
                    if (wings) mergeMissing(output,group.spec(),oldWings(sources.get(root.resolve(OLD_WINGS))));
                    if (orderQuestion) {
                        Object banquetEx = output.get("banquet_ex");
                        output.valueMap().remove("banquet_ex");
                        output.set("we_who_question", output.createSubConfig());
                        output.set("banquet_ex", banquetEx);
                    }
                    group.spec().correct(output);
                    output.save();
                }
            }

            for (Plan plan:plans) {
                replace(plan.staged(),plan.target());
                committed.add(plan);
            }
            for (Plan plan:plans) try (var installed=CommentedFileConfig.builder(plan.target()).sync().build()) {
                installed.load();
                if (!plan.spec().isCorrect(installed)) throw new IOException("Installed config failed validation: "+plan.target());
            }
            for (Path source:sources.keySet()) {
                Path backup=backupPath(source);
                if (Files.exists(backup)) {
                    if (!Files.isRegularFile(backup)||Files.mismatch(source,backup)!=-1)
                        throw new IOException("Adjacent backup changed during migration: "+backup);
                    Files.delete(source);reusedBackups.add(source);
                } else Files.move(source,backup);
                retired.put(source,backup);
            }
            if (!sources.isEmpty()) StarFantasySlashArtMod.LOGGER.info("Grouped blade configurations; migrated originals retained as adjacent .bak files");
        } catch (Exception error) {
            for (Plan plan:committed) try {
                if (plan.original()==null) Files.deleteIfExists(plan.target());
                else Files.write(plan.target(),plan.original());
            } catch (IOException rollback) { error.addSuppressed(rollback); }
            for (var entry:retired.entrySet()) try {
                if (!Files.exists(entry.getKey())) {
                    if (reusedBackups.contains(entry.getKey())) Files.copy(entry.getValue(),entry.getKey());
                    else Files.move(entry.getValue(),entry.getKey());
                }
            } catch (IOException rollback) { error.addSuppressed(rollback); }
            throw new IllegalStateException("Could not regroup blade configurations; originals retained for retry",error);
        } finally {
            for (Plan plan:plans) try { Files.deleteIfExists(plan.staged()); }
            catch (IOException error) { StarFantasySlashArtMod.LOGGER.warn("Could not remove config migration temporary file {}",plan.staged(),error); }
        }
    }

    private static Path backupPath(Path source) throws IOException {
        for (int index=0;index<Integer.MAX_VALUE;index++) {
            Path candidate=source.resolveSibling(source.getFileName()+(index==0?".bak":"."+index+".bak"));
            if (!Files.exists(candidate)) return candidate;
            if (Files.isRegularFile(candidate)&&Files.mismatch(source,candidate)==-1) return candidate;
        }
        throw new IOException("No available adjacent backup path for "+source);
    }

    private static boolean needsQuestionSection(Path path) {
        if (!Files.isRegularFile(path)) return false;
        try (var input = CommentedFileConfig.builder(path).sync().build()) {
            input.load();
            return input.contains("banquet_ex") && !input.contains("we_who_question");
        }
    }

    private static void readLegacy(Path path,Map<Path,Map<List<String>,Object>> sources) throws IOException {
        if (!Files.exists(path)) return;
        if (!Files.isRegularFile(path)) throw new IOException("Legacy config is not a file: "+path);
        try (var file=CommentedFileConfig.builder(path).sync().build()) {
            file.load();
            var leaves=new LinkedHashMap<List<String>,Object>();
            flatten(file,List.of(),leaves);sources.put(path,leaves);
        }
    }
    private static void flatten(UnmodifiableConfig config,List<String> prefix,Map<List<String>,Object> leaves) {
        for (var entry:config.valueMap().entrySet()) {
            var path=new ArrayList<>(prefix);path.add(entry.getKey());
            if (entry.getValue() instanceof UnmodifiableConfig child) flatten(child,path,leaves);
            else leaves.put(List.copyOf(path),entry.getValue());
        }
    }
    private static void mergeMissing(CommentedFileConfig output,ForgeConfigSpec spec,Map<List<String>,Object> values) {
        if (values==null) return;
        for (var entry:values.entrySet())
            if (spec.getSpec().get(entry.getKey()) instanceof ForgeConfigSpec.ValueSpec && !output.contains(entry.getKey()))
                output.set(entry.getKey(),entry.getValue() instanceof List<?> list?new ArrayList<>(list):entry.getValue());
    }
    private static Map<List<String>,Object> oldCrown(Map<List<String>,Object> input) {
        if (input==null) return null;
        var result=new LinkedHashMap<>(input);
        var key=List.of("carve_my_forms","recall_damage_multipliers");
        if (result.get(key) instanceof List<?> list && list.size()==3
                && list.get(0) instanceof Number a && a.doubleValue()==1
                && list.get(1) instanceof Number b && b.doubleValue()==2
                && list.get(2) instanceof Number c && c.doubleValue()==6)
            result.put(key,CarveMyFormsConfig.DEFAULT_DAMAGE);
        return result;
    }
    private static Map<List<String>,Object> oldWings(Map<List<String>,Object> input) {
        if (input==null) return null;
        Map<List<String>,Object> result=new LinkedHashMap<>();
        for (String key:List.of("required_level","collision_damage_multiplier","durability_per_second")) {
            Object value=input.get(List.of("light_wings",key));
            if (value==null) continue;
            if (key.equals("collision_damage_multiplier")&&value instanceof Number n&&n.doubleValue()==5) value=3D;
            result.put(List.of("day_break","light_wings",key),value);
        }
        return result;
    }
    static void replace(Path staged,Path target) throws IOException {
        try { Files.move(staged,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException unsupported) { Files.move(staged,target,StandardCopyOption.REPLACE_EXISTING); }
    }
    private BladeConfigMigration() {}
}
