import java.nio.file.*;

public class Cp {
    public static void main(String[] a) throws Exception {
        // E:\命运2模型素材\Mindbender_s_Ambition\raw\Mindbender_s_Ambition.obj
        String src = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw/Mindbender_s_Ambition.obj";
        Path dst = Paths.get("E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb.obj");
        Files.createDirectories(dst.getParent());
        Files.copy(Paths.get(src), dst, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("copied " + Files.size(dst) + " bytes");
    }
}
