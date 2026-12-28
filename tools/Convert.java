import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 拼合三部件烘焙图 -> MC 三件套。
 * 输出: bake_out/mc/mindbender_coneypink.png(+_n/_s)
 * 验证: 与工具 color 的覆盖率对照（三部件烘焙区域应与工具 color 非零区域一致）
 */
public class Convert {
    public static void main(String[] a) throws Exception {
        String atlas = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/atlas";
        String raw = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw";
        String outDir = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/mc";
        new File(outDir).mkdirs();
        int S = 2048;
        String[] parts = {"80CFE814", "80D0DADE", "80D0F011"};

        BufferedImage refColor = ImageIO.read(new File(raw, "Mindbender_s_Ambition_color.png"));
        BufferedImage outD = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        BufferedImage outM = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        BufferedImage outR = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);

        long covered = 0, refCovered = 0;
        for (String p : parts) {
            BufferedImage d = ImageIO.read(new File(atlas, p + "_shader_diffuse.png"));
            BufferedImage m = ImageIO.read(new File(atlas, p + "_shader_metal.png"));
            BufferedImage r = ImageIO.read(new File(atlas, p + "_shader_rough.png"));
            for (int y = 0; y < S; y++)
                for (int x = 0; x < S; x++) {
                    int pd = d.getRGB(x, y);
                    if ((pd & 0x00FFFFFF) == 0) continue; // 该部件未覆盖
                    outD.setRGB(x, y, pd | 0xFF000000);
                    outM.setRGB(x, y, m.getRGB(x, y) | 0xFF000000);
                    outR.setRGB(x, y, r.getRGB(x, y) | 0xFF000000);
                    covered++;
                }
        }
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                if ((refColor.getRGB(x, y) & 0x00FFFFFF) != 0) refCovered++;

        System.out.printf("coverage: shader-baked=%d ref-color=%d (%.1f%%)%n", covered, refCovered, covered * 100.0 / Math.max(1, refCovered));

        // labPBR _s: R=255-rough, G=metal*229 (F0/metal 灰度), A=255
        BufferedImage s = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                int r = outR.getRGB(x, y) & 0xFF;
                int m = outM.getRGB(x, y) & 0xFF;
                int R = 255 - r;
                int G = Math.round(m / 255f * 229f);
                s.setRGB(x, y, (255 << 24) | (R << 16) | (G << 8));
            }

        BufferedImage nrm = ImageIO.read(new File(raw, "Mindbender_s_Ambition_normal.png"));
        ImageIO.write(outD, "png", new File(outDir, "mindbender_coneypink.png"));
        ImageIO.write(s, "png", new File(outDir, "mindbender_coneypink_s.png"));
        ImageIO.write(nrm, "png", new File(outDir, "mindbender_coneypink_n.png"));
        System.out.println("written to " + outDir);
        for (String f : new String[]{"mindbender_coneypink.png", "mindbender_coneypink_s.png", "mindbender_coneypink_n.png"})
            System.out.println("  " + f + " " + ImageIO.read(new File(outDir, f)).getWidth() + "px");
    }
}
