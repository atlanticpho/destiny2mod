package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio;
import com.atlanticpho.destiny2mod.client.render.NativeSolarWarlockMeleeAudio;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.nio.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Called by the existing motion controller only. Observes real source callbacks
 * and actual AudioStream.read returns independently; never creates a playback,
 * advances an audio/pose clock, or injects a cast/contact/packet reception. */
public final class NativeSmallSkillAudioFeedback {
    private static final long CELESTIAL=1470370539L;
    private static final Gson JSON=new Gson();
    private static volatile Run current;
    private static volatile Facts latest;
    private record Facts(String id,long tick,int entity,long selected,int cooldown,long authority,int action,
                         Set<Long> released,String error){}
    private record Owner(Object wrapper,Entity entity,long parent,long inventory){}
    private record Closing(long nanos,int sessions,int pending,int controlled,boolean alreadyClosed){}
    private record SourceId(int sequence,int workIndex,int soundTag,int entryEvent){}
    private record AudioState(int playbacks,int sessions,int pending,int controlled,int liveVoices,
                              boolean allPcmClosed,boolean idle,long monotonicNanos){}
    public record ReadHead(boolean closed,String media,int frames,int channels){}
    private record PcmRead(Object pcm,Object playback,int owner,long parent,long inventory,
                           SourceId source,int bytes,int nonzero,int channels,
                           boolean eof,boolean closedBefore,int sourceFrames,int sourceChannels,String media,
                           long nanos,String error){}
    private static final class PcmStats {
        final Object pcm,playback;final long parent,inventory;final int owner,sequence,work,sound,entry,channels;
        final Set<String> media=new LinkedHashSet<>();long bytes,reads,nonzero,firstNanos,lastNanos;int sourceFrames,sourceChannels;
        boolean eof,closed;long closedTick=-1;
        PcmStats(PcmRead p){pcm=p.pcm();playback=p.playback();parent=p.parent();inventory=p.inventory();owner=p.owner();
            sequence=p.source().sequence();work=p.source().workIndex();sound=p.source().soundTag();entry=p.source().entryEvent();channels=p.channels();}
    }
    private static final class Run {
        final Spec spec;final int owner;final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray(),sourceEvents=new JsonArray(),server=new JsonArray(),closedOwners=new JsonArray(),delivered=new JsonArray();
        final List<Owner> owners=new CopyOnWriteArrayList<>();final Map<Object,PcmStats> pcm=new IdentityHashMap<>();
        final Map<Object,Closing> closing=new IdentityHashMap<>();
        final ConcurrentLinkedQueue<PcmRead> reads=new ConcurrentLinkedQueue<>();final AtomicInteger queued=new AtomicInteger();
        final Set<Long> authority=new LinkedHashSet<>(),released=new LinkedHashSet<>();
        final Set<String> startedWorks=new LinkedHashSet<>();
        long request=-1,cancel=-1,lastServer=-1,lastPositiveTick=-1,parent,firstSource=-1,firstOwnerClose=-1,sourceEnd=-1;
        long firstSourceNanos,firstOwnerCloseNanos;
        long cancelNanos,stopReceiveNanos,cancelServerTick=-1,stopServerTick=-1,stopClientTick=-1,naturalStopServerTick=-1;
        AudioState beforeCancel;
        boolean paid,sourceStart,ready,naturalClose,closedWithLivePcm,releasePacket,impactPacket,stopPacket,naturalStopPacket;int dropped;
        Consumer<NativeSolarGrenadeAudio.SourceEvent> priorGrenade,ourGrenade;
        Consumer<NativeSolarWarlockMeleeAudio.SourceEvent> priorMelee,ourMelee;
        Run(Spec spec,int owner){this.spec=spec;this.owner=owner;}
    }
    public static List<Spec> cases(){return List.of(
        new Spec("celestial_source_audio_tail","destiny2mod:sunshot_gun","small_skill_audio",180,false,false,CELESTIAL),
        new Spec("fusion_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,1013086087L),
        new Spec("incendiary_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,2581086849L),
        new Spec("healing_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,1841016428L),
        new Spec("tripmine_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,2946990961L),
        new Spec("swarm_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,3199702642L),
        new Spec("firebolt_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,2202441959L),
        new Spec("thermite_source_audio","destiny2mod:sunshot_gun","small_skill_audio",220,false,false,3969294337L));}
    public static boolean matches(Spec spec){return spec.kind().equals("small_skill_audio");}
    /** Initial fixture selection, before any request. All eight use a real Solar
     * Warlock loadout. No source node is forced available or triggered here. */
    public static void select(ServerPlayer p,Spec spec){
        if(!matches(spec))return;
        if(spec.superHash()==CELESTIAL){var rows=NativeMeleeAnimations.options(GuardianClass.WARLOCK,GuardianElement.SOLAR);
            for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()==spec.superHash()){NativeMeleeAnimations.select(p,i);return;}
        }else{var rows=NativeGrenadeAnimations.options(GuardianClass.WARLOCK,GuardianElement.SOLAR);
            for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()==spec.superHash()){NativeGrenadeAnimations.select(p,i);return;}}
        throw new IllegalStateException("Actual own audio skill option absent: "+spec.superHash());
    }
    /** Existing fixture tick, read-only authority/payment/projectile witness. */
    public static void serverTick(ServerPlayer p,Spec spec){
        if(!matches(spec))return;
        try{boolean melee=spec.superHash()==CELESTIAL;var loadout=GuardianLoadouts.current(p);
            long selected=melee?NativeMeleeAnimations.options(loadout.guardianClass(),loadout.element()).get(NativeMeleeAnimations.choice(p)).inventoryHash():NativeGrenadeAnimations.selected(p).inventoryHash();
            var packet=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);var released=new LinkedHashSet<Long>();
            for(var e:p.serverLevel().getAllEntities())if(e instanceof GuardianSkillProjectileEntity projectile&&projectile.getOwner()==p&&projectile.inventoryHash()==spec.superHash())released.add(projectile.castIdentity());
            latest=new Facts(spec.id(),p.level().getGameTime(),p.getId(),selected,p.getData(melee?ModAttachmentTypes.MELEE_COOLDOWN.get():ModAttachmentTypes.GRENADE_COOLDOWN.get()),
                packet==null?0:packet.instance(),packet==null?0:packet.action(),Set.copyOf(released),"");
        }catch(RuntimeException error){latest=new Facts(spec.id(),p.level().getGameTime(),p.getId(),0,0,0,0,Set.of(),error.toString());}
    }
    public static void begin(Spec spec){
        releaseProbes();current=null;latest=null;if(!matches(spec))return;
        var mc=Minecraft.getInstance();var r=new Run(spec,mc.player.getId());current=r;
        r.priorGrenade=NativeSolarGrenadeAudio.sourceEventProbe;r.ourGrenade=e->{if(r.priorGrenade!=null)r.priorGrenade.accept(e);grenade(r,e);};NativeSolarGrenadeAudio.sourceEventProbe=r.ourGrenade;
        r.priorMelee=NativeSolarWarlockMeleeAudio.sourceEventProbe;r.ourMelee=e->{if(r.priorMelee!=null)r.priorMelee.accept(e);melee(r,e);};NativeSolarWarlockMeleeAudio.sourceEventProbe=r.ourMelee;
    }
    private static long now(){var level=Minecraft.getInstance().level;return level==null?-1:level.getGameTime();}
    private static void source(Run r,long parent,int seq,int work,String phase){
        if(current!=r)return;if(r.parent!=0&&parent!=r.parent){r.failures.add("multiple_source_parents_for_one_request");return;}r.parent=parent;
        var row=new JsonObject();row.addProperty("owner",r.owner);row.addProperty("parent",parent);row.addProperty("sequence",hex(seq));row.addProperty("work",work);row.addProperty("phase",phase);row.addProperty("client_tick",now());
        if(r.sourceEvents.size()<160)r.sourceEvents.add(row);else r.failures.add("source_event_bound_exceeded");
        if(phase.equals("start")){r.sourceStart=true;r.startedWorks.add(hex(seq)+":"+work);if(r.firstSource<0){r.firstSource=now();r.firstSourceNanos=System.nanoTime();}}
        if(phase.equals("end")||phase.equals("stop"))r.sourceEnd=now();
    }
    private static void grenade(Run r,NativeSolarGrenadeAudio.SourceEvent e){if(e.owner().getId()==r.owner&&e.inventory()==r.spec.superHash())source(r,e.parent(),e.sequence(),e.work(),e.phase());}
    private static void melee(Run r,NativeSolarWarlockMeleeAudio.SourceEvent e){if(e.owner()==r.owner&&r.spec.superHash()==CELESTIAL)source(r,e.cast(),e.sequence(),e.work(),e.callback());}
    private static final ClassValue<Map<String,Field>> FIELDS=new ClassValue<>(){protected Map<String,Field> computeValue(Class<?> type){var result=new HashMap<String,Field>();for(var f:type.getDeclaredFields()){f.setAccessible(true);result.put(f.getName(),f);}return result;}};
    private static Object field(Object o,String name){try{return Objects.requireNonNull(FIELDS.get(o.getClass()).get(name),"Missing actual audio field "+name).get(o);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
    /** Constructor RETURN only. The exact wrapper is retained so its lazy
     * playback can later be joined by object identity, not a nearest event. */
    public static void ownerCreated(Object wrapper){var r=current;if(r==null)return;
        try{Owner o;if(wrapper instanceof NativeSolarGrenadeAudio){o=new Owner(wrapper,(Entity)field(wrapper,"owner"),((Number)field(wrapper,"parent")).longValue(),((Number)field(wrapper,"inventory")).longValue());}
            else{Object cast=field(wrapper,"cast");o=new Owner(wrapper,(Entity)field(cast,"owner"),((Number)field(field(cast,"id"),"cast")).longValue(),CELESTIAL);}
            if(o.entity().getId()==r.owner&&o.inventory()==r.spec.superHash())r.owners.add(o);
        }catch(RuntimeException e){r.failures.add("audio_owner_observer: "+e);}}
    /** Actual close HEAD, before production close clears sessions. The normal
     * one-shot retirement must already be idle here; an explicit owner close
     * is not evidence that its stream naturally finished. */
    public static void ownerClosing(Object wrapper){var r=current;if(r==null)return;for(var o:r.owners)if(o.wrapper()==wrapper){
        Object p=field(wrapper,"playback");if(p!=null)r.closing.put(wrapper,new Closing(System.nanoTime(),((Collection<?>)field(p,"sessions")).size(),
            ((Collection<?>)field(p,"pending")).size(),((Map<?,?>)field(p,"controlled")).size(),(boolean)field(p,"closed")));}}
    public static void ownerClosed(Object wrapper){var r=current;if(r==null)return;drain(r,now());for(var o:r.owners)if(o.wrapper()==wrapper){
        var row=new JsonObject();row.addProperty("parent",o.parent());row.addProperty("inventory",o.inventory());row.addProperty("client_tick",now());row.addProperty("wrapper",System.identityHashCode(wrapper));
        var before=r.closing.get(wrapper);boolean idle=before!=null&&before.sessions()==0&&before.pending()==0&&before.controlled()==0&&!before.alreadyClosed();
        row.addProperty("actual_close_head_observed",before!=null);row.addProperty("actual_idle_before_close",idle);
        if(before!=null){row.addProperty("close_head_monotonic_nanos",before.nanos());row.addProperty("actual_sessions_before_close",before.sessions());row.addProperty("actual_pending_before_close",before.pending());row.addProperty("actual_controlled_before_close",before.controlled());}
        r.closedOwners.add(row);if(r.firstOwnerClose<0){r.firstOwnerClose=now();r.firstOwnerCloseNanos=before==null?0:before.nanos();}if(r.cancel<0&&idle)r.naturalClose=true;
        for(var p:r.pcm.values())if(p.playback==field(wrapper,"playback")&&!p.eof)r.closedWithLivePcm=true;}}
    /** Real read HEAD state, used only to distinguish an original decoder EOF
     * from a later read of a stream which had already been explicitly closed. */
    public static ReadHead pcmBeginning(Object pcm){if(current==null)return null;
        String leaf=(String)field(pcm,"leaf");String media="";int frames=0,channels=0;
        if(leaf!=null){Object session=field(field(pcm,"voice"),"session");var nodes=(JsonObject)field(session,"nodes");media=nodes.getAsJsonObject(leaf).get("media").getAsString();Object clip=((Map<?,?>)field(pcm,"clips")).get(media);
            channels=((Number)field(clip,"channels")).intValue();frames=((short[])field(clip,"samples")).length/channels;}
        return new ReadHead((boolean)field(pcm,"closed"),media,frames,channels);
    }
    public static void pcmReturned(Object pcm,ByteBuffer returned,ReadHead head){
        var r=current;if(r==null)return;
        try{Object voice=field(pcm,"voice"),session=field(voice,"session"),playback=field(session,"this$0");
            var owner=(Entity)field(playback,"owner");if(owner.getId()!=r.owner)return;Owner selected=null;
            for(var o:r.owners)if(field(o.wrapper(),"playback")==playback){selected=o;break;}
            if(selected==null)return;Object definition=field(session,"source");
            var source=new SourceId(((Number)field(definition,"sequence")).intValue(),((Number)field(definition,"workIndex")).intValue(),
                ((Number)field(definition,"soundTag")).intValue(),((Number)field(definition,"entryEvent")).intValue());
            int bytes=returned==null?0:returned.remaining(),nonzero=0;var data=returned==null?null:returned.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            if(data!=null)while(data.remaining()>=2)if(data.getShort()!=0)nonzero++;
            if(head==null)return;
            if(r.queued.incrementAndGet()>4096){r.queued.decrementAndGet();r.dropped++;return;}
            r.reads.add(new PcmRead(pcm,playback,r.owner,selected.parent(),selected.inventory(),source,bytes,nonzero,((Number)field(pcm,"channels")).intValue(),
                !head.closed()&&(boolean)field(pcm,"closed"),head.closed(),head.frames(),head.channels(),head.media(),System.nanoTime(),""));
        }catch(RuntimeException error){r.reads.add(new PcmRead(null,null,0,0,0,null,0,0,0,false,false,0,0,"",0,error.toString()));r.queued.incrementAndGet();}
    }
    private static void drain(Run r,long now){for(PcmRead p;(p=r.reads.poll())!=null;){r.queued.decrementAndGet();if(!p.error().isEmpty()){r.failures.add("PCM_RETURN_observer: "+p.error());continue;}
        var s=r.pcm.get(p.pcm());if(s==null){s=new PcmStats(p);r.pcm.put(p.pcm(),s);}s.reads++;s.bytes+=p.bytes();s.nonzero+=p.nonzero();s.eof|=p.eof();if(s.firstNanos==0)s.firstNanos=p.nanos();s.lastNanos=p.nanos();
        if(!p.media().isEmpty())s.media.add(p.media());s.sourceFrames=Math.max(s.sourceFrames,p.sourceFrames());s.sourceChannels=p.sourceChannels();if(p.nonzero()>0)r.lastPositiveTick=now;
        if(p.parent()!=r.parent&&r.parent!=0)r.failures.add("PCM_parent_differs_from_actual_source_parent");}
        for(var p:r.pcm.values())if((boolean)field(p.pcm,"closed")&&!p.closed){p.closed=true;p.closedTick=now;}}
    private static void input(Run r,String what,long now){var row=new JsonObject();row.addProperty("input",what);row.addProperty("client_tick",now);r.inputs.add(row);}
    /** Actual presentation.receive RETURN. Real gameplay lifecycle remains a
     * separate witness from both source Work6 dispatch and PCM reads. */
    public static void delivered(Object packet){var r=current;if(r==null)return;
        long inventory=switch(packet.getClass().getSimpleName()){
            case "FusionGrenadeLifecyclePacket"->1013086087L;case "IncendiaryGrenadeLifecyclePacket"->2581086849L;
            case "HealingGrenadeLifecyclePacket"->1841016428L;case "TripmineGrenadeLifecyclePacket"->2946990961L;
            case "SwarmGrenadeLifecyclePacket"->3199702642L;case "FireboltGrenadeLifecyclePacket"->2202441959L;
            case "ThermiteGrenadeLifecyclePacket"->3969294337L;case "SolarWarlockMeleeLifecyclePacket"->((Number)field(packet,"inventoryHash")).longValue();default->0;};
        if(inventory!=r.spec.superHash()||((Number)field(packet,"ownerId")).intValue()!=r.owner)return;
        long parent=((Number)field(packet,"castIdentity")).longValue();int phase=((Number)field(packet,"phase")).intValue();
        if(r.parent!=0&&r.parent!=parent){r.failures.add("multiple_actual_lifecycle_parents");return;}r.parent=parent;
        r.releasePacket|=phase==1;r.impactPacket|=inventory==CELESTIAL?phase==3:phase==2;
        if(inventory!=CELESTIAL&&phase==4){r.stopPacket=true;r.stopReceiveNanos=System.nanoTime();r.stopServerTick=((Number)field(packet,"serverTick")).longValue();r.stopClientTick=now();}
        if(inventory!=CELESTIAL&&phase==5){r.naturalStopPacket=true;r.naturalStopServerTick=((Number)field(packet,"serverTick")).longValue();}
        if(r.delivered.size()<128){var row=new JsonObject();row.addProperty("packet",packet.getClass().getSimpleName());row.addProperty("owner",r.owner);row.addProperty("parent",parent);row.addProperty("phase",phase);row.addProperty("server_tick",((Number)field(packet,"serverTick")).longValue());row.addProperty("observed_client_tick",now());r.delivered.add(row);}
    }
    /** Real audio state only. A reusable playback/visual phase can remain
     * allocated after its actual sessions, pending events and PCM have ended. */
    private static AudioState audioState(Run r){
        var seen=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());int playbacks=0,sessions=0,pending=0,controlled=0,voices=0;
        for(var o:r.owners){Object p=field(o.wrapper(),"playback");if(p==null||!seen.add(p))continue;playbacks++;
            var actual=(Collection<?>)field(p,"sessions");sessions+=actual.size();pending+=((Collection<?>)field(p,"pending")).size();controlled+=((Map<?,?>)field(p,"controlled")).size();
            for(Object session:actual)for(Object voice:(Collection<?>)field(session,"voices"))if(!((AbstractTickableSoundInstance)voice).isStopped())voices++;
        }
        boolean pcmClosed=r.pcm.values().stream().allMatch(p->(boolean)field(p.pcm,"closed"));
        return new AudioState(playbacks,sessions,pending,controlled,voices,pcmClosed,sessions==0&&pending==0&&controlled==0&&voices==0,System.nanoTime());
    }
    public static void tick(Minecraft mc,Spec spec,int age,long tick){
        var r=current;if(r==null||!r.spec.id().equals(spec.id()))return;drain(r,tick);
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.setYRot(0);mc.player.setXRot(spec.superHash()==CELESTIAL?0:35);
        var s=latest;if(s==null||!s.id().equals(spec.id())||s.entity()!=r.owner)return;
        if(!s.error().isEmpty()){r.failures.add("server_witness: "+s.error());return;}
        if(s.tick()!=r.lastServer){r.lastServer=s.tick();if(r.server.size()<100)r.server.add(JSON.toJsonTree(s));r.released.addAll(s.released());
            if(r.request>=0&&s.cooldown()>0){r.paid=true;if(s.authority()>0)r.authority.add(s.authority());}}
        if(r.request<0&&age>=4){if(s.selected()!=spec.superHash()){r.failures.add("actual_selected_skill_differs");return;}
            NetworkHandler.sendToServer(new AbilityRequestPacket(spec.superHash()==CELESTIAL?2:1));r.request=tick;input(r,"one_normal_C2S_ability_request",tick);return;}
        boolean hasPcm=r.pcm.values().stream().anyMatch(p->p.nonzero>0&&p.parent==r.parent&&r.startedWorks.contains(hex(p.sequence)+":"+p.work));
        if(spec.superHash()!=CELESTIAL&&r.request>=0&&tick-r.request>=25&&r.cancel<0&&r.impactPacket&&hasPcm){
            r.beforeCancel=audioState(r);r.cancelServerTick=s.tick();r.cancelNanos=System.nanoTime();mc.player.connection.sendCommand("d2motionfeedback cancel");r.cancel=tick;input(r,"existing_fixture_real_GuardianAbilities_cancel_after_actual_impact_and_own_PCM",tick);}
        if(spec.superHash()==CELESTIAL)r.ready=r.paid&&r.sourceStart&&hasPcm&&r.naturalClose&&tick-r.request>=65&&r.pcm.values().stream().allMatch(p->p.eof);
        else if(r.cancel>=0&&tick-r.cancel>=16){var state=audioState(r);boolean stopObserved=r.stopPacket&&r.stopReceiveNanos>=r.cancelNanos&&r.stopServerTick>=r.cancelServerTick;
            r.ready=r.paid&&r.sourceStart&&hasPcm&&state.idle()&&state.allPcmClosed()&&(r.beforeCancel.idle()||stopObserved);}
    }
    public static boolean ready(){return current!=null&&current.ready;}
    private static String hex(int v){return String.format("%08X",v);}
    public static JsonObject finish(Spec spec){
        var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;drain(r,now());
        if(r.request<0||!r.paid)r.failures.add("normal_paid_C2S_not_observed");if(!r.sourceStart||r.parent<=0)r.failures.add("own_actual_source_start_not_observed");
        if(!r.authority.contains(r.parent))r.failures.add("source_parent_not_actual_paid_authority");
        if(!r.releasePacket)r.failures.add("same_cast_actual_release_lifecycle_not_observed");
        if(!r.impactPacket)r.failures.add("same_cast_actual_contact_or_field_lifecycle_not_observed");
        if(r.pcm.values().stream().noneMatch(p->p.parent==r.parent&&p.nonzero>0))r.failures.add("own_actual_PCM_RETURN_nonzero_missing");
        if(r.pcm.values().stream().anyMatch(p->p.nonzero>0&&!r.startedWorks.contains(hex(p.sequence)+":"+p.work)))r.failures.add("actual_PCM_original_sequence_work_has_no_matching_actual_source_start");
        if(r.dropped!=0)r.failures.add("PCM_observer_queue_bound_exceeded");
        if(spec.superHash()==CELESTIAL){if(r.cancel>=0||!r.naturalClose||r.closedWithLivePcm||r.pcm.values().stream().anyMatch(p->!p.eof))r.failures.add("Celestial_one_shot_cut_before_actual_natural_PCM_EOF");
            if(r.pcm.values().stream().noneMatch(p->p.sourceFrames>=115000&&p.sourceFrames<=122000))r.failures.add("actual_Celestial_original_2point4_to_2point54_second_media_not_observed");
            // This selected profile has original pitch1 and no pitch curves.
            // PCM can be queued early. Client game ticks can also be caught up
            // or slowed independently of the real audio device. Compare the
            // actual source/close callbacks on the same monotonic clock, never
            // gameTick/20 against PCM seconds.150ms is only observer tolerance.
            for(var p:r.pcm.values())if(p.nonzero>0){if(Math.abs(p.bytes/(2*p.channels)-p.sourceFrames)>2)r.failures.add("Celestial_actual_returned_PCM_not_complete_original_media");
                if(r.firstSourceNanos==0||r.firstOwnerCloseNanos==0)r.failures.add("Celestial_actual_audio_wall_clock_not_covered");
                else if((r.firstOwnerCloseNanos-r.firstSourceNanos)*1e-9<p.sourceFrames/48000.0-.15)r.failures.add("Celestial_actual_owner_closed_before_its_original_media_wall_duration");}}
        else{var after=audioState(r);boolean liveBefore=r.beforeCancel!=null&&!r.beforeCancel.idle();boolean stopObserved=r.stopPacket&&r.stopReceiveNanos>=r.cancelNanos&&r.stopServerTick>=r.cancelServerTick;
            if(r.cancel<0||r.beforeCancel==null)r.failures.add("grenade_real_cancel_after_impact_and_own_PCM_not_requested");
            if(liveBefore&&!stopObserved)r.failures.add("grenade_actual_STOP4_after_live_audio_cancel_not_covered");
            if(!after.idle()||!after.allPcmClosed())r.failures.add("grenade_actual_audio_sessions_voices_or_PCM_not_retired");
            out.add("actual_audio_before_cancel",JSON.toJsonTree(r.beforeCancel));out.add("actual_audio_after_cancel",JSON.toJsonTree(after));out.addProperty("actual_server_tick_observed_before_cancel",r.cancelServerTick);out.addProperty("actual_STOP4_received",r.stopPacket);out.addProperty("actual_STOP4_after_cancel",stopObserved);out.addProperty("actual_STOP4_server_tick",r.stopServerTick);out.addProperty("actual_STOP4_observed_client_tick",r.stopClientTick);
            out.addProperty("actual_NATURAL_STOP5_received",r.naturalStopPacket);out.addProperty("actual_NATURAL_STOP5_server_tick",r.naturalStopServerTick);out.addProperty("live_audio_cancel_cleanup_covered",liveBefore&&stopObserved&&after.idle()&&after.allPcmClosed());
            out.addProperty("audio_already_naturally_idle_before_cancel",r.beforeCancel!=null&&r.beforeCancel.idle()&&r.beforeCancel.allPcmClosed());out.addProperty("visual_phase_container_retirement_required",false);
            if(!liveBefore)out.addProperty("explicit_live_audio_cancel_boundary","not covered: own audio was already idle; natural idle and closed PCM are reported separately");}
        var pcm=new JsonArray();for(var p:r.pcm.values()){var row=new JsonObject();row.addProperty("pcm_object",System.identityHashCode(p.pcm));row.addProperty("playback_object",System.identityHashCode(p.playback));row.addProperty("owner",p.owner);row.addProperty("parent",p.parent);row.addProperty("inventory",p.inventory);
            row.addProperty("sequence",hex(p.sequence));row.addProperty("work",p.work);row.addProperty("sound",hex(p.sound));row.addProperty("entry",hex(p.entry));row.addProperty("actual_read_returns",p.reads);row.addProperty("actual_returned_bytes",p.bytes);row.addProperty("actual_nonzero_samples",p.nonzero);row.addProperty("channels",p.channels);row.addProperty("output_seconds_at_48k",p.bytes/(96000.0*p.channels));row.addProperty("first_read_return_monotonic_nanos",p.firstNanos);row.addProperty("last_read_return_monotonic_nanos",p.lastNanos);row.addProperty("natural_EOF",p.eof);row.addProperty("closed",p.closed);row.addProperty("closed_observed_tick",p.closedTick);row.addProperty("source_media_frames",p.sourceFrames);row.addProperty("source_media_seconds",p.sourceFrames/48000.0);row.add("actual_media",JSON.toJsonTree(p.media));pcm.add(row);}
        out.addProperty("case",spec.id());out.addProperty("inventory",spec.superHash());out.addProperty("actual_parent",r.parent);out.addProperty("actual_paid",r.paid);out.add("actual_authority_instances",JSON.toJsonTree(r.authority));out.add("actual_released_casts",JSON.toJsonTree(r.released));out.add("normal_inputs",r.inputs);out.add("actual_server_witness",r.server);out.add("actual_lifecycle_receive_returns",r.delivered);out.add("actual_source_callbacks",r.sourceEvents);out.add("actual_PCM_returns",pcm);out.add("actual_owner_close",r.closedOwners);
        out.addProperty("actual_first_source_tick",r.firstSource);out.addProperty("actual_first_owner_close_tick",r.firstOwnerClose);out.addProperty("actual_first_source_monotonic_nanos",r.firstSourceNanos);out.addProperty("actual_first_owner_close_monotonic_nanos",r.firstOwnerCloseNanos);if(r.firstSourceNanos!=0&&r.firstOwnerCloseNanos!=0)out.addProperty("actual_owner_wall_seconds",(r.firstOwnerCloseNanos-r.firstSourceNanos)*1e-9);out.addProperty("audio_tail_clock","actual source/close System.nanoTime; game ticks are identity only");out.addProperty("source_dispatch_is_separate_from_PCM",true);out.addProperty("observer_plays_or_advances_audio",false);out.addProperty("audible_acceptance",false);out.addProperty("native_DSP_complete",false);out.addProperty("all_conditional_source_nodes_required",false);
        out.add("explicit_unconverted_plugin_exclusions",JSON.toJsonTree(List.of("Tripmine 80C38F6C:4","Thermite 80C39472:6")));out.add("failures",JSON.toJsonTree(r.failures));releaseProbes();current=null;return out;
    }
    private static void releaseProbes(){var r=current;if(r==null)return;if(NativeSolarGrenadeAudio.sourceEventProbe==r.ourGrenade)NativeSolarGrenadeAudio.sourceEventProbe=r.priorGrenade;if(NativeSolarWarlockMeleeAudio.sourceEventProbe==r.ourMelee)NativeSolarWarlockMeleeAudio.sourceEventProbe=r.priorMelee;}
    public static void cleanup(){releaseProbes();current=null;latest=null;}
    private NativeSmallSkillAudioFeedback(){}
}
