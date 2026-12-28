package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Actual Fists source Work21 requests. Original 2A3990 priority/4-slot
 * insertion is transcribed; MC projects active source windows into each
 * camera frame. Native inbox scheduling and three inline6077 programs remain
 * separate, explicit admissions. No missing program becomes identity. */
public final class NativeFistsActionCamera {
    @FunctionalInterface interface Track {com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile.Sample sample(float pitch);}
    @FunctionalInterface interface Fov {float sample(float seconds,java.util.function.IntFunction<float[]> bound);}
    record Prepared(int offset,String name,float priority,float transition,Track track,Fov fov,long inventory) {
        Prepared(JsonObject source,Track track,Fov fov,long inventory){
            this(source.get("source_offset").getAsInt(),source.get("source_track").getAsString(),
                    Float.intBitsToFloat(Integer.parseUnsignedInt(source.get("priority_bits").getAsString(),16)),
                    source.get("transition_seconds").getAsFloat(),track,fov,inventory);
        }
    }
    private static final class FistsPrepared {
        static final Map<String,Prepared> REQUESTS=prepare();
        private static Map<String,Prepared> prepare(){
            var requests=new LinkedHashMap<String,Prepared>();
            for(var value:load().getAsJsonArray("works")){
                var row=value.getAsJsonObject();int seq=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),work=row.get("work").getAsInt();
                var profile=NativeArcStartCameraProfile.definition(seq,work);
                requests.put(seq+":"+work,new Prepared(row,pitch->NativeArcStartCameraProfile.sample(profile,pitch),
                    (seconds,bound)->NativeFistsCameraFov.originalProgram(seq,work,seconds,bound),profile.inventory()));
            }
            return Map.copyOf(requests);
        }
    }
    private static Prepared fists(int sequence,int work){return Objects.requireNonNull(FistsPrepared.REQUESTS.get(sequence+":"+work));}
    private static JsonObject load(){
        try(var in=NativeFistsActionCamera.class.getResourceAsStream("/data/destiny2mod/native_fists_action_camera.json")){
            if(in==null)throw new IllegalStateException("All Fists Work21 sources required");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var value:root.getAsJsonArray("works")){
                var row=value.getAsJsonObject();
                var bytes=HexFormat.of().parseHex(row.get("original608").getAsString());
                // Work+20h -> 6077; 9BA7E0 reads 6077+28h, B1B7B0
                // stores it as remaining seconds at camera-owner+338h.
                float seconds=java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).getFloat(0x48);
                if(!Float.isFinite(seconds)||seconds<0)throw new IllegalStateException("Invalid original camera transition");
                row.addProperty("transition_seconds",seconds);
            }
            return root;
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    /** Prepare definitions without advancing any camera owner. */
    public static void prepareDefinitions(){
        NativeArcStartCameraProfile.prepare();
        NativeFistsCameraFov.preparePrograms();
        FistsPrepared.REQUESTS.size();
    }
    interface Host {
        int sequence();long sourceNow();long actualPaidCast();long actualSourceOwner();
        AbstractClientPlayer actualPaidCameraOwner();
        void prepareCameraChannels();
        float[] currentBoundInput(int originalBoundIndex);
    }
    private record Key(Object actualScope,long cast,int sequence,int work){}
    private record Startup(UUID owner,long paid){}
    private static final class Entry {
        final Key key;final String selection,track;final AbstractClientPlayer owner;final Prepared prepared;final float priority;final long started;
        long tick,ended=-1,selectedFrame=-1;final Host actualInputHost;long fovFrame=-1;float fovDegrees,selectedSeconds;boolean active=true;String reason="original_Work21_start";
        Entry(Key key,AbstractClientPlayer owner,Prepared prepared,long tick,Host actualInputHost){this.actualInputHost=actualInputHost;this.key=key;this.owner=owner;this.prepared=prepared;track=prepared.name();selection="MC_actual_source_Work21_"+java.util.HexFormat.of().withUpperCase().toHexDigits(key.sequence())+"_W"+key.work();priority=prepared.priority();started=this.tick=tick;}
    }
    public record Choice(boolean hasOriginalRequest,NativeArcStartCameraWork.Selection selection){}
    private static final Map<Key,Entry> ENTRIES=new LinkedHashMap<>();private static Object world;
    private static final class ActualView {final Entry entry;final double selectedOrdinal;long frame;ActualView(Entry e,double now,long frame){entry=e;selectedOrdinal=now;this.frame=frame;}}
    private static final Map<UUID,ActualView> ACTUAL_VIEWS=new LinkedHashMap<>();
    record FovFrame(AbstractClientPlayer owner,long cast,int sequence,int work,long actualFrame,float selectedSeconds,float horizontalDegrees){}
    private static void sync(){var level=Minecraft.getInstance().level;if(level!=world){ENTRIES.clear();ACTUAL_VIEWS.clear();world=level;}if(level!=null)ENTRIES.entrySet().removeIf(r->r.getValue().owner.isRemoved()||r.getValue().owner.level()!=level||level.getEntity(r.getValue().owner.getId())!=r.getValue().owner);}
    private static Entry begin(Object scope,AbstractClientPlayer owner,long cast,int sequence,int work,long tick,Host actualInputHost,Prepared prepared){sync();if(world==null||owner.level()!=world)throw new IllegalStateException("Actual camera world required");ENTRIES.entrySet().removeIf(r->r.getValue().owner==owner&&!r.getValue().active&&GuardianActionIdentity.cast(r.getKey().cast())!=GuardianActionIdentity.cast(cast));var key=new Key(scope,cast,sequence,work);var prior=ENTRIES.get(key);if(prior!=null&&prior.active)throw new IllegalStateException("Repeated source Work21 birth");var entry=new Entry(key,owner,prepared,tick,actualInputHost);ENTRIES.put(key,entry);return entry;}
    static void startupBegin(AbstractClientPlayer owner,long cast,long tick){begin(new Startup(owner.getUUID(),cast),owner,cast,0x80C3D860,1,tick,null,fists(0x80C3D860,1));}
    static void startupProgress(AbstractClientPlayer owner,long cast,long tick){sync();var entry=ENTRIES.get(new Key(new Startup(owner.getUUID(),cast),cast,0x80C3D860,1));if(entry!=null&&entry.active)entry.tick=tick;}
    static void startupEnd(AbstractClientPlayer owner,long cast,long tick,String reason){sync();var entry=ENTRIES.get(new Key(new Startup(owner.getUUID(),cast),cast,0x80C3D860,1));if(entry!=null)end(entry,tick,reason);}
    private static void end(Entry e,long tick,String reason){if(e.active){e.active=false;e.tick=tick;e.ended=tick;e.reason=reason;}}
    /** 2A3990: strictly greater priority inserts before, equals stay after.
     * Four original slots. Actual MC source window projection is explicit;
     * this method never advances a Work, clock, curve or camera. */
    private static Entry project(AbstractClientPlayer owner,long parent){
        Entry winner=null;
        for(var e:ENTRIES.values())if(e.active&&e.owner==owner&&GuardianActionIdentity.cast(e.key.cast())==parent
                &&(winner==null||e.priority>winner.priority))winner=e;
        return winner;
    }
    public static Choice select(AbstractClientPlayer owner,float pitch){
        long parent=GuardianActionIdentity.cast(NativeFistsHostFacts.cameraPresentationIdentity(owner));
        return select(owner,parent,pitch);
    }
    /** The Work owner can outlast its windup animation. Select by its still-live
     * request and the actual camera player, including the frames after commit. */
    static NativeArcStartCameraWork.Selection activeForInventory(AbstractClientPlayer owner,long inventory,float pitch){
        for(var e:ENTRIES.values())if(e.active&&e.owner==owner&&e.prepared.inventory()==inventory)
            return select(owner,GuardianActionIdentity.cast(e.key.cast()),pitch).selection();
        return null;
    }
    static Choice select(AbstractClientPlayer owner,long parent,float pitch){
        sync();if(parent==0)return new Choice(false,null);
        // Ground/air Seismic, locomotion and attack recovery are body requests
        // of this same paid presentation. They must not switch to the common
        // camera simply because their wire action differs from the cast.
        var e=project(owner,parent);
        if(e==null)return new Choice(false,null);
        e.selectedFrame=GuardianPoseSockets.frame();String track=e.track;
        // Every admitted row now has its actual6073 Tag64 track. Keep this
        // failure boundary for any future unresolved row: no identity and no
        // lower-source Work can masquerade as the selected request.
        if(track.isEmpty())return new Choice(true,null);
        return new Choice(true,new NativeArcStartCameraWork.Selection(track,e.selection,e.key.cast(),e.key.sequence(),e.key.work(),e.prepared.track().sample(pitch),e,e.prepared.transition(),e.prepared.inventory()));
    }
    /** Called only by the real Camera.setup tail after this request's actual
     * source position/view has been selected. The read-only select/snapshot
     * and ComputeFov paths never advance this clock or a namespace/Work. */
    static void actualViewSelected(AbstractClientPlayer owner,NativeArcStartCameraWork.Selection actual){
        sync();
        if(actual==null){ACTUAL_VIEWS.remove(owner.getUUID());return;}
        var e=project(owner,GuardianActionIdentity.cast(actual.cast()));
        if(e==null){ACTUAL_VIEWS.remove(owner.getUUID());return;}

        if(e.key.cast()!=actual.cast()||e.key.sequence()!=actual.sequence()||e.key.work()!=actual.work()){
            ACTUAL_VIEWS.remove(owner.getUUID());return;
        }
        long frame=GuardianPoseSockets.frame();
        double now=com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(
            Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        var view=ACTUAL_VIEWS.get(owner.getUUID());
        if(view==null||view.entry!=e){
            view=new ActualView(e,now,frame);ACTUAL_VIEWS.put(owner.getUUID(),view);
        }else view.frame=frame;
        if(e.fovFrame==frame)return;
        float seconds=(float)Math.max(0,(now-view.selectedOrdinal)/20.0);
        var inputs=e.actualInputHost;
        if(inputs!=null)inputs.prepareCameraChannels();
        e.fovDegrees=e.prepared.fov().sample(seconds,
            inputs==null?null:inputs::currentBoundInput);
        e.selectedSeconds=seconds;e.fovFrame=frame;
    }
    /** Same actual frame's already-consumed original program. No source step. */
    static FovFrame cachedFov(AbstractClientPlayer owner){
        if(world!=Minecraft.getInstance().level)return null;var view=ACTUAL_VIEWS.get(owner.getUUID());
        if(view==null||view.entry.owner!=owner||!view.entry.active||view.frame!=GuardianPoseSockets.frame()||view.entry.fovFrame!=view.frame)return null;
        var e=view.entry;return new FovFrame(owner,e.key.cast(),e.key.sequence(),e.key.work(),view.frame,e.selectedSeconds,e.fovDegrees);
    }
    private static Map<String,Object> snapshotEntry(Entry e){var r=new LinkedHashMap<String,Object>();r.put("owner",e.owner.getId());r.put("owner_uuid",e.owner.getUUID().toString());r.put("cast",e.key.cast());r.put("parent_cast",GuardianActionIdentity.cast(e.key.cast()));r.put("source_sequence",String.format("%08X",e.key.sequence()));r.put("source_work",e.key.work());r.put("source_priority",e.priority);r.put("source_track",e.track);r.put("active",e.active);r.put("started_source_tick",e.started);r.put("source_tick",e.tick);r.put("ended_source_tick",e.ended);r.put("selected_actual_camera_frame",e.selectedFrame);r.put("reason",e.reason);r.put("source_inline_controls_restored",false);r.put("original_FOV_program_restored",true);r.put("actual_FOV_selected_frame",e.fovFrame);r.put("actual_view_selection_elapsed_seconds",e.selectedSeconds);r.put("original_horizontal_FOV_degrees",e.fovDegrees);r.put("native_ADS_ramp_provider",false);r.put("source_track_sampling_available",!e.track.isEmpty());r.put("MC_active_window_projection",true);r.put("native_inbox_scheduling_or_creator_recovered",false);return Map.copyOf(r);}
    public static List<Map<String,Object>> snapshot(){sync();return ENTRIES.values().stream().map(NativeFistsActionCamera::snapshotEntry).toList();}
    static void clear(String reason){for(var e:ENTRIES.values())end(e,e.tick,reason);ENTRIES.clear();ACTUAL_VIEWS.clear();NativeFistsCameraFov.clear();world=null;}
    static final class Unit implements NativeFistsWholeStartupEvents.OwnedConsumer {
        private final Host host;private final java.util.function.BiFunction<Integer,Integer,Prepared> definitions;private final Map<Integer,Entry> entries=new LinkedHashMap<>();private boolean ended;
        Unit(Host host){this(host,NativeFistsActionCamera::fists);}
        Unit(Host host,java.util.function.BiFunction<Integer,Integer,Prepared> definitions){this.host=Objects.requireNonNull(host);this.definitions=Objects.requireNonNull(definitions);}
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){
            var request=Objects.requireNonNull(definitions.apply(host.sequence(),work.index()));
            if(work.kind()!=21||request.offset()!=work.source().get("offset").getAsInt())
                throw new IllegalArgumentException("Different original camera Work declaration");
            return new NativeSolarSequenceOwner.Callbacks(null,(i,s,elapsed)->{
                var actor=host.actualPaidCameraOwner();
                // Same unavailable-interface branch as native 171217D. No
                // recipient lookup may substitute the paid caster here.
                if(actor==null)return;
                var e=begin(this,actor,host.actualPaidCast(),host.sequence(),
                    work.index(),host.sourceNow(),host,request);
                entries.put(i,e);
            },(i,s)->end(i,"original_Work21_END"),(i,s)->end(i,"original_Work21_STOP"),(i,s,dt)->{
                var e=entries.get(i);
                if(e!=null&&e.active)e.tick=host.sourceNow();
            },null);
        }
        private void end(int work,String reason){var e=entries.get(work);if(e!=null)NativeFistsActionCamera.end(e,host.sourceNow(),reason);}
        public void frame(long sourceNow){}
        public void endPaidOwner(String reason){if(ended)return;ended=true;for(int work:entries.keySet())end(work,reason);}
        public void hardStop(String reason){endPaidOwner(reason);}
        public boolean released(){return ended&&entries.values().stream().noneMatch(e->e.active);}
        void retire(){
            if(!released())throw new IllegalStateException("Cannot retire active Fists camera requests");
            ENTRIES.entrySet().removeIf(row->row.getKey().actualScope()==this);
            ACTUAL_VIEWS.entrySet().removeIf(row->row.getValue().entry.key.actualScope()==this);
            entries.clear();
        }
        public Map<String,Object> snapshot(){var rows=entries.values().stream().map(NativeFistsActionCamera::snapshotEntry).toList();return Map.of("actual_allocation",host.actualSourceOwner(),"actual_source_requests",rows,"ended",ended,"released",released(),"all_inline6077_programs_restored",false);}
    }
    private NativeFistsActionCamera(){}
}
