import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianClipTransform;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionMovementPacket;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import org.joml.Quaternionf;
import java.nio.file.*;
import java.util.*;

/** Current shared sampler, source bindings, identity reception and all bundled motion assets.
 * Retired authored mappings are not the expected native action definitions. */
public final class GuardianActionPlaybackChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(float value,float expected,String message){check(Math.abs(value-expected)<.0001f,message+": "+value+" != "+expected);}
    private static JsonObject json(String text){return JsonParser.parseString(text).getAsJsonObject();}
    private static void invalid(JsonObject value,String message){
        try{GuardianMotionClips.parse(value);throw new AssertionError("Accepted "+message);}
        catch(IllegalArgumentException expected){checks++;}
    }
    private static void checkSourceDefinition(int action,GuardianActionDefinitions.Definition definition) {
        String expected;
        GuardianActionPlayback.Mode mode;
        var staff=NativeArcStaffAttackSource.byAction(action);
        var sequence=NativeSequenceAnimations.action(action);
        var melee=NativeMeleeAnimations.action(action);
        var superAction=NativeSuperAnimations.action(action);
        if(staff!=null){expected=staff.clip();mode=GuardianActionPlayback.Mode.SOURCE_CLOCK;}
        else if(sequence!=null){expected=sequence.clip();mode=GuardianActionPlayback.Mode.SOURCE_ONCE;}
        else if(NativeGrenadeAnimations.nativeAction(action)){expected=NativeGrenadeAnimations.clip(action);mode=GuardianActionPlayback.Mode.SOURCE_ONCE;}
        else if(melee!=null){expected=melee.clip();mode=GuardianActionPlayback.Mode.SOURCE_ONCE;}
        else if(superAction!=null){expected=superAction.clip();mode=GuardianActionPlayback.Mode.ONCE;}
        else return;
        check(definition.clip().equals(expected),"action consumes its actual source-table clip: "+action);
        check(definition.mode()==mode,"action consumes its source family clock: "+action);
        check(definition.castArms(),"native source action owns its arm tracks: "+action);
    }

    private static Quaternionf orientation(float x,float y,float z){
        return new Quaternionf().rotationZYX((float)Math.toRadians(z),(float)Math.toRadians(y),(float)Math.toRadians(x));
    }

    private static long identity(long cast,long publication){return GuardianActionIdentity.of(cast,publication);}

    /** Exercise the same owned API that GuardianActionClient.receive actually calls. */
    private static void checkOwnedPacketReception() {
        var sequence=new GuardianActionSequence();
        long first=identity(1,1),replacement=identity(2,2);
        check(sequence.acceptOwned(6,100,26,103,0,first),"delayed but live owned packet accepted");
        check(!sequence.acceptOwned(6,100,26,105,6,first),"duplicate identity does not reset clip");
        check(sequence.acceptOwned(3,100,28,105,6,replacement),"same-tick independent cast replaces the previous action");
        check(!sequence.acceptsOwnedStop(first,replacement),"old cast stop cannot end replacement");
        check(!sequence.acceptsOwnedStop(0,replacement),"unowned stop is rejected");
        check(sequence.acceptsOwnedStop(replacement,replacement),"matching owned stop ends its cast");
        check(!sequence.acceptOwned(3,100,28,106,0,replacement),"stopped packet cannot revive");
        long third=identity(3,3);
        check(sequence.acceptOwned(6,105,26,106,0,third),"fresh cast after stop remains valid");
        check(sequence.resumeOwned(6,105,26,110,third),"tracking reentry resumes the same original packet");
        check(!sequence.resumeOwned(6,105,26,131,third),"expired tracking reentry cannot restart motion");
        check(!sequence.acceptOwned(6,150,26,147,0,identity(4,4)),"far-future packet rejected");
        check(!sequence.acceptOwned(6,Long.MAX_VALUE,26,150,0,identity(4,4)),"overflowing future timestamp rejected");
        check(!sequence.acceptOwned(6,Long.MIN_VALUE,26,150,0,identity(4,4)),"overflowing old timestamp rejected");
        check(sequence.acceptOwned(6,152,26,150,0,identity(4,4)),"two-tick clock skew tolerated");
        check(!sequence.acceptOwned(6,111,26,137,0,identity(5,5)),"expired owned packet rejected");
        check(!sequence.acceptOwned(6,150,26,150,0,0),"identity-zero historical fixture is not accepted by production");
        var canceled=new GuardianActionSequence();
        long stopped=identity(5,5);
        check(!canceled.acceptsOwnedStop(stopped,0),"stop before start retires the cast without inventing a current model");
        check(!canceled.acceptOwned(6,150,26,151,0,stopped),"canceled delayed start cannot resurrect");
        var storm=new GuardianActionSequence();
        check(storm.acceptOwned(33,100,5,100,0,identity(6,6)),"owned storm startup accepted");
        check(!storm.acceptOwned(33,100,5,101,0,identity(6,6)),"same storm publication cannot replay");
        check(storm.acceptOwned(36,105,200,110,0,identity(6,7)),"same-cast owned hold advances");
        check(storm.acceptOwned(37,121,6,121,36,identity(6,8)),"same-cast owned release advances");
        check(storm.acceptsClear(identity(7,9)),"server lifecycle clear retires prior casts");
        check(storm.acceptOwned(33,0,5,2,36,identity(8,10)),"fresh authoritative cast survives world-clock reset and prior hold kind");
        check(!storm.acceptsClear(identity(7,9)),"old lifecycle clear cannot cancel the newer cast");
    }

    public static void main(String[] args)throws Exception {
        for(int action:new int[]{25,40})for(boolean firstPerson:new boolean[]{false,true}){
            var cast=GuardianActionDefinitions.resolve(action,false,firstPerson,0,0,0);
            String source=action==25?"native_245048_snare_a80a":"native_245048_ball_lightning_a926";
            check(cast.clip().equals(source)&&cast.upperBodyOnly()&&cast.mode()==GuardianActionPlayback.Mode.SOURCE_ONCE,
                    "Both observers use the selected native body bank row, independent of the local FP arms");
        }
        if(args.length!=1)throw new IllegalArgumentException("Expected the current guardian_animations directory");
        Path folder=Path.of(args[0]);
        Map<String,GuardianMotionClips.Clip> clips=new HashMap<>();
        try(var paths=Files.walk(folder)) {
            for(var path:paths.filter(Files::isRegularFile).filter(p->p.toString().endsWith(".json")).toList()) {
                var clip=GuardianMotionClips.parse(json(Files.readString(path)));
                String relative=folder.relativize(path).toString().replace('\\','/');
                String key=relative.substring(0,relative.length()-".json".length());
                check(clips.put(key,clip)==null,"unique runtime clip key: "+key);
                for(var track:clip.tracks().entrySet()) {
                    var first=track.getValue().getFirst();var last=track.getValue().getLast();
                    near(clip.sample(track.getKey(),-1)[0],first.x(),"first endpoint "+path);
                    near(clip.sample(track.getKey(),clip.length()+1)[0],last.x(),"last endpoint "+path);
                }
            }
        }
        for(String swing:List.of("native_245298_priority_action_f1a6f9fe_a962","native_245298_priority_action_03e0b5d1_a960")){
            var clip=clips.get(swing);
            for(var track:clip.tracks().entrySet()){
                String key=track.getKey();
                if(!key.endsWith(".rotation")&&!key.endsWith(".joint_rotation"))continue;
                var keys=track.getValue();
                for(int i=1;i<keys.size();i++){
                    var a=keys.get(i-1);var b=keys.get(i);
                    for(float fraction:new float[]{.25f,.5f,.75f}){
                        var expected=orientation(a.x(),a.y(),a.z()).slerp(orientation(b.x(),b.y(),b.z()),fraction);
                        var sample=clip.sample(key,a.tick()+(b.tick()-a.tick())*fraction);
                        near(Math.abs(expected.dot(orientation(sample[0],sample[1],sample[2]))),1,swing+" "+key+" at "+a.tick()+" + "+fraction);
                    }
                    check(Arrays.equals(clip.sample(key,b.tick()),new float[]{b.x(),b.y(),b.z()}),"exact authored key "+swing+" "+key);
                }
            }
        }
        var charge=GuardianActionDefinitions.resolve(14,false,false,0,0,0);
        var release=GuardianActionDefinitions.resolve(15,false,false,0,0,0);
        check(charge.clip().equals("native_245048_thunderclap_abf6")&&charge.mode()==GuardianActionPlayback.Mode.HOLD,"Thunderclap charge starts its root Work6 pose");
        var heldCharge=GuardianActionPlayback.sample(charge.mode(),clips.get(charge.clip()),35,40,false);
        check(heldCharge.active()&&heldCharge.weight()==1,"A long held charge retains the final source pose");
        check(release.clip().equals("thunderclap_release")&&release.mode()==GuardianActionPlayback.Mode.SOURCE_CLOCK,"Thunderclap commit starts the distinct 20E3 action");
        near(clips.get(release.clip()).lastKeyTick(),22,"bank 1929 contains all 34 release frames");
        var slam=GuardianActionDefinitions.resolve(20,false,false,0,0,0);
        check(slam.clip().equals("native_ballistic_airborne")&&slam.mode()==GuardianActionPlayback.Mode.HOLD,"airborne Ballistic uses source actions in sequence");
        near(clips.get(slam.clip()).lastKeyTick(),18.666667f,"original 25 and 5 frame actions in the host clock");
        var landing=GuardianActionDefinitions.resolve(21,false,false,0,0,0);
        check(landing.clip().equals("native_ballistic_landing")&&landing.mode()==GuardianActionPlayback.Mode.SOURCE_CLOCK,
                "actual ground contact selects Ballistic Slam terminal actor Work3");
        var landingClip=clips.get(landing.clip());
        near(landingClip.lastKeyTick(),18,"bank 733 contains 28 frames at 30 Hz");
        var landingTail=GuardianActionPlayback.sample(landing.mode(),landingClip,15,18,false);
        check(landingTail.active()&&landingTail.time()==15,"movement recovery must not cut off the landing pose");
        check(!clips.isEmpty(),"current motion assets are required");
        for(String retired:List.of("cast","idle","guard","sweep","heavy","air_slam"))
            check(!clips.containsKey("arc_staff_"+retired),"retired authored Staff resource absent: "+retired);
        var staffStartup=NativeSequenceAnimations.sourceAction(3769507633L,0xABC3E122);
        check(GuardianActionDefinitions.resolve(27,false,false,0,0,0).clip().equals(staffStartup.clip()),
                "Staff cast binds ABC3E122 without an authored substitute");
        for(int action:new int[]{28,GuardianActionPacket.ARC_STAFF_GUARD}){
            var definition=GuardianActionDefinitions.resolve(action,false,false,0,0,0);
            check(definition.clip().isEmpty()&&definition.mode()==GuardianActionPlayback.Mode.CONTROLS,
                    "Staff continuous request owns lifetime without an authored carrier");
            var motion=new GuardianActionMotion(definition,null,100,40);
            check(!motion.sample(99,0,true).active()&&motion.sample(100,0,true).active()
                    &&motion.sample(139,.9f,true).active()&&!motion.sample(140,0,true).active(),
                    "control request keeps exact authority lifetime");
            var incoming=new Vec3f(.3f,.4f,.5f);
            for(var type:TransformType.values())for(String bone:List.of("torso","leftArm","rightArm","leftLeg","rightLeg"))
                check(com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianActionComposition.sample(
                    definition,null,bone,type,motion.sample(110,0,true),incoming,true)==incoming,
                    "absent native control leaves lower pose untouched");
            motion.stop(110,false);
            near(motion.sample(111,.5f,true).weight(),.5f,"control request shares existing cancellation envelope");
            check(!motion.sample(113,0,true).active(),"control request finishes cancellation");
            var immediate=new GuardianActionMotion(definition,null,100,40);immediate.stop(110,true);
            check(!immediate.sample(110,0,true).active(),"immediate stop releases control request");
        }

        // Original 6DB720 marker50/51 join and unchanged 6DD400 native fixtures:
        // ground reaches frame7 at .26s, air frame8, then both resume rate1.
        for(int branch=0;branch<2;branch++){
            String name=branch==0?"native_245048_seismic_strike_a6a7":"native_245048_seismic_strike_a831";
            var source=clips.get(name);float marker=(branch==0?7f:8f)*20f/30f;
            near(source.phaseDurationTicks(),5.2f,"actual modifier+30 movement duration");
            for(float duration:new float[]{source.length(),100}){
                var initial=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,source,0,duration,false);
                var middle=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,source,2.6f,duration,false);
                var boundary=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,source,5.2f,duration,false);
                var recovery=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,source,7.2f,duration,false);
                near(initial.time(),0,"source movement starts at marker50");
                near(middle.time(),marker*.5f,"half of native movement duration reaches half marker interval");
                near(boundary.time(),marker,"source marker51 reached at configured movement duration");
                near(recovery.time(),marker+2,"post-marker source clock resumes1 instead of whole-clip stretch");
            }
            var motion=new GuardianActionMotion(GuardianActionDefinitions.resolve(11,branch==0?7:GuardianActionPacket.NATIVE_SEISMIC_UNSUPPORTED,false,false,0,0,1),source,100,source.length());
            near(motion.sample(105,.2f,true).time(),marker,"Fists accepted body and small melee consume the same resource phase clock");
            motion.stop(106,false);
            near(motion.sample(107,.2f,true).time(),marker+2,"cancellation does not restart or stretch phase time");
        }
        var shoulder=clips.get("native_245048_priority_action_70b98292_a6a7");
        check(shoulder!=null&&shoulder.exactBody(),"imported shoulder supplies the complete exact skin/armor body contract");
        var missingKnee=new HashMap<>(shoulder.tracks());missingKnee.remove("rightLeg.joint_rotation");
        check(!new GuardianMotionClips.Clip(shoulder.length(),missingKnee,true).exactBody(),"partial body cannot displace a complete presentation");
        check(!new GuardianMotionClips.Clip(shoulder.length(),shoulder.tracks(),false).exactBody(),"legacy model-space tracks do not claim exact local hinges");
        boolean nonPlanar=false;
        for(float t=0;t<=shoulder.lastKeyTick();t+=.5f)for(String bone:List.of("torso","leftArm","rightArm","leftLeg","rightLeg")){
            var joint=GuardianActionPlayback.joint(shoulder,bone,new GuardianActionPlayback.Sample(t,1,true),false);
            var bend=shoulder.sample(bone+".bend",t);float axis=-bend[0]*(float)Math.PI/180;
            var old=new Quaternionf().rotationAxis(bend[1]*(float)Math.PI/180,(float)Math.cos(axis),0,(float)Math.sin(axis));
            if(Math.abs(old.dot(joint))<.999f)nonPlanar=true;
        }
        check(nonPlanar,"actual shoulder has hinges which the old planar skin bend cannot reproduce");
        check(clips.get("storm_jump_land").length()==3,"three-tick landing must load");
        int mappedActions=0;
        for(int action=1;action<=GuardianActionPacket.MAX_ACTION;action++) {
            if(!GuardianActionDefinitions.supported(action))continue;
            mappedActions++;
            for(boolean sword:new boolean[]{false,true})for(boolean fp:new boolean[]{false,true}) {
                var def=GuardianActionDefinitions.resolve(action,sword,fp,0,0,1);
                boolean ownedSource=action==12||action==13||action==18||action==28||action==GuardianActionPacket.ARC_STAFF_GUARD;
                check(def!=null&&def.action()==action&&(ownedSource?def.clip().isEmpty():clips.containsKey(def.clip())),"current action resolves an actual clip or its source owner: "+action);
                check(!def.mirror(),"native directions use their own source clip, not an invented mirrored sweep: "+action);
                checkSourceDefinition(action,def);
            }
        }
        check(mappedActions>0,"current packet actions are exercised");
        var seismicDefinition=GuardianActionDefinitions.resolve(NativeTitanDashAnimations.SEISMIC_STRIKE,false,false,0,0,1);
        var fistsLightDefinition=GuardianActionDefinitions.resolve(11,false,false,0,0,1);
        check(fistsLightDefinition.clip().equals(seismicDefinition.clip()),"Fists light attack shares the charged Seismic clip selection");
        check(fistsLightDefinition.action()==11&&fistsLightDefinition.mode()==GuardianActionPlayback.Mode.SOURCE_CLOCK,
                "shared Seismic presentation preserves the super action identity and source clock");
        for(boolean supported:new boolean[]{true,false}){
            int bodyAction=NativeTitanDashAnimations.seismicAction(supported);
            var selectedShoulder=NativeTitanDashAnimations.action(bodyAction);
            var accepted=new GuardianActionPacket(42,11,100,selectedShoulder.duration(),0,1,
                    GuardianActionIdentity.of(7,9),Float.NaN,100,bodyAction);
            var replay=accepted.publishedAt(105);
            check(replay.action()==11&&replay.instance()==accepted.instance()&&replay.start()==100
                    &&replay.duration()==selectedShoulder.duration()&&replay.bodyAction()==bodyAction,
                    "tracking preserves super authority and accepted support body choice");
            var buffer=io.netty.buffer.Unpooled.buffer();
            try{
                GuardianActionPacket.STREAM_CODEC.encode(buffer,replay);
                check(GuardianActionPacket.STREAM_CODEC.decode(buffer).equals(replay)&&!buffer.isReadable(),
                        "body selection survives complete wire round trip");
            }finally{buffer.release();}
            var shared=GuardianActionDefinitions.resolve(11,bodyAction,false,false,0,0,1);
            var small=GuardianActionDefinitions.resolve(bodyAction,false,false,0,0,1);
            check(shared.action()==11&&shared.clip().equals(small.clip())&&shared.mode()==small.mode(),
                    "Fists consumes the small Seismic branch and playback policy without replacing super identity");
            check(!shared.upperBodyOnly(),"both support variants pose the complete body");
            // Native event47 is frame23 on A6A7 and25 on A831. Use the
            // installed source clock to verify the server gate, independently
            // of its tick formula, at fractional samples around that event.
            var shoulderClip=clips.get(selectedShoulder.clip());
            float sourceEvent=(supported?23:25)*20f/30f;
            for(int step=0;step<selectedShoulder.duration()*100;step++){
                float elapsed=step/100f;
                var sample=GuardianActionPlayback.sample(shared.mode(),shoulderClip,elapsed,selectedShoulder.duration(),false);
                check(NativeTitanDashAnimations.movementRecovery(bodyAction,elapsed,true)==(sample.time()>=sourceEvent),
                        "movement recovery follows the installed source phase clock");
                check(!NativeTitanDashAnimations.movementRecovery(bodyAction,elapsed,false),"no-input recovery retains authored pose");
            }
            var movement=new GuardianActionMovementPacket(accepted.instance(),accepted.start(),1,-1);
            check(movement.matches(accepted)&&movement.moving(),"movement belongs to exact accepted shoulder publication");
            check(!new GuardianActionMovementPacket(accepted.instance()+1,accepted.start(),1,0).matches(accepted),"stale movement identity rejected");
            check(!new GuardianActionMovementPacket(accepted.instance(),accepted.start()+1,1,0).matches(accepted),"stale phase start rejected");
            check(!new GuardianActionMovementPacket(accepted.instance(),accepted.start(),2,0).matches(accepted),"invalid movement axis rejected");
            check(!new GuardianActionMovementPacket(accepted.instance(),accepted.start(),0,0).moving(),"released input clears recovery request");
            var inputBuffer=io.netty.buffer.Unpooled.buffer();
            try{
                GuardianActionMovementPacket.STREAM_CODEC.encode(inputBuffer,movement);
                check(GuardianActionMovementPacket.STREAM_CODEC.decode(inputBuffer).equals(movement)&&!inputBuffer.isReadable(),"action movement wire round trip");
            }finally{inputBuffer.release();}
        }
        check(!GuardianActionDefinitions.supportedBody(11,GuardianActionPacket.NATIVE_HAMMER_STRIKE),
                "Solar shoulder is not a valid Fists body selection");
        check(!GuardianActionDefinitions.supportedBody(6,GuardianActionPacket.NATIVE_SEISMIC_UNSUPPORTED),
                "Seismic variant cannot replace an unrelated action");
        for(int action:new int[]{-1,0,8,23,41,50,51,GuardianActionPacket.MAX_ACTION+1,999})check(GuardianActionDefinitions.resolve(action,false,false,0,0,0)==null,"reserved/control action has no fallback jump: "+action);
        var arms=json(Files.readString(folder.getParent().resolve("guardian_fp_profiles.json"))).getAsJsonArray("profiles");
        for(int action:new int[]{25,40}){
            String source=action==25?"80A8A5A3":"80A8A5A4";
            var matches=arms.asList().stream().map(JsonElement::getAsJsonObject).filter(v->v.get("action").getAsInt()==action).toList();
            check(matches.size()==1&&matches.getFirst().get("source_clip").getAsString().equals(source)
                    &&clips.containsKey(matches.getFirst().get("clip").getAsString()),"Independent charged melee first-person bank and clip");
        }
        for(int action:new int[]{3,4}) {
            String expected=NativeSequenceAnimations.primaryClip(action==4?489583097L:489583096L,null);
            check(expected!=null,"barrier source binding exists");
            for(boolean sword:new boolean[]{false,true})check(GuardianActionDefinitions.resolve(action,sword,false,0,0,0).clip().equals(expected),"barrier consumes its bound native primary with either held item");
        }
        String[] directions={"forward","back","left","right"};
        int[] sourceKeys={0x52086F6E,0x55C7FD0C,0x478E8886,0xF8217445};
        float[][] vectors={{0,0,1},{0,0,-1},{90,0,1},{90,0,-1}};
        for(int i=0;i<directions.length;i++) {
            var expected=NativeSequenceAnimations.sourceAction(489583098L,sourceKeys[i]);
            check(expected!=null,"thruster source direction exists: "+directions[i]);
            var v=vectors[i];
            check(NativeSequenceAnimations.thrusterAction(v[0],v[1],v[2]).duration()==10
                    &&GuardianActionDefinitions.resolve(22,false,false,v[0],v[1],v[2]).clip().equals(expected.clip()),"native thruster body and duration relative to facing: "+directions[i]);
        }
        check(GuardianActionDefinitions.resolve(GuardianActionPacket.NATIVE_MARKSMAN_DODGE,false,false,0,0,0).castArms()
            &&GuardianActionDefinitions.castArms("chain_lightning_fp")&&!GuardianActionDefinitions.castArms("slide"),"held-gun arm policy retained");

        var valid=json("{\"length_ticks\":10,\"rig\":\"blockbench_local_v2\",\"tracks\":{\"rightArm.rotation\":[[0,0,0,0],[10,90,30,60]],\"rightArm.joint_rotation\":[[0,0,0,0],[10,90,30,60]]}}");
        for(String rig:new String[]{"blockbench_local_v3","legacy_typo",""}){var bad=valid.deepCopy();bad.addProperty("rig",rig);invalid(bad,"unsupported rig");}
        for(String key:new String[]{"hand.rotation","rightArm.rotaton","body.scale","body.position","body.rotation","head.bend","rightArm.rotation.extra"}) {
            var bad=valid.deepCopy();bad.getAsJsonObject("tracks").add(key,JsonParser.parseString("[[0,0,0,0]]"));invalid(bad,"unsupported track "+key);
        }
        for(String frames:new String[]{"[[-0.5,0,0,0]]","[[2,0,0,0],[1,0,0,0]]","[[1,0,0,0],[1,1,0,0]]","[[11,0,0,0]]","[[0,0,0]]","[]","[[0,\"0\",0,0]]","[[0,1e400,0,0]]"}) {
            var bad=valid.deepCopy();bad.getAsJsonObject("tracks").add("rightArm.rotation",JsonParser.parseString(frames));invalid(bad,"invalid keyframe "+frames);
        }
        for(float length:new float[]{0,-1,3.5f,GuardianMotionClips.MAX_LENGTH_TICKS+1}){var bad=valid.deepCopy();bad.addProperty("length_ticks",length);invalid(bad,"invalid length");}
        var maximum=valid.deepCopy();maximum.addProperty("length_ticks",GuardianMotionClips.MAX_LENGTH_TICKS);
        check(GuardianMotionClips.parse(maximum).length()==GuardianMotionClips.MAX_LENGTH_TICKS,"current decoder maximum remains valid for long source clips");
        var legacy=valid.deepCopy();legacy.remove("rig");invalid(legacy,"rigid joint on legacy rig");
        legacy.getAsJsonObject("tracks").remove("rightArm.joint_rotation");check(!GuardianMotionClips.parse(legacy).localRig(),"missing rig retains legacy model-space behavior");
        var badBlend=valid.deepCopy();badBlend.addProperty("blend_in_ticks",-1);invalid(badBlend,"negative blend");
        var empty=valid.deepCopy();empty.add("tracks",new JsonObject());invalid(empty,"empty animation");

        var parsed=GuardianMotionClips.parse(valid);
        near(parsed.sample("rightArm.rotation",2.5f)[0],14.0625f,"existing clips keep smoothstep between baked samples");
        var linearJson=valid.deepCopy();linearJson.addProperty("interpolation","linear");
        var linear=GuardianMotionClips.parse(linearJson);
        near(linear.sample("rightArm.rotation",2.5f)[0],22.5f,"linear imports preserve quarter-frame source motion");
        near(linear.sample("rightArm.rotation",7.5f)[0],67.5f,"linear imports preserve later source motion");
        near(linear.sample("rightArm.joint_rotation",2.5f)[1],7.5f,"rigid joint shares linear interpolation");
        var explicitSmooth=valid.deepCopy();explicitSmooth.addProperty("interpolation","smoothstep");
        near(GuardianMotionClips.parse(explicitSmooth).sample("rightArm.rotation",2.5f)[0],14.0625f,"explicit smoothstep agrees with authored default");
        for(String value:new String[]{"\"cubic\"","1","null","true","[]"}) {
            var bad=valid.deepCopy();bad.add("interpolation",JsonParser.parseString(value));invalid(bad,"invalid interpolation "+value);
        }
        var clip=new GuardianMotionClips.Clip(10,parsed.tracks(),true,2,3);
        near(clip.sample("rightArm.rotation",2.5f)[0],14.0625f,"existing Java clip constructors retain smoothstep");
        var once=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.ONCE,clip,5,20,false);
        near(once.time(),2.5f,"once scales authored time to action duration");
        var loop=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.LOOP,clip,25,200,false);
        near(loop.time(),5,"long hold loop uses clip time");near(loop.weight(),1,"long loop remains visible");
        near(GuardianActionPlayback.sample(GuardianActionPlayback.Mode.LOOP,clip,20,200,false).weight(),1,"loop boundary does not restart fade-in");
        near(GuardianActionPlayback.sample(GuardianActionPlayback.Mode.LOOP,clip,199,200,false).weight(),1f/3,"loop only fades at action end");
        var hold=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.HOLD,clip,50,90,false);
        near(hold.time(),10,"glide holds the actual terminal pose");near(hold.weight(),1,"glide does not fade at clip end");
        var fractional=json("{\"length_ticks\":11,\"rig\":\"blockbench_local_v2\",\"tracks\":{\"rightArm.rotation\":[[0,0,0,0],[10.5,90,30,60]]}}");
        var sourceClip=GuardianMotionClips.parse(fractional);
        near(GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,sourceClip,5,20,false).time(),2.625f,"native once scales to actual fractional source endpoint");
        near(GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_CLOCK,sourceClip,5,20,false).time(),5,"native request clock preserves original elapsed ticks");
        check(GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_CLOCK,sourceClip,10.5f,20,false).active(),"source clock includes actual last key");
        check(!GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_CLOCK,sourceClip,10.6f,20,false).active(),"source clock retires beyond actual last key before packet duration");
        for(String retired:List.of("fists_cast","fists_punch","fists_slam","fists_land","fists_idle"))
            check(!clips.containsKey(retired),"Retired invented Fists pose must not ship: "+retired);
        var sourceDefinition=new GuardianActionDefinitions.Definition(12,"actual_source",GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        var parent=new GuardianActionMotion(sourceDefinition,clip,100,40);
        var child=parent.withSource(sourceDefinition,clip,12.25f);
        near(child.elapsedTicks(115,0),15,"Source replacement preserves authority age");
        near(child.sample(115,0,false).time(),2.75f,"Second request has its own unscaled clip clock");
        check(!child.sample(123,0,false).active(),"Finite source finishes before authority episode");
        var held=parent.withSource(new GuardianActionDefinitions.Definition(12,"actual_source",GuardianActionPlayback.Mode.HOLD,true,false),clip,12.25f);
        near(held.sample(135,0,false).time(),10,"Held source clamps to endpoint without looping");
        check(held.sample(135,0,false).active()&&!held.sample(140,0,false).active(),"Held source obeys parent authority end");
        held.stop(135,true);check(!held.sample(135,0,false).active(),"Stop retires held source immediately");
        for(var mode:GuardianActionPlayback.Mode.values()) {
            check(!GuardianActionPlayback.sample(mode,clip,-.1f,20,false).active(),"future action preserves underlying pose");
            check(!GuardianActionPlayback.sample(mode,clip,20,20,false).active(),"finite action expires");
            check(!GuardianActionPlayback.sample(mode,clip,Float.NaN,20,true).active(),"nonfinite playback rejected");
            check(!GuardianActionPlayback.sample(mode,clip,1,0,true).active(),"zero duration cannot divide by zero");
        }

        // The production skin adapter and rigid-joint sampler consume exactly the same sample,
        // including a mirrored loop whose packet is 20 times longer than its authored clip.
        float r=(float)(Math.PI/180);
        for(boolean mirror:new boolean[]{false,true}) {
            String bone=mirror?"leftArm":"rightArm";float sign=mirror?-1:1;
            var skin=GuardianClipTransform.sample(clip,bone,TransformType.ROTATION,loop,Vec3f.ZERO,mirror);
            near(skin.getX(),45*r,"skin loop phase");near(skin.getY(),15*r*sign,"skin mirrored yaw");near(skin.getZ(),30*r*sign,"skin mirrored roll");
            var joint=GuardianActionPlayback.joint(clip,bone,loop,mirror);
            check(joint.equals(new Quaternionf().rotationZYX(30*r*sign,15*r*sign,45*r),.0001f),"joint shares skin phase/mirror/weight");
        }
        Vec3f incoming=new Vec3f(.2f,.3f,.4f);
        for(var type:TransformType.values())if(type!=TransformType.BEND) {
            var result=GuardianClipTransform.sample(clip,"body",type,loop,incoming,true);
            near(result.getX(),incoming.getX(),"global body x preserved");near(result.getY(),incoming.getY(),"global body y preserved");near(result.getZ(),incoming.getZ(),"global body z preserved");
        }
        var definition=GuardianActionDefinitions.resolve(36,false,false,0,0,0);
        var motion=new GuardianActionMotion(definition,clip,100,200);
        motion.stop(120,false);near(motion.sample(121,.5f,false).weight(),.5f,"shared cancellation fade midpoint");
        motion.stop(121,false);near(motion.sample(121,.5f,false).weight(),.5f,"duplicate stop does not restart fade");
        check(!motion.sample(123,0,false).active(),"shared cancellation terminates both render paths");
        var immediate=new GuardianActionMotion(definition,clip,100,200);immediate.stop(120,true);
        check(!immediate.sample(120,0,false).active(),"full-turn immediate stop cannot reverse fade");
        check(!new GuardianActionMotion(definition,null,100,200).sample(120,0,false).active(),"missing clip is inactive");
        check(motion.sample(121,Float.NaN,false).weight()==0,"nonfinite partial cannot poison cancellation weight");

        checkOwnedPacketReception();
        System.out.println("PASS GuardianActionPlaybackChecks: "+checks+" checks; "+clips.size()+" current bundled clips, "+mappedActions+" mapped actions, source family clocks, shared skin/joint sampling, cancellation and owned-identity reception");
    }
}
