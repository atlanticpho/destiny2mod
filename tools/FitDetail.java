import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * V2 公式拟合：final = lerp(albedo, detailTiled, blend) ？
 * 用 80CFE814 部件（Index0, armor primary, detailblend=0.8018, scale=0.7）对照烘焙结果。
 */
public class FitDetail {
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }

    public static void main(String[] a) throws Exception {
        String tex = "E:/D2RIPPER/DARE OUTPUT/Coney Pink Print/Textures";
        String bake = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out";
        BufferedImage albedo = ImageIO.read(new File("E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures/80CFE814_albedo.png"));
        BufferedImage detail = ImageIO.read(new File(tex, "80A73F2F.png"));
        BufferedImage gstack = ImageIO.read(new File("E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures/80CFE814_gstack.png"));
        BufferedImage fin = ImageIO.read(new File(bake, "80CFE814_Final Output.png"));
        int S = albedo.getWidth();
        int dS = detail.getWidth();
        float scale = 0.7f;
        float blend = 0.8018f;

        // 变体: b) lerp(albedo, detail, blend); c) lerp(albedo, albedo*detail*k, blend); d) mix with dye first
        double errB = 0, errD = 0; int n = 0, cnt = 0;
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                int g = gstack.getRGB(x, y);
                if ((g & 0x00FFFFFF) == 0) continue;
                int pa = albedo.getRGB(x, y);
                float aR = s2l((pa >> 16) & 0xFF), aG = s2l((pa >> 8) & 0xFF), aB = s2l(pa & 0xFF);
                if (aR < 0.02f && aG < 0.02f && aB < 0.02f) continue;
                // detail 平铺采样（UV*scale wrap）
                int dx = (int) ((x / (float) S) * scale * dS) % dS;
                int dy = (int) ((y / (float) S) * scale * dS) % dS;
                if (dx < 0) dx += dS;
                if (dy < 0) dy += dS;
                int pd = detail.getRGB(dx, dy);
                float dR = s2l((pd >> 16) & 0xFF), dG = s2l((pd >> 8) & 0xFF), dB = s2l(pd & 0xFF);
                int pf = fin.getRGB(x, y);
                float fR = s2l((pf >> 16) & 0xFF), fG = s2l((pf >> 8) & 0xFF), fB = s2l(pf & 0xFF);

                // b) lerp(albedo, detail, blend)
                float eR = aR + (dR - aR) * blend, eG = aG + (dG - aG) * blend, eB = aB + (dB - aB) * blend;
                errB += Math.abs(eR - fR) + Math.abs(eG - fG) + Math.abs(eB - fB);
                // c) lerp(albedo, albedo*detail*2, blend)  (multiply detail)
                float mR = Math.min(1, aR * dR * 2), mG = Math.min(1, aG * dG * 2), mB = Math.min(1, aB * dB * 2);
                float hR = aR + (mR - aR) * blend, hG = aG + (mG - aG) * blend, hB = aB + (mB - aB) * blend;
                errD += Math.abs(hR - fR) + Math.abs(hG - fG) + Math.abs(hB - fB);
                n++; cnt++;
            }
        System.out.printf("pixels=%d  err[lerp-detail]=%.4f  err[mul-detail]=%.4f  (per-channel-sum avg)%n",
            n, errB / n, errD / n);
        // 也统计 detail 贴图平均色，判断它是不是亮粉
        long sr = 0, sg = 0, sb2 = 0;
        for (int y = 0; y < dS; y += 4)
            for (int x = 0; x < dS; x += 4) {
                int p = detail.getRGB(x, y);
                sr += (p >> 16) & 0xFF; sg += (p >> 8) & 0xFF; sb2 += p & 0xFF;
            }
        int cnt2 = (dS / 4) * (dS / 4);
        System.out.printf("detail avg RGB: %.0f,%.0f,%.0f%n", sr / (double) cnt2, sg / (double) cnt2, sb2 / (double) cnt2);
        // final vs albedo 平均亮度对比
        long sf = 0, sa = 0; int cn = 0;
        for (int y = 0; y < S; y += 4)
            for (int x = 0; x < S; x += 4) {
                if ((gstack.getRGB(x, y) & 0xFFFFFF) == 0) continue;
                sf += (fin.getRGB(x, y) >> 16) & 0xFF;
                sa += (albedo.getRGB(x, y) >> 16) & 0xFF;
                cn++;
            }
        System.out.printf("final avg R=%.0f albedo avg R=%.0f (ratio %.2f)%n", sf / (double) cn, sa / (double) cn, sf / (double) sa);
    }
}
