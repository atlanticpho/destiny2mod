package com.atlanticpho.destiny2mod.client.render;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;

/** Connects the selected recipient's kind5 callback to its posed body. */
final class NativeFistsWork29BodySurface {
    private final UUID actualPaidOwnerUuid;
    private final long actualPaidCast;
    private final NativeFistsBodyMaterialStack.Target target;
    private final NativeFistsBodyMaterialStack.Unit unit;

    NativeFistsWork29BodySurface(UUID paidOwnerUuid,long paidCast,
            LivingEntity actualContactTarget,NativeSolarMcSpace actualChildSourceSpace,
            String actualChildAllocation,String exactWork29SourceContext) {
        this(paidOwnerUuid,paidCast,actualContactTarget,actualChildSourceSpace,actualChildAllocation,
                exactWork29SourceContext,NativeFistsBodyMaterialSources.definition(0x80A5B63E,1));
    }

    NativeFistsWork29BodySurface(UUID paidOwnerUuid,long paidCast,
            LivingEntity actualContactTarget,NativeSolarMcSpace actualChildSourceSpace,
            String actualChildAllocation,String sourceContext,NativeFistsBodyMaterialStack.SourceDefinition source) {
        actualPaidOwnerUuid=Objects.requireNonNull(paidOwnerUuid);
        if(paidCast<=0)throw new IllegalArgumentException("Actual accepted paid parent required");
        actualPaidCast=paidCast;
        Objects.requireNonNull(actualContactTarget);
        if(actualContactTarget.isRemoved())throw new IllegalArgumentException("Removed contact target");
        // Explicit MC target-domain bridge approved from the original factory's
        // prepared+20/related-header+10 selectedTarget. This does not claim the
        // final native child entity2C was captured, and never uses paidOwner as
        // a substitute for a different contact target.
        target=new NativeFistsBodyMaterialStack.Target(actualContactTarget,
                actualContactTarget,actualChildSourceSpace,actualChildAllocation,
                sourceContext,source.origin(),false);
        unit=new NativeFistsBodyMaterialStack.Unit(paidCast,source);
    }

    /** Caller is the real child sequence's original kind5 start callback. */
    void startOriginalWork1(NativeSolarWorkClock.State actualOriginalWorkClock,
            Supplier<Map<String,float[]>> actualTargetFrameInputs) {
        if(target.actualTarget().isRemoved())return;
        unit.start(target,actualOriginalWorkClock,actualTargetFrameInputs);
    }

    /** Original kind5 end, actual child STOP, or actual owner/world disposal. */
    void endOriginalWork1(String actualReason) { unit.end(actualReason); }
    boolean active(){return unit.active();}
    List<NativeFistsBodyMaterialStack.Overlay> overlays(){return unit.overlays();}
    NativeFistsBodyMaterialStack.Target actualTarget(){return target;}
    Map<String,Object> snapshot(){
        var out=new LinkedHashMap<String,Object>(unit.snapshot());
        out.put("ownership_paid_owner_uuid",actualPaidOwnerUuid.toString());
        out.put("ownership_paid_cast",actualPaidCast);
        out.put("actual_contact_target_uuid",target.actualTarget().getUUID().toString());
        out.put("MC_controlled_actor_bridge",target.sourceContext());
        if(target.sourceOrigin()==NativeFistsBodyMaterialStack.SourceOrigin.WORK29_CREATED_WRAPPER){
            out.put("native_prepared_selected_target_field","1727E29 prepared+20");
            out.put("native_related_root_selected_target_field","1446A40 related-root header+10");
        }
        out.put("native_component_entity2C_final_store_captured",false);
        return Map.copyOf(out);
    }
}
