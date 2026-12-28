import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/** 验证: gstack.alpha==0 是否对应"未染色"区域 */
public class VerifyMask {
    public static void main(String[] a) throws Exception {
        String base = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/";
        String tex = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures/";
        BufferedImage albedo = ImageIO.read(new File(tex + "80D0DADE_albedo.png"));
        BufferedImage fin = ImageIO.read(new File(base + "80D0DADE_Bake_Color+AO.png"));
        BufferedImage gstack = ImageIO.read(new File(tex + "80D0DADE_gstack.png"));
        int w = albedo.getWidth(), h = albedo.getHeight();
        int[][] c = new int[2][2];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int g = gstack.getRGB(x, y);
                boolean blank = (g & 0x00FFFFFF) == 0 && ((g >>> 24) & 0xFF) == 0;
                if (blank) continue;
                boolean a0 = ((g >>> 24) & 0xFF) == 0;
                int pa = albedo.getRGB(x, y), pf = fin.getRGB(x, y);
                int d = Math.abs(((pa >> 16) & 0xFF) - ((pf >> 16) & 0xFF))
                      + Math.abs(((pa >> 8) & 0xFF) - ((pf >> 8) & 0xFF))
                      + Math.abs((pa & 0xFF) - (pf & 0xFF));
                boolean unc = d < 24;
                c[a0 ? 1 : 0][unc ? 1 : 0]++;
            }
        System.out.println("80D0DADE 混淆矩阵 (行=alpha0, 列=unchanged):");
        System.out.println("alpha0 & unchanged : " + c[1][1]);
        System.out.println("alpha0 & changed   : " + c[1][0]);
        System.out.println("alphaN & unchanged : " + c[0][1]);
        System.out.println("alphaN & changed   : " + c[0][0]);
        double acc = (c[1][1] + c[0][0]) * 100.0 / (c[1][1] + c[1][0] + c[0][1] + c[0][0]);
        System.out.printf("吻合率 %.1f%%%n", acc);
    }
}
