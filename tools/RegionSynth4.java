import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

/** D2 shader V4: 逐三角形光栅化合成（uv0 采 albedo, uv1 采 detail, region 染色）。 */
public class RegionSynth4 {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }
    static int l2s(float c) { c = Math.max(0f, Math.min(1f, c)); return Math.round((c <= 0.0031308f ? c * 12.92f : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055)) * 255f); }
    static float frac(float v) { return v - (float) Math.floor(v); }

    static BufferedImage color, detail;
    static int S, dS;
    static float detailScale, detailBlend;
    static float[][] dyes;

    public static void main(String[] a) throws Exception {
        String objPath = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj";
        String raw = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw";
        String coneyTex = "E:/D2RIPPER/DARE OUTPUT/Coney Pink Print/Textures";
        S = 2048;

        List<float[]> uvs = new ArrayList<>();
        int region = -1;
        List<float[]> tris = new ArrayList<>();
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
                for (int i = 1; i < vts.size() - 1; i++) {
                    float[] A = uvs.get(vts.get(0) - 1), B = uvs.get(vts.get(i) - 1), C = uvs.get(vts.get(i + 1) - 1);
                    tris.add(new float[]{A[0], A[1], B[0], B[1], C[0], C[1], region});
                }
            }
        }
        System.out.println("tris: " + tris.size());

        color = ImageIO.read(new File(raw, "Mindbender_s_Ambition_color.png"));
        detail = ImageIO.read(new File(coneyTex, "80A73F2F.png"));
        dS = detail.getWidth();
        detailScale = 0.7f;
        detailBlend = 0.8018f;
        dyes = new float[][] {
            {0.4597419f, 0.2843736f, 0.47879228f},
            {0.4452012f, 0.8962694f, 0.92158186f},
            {0.7454042f, 0.23074006f, 0.20863687f},
        };

        // uv1 坐标（uv1map.json 的 "b" 数组，与 obj 三角形顺序一一对应）
        List<float[]> uv1s = new ArrayList<>();
        String json = new String(Files.readAllBytes(Paths.get("E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/uv1map.json")), StandardCharsets.UTF_8);
        Matcher um = Pattern.compile("\"b\":\\s*\\[\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.eE+-]+)\\s*,\\s*([\\d.eE+-]+)\\s*\\]\\s*\\]").matcher(json);
        while (um.find()) {
            uv1s.add(new float[]{Float.parseFloat(um.group(1)), Float.parseFloat(um.group(2)),
                                 Float.parseFloat(um.group(3)), Float.parseFloat(um.group(4)),
                                 Float.parseFloat(um.group(5)), Float.parseFloat(um.group(6))});
        }
        System.out.println("uv1 tris: " + uv1s.size());
        if (uv1s.size() != tris.size()) {
            System.out.println("[warn] uv1/obj tri count mismatch!");
        }

        BufferedImage out = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < tris.size(); i++)
            shadeTri(out, tris.get(i), i < uv1s.size() ? uv1s.get(i) : null);

        File outf = new File("E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/mc/mindbender_coneypink_v4.png");
        ImageIO.write(out, "png", outf);
        System.out.println("v4 written: " + outf.getAbsolutePath());
    }

    static void shadeTri(BufferedImage out, float[] t, float[] w1uv) {
        float x0 = t[0] * S, y0 = (1 - t[1]) * S, x1 = t[2] * S, y1 = (1 - t[3]) * S, x2 = t[4] * S, y2 = (1 - t[5]) * S;
        float[] dye = dyes[(int) t[6]];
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
                // uv0 插值 -> albedo
                float u0 = w0 * t[0] + w1 * t[2] + w2 * t[4];
                float v0 = w0 * t[1] + w1 * t[3] + w2 * t[5];
                int pc = color.getRGB((int) (u0 * S) % S, (int) ((1 - v0) * S) % S);
                if ((pc & 0xFFFFFF) == 0) continue;
                float aR = s2l((pc >> 16) & 0xFF), aG = s2l((pc >> 8) & 0xFF), aB = s2l(pc & 0xFF);
                // uv1 插值 -> detail（scale 0.7, REPEAT）
                float dR, dG, dB;
                if (w1uv != null) {
                    float uu = w0 * w1uv[0] + w1 * w1uv[2] + w2 * w1uv[4];
                    float vv = w0 * w1uv[1] + w1 * w1uv[3] + w2 * w1uv[5];
                    int dx = (int) (frac(uu * detailScale) * dS) % dS;
                    int dy = (int) (frac(1 - frac(vv * detailScale + 1)) * dS) % dS;
                    if (dx < 0) dx += dS;
                    if (dy < 0) dy += dS;
                    int pd = detail.getRGB(dx, dy);
                    dR = s2l((pd >> 16) & 0xFF); dG = s2l((pd >> 8) & 0xFF); dB = s2l(pd & 0xFF);
                } else { dR = aR; dG = aG; dB = aB; }
                float bR = aR + (dR - aR) * detailBlend;
                float bG = aG + (dG - aG) * detailBlend;
                float bB = aB + (dB - aB) * detailBlend;
                out.setRGB(x, y, (l2s(bR * dye[0]) << 16) | (l2s(bG * dye[1]) << 8) | l2s(bB * dye[2]));
            }
    }
}
