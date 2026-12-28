package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.file.*;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Finite comparison against original instruction output, not a fitted arm. */
public final class GoldenFpCameraCheck {
    public static void main(String[] args)throws Exception{
        var resource=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var nativeMath=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
        var camera=new NativeHunterGoldenFpCamera(resource);
        var nativeRows=nativeMath.getAsJsonArray("rows");JsonArray end=null;
        for(var value:nativeRows){var row=value.getAsJsonObject();if(row.get("weight").getAsFloat()==1)end=row.getAsJsonArray("original_inverse_srt");}
        if(end==null)throw new IllegalArgumentException("No actual original ADS endpoint");
        var originalView=new Matrix4f().translationRotateScale(
            new Vector3f(end.get(4).getAsFloat(),end.get(5).getAsFloat(),end.get(6).getAsFloat()),
            new Quaternionf(end.get(0).getAsFloat(),end.get(1).getAsFloat(),end.get(2).getAsFloat(),end.get(3).getAsFloat()).normalize(),
            new Vector3f(end.get(7).getAsFloat()));
        var originalEye=originalView.invert(new Matrix4f());var hip=resource.getAsJsonArray("source_hip_eye_srt");
        // E maps source [+X,+Y,+Z] to MC [right,up,-forward]. This independently
        // transports the actual native inverse result and the common origin.
        var e=new Matrix4f(0,0,-1,0,-1,0,0,0,0,1,0,0,0,0,0,1);
        var rotated=new Matrix4f(e).mul(originalEye).mul(new Matrix4f(e).invert());
        var originalPoint=originalEye.getTranslation(new Vector3f()).sub(hip.get(4).getAsFloat(),hip.get(5).getAsFloat(),hip.get(6).getAsFloat());
        e.transformDirection(originalPoint).mul(38f/16);rotated.setTranslation(originalPoint);
        var independent=rotated.invert(new Matrix4f());float error=difference(camera.view(true),independent);
        float hipError=difference(camera.view(false),new Matrix4f());
        float zeroError=new Matrix4f(camera.view(true)).mul(camera.targetEye()).getTranslation(new Vector3f()).length();
        var axis=camera.view(true).transformDirection(camera.targetEye().transformDirection(new Vector3f(0,0,-1))).normalize();
        float axisError=axis.distance(new Vector3f(0,0,-1));
        if(error>3e-6||hipError>1e-7||zeroError>1e-7||axisError>1e-6)throw new IllegalStateException("Actual original eye/view mismatch "+error+" / "+axisError);
        var result=new JsonObject();result.addProperty("original_instruction_inverse_to_production_view_max_error",error);
        result.addProperty("hip_endpoint_identity_max_error",hipError);result.addProperty("ADS_eye_to_camera_origin_error_blocks",zeroError);
        result.addProperty("ADS_source_optical_axis_to_screen_centre_error",axisError);
        result.addProperty("source_point_scaled_once",true);result.addProperty("gun_or_arms_repositioned_independently",false);
        result.addProperty("continuous_native_transition_clock_bound",false);result.addProperty("client_started",false);result.addProperty("visual_acceptance",false);
        Files.writeString(Path.of(args[2]),new GsonBuilder().setPrettyPrinting().create().toJson(result)+"\n");System.out.println(result);
    }
    private static float difference(Matrix4f a,Matrix4f b){float max=0;for(int c=0;c<4;c++)for(int r=0;r<4;r++)max=Math.max(max,Math.abs(a.get(c,r)-b.get(c,r)));return max;}
}
