package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.render.NativeTitanSuperAudio;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;

/** One actual paid HoS throw. Observes fragment identity, source callbacks and
 * real PCM read returns; no subscriber, cast factory, receive replay or read(). */
public final class TitanHoSFragmentAudioFeedback {
    private static final long ITEM=2747500761L;
    private static final int SEQUENCE=0x80C3D668;
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static volatile Run current;
    private static volatile Facts latest;
    private static long serverParent;
    private static ServerPlayer serverPlayer;
    private static Path output;
    private static String candidate,previousDiagnostic;
    private record Facts(long tick,int owner,long selected,long parent,int busy,int charge,
                         List<HammerOfSolLifecyclePacket> parentEvents,List<HammerOfSolFragmentPacket> fragments,String error){}
    private static final class Owner {
        final Object helper,phase;final long parent;final int fragment,ordinal;volatile Object playback;
        boolean start,companion;long startNanos,companionNanos;
        Owner(Object helper,Object phase,long parent,int fragment,int ordinal){this.helper=helper;this.phase=phase;this.parent=parent;this.fragment=fragment;this.ordinal=ordinal;}
    }
    private record Read(Owner owner,Object pcm,Object playback,int bytes,int nonzero,String media,boolean closed,String error){}
    private static final class PcmStats {
        final Owner owner;final Object pcm,playback;long reads,bytes,nonzero;final Set<String> media=new LinkedHashSet<>();
        PcmStats(Read row){owner=row.owner();pcm=row.pcm();playback=row.playback();}
    }
    private static final class Run {
        final Spec spec;final int player;final List<Owner> owners=new CopyOnWriteArrayList<>();
        final Set<String> failures=new LinkedHashSet<>();final JsonArray inputs=new JsonArray(),callbacks=new JsonArray();
        final Map<Object,PcmStats> pcm=new IdentityHashMap<>();final Map<Integer,Set<Integer>> serverKinds=new LinkedHashMap<>(),clientKinds=new LinkedHashMap<>();
        final Map<Integer,HammerOfSolFragmentPacket> births=new LinkedHashMap<>(),removals=new LinkedHashMap<>();
        final Set<Integer> parentKinds=new LinkedHashSet<>();final Map<Integer,HammerOfSolLifecyclePacket> parentByPhase=new LinkedHashMap<>();
        final ConcurrentLinkedQueue<Read> reads=new ConcurrentLinkedQueue<>();final AtomicInteger queued=new AtomicInteger();
        long request=-1,parent,throwKey=-1,cancel=-1,lastServer=-1;int dropped;boolean paid,ready;
        Consumer<NativeTitanSuperAudio.SourceEvent> prior,ours;
        Run(Spec spec,int player){this.spec=spec;this.player=player;}
    }
    public static List<Spec> cases(){return List.of(new Spec("titan_hos_fragment_native_audio","minecraft:air","titan_hos_audio",330,false,false,ITEM));}
    public static boolean matches(Spec spec){return spec.kind().equals("titan_hos_audio");}
    public static void configure(Path directory,String sha){output=directory.resolve("titan-hos-fragment-audio/receipt.json");candidate=sha;}
    public static void begin(Spec spec){cleanup();latest=null;if(!matches(spec))return;var r=new Run(spec,Minecraft.getInstance().player.getId());current=r;
        previousDiagnostic=System.getProperty("destiny2mod.hammerOfSolFullHarness");System.setProperty("destiny2mod.hammerOfSolFullHarness","true");
        r.prior=NativeTitanSuperAudio.sourceEventProbe;r.ours=e->{if(r.prior!=null)r.prior.accept(e);source(r,e);};NativeTitanSuperAudio.sourceEventProbe=r.ours;}
    /** Existing fixture server tick only; actual source publishers are untouched. */
    public static void serverTick(ServerPlayer player,Spec spec){if(!matches(spec))return;
        try{if(serverPlayer!=player){serverPlayer=player;serverParent=0;}var state=NativeRoamingSupers.trackingState(player);if(state!=null&&state.inventoryHash()==ITEM)serverParent=state.castIdentity();
            var selected=NativeSuperAnimations.selected(player);
            latest=new Facts(player.level().getGameTime(),player.getId(),selected==null?0:selected.inventoryHash(),serverParent,player.getData(ModAttachmentTypes.ARC_BUSY.get()),player.getData(ModAttachmentTypes.SUPER_CHARGE.get()),
                serverParent<=0?List.of():NativeHammerOfSolEvents.diagnosticPackets(serverParent),serverParent<=0?List.of():NativeHammerOfSolFragmentEvents.diagnosticPackets(serverParent),"");
        }catch(Exception e){latest=new Facts(player.level().getGameTime(),player.getId(),0,0,0,0,List.of(),List.of(),e.toString());}}
    private static final ClassValue<Map<String,Field>> FIELDS=new ClassValue<>(){protected Map<String,Field> computeValue(Class<?> type){var result=new HashMap<String,Field>();for(var f:type.getDeclaredFields()){f.setAccessible(true);result.put(f.getName(),f);}return result;}};
    private static Object field(Object o,String name){try{return Objects.requireNonNull(FIELDS.get(o.getClass()).get(name),"Missing actual field "+name).get(o);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
    private static long number(Object value){return ((Number)value).longValue();}
    private static long now(){var level=Minecraft.getInstance().level;return level==null?-1:level.getGameTime();}
    /** RETURN of actual NativeTitanSuperAudio.hammer(phase), before Work start. */
    public static void ownerCreated(Object phase,Object helper){var r=current;if(r==null)return;
        try{if(number(field(phase,"sequence"))!=SEQUENCE||number(field(phase,"scope"))!=5)return;var cast=field(phase,"cast");var id=field(cast,"id");
            if(number(field(id,"owner"))!=r.player)return;long parent=number(field(id,"cast"));int fragment=(int)number(field(phase,"projectileId")),ordinal=(int)number(field(phase,"targetId"));
            for(var old:r.owners)if(old.fragment==fragment){r.failures.add("duplicate_actual_fragment_audio_owner");return;}
            r.owners.add(new Owner(helper,phase,parent,fragment,ordinal));
        }catch(RuntimeException e){r.failures.add("actual_owner_constructor_observer: "+e);}}
    private static Object work(Owner owner){return ((Map<?,?>)field(owner.helper,"works")).get(0);}
    private static Object playback(Owner owner){if(owner.playback!=null)return owner.playback;var work=work(owner);var actual=work==null?null:field(work,"audio");if(actual!=null)owner.playback=actual;return actual;}
    private static void source(Run r,NativeTitanSuperAudio.SourceEvent event){if(current!=r||event.owner().getId()!=r.player||event.sequence()!=SEQUENCE||event.work()!=0)return;
        try{var candidates=new ArrayList<Owner>();for(var owner:r.owners){if(owner.parent!=event.parent())continue;var work=work(owner);if(work==null)continue;
                if(event.phase().equals("start")&&!owner.start&&(boolean)field(work,"started"))candidates.add(owner);
                if(event.phase().equals("companion")&&owner.start&&!owner.companion&&(boolean)field(work,"ended")&&number(field(work,"handle"))==-1)candidates.add(owner);}
            // SourceEvent is emitted synchronously immediately after the state
            // transition. Only its one newly transitioned Work may join it.
            if(candidates.size()!=1){r.failures.add("source_callback_has_no_unique_actual_fragment_work_"+event.phase());return;}var owner=candidates.getFirst();
            if(event.phase().equals("start")){owner.start=true;owner.startNanos=System.nanoTime();playback(owner);}else{owner.companion=true;owner.companionNanos=System.nanoTime();}
            var row=new JsonObject();row.addProperty("parent",owner.parent);row.addProperty("actual_fragment",owner.fragment);row.addProperty("source_sequence","80C3D668");row.addProperty("work",0);row.addProperty("phase",event.phase());row.addProperty("client_tick",now());row.addProperty("point",event.point().toString());r.callbacks.add(row);
        }catch(RuntimeException e){r.failures.add("actual_source_callback_observer: "+e);}}
    /** Reuses the existing read-head record; reading never advances the PCM. */
    public static NativeSmallSkillAudioFeedback.ReadHead pcmBeginning(Object pcm){var r=current;if(r==null)return null;
        try{var session=field(field(pcm,"voice"),"session");var definition=field(session,"source");if(number(field(definition,"sequence"))!=SEQUENCE||number(field(definition,"workIndex"))!=0)return null;
            String leaf=(String)field(pcm,"leaf"),media="";int frames=0,channels=0;if(leaf!=null){var nodes=(JsonObject)field(session,"nodes");media=nodes.getAsJsonObject(leaf).get("media").getAsString();var clip=((Map<?,?>)field(pcm,"clips")).get(media);channels=(int)number(field(clip,"channels"));frames=((short[])field(clip,"samples")).length/channels;}
            return new NativeSmallSkillAudioFeedback.ReadHead((boolean)field(pcm,"closed"),media,frames,channels);
        }catch(RuntimeException e){r.reads.add(new Read(null,null,null,0,0,"",false,e.toString()));r.queued.incrementAndGet();return null;}}
    public static void pcmReturned(Object pcm,ByteBuffer returned,NativeSmallSkillAudioFeedback.ReadHead head){var r=current;if(r==null||head==null)return;
        try{var session=field(field(pcm,"voice"),"session");var definition=field(session,"source");if(number(field(definition,"sequence"))!=SEQUENCE||number(field(definition,"workIndex"))!=0||number(field(definition,"soundTag"))!=0x80D4B57B||number(field(definition,"entryEvent"))!=0x55AB36AC)return;
            var actual=field(session,"this$0");Owner owner=null;for(var candidate:r.owners)if(playback(candidate)==actual){owner=candidate;break;}if(owner==null)throw new IllegalStateException("PCM has no exact actual fragment audio owner");
            int bytes=returned==null?0:returned.remaining(),nonzero=0;var buffer=returned==null?null:returned.duplicate().order(ByteOrder.LITTLE_ENDIAN);if(buffer!=null)while(buffer.remaining()>=2)if(buffer.getShort()!=0)nonzero++;
            if(r.queued.incrementAndGet()>4096){r.queued.decrementAndGet();r.dropped++;return;}r.reads.add(new Read(owner,pcm,actual,bytes,nonzero,head.media(),(boolean)field(pcm,"closed"),""));
        }catch(RuntimeException e){r.reads.add(new Read(null,null,null,0,0,"",false,e.toString()));r.queued.incrementAndGet();}}
    private static void drain(Run r){for(Read read;(read=r.reads.poll())!=null;){r.queued.decrementAndGet();if(!read.error().isEmpty()){r.failures.add("actual_PCM_return_observer: "+read.error());continue;}var stats=r.pcm.get(read.pcm());if(stats==null){stats=new PcmStats(read);r.pcm.put(read.pcm(),stats);}stats.reads++;stats.bytes+=read.bytes();stats.nonzero+=read.nonzero();if(!read.media().isEmpty())stats.media.add(read.media());}}
    private static boolean idle(Run r){for(var owner:r.owners){var p=playback(owner);if(p==null)return false;if(!((Collection<?>)field(p,"sessions")).isEmpty()||!((Collection<?>)field(p,"pending")).isEmpty()||!((Map<?,?>)field(p,"controlled")).isEmpty())return false;}
        return !r.pcm.isEmpty()&&r.pcm.values().stream().allMatch(p->(boolean)field(p.pcm,"closed"));}
    private static boolean allJoined(Run r){return r.births.size()==4&&r.removals.keySet().containsAll(r.births.keySet())&&r.owners.size()==4&&r.owners.stream().allMatch(o->o.parent==r.parent&&r.births.containsKey(o.fragment)&&r.births.get(o.fragment).fragmentOrdinal()==o.ordinal&&o.start&&o.companion&&r.pcm.values().stream().anyMatch(p->p.owner==o&&p.nonzero>0));}
    private static void input(Run r,String name,long tick){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",tick);r.inputs.add(row);}
    public static void tick(Minecraft mc,Spec spec,int age,long tick){var r=current;if(r==null||!r.spec.id().equals(spec.id()))return;drain(r);
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);mc.player.setYRot(0);mc.player.setXRot(35);
        var facts=latest;if(facts==null||facts.owner()!=r.player)return;if(!facts.error().isEmpty()){r.failures.add("actual_server_observer: "+facts.error());return;}
        if(facts.tick()!=r.lastServer){r.lastServer=facts.tick();if(facts.parent()>0){if(r.parent!=0&&r.parent!=facts.parent())r.failures.add("more_than_one_paid_parent");r.parent=facts.parent();r.paid|=facts.charge()<FistsRules.CHARGE;}
            for(var event:facts.parentEvents()){if(event.castIdentity()!=r.parent||event.ownerId()!=r.player)r.failures.add("foreign_parent_event");else{r.parentKinds.add(event.phase());r.parentByPhase.put(event.phase(),event);}}
            for(var event:facts.fragments()){if(event.castIdentity()!=r.parent||event.ownerId()!=r.player){r.failures.add("foreign_fragment_event");continue;}r.serverKinds.computeIfAbsent(event.entityId(),k->new LinkedHashSet<>()).add(event.phase());if(event.phase()==0)r.births.putIfAbsent(event.entityId(),event);if(event.phase()==2)r.removals.put(event.entityId(),event);}}
        if(r.parent>0){var id=new com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeOwner.Identity(r.player,r.parent);
            for(var event:com.atlanticpho.destiny2mod.client.render.NativeHammerOfSolFragmentsClient.diagnosticPackets(id))if(event.ownerId()==r.player&&event.castIdentity()==r.parent)r.clientKinds.computeIfAbsent(event.entityId(),k->new LinkedHashSet<>()).add(event.phase());}
        if(r.request<0&&age>=8&&mc.player.onGround()){if(facts.selected()!=ITEM){r.failures.add("wrong_actual_super_selected");return;}NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.request=tick;input(r,"one_normal_paid_super_slot3",tick);return;}
        var roaming=NativeRoamingSuperClient.state(mc.player);if(r.throwKey<0&&r.paid&&facts.busy()==0&&roaming!=null&&roaming.inventoryHash()==ITEM&&roaming.castId()==r.parent&&GuardianActionClient.actionKind(mc.player)!=86){r.throwKey=tick;input(r,"normal_primary_attack_key_three_ticks",tick);}
        if(r.throwKey>=0&&tick-r.throwKey<3&&r.cancel<0)mc.options.keyAttack.setDown(true);
        if(r.cancel<0&&allJoined(r)&&r.clientKinds.values().size()==4&&r.clientKinds.values().stream().allMatch(s->s.containsAll(Set.of(0,2)))){mc.player.connection.sendCommand("d2motionfeedback cancel");r.cancel=tick;input(r,"normal_cancel_only_after_all_actual_fragment_REMOVED_and_source_companions",tick);}
        if(r.cancel>=0&&tick-r.cancel>=12&&allJoined(r)&&idle(r)&&NativeRoamingSuperClient.state(mc.player)==null)r.ready=true;
    }
    public static boolean ready(){return current!=null&&current.ready;}
    public static JsonObject finish(Spec spec){var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;drain(r);
        if(r.request<0||!r.paid||r.parent<=0||r.throwKey<0)r.failures.add("actual_paid_HoS_and_normal_primary_missing");if(!r.parentKinds.containsAll(Set.of(HammerOfSolLifecyclePacket.ATTACK,HammerOfSolLifecyclePacket.RELEASE,HammerOfSolLifecyclePacket.CONTACT)))r.failures.add("actual_parent_throw_release_contact_missing");
        if(!allJoined(r))r.failures.add("four_same_fragment_BORN_REMOVED_source_start_companion_and_nonzero_PCM_not_joined");
        for(var birth:r.births.values()){var removed=r.removals.get(birth.entityId());if(removed==null||!removed.reason().equals("source_expiry")||removed.serverTick()-birth.serverTick()<200)r.failures.add("fragment_removed_before_own_source_lifetime");if(!r.clientKinds.getOrDefault(birth.entityId(),Set.of()).containsAll(Set.of(0,2)))r.failures.add("actual_fragment_BORN_REMOVED_not_received");var release=r.parentByPhase.get(HammerOfSolLifecyclePacket.RELEASE);if(release==null||release.projectileId()!=birth.parentProjectile())r.failures.add("fragment_not_owned_by_actual_released_parent");}
        if(r.cancel<0||!r.ready||!idle(r))r.failures.add("normal_owner_cleanup_or_actual_PCM_close_missing");if(r.dropped>0)r.failures.add("PCM_observer_bound_exceeded");
        out.addProperty("case",spec.id());out.addProperty("candidate_sha256",candidate);out.addProperty("actual_parent",r.parent);out.addProperty("actual_paid",r.paid);out.addProperty("actual_source_sequence","80C3D668");out.addProperty("source_work",0);out.add("normal_inputs",r.inputs);out.add("actual_parent_event_kinds",JSON.toJsonTree(r.parentKinds));out.add("actual_fragment_births",JSON.toJsonTree(r.births.values()));out.add("actual_fragment_removals",JSON.toJsonTree(r.removals.values()));out.add("actual_client_fragment_kinds",JSON.toJsonTree(r.clientKinds));out.add("actual_source_callbacks",r.callbacks);
        var rows=new JsonArray();for(var stats:r.pcm.values()){var row=new JsonObject();row.addProperty("actual_fragment",stats.owner.fragment);row.addProperty("actual_parent",stats.owner.parent);row.addProperty("pcm_object",System.identityHashCode(stats.pcm));row.addProperty("playback_object",System.identityHashCode(stats.playback));row.addProperty("read_returns",stats.reads);row.addProperty("returned_bytes",stats.bytes);row.addProperty("nonzero_samples",stats.nonzero);row.addProperty("actual_PCM_closed",(boolean)field(stats.pcm,"closed"));row.add("actual_media",JSON.toJsonTree(stats.media));rows.add(row);}out.add("actual_PCM_return_joins",rows);out.add("failures",JSON.toJsonTree(r.failures));out.addProperty("observer_plays_or_advances_audio",false);out.addProperty("grip_retested",false);out.addProperty("audible_or_visual_acceptance",false);
        try{if(output!=null){Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(out)+"\n");}}catch(Exception e){r.failures.add("receipt_write_failed: "+e);out.add("failures",JSON.toJsonTree(r.failures));}cleanup();return out;}
    public static void cleanup(){var r=current;if(r!=null){if(NativeTitanSuperAudio.sourceEventProbe==r.ours)NativeTitanSuperAudio.sourceEventProbe=r.prior;if(previousDiagnostic==null)System.clearProperty("destiny2mod.hammerOfSolFullHarness");else System.setProperty("destiny2mod.hammerOfSolFullHarness",previousDiagnostic);}current=null;latest=null;}
    private TitanHoSFragmentAudioFeedback(){}
}
