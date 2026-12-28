import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.*;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.nio.file.*;

/** Actual action/armor sampling boundaries, including a nonzero masked leg counterexample. */
public final class GuardianActionCompositionChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(float value,float expected,String message){check(Math.abs(value-expected)<.0001f,message+": "+value+" != "+expected);}
    private static void vector(Vec3f value,Vec3f expected,String message){near(value.getX(),expected.getX(),message+" x");near(value.getY(),expected.getY(),message+" y");near(value.getZ(),expected.getZ(),message+" z");}
    public static void main(String[] args)throws Exception {
        var folder=Path.of(args[0]);
        var pulseJson=JsonParser.parseString(Files.readString(folder.resolve("pulse_throw.json"))).getAsJsonObject();
        var pulse=GuardianMotionClips.parse(pulseJson);
        var barricade=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(folder.resolve("barricade.json"))).getAsJsonObject());
        var upper=GuardianActionDefinitions.resolve(6,false,false,0,0,0);
        var full=GuardianActionDefinitions.resolve(3,false,false,0,0,0);
        check(upper.upperBodyOnly()&&!full.upperBodyOnly(),"only reviewed pulse throw uses upper-body composition");
        check(!new GuardianActionDefinitions.Definition(9,"pulse_throw",GuardianActionPlayback.Mode.ONCE,true,false).upperBodyOnly(),"clip name alone cannot acquire mask");
        check(!new GuardianActionDefinitions.Definition(6,"basic_melee",GuardianActionPlayback.Mode.ONCE,true,false).upperBodyOnly(),"numeric action alone cannot acquire mask");
        var input=new Vec3f(.41f,12.2f,4f);
        for(float time:new float[]{0,1,6,12,24,25.5f,26}) {
            var sample=GuardianActionPlayback.sample(upper.mode(),pulse,time,26,false);
            for(String bone:new String[]{"leftLeg","rightLeg","body"}) {
                for(var type:TransformType.values()) {
                    check(GuardianActionComposition.sample(upper,pulse,bone,type,sample,input,true)==input,"masked skin preserves exact lower input "+bone+type+time);
                }
                check(GuardianActionPlayback.joint(upper,pulse,bone,sample)==null,"masked armor cannot replace lower joint "+bone+time);
            }
            for(String bone:new String[]{"head","torso","leftArm","rightArm"}) {
                check(!GuardianActionComposition.gaitBone(upper,bone),"gait cannot add upper motion during throw "+bone);
                var pivot=new Vec3f(bone.equals("leftArm")?5:0,5.2f,1.4f);
                var position=GuardianActionComposition.sample(upper,pulse,bone,TransformType.POSITION,sample,pivot,true);
                var values=pulse.sample(bone+".position",sample.time());
                float weight=sample.active()?sample.weight():0;
                vector(position,new Vec3f(pivot.getX()+(values==null?0:values[0]*weight),pivot.getY()+(values==null?0:values[1]*weight),pivot.getZ()+(values==null?0:values[2]*weight)),"preserve actual crouch pivot "+bone+time);
            }
            var lean=new Vec3f(.5f,0,0);
            var standing=GuardianActionComposition.sample(upper,pulse,"torso",TransformType.ROTATION,sample,lean,false);
            var crouching=GuardianActionComposition.sample(upper,pulse,"torso",TransformType.ROTATION,sample,lean,true);
            near(crouching.getX(),standing.getX()+.5f*sample.weight(),"crouch inclination survives blend "+time);
        }
        check(GuardianActionComposition.gaitBone(upper,"leftLeg")&&GuardianActionComposition.gaitBone(upper,"rightLeg"),"walking/airborne lower gait remains available");
        var active=new GuardianActionPlayback.Sample(8,1,true);
        check(GuardianActionPlayback.joint(pulse,"leftLeg",active,false)!=null,"counterexample has actual keyed armor leg joint");
        check(GuardianActionPlayback.joint(upper,pulse,"leftArm",active)!=null,"cast arm exact armor joint remains active");
        // A mask must still work when the authored leg has motion, not just prune zero tracks.
        pulseJson.getAsJsonObject("tracks").add("leftLeg.rotation",JsonParser.parseString("[[0,90,25,12],[26,90,25,12]]"));
        pulseJson.getAsJsonObject("tracks").add("leftLeg.joint_rotation",JsonParser.parseString("[[0,50,10,5],[26,50,10,5]]"));
        var movingLeg=GuardianMotionClips.parse(pulseJson);
        check(GuardianClipTransform.sample(movingLeg,"leftLeg",TransformType.ROTATION,active,input).getX()!=input.getX(),"raw counterexample really changes skin leg");
        check(GuardianActionComposition.sample(upper,movingLeg,"leftLeg",TransformType.ROTATION,active,input,false)==input,"explicit mask protects a nonzero authored leg");
        check(GuardianActionPlayback.joint(upper,movingLeg,"leftLeg",active)==null,"same explicit mask protects nonzero armor hinge");
        for(String bone:new String[]{"body","torso","head","leftArm","rightArm","leftLeg","rightLeg"})for(var type:TransformType.values()) {
            vector(GuardianActionComposition.sample(full,barricade,bone,type,active,input,true),GuardianClipTransform.sample(barricade,bone,type,active,input,false),"full-body barricade unchanged "+bone+type);
        }
        check(GuardianActionPlayback.joint(full,barricade,"leftLeg",active)!=null,"full-body barricade retains armor knee");
        check(GuardianActionComposition.sample(full,barricade,"leftLeg",TransformType.ROTATION,active,input,true)!=input,"positive full-body clip still owns legs");
        System.out.println("PASS GuardianActionCompositionChecks: "+checks+" checks; actual pulse mask, crouch pivots, skin/armor lower boundary, full-body positive control");
    }
}
