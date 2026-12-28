package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient;
import com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.*;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Original Blade model/material programs at the existing explicit MC RIGHT
 * primary_weapon attachment. Native held hand/view/visibility selection is
 * still unresolved; actual first/final salvo policy remains in its MC owner. */
public final class NativeBladeBarrageHeldSource {
    static final String CATALOG="destiny2mod:native_skills/hunter/blade_barrage/native_held1/catalog.json";
    static final String CATALOG_SHA256="7ed0c141180a2916f5b5988d017e44254569b58d66df58af3862a6a3ac4cce84";
    private static final long INVENTORY=375052471L;
    private static final String MODEL="80CEEFD7",OPAQUE="80CEAD22",TRANSPARENT="80CEEFD3",OBJECT_KEY="D3583E54";
    private static NativeSolarSourceAssets assets;
    private static Map<Integer,JsonObject> selected=Map.of();
    record Prepared(Map<Integer,JsonObject> selected,String model,Set<String> baseMaterials,
                    Map<Integer,String> replacements,Map<Integer,String> additions,float lifetime) {}
    private static Map<Integer,String> stages(JsonObject work,String key)throws IOException {
        Map<Integer,String> result=new LinkedHashMap<>();
        for(var entry:work.getAsJsonObject(key).entrySet()){
            int stage=Integer.parseInt(entry.getKey());
            if(result.put(stage,entry.getValue().getAsString())!=null)throw new IOException("Duplicate held pass "+stage);
        }
        return Map.copyOf(result);
    }
    private static Prepared currentPrepared;
    private static final String PHASE_INPUT_POLICY="MC_GUARDIAN_CAST_ID_U32_AS_SOURCE_RUNTIME_OWNER_HANDLE";
    /** The recovered owner-handle producer is pure. The actual accepted high31
     * MC cast ID explicitly replaces the source u32 runtime handle; it is not
     * a recovered D2 live handle, creation clock, or publication revision. */
    static float sourcePhaseForHandle(int ownerHandleU32){
        int upper=(ownerHandleU32*1664525+1013904223)>>>16;
        return (float)upper*Float.intBitsToFloat(0x37800080);
    }
    static float[] phaseForCast(long identity){
        if(!GuardianActionIdentity.valid(identity))throw new IllegalArgumentException("Actual accepted Blade cast identity required");
        float value=sourcePhaseForHandle((int)GuardianActionIdentity.cast(identity));
        return new float[]{value,value,value,value};
    }
    /** Input completeness under this explicit MC handle mapping, independent
     * of the still-unrecovered native actor/lifecycle dispatch. */
    public static Map<String,Set<String>> diagnosticMissingInputs(){return Map.of();}
    static boolean supports(long hash){return hash==INVENTORY;}
    static Prepared prepare(NativeSolarSourceAssets source)throws IOException {
        var proof=source.parameter("blade_native_held_root0");
        var rows=new LinkedHashMap<Integer,JsonObject>();
        for(var value:proof.getAsJsonArray("selected_parts")){
            var row=value.getAsJsonObject();int id=row.get("part").getAsInt();
            rows.put(id,row);
        }
        JsonObject work=null;
        for(var value:source.parameter("hunter_blade_fx_overrides").getAsJsonArray("works")){
            var row=value.getAsJsonObject();
            if(!row.has("replacements"))continue;
            work=row;break;
        }
        var replacement=stages(work,"replacements");
        var addition=stages(work,"additions");
        var base=new LinkedHashSet<String>();
        for(var part:rows.values())base.add(part.get("material").getAsString());
        float lifetime=work.get("duration_seconds").getAsFloat();
        for(var table:List.of(replacement,addition))for(String tag:table.values()){
            source.stage(tag,"Vertex");source.stage(tag,"Pixel");
        }
        return new Prepared(Map.copyOf(rows),proof.get("model").getAsString(),Set.copyOf(base),replacement,addition,lifetime);
    }
    static void resources(NativeSolarSourceAssets sources,Prepared prepared){
        assets=sources;currentPrepared=prepared;selected=prepared.selected();
    }
    static void retire(Prepared owned){if(currentPrepared==owned){assets=null;currentPrepared=null;selected=Map.of();}}
    private static boolean partIdentity(JsonObject row){int part=row.get("part").getAsInt();return row.get("primitive_type").getAsInt()==5&&"MainGeom0".equals(row.get("lod").getAsString())
        &&(part==0&&OPAQUE.equals(row.get("material").getAsString())&&row.get("render_stage").getAsInt()==0&&row.get("index_offset").getAsInt()==0&&row.get("index_count").getAsInt()==4226
            ||part==8&&TRANSPARENT.equals(row.get("material").getAsString())&&row.get("render_stage").getAsInt()==7&&row.get("index_offset").getAsInt()==4227&&row.get("index_count").getAsInt()==1205);}
    private static boolean samePart(JsonObject actual,JsonObject expected){for(String key:List.of("part","material","lod","render_stage","primitive_type","index_offset","index_count"))if(!Objects.equals(actual.get(key),expected.get(key)))return false;return true;}
    static boolean certified(JsonObject model,JsonObject mesh,JsonObject part,String material){return assets!=null&&MODEL.equals(model.get("model").getAsString())&&mesh.get("mesh").getAsInt()==0
        &&(material.equals(part.get("material").getAsString())||material.equals("80CECD62")||part.get("render_stage").getAsInt()==0&&material.equals("80CECD6C"))
        &&partIdentity(part)&&samePart(part,selected.get(part.get("part").getAsInt()));}
    static boolean ready(int ownerId,long identity){
        if(assets==null||!GuardianActionIdentity.valid(identity))return false;
        var mc=Minecraft.getInstance();if(mc.level==null||!(mc.level.getEntity(ownerId) instanceof AbstractClientPlayer owner))return false;
        return owner.level()==mc.level&&owner.isAlive()&&!owner.isRemoved()&&!owner.isInvisible()&&!owner.isSpectator()
            &&GuardianActionClient.actionKind(owner)==141&&GuardianActionClient.actionInstance(owner)==identity&&!NativeSkillReleaseClient.released(owner,INVENTORY);
    }
    static boolean needsFrame(){return NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.TP).stream().anyMatch(h->supports(h.inventoryHash())&&h.actionKind()==141&&ready(h.ownerId(),h.cast()));}
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
        var mc=Minecraft.getInstance();if(!supports(held.inventoryHash())||held.actionKind()!=141||held.view()!=NativeSkillMeshAssets.View.TP||!ready(held.ownerId(),held.cast())
            ||held.frame()!=GuardianPoseSockets.frame()||held.level()!=mc.level)return;
        float[] phase=transparent?phaseForCast(held.cast()):null;
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});var affine=NativeHunterSolarKnifeHeldSource.sourceToCommon(held,space);
        var override=NativeBladeBarrageFxPresentation.heldOverride(held,currentPrepared);
        Map<String,float[]> inputs;
        if(override!=null){
            inputs=override.inputs();
            if(transparent)inputs.putIfAbsent(OBJECT_KEY,phase);
        }else inputs=transparent?Map.of(OBJECT_KEY,phase):Map.of();
        int passes=override==null?meshes.heldSource(MODEL,pose,inputs,Map.of(),shared,targets,scene,transparent,affine,false)
            :meshes.heldSourceOverrides(MODEL,pose,inputs,override.replacements(),override.additions(),shared,targets,scene,transparent,affine,false);
        if(passes!=(transparent&&override!=null?2:1))throw new IOException("Selected Blade main-view/Work5 pass count differs");

    }
    private NativeBladeBarrageHeldSource(){}
}
