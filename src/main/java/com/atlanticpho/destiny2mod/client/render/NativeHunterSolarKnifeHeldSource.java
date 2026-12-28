package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Basic Light/Proximity use their source-selected held actor. Weighted/Trick
 * retain their accepted MC projectile-surface display. Every view keeps the
 * actual accepted action/palm host; native FP held locator remains unknown. */
final class NativeHunterSolarKnifeHeldSource {
    private static final long WEIGHTED=4016776975L,TRICK=4016776972L,LIGHT=4016776974L,PROXIMITY=4016776973L;
    static boolean supports(long hash){return hash==WEIGHTED||hash==TRICK||hash==LIGHT||hash==PROXIMITY;}

    @FunctionalInterface interface Source {byte[] read(String path)throws IOException;}
    record Curve(float duration,JsonObject expression) {
        float[] sample(float ticks){
            if(!Float.isFinite(ticks)||ticks<0)throw new IllegalArgumentException("Actual held action clock required");
            float progress=Math.clamp(ticks/20f/duration,0,1);
            return NativeSolarObjectExpressions.evaluate(expression,Map.of("original_progress_input0",new float[]{progress,progress,progress,progress}));
        }
    }
    private record Policy(JsonObject sourceGrips,JsonObject descriptor) {}
    record Prepared(NativeHunterSolarKnifeInputs inputs,Curve trick){
        float[] trick(float ticks){return trick.sample(ticks);}
    }
    private static Prepared prepared;
    static Prepared prepare(NativeSolarSourceAssets assets)throws IOException{
        return new Prepared(new NativeHunterSolarKnifeInputs(assets.parameter("hunter_solar_knife_inputs")),compileTrick(assets.parameter("hunter_solar_knife_work2")));
    }
    static void install(Prepared value){prepared=java.util.Objects.requireNonNull(value);}
    static NativeHunterSolarKnifeInputs inputs(){return prepared.inputs();}
    private static byte[] readBundled(String path)throws IOException{
        try(var stream=NativeHunterSolarKnifeHeldSource.class.getResourceAsStream(path)){
            if(stream==null)throw new IOException("Missing held source policy "+path);return stream.readAllBytes();
        }
    }

    static boolean ready(int ownerId,long identity){
        var id=new NativeSolarGrenadeOwner.Identity(ownerId,identity);
        return ready(NativeHunterSolarKnifePresentation.activeCast(id),NativeProximityKnifePresentation.activeCast(id));
    }
    private static boolean ready(NativeHunterSolarKnifePresentation.Cast value,NativeProximityKnifePresentation.Cast proximity){
        if(prepared==null)return false;
        if((value!=null&&value.accepted.inventoryHash()==LIGHT||proximity!=null)&&!NativeHunterDefaultHeldFactory.ready())return false;
        var mc=Minecraft.getInstance();
        if(value!=null&&mc.level!=null&&value.owner.level()==mc.level
            &&value.owner.isAlive()&&!value.owner.isRemoved()&&value.end==null
            &&preReleaseAction(value.owner,value.id.cast(),value.accepted.inventoryHash())
            &&(value.accepted.inventoryHash()==LIGHT||value.phases.stream().anyMatch(p->p.scope==0&&!p.stopped)))return true;
        return proximity!=null&&mc.level!=null&&proximity.owner.level()==mc.level
            &&proximity.owner.isAlive()&&!proximity.owner.isRemoved()&&proximity.release==null&&!proximity.naturalEnd
            &&preReleaseAction(proximity.owner,proximity.id.cast(),PROXIMITY);
    }
    /** MC held selection follows the actual accepted action until its MC
     * release tick. A conditional source casting-effect head is not its owner. */
    private static boolean preReleaseAction(net.minecraft.world.entity.Entity entity,long cast,long hash){
        if(hash!=LIGHT&&hash!=PROXIMITY)return true;
        if(!(entity instanceof net.minecraft.client.player.AbstractClientPlayer player))return false;
        var profile=com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay.profile(hash);
        return profile!=null&&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)==cast
            &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionTime(player,Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))<profile.releaseTick();
    }

    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,
            NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent)throws IOException{
        if(!supports(held.inventoryHash())||held.frame()!=GuardianPoseSockets.frame()||held.level()!=Minecraft.getInstance().level)return;
        var id=new NativeSolarGrenadeOwner.Identity(held.ownerId(),held.cast());
        var value=held.inventoryHash()==PROXIMITY?null:NativeHunterSolarKnifePresentation.activeCast(id);
        if(!ready(value,held.inventoryHash()==PROXIMITY?NativeProximityKnifePresentation.activeCast(id):null))return;
        if(held.inventoryHash()==LIGHT||held.inventoryHash()==PROXIMITY){
            NativeHunterDefaultHeldFactory.render(held,space,meshes,shared,targets,scene,transparent);return;
        }
        boolean trick=held.inventoryHash()==TRICK;
        if(value==null||value.accepted.inventoryHash()!=held.inventoryHash())return;
        var assets=value.resource().assets();String model=trick?"80C3DCEE":"80C33F25";
        if(!model.equals(value.profile.model()))throw new IllegalStateException("Weighted/Trick MC held source no longer owns its selected projectile model");
        var inputs=new LinkedHashMap<String,float[]>();
        inputs.put("D3583E54",inputs().receiver(trick?0x80C3DCFE:0x80C33F4A));
        inputs.put("FCE565B9",new float[]{0,0,0,0});
        var additions=new LinkedHashMap<Integer,String>();
        if(trick)inputs.put("5572C77E",prepared.trick(held.sourceTime()));
        else{
            var source=NativeHunterSolarKnifeModelSources.selected(assets,0x80C3DCE4);
            if(!source.material().equals("80C37818"))throw new IllegalStateException("Weighted held material identity changed");
            NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",source.strength().evaluateScalar(0));additions.put(7,source.material());
        }
        var identityPose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        int passes;

            passes=meshes.heldSource(model,identityPose,inputs,additions,shared,targets,scene,
                transparent,sourceToCommon(held,space),
                held.view()==NativeSkillMeshAssets.View.FP);

    }

    /** The old prop exporter records R(source)=(Y,-Z,-X). Its mesh loader
     * divides source lengths by U after bone composition. Apply that exact
     * input basis to the captured held-local transform, then convert output
     * directions and its camera-relative origin to the supplied common space.
     * No camera offset, cast-space origin or projectile position is guessed. */
    static float[] sourceToCommon(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space){
        var matrix=held.heldLocalBlocksToWorldRelative();
        float scale=1f/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
        var basis=new Vector3f();var column=new Vector4f();
        var output=new Matrix4f();
        for(int i=0;i<3;i++){
            var axis=matrix.transformDirection(basis.set(i==1?scale:0,i==2?-scale:0,i==0?-scale:0));
            var actual=space.vectorFromMc(new Vec3(axis.x,axis.y,axis.z));
            output.setColumn(i,column.set((float)actual.x,(float)actual.y,(float)actual.z,0));
        }
        var relative=matrix.transformPosition(new Vector3f());
        var origin=space.positionFromMc(held.cameraOrigin().add(relative.x,relative.y,relative.z));
        output.setColumn(3,column.set((float)origin.x,(float)origin.y,(float)origin.z,1));
        if(!output.isFinite())throw new IllegalArgumentException("Nonfinite actual held knife frame");
        return output.get(new float[16]);
    }

    private static Curve compileTrick(JsonObject document){
        JsonObject selected=null;
        for(var item:document.getAsJsonArray("works")){
            var row=item.getAsJsonObject();
            if(row.get("sequence").getAsString().equals("80C3DCFD")&&row.get("work").getAsInt()==2){
                if(selected!=null)throw new IllegalStateException("Ambiguous held Trick curve");selected=row;
            }
        }
        if(selected==null||!selected.get("key").getAsString().equals("5572C77E"))throw new IllegalStateException("Held Trick curve not staged");
        byte[] source=HexFormat.of().parseHex(selected.get("raw112").getAsString());NativeSolarWork2.Definition.read(source);
        var raw=ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN);float duration=raw.getFloat(20);
        if(duration<=0||duration!=raw.getFloat(24))throw new IllegalStateException("Held Trick curve needs the actual equal source duration range");
        return new Curve(duration,selected.getAsJsonObject("expression").deepCopy());
    }

    /** Provenance for this exact loaded attachment, not a native held-factory
     * claim. The captured final affine already contains this inverse. */
    static JsonObject sourceGripEvidence(NativeSkillHeldSourceCapture.Held held)throws IOException{
        return NativeHunterDefaultHeldFactory.evidence(held);
    }
    /** Immutable existing accepted palm-binding evidence used only to remove its old inverse. */
    static JsonObject baselineGripEvidence(NativeSkillHeldSourceCapture.Held held)throws IOException{
        var policy=readPolicy(NativeHunterSolarKnifeHeldSource::readBundled);var sourceGrips=policy.sourceGrips();var sourceGripDescriptor=policy.descriptor();
        var binding=requireSourceGrip(held,sourceGrips);var authored=sourceGrips.getAsJsonObject("models").getAsJsonObject(Long.toString(held.inventoryHash()));
        var row=new JsonObject();row.add("contract",sourceGripDescriptor);
        row.addProperty("policy",sourceGrips.get("policy").getAsString());row.addProperty("source_grip_recovered",true);
        row.addProperty("native_held_factory_recovered",false);row.addProperty("native_held_locator_selection_recovered",false);row.addProperty("native_FP_locator_selection_recovered",false);
        row.addProperty("model",authored.get("model").getAsString());row.addProperty("wrapper",authored.get("wrapper").getAsString());
        row.addProperty("socket_component",authored.get("socket_component").getAsString());row.addProperty("source_name",sourceGrips.getAsJsonObject("name").get("text").getAsString());
        for(String field:new String[]{"row_offset","raw48","local_pose_bits","mesh_grip_point_source_lengths","inverse_grip_mesh_to_locator_column_major","inverse_times_grip_max_error"})row.add(field,authored.get(field));
        row.addProperty("actual_inventory_hash",held.inventoryHash());row.addProperty("actual_action",held.actionKind());row.addProperty("actual_cast",held.cast());row.addProperty("actual_frame",held.frame());row.addProperty("actual_view",held.view().name());
        var gson=new com.google.gson.Gson();row.add("actual_loaded_mesh_to_locator_MC",gson.toJsonTree(binding.meshToLocator().get(new float[16])));
        row.add("actual_loaded_grip_in_locator_MC",gson.toJsonTree(new float[]{binding.gripInLocator().x,binding.gripInLocator().y,binding.gripInLocator().z}));
        row.addProperty("application","Own source grip inverse enters the actual loaded binding once. The MC palm and accepted action/socket remain unchanged; heldSource consumes the captured final affine without a second grip inverse.");
        return row;
    }
    private static NativeSkillMeshAssets.Binding requireSourceGrip(NativeSkillHeldSourceCapture.Held held,JsonObject sourceGrips)throws IOException{
        long hash=held.inventoryHash();int action=hash==LIGHT?180:hash==PROXIMITY?179:0;
        if(action==0||held.actionKind()!=action)throw new IOException("Source named grip belongs only to its selected Light/Proximity action");
        var authored=sourceGrips.getAsJsonObject("models").getAsJsonObject(Long.toString(hash));
        if(authored==null||!authored.get("model").getAsString().equals(hash==LIGHT?"80C33F25":"80C3E523")
                ||authored.get("row_offset").getAsInt()!=0x300||!authored.get("name28").getAsString().equals("2E085C75")
                ||authored.get("condition20").getAsInt()!=0||authored.get("pose_selector24").getAsInt()!=0)
            throw new IOException("Changed own selected model/named grip source");
        var matches=NativeSkillMeshAssets.bindings().stream().filter(b->b.inventoryHash()==hash&&b.action()==action&&b.view()==held.view()&&b.hand()==NativeSkillMeshAssets.Hand.RIGHT).toList();
        if(matches.size()!=1)throw new IOException("Own named grip requires one actual loaded binding per item/view/action");
        var binding=matches.getFirst();var inverse=authored.getAsJsonArray("inverse_grip_mesh_to_locator_column_major");
        if(inverse.size()!=16)throw new IOException("Incomplete own grip inverse");
        float[] actual=binding.meshToLocator().get(new float[16]);
        for(int i=0;i<16;i++){
            float expected=inverse.get(i).getAsFloat();if(i>=12&&i<=14)expected=NativeSkillMetric.blocks(expected);
            if(!Float.isFinite(actual[i])||Math.abs(actual[i]-expected)>2e-6f)throw new IOException("Actual attachment does not consume the pinned own grip inverse at lane "+i);
        }
        if(binding.gripInLocator()==null||!binding.gripInLocator().isFinite()||binding.gripInLocator().length()>2e-6f)
            throw new IOException("Actual palm adapter does not map the authored own grip to its locator origin");
        return binding;
    }
    private static JsonObject checkedSourceGrip(JsonObject descriptor,Source source)throws IOException{
        String name=descriptor.get("resource").getAsString();
        if(!name.equals("destiny2mod:guardian_hunter_selected_grips.json"))throw new IOException("Unexpected own named grip resource");
            byte[] bytes=source.read("/assets/destiny2mod/guardian_hunter_selected_grips.json");
            var proof=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
            if(proof.get("schema").getAsInt()!=1||!proof.get("policy").getAsString().equals("OWN_AUTHORED_NAMED_GRIP_INVERSE_TO_EXPLICIT_MC_PALM_SLOT")
                    ||!proof.get("source_grip_recovered").getAsBoolean()||proof.get("native_held_factory_recovered").getAsBoolean()
                    ||proof.get("native_held_locator_selection_recovered").getAsBoolean()||proof.get("native_FP_locator_selection_recovered").getAsBoolean()
                    ||proof.get("source_actions_changed").getAsBoolean()||proof.get("source_geometry_resized").getAsBoolean()
                    ||!proof.getAsJsonObject("name").get("hash").getAsString().equals("2E085C75")||proof.getAsJsonObject("models").size()!=2)
                throw new IOException("Changed own named grip provenance");
            return proof;
    }
    private static Policy readPolicy(Source source)throws IOException{
        var root=JsonParser.parseString(new String(source.read("/data/destiny2mod/native_hunter_solar_knife_held_display.json"),StandardCharsets.UTF_8)).getAsJsonObject();
        if(root.get("schema").getAsInt()!=1||!root.get("policy").getAsString().equals("MC_HELD_DISPLAY_WITH_SOURCE_SELECTED_DEFAULT_HELD_ACTORS")
                ||root.get("native_held_factory_recovered").getAsBoolean()||root.get("native_held_material_selection_recovered").getAsBoolean()
                ||root.get("source_actions_changed").getAsBoolean())throw new IllegalStateException("Changed Hunter held display provenance");
        var models=root.getAsJsonObject("models");
        if(!models.get(Long.toString(WEIGHTED)).getAsString().equals("80C33F25")||!models.get(Long.toString(TRICK)).getAsString().equals("80C3DCEE")
                ||!models.get(Long.toString(LIGHT)).getAsString().equals("80C33BD4")||!models.get(Long.toString(PROXIMITY)).getAsString().equals("80C33BD4")
                ||!root.get("weighted_additional_material").getAsString().equals("80C37818"))throw new IllegalStateException("Changed Hunter held model/material choice");
        var rows=root.getAsJsonArray("source_to_held_local_rows");int[][] expected={{0,1,0},{0,0,-1},{-1,0,0}};
        if(rows.size()!=3)throw new IllegalStateException("Incomplete Hunter held source basis");
        for(int row=0;row<3;row++){var values=rows.get(row).getAsJsonArray();if(values.size()!=3)throw new IllegalStateException("Incomplete Hunter held basis row");for(int lane=0;lane<3;lane++)if(values.get(lane).getAsFloat()!=expected[row][lane])throw new IllegalStateException("Changed Hunter held basis");}
        var grips=root.getAsJsonObject("named_source_grips");
        if(!grips.get("source_grip_recovered").getAsBoolean()||grips.get("native_held_factory_recovered").getAsBoolean()
                ||grips.get("native_FP_locator_selection_recovered").getAsBoolean())throw new IOException("Changed named-grip versus held-factory boundary");
        var descriptor=grips.getAsJsonObject("contract");
        return new Policy(checkedSourceGrip(descriptor,source),descriptor);
    }
    private NativeHunterSolarKnifeHeldSource(){}
}
