package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Original Work6 callbacks, on the same actual paid owner as visuals.
 * MC placement/owner/clock are explicit adapters; the PCM and source event tree
 * are original. No immediate super-audio substitute is used. */
final class NativeFistsWholeAudio {
    /** Source Work30/873F selected sound9738. This is an independent source
     * event, with no fabricated Work6 row, six-RTPC clamp or Work6 stop lease. */
    record SurfaceSourceRequest(int sequence,int work,int sourceOffset,int root873F,
            int listHead,int actualSurfaceRow,int originalBC7BOffset,int soundTag,
            long actualSourceOwner,long actualPaidCast,long actualEvent,int actualBranchOrdinal,
            int actualSourceActor,NativeSolarWork33.Pose actualSourceFrame,
            Map<Integer,Float> actualOriginalParameters) {
        SurfaceSourceRequest {
            Objects.requireNonNull(actualSourceFrame);
            actualOriginalParameters=Map.copyOf(actualOriginalParameters);
            // Static resource membership is established by the prepared873F
            // tree. This request checks the changing allocation/queue facts.
            if(root873F==-1||listHead!=128||originalBC7BOffset<0||soundTag==-1
                    ||actualSourceOwner<=0||actualEvent<=0||actualSourceActor<0||actualBranchOrdinal<0)
                throw new IllegalArgumentException("Actual admitted surface-sound branch required");
            for(float v:actualOriginalParameters.values())
                if(!Float.isFinite(v))throw new IllegalArgumentException("Actual finite surface audio parameter required");
        }
    }
    interface Host {
        int sequence(); long sourceNow(); long actualSourceOwner(); long actualPaidCast();
        UUID actualPaidOwnerUuid();
        LivingEntity actualControlledSourceActor(); NativeSolarMcSpace space();
        NativeSolarWork33.Pose actualSelectedActorFrame();
        float[] currentBoundInput(int originalBoundIndex);
        NativeSolarRoutes.Socket bindSocket(int originalName,int originalSelector);
    }
    private record Key(UUID owner,long paid,long inventory) {}
    private static final Map<Key,Shared> OWNERS=new LinkedHashMap<>();
    static final class Shared {
        final Key key; final NativeFistsMcAudioPlayback player;
        final Set<Unit> units=Collections.newSetFromMap(new IdentityHashMap<>());
        long frame=Long.MIN_VALUE; double ordinal; boolean closed;
        Shared(Key key,Host h,NativeFistsMcAudioPlayback.PreparedSource prepared){
            this.key=key;
            ordinal=ordinal();
            var actual=key.owner();
            long explicitMcAudioSeed=actual.getMostSignificantBits()
                ^Long.rotateLeft(actual.getLeastSignificantBits(),17)^key.paid()^h.actualSourceOwner();
            player=prepared==null?new NativeFistsMcAudioPlayback(h.actualControlledSourceActor(),explicitMcAudioSeed)
                :new NativeFistsMcAudioPlayback(h.actualControlledSourceActor(),explicitMcAudioSeed,prepared);
        }
        void frame(){
            long f=GuardianPoseSockets.frame();
            if(closed||f==frame)return;
            frame=f;
            double current=ordinal();
            double delta=(current-ordinal)/20.;
            if(delta<0)throw new IllegalStateException("Actual MC audio ordinal regressed");
            ordinal=current;
            player.frame((float)delta);
        }
        void retire(Unit u){
            units.remove(u);
            if(units.isEmpty()){
                player.close();
                closed=true;
                OWNERS.remove(key,this);
            }
        }
    }
    private static double ordinal(){return NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));}
    static void clear(String reason){
        for(var shared:List.copyOf(OWNERS.values())){
            shared.player.close();
            shared.closed=true;
            for(var u:shared.units){
                u.ended=true;
                u.reason=reason;
                u.actualSurfaceCreators.clear();
            }
        }
        OWNERS.clear();
    }
    static final class Placement implements NativeSolarWork6.Placement {
        final Unit unit; final int actualActor; final String kind; final Supplier<NativeSolarWork33.Pose> pose;
        NativeSolarAudioPlacement.WeakOwner audioOwner;
        NativeSolarWork33.Pose first;
        Placement(Unit unit,int actor,String kind,Supplier<NativeSolarWork33.Pose> pose){
            this.unit=unit;
            actualActor=actor;
            this.kind=kind;
            this.pose=pose;
            first=pose.get();
        }
        boolean initiallyPresent(){return first!=null;}
        Vec3 position(){
            var p=first;
            first=null;
            if(p==null)p=pose.get();
            if(p==null)return null;
            float[] v=p.positionScale();
            return unit.host.space().positionToMc(new Vec3(v[0],v[1],v[2]));
        }
        long actualAllocation(){return unit.host.actualSourceOwner();}
        @Override public void originalAudioOwnerAab000(NativeSolarAudioPlacement.WeakOwner actual){audioOwner=Objects.requireNonNull(actual);}
    }
    static final class Unit implements NativeFistsWholeStartupEvents.Audio,NativeSolarWork6.Scene,NativeSolarWork6.Inputs {
        final Host host; final Shared shared; 
        final java.util.function.BiFunction<Integer,Integer,NativeSolarWork6.Definition> definitions;
        boolean ended,retired;String reason="active";int missing;
        final Map<Long,Set<Long>> actualSurfaceEvents=new LinkedHashMap<>();
        int actualSurfaceEventCount;
        private record SurfaceCreator(int sourceOffset,int retains){}
        final Map<Integer,SurfaceCreator> actualSurfaceCreators=new LinkedHashMap<>();
        Unit(Host actual){
            this(actual,NativeFistsWork6Sources::require,null);
        }
        Unit(Host actual,java.util.function.BiFunction<Integer,Integer,NativeSolarWork6.Definition> definitions,
                NativeFistsMcAudioPlayback.PreparedSource prepared){
            this(actual,definitions,prepared,0);
        }
        Unit(Host actual,java.util.function.BiFunction<Integer,Integer,NativeSolarWork6.Definition> definitions,
                NativeFistsMcAudioPlayback.PreparedSource prepared,long inventory){
            host=Objects.requireNonNull(actual);
            this.definitions=Objects.requireNonNull(definitions);
            if(host.actualSourceOwner()<=0)throw new IllegalArgumentException("Actual audio allocation required");
            var key=new Key(Objects.requireNonNull(host.actualPaidOwnerUuid()),host.actualPaidCast(),inventory);
            shared=OWNERS.computeIfAbsent(key,k->new Shared(k,host,prepared));
            shared.units.add(this);
        }
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float original){return original;}
        /** Work30 START copies its request into the original asynchronous
         * response queue. Its clock END is not the queue consumer's END. */
        void retainSurfaceCreator(NativeThermiteSourceTimeline.Work work){
            if(work.kind()!=30||ended||retired||shared.closed)
                throw new IllegalStateException("Actual live Work30 START required");
            int offset=work.offset();
            var previous=actualSurfaceCreators.get(work.index());
            if(previous!=null&&previous.sourceOffset()!=offset)
                throw new IllegalArgumentException("Original Work30 source offset changed");
            actualSurfaceCreators.put(work.index(),new SurfaceCreator(offset,previous==null?1:previous.retains()+1));

        }
        void releaseSurfaceCreator(int work){
            var previous=actualSurfaceCreators.get(work);
            if(previous==null){
                if(retired||shared.closed)return;
                throw new IllegalStateException("Actual Work30 creator lease absent");
            }
            if(previous.retains()==1)actualSurfaceCreators.remove(work);
            else actualSurfaceCreators.put(work,new SurfaceCreator(previous.sourceOffset(),previous.retains()-1));

        }
        void postSurfaceSound(SurfaceSourceRequest request){
            if(retired||shared.closed)throw new IllegalStateException("Actual surface audio owner retired");
            if(request.sequence()!=host.sequence()||request.actualPaidCast()!=host.actualPaidCast()
                    ||request.actualSourceOwner()!=host.actualSourceOwner())
                throw new IllegalArgumentException("Surface source crossed actual phase/paid ownership");
            var creator=actualSurfaceCreators.get(request.work());
            if(creator==null||creator.sourceOffset()!=request.sourceOffset())
                throw new IllegalStateException("Actual queued Work30 creator lease required");
            // Preserve the actual event/branch/source-offset identity without formatting
            // diagnostic strings in the sound start path. Both fields are 32-bit.
            long key=((long)request.actualBranchOrdinal()<<32)|Integer.toUnsignedLong(request.originalBC7BOffset());
            var branches=actualSurfaceEvents.get(request.actualEvent());
            if(branches==null){branches=new LinkedHashSet<>();actualSurfaceEvents.put(request.actualEvent(),branches);}
            if(!branches.add(key))throw new IllegalStateException("Duplicate actual surface audio event");
            actualSurfaceEventCount++;
            var placement=new Placement(this,request.actualSourceActor(),"actual_873F_surface_contact",request::actualSourceFrame);
            placement.originalAudioOwnerAab000(new NativeSolarAudioPlacement.WeakOwner(
                request.actualSourceActor(),request.actualSourceOwner()));
            shared.player.postSurfaceSound(request,placement);
        }
        @Override public NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            if(work.kind()!=6)
                throw new IllegalArgumentException("Actual original Work6 declaration required");
            var definition=Objects.requireNonNull(definitions.apply(host.sequence(),work.index()));
        return new NativeSolarWork6(definition,this,this,shared.player).callbacks();
        }
        @Override public int originalSequence(){return host.sequence();}
        @Override public float[] readOriginalFloat4(int index){return host.currentBoundInput(index);}
        @Override public int selectedActor(){return host.actualControlledSourceActor().getId();}
        @Override public NativeSolarWork6.Placement actorPlacement(int actualActor){return new Placement(this,actualActor,"actual_selected_actor",host::actualSelectedActorFrame);}
        @Override public NativeSolarWork6.Placement socketPlacement(int actualActor,int name){
            var socket=Objects.requireNonNull(host.bindSocket(name,0));
            return new Placement(this,actualActor,"source_named_socket:"+String.format("%08X",name),()->{
                if(!socket.componentPresent()||!socket.descriptorPresent()){missing++;return null;}
                var sample=socket.sample(1,0);
                if(sample.poses().isEmpty()){missing++;return null;}
                return sample.poses().getFirst();
            });
        }
        @Override public NativeSolarAudioPlacement.WeakOwner audioOwner(){return new NativeSolarAudioPlacement.WeakOwner(selectedActor(),host.actualSourceOwner());}
        @Override public NativeSolarAudioParameters.SynchronizationTable audioSynchronization(){return null;}
        @Override public void frame(long actualSourceNow){
            if(!retired&&!shared.closed)shared.frame();
            retireIfIdle();
        }
        private void retireIfIdle(){
            if(!retired&&ended&&actualSurfaceCreators.isEmpty()&&shared.player.idleFor(this)){
                retired=true;
                shared.retire(this);
            }
        }
        void retire(){
        retireIfIdle();
        if(!retired)throw new IllegalStateException("Cannot retire an active Fists audio allocation");
        }
        @Override public void endPaidOwner(String why){ended=true;reason=why;}
        @Override public void hardStop(String why){
            ended=true;
            reason=why;
            actualSurfaceCreators.clear();
            shared.player.closeFor(this);
            if(!retired){
                retired=true;
                shared.retire(this);
            }
        }
        @Override public boolean released(){return retired||ended&&actualSurfaceCreators.isEmpty()&&shared.player.idleFor(this);}
        @Override public Map<String,Object> snapshot(){
            var out=new LinkedHashMap<String,Object>();
            out.put("sequence",String.format("%08X",host.sequence()));
            out.put("owner",host.actualPaidOwnerUuid().toString());
            out.put("actual_controlled_source_actor",host.actualControlledSourceActor().getUUID().toString());
            out.put("paid",host.actualPaidCast());
            out.put("allocation",host.actualSourceOwner());
            out.put("MC_audio_seed_uses_actual_identity_without_advancing_source_RNG",true);

            out.put("actual_surface_event_count",actualSurfaceEventCount);
            var eventKeys=new ArrayList<String>();
            for(var event:actualSurfaceEvents.entrySet())for(long branch:event.getValue())eventKeys.add(event.getKey()+":"+(int)(branch>>>32)+":"+(int)branch);
            out.put("actual_surface_event_keys",List.copyOf(eventKeys));
            out.put("actual_surface_creators",actualSurfaceCreators.entrySet().stream().map(e->Map.of(
                "work",e.getKey(),"source_offset",e.getValue().sourceOffset(),
                "actual_retain_count",e.getValue().retains())).toList());
            out.put("missing_socket_queries",missing);
            out.put("reason",reason);
            out.put("released",released());

            out.put("playback",shared.player.snapshotFor(this));
            out.put("native_DSP_complete",false);
            out.put("native_view_and_audio_object_allocation_identity",false);
            return out;
        }
    }
}
