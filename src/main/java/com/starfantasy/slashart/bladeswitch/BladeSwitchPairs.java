package com.starfantasy.slashart.bladeswitch;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.BladeSwitchConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

public final class BladeSwitchPairs {
    private static final List<Pair> PAIRS=List.of(
            pair("denia_4","denia_4_ex"), pair("denia_5","denia_5_ex"),
            pair("march7th_4","march7th_4_ex"),
            pair("fire_fly_4","fire_fly_4_ex"),pair("everbright_polestar","everbright_polestar_light_wings"));
    private static Pair pair(String a,String b){return new Pair(new ResourceLocation("slashblade",a),new ResourceLocation("slashblade",b));}
    public static List<Pair> pairs(){return PAIRS;}
    public static Optional<ResourceLocation> resolveTargetBlade(ResourceLocation current){
        return resolveTargetBlade(current, BladeSwitchConfig.customPairs());
    }
    public static Optional<ResourceLocation> resolveTargetBlade(ResourceLocation current,List<Pair> custom){
        for(var pair:PAIRS){
            if(pair.bladeA.equals(current))return Optional.of(pair.bladeB);
            if(pair.bladeB.equals(current))return Optional.of(pair.bladeA);
        }
        for(var pair:custom){
            if(pair.bladeA.equals(current))return Optional.of(pair.bladeB);
            if(pair.bladeB.equals(current))return Optional.of(pair.bladeA);
        }
        return Optional.empty();
    }
    public static List<Pair> parseCustomPairs(List<? extends String> entries){
        var reserved=new HashSet<ResourceLocation>();
        for(var pair:PAIRS){reserved.add(pair.bladeA);reserved.add(pair.bladeB);}
        var used=new HashSet<ResourceLocation>();
        var accepted=new ArrayList<Pair>();
        for(String entry:entries){
            String[] ids=entry.split("\\|",-1);
            ResourceLocation a=ids.length==2?ResourceLocation.tryParse(ids[0].trim()):null;
            ResourceLocation b=ids.length==2?ResourceLocation.tryParse(ids[1].trim()):null;
            String reason;
            if(a==null||b==null||ids[0].isBlank()||ids[1].isBlank()||a.equals(b))
                reason="invalid pair; expected two different blade IDs separated by |";
            else if(reserved.contains(a)||reserved.contains(b))
                reason="a blade belongs to a built-in switch pair";
            else if(used.contains(a)||used.contains(b))
                reason="a blade is already used by an earlier custom pair";
            else{
                accepted.add(new Pair(a,b));used.add(a);used.add(b);continue;
            }
            StarFantasySlashArtMod.LOGGER.warn("Ignoring blade_switch entry '{}': {}",entry,reason);
        }
        return List.copyOf(accepted);
    }
    public record Pair(ResourceLocation bladeA,ResourceLocation bladeB){}
    private BladeSwitchPairs(){}
}
