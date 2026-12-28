package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.client.sounds.JOrbisAudioStream;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.resources.ResourceLocation;

/** Read the pinned production source closure and construct source namespaces.
 * Explicit creation probes verify aliases, not native business activation. */
public final class NativeFistsModelLinkedSourceChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        Path root=Path.of("src/main/resources/assets");
        ResourceProvider provider=location->{
            Path file=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();
        };
        var assets=NativeSolarSourceAssets.read(provider);
        NativeFistsVisualSourceCatalog.install(assets);
        check(!NativeFistsModelLinkedSourceAssetPins.RUNTIME_ADMITTED,"Source loading admitted an unknown model lifecycle");
        var rawGraphs=assets.parameter("arc_fists_model_linked_visual_graphs");
        int channels=0;
        for(var raw:rawGraphs.getAsJsonArray("graphs")){
            var original=raw.getAsJsonObject();int id=Integer.parseUnsignedInt(original.get("component").getAsString(),16);
            var graph=NativeFistsVisualSourceCatalog.graph(id);channels+=graph.getAsJsonObject("channels").size();
            var sourceRange=original.getAsJsonObject("default_parent_import_range");
            var range=graph.getAsJsonArray("optional_import_range");
            check(range.get(0).getAsInt()==sourceRange.get("first").getAsInt()
                    &&range.get(1).getAsInt()==sourceRange.get("last").getAsInt(),"Signed original import range changed");
            check(graph.getAsJsonObject("channels").equals(original.getAsJsonObject("channels")),"Source channels changed during installation");
            var row=graph.getAsJsonObject("namespace_tables").getAsJsonArray("parent").get(range.get(0).getAsInt()).getAsJsonObject();
            String key=row.get("hash").getAsString(),target=row.get("target_hash").getAsString();
            var actual=new NativeFistsVisualChannels.Context("explicit-source-import-probe:"+id,id,graph,null,
                Map.of(key,new float[]{2,3,4,5}),(c,k)->null,(c,k,d)->{throw new AssertionError("Probe must not execute a source program");});
            check(((java.util.Set<?>)actual.snapshot().get("actual_creation_keys")).contains(target),"Actual appended source key did not bind its original target");
        }
        check(channels==32,"Incomplete model-linked channel closure");
        check(NativeFistsVisualSourceCatalog.getters().getAsJsonArray("ports").size()==39,"Old or new getter ports lost");
        var sequences=assets.parameter("arc_fists_model_linked_timeline").getAsJsonArray("sequences");
        int works=0;for(var raw:sequences)works+=raw.getAsJsonObject().getAsJsonArray("works").size();
        check(sequences.size()==9&&works==79,"Incomplete model-linked source sequences");
        var particles=new HashSet<String>();int declarations=0;
        for(var work:assets.parameter("arc_fists_model_linked_emitters").getAsJsonArray("works"))
            for(var raw:work.getAsJsonObject().getAsJsonArray("particles")){
                declarations++;String tag=raw.getAsJsonObject().get("particle").getAsString();
                var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));
                int geometry=Byte.toUnsignedInt(cpu.originalSource()[0x154]);
                check(geometry==0||geometry==2,"New source requires an unowned geometry model");particles.add(tag);
            }
        check(declarations==32&&particles.size()==14,"Incomplete source particle declarations or shared CPU references");
        NativeFistsHudEquipmentSources.install(assets);int equipment=0;
        for(var raw:assets.parameter("arc_fists_model_linked_Work_contracts").getAsJsonArray("works")){
            var original=raw.getAsJsonObject();int kind=original.get("kind").getAsInt();
            if(kind!=14&&kind!=18&&kind!=19)continue;
            int sequence=Integer.parseUnsignedInt(original.get("sequence").getAsString(),16);
            var installed=NativeFistsHudEquipmentSources.require(sequence,original.get("work").getAsInt(),kind);
            check(installed.get("offset").getAsInt()==original.get("source_offset").getAsInt()
                &&installed.get("original_bytes").equals(original.get("original_work_bytes")),"HUD/equipment source bytes changed");
            if(kind==19){
                check(installed.get("runtime_initial_selector18").getAsInt()==255
                    &&!installed.get("runtime_selector_live_publisher_recovered").getAsBoolean(),"Kind19 original initial/live state boundary changed");
                check(installed.getAsJsonObject("actual_runtime_initial").get("raw").getAsString().length()==56,"Kind19 runtime was truncated to the20-byte prefix");
            }
            equipment++;
        }
        check(equipment==16,"Incomplete HUD/equipment source closure");
        // A new source generation restores its original base before rereading
        // the pinned addition; repeat installation must not accumulate rows.
        NativeFistsHudEquipmentSources.clearSources();NativeFistsHudEquipmentSources.install(assets);
        NativeFistsBodyMaterialSources.install(NativeFistsBodyMaterialSources.prepareSources(assets));
        var body=NativeFistsBodyMaterialSources.preparationFacts();
        check(body.get("source_definitions").equals(6)&&body.get("source_bundles5").equals(8),"Incomplete body material/colour/distortion source scope");
        check(Boolean.FALSE.equals(body.get("native_variant_selector_recovered"))&&Boolean.FALSE.equals(body.get("Work_started")),"MC geometry capability was mislabeled as original native selection");
        var modelBody=NativeFistsBodyMaterialSources.original("80C3D899",22);
        var definition=NativeFistsBodyMaterialStack.originalDefinition(modelBody);
        new NativeFistsBodyMaterialStack.Unit(0,NativeFistsBodyMaterialSources.definition(0x80C3D899,22)); // Never start a Work.
        var state=new NativeSolarModelOverrides.State(new int[4],new int[]{-1,-1,-1,-1});
        NativeSolarModelOverrides.Pool pool=handle->new NativeSolarModelOverrides.Entry(handle,definition,0,22);
        check(state.appendOriginal(7,0,0,pool)==0,"Original empty source slot was not selected");
        var selected=state.selectOriginal(7,1,0x21,pool);int[] bundle=selected.originalMaterialBundle5();
        check(java.util.Arrays.equals(bundle,new int[]{0x80C37E8A,0x80C37E8B,0x80C37E8C,0x80C37E8D,0x80C37E8E}),"Original five-material packet lost a variant");
        bundle[0]=0;check(selected.originalMaterialBundle5()[0]==0x80C37E8A,"Original source bundle escaped mutable");
        check(NativeSolarMcMeshRenderer.selectMcPosedMaterial(assets,selected.originalMaterialBundle5(),7).equals("80C37E8A"),"Actual MC rigid geometry ABI selected a different source shader");
        var startup=NativeFistsBodyMaterialStack.originalDefinition(NativeFistsBodyMaterialSources.original("80C3D860",28));
        check(startup.additional10()[8]==5&&startup.originalMaterialBundle5(5)[0]==0x80C36A7B,"Original stage8 flat base index was multiplied or truncated");
        var audio=assets.parameter("arc_fists_model_linked_audio");int media=0;
        check(audio.get("work_count").getAsInt()==4&&NativeFistsWork6Sources.ALL.size()==19,"Original or model-linked Work6 declarations missing");
        for(var raw:audio.getAsJsonArray("media")){
            var location=ResourceLocation.parse(raw.getAsJsonObject().get("resource").getAsString());
            try(var input=Files.newInputStream(root.resolve(location.getNamespace()).resolve(location.getPath()));
                var decoder=new JOrbisAudioStream(input)){
                var format=decoder.getFormat();
                check(format.getSampleRate()==48000&&format.getChannels()==2
                    &&format.getSampleSizeInBits()==16&&!format.isBigEndian(),"Actual MC audio decoder selected an unexpected source layout");
                var pcm=decoder.read(16*1024*1024).order(ByteOrder.LITTLE_ENDIAN);
                check(pcm.hasRemaining()&&pcm.remaining()<16*1024*1024,"Original media was empty or truncated by the actual decoder");
                boolean nonzero=false;while(pcm.remaining()>=2)nonzero|=pcm.getShort()!=0;
                check(nonzero,"Actual MC audio decoder produced only silence");media++;
            }
        }
        check(media==3,"Incomplete model-linked original media");
        System.out.println("PASS NativeFistsModelLinkedSourceChecks: "+checks
            +" checks; production catalog pins, 17 graphs/39 ports, 3 source namespace shapes, 9 sequences/79 Works/32 particle declarations, 3 original media decoded by MC; model_activation=false client=false audible_acceptance=false");
    }
}
