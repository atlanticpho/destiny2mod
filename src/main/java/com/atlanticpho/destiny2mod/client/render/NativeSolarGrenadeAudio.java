package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import java.util.function.IntToDoubleFunction;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Original Work6 events admitted by the existing grenade timelines. MC owns
 * actual phase placement; original actor/socket allocation is not implied. */
public final class NativeSolarGrenadeAudio implements AutoCloseable {
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/solar/grenade_audio.json");
    private static final String SHA256="055453ef35b8370f93d6104d19e7d19cfd315cd277faa015f156afc59ce554f0";
    static final ResourceLocation ARC_PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/grenades/phase_audio.json");
    private static final ResourceLocation BALL_PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/small_abilities/ball_audio.json");
    private static final ResourceLocation AIR_PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/small_abilities/air/air_audio.json");
    record Source(Set<Long> inventories,NativeSolarWork6.Definition definition,int[] boundKeys,ResourceLocation profile){}
    private static Map<Long,Source> SOURCES=Map.of();
    private static final Set<Long> DEFERRED=Set.of(key(0x80C38F6C,4),key(0x80C39472,6));
    public record SourceEvent(Entity owner,long parent,long inventory,int sequence,int work,String phase,
            int routes,Vec3 actualMcPoint,int playbackIdentity){}
    public interface Samples {void read(int sequence,int work,int sound,int channels,java.nio.ByteBuffer data);}
    public interface ActionProbe {void dispatched(int sequence,String target,float elapsed);}
    public interface MixProbe {void sample(int tag,int host,String leaf,float elapsed,float fade,float volume);}
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    static Map<Long,Source> prepare(ResourceLocation resource,JsonObject root)throws IOException {
        boolean arc=resource.equals(ARC_PROFILE);
        boolean ball=resource.equals(BALL_PROFILE);
        boolean airborne=resource.equals(AIR_PROFILE);
        var host=root.getAsJsonObject("host_policy");
        boolean sequenceAudio=host!=null&&(host.has("void_sequence_audio")&&host.get("void_sequence_audio").getAsBoolean()
                ||host.has("arc_sequence_audio")&&host.get("arc_sequence_audio").getAsBoolean()
                ||host.has("arc_hit_timeline")&&host.get("arc_hit_timeline").getAsBoolean());
        if(!arc&&!ball&&!airborne&&!sequenceAudio&&!resource.equals(PROFILE))return null;
        var sources=new LinkedHashMap<Long,Source>();
        for(var value:root.getAsJsonArray("works")){
            var row=value.getAsJsonObject();int sequence=hex(row.get("sequence").getAsString()),work=row.get("work").getAsInt();
            var routes=new ArrayList<NativeSolarWork6.Route>(row.getAsJsonArray("routes").size());var parameters=new ArrayList<NativeSolarWork6.Parameter>(row.getAsJsonArray("parameters").size());
            for(var v:row.getAsJsonArray("routes")){var r=v.getAsJsonObject();routes.add(new NativeSolarWork6.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),hex(r.get("socket_name").getAsString())));}
            int[] bound=new int[row.getAsJsonArray("bound_keys").size()];for(int i=0;i<bound.length;i++)bound[i]=hex(row.getAsJsonArray("bound_keys").get(i).getAsString());
            for(var v:row.getAsJsonArray("parameters")){var p=v.getAsJsonObject();int index=p.get("bound_input").getAsInt();
                if(index<0||index>=bound.length)throw new IOException("Unbound original grenade audio input");
                parameters.add(new NativeSolarWork6.Parameter(p.get("offset").getAsInt(),hex(p.get("name").getAsString()),index));}
            var source=new NativeSolarWork6.Definition(sequence,work,row.get("offset").getAsInt(),hex(row.get("sound").getAsString()),hex(row.get("entry_event").getAsString()),hex(row.get("companion_event").getAsString()),routes,parameters);
            var inventories=new HashSet<Long>();
            if(row.has("inventory_hashes"))for(var id:row.getAsJsonArray("inventory_hashes"))inventories.add(id.getAsLong());
            else inventories.add(row.get("inventory_hash").getAsLong());
            if(sources.put(key(sequence,work),new Source(Set.copyOf(inventories),source,bound,resource))!=null)throw new IOException("Duplicate grenade sound Work");
        }
        return Map.copyOf(sources);
    }
    static void resources(Map<Long,Source> prepared){SOURCES=prepared;}
    private final Entity owner;private final long parent,inventory,seed;private final int sequence;
    private Entity soundActor;
    private final Supplier<Vec3> actualPoint;private final IntToDoubleFunction actualScalar;
    private final Map<Integer,Work> works=new LinkedHashMap<>();
    private NativeSolarMcAudioPlayback playback;private Vec3 lastPoint;private boolean closed;
    NativeSolarGrenadeAudio(Entity owner,long parent,long inventory,int sequence,int actor,
            Supplier<Vec3> actualPoint,IntToDoubleFunction actualScalar){
        this.owner=owner;this.soundActor=owner;this.parent=parent;this.inventory=inventory;this.sequence=sequence;
        seed=parent^Integer.toUnsignedLong(sequence)^actor;this.actualPoint=actualPoint;this.actualScalar=actualScalar;
    }
    /** Keep the original sound object across an actor transition. Stop actions in
     * the incoming bank can now address the previous bank's outstanding voices. */
    void takePlayback(NativeSolarGrenadeAudio previous){
        if(previous.owner!=owner||previous.parent!=parent||previous.inventory!=inventory||playback!=null)
            throw new IllegalArgumentException("Different audio instance");
        if(previous.playback!=null)previous.playback.transferPlacement(previous.sequence,this::placement);
        playback=previous.playback;
        previous.playback=null;
    }
    void impact(NativeSolarWork6.Definition request,Entity actor,ResourceLocation profile){
        if(playback!=null)throw new IllegalStateException("Duplicate impact action");
        lastPoint=actor.position();
        playback=new NativeSolarMcAudioPlayback(actor,seed,profile,actor::position);
        playback.playMcOneShot(request);
        event(request.workIndex(),"impact",1);
    }
    void bindRecipient(Entity target){soundActor=target;}
    NativeSolarSequenceOwner.Callbacks create(int index){
        var source=SOURCES.get(key(sequence,index));
        if(source==null){
            if(!DEFERRED.contains(key(sequence,index)))throw new IllegalArgumentException("Unbound grenade sound Work");
            return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->event(index,"source_plugin_unconverted",0),null,null,null,null);
        }
        if(!source.inventories().contains(inventory))throw new IllegalArgumentException("Foreign grenade sound owner");
        var work=works.computeIfAbsent(index,i->new Work(source));
        return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->work.start(),(i,c)->work.end(),(i,c)->work.end(),(i,c,dt)->work.parameters(),null);
    }
    private Vec3 placement(){var point=actualPoint.get();if(point!=null)lastPoint=point;return lastPoint;}
    private void event(int index,String phase,int routes){}
    void publishPending(){if(!closed)for(var work:works.values())work.tryStart();}
    void frame(float dt){if(closed)return;publishPending();if(playback!=null)playback.frame(dt);}
    boolean idle(){return works.values().stream().noneMatch(w->w.requested)&&(playback==null||playback.idle());}
    @Override public void close(){if(closed)return;closed=true;for(var work:works.values())work.end();if(playback!=null)playback.close();works.clear();}
    private final class Work {
        final Source source;final List<Integer> handles=new ArrayList<>();boolean requested;
        Work(Source source){this.source=source;}
        private List<NativeSolarWork6.ParameterValue> values(){
            var values=new ArrayList<NativeSolarWork6.ParameterValue>();
            for(var parameter:source.definition().parameters()){
                float value=(float)actualScalar.applyAsDouble(source.boundKeys()[parameter.originalBoundInput()]);
                if(!Float.isFinite(value))throw new IllegalStateException("Nonfinite actual grenade audio scalar");
                values.add(new NativeSolarWork6.ParameterValue(parameter.originalName(),value));
            }return values;
        }
        void start(){end();requested=true;tryStart();}
        void tryStart(){
            if(!requested||closed||placement()==null)return;
            if(playback==null)playback=new NativeSolarMcAudioPlayback(soundActor,seed,source.profile(),NativeSolarGrenadeAudio.this::placement);
            var definition=source.definition();var parameters=NativeSolarAudioParameters.ownedWork6(values(),-1,null);
            // Preserve the declared routing multiplicity. Position is the
            // explicit actual MC phase pose, not a fabricated native socket.
            for(var route:definition.routes()){
                if(definition.companionEvent()==NativeSolarWork6.EMPTY_NAME)playback.playOneShot(definition,null,parameters);
                else handles.add(playback.startControlled(definition,null,parameters));
            }
            requested=false;event(definition.workIndex(),"start",definition.routes().size());
        }
        void parameters(){if(playback!=null&&!handles.isEmpty())for(var value:values())for(int handle:handles)playback.parameter(handle,value.name(),value.value());}
        void end(){requested=false;if(playback!=null)for(int handle:handles)playback.stop(handle,-1,4);if(!handles.isEmpty())event(source.definition().workIndex(),"companion",handles.size());handles.clear();}
    }
}
