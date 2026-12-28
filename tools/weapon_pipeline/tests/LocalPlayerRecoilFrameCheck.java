import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil;
import com.atlanticpho.destiny2mod.client.gameplay.NativeRecoilMotion;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.SourceRecoil;
import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Exercises the complete production consumer with controlled frame times.
 * MC player, item, input, FOV and event edges are fixtures; native profiles,
 * investment curve evaluator, provider and recoil controllers are production.
 */
public final class LocalPlayerRecoilFrameCheck {
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final Minecraft MC = Minecraft.getInstance();
    static final Field ANGULAR;
    static final Method ADVANCE;
    static int checks, overlapping, positiveDuration, zeroDuration, microFrames;
    static double maximumConservationError, maximumDuration;
    static {
        try {
            ANGULAR=LocalPlayerRecoil.class.getDeclaredField("angular");ANGULAR.setAccessible(true);
            ADVANCE=LocalPlayerRecoil.class.getDeclaredMethod("advanceAngular",long.class);ADVANCE.setAccessible(true);
        } catch (Exception e) {throw new AssertionError(e);}
    }
    static void require(boolean condition,String message) {
        checks++;if(!condition)throw new AssertionError(message);
    }
    static void near(double actual,double expected,double tolerance,String message) {
        require(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,message+": "+actual+" != "+expected);
    }
    static Object angular() throws Exception {return ANGULAR.get(null);}
    static Field field(String name) throws Exception {
        var f=angular().getClass().getDeclaredField(name);f.setAccessible(true);return f;
    }
    static long now() throws Exception {return field("lastTime").getLong(angular());}
    static void at(long time) throws Exception {
        try {ADVANCE.invoke(null,time);}catch(InvocationTargetException e){throw new AssertionError("Runtime advance failed",e.getCause());}
    }
    static void advance(double seconds) throws Exception {at(now()+Math.round(seconds*1e9));}
    static LocalPlayer reset(String id) throws Exception {
        ANGULAR.set(null,null);MC.paused=false;MC.player=new LocalPlayer();MC.player.stack.id=id;
        return MC.player;
    }
    static void shot(GunData data) throws Exception {
        // Rebase only the synthetic wall clock between real fired() calls.
        // State, pending impulses and provider fraction remain untouched.
        if(angular()!=null)field("lastTime").setLong(angular(),System.nanoTime());
        LocalPlayerRecoil.fired(MC.player,MC.player.stack,data);
    }
    static double queuedPitch(){return LocalPlayerRecoil.queuedAimPitchRadians();}
    static double queuedYaw(){return LocalPlayerRecoil.queuedAimYawRadians();}
    static double consumedPitch(){return LocalPlayerRecoil.consumedAimPitchRadians();}
    static double consumedYaw(){return LocalPlayerRecoil.consumedAimYawRadians();}
    static void conservation(double qP,double qY,double cP,double cY) {
        double error=Math.max(Math.abs((queuedPitch()-qP)-(consumedPitch()-cP)),Math.abs((queuedYaw()-qY)-(consumedYaw()-cY)));
        maximumConservationError=Math.max(maximumConservationError,error);
        require(error<2e-8,"Queued source aim not conserved: "+error);
        require(LocalPlayerRecoil.pendingAimCount()==0&&LocalPlayerRecoil.pendingAimLength()==0,"Finished aim still pending");
    }
    static void drain(double frame) throws Exception {
        int limit=0;
        while(LocalPlayerRecoil.pendingAimCount()>0){advance(frame);require(++limit<100000,"Pending recoil never finished");}
    }
    static JsonObject profile(String id,GunData data) throws Exception {
        var row=new JsonObject();row.addProperty("id",id);
        var durations=new JsonArray();
        for(float ads:new float[]{0,1}) {
            com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.ads=ads;
            var p=reset(id);double qP=queuedPitch(),qY=queuedYaw(),cP=consumedPitch(),cY=consumedYaw();
            shot(data);float duration=LocalPlayerRecoil.lastShotDuration();
            durations.add(duration);maximumDuration=Math.max(maximumDuration,duration);
            double pitch=queuedPitch()-qP,yaw=queuedYaw()-qY;
            if(duration>0)positiveDuration++;else zeroDuration++;
            require(p.getXRot()==0&&p.getYRot()==0,"Shot jumped at dispatch: "+id);
            if(pitch!=0||yaw!=0){
                advance(1d/60);
                double step=Math.hypot(p.getXRot(),p.getYRot()) / Math.toDegrees(Math.hypot(pitch,yaw));
                require(step>0&&step<.06,"Abrupt first frame: "+id+" "+step);
                require(LocalPlayerRecoil.pendingAimCount()>0,"Early frame spent entire impulse: "+id);
            }
            // Add concurrent input to the actual mutable float player angles.
            float inputPitch=p.getXRot()+3,inputYaw=p.getYRot()-2;
            double priorPitch=p.getXRot(),priorYaw=p.getYRot();
            p.setXRot(inputPitch);p.setYRot(inputYaw);
            drain(1d/144);
            conservation(qP,qY,cP,cY);
            near(p.getXRot(),Math.toDegrees(pitch)+(inputPitch-priorPitch),4e-5,"Mouse pitch overwritten: "+id);
            near(p.getYRot(),Math.toDegrees(yaw)+(inputYaw-priorYaw),4e-5,"Mouse yaw overwritten: "+id);
            float finalPitch=p.getXRot(),finalYaw=p.getYRot();
            advance(10);
            require(p.getXRot()==finalPitch&&p.getYRot()==finalYaw,"Presentation return erased cumulative aim: "+id);
        }
        row.add("source_first_shot_duration_hip_ads_seconds",durations);
        for(int fps:new int[]{30,60,144}) {
            var p=reset(id);double qP=queuedPitch(),qY=queuedYaw(),cP=consumedPitch(),cY=consumedYaw();
            shot(data);
            double duration=LocalPlayerRecoil.lastShotDuration();
            if(duration>0&&LocalPlayerRecoil.pendingAimCount()>0){advance(duration*.25);overlapping++;}
            shot(data);
            drain(1d/fps);
            conservation(qP,qY,cP,cY);
            near(p.getXRot(),Math.toDegrees(queuedPitch()-qP),4e-5,"Overlapping frame pitch: "+id);
            near(p.getYRot(),Math.toDegrees(queuedYaw()-qY),4e-5,"Overlapping frame yaw: "+id);
        }
        return row;
    }
    static void boundaries(String id,GunData data) throws Exception {
        reset(id);shot(data);
        var a=angular();var aim=(NativeRecoilMotion.AimQueue)field("aim").get(a);
        // A known slow source interpolation makes pause/clock boundaries
        // independent of an individual weapon's sub-frame source duration.
        aim.fire(new NativeRecoilMotion.Shot(new NativeRecoilMotion.V2(.01f,.02f),new NativeRecoilMotion.V2(0,0),1,7),.15f,true);
        advance(.1);float pitch=MC.player.getXRot(),yaw=MC.player.getYRot();int count=LocalPlayerRecoil.pendingAimCount();
        long same=now();at(same);at(same);
        require(MC.player.getXRot()==pitch&&MC.player.getYRot()==yaw,"Repeated timestamp double-consumed aim");
        MC.paused=true;advance(20);
        require(MC.player.getXRot()==pitch&&MC.player.getYRot()==yaw&&LocalPlayerRecoil.pendingAimCount()==count,"Paused frame consumed aim");
        MC.paused=false;advance(.1);
        require(MC.player.getXRot()!=pitch,"Resume did not advance");
        MC.player.getInventory().selected++;advance(.1);
        require(LocalPlayerRecoil.pendingAimCount()==0&&angular()==null,"Slot switch retained pending aim");
        reset(id);shot(data);MC.player.stack.instance="replacement";advance(.1);require(angular()==null,"Replacement instance retained aim");
        reset(id);shot(data);MC.player.alive=false;advance(.1);require(angular()==null,"Dead player retained aim");
        reset(id);shot(data);MC.player=new LocalPlayer();advance(.1);require(angular()==null,"Player replacement retained aim");
    }
    static void tinyFloatConsumer(String id,GunData data) throws Exception {
        var p=reset(id);shot(data);drain(.1);
        var aim=(NativeRecoilMotion.AimQueue)field("aim").get(angular());
        p.setXRot(80);p.setYRot(160);field("pitchRemainder").setDouble(angular(),0);field("yawRemainder").setDouble(angular(),0);
        float tiny=1e-5f;
        aim.fire(new NativeRecoilMotion.Shot(new NativeRecoilMotion.V2(tiny,tiny),new NativeRecoilMotion.V2(0,0),1,7),.15f,true);
        for(int i=0;i<10000;i++){advance(.0001);microFrames++;}
        drain(.0001);
        near(p.getXRot(),80+Math.toDegrees(tiny),Math.ulp(80f),"Sub-ULP pitch frames lost the whole impulse");
        near(p.getYRot(),160+Math.toDegrees(tiny),Math.ulp(160f),"Sub-ULP yaw frames lost the whole impulse");
        require(p.getXRot()!=80&&p.getYRot()!=160,"All tiny input was swallowed");
        p.setXRot(89.99f);
        aim.fire(new NativeRecoilMotion.Shot(new NativeRecoilMotion.V2(0,.1f),new NativeRecoilMotion.V2(0,0),.1f,7),.1f,false);drain(.01);
        require(p.getXRot()==90,"Pitch clamp removed");p.setXRot(80);advance(.1);
        require(p.getXRot()==80,"Clamped excess leaked into later mouse input");
    }
    static void queueSchedules() {
        for(float latency:new float[]{0,.015f,.08f,.35f}){
            var q=new NativeRecoilMotion.AimQueue();
            var v=new NativeRecoilMotion.V2(.01f,-.04f);
            var round=new NativeRecoilMotion.Shot(v,v,0,1);
            q.fire(round,.1f,true,1);
            double y=q.advance(latency).y();
            if(latency>0)require(y<0,"Local onset waited for receipt");
            q.fire(round,.1f,true,2);
            q.receipt(2,true);q.receipt(1,false);
            require(q.receipt(1,false)==null&&q.waiting()==0,"Duplicate receipt");
            near(y+q.advance(1).y(),v.y(),1e-8,"Correction changed accepted round");
        }
        for(int fps:new int[]{20,30,60,120,144,240})for(int rpm:new int[]{360,450,600,900,1200}){
            var queue=new NativeRecoilMotion.AimQueue();
            float period=60f/rpm;
            double elapsed=0,x=0,y=0;
            for(int shot=0;shot<18;shot++){
                var delta=new NativeRecoilMotion.V2(-.01f,.02f);
                queue.fire(new NativeRecoilMotion.Shot(delta,delta,shot%2==0?0:.002f,shot),period,true);
                int before=queue.pendingCount();
                for(float bad:new float[]{-1,Float.NaN}){
                    try{queue.advance(bad);throw new AssertionError("Bad clock accepted");}catch(IllegalArgumentException expected){checks++;}
                }
                require(queue.pendingCount()==before&&queue.advance(0).y()==0,"Clock changed queued shot");
                double time=0;
                while(time<period){
                    double dt=Math.min(period-time,1d/fps);
                    var step=queue.advance((float)dt);
                    if(elapsed>.105&&dt>1e-6){
                        double rate=step.y()/dt*period/.02;
                        require(rate>.65&&rate<1.35,"Stop or spike during continuous fire "+rpm+" "+fps+" "+rate);
                    }
                    time+=dt;elapsed+=dt;x+=step.x();y+=step.y();
                }
            }
            var rest=queue.advance(1);
            near(x+rest.x(),-.18,1e-7,"Continuous yaw");
            near(y+rest.y(),.36,1e-7,"Continuous pitch");
            require(queue.pendingCount()==0&&queue.advance(1).y()==0,"Residual shot");
        }
    }
    // Replay identical, off-frame shot times. Compare all common 50ms
    // boundaries, not just the total at the end of a burst.
    static JsonArray compareRates(){
        var report=new JsonArray();
        for(int periodMs:new int[]{60,83,100,133,150}){
            double[] baseline=new double[40];
            for(int fps:new int[]{20,60,120}){
                var queue=new NativeRecoilMotion.AimQueue();
                var samples=new JsonArray();
                double previous=0,pitch=0,yaw=0;
                int shot=0;
                for(int frame=1;frame<=fps*2;frame++){
                    double time=(double)frame/fps;
                    while(shot<10&&shot*periodMs/1000.0<=time){
                        double at=shot*periodMs/1000.0;
                        var before=queue.advance((float)(at-previous));
                        previous=at;pitch+=before.y();yaw+=before.x();
                        var impulse=new NativeRecoilMotion.V2(shot%2==0?.001f:-.001f,(float)Math.toRadians(-.3));
                        queue.fire(new NativeRecoilMotion.Shot(impulse,impulse,0,shot),periodMs/1000f,true);
                        shot++;
                    }
                    var step=queue.advance((float)(time-previous));
                    previous=time;pitch+=step.y();yaw+=step.x();
                    if(frame%(fps/20)==0){
                        int n=frame/(fps/20)-1;
                        double angle=Math.toDegrees(pitch);
                        if(fps==20)baseline[n]=angle;
                        else near(angle,baseline[n],1e-6,"Equal time pitch diverged "+fps+" "+periodMs+" "+n);
                        samples.add(angle);
                    }
                }
                near(Math.toDegrees(pitch),-3,1e-6,"Burst total");
                near(yaw,0,1e-8,"Horizontal drift");
                var row=new JsonObject();
                row.addProperty("fps",fps);row.addProperty("period_ms",periodMs);row.add("pitch_every_50ms_degrees",samples);
                report.add(row);
            }
        }
        return report;
    }
    public static void main(String[] args) throws Exception {
        var root=Path.of(args[0]);var rows=new JsonArray();GunData representative=null;String representativeId=null;
        try(var stream=Files.list(root.resolve("index/guns"))) {
            for(var index:stream.sorted().toList()) {
                var declaration=JsonParser.parseString(Files.readString(index)).getAsJsonObject();
                String reference=declaration.get("data").getAsString();
                var json=JsonParser.parseString(Files.readString(root.resolve("data/guns").resolve(reference.split(":")[1]+".json"))).getAsJsonObject();
                if(!json.has("source_recoil"))continue;
                var source=GSON.fromJson(json.get("source_recoil"),SourceRecoil.class);if(!source.hasAngularMotion())continue;
                var data=new GunData();data.source=source;data.stats=GSON.fromJson(json.get("source_perk_stats"),NativePerkStats.class);data.rpm=json.get("rpm").getAsFloat();
                String id="destiny2_gunpack:"+index.getFileName().toString().replace(".json","");
                rows.add(profile(id,data));
                if(representative==null){representative=data;representativeId=id;}
            }
        }
        require(rows.size()>=49,"Registered source profile inventory unexpectedly shrank");
        boundaries(representativeId,representative);tinyFloatConsumer(representativeId,representative);queueSchedules();
        require(LocalPlayerRecoil.angularFailures==0,"Source runtime fell back");
        var report=new JsonObject();report.addProperty("passed",true);report.addProperty("registered_angular_profiles",rows.size());
        report.add("equal_time",compareRates());report.addProperty("checks",checks);report.addProperty("positive_duration_hip_ads_shots",positiveDuration);report.addProperty("zero_duration_or_zero_delta_hip_ads_shots",zeroDuration);
        report.addProperty("overlapping_first_shots",overlapping);report.addProperty("tiny_float_consumer_frames",microFrames);
        report.addProperty("maximum_source_first_shot_duration_seconds",maximumDuration);report.addProperty("maximum_conservation_error_radians",maximumConservationError);
        report.add("profiles",rows);Files.writeString(Path.of(args[1]),GSON.toJson(report)+"\n");
        System.out.println("RECOIL_FRAME_CONSUMER_PASS profiles="+rows.size()+" checks="+checks+" max_conservation_radians="+maximumConservationError);
    }
}
