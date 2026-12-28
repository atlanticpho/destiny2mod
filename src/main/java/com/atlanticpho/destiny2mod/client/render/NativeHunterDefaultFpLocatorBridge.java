package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;

/** Selected factory's FP23 bone0 redirect, hosted by the actual accepted MC
 * local FP view. The engine's dynamic2D9A record registration is not ported.
 * Neither the accepted two-arm profile nor the TP grip is changed. */
final class NativeHunterDefaultFpLocatorBridge {
    private static final String POLICY="SELECTED_FACTORY_INDEX23_ORIGINAL_FP_FRAME_WITH_EXPLICIT_MC_LOCAL_VIEW_CONTROLLER";
    private static JsonObject reconstruction;
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var data=assets.parameter("hunter_default_fp_locator");
        reconstruction=data.getAsJsonObject("reconstruction");
    }
    static JsonObject evidence(NativeSkillHeldSourceCapture.Held held){
        var row=new JsonObject();row.addProperty("policy",POLICY);row.addProperty("actual_cast",held.cast());
        row.addProperty("actual_frame",held.frame());row.addProperty("actual_action",held.actionKind());row.addProperty("actual_source_time",held.sourceTime());
        row.addProperty("selected_FP_index",23);row.addProperty("actual_capture_source_wrist_index",22);
        row.addProperty("MC_local_FP_controller_host",true);row.addProperty("original_engine_dynamic_property_record_registration_recovered",false);
        row.addProperty("own_grip_inverse_applied_in_FP",false);row.addProperty("accepted_arm_profile_unchanged",true);
        row.addProperty("final_live_FP_pose_composition_recovered",false);
        row.addProperty("primary_curve_runtime_placement_admitted",false);
        row.addProperty("required_input","FINAL_FP23_AFTER_NATIVE_COMPOSITION");
        row.addProperty("current_placement","EXISTING_EXPLICIT_MC_PALM_WITH_OWN_GRIP");
        row.add("source_curve_reconstruction",reconstruction.deepCopy());return row;
    }
    static void clear(){reconstruction=null;}
    private NativeHunterDefaultFpLocatorBridge(){}
}
