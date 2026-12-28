import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

/** D2 shader V5: corner 键精确配对 uv1，逐三角形光栅化合成。 */
public class RegionSynth5 {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }
    static int l2s(float c) { c = Math.max(0f, Math.min(1f, c)); return Math.round((c <= 0.0031308f ? c * 12.92f : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055)) * 255f); }
    static float frac(float v) { return v - (float) Math.floor(v); }

    public static void main(String[] a) throws Exception {
        String objPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj";
        String cornerPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/uv1corners.json";
        String raw = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw";
        String coneyTex = "E:/D2RIPPER/DARE OUTPUT/Coney Pink Print/Textures";
        int S = 2048;

        String cj = new String(Files.readAllBytes(Paths.get(cornerPath)), StandardCharsets.UTF_8);
        Map<String, float[]> uv1map = new HashMap<>();
        Matcher cm = Pattern.compile("\"([^\"]+)\":\\s*\\[\\s*([\\d.-]+)\\s*,\\s*([\\d.-]+)\\s*\\]").matcher(cj);
        while (cm.find()) uv1map.put(cm.group(1), new float[]{Float.parseFloat(cm.group(2)), Float.parseFloat(cm.group(3))});
        System.out.println("uv1 corner map: " + uv1map.size());

        List<float[]> verts = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        int region = -1, miss = 0;
        List<float[]> tris = new ArrayList<>();
        for (String line : Files.readAllLines(Paths.get(objPath), StandardCharsets.UTF_8)) {
            if (line.startsWith("v ")) {
                String[] t = line.trim().split("\\s+");
                verts.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
            } else if (line.startsWith("vt ")) {
                String[] t = line.trim().split("\\s+");
                uvs.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2])});
            } else if (line.startsWith("o ")) {
                Matcher m = Pattern.compile("Index(\\d+)").matcher(line);
                region = m.find() ? Integer.parseInt(m.group(1)) / 4 : 0;
            } else if (line.startsWith("f ") && region >= 0) {
                String[] t = line.trim().split("\\s+");
                float[] w = new float[(t.length - 1) * 2];
                float[][] cuv = new float[t.length - 1][];
                boolean ok = t.length - 1 >= 3;
                for (int i = 1; i < t.length; i++) {
                    String[] seg = t[i].split("/");
                    int vIdx = Integer.parseInt(seg[0]) - 1, tIdx = Integer.parseInt(seg[1]) - 1;
                    float[] v3 = verts.get(vIdx);
                    float[] uv = uvs.get(tIdx);
                    String key = Math.round(v3[0] * 100000) + "," + Math.round(v3[1] * 100000) + "," + Math.round(v3[2] * 100000);
                    float[] w1 = uv1map.get(key);
                    if (w1 == null) {
                        // ±1 量子容差（blend float32 与 obj 文本精度差）
                        int kx = Integer.parseInt(key.split(",")[0]), ky = Integer.parseInt(key.split(",")[1]), kz = Integer.parseInt(key.split(",")[2]);
                        for (int ox = -1; ox <= 1 && w1 == null; ox++)
                            for (int oy = -1; oy <= 1 && w1 == null; oy++)
                                for (int oz = -1; oz <= 1 && w1 == null; oz++) {
                                    if (ox == 0 && oy == 0 && oz == 0) continue;
                                    w1 = uv1map.get((kx + ox) + "," + (ky + oy) + "," + (kz + oz));
                                }
                    }
                    if (w1 == null) { ok = false; miss++; continue; }
                    w[(i - 1) * 2] = w1[0]; w[(i - 1) * 2 + 1] = w1[1];
                    cuv[i - 1] = uv;
                }
                if (!ok) continue;
                for (int i = 1; i + 1 < t.length - 1; i++) {
                    float[] A = cuv[0], B = cuv[i], C = cuv[i + 1];
                    tris.add(new float[]{A[0], A[1], B[0], B[1], C[0], C[1],
                        w[0], w[1], w[i * 2], w[i * 2 + 1], w[(i + 1) * 2], w[(i + 1) * 2 + 1], region});
                }
            }
        }
        System.out.println("tris: " + tris.size() + " missCorners: " + miss);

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
        for (float[] t : tris) shadeTri(out, t, color, detail, dS, detailScale, detailBlend, dyes, S);
        File outf = new File("E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/mc/mindbender_coneypink_v5.png");
        ImageIO.write(out, "png", outf);
        System.out.println("v5 written");
    }

    static void shadeTri(BufferedImage out, float[] t, BufferedImage color, BufferedImage detail,
                         int dS, float detailScale, float detailBlend, float[][] dyes, int S) {
        float x0 = t[0] * S, y0 = (1 - t[1]) * S, x1 = t[2] * S, y1 = (1 - t[3]) * S, x2 = t[4] * S, y2 = (1 - t[5]) * S;
        float[] dye = dyes[(int) t[12]];
        int minX = Math.max(0, (int) Math.min(x0, Math.min(x1, x2)));
        int maxX = Math.min(S - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int minY = Math.max(0, (int) Math.min(y0, Math.min(y1, y2)));
        int maxY = Math.min(S - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));
        float d = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
        if (Math.abs(d) < 1e-9) return;
        for (int y = minY; y <= maxY; y++)
            for (int x = minX; x <= maxX; x++) {
                float fx = x + 0.5f, fy = y + 0.5f;
                float w0 = ((y1 - y2) * (fx - x2) + (x2 - x1) * (fy - y2)) / d;
                float w1 = ((y2 - y0) * (fx - x2) + (x0 - x2) * (fy - y2)) / d;
                float w2 = 1 - w0 - w1;
                if (w0 < -0.001f || w1 < -0.001f || w2 < -0.001f) continue;
                float u0 = w0 * t[0] + w1 * t[2] + w2 * t[4];
                float v0 = w0 * t[1] + w1 * t[3] + w2 * t[5];
                int pc = color.getRGB((int) (u0 * S) % S, (int) ((1 - v0) * S) % S);
                if ((pc & 0xFFFFFF) == 0) continue;
                float aR = s2l((pc >> 16) & 0xFF), aG = s2l((pc >> 8) & 0xFF), aB = s2l(pc & 0xFF);
                float uu = w0 * t[6] + w1 * t[8] + w2 * t[10];
                float vv = w0 * t[7] + w1 * t[9] + w2 * t[11];
                int dx = (int) (frac(uu * detailScale) * dS) % dS;
                int dy = (int) ((1f - frac(vv * detailScale)) * dS) % dS;
                if (dx < 0) dx += dS;
                if (dy < 0) dy += dS;
                int pd = detail.getRGB(dx, dy);
                float dR = s2l((pd >> 16) & 0xFF), dG = s2l((pd >> 8) & 0xFF), dB = s2l(pd & 0xFF);
                float bR = aR + (dR - aR) * detailBlend;
                float bG = aG + (dG - aG) * detailBlend;
                float bB = aB + (dB - aB) * detailBlend;
                out.setRGB(x, y, (l2s(bR * dye[0]) << 16) | (l2s(bG * dye[1]) << 8) | l2s(bB * dye[2]));
            }
    }
}
