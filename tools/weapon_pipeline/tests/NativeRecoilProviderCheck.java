import com.google.gson.*;
import java.nio.file.*;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.NativeRecoilProvider;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.SourceRecoil;

public final class NativeRecoilProviderCheck {
    public static void main(String[] args)throws Exception {
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        if(!root.get("image_sha256").getAsString().equals("05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c"))throw new AssertionError("Image identity");
        int cases=0;double maximum=0;
        for(var entry:root.getAsJsonArray("cases")){
            var row=entry.getAsJsonObject();
            float actual=new NativeRecoilProvider(row.getAsJsonObject("expression")).evaluate(row.get("previous").getAsFloat());
            float expected=row.get("expected").getAsFloat();double error=Math.abs(actual-expected);maximum=Math.max(maximum,error);
            if(!Float.isFinite(actual)||error>1e-6)throw new AssertionError(row+" actual="+actual);cases++;
        }
        var spec=new SourceRecoil.MotionSpec();spec.selection="mc_ads_grounded_crouch_v1";
        for(float ads:new float[]{0,.5f,.50001f,1})for(boolean ground:new boolean[]{false,true})for(boolean crouch:new boolean[]{false,true}){
            int expected=(ads>.5f?2:0)+(ground&&crouch?1:0);
            if(spec.branch(ads,ground,crouch)!=expected)throw new AssertionError("MC branch input");cases++;
        }
        var invalid=JsonParser.parseString("{\"op\":\"input\",\"hash\":\"unbound\"}").getAsJsonObject();
        try{new NativeRecoilProvider(invalid);throw new AssertionError("Unbound input accepted");}catch(IllegalArgumentException expected){cases++;}
        System.out.println("PASS "+cases+" checks, native provider max error="+maximum);
    }
}
