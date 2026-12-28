import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class PartLocate {
    public static void main(String[] a) throws Exception {
        String objPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj";
        String maskPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb_color.png";
        int S = 2048;
        BufferedImage mask = ImageIO.read(new File(maskPath));

        List<float[]> verts = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        int region = -1;
        String part = "";
        Map<String, int[]> stat = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Paths.get(objPath), StandardCharsets.UTF_8)) {
            if (line.startsWith("v ")) {
                String[] t = line.trim().split("\\s+");
                verts.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
            } else if (line.startsWith("vt ")) {
                String[] t = line.trim().split("\\s+");
                uvs.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2])});
            } else if (line.startsWith("o ")) {
                part = line.substring(2).trim();
                Matcher m = Pattern.compile("Index(\\d+)").matcher(line);
                region = m.find() ? Integer.parseInt(m.group(1)) / 4 : 0;
                stat.computeIfAbsent(part, k -> new int[5]);
            } else if (line.startsWith("f ") && region >= 0) {
                String[] t = line.trim().split("\\s+");
                List<int[]> cs = new ArrayList<>();
                for (int i = 1; i < t.length; i++) {
                    String[] seg = t[i].split("/");
                    cs.add(new int[]{Integer.parseInt(seg[0]) - 1, Integer.parseInt(seg[1]) - 1});
                }
                int[] s = stat.get(part);
                int[][] zones = {{561, 494, 1010, 966}, {135, 786, 359, 1010}, {1572, 1123, 1954, 1572}, {1684, 1347, 1976, 1572}};
                for (int i = 1; i + 1 < cs.size(); i++) {
                    int[] A = cs.get(0), B = cs.get(i), C = cs.get(i + 1);
                    float[] ta = uvs.get(A[1]), tb = uvs.get(B[1]), tc = uvs.get(C[1]);
                    triStat(mask, ta[0] * S, (1 - ta[1]) * S, tb[0] * S, (1 - tb[1]) * S, tc[0] * S, (1 - tc[1]) * S, s, zones);
                }
            }
        }
        System.out.println("per-part wood-pixel counts in yellow zones:");
        for (var e : stat.entrySet()) {
            int[] s = e.getValue();
            System.out.printf("  %s: wood Z1=%d Z2=%d Z3=%d Z4=%d%n", e.getKey(), s[1], s[2], s[3], s[4]);
        }
    }

    static void triStat(BufferedImage mask, float x0, float y0, float x1, float y1, float x2, float y2, int[] s, int[][] zones) {
        int minX = Math.max(0, (int) Math.min(x0, Math.min(x1, x2)));
        int maxX = Math.min(mask.getWidth() - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int minY = Math.max(0, (int) Math.min(y0, Math.min(y1, y2)));
        int maxY = Math.min(mask.getHeight() - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));
        float d = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
        if (Math.abs(d) < 1e-9) return;
        for (int y = minY; y <= maxY; y++)
            for (int x = minX; x <= maxX; x++) {
                float fx = x + 0.5f, fy = y + 0.5f;
                float w0 = ((y1 - y2) * (fx - x2) + (x2 - x1) * (fy - y2)) / d;
                float w1 = ((y2 - y0) * (fx - x2) + (x0 - x2) * (fy - y2)) / d;
                float w2 = 1 - w0 - w1;
                if (w0 < -0.001f || w1 < -0.001f || w2 < -0.001f) continue;
                s[0]++;
                int p = mask.getRGB(x, y);
                int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
                // 木色检测: R>G>B 且暖色偏移大
                if (r > 120 && r > g && g > b && (r - b) > 40) {
                    for (int z = 0; z < zones.length; z++) {
                        int[] Z = zones[z];
                        if (x >= Z[0] && x <= Z[2] && y >= Z[1] && y <= Z[3]) { s[z + 1]++; break; }
                    }
                }
            }
    }
}
