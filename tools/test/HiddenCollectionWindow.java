import java.lang.instrument.*;
import java.security.ProtectionDomain;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

/** Java 21 launch guard for the isolated collection smoke JVM only.
 * Runs before FML (including its early splash) and Minecraft mixins. */
public final class HiddenCollectionWindow implements ClassFileTransformer {
    private static final String GLFW = "org/lwjgl/glfw/GLFW";
    private static final Set<String> BLOCKED = Set.of(
        "glfwShowWindow", "glfwRestoreWindow", "glfwFocusWindow", "glfwMaximizeWindow",
        "glfwRequestWindowAttention", "glfwSetWindowMonitor", "glfwSetCursorPos",
        "glfwSetInputMode", "glfwSetCursor");

    public static void premain(String ignored, Instrumentation instrumentation) {
        if (!Boolean.getBoolean("destiny2mod.collectionBatchSmoke") && !Boolean.getBoolean("destiny2mod.isolatedAbilitySmoke"))
            throw new IllegalStateException("Expected collection smoke JVM");
        for (Class<?> c : instrumentation.getAllLoadedClasses())
            if (c.getName().equals("org.lwjgl.glfw.GLFW"))
                throw new IllegalStateException("GLFW already loaded");
        instrumentation.addTransformer(new HiddenCollectionWindow());
    }

    public byte[] transform(ClassLoader loader, String name, Class<?> type, ProtectionDomain domain, byte[] data) {
        if (!GLFW.equals(name)) return null;
        try {
            byte[] guarded = guard(data);
            System.err.println("[CollectionWindow] Hidden creation and input isolation installed");
            return guarded;
        } catch (Throwable problem) {
            // Instrumentation ignores exceptions. Reject class definition on failure.
            problem.printStackTrace();
            return new byte[0];
        }
    }

    static byte[] guard(byte[] data) {
        var reader = new ClassReader(data);
        var writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        Set<String> required = new HashSet<>(BLOCKED);
        required.add("nglfwCreateWindow");
        reader.accept(new ClassVisitor(ASM8, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String sig, String[] ex) {
                var method = super.visitMethod(access, name, desc, sig, ex);
                if (BLOCKED.contains(name) && desc.endsWith(")V")) {
                    required.remove(name);
                    method.visitCode();
                    method.visitInsn(RETURN);
                    method.visitMaxs(0, 0);
                    method.visitEnd();
                    return null;
                }
                if (!name.equals("nglfwCreateWindow") || !desc.equals("(IIJJJ)J")) return method;
                required.remove(name);
                return new MethodVisitor(ASM8, method) {
                    @Override public void visitCode() {
                        super.visitCode();
                        // GLFW_VISIBLE, GLFW_FOCUSED, GLFW_FOCUS_ON_SHOW
                        for (int hint : new int[]{131076, 131073, 131084}) {
                            visitLdcInsn(hint);
                            visitInsn(ICONST_0);
                            visitMethodInsn(INVOKESTATIC, GLFW, "glfwWindowHint", "(II)V", false);
                        }
                        // With earlyWindowControl disabled vanilla requests GL 3.2.
                        // Match this project's verified NeoForge GL 4.6 context.
                        for (int[] hint : new int[][]{{139266,4},{139267,6}}) {
                            visitLdcInsn(hint[0]);
                            visitLdcInsn(hint[1]);
                            visitMethodInsn(INVOKESTATIC, GLFW, "glfwWindowHint", "(II)V", false);
                        }
                        visitInsn(LCONST_0);
                        visitVarInsn(LSTORE, 4); // force windowed mode, null monitor
                    }
                };
            }
        }, 0);
        if (!required.isEmpty()) throw new IllegalStateException("Unsupported GLFW " + required);
        return writer.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        try (var jar = new java.util.jar.JarFile(args[0])) {
            var data = jar.getInputStream(jar.getJarEntry(GLFW + ".class")).readAllBytes();
            java.nio.file.Files.write(java.nio.file.Path.of(args[1]), guard(data));
        }
    }
}
