import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class HueCheck2 {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }

    public static void main(String[] a) throws Exception {
        String tex = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures/";
        String bake = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/";
        BufferedImage albedo = ImageIO.read(new File(tex + "80D0DADE_albedo.png"));
        BufferedImage fin = ImageIO.read(new File(bake + "80D0DADE_Bake_Color+AO.png"));
        BufferedImage gstack = ImageIO.read(new File(tex + "80D0DADE_gstack.png"));
        int w = albedo.getWidth(), h = albedo.getHeight();
        // ??alpha ???: 0 / 1 / 4 / ???
        double[] skew = new double[4];
        int[] n = new int[4], tinted = new int[4], plain = new int[4];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int g = gstack.getRGB(x, y);
                boolean blank = (g & 0x00FFFFFF) == 0 && ((g >>> 24) & 0xFF) == 0;
                if (blank) continue;
                int al = (g >>> 24) & 0xFF;
                int grp = al == 0 ? 0 : al == 1 ? 1 : al == 4 ? 2 : 3;
                int pa = albedo.getRGB(x, y), pf = fin.getRGB(x, y);
                float ar = s2l((pa >> 16) & 0xFF), ag = s2l((pa >> 8) & 0xFF), ab = s2l(pa & 0xFF);
                if (ar < 0.02 || ag < 0.02 || ab < 0.02) continue;
                float fr = s2l((pf >> 16) & 0xFF), fg = s2l((pf >> 8) & 0xFF), fb = s2l(pf & 0xFF);
                float rR = fr / ar, rG = fg / ag, rB = fb / ab;
                float m = (rR + rG + rB) / 3;
                if (m < 0.01) continue;
                float sk = Math.abs(rR - m) + Math.abs(rG - m) + Math.abs(rB - m);
                skew[grp] += sk; n[grp]++;
                if (sk > 0.25) tinted[grp]++; else plain[grp]++;
            }
        String[] gn = {"alpha=0", "alpha=1", "alpha=4", "alpha=other"};
        for (int k = 0; k < 4; k++) {
            if (n[k] == 0) { System.out.println("  " + gn[k] + ": no px"); continue; }
            System.out.printf("  %s: n=%d avgSkew=%.3f tinted=%.0f%% plain=%.0f%%%n",
                gn[k], n[k], skew[k] / n[k], tinted[k] * 100.0 / n[k], plain[k] * 100.0 / n[k]);
        }
    }
}
