import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

/**
 * D2 shader 公式反解：按 gstack.alpha 槽位分组，从烘焙标准答案反推每槽位的
 * dye 染色系数、roughness 映射、metalness。
 * 用法: java Fit <部件前缀>
 */
public class Fit {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }
    static float l2s(float c) { c = Math.max(0f, Math.min(1f, c)); return c <= 0.0031308f ? c * 12.92f : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055) * 255f; }

    public static void main(String[] a) throws Exception {
        String part = a[0];
        String dir = "E:/D2RIPPER/DARE OUTPUT/GearOutput1";
        BufferedImage albedo = img(dir + "/Textures/" + part + "_albedo.png");
        BufferedImage gstack = img(dir + "/Textures/" + part + "_gstack.png");
        BufferedImage fin    = img(dir + "/bake_out/" + part + "_Final Output.png");
        BufferedImage met    = img(dir + "/bake_out/" + part + "_Bake_Metalness.png");
        BufferedImage rgh    = img(dir + "/bake_out/" + part + "_Bake_Roughness.png");
        int w = gstack.getWidth(), h = gstack.getHeight();

        // 按槽位(gstack.alpha 离散值)聚合
        Map<Integer, List<int[]>> slots = new TreeMap<>();
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int g = gstack.getRGB(x, y);
                int gR = (g >> 16) & 0xFF, gG = (g >> 8) & 0xFF, gB = g & 0xFF, gA = (g >>> 24) & 0xFF;
                if (gR == 0 && gG == 0 && gB == 0 && gA == 0) continue;
                slots.computeIfAbsent(gA, k -> new ArrayList<>()).add(new int[]{x, y, gR, gG, gB});
            }
        StringBuilder slotSummary = new StringBuilder();
        for (var e0 : slots.entrySet()) slotSummary.append(e0.getKey()).append(":").append(e0.getValue().size()).append(" ");
        System.out.println("== " + part + " slots(alpha): " + slotSummary);

        for (var e : slots.entrySet()) {
            int slot = e.getKey();
            List<int[]> px = e.getValue();
            if (px.size() < 200) continue;
            // 1) dye: final_linear / albedo_linear 的中位比率（排除接近黑像素）
            List<Float> rr = new ArrayList<>(), gg = new ArrayList<>(), bb = new ArrayList<>();
            for (int[] p : px) {
                int pa = albedo.getRGB(p[0], p[1]);
                int pf = fin.getRGB(p[0], p[1]);
                float ar = s2l((pa >> 16) & 0xFF), ag = s2l((pa >> 8) & 0xFF), ab = s2l(pa & 0xFF);
                if (ar < 0.04f || ag < 0.04f || ab < 0.04f) continue;
                rr.add(s2l((pf >> 16) & 0xFF) / ar);
                gg.add(s2l((pf >> 8) & 0xFF) / ag);
                bb.add(s2l(pf & 0xFF) / ab);
            }
            Collections.sort(rr); Collections.sort(gg); Collections.sort(bb);
            String dye = rr.isEmpty() ? "n/a" : String.format("R=%.3f G=%.3f B=%.3f", med(rr), med(gg), med(bb));

            // 2) rough: 对候选输入做线性拟合 rough01 = a*in + b（clamp 截断需剔除边界样本）
            float[] bestR = null; String bestIn = "";
            for (String ch : new String[]{"gR", "gG", "invG", "invR"}) {
                float[][] pts = new float[px.size()][2];
                int n = 0;
                for (int[] p : px) {
                    float in;
                    switch (ch) {
                        case "gR": in = p[2] / 255f; break;
                        case "gG": in = p[3] / 255f; break;
                        case "invG": in = 1f - p[3] / 255f; break;
                        default: in = 1f - p[2] / 255f; break;
                    }
                    float out = (rgh.getRGB(p[0], p[1]) & 0xFF) / 255f;
                    if (out > 0.02f && out < 0.98f) { pts[n][0] = in; pts[n][1] = out; n++; } // 剔 clamp 截断
                }
                if (n < 100) continue;
                float[] ab2 = linreg(pts, n);
                float err = 0;
                for (int i = 0; i < n; i++) err += Math.abs(ab2[0] * pts[i][0] + ab2[1] - pts[i][1]);
                err /= n;
                if (bestR == null || err < bestR[2]) { bestR = new float[]{ab2[0], ab2[1], err}; bestIn = ch; }
            }
            String roughInfo = bestR == null ? "n/a" : String.format("in=%s: rough=%.3f*in%+.3f (meanAbsErr=%.4f)", bestIn, bestR[0], bestR[1], bestR[2]);

            // 3) metal 均值
            double mAvg = px.stream().mapToInt(p -> met.getRGB(p[0], p[1]) & 0xFF).average().orElse(0) / 255.0;
            // gstack 各通道均值（帮助识别语义）
            double mR = px.stream().mapToInt(p -> p[2]).average().orElse(0);
            double mG = px.stream().mapToInt(p -> p[3]).average().orElse(0);

            System.out.printf("slot alpha=%d n=%d | dye[ratio]=%s | %s | metal=%.4f | gR=%.0f gG=%.0f%n",
                slot, px.size(), dye, roughInfo, mAvg, mR, mG);
        }
    }

    static float med(List<Float> l) { return l.get(l.size() / 2); }
    static float[] linreg(float[][] p, int n) {
        double sx = 0, sy = 0, sxx = 0, sxy = 0;
        for (int i = 0; i < n; i++) { sx += p[i][0]; sy += p[i][1]; sxx += p[i][0] * p[i][0]; sxy += p[i][0] * p[i][1]; }
        double a = (n * sxy - sx * sy) / Math.max(1e-9, n * sxx - sx * sx);
        double b = (sy - a * sx) / n;
        return new float[]{(float) a, (float) b};
    }
    static BufferedImage img(String p) throws Exception { return ImageIO.read(new File(p)); }
}
