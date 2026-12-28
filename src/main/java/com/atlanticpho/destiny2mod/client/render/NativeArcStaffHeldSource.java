package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Map;

/** Source Staff base and Work0 additional material on the same actual mesh.
 * The paid MC parent owns the display; the source sequence owns Work0 time. */
final class NativeArcStaffHeldSource {
    private static NativeSolarGrenadeFactory.Resources resources;
    private static Map<Integer,String> additions=Map.of();
    private static float strength;
    private record LayerKey(int sequence,int work){}
    private record Passes(Map<Integer,String> replacement,Map<Integer,String> addition){}
    private static Map<LayerKey,Passes> aspectSources=Map.of();
    private static final Map<Long,java.util.LinkedHashMap<LayerKey,NativeSolarWorkClock.State>> live=new java.util.HashMap<>();
    static void aspect(long cast,int seq,int work,NativeSolarWorkClock.State clock){
        var key=new LayerKey(seq,work);
        if(clock!=null){
            if(!aspectSources.containsKey(key))throw new IllegalStateException("Unbound staff layer "+key);
            live.computeIfAbsent(cast,id->new java.util.LinkedHashMap<>()).put(key,clock);
        }else{
            var active=live.get(cast);
            if(active!=null){active.remove(key);if(active.isEmpty())live.remove(cast);}
        }
    }
    private static float[] cameraInitial;
    static boolean supports(long item){return item==3769507633L;}
    static void install(NativeSolarGrenadeFactory.Resources actual,NativeSolarMcMeshRenderer meshes,JsonObject binding)throws IOException {
        resources=actual;
        meshes.bindHeld(binding);
        for(var material:materialDependencies())meshes.bindMaterial(binding.get("model").getAsString(),material);
    }
    static com.google.gson.JsonObject loadSource(NativeSolarSourceAssets assets)throws IOException {
        var layers=new java.util.HashMap<LayerKey,Passes>();
        for(var v:assets.parameter("arc_aspect_staff").getAsJsonArray("works")){
            var row=v.getAsJsonObject();
            var key=new LayerKey(Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),row.get("work").getAsInt());
            var layer=NativeFistsBodyMaterialStack.originalDefinition(row);
            // LOD0 rigid staff uses the unskinned member of each selected five-material bundle.
            String base=java.util.HexFormat.of().withUpperCase().toHexDigits(layer.originalMaterialBundle5(layer.replacement40()[0])[0]);
            String glow=java.util.HexFormat.of().withUpperCase().toHexDigits(layer.originalMaterialBundle5(layer.additional10()[7])[0]);
            NativeSolarMcMeshRenderer.sourceRoute(assets,base,0,false);
            NativeSolarMcMeshRenderer.sourceRoute(assets,glow,7,false);
            layers.put(key,new Passes(Map.of(0,base),Map.of(7,glow)));
        }
        aspectSources=Map.copyOf(layers);
        var proof=assets.parameter("arc_staff_held_model");
        var work=assets.parameter("arc_staff_held_work0");
        strength=work.getAsJsonArray("strength").get(0).getAsFloat();
        cameraInitial=new float[4];for(int i=0;i<4;i++)cameraInitial[i]=work.getAsJsonArray("camera_weight_initial").get(i).getAsFloat();
        additions=Map.of(work.get("stage").getAsInt(),work.get("material").getAsString());
        for(var entry:additions.entrySet())NativeSolarMcMeshRenderer.sourceRoute(assets,entry.getValue(),entry.getKey(),false);
        return proof;
    }
    static void clear(){resources=null;live.clear();}
    static void retireSources(){additions=Map.of();cameraInitial=null;aspectSources=Map.of();}
    static java.util.Collection<String> materialDependencies(){
        var result=new java.util.LinkedHashSet<>(additions.values());
        for(var passes:aspectSources.values()){result.addAll(passes.replacement().values());result.addAll(passes.addition().values());}
        return result;
    }
    static float[] initialCameraWeight(){return cameraInitial.clone();}
    static float materialStrength(){return strength;}
    static boolean certified(JsonObject model,JsonObject mesh,JsonObject part,String material){
        return resources!=null&&"80C33608".equals(model.get("model").getAsString())&&mesh.get("mesh").getAsInt()==0
            &&"80C33607".equals(material)&&"MainGeom0".equals(part.get("lod").getAsString())
            &&part.get("part").getAsInt()==0&&part.get("render_stage").getAsInt()==0
            &&part.get("index_offset").getAsInt()==0&&part.get("index_count").getAsInt()==14156;
    }
    static List<NativeSkillHeldSourceCapture.Held> current(){return NativeArcStaffEnergySource.currentHeld();}
    static boolean needsFrame(){return !current().isEmpty();}
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException{
        if(!supports(held.inventoryHash())||held.view()!=NativeSkillMeshAssets.View.TP||!NativeArcStaffEnergySource.currentHeld(held))return;
        var layers=live.get(held.cast());
        if(layers!=null){
            var selected=layers.lastEntry();
            var passes=aspectSources.get(selected.getKey());
            var clock=selected.getValue();
            float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;
            var inputs=new java.util.HashMap<String,float[]>();
            NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);
            NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1);
            var player=((net.minecraft.client.multiplayer.ClientLevel)held.level()).getEntity(held.ownerId());
            NativeSolarMcFrameBindings.scalar(inputs,"BBE0B10F",player!=null&&player.isInvisible()?1:0);
            inputs.put("49F1B2CB",initialCameraWeight());
            var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
            int submitted=meshes.heldSourceOverrides("80C33608",pose,inputs,passes.replacement(),passes.addition(),shared,targets,scene,transparent,NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held,space),false);

            return;
        }
        var cast=NativeArcStaffEnergyPresentation.heldMaterialCast(held);
        var active=cast!=null&&cast.scene.heldMaterialClock()!=null;
        if(transparent&&!active)return;
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        int submitted=meshes.heldSource("80C33608",pose,active?cast.materialInputs():Map.of(),active?additions:Map.of(),shared,targets,scene,transparent,NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held,space),false);

    }
    private NativeArcStaffHeldSource(){}
}
