package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix4f;

/** Golden's owned FP states and original eight-bone GPU prop. The paid MC
 * lifecycle selects phases; it does not claim recovery of native live selectors,
 * object-channel writers, held factories or camera dispatch. */
public final class NativeHunterGoldenHeldSource {
    public record FirstPersonFrame(NativeGuardianFPAssets.Clip clip,float sourceTime,int action,long castId,String phase) {}
    public record GoldenPresentation(long inventoryHash,long castId) {}
    public record GoldenDraw(int owner,long castId,boolean firstPerson,String phase,String sourceClip,float sourceTime,int parts,long frame) {}
    public record InputRequest(int owner,long castId,long inventoryHash,String phase,String sourceClip,float sourceTime) {}
    public record FirstPersonCameraApplied(long frame,int owner,long castId,String phase,boolean aiming,
            float endpointWeight,Matrix4f sourceEye,Matrix4f targetEye,Matrix4f localToCamera,
            Matrix4f before,Matrix4f after) {}
    /** The provider must supply actual owned inputs. A missing producer suppresses
     * only its material; neither a native default nor zero is invented here. */
    public static java.util.function.Function<InputRequest,Map<String,float[]>> objectInputProvider;
    private record State(String phase,String source,NativeGuardianFPAssets.Clip clip,NativeHunterGoldenPalette palette,
            float end,float closure,float period,boolean loop,double cumulativeWeight) {}
    record Prepared(Map<String,State> states,Map<String,List<State>> phases,NativeHunterGoldenCreation creation,
                    NativeHunterGoldenFpCamera camera,NativeHunterGoldenOpaqueGeometry geometry) {}
    private record Accepted(long identity,long start,int duration) {}
    private static final class Session {
        final java.lang.ref.WeakReference<AbstractClientPlayer> owner;
        Session(AbstractClientPlayer actualOwner){owner=new java.lang.ref.WeakReference<>(actualOwner);}
        long parent,inventory;Accepted activation,shot,putAway,ready;
        double phaseStart=Double.NaN,retiredAt=Double.NaN,idleStart=Double.NaN;String motion="idle";
        boolean everActive,shotAiming,visualEnded;long cachedFrame=-1;FirstPersonFrame cached;
        long opaqueFrame=-1;FirstPersonFrame opaqueState;float[] opaque,opaqueFraming;
    }
    private record Captured(long frame,FirstPersonFrame state,long shot,long shotStart) {}
    private static final ResourceLocation PRESENTATION=ResourceLocation.parse("destiny2mod:native_skills/hunter/golden_gun/held.json");
    private static final Set<String> REQUIRED_INPUTS=Set.of("F273304A","DC44E70B","603090C4","C12DB596");
    private static final Map<Integer,Session> SESSIONS=new HashMap<>();
    // Existing connection-scoped cast order, restricted to this owned presentation.
    private static final Map<Integer,Long> CLEAR_CASTS=new HashMap<>();
    private static final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Captured> CAPTURED=new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
    private static long captureKey(int owner,NativeSkillMeshAssets.View view){return ((long)owner<<32)|view.ordinal();}
    private static final Map<Integer,Set<String>> MISSING=new LinkedHashMap<>();
    private static Map<String,State> states=Map.of();
    private static Map<String,List<State>> phases=Map.of();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeHunterGoldenCreation creation;
    private static NativeHunterGoldenFpCamera firstPersonCamera;
    private static NativeHunterGoldenOpaqueGeometry opaqueGeometry;
    private static Object level;
    private static Prepared currentPrepared;
    static Prepared prepare(ResourceProvider manager,NativeSolarSourceAssets assets)throws IOException {
        try {
            var data=json(manager,PRESENTATION);
            if(data.get("schema").getAsInt()!=1||!data.get("source_actor").getAsString().equals("80C3C21E")
                    ||!data.get("held_actor").getAsString().equals("80C2E045")
                    ||!data.get("model").getAsString().equals("80C3342C")
                    ||data.get("native_activation_FP_recovered").getAsBoolean())
                throw new IOException("Golden own actor/presentation boundary differs");
            var creation=NativeHunterGoldenCreation.read(data);
            var camera=new NativeHunterGoldenFpCamera(readPinned(manager,data.getAsJsonObject("first_person_camera")));
            var loaded=new LinkedHashMap<String,State>();var byPhase=new LinkedHashMap<String,List<State>>();
            for(var value:data.getAsJsonArray("states")){
                var row=value.getAsJsonObject();var source=row.get("source_clip").getAsString();
                var body=readPinned(manager,row.getAsJsonObject("body"));var palette=readPinned(manager,row.getAsJsonObject("palette"));
                var clip=NativeGuardianFPAssets.readOwnedHunterGolden(body,0f);
                var skin=new NativeHunterGoldenPalette(palette);skin.requireComplete();
                float end=row.get("source_end_ticks").getAsFloat(),closure=row.get("loop_closure_ticks").getAsFloat(),period=row.get("period_ticks").getAsFloat();
                boolean loop=row.get("source_loop_raw").getAsInt()==1;
                if(!source.equals(clip.sourceClip())||!source.equals(skin.source())||Math.abs(end-clip.end())>.002f
                        ||!Float.isFinite(period)||Math.abs(period-end-closure)>.002f||closure<0||closure>1||!loop&&closure!=0)
                    throw new IOException("Golden own state clocks differ: "+source);
                var state=new State(row.get("phase").getAsString(),source,clip,skin,end,closure,period,loop,row.get("cumulative_choice_weight").getAsDouble());
                if(loaded.put(source,state)!=null)throw new IOException("Duplicate Golden source phase");
                byPhase.computeIfAbsent(state.phase(),k->new ArrayList<>()).add(state);
            }
            if(loaded.size()!=11||!byPhase.keySet().equals(Set.of("idle","ready","put_away","fire","iron_sight_idle","iron_sight_fire","sprint_enter","sprint_loop","sprint_exit")))
                throw new IOException("Golden full own FP phase set required");
            var abi=assets.parameter("golden_shader_abi");
            if(!abi.get("model").getAsString().equals("80C3342C"))throw new IOException("Golden GPU material owner differs");
            var immutable=new LinkedHashMap<String,List<State>>();byPhase.forEach((k,v)->immutable.put(k,List.copyOf(v)));
            return new Prepared(Map.copyOf(loaded),Map.copyOf(immutable),creation,camera,NativeHunterGoldenOpaqueGeometry.read(assets));
        }catch(IOException error){throw error;}catch(Exception error){throw new IOException("Golden source-held preparation failed",error);}
    }
    static void resources(Prepared prepared){
        currentPrepared=prepared;states=prepared.states();phases=prepared.phases();creation=prepared.creation();
        firstPersonCamera=prepared.camera();opaqueGeometry=prepared.geometry();
    }
    static void install(NativeSolarGrenadeFactory.Resources actual){
        clear();resources=actual;level=Minecraft.getInstance().level;
    }
    static void retire(Prepared owned){
        if(currentPrepared!=owned)return;
        currentPrepared=null;states=Map.of();phases=Map.of();creation=null;firstPersonCamera=null;opaqueGeometry=null;
    }
    private static JsonObject json(ResourceProvider manager,ResourceLocation id)throws IOException {
        try(var reader=manager.openAsReader(id)){return JsonParser.parseReader(reader).getAsJsonObject();}
    }
    private static JsonObject readPinned(ResourceProvider manager,JsonObject row)throws Exception {
        var id=ResourceLocation.parse(row.get("resource").getAsString());
        if(!id.getNamespace().equals("destiny2mod"))throw new IOException("Unowned Golden source resource");
        try(var reader=manager.openAsReader(id)){return JsonParser.parseReader(reader).getAsJsonObject();}
    }
    public static boolean ready(){return resources!=null&&states.size()==11;}
    public static boolean supports(long hash){return hash==375052468L||hash==375052469L;}
    public static boolean ownsAction(int action){return ready()&&(action==186||action==187||action==188);}
    private static void ensureLevel(){var current=Minecraft.getInstance().level;if(level!=current){SESSIONS.clear();CLEAR_CASTS.clear();CAPTURED.clear();MISSING.clear();level=current;}}
    private static boolean actualOwner(AbstractClientPlayer player){
        var mc=Minecraft.getInstance();return mc.level!=null&&player.level()==mc.level
            &&mc.level.getEntity(player.getId())==player&&player.isAlive()&&!player.isRemoved();
    }
    private static boolean cleared(int owner,long identity){return GuardianActionIdentity.cast(identity)<=CLEAR_CASTS.getOrDefault(owner,0L);}
    private static long latestCast(Session s){
        long latest=GuardianActionIdentity.cast(s.parent);
        for(var value:new Accepted[]{s.activation,s.shot,s.putAway,s.ready})
            if(value!=null)latest=Math.max(latest,GuardianActionIdentity.cast(value.identity()));
        return latest;
    }
    private static void retire(int owner,Session expected,boolean hard){
        if(SESSIONS.get(owner)!=expected)return;
        if(hard)CLEAR_CASTS.merge(owner,latestCast(expected),Math::max);
        SESSIONS.remove(owner);CAPTURED.remove(captureKey(owner,NativeSkillMeshAssets.View.FP));
        CAPTURED.remove(captureKey(owner,NativeSkillMeshAssets.View.TP));MISSING.remove(owner);
    }
    private static Session ownedSession(AbstractClientPlayer player){
        var s=SESSIONS.get(player.getId());
        if(s!=null&&s.owner.get()!=player){
            // A stale draw callback from the old actor cannot retire its new
            // same-ID replacement. Only the actual current actor replaces it.
            if(actualOwner(player))retire(player.getId(),s,true);
            return null;
        }
        if(s!=null&&!actualOwner(player)){retire(player.getId(),s,true);return null;}
        return s;
    }
    /** Only a real CLEAR_ALL barrier calls this. A shot STOP keeps its16tick
     * source tail. An older barrier cannot retire a newer accepted parent/shot. */
    public static void clearOwner(AbstractClientPlayer player,long barrier){
        ensureLevel();if(!GuardianActionIdentity.valid(barrier))return;
        var s=SESSIONS.get(player.getId());
        if(s!=null&&s.owner.get()!=player)return;
        long cast=GuardianActionIdentity.cast(barrier);
        if(s!=null&&cast<latestCast(s))return;
        CLEAR_CASTS.merge(player.getId(),cast,Math::max);
        if(s!=null)retire(player.getId(),s,false);
    }
    private static double acceptedAge(AbstractClientPlayer player,Accepted accepted,float partial){
        return accepted!=null&&NativeSkillClientClock.bound(player.getId(),accepted.identity())
            ?NativeSkillClientClock.serverTicks(player.getId(),accepted.identity(),partial)-accepted.start():Double.POSITIVE_INFINITY;
    }
    private static boolean putAwayIdentityAlive(AbstractClientPlayer player,Session s,float partial){
        double age=acceptedAge(player,s.putAway,partial);
        return s.putAway!=null&&age>=0&&age<s.putAway.duration();
    }
    /** Frame demand observes actual paid state and already accepted tails. It
     * samples no arm/palette/socket and never fabricates a capture or cast. */
    static boolean needsFrame(float partial){
        ensureLevel();var mc=Minecraft.getInstance();if(!ready()||mc.level==null)return false;
        for(var entry:new ArrayList<>(SESSIONS.entrySet())){
            var s=entry.getValue();var player=s.owner.get();
            if(player==null||!actualOwner(player)||mc.level.getEntity(entry.getKey())!=player
                    ||!NativeSkillClientClock.bound(entry.getKey(),s.parent))retire(entry.getKey(),s,true);
        }
        boolean needed=false;
        // Actual received Golden owners plus accepted tails, independent of
        // how many unrelated players happen to be loaded in this world.
        Set<Integer> owners=SESSIONS.isEmpty()?null:new HashSet<>(SESSIONS.keySet());
        for(var received:NativeRoamingSuperClient.receivedStates()){
            if(!supports(received.inventoryHash()))continue;
            if(owners==null)owners=new HashSet<>();
            owners.add(received.entityId());
        }
        if(owners==null)return false;
        for(int ownerId:owners){
            if(!(mc.level.getEntity(ownerId) instanceof AbstractClientPlayer player))continue;
            if(!actualOwner(player))continue;
            var s=ownedSession(player);var active=NativeRoamingSuperClient.state(player);
            if(active!=null&&s!=null&&GuardianActionIdentity.cast(active.castId())<GuardianActionIdentity.cast(s.parent))active=null;
            if(active!=null&&supports(active.inventoryHash())&&!cleared(player.getId(),active.castId())
                    &&NativeSkillClientClock.bound(player.getId(),active.castId())){needed=true;continue;}
            if(s==null)continue;
            if(active!=null||cleared(player.getId(),s.parent)){retire(player.getId(),s,true);continue;}
            if(!s.everActive)continue;
            double now=NativeSkillClientClock.serverTicks(player.getId(),s.parent,partial);
            if(Double.isNaN(s.retiredAt))s.retiredAt=now;
            double shotAge=acceptedAge(player,s.shot,partial),putAge=acceptedAge(player,s.putAway,partial);
            boolean tail=shotAge>=0&&shotAge<16;
            boolean putting=s.putAway!=null&&putAge>=0&&putAge<one("put_away").end();
            if(tail||putting)needed=true;
            else {s.visualEnded=true;if(!putAwayIdentityAlive(player,s,partial))retire(player.getId(),s,false);}
        }
        return needed;
    }
    public static void accepted(AbstractClientPlayer player,GuardianActionPacket packet){
        ensureLevel();if(!ready()||!actualOwner(player)||packet.entityId()!=player.getId()||!GuardianActionIdentity.valid(packet.instance())
                ||cleared(player.getId(),packet.instance())
                ||!NativeSkillClientClock.bound(player.getId(),packet.instance()))return;
        int action=packet.action();if(action!=144&&action!=186&&action!=187&&action!=188)return;
        var active=NativeRoamingSuperClient.state(player);var previous=ownedSession(player);
        if(active!=null&&previous!=null&&GuardianActionIdentity.cast(active.castId())<GuardianActionIdentity.cast(previous.parent))active=null;
        if(action!=144&&action!=188&&(active==null||!supports(active.inventoryHash()))&&(previous==null||!previous.everActive))return;
        if(action==144&&previous!=null)retire(player.getId(),previous,false);
        var s=SESSIONS.computeIfAbsent(player.getId(),k->new Session(player));var accepted=new Accepted(packet.instance(),packet.start(),packet.duration());
        NativeSkillClientClock.retain(packet.entityId(),packet.instance(),NativeHunterGoldenHeldSource.class,()->{
            var current=SESSIONS.get(packet.entityId());
            return current!=null&&(current.parent==packet.instance()||current.shot==accepted||current.putAway==accepted||current.activation==accepted||current.ready==accepted);
        });
        // A tracking observer may first meet this actor during its accepted
        // post-super stage. That stage owns its own visual clock; it grants no
        // paid super state and uses only the two branches' shared held family.
        if(action==188&&s.parent==0){s.parent=packet.instance();s.inventory=375052468L;s.everActive=true;}
        if(action!=144&&active!=null&&supports(active.inventoryHash())&&!cleared(player.getId(),active.castId())
                &&NativeSkillClientClock.bound(player.getId(),active.castId())){s.parent=active.castId();s.inventory=active.inventoryHash();s.everActive=true;}
        if(action==144){s.activation=accepted;s.shot=null;s.putAway=null;s.ready=null;s.parent=packet.instance();s.everActive=false;s.retiredAt=Double.NaN;s.phaseStart=Double.NaN;s.idleStart=Double.NaN;}
        else if(action==187){
            s.shot=accepted;s.shotAiming=com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(player);
            s.motion="idle";s.phaseStart=Double.NaN;
        }
        else if(action==188)s.putAway=accepted;
        else s.ready=accepted;
        s.visualEnded=false;s.cachedFrame=-1;
    }
    /** This source controller uses bound publication clocks, never Level game time. */
    public static FirstPersonFrame firstPerson(AbstractClientPlayer player,float partial){
        return frame(player,partial);
    }
    /** Original named grip in the already selected owned GPU phase's model space.
     * Consumers pass their real render partial; no body pose or action is sampled.
     */
    public static Vector3f currentGripInSourceModel(AbstractClientPlayer player,boolean firstPersonView,float partial){
        var selected=firstPersonView?firstPerson(player,partial):thirdPerson(player,partial);
        return selected==null?null:gripInSourceModel(selected);
    }
    /** Same owned phase/time and selected opaque vertices as the real TP draw.
     * No body pose, new clock, visibility or GL draw is requested. */
    static float[] currentThirdPersonOpaqueInSourceModel(AbstractClientPlayer player,float partial){
        var selected=thirdPerson(player,partial);var session=ownedSession(player);
        if(selected==null||session==null||opaqueGeometry==null)return null;
        long frame=GuardianPoseSockets.frame();
        if(session.opaqueFrame!=frame||session.opaqueState!=selected){
            var source=states.get(selected.clip().sourceClip());
            if(source==null||source.clip()!=selected.clip())return null;
            var palette=source.palette().sample(selected.sourceTime());
            session.opaque=opaqueGeometry.sample(palette);
            session.opaqueFraming=opaqueGeometry.framingSample(palette,session.opaque);
            session.opaqueFrame=frame;session.opaqueState=selected;
        }
        return session.opaque;
    }
    static float[] currentThirdPersonFramingInSourceModel(AbstractClientPlayer player,float partial){
        if(currentThirdPersonOpaqueInSourceModel(player,partial)==null)return null;
        var session=ownedSession(player);return session==null?null:session.opaqueFraming;
    }
    private static Vector3f gripInSourceModel(FirstPersonFrame selected){
        var source=states.get(selected.clip().sourceClip());
        if(source==null||source.clip()!=selected.clip())return null;
        return source.palette().root(selected.sourceTime(),true).transformPosition(NativeHunterGoldenSourceGrip.sourceSU());
    }
    private static FirstPersonFrame frame(AbstractClientPlayer player,float partial){
        ensureLevel();var s=ownedSession(player);if(!ready()||!actualOwner(player))return null;
        var active=NativeRoamingSuperClient.state(player);
        if(active!=null&&s!=null&&GuardianActionIdentity.cast(active.castId())<GuardianActionIdentity.cast(s.parent))active=null;
        if(active!=null&&supports(active.inventoryHash())&&!cleared(player.getId(),active.castId())&&NativeSkillClientClock.bound(player.getId(),active.castId())){
            if(s==null){s=new Session(player);SESSIONS.put(player.getId(),s);}
            if(s.parent!=0&&GuardianActionIdentity.cast(s.parent)!=GuardianActionIdentity.cast(active.castId())){
                var replacement=new Session(player);replacement.activation=s.activation!=null&&GuardianActionIdentity.cast(s.activation.identity())==GuardianActionIdentity.cast(active.castId())?s.activation:null;s=replacement;SESSIONS.put(player.getId(),s);
            }
            s.parent=active.castId();s.inventory=active.inventoryHash();s.everActive=true;s.retiredAt=Double.NaN;
        }
        if(s==null||!s.everActive||s.parent<=0||!NativeSkillClientClock.bound(player.getId(),s.parent))return null;
        if(cleared(player.getId(),s.parent)||active!=null&&(!supports(active.inventoryHash())
                ||GuardianActionIdentity.cast(active.castId())!=GuardianActionIdentity.cast(s.parent))){retire(player.getId(),s,true);return null;}
        long renderFrame=GuardianPoseSockets.frame();if(s.cachedFrame==renderFrame)return s.cached;
        double now=NativeSkillClientClock.serverTicks(player.getId(),s.parent,partial);
        boolean live=active!=null&&supports(active.inventoryHash())&&GuardianActionIdentity.cast(active.castId())==GuardianActionIdentity.cast(s.parent);
        // The MC paid budget currently starts at tick8. Original same-owner
        // Work19 creates E045 later, during the still-running TP activation.
        // Do not show/capture the prop or start its attached FX before that.
        if(live&&s.activation!=null&&!creation.createdAt(acceptedAge(player,s.activation,partial))){
            s.cachedFrame=renderFrame;s.cached=null;return null;
        }
        if(!live&&Double.isNaN(s.retiredAt))s.retiredAt=now;
        FirstPersonFrame result=null;
        if(s.shot!=null&&NativeSkillClientClock.bound(player.getId(),s.shot.identity())){
            double age=NativeSkillClientClock.serverTicks(player.getId(),s.shot.identity(),partial)-s.shot.start();
            if(age>=0&&age<16)result=at(s.shotAiming?"iron_sight_fire":"fire",(float)age,187,s.parent);
        }
        if(result==null&&s.putAway!=null&&NativeSkillClientClock.bound(player.getId(),s.putAway.identity())){
            double age=NativeSkillClientClock.serverTicks(player.getId(),s.putAway.identity(),partial)-s.putAway.start();
            if(age>=0&&age<one("put_away").end())result=at("put_away",(float)age,188,s.parent);
            else if(age>=one("put_away").end())live=false;
        }
        if(result==null&&live){
            // FP C21E is independent of the still-running TP144. MC admits the
            // child at the original Work19 creation, then plays its actual
            // original READY. A later TP READY packet must not restart this FP
            // clip. Tracking joins without an activation retain the accepted
            // READY packet's own clock instead of inventing a missing start.
            double readyAge=s.activation==null?acceptedAge(player,s.ready,partial)
                :creation.mcFirstPersonChildAge(acceptedAge(player,s.activation,partial));
            if(readyAge>=0&&readyAge<one("ready").end())result=at("ready",(float)readyAge,186,s.parent);
            else result=locomotion(player,s,now);
        }
        if(result==null&&!live){
            s.visualEnded=true;if(!putAwayIdentityAlive(player,s,partial))retire(player.getId(),s,false);
            s.cachedFrame=renderFrame;s.cached=null;return null;
        }
        s.cachedFrame=renderFrame;s.cached=result;return result;
    }
    private static FirstPersonFrame locomotion(AbstractClientPlayer player,Session s,double now){
        boolean aim=com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(player);
        boolean sprint=player.isSprinting();String desired=sprint?"sprint_loop":aim?"iron_sight_idle":"idle";
        if(Double.isNaN(s.phaseStart)){s.phaseStart=now;s.motion=sprint?"sprint_enter":desired;s.idleStart=now;}
        if(sprint&&!s.motion.startsWith("sprint_")){s.motion="sprint_enter";s.phaseStart=now;}
        else if(!sprint&&(s.motion.equals("sprint_enter")||s.motion.equals("sprint_loop"))){s.motion="sprint_exit";s.phaseStart=now;}
        if(s.motion.equals("sprint_enter")&&now-s.phaseStart>=one("sprint_enter").end()){s.phaseStart+=one("sprint_enter").end();s.motion="sprint_loop";}
        if(s.motion.equals("sprint_exit")&&now-s.phaseStart>=one("sprint_exit").end()){s.phaseStart+=one("sprint_exit").end();s.motion=desired;s.idleStart=s.phaseStart;}
        if(!s.motion.startsWith("sprint_")&&!s.motion.equals(desired)){s.motion=desired;s.phaseStart=now;s.idleStart=now;}
        if(!s.motion.equals("idle"))return at(s.motion,(float)(now-s.phaseStart),0,s.parent);
        // MC scheduling preserves the source cumulative thresholds and each
        // chosen clip's own period. This deterministic choice is not native PRNG.
        double elapsed=Math.max(0,now-s.idleStart);long cycle=0;State chosen;
        while(true){chosen=idleChoice(s.parent,cycle);if(elapsed<chosen.period())break;elapsed-=chosen.period();cycle++;if(cycle>4096)throw new IllegalStateException("Golden idle cycle outside bound cast lifetime");}
        return new FirstPersonFrame(chosen.clip(),(float)elapsed,0,s.parent,"idle");
    }
    private static State idleChoice(long parent,long cycle){long v=parent+0x9e3779b97f4a7c15L*(cycle+1);v=(v^(v>>>30))*0xbf58476d1ce4e5b9L;v=(v^(v>>>27))*0x94d049bb133111ebL;double value=((v^(v>>>31))>>>11)*0x1.0p-53;for(var s:phases.get("idle"))if(value<s.cumulativeWeight())return s;throw new IllegalStateException("Golden cumulative source thresholds incomplete");}
    private static State one(String phase){return phases.get(phase).getFirst();}
    private static FirstPersonFrame at(String phase,float elapsed,int action,long cast){var s=one(phase);float time=s.loop()?Math.max(0,elapsed)%s.period():Math.clamp(elapsed,0,s.end());return new FirstPersonFrame(s.clip(),time,action,cast,phase);}
    private static NativeSkillMeshAssets.Binding firstPersonBinding(FirstPersonFrame frame){
        return NativeSkillMeshAssets.bindings().stream().filter(b->b.view()==NativeSkillMeshAssets.View.FP&&b.inventoryHash()==375052468L
            &&"80C3342C".equals(b.mesh().sourceModelTag())&&b.bodyClip().equals("fp/native_245114_golden_"+frame.clip().sourceClip().toLowerCase(Locale.ROOT))).findFirst().orElse(null);
    }
    private static NativeHunterGoldenFpPose.Placement firstPersonPlacement(FirstPersonFrame frame,NativeSkillMeshAssets.Binding binding){
        var arm=NativeHunterGoldenFpUnits.targetPose(frame.clip().sample(false,frame.sourceTime()));
        var socket=socket(binding.curve(),frame.sourceTime(),states.get(frame.clip().sourceClip()));
        var sourceGrip=gripInSourceModel(frame);if(sourceGrip==null)return null;
        var grip=new Vector3f(sourceGrip.y,-sourceGrip.z,-sourceGrip.x).mul(NativeHunterGoldenFpUnits.SOURCE_TO_TARGET);
        binding.meshToLocator().transformPosition(grip);
        return NativeHunterGoldenFpPose.place(arm,NativeHunterGoldenFpUnits.targetSocketOffset(socket.position()),socket.rotation(),grip);
    }
    /** Same selected source frame as the prop. The two display segments reach
     * the original gun grip; the gun is no longer moved to an unfitted palm. */
    public static NativeGuardianFPAssets.Pose firstPersonArm(boolean left,FirstPersonFrame frame){
        var source=NativeHunterGoldenFpUnits.targetPose(frame.clip().sample(left,frame.sourceTime()));
        if(left)return source;
        var binding=firstPersonBinding(frame);if(binding==null)return source;
        var placed=firstPersonPlacement(frame,binding);return placed==null?source:placed.arm();
    }
    /** Apply the actual original sight eye to the gun and both display arms
     * together. Source clip/root/palette samples do not change. The MC world
     * look remains its existing ray; no second ComputeCameraAngles rotation. */
    public static void firstPersonCameraSpace(PoseStack pose,AbstractClientPlayer player,FirstPersonFrame frame,float partial){
        var mc=Minecraft.getInstance();var session=ownedSession(player);
        if(firstPersonCamera==null||session==null||frame==null||session.parent!=frame.castId()||session.cached!=frame
                ||mc.player!=player||!mc.options.getCameraType().isFirstPerson()||!Float.isFinite(partial))return;
        boolean aiming=com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(player);
        var local=firstPersonCamera.view(aiming);
        pose.mulPose(local);
    }

    /** Original same-frame FP weapon-root translation/rotation, in the existing
     * MC38 camera-space convention. No camera/FOV or source palette is changed. */
    public static boolean firstPersonProp(PoseStack pose,AbstractClientPlayer player,NativeGuardianFPAssets.Clip clip,float sourceTime,float partial){
        var f=firstPerson(player,partial);if(f==null||f.clip()!=clip)return false;
        var binding=firstPersonBinding(f);
        if(binding==null)return true;
        pose.pushPose();try {
            var placed=firstPersonPlacement(f,binding);if(placed==null)return true;
            pose.translate(placed.root().x,placed.root().y,placed.root().z);pose.mulPose(placed.rotation());pose.mulPose(binding.meshToLocator());
            NativeSkillHeldSourceCapture.capture(player,binding,pose,true,f.sourceTime());
        }finally{pose.popPose();}return true;
    }
    private static NativeSkillMeshAssets.Pose socket(NativeSkillMeshAssets.Curve curve,float time,State state){
        if(state.loop()&&time>state.end()&&state.closure()>0){float mix=Math.clamp((time-state.end())/state.closure(),0,1);var a=curve.sample(state.end());var b=curve.sample(0);return new NativeSkillMeshAssets.Pose(new Vector3f(a.position()).lerp(b.position(),mix),new Quaternionf(a.rotation()).slerp(b.rotation(),mix));}
        return curve.sample(Math.min(time,state.end()));
    }
    private static FirstPersonFrame thirdPerson(AbstractClientPlayer player,float partial){
        var selected=frame(player,partial);var s=ownedSession(player);
        // Original13/14 mask3 suppresses the selected E045 prop until frame15.
        // The independent FP child is not a target of this TP visibility bit.
        return selected!=null&&s!=null&&s.activation!=null&&GuardianActionClient.actionKind(player)==144
            &&!creation.thirdPersonVisibleAt(acceptedAge(player,s.activation,partial))?null:selected;
    }
    static FirstPersonFrame captureFrame(AbstractClientPlayer player,boolean firstPerson,float partial){return firstPerson?firstPerson(player,partial):thirdPerson(player,partial);}
    static void captured(int owner,NativeSkillMeshAssets.View view,FirstPersonFrame frame){
        var s=SESSIONS.get(owner);var shot=frame.action()==187&&s!=null?s.shot:null;
        CAPTURED.put(captureKey(owner,view),new Captured(GuardianPoseSockets.frame(),frame,shot==null?0:shot.identity(),shot==null?-1:shot.start()));
    }
    static boolean belongs(AbstractClientPlayer owner,NativeSkillHeldSourceCapture.Held held){var s=ownedSession(owner);var f=CAPTURED.get(captureKey(owner.getId(),held.view()));return s!=null&&s.parent==held.cast()&&!cleared(owner.getId(),held.cast())&&f!=null&&f.frame()==held.frame()&&f.state().castId()==held.cast()&&ready();}
    public static boolean ready(int owner,long cast){var s=SESSIONS.get(owner);return ready()&&s!=null&&!s.visualEnded&&s.parent==cast;}
    /** Read-only ownership of the accepted exit after paid state has ended.
     * A tracking-only188 without the actual variant's paid session cannot
     * claim a variant from the shared E045 held family. */
    public static GoldenPresentation tailPresentation(AbstractClientPlayer owner,float partial){
        if(!ready()||level!=Minecraft.getInstance().level||!actualOwner(owner))return null;
        var s=SESSIONS.get(owner.getId());
        if(s==null||s.owner.get()!=owner||s.putAway==null||!supports(s.inventory)||s.parent==s.putAway.identity()
                ||cleared(owner.getId(),s.parent)||!NativeSkillClientClock.bound(owner.getId(),s.parent))return null;
        return putAwayIdentityAlive(owner,s,partial)?new GoldenPresentation(s.inventory,s.parent):null;
    }
    /** Same captured phase and attachment as this frame's real held draw.
     * No body render is requested and no previous capture is reused. */
    static org.joml.Matrix4f fxBoneWorld(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space){
        if(held.frame()!=GuardianPoseSockets.frame())return null;
        var session=SESSIONS.get(held.ownerId());var owner=session==null?null:session.owner.get();
        if(owner==null||!belongs(owner,held)||!actualOwner(owner))return null;
        var capture=CAPTURED.get(captureKey(held.ownerId(),held.view()));var selected=capture.state();
        var source=states.get(selected.clip().sourceClip());if(source==null)return null;
        var attachment=new org.joml.Matrix4f().set(NativeHunterGoldenFpUnits.sourceModelToSourceWorld(held,space));
        return attachment.mul(source.palette().root(selected.sourceTime(),false));
    }
    /** Only the current accepted187 may join a beam's server start. A late
     * packet cannot borrow another shot, paid cast, view or previous capture. */
    static NativeGoldenShotMuzzle.Snapshot shotMuzzle(AbstractClientPlayer owner,long inventory,long serverStart,boolean firstPerson){
        var s=ownedSession(owner);
        if(s==null||s.shot==null||!actualOwner(owner)||s.inventory!=inventory
                ||!NativeSkillClientClock.bound(owner.getId(),s.shot.identity()))return null;
        var accepted=new NativeGoldenShotMuzzle.Accepted(owner.getId(),s.inventory,s.parent,s.shot.identity(),s.shot.start());
        var event=new NativeGoldenShotMuzzle.Event(owner.getId(),inventory,serverStart);
        var view=firstPerson?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP;
        for(var held:NativeSkillHeldSourceCapture.current(view)){
            var frame=CAPTURED.get(captureKey(owner.getId(),view));if(frame==null)continue;
            var capture=new NativeGoldenShotMuzzle.Capture(held.ownerId(),held.inventoryHash(),held.cast(),frame.shot(),frame.shotStart(),held.actionKind(),held.frame(),firstPerson);
            if(!NativeGoldenShotMuzzle.matches(accepted,event,capture,GuardianPoseSockets.frame(),firstPerson))continue;
            if(frame.state().action()!=187||frame.state().castId()!=s.parent||!belongs(owner,held))continue;
            var space=new NativeSolarMcSpace(held.cameraOrigin(),com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            var bones=fxBoneWorld(held,space);if(bones==null)return null;
            return new NativeGoldenShotMuzzle.Snapshot(accepted,held.frame(),firstPerson,NativeGoldenShotMuzzle.point(bones,space));
        }
        return null;
    }
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
        var capture=CAPTURED.get(captureKey(held.ownerId(),held.view()));
        if(!ready()||capture==null||capture.frame()!=held.frame()||capture.state().castId()!=held.cast())return;
        var f=capture.state();var s=states.get(f.clip().sourceClip());if(s==null)return;
        var session=SESSIONS.get(held.ownerId());if(session==null||session.parent!=held.cast()||cleared(held.ownerId(),held.cast())
                ||session.owner.get()==null||!actualOwner(session.owner.get()))return;
        var supplied=objectInputProvider==null?Map.<String,float[]>of():objectInputProvider.apply(new InputRequest(held.ownerId(),held.cast(),session.inventory,f.phase(),s.source(),f.sourceTime()));
        var missing=new LinkedHashSet<String>();var inputs=new LinkedHashMap<String,float[]>();
        for(String key:REQUIRED_INPUTS){var value=supplied==null?null:supplied.get(key);if(value==null||value.length!=4){missing.add(key);continue;}for(float v:value)if(!Float.isFinite(v))throw new IllegalArgumentException("Nonfinite actual Golden object channel "+key);inputs.put(key,value.clone());}
        // The unresolved channels belong only to 80C33426. The native GPU
        // dispatcher gates that material; the other three retain their real
        // frame/global inputs and can submit without invented object values.
        if(!missing.isEmpty())MISSING.put(held.ownerId(),Set.copyOf(missing));else MISSING.remove(held.ownerId());
        var identity=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        int parts;
            parts=meshes.heldGoldenSource(s.palette()::heldRows,f.sourceTime(),identity,inputs,shared,targets,scene,transparent,NativeHunterGoldenFpUnits.sourceModelToSourceWorld(held,space),held.view()==NativeSkillMeshAssets.View.FP);
    }
    public static Map<Integer,Set<String>> diagnosticMissingInputs(){return Map.copyOf(MISSING);}
    static void clear(){resources=null;SESSIONS.clear();CLEAR_CASTS.clear();CAPTURED.clear();MISSING.clear();level=null;}
    private NativeHunterGoldenHeldSource(){}
}
