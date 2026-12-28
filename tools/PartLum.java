import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class PartLum {
    public static void main(String[] a) throws Exception {
        String objPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj";
        String maskPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/gstack_atlas.png";
        int S = 2048;
        BufferedImage mask = ImageIO.read(new File(maskPath));
        List<float[]> verts = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        int region = -1;
        String part = "";
        Map<String, double[]> stat = new LinkedHashMap<>();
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
                stat.computeIfAbsent(part, k -> new double[5]);
            } else if (line.startsWith("f ") && region >= 0) {
                String[] t = line.trim().split("\\s+");
                List<int[]> cs = new ArrayList<>();
                for (int i = 1; i < t.length; i++) {
                    String[] seg = t[i].split("/");
                    cs.add(new int[]{Integer.parseInt(seg[0]) - 1, Integer.parseInt(seg[1]) - 1});
                }
                double[] s = stat.get(part);
                for (int i = 1; i + 1 < cs.size(); i++) {
                    int[] A = cs.get(0), B = cs.get(i), C = cs.get(i + 1);
                    float[] ta = uvs.get(A[1]), tb = uvs.get(B[1]), tc = uvs.get(C[1]);
                    triLum(mask, ta[0] * S, (1 - ta[1]) * S, tb[0] * S, (1 - tb[1]) * S, tc[0] * S, (1 - tc[1]) * S, s);
                }
            }
        }
        System.out.println("per-part gstack_atlas avg luminance:");
        for (var e : stat.entrySet()) {
            double[] s = e.getValue();
            System.out.printf("  %s: px=%d avgLum=%.0f avgR=%.0f avgG=%.0f avgB=%.0f%n",
                e.getKey(), (int) s[0], s[1] / Math.max(1, s[0]), s[2] / Math.max(1, s[0]), s[3] / Math.max(1, s[0]), s[4] / Math.max(1, s[0]));
        }
    }

    static void triLum(BufferedImage mask, float x0, float y0, float x1, float y1, float x2, float y2, double[] s) {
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
                int p = mask.getRGB(x, y);
                s[0]++;
                s[1] += Math.max((p >> 16) & 0xFF, Math.max((p >> 8) & 0xFF, p & 0xFF));
                s[2] += (p >> 16) & 0xFF;
                s[3] += (p >> 8) & 0xFF;
                s[4] += p & 0xFF;
            }
    }
}
