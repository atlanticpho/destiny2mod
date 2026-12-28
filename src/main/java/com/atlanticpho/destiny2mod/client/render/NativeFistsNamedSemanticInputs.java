package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.entity.Entity;

/** Recovered Fists scalar quantities with explicit MC providers. The source
 * named-buffer publisher/actor hierarchy is not claimed to be captured. */
final class NativeFistsNamedSemanticInputs {
    record DistanceSample(NativeSolarSourceInputs.Distance sourceDistance,
                          NativeSolarSourceInputs.Bounds actualSourceBounds,
                          NativeSolarSourceInputs.View actualSourceView) {
        Map<String,Float> channels(){return Map.of("3557489A",sourceDistance.scaledSurfaceDistance());}
        Map<String,Object> snapshot(){var r=new LinkedHashMap<String,Object>();r.put("key","3557489A");r.put("source_name","system_camera_distance");r.put("quantity","max(0,lengthXYZ(view-center)-radius)*sourceDistanceScale");r.put("actual_source_bounds",new float[]{actualSourceBounds.x(),actualSourceBounds.y(),actualSourceBounds.z(),actualSourceBounds.radius()});r.put("actual_source_view",new float[]{actualSourceView.x(),actualSourceView.y(),actualSourceView.z(),actualSourceView.sourceDistanceScale()});r.put("value",sourceDistance.scaledSurfaceDistance());r.put("provider","MC actual effect bounds and active renderer view; source quantity adapter");r.put("native_named_buffer_publisher_captured",false);return r;}
    }
    /** Bounds, view and scale must be the actual effect/renderer samples. The
     * caller must not insert a zero sphere, entity eye, or missing-pose default. */
    static DistanceSample systemCameraDistance(byte[] actualOriginalCpu,
            NativeSolarSourceInputs.Bounds actualSourceBounds,NativeSolarSourceInputs.View actualSourceView,
            int actualEffectFlags,NativeSolarSourceInputs.OriginalLength sourceLength){
        return systemCameraDistance(NativeSolarSourceInputs.DistanceProgram.prepare(actualOriginalCpu),actualSourceBounds,actualSourceView,actualEffectFlags,sourceLength);
    }
    static DistanceSample systemCameraDistance(NativeSolarSourceInputs.DistanceProgram actualOriginalCpu,
            NativeSolarSourceInputs.Bounds actualSourceBounds,NativeSolarSourceInputs.View actualSourceView,
            int actualEffectFlags,NativeSolarSourceInputs.OriginalLength sourceLength){
        if(actualSourceBounds==null||actualSourceView==null||sourceLength==null)throw new IllegalArgumentException("Actual Fists bounds, active renderer view and source math required");
        if(actualSourceBounds.radius()<0||actualSourceView.sourceDistanceScale()<0)throw new IllegalArgumentException("Actual nonnegative spatial quantities required");
        var value=NativeSolarSourceInputs.distance(actualOriginalCpu,actualSourceBounds,actualSourceView,actualEffectFlags,sourceLength);
        if(!Float.isFinite(value.scaledSurfaceDistance()))throw new IllegalArgumentException("Nonfinite actual source system distance");
        return new DistanceSample(value,actualSourceBounds,actualSourceView);
    }
    record PhysicsSample(int owner,java.util.UUID ownerUuid,boolean actualMcOnGround,
                         float sourceVelocityX,float sourceVelocityY,float sourceVelocityZ,float sourceLinearSpeed){
        Map<String,Float> channels(){return Map.of("6A68789F",actualMcOnGround?0.0f:1.0f,"5C6FEDF6",sourceLinearSpeed);}
        Map<String,Object> snapshot(){var r=new LinkedHashMap<String,Object>();r.put("owner",owner);r.put("owner_uuid",ownerUuid.toString());r.put("MC_on_ground",actualMcOnGround);r.put("MC_contact_predicate_adapter",true);r.put("native_runtime_1E9_writer_captured",false);r.put("actual_velocity_source_units_per_second",new float[]{sourceVelocityX,sourceVelocityY,sourceVelocityZ});r.put("linear_speed",sourceLinearSpeed);r.put("velocity_provider","actual completed MC tick displacement (position minus xo/yo/zo); source Z-up axes (MCx,-MCz,MCy), blocks/tick *20 *common NativeSkillMetric");r.put("native_body_point_angular_fallback_captured",false);return r;}
    }
    /** Sample movement actually completed by the displayed actor. LivingEntity
     * travel writes next-tick gravity and friction into getDeltaMovement after
     * collision resolution: even an idle grounded player retains negative Y.
     * That accumulator is not the rendered body's speed. The same endpoints
     * drive Entity.getPosition(partial), including remote interpolation, steps
     * and vertical travel; no ground-only zeroing or guessed speed threshold.
     * This remains an MC linear-velocity adapter, not the native angular branch. */
    static PhysicsSample mcEntityPhysics(Entity actualOwner,NativeSolarSourceInputs.OriginalLength sourceLength){
        if(actualOwner==null||sourceLength==null)throw new IllegalArgumentException("Actual MC physical owner and source length math required");
        float x=(float)NativeSkillMetric.sourceUnits((actualOwner.getX()-actualOwner.xo)*20.0),
              y=(float)NativeSkillMetric.sourceUnits((actualOwner.zo-actualOwner.getZ())*20.0),
              z=(float)NativeSkillMetric.sourceUnits((actualOwner.getY()-actualOwner.yo)*20.0);
        float speed=sourceLength.length(x,y,z);
        if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(z)||!Float.isFinite(speed))throw new IllegalArgumentException("Nonfinite actual MC body velocity");
        return new PhysicsSample(actualOwner.getId(),actualOwner.getUUID(),actualOwner.onGround(),x,y,z,speed);
    }
    record InvisibilitySample(int actualActor,java.util.UUID actualActorUuid,boolean actualMcInvisible,boolean actualMcRemoved){
        float level(){return actualMcInvisible?1.0f:0.0f;}
        Map<String,Float> channels(){return Map.of("BBE0B10F",level());}
        Map<String,Object> snapshot(){var r=new LinkedHashMap<String,Object>();r.put("key","BBE0B10F");r.put("source_name","invisibility_level");r.put("actual_controlled_actor",actualActor);r.put("actual_controlled_actor_uuid",actualActorUuid.toString());r.put("actual_MC_isInvisible",actualMcInvisible);r.put("actual_MC_removed",actualMcRemoved);r.put("value",level());r.put("provider","actual controlled source actor Entity.isInvisible; explicit MC visibility quantity");r.put("missing_input_default",false);r.put("native_fractional_request_fades_or_creator_captured",false);return r;}
    }
    /** Each sequence/child supplies its actual controlled actor. A real false
     * read produces0; a missing actor cannot stand in for ordinary visibility. */
    static InvisibilitySample invisibility(Entity actualControlledActor){
        if(actualControlledActor==null)throw new IllegalArgumentException("Actual controlled source actor required for invisibility_level");
        return new InvisibilitySample(actualControlledActor.getId(),actualControlledActor.getUUID(),actualControlledActor.isInvisible(),actualControlledActor.isRemoved());
    }
    private NativeFistsNamedSemanticInputs(){}
}
