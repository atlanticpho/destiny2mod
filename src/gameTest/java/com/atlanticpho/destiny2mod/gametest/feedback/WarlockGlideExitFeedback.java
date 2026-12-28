package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Observes the three existing ordinary-glide cases. Real action39 sources
 * enter only through NativeGuardianAirPose's actual sample RETURN; the actual
 * returned Clip identity, including cache returns, must then reach six skin
 * bones in the main world pass. This helper never requests or samples a pose. */
public final class WarlockGlideExitFeedback {
    private static final Set<String> BONES=Set.of("torso","head","leftArm","rightArm","leftLeg","rightLeg");
    private static final List<String> CONTEXTS=List.of("unarmed","rifle","sniper_rifle","pistol","sidearm","shotgun","fusion_rifle","rocket_launcher","machine_gun","smg","bow","sword","glaive","grenade_launcher");
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static String candidate;private static Run current;
    private record ClientExit(long instance,long start,int duration){}
    private record Witness(String context,String source,float sourceEnd,float time,int channels,long sourceFrame,long clientTick,ClientExit exit){}
    private static final class Scope {
        final String method;final Player owner;final Object level;final ClientExit exit;final List<Witness> sources=new ArrayList<>();
        Scope(String method,Player owner,ClientExit exit){this.method=method;this.owner=owner;level=owner.level();this.exit=exit;}
    }
    private record Returned(Player owner,Object level,ClientExit exit,String method,List<Witness> sources,long frame,boolean cached){}
    private static final class Seen {
        final long frame,tick;final IdentityHashMap<GuardianMotionClips.Clip,Set<String>> bones=new IdentityHashMap<>();
        final IdentityHashMap<GuardianMotionClips.Clip,Returned> owners=new IdentityHashMap<>();boolean committed;
        Seen(Player owner){frame=GuardianPoseSockets.frame();tick=owner.level().getGameTime();}
    }
    private static final class Run {
        final Spec spec;final Set<String> failures=new LinkedHashSet<>();final JsonArray samples=new JsonArray();
        final Deque<Scope> scopes=new ArrayDeque<>();final IdentityHashMap<GuardianMotionClips.Clip,Returned> clips=new IdentityHashMap<>();
        final Deque<GuardianMotionClips.Clip> order=new ArrayDeque<>();final LinkedHashMap<Long,Seen> frames=new LinkedHashMap<>();
        Player owner;Object level;long startInstance,start,exitInstance,exitStart,exitObservedTick=-1,lastExitObservedTick=-1,retiredTick=-1;int exitDuration;
        boolean serverExit,flightRemoved,sameClientExit,retired,finished;int sources,returns,cachedReturns,skinFrames;
        float minimum=Float.POSITIVE_INFINITY,maximum=Float.NEGATIVE_INFINITY;String context="",source="";float sourceEnd;
        Run(Spec spec){this.spec=spec;}
    }
    public static void configure(String sha){candidate=sha;current=null;}
    public static void begin(Spec spec){current=spec.kind().equals("warlock_glide")?new Run(spec):null;}
    private static long number(Map<String,Object> facts,String key){var value=facts.get(key);return value instanceof Number n?n.longValue():0;}
    private static boolean sameCast(long first,long second){return GuardianActionIdentity.valid(first)&&GuardianActionIdentity.valid(second)&&GuardianActionIdentity.cast(first)==GuardianActionIdentity.cast(second);}
    private static ClientExit clientExit(Player player){
        var motion=GuardianActionClient.airMovementMotion(player);long instance=GuardianActionClient.airMovementInstance(player);
        if(motion==null||motion.definition().action()!=39){motion=GuardianActionClient.motion(player);instance=GuardianActionClient.actionInstance(player);}
        return motion!=null&&motion.definition().action()==39&&GuardianActionIdentity.valid(instance)?new ClientExit(instance,motion.start(),motion.duration()):null;
    }
    public static void tick(Minecraft mc,Spec spec,Snapshot server){
        var r=current;if(r==null||r.finished||!r.spec.id().equals(spec.id())||mc.player==null||server==null||!server.id().equals(spec.id()))return;
        if(r.startInstance==0&&server.airAction()==38&&server.airCast()>0&&server.airCast()==GuardianActionClient.airMovementInstance(mc.player)
            &&number(server.ordinaryGlide(),"actual_instance")==server.airCast()){
            r.owner=mc.player;r.level=mc.player.level();r.startInstance=server.airCast();r.start=server.airStart();
        }
        if(r.startInstance==0)return;
        if(r.owner!=mc.player||r.level!=mc.player.level()){r.failures.add("ordinary_exit_owner_or_world_changed");return;}
        if(server.airAction()==39){
            if(!sameCast(r.startInstance,server.airCast())||GuardianActionIdentity.publication(server.airCast())<=GuardianActionIdentity.publication(r.startInstance)){
                r.failures.add("ordinary_exit39_is_not_a_new_publication_of_actual_glide38");return;
            }
            if(r.exitInstance!=0&&r.exitInstance!=server.airCast())r.failures.add("ordinary_exit39_identity_changed");
            r.serverExit=true;r.exitInstance=server.airCast();r.exitStart=server.airStart();r.exitDuration=server.airDuration();
            if(r.exitObservedTick<0)r.exitObservedTick=server.tick();
            r.lastExitObservedTick=server.tick();
            // A snapshot can precede the server's same-tick retirement callback.
            // Prove retirement below from its later actual state, not callback order.
            if(server.tick()<r.exitStart||r.exitDuration<=0)r.failures.add("ordinary_exit39_invalid_authoritative_clock");
            if(server.ordinaryGlide().isEmpty())r.flightRemoved=true;else r.failures.add("ordinary_exit39_still_has_physical_flight");
            var client=clientExit(mc.player);
            if(client!=null&&client.instance()==r.exitInstance&&client.start()==r.exitStart&&client.duration()==r.exitDuration)r.sameClientExit=true;
        }
        for(var seen:r.frames.values())commit(r,seen);
        if(r.serverExit&&server.tick()>=r.exitStart+r.exitDuration&&server.airAction()!=39&&server.ordinaryGlide().isEmpty()){
            var movement=GuardianActionClient.airMovementMotion(mc.player);var foreground=GuardianActionClient.motion(mc.player);
            if((movement==null||movement.definition().action()!=39)&&(foreground==null||foreground.definition().action()!=39)){
                r.retired=true;if(r.retiredTick<0)r.retiredTick=server.tick();
            }
        }
    }
    private static Run owner(Player player){
        var r=current;var mc=Minecraft.getInstance();
        return r!=null&&!r.finished&&r.startInstance>0&&r.owner==player&&r.level==player.level()&&player==mc.player&&player.level()==mc.level
            &&!mc.options.getCameraType().isFirstPerson()&&NativeRoamingSuperClient.state(player)==null?r:null;
    }
    public static void airBegin(Player player,String method){
        var r=owner(player);if(r==null)return;var exit=clientExit(player);
        if(exit!=null&&sameCast(exit.instance(),r.startInstance))r.scopes.push(new Scope(method,player,exit));
    }
    public static void air(Player player,NativeGuardianAirAssets.Source source,GuardianMotionClips.Clip clip,float time,Map<String,float[]> actual){
        var r=owner(player);if(r==null||actual==null||r.scopes.isEmpty())return;
        var scope=r.scopes.peek();if(scope.owner!=player||scope.level!=player.level())return;
        var current=clientExit(player);if(current==null||!current.equals(scope.exit))return;
        String context=null;
        for(String family:CONTEXTS){var profile=NativeGuardianAirAssets.get(family,"warlock");if(profile!=null&&profile.action("glide_deactivate")==source){context=family;break;}}
        if(context==null)return; // Source identity comes from the actual passed profile action.
        if(GuardianMotionClips.get(source.clip())!=clip||!Float.isFinite(time)||time<0||time>source.end()+.001f){
            r.failures.add("ordinary_exit39_actual_profile_source_or_time_mismatch");return;
        }
        if(scope.exit.duration()!=(int)Math.ceil(source.end()))r.failures.add("ordinary_exit39_duration_is_not_its_profile_source_ceiling");
        scope.sources.add(new Witness(context,source.clip(),source.end(),time,actual.size(),GuardianPoseSockets.frame(),player.level().getGameTime(),scope.exit));r.sources++;
    }
    public static void airReturn(Player player,String method,GuardianMotionClips.Clip clip){
        var r=owner(player);if(r==null||r.scopes.isEmpty())return;
        var scope=r.scopes.peek();if(scope.owner!=player||!scope.method.equals(method))return;r.scopes.pop();
        var client=clientExit(player);if(clip==null||client==null||!client.equals(scope.exit)||scope.level!=player.level())return;
        List<Witness> sources;boolean cached;
        if(!scope.sources.isEmpty()){
            sources=List.copyOf(scope.sources);cached=false;r.returns++;
            if(!r.clips.containsKey(clip))r.order.addLast(clip);
        }else{
            var previous=r.clips.get(clip);
            if(previous==null||previous.owner()!=player||previous.level()!=player.level()||!previous.exit().equals(client))return;
            sources=previous.sources();cached=true;r.cachedReturns++;
        }
        r.clips.put(clip,new Returned(player,player.level(),client,method,sources,GuardianPoseSockets.frame(),cached));
        while(r.order.size()>64)r.clips.remove(r.order.removeFirst());
    }
    public static void skinConsumed(Player player,GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f actual){
        var r=owner(player);if(r==null||!GuardianPoseSockets.worldPass()||IrisShadowPass.active()||type!=TransformType.ROTATION
            ||clip==null||!clip.localRig()||!BONES.contains(bone)||!sample.active()||sample.weight()<=0)return;
        if(!Float.isFinite(actual.getX())||!Float.isFinite(actual.getY())||!Float.isFinite(actual.getZ())){r.failures.add("nonfinite_ordinary_exit39_shared_skin");return;}
        var returned=r.clips.get(clip);long frame=GuardianPoseSockets.frame();
        if(returned==null||returned.frame()!=frame||returned.owner()!=player||returned.level()!=player.level()||!sameCast(returned.exit().instance(),r.startInstance))return;
        var seen=r.frames.computeIfAbsent(frame,ignored->new Seen(player));while(r.frames.size()>32)r.frames.remove(r.frames.keySet().iterator().next());
        seen.bones.computeIfAbsent(clip,ignored->new HashSet<>()).add(bone);seen.owners.put(clip,returned);commit(r,seen);
    }
    private static void commit(Run r,Seen seen){
        if(seen.committed||!r.serverExit||!r.flightRemoved||!r.sameClientExit)return;
        for(var entry:seen.bones.entrySet()){
            var returned=seen.owners.get(entry.getKey());
            if(!entry.getValue().containsAll(BONES)||returned==null||returned.frame()!=seen.frame||returned.exit().instance()!=r.exitInstance
                ||returned.exit().start()!=r.exitStart||returned.exit().duration()!=r.exitDuration)continue;
            for(var source:returned.sources()){
                r.minimum=Math.min(r.minimum,source.time());r.maximum=Math.max(r.maximum,source.time());
                r.context=source.context();r.source=source.source();r.sourceEnd=source.sourceEnd();
            }
            seen.committed=true;r.skinFrames++;
            if(r.samples.size()<6){
                var row=new JsonObject();row.addProperty("actual_main_world_frame",seen.frame);row.addProperty("actual_client_tick",seen.tick);
                row.addProperty("actual_glide38_instance",r.startInstance);row.addProperty("actual_exit39_instance",r.exitInstance);
                row.addProperty("actual_exit39_start",r.exitStart);row.addProperty("actual_exit39_duration",r.exitDuration);
                row.addProperty("actual_server_exit_snapshot_tick",r.exitObservedTick);row.addProperty("actual_physical_flight_removed",true);
                row.addProperty("same_returned_clip_identity_and_six_skin_bones",true);row.addProperty("actual_clip_identity_diagnostic",System.identityHashCode(entry.getKey()));
                row.addProperty("actual_air_return_method",returned.method());row.addProperty("actual_cache_return",returned.cached());row.add("actual_profile_source_witnesses",JSON.toJsonTree(returned.sources()));r.samples.add(row);
            }
            return;
        }
    }
    private static void require(Run r,boolean valid,String failure){if(!valid)r.failures.add(failure);}
    public static JsonObject finish(Spec spec){
        var r=current;if(r==null||!r.spec.id().equals(spec.id())){var empty=new JsonObject();empty.addProperty("handled",false);empty.add("failures",new JsonArray());return empty;}
        if(!r.finished){
            require(r,r.startInstance>0,"not_covered_actual_ordinary_glide38_owner");
            require(r,r.serverExit&&r.sameClientExit,"not_covered_same_cast_server_client_exit39_identity_and_clock");
            require(r,r.flightRemoved,"not_covered_physical_flight_removed_during_visual_exit39");
            require(r,r.sources>0&&r.returns>0,"not_covered_actual_profile_glide_deactivate_source_and_returned_clip");
            require(r,r.skinFrames>=2&&r.maximum-r.minimum>.01f,"not_covered_actual_exit39_source_animation_progress_and_six_skin_main_world_join");
            require(r,r.retired,"not_covered_normal_exit39_retirement_after_actual_duration");r.finished=true;r.scopes.clear();r.clips.clear();r.order.clear();
        }
        var result=new JsonObject();result.addProperty("handled",true);result.addProperty("candidate_sha256",candidate);result.addProperty("case",spec.id());
        result.addProperty("actual_glide38_instance",r.startInstance);result.addProperty("actual_glide38_start",r.start);result.addProperty("actual_exit39_instance",r.exitInstance);
        result.addProperty("actual_exit39_start",r.exitStart);result.addProperty("actual_exit39_duration",r.exitDuration);result.addProperty("actual_physical_flight_removed",r.flightRemoved);
        result.addProperty("actual_same_server_client_exit39",r.sameClientExit);result.addProperty("actual_profile_context",r.context);result.addProperty("actual_profile_source",r.source);result.addProperty("actual_source_end_ticks",r.sourceEnd);
        result.addProperty("actual_source_return_witnesses",r.sources);result.addProperty("actual_source_clip_returns",r.returns);result.addProperty("actual_cached_clip_returns",r.cachedReturns);result.addProperty("actual_six_skin_main_world_frames",r.skinFrames);
        if(r.skinFrames>0){result.addProperty("actual_source_time_minimum",r.minimum);result.addProperty("actual_source_time_maximum",r.maximum);}
        result.addProperty("actual_first_exit39_snapshot_tick",r.exitObservedTick);result.addProperty("actual_last_exit39_snapshot_tick",r.lastExitObservedTick);
        result.addProperty("normal_exit39_retired",r.retired);result.addProperty("actual_retirement_server_tick",r.retiredTick);result.addProperty("visual_acceptance",false);
        result.add("actual_consumer_frames",r.samples);result.add("failures",JSON.toJsonTree(r.failures));return result;
    }
    private WarlockGlideExitFeedback(){}
}
