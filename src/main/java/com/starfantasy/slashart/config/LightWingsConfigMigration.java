package com.starfantasy.slashart.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.nio.file.*;
import java.util.List;

public final class LightWingsConfigMigration {
    public static void migrate(Path configDirectory){
        Path legacy=configDirectory.resolve("starfantasy_slashblade/special_effect/light_wings.toml");
        if(!Files.isRegularFile(legacy))return;
        Path target=configDirectory.resolve(DayBreakConfig.PATH),temporary=null;
        try(var source=CommentedFileConfig.builder(legacy).sync().build()){
            source.load();
            Path backup=Files.createTempFile(legacy.getParent(),"light_wings-pre-merge-",".toml.bak");
            Files.copy(legacy,backup,StandardCopyOption.REPLACE_EXISTING);
            if(Files.exists(target))Files.copy(target,Files.createTempFile(target.getParent(),"day_break-pre-merge-",".toml.bak"),StandardCopyOption.REPLACE_EXISTING);
            temporary=Files.createTempFile(target.getParent(),"day_break-merge-",".tmp.toml");
            if(Files.exists(target))Files.copy(target,temporary,StandardCopyOption.REPLACE_EXISTING);
            try(var output=CommentedFileConfig.builder(temporary).sync().build()){
                output.load();
                for(String key:List.of("required_level","collision_damage_multiplier","durability_per_second")){
                    String merged="day_break.light_wings."+key;
                    if(output.contains(merged))continue;
                    Object value=source.get("light_wings."+key);
                    if(key.equals("collision_damage_multiplier")&&value instanceof Number n&&n.doubleValue()==5.0)value=3.0;
                    if(value!=null)output.set(merged,value);
                }
                DayBreakConfig.SPEC.correct(output);output.save();
            }
            try{Files.move(temporary,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException unsupported){Files.move(temporary,target,StandardCopyOption.REPLACE_EXISTING);}
            source.close();Files.delete(legacy);
            StarFantasySlashArtMod.LOGGER.info("Merged light_wings into day_break config; legacy backup: {}",backup);
        }catch(Exception error){
            throw new IllegalStateException("Could not merge light_wings configuration",error);
        }finally{
            if(temporary!=null)try{Files.deleteIfExists(temporary);}catch(java.io.IOException error){StarFantasySlashArtMod.LOGGER.warn("Could not remove config merge temporary file {}",temporary,error);}
        }
    }
    private LightWingsConfigMigration(){}
}
