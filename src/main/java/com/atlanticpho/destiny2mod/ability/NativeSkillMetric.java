package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;

/** One uniform spatial bridge for source-authored skills and props.
 * Calibrates the Guardian's root-relative default fp_camera to the MC standing
 * eye. This is an explicit character-relative MC policy, not a metre claim or
 * a recovered dynamic camera. Time, angles, normalized axes and HP are not lengths.
 */
public final class NativeSkillMetric {
    public static final float MC_STANDING_EYE_HEIGHT=1.62f;
    public static final float MC_STANDING_HEIGHT=1.8f;
    public static final float SOURCE_DEFAULT_EYE_HEIGHT=loadAnchor();
    public static final float SOURCE_UNITS_PER_BLOCK=SOURCE_DEFAULT_EYE_HEIGHT/MC_STANDING_EYE_HEIGHT;
    public static float blocks(float sourceLength){return sourceLength/SOURCE_UNITS_PER_BLOCK;}
    public static double blocks(double sourceLength){return sourceLength/SOURCE_UNITS_PER_BLOCK;}
    public static float sourceUnits(float mcLength){return mcLength*SOURCE_UNITS_PER_BLOCK;}
    public static double sourceUnits(double mcLength){return mcLength*SOURCE_UNITS_PER_BLOCK;}
    /** Shared MC scene policy for native projectile scales (source units per second squared). */
    public static final double HOST_ACCELERATION = loadHostAcceleration();

    public static double projectileGravityPerTickSquared(double sourceScale) {
        return blocks(HOST_ACCELERATION * sourceScale) / (20.0 * 20.0);
    }
    private static double loadHostAcceleration(){
        try(var stream=NativeSkillMetric.class.getResourceAsStream("/data/destiny2mod/native_skill_source_space_compatibility.json")){
            if(stream==null)throw new IllegalStateException("Missing common source-space contract");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            var gravity=root.getAsJsonObject("host_particle_gravity");
            float acceleration=gravity.get("source_units_per_second_squared").getAsFloat();
            return acceleration;
        }catch(java.io.IOException|RuntimeException error){throw new IllegalStateException("Cannot bind common source host acceleration",error);}
    }
    private static float loadAnchor(){
        try(var stream=NativeSkillMetric.class.getResourceAsStream("/data/destiny2mod/native_skill_metric.json")){
            if(stream==null)throw new IllegalStateException("Missing common native skill metric");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            return root.getAsJsonObject("source_anchor").get("translation_z").getAsFloat();
        }catch(java.io.IOException|RuntimeException error){throw new IllegalStateException("Cannot bind common character-relative native skill scale",error);}
    }
    private NativeSkillMetric(){}
}
