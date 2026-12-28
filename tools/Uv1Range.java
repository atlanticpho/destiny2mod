import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class Uv1Range {
    public static void main(String[] a) throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/uv1map.json")), StandardCharsets.UTF_8);
        Matcher mm = Pattern.compile("\"b\":\\s*\\[\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]").matcher(json);
        float minU = Float.MAX_VALUE, maxU = -Float.MAX_VALUE, minV = Float.MAX_VALUE, maxV = -Float.MAX_VALUE;
        int n = 0;
        while (mm.find()) {
            float u = Float.parseFloat(mm.group(1)), v = Float.parseFloat(mm.group(2));
            if (u < minU) minU = u;
            if (u > maxU) maxU = u;
            if (v < minV) minV = v;
            if (v > maxV) maxV = v;
            n++;
        }
        System.out.println("uv1 verts=" + n + " U=[" + minU + ", " + maxU + "] V=[" + minV + ", " + maxV + "]");
    }
}
