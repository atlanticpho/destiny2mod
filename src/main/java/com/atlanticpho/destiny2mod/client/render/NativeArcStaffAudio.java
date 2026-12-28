package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Original Arc Staff Work3 unconditional action0D4EA3FB only. Both current
 * source variants have the same Work bytes, placement and sound event. Their
 * native chooser is not inferred. Remaining event layers stay unadmitted. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeArcStaffAudio {
    private static final long STAFF=3769507633L;
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/staff_audio_layer.json");
    private static final String PROFILE_SHA256="1a63614533bd448568e938bde35a95d5af9e5beac3890f6c064fe4c021a6da22";
    private static NativeSolarWork6.Definition source;
    private static ClientLevel world;
    private record Ledger(Entity owner,long cast){}
    private static final Map<Integer,Ledger> LEDGERS=new HashMap<>();
    private static final Map<Integer,Voice> VOICES=new HashMap<>();
    public record SourceEvent(Entity owner,long identity,long inventory,int sequence,int work,String phase){}
    /** Actual dispatch evidence; this is not a listening acceptance result. */
    public static boolean supports(long inventory){return inventory==STAFF;}
    private static int hex(JsonObject row,String name){return Integer.parseUnsignedInt(row.get(name).getAsString(),16);}
    private static NativeSolarWork6.Definition prepare(ResourceManager manager)throws IOException {
        com.google.gson.JsonObject root;
        try(var input=manager.openAsReader(PROFILE)){root=JsonParser.parseReader(input).getAsJsonObject();}
        JsonObject row=null;
        for(var value:root.getAsJsonArray("works")){
            var candidate=value.getAsJsonObject();int sequence=hex(candidate,"sequence");
            if(sequence==0x80C3A3B9){row=candidate;break;}
        }
        var routes=new ArrayList<NativeSolarWork6.Route>();
        for(var value:row.getAsJsonArray("routes")){var r=value.getAsJsonObject();routes.add(new NativeSolarWork6.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),hex(r,"socket_name")));}
        var parameters=new ArrayList<NativeSolarWork6.Parameter>();
        for(var value:row.getAsJsonArray("parameters")){
            var p=value.getAsJsonObject();parameters.add(new NativeSolarWork6.Parameter(p.get("offset").getAsInt(),hex(p,"name"),p.get("bound_input").getAsInt()));
        }
        return new NativeSolarWork6.Definition(0x80C3A3B9,3,22552,0x80D4B33A,0xC5B25E2E,NativeSolarWork6.EMPTY_NAME,routes,parameters);
    }
    private static void syncWorld(){var current=Minecraft.getInstance().level;if(world!=current){clear();world=current;}}
    private static boolean present(Entity owner){return world!=null&&owner.level()==world&&world.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved();}
    private static double ordinal(){var mc=Minecraft.getInstance();return NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));}
    /** Called only by the server paid-event packet; catalogue preview has no path here. */
    public static void startPaid(Entity owner,long identity,long inventory){
        syncWorld();if(!supports(inventory)||owner==null||!present(owner)||!GuardianActionIdentity.valid(identity))return;
        long cast=GuardianActionIdentity.cast(identity);var previous=LEDGERS.get(owner.getId());
        if(previous!=null&&previous.owner()==owner&&cast<=previous.cast())return;
        LEDGERS.put(owner.getId(),new Ledger(owner,cast));var old=VOICES.remove(owner.getId());if(old!=null)old.close("replaced");
        try{var voice=new Voice(owner,identity);VOICES.put(owner.getId(),voice);voice.start();}
        catch(RuntimeException error){var failed=VOICES.remove(owner.getId());if(failed!=null)failed.close("failed");Destiny2Mod.LOGGER.error("Original Arc Staff audio layer failed for cast {}",identity,error);}
    }
    private static void terminal(Entity owner,long identity,boolean stop){
        syncWorld();if(owner==null||!GuardianActionIdentity.valid(identity))return;
        long cast=GuardianActionIdentity.cast(identity);var previous=LEDGERS.get(owner.getId());
        if(previous==null||previous.owner()!=owner||cast>previous.cast())LEDGERS.put(owner.getId(),new Ledger(owner,cast));
        var voice=VOICES.get(owner.getId());
        if(voice!=null&&voice.owner==owner&&GuardianActionIdentity.cast(voice.identity)==cast){
            if(stop){VOICES.remove(owner.getId());voice.close("stop");}
            else voice.event("cast_end_source_tail");
        }
    }
    /** The source has no companion event. A normal cast end retains its emitted tail. */
    public static void end(Entity owner,long identity){terminal(owner,identity,false);}
    public static void stop(Entity owner,long identity){terminal(owner,identity,true);}
    public static void clear(){for(var voice:VOICES.values())voice.close("clear");VOICES.clear();LEDGERS.clear();world=null;}
    private static void reload(NativeSolarWork6.Definition prepared){for(var voice:VOICES.values())voice.close("reload");VOICES.clear();source=prepared;}
    private static void advance(){
        syncWorld();var mc=Minecraft.getInstance();if(world==null||mc.isPaused())return;double now=ordinal();
        for(var iterator=VOICES.values().iterator();iterator.hasNext();){
            var voice=iterator.next();if(!present(voice.owner)){voice.close("owner_retired");iterator.remove();continue;}
            voice.audio.frame((float)(Math.max(0,now-voice.last)/20));voice.last=now;
            if(voice.audio.idle()){voice.close("source_finished");iterator.remove();}
        }
        LEDGERS.entrySet().removeIf(e->!present(e.getValue().owner()));
    }
    private static final class Voice {
        final Entity owner;final long identity;final NativeSolarMcAudioPlayback audio;double last;
        Voice(Entity owner,long identity){this.owner=owner;this.identity=identity;last=ordinal();audio=new NativeSolarMcAudioPlayback(owner,identity,PROFILE,owner::position);}
        void start(){
            // Retain the source parameter in the definition; the selected original
            // action and full leaf ancestry do not consume it. No value is guessed.
            audio.playOneShot(source,null,NativeSolarAudioParameters.ownedWork6(List.of(),-1,null));
            event("start");
        }
        void close(String phase){audio.close();event(phase);}
        void event(String phase){}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){advance();}
    @SubscribeEvent public static void render(RenderFrameEvent.Pre event){advance();}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Resources {
        @SubscribeEvent public static void reload(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event){
            // Retain paid-cast high water marks so resource reload cannot replay
            // an already consumed activation; the shared decoder reloads separately.
            event.registerReloadListener(new SimplePreparableReloadListener<NativeSolarWork6.Definition>(){
                @Override protected NativeSolarWork6.Definition prepare(ResourceManager manager,ProfilerFiller profiler){
                    try{return NativeArcStaffAudio.prepare(manager);}catch(IOException error){throw new IllegalStateException("Could not prepare original Arc audio",error);}
                }
                @Override protected void apply(NativeSolarWork6.Definition prepared,ResourceManager manager,ProfilerFiller profiler){NativeArcStaffAudio.reload(prepared);}
            });
        }
    }
    private NativeArcStaffAudio(){}
}
