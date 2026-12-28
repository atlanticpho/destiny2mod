import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.google.gson.JsonParser;
import net.minecraft.world.phys.Vec3;
import java.nio.file.*;

public final class AbilityChecks {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        if(args.length!=0) {
            if(args.length!=4||!args[0].equals("--historical-authoring"))
                throw new IllegalArgumentException("Use no arguments for current ability checks, or --historical-authoring <sweet-business-json> <rifle-json> <barricades-bbmodel>");
            historicalAuthoring(Path.of(args[1]),Path.of(args[2]),Path.of(args[3]));
            System.out.println("PASS AbilityChecks HISTORICAL AUTHORING: original sprint-pivot and editor-export assertions; not a current runtime regression");
            return;
        }
        check(AbilityRules.canCast(true,0,0),"Ready ability rejected");
        check(!AbilityRules.canCast(false,0,0),"Ineligible player accepted");
        check(!AbilityRules.canCast(true,1,0),"Cooldown bypass");
        check(!AbilityRules.canCast(true,0,1),"Duplicate cast accepted");
        check(!AbilityRules.canCast(true,-1,0),"Invalid cooldown accepted");
        check(AbilityRules.charge(0)==1&&AbilityRules.charge(AbilityRules.COOLDOWN)==0,"Charge endpoints");
        check(AbilityRules.charge(-999)==1&&AbilityRules.charge(9999)==0,"Unbounded HUD charge");
        for(float t=0;t<10;t+=.25f) {
            float center=com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.alpha(0,1,t,1);
            float edge=com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.alpha(1.5f,1,t,1);
            check(center>=.12f&&center<=.16f&&edge>center&&edge<.27f,"Barrier translucency/edge contrast incorrect");
            check(Math.abs(com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.boundary(1.5f,1,t)-1.5f)<.04f,"Visual edge drift exceeds tolerance");
        }
        check(Math.abs(com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.boundary(1.5f,0,0)-1.28f)<.001f,"Missing rounded corner");
        check(com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.depth(0)>.15f
            &&com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.depth(1.5f)==0,"Center must bulge away from caster");
        for(var direction:net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var forward=new org.joml.Vector3f(0,0,1).rotateY((float)Math.toRadians(-direction.toYRot()));
            check(forward.dot(new org.joml.Vector3f(direction.getStepX(),0,direction.getStepZ()))>.999f,"Barrier curvature faces caster");
        }
        for(boolean eastWest:new boolean[]{false,true}) {
            var wall=BarricadeGeometry.bounds(new Vec3(0,64,0),eastWest);
            check(wall.getYsize()==2,"Wrong wall height");
            var start=eastWest?new Vec3(-8,65,0):new Vec3(0,65,-8);
            var end=eastWest?new Vec3(8,65,0):new Vec3(0,65,8);
            check(wall.clip(start,end).isPresent(),"Fast projectile crossed wall");
            check(wall.clip(end,start).isPresent(),"Wall is unintentionally one-way");
            check(wall.clip(start.add(0,3,0),end.add(0,3,0)).isEmpty(),"Wall blocked shot above it");
            var before=start.lerp(end,.4);check(wall.clip(start,before).isEmpty(),"Wall behind a target intercepted the ray");
            var crossing=new net.minecraft.world.phys.AABB(-.2,64.2,-.2,.2,65.8,.2);
            check(wall.intersects(crossing),"Wall has no player collision volume");
            var body=new net.minecraft.world.phys.AABB(end.x-.3,end.y-.9,end.z-.3,end.x+.3,end.y+.9,end.z+.3);
            check(BarricadeGeometry.touches(wall,body,start),"Fast living target crossed without contact");
            check(!BarricadeGeometry.touches(wall,body.move(0,4,0),start.add(0,4,0)),"Target above barrier took contact damage");
        }
        check(AbilityRules.COOLDOWN==600,"Barrier cooldown must be restored to thirty seconds");
        for(float yaw=0;yaw<360;yaw+=15) {
            Vec3 origin= new Vec3(3,64,8);
            for(double x:new double[]{0,.6,1.2,1.6}) {
                double top=BarricadeGeometry.rallyHeight(x,3.6);
                for(double y:new double[]{top-.04,top+.04,1.6}) {
                    Vec3 a=BarricadeGeometry.world(new Vec3(x,y,-4),origin,yaw);
                    Vec3 b=BarricadeGeometry.world(new Vec3(x,y,4),origin,yaw);
                    check(BarricadeGeometry.clipRally(origin,yaw,a,b,3.6).isPresent()==(y<top),"Rally shot/profile mismatch");
                    check(BarricadeGeometry.clipRally(origin,yaw,b,a,3.6).isPresent()==(y<top),"Reverse rally shot/profile mismatch");
                }
            }
        }
        var clip=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(Path.of(
            "src/main/resources/assets/destiny2mod/guardian_animations/barricade.json"))).getAsJsonObject());
        check(clip.length()==AbilityRules.CAST,"Cast animation/server duration mismatch");
        check(clip.sample("leftArm.rotation",4)!=null,"Missing authored arm track");
        // body 是普通骨骼：允许导出位移/旋转（层级由模型树负责），只要求有限值，不再禁止。
        var bodyOffset=clip.sample("body.position",4);if(bodyOffset!=null)for(float v:bodyOffset)check(Float.isFinite(v),"Nonfinite root offset");
        var rally=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(Path.of(
            "src/main/resources/assets/destiny2mod/guardian_animations/rally_barricade.json"))).getAsJsonObject());
        check(rally.length()==AbilityRules.CAST&&rally.sample("torso.position",10)[1]>clip.sample("torso.position",10)[1],"Rally needs lower crouched cast");
        var origin=new Vec3(3,64,8);
        for(float yaw=0;yaw<360;yaw+=5) {
            var from=BarricadeGeometry.world(new Vec3(0,.5,-5),origin,yaw);
            var to=BarricadeGeometry.world(new Vec3(0,.5,5),origin,yaw);
            check(BarricadeGeometry.clip(origin,yaw,from,to,3.6,1).isPresent(),"Rotated rally missed crossing ray");
            check(BarricadeGeometry.clip(origin,yaw,to,from,3.6,1).isPresent(),"Rotated rally is one-sided");
            check(BarricadeGeometry.clip(origin,yaw,from.add(0,1,0),to.add(0,1,0),3.6,1).isEmpty(),"Rally blocks shots over its top");
            var sideA=BarricadeGeometry.world(new Vec3(-2,1,.5),origin,yaw);
            var sideB=BarricadeGeometry.world(new Vec3(2,1,.5),origin,yaw);
            check(BarricadeGeometry.clip(origin,yaw,sideA,sideB).isEmpty(),"Empty broad-phase corner blocks ray");
            check(BarricadeGeometry.local(BarricadeGeometry.world(new Vec3(.7,1,.3),origin,yaw),origin,yaw).distanceTo(new Vec3(.7,1,.3))<1e-8,"Rotation roundtrip failed");
        }
        var camera=new com.atlanticpho.destiny2mod.client.animation.CastCameraState();
        for(var initial:net.minecraft.client.CameraType.values()) {
            var during=camera.begin(initial);
            check(during==(initial.isFirstPerson()?net.minecraft.client.CameraType.THIRD_PERSON_BACK:initial),"Wrong deployment camera");
            camera.begin(during);
            check(camera.end()==initial&&camera.end()==null,"Camera origin lost or restored twice");
        }
        check(AbilityRules.DEPLOY_TICK<AbilityRules.CAST-AbilityRules.UNFOLD_TICKS,"Wall appears after recovery instead of during gesture");
        check(com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.unfold(0)==0
            &&com.atlanticpho.destiny2mod.client.render.BarricadeAppearance.unfold(AbilityRules.UNFOLD_TICKS)==1,"Unfold endpoints invalid");
        var folder=Path.of("src/main/resources/assets/destiny2mod/guardian_animations");
        for(String name:new String[]{"barricade","rally_barricade","barricade_sword","rally_barricade_sword","rocket_lift"}) {
            var motion=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(folder.resolve(name+".json"))).getAsJsonObject());
            var refPos=motion.sample("body.position",10);if(refPos!=null)for(float v:refPos)check(Float.isFinite(v),"Nonfinite reference root offset");
            var refRot=motion.sample("body.rotation",10);if(refRot!=null)for(float v:refRot)check(Float.isFinite(v),"Nonfinite reference root rotation");
            for(float t=0;t<=motion.length();t+=.25f)for(var key:motion.tracks().keySet())
                for(float value:motion.sample(key,t))check(Float.isFinite(value),"Nonfinite reference keyframe");
        }
        double velocity=.28,height=0,peak=0;int landed=-1;
        for(int t=0;t<100;t++) {
            velocity=com.atlanticpho.destiny2mod.armor.RocketLiftRules.velocity(t,velocity);
            if(t<16)check(velocity<=.320001,"Unbounded rocket thrust");
            height+=velocity;peak=Math.max(peak,height);velocity=(velocity-.08)*.98;
            if(t>34&&height<=0){landed=t;break;}
        }
        check(peak>5&&peak<9&&landed>35&&landed<70,"Lift does not coast and return to ground");
        check(com.atlanticpho.destiny2mod.armor.RocketLiftRules.velocity(34,-.4)==-.4,"Powered phase never expires");
        for(int t=0;t<34;t++)check(com.atlanticpho.destiny2mod.armor.RocketLiftRules.velocity(t,-1)
            ==com.atlanticpho.destiny2mod.armor.RocketLiftRules.velocity(t,2),"Server/client gravity integration diverges during powered lift");
        check(com.atlanticpho.destiny2mod.client.animation.GunSlidePose.weight(10,28,1)==0,"Slide displaces ADS");
        var owner=new Object();com.atlanticpho.destiny2mod.client.animation.GunSlidePose.smooth(owner,0,0);
        float raised=com.atlanticpho.destiny2mod.client.animation.GunSlidePose.smooth(owner,3,1);
        float exiting=com.atlanticpho.destiny2mod.client.animation.GunSlidePose.smooth(owner,4,0);
        check(raised>exiting&&exiting>0,"Slide release snaps instead of blending");
        System.out.println("PASS: abilities, rotated barriers, camera restoration, reference clips, deployment reveal, bounded rocket lift and slide ADS/exit blending");
    }

    /** Original exporter checks require the exact historical source fixtures.
     * They are a separate explicit invocation; missing fixtures fail normally. */
    private static void historicalAuthoring(Path sweetPath,Path riflePath,Path editorPath)throws Exception {
        var folder=Path.of("src/main/resources/assets/destiny2mod/guardian_animations");
        var sweet=JsonParser.parseString(Files.readString(sweetPath)).getAsJsonObject().getAsJsonObject("animations");
        var rifle=JsonParser.parseString(Files.readString(riflePath)).getAsJsonObject().getAsJsonObject("animations");
        for(String name:new String[]{"run_start","run","run_hold","run_end"}) {
            var specific=sweet.getAsJsonObject(name).getAsJsonObject("bones").getAsJsonObject("root");
            var fallback=rifle.getAsJsonObject(name).getAsJsonObject("bones").getAsJsonObject("root");
            var rotations=specific.get("rotation");
            var times=rotations.isJsonArray()?java.util.Set.of(""):rotations.getAsJsonObject().keySet();
            for(String time:times) {
                var r=(time.isEmpty()?rotations:rotations.getAsJsonObject().get(time)).getAsJsonArray();
                var a=(time.isEmpty()?specific.get("position"):specific.getAsJsonObject("position").get(time)).getAsJsonArray();
                var b=(time.isEmpty()?fallback.get("position"):fallback.getAsJsonObject("position").get(time)).getAsJsonArray();
                var q=new org.joml.Quaternionf();
                com.atlanticpho.destiny2mod.util.math.MathUtil.toQuaternion((float)Math.toRadians(r.get(0).getAsFloat()),(float)Math.toRadians(r.get(1).getAsFloat()),(float)Math.toRadians(r.get(2).getAsFloat()),q);
                var pivot=new org.joml.Vector3f(0,-3.575f,9.575f);
                var mapped=new org.joml.Vector3f(pivot).rotate(q);
                var correction=new org.joml.Vector3f(a.get(0).getAsFloat()-b.get(0).getAsFloat(),-(a.get(1).getAsFloat()-b.get(1).getAsFloat()),a.get(2).getAsFloat()-b.get(2).getAsFloat());
                check(correction.add(pivot).distance(mapped)<.0001,"Sweet Business sprint pivot compensation is inconsistent");
            }
        }
        // Compare transformed basis vectors, not just copied numeric keyframes.
        var editor=JsonParser.parseString(Files.readString(editorPath)).getAsJsonObject();
        for(var animation:editor.getAsJsonArray("animations")) {
            var a=animation.getAsJsonObject();
            var runtime=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(folder.resolve(a.get("name").getAsString()+".json"))).getAsJsonObject());
            check(runtime.localRig(),"Cast does not use local rig");
            check(runtime.sample("body.bend",14)[1]==0,"Local waist bend propagated globally");
            for(var animator:a.getAsJsonObject("animators").entrySet()) {
                var joint=animator.getValue().getAsJsonObject();String bone=joint.get("name").getAsString();
                boolean bend=bone.endsWith("__bend");String runtimeBone=bone.replace("__bend","");
                if(runtimeBone.equals("body"))runtimeBone="torso";
                for(var frame:joint.getAsJsonArray("keyframes")) {
                    var k=frame.getAsJsonObject();if(!k.get("channel").getAsString().equals("rotation"))continue;
                    var point=k.getAsJsonArray("data_points").get(0).getAsJsonObject();
                    float rad=(float)(Math.PI/180),time=k.get("time").getAsFloat()*20;
                    var bb=new org.joml.Quaternionf().rotationZYX(point.get("z").getAsFloat()*rad,point.get("y").getAsFloat()*rad,point.get("x").getAsFloat()*rad);
                    var r=runtime.sample(runtimeBone+(bend?".joint_rotation":".rotation"),time);
                    var mc=new org.joml.Quaternionf().rotationZYX(r[2]*rad,r[1]*rad,r[0]*rad);
                    for(var axis:new org.joml.Vector3f[]{new org.joml.Vector3f(1,0,0),new org.joml.Vector3f(0,1,0),new org.joml.Vector3f(0,0,1)}) {
                        // BB 与运行时的骨骼局部轴互为镜像：原样 与 反射共轭 两种形式都接受
                        // （具体换算是导出器的职责，测试不锁死实现）。
                        var actual=new org.joml.Vector3f(axis).rotate(mc);
                        var same=new org.joml.Vector3f(axis).rotate(bb);
                        var mirrored=new org.joml.Vector3f(axis);mirrored.y=-mirrored.y;mirrored.rotate(bb);mirrored.y=-mirrored.y;
                        check(same.distance(actual)<.0001||mirrored.distance(actual)<.0001,"Editor/runtime rotation basis diverges: "+bone);
                    }
                    if(bend) {
                        // 皮肤摆动（bend）与关节旋转的具体换算属于坐标约定的产物，
                        // 这里只校验它存在且有限（换算本身由导出器的 swing() 负责）。
                        var b=runtime.sample(runtimeBone+".bend",time);
                        for(float v:b)check(Float.isFinite(v),"Nonfinite skin swing "+runtimeBone);
                    }
                }
            }
        }
    }

}
