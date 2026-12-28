import com.atlanticpho.destiny2mod.client.animation.GuardianProjection;
import com.atlanticpho.destiny2mod.client.animation.GuardianSocketFrames.Point;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/** Offline checks against the real projection helper; no game, OpenGL context, or guessed FOV. */
public final class GuardianProjectionChecks {
    private static int assertions;
    private static void check(boolean value,String message){assertions++;if(!value)throw new AssertionError(message);}
    private static Vector4f vector(Point p){return new Vector4f((float)p.x(),(float)p.y(),(float)p.z(),1);}
    private static Point point(Vector4f v){return new Point(v.x/v.w,v.y/v.w,v.z/v.w);}
    private static Point project(Point p,Matrix4fc matrix){return point(vector(p).mul(matrix));}
    private static void near(Point actual,Point expected,String message){
        check(actual.distanceSquared(expected)<2e-9,message+": "+actual+" != "+expected);
    }
    private static Matrix4f perspective(float degrees){return new Matrix4f().perspective((float)Math.toRadians(degrees),16f/9,.05f,256);}
    public static void main(String[] args){
        var identity=new Matrix4f();var world=perspective(105);var hand=perspective(70);
        Point target=new Point(2,.6,-8);
        Point adjusted=GuardianProjection.worldEndpointInHandProjection(target,identity,world,hand).orElseThrow();
        near(project(adjusted,hand),project(target,world),"Different world/hand FOV preserves target NDC");
        check(adjusted.distanceSquared(target)>.1,"Unadjusted camera endpoint falsely accepted as aligned");
        // Float perspective inversion loses a few ulps of absolute depth; screen NDC is tested above.
        check(GuardianProjection.worldEndpointInHandProjection(target,identity,hand,hand).orElseThrow()
            .distanceSquared(target)<1e-8,"Equal projections preserve original camera point within 0.0001 block");

        var view=new Matrix4f().rotationYXZ(.75f,-.35f,.08f);
        Point worldRelative=point(vector(target).mul(new Matrix4f(view).invert()));
        var fullWorld=perspective(95).translate(.015f,-.01f,0).rotateZ(.07f).rotateX(.03f).scale(1.03f,.97f,1);
        var zoomHand=new Matrix4f().translate(.1f,-.02f,0).scale(1.1f).mul(hand);
        Point corrected=GuardianProjection.worldEndpointInHandProjection(worldRelative,view,fullWorld,zoomHand).orElseThrow();
        near(project(corrected,zoomHand),point(vector(worldRelative).mul(view).mul(fullWorld)),
            "View yaw/pitch/roll, world bob, screen distortion and hand zoom all preserved");
        var copiedView=new Matrix4f(view);var copiedWorld=new Matrix4f(fullWorld);var copiedHand=new Matrix4f(zoomHand);
        GuardianProjection.worldEndpointInHandProjection(worldRelative,view,fullWorld,zoomHand);
        check(view.equals(copiedView)&&fullWorld.equals(copiedWorld)&&zoomHand.equals(copiedHand),"Input matrices mutated");

        Point palm=new Point(.3,-.18,-.5);
        var cameraPose=GuardianProjection.inverse(view).orElseThrow();
        near(point(vector(palm).mul(cameraPose).mul(view)),palm,"Camera-space pose cancels only active global MVM");
        near(point(vector(palm).mul(cameraPose).mul(view).mul(hand)),project(palm,hand),"Palm remains at original hand-projected pixel");
        check(GuardianProjection.inFrontOfNearPlane(palm,hand),"Visible current hand rejected");
        check(!GuardianProjection.inFrontOfNearPlane(new Point(0,0,-.01),hand),"Hand ahead of near plane accepted");
        check(!GuardianProjection.inFrontOfNearPlane(new Point(0,0,1),hand),"Hand behind camera accepted");
        check(!GuardianProjection.inFrontOfNearPlane(new Point(Double.NaN,0,-1),hand),"Nonfinite source hand accepted");

        check(GuardianProjection.sameFrame(7,7,7),"Current world and hand rejected");
        check(!GuardianProjection.sameFrame(6,7,7),"Previous world matrix reused");
        check(!GuardianProjection.sameFrame(7,6,7),"Previous hand source reused");
        check(!GuardianProjection.sameFrame(-1,-1,-1),"Uninitialized frame accepted");
        check(GuardianProjection.worldEndpointInHandProjection(new Point(0,0,.5),identity,world,hand).isEmpty(),"Behind-camera world endpoint accepted");
        check(GuardianProjection.worldEndpointInHandProjection(new Point(0,0,-.01),identity,world,hand).isEmpty(),"World endpoint crosses near plane");
        check(GuardianProjection.worldEndpointInHandProjection(new Point(0,0,-300),identity,world,hand).isEmpty(),"World endpoint beyond far plane accepted");
        check(GuardianProjection.worldEndpointInHandProjection(new Point(Double.POSITIVE_INFINITY,0,-1),identity,world,hand).isEmpty(),"Nonfinite target accepted");
        check(GuardianProjection.worldEndpointInHandProjection(target,new Matrix4f().zero(),world,hand).isEmpty(),"Singular world view accepted");
        check(GuardianProjection.worldEndpointInHandProjection(target,identity,new Matrix4f().zero(),hand).isEmpty(),"Singular world projection accepted");
        check(GuardianProjection.worldEndpointInHandProjection(target,identity,world,new Matrix4f().zero()).isEmpty(),"Singular hand projection accepted");
        var nonfinite=new Matrix4f(hand).m00(Float.NaN);
        check(GuardianProjection.worldEndpointInHandProjection(target,identity,world,nonfinite).isEmpty(),"Nonfinite hand projection accepted");
        var reversedWorld=new Matrix4f(world).m23(1);
        check(GuardianProjection.worldEndpointInHandProjection(target,identity,reversedWorld,hand).isEmpty(),"Negative source clip w accepted");
        var reversedHand=new Matrix4f(hand).scale(-1,-1,-1);
        check(GuardianProjection.worldEndpointInHandProjection(target,identity,world,reversedHand).isEmpty(),"Projected endpoint behind hand camera accepted");
        check(GuardianProjection.inverse(new Matrix4f().zero()).isEmpty(),"Singular camera-space pose accepted");
        System.out.println("GuardianProjectionChecks: "+assertions+" assertions passed");
    }
}
