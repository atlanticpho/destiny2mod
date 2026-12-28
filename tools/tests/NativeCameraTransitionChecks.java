import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;

/** Independent expected values execute the original x64 position-channel
 * functions, not a second Java implementation of the polynomial. */
public final class NativeCameraTransitionChecks {
    public static void main(String[] args)throws Exception {
        var root=JsonParser.parseString(Files.readString(Path.of(
            "tools/tests/fixtures/native_camera_position_transition.json"))).getAsJsonObject();
        if(!root.get("source_sha256").getAsString().equals("504eab2b1dc877414e98b01640622a89cc83b93e9f669e3ae9b596a637e6c75c"))
            throw new AssertionError("Wrong native camera image");
        var filter=new NativeThirdPersonCameraProfile.PositionTransition();int checks=0;
        for(var raw:root.getAsJsonArray("rows")){
            var row=raw.getAsJsonObject();var target=row.getAsJsonArray("target_source");
            var sample=new NativeThirdPersonCameraProfile.Sample(NativeSkillMetric.blocks(target.get(0).getAsDouble()),
                NativeSkillMetric.blocks(target.get(1).getAsDouble()),NativeSkillMetric.blocks(target.get(2).getAsDouble()),1,0,0,0);
            var actual=filter.step(sample,row.get("dt").getAsFloat(),row.get("changed").getAsBoolean(),row.get("seconds").getAsFloat());
            double[] values={actual.forward(),actual.left(),actual.up()};var expected=row.getAsJsonArray("expected_source");
            for(int i=0;i<3;i++){
                double error=Math.abs(NativeSkillMetric.sourceUnits(values[i])-expected.get(i).getAsDouble());
                if(error>2.e-5)throw new AssertionError("Native position mismatch frame="+row.get("frame")+" component="+i+" error="+error);
                checks++;
            }
            if(Math.abs(filter.remainingSeconds()-row.get("remaining").getAsDouble())>2.e-6)
                throw new AssertionError("Native remaining time differs at "+row.get("frame"));
            checks++;
        }
        filter.clear();var seed=new NativeThirdPersonCameraProfile.Sample(-1,.2,.3,1,0,0,0);
        var reset=filter.step(seed,0,true,.5f);
        if(Math.abs(reset.forward()+1)>1.e-6||filter.remainingSeconds()!=0)throw new AssertionError("Owner reset retained old transition");
        var rotation=new NativeThirdPersonCameraProfile.RotationTransition();
        var rotations=JsonParser.parseString(Files.readString(Path.of("tools/tests/fixtures/native_camera_rotation_transition.json"))).getAsJsonObject();
        for(var raw:rotations.getAsJsonArray("rows")){
            var row=raw.getAsJsonObject();var q=row.getAsJsonArray("target_quaternion");
            var sample=new NativeThirdPersonCameraProfile.Sample(0,0,0,q.get(0).getAsDouble(),q.get(1).getAsDouble(),q.get(2).getAsDouble(),q.get(3).getAsDouble());
            var actual=rotation.step(sample,row.get("dt").getAsFloat(),row.get("changed").getAsBoolean(),row.get("seconds").getAsFloat());
            double w=actual.orientationW(),x=actual.orientationX(),y=actual.orientationY(),z=actual.orientationZ();
            double[] basis={actual.directionForward(),actual.directionLeft(),actual.directionUp(),2*(x*z-w*y),2*(y*z+w*x),1-2*(x*x+y*y)};
            var expected=row.getAsJsonArray("expected_basis");
            for(int i=0;i<6;i++){
                if(Math.abs(basis[i]-expected.get(i).getAsDouble())>3.e-5)
                    throw new AssertionError("Native rotation mismatch frame="+row.get("frame")+" component="+i+" actual="+basis[i]+" expected="+expected.get(i));
                checks++;
            }
            if(Math.abs(rotation.remainingSeconds()-row.get("remaining").getAsDouble())>2.e-6)throw new AssertionError("Native angular remaining time differs at "+row.get("frame"));
            checks++;
        }
        System.out.println((checks+1)+" checks passed against native x64: interruption, moving target, zero duration, acceleration limit and owner reset");
    }
}
