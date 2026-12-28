package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Offline Work23 preparation and positive-weight probes. No GL drawing. */
public final class NativeSolarScreenPreparationChecks {
    private static int checks;
    private static final Set<String> READY_CUSTOM=Set.of("80C3A11F","80C3A610","80C3A676","80C3A70B","80C3A70E","80C3C1B7","80C3CA71");
    private static final Set<String> FISTS_LUTS=Set.of("80C369F5","80C3A1E8","80C3A4EE","80C3A5D5","80C3A779","80D89C18","80D8A0BB","80D8A35E");
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static String tag(int value){return String.format("%08X",value);}
    static List<NativeSolarWork23.Definition> definitions(NativeSolarSourceAssets assets)throws Exception {
        var rows=new ArrayList<>(NativeSolarWork23Sources.ALL);
        rows.addAll(NativeThermiteAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeFusionAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeIncendiaryAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeGrenadeAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeHealingAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeTripmineAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeSwarmAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeThrowingHammerAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeBarricadeAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeSolarWarlockMeleeAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeHammerStrikeAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeProximityKnifeAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeHunterSolarKnifeAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeHammerOfSolAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeBurningMaulAuxiliary.screenDefinitions(assets));
        rows.addAll(NativeBladeBarrageFxAuxiliary.screenDefinitions(assets));
        return rows;
    }
    private static Set<String> fields(List<NativeSolarWork23.Definition> definitions,boolean material){
        var result=new LinkedHashSet<String>();
        for(var row:definitions){
            int a=material?row.firstMaterial():row.firstLut(),b=material?row.secondMaterial():row.secondLut();
            if(a!=-1)result.add(tag(a));
            if(b!=-1)result.add(tag(b));
        }
        return result;
    }
    private static NativeSolarWork23.Definition require(List<NativeSolarWork23.Definition> definitions,int sequence,int work){
        return definitions.stream().filter(d->d.sequence()==sequence&&d.workIndex()==work).findFirst().orElseThrow();
    }
    public static void main(String[] args)throws Exception {
        if(args.length>1)throw new IllegalArgumentException("Optional actual assets directory only");
        Path assetsRoot=args.length==0?Path.of("src/main/resources/assets"):Path.of(args[0]);
        var loadedCatalogs=new LinkedHashSet<Path>();
        ResourceProvider provider=location->{Path file=assetsRoot.resolve(location.getNamespace()).resolve(location.getPath());
            if(!Files.isRegularFile(file))return Optional.empty();
            if(location.getPath().endsWith("/catalog.json"))loadedCatalogs.add(file);
            return Optional.of(new Resource(null,()->Files.newInputStream(file)));};
        var assets=NativeSolarSourceAssets.read(provider);
        // These are the existing Session registrations before Fists. Preserve
        // their actual source records while adding the full Fists inventory.
        for(String parameter:List.of("daybreak_fx_auxiliary","song_actor_auxiliary","well_bdca_auxiliary",
                "well_persistent_auxiliary","solar_rift_auxiliary","hunter_golden_activation_auxiliary"))
            NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,parameter);
        var before=definitions(assets);
        NativeFistsDisplaySources.install(assets);
        for(String parameter:List.of("arc_fists_action_runtime_auxiliary","arc_fists_surface_runtime_auxiliary","arc_fists_model_linked_runtime_auxiliary"))
            NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,parameter);
        var definitions=definitions(assets);
        check(definitions.containsAll(before),"Existing source screen removed");
        Path library=Path.of("build/solar-native/windows-x86_64/Release/destiny2_solar_math.dll");
        var math=new NativeSolarOriginalMath(new com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath(library.toAbsolutePath()));
        var collector=new NativeSolarMcScreenFrame(assets,math);
        var declared=fields(definitions,true);
        check(collector.materials().equals(declared)&&declared.containsAll(READY_CUSTOM),"Screen material consumer mismatch");
        var missing=new LinkedHashSet<String>();
        var prepared=new LinkedHashSet<>(NativeSolarMcScreenRenderer.COMMON);
        for(var material:declared){
            if(assets.hasStage(material,"Vertex")&&assets.hasStage(material,"Pixel"))prepared.add(material);
            else missing.add(material);
        }
        System.out.println("declarations="+definitions.size()+" custom="+declared.size()+" staged="+prepared.size()+" missing="+missing);
        var restored=Set.of("80C39EE6","80C3BC71","80C3BC8E","80D9041C");
        for(var source:definitions){
            if(!restored.contains(tag(source.firstMaterial()))&&!restored.contains(tag(source.secondMaterial())))continue;
            sample(math,collector,source);
        }
        for(String material:prepared)for(String stage:List.of("Vertex","Pixel")){
            check(assets.hasStage(material,stage),"Required fullscreen stage missing: "+material+"/"+stage);
            check(!assets.stageText(material,stage).originalWrapper().isBlank(),"Pinned fullscreen shader body is empty");
        }
        var fists=new ArrayList<NativeSolarWork23.Definition>();
        for(String key:List.of(NativeFistsDisplaySources.AUXILIARY,"arc_fists_action_runtime_auxiliary",
                "arc_fists_surface_runtime_auxiliary","arc_fists_model_linked_runtime_auxiliary")){
            for(var value:assets.parameter(key).getAsJsonArray("works")){
                var row=value.getAsJsonObject();
                if(row.get("kind").getAsInt()==23)fists.add(require(definitions,
                        Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),row.get("work").getAsInt()));
            }
        }
        System.out.println("Fists selected="+fists.size()+" added="+(definitions.size()-before.size()));
        check(fists.size()==32,"Full Fists source Work23 inventory is incomplete");
        check(prepared.containsAll(fields(fists,true)),"A Fists custom material is outside the prepared source closure");
        check(require(definitions,0x80C3D899,17).firstMaterial()==0x80C3C1B7,"D899 model source screen changed");
        check(require(definitions,0x80C3D8AF,0).firstMaterial()==0x80C3CA71,"D8AF model source screen changed");
        var luts=collector.lutTextures();
        check(luts.equals(fields(definitions,false)),"LUT preparation does not use both source fields");
        check(fields(fists,false).equals(FISTS_LUTS),"Fists LUTs changed");
        System.out.println("LUTs="+luts.size()+" Fists="+fists.size());
        var textures=new LinkedHashMap<String,JsonObject>();
        for(Path catalog:loadedCatalogs){var json=JsonParser.parseString(Files.readString(catalog,StandardCharsets.UTF_8)).getAsJsonObject();
            if(json.has("textures"))for(var entry:json.getAsJsonObject("textures").entrySet())textures.putIfAbsent(entry.getKey(),entry.getValue().getAsJsonObject());}
        for(String key:List.of("80C3A69D","80D8A004","80D8A369","80D8A306","80D8A475","80A683AB"))
            System.out.println("source texture "+key+" catalog="+textures.containsKey(key));
        var lutFormats=new LinkedHashMap<String,Integer>();
        for(String lut:luts){
            var texture=textures.get(lut);check(texture!=null,"Declared source LUT has no loaded texture catalog: "+lut);
            lutFormats.put(lut,texture.get("original_DXGI_format").getAsInt());
            var resource=texture.getAsJsonObject("upload_payload").get("resource").getAsString().split(":",2);
            check(Files.isRegularFile(assetsRoot.resolve(resource[0]).resolve(resource[1])),"Missing LUT "+lut);
        }
        System.out.println("LUT formats "+lutFormats);
        check(missing.isEmpty()&&lutFormats.entrySet().stream().allMatch(e->e.getValue()==(e.getKey().equals("80C2F485")?72:29)),
                "Missing custom stages "+missing+"; LUT formats "+lutFormats);
        System.out.println("PASS NativeSolarScreenPreparationChecks: "+checks);
    }
    static NativeSolarMcScreenFrame.Effect sample(NativeSolarOriginalMath math,NativeSolarMcScreenFrame collector,
                               NativeSolarWork23.Definition source){
        var origin=net.minecraft.world.phys.Vec3.ZERO;
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new org.joml.Matrix4f(),
            new org.joml.Matrix4f().perspective(1,1,.1f,100),origin),new NativeSolarMcSpace(origin,1),100,100);
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,-1,1});
        var scene=new NativeSolarWork23.Scene(){
            public boolean originalScreenType(int tag){return true;}
            public float[] cameraPoint(){return new float[]{0,0,0,1};}
            public float[] routePoint(int route){return pose.positionScale();}
            public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int work){return 1;}
            public void release(int handle){}
            public int sequenceOwner(){return 1;}
        };
        var work=new NativeSolarWork23(source,scene,new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{}),math);
        var clock=new NativeSolarWorkClock.State(1);
        clock.remainingTicks=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1);
        work.start08(source.workIndex(),clock,0);
        int local=0,remote=0;float max=0;NativeSolarMcScreenFrame.Effect selected=null;
        for(float channel:new float[]{0,.5f,1})for(float t:new float[]{0,.05f,.25f,.75f}){
            clock.remainingTicks=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1-t);
            var channels=NativeSolarObjectChannels.strictLazy(key->com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(channel)));
            var env=new NativeSolarMcFrameBindings.Environment(t,.05f,1,0,100,new float[4],new float[4],new float[4],1,new float[4]);
            var frame=new NativeSolarMcFrameBindings.Frame(camera,env,Map.of("1:0:float",new float[]{t,t,t,t}),Map.of(),Map.of(),Map.of());
            var input=new NativeSolarMcScreenFrame.Input(work.originalHandle(),source,1,work,clock,channels,1,(r,m)->new NativeSolarLightView.RoutedPose(1,0,pose));
            for(int viewer=1;viewer<=2;viewer++){
                var actual=collector.collect(List.of(new NativeSolarMcScreenFrame.View(List.of(),frame,viewer,new float[3],List.of(input),1)));
                for(var effect:actual.effects()){
                    if(viewer==1)local++;else remote++;
                    if(effect.weight()>max){max=effect.weight();selected=effect;}
                }
            }
        }
        System.out.println(tag(source.sequence())+"/W"+source.workIndex()+" screen="+tag(source.sourceScreen())+
            " first="+tag(source.firstMaterial())+" second="+tag(source.secondMaterial())+" radius="+source.radius()+
            " handle="+work.originalHandle()+" local="+local+" other="+remote+" maxWeight="+max);
        work.end10(source.workIndex(),clock);
        return selected;
    }
}
