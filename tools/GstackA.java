import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

public class GstackA {
    public static void main(String[] a) throws Exception {
        String dir = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures";
        for (String part : new String[]{"80CFE814", "80D0DADE", "80D0F011"}) {
            BufferedImage im = ImageIO.read(new File(dir + "/" + part + "_gstack.png"));
            boolean hasAlpha = im.getColorModel().hasAlpha();
            int w = im.getWidth(), h = im.getHeight();
            Map<Integer,Integer> aHist = new TreeMap<>();
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int p = im.getRGB(x, y);
                    int al = (p >>> 24) & 0xFF;
                    int rgb = p & 0x00FFFFFF;
                    if (rgb == 0 && al == 0) continue; // 空白区
                    aHist.merge(al, 1, Integer::sum);
                }
            StringBuilder sb = new StringBuilder(part + " hasAlpha=" + hasAlpha + " A分布: ");
            for (var e : aHist.entrySet()) {
                if (e.getValue() < 500) continue;
                sb.append(e.getKey()).append("(").append(Math.round(e.getValue() / 100.0) / 10.0).append("%) ");
            }
            System.out.println(sb);
        }
    }
}
