package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.google.gson.JsonObject;

/** Unit domains for unchanged source resources carrying historical MC labels.
 * The numeric Guardian/MC calibration belongs only to NativeSkillMetric.
 */
final class NativeSkillSourceSpaceCompatibility {
    static float sourceLength(float storedSourceLength){return NativeSkillMetric.blocks(storedSourceLength);}
    static float hostParticleGravitySourceUnitsPerSecondSquared(){
        return 9.80665f; // MC host acceleration in source units per second squared.
    }
    static boolean sourceSocketLengths(JsonObject socket){
        String anchor=socket.has("source_anchor_kind")?socket.get("source_anchor_kind").getAsString():"";
        boolean goldenFP=anchor.equals("actual_FP_weapon_root_to_MC_wrist_adapter")&&socket.get("target_view").getAsString().equals("fp");
        boolean mcPalm=goldenFP||anchor.equals("source_hand_bind_grip_MC_adapter")
            ||anchor.equals("source_Hand_bind_common_marker_MC_slot")
                &&socket.get("target_view").getAsString().equals("fp")
                &&socket.has("rotation_driver")
                &&socket.get("rotation_driver").getAsString().equals("source_hand_bind_grip_MC_adapter");
        return !mcPalm;
    }
    private NativeSkillSourceSpaceCompatibility(){}
}
