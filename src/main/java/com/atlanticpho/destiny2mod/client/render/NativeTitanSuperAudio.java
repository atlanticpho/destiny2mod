package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Titan's own Work6 banks on the real paid actor/attack lifetimes. The MC
 * bridge supplies the existing relationship/local-owner inputs and actual
 * actor/socket placement; no conditional native state is manufactured. */
public final class NativeTitanSuperAudio implements AutoCloseable {
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/titan/super_audio.json");
    private static final String PROFILE_SHA256="746dadac10cc6ea6822e64c37da475a6805b3e4a6d9a817dbd6fb6dec87154aa";
    private static final ResourceLocation FRAGMENT_PROFILE=ResourceLocation.parse("destiny2mod:native_skills/titan/hammer_fragment_audio.json");
    private static final String FRAGMENT_PROFILE_SHA256="5dd82b370c7211149d9ed5ea62d0133a85df619e9144d0ac8a9ec87b4998b068";
    /** Read-only after real source dispatch; this does not prove audibility. */
    public record SourceEvent(Entity owner,long parent,int sequence,int work,String phase,Vec3 point){}
    private static Map<Long,NativeSolarWork6.Definition> SOURCES=Map.of();
    record Prepared(Map<Long,NativeSolarWork6.Definition> sources,Map<Long,ResourceLocation> profiles){}
    private static Map<Long,ResourceLocation> PROFILES=Map.of();
    static Prepared prepare(ResourceLocation profile,JsonObject data)throws IOException {
        if(!profile.equals(PROFILE)&&!profile.equals(FRAGMENT_PROFILE))return null;
        var rows=new LinkedHashMap<Long,NativeSolarWork6.Definition>();
        var profiles=new LinkedHashMap<Long,ResourceLocation>();
        for(var v:data.getAsJsonArray("works")){
            var r=v.getAsJsonObject();int sequence=hex(r,"sequence"),index=r.get("work").getAsInt();
            var routes=new ArrayList<NativeSolarWork6.Route>();
            for(var value:r.getAsJsonArray("routes")){var route=value.getAsJsonObject();routes.add(new NativeSolarWork6.Route(route.get("offset").getAsInt(),route.get("kind").getAsInt(),hex(route,"socket_name")));}
            if(routes.size()!=1||routes.getFirst().originalKind()!=0&&!(sequence==0x80C3B374&&index==1&&routes.getFirst().originalKind()==2&&routes.getFirst().originalSocketName()==0x6DFE676D))
                throw new IOException("Additional Titan audio route requires its actual consumer");
            var parameters=new ArrayList<NativeSolarWork6.Parameter>();
            for(var value:r.getAsJsonArray("parameters")){var p=value.getAsJsonObject();int name=hex(p,"name"),bound=p.get("bound_input").getAsInt();
                if(name!=0xE729F6E8&&name!=0xDC44E70B||bound!=(name==0xE729F6E8?0:1))throw new IOException("Unbound Titan sound input cannot use an init fallback");
                parameters.add(new NativeSolarWork6.Parameter(p.get("offset").getAsInt(),name,bound));}
            var definition=new NativeSolarWork6.Definition(sequence,index,r.get("offset").getAsInt(),hex(r,"sound"),hex(r,"entry_event"),hex(r,"companion_event"),routes,parameters);
            if(rows.putIfAbsent(key(sequence,index),definition)!=null)throw new IOException("Duplicate Titan source audio Work");
            profiles.put(key(sequence,index),profile);
        }
        return new Prepared(Map.copyOf(rows),Map.copyOf(profiles));
    }
    static void resources(Prepared prepared){SOURCES=prepared.sources();PROFILES=prepared.profiles();}
    static boolean supports(int sequence,int work){return SOURCES.containsKey(key(sequence,work));}
    static NativeTitanSuperAudio maul(NativeBurningMaulPresentation.Phase phase){
        return new NativeTitanSuperAudio(phase.cast.owner,phase.cast.id.cast(),phase.cast.id.cast()^phase.actorId,phase.sequence,
            name->name==0xE729F6E8?phase.cast.relationship():localOwner(phase.cast.owner),
            route->{
                if(route.originalKind()==0)return point(phase.cast.space,phase.mcPose());
                // Same original chest locator and same paid action draw as the
                // visual scene. A missing current capture is not a root pose.
                var socket=NativeBurningMaulSockets.bind(phase,route.originalSocketName(),0);
                if(!socket.componentPresent()||!socket.descriptorPresent())return null;
                return point(phase.cast.space,socket.sample(1,0).poses());
            });
    }
    static NativeTitanSuperAudio hammer(NativeHammerOfSolPresentation.Phase phase){
        return new NativeTitanSuperAudio(phase.cast.owner,phase.cast.id.cast(),phase.cast.id.cast()^phase.actorId,phase.sequence,
            name->name==0xE729F6E8?phase.cast.relationship():localOwner(phase.cast.owner),
            route->point(phase.cast.space,phase.mcPose()));
    }
    private static float localOwner(Entity owner){return owner==Minecraft.getInstance().player?1:0;}
    private static Vec3 point(NativeSolarMcSpace space,List<NativeSolarWork33.Pose> poses){
        if(poses.isEmpty())return null;var p=poses.getFirst().positionScale();return space.positionToMc(new Vec3(p[0],p[1],p[2]));
    }
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    private static int hex(JsonObject row,String field){return Integer.parseUnsignedInt(row.get(field).getAsString(),16);}
    private final Entity owner;
    private final long seed;
    private final long parent;
    private final int sequence;
    private final IntFunction<Float> values;
    private final java.util.function.Function<NativeSolarWork6.Route,Vec3> placements;
    private final Map<Integer,Work> works=new LinkedHashMap<>();
    private boolean retired;
    private NativeTitanSuperAudio(Entity owner,long parent,long seed,int sequence,IntFunction<Float> values,
            java.util.function.Function<NativeSolarWork6.Route,Vec3> placements){
        this.owner=owner;this.seed=seed;this.parent=parent;this.sequence=sequence;this.values=values;this.placements=placements;
    }
    NativeSolarSequenceOwner.Callbacks create(int index){
        var source=Objects.requireNonNull(SOURCES.get(key(sequence,index)),"Unselected Titan source sound Work");
        var work=new Work(source,Objects.requireNonNull(PROFILES.get(key(sequence,index))));if(works.putIfAbsent(index,work)!=null)throw new IllegalStateException("Titan sound Work constructed twice");
        return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->work.start(),(i,c)->work.end(),(i,c)->work.end(),null,null);
    }
    void frame(float seconds){for(var work:works.values())work.frame(seconds);}
    boolean idle(){return works.values().stream().allMatch(w->!w.requested&&(w.audio==null||w.audio.idle()));}
    /** Actual actor retirement stops controlled source objects with their own
     * companion event. Already emitted one-shot tails remain audible. */
    void retire(){if(retired)return;for(var work:works.values()){work.requested=false;work.end();}retired=true;}
    @Override public void close(){for(var work:works.values())if(work.audio!=null)work.audio.close();works.clear();retired=true;}
    private final class Work {
        final NativeSolarWork6.Definition source;
        final ResourceLocation profile;
        NativeSolarMcAudioPlayback audio;
        int handle=-1;
        boolean requested,started,ended;
        Vec3 lastPoint;
        Work(NativeSolarWork6.Definition source,ResourceLocation profile){this.source=source;this.profile=profile;}
        private Vec3 placement(){var actual=placements.apply(source.routes().getFirst());if(actual!=null)lastPoint=actual;return lastPoint;}
        private List<NativeSolarWork6.ParameterValue> parametersNow(){
            var result=new ArrayList<NativeSolarWork6.ParameterValue>();
            for(var p:source.parameters()){float value=values.apply(p.originalName());if(!Float.isFinite(value))throw new IllegalStateException("Nonfinite actual Titan sound input");result.add(new NativeSolarWork6.ParameterValue(p.originalName(),value));}
            return result;
        }
        void start(){if(handle!=-1)end();requested=true;started=false;ended=false;tryStart();}
        void tryStart(){
            if(!requested||started||retired||placement()==null)return;
            if(audio==null)audio=new NativeSolarMcAudioPlayback(owner,seed^source.workIndex(),profile,this::placement);
            var parameters=NativeSolarAudioParameters.ownedWork6(parametersNow(),-1,null);
            if(source.companionEvent()==NativeSolarWork6.EMPTY_NAME)audio.playOneShot(source,null,parameters);
            else handle=audio.startControlled(source,null,parameters);
            started=true;requested=false;

            if(ended&&handle!=-1){audio.stop(handle,-1,4);handle=-1;}
        }
        void parameters(){
            if(handle==-1)return;
            for(var p:source.parameters()){
                float value=values.apply(p.originalName());
                if(!Float.isFinite(value))throw new IllegalStateException("Nonfinite actual Titan sound input");
                audio.parameter(handle,p.originalName(),value);
            }
        }
        void end(){ended=true;if(source.companionEvent()!=NativeSolarWork6.EMPTY_NAME)requested=false;if(audio!=null&&handle!=-1){audio.stop(handle,-1,4);handle=-1;}}
        void frame(float dt){if(started)parameters();else tryStart();if(audio!=null)audio.frame(dt);}
    }
}
