package com.starfantasy.slashart.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class DefierThornConfigMigration {
    public static void migrate(Path configDirectory){
        Path legacy=configDirectory.resolve("starfantasy_slashblade/defier_thorn.toml");
        if(!Files.isRegularFile(legacy))return;
        try(var source=CommentedFileConfig.builder(legacy).sync().build()){
            source.load();
            var se=new LinkedHashMap<String,Object>();
            Object multipliers=source.get("carve_my_forms.recall_damage_multipliers");
            if(isOldDefault(multipliers))multipliers=CarveMyFormsConfig.DEFAULT_DAMAGE;
            if(multipliers!=null)se.put("carve_my_forms.recall_damage_multipliers",multipliers);
            var sa=new LinkedHashMap<String,Object>();
            for(String suffix:List.of("damage_multiplier","cooldown_ticks","super.damage_multiplier",
                    "super.cooldown_ticks","super.hit_count","super.destroy_terrain")){
                String key="bear_their_names."+suffix;Object value=source.get(key);
                if(value!=null)sa.put(key,value);
            }
            Path backup=Files.createTempFile(legacy.getParent(),"defier_thorn-pre-split-",".toml.bak");
            Files.copy(legacy,backup,StandardCopyOption.REPLACE_EXISTING);
            writeMissing(configDirectory.resolve(CarveMyFormsConfig.PATH),se);
            writeMissing(configDirectory.resolve(BearTheirNamesConfig.PATH),sa);
            source.close();
            Files.delete(legacy);
            StarFantasySlashArtMod.LOGGER.info("Split defier_thorn config; preserved legacy file at {}",backup);
        }catch(Exception error){
            StarFantasySlashArtMod.LOGGER.error("Could not split defier_thorn config; original retained for retry",error);
            throw new IllegalStateException("Could not migrate defier_thorn configuration",error);
        }
    }
    private static boolean isOldDefault(Object value){
        if(!(value instanceof List<?> list)||list.size()!=3)return false;
        double[] old={1,2,6};
        for(int i=0;i<3;i++)if(!(list.get(i) instanceof Number n)||n.doubleValue()!=old[i])return false;
        return true;
    }
    private static void writeMissing(Path target,Map<String,Object> values)throws IOException{
        if(Files.exists(target)){
            if(!Files.isRegularFile(target))throw new IOException("Config target is not a file: "+target);
            try(var existing=CommentedFileConfig.builder(target).sync().build()){existing.load();}
            return;
        }
        Files.createDirectories(target.getParent());
        Path temporary=Files.createTempFile(target.getParent(),"config-split-",".tmp.toml");
        try{
            try(var output=CommentedFileConfig.builder(temporary).sync().build()){
                values.forEach(output::set);output.save();
            }
            Files.move(temporary,target);
        }finally{Files.deleteIfExists(temporary);}
    }
    private DefierThornConfigMigration(){}
}
