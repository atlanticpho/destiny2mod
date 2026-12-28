import com.atlanticpho.destiny2mod.client.animation.GuardianSocketFrames;
import com.atlanticpho.destiny2mod.client.animation.GuardianSocketFrames.Point;
import org.joml.Matrix4f;

/** Offline regression checks for the actual socket matrix/freshness implementation. */
public final class GuardianSocketChecks {
    private static int assertions;
    private static void check(boolean value,String message){assertions++;if(!value)throw new AssertionError(message);}
    private static void near(Point actual,Point expected,String message){check(actual.distanceSquared(expected)<1e-9,message+": "+actual+" != "+expected);}
    public static void main(String[] args){
        Point local=new Point(0,.5625,0),origin=new Point(29_999_999,72,-29_999_999);
        var limb=new Matrix4f().translation(2,3,-4).rotateZ((float)Math.PI/2);
        near(GuardianSocketFrames.transform(limb,local),new Point(1.4375,3,-4),"Final local limb rotation and translation");
        var view=new Matrix4f().rotationYXZ(.8f,-.3f,.1f);
        var inverse=new Matrix4f(view).invert();
        var cameraPoint=GuardianSocketFrames.transform(new Matrix4f(view).mul(limb),local);
        near(GuardianSocketFrames.worldPosition(inverse,cameraPoint,origin),new Point(30_000_000.4375,75,-30_000_003),"Third-person view inverse; precise large world origin");
        var fpLocal=new Matrix4f().translation(.4f,-.2f,-.7f).rotateX(.2f);
        var fpPose=new Matrix4f(inverse).mul(fpLocal); // GameRenderer.renderItemInHand preloads inverse(view).
        var fpCamera=GuardianSocketFrames.transform(new Matrix4f(view).mul(fpPose),local);
        near(fpCamera,GuardianSocketFrames.transform(fpLocal,local),"FP camera inverse is canceled exactly once");
        var fpWorld=GuardianSocketFrames.worldPosition(inverse,fpCamera,origin);
        near(fpWorld,GuardianSocketFrames.transform(fpPose,local).add(origin),"FP world/camera coordinates remain distinct");
        var elbow=new Matrix4f().translate(0,.25f,0).rotateX((float)Math.PI/2).translate(0,-.25f,0);
        near(GuardianSocketFrames.transform(elbow,local),new Point(0,.25,.3125),"Authored hinge rotates about four-pixel elbow");

        var frames=new GuardianSocketFrames<Object,Object,String,String>();
        Object actor=new Object(),replacement=new Object(),level=new Object(),otherLevel=new Object();
        Point zero=new Point(0,0,0),hand=new Point(.5,1,0);
        var a=frames.capture(actor,level,"third","hand",hand,hand,zero,1,10).orElseThrow();
        check(frames.current(actor,level,"third","hand",1,10,zero,true).isPresent(),"Current rendered socket missing");
        check(frames.current(replacement,level,"third","hand",1,10,zero,true).isEmpty(),"Entity ID reuse inherited previous instance");
        check(frames.current(actor,level,"first","hand",1,10,zero,true).isEmpty(),"View spaces mixed");
        var b=frames.capture(actor,level,"third","hand",new Point(.6,1,0),hand,zero,2,10.5).orElseThrow();
        check(a.continuity()==b.continuity(),"Consecutive render frames broke valid trail");
        var duplicate=frames.capture(actor,level,"third","hand",new Point(.6,1,0),hand,zero,2,10.5).orElseThrow();
        check(duplicate.continuity()==b.continuity(),"Repeated pass appended a false discontinuity");
        check(frames.current(actor,level,"third","hand",3,10.5,zero,true).isEmpty(),"Socket survived a non-rendered frame");
        var afterGap=frames.capture(actor,level,"third","hand",hand,hand,zero,4,11).orElseThrow();
        check(afterGap.continuity()!=b.continuity(),"Missing frame connected two trails");
        check(frames.current(actor,otherLevel,"third","hand",4,11,zero,true).isEmpty(),"Cross-dimension socket leaked");
        var newLevel=frames.capture(actor,otherLevel,"third","hand",hand,hand,zero,4,11).orElseThrow();
        check(newLevel.continuity()!=afterGap.continuity(),"New level reused continuity");
        check(frames.current(actor,otherLevel,"third","hand",4,11,zero,false).isEmpty(),"Invisible socket remained usable");
        var visible=frames.capture(actor,level,"third","hand",hand,hand,zero,5,12).orElseThrow();
        var teleport=frames.capture(actor,level,"third","hand",new Point(50,1,0),hand,new Point(50,0,0),6,13).orElseThrow();
        check(visible.continuity()!=teleport.continuity(),"Teleport generated a long ribbon");
        var endpointJump=frames.capture(actor,level,"third","hand",new Point(70,1,0),hand,new Point(50,0,0),7,14).orElseThrow();
        check(teleport.continuity()!=endpointJump.continuity(),"Wild endpoint jump generated a long ribbon");
        check(frames.current(actor,level,"third","hand",7,14,new Point(80,0,0),true).isEmpty(),"Teleport after capture retained stale attachment");
        var beforeClear=frames.capture(actor,level,"third","hand",hand,hand,zero,8,15).orElseThrow();
        frames.clear();
        var afterClear=frames.capture(actor,level,"third","hand",hand,hand,zero,9,16).orElseThrow();
        check(beforeClear.continuity()!=afterClear.continuity(),"Camera/reload clear reused continuity serial");
        var rewind=frames.capture(actor,level,"third","hand",hand,hand,zero,10,14).orElseThrow();
        check(rewind.continuity()!=afterClear.continuity(),"Time rewind connected old trail");
        check(frames.current(actor,level,"third","hand",10,17,zero,true).isEmpty(),"Tick-expired socket remained current");
        check(frames.capture(actor,level,"third","hand",new Point(Double.NaN,0,0),hand,zero,11,18).isEmpty(),"Nonfinite geometry accepted");
        frames.capture(actor,level,"third","hand",hand,hand,zero,11,18);
        frames.capture(actor,level,"third","hand",new Point(Double.NaN,0,0),hand,zero,11,18);
        check(frames.current(actor,level,"third","hand",11,18,zero,true).isEmpty(),"Invalid capture retained an earlier same-frame socket");
        frames.capture(actor,level,"third","hand",hand,hand,zero,11,18);
        frames.prune(14);
        check(frames.current(actor,level,"third","hand",11,18,zero,true).isEmpty(),"Pruned entity retained geometry");
        System.out.println("GuardianSocketChecks: "+assertions+" assertions passed");
    }
}
