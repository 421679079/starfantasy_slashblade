package com.starfantasy.slashart.config;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

public final class SwordBuffSetting {
    public record Effect(MobEffect type,int amplifier){}
    private final ForgeConfigSpec.ConfigValue<List<? extends String>> value;
    private List<? extends String> previous;
    private List<Effect> cached=List.of();
    public SwordBuffSetting(ForgeConfigSpec.Builder builder,String key,String comment,String defaultEffect,int level){
        this(builder,key,comment,defaultEffect,level,"列表格式参考：[\"minecraft:strength:1\", \"minecraft:speed:1\"]，允许多效果，允许为空");
    }
    public SwordBuffSetting(ForgeConfigSpec.Builder builder,String key,String comment,String defaultEffect,int level,String formatComment){
        value=builder.comment(comment,formatComment)
            .defineListAllowEmpty(List.of(key),()->List.of(defaultEffect+":"+level),v->v instanceof String);
    }
    public List<Effect> effects(){
        var current=value.get();
        if(previous==null||!previous.equals(current)){
            cached=parse(current);previous=List.copyOf(current);
        }
        return cached;
    }
    public static List<Effect> parse(List<? extends String> values){
        var merged=new LinkedHashMap<MobEffect,Integer>();
        for(String raw:values){
            try{
                int separator=raw.lastIndexOf(':');
                if(separator<=0)throw new IllegalArgumentException("expected effect ID:level");
                var id=ResourceLocation.tryParse(raw.substring(0,separator).trim());
                int level=Integer.parseInt(raw.substring(separator+1).trim());
                if(id==null||!ForgeRegistries.MOB_EFFECTS.containsKey(id)||level<1||level>256)throw new IllegalArgumentException("unknown effect or invalid level");
                merged.merge(ForgeRegistries.MOB_EFFECTS.getValue(id),level-1,Math::max);
            }catch(RuntimeException invalid){
                StarFantasySlashArtMod.LOGGER.warn("Ignoring sword buff entry '{}': {}",raw,invalid.getMessage());
            }
        }
        return merged.entrySet().stream().map(e->new Effect(e.getKey(),e.getValue())).toList();
    }
}
