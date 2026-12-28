import com.atlanticpho.destiny2mod.armor.SlideRules;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.GuardianGaitPose;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianClipTransform;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import com.google.gson.*;
import java.nio.file.*;

/** Run outside Minecraft; exercises shared tuning and real authored clip parsing/sampling. */
public final class GuardianMovementChecks {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args) throws Exception {
        check(SlideRules.mayStart(100,0,98,.15,true,false),"Valid sprint entry rejected");
        check(!SlideRules.mayStart(100,90,98,.15,true,false),"Cooldown bypass");
        check(!SlideRules.mayStart(100,0,96,.15,true,false),"Stale sprint accepted");
        check(!SlideRules.mayStart(100,0,101,.15,true,false),"Future sprint accepted");
        check(!SlideRules.mayStart(100,0,98,.059,true,false),"Below-threshold slide accepted");
        check(SlideRules.mayStart(100,0,98,.06,true,false),"Lower-speed sprint entry rejected");
        check(!SlideRules.mayStart(100,0,98,Double.NaN,true,false),"NaN entry accepted");
        check(!SlideRules.mayStart(100,0,98,.15,false,false),"Ineligible environment accepted");
        check(!SlideRules.mayStart(100,0,98,.15,true,true),"Repeated request restarted active slide");
        double previous=1,total=0;
        for(int t=0;t<SlideRules.DURATION;t++){double speed=SlideRules.speed(t);check(speed<=previous&&speed>=0,"Invalid deceleration");previous=speed;total+=speed;}
        check(total>12&&total<13,"Unexpected nominal slide distance");
        check(Math.abs(SlideRules.speed(-5)-.68)<1e-8&&SlideRules.speed(SlideRules.DURATION-1)==0&&SlideRules.speed(999)==0,"Slide must stop at completion");
        Path folder=Path.of(args[0]);
        for(String name:new String[]{"air_jump","slide"}) {
            var root=JsonParser.parseString(Files.readString(folder.resolve(name+".json"))).getAsJsonObject();
            var clip=GuardianMotionClips.parse(root);
            check(clip.length()==(name.equals("slide")?SlideRules.DURATION:16),"Clip and mechanics duration mismatch");
            check(clip.tracks().containsKey("leftLeg.bend")&&clip.tracks().containsKey("rightLeg.bend"),"Missing knee animation");
            for(float t=0;t<=clip.length();t+=.25f) {
                var incoming=new Vec3f(.1f,.2f,.3f);
                for(var type:new TransformType[]{TransformType.POSITION,TransformType.ROTATION,TransformType.SCALE})
                    check(GuardianClipTransform.sample(clip,"body",type,t,clip.length(),incoming)==incoming,"Clip changed world-space player root");
            }
            if(name.equals("slide")) {
                var torso=GuardianClipTransform.sample(clip,"torso",TransformType.POSITION,6,18,Vec3f.ZERO);
                check(Math.abs(torso.getY()-10.4f)<.001,"Slide torso pixel offset missing");
                var leg=GuardianClipTransform.sample(clip,"leftLeg",TransformType.POSITION,6,18,new Vec3f(1.9f,12,0));
                check(Math.abs(leg.getY()-21.5f)<.001,"Slide hip detached from seated torso");
                check(GuardianClipTransform.sample(clip,"torso",TransformType.POSITION,0,18,Vec3f.ZERO).getY()==0,"Slide entry snapped");
                check(GuardianClipTransform.sample(clip,"torso",TransformType.POSITION,18,18,Vec3f.ZERO).getY()==0,"Slide exit snapped");
            }
            for(var entry:clip.tracks().entrySet()) {
                var frames=entry.getValue();
                float[] first=clip.sample(entry.getKey(),-1),last=clip.sample(entry.getKey(),100);
                check(first[0]==frames.getFirst().x()&&last[0]==frames.getLast().x(),"Endpoint interpolation failed");
                for(float time=0;time<=clip.length();time+=.25f)for(float v:clip.sample(entry.getKey(),time))check(Float.isFinite(v),"Nonfinite sampled animation");
            }
            check(clip.sample("unknown.rotation",4)==null,"Unkeyed parts should preserve underlying animation");
            var unsafe=root.deepCopy();
            unsafe.getAsJsonObject("tracks").add("body.position",JsonParser.parseString("[[0,0,16,0]]"));
            boolean rootRejected=false;try{GuardianMotionClips.parse(unsafe);}catch(IllegalArgumentException expected){rootRejected=true;}
            check(rootRejected,"World-space body pixel regression accepted");
            root.getAsJsonObject("tracks").add("broken.rotation",JsonParser.parseString("[[2,0,0,0],[1,0,0,0]]"));
            boolean rejected=false;try{GuardianMotionClips.parse(root);}catch(IllegalArgumentException expected){rejected=true;}
            check(rejected,"Unsorted timeline accepted");
        }
        float pi=(float)Math.PI;
        check(GuardianGaitPose.knee(pi,1,0,0)>.3f,"Walking has no knee flexion");
        check(GuardianGaitPose.knee(pi,1,1,0)>GuardianGaitPose.knee(pi,1,0,0),"Sprint does not deepen flexion");
        check(GuardianGaitPose.knee(0,1,0,0)==0,"Support leg should extend");
        check(GuardianGaitPose.knee(0,0,0,1)>.6f,"Standing jump has no knee tuck");
        check(GuardianGaitPose.elbow(0,1,1,0)<-.5f,"Sprint elbows do not bend forward");
        check(GuardianGaitPose.knee(pi,0,0,0)==0&&GuardianGaitPose.elbow(0,0,0,0)==0,"Idle retains a bent pose");
        System.out.println("PASS: slide rules, real clip timelines/root-space safety, walk/run/jump joint poses");
    }
}
