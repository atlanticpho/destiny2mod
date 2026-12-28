import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Blender 烘焙产物 -> MC/Iris labPBR 三件套。
 * 输入: atlas 目录的 <part>_shader_diffuse/metal/rough + raw 目录的 _normal
 * 输出: mc 目录的 mindbender_coneypink.png / _n.png / _s.png
 */
public class ToMc {
    public static void main(String[] a) throws Exception {
        String atlas = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/atlas";
        // E:\命运2模型素材\Mindbender_s_Ambition\raw\Mindbender_s_Ambition_normal.png
        String normalSrc = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw/Mindbender_s_Ambition_normal.png";
        String outDir = "E:/D2RIPPER/DARE OUTPUT/GearOutput1/bake_out/mc";
        new File(outDir).mkdirs();

        // 三部件在整合 UV 中各占独立区域，逐部件处理后合并到一张 2048
        // 简化：diffuse/metal/rough 三部件贴图尺寸一致（1024/1024/2048），但 obj 是一张整合 UV ——
        // 实际上工具烘的 color 是 2048 单张，而我们的部件烘焙是各部件子区域。需要按部件烘焙尺寸拼合。
        // 部件烘焙时 size 取自 albedo 图尺寸（80CFE814=1024, 80D0DADE=1024, 80D0F011=2048），
        // 而整合 UV 是 2048 —— 尺寸不一致的部件烘出来 UV 坐标已超出画布/错位。
        // 因此先检查各部件图的覆盖范围是否一致。
        BufferedImage d1 = ImageIO.read(new File(atlas + "/80CFE814_shader_diffuse.png"));
        BufferedImage d2 = ImageIO.read(new File(atlas + "/80D0DADE_shader_diffuse.png"));
        BufferedImage d3 = ImageIO.read(new File(atlas + "/80D0F011_shader_diffuse.png"));
        System.out.println("sizes: " + d1.getWidth() + " " + d2.getWidth() + " " + d3.getWidth());
        System.out.println("NOTE: see analysis output above");
    }
}
