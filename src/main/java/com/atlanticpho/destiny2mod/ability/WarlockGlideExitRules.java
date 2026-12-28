package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** Original clip lengths; rounding to the integer action protocol is an MC binding. */
public final class WarlockGlideExitRules {
    public record Timing(String context,String source,float sourceTicks,int duration) {}
    record Sources(Map<String,Timing> timings,Map<String,String> weaponFamilies,Timing daybreak) {}
    private static JsonObject read(String name){
        try(var in=WarlockGlideExitRules.class.getResourceAsStream("/assets/destiny2mod/"+name)){
            if(in==null)throw new IllegalStateException("Missing glide exit source "+name);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot read glide exit source",error);}
    }
    private static void profiles(Map<String,Timing> target,JsonObject root){
        for(var value:root.getAsJsonArray("profiles")){
            var row=value.getAsJsonObject();var action=row.getAsJsonObject("actions").getAsJsonObject("glide_deactivate");
            if(action==null)continue;
            String context=row.get("context").getAsString();float sourceTicks=action.get("source_end_ticks").getAsFloat();
            var timing=new Timing(context,action.get("clip").getAsString(),sourceTicks,(int)Math.ceil(sourceTicks));
            target.put(context,timing);
            if(row.has("aliases"))for(var alias:row.getAsJsonArray("aliases"))target.put(alias.getAsString(),timing);
        }
    }
    static Sources loadDefinitions(){
        var timings=new HashMap<String,Timing>();
        profiles(timings,read("guardian_airborne_profiles.json"));
        var daybreak=new HashMap<String,Timing>();
        profiles(daybreak,read("warlock/daybreak_air_profiles.json"));
        var families=new HashMap<String,String>();
        for(var row:read("guardian_weapon_actions.json").getAsJsonObject("profiles").entrySet())
            families.put(row.getKey(),row.getValue().getAsJsonObject().get("body_family").getAsString());
        return new Sources(Map.copyOf(timings),Map.copyOf(families),daybreak.get("daybreak"));
    }
    public static Timing timing(String context){
        var sources=GuardianSkillDefinitions.glideExits();
        if("daybreak".equals(context))return sources.daybreak();
        var timing=sources.timings.get(context+"_warlock");
        if(timing==null)timing=sources.timings.get(context);
        return timing;
    }
    public static Timing timing(ServerPlayer player){
        if(NativeWarlockSuperMovement.granted(player))return GuardianSkillDefinitions.glideExits().daybreak();
        var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
        if(gun==null)return timing("unarmed");
        var id=gun.getGunId(stack);String family=GuardianSkillDefinitions.glideExits().weaponFamilies.get(id.toString());
        if(family==null){
            String type=TimelessAPI.getCommonGunIndex(id).map(index->index.getType()).orElse("").toLowerCase(Locale.ROOT);
            family=switch(type){case "auto_rifle","pulse_rifle","scout_rifle","trace_rifle"->"rifle";case "hand_cannon"->"pistol";case "sniper"->"sniper_rifle";default->type;};
            if(com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)!=null)family="bow";
            if(id.toString().equals("destiny2_gunpack:mindbendersambition"))family="shotgun";
        }
        return timing(family);
    }
    private WarlockGlideExitRules(){}
}
