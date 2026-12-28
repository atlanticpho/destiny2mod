import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Independent original 51AD70/DC9D80/auxiliary/retarget finite comparison. */
public final class GoldenCurrentFullChainCheck {
    public static void main(String[] args)throws Exception {
        var source=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        boolean independent=args.length==2;
        var rigOracle=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonArray("cases");
        var finalOracle=independent?rigOracle:JsonParser.parseString(Files.readString(Path.of(args[2]))).getAsJsonObject().getAsJsonArray("cases");
        var controls=new NativeHunterGoldenBodyControls(source);var auxiliary=NativeCurrentBodyAuxiliary.fromJson(controls.schema());
        var mapper=new NativeCurrentBodyRetarget(controls.schema(),controls.weaponParent(),controls.locator());
        double position=0,rotation=0,localPosition=0,localRotation=0;int count=0;
        for(int index=0;index<rigOracle.size();index++){
            double casePosition=0,caseRotation=0,caseLocalPosition=0,caseLocalRotation=0;String localKey="";
            var input=rigOracle.get(index).getAsJsonObject();var original=finalOracle.get(index).getAsJsonObject();
            var dir=input.getAsJsonArray("direction");float[] direction=new float[4];for(int k=0;k<4;k++)direction[k]=dir.get(k).getAsFloat();
            var sample=controls.sample(input.get("bank").getAsInt(),independent?input.get("elapsed_ticks").getAsFloat():input.get("frame").getAsFloat()/1.5f,input.get(independent?"ADS_phase":"ads_phase").getAsFloat(),
                input.get(independent?"ADS_weight":"ads_weight").getAsFloat(),input.get("yaw").getAsFloat(),input.get("pitch").getAsFloat(),
                input.has("sprint_coordinate")&&!input.get("sprint_coordinate").isJsonNull()?input.get("sprint_coordinate").getAsFloat():Float.NaN);
            if(independent&&!input.get("action").getAsString().isEmpty())sample=controls.action(sample,input.get("action").getAsString(),input.get("action_time").getAsFloat(),input.get("action_weight").getAsFloat());
            var primary=controls.rig().evaluate(sample.controls(),direction,direction);
            var actual=auxiliary.evaluate(primary,controls.weaponParent());var expected=original.getAsJsonArray("completed");
            for(int bone=0;bone<actual.length;bone++){
                var target=expected.get(bone).getAsJsonArray();double dot=0,aa=0,bb=0;
                for(int k=0;k<4;k++){double b=target.get(k).getAsDouble();dot+=actual[bone][k]*b;aa+=actual[bone][k]*actual[bone][k];bb+=b*b;}
                caseRotation=Math.max(caseRotation,Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(dot)/Math.sqrt(aa*bb),0,1))));
                for(int k=4;k<7;k++)casePosition=Math.max(casePosition,Math.abs(actual[bone][k]-target.get(k).getAsDouble()));
            }
            var channels=mapper.map(actual,true);var expectedChannels=original.getAsJsonObject("tracks");
            if(!channels.keySet().equals(expectedChannels.keySet()))throw new AssertionError("Missing original final channels");
            for(var channel:channels.entrySet()){
                double[] target=new double[3];for(int k=0;k<3;k++)target[k]=expectedChannels.getAsJsonArray(channel.getKey()).get(k).getAsDouble();
                double[] value={channel.getValue()[0],channel.getValue()[1],channel.getValue()[2]};
                if(channel.getKey().contains("rotation"))caseLocalRotation=Math.max(caseLocalRotation,angle(quaternion(value),quaternion(target)));
                else if(channel.getKey().endsWith(".bend"))caseLocalRotation=Math.max(caseLocalRotation,vectorAngle(bend(value),bend(target)));
                else for(int k=0;k<3;k++){double difference=Math.abs(value[k]-target[k]);if(difference>caseLocalPosition){caseLocalPosition=difference;localKey=channel.getKey();}}
            }
            position=Math.max(position,casePosition);rotation=Math.max(rotation,caseRotation);localPosition=Math.max(localPosition,caseLocalPosition);localRotation=Math.max(localRotation,caseLocalRotation);
            System.out.println("CASE "+(index+1)+" bank="+sample.bank()+" sourcePosition="+casePosition+" sourceRotation="+caseRotation+" localPosition="+caseLocalPosition+" key="+localKey+" localRotation="+caseLocalRotation);
            count++;
        }
        boolean passed=position<=.001&&rotation<=.05&&localPosition<=.02&&localRotation<=.05;
        System.out.println("{\"cases\":"+count+",\"bones\":72,\"channels\":27,\"max_source_position\":"+position+",\"max_source_rotation_degrees\":"+rotation+
            ",\"max_MC_position_pixels\":"+localPosition+",\"max_MC_rotation_degrees\":"+localRotation+",\"passed\":"+passed+"}");
        if(!passed)throw new AssertionError("Golden full original source chain differs");
    }
    private static double[] quaternion(double[] degrees){
        double x=Math.toRadians(degrees[0])*.5,y=Math.toRadians(degrees[1])*.5,z=Math.toRadians(degrees[2])*.5;
        double sx=Math.sin(x),cx=Math.cos(x),sy=Math.sin(y),cy=Math.cos(y),sz=Math.sin(z),cz=Math.cos(z);
        return new double[]{sx*cy*cz-cx*sy*sz,cx*sy*cz+sx*cy*sz,cx*cy*sz-sx*sy*cz,cx*cy*cz+sx*sy*sz};
    }
    private static double[] bend(double[] degrees){double p=Math.toRadians(degrees[0]),b=Math.toRadians(degrees[1]);return new double[]{Math.sin(p)*Math.sin(b),Math.cos(b),Math.cos(p)*Math.sin(b)};}
    private static double angle(double[] a,double[] b){double dot=0;for(int i=0;i<4;i++)dot+=a[i]*b[i];return Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(dot),0,1)));}
    private static double vectorAngle(double[] a,double[] b){double dot=0;for(int i=0;i<3;i++)dot+=a[i]*b[i];return Math.toDegrees(Math.acos(Math.clamp(dot,-1,1)));}
}
