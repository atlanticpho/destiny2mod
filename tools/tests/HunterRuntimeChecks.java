import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.ability.HunterActionTimeline;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.HunterFirstPersonPose;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.*;
import dev.kosmx.playerAnim.core.util.Vec3f;
import com.google.gson.JsonParser;
import java.nio.file.*;
import java.util.*;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Offline only: no game bootstrap, world, window, or renderer. */
public final class HunterRuntimeChecks {
    private static int checks;
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        for(boolean gambler:new boolean[]{false,true})for(int yaw:new int[]{0,90,180,-90,37}){
            double r=Math.toRadians(yaw);
            double[][] local={{1,0},{-1,0},{0,1},{0,-1}};String[] names={"forward","back","left","right"};
            for(int i=0;i<4;i++){
                double f=local[i][0],l=local[i][1],x=-Math.sin(r)*f+Math.cos(r)*l,z=Math.cos(r)*f+Math.sin(r)*l;
                check(HunterActionRules.worldDodgeClip(gambler,yaw,x,z).equals((gambler?"gambler_dodge_":"marksman_dodge_")+names[i]),"local direction, yaw="+yaw);
            }
            int n=HunterActionRules.dodgeDuration(gambler);double distance=0;
            for(int t=0;t<=n;t++){double speed=HunterActionRules.dodgeSpeed(t,n);check(Double.isFinite(speed)&&speed>=0,"dodge impulse");distance+=speed;}
            check(distance>4&&distance<4.2,"bounded dodge distance");
        }
        check(HunterActionRules.maxAirJumps(0)==1&&HunterActionRules.maxAirJumps(1)==1&&HunterActionRules.maxAirJumps(2)==2,"base jump + one/two air charges");
        check(HunterActionRules.blinkHidden(6)&&HunterActionRules.blinkHidden(10.9f)&&!HunterActionRules.blinkHidden(5.9f)&&!HunterActionRules.blinkHidden(11),"TP Blink visibility interval");
        check(HunterActionRules.BLINK_FP_TICKS>HunterActionRules.BLINK_TICKS,"FP recovery survives TP clip completion");
        check(HunterActionRules.blinkLens(5)==0&&HunterActionRules.blinkLens(11)>0&&HunterActionRules.blinkLens(17)==0,"bounded lens recovery");
        check(HunterActionRules.freshHold(25,10)&&!HunterActionRules.freshHold(26,10)&&!HunterActionRules.freshHold(9,10),"guard release/timeout/clock reset");
        for(int action:new int[]{29,ARC_STAFF_SWEEP_REVERSE,30,ARC_STAFF_AIR_SLAM}){
            int hit=HunterActionRules.strikeTick(action);check(hit>0&&hit<(action==29||action==ARC_STAFF_SWEEP_REVERSE?18:24),"strike inside clip");
        }
        var throwing=new HunterActionTimeline(100,20,8);int releases=0;
        for(int t=100;t<=124;t++)if(throwing.advance(t).release())releases++;
        check(releases==1&&throwing.advance(130).ended(),"exactly one skip release + terminal recovery");
        var interrupted=new HunterActionTimeline(100,20,8);interrupted.advance(105);interrupted.cancel();
        check(!interrupted.advance(108).release()&&interrupted.advance(108).ended(),"cancel before release cannot throw");
        var delayed=new HunterActionTimeline(100,14,6);delayed.advance(102);
        check(delayed.advance(108).release()&&!delayed.advance(109).release(),"delayed tick emits once");
        check(!new HunterActionTimeline(100,14,6).advance(115).release(),"expired action cannot teleport late");
        check(new HunterActionTimeline(100,14,6).advance(99).ended(),"world clock rollback cancels");
        Map<String,Integer> clips=new LinkedHashMap<>();
        for(String direction:List.of("forward","back","left","right")){clips.put("gambler_dodge_"+direction,HunterActionRules.GAMBLER_TICKS);clips.put("marksman_dodge_"+direction,HunterActionRules.MARKSMAN_TICKS);}
        clips.put("hunter_jump",HunterActionRules.JUMP_TICKS);clips.put("hunter_blink",HunterActionRules.BLINK_TICKS);clips.put("hunter_blink_fp",HunterActionRules.BLINK_TICKS);clips.put("skip_throw",HunterActionRules.SKIP_TICKS);
        for(var entry:clips.entrySet()){
            var root=JsonParser.parseString(Files.readString(Path.of(args[0],entry.getKey()+".json"))).getAsJsonObject();
            var clip=GuardianMotionClips.parse(root);
            check(clip.length()==entry.getValue(),"artist/runtime duration "+entry.getKey());
            check(HunterActionRules.castArms(entry.getKey()),"BB arms override held gun "+entry.getKey());
            check(clip.weight(clip.length()-.01f,clip.length())==1,"continuous Euler must not fade back "+entry.getKey());
            check(clip.sample("leftArm.rotation",clip.length()/2f)!=null,"left arm track "+entry.getKey());
            for(String track:clip.tracks().keySet())for(float t=0;t<=clip.length();t+=.25f){
                float[] v=clip.sample(track,t);
                check(v!=null&&Float.isFinite(v[0])&&Float.isFinite(v[1])&&Float.isFinite(v[2]),"finite sample "+entry.getKey()+"/"+track+"@"+t);
            }
            if(entry.getKey().equals("skip_throw")||entry.getKey().equals("hunter_blink_fp")){
                float t=entry.getKey().equals("skip_throw")?8:1.5f;
                var fp=HunterFirstPersonPose.sample(clip,t);
                check(fp!=null,"FP reads authored arm + elbow "+entry.getKey());
                float[] p=clip.sample("leftArm.position",t),r=clip.sample("leftArm.rotation",t),j=clip.sample("leftArm.joint_rotation",t);
                float unit=(float)(Math.PI/180);
                check(Math.abs(fp.x()-(-.48f+p[0]/16))<1e-6&&Math.abs(fp.y()-(-.30f-p[1]/16))<1e-6&&Math.abs(fp.z()-(-.40f-p[2]/16))<1e-6,"FP local shoulder projection");
                check(fp.rotation().equals(new org.joml.Quaternionf().rotationZYX(r[2]*unit,r[1]*unit,r[0]*unit),1e-6f),"FP upper arm samples exact tick");
                check(fp.elbow().equals(new org.joml.Quaternionf().rotationZYX(j[2]*unit,j[1]*unit,j[0]*unit),1e-6f),"FP elbow samples exact tick");
                var edited=new HashMap<>(clip.tracks());edited.put("leftArm.position",List.of(new GuardianMotionClips.Frame(0,16,0,0)));
                var moved=HunterFirstPersonPose.sample(new GuardianMotionClips.Clip(clip.length(),edited,true),t);
                check(Math.abs(moved.x()-.52f)<1e-6,"BB edit reaches FP camera position");
            }
        }
        check(HunterFirstPersonPose.sample(null,8)==null,"missing FP clip allows frame-table fallback");
        for(int action:new int[]{GAMBLER_DODGE,MARKSMAN_DODGE,HUNTER_JUMP,HUNTER_BLINK,SKIP_THROW,27,28,29,30,ARC_STAFF_GUARD,ARC_STAFF_AIR_SLAM,ARC_STAFF_SWEEP_REVERSE})check(HunterActionRules.immediateStop(action),"hunter immediate end "+action);
        for(int action:new int[]{2,24,31,32,33,35,36,37,38,39,40})check(!HunterActionRules.immediateStop(action),"other action end unchanged "+action);
        for(int sign:new int[]{-1,1}){
            var layer=new ModifierLayer<IAnimation>();int[] samples={0};
            layer.setAnimation(new IAnimation(){
                public boolean isActive(){return true;}
                public void setupAnim(float partial){}
                public Vec3f get3DTransform(String bone,TransformType type,float partial,Vec3f incoming){samples[0]++;return new Vec3f(sign*(float)(2*Math.PI),0,0);}
            });
            check(Math.abs(layer.get3DTransform("torso",TransformType.ROTATION,0,new Vec3f(0,0,0)).getX())>6,"full-turn end pose installed");
            int before=samples[0];GuardianLocomotionAnimation.finishLayer(layer,true);
            for(int t=0;t<4;t++){
                layer.tick();Vec3f v=layer.get3DTransform("torso",TransformType.ROTATION,.5f,new Vec3f(0,0,0));
                check(!layer.isActive()&&v.getX()==0&&v.getY()==0&&v.getZ()==0&&samples[0]==before,"no reverse fade/resample after "+sign+"360 end, t="+t);
            }
        }
        System.out.println("PASS HunterRuntimeChecks: "+checks+" checks; remaining non-Staff artist clips; no Minecraft launch");
    }
}
