package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioListenerInputs;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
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

/** Original immediate Work6 entry actions owned by a paid Arc super. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeArcSuperAudio {
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/super_audio.json");
    private static final String PROFILE_SHA256="c7da90eced880313dcc63c155e017fd3fd325eb20ec11e597f20e566d4813124";
    private static final long STORMTRANCE=1081893460L,CHAOS_REACH=1081893461L;
    private record Root(NativeSolarWork6.Definition definition,NativeSolarWork6.Definition airborne){}
    private static Map<Long,Root> sources=Map.of();
    private static ClientLevel world;
    private static final Map<Integer,Ledger> LEDGERS=new HashMap<>();
    // The server allocates cast numbers globally. Two one-shot tails can belong to the same player.
    private static final Map<Long,Voice> VOICES=new HashMap<>();
    private record Ledger(Entity owner,long cast){}
    public record SourceEvent(Entity owner,long identity,long inventory,int sequence,int work,String phase){}
    /** Dispatch evidence only; audible quality still requires listening. */
    public static boolean supports(long inventory){return sources.containsKey(inventory);}

    private static int hex(JsonObject row,String name){return Integer.parseUnsignedInt(row.get(name).getAsString(),16);}
    private static Map<Long,Root> prepare(ResourceManager manager)throws IOException {
        com.google.gson.JsonObject root;
        try(var input=manager.openAsReader(PROFILE)){root=JsonParser.parseReader(input).getAsJsonObject();}
        var selected=new HashMap<Long,Root>();
        var stormVariants=new HashMap<Integer,NativeSolarWork6.Definition>();
        for(var value:root.getAsJsonArray("works")){
            var row=value.getAsJsonObject();long inventory=row.get("inventory_hash").getAsLong();
            int sequence=hex(row,"sequence");
            if(inventory!=STORMTRANCE&&(inventory!=CHAOS_REACH||sequence!=0x80C3AF8F))continue;
            var routes=new ArrayList<NativeSolarWork6.Route>();
            for(var v:row.getAsJsonArray("routes")){var r=v.getAsJsonObject();routes.add(new NativeSolarWork6.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),hex(r,"socket_name")));}
            var parameters=new ArrayList<NativeSolarWork6.Parameter>();
            for(var v:row.getAsJsonArray("parameters")){
                var r=v.getAsJsonObject();int bound=r.get("bound_input").getAsInt();
                parameters.add(new NativeSolarWork6.Parameter(r.get("offset").getAsInt(),hex(r,"name"),bound));
            }
            var definition=new NativeSolarWork6.Definition(sequence,row.get("work").getAsInt(),row.get("offset").getAsInt(),
                hex(row,"sound"),hex(row,"entry_event"),hex(row,"companion_event"),routes,parameters);
            if(inventory==STORMTRANCE)stormVariants.put(sequence,definition);
            else selected.put(inventory,new Root(definition,null));
        }
        // 80A5B54B connects 80C36081 outputs 4470 / 48D0 to these two sequences.
        var ground=stormVariants.get(0x80C36154);
        var air=stormVariants.get(0x80C36177);
        selected.put(STORMTRANCE,new Root(ground,air));
        return Map.copyOf(selected);
    }
    private static void syncWorld(){var current=Minecraft.getInstance().level;if(world!=current){clear();world=current;}}
    private static boolean present(Entity owner){return world!=null&&owner.level()==world&&world.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved();}
    private static double ordinal(){var mc=Minecraft.getInstance();return NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));}

    /** Only the server's paid START message calls this; action previews never do.
     * identity is the complete GuardianActionIdentity, not its cast component.
     */
    public static void startPaid(Entity owner,long identity,long inventory,boolean stormAir){
        syncWorld();if(!supports(inventory)||owner==null||!present(owner)||!GuardianActionIdentity.valid(identity))return;
        long cast=GuardianActionIdentity.cast(identity);var ledger=LEDGERS.get(owner.getId());
        if(ledger!=null&&ledger.owner()==owner&&cast<=ledger.cast())return;
        LEDGERS.put(owner.getId(),new Ledger(owner,cast));
        try{var voice=new Voice(owner,identity,inventory,stormAir?sources.get(inventory).airborne():sources.get(inventory).definition());VOICES.put(cast,voice);voice.start();}
        catch(RuntimeException error){var failed=VOICES.remove(cast);if(failed!=null)failed.close("failed");Destiny2Mod.LOGGER.error("Original Arc super audio failed for inventory {} cast {}",inventory,identity,error);}
    }
    public static void end(Entity owner,long identity){finish(owner,identity,false);}
    /** STOP arriving before START also retires that exact cast; it cannot revive. */
    public static void stop(Entity owner,long identity){finish(owner,identity,true);}
    private static void finish(Entity owner,long identity,boolean interrupted){
        syncWorld();if(owner==null||!GuardianActionIdentity.valid(identity))return;
        long cast=GuardianActionIdentity.cast(identity);var ledger=LEDGERS.get(owner.getId());
        if(ledger==null||ledger.owner()!=owner||cast>ledger.cast())LEDGERS.put(owner.getId(),new Ledger(owner,cast));
        var voice=VOICES.get(cast);
        if(voice==null||voice.owner!=owner)return;
        // An ordinary end has no companion event or controlled handle to stop.
        // The mixer retires this one-shot after its delayed actions and voices finish.
        if(interrupted){VOICES.remove(cast);voice.close("stop");}
        else voice.event("cast_end_source_tail");
    }
    public static void dischargeAction(net.minecraft.client.player.AbstractClientPlayer owner,com.atlanticpho.destiny2mod.network.GuardianActionPacket action){
        syncWorld();
        NativeStormtranceDischargeAudio.action(owner,action,ordinal());
    }
    public static void clear(){NativeStormtranceDischargeAudio.clear();for(var voice:VOICES.values())voice.close("clear");VOICES.clear();LEDGERS.clear();world=null;}
    private static void reload(Map<Long,Root> prepared){for(var voice:VOICES.values())voice.close("reload");VOICES.clear();sources=prepared;}
    private static void advance(){
        syncWorld();var mc=Minecraft.getInstance();if(world==null||mc.isPaused())return;
        double now=ordinal();
        NativeStormtranceDischargeAudio.frame(world,now);
        for(var iterator=VOICES.values().iterator();iterator.hasNext();){
            var voice=iterator.next();if(!present(voice.owner)){voice.close("owner_retired");iterator.remove();continue;}
            voice.audio.frame((float)(Math.max(0,now-voice.last)/20));voice.last=now;
            if(voice.audio.idle()){voice.close("source_finished");iterator.remove();}
        }
        LEDGERS.entrySet().removeIf(e->!present(e.getValue().owner()));
    }
    private static final class Voice {
        final Entity owner;final long identity,inventory;final NativeSolarWork6.Definition source;
        final NativeSolarMcAudioPlayback audio;double last;
        Voice(Entity owner,long identity,long inventory,NativeSolarWork6.Definition source){
            this.owner=owner;this.identity=identity;this.inventory=inventory;this.source=source;last=ordinal();
            audio=new NativeSolarMcAudioPlayback(owner,identity,PROFILE,owner::position);
        }
        void start(){
            float relationship=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player).relation();
            var parameters=NativeSolarAudioParameters.ownedWork6(java.util.List.of(new NativeSolarWork6.ParameterValue(0xE729F6E8,relationship)),-1,null);
            audio.playOneShot(source,null,parameters);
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
            // The shared audio decoder is invalidated by NativeSolarMcRenderer's
            // resource reload. Retain paid-cast high water marks so reload cannot
            // replay an already consumed activation.
            event.registerReloadListener(new SimplePreparableReloadListener<Map<Long,Root>>(){
                @Override protected Map<Long,Root> prepare(ResourceManager manager,ProfilerFiller profiler){
                    try{return NativeArcSuperAudio.prepare(manager);}catch(IOException error){throw new IllegalStateException("Could not prepare original Arc audio",error);}
                }
                @Override protected void apply(Map<Long,Root> prepared,ResourceManager manager,ProfilerFiller profiler){NativeArcSuperAudio.reload(prepared);}
            });
        }
    }
    private NativeArcSuperAudio(){}
}
