import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

/**
 * D2 shader 合成原型 V1。
 * 1) obj -> region id map（部件名 Index0/4/8 -> 槽位 0/1/2，Dye A/B/C）
 * 2) diffuse' = color 按 region 乘 dyeColor（linear 域）
 * 输出: bake_out/mc/{region_map.png, mindbender_coneypink_v1.png}
 */
public class RegionSynth {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }
    static int l2s(float c) { c = Math.max(0f, Math.min(1f, c)); return Math.round((c <= 0.0031308f ? c * 12.92f : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055)) * 255f); }

    public static void main(String[] a) throws Exception {
        String objPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj";
        String raw = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw";
        String bake = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out";
        int S = 2048;

        // ---- 1. 解析 obj：部件名带 Index0/4/8 -> 槽位 0/1/2 ----
        List<float[]> uvs = new ArrayList<>();
        int region = -1;
        Map<Integer, List<int[]>> regionFaces = new TreeMap<>();
        for (String line : Files.readAllLines(Paths.get(objPath), StandardCharsets.UTF_8)) {
            if (line.startsWith("o ")) {
                Matcher m = Pattern.compile("Index(\\d+)").matcher(line);
                region = m.find() ? Integer.parseInt(m.group(1)) / 4 : 0;
            } else if (line.startsWith("vt ")) {
                String[] t = line.trim().split("\\s+");
                uvs.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2])});
            } else if (line.startsWith("f ") && region >= 0) {
                String[] t = line.trim().split("\\s+");
                List<Integer> vts = new ArrayList<>();
                for (int i = 1; i < t.length; i++) vts.add(Integer.parseInt(t[i].split("/")[1]));
                for (int i = 1; i < vts.size() - 1; i++)
                    regionFaces.computeIfAbsent(region, k -> new ArrayList<>())
                        .add(new int[]{vts.get(0), vts.get(i), vts.get(i + 1)});
            }
        }
        StringBuilder sb = new StringBuilder("regions:");
        for (var e : regionFaces.entrySet()) sb.append(" Index").append(e.getKey() * 4).append("=").append(e.getValue().size()).append("f");
        System.out.println(sb);

        // ---- 2. 光栅化 region map（RGB: 0=无覆盖, 255=slot0, 170=slot1, 85=slot2）----
        BufferedImage regionMap = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        int[] vals = {255, 170, 85};
        for (var e : regionFaces.entrySet()) {
            int val = vals[e.getKey()];
            for (int[] f : e.getValue()) {
                float[] A = uvs.get(f[0] - 1), B = uvs.get(f[1] - 1), C = uvs.get(f[2] - 1);
                rasterTri(regionMap, A[0] * S, (1 - A[1]) * S, B[0] * S, (1 - B[1]) * S, C[0] * S, (1 - C[1]) * S, val);
            }
        }
        ImageIO.write(regionMap, "png", new File(bake + "/mc/region_map.png"));

        // ---- 3. V1 合成: diffuse' = color × dye[slot] (linear) ----
        // Coney Pink: Dye A = 灰 0.340, Dye B = 红 (0.745, 0.231, 0.209); C 暂取中灰
        float[][] dyes = {
            {0.34018236f, 0.34018236f, 0.34018236f},
            {0.7454042f, 0.23074006f, 0.20863687f},
            {0.55f, 0.55f, 0.55f},
        };
        BufferedImage color = ImageIO.read(new File(raw, "Mindbender_s_Ambition_color.png"));
        BufferedImage out = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        int[] cnt = new int[4];
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                int reg = regionMap.getRGB(x, y) & 0xFF;
                if (reg == 0) continue;
                int slot = reg == 255 ? 0 : reg == 170 ? 1 : 2;
                cnt[slot]++;
                int pc = color.getRGB(x, y);
                if ((pc & 0xFFFFFF) == 0) continue;
                float[] dye = dyes[slot];
                out.setRGB(x, y, (l2s(s2l((pc >> 16) & 0xFF) * dye[0]) << 16)
                    | (l2s(s2l((pc >> 8) & 0xFF) * dye[1]) << 8)
                    | l2s(s2l(pc & 0xFF) * dye[2]));
            }
        ImageIO.write(out, "png", new File(bake + "/mc/mindbender_coneypink_v1.png"));
        System.out.println("slot pixel counts: slot0=" + cnt[0] + " slot1=" + cnt[1] + " slot2=" + cnt[2]);
        System.out.println("written: region_map.png, mindbender_coneypink_v1.png");
    }

    // UV 三角形扫描线光栅化
    static void rasterTri(BufferedImage img, float x0, float y0, float x1, float y1, float x2, float y2, int val) {
        int minX = Math.max(0, (int) Math.min(x0, Math.min(x1, x2)));
        int maxX = Math.min(img.getWidth() - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int minY = Math.max(0, (int) Math.min(y0, Math.min(y1, y2)));
        int maxY = Math.min(img.getHeight() - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));
        float d = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
        if (Math.abs(d) < 1e-9) return;
        int rgb = (val << 16) | (val << 8) | val;
        for (int y = minY; y <= maxY; y++)
            for (int x = minX; x <= maxX; x++) {
                float fx = x + 0.5f, fy = y + 0.5f;
                float w0 = ((y1 - y2) * (fx - x2) + (x2 - x1) * (fy - y2)) / d;
                float w1 = ((y2 - y0) * (fx - x2) + (x0 - x2) * (fy - y2)) / d;
                float w2 = 1 - w0 - w1;
                if (w0 >= -0.001f && w1 >= -0.001f && w2 >= -0.001f) img.setRGB(x, y, rgb);
            }
    }
}
