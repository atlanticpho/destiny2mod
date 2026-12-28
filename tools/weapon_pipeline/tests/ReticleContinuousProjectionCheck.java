import com.atlanticpho.destiny2mod.client.render.AdsReticleMotion;
import org.joml.Matrix4f;

/** Real production projection, with subpixel inputs at independent render rates.
 * This isolates reticle math; it does not claim the camera/frame sampler is tested.
 */
public final class ReticleContinuousProjectionCheck {
    private static int samples;
    private static float maxError;
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        for (int fps : new int[]{30, 60, 144, 240}) {
            for (float depth : new float[]{.1f, 1f, 4f}) {
                Matrix4f projection=new Matrix4f().perspective((float)Math.toRadians(55), 16f/9f, .05f, 100f);
                float previous=Float.NEGATIVE_INFINITY;
                for (int frame=0; frame<fps; frame++) {
                    float seconds=(float)frame/fps;
                    // Smaller than .01 model unit or a GUI pixel per frame;
                    // render frame frequency must not become a quantization grid.
                    float displacement=.0002f*seconds;
                    var actual=AdsReticleMotion.projectOffset(new Matrix4f().translate(0, displacement, 0), projection, depth);
                    float expected=projection.m11()*displacement/depth;
                    check(actual!=null && Float.isFinite(actual.y), "Finite offset");
                    float error=Math.abs(actual.y-expected);
                    maxError=Math.max(error,maxError);
                    check(error<1e-7f, "Scalar perspective mismatch");
                    check(actual.y>previous, "Flat/stepped reticle at "+fps+" fps frame "+frame);
                    previous=actual.y;
                    samples++;
                }
            }
        }
        check(AdsReticleMotion.projectOffset(new Matrix4f(),new Matrix4f(),0)==null,"Invalid depth");
        var projection=new Matrix4f().perspective((float)Math.toRadians(55),16f/9f,.05f,100f);
        var before=AdsReticleMotion.projectOffset(new Matrix4f().translation(.01f,.025f,.1f).rotateX(.03f),projection,.8f);
        float scale=38f/16;
        var after=AdsReticleMotion.projectOffset(new Matrix4f().translation(.01f*scale,.025f*scale,.1f*scale).rotateX(.03f),projection,.8f*scale);
        check(before!=null&&after!=null&&before.distance(after)<1e-6,"16 to 38 must preserve projected reticle motion");
        check(AdsReticleMotion.projectOffset(new Matrix4f().translate(0,0,5),new Matrix4f().perspective(1,1,.05f,100),1)==null,"Behind-eye pose");
        System.out.println("RETICLE_CONTINUOUS_PROJECTION PASS samples="+samples+" max_error="+maxError+" fps=30,60,144,240");
    }
}
