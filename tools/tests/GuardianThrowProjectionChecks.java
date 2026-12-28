import com.atlanticpho.destiny2mod.client.render.NativeGunFov;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov;
import com.google.gson.*;
import java.nio.file.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Actual pre/post camera evidence and unchanged ordinary gun/world lens controls. */
public final class GuardianThrowProjectionChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(double value,double expected,double tolerance,String message){check(Math.abs(value-expected)<=tolerance,message+": "+value+" != "+expected);}
    private static Vector3f ndc(float[] camera,double fov){
        var p=new Matrix4f().perspective((float)Math.toRadians(fov),16f/9f,.05f,192);
        var clip=new Vector4f(camera[0],camera[1],camera[2],camera[3]).mul(p);
        return new Vector3f(clip.x/clip.w,clip.y/clip.w,clip.z/clip.w);
    }
    public static void main(String[] args)throws Exception {
        var json=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var nativeHand=new Gson().fromJson(json.get("native_hand_fov"),NativeHandFov.class);nativeHand.prepareFocus();
        double hip=nativeHand.resolve(70,0),ads=nativeHand.resolve(70,1);
        near(hip,48.211,0.001,"existing ordinary gun hip lens remains");
        near(ads,29.3949576,0.001,"existing ordinary gun ADS lens remains");
        near(NativeGunFov.magnify(70,1.2,1),60.527660,0.001,"world ADS magnification remains independent");
        // Frozen pre-fix actual-render receipt, not a synthetic guessed shoulder.
        var before=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
        var samples=before.getAsJsonArray("captures");boolean found=false;
        for(var sample:samples){var row=sample.getAsJsonObject();
            if(!row.get("label").getAsString().equals("gun-ads-armor")||row.get("target_elapsed").getAsInt()!=6)continue;
            found=true;var geometry=row.getAsJsonObject("geometry");
            check(geometry.get("inside_vertices").getAsInt()==0,"actual pre-fix armor was fully out of view");
            var point=geometry.getAsJsonObject("actual_hand_socket").getAsJsonArray("camera");
            float[] camera=new float[4];for(int i=0;i<4;i++)camera[i]=point.get(i).getAsFloat();
            var cropped=ndc(camera,ads);var own=ndc(camera,70);
            check(cropped.x < -1,"actual observed hand is cropped by hidden gun ADS lens");
            check(own.x>-1&&own.x<1&&own.y>-1&&own.y<1,"same actual coordinate remains inside incoming skill lens");
            near(cropped.x,-1.7489078,.001,"captured crop is reproduced without changing coordinates");
            near(own.x,-.6551417,.001,"incoming lens does not need model translation or 180 degree rotation");
        }
        check(found,"frozen actual ADS armor frame exists");
        var after=JsonParser.parseString(Files.readString(Path.of(args[2]))).getAsJsonObject();
        check(after.get("passed").getAsBoolean(),"actual post-fix six-cast fixture completed");
        var afterCaptures=after.getAsJsonArray("captures");
        check(afterCaptures.size()==30,"actual post-fix six cases each retain five captures");
        int restored=0,skill=0;boolean visibleAdsArmor=false;
        for(var sample:afterCaptures){var row=sample.getAsJsonObject();
            var label=row.get("label").getAsString();var elapsed=row.get("elapsed").getAsFloat();
            boolean gun=label.startsWith("gun-"),aimed=label.startsWith("gun-ads");
            double hand=row.get("hand_fov").getAsDouble();
            var original=java.util.stream.StreamSupport.stream(samples.spliterator(),false)
                .map(JsonElement::getAsJsonObject)
                .filter(c->c.get("label").getAsString().equals(label)
                    &&c.get("target_elapsed").getAsInt()==row.get("target_elapsed").getAsInt()).findFirst().orElseThrow();
            near(row.get("world_fov").getAsDouble(),original.get("world_fov").getAsDouble(),.001,
                "actual pre/post world ADS is unchanged "+label+"/"+elapsed);
            if(aimed)near(row.get("world_fov").getAsDouble(),NativeGunFov.magnify(68.42499732971191,1.2,1),.001,
                "actual world ADS magnifies the inherited movement-adjusted world FOV");
            if(row.get("target_elapsed").getAsInt()==24){
                restored++;check(!NativeGunFov.pulseThrowOwnsHandPass(6,elapsed),"actual ordinary hand frame is outside takeover");
                near(hand,gun?(aimed?ads:hip):70,.001,"actual ordinary lens restored "+label);
                continue;
            }
            skill++;check(NativeGunFov.pulseThrowOwnsHandPass(6,elapsed),"actual skill frame owns the hand pass");
            near(hand,70,.001,"actual takeover uses incoming hand projection "+label+"/"+elapsed);
            var geometry=row.getAsJsonObject("geometry");
            var socket=geometry.getAsJsonObject("actual_hand_socket");
            var point=socket.getAsJsonArray("camera");float[] camera=new float[4];
            for(int i=0;i<4;i++)camera[i]=point.get(i).getAsFloat();
            var actual=ndc(camera,hand);var recorded=socket.getAsJsonArray("ndc");
            near(actual.x,recorded.get(0).getAsDouble(),.0001,"actual hand X agrees with captured projection");
            near(actual.y,recorded.get(1).getAsDouble(),.0001,"actual hand Y agrees with captured projection");
            if(label.equals("gun-ads-armor")&&row.get("target_elapsed").getAsInt()==6){
                visibleAdsArmor=true;
                check(geometry.get("inside_vertices").getAsInt()>600,"actual ADS armor now has substantial visible geometry");
                check(socket.get("inside").getAsBoolean(),"actual ADS armor hand socket is inside viewport");
            }
        }
        check(restored==6&&skill==24&&visibleAdsArmor,"all six ordinary and twenty-four skill actual frames checked");
        System.out.println("PASS GuardianThrowProjectionChecks: "+checks+" checks; actual pre/post projection, unchanged gun/world lens controls; no native-animation claim");
    }
}
