import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Prep {
    public static void main(String[] a) throws Exception {
        String raw = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw";
        String work = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work";
        String out = "E:/destiny2mod-workspace/validation/runs/default/shader_test/mindbender_coneypink";
        Files.createDirectories(Paths.get(out));
        Map<String, String> partMap = new LinkedHashMap<>();
        partMap.put("80CFE814", "Part0");
        partMap.put("80D0DADE", "Part1");
        partMap.put("80D0F011", "Part2");
        List<String> lines = Files.readAllLines(Paths.get(work, "mb.obj"), StandardCharsets.UTF_8);
        List<String> outLines = new ArrayList<>();
        for (String line : lines) {
            if (line.startsWith("o ")) {
                String name = line.substring(2).trim();
                String pn = "PartX";
                for (var e : partMap.entrySet()) if (name.contains(e.getKey())) pn = e.getValue();
                outLines.add("o " + pn + "_" + name);
            } else outLines.add(line);
        }
        Files.write(Paths.get(out, "mesh.obj"), outLines, StandardCharsets.UTF_8);
        Files.copy(Paths.get(work, "uv1corners.json"), Paths.get(out, "uv1corners.json"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(Paths.get(work, "gstack_atlas.png"), Paths.get(out, "gstack_atlas.png"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(Paths.get(work, "mb_color.png"), Paths.get(out, "base_color.png"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(Paths.get(raw + "/Mindbender_s_Ambition_normal.png"), Paths.get(out, "base_normal.png"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(Paths.get(raw + "/Mindbender_s_Ambition_s.png"), Paths.get(out, "base_s.png"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(Paths.get("E:/D2RIPPER/DARE OUTPUT/Coney Pink Print/Textures/80A73F2F.png"), Paths.get(out, "detail.png"), StandardCopyOption.REPLACE_EXISTING);
        String sj = "{\n  \"id\": \"coney_pink\",\n  \"dyes\": [[0.4597, 0.2844, 0.4788], [0.4452, 0.8963, 0.9216], [0.7454, 0.2307, 0.2086]],\n  \"partNoDye\": [1],\n  \"detailScale\": 0.7,\n  \"detailBlend\": 0.8018\n}\n";
        Files.write(Paths.get(out, "shader.json"), sj.getBytes(StandardCharsets.UTF_8));
        System.out.println("prepped -> " + out);
    }
}
