package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.network.StasisResponsePacket;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioListenerInputs;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.SolarRiftLifecyclePacket;
import com.atlanticpho.destiny2mod.network.SolarHunterCue;
import com.atlanticpho.destiny2mod.ability.SolarPassives;
import com.google.gson.JsonObject;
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

/** Root sound works of accepted Arc actions. Position and listener inputs come from the live owner. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeArcSkillAudio {
    private static final long THUNDERCLAP=2708585279L;
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/arc/skill_audio.json");
    record Cue(double ticks,NativeSolarWork6.Definition work){}
    enum Trigger { STASIS_VICTIM, CRYSTAL, STASIS_FLIGHT, STASIS_RELEASE, SOLAR_MOTION, ACTION, COMMIT, RIFT, PLACED_WORK, FIRESPRITE, HELLION, HUNTER, SUNSPOT, GAMBLE_ACTOR }
    record ScheduleKey(long inventory,Trigger trigger){}
    record Schedule(ResourceLocation resource,List<Cue> cues,Trigger trigger){}
    private static Map<ScheduleKey,Schedule> schedules=Map.of();
    private static ClientLevel world;
    private record Ledger(Entity owner,long publication){}
    // Only the stateless playback machinery is linked by the bank worker.
    // Entity, clock and stream creation remain bound to actual delivery.
    static void preparePlayback(Map<ScheduleKey,Schedule> tracks){
        if(tracks.isEmpty())return;
        NativeAudioListenerInputs.sample(null,null);
        try{
            var lookup=java.lang.invoke.MethodHandles.lookup();
            lookup.ensureInitialized(Voice.class);
            if(tracks.keySet().stream().anyMatch(k->k.trigger()==Trigger.ACTION||k.trigger()==Trigger.COMMIT)){
                lookup.ensureInitialized(Ledger.class);
                com.atlanticpho.destiny2mod.client.NativeArcAbilityAudioClient.handler();
            }
        }catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    private static final Map<Integer,Ledger> LEDGERS=new HashMap<>();
    private static final Map<Long,Voice> VOICES=new HashMap<>();
    private record StaffShot(Entity owner,long event){}
    // One sound object for preparation and release. The second bank explicitly
    // stops 1EA001A7 from the first bank, scoped to this shot of this staff.
    private static final Map<StaffShot,NativeSolarMcAudioPlayback> preparingStaff=new HashMap<>();
    private static final Map<NativeSolarMcAudioPlayback,Double> anchoredSounds=new HashMap<>();
    public record SourceEvent(Entity owner,long identity,long inventory,int sequence,int work,String phase){}
    /** Actual dispatch evidence; this is not a listening acceptance result. */
    public static boolean supports(long inventory){return schedules.containsKey(new ScheduleKey(inventory,Trigger.ACTION));}
    private static int hex(JsonObject row,String name){return Integer.parseUnsignedInt(row.get(name).getAsString(),16);}
    static void prepare(ResourceLocation id,JsonObject root,Map<ScheduleKey,Schedule> destination)throws IOException {
        var policy=root.getAsJsonObject("host_policy");
        boolean commit=policy!=null&&policy.has("arc_release_root")&&policy.get("arc_release_root").getAsBoolean();
        boolean crystal=policy!=null&&policy.has("stasis_crystal")&&policy.get("stasis_crystal").getAsBoolean();
        boolean victim=crystal&&policy.has("stasis_victim")&&policy.get("stasis_victim").getAsBoolean();
        boolean iceFlight=policy!=null&&policy.has("stasis_flight")&&policy.get("stasis_flight").getAsBoolean();
        boolean ice=policy!=null&&policy.has("stasis_release")&&policy.get("stasis_release").getAsBoolean();
        boolean solarMotion=policy!=null&&policy.has("solar_action_fx")&&policy.get("solar_action_fx").getAsBoolean();
        boolean gambleActor=policy!=null&&policy.has("solar_gamble_actor")&&policy.get("solar_gamble_actor").getAsBoolean();
        boolean hunter=policy!=null&&policy.has("solar_hunter_cues")&&policy.get("solar_hunter_cues").getAsBoolean();
        boolean hellion=policy!=null&&policy.has("solar_hellion")&&policy.get("solar_hellion").getAsBoolean();
        boolean sunspot=policy!=null&&policy.has("solar_sunspot")&&policy.get("solar_sunspot").getAsBoolean();
        boolean sprite=policy!=null&&policy.has("solar_firesprite")&&policy.get("solar_firesprite").getAsBoolean();
        boolean placed=policy!=null&&policy.has("arc_placed_rift")&&policy.get("arc_placed_rift").getAsBoolean();
        boolean placedWork=policy!=null&&((policy.has("arc_placed_work")&&policy.get("arc_placed_work").getAsBoolean())
            ||(policy.has("solar_placed_work")&&policy.get("solar_placed_work").getAsBoolean()));
        if(!crystal&&!iceFlight&&!ice&&!solarMotion&&!gambleActor&&!sunspot&&!hunter&&!hellion&&!sprite&&!commit&&!placed&&!placedWork&&!id.equals(PROFILE)&&(policy==null||!policy.has("arc_action_root")||!policy.get("arc_action_root").getAsBoolean()))return;
        var works=root.getAsJsonArray("works");
        var cues=java.util.Arrays.asList(new Cue[works.size()]);
        int next=0;
        long inventory=0;
        for(var element:works){
            var row=element.getAsJsonObject();
            long owner=row.get("inventory_hash").getAsLong();
            if(row.has("parent_group")&&row.get("parent_group").getAsInt()!=0
                &&!crystal&&!iceFlight&&!solarMotion&&!gambleActor&&!hunter&&!hellion&&!sprite&&!placedWork&&!(placed&&row.has("zero_delay_parallel_ancestors"))&&!startsWithOrdinaryThrow(row))
                throw new IOException("Inactive sound root "+id);
            inventory=owner;
            var placements=row.getAsJsonArray("routes");
            var routes=new ArrayList<NativeSolarWork6.Route>(placements.size());
            for(var value:placements){
                var route=value.getAsJsonObject();
                routes.add(new NativeSolarWork6.Route(route.get("offset").getAsInt(),route.get("kind").getAsInt(),hex(route,"socket_name")));
            }
            var parameters=row.getAsJsonArray("parameters");
            var inputs=new ArrayList<NativeSolarWork6.Parameter>(parameters.size());
            for(var value:parameters){
                var param=value.getAsJsonObject();
                int key=hex(param,"name");
                // Thunderclap supplies this expression but no node in its original bank consumes it.
                if(key==0xD16E1FA3&&owner==THUNDERCLAP)continue;
                inputs.add(new NativeSolarWork6.Parameter(param.get("offset").getAsInt(),key,param.get("bound_input").getAsInt()));
            }
            var work=new NativeSolarWork6.Definition(hex(row,"sequence"),row.get("work").getAsInt(),row.get("offset").getAsInt(),
                hex(row,"sound"),hex(row,"entry_event"),hex(row,"companion_event"),routes,inputs);
            double ticks=row.has("start")?row.get("start").getAsDouble()*20:0;
            var cue=new Cue(ticks,work);
            if(gambleActor){
                int index=switch(work.sequence()){
                    case 0x80C33E85 -> 0;
                    case 0x80C33E88 -> 1;
                    case 0x80C33EC2 -> 2;
                    case 0x80C33E7E -> 3;
                    default -> throw new IOException("Unrecognized Gamble sound sequence");
                };
                cues.set(index,cue);
            }else cues.set(next++,cue);
        }
        if(!gambleActor)cues.sort(java.util.Comparator.comparingDouble(Cue::ticks));
        if(hellion){
            double endTick=policy.getAsJsonArray("terminal_gate").get(1).getAsDouble()*20;
            cues.set(1,new Cue(endTick,cues.get(1).work()));
        }
        if(hunter&&inventory!=SolarPassives.GAMBLE)prepareHunter(policy,cues);
        var schedule=new Schedule(id,cues,victim?Trigger.STASIS_VICTIM:crystal?Trigger.CRYSTAL:iceFlight?Trigger.STASIS_FLIGHT:ice?Trigger.STASIS_RELEASE:solarMotion?Trigger.SOLAR_MOTION:gambleActor?Trigger.GAMBLE_ACTOR:sunspot?Trigger.SUNSPOT:hunter?Trigger.HUNTER:hellion?Trigger.HELLION:sprite?Trigger.FIRESPRITE:placedWork?Trigger.PLACED_WORK:placed?Trigger.RIFT:commit?Trigger.COMMIT:Trigger.ACTION);
        if(policy!=null&&policy.has("owner_items")){
            var owners=policy.getAsJsonArray("owner_items");
            for(var owner:owners)register(destination,owner.getAsLong(),schedule);
        }else register(destination,inventory,schedule);
    }
    // Compile the three source ranges to direct indices at resource reload.
    // SolarAspects evaluates the 80C3D0BA count and signed difference
    // per player. Only group entry reaches the network and audio mixer.
    private static void prepareHunter(JsonObject policy,List<Cue> cues)throws IOException {
        var gates=policy.getAsJsonObject("gates");
        var ordered=new Cue[3];
        for(var cue:cues){
            var work=cue.work();
            int group=switch(work.workIndex()){case 2->4;case 3->6;case 4->7;default->throw new IOException("Unknown mark work");};
            var gate=gates.getAsJsonObject(Integer.toString(group));
            for(int i=1;i<=3;i++)if(inside(gate,i))ordered[i-1]=cue;
        }
        for(int i=0;i<3;i++)cues.set(i,ordered[i]);
    }
    private static boolean inside(JsonObject range,int value){
        return range.get("minimum").getAsFloat()<=value&&value<range.get("maximum_exclusive").getAsFloat();
    }
    public static void hunter(SolarHunterCue message){
        syncWorld();
        if(world==null)return;
        var owner=world.getEntity(message.owner());
        if(owner==null||!present(owner)||message.kind()!=SolarHunterCue.THROW&&owner!=Minecraft.getInstance().player)return;
        boolean marking=message.kind()<=SolarHunterCue.MARK_THREE;
        long inventory=marking?SolarPassives.CRACK:SolarPassives.GAMBLE;
        var schedule=schedules.get(new ScheduleKey(inventory,Trigger.HUNTER));
        if(schedule==null)return;
        int slot=marking?message.kind()-1:message.kind()==SolarHunterCue.THROW?0:1;
        var work=schedule.cues().get(slot).work();
        var audio=new NativeSolarMcAudioPlayback(owner,message.event(),schedule.resource(),owner::position);
        var parameters=work.parameters().isEmpty()?NativeSolarAudioParameters.ownedWork6(List.of(),-1,null):
                relationInput(NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player).relation());
        audio.playOneShot(work,null,parameters);
        anchoredSounds.put(audio,ordinal());

    }
    enum GambleSound { FLIGHT, SHOT, BURN, ATTACHED }
    record ActorVoice(NativeSolarMcAudioPlayback audio,int handle){
        void stop(){
            if(!anchoredSounds.containsKey(audio))return;
            audio.stop(handle,-1,4);

        }
    }
    public static void stasisRelease(Entity owner,long event,long inventory){
        if(owner==null)return;
        var schedule=schedules.get(new ScheduleKey(inventory,Trigger.STASIS_RELEASE));
        if(schedule==null)return;
        var work=schedule.cues().getFirst().work();
        playMotion(owner,event,inventory,schedule,work.sequence(),work.workIndex());
    }
    static void solarMotion(Entity owner,long event,long inventory,int sequence,int index){
        playMotion(owner,event,inventory,schedules.get(new ScheduleKey(inventory,Trigger.SOLAR_MOTION)),sequence,index);
    }
    private static void playMotion(Entity owner,long event,long inventory,Schedule schedule,int sequence,int index){
        if(schedule==null)return;
        for(var cue:schedule.cues()){
            var work=cue.work();
            if(work.sequence()!=sequence||work.workIndex()!=index)continue;
            var listener=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player);
            var inputs=new ArrayList<NativeSolarWork6.ParameterValue>();
            for(var param:work.parameters())inputs.add(new NativeSolarWork6.ParameterValue(param.originalName(),
                param.originalName()==0xDC44E70B?listener.listenerOwner():listener.relation()));
            var audio=new NativeSolarMcAudioPlayback(owner,event,schedule.resource(),owner::position);
            audio.playOneShot(work,null,NativeSolarAudioParameters.ownedWork6(inputs,-1,null));
            anchoredSounds.put(audio,ordinal());

            return;
        }
    }
    static ActorVoice gamble(Entity owner,long event,GambleSound sound,java.util.function.Supplier<net.minecraft.world.phys.Vec3> point){
        var schedule=schedules.get(new ScheduleKey(SolarPassives.GAMBLE,Trigger.GAMBLE_ACTOR));
        if(schedule==null)return null;
        return anchoredVoice(owner,event,SolarPassives.GAMBLE,schedule,schedule.cues().get(sound.ordinal()).work(),point);
    }
    static ActorVoice crystal(Entity owner,long event,int sequence,int index,net.minecraft.world.phys.Vec3 at){
        return iceActor(owner,event,1399217L,sequence,index,()->at);
    }
    static boolean hasIceTrack(long inventory){
        return schedules.containsKey(new ScheduleKey(inventory,Trigger.CRYSTAL));
    }
    static ActorVoice iceActor(Entity owner,long event,long inventory,int sequence,int index,java.util.function.Supplier<net.minecraft.world.phys.Vec3> at){
        return iceActor(owner,event,inventory,sequence,index,at,null);
    }
    static ActorVoice iceActor(Entity owner,long event,long inventory,int sequence,int index,java.util.function.Supplier<net.minecraft.world.phys.Vec3> at,NativeThermiteSourceTimeline.Host phase){
        // 399C7 terminal entity 39A88 shares 31FC2 W1 with the staff bolt.
        // One prepared definition, distinct actor and cast identity per play.
        long source=inventory==2625980631L&&sequence==0x80C31FC2?3683904166L:inventory;
        var track=schedules.get(new ScheduleKey(source,Trigger.CRYSTAL));
        if(track!=null)for(var cue:track.cues()){
            var work=cue.work();
            if(work.sequence()==sequence&&work.workIndex()==index){
                if(work.routes().getFirst().originalKind()==2&&owner instanceof net.minecraft.client.player.AbstractClientPlayer player){
                    var mc=Minecraft.getInstance();
                    var view=mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson()
                        ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                    var socket=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.CHEST);
                    if(socket.isEmpty()){
                        // A cast can start before this draw publishes the posed chest.
                        // Retain only one-shots on their live cast, never a global queue.
                        if(phase instanceof NativeArcGrenadePhases.Phase cast&&cast.stasisMotion
                                &&work.companionEvent()==NativeSolarWork6.EMPTY_NAME){
                            cast.awaitChest(pos->anchoredVoice(owner,event,inventory,track,work,()->pos,cast));
                        }
                        return null;
                    }
                    at=socket.get()::worldPosition;
                }
                return anchoredVoice(owner,event,inventory,track,work,at,phase);
            }
        }
        return null;
    }
    static ActorVoice flight(Entity owner,long event,long inventory,int sequence,int index,Entity carrier){
        var schedule=schedules.get(new ScheduleKey(inventory,Trigger.STASIS_FLIGHT));
        if(schedule==null||carrier==null||carrier.isRemoved())return null;
        var work=schedule.cues().getFirst().work();
        if(work.sequence()!=sequence||work.workIndex()!=index)return null;
        return anchoredVoice(owner,event,inventory,schedule,work,carrier::position);
    }
    private static ActorVoice anchoredVoice(Entity owner,long event,long inventory,Schedule schedule,NativeSolarWork6.Definition work,
                                              java.util.function.Supplier<net.minecraft.world.phys.Vec3> point){
        return anchoredVoice(owner,event,inventory,schedule,work,point,null);
    }
    private static ActorVoice anchoredVoice(Entity owner,long event,long inventory,Schedule schedule,NativeSolarWork6.Definition work,
                                              java.util.function.Supplier<net.minecraft.world.phys.Vec3> point,NativeThermiteSourceTimeline.Host phase){
        return anchoredVoice(owner,event,inventory,schedule,work,point,phase,0);
    }
    private static ActorVoice anchoredVoice(Entity owner,long event,long inventory,Schedule schedule,NativeSolarWork6.Definition work,
              java.util.function.Supplier<net.minecraft.world.phys.Vec3> point,NativeThermiteSourceTimeline.Host phase,float seconds){
        var listener=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player);
        var values=new ArrayList<NativeSolarWork6.ParameterValue>();
        for(var param:work.parameters()){
            int key=param.originalName();
            float value=switch(key){
                case 0xDC44E70B -> listener.listenerOwner();
                case 0xE729F6E8 -> listener.relation();
                case 0xD56F3508 -> 1f;
                default -> schedule.trigger()==Trigger.STASIS_VICTIM?seconds:phase.scalar(key);
            };
            values.add(new NativeSolarWork6.ParameterValue(key,value));
        }
        var parameters=NativeSolarAudioParameters.ownedWork6(values,-1,null);
        NativeSolarMcAudioPlayback audio=null;
        if(work.sequence()==0x80C3197D)audio=preparingStaff.remove(new StaffShot(owner,event));
        if(audio==null)audio=new NativeSolarMcAudioPlayback(owner,event,schedule.resource(),point);
        if(work.sequence()==0x80C3196D)preparingStaff.put(new StaffShot(owner,event),audio);
        ActorVoice voice=null;
        if(work.companionEvent()==NativeSolarWork6.EMPTY_NAME)audio.playOneShot(work,null,parameters);
        else voice=new ActorVoice(audio,audio.startControlled(work,null,parameters));
        anchoredSounds.put(audio,ordinal());

        return voice;
    }
    private static void register(Map<ScheduleKey,Schedule> destination,long inventory,Schedule schedule)throws IOException{
        if(destination.putIfAbsent(new ScheduleKey(inventory,schedule.trigger()),schedule)!=null)throw new IOException("Duplicate Arc action sound for "+inventory);
    }
    /** Source group predicates resolved against the ordinary grenade actor's bound input values. */
    private static boolean startsWithOrdinaryThrow(JsonObject work){
        var ancestors=work.getAsJsonArray("ordinary_throw_groups");
        if(ancestors==null)return false;
        int group=work.get("parent_group").getAsInt();
        for(var entry:ancestors){
            var source=entry.getAsJsonObject();
            if(source.get("index").getAsInt()!=group)return false;
            var predicate=source.getAsJsonObject("predicate");
            if(predicate!=null){
                float value=predicate.get("actor_value").getAsFloat();
                if(!(value>=predicate.get("minimum").getAsFloat()&&value<predicate.get("maximum_exclusive").getAsFloat()))return false;
            }
            group=source.get("parent").getAsInt();
        }
        return group==-1;
    }
    private static void syncWorld(){var current=Minecraft.getInstance().level;if(world!=current){clear();world=current;}}
    private static boolean present(Entity owner){return world!=null&&owner.level()==world&&world.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved();}
    private static double ordinal(){var mc=Minecraft.getInstance();return NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));}
    /** Called only by the server paid-event packet; catalogue preview has no path here. */
    public static void startPaid(Entity owner,long identity,long inventory){
        start(owner,identity,inventory,Trigger.ACTION,0);
    }
    public static void commit(Entity owner,long identity,long inventory,int heldTicks){
        start(owner,identity,inventory,Trigger.COMMIT,heldTicks);
    }
    private static void start(Entity owner,long identity,long inventory,Trigger trigger,int heldTicks){
        syncWorld();
        var schedule=schedules.get(new ScheduleKey(inventory,trigger));
        if(schedule==null||owner==null||!present(owner)||!GuardianActionIdentity.valid(identity))return;
        long publication=GuardianActionIdentity.publication(identity);var previous=LEDGERS.get(owner.getId());
        if(previous!=null&&previous.owner()==owner&&publication<=previous.publication())return;
        // 80C393AD/W25 copies its sampled charge into 7D673CB7 for 80C393B3/W4.
        float charge=trigger==Trigger.COMMIT?NativeArcGrenadePhases.currentDefinitions().chargeResponse.atRelease(heldTicks):0;
        LEDGERS.put(owner.getId(),new Ledger(owner,publication));
        try{var voice=new Voice(owner,identity,inventory,schedule,null,Double.POSITIVE_INFINITY,true,charge);VOICES.put(identity,voice);voice.advance(voice.last);}
        catch(RuntimeException error){var failed=VOICES.remove(identity);if(failed!=null)failed.close("failed");Destiny2Mod.LOGGER.error("Original Arc action audio failed for cast {}",identity,error);}
    }
    private static final Map<Long,Hellion> mortars=new HashMap<>();
    private static NativeSolarAudioParameters relationInput(float relation){
        return NativeSolarAudioParameters.ownedWork6(List.of(new NativeSolarWork6.ParameterValue(0xE729F6E8,relation)),-1,null);
    }
    private static final class Hellion {
        final Entity owner;
        final NativeSolarMcAudioPlayback audio;
        final Cue warning;
        final long until;
        final int handle;
        boolean warned;
        long last;
        Hellion(Entity owner,NativeSolarMcAudioPlayback audio,Schedule schedule,long now,long until,boolean replay){
            this.owner=owner;this.audio=audio;this.until=until;
            warning=schedule.cues().get(1);
            var relation=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player).relation();
            var values=List.of(new NativeSolarWork6.ParameterValue(0xE729F6E8,relation),
                    new NativeSolarWork6.ParameterValue(0xA20BC4EB,(until-now)/20f));
            handle=audio.startControlled(schedule.cues().getFirst().work(),null,
                    NativeSolarAudioParameters.ownedWork6(values,-1,null));
            warned=replay&&until-now<warning.ticks();
            last=now-1;
            advance(now);
        }
        void advance(long tick){
            if(tick<=last)return;
            last=tick;
            float relation=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player).relation();
            audio.parameter(handle,0xE729F6E8,relation);
            audio.parameter(handle,0xA20BC4EB,Math.max(0,until-tick)/20f);
            if(!warned&&until-tick<warning.ticks()&&tick<until){
                warned=true;
                audio.playOneShot(warning.work(),null,relationInput(relation));
            }
        }
        void stop(){audio.stop(handle,-1,4);}
    }
    public static void hellion(long inventory,Entity owner,long id,String phase,long tick,int duration,boolean replay){
        syncWorld();
        if(phase.equals("field_stop")){
            var old=mortars.remove(id);
            if(old!=null)old.stop();
            return;
        }
        if(owner==null||!present(owner)||mortars.containsKey(id))return;
        var schedule=schedules.get(new ScheduleKey(inventory,Trigger.HELLION));
        if(schedule==null)return;
        boolean shot=phase.equals("impact_child");
        long now=Math.max(world.getGameTime(),tick),until=tick+duration;
        if(shot?replay:now>=until)return;
        var audio=new NativeSolarMcAudioPlayback(owner,id,schedule.resource(),()->com.atlanticpho.destiny2mod.ability.SolarPassives.mortarPoint(owner));
        if(shot){
            float relation=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player).relation();
            audio.playOneShot(schedule.cues().getLast().work(),null,relationInput(relation));
        }else mortars.put(id,new Hellion(owner,audio,schedule,now,until,replay));
        anchoredSounds.put(audio,ordinal());
    }
    private static final Map<Long,FieldVoice> solarFields=new HashMap<>();
    private static final class FieldVoice {
        final NativeSolarMcAudioPlayback audio;
        final NativeSolarWork6.Definition expiry;
        final long until;
        final int handle;
        long last;
        FieldVoice(Entity owner,long id,net.minecraft.world.phys.Vec3 anchor,Schedule schedule,long now,long until){
            this.until=until;
            var loop=schedule.cues().getFirst().work();
            expiry=schedule.trigger()==Trigger.FIRESPRITE?schedule.cues().getLast().work():null;
            audio=new NativeSolarMcAudioPlayback(owner==null?null:owner.getUUID(),anchor,id,schedule.resource());
            last=now;
            var remaining=new NativeSolarWork6.ParameterValue(0x414428AF,(until-now)/20f);
            var values=List.of(remaining);
            if(schedule.trigger()==Trigger.SUNSPOT){
                var listener=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player);
                // 80C2F3BC slot 0 starts at zero. The selected HIRC in
                // 80D4B433 has no RTPC consumer for this fourth parameter.
                values=List.of(new NativeSolarWork6.ParameterValue(0xE729F6E8,listener.relation()),
                        new NativeSolarWork6.ParameterValue(0xDC44E70B,listener.listenerOwner()),remaining,
                        new NativeSolarWork6.ParameterValue(0x7CC8FBDC,0));
            }
            handle=audio.startControlled(loop,null,NativeSolarAudioParameters.ownedWork6(values,-1,null));
        }
        void advance(long now){
            if(now<=last)return;
            last=now;
            audio.parameter(handle,0x414428AF,Math.max(0,until-now)/20f);
        }
        void finish(boolean expired){
            if(expired)advance(until);
            audio.stop(handle,-1,4);
            // 80C34F37 G1 opens only at timer zero. A collected actor does
            // not cross that gate. Keep the same placement for its stop ramp.
            if(expired&&expiry!=null)audio.playMcOneShot(expiry);
        }
    }
    /** Work1 of 80C34D2D places the spawn sound. Its W0 child owns a
     * separate controlled voice and the terminal 80C34F37 G1 request. */
    public static void firesprite(long inventory,Entity owner,long identity,net.minecraft.world.phys.Vec3 point,
            long tick,int duration,boolean stop,boolean replay){
        solarField(inventory,owner,identity,point,tick,duration,stop,replay,Trigger.FIRESPRITE);
    }
    public static void sunspot(long inventory,Entity owner,long identity,net.minecraft.world.phys.Vec3 point,
                               long tick,int duration,boolean stop){
        solarField(inventory,owner,identity,point,tick,duration,stop,false,Trigger.SUNSPOT);
    }
    private static void solarField(long inventory,Entity owner,long identity,net.minecraft.world.phys.Vec3 point,
                                   long tick,int duration,boolean stop,boolean replay,Trigger trigger){
        syncWorld();
        if(world==null)return;
        if(stop){
            var existing=solarFields.remove(identity);
            if(existing!=null)existing.finish(tick>=existing.until);
            return;
        }
        if(solarFields.containsKey(identity))return;
        if(trigger==Trigger.FIRESPRITE&&!replay)placedWork(inventory,0x80C34D2D,1,owner,identity,point,0);
        var schedule=schedules.get(new ScheduleKey(inventory,trigger));
        long now=Math.max(tick,world.getGameTime()),until=tick+duration;
        if(schedule==null||now>=until)return;
        var sprite=new FieldVoice(owner,identity,point,schedule,now,until);
        solarFields.put(identity,sprite);
        anchoredSounds.put(sprite.audio,ordinal());
    }
    static void placedWork(long inventory,int sequence,int index,Entity owner,
            long identity,net.minecraft.world.phys.Vec3 anchor,int occurrence){
        syncWorld();
        var schedule=schedules.get(new ScheduleKey(inventory,Trigger.PLACED_WORK));
        if(world==null||schedule==null)return;
        var work=schedule.cues().getFirst().work();
        if(work.sequence()!=sequence||work.workIndex()!=index)return;
        var audio=new NativeSolarMcAudioPlayback(owner==null?null:owner.getUUID(),anchor,identity^((long)occurrence<<32),schedule.resource());
        var listener=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player);
        var values=new ArrayList<NativeSolarWork6.ParameterValue>();
        for(var input:work.parameters())values.add(new NativeSolarWork6.ParameterValue(input.originalName(),listener.relation()));
        audio.playOneShot(work,null,NativeSolarAudioParameters.ownedWork6(values,-1,null));

        anchoredSounds.put(audio,ordinal());
    }
    static void field(SolarRiftLifecyclePacket event){
        field(event,event.publishedTick()-event.startedTick(),event.publishedTick()==event.startedTick());
    }
    static void field(SolarRiftLifecyclePacket event,double ageTicks,boolean deployment){
        syncWorld();
        var schedule=schedules.get(new ScheduleKey(event.inventoryHash(),Trigger.RIFT));
        if(world==null||schedule==null||schedule.trigger()!=Trigger.RIFT)return;
        long id=event.castIdentity();
        var current=VOICES.get(id);
        if(event.phase()==SolarRiftLifecyclePacket.STOP){
            if(current!=null&&current.field!=null&&current.field.fieldEvent()==event.fieldEvent())current.finish();
            return;
        }
        double remaining=event.untilTick()-event.startedTick()-ageTicks;
        if(current!=null||remaining<=0)return;
        var voice=new Voice(null,id,event.inventoryHash(),schedule,event,remaining,deployment,0);
        VOICES.put(id,voice);
        voice.advance(voice.started);
    }
    private static void terminal(Entity owner,long identity,boolean stop){
        syncWorld();if(owner==null||!GuardianActionIdentity.valid(identity))return;
        long publication=GuardianActionIdentity.publication(identity);var previous=LEDGERS.get(owner.getId());
        if(previous==null||previous.owner()!=owner||publication>previous.publication())LEDGERS.put(owner.getId(),new Ledger(owner,publication));
        var voice=VOICES.get(identity);
        if(voice!=null&&voice.owner==owner){
            if(stop){VOICES.remove(identity);voice.close("stop");}
            else voice.finish();
        }
    }
    /** End controlled works and let the source-owned audio tails finish. */
    public static void end(Entity owner,long identity){terminal(owner,identity,false);}
    public static void stop(Entity owner,long identity){terminal(owner,identity,true);}
    // BCDF / BD00 share the delayed chest controller. BCA6 has separate
    // slow and encased loops. State transitions below are MC host inputs,
    // not a reconstruction of every 9597 expression in the source graph.
    private static final Map<Entity,Response> responses=new java.util.IdentityHashMap<>();
    private static final class Response {
        final Entity target;
        final Schedule track;
        final int branch;
        long slow,frozen,start,event;
        ActorVoice loop;
        boolean started;
        Response(Entity entity,Schedule schedule,int rank){
            target=entity;track=schedule;branch=rank;
        }
        void stop(){
            if(loop!=null)loop.stop();
            loop=null;started=false;
        }
        ActorVoice play(int sequence,int index,float seconds){
            for(var cue:track.cues()){
                var w=cue.work();
                if(w.sequence()!=sequence||w.workIndex()!=index)continue;
                return anchoredVoice(target,event,1399218L,track,w,()->target.position().add(0,
                        target.getBbHeight()*(w.routes().getFirst().originalKind()==2?.72:.5),0),null,seconds);
            }
            throw new IllegalStateException("Unprepared Stasis victim work");
        }
        void advance(long now){
            boolean player=branch==StasisResponsePacket.GUARDIAN;
            float seconds=Math.max(0,Math.max(frozen,slow)-now)/20f;
            if(seconds<=0){slow=frozen=0;stop();return;}
            if(!started&&now>=start+(player?0:2)){
                started=true;
                loop=player?play(0x80C30FFE,frozen>0?6:8,seconds):play(0x80C31019,7,seconds);
            }
            if(!player&&loop!=null)loop.audio().parameter(loop.handle(),0x414428AF,seconds);
        }
    }
    public static void response(StasisResponsePacket p){
        syncWorld();
        if(world==null)return;
        var target=world.getEntity(p.target());
        var track=schedules.get(new ScheduleKey(1399218L,Trigger.STASIS_VICTIM));
        if(!(target instanceof net.minecraft.world.entity.LivingEntity)||track==null)return;
        var state=responses.get(target);
        if(state!=null&&state.branch!=p.branch()){
            state.stop();
            NativeArcGrenadePhases.stasisVictim(target,p.event(),state.branch==StasisResponsePacket.GUARDIAN?0x80C30FFE:0x80C31019,0,false);
            responses.remove(target);state=null;
        }
        if(state==null){
            if(p.change()>StasisResponsePacket.FREEZE||p.until()<=world.getGameTime())return;
            state=new Response(target,track,p.branch());
            state.start=p.tick();
            responses.put(target,state);
        }
        state.event=p.event();
        boolean player=state.branch==StasisResponsePacket.GUARDIAN;
        boolean frozen=state.frozen>0;
        switch(p.change()){
            case StasisResponsePacket.SLOW -> state.slow=p.until();
            case StasisResponsePacket.CLEAR_SLOW -> state.slow=0;
            case StasisResponsePacket.FREEZE -> {
                state.frozen=p.until();
                if(!frozen){
                    NativeArcGrenadePhases.stasisVictim(target,p.event(),0x80A5B978,0,true);
                    if(state.branch==StasisResponsePacket.HEAVY){
                        NativeArcGrenadePhases.stasisVictim(target,p.event(),0x80C3102F,0,true);
                        state.play(0x80C3102F,25,0);
                    }
                }
            }
            default -> {
                state.frozen=0;
                if(frozen&&p.change()!=StasisResponsePacket.CANCEL){
                    boolean broken=p.change()==StasisResponsePacket.SHATTER;
                    // 3101A G6/G9 -> BD56, G10 -> BD2E. Player 31006 G8
                    // and G17 share BDFC. BDF1 has its own 46C entry sound.
                    NativeArcGrenadePhases.stasisVictim(target,p.event(),player?0x80A5B48B:broken?0x80A5B3F3:0x80C31035,0,false);
                    if(player){
                        if(broken){
                            NativeArcGrenadePhases.stasisVictim(target,p.event(),0x80A5B46C,0,false);
                            state.play(0x80A5B46C,42,0);
                        }
                        state.play(0x80C31006,broken?8:17,0);
                    }
                    else state.play(0x80C3101A,!broken?16:state.branch==StasisResponsePacket.HEAVY?12:7,0);
                }
            }
        }
        NativeArcGrenadePhases.stasisVictim(target,p.event(),player?0x80C30FFE:0x80C31019,Math.max(state.slow,state.frozen),state.frozen>0);
        if(player&&frozen!=(state.frozen>0))state.stop();
        state.advance(world.getGameTime());
        if(state.slow==0&&state.frozen==0)responses.remove(target);
    }
    private static void closeAnchoredSounds(){responses.clear();preparingStaff.clear();mortars.clear();solarFields.clear();anchoredSounds.keySet().forEach(NativeSolarMcAudioPlayback::close);anchoredSounds.clear();}
    public static void clear(){closeAnchoredSounds();for(var voice:VOICES.values())voice.close("clear");VOICES.clear();LEDGERS.clear();world=null;}
    static void reload(Map<ScheduleKey,Schedule> prepared){closeAnchoredSounds();for(var voice:VOICES.values())voice.close("reload");VOICES.clear();schedules=Map.copyOf(prepared);}
    private static void advance(){
        syncWorld();var mc=Minecraft.getInstance();if(world==null||mc.isPaused())return;double now=ordinal();
        for(var it=responses.values().iterator();it.hasNext();){
            var response=it.next();
            if(!present(response.target)){response.stop();it.remove();}
            else {
                response.advance(world.getGameTime());
                if(response.slow==0&&response.frozen==0)it.remove();
            }
        }
        for(var iterator=VOICES.values().iterator();iterator.hasNext();){
            var voice=iterator.next();if(voice.field==null&&!present(voice.owner)){voice.close("owner_retired");iterator.remove();continue;}
            voice.advance(now);
            if(voice.done()){voice.close("source_finished");iterator.remove();}
        }
        if(!mortars.isEmpty()){
            long tick=world.getGameTime();
            for(var it=mortars.values().iterator();it.hasNext();){
                var mortar=it.next();
                if(!present(mortar.owner)||tick>=mortar.until){mortar.stop();it.remove();}
                else mortar.advance(tick);
            }
        }
        if(!solarFields.isEmpty()){
            long tick=world.getGameTime();
            for(var it=solarFields.values().iterator();it.hasNext();){
                var sprite=it.next();
                if(tick>=sprite.until){sprite.finish(true);it.remove();}
                else sprite.advance(tick);
            }
        }
        for(var it=anchoredSounds.entrySet().iterator();it.hasNext();){
            var entry=it.next();var audio=entry.getKey();
            audio.frame((float)(Math.max(0,now-entry.getValue())/20));
            if(audio.idle()){audio.close();it.remove();}else entry.setValue(now);
        }
        if(!preparingStaff.isEmpty())preparingStaff.values().removeIf(a->!anchoredSounds.containsKey(a));
        LEDGERS.entrySet().removeIf(e->!present(e.getValue().owner()));
    }
    private static final class Voice {
        final Entity owner;
        final long identity,inventory;
        final Schedule schedule;
        final NativeSolarMcAudioPlayback audio;
        final double started,deadline;
        final SolarRiftLifecyclePacket field;
        final boolean deployment;
        final float releaseCharge;
        final Map<Integer,NativeSolarWork6.Definition> controlled=new HashMap<>();
        double last;
        int next;
        boolean ended;
        Voice(Entity owner,long identity,long inventory,Schedule schedule,SolarRiftLifecyclePacket field,double remaining,boolean deployment,float charge){
            this.owner=owner;this.identity=identity;this.inventory=inventory;this.schedule=schedule;this.field=field;
            started=last=ordinal();
            deadline=started+remaining;this.deployment=deployment;this.releaseCharge=charge;
            audio=field==null?new NativeSolarMcAudioPlayback(owner,identity,schedule.resource(),owner::position)
                :new NativeSolarMcAudioPlayback(field.owner(),field.anchor(),identity,schedule.resource());
        }
        void advance(double now){
            now=Math.max(now,last);
            while(!ended&&next<schedule.cues().size()){
                var cue=schedule.cues().get(next);
                double at=started+cue.ticks();
                if(now<at)break;
                step(at);
                // A tracking snapshot resumes the live field without replaying its deployment transient.
                if(shouldStart(cue.work()))start(cue.work());
                next++;
            }
            if(!ended&&now>=deadline){step(deadline);finish();}
            step(now);
        }
        private boolean shouldStart(NativeSolarWork6.Definition work){
            return deployment||work.companionEvent()!=NativeSolarWork6.EMPTY_NAME;
        }
        private Entity listenerOwner(){
            if(field==null)return owner;
            var tracked=world.getEntity(field.ownerId());
            return tracked!=null&&field.owner().equals(tracked.getUUID())?tracked:null;
        }
        private void step(double at){
            if(at<=last)return;
            if(!controlled.isEmpty()){
                var listener=NativeAudioListenerInputs.sample(listenerOwner(),Minecraft.getInstance().player);
                controlled.forEach((handle,work)->{
                    for(var input:work.parameters())audio.parameter(handle,input.originalName(),value(listener,input.originalName(),at));
                });
            }
            audio.frame((float)((at-last)/20));last=at;
        }
        private float value(NativeAudioListenerInputs.Sample listener,int name,double now){
            if(name==0x7D673CB7)return releaseCharge;
            if(name==0x414428AF)return (float)(Math.max(0,deadline-now)/20);
            // The placed Rift is its own actor. Its gameplay owner supplies faction,
            // while the listener's player actor never equals the field actor.
            if(name==0xDC44E70B)return field==null?listener.listenerOwner():0;
            return listener.relation();
        }
        private void start(NativeSolarWork6.Definition work){
            var listener=NativeAudioListenerInputs.sample(listenerOwner(),Minecraft.getInstance().player);
            var values=new ArrayList<NativeSolarWork6.ParameterValue>(work.parameters().size());
            for(var input:work.parameters())values.add(new NativeSolarWork6.ParameterValue(input.originalName(),value(listener,input.originalName(),last)));
            var bundle=NativeSolarAudioParameters.ownedWork6(values,-1,null);
            if(work.companionEvent()==NativeSolarWork6.EMPTY_NAME)audio.playOneShot(work,null,bundle);
            else{
                int handle=audio.startControlled(work,null,bundle);
                if(handle!=-1)controlled.put(handle,work);
            }

        }
        void finish(){
            if(ended)return;
            ended=true;
            controlled.forEach((handle,work)->audio.stop(handle,-1,4));
            controlled.clear();
        }
        boolean done(){return (ended||next==schedule.cues().size())&&controlled.isEmpty()&&audio.idle();}
        void close(String phase){
            finish();audio.close();
        }

    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){advance();}
    @SubscribeEvent public static void render(RenderFrameEvent.Pre event){advance();}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private NativeArcSkillAudio(){}
}
