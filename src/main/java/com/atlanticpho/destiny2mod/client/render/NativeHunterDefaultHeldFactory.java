package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Basic item-selected original held actor, with an explicit MC palm host.
 * The actual Guardian hierarchy23 provider is proved separately. This class
 * never writes it, renames it a C34923 FP locator, or changes accepted actions.
 * Original held source has stage0 only; projectile fire additions do not apply. */
final class NativeHunterDefaultHeldFactory {
    private static final String MODEL="80C33BD4",MATERIAL="80C33BD1";
    private static final String POLICY="EXACT_BASIC_ITEM_SELECTED_HELD_ACTOR_WITH_EXPLICIT_MC_PALM_HOST";
    private static final String ABI="EXACT_C33BD4_SELECTED_BONE0_WITH_ACTUAL_MC_HELD_CAMERA_RELATIVE_AFFINE";
    private static JsonObject contract;
    private static Matrix4f ownInverseBlocks;
    static boolean supports(long hash){return hash==4016776973L||hash==4016776974L;}
    static void prepareSources(NativeSolarSourceAssets source)throws IOException {
        var selected=source.parameter("hunter_default_held_factory");
        var grip=selected.getAsJsonObject("own_grip");
        Matrix4f own=matrix(grip.getAsJsonArray("inverse_grip_mesh_to_locator_column_major"));
        NativeHunterDefaultFpLocatorBridge.install(source);
        float u=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
        contract=selected;ownInverseBlocks=own.m30(own.m30()/u).m31(own.m31()/u).m32(own.m32()/u);
    }
    private static boolean partMatches(JsonObject p){return p.get("part").getAsInt()==0&&p.get("render_stage").getAsInt()==0
        &&p.get("primitive_type").getAsInt()==5&&p.get("index_offset").getAsInt()==0&&p.get("index_count").getAsInt()==1394
        &&p.get("flags").getAsInt()==16389&&"GripStock0".equals(p.get("lod").getAsString())&&MATERIAL.equals(p.get("material").getAsString());}
    static boolean certified(JsonObject model,JsonObject mesh,JsonObject part,String material){
        return ownInverseBlocks!=null&&MODEL.equals(model.get("model").getAsString())&&mesh.get("mesh").getAsInt()==0
            &&MATERIAL.equals(material)&&partMatches(part);
    }
    static boolean ready(){return ownInverseBlocks!=null;}
    /** Cancel the old model's already-applied inverse before applying the own
     * held actor's inverse. Never multiply two inverse grips together. */
    private static Matrix4f actualHeldAffine(NativeSkillHeldSourceCapture.Held held)throws IOException {
        var adjusted=held.heldLocalBlocksToWorldRelative().mul(held.locatorToMesh()).mul(ownInverseBlocks);
        if(!adjusted.isFinite())throw new IOException("Nonfinite actual selected held rebase");return adjusted;
    }
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
        if(!supports(held.inventoryHash())||!ready())throw new IOException("Own source-selected held factory is not installed");
        if(held.frame()!=GuardianPoseSockets.frame()||held.level()!=Minecraft.getInstance().level)throw new IOException("Actual same-frame selected held capture required");
        if(transparent){return;}
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        int passes=meshes.heldSource(MODEL,pose,Map.of(),Map.of(),shared,targets,scene,false,
            sourceToCommon(held,actualHeldAffine(held),space),held.view()==NativeSkillMeshAssets.View.FP);
        if(passes!=1)throw new IOException("Selected held actor must submit its one original stage0 pass");

    }
    private static float[] sourceToCommon(NativeSkillHeldSourceCapture.Held held,Matrix4f matrix,NativeSolarMcSpace space){
        float scale=1f/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;var out=new Matrix4f();
        var basis=new Vector3f();var column=new Vector4f();
        for(int i=0;i<3;i++){var v=matrix.transformDirection(basis.set(i==1?scale:0,i==2?-scale:0,i==0?-scale:0));var p=space.vectorFromMc(new Vec3(v.x,v.y,v.z));out.setColumn(i,column.set((float)p.x,(float)p.y,(float)p.z,0));}
        var v=matrix.getTranslation(new Vector3f());var p=space.positionFromMc(held.cameraOrigin().add(v.x,v.y,v.z));
        out.setColumn(3,column.set((float)p.x,(float)p.y,(float)p.z,1));if(!out.isFinite())throw new IllegalArgumentException("Finite selected held affine required");return out.get(new float[16]);
    }
    static JsonObject evidence(NativeSkillHeldSourceCapture.Held held)throws IOException {
        if(!ready()||!supports(held.inventoryHash()))throw new IOException("Selected held source not installed");
        var row=new JsonObject();var gson=new Gson();row.addProperty("policy",POLICY);row.addProperty("model",MODEL);row.addProperty("wrapper","80C37834");
        row.addProperty("socket_component","80C37833");row.addProperty("source_grip_recovered",true);row.addProperty("native_held_factory_recovered",true);
        row.addProperty("native_basic_held_actor_factory_recovered",true);row.addProperty("native_held_material_selection_recovered",true);
        row.addProperty("native_held_locator_selection_recovered",false);row.addProperty("native_FP_locator_selection_recovered",false);
        row.addProperty("native_FP_held_factory_context_recovered",false);row.addProperty("MC_palm_host",true);
        row.addProperty("actual_inventory_hash",held.inventoryHash());row.addProperty("actual_action",held.actionKind());row.addProperty("actual_cast",held.cast());row.addProperty("actual_frame",held.frame());row.addProperty("actual_view",held.view().name());
        row.add("own_source_grip",contract.getAsJsonObject("own_grip").deepCopy());row.add("source_factory_proofs",contract.getAsJsonObject("source_proofs").deepCopy());
        row.add("actual_baseline_binding_grip",NativeHunterSolarKnifeHeldSource.baselineGripEvidence(held));
        row.add("actual_rebased_held_affine",gson.toJsonTree(actualHeldAffine(held).get(new float[16])));
        row.add("actual_selected_held_inverse_MC",gson.toJsonTree(ownInverseBlocks.get(new float[16])));
        if(held.view()==NativeSkillMeshAssets.View.FP)row.add("actual_FP_locator_bridge",NativeHunterDefaultFpLocatorBridge.evidence(held));
        row.addProperty("application","Cancel old model inverse and apply own C37833 inverse once at the actual accepted MC palm; raw original FP23 primary placement is withheld until its final live composition is recovered.");return row;
    }
    private static Matrix4f matrix(JsonArray values)throws IOException {if(values.size()!=16)throw new IOException("Complete own grip matrix required");
        float[] x=new float[16];for(int i=0;i<16;i++)x[i]=values.get(i).getAsFloat();var m=new Matrix4f().set(x);if(!m.isFinite())throw new IOException("Finite own grip matrix required");return m;}
    static void clear(){NativeHunterDefaultFpLocatorBridge.clear();contract=null;ownInverseBlocks=null;}
    private NativeHunterDefaultHeldFactory(){}
}
