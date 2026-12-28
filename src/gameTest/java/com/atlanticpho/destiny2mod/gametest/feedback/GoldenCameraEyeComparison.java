package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Independent raw-reference eye reconstruction, joined only to actual draws.
 * Does not select a source phase, sample production placement, or render. */
public final class GoldenCameraEyeComparison {
    private static Matrix4f targetEye,expectedView;
    private static String referencePin,error;
    private static final float PRECISION=.00002f;

    public static void configure(Minecraft mc){
        targetEye=expectedView=null;referencePin=error=null;
        try{
            byte[] bytes;try(var in=mc.getResourceManager().open(ResourceLocation.parse("destiny2mod:native_skills/hunter/golden_gun/fp_camera.json"))){bytes=in.readAllBytes();}
            referencePin=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            var data=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
            var marker=data.getAsJsonObject("iron_sight");
            if(!data.get("source_clip").getAsString().equals("80A8A579")||data.get("source_sample_time").getAsFloat()!=0
                    ||data.get("source_reference_bone").getAsInt()!=72||!marker.get("name_hash").getAsString().equals("8D0DD3CD")
                    ||marker.get("parent").getAsInt()!=0)throw new IllegalArgumentException("Foreign raw Golden eye reference");
            // Use raw SRT only. Do not read either exported target matrix or
            // NativeHunterGoldenFpCamera's production transform to predict it.
            var rawEye=srt(data.getAsJsonArray("source_reference_srt")).mul(srt(marker.getAsJsonArray("srt")));
            var hip=data.getAsJsonArray("source_hip_eye_srt");
            var point=rawEye.getTranslation(new Vector3f()).sub(hip.get(4).getAsFloat(),hip.get(5).getAsFloat(),hip.get(6).getAsFloat());
            var e=new Matrix4f(0,0,-1,0,-1,0,0,0,0,1,0,0,0,0,0,1);
            var sourceOrientation=new Matrix4f().rotation(rawEye.getUnnormalizedRotation(new Quaternionf()).normalize());
            targetEye=new Matrix4f(e).mul(sourceOrientation).mul(new Matrix4f(e).invert());
            e.transformDirection(point).mul(38f/16f);targetEye.setTranslation(point);
            expectedView=new Matrix4f(targetEye).invert();
            if(!targetEye.isFinite()||!expectedView.isFinite())throw new IllegalArgumentException("Nonfinite independent Golden eye");
        }catch(Exception failure){error=failure.toString();targetEye=expectedView=null;}
    }

    /** Parent calls only inside the actual same-frame arm + completed held draw join. */
    public static JsonObject compare(Matrix4f actualArmParent,long frame,int owner,long cast){
        var row=new JsonObject();row.addProperty("matched",false);row.addProperty("refpin",referencePin);
        row.addProperty("frame",frame);row.addProperty("owner",owner);row.addProperty("cast",cast);
        row.addProperty("reference_rebuilt_from_raw_SRT",true);row.addProperty("observer_requested_pose_or_draw",false);
        if(error!=null||expectedView==null){row.addProperty("status","reference_unavailable");row.addProperty("error",error);return row;}
        var actual=NativeHunterGoldenHeldSource.firstPersonCameraApplied();
        if(actual==null){row.addProperty("status","actual_camera_application_absent");return row;}
        row.addProperty("aiming",actual.aiming());row.addProperty("actual_phase",actual.phase());row.addProperty("actual_endpoint_weight",actual.endpointWeight());
        boolean identity=actual.frame()==frame&&actual.owner()==owner&&actual.castId()==cast;
        row.addProperty("same_frame_owner_cast",identity);
        if(!identity){row.addProperty("status","actual_camera_identity_mismatch");return row;}
        if(actualArmParent==null||!actualArmParent.isFinite()||!actual.before().isFinite()||!actual.after().isFinite()||!actual.localToCamera().isFinite()){
            row.addProperty("status","nonfinite_actual_parent");return row;
        }
        var view=actual.aiming()?new Matrix4f(expectedView):new Matrix4f();
        float viewError=difference(view,actual.localToCamera());
        float parentError=difference(new Matrix4f(actual.before()).mul(view),actual.after());
        float armError=difference(actual.after(),actualArmParent);
        // Remove the real host parent before asking where the raw eye and its
        // forward axis landed; host bob/shader matrices are not source inputs.
        var appliedLocal=new Matrix4f(actual.before()).invert().mul(actual.after());
        var eye=actual.aiming()?new Matrix4f(targetEye):new Matrix4f();
        var point=eye.getTranslation(new Vector3f());appliedLocal.transformPosition(point);
        var axis=eye.transformDirection(new Vector3f(0,0,-1));appliedLocal.transformDirection(axis).normalize();
        float pointError=point.length(),axisError=axis.distance(new Vector3f(0,0,-1));
        boolean weight=actual.endpointWeight()==(actual.aiming()?1:0);
        boolean matched=weight&&Float.isFinite(pointError)&&Float.isFinite(axisError)
            &&viewError<PRECISION&&parentError<PRECISION&&armError<PRECISION&&pointError<PRECISION&&axisError<PRECISION;
        row.addProperty("expected_view_error",viewError);row.addProperty("before_expected_view_to_after_error",parentError);
        row.addProperty("actual_after_to_arm_parent_error",armError);row.addProperty("raw_eye_to_camera_origin_error_blocks",pointError);
        row.addProperty("raw_optical_axis_to_screen_centre_error",axisError);row.addProperty("endpoint_weight_matches_actual_aim",weight);
        row.addProperty("comparison_precision",PRECISION);row.addProperty("matched",matched);row.addProperty("status",matched?"actual_eye_and_parent_joined":"actual_eye_or_parent_mismatch");
        row.addProperty("continuous_native_transition_clock_bound",false);row.addProperty("visual_acceptance",false);return row;
    }
    private static Matrix4f srt(JsonArray data){
        if(data.size()!=8)throw new IllegalArgumentException("Incomplete original eye SRT");
        float[] v=new float[8];for(int i=0;i<8;i++){v[i]=data.get(i).getAsFloat();if(!Float.isFinite(v[i]))throw new IllegalArgumentException("Nonfinite original eye SRT");}
        if(v[7]<=0)throw new IllegalArgumentException("Invalid original eye scale");
        return new Matrix4f().translationRotateScale(new Vector3f(v[4],v[5],v[6]),new Quaternionf(v[0],v[1],v[2],v[3]).normalize(),new Vector3f(v[7]));
    }
    private static float difference(Matrix4f a,Matrix4f b){float value=0;for(int c=0;c<4;c++)for(int r=0;r<4;r++)value=Math.max(value,Math.abs(a.get(c,r)-b.get(c,r)));return value;}
    private GoldenCameraEyeComparison(){}
}
