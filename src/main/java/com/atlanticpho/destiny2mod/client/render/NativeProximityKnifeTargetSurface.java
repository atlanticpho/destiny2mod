package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedInputSources;
import java.io.*;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;

/** The selected recipient's original Work5 on its actual rendered MC body.
 * This is an explicit MC posed-surface provider, not a fabricated9436 component.
 * Native recipient-category/relationship inputs and the MC five-second response
 * window remain separate policies in the real accepted-target phase. */
final class NativeProximityKnifeTargetSurface {
    record Overlay(NativeProximityKnifePresentation.Cast cast,LivingEntity target,
                   NativeProximityKnifePresentation.Phase phase,String material,Map<String,float[]> inputs) {}
    record Source(NativeHudCurve strength,NativeSolarModelOverrides.Definition override,String material,NativeSolarNamedGraph.Vec4 initial) {}
    static boolean wanted(LivingEntity actor){
        if(!NativeProximityKnifePresentation.enabled()||actor==null)return false;
        for(var cast:NativeProximityKnifePresentation.activeCasts())for(var phase:cast.phases)
            if(phase.scope==3&&phase.sequence==0x80A5B717&&phase.targetId==actor.getId()&&phase.materialActive
                &&actor.level()==cast.owner.level()&&actor.level().getEntity(actor.getId())==actor&&!actor.isRemoved()&&actor.isAlive())return true;
        return false;
    }
    static Source prepare(NativeSolarSourceAssets assets) throws java.io.IOException {
        var row=assets.parameter("proximity_knife_target_work5");
        var definition=NativeSolarModelOverrideSources.source(0x80C3A6F6);
            // This is the definition read by3434E0's additional path. MC supplies
            // a body draw at stage7; no native model slots/handles are invented.
        int actual=definition.originalMaterials()[definition.additional10()[7]];
            return new Source(new NativeHudCurve(row.getAsJsonObject("strength").getAsJsonObject("expression")),definition,String.format("%08X",actual),
                NativeSolarNamedInputSources.source(0x80A5B716).channels().stream().filter(c->c.key()==0xD3583E54).findFirst().orElseThrow().initial());

    }
    static List<Overlay> overlays(NativeProximityKnifePresentation.Cast cast){
        var out=new ArrayList<Overlay>();var mc=Minecraft.getInstance();if(mc.level==null||cast.owner.level()!=mc.level)return List.of();
        for(var phase:cast.phases){
            if(phase.scope!=3||phase.sequence!=0x80A5B717||!phase.materialActive||phase.materialClock==null)continue;
            var entity=mc.level.getEntity(phase.targetId);if(!(entity instanceof LivingEntity target)||target==cast.owner||target.isRemoved()||!target.isAlive())continue;
            var selected=cast.resource().assets().knifeTarget;var clock=phase.materialClock;
            float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
            float age=clock.selectedDuration>0?Math.clamp(1-remaining/clock.selectedDuration,0,1):0;
            float strength=selected.strength.evaluateScalar(age);var inputs=new LinkedHashMap<String,float[]>();
            var hex=java.util.HexFormat.of().withUpperCase();
            for(var e:phase.scalarValues().entrySet())NativeSolarMcFrameBindings.scalar(inputs,hex.toHexDigits(e.getKey().intValue()),e.getValue());
            // The local receiver has a retained source initial value. The MC
            // bridge delivers no response message; it does not claim that no
            // such message can occur in the native game.
            if(!inputs.containsKey("D3583E54")){
                var v=selected.initial();
                inputs.put("D3583E54",new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())});
            }

            NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",strength);
            out.add(new Overlay(cast,target,phase,selected.material,inputs));
        }return List.copyOf(out);
    }
    /** Main-view actual MC vertices, before re-rendering through the source
     * material. Moving/rotating the camera must not relocate this world bound. */

    private NativeProximityKnifeTargetSurface(){}
}
