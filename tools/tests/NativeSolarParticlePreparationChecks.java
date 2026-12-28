package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Real installed source declarations and their complete candidate closure.
 * This checks source preparation, not GL execution or visual acceptance. */
public final class NativeSolarParticlePreparationChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void checkSamplers(NativeSolarSourceAssets assets){
        int[] wrap={0,0x2901,0x8370,0x812F,0x812D,0x8743};
        int bindings=0,mirroredOnce=0;
        var descriptors=new java.util.HashSet<NativeSolarOwnedMaterialBindings.SamplerDescriptor>();
        for(var stage:assets.allStages()){
            for(var sampler:stage.prepared().materialSamplers()){
                bindings++;
                if(!descriptors.add(sampler))continue;
                int filter=sampler.filter();
                int min=NativeSolarMaterialGl.sourceMinFilter(filter),mag=NativeSolarMaterialGl.sourceMagFilter(filter);
                check(min==(0x2700+((filter>>>4)&1)+((filter&1)<<1)) && mag==(0x2600+((filter>>>2)&1)),
                    "Original min/mag/mip filtering differs for "+stage.material()+" "+stage.stage());
                for(int axis:new int[]{sampler.addressU(),sampler.addressV(),sampler.addressW()}){
                    check(axis>0&&axis<wrap.length&&NativeSolarMaterialGl.address(axis)==wrap[axis],
                        "Original address mode "+axis+" differs for "+stage.material()+" "+stage.stage());
                    if(axis==5)mirroredOnce++;
                }
            }
        }
        var affected=assets.stage("80C36C39","Pixel");
        var authored=affected.materialStage().getAsJsonArray("samplers").get(1).getAsJsonObject();
        var descriptor=NativeSolarOwnedMaterialBindings.SamplerDescriptor.prepare(authored);
        check(authored.get("tag").getAsString().equals("80C3A01B")&&descriptor.addressU()==5
            &&descriptor.addressV()==5&&descriptor.addressW()==5&&affected.prepared().materialSamplers().contains(descriptor),
            "The 80C36C39 pixel stage must consume its original MIRROR_ONCE descriptor");
        check(descriptor.filter()==21&&descriptor.minLod()==0&&descriptor.maxLod()==Float.MAX_VALUE
            &&descriptor.mipBias()==-.5f&&Arrays.equals(descriptor.borderColour(),new float[4]),
            "80C3A01B must retain its original filtering, LOD and border colour");
        var pair=affected.abi().getAsJsonObject("texture_sampler_pairs").getAsJsonObject("C_t1_s2");
        boolean bound=false;
        for(var value:affected.tfx().getAsJsonArray("bindings")){
            var binding=value.getAsJsonObject();var expression=binding.getAsJsonObject("expression");
            if(binding.get("encoded_target").getAsInt()==34&&expression.get("op").getAsString().equals("sampler")
                &&expression.get("index").getAsInt()==1)bound=true;
        }
        check(bound&&pair.get("texture").getAsString().equals("t1")&&pair.get("sampler").getAsString().equals("s2"),
            "Source index 1 must reach DXBC t1/s2 through the active pixel binding");
        System.out.println("Native source samplers: "+bindings+" stage bindings, "+descriptors.size()+
            " distinct descriptors, "+mirroredOnce+" MIRROR_ONCE axes");
    }

    private static void definitionOwnership(JsonObject actual){
        var source=actual.deepCopy();var first=source.getAsJsonArray("particles").get(0).getAsJsonObject();
        var raw=ByteBuffer.wrap(HexFormat.of().parseHex(first.get("original24").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
        raw.putInt(16,0x12345678);raw.putInt(20,-1);first.addProperty("original24",HexFormat.of().formatHex(raw.array()));
        var definitions=new NativeSolarParticleDefinitions();var admitted=definitions.register(source);
        check(definitions.particleTags().contains("12345678"),"A new original particle reference must need no Java root list edit");
        first.addProperty("original24","");
        check(definitions.require(admitted.sequence(),admitted.workIndex())==admitted,"Runtime must receive the prepared definition itself");
        check(admitted.particles().getFirst().directParticle()==0x12345678,"Caller mutation changed the referenced particle");
        var rows=List.of(new NativeSolarWork4.ParticleRow(0,0,1,0,-1,0));
        var dynamicWork=new NativeSolarWork4.Definition(17,1,0,rows);
        definitions.registerWorks(List.of(List.of(dynamicWork)));
        try{definitions.particleTags();throw new AssertionError("Missing dynamic declaration was hidden");}
        catch(NullPointerException expected){check(expected.getMessage().contains("dynamic particle candidates"),"Missing source choices must fail at preparation");}
        var candidates=com.google.gson.JsonParser.parseString("""
                [{"particle":"11111111"},{"particle":"22222222"},{"particle":"FFFFFFFF"}]
                """).getAsJsonArray();
        definitions.registerDynamic(17,0,candidates);
        candidates.get(0).getAsJsonObject().addProperty("particle","44444444");
        definitions.registerDynamic(17,1,com.google.gson.JsonParser.parseString("""
                [{"particle":"33333333"}]
                """).getAsJsonArray());
        check(definitions.particleTags().containsAll(Set.of("11111111","22222222")),"Preparation must include every candidate of a consumed slot");
        check(!definitions.particleTags().contains("33333333")&&!definitions.particleTags().contains("FFFFFFFF"),"Unused selector slots and source null choices must not become roots");
        var extra=new NativeSolarWork4.Definition(18,1,0,List.of());
        var conflict=new NativeSolarWork4.Definition(admitted.sequence(),admitted.workIndex(),admitted.sourceOffset()+1,admitted.particles());
        // Fixed Work4 and scene declarations have separate owners even for the same key.
        definitions.registerWorks(List.of(List.of(extra,conflict)));
        check(definitions.require(admitted.sequence(),admitted.workIndex())==admitted,"Fixed works replaced the installed scene emitter");
        try{definitions.require(18,1);throw new AssertionError("Fixed work entered scene lookup");}
        catch(NullPointerException expected){checks++;}
    }
    public static void main(String[] args)throws Exception{
        Path input=args.length==0?Path.of("build/resources/main/assets"):Path.of(args[0]);
        if(Files.isRegularFile(input)){
            try(var jar=java.nio.file.FileSystems.newFileSystem(input)){
                checkPreparedAssets(jar.getPath("/assets"));
            }
        }else checkPreparedAssets(input);
    }
    private static void checkPreparedAssets(Path root)throws Exception{
        ResourceProvider provider=location->{
            Path file=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();
        };
        var assets=NativeSolarSourceAssets.read(provider);
        checkSamplers(assets);
        NativeSolarGrenadeFactory.installParticleDefinitions(assets);
        var fixedTags=assets.registeredParticleTags();
        for(var sequenceRows:NativeSolarWork4Sources.SOURCES.values())for(var source:sequenceRows){
            check(source==NativeSolarWork4Sources.require(source.sequence(),source.workIndex()),"Fixed runtime must consume the authored definition");
            for(var row:source.particles())if(row.dynamicIndex()==-1&&row.directParticle()!=-1)
                check(fixedTags.contains(java.util.HexFormat.of().withUpperCase().toHexDigits(row.directParticle())),"Missing fixed Work4 dependency");
        }
        // The same source-only routines are called by the real installers.
        NativeHammerOfSolPresentation.loadSource(assets);
        NativeHunterGoldenActivationPresentation.loadSource(assets);
        NativeBurningMaulPresentation.loadSource(assets);
        var golden = assets.particleWorkDefinition(0x80C38C62,4);
        check(golden.particles().size()==1,"Golden activation W4 keeps its original single emitter");
        var trail = assets.cpu(assets.particle("80C38BD0").requireSlot(0));
        check(trail.sourceByte(0x154)==3 && NativeBladeBarrageFlightInputs.requiredCpuChannels(trail).equals(Set.of(0x5C6FEDF6)),
            "Golden W4 needs the original segment layout and actor speed");
        var goldenStarts=new java.util.HashSet<String>();
        for(var entry:assets.parameter("hunter_golden_activation_admission").getAsJsonArray("admitted")){
            var row=entry.getAsJsonObject();
            if(row.get("work").getAsInt()==4 && row.getAsJsonArray("particles").get(0).getAsString().equals("80C38BD0"))
                goldenStarts.add(row.get("sequence").getAsString());
        }
        check(goldenStarts.equals(Set.of("80C38C62","80C38C69")),"Both original Golden startup actors own the same W4");
        int stride=Byte.toUnsignedInt(trail.sourceByte(0x14C));
        var vertex=assets.stage("80C3469D","Vertex");
        var masks=NativeSolarParticleSegmentAbi.consumedMasks(vertex.abi(),vertex.tfx(),stride);
        check(masks.length==stride&&java.util.Arrays.stream(masks).anyMatch(mask->mask!=0),"Original Golden VS must read its native segment buffer");
        var layout=NativeSolarGrenadeSourceGeometry.segmentDescriptor(trail.originalSource());
        var strips=NativeSolarGrenadeSourceGeometry.sourceStripDraws(layout,trail.originalSource(),3);
        check(!strips.isEmpty()&&strips.stream().allMatch(s->s.vertexCount()==6&&s.particle69()!=null),"Original Golden mode3 angular slices must produce real strip draws");
        var terminalWorks=Set.of(28,29,30,31);
        for(int work:terminalWorks) {
            var leaf=assets.particleWorkDefinition(0x80C3B48B,work);
            check(leaf.particles().size()==(work==31?3:1),"Maul terminal source emitter count differs at W"+work);
        }
        assets.prepareArcGrenadeEmitters();NativeArcFlashbangScene.install(assets);NativeArcPulseScene.install(assets);
        NativeArcboltScene.install(assets);NativeArcStaffEnergyScene.install(assets);new NativeThundercrashEffects(assets).install(assets);
        NativeStormsEdgeParticleScene.install(NativeStormsEdgeParticleScene.prepare(assets));
        NativeFistsWholeActionScene.prepareSources(assets);
        var geometry=NativeFistsActionGeometrySources.prepare(assets);
        assets.registerParticleModels(geometry.bindings());assets.registerDynamicParticles(NativeFistsActionDynamicParticleSources.source());
        NativeFistsSurfaceDynamicSources.install(assets);
        check(geometry.bindings().size()==14,"Complete Fists source model references must remain closed");
        int fistsDeclarations=0;
        for(String parameter:List.of("arc_fists_start_emitters","arc_fists_hand_emitters","arc_fists_start_extra_emitters",
                "arc_fists_all_action_emitters","arc_fists_surface_impact_emitters","arc_fists_model_linked_emitters")){
            var source=assets.parameter(parameter).getAsJsonArray("works");
            var definitions=assets.emitterDefinitions(parameter);
            check(source.size()==definitions.size(),"Work4 declarations were dropped");
            for(int index=0;index<source.size();index++){
                var row=source.get(index).getAsJsonObject();fistsDeclarations+=row.getAsJsonArray("particles").size();
                int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),work=row.get("work_index").getAsInt();
                var typed=definitions.get(index);
                check(typed==assets.particleWorkDefinition(sequence,work),"Emitter catalog must return the installed definition");
                check(typed.sourceOffset()==row.get("source_offset").getAsInt(),"Fists runtime used a different Work");
                for(var particle:typed.particles()){
                    var rawRow=row.getAsJsonArray("particles").get(particle.ordinal()).getAsJsonObject();
                    var bytes=ByteBuffer.wrap(HexFormat.of().parseHex(rawRow.get("original24").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
                    check(particle.directParticle()==bytes.getInt(16)&&particle.dynamicIndex()==bytes.getInt(20),"Incorrect source particle fields");
                }
            }
        }
        check(fistsDeclarations==229,"Startup, hands, extra layers, actions, surface and model-linked declarations must all be installed");
        var roots=assets.registeredParticleTags();
        check(!roots.contains("FFFFFFFF"),"Native sentinel is not a particle resource");
        check(roots.contains("80C38BD0"),"Golden W4 must reach the registered render generation");
        for(String unadmitted:List.of("80C38C30","80C38C37","80C38C45","80C38C5D"))
            check(!roots.contains(unadmitted),"Golden unadmitted declarations must not bypass their actual source admission");
        int computeReferences=0,geometryOne=0,fieldVariants=0,retainedDepth=0;
        for(String tag:roots){
            var particle=assets.particle(tag);byte[] cpu=assets.cpu(particle.requireSlot(0)).originalSource();
            check(cpu.length>0x154,"Consumed CPU header is incomplete: "+tag);
            for(int slot:new int[]{4,8,12,20}){
                String material=particle.slots().get(slot);if(material==null||material.equals("FFFFFFFF"))continue;
                check(assets.stageText(material,"Compute")!=null,"Actual particle Compute slot is not closed");computeReferences++;
            }
            String material=particle.requireSlot(24);int category=Byte.toUnsignedInt(cpu[0x14E]);
            if(category!=12)check(assets.stageText(material,"Vertex")!=null&&assets.stageText(material,"Pixel")!=null,"Consumed source raster stages are not closed: "+tag);
            if(category==15||category==17)check(assets.stage(material,"Pixel").abi().getAsJsonObject("outputs").size()==(category==15?2:1),"Actual world consumer attachment count changed");
            if(category==22){fieldVariants++;check(assets.stage(material,"Pixel").abi().getAsJsonObject("outputs").size()==2,"Field transport must retain its actual two outputs");}
            if(category==12)retainedDepth++;
            if(cpu[0x154]==6&&category!=12){
                var endpointStrips=NativeSolarGrenadeSourceGeometry.endpointStripDraws(java.nio.ByteBuffer.wrap(cpu),6,3);
                int style=cpu[0x155],slices=style==0?1:Byte.toUnsignedInt(cpu[0x150]);
                check(endpointStrips.size()==2*slices,"Original endpoint slice count differs: "+tag);
                for(int i=0;i<endpointStrips.size();i++){
                    var strip=endpointStrips.get(i);float step=1f/slices;
                    check(strip.firstVertex()==(i/slices)*6&&strip.vertexCount()==6
                            &&java.util.Objects.equals(strip.particle69(),style==0?null:(i%slices)*step)
                            &&java.util.Objects.equals(strip.particle70(),style==2?(1+i%slices)*step:null),
                            "Original endpoint draw, radial or longitudinal slice differs: "+tag);
                }
            }
            int geometryMode=Byte.toUnsignedInt(cpu[0x154]);
            int style=geometryMode==6?cpu[0x155]:geometryMode==3?1:geometryMode==4?2:0;
            if(category!=12)for(String shaderStage:List.of("Vertex","Pixel")){
                for(var input:assets.stage(material,shaderStage).tfx().getAsJsonArray("inputs")){
                    var field=input.getAsJsonObject();
                    if(!field.has("extern")||field.get("extern").getAsInt()!=27||!field.get("kind").getAsString().equals("float"))continue;
                    int index=field.get("index").getAsInt();
                    if(index==69||index==70)
                        check(style>=(index==69?1:2),"Missing angular slice writer for "+tag+" "+material+" "+shaderStage+" "+index);
                    else if(geometryMode==6)
                        check(index>=71&&index<=77,"Missing endpoint raster scalar "+index+" for "+tag+" "+material+" "+shaderStage);
                }
            }
            if(Byte.toUnsignedInt(cpu[0x154])==1){
                String model=assets.registeredParticleModels().get(tag);check(model!=null,"Installed geometry1 particle lost its model: "+tag);
                var mesh=assets.model(model).getAsJsonArray("meshes").get(0).getAsJsonObject();
                for(var buffer:mesh.getAsJsonArray("buffers"))check(assets.modelBufferBytes(buffer.getAsJsonObject().get("tag").getAsString())>0,"Source model stream is missing");
                geometryOne++;
            }
        }
        check(fieldVariants>0&&geometryOne>0&&retainedDepth>0&&computeReferences>0,"The real closure check did not cover its distinct consumers");
        String catalog="arc_fists_model_linked_emitters";
        var first=assets.parameter(catalog).getAsJsonArray("works").get(0).getAsJsonObject();
        int sequence=Integer.parseUnsignedInt(first.get("sequence").getAsString(),16),work=first.get("work_index").getAsInt();
        definitionOwnership(first);
        var published=assets.particleWorkDefinition(sequence,work);
        var before=first.get("original56").getAsString();
        int sourceOffset=published.sourceOffset(),direct=published.particles().getFirst().directParticle();
        var nested=first.getAsJsonArray("particles").get(0).getAsJsonObject();
        String original24=nested.get("original24").getAsString();
        first.addProperty("original56","");first.addProperty("source_offset",-1);
        nested.addProperty("original24","");
        var definitions=assets.emitterDefinitions(catalog);
        check(definitions.get(0)==published&&published.sourceOffset()==sourceOffset&&published.particles().getFirst().directParticle()==direct,"Caller JSON mutated the typed Work4 definition");
        definitions.clear();
        check(assets.emitterDefinitions(catalog).get(0)==published,"Changing the returned list must not affect the installation");
        var clean=assets.parameter(catalog).getAsJsonArray("works").get(0).getAsJsonObject();
        check(clean.get("original56").getAsString().equals(before)&&clean.get("source_offset").getAsInt()==sourceOffset,"Caller JSON must not mutate the installed source generation");
        check(original24.equals(clean.getAsJsonArray("particles").get(0).getAsJsonObject().get("original24").getAsString()),"Nested source mutation leaked");
        System.out.println("PASS: actual particle preparation "+checks+" checks; roots="+roots.size()+" compute_references="+computeReferences+" geometry1="+geometryOne+" field_variants="+fieldVariants+" retained_depth_without_MC_draw="+retainedDepth+" GL=false client=false");
    }
}
