import java.nio.file.*;

public class Cp2 {
    public static void main(String[] a) throws Exception {
        String src = "E:/\u547d\u8fd02\u6a21\u578b\u7d20\u6750/Mindbender_s_Ambition/raw/Mindbender_s_Ambition_gstack_atlas.png";
        Path dst = Paths.get("C:/Users/Administrator/CodeBuddy/20260826005637/preview/gstack_atlas.png");
        Files.copy(Paths.get(src), dst, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("copied");
    }
}
