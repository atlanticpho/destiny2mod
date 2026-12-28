package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.NativeDaybreakActions;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** One shared-controller case. Normal inputs own all movement. Observers join
 * actual source RETURN -> returned Clip -> six main-world skin consumers. */
public final class NativeWarlockSuperClosureFeedback {
    private static final String CASE="warlock_daybreak_direction_closure";
    private static final String LATE_CASE="warlock_daybreak_late_carrier_lifecycle";
    private static final long DAYBREAK=2274196886L;
    private static final Gson JSON=new Gson();
    private static final Set<String> BONES=Set.of("head","torso","leftArm","rightArm","leftLeg","rightLeg");
    private static final Map<String,Integer> ROWS=Map.of("double_jump",76,"glide_activate",1426,"glide",1425);
    private record Witness(int row,String source,float time,long frame,JsonObject facts){}
    private static final class Scope {
        final Player player;final Object level;final long parent;final String method;final List<Witness> sources=new ArrayList<>();
        Scope(Player p,Run r,String method){player=p;level=p.level();parent=r.parent;this.method=method;}
    }
    private static final class Owner {
        final Scope source;long returnedFrame;
        Owner(Scope source){this.source=source;}
    }
    private static final class Seen {
        final IdentityHashMap<GuardianMotionClips.Clip,Set<String>> bones=new IdentityHashMap<>();
        final Set<Integer> committed=new HashSet<>();
    }
    private static final class Run {
        final Spec spec;final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray(),samples=new JsonArray(),authority=new JsonArray();
        final Deque<Scope> scopes=new ArrayDeque<>();
        final IdentityHashMap<GuardianMotionClips.Clip,Owner> clips=new IdentityHashMap<>();
        final LinkedHashMap<Long,Seen> frames=new LinkedHashMap<>();
        final Map<Integer,Set<Long>> covered=new TreeMap<>();
        final Map<Integer,float[]> sourceTimes=new TreeMap<>();
        final Set<Long> movementInstances=new LinkedHashSet<>();
        long parent,request=-1,live=-1,ground=-1,jump=-1,glide=-1,stop=-1,cancel=-1,lastAuthority=-1;
        long readyStage,readyStart=-1;int readyDuration;boolean readyServerSeen,readyClientSeen,readyRetired;
        long jumpPhoto=-1,glidePhoto=-1;float glideMinX=Float.POSITIVE_INFINITY,glideMaxX=Float.NEGATIVE_INFINITY,glideMinY=Float.POSITIVE_INFINITY,glideMaxY=Float.NEGATIVE_INFINITY;
        boolean platform,paid,secondPressed,serverGlide,exit,ready;int requestedPhotos;
        Run(Spec spec){this.spec=spec;}
    }
    private static Run current;
    public static List<Spec> cases(){return List.of(new Spec(CASE,"destiny2mod:sunshot_gun","warlock_super_closure",260,false,false,DAYBREAK),
        new Spec(LATE_CASE,"destiny2mod:sunshot_gun","warlock_super_closure",1200,false,false,DAYBREAK));}
    public static boolean matches(Spec spec){return spec!=null&&(CASE.equals(spec.id())||lateCarrier(spec));}
    public static boolean lateCarrier(Spec spec){return spec!=null&&LATE_CASE.equals(spec.id());}
    public static void begin(Spec spec){late=newLate(spec);current=late==null&&matches(spec)?new Run(spec):null;}
    private static void require(Run r,boolean pass,String why){if(!pass)r.failures.add(why);}
    private static void input(Run r,String name,long now){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",now);r.inputs.add(row);}
    private static void keys(Minecraft mc,boolean forward,boolean back,boolean left,boolean right,boolean jump){
        mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(back);mc.options.keyLeft.setDown(left);mc.options.keyRight.setDown(right);mc.options.keyJump.setDown(jump);
        mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    public static void tick(Minecraft mc,Spec spec,Snapshot server,int age,long now){if(lateCarrier(spec)){lateTick(mc,spec,server,age,now);return;}var r=current;if(r==null||!matches(spec)||mc.player==null)return;
        keys(mc,false,false,false,false,false);
        if(server==null||!server.id().equals(spec.id()))return;
        if(r.request<0&&age>=4){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.request=now;input(r,"normal_paid_slot3",now);}
        var state=NativeRoamingSuperClient.state(mc.player);
        if(state!=null&&state.inventoryHash()==DAYBREAK&&server.superHash()==DAYBREAK&&server.superCast()==state.castId()&&server.superCast()>0
            &&server.superCharge()<com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE){
            if(r.parent==0){r.parent=state.castId();input(r,"actual_paid_server_client_parent",now);}else require(r,r.parent==state.castId(),"actual_paid_parent_changed");r.paid=true;
        }
        if(r.jump>=0&&server.tick()-r.lastAuthority>=4&&r.authority.size()<24){r.lastAuthority=server.tick();var row=new JsonObject();row.addProperty("tick",server.tick());row.addProperty("air_action",server.airAction());row.addProperty("air_cast",server.airCast());row.addProperty("air_start",server.airStart());row.addProperty("air_duration",server.airDuration());row.addProperty("grounded",server.grounded());r.authority.add(row);}
        int action=GuardianActionClient.actionKind(mc.player);
        if(r.paid&&state!=null&&state.castId()==r.parent&&server.superCast()==r.parent){
            if(server.throwAction()==261&&server.throwCast()>0){
                if(!r.readyServerSeen){r.readyStage=server.throwCast();r.readyStart=server.throwStart();r.readyDuration=server.throwDuration();r.readyServerSeen=true;input(r,"actual_same_paid_READY261_server_identity",now);}
                else require(r,r.readyStage==server.throwCast(),"configured_READY261_identity_changed_inside_same_paid_parent");
            }
            if(r.readyServerSeen&&action==261&&GuardianActionClient.actionInstance(mc.player)==r.readyStage&&!r.readyClientSeen){r.readyClientSeen=true;input(r,"actual_same_READY261_client_identity",now);}
            // Initial87 retirement starts the distinct full-body READY261.
            // Its real 12-tick interval must retire before this ordinary
            // takeoff case. Do not change production cast priority or clocks.
            if(!r.readyRetired&&r.readyServerSeen&&r.readyClientSeen&&server.tick()>=r.readyStart+r.readyDuration
                &&server.throwCast()==0&&action==0&&GuardianActionClient.motion(mc.player)==null){r.readyRetired=true;input(r,"actual_READY261_server_client_and_fade_retired",now);}
        }
        if(r.live<0&&r.paid&&r.readyRetired&&state!=null&&state.consumesWeapons()&&mc.player.onGround()&&server.grounded()){r.live=now;input(r,"actual_start_and_READY_casts_retired",now);}
        if(r.live<0)return;
        if(!r.platform){mc.player.connection.sendCommand("d2motionfeedback daybreak_motion_platform");r.platform=true;input(r,"restricted_real_platform_prepare",now);}
        if(r.jump<0&&server.y()>96.5&&mc.player.getY()>96.5&&server.grounded()&&mc.player.onGround()){
            if(r.ground<0)r.ground=now;keys(mc,true,false,false,false,false);
            if(now-r.ground>=2){keys(mc,true,false,false,false,true);r.jump=now;input(r,"ordinary_actual_jump_key_row76_MC_binding",now);}
        }
        if(r.jump>=0&&r.glide<0){keys(mc,true,false,false,false,now==r.jump);
            // Leave three real ticks for the ordinary rising takeoff source.
            // The second press is the existing Warlock glide38 protocol.
            if(now-r.jump>=3&&!server.grounded()&&!mc.player.onGround()&&!r.secondPressed){
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.secondPressed=true;input(r,"normal_second_jump_starts38",now);
            }
        }
        if(server.airAction()==38&&server.airCast()>0&&server.tick()>=server.airStart()&&server.tick()<server.airStart()+server.airDuration()){
            r.serverGlide=true;r.movementInstances.add(server.airCast());if(r.glide<0){r.glide=now;input(r,"actual_server38_accepted",now);}
        }
        if(r.glide>=0&&r.stop<0){long t=now-r.glide;
            if(t<49)keys(mc,true,false,false,false,false);else if(t<54)keys(mc,false,false,true,false,false);else if(t<59)keys(mc,false,true,false,false,false);else keys(mc,false,false,false,true,false);
            if(t>=65){NetworkHandler.sendToServer(new GuardianJumpPacket());r.stop=now;input(r,"normal_second_jump_stops38",now);}
        }
        if(r.cancel<0&&r.stop>=0&&now-r.stop>=10&&state!=null&&state.castId()==r.parent){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancel=now;input(r,"normal_same_parent_slot3_exit",now);}
        if(r.cancel>=0&&server.superCast()==0&&NativeRoamingSuperClient.state(mc.player)==null)r.exit=true;
        r.ready=r.exit&&r.cancel>=0&&now-r.cancel>=6;
    }
    private static Run owner(Player p){var r=current;var mc=Minecraft.getInstance();if(r==null||r.parent<=0||p!=mc.player||p.level()!=mc.level||mc.options.getCameraType().isFirstPerson())return null;
        var state=NativeRoamingSuperClient.state(p);return state!=null&&state.inventoryHash()==DAYBREAK&&state.castId()==r.parent&&state.consumesWeapons()?r:null;}
    public static void airBegin(Player p,String method){var r=owner(p);if(r!=null)r.scopes.push(new Scope(p,r,method));}
    public static void air(Player p,NativeGuardianAirAssets.Source source,GuardianMotionClips.Clip actualClip,float time,Map<String,float[]> actual){
        var r=owner(p);if(r==null||r.scopes.isEmpty()||actual==null||!Float.isFinite(time))return;var scope=r.scopes.peek();
        if(scope.player!=p||scope.parent!=r.parent||scope.level!=p.level()||GuardianMotionClips.get(source.clip())!=actualClip)return;
        var profile=NativeGuardianAirAssets.get("daybreak");if(profile==null)return;
        for(var row:ROWS.entrySet())if(profile.action(row.getKey())==source){
            String key=row.getValue()==76?"double_jump":row.getValue()==1426?"glide_activation":"sustained_glide";
            Object raw=NativeWarlockSuperMotion.movementSnapshot(p).get(key);if(!(raw instanceof Map<?,?> facts))return;
            var f=JSON.toJsonTree(facts).getAsJsonObject();long frame=GuardianPoseSockets.frame();
            if(!f.has("consumed_frame")||f.get("consumed_frame").getAsLong()!=frame||!f.has("actual_paid_parent")||f.get("actual_paid_parent").getAsLong()!=r.parent
                ||!f.has("source_time_ticks")||Math.abs(f.get("source_time_ticks").getAsFloat()-time)>.001f)return;
            if(row.getValue()!=76){var movement=GuardianActionClient.airMovementMotion(p);long identity=GuardianActionClient.airMovementInstance(p);
                String field=row.getValue()==1426?"movement_instance":"actual_movement_instance";
                if(movement==null||movement.definition().action()!=38||identity<=0||!f.has(field)||f.get(field).getAsLong()!=identity)return;
            }else if(p.onGround()||p.getDeltaMovement().y<=0)return;
            scope.sources.add(new Witness(row.getValue(),source.clip(),time,frame,f));return;
        }
    }
    public static void airReturn(Player p,String method,GuardianMotionClips.Clip actual){var r=current;if(r==null||r.scopes.isEmpty())return;var scope=r.scopes.peek();if(scope.player!=p||!scope.method.equals(method))return;r.scopes.pop();
        if(owner(p)!=r||scope.level!=p.level()||scope.parent!=r.parent||actual==null)return;
        Owner entry;if(!scope.sources.isEmpty()){entry=new Owner(scope);r.clips.put(actual,entry);if(r.clips.size()>96)r.clips.entrySet().removeIf(e->e.getValue().returnedFrame<GuardianPoseSockets.frame()-3);}else entry=r.clips.get(actual);
        if(entry!=null&&entry.source.player==p&&entry.source.level==p.level()&&entry.source.parent==r.parent)entry.returnedFrame=GuardianPoseSockets.frame();
    }
    public static void skinConsumed(Player p,GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f actual){
        var r=owner(p);if(r==null||!GuardianPoseSockets.worldPass()||IrisShadowPass.active()||type!=TransformType.ROTATION||!BONES.contains(bone)||clip==null||!clip.localRig()||!sample.active()||sample.weight()<=0)return;
        var joined=r.clips.get(clip);long frame=GuardianPoseSockets.frame();if(joined==null||joined.returnedFrame!=frame||joined.source.parent!=r.parent)return;
        if(!Float.isFinite(actual.getX())||!Float.isFinite(actual.getY())||!Float.isFinite(actual.getZ())){r.failures.add("nonfinite_actual_skin_output");return;}
        var seen=r.frames.computeIfAbsent(frame,k->new Seen());while(r.frames.size()>24)r.frames.remove(r.frames.keySet().iterator().next());
        var bones=seen.bones.computeIfAbsent(clip,k->new HashSet<>());bones.add(bone);if(!bones.containsAll(BONES))return;
        for(var w:joined.source.sources)if(w.frame()==frame&&seen.committed.add(w.row())){
            var facts=w.facts();if(w.row()==76){var weights=facts.getAsJsonArray("original_filtered_weights_1_37_to_40");boolean positive=false;
                for(var value:weights){float v=value.getAsFloat();positive|=Float.isFinite(v)&&v>.001f;}if(!positive)continue;r.jumpPhoto=frame;
            }else if(w.row()==1425){var directions=facts.getAsJsonArray("independent_directions_1_1_1_3_1_4");var d=directions.get(0).getAsJsonArray();float x=d.get(0).getAsFloat(),y=d.get(1).getAsFloat();
                r.glideMinX=Math.min(r.glideMinX,x);r.glideMaxX=Math.max(r.glideMaxX,x);r.glideMinY=Math.min(r.glideMinY,y);r.glideMaxY=Math.max(r.glideMaxY,y);r.glidePhoto=frame;}
            r.covered.computeIfAbsent(w.row(),k->new LinkedHashSet<>()).add(frame);
            var range=r.sourceTimes.computeIfAbsent(w.row(),k->new float[]{Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY});range[0]=Math.min(range[0],w.time());range[1]=Math.max(range[1],w.time());
            if(count(r,w.row())<=8){var out=new JsonObject();out.addProperty("actual_frame",frame);out.addProperty("actual_parent",r.parent);out.addProperty("source_bank_row",w.row());out.addProperty("source_clip",w.source());out.addProperty("source_time_ticks",w.time());out.addProperty("actual_returned_clip_object",System.identityHashCode(clip));out.addProperty("actual_return_method",joined.source.method);out.addProperty("same_returned_clip_six_main_world_skin_bones",true);out.add("actual_dynamic_source",facts);r.samples.add(out);}
        }
    }
    private static int count(Run r,int row){return r.covered.getOrDefault(row,Set.of()).size();}
    /** Called only by the existing controller's actual end-world frame. */
    public static String frameCaptureKey(){var r=current;if(r==null||IrisShadowPass.active())return null;long frame=GuardianPoseSockets.frame();
        if(r.jumpPhoto==frame&&(r.requestedPhotos&1)==0){r.requestedPhotos|=1;return "warlock-daybreak-ordinary-takeoff-original-row76";}
        if(r.glidePhoto==frame&&count(r,1425)>=3&&(r.requestedPhotos&2)==0){r.requestedPhotos|=2;return "warlock-daybreak-real-glide38-original-row1425";}return null;
    }
    public static boolean ready(){return late!=null?late.ready:current!=null&&current.ready;}
    public static JsonObject finish(Spec spec){if(lateCarrier(spec))return lateFinish();var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;
        require(r,r.paid&&r.parent>0,"actual_paid_Daybreak_parent_missing");require(r,r.jump>=0,"ordinary_real_jump_missing");require(r,count(r,76)>=2,"two_ordinary_rising_row76_same_clip_six_skin_frames_missing");
        require(r,r.readyServerSeen&&r.readyClientSeen&&r.readyRetired,"actual_same_paid_READY261_retirement_before_ordinary_jump_missing");
        require(r,r.serverGlide&&!r.movementInstances.isEmpty(),"real_second_press_glide38_missing");require(r,count(r,1426)>=1,"real38_activation1426_same_clip_six_skin_frame_missing");require(r,count(r,1425)>=3,"three_real38_sustained1425_same_clip_six_skin_frames_missing");
        double range=count(r,1425)>0?Math.hypot(r.glideMaxX-r.glideMinX,r.glideMaxY-r.glideMinY):0;require(r,range>.05,"actual_sustained1425_direction_inputs_did_not_vary");require(r,r.stop>=0&&r.exit,"normal_real38_stop_and_paid_parent_exit_missing");
        var clock=r.sourceTimes.get(1425);require(r,clock!=null&&clock[1]-clock[0]>.1f,"actual_sustained1425_source_clock_did_not_advance");
        out.addProperty("actual_paid_parent",r.parent);out.add("actual_glide38_instances",JSON.toJsonTree(r.movementInstances));out.add("actual_source_six_skin_frames",JSON.toJsonTree(r.covered));out.addProperty("actual1425_first_filter_direction_range",range);
        out.addProperty("actual_configured_READY261_identity",r.readyStage);out.addProperty("actual_configured_READY261_server_start",r.readyStart);out.addProperty("actual_configured_READY261_server_duration",r.readyDuration);out.addProperty("actual_configured_READY261_client_seen",r.readyClientSeen);out.addProperty("actual_configured_READY261_retired_before_ordinary_jump",r.readyRetired);
        out.add("actual_inputs",r.inputs);out.add("actual_server_air_snapshots",r.authority);out.add("actual_source_time_ranges_ticks",JSON.toJsonTree(r.sourceTimes));out.add("actual_source_return_to_skin",r.samples);out.addProperty("row76_selection","MC_adapter ordinary rising ground-to-air; real second press remains38");out.addProperty("native_A1ACD60E_writer_recovered",false);out.addProperty("native_64460169_writer_recovered",false);out.addProperty("native_main_air_scheduler_recovered",false);out.addProperty("observer_samples_advances_or_draws",false);out.addProperty("visual_acceptance",false);out.add("failures",JSON.toJsonTree(r.failures));current=null;return out;
    }
    public static void cleanup(){current=null;late=null;synchronized(LATE_SERVER){LATE_SERVER.clear();lateGeneration++;}}

    private record Carrier(int entity,long parent,long birth,int age,int lifetime,double x,double y,double z,double vy,double launchY) {}
    private record LateAuthority(long tick,int owner,String element,boolean alive,long paid,long paidStart,long paidUntil,int remaining,int charge,
        int action,long actionIdentity,long actionStart,int actionDuration,boolean speed,boolean jump,List<Carrier> carriers,List<DaybreakFxPacket> packets,String error) {}
    private static final Deque<LateAuthority> LATE_SERVER=new ArrayDeque<>();
    private static volatile long lateGeneration;private static long serverGeneration=-1;private static boolean lateOverflow;
    private static final class LateTrial {
        final int ordinal;final String purpose;final JsonArray evidence=new JsonArray();
        final Set<Long> fires=new LinkedHashSet<>();final Set<Integer> releases=new LinkedHashSet<>();
        final Map<String,DaybreakFxPacket> serverPackets=new LinkedHashMap<>(),clientPackets=new LinkedHashMap<>();
        long request=-1,parent,paidStart=-1,initialUntil=-1,until=-1,readyIdentity,readyStart=-1,fireRequest=-1,lastFireRequest=-1;
        long swingStart=-1,release=-1,birth=-1,parentGone=-1,postParentAlive=-1,lastAlive=-1,removed=-1,end=-1,cancel=-1,hard=-1,quiet=-1;
        int readyDuration,projectile=-1,lifetime=-1,lastAliveAge=-1,fireRequests,clientFlightAfterEnd;
        int thirdPersonAttackTicks;
        boolean paidClient,readyClient,readyRetired,hardOwnerObserved,grantsCleared,fxSeen,fxDrained,complete,windowMissed;
        LateTrial(int ordinal){this.ordinal=ordinal;purpose=ordinal==0?"normal_slot3_inflight":ordinal==1?"last_paid_fire_natural_expiry":"hard_loadout_inflight";}
    }
    private static final class LateRun {
        final Set<String> failures=new LinkedHashSet<>();final JsonArray inputs=new JsonArray();final List<LateTrial> trials=new ArrayList<>();
        LateTrial trial=new LateTrial(0);LateAuthority latest;long lastTick=-1,recharge=-1;boolean ready;
        LateRun(){trials.add(trial);}
    }
    private static LateRun late;
    private static LateRun newLate(Spec spec){synchronized(LATE_SERVER){LATE_SERVER.clear();lateGeneration++;lateOverflow=false;}return lateCarrier(spec)?new LateRun():null;}
    private static Object lateField(Object object,String name){
        try{var type=object instanceof Class<?> c?c:object.getClass();var field=type.getDeclaredField(name);field.setAccessible(true);return field.get(object instanceof Class<?>?null:object);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Actual late-carrier field missing: "+name,error);}
    }
    /** Existing fixture server tick only: copies real state, never spawns,
     * advances, removes or changes a carrier, cast, packet or source clock. */
    public static void serverTick(net.minecraft.server.level.ServerPlayer player,Spec spec){
        if(!lateCarrier(spec))return;long generation=lateGeneration;LateAuthority sample;
        try{
            var state=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.trackingState(player);
            Object cast=((Map<?,?>)lateField(com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.class,"CASTS")).get(player);
            var action=com.atlanticpho.destiny2mod.ability.GuardianActionAuthority.tracking(player,com.atlanticpho.destiny2mod.ability.GuardianActionAuthority.Channel.HUNTER_THROW);
            List<Carrier> carriers=new ArrayList<>();
            for(var entity:player.serverLevel().getAllEntities())if(entity instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity p
                    &&!p.isRemoved()&&p.getOwner()==player&&p.inventoryHash()==DAYBREAK&&p.payload()!=null)
                carriers.add(new Carrier(p.getId(),p.castIdentity(),p.birthGameTime(),((Number)lateField(p,"age")).intValue(),p.payload().lifetimeTicks(),p.getX(),p.getY(),p.getZ(),p.getDeltaMovement().y,p.launchDirection().y));
            List<DaybreakFxPacket> packets=new ArrayList<>();
            for(Object value:((Map<?,?>)lateField(com.atlanticpho.destiny2mod.ability.NativeDaybreakFxEvents.class,"CASTS")).values())
                if(lateField(value,"owner")==player)for(Object packet:((Map<?,?>)lateField(value,"history")).values())packets.add((DaybreakFxPacket)packet);
            var key=net.minecraft.resources.ResourceLocation.parse("destiny2mod:daybreak_movement");
            var speed=player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);var jump=player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
            sample=new LateAuthority(player.level().getGameTime(),player.getId(),com.atlanticpho.destiny2mod.ability.GuardianLoadouts.current(player).element().name(),player.isAlive(),
                state==null?0:state.castIdentity(),cast==null?-1:((Number)lateField(cast,"start")).longValue(),cast==null?-1:((Number)lateField(cast,"until")).longValue(),state==null?0:state.remainingTicks(),
                player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SUPER_CHARGE.get()),action==null?0:action.action(),action==null?0:action.instance(),action==null?-1:action.start(),action==null?0:action.duration(),
                speed!=null&&speed.getModifier(key)!=null,jump!=null&&jump.getModifier(key)!=null,List.copyOf(carriers),List.copyOf(packets),"");
        }catch(RuntimeException error){sample=new LateAuthority(player.level().getGameTime(),player.getId(),"",player.isAlive(),0,-1,-1,0,0,0,0,-1,0,false,false,List.of(),List.of(),error.toString());}
        synchronized(LATE_SERVER){if(generation!=lateGeneration)return;if(serverGeneration!=generation){LATE_SERVER.clear();serverGeneration=generation;}
            if(LATE_SERVER.size()>=1300){lateOverflow=true;LATE_SERVER.removeFirst();}LATE_SERVER.addLast(sample);}
    }
    private static void lateRequire(boolean pass,String why){if(!pass&&late!=null)late.failures.add(why);}
    private static void lateInput(String what,long now){var row=new JsonObject();row.addProperty("input",what);row.addProperty("cycle",late.trial.ordinal);row.addProperty("client_tick",now);late.inputs.add(row);}
    private static void lateEvidence(LateTrial t,String what,LateAuthority s){if(t.evidence.size()>=32)return;var row=new JsonObject();row.addProperty("event",what);row.add("actual_server_state",JSON.toJsonTree(s));t.evidence.add(row);}
    private static Carrier carrier(LateAuthority s,int entity){return s==null?null:s.carriers().stream().filter(p->p.entity()==entity).findFirst().orElse(null);}
    private static void lateObserve(LateTrial t,LateAuthority s){
        if(!s.error().isEmpty()){late.failures.add("actual_server_read_failed:"+s.error());return;}
        if(t.request<0)return;
        if(t.parent==0&&s.paid()>0&&s.charge()<com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE
                &&late.trials.stream().noneMatch(old->old!=t&&old.parent==s.paid())){
            t.parent=s.paid();t.paidStart=s.paidStart();t.initialUntil=s.paidUntil();t.until=s.paidUntil();lateEvidence(t,"actual_paid_parent",s);
        }
        if(t.parent<=0)return;
        if(s.paid()==t.parent){t.until=s.paidUntil();if(s.action()==261){t.readyIdentity=s.actionIdentity();t.readyStart=s.actionStart();t.readyDuration=s.actionDuration();}
            if(NativeDaybreakActions.isFire(s.action())&&t.fires.add(s.actionIdentity())){
                t.swingStart=s.actionStart();lateEvidence(t,"actual_accepted_sword_swing",s);
            }
        }
        for(var packet:s.packets())if(packet.cast()==t.parent){
            String key=packet.phase()+"/"+packet.projectile();if(t.serverPackets.putIfAbsent(key,packet)!=null)continue;
            if(packet.phase()==DaybreakFxPacket.RELEASE){t.releases.add(packet.projectile());if(t.projectile<0){t.projectile=packet.projectile();t.release=packet.serverTick();lateEvidence(t,"actual_RELEASE",s);}}
            if(packet.phase()==DaybreakFxPacket.END)t.end=packet.serverTick();
            if(packet.phase()==DaybreakFxPacket.REMOVED&&packet.projectile()==t.projectile){t.removed=packet.serverTick();lateEvidence(t,"actual_REMOVED",s);}
        }
        var p=carrier(s,t.projectile);if(p!=null){t.lastAlive=s.tick();t.lastAliveAge=p.age();if(t.birth<0){t.birth=p.birth();t.lifetime=p.lifetime();lateRequire(p.parent()==t.parent&&p.launchY()>.7,"actual_sky_carrier_parent_or_heading_differs_cycle"+t.ordinal);}
            if(s.paid()!=t.parent&&t.postParentAlive<0){t.postParentAlive=s.tick();lateEvidence(t,"actual_server_carrier_alive_after_parent_end",s);}}
        if(s.paid()!=t.parent&&t.paidStart>=0){if(t.parentGone<0){t.parentGone=s.tick();lateEvidence(t,"actual_server_parent_released",s);}t.grantsCleared|=!s.speed()&&!s.jump();}
        if(t.hard>=0&&!s.element().equals("SOLAR")){if(!t.hardOwnerObserved)lateEvidence(t,"actual_owner_element_changed",s);t.hardOwnerObserved=true;}
    }
    private static boolean lateClientFx(Minecraft mc,LateTrial t){
        try{
            Class<?> type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeDaybreakFxPresentation");boolean present=false,queued=false,flight=false;
            for(var entry:((Map<?,?>)lateField(type,"PACKETS")).entrySet())if(((Number)lateField(entry.getKey(),"owner")).intValue()==mc.player.getId()&&((Number)lateField(entry.getKey(),"cast")).longValue()==t.parent){
                queued=true;for(Object raw:((Map<?,?>)entry.getValue()).values()){var p=(DaybreakFxPacket)raw;t.clientPackets.putIfAbsent(p.phase()+"/"+p.projectile(),p);}}
            for(var entry:((Map<?,?>)lateField(type,"CASTS")).entrySet())if(((Number)lateField(entry.getKey(),"owner")).intValue()==mc.player.getId()&&((Number)lateField(entry.getKey(),"cast")).longValue()==t.parent){
                present=true;t.fxSeen=true;for(Object phase:(List<?>)lateField(entry.getValue(),"phases"))if(((Number)lateField(phase,"projectile")).intValue()==t.projectile
                    &&((Number)lateField(phase,"sequence")).intValue()==0x80C35CE3&&!((Boolean)lateField(phase,"stopped")))flight=true;
            }
            if(t.parentGone>=0&&NativeRoamingSuperClient.state(mc.player)==null&&t.clientPackets.values().stream().anyMatch(p->p.phase()==DaybreakFxPacket.END)&&flight)t.clientFlightAfterEnd++;
            return !present&&!queued;
        }catch(ReflectiveOperationException|RuntimeException error){late.failures.add("actual_client_FX_read_failed:"+error);return false;}
    }
    private static void lateTick(Minecraft mc,Spec spec,Snapshot snapshot,int age,long now){var r=late;if(r==null||mc.player==null||mc.level==null||snapshot==null||!spec.id().equals(snapshot.id())||r.lastTick==now)return;r.lastTick=now;
        keys(mc,false,false,false,false,false);
        // Ordinary view input points above the old target/wall. The actual
        // launch vector, entity identity and lifetime are still observed.
        mc.player.setYRot(0);mc.player.setXRot(-70);var t=r.trial;
        synchronized(LATE_SERVER){if(lateOverflow)r.failures.add("actual_server_snapshot_queue_overflow");while(!LATE_SERVER.isEmpty()){var sample=LATE_SERVER.removeFirst();r.latest=sample;lateObserve(t,sample);}}
        var s=r.latest;if(s==null)return;
        if(t.complete){
            if(t.ordinal==2){r.ready=true;return;}
            if(r.recharge<0){mc.player.connection.sendCommand("d2motionfeedback recharge");r.recharge=now;lateInput("existing_fixture_recharge_after_real_carrier_removal_and_FX_drain",now);return;}
            if(now-r.recharge>=3&&s.paid()==0&&snapshot.superCharge()==com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE&&NativeRoamingSuperClient.state(mc.player)==null){r.trial=new LateTrial(t.ordinal+1);r.trials.add(r.trial);r.recharge=-1;}return;
        }
        if(t.request<0){if(age>=4&&s.paid()==0&&snapshot.superCharge()==com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE){NetworkHandler.sendToServer(new AbilityRequestPacket(3));t.request=now;lateInput("normal_paid_slot3",now);}return;}
        var state=NativeRoamingSuperClient.state(mc.player);if(state!=null&&state.castId()==t.parent&&state.inventoryHash()==DAYBREAK){
            t.paidClient=true;
            if(mc.options.getCameraType().isFirstPerson())r.failures.add("first_person_during_paid_daybreak_cycle"+t.ordinal);
            else if(NativeDaybreakActions.isFire(GuardianActionClient.actionKind(mc.player)))
                t.thirdPersonAttackTicks++;
        }
        int action=GuardianActionClient.actionKind(mc.player);if(t.readyIdentity>0&&action==261&&GuardianActionClient.actionInstance(mc.player)==t.readyIdentity)t.readyClient=true;
        if(t.readyIdentity>0&&t.readyClient&&s.tick()>=t.readyStart+t.readyDuration&&s.action()==0&&action==0&&GuardianActionClient.motion(mc.player)==null)t.readyRetired=true;
        if(t.readyRetired&&s.paid()==t.parent&&t.fires.isEmpty()){
            boolean window=t.ordinal!=1||s.remaining()>=24&&s.remaining()<=30;
            if(window&&(t.lastFireRequest<0||now-t.lastFireRequest>=2)){NetworkHandler.sendToServer(new AbilityRequestPacket(5));if(t.fireRequest<0)t.fireRequest=now;t.lastFireRequest=now;t.fireRequests++;lateInput("normal_primary_slot5_sky",now);}
            if(t.ordinal==1&&s.remaining()<24){r.failures.add("last_paid_FIRE_window_not_observed");t.windowMissed=true;}
        }
        var p=carrier(s,t.projectile);
        if(t.release>=0&&(t.ordinal==0&&t.cancel<0||t.ordinal==2&&t.hard<0)){
            if(p!=null&&p.age()<p.lifetime()-1){
                if(t.ordinal==0){NetworkHandler.sendToServer(new AbilityRequestPacket(3));t.cancel=now;lateInput("normal_slot3_while_actual_server_carrier_alive",now);}
                else{mc.player.connection.sendCommand("d2motionfeedback daybreak_lifecycle loadout");t.hard=now;lateInput("existing_restricted_actual_owner_loadout_exit",now);}
            }else{r.failures.add("inflight_parent_exit_input_window_missed_cycle"+t.ordinal);t.windowMissed=true;}
        }
        if(t.windowMissed&&s.paid()==t.parent&&t.cancel<0){NetworkHandler.sendToServer(new AbilityRequestPacket(3));t.cancel=now;lateInput("normal_cleanup_after_failed_input_window",now);}
        if(t.parent>0){boolean absent=lateClientFx(mc,t);t.fxDrained=t.fxSeen&&absent&&t.clientPackets.values().stream().anyMatch(q->q.phase()==DaybreakFxPacket.REMOVED&&q.projectile()==t.projectile);}
        if(t.parentGone>=0&&t.removed>=0&&p==null&&state==null&&s.paid()==0&&s.action()==0&&action==0&&t.fxDrained){
            if(t.quiet<0)t.quiet=now;if(now-t.quiet>=3){t.complete=true;lateRequire(mc.options.getCameraType()==CameraType.FIRST_PERSON,"camera_origin_not_restored_cycle"+t.ordinal);lateInput("actual_parent_carrier_and_FX_drained_quiet",now);}
        }else t.quiet=-1;
    }
    private static JsonObject lateFinish(){var r=late;var out=new JsonObject();out.addProperty("handled",r!=null);if(r==null)return out;
        lateRequire(r.ready&&r.trials.size()==3,"three_real_paid_late_carrier_trials_not_completed");
        for(var t:r.trials){String suffix="_cycle"+t.ordinal;
            lateRequire(t.parent>0&&t.paidClient&&t.initialUntil-t.paidStart==320,"actual_paid_initial320_missing"+suffix);
            lateRequire(t.readyClient&&t.readyRetired,"actual_READY261_retirement_missing"+suffix);
            lateRequire(t.thirdPersonAttackTicks>0,"actual_third_person_FIRE_missing"+suffix);
            lateRequire(t.fires.size()==1&&t.releases.size()==1&&t.projectile>=0&&t.birth>=0,"one_actual_FIRE_release_carrier_missing"+suffix);
            lateRequire(t.swingStart>=0&&t.release-t.swingStart==7&&t.birth==t.release,"source_primary_emission_time_differs"+suffix);
            lateRequire(t.initialUntil-t.until==14,"actual_primary_cost_not_exactly_once14"+suffix);
            lateRequire(t.parentGone>=0&&t.grantsCleared&&t.removed>=0&&t.fxDrained&&t.complete,"actual_parent_grant_carrier_FX_cleanup_missing"+suffix);
            lateRequire(t.serverPackets.values().stream().anyMatch(p->p.phase()==DaybreakFxPacket.END)&&t.clientPackets.values().stream().anyMatch(p->p.phase()==DaybreakFxPacket.END),"actual_server_client_END_missing"+suffix);
            if(t.ordinal<2){
                lateRequire(t.postParentAlive>=t.parentGone&&t.lastAlive>t.release&&t.removed>t.parentGone,"actual_server_carrier_not_retained_after_normal_parent_end"+suffix);
                boolean contact=t.serverPackets.values().stream().anyMatch(p->p.phase()==DaybreakFxPacket.CONTACT&&p.projectile()==t.projectile);
                if(contact)lateRequire(t.serverPackets.values().stream().anyMatch(p->p.phase()==DaybreakFxPacket.REGION_COMPLETED&&p.projectile()==t.projectile),"actual_contact_has_no_returned_region_completion"+suffix);
                lateRequire(contact||t.lastAliveAge>=t.lifetime-1,"carrier_REMOVED_before_actual_hit_or_own_lifetime"+suffix);
                lateRequire(t.clientFlightAfterEnd>0,"actual_client_flight_after_END_not_observed"+suffix);
                if(t.ordinal==0)lateRequire(t.cancel>=0,"ordinary_slot3_exit_missing");
                else lateRequire(t.cancel<0&&t.hard<0&&t.parentGone>=t.until&&t.release<t.until,"actual_last_fire_then_natural_budget_expiry_missing");
            }else lateRequire(t.hard>=0&&t.hardOwnerObserved&&t.postParentAlive<0&&t.removed-t.birth<t.lifetime,"actual_hard_loadout_carrier_discard_missing");
        }
        out.add("actual_trials",JSON.toJsonTree(r.trials));out.add("actual_inputs",r.inputs);out.add("failures",JSON.toJsonTree(r.failures));out.addProperty("passed",r.failures.isEmpty());
        out.addProperty("actual_server_presence_from_fixture_tick",true);out.addProperty("source_or_entity_or_clock_written_by_observer",false);out.addProperty("native_D2_parent_destruction_policy_recovered",false);
        out.addProperty("planned_hard_branch","loadout_element_change_only");out.addProperty("actual_hard_loadout_command_sent",r.trials.stream().anyMatch(t->t.ordinal==2&&t.hard>=0));
        out.addProperty("actual_hard_owner_element_change_observed",r.trials.stream().anyMatch(t->t.ordinal==2&&t.hardOwnerObserved));out.addProperty("death_or_dimension_hard_branches_executed",false);
        out.addProperty("client_FX_evidence","Existing received packets and source phase fields only; no pose/TFX/render method invoked, no pixel acceptance");out.addProperty("visual_acceptance",false);late=null;return out;
    }
    private NativeWarlockSuperClosureFeedback(){}
}
