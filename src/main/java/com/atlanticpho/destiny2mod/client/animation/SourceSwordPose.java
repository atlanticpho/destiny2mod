package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.input.SourceSwordInput;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.combat.SourceSwordProfile;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import java.util.*;
import static com.atlanticpho.destiny2mod.client.animation.GuardianPoseComposition.snapshot;
import org.joml.Quaternionf;
import net.minecraft.world.entity.player.Player;

/** Source Guardian tracks use the player rig; never feed 72 player controls
 * into the sword mesh's two-bone weapon controller. */
public final class SourceSwordPose {
    public static long heldDraws;
    public static long locomotionSamples, transitionSamples;
    /** Cheap cumulative counters for client profiling; not FPS measurements. */
    public static long sampleRequests, poseEvaluations, cacheHits, tickAdvances;
    private static final Map<Player,Playback> PLAYBACK=new WeakHashMap<>();
    public record MotionDebug(String mode,double speed,double phase,double forward,double left,List<String> clips,float transitionWeight){}
    private static final class Playback {
        Object item,level;
        String instance,idleResource;
        SourceSwordProfile profile;
        GuardianMotionClips.Clip baseClip;
        final SourceSwordPoseCache<CachedPose> cache=new SourceSwordPoseCache<>();
        List<SourceSwordProfile.MotionSet> motionSets;
        String action="";
        long startTick;
        double duration;
        double newestClock=Double.NEGATIVE_INFINITY,transitionStart;
        String mode="";
        Map<String,float[]> last,from;
        MotionDebug debug;
    }
    private record CachedPose(EmoteClient.Sample sample,MotionDebug debug){}
    private record Weighted(SourceSwordProfile.MotionSample source,double weight){}
    private record Movement(List<Weighted> samples,double speed,double forward,double left,double distance){}
    public static MotionDebug debug(Player player){var state=PLAYBACK.get(player);return state==null?null:state.debug;}
    /** At GunItemRenderer entry, undo vanilla held-item/centering transforms.
     * This MC adapter puts the socket at a fixed ten-pixel arm endpoint, with
     * per-profile model units per metre and mesh root pivot Y=24 pixels. The
     * endpoint is not independent proof of the original palm/grip transform. */
    public static boolean heldRoot(com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.world.item.ItemStack stack) {
        var context=com.atlanticpho.destiny2mod.client.render.HeldWeaponRenderContext.current();
        if(context==null || !(context.owner() instanceof Player player) || !active(player)
                || player.getMainHandItem()!=stack)return false;
        var sample=sample(player,context.partialTick());if(sample==null)return false;
        var rotation=sample.clip().sample("weapon.rotation",sample.time());if(rotation==null)return false;
        pose.translate(.5,.5,.5);
        pose.translate(-1./16,-.125,.625);
        pose.mulPose(com.mojang.math.Axis.YN.rotationDegrees(180));
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
        pose.translate(0,.625,0);
        var offset=sample.clip().sample("weapon.position",sample.time());
        if(offset!=null)pose.translate(offset[0]/16.,offset[1]/16.,offset[2]/16.);
        float rad=(float)(Math.PI/180);
        pose.mulPose(new org.joml.Quaternionf().rotationZYX(rotation[2]*rad,rotation[1]*rad,rotation[0]*rad));
        var profile=SourceSwordCombat.profile(stack);
        var motion=debug(player);
        if(motion!=null&&(motion.mode().equals("standing")||motion.mode().equals("locomotion"))
                &&com.atlanticpho.destiny2mod.combat.RenegadesExotics.is(stack,com.atlanticpho.destiny2mod.combat.RenegadesExotics.PRAXIC)){
            // Rotate the idle grip about the palm. Attacks and guard retain the authored track.
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-32f*(float)motion.transitionWeight()));
        }
        float scale=profile.worldUnitsPerMetre/profile.modelUnitsPerMetre;
        pose.scale(scale,scale,scale);
        pose.translate(0,-1.5,0);
        heldDraws++;
        return true;
    }
    public static boolean active(Player player) {
        return activeProfile(player)!=null;
    }
    private static SourceSwordProfile activeProfile(Player player) {
        if (player==null || !player.isAlive() || player.isSpectator() || player.isPassenger()
                ||com.atlanticpho.destiny2mod.client.SuperClient.active(player)) return null;
        var profile=SourceSwordCombat.profile(player.getMainHandItem());
        return profile!=null && profile.thirdPerson?profile:null;
    }
    public static String resource(String clip) {
        return "swords/"+clip.substring("native.".length()).toLowerCase(java.util.Locale.ROOT);
    }
    public static EmoteClient.Sample sample(Player player,float partial) {
        var profile=activeProfile(player);
        if (profile==null) {PLAYBACK.remove(player);return null;}
        sampleRequests++;
        var state=SourceSwordInput.state(player);
        if(!player.onGround()&&(state==null||state.action().isEmpty())) {
            var air=NativeGuardianAirPose.presentation(player,partial);
            if(air!=null)return air;
        }
        partial=SourceSwordPoseCache.partial(partial);
        long gameTick=player.level().getGameTime();
        double clock=(double)gameTick+partial;
        var playback=PLAYBACK.get(player);
        String instance=ShotContext.weaponId(player.getMainHandItem());
        Object item=instance.isEmpty()?player.getMainHandItem():player.getMainHandItem().getItem();
        if(playback==null||playback.item!=item || !instance.equals(playback.instance) || playback.level!=player.level() || playback.profile!=profile) {
            playback=new Playback();playback.item=item;playback.instance=instance;playback.level=player.level();playback.profile=profile;
            playback.idleResource=resource(profile.idleClip);
        if(profile.locomotion!=null)playback.motionSets=profile.locomotion.motionSets;
            PLAYBACK.put(player,playback);
        }
        boolean newTick=playback.cache.begin(gameTick);
        if(newTick)tickAdvances++;
        String action=state==null?"":state.action();
        long startTick=state==null?0:state.startTick();
        double actionDuration=state==null?0:state.durationSeconds();
        boolean changed=!action.equals(playback.action)||startTick!=playback.startTick||actionDuration!=playback.duration;
        if(changed) {
            playback.cache.invalidate();playback.action=action;playback.startTick=startTick;playback.duration=actionDuration;
        }
        // Resource reload can replace tracks without replacing gun profiles.
        var idle=GuardianMotionClips.get(playback.idleResource);
        if(idle!=playback.baseClip) {playback.baseClip=idle;playback.last=playback.from=null;playback.cache.invalidate();}
        var cached=playback.cache.get(partial);
        if(cached!=null) {cacheHits++;playback.debug=cached.debug();return withDraw(player,partial,cached.sample(),action);}
        poseEvaluations++;
        String id=profile.idleClip; boolean loop=profile.idlePoseSeconds==null; double duration=0;
        float elapsed=state==null?(float)clock:Math.max(0,(float)(clock-state.startTick()));
        boolean holding=true;
        if (state!=null) {
            if (state.action().equals("guard") && profile.guard!=null) {
                holding=false;id=profile.guard.clip;loop=true;
                if(profile.guard.enterClip!=null && elapsed<profile.guard.enterSeconds*20) {
                    id=profile.guard.enterClip;duration=profile.guard.enterSeconds;loop=false;
                } else elapsed-=profile.guard.enterSeconds*20;
            } else if(state.action().equals("guard_exit") && profile.guard!=null && profile.guard.exitClip!=null
                    && elapsed<profile.guard.exitSeconds*20) {
                id=profile.guard.exitClip;duration=profile.guard.exitSeconds;loop=false;holding=false;
            }
            else if (profile.actions.containsKey(state.action())) {
                // The independently decoded actor trajectory moves the real
                // server entity through MC collision. Sample only the original
                // control pose here; adding actor translation would apply it twice.
                id=profile.actions.get(state.action()).clip;loop=false;duration=state.durationSeconds();holding=false;
            }
        }
        var clip=holding?idle:GuardianMotionClips.get(resource(id));
        if (clip==null) return null;
        // The last source sample may precede ceil(length_ticks). Preserve its
        // exact endpoint when a native perk retimes the server action deadline.
        float sourceEnd=clip.lastKeyTick();
        float time=loop?(sourceEnd>0?elapsed%sourceEnd:0):
            (duration>0?Math.min(1,elapsed/(float)(duration*20))*sourceEnd:sourceEnd);
        if(holding && profile.idlePoseSeconds!=null)time=(float)(profile.idlePoseSeconds*20);
        String mode=holding?"standing":id+":"+(state==null?0:state.startTick());
        // Imported guard layers were baked over a light-attack reference. Their
        // unkeyed pelvis/legs must never replace the current idle/walking base.
        // Use the same explicit MC chest-relative composition for enter/hold/exit.
        boolean layerGuard=!holding&&state!=null&&profile.guard!=null
            &&(state.action().equals("guard")||state.action().equals("guard_exit"))&&profile.locomotion!=null
            &&"source_chest_relative_mc_v1".equals(profile.locomotion.guardUpperBodyPolicy);
        boolean canTravel=holding||layerGuard;
        // Commit only the previous tick's rate. The current rate is established
        // at tick zero, so view-yaw interpolation cannot alter the phase clock.
        boolean travel=canTravel&&player.onGround();
        var movement=travel?movement(player,partial,profile.locomotion,playback.motionSets):null;
        if(newTick||changed) {
            var base=!travel||partial==0?movement:movement(player,0,profile.locomotion,playback.motionSets);
            playback.cache.rate(base==null?0:base.speed()/20/base.distance());
        }
        double phase=playback.cache.phase(partial);
        Map<String,float[]> target;
        List<String> sources;
        if(movement!=null) {
            target=null;double total=0;var used=new ArrayList<String>(movement.samples().size()+(layerGuard?1:0));
            for(var sample:movement.samples()) {
                var source=GuardianMotionClips.get(resource(sample.source().clip));
                if(source==null)return null;
                var pose=snapshot(source,(float)(phase*source.lastKeyTick()));
                target=target==null?pose:mix(target,pose,(float)(sample.weight()/(total+sample.weight())));
                total+=sample.weight();used.add(sample.source().clip);
            }
            if(layerGuard){target=SourceSwordGuardPose.compose(target,snapshot(clip,time));used.add(id);}
            mode=layerGuard?"guard_locomotion":"locomotion";sources=List.copyOf(used);time=(float)(phase*sourceEnd);locomotionSamples++;
        } else if(layerGuard&&idle!=null) {
            float idleEnd=idle.lastKeyTick();
            float idleTime=profile.idlePoseSeconds!=null?(float)(profile.idlePoseSeconds*20):idleEnd>0?(float)(clock%idleEnd):0;
            target=SourceSwordGuardPose.compose(snapshot(idle,idleTime),snapshot(clip,time));
            sources=List.of(profile.idleClip,id);
        } else {target=snapshot(clip,time);sources=List.of(id);}
        // Only interpolate poses sampled from original clips. This is the MC
        // changeover scheduler, not an authored animation or recovered D2 graph.
        // An activity probe at partial zero must not rewind transition state or
        // replace the last displayed pose after a later render sample.
        boolean newest=changed||clock>=playback.newestClock;
        if(newest&&!mode.equals(playback.mode)) {
            playback.from=playback.last;playback.transitionStart=Math.max(clock,playback.newestClock);playback.mode=mode;
        }
        double changeover=profile.locomotion==null?0:profile.locomotion.transitionSeconds*20;
        float alpha=playback.from==null||changeover<=0?1:(float)Math.clamp((clock-playback.transitionStart)/changeover,0,1);
        Map<String,float[]> result=alpha<1?mix(playback.from,target,alpha):target;
        if(alpha<1)transitionSamples++;
        if(newest) {playback.last=result;playback.newestClock=Math.max(clock,playback.newestClock);}
        playback.debug=new MotionDebug(mode,movement==null?0:movement.speed(),phase,
            movement==null?0:movement.forward(),movement==null?0:movement.left(),sources,alpha);
        // All consumers share one pre-sampled pose, including idle/attacks.
        // Otherwise every body/armor/held-item query scans the original tracks.
        // Original weapon locators are not independently animated MC palms.
        // Mount at the MC contact after blending, using the same policy as the
        // authoritative server sweep; keep original source tracks intact.
        var resultSample=new EmoteClient.Sample(frozen(result,"mc_palm_grip_v1".equals(profile.gripPolicy)),time,1);
        playback.cache.put(partial,new CachedPose(resultSample,playback.debug));
        return withDraw(player,partial,resultSample,action);
    }
    private static EmoteClient.Sample withDraw(Player player,float partial,EmoteClient.Sample sample,String action){
        // The server publishes an explicit idle state as soon as this sword
        // is equipped. It is a holding state, so it must consume the accepted
        // ready clock too; actual attacks and guard retain their precedence.
        if(!action.isEmpty()&&!action.equals("idle"))return sample;
        return new EmoteClient.Sample(NativeGuardianWeaponActions.compose(player,partial,sample.clip()),0,sample.weight());
    }
    /** Quaternion interpolation matches the rotationZYX consumer. Positions are
     * sampled model-space offsets; the entity/root transform is never changed. */
    public static Map<String,float[]> mix(Map<String,float[]> a,Map<String,float[]> b,float alpha) {
        var result=HashMap.<String,float[]>newHashMap(Math.max(a.size(),b.size()));
        for(var e:a.entrySet()){
            var key=e.getKey();var value=mixChannel(key,e.getValue(),b.get(key),alpha);
            if(value!=null)result.put(key,value);
        }
        for(var e:b.entrySet()){
            var key=e.getKey();if(a.containsKey(key))continue;
            var value=mixChannel(key,null,e.getValue(),alpha);
            if(value!=null)result.put(key,value);
        }
        return result;
    }
    static float[] mixChannel(String key,float[] first,float[] second,float alpha){
        float radians=(float)(Math.PI/180);
        if(key.equals("weapon.golden_look_contract")||key.equals("weapon.golden_action_contract")){
            // These identify the current source consumer; interpolating
            // them invents action IDs and can apply its MC delta twice.
            var selected=alpha>0?second:first;
            return selected==null?null:selected.clone();
        }
        if(key.equals("weapon.wrist_source_contract")&&(first==null||second==null)){
            // A missing side of a transition has no original Solar wrist
            // input. Do not enable a full contract at alpha0 by cloning it.
            var value=(first==null?second:first).clone();float contribution=first==null?alpha:1-alpha;
            value[0]*=contribution;return value;
        }
        if(first==null)return second.clone();
        if(second==null)return first.clone();
        if(key.endsWith(".rotation")||key.endsWith(".joint_rotation")) {
            var q=new Quaternionf().rotationZYX(first[2]*radians,first[1]*radians,first[0]*radians);
            q.slerp(new Quaternionf().rotationZYX(second[2]*radians,second[1]*radians,second[0]*radians),alpha);
            // JOML 1.10.5 getEulerAnglesZYX does not round-trip this
            // rotationZYX consumer (even .4,.2,.7 gives .363,.2,.7).
            // Extract Rz*Ry*Rx from the normalized quaternion explicitly.
            double norm=Math.sqrt((double)q.x*q.x+(double)q.y*q.y+(double)q.z*q.z+(double)q.w*q.w);
            double x=q.x/norm,y=q.y/norm,z=q.z/norm,w=q.w/norm;
            double sinX=2*(w*x+y*z),cosX=1-2*(x*x+y*y),cosY=Math.hypot(sinX,cosX);
            double ey=Math.atan2(2*(w*y-z*x),cosY);
            double ex=cosY>1e-8?Math.atan2(sinX,cosX):0;
            double ez=cosY>1e-8?Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)):Math.atan2(2*(w*z-x*y),1-2*(x*x+z*z));
            return new float[]{(float)(ex/radians),(float)(ey/radians),(float)(ez/radians)};
        } else return new float[]{first[0]+(second[0]-first[0])*alpha,first[1]+(second[1]-first[1])*alpha,first[2]+(second[2]-first[2])*alpha};
    }
    private static GuardianMotionClips.Clip frozen(Map<String,float[]> pose,boolean palmGrip) {
        var tracks=HashMap.<String,List<GuardianMotionClips.Frame>>newHashMap(pose.size());
        for(var e:pose.entrySet()){
            var v=e.getValue();
            tracks.put(e.getKey(),palmGrip&&e.getKey().equals("weapon.position")
                    ?SourceSwordGrip.PALM:List.of(new GuardianMotionClips.Frame(0,v[0],v[1],v[2])));
        }
        return new GuardianMotionClips.Clip(100,Map.copyOf(tracks),true,0,0);
    }
    private static Movement movement(Player player,float partial,SourceSwordProfile.Locomotion contract,List<SourceSwordProfile.MotionSet> sets) {
        if(contract==null)return null;
        // Entity displacement is authoritative for feet/collision. DeltaMovement
        // after friction is not the distance travelled during this tick.
        double vx=(player.getX()-player.xo)*20,vz=(player.getZ()-player.zo)*20;
        double speed=Math.hypot(vx,vz);if(speed<contract.minimumSpeed||speed>30)return null;
        double yaw=Math.toRadians(net.minecraft.util.Mth.rotLerp(partial,player.yRotO,player.getYRot()));
        double forward=(-Math.sin(yaw)*vx+Math.cos(yaw)*vz)/speed,left=(Math.cos(yaw)*vx+Math.sin(yaw)*vz)/speed;
        double angle=Math.atan2(left,forward);
        SourceSwordProfile.MotionSet before=sets.getLast(),after=sets.getFirst();
        double a=before.angle-Math.PI*2,b=after.angle;
        for(int i=0;i<sets.size()-1;i++) {
            double low=sets.get(i).angle;
            double high=sets.get(i+1).angle;
            if(angle>=low&&angle<=high){before=sets.get(i);after=sets.get(i+1);a=low;b=high;break;}
        }
        if(angle>b) {a=sets.getLast().angle;b+=Math.PI*2;}
        double blend=Math.clamp((angle-a)/(b-a),0,1);
        var samples=new ArrayList<Weighted>(4);speedSamples(before,speed,1-blend,samples);speedSamples(after,speed,blend,samples);
        double distance=0;for(var weighted:samples)distance+=weighted.source().cycleDistanceMetres*weighted.weight();
        return distance>0?new Movement(samples,speed,forward,left,distance):null;
    }
    private static void speedSamples(SourceSwordProfile.MotionSet set,double speed,double weight,List<Weighted> result) {
        if(weight<1e-7)return;
        var rows=set.samples;
        if(speed<=rows.getFirst().speedMetresPerSecond){result.add(new Weighted(rows.getFirst(),weight));return;}
        for(int i=1;i<rows.size();i++)if(speed<=rows.get(i).speedMetresPerSecond) {
            var a=rows.get(i-1);var b=rows.get(i);double blend=(speed-a.speedMetresPerSecond)/(b.speedMetresPerSecond-a.speedMetresPerSecond);
            if(blend<1)result.add(new Weighted(a,weight*(1-blend)));if(blend>0)result.add(new Weighted(b,weight*blend));return;
        }
        result.add(new Weighted(rows.getLast(),weight));
    }
    private SourceSwordPose() { }
}
