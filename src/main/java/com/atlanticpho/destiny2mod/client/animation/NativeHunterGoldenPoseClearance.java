package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile;
import java.util.Map;
import java.util.Arrays;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Golden-only MC contact/framing geometry, after the complete original rig.
 * Original surface, head angles and hand orientation remain inputs. */
public final class NativeHunterGoldenPoseClearance {
    public record Surface(float[] locatorBlocks,Vector3f forwardInLocator,float[] framingLocatorBlocks) {
        public Surface(float[] points,Vector3f forward){this(points,forward,null);}
    }
    public record Result(Vector3f deltaPixels,float physicalPixels,float beforeVisible,
                         float afterVisible,int vertices,boolean solved,Vector3f shoulderShift) {
        Result shifted(Vector3f shift){return new Result(deltaPixels,physicalPixels,beforeVisible,afterVisible,vertices,solved,shift);}
    }
    private static final float[] LO={-4.5f,-8.5f,-4.5f},HI={4.5f,.5f,4.5f};
    private static final float RAD=(float)Math.PI/180,RENDER_SCALE=.9375f;
    private static final String[] INPUTS={"head.rotation","head.position","rightArm.position","rightArm.rotation","rightArm.joint_rotation",
        "leftArm.position","leftArm.rotation","leftArm.joint_rotation","weapon.rotation","weapon.mc_right_hand_anchor_pixels",
        "weapon.mc_left_hand_anchor_pixels","weapon.mc_source_grip_in_locator_blocks"};
    private static Quaternionf rotation(Map<String,float[]> p,String name){var a=p.get(name);return new Quaternionf().rotationZYX(a[2]*RAD,a[1]*RAD,a[0]*RAD);}
    /** Exact standard PlayerRenderer scale/origin; localRig head/arms are
     * siblings in both EmoteClient and GuardianClipTransform. */
    public static Vector3f cameraPixels(NativeThirdPersonCameraProfile.Sample sample,float eyeHeight,boolean crouching){
        return new Vector3f((float)sample.left()/RENDER_SCALE,
            (1.501f*RENDER_SCALE-(crouching?.125f:0)-eyeHeight-(float)sample.up())/RENDER_SCALE,
            -(float)sample.forward()/RENDER_SCALE).mul(16);
    }
    public static Result solve(Map<String,float[]> pose,Surface surface,Vector3f cameraPixels,
                               NativeThirdPersonCameraProfile.Sample camera,Matrix4f projection){
        return calculate(pose,surface,cameraPixels,camera,projection,true);
    }
    public static Result solvePhysical(Map<String,float[]> pose,Surface surface){
        return calculate(pose,surface,null,null,null,false);
    }
    private static Result calculate(Map<String,float[]> pose,Surface surface,Vector3f cameraPixels,
                               NativeThirdPersonCameraProfile.Sample camera,Matrix4f projection,boolean screenFraming){
        if(surface==null||surface.locatorBlocks()==null||surface.locatorBlocks().length==0)return null;
        for(String name:INPUTS){var v=pose.get(name);if(v==null||v.length!=3)return null;}
        // Only an actual current perspective may constrain the viewport. No
        // default/options FOV is substituted when a draw has not begun yet.
        if(projection!=null&&(!projection.isFinite()||Math.abs(projection.m33())>1e-5f||projection.m00()<=0||projection.m11()<=0))projection=null;
        var shoulder=pose.get("rightArm.position");var head=pose.get("head.position");
        var weapon=rotation(pose,"weapon.rotation");
        var upper=rotation(pose,"rightArm.rotation");var elbow=rotation(pose,"rightArm.joint_rotation");
        var right=new Vector3f(pose.get("weapon.mc_right_hand_anchor_pixels"));
        var grip=new Vector3f(pose.get("weapon.mc_source_grip_in_locator_blocks")).mul(16);
        var attachment=new Matrix4f().translate(shoulder[0]-5,shoulder[1]+2,shoulder[2])
                .rotate(upper).translate(0,4,0).rotate(elbow).translate(0,-4,0)
                .translate(right.sub(weapon.transform(grip))).rotate(weapon);
        var headRotation=rotation(pose,"head.rotation");
        var headInverse=new Matrix4f().translate(head[0],head[1],head[2]).rotate(headRotation).invert();
        var direction=attachment.transformDirection(new Vector3f(surface.forwardInLocator())).normalize();
        var headAttachment=headInverse.mul(attachment,attachment);
        var origin=screenFraming?headInverse.transformPosition(new Vector3f(cameraPixels)):null;
        var viewForward=screenFraming?headInverse.transformDirection(new Vector3f(0,-(float)camera.directionUp(),-(float)camera.directionForward())).normalize():null;
        var viewRight=screenFraming?headInverse.transformDirection(new Vector3f(-1,0,0)).normalize():null;
        var viewUp=screenFraming?headInverse.transformDirection(new Vector3f(0,-(float)camera.directionForward(),(float)camera.directionUp())).normalize():null;
        var source=surface.locatorBlocks();
        // Only a local view without a projection needs a second scan for the angular extent.
        float[] points=screenFraming&&projection==null?new float[source.length]:null;
        var point=new Vector3f();
        float[] min={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY};
        float[] max={Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
        float[] front=null;
        if(screenFraming&&surface.framingLocatorBlocks()!=null){
            var original=surface.framingLocatorBlocks();front=new float[original.length];
            for(int i=0;i<front.length;i+=3){
                headAttachment.transformPosition(point.set(original[i]*16,original[i+1]*16,original[i+2]*16));
                front[i]=point.x;front[i+1]=point.y;front[i+2]=point.z;
            }
        }
        var framing=screenFraming?new Framing(viewForward,viewRight,viewUp,projection,front):null;
        if(front!=null)framing.include(point.set(front[0],front[1],front[2]),origin);
        for(int i=0;i<source.length;i+=3){
            headAttachment.transformPosition(point.set(source[i]*16,source[i+1]*16,source[i+2]*16));
            if(points!=null){points[i]=point.x;points[i+1]=point.y;points[i+2]=point.z;}
            for(int axis=0;axis<3;axis++){float value=point.get(axis);min[axis]=Math.min(min[axis],value);max[axis]=Math.max(max[axis],value);}
            if(screenFraming)framing.include(point,origin);
        }
        var chosen=line(source.length/3,min,max,origin,headInverse.transformDirection(point.set(direction)),direction,framing);
        if(chosen.solved()&&chosen.deltaPixels().lengthSquared()==0)return chosen.shifted(new Vector3f());
        // Shoulder centers and the unshifted palms are constant across all seven candidate directions.
        var rightShoulder=right.set(shoulder).add(-5,2,0);
        var leftShoulder=new Vector3f(pose.get("leftArm.position")).add(5,2,0);
        var localRight=grip.set(pose.get("weapon.mc_right_hand_anchor_pixels")).sub(0,4,0);
        var localLeft=new Vector3f(pose.get("weapon.mc_left_hand_anchor_pixels")).sub(0,4,0);
        float rightLength=localRight.length(),leftLength=localLeft.length();
        var rightPalm=NativeSuperWristConstraint.palm(rightShoulder,upper,upper.mul(elbow,elbow),localRight);
        var leftUpper=rotation(pose,"leftArm.rotation");var leftElbow=rotation(pose,"leftArm.joint_rotation");
        var leftPalm=NativeSuperWristConstraint.palm(leftShoulder,leftUpper,leftUpper.mul(leftElbow,leftElbow),localLeft);
        var chosenShift=chosen.solved()?NativeSuperWristConstraint.goldenContactShoulderShift(rightShoulder,leftShoulder,rightPalm,leftPalm,
                rightLength,leftLength,chosen.deltaPixels(),localRight,localLeft):null;
        float bestShift=chosenShift==null?Float.POSITIVE_INFINITY:chosenShift.lengthSquared();
        if(bestShift<1e-8f)return chosen.shifted(chosenShift);
        var envelope=points==null?null:extent(points,origin,headInverse.transformDirection(point.set(chosen.deltaPixels())),viewForward,viewRight,viewUp,new Vector3f());
        var screen=points==null?null:new Vector3f();
        // Head-face normals also admit a lower contact with the same original
        // gun orientation. Prefer a fixed shoulder solution, then the shortest
        // completed-contact translation, over pulling the sleeve off the body.
        for(int axis=0;axis<3;axis++)for(int sign=-1;sign<=1;sign+=2){
            var candidateDirection=new Vector3f().setComponent(axis,sign);headRotation.transform(candidateDirection);
            var candidate=line(source.length/3,min,max,origin,headInverse.transformDirection(point.set(candidateDirection)),candidateDirection,framing);
            if(!candidate.solved())continue;
            if(envelope!=null){
                extent(points,origin,headInverse.transformDirection(point.set(candidate.deltaPixels())),viewForward,viewRight,viewUp,screen);
                if(screen.x>envelope.x+1e-5f||screen.y>envelope.y+1e-5f)continue;
            }
            var shift=NativeSuperWristConstraint.goldenContactShoulderShift(rightShoulder,leftShoulder,rightPalm,leftPalm,
                    rightLength,leftLength,candidate.deltaPixels(),localRight,localLeft);
            if(shift==null)continue;float cost=shift.lengthSquared();
            if(cost<bestShift-1e-6f||Math.abs(cost-bestShift)<1e-6f&&candidate.deltaPixels().lengthSquared()<chosen.deltaPixels().lengthSquared()){
                chosen=candidate;chosenShift=shift;bestShift=cost;
            }
        }
        return chosen.shifted(chosenShift);
    }
    private static Vector3f extent(float[] points,Vector3f origin,Vector3f delta,Vector3f forward,Vector3f right,Vector3f up,Vector3f p){
        float x=0,y=0;
        for(int i=0;i<points.length;i+=3){
            p.set(points[i],points[i+1],points[i+2]).add(delta).sub(origin);float depth=p.dot(forward);
            if(depth<=0)return p.set(Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,0);
            x=Math.max(x,Math.abs(p.dot(right)/depth));y=Math.max(y,Math.abs(p.dot(up)/depth));
        }
        return p.set(x,y,0);
    }
    private static final class Framing {
        private final Vector3f forward,right,up;
        private final Matrix4f projection;
        private final float[] minima,front;
        private final Vector4f clip;
        private final float scale=RENDER_SCALE/16;
        Framing(Vector3f forward,Vector3f right,Vector3f up,Matrix4f projection,float[] front){
            this.forward=forward;this.right=right;this.up=up;this.projection=projection;this.front=front;
            minima=new float[projection==null?1:7];Arrays.fill(minima,Float.POSITIVE_INFINITY);
            clip=projection==null?null:new Vector4f();
        }
        void include(Vector3f point,Vector3f origin){
            point.sub(origin);float depth=point.dot(forward)*scale;
            minima[0]=Math.min(minima[0],depth-.1f);
            if(projection==null)return;
            projection.transform(clip.set(point.dot(right)*scale,point.dot(up)*scale,-depth,1));
            minima[1]=Math.min(minima[1],clip.w-clip.x);
            minima[2]=Math.min(minima[2],clip.w+clip.x);
            minima[3]=Math.min(minima[3],clip.w-clip.y);
            minima[4]=Math.min(minima[4],clip.w+clip.y);
            minima[5]=Math.min(minima[5],clip.w+clip.z);
            minima[6]=Math.min(minima[6],clip.w-clip.z);
        }
    }
    private static Result line(int vertices,float[] min,float[] max,Vector3f origin,
                               Vector3f headDirection,Vector3f direction,Framing framing){
        boolean separated=false;for(int axis=0;axis<3;axis++)separated|=max[axis]<LO[axis]||min[axis]>HI[axis];
        float physical=0;
        if(!separated){
            physical=Float.POSITIVE_INFINITY;
            for(int axis=0;axis<3;axis++){
                float d=headDirection.get(axis);if(Math.abs(d)<1e-6f)continue;
                float distance=(d>0?HI[axis]+1-min[axis]:LO[axis]-1-max[axis])/d;
                if(distance>=0)physical=Math.min(physical,distance);
            }
        }
        // Clip inequalities are linear in a shared translation. Bound this direction once.
        float first=0,last=Float.POSITIVE_INFINITY;
        if(framing!=null){
            float depth=headDirection.dot(framing.forward)*framing.scale;
            var clip=framing.clip;
            if(clip!=null)framing.projection.transform(clip.set(headDirection.dot(framing.right)*framing.scale,
                    headDirection.dot(framing.up)*framing.scale,-depth,0));
            for(int i=0;i<framing.minima.length;i++){
                float slope=switch(i){
                    case 0->depth;
                    case 1->clip.w-clip.x;
                    case 2->clip.w+clip.x;
                    case 3->clip.w-clip.y;
                    case 4->clip.w+clip.y;
                    case 5->clip.w+clip.z;
                    default->clip.w-clip.z;
                };
                float value=framing.minima[i];
                if(Math.abs(slope)<1e-8f){
                    if(value<0){first=Float.POSITIVE_INFINITY;last=Float.NEGATIVE_INFINITY;break;}
                }else if(slope>0)first=Math.max(first,-value/slope);else last=Math.min(last,-value/slope);
            }
        }
        first=Math.max(physical,first);
        if(framing==null){
            boolean solved=Float.isFinite(first);
            return new Result(solved?direction.mul(first):direction.zero(),physical,0,0,vertices,solved,null);
        }
        float before=frontVisible(framing.front,origin,headDirection,0);
        float after=Float.isFinite(first)?frontVisible(framing.front,origin,headDirection,first):1;
        float selected=first;boolean solved=Float.isFinite(first)&&first<=last&&after>=.5f;
        if(!solved&&Float.isFinite(first)&&first<last){
            float failed=first;
            for(int pixel=1;pixel<=32;pixel++){
                float candidate=Math.min(first+pixel,last);if(candidate<=failed)break;
                after=frontVisible(framing.front,origin,headDirection,candidate);
                if(after>=.5f){
                    float passed=candidate;
                    for(int refine=0;refine<12;refine++){
                        float middle=(failed+passed)*.5f;
                        if(frontVisible(framing.front,origin,headDirection,middle)>=.5f)passed=middle;else failed=middle;
                    }
                    selected=Math.min(last,(float)((Math.ceil(passed*256)+1)/256));after=frontVisible(framing.front,origin,headDirection,selected);solved=after>=.5f;break;
                }
                failed=candidate;
            }
        }
        return new Result(solved?direction.mul(selected):direction.zero(),physical,before,after,vertices,solved,null);
    }
    /** First point is the exact original muzzle, the remaining points are only
     * the front barrel. A blocked muzzle fails even if half the barrel clears. */
    private static float frontVisible(float[] points,Vector3f origin,Vector3f direction,float delta){
        if(points==null||points.length<6)return 1;
        int clear=0;
        for(int i=0;i<points.length;i+=3){
            float enter=Float.NEGATIVE_INFINITY,exit=Float.POSITIVE_INFINITY;
            for(int axis=0;axis<3;axis++){
                float start=origin.get(axis),d=points[i+axis]+direction.get(axis)*delta-start;
                if(Math.abs(d)<1e-8f){if(start<LO[axis]||start>HI[axis]){enter=Float.POSITIVE_INFINITY;exit=Float.NEGATIVE_INFINITY;break;}continue;}
                float a=(LO[axis]-start)/d,b=(HI[axis]-start)/d;
                enter=Math.max(enter,Math.min(a,b));exit=Math.min(exit,Math.max(a,b));
            }
            boolean blocked=exit>=Math.max(enter,0)&&enter<1&&exit>0;
            if(i==0&&blocked)return -1;
            if(i!=0&&!blocked)clear++;
        }
        return clear/(float)(points.length/3-1);
    }
    private NativeHunterGoldenPoseClearance(){}
}
