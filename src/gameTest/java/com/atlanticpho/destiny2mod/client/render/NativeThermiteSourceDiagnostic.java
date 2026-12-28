package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

/** Source predicate and coordinate-unit development diagnostics. No GL or cast
 * is executed; a pass never constitutes whole-skill visual acceptance. */
public final class NativeThermiteSourceDiagnostic {
    public static void main(String[] args)throws Exception {
        var data=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        JsonObject exit=null;
        for(var row:data.getAsJsonArray("sequences"))if(row.getAsJsonObject().get("sequence").getAsString().equals("80C394E2"))exit=row.getAsJsonObject();
        if(exit==null)throw new IllegalArgumentException("Selected C30421 visual exit absent");
        predicate(exit,0);predicate(exit,1);cameraUnits();damageEnvelope();
        for(var row:data.getAsJsonArray("sequences"))if(row.getAsJsonObject().get("sequence").getAsString().equals("80C39453"))castPredicate(row.getAsJsonObject());
        spatialFrame(new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath()));
        System.out.println("PASS source predicate, rigid source camera/NDC/depth and953050 actor frame; DEVELOPMENT DIAGNOSTIC, visual_acceptance_passed=false");
    }
    private static void castPredicate(JsonObject source) {
        var group=source.getAsJsonArray("groups").get(1).getAsJsonObject().getAsJsonObject("start_predicate");
        if(group.get("source_channel_index").getAsInt()!=0||!source.getAsJsonArray("bound_keys").get(0).getAsString().equals("3C7695DB")
            ||group.get("minimum").getAsFloat()<=0||group.get("minimum").getAsFloat()>1)
            throw new AssertionError("C39453 basic/alternate predicate changed");
        System.out.println("C39453 source3C7695DB=0 rejects cyan branch; enabling it requires a real producer, not MC cast-active");
    }
    private static void damageEnvelope() {
        near((float)(ThermiteWaveMotion.DAMAGE_HALF_WIDTH*2),(float)(2.5/ThermiteWaveMotion.SOURCE_UNITS_PER_BLOCK),"damage/fire-line width");
        var start=Vec3.ZERO;var end=new Vec3(0,0,.4);
        double width=ThermiteWaveMotion.DAMAGE_HALF_WIDTH;
        if(!ThermiteWaveMotion.intersectsDamage(start,end,new AABB(-.3,0,0,.3,1.8,.6))
            ||ThermiteWaveMotion.intersectsDamage(start,end,new AABB(width+.1,0,0,width+.7,1.8,.6))
            ||ThermiteWaveMotion.intersectsDamage(start,end,new AABB(-.3,1.5,0,.3,3.3,.6)))
            throw new AssertionError("MC line hit envelope differs from visible footprint/height policy");
        var diagonal=new Vec3(.4,0,.4);
        double side=(width+.5)/Math.sqrt(2);
        if(ThermiteWaveMotion.intersectsDamage(start,diagonal,new AABB(side,0,-side,side+.1,1.8,-side+.1))
            ||!ThermiteWaveMotion.intersectsDamage(start,diagonal,new AABB(.05,0,.05,.35,1.8,.35)))
            throw new AssertionError("Diagonal line broad phase leaked side damage");
        double range=ThermiteWaveMotion.RANGE;
        if(ThermiteWaveMotion.intersectsDamage(new Vec3(0,0,range-.4),new Vec3(0,0,range),new AABB(-.3,0,range+.1,.3,1.8,range+.7)))
            throw new AssertionError("Wave damage extends beyond its configured endpoint");
        System.out.println("MC footprint diagnostic: travel="+range+", fire-line/damage width="+(2*ThermiteWaveMotion.DAMAGE_HALF_WIDTH)+", height="+ThermiteWaveMotion.DAMAGE_HEIGHT+"; adaptation, not native collider");
    }
    private static void predicate(JsonObject source,float imported) {
        final int[] particles={0},children={0};
        var host=new NativeThermiteSourceTimeline.Host() {
            @Override public float scalar(int key){return key==0x2DD6E239?imported:key==0xE729F6E8?1:0;}
            @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float d){return d;}
            @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float elapsed){
                if(w.kind()==4)particles[0]++;if(w.kind()==16)children[0]++;
                if(w.kind()==29)c.remainingTicks=0;
            }
            @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){}
            @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){}
            @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float dt){}
            @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,boolean hidden){}
            @Override public void completed(){}
        };
        var timeline=new NativeThermiteSourceTimeline(source,123,host);timeline.start(0);
        for(int i=0;i<120;i++)timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        if(particles[0]!=2||children[0]!=(imported>0?1:0))throw new AssertionError("C394E2 predicate was flattened into unconditional child or suppressed its visual works");
        timeline.stop();
        System.out.println("C394E2 imported2DD6E239="+imported+" particleWorks="+particles[0]+" childRequests="+children[0]+"; diagnostic input, not recovered original producer");
    }
    private static void cameraUnits()throws Exception {
        var constructor=NativeSolarMcFrame.class.getDeclaredConstructor(Matrix4f.class,Matrix4f.class,Vec3.class,NativeSolarMcActorGraphBridge.Space.class,int.class,int.class);
        constructor.setAccessible(true);
        var projection=new Matrix4f().perspective((float)Math.toRadians(75),16f/9,.05f,256);
        var rotation=new Matrix4f().rotateXYZ(.2f,.7f,-.1f);
        var eye=new Vec3(24.4,81.6,-11);var origin=new Vec3(24,80,-9);
        for(double units:new double[]{1,ThermiteWaveMotion.SOURCE_UNITS_PER_BLOCK,4}) {
            var space=new NativeSolarMcSpace(origin,units);
            var frame=constructor.newInstance(rotation,projection,eye,space,1280,720);
            var inverse=new Matrix4f().set(frame.sourceInverseView());
            for(int axis=0;axis<3;axis++)near(inverse.getColumn(axis,new Vector4f()).length(),1,"camera basis must stay rigid for billboards");
            for(var point:new Vec3[]{new Vec3(24,80,-5),new Vec3(20,80,-2),new Vec3(28,84,0)}) {
                var src=space.positionFromMc(point);var relative=point.subtract(eye);
                var actual=new Matrix4f().set(frame.mcClipFromSource()).transform(new Vector4f((float)src.x,(float)src.y,(float)src.z,1));
                var expected=new Matrix4f(projection).mul(rotation).transform(new Vector4f((float)relative.x,(float)relative.y,(float)relative.z,1));
                near(actual.x/actual.w,expected.x/expected.w,"MC/source projected X");
                near(actual.y/actual.w,expected.y/expected.w,"MC/source projected Y");
                near(actual.z/actual.w,expected.z/expected.w,"MC/source hardware depth");
            }
            near(frame.mcDepthProjection()[1],projection.m32()*(float)units,"depth reconstruction distance unit");
        }
    }
    private static void spatialFrame(NativeSolarFloatMath math) {
        for(var q:new Quaternionf[]{new Quaternionf(),new Quaternionf().rotateZ(.7f),new Quaternionf().rotateXYZ(.2f,-.4f,.9f)}) {
            var original=new float[]{q.x,q.y,q.z,q.w};
            var actual=NativeSolarSpawnTransform.spatialEventRotation(original,math);
            var a=NativeSolarSpawnTransform.axes(original);var b=NativeSolarSpawnTransform.axes(actual);
            for(int i=0;i<3;i++) {
                near(a.forward()[i],b.forward()[i],"953050 retained forward");
                near(a.perpendicular()[i],b.perpendicular()[i],"953050 retained up");
            }
        }
    }
    private static void near(float actual,float expected,String label){if(!Float.isFinite(actual)||Math.abs(actual-expected)>2e-5f)throw new AssertionError(label+": "+actual+" != "+expected);}
    private NativeThermiteSourceDiagnostic(){}
}
