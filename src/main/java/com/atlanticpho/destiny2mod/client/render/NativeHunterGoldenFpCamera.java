package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import org.joml.Matrix4f;

/** Original Golden reference-bone * iron_sight provider eye. The exported
 * camera point has already crossed the existing MC38 unit bridge once.
 * This view changes the common FP parent, never the gun/arm relationship.
 * Continuous native ADS phase scheduling remains unbound; only actual input
 * endpoints are admitted here, without a made-up easing duration. */
final class NativeHunterGoldenFpCamera {
    private final Matrix4f targetView;

    NativeHunterGoldenFpCamera(JsonObject data){
        if(data.get("schema").getAsInt()!=1||!data.get("actor").getAsString().equals("80C3C21E")
                ||!data.get("held_actor").getAsString().equals("80C2E045")
                ||!data.get("weapon_component").getAsString().equals("80C38C70")
                ||!data.get("source_clip").getAsString().equals("80A8A579")
                ||!data.get("source_action_hash").getAsString().equals("F9F8CE0E")
                ||data.get("source_sample_time").getAsFloat()!=0||data.get("source_reference_bone").getAsInt()!=72
                ||data.get("continuous_native_ADS_transition_clock_bound").getAsBoolean()
                ||data.get("MC_source_units_to_blocks").getAsFloat()!=NativeHunterGoldenFpUnits.SOURCE_TO_TARGET)
            throw new IllegalArgumentException("Golden own FP reference eye differs");
        var marker=data.getAsJsonObject("iron_sight");
        if(!marker.get("component").getAsString().equals("80C38C70")||!marker.get("name_hash").getAsString().equals("8D0DD3CD")
                ||marker.get("parent").getAsInt()!=0||marker.get("mode").getAsInt()!=1)
            throw new IllegalArgumentException("Golden own original iron_sight provider differs");
        var array=data.getAsJsonArray("MC_ADS_eye_matrix_column_major");
        if(array.size()!=16)throw new IllegalArgumentException("Incomplete Golden target eye");
        float[] values=new float[16];for(int i=0;i<16;i++){values[i]=array.get(i).getAsFloat();if(!Float.isFinite(values[i]))throw new IllegalArgumentException("Nonfinite Golden target eye");}
        var targetEye=new Matrix4f().set(values);
        if(!targetEye.isAffine()||Math.abs(targetEye.determinant()-1)>.0001f)
            throw new IllegalArgumentException("Golden target eye is not a rigid camera");
        targetView=targetEye.invert();
    }
    Matrix4f view(boolean aiming){return aiming?new Matrix4f(targetView):new Matrix4f();}
}
