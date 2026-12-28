import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.NativeVertexDeformation;

/** Development-only numerical check of the production operator against current
 * source VS samples. No Minecraft/gameplay input is fabricated in production. */
public final class NativeColourClampCurrentCheck {
    static int checks;
    static void require(boolean value,String label){if(!value)throw new AssertionError(label);checks++;}
    public static void main(String[] args)throws Exception{
        var gson=new Gson();var fixture=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var profile=gson.fromJson(fixture.get("profile"),NativeVertexDeformation.class);
        String key=fixture.get("input_key").getAsString();
        profile.validate(Set.of(key),profile.meshes.keySet());
        try{profile.validate(Set.of(),profile.meshes.keySet());throw new AssertionError("unbound input accepted");}
        catch(IllegalArgumentException expected){checks++;}
        for(var entry:profile.meshes.entrySet()){
            String bone=entry.getKey();var mesh=entry.getValue();float[] source=new float[mesh.positions.length*8];
            for(int i=0;i<mesh.positions.length;i++){System.arraycopy(mesh.positions[i],0,source,i*8,3);for(int j=3;j<8;j++)source[i*8+j]=j*.1f;}
            float[] unchanged=source.clone();
            for(var sample:fixture.getAsJsonArray("samples")){
                var row=sample.getAsJsonObject();float input=row.get("input").getAsFloat();
                var actual=profile.apply(bone,source,Map.of(key,new float[]{input,input,input,input}));
                var expected=gson.fromJson(row.getAsJsonObject("positions").get(bone),float[][].class);
                for(int i=0;i<mesh.positions.length;i++)for(int k=0;k<8;k++)require(Math.abs(actual[i*8+k]-(k<3?expected[i][k]:source[i*8+k]))<.00001f,"current VS/production vertex or attribute mismatch");
                require(Arrays.equals(source,unchanged),"shared source mesh was mutated");
            }
            var changed=source.clone();changed[0]+=.01f;
            try{profile.apply(bone,changed,Map.of(key,new float[]{0,0,0,0}));throw new AssertionError("changed model accepted");}
            catch(IllegalArgumentException expected){checks++;}
            try{profile.apply(bone,source,Map.of());throw new AssertionError("missing live input accepted");}
            catch(NullPointerException expected){checks++;}
        }
        System.out.println("PASS "+checks+" current-source colour-clamp assertions (actual production class)");
    }
}
