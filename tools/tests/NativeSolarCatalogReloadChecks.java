package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.ResourceLocation;

/** Standalone CPU check. Pass the assets directory from processResources.
 * All overrides are in-memory. Does not modify the installed pack or call GL. */
public final class NativeSolarCatalogReloadChecks {
    private static Path root;
    private static boolean menu=true;
    private static final String MENU="native_skills/subclass_scenes/catalog.json";

    private static Optional<Resource> lookup(ResourceLocation id){
        Path file=root.resolve(id.getNamespace()).resolve(id.getPath());
        if(!Files.isRegularFile(file)||(!menu&&MENU.equals(id.getPath())))return Optional.empty();
        return Optional.of(new Resource(null,()->Files.newInputStream(file)));
    }

    private static void projection(com.google.gson.JsonObject input){
        var box=new NativeSolarSpawnTransform.ProjectionBox(input);
        var bytes=java.nio.ByteBuffer.wrap(java.util.HexFormat.of().parseHex(input.get("original_resource112").getAsString()))
                .order(java.nio.ByteOrder.LITTLE_ENDIAN);
        var work=java.nio.ByteBuffer.wrap(java.util.HexFormat.of().parseHex(input.get("original_work_prefix40").getAsString()))
                .order(java.nio.ByteOrder.LITTLE_ENDIAN);
        if(work.getInt(0x24)!=box.pose||bytes.getFloat(0x50)!=box.duration)throw new AssertionError("projection route/time");
        for(int i=0;i<3;i++)if(box.extent[i]!=bytes.getFloat(0x28)*bytes.getFloat(0x30+4*i))throw new AssertionError("projection extent");
        System.out.println("field route="+box.pose+" duration="+box.duration+" extent="+java.util.Arrays.toString(box.extent));
    }

    public static void main(String[] args)throws Exception{
        root=Path.of(args[0]);
        var a=NativeSolarSourceAssets.read(NativeSolarCatalogReloadChecks::lookup);
        NativeSolarRiftFieldProjection.loadSource(a);
        var timeline=a.installationParameter("well_persistent_selected_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        NativeWellFieldProjection.loadSource(a,timeline);
        NativeWellFieldFlare.loadSource(a);
        var children=timeline.getAsJsonArray("groups").get(4).getAsJsonObject().getAsJsonArray("children");
        if(!children.toString().equals("[327680,393216,458752,524288,589824,655360]"))throw new AssertionError("Well group4");
        System.out.println("Well G4 "+children);
        projection(a.installationParameter("well_field_projection"));
        for(var value:a.installationParameter("solar_rift_projection").getAsJsonArray("sources"))projection(value.getAsJsonObject());
        var stages=a.allStages();
        var head=stages.getFirst();
        var text=a.stageText(head.material(),head.stage());
        var beforePublish=a.resourceSnapshot();
        var deps=a.installation();
        if(!deps.wrappers().contains(text)||deps.emitters().size()!=(int)beforePublish.get("particle_definitions"))
            throw new AssertionError("usage "+deps.wrappers().size()+" emitters="+deps.emitters().size()+" "+beforePublish);
        System.out.println("installation wrappers="+deps.wrappers().size()+" emitters="+deps.emitters().size()+" programs="+deps.programs().size());
        var b=NativeSolarSourceAssets.read(NativeSolarCatalogReloadChecks::lookup);
        if(a==b||b.allStages().size()!=stages.size()||b.allStages().getFirst()==head)throw new AssertionError("snapshot");
        b.prepareInstallation(deps);
        for(var name:java.util.List.of("view","player_centered_cascaded_grid","transparent"))
            if(!a.framePrograms(name).keySet().equals(b.framePrograms(name).keySet()))
                throw new AssertionError("Changed frame stage set "+name);
        var before=b.resourceSnapshot();
        var other=b.stageText(head.material(),head.stage());
        if(text==other||!text.originalWrapper().equals(other.originalWrapper())||!before.equals(b.resourceSnapshot()))throw new AssertionError("shader");
        int slots=0,readers=0,lanes=0;
        var empty=new com.google.gson.JsonObject();
        empty.add("outputs",new com.google.gson.JsonObject());
        for(var stage:stages){
            var abi=stage.abi();var layout=stage.source().layout();
            int count=abi.getAsJsonObject("texture_sampler_pairs").size()+abi.getAsJsonObject("loads").size();
            if(layout.sampledUnits()!=count)throw new AssertionError("units");
            var resources=abi.getAsJsonObject("resources");
            if(layout.hasResources()!=!resources.entrySet().isEmpty())throw new AssertionError("resources");
            for(var e:resources.entrySet())if(e.getValue().isJsonPrimitive()&&
                    !layout.resourceType(e.getKey()).equals(e.getValue().getAsString()))throw new AssertionError("resource type");
            for(var e:abi.getAsJsonObject("cbuffers").entrySet())
                if(layout.rows(e.getKey())!=e.getValue().getAsInt())throw new AssertionError("buffer rows");
            boolean pair=false,clip=false;
            for(var item:abi.getAsJsonArray("original_instructions")){
                var row=item.getAsJsonObject();var operands=row.getAsJsonArray("operands");
                if(row.get("opcode").getAsString().equals("mul_sat")&&operands.size()==3&&operands.get(0).getAsString().equals("o0.xyzw")
                        &&operands.get(2).getAsString().replace(" ","").equals("l(0x3f800000,0x3f800000,0xbf800000,0xbf800000)"))pair=true;
                if(row.get("opcode").getAsString().equals("add"))
                    for(var v:operands)if(v.getAsString().equals("cb12[14].xyzw"))clip=true;
            }
            if(layout.signedDistortionPair()!=pair||layout.hasOperand("add","cb12[14].xyzw")!=clip)
                throw new AssertionError("distortion/clip");
            var material=stage.materialStage();
            boolean inherited=stage.stage().equals("Pixel")&&layout.hasResource("t23");
            for(var texture:material.getAsJsonArray("textures"))
                if(texture.getAsJsonObject().get("slot").getAsInt()==23)inherited=false;
            for(var value:stage.tfx().getAsJsonArray("bindings")){
                var row=value.getAsJsonObject();
                if(!row.get("kind").getAsString().equals("sampler")&&(row.get("encoded_target").getAsInt()&31)==23)inherited=false;
            }
            if(inherited!=stage.prepared().readsSceneColour())throw new AssertionError(stage.material());
            if(inherited)readers++;
            var ordinary=stage.source().addressRows(false);
            var gpu=stage.source().addressRows(true);
            var expectedRows=new byte[ordinary.length];
            for(var item:stage.tfx().getAsJsonObject("outputs").entrySet()){
                int index=Integer.parseInt(item.getKey());
                var out=item.getValue().getAsJsonObject();
                int span="mat4".equals(out.get("type").getAsString())?4:1;
                for(int i=index;i<index+span;i++)expectedRows[i]=-1;
                var expr=out.getAsJsonObject("expression");
                if("input".equals(expr.get("op").getAsString())&&expr.has("kind")&&expr.get("kind").getAsString().equals("float")
                        &&expr.has("extern")&&expr.get("extern").getAsInt()==27&&expr.has("index")){
                    int n=expr.get("index").getAsInt();
                    if(n==83||n==84)expectedRows[index]=(byte)n;
                }
            }
            if(!java.util.Arrays.equals(expectedRows,gpu))throw new AssertionError("GPU address");
            for(int i=0;i<ordinary.length;i++)if(ordinary[i]!=(gpu[i]==0?0:-1))throw new AssertionError("ordinary address");
            if(material.has("cbuffer_u32")){
                var bits=material.getAsJsonArray("cbuffer_u32");
                float[] direct=NativeSolarSourceTfx.prepareMaterial(material,empty).immutablePrefix(bits.size()*4);
                int at=0;
                for(var row:bits)for(var lane:row.getAsJsonArray()){
                    if(Float.floatToRawIntBits(direct[at++])!=(int)lane.getAsLong())throw new AssertionError(stage.material());
                    int slot=at-1;
                    if(ordinary[slot/4]==0&&stage.prepared().tfx.defaultBits(slot/4,slot%4)!=(int)lane.getAsLong())
                        throw new AssertionError("address constants");
                    lanes++;
                }
            }
            if(stage.stage().equals("Pixel")&&layout.hasResource("t23")!=abi.getAsJsonObject("resources").has("t23"))
                throw new AssertionError("scene colour input");
            if(stage.stage().equals("Vertex")){
                var linked=new LinkedHashMap<String,Integer>();layout.linkOutputs(linked);
                var reference=new LinkedHashMap<String,Integer>();
                for(var field:abi.getAsJsonArray("signature")){
                    var row=field.getAsJsonObject();var semantic=row.get("semantic").getAsString();
                    if(row.get("output").getAsBoolean()&&!semantic.toUpperCase().startsWith("SV_POSITION"))
                        reference.putIfAbsent(semantic,reference.size());
                }
                if(!linked.equals(reference))throw new AssertionError("semantic order");
            }
            var output=new LinkedHashMap<String,String>();
            layout.forEachUav(output::put);
            var expected=new LinkedHashMap<String,String>();
            if(abi.has("original_typed_UAVs"))for(var e:abi.getAsJsonObject("original_typed_UAVs").entrySet())expected.put(e.getKey(),e.getValue().getAsJsonObject().get("dimension").getAsString());
            if(!expected.equals(output))throw new AssertionError("UAVs");
            var copy=layout.fields("cbuffers","texture_sampler_pairs","loads","signature","resources","function","original_typed_UAV_loads");
            for(var e:copy.entrySet())if(!e.getValue().equals(abi.get(e.getKey())))throw new AssertionError("subset");
            copy.addProperty("signature",false);
            if(!stage.abi().equals(abi))throw new AssertionError("alias");
            slots+=output.size();
        }
        System.out.println("PASS "+stages.size()+" stage ABI subsets, UAV slots="+slots+", verified usage replay / private state");
        System.out.println("scene-colour readers="+readers+" raw constant lanes="+lanes);
        menu=false;
        var c=NativeSolarSourceAssets.read(NativeSolarCatalogReloadChecks::lookup);
        c.prepareInstallation(deps);
        if(Files.exists(root.resolve("destiny2mod").resolve(MENU))&&c.allStages().size()>=stages.size())throw new AssertionError("menu removal");
        menu=true;
        var d=NativeSolarSourceAssets.read(NativeSolarCatalogReloadChecks::lookup);
        if(d.allStages().size()!=stages.size())throw new AssertionError("menu restore");
        NativeWellPersistentScene.loadSource(d);
        NativeSolarRiftFieldScene.loadSource(d);
        NativeWellPersistentScene.clearSource();
        NativeSolarRiftFieldScene.clearSource();
        System.out.println("PASS Well and Rift scene preparation and teardown");
        System.out.println("PASS optional menu removal + restoration "+stages.size()+" -> "+c.allStages().size()+" -> "+d.allStages().size());
    }
}
