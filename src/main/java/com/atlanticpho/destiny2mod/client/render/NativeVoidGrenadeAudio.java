package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** The local caster receives one authoritative release. Tracking snapshots for
 * other players do not distinguish a past release from a live one. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeVoidGrenadeAudio {
    record Work(ResourceLocation profile,NativeSolarWork6.Definition source){}
    private record Playing(AbstractClientPlayer owner,NativeSolarMcAudioPlayback voice){}
    private static final List<Playing> active=new ArrayList<>();
    private static Map<Long,Work> works=Map.of();

    static void prepare(ResourceLocation id,JsonObject root,Map<Long,Work> result)throws IOException{
        var policy=root.getAsJsonObject("host_policy");
        if(policy==null||!policy.has("void_grenade_release")||!policy.get("void_grenade_release").getAsBoolean())return;
        var rows=root.getAsJsonArray("works");
        for(var element:rows){
            var row=element.getAsJsonObject();
            var routes=new ArrayList<NativeSolarWork6.Route>();
            for(var item:row.getAsJsonArray("routes")){
                var route=item.getAsJsonObject();
                routes.add(new NativeSolarWork6.Route(route.get("offset").getAsInt(),route.get("kind").getAsInt(),hex(route,"socket_name")));
            }
            var parameters=new ArrayList<NativeSolarWork6.Parameter>();
            for(var item:row.getAsJsonArray("parameters")){
                var p=item.getAsJsonObject();
                parameters.add(new NativeSolarWork6.Parameter(p.get("offset").getAsInt(),hex(p,"name"),p.get("bound_input").getAsInt()));
            }
            var work=new NativeSolarWork6.Definition(hex(row,"sequence"),row.get("work").getAsInt(),
                    row.get("offset").getAsInt(),hex(row,"sound"),hex(row,"entry_event"),hex(row,"companion_event"),routes,parameters);
            result.put(row.get("inventory_hash").getAsLong(),new Work(id,work));
        }
    }
    private static int hex(JsonObject row,String name){return Integer.parseUnsignedInt(row.get(name).getAsString(),16);}
    static void install(Map<Long,Work> next){clear();works=Map.copyOf(next);}
    public static void release(AbstractClientPlayer player,long inventory,long cast){
        var w=works.get(inventory);
        if(w==null||player==null||player!=Minecraft.getInstance().player)return;
        var audio=new NativeSolarMcAudioPlayback(player,cast^inventory,w.profile,player::getEyePosition);
        var relation=new NativeSolarWork6.ParameterValue(0xE729F6E8,NativeFistsFactionRelationship.sample(player,player).value());
        try{
            audio.playOneShot(w.source,null,NativeSolarAudioParameters.ownedWork6(List.of(relation),-1,null));
            active.add(new Playing(player,audio));
        }catch(RuntimeException error){audio.close();throw error;}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        for(var it=active.iterator();it.hasNext();){
            var play=it.next();
            if(play.owner==mc.player&&mc.level==play.owner.level()&&play.owner.isAlive()&&!play.owner.isRemoved()){
                if(mc.isPaused())continue;
                play.voice.frame(.05f);
                if(!play.voice.idle())continue;
            }
            play.voice.close();it.remove();
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private static void clear(){for(var item:active)item.voice.close();active.clear();}
    private NativeVoidGrenadeAudio(){}
}
