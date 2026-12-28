import com.atlanticpho.destiny2mod.client.render.PhotonHandTemporalPatch;
import com.atlanticpho.destiny2mod.client.render.WeaponHandTemporalState;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.irisshaders.iris.helpers.StringPair;
import net.irisshaders.iris.shaderpack.preprocessor.JcppProcessor;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/** CPU tests of production classes and installed Iris's actual preprocessing, no GL/context. */
public final class WeaponHandTemporalChecks {
    private static int checks;
    private static final Object WORLD = new Object(), OWNER = new Object(), MODEL = new Object(), ROOT = new Object();
    private static void check(boolean ok, String why) { checks++; if (!ok) throw new AssertionError(why); }
    private static void close(float a, float b, String why) { check(Math.abs(a-b) < 0.00008f, why + ": " + a + " vs " + b); }
    private static void capture(WeaponHandTemporalState s, long frame, Matrix4fc m) {
        s.capture(frame, WORLD, OWNER, MODEL, ROOT, 0, "gun/instance-1", m);
    }
    private static Matrix4f clip(float fov, float yaw, float z) {
        return new Matrix4f().perspective((float)Math.toRadians(fov), 2560f/1369f, 0.05f, 512f)
            .scale(1,1,0.125f).translate(0.04f,-0.08f,z).rotateY(yaw).rotateX(0.1f);
    }
    private static void sameProjected(Matrix4fc map, Matrix4fc oldClip, Matrix4fc newClip, Vector4f vertex) {
        Vector4f old = oldClip.transform(new Vector4f(vertex));
        Vector4f now = newClip.transform(new Vector4f(vertex));
        Vector4f mapped = map.transform(now);
        close(mapped.x/mapped.w, old.x/old.w, "history x");
        close(mapped.y/mapped.w, old.y/old.w, "history y");
        close(mapped.z/mapped.w, old.z/old.w, "history z");
    }
    private static void matrixChecks() {
        var s = new WeaponHandTemporalState();
        Matrix4f old = clip(48.210607f, .08f, -.2f), now = clip(20.114293f, -.1f, -.1f);
        capture(s, 10, old); check(!s.valid(10), "first capture invalid");
        capture(s, 11, now); check(s.valid(11), "adjacent same instance valid");
        for (int i = 0; i < 60; i++) sameProjected(s.matrix(), old, now,
            new Vector4f((i%5-.5f)*.02f, (i%7-2)*.025f, -.5f-i*.01f, 1));
        check(!s.valid(12), "cannot read prior-frame snapshot");
        capture(s, 11, new Matrix4f(now)); check(s.valid(11), "same-pose duplicate does not advance");
        capture(s, 11, clip(30, 0, -.2f)); check(!s.valid(11), "different same-frame pose invalidates");
        capture(s, 13, now); check(!s.valid(13), "frame gap invalidates");
        capture(s, 14, now); check(s.valid(14), "recovery only on fresh adjacent frame");
        new Matrix4f(s.matrix()).zero(); check(s.matrix().equals(new Matrix4f(), .0001f), "matrix getter defensive copy");
        s.capture(15,WORLD,OWNER,MODEL,ROOT,1,"gun/instance-1",now); check(!s.valid(15), "slot switch invalidates");
        s.capture(16,WORLD,OWNER,MODEL,ROOT,1,"gun/instance-2",now); check(!s.valid(16), "weapon instance switch invalidates");
        s.capture(17,new Object(),OWNER,MODEL,ROOT,1,"gun/instance-2",now); check(!s.valid(17), "world switch invalidates");
        s.capture(18,WORLD,new Object(),MODEL,ROOT,1,"gun/instance-2",now); check(!s.valid(18), "owner switch invalidates");
        s.capture(19,WORLD,OWNER,new Object(),ROOT,1,"gun/instance-2",now); check(!s.valid(19), "model switch invalidates");
        s.capture(20,WORLD,OWNER,MODEL,new Object(),1,"gun/instance-2",now); check(!s.valid(20), "root switch invalidates");
        capture(s, 21, new Matrix4f().zero()); check(!s.valid(21), "singular capture invalid");
        capture(s, 22, new Matrix4f().m00(Float.NaN)); check(!s.valid(22), "nonfinite capture invalid");
        s.capture(23,WORLD,OWNER,MODEL,ROOT,0,"",now); check(!s.valid(23), "unidentified weapon invalid");
        capture(s, -1, now); check(!s.valid(-1), "uninitialized frame invalid");
        capture(s, 24, old); old.zero(); capture(s, 25, now);
        check(s.valid(25), "capture defensive copy");
        // Native Photon resolved-history convention: static root remains zero velocity,
        // whatever current jitter; changed root maps unjittered pixel then restores it.
        var stable = new WeaponHandTemporalState(); Matrix4f fixed = clip(48.210607f, 0, -.2f);
        capture(stable, 1, fixed); capture(stable, 2, fixed);
        float jitterX = .66f*.5f/2560f, jitterY = -.66f*.3f/2560f;
        var ndc = new Vector4f(.7f+jitterX,.2f+jitterY,.05f,1);
        var unjittered = new Vector4f(ndc.x-jitterX,ndc.y-jitterY,ndc.z,1);
        var previous = stable.matrix().transform(unjittered);
        close(previous.x/previous.w+jitterX,ndc.x,"stationary jitter has no spurious velocity x");
        close(previous.y/previous.w+jitterY,ndc.y,"stationary jitter has no spurious velocity y");
        // The original camera reprojection gives a false displacement even for fixed root.
        var source = new Matrix4f().perspective((float)Math.toRadians(70),2560f/1369f,.05f,512f);
        var worldCameraMap = new Matrix4f(source).rotateY((float)Math.toRadians(1)).mul(new Matrix4f(source).invert());
        var wrong = worldCameraMap.transform(new Vector4f(0,0,.05f,1));
        check(Math.abs(wrong.x/wrong.w)*1280 > 16.9f,"source camera rotation predicts false fixed-hand history shift");
    }
    private static void sourceChecks(Path rawPath) throws Exception {
        String expanded = Files.readString(rawPath);
        String source = JcppProcessor.glslPreprocessSource(expanded,
            List.of(new StringPair("IS_IRIS","1"), new StringPair("MC_VERSION","12101")));
        Files.writeString(Path.of(rawPath + ".jcpp.glsl"), source);
        String patched = PhotonHandTemporalPatch.patch(source);
        check(patched != source && PhotonHandTemporalPatch.patched(patched), "actual Iris-preprocessed Photon source recognized: " + rawPath);
        check(PhotonHandTemporalPatch.patch(patched) == patched, "idempotent source patch");
        check(patched.contains("current_ndc.xy -= current_jitter;"),"removes current jitter before root inverse");
        check(patched.contains("old_clip.xy / old_clip.w + current_jitter"),"restores same jitter for resolved history convention");
        check(patched.contains("catmull_rom_filter_fast_rgb(colortex5, previous_uv, 0.6)"),"history sampler remains");
        check(patched.contains("neighborhood_clipping("),"source neighborhood clipping remains");
        for (String[] change : new String[][] {
            {"closest.z < hand_depth","closest.z > hand_depth"},
            {"scene_pos + camera_offset","scene_pos - camera_offset"},
            {"closest_scene, hand, is_lod","closest_scene, false, is_lod"},
            {"uniform sampler2D depthtex0;","uniform sampler2D depthtex9;"},
            {"taa_offset * 0.66","taa_offset * 0.75"},
            {"texelFetch(colortex0, texel, 0).rgb","texture(colortex0, uv).rgb"}
        }) {
            String bad = source.replace(change[0],change[1]);
            check(!bad.equals(source),"negative fixture actually alters source: " + change[0]);
            check(PhotonHandTemporalPatch.patch(bad) == bad,"unsupported contract left unchanged: " + change[0]);
        }
        String duplicate = source + "\nvoid main() {}\n";
        check(PhotonHandTemporalPatch.patch(duplicate) == duplicate,"duplicate main rejected");
        String comments = "/*"+source.replace("*/","* /")+"*/\nvoid main(){}\n";
        check(PhotonHandTemporalPatch.patch(comments) == comments,"commented fake contract rejected");
        String taau = JcppProcessor.glslPreprocessSource(expanded.replace("//#define TAAU", "#define TAAU"),
            List.of(new StringPair("IS_IRIS","1"),new StringPair("MC_VERSION","12101")));
        check(!taau.equals(source), "TAAU fixture actually differs");
        check(PhotonHandTemporalPatch.patch(taau) == taau, "TAAU different viewport convention rejected");
        Files.writeString(Path.of(rawPath + ".patched.glsl"),patched);
    }
    private static void offhandChecks() {
        var state = new WeaponHandTemporalState();
        check(state.offhandAllowed(10,WORLD,OWNER,true), "empty offhand needs no suppression event");
        check(!state.offhandAllowed(10,WORLD,OWNER,false), "visible nonempty offhand protected");
        capture(state,10,new Matrix4f());
        state.markOffhandSuppressed(10,WORLD,OWNER);
        check(state.offhandSuppressed(10,WORLD,OWNER), "actual cancellation enables same-frame witness");
        check(state.offhandAllowed(10,WORLD,OWNER,false), "cancelled nonempty offhand allowed");
        check(!state.offhandAllowed(11,WORLD,OWNER,false), "prior-frame cancellation cannot cover visible offhand");
        check(!state.offhandAllowed(10,new Object(),OWNER,false), "world change cannot reuse cancellation");
        check(!state.offhandAllowed(10,WORLD,new Object(),false), "owner change cannot reuse cancellation");
        capture(state,11,new Matrix4f());
        check(state.valid(11), "nonempty offhand does not erase adjacent root history");
        check(!state.offhandAllowed(11,WORLD,OWNER,false), "retained root history does not bypass visible offhand guard");
        state.markOffhandSuppressed(11,WORLD,OWNER);
        check(state.offhandAllowed(11,WORLD,OWNER,false), "fresh actual cancellation permits retained valid history");
        state.clear();
        check(!state.offhandSuppressed(11,WORLD,OWNER), "clear removes cancellation ownership");
        state.markOffhandSuppressed(0,WORLD,OWNER);
        check(!state.offhandSuppressed(0,WORLD,OWNER), "uninitialized frame cannot record cancellation");
        state.markOffhandSuppressed(12,null,OWNER);
        check(!state.offhandAllowed(12,WORLD,OWNER,false), "missing world cannot record cancellation");
        state.markOffhandSuppressed(12,WORLD,null);
        check(!state.offhandAllowed(12,WORLD,OWNER,false), "missing owner cannot record cancellation");
    }
    public static void main(String[] args) throws Exception {
        Class<?> builder = Class.forName("net.irisshaders.iris.gl.program.ProgramBuilder", false, WeaponHandTemporalChecks.class.getClassLoader());
        Class<?> frequency = Class.forName("net.irisshaders.iris.gl.uniform.UniformUpdateFrequency", false, WeaponHandTemporalChecks.class.getClassLoader());
        check(builder.getMethod("uniform1b", frequency, String.class, java.util.function.BooleanSupplier.class) != null,
            "installed Iris reflected BooleanSupplier method exists");
        check(builder.getMethod("uniformMatrix", frequency, String.class, java.util.function.Supplier.class) != null,
            "installed Iris reflected Matrix4fc Supplier method exists");
        check(PhotonHandTemporalPatch.patch(null) == null,"null unchanged");
        String unknown = "#version 330\nvoid main(){}";
        check(PhotonHandTemporalPatch.patch(unknown) == unknown,"unknown pack unchanged");
        matrixChecks(); offhandChecks(); for(String p : args) sourceChecks(Path.of(p));
        System.out.println("WeaponHandTemporalChecks passed " + checks + " checks; CPU source/math only");
    }
}
