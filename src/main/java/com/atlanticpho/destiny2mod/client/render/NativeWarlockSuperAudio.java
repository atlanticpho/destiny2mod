package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Only Song's real primary actor and Daybreak's real carrier/impact actors
 * consume these original Work6 events. A declared gated sound is not admitted. */
public final class NativeWarlockSuperAudio implements AutoCloseable {
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/warlock/super_audio.json");
    static final ResourceLocation CARRIER_PROFILE=ResourceLocation.parse("destiny2mod:native_skills/song_of_flame/carrier_audio.json");
    static final ResourceLocation DAYBREAK_START_PROFILE=ResourceLocation.parse("destiny2mod:native_skills/daybreak/start_audio.json");
    private static final int CARRIER_SEQUENCE=0x80C34BDE,DAYBREAK_START_SEQUENCE=0x80C348B1;
    private static final java.util.Set<Long> ADMITTED=java.util.Set.of(key(0x80C34B0F,5),key(0x80C35CE3,0),key(0x80C35D14,17));
    private static Map<Long,NativeSolarWork6.Definition> SOURCES=Map.of();
    /** Read-only source dispatch witness; it does not prove audible acceptance. */
    public record SourceEvent(Entity owner,long parent,int sequence,int work,String phase,Vec3 point){}
    static Map<Long,NativeSolarWork6.Definition> prepare(ResourceLocation resource,JsonObject data)throws IOException {
        boolean carrier=resource.equals(CARRIER_PROFILE);
        boolean initial=resource.equals(DAYBREAK_START_PROFILE);
        if(!carrier&&!initial&&!resource.equals(PROFILE))return null;
        var rows=new LinkedHashMap<Long,NativeSolarWork6.Definition>();
        for(var v:data.getAsJsonArray("works")){
            var r=v.getAsJsonObject();int sequence=hex(r,"sequence"),work=r.get("work").getAsInt();long key=key(sequence,work);
            if(carrier){
                // Positional Work7 has no route table.
                rows.put(key,new NativeSolarWork6.Definition(sequence,work,r.get("offset").getAsInt(),hex(r,"sound"),
                    hex(r,"entry_event"),hex(r,"companion_event"),java.util.List.of(),java.util.List.of()));
                continue;
            }
            if(initial?key!=key(DAYBREAK_START_SEQUENCE,33):!ADMITTED.contains(key))continue;
            var routes=new ArrayList<NativeSolarWork6.Route>();
            for(var value:r.getAsJsonArray("routes")){var p=value.getAsJsonObject();routes.add(new NativeSolarWork6.Route(p.get("offset").getAsInt(),p.get("kind").getAsInt(),hex(p,"socket_name")));}
            var parameters=new ArrayList<NativeSolarWork6.Parameter>();
            for(var value:r.getAsJsonArray("parameters")){var p=value.getAsJsonObject();int name=hex(p,"name"),bound=p.get("bound_input").getAsInt();
                parameters.add(new NativeSolarWork6.Parameter(p.get("offset").getAsInt(),name,bound));}
            var source=new NativeSolarWork6.Definition(sequence,work,r.get("offset").getAsInt(),hex(r,"sound"),hex(r,"entry_event"),hex(r,"companion_event"),routes,parameters);
            rows.put(key,source);
        }
        return Map.copyOf(rows);
    }
    static boolean hasRequiredProfiles(Map<ResourceLocation,NativeSolarMcAudioPlayback.Profile> profiles){
        return profiles.containsKey(PROFILE)&&profiles.containsKey(CARRIER_PROFILE)&&profiles.containsKey(DAYBREAK_START_PROFILE);
    }
    static void resources(Map<Long,NativeSolarWork6.Definition> prepared){SOURCES=prepared;}
    static NativeWarlockSuperAudio primary(NativeSongOfFlamePresentation.Cast cast){
        return new NativeWarlockSuperAudio(cast.owner,cast.id.cast(),cast.id.cast(),0x80C34B0F,
            ()->cast.owner.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
    }
    static NativeWarlockSuperAudio carrier(NativeSongOfFlamePresentation.Cast cast,int projectile,Supplier<Vec3> placement){
        return new NativeWarlockSuperAudio(cast.owner,cast.id.cast(),cast.id.cast()^projectile,CARRIER_SEQUENCE,placement);
    }
    static NativeWarlockSuperAudio daybreak(Entity owner,long parent,int sequence,int actor,Supplier<Vec3> lastActualPoint){
        return new NativeWarlockSuperAudio(owner,parent,parent^actor,sequence,lastActualPoint);
    }
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    private static int hex(JsonObject row,String field){return Integer.parseUnsignedInt(row.get(field).getAsString(),16);}
    private final Entity owner;private final long parent,seed;private final int sequence;
    private final Supplier<Vec3> actualPoint;private final Map<Integer,Work> works=new LinkedHashMap<>();
    private boolean retired;
    private NativeWarlockSuperAudio(Entity owner,long parent,long seed,int sequence,Supplier<Vec3> actualPoint){
        this.owner=owner;this.parent=parent;this.seed=seed;this.sequence=sequence;this.actualPoint=actualPoint;
    }
    /** A new real primary reuses its cast's sound object, not its previous
     * action lifetime. Its old companion is consumed before this new start. */
    NativeSolarSequenceOwner.Callbacks create(int index){
        var state=works.computeIfAbsent(index,i->new Work(Objects.requireNonNull(SOURCES.get(key(sequence,index)),"Unadmitted Warlock sound Work")));
        return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->state.start(),(i,c)->state.end(),(i,c)->state.end(),(i,c,dt)->state.parameters(),null);
    }
    void frame(float dt){for(var work:works.values())work.frame(dt);}
    boolean idle(){return works.values().stream().allMatch(w->!w.requested&&(w.audio==null||w.audio.idle()));}
    void retire(){if(retired)return;for(var work:works.values()){work.requested=false;work.end();}retired=true;}
    @Override public void close(){for(var work:works.values())if(work.audio!=null)work.audio.close();works.clear();retired=true;}
    private float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
    private final class Work {
        final NativeSolarWork6.Definition source;NativeSolarMcAudioPlayback audio;int handle=-1;
        boolean requested,started;Vec3 lastPoint;
        Work(NativeSolarWork6.Definition source){this.source=source;}
        private Vec3 placement(){var actual=actualPoint.get();if(actual!=null)lastPoint=actual;return lastPoint;}
        private java.util.List<NativeSolarWork6.ParameterValue> parametersNow(){
            var result=new ArrayList<NativeSolarWork6.ParameterValue>();
            for(var p:source.parameters())result.add(new NativeSolarWork6.ParameterValue(p.originalName(),p.originalName()==0xE729F6E8?relationship():owner==Minecraft.getInstance().player?1:0));
            return result;
        }
        void start(){if(handle!=-1)end();requested=true;started=false;tryStart();}
        void tryStart(){
            if(!requested||started||retired||placement()==null)return;
            if(audio==null){
                var profile=switch(sequence){
                    case CARRIER_SEQUENCE->CARRIER_PROFILE;
                    case DAYBREAK_START_SEQUENCE->DAYBREAK_START_PROFILE;
                    default->PROFILE;
                };
                audio=new NativeSolarMcAudioPlayback(owner,seed^source.workIndex(),profile,this::placement);
            }
            var params=NativeSolarAudioParameters.ownedWork6(parametersNow(),-1,null);
            if(source.companionEvent()==NativeSolarWork6.EMPTY_NAME)audio.playOneShot(source,null,params);else handle=audio.startControlled(source,null,params);
            requested=false;started=true;

        }
        void parameters(){if(audio!=null&&handle!=-1)for(var p:parametersNow())audio.parameter(handle,p.name(),p.value());}
        void end(){requested=false;if(audio!=null&&handle!=-1){audio.stop(handle,-1,4);handle=-1;}}
        void frame(float dt){tryStart();parameters();if(audio!=null)audio.frame(dt);}
    }
}
