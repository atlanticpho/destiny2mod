import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/** 可视化 80D0DADE 的未染色区域（白=未染/原厂, 黑=被shader改变, 红=uv空白） */
public class VizUnchanged {
    public static void main(String[] a) throws Exception {
        String base = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/";
        String tex = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/Textures/";
        BufferedImage albedo = ImageIO.read(new File(tex + "80D0DADE_albedo.png"));
        BufferedImage fin = ImageIO.read(new File(base + "80D0DADE_Bake_Color+AO.png"));
        BufferedImage gstack = ImageIO.read(new File(tex + "80D0DADE_gstack.png"));
        BufferedImage out = new BufferedImage(albedo.getWidth(), albedo.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < albedo.getHeight(); y++)
            for (int x = 0; x < albedo.getWidth(); x++) {
                int g = gstack.getRGB(x, y);
                boolean blank = (g & 0x00FFFFFF) == 0 && ((g >>> 24) & 0xFF) == 0;
                if (blank) { out.setRGB(x, y, 0xFF0000); continue; }
                int pa = albedo.getRGB(x, y), pf = fin.getRGB(x, y);
                int d = Math.abs(((pa >> 16) & 0xFF) - ((pf >> 16) & 0xFF))
                      + Math.abs(((pa >> 8) & 0xFF) - ((pf >> 8) & 0xFF))
                      + Math.abs((pa & 0xFF) - (pf & 0xFF));
                out.setRGB(x, y, d < 24 ? 0xFFFFFF : 0x000000);
            }
        File f = new File("E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/mc/viz_unchanged_80D0DADE.png");
        ImageIO.write(out, "png", f);
        System.out.println("saved " + f.getAbsolutePath());
    }
}
