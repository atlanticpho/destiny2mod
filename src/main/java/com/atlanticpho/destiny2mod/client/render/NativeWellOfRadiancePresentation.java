package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;

/** Well's own placed source sword follows the authoritative deployed field.
 * Its original short particle Works remain independent of this model lifetime. */
final class NativeWellOfRadiancePresentation {
    record Field(GuardianElementEffects.NativeEvent event) {}
    static final String SWORD="80C3BDCF";
    private static NativeSolarGrenadeFactory.Resources resources;

    static void install(NativeSolarGrenadeFactory.Resources actual,NativeSolarMcMeshRenderer meshes)throws IOException {
        meshes.bindHeld(actual.assets().parameter("well_placed_model"));
        resources=actual;
    }

    static void clear(){resources=null;}

    static List<Field> liveFields(){
        if(resources==null||Minecraft.getInstance().level==null)return List.of();
        var events=GuardianElementEffects.nativeEvents(2274196887L);
        if(events.isEmpty())return List.of();
        return events.stream()
            .filter(e->e.inventoryHash()==2274196887L&&e.element()==GuardianElement.SOLAR
                &&"field_start".equals(e.phase()))
            .map(Field::new).toList();
    }

    /** Used by the shared source mesh reader's existing single-bone branch. */
    static boolean certified(com.google.gson.JsonObject model,com.google.gson.JsonObject mesh,
            com.google.gson.JsonObject part,String material){
        return resources!=null&&SWORD.equals(model.get("model").getAsString())
            &&mesh.get("mesh").getAsInt()==0&&java.util.Set.of("80C34CDD","80C37723","80C2F651","80C2F65F").contains(material)
            &&"MainGeom0".equals(part.get("lod").getAsString())
            &&part.get("part").getAsInt()==0&&part.get("render_stage").getAsInt()==0
            &&part.get("index_offset").getAsInt()==0&&part.get("index_count").getAsInt()==13904;
    }

    static void render(Field field,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean transparent,Map<String,float[]> actualMaterialInputs)throws IOException {
        var event=field.event();
        if(resources==null||!GuardianElementEffects.nativeEventLive(event))return;
        var input=actualMaterialInputs.get("A98CE5CA");
        if(input==null||input.length!=4)throw new IllegalStateException("Well original sword requires actual A98CE5CA");
        for(float value:input)if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite Well source material input");
        var p=space.positionFromMc(event.position());
        // Explicit MC placed-field adapter: source Z stays upright, model
        // scale/translation/UV decode and all original vertices stay intact.
        var pose=new NativeSolarWork33.Pose(0,0,0,1, (float)p.x,(float)p.y,(float)p.z,1);
        var selected=NativeWellOfRadianceParticles.materials(event);
        var inputs=new java.util.HashMap<>(actualMaterialInputs);inputs.putAll(selected.inputs());
        meshes.heldSourceOverrides(SWORD,pose,inputs,selected.replacements(),selected.additions(),shared,targets,scene,transparent,null,false);
    }

    private NativeWellOfRadiancePresentation(){}
}
