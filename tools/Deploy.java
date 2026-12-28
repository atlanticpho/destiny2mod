import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Deploy {
    public static void main(String[] a) throws Exception {
        String src = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition";
        String gun = "E:/destiny2mod-template-1.21.10/src/main/resources/assets/destiny2_gunpack";
        // 1. geo + animation????????????
        Files.copy(Paths.get(src, "mindbender_s_ambition_geo.json"), Paths.get(gun, "geo_models/gun/mindbendersambition_geo.json"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(Paths.get(src, "mindbender_s_ambition.animation.json"), Paths.get(gun, "animations/mindbendersambition.animation.json"), StandardCopyOption.REPLACE_EXISTING);
        // 2. lang ??????????? } ??????
        for (String lang : new String[]{"zh_cn", "en_us"}) {
            Path lp = Paths.get(gun, "lang/" + lang + ".json");
            List<String> lines = new ArrayList<>(Files.readAllLines(lp, StandardCharsets.UTF_8));
            String name = lang.equals("zh_cn") ? "\u00a7l\u5fc3\u7075\u64cd\u7eb5\u8005\u7684\u91ce\u5fc3" : "\u00a7lMindbender's Ambition";
            String desc = lang.equals("zh_cn") ? "\u8d1d\u9e2a\u62a4\u6728\u94fa\u7684\u4f20\u8bf4\u4e4b\u4f5c\u3002" : "The legendary work of Beatrix woodshop.";
            int last = -1;
            for (int i = lines.size() - 1; i >= 0; i--) if (lines.get(i).trim().startsWith("}")) { last = i; break; }
            if (last > 0) {
                // ?????????
                String prev = lines.get(last - 1).trim();
                if (!prev.endsWith(",")) lines.set(last - 1, lines.get(last - 1) + ",");
                lines.add(last, "  \"gun.destiny2_gunpack.mindbendersambition.name\": \"" + name + "\",");
                lines.add(last + 1, "  \"gun.destiny2_gunpack.mindbendersambition.desc\": \"" + desc + "\"");
            }
            Files.write(lp, lines, StandardCharsets.UTF_8);
        }
        System.out.println("deploy: geo/animation/lang done");
    }
}
