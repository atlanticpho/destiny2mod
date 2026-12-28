import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/** 按部件统计 Blender 烘焙对原厂 albedo 的改变程度 -> 找出"未染色"部件 */
public class PerPart {
    public static void main(String[] a) throws Exception {
        String base = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/";
        String tex = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures/";
        String[] parts = {"80CFE814", "80D0DADE", "80D0F011"};
        for (String p : parts) {
            BufferedImage albedo = ImageIO.read(new File(tex + p + "_albedo.png"));
            BufferedImage fin = ImageIO.read(new File(base + p + "_Bake_Color+AO.png"));
            BufferedImage gstack = ImageIO.read(new File(tex + p + "_gstack.png"));
            int w = albedo.getWidth(), h = albedo.getHeight();
            int unchanged = 0, changed = 0, black = 0;
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int g = gstack.getRGB(x, y);
                    if ((g & 0x00FFFFFF) == 0 && ((g >>> 24) & 0xFF) == 0) { black++; continue; }
                    int pa = albedo.getRGB(x, y), pf = fin.getRGB(x, y);
                    int d = Math.abs(((pa >> 16) & 0xFF) - ((pf >> 16) & 0xFF))
                          + Math.abs(((pa >> 8) & 0xFF) - ((pf >> 8) & 0xFF))
                          + Math.abs((pa & 0xFF) - (pf & 0xFF));
                    if (d < 24) unchanged++; else changed++;
                }
            int total = unchanged + changed;
            System.out.printf("%s: unchanged=%.0f%% changed=%.0f%% (of %d)%n",
                p, unchanged * 100.0 / total, changed * 100.0 / total, total);
        }
    }
}
