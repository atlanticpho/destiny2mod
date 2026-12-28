import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

/** D2 shader V3: detail 经 uv1 lookup 采样（修正图案错位）。 final = lerp(albedo, detail, 0.8) × dye[region] */
public class RegionSynth3 {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }
    static int l2s(float c) { c = Math.max(0f, Math.min(1f, c)); return Math.round((c <= 0.0031308f ? c * 12.92f : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055)) * 255f); }
    static float frac(float v) { return v - (float) Math.floor(v); }

    public static void main(String[] a) throws Exception {
        String objPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj";
        String uv1Json = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/uv1map.json";
        String raw = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw";
        String coneyTex = "E:/D2RIPPER/DARE OUTPUT/Coney Pink Print/Textures";
        String bake = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out";
        int S = 2048;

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
                    regionFaces.computeIfAbsent(region, k -> new ArrayList<>()).add(new int[]{vts.get(0), vts.get(i), vts.get(i + 1)});
            }
        }
        BufferedImage regionMap = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        int[] vals = {255, 170, 85};
        for (var e : regionFaces.entrySet()) {
            int val = vals[e.getKey()];
            for (int[] f : e.getValue()) {
                float[] A = uvs.get(f[0] - 1), B = uvs.get(f[1] - 1), C = uvs.get(f[2] - 1);
                rasterTri(regionMap, A[0] * S, (1 - A[1]) * S, B[0] * S, (1 - B[1]) * S, C[0] * S, (1 - C[1]) * S, val);
            }
        }

        // uv1 lookup: uv0 空间光栅化, 颜色=uv1 坐标
        BufferedImage lookup = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
        String json = new String(Files.readAllBytes(Paths.get(uv1Json)), StandardCharsets.UTF_8);
        Matcher mm = Pattern.compile("\"a\":\\s*\\[\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*\\]\\s*,\\s*\"b\":\\s*\\[\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*\\]").matcher(json);
        int tris = 0;
        while (mm.find()) {
            float[] pa = {Float.parseFloat(mm.group(1)) * S, (1 - Float.parseFloat(mm.group(2))) * S,
                         Float.parseFloat(mm.group(3)) * S, (1 - Float.parseFloat(mm.group(4))) * S,
                         Float.parseFloat(mm.group(5)) * S, (1 - Float.parseFloat(mm.group(6))) * S};
            float[] pb = {Float.parseFloat(mm.group(7)), Float.parseFloat(mm.group(8)),
                         Float.parseFloat(mm.group(9)), Float.parseFloat(mm.group(10)),
                         Float.parseFloat(mm.group(11)), Float.parseFloat(mm.group(12))};
            rasterInterp(lookup, pa, pb);
            tris++;
        }
        System.out.println("lookup tris: " + tris);
        ImageIO.write(lookup, "png", new File(bake + "/mc/uv1_lookup.png"));

        BufferedImage color = ImageIO.read(new File(raw, "Mindbender_s_Ambition_color.png"));
        BufferedImage detail = ImageIO.read(new File(coneyTex, "80A73F2F.png"));
        int dS = detail.getWidth();
        float detailScale = 0.7f, detailBlend = 0.8018f;
        float[][] dyes = {
            {0.4597419f, 0.2843736f, 0.47879228f},
            {0.4452012f, 0.8962694f, 0.92158186f},
            {0.7454042f, 0.23074006f, 0.20863687f},
        };

        BufferedImage out = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                int reg = regionMap.getRGB(x, y) & 0xFF;
                int pc = color.getRGB(x, y);
                int lk = lookup.getRGB(x, y);
                if (reg == 0 || (pc & 0xFFFFFF) == 0 || (lk & 0xFFFFFF) == 0) continue;
                int slot = reg == 255 ? 0 : reg == 170 ? 1 : 2;
                float[] dye = dyes[slot];
                float aR = s2l((pc >> 16) & 0xFF), aG = s2l((pc >> 8) & 0xFF), aB = s2l(pc & 0xFF);
                float u1 = frac(((lk >> 16) & 0xFF) / 255f * detailScale);
                float v1 = frac(1 - ((lk >> 8) & 0xFF) / 255f * detailScale);
                int dx = (int) (u1 * dS) % dS, dy = (int) (v1 * dS) % dS;
                if (dx < 0) dx += dS;
                if (dy < 0) dy += dS;
                int pd = detail.getRGB(dx, dy);
                float dR = s2l((pd >> 16) & 0xFF), dG = s2l((pd >> 8) & 0xFF), dB = s2l(pd & 0xFF);
                float bR = aR + (dR - aR) * detailBlend;
                float bG = aG + (dG - aG) * detailBlend;
                float bB = aB + (dB - aB) * detailBlend;
                out.setRGB(x, y, (l2s(bR * dye[0]) << 16) | (l2s(bG * dye[1]) << 8) | l2s(bB * dye[2]));
            }
        ImageIO.write(out, "png", new File(bake + "/mc/mindbender_coneypink_v3.png"));
        System.out.println("v3 written");
    }

    static void rasterInterp(BufferedImage img, float[] a, float[] b) {
        float x0 = a[0], y0 = a[1], x1 = a[2], y1 = a[3], x2 = a[4], y2 = a[5];
        int minX = Math.max(0, (int) Math.min(x0, Math.min(x1, x2)));
        int maxX = Math.min(img.getWidth() - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int minY = Math.max(0, (int) Math.min(y0, Math.min(y1, y2)));
        int maxY = Math.min(img.getHeight() - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));
        float d = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
        if (Math.abs(d) < 1e-9) return;
        for (int y = minY; y <= maxY; y++)
            for (int x = minX; x <= maxX; x++) {
                float fx = x + 0.5f, fy = y + 0.5f;
                float w0 = ((y1 - y2) * (fx - x2) + (x2 - x1) * (fy - y2)) / d;
                float w1 = ((y2 - y0) * (fx - x2) + (x0 - x2) * (fy - y2)) / d;
                float w2 = 1 - w0 - w1;
                if (w0 < -0.001f || w1 < -0.001f || w2 < -0.001f) continue;
                float uu = w0 * b[0] + w1 * b[2] + w2 * b[4];
                float vv = w0 * b[1] + w1 * b[3] + w2 * b[5];
                img.setRGB(x, y, (255 << 24) | ((int) (uu * 255) << 16) | ((int) (vv * 255) << 8));
            }
    }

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
