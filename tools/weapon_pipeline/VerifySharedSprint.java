import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.*;
import java.util.Arrays;

/** Actual compiled resource classes; no Minecraft window or GPU is required. */
public final class VerifySharedSprint {
    static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    static void near(float a, float b) { check(Math.abs(a-b)<.0001f, a+" != "+b); }
    public static void main(String[] args) throws Exception {
        var gson=ClientAssetsManager.GSON;
        Path resources=Path.of(args[0]);
        ResourceLocation shared=null; ReticleProgram program=null; int displays=0;
        for (int i=1;i<args.length;i++) {
            var display=gson.fromJson(Files.readString(Path.of(args[i])),GunDisplay.class);
            display.init();var set=display.getCrosshairs();
            var sprint=set.select(true,0);
            check(sprint!=null && sprint.sourceProgram==null && sprint.sourceProgramRef!=null,"shared sprint binding");
            check(set.select(true,.8f)==sprint,"sprint during non-ADS phase");
            check(set.select(true,1)==set.select(false,1),"ADS selection during sprint transition");
            check(set.select(false,0)!=sprint,"leaving sprint restores hip selection");
            if(shared==null) {
                shared=sprint.sourceProgramRef;
                var file=resources.resolve("assets/"+shared.getNamespace()+"/reticle_programs/"+shared.getPath()+".json");
                program=gson.fromJson(Files.readString(file),ReticleProgram.class);program.init();
            } else check(shared.equals(sprint.sourceProgramRef),"all weapons share one program");
            displays++;
        }
        check(program!=null && program.primitives.size()==1,"one mirrored source primitive");
        var primitive=program.primitives.getFirst();
        check(primitive.mirrorX && !primitive.mirrorY && primitive.symmetry==1,"source symmetry");
        check(primitive.texture==null,"caret requires no duplicate texture");
        var baseline=program.evaluate(1080,0,1);
        check(Arrays.equals(baseline,program.evaluate(1080,.035f,2)),"spread and FOV do not distort sprint caret");
        near(baseline[primitive.thickness],2.25f);
        near(baseline[primitive.opacity],.7f);
        for(float scale:new float[]{1,2,3,4}) {
            var v=program.evaluate(1080/scale,0,1);
            near(program.alignOrigin(v[primitive.origin[0]],scale)*scale,.5f);
            near(program.alignOrigin(v[primitive.origin[1]],scale)*scale,10.5f);
            near(v[primitive.start[1]]*scale,-9);
            near(v[primitive.end[0]]*scale,7.5f);
            near(v[primitive.thickness]*scale,2.25f);
        }
        try {
            var ambiguous=gson.fromJson("{\"crosshairs\":{\"sprint\":{\"source_program\":{},\"source_program_ref\":\"test:caret\"}}}",GunDisplay.class);
            ambiguous.init();throw new AssertionError("Ambiguous binding accepted");
        } catch(IllegalArgumentException expected) {}
        System.out.println("PASS: "+displays+" displays; one shared program; hip/sprint/ADS selection; GUI scales 1-4; constant source geometry.");
    }
}
