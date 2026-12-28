import java.nio.file.*;
public class Cp4 {
    public static void main(String[] a) throws Exception {
        String src = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw/Mindbender_s_Ambition_color.png";
        Path dst = Paths.get("E:/D2RIPPER/DARE OUTPUT/GearOutput1/atlas_work/mb_color.png");
        Files.copy(Paths.get(src), dst, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("copied " + Files.size(dst));
    }
}
