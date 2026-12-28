package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.StormsEdgeArrivalPacket;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Source Work31's unconditional action2EE23871 only. The other original event
 * layers still need their actual state writers; no bank switch default is chosen.
 * An authoritative successful MC arrival represents related-actor creation.
 * Its fixed anchor and MC listener occlusion remain explicit host adapters. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeStormsEdgeArrivalAudio {
    private static final long INVENTORY=3769507635L;
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/storms_edge_arrival_audio_layer.json");
    private static final String PROFILE_SHA256="1035af98fa2befd5b06ec83c5dccd9691facadf5208a0c75b708dd84bf829c5d";
    private static NativeSolarWork6.Definition source;
    private static ClientLevel world;
    private record Key(Player owner,long session,long cast){}
    private record Ledger(Player owner,long session,long cast,long tick){}
    private static final Map<Integer,Ledger> LEDGERS=new HashMap<>();
    private static final Map<Key,Voice> VOICES=new LinkedHashMap<>();
    /** playback matches the actual PCM stream's containing NativeSolarMcAudioPlayback.
     * A dispatch observation alone is neither nonzero PCM nor listening acceptance. */
    public record SourceEvent(Player owner,long session,long identity,long inventory,int sequence,int work,
            int sourceEvent,int sourceAction,int playback,String phase){}
    private static int hex(JsonObject row,String name){return Integer.parseUnsignedInt(row.get(name).getAsString(),16);}
    private static double ordinal(){var mc=Minecraft.getInstance();return NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));}
    private static NativeSolarWork6.Definition prepare(net.minecraft.server.packs.resources.ResourceManager manager)throws IOException {
        com.google.gson.JsonObject root;
        try(var input=manager.openAsReader(PROFILE)){root=JsonParser.parseReader(input).getAsJsonObject();}
        var row=root.getAsJsonArray("works").get(0).getAsJsonObject();
        var routes=new ArrayList<NativeSolarWork6.Route>();
        for(var value:row.getAsJsonArray("routes")){var r=value.getAsJsonObject();routes.add(new NativeSolarWork6.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),hex(r,"socket_name")));}
        var parameters=new ArrayList<NativeSolarWork6.Parameter>();
        for(var value:row.getAsJsonArray("parameters")){
            var p=value.getAsJsonObject();int name=hex(p,"name"),bound=p.get("bound_input").getAsInt();
            parameters.add(new NativeSolarWork6.Parameter(p.get("offset").getAsInt(),name,bound));
        }
        return new NativeSolarWork6.Definition(0x80C34AF5,31,33576,0x80D4B517,0x7EB191E2,NativeSolarWork6.EMPTY_NAME,routes,parameters);
    }
    private static boolean present(Player owner){return world!=null&&owner.level()==world&&world.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved()&&!owner.isSpectator();}
    private static void syncWorld(){var actual=Minecraft.getInstance().level;if(world!=actual){clear();world=actual;}}
    /** Only the successful-arrival S2C handler calls this. Paid throw previews,
     * projectile launch, and remaining-budget packets have no playback path. */
    public static void receive(StormsEdgeArrivalPacket packet){
        syncWorld();if(world==null||!GuardianActionIdentity.valid(packet.castIdentity())
            ||!(world.getEntity(packet.ownerId()) instanceof Player owner))return;
        var previous=LEDGERS.get(owner.getId());var key=new Key(owner,packet.sessionId(),packet.castIdentity());
        // A later arrival may coexist with an earlier emitted tail. An exact
        // cancellation of that older voice must still retire it.
        var existing=VOICES.get(key);
        if(packet.stopped()&&existing!=null&&packet.serverTick()>=existing.packet.serverTick()){
            if(packet.naturalEnd())existing.bodyEnd();
            else{VOICES.remove(key);existing.close("arrival_cancel");}
            return;
        }
        if(previous!=null&&previous.owner()==owner){
            if(packet.sessionId()<previous.session()||packet.castIdentity()<previous.cast())return;
            if(packet.castIdentity()==previous.cast()){
                if(packet.sessionId()!=previous.session()||packet.serverTick()<previous.tick())return;
                return;
            }
        }
        LEDGERS.put(owner.getId(),new Ledger(owner,packet.sessionId(),packet.castIdentity(),packet.serverTick()));
        // Recording a terminal packet before START also prevents later revival.
        if(packet.stopped()||!present(owner))return;
        try{var voice=new Voice(owner,packet);VOICES.put(key,voice);voice.start();}
        catch(RuntimeException error){var failed=VOICES.remove(key);if(failed!=null)failed.close("failed");Destiny2Mod.LOGGER.error("Original Storm arrival audio layer failed for cast {}",packet.castIdentity(),error);}
    }
    private static void advance(){
        syncWorld();if(world==null||Minecraft.getInstance().isPaused())return;double now=ordinal();
        for(var iterator=VOICES.values().iterator();iterator.hasNext();){
            var voice=iterator.next();
            if(!present(voice.owner)){voice.close("owner_retired");iterator.remove();continue;}
            voice.audio.frame((float)(Math.max(0,now-voice.last)/20));voice.last=now;
            if(voice.audio.idle()){voice.close("source_finished");iterator.remove();}
        }
        LEDGERS.entrySet().removeIf(e->e.getValue().owner().isRemoved()||e.getValue().owner().level()!=world);
    }
    public static void clear(){for(var voice:VOICES.values())voice.close("clear");VOICES.clear();LEDGERS.clear();world=null;}
    private static void reload(NativeSolarWork6.Definition prepared){for(var voice:VOICES.values())voice.close("reload");VOICES.clear();source=prepared;}
    private static final class Voice {
        final Player owner;final StormsEdgeArrivalPacket packet;final NativeSolarMcAudioPlayback audio;
        double last;boolean closed,bodyEnded;
        Voice(Player owner,StormsEdgeArrivalPacket packet){
            this.owner=owner;this.packet=packet;last=ordinal();var anchor=new Vec3(packet.x(),packet.y(),packet.z());
            audio=new NativeSolarMcAudioPlayback(owner,packet.castIdentity(),PROFILE,()->anchor);
        }
        void start(){
            // Both source-bound parameters remain in the source definition.
            // Neither has a consumer in this selected action's full ancestry.
            audio.playOneShot(source,null,NativeSolarAudioParameters.ownedWork6(List.of(),-1,null));event("start");
        }
        void close(String phase){if(closed)return;closed=true;audio.close();event(phase);}
        void bodyEnd(){if(bodyEnded)return;bodyEnded=true;event("natural_body_end_source_tail");}
        void event(String phase){}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){advance();}
    @SubscribeEvent public static void render(RenderFrameEvent.Pre event){advance();}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Resources {
        @SubscribeEvent public static void reload(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event){
            // Shared decoded media is invalidated by the existing renderer.
            // Keep cast high-water marks so reload cannot replay a paid arrival.
            event.registerReloadListener(new net.minecraft.server.packs.resources.SimplePreparableReloadListener<NativeSolarWork6.Definition>(){
                @Override protected NativeSolarWork6.Definition prepare(net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){
                    try{return NativeStormsEdgeArrivalAudio.prepare(manager);}catch(IOException error){throw new IllegalStateException("Could not prepare Storm arrival audio",error);}
                }
                @Override protected void apply(NativeSolarWork6.Definition prepared,net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){NativeStormsEdgeArrivalAudio.reload(prepared);}
            });
        }
    }
    private NativeStormsEdgeArrivalAudio(){}
}
