package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 819D row2464 names BA5B68D6 and selects completed ABDE bone2 (9EF0E980).
 * Its anatomical name is unknown. This is not the MC pelvis or CHEST socket.
 * The original completed SRT sidecar shares the body export and body clock;
 * the real TP model base and the source/MC metric are explicit host bridges. */
public final class NativeStormsEdgeSocketSource {
    private record Curve(float[] times,float[][] poses) {}
    private record Completed(Object level,long session,long cast,long frame,float time,String name,
            GuardianMotionClips.Clip body,NativeSolarWork33.Pose original) {}
    private record Draw(Completed completed,Matrix4f relative,Vec3 cameraOrigin,float scale) {}
    private static Map<String,Curve> CURVES=Map.of();
    private static final Map<Player,Completed> COMPLETED=new WeakHashMap<>();
    private static final Map<Player,Draw> DRAWS=new WeakHashMap<>();
    private static NativeSolarWork33.Pose local;

    record Prepared(Map<String,Curve> curves,NativeSolarWork33.Pose local){}
    static Prepared read(NativeSolarSourceAssets assets)throws IOException{
        var source=assets.parameter("arc_storm_socket2");
        var curves=new LinkedHashMap<String,Curve>();
        if(source.get("source_row").getAsInt()!=2464||source.get("pose_selector").getAsInt()!=2
                ||!source.get("source_component").getAsString().equals("80C3ACBF")
                ||!source.get("source_hash").getAsString().equals("BA5B68D6")
                ||!source.get("bone_hash").getAsString().equals("9EF0E980")
                ||source.get("bone_semantic_name_verified").getAsBoolean())throw new IOException("Different original Storm socket2");
        var row=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream()
            .filter(r->r.sourceOffset()==2464&&r.condition20()==0&&r.poseSelector24()==2&&r.name28()==0xBA5B68D6)
            .findFirst().orElseThrow(()->new IOException("Original Storm socket2 row missing"));
        var position=row.local();
        for(var entry:source.getAsJsonArray("rows")){
            var r=entry.getAsJsonObject();String name=r.get("body_clip").getAsString();
            if(!r.get("same_completed_export_as_body").getAsBoolean()||!r.get("body_track_equality").getAsBoolean()
                    ||r.get("bone_index").getAsInt()!=2||!r.get("bone_hash").getAsString().equals("9EF0E980"))throw new IOException("Different completed source body");
            var t=r.getAsJsonArray("times");var p=r.getAsJsonArray("poses");
            if(t.size()!=41||p.size()!=41)throw new IOException("Different original Storm completed frame count");
            float[] times=new float[41];float[][] poses=new float[41][8];
            for(int i=0;i<41;i++){
                times[i]=t.get(i).getAsFloat();var values=p.get(i).getAsJsonArray();
                if(Math.abs(times[i]-i*20f/30f)>.00001f||values.size()!=8)throw new IOException("Different Storm source frame clock");
                for(int j=0;j<8;j++){poses[i][j]=values.get(j).getAsFloat();if(!Float.isFinite(poses[i][j]))throw new IOException("Nonfinite original Storm SRT");}
                // The exported original bone2 orientation is invariant, not
                // an inferred joint. Retain its sign and exact source scale.
                if(poses[i][0]!=0||poses[i][1]!=0||poses[i][2]!=0||poses[i][3]!=-1||poses[i][7]!=1)
                    throw new IOException("Storm original bone2 orientation changed");
            }
            if(curves.put(name,new Curve(times,poses))!=null)throw new IOException("Duplicate Storm source body");
        }
        if(!curves.keySet().equals(java.util.Set.of("arc/storms_edge_arrival_2134_airborne_0","arc/storms_edge_arrival_2141_airborne_0","arc/storms_edge_arrival_2141_airborne_1")))
            throw new IOException("Different Storm body sidecar set");
        return new Prepared(Map.copyOf(curves),position);
    }
    static void install(Prepared prepared){
        clearCompleted();CURVES=prepared.curves();local=prepared.local();
    }
    static void clear(){clearCompleted();CURVES=Map.of();local=null;}
    public static void clearCompleted(){COMPLETED.clear();DRAWS.clear();}

    /** Called once at actual MotionFrame completion. The FX reader never
     * requests a body frame or evaluates this source sidecar independently. */
    public static void completed(Player player,long session,long cast,String name,GuardianActionClient.MotionFrame frame,long renderFrame,float time){
        var curve=CURVES.get(name);if(curve==null)return;
        int i=Math.min(39,Math.max(0,(int)Math.floor(time*30f/20f)));
        float a=Math.max(0,Math.min(1,(time-curve.times()[i])/(curve.times()[i+1]-curve.times()[i])));
        var p=curve.poses()[i];var q=curve.poses()[i+1];
        var original=new NativeSolarWork33.Pose(p[0],p[1],p[2],p[3], 
            p[4]+(q[4]-p[4])*a,p[5]+(q[5]-p[5])*a,p[6]+(q[6]-p[6])*a,p[7]);
        COMPLETED.put(player,new Completed(player.level(),session,cast,renderFrame,time,name,frame.clip(),original));
        DRAWS.remove(player);
    }
    private static boolean current(Player player,Completed c){
        return c!=null&&c.level()==player.level()&&c.frame()==GuardianPoseSockets.frame()
            &&NativeStormsEdgeMotion.ownsCompletedFrame(player,c.session(),c.cast(),c.body(),c.frame(),c.time());
    }
    /** Only inside the actual main TP model layer, after the same body's
     * preparation. No frame/sample call and no actor-origin fallback. */
    public static void captureThirdPerson(AbstractClientPlayer player,PoseStack pose){
        var c=COMPLETED.get(player);if(local==null||!current(player,c))return;
        var actual=GuardianPoseSockets.modelCaptureTransform(player,GuardianPoseSockets.View.THIRD_PERSON);
        if(actual.isEmpty())return;var capture=actual.get();
        var socket=NativeSolarSocketMath.compose(c.original(),local);
        var p=socket.positionScale();var q=socket.rotation();
        // Exact exporter basis C: source(x,y,z) -> model(y,-z,-x).
        // The MC model's 24px feet plane anchors the original object-space
        // pose. The entire actual model/world transform is retained.
        var matrix=capture.posedToWorldRelative().mul(pose.last().pose()).translate(0,24f/16f,0)
            .translate(NativeSkillMetric.blocks(p[1]),NativeSkillMetric.blocks(-p[2]),NativeSkillMetric.blocks(-p[0]))
            .rotate(new Quaternionf(q[1],-q[2],-q[0],q[3])).scale(p[3]);
        var scale=matrix.getScale(new Vector3f());
        if(capture.frame()!=c.frame()||!matrix.isFinite()||Math.abs(scale.x-scale.y)>.0001f||Math.abs(scale.x-scale.z)>.0001f)return;
        DRAWS.put(player,new Draw(c,matrix,capture.cameraOrigin(),scale.x));
    }
    static NativeSolarWork33.Pose currentPose(AbstractClientPlayer player,long session,long cast,NativeSolarMcSpace space){
        var draw=DRAWS.get(player);if(draw==null||draw.completed().session()!=session||draw.completed().cast()!=cast||!current(player,draw.completed()))return null;
        var matrix=draw.relative();var p=matrix.getTranslation(new Vector3f());
        var point=space.positionFromMc(draw.cameraOrigin().add(p.x,p.y,p.z));
        var q=matrix.getUnnormalizedRotation(new Quaternionf()).normalize();if(!q.isFinite())return null;
        // The captured matrix acts on C-converted model coordinates. Geometry1
        // uploads raw D2 vertices: S*R_capture*C is required, rather than the
        // world-axis conjugation S*R_capture*S^-1 alone. Right S*C is a half
        // turn around (1,1,0); position and metric scale are already correct.
        float half=(float)Math.sqrt(.5);
        var rotation=new Quaternionf(q.x,-q.z,q.y,q.w).mul(half,half,0,0).normalize();
        return new NativeSolarWork33.Pose(rotation.x,rotation.y,rotation.z,rotation.w, (float)point.x,(float)point.y,(float)point.z,draw.scale());
    }
    /** Actual captured consumer evidence; this performs no pose sampling. */
    public static Map<String,Object> snapshot(Player player){
        var c=COMPLETED.get(player);var draw=DRAWS.get(player);var out=new LinkedHashMap<String,Object>();
        out.put("source_socket","BA5B68D6");out.put("source_row",2464);out.put("source_pose_selector",2);out.put("source_bone_hash","9EF0E980");
        out.put("native_bone_name_verified",false);out.put("MC_model_base_adapter",true);
        out.put("completed",current(player,c));out.put("actual_TP_draw",draw!=null&&current(player,draw.completed()));
        if(c!=null){out.put("session",c.session());out.put("cast",c.cast());out.put("frame",c.frame());out.put("source_time",c.time());out.put("body_clip",c.name());
            out.put("actual_completed_clip_identity",System.identityHashCode(c.body()));out.put("source_position_scale",c.original().positionScale());}
        if(draw!=null){var p=draw.relative().getTranslation(new Vector3f());out.put("MC_actual_world_position",draw.cameraOrigin().add(p.x,p.y,p.z));out.put("MC_actual_model_scale",draw.scale());}
        return out;
    }
    private NativeStormsEdgeSocketSource(){}
}
