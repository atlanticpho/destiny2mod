import java.nio.file.*;
import com.atlanticpho.destiny2mod.client.render.NativePartVisibility;

/** Compare Java behavior with saved results from original native instructions. */
public class VerifyNativePartVisibility {
    public static void main(String[] args) throws Exception {
        int count=0;
        for (String line:Files.readAllLines(Path.of(args[0]))) {
            String[] p=line.split("\\t");
            int flags=Integer.parseInt(p[0]),view=Integer.parseInt(p[2]);
            boolean local=Boolean.parseBoolean(p[1]) && (view==2 || view==3);
            boolean result=Boolean.parseBoolean(p[3]) && NativePartVisibility.visible(flags,local,view==3);
            if(result!=Boolean.parseBoolean(p[4]))throw new AssertionError(line);
            count++;
        }
        for(boolean aim:new boolean[]{false,true}) {
            if(!NativePartVisibility.visible(null,true,aim))throw new AssertionError("Legacy visibility");
            if(!NativePartVisibility.visible(0,false,aim))throw new AssertionError("Third-person isolation");
        }
        System.out.println("NATIVE_PART_VISIBILITY_PASS native_cases="+count+" legacy_and_third_person=4");
    }
}
