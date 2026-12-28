package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/** The selected Thundercrash closure, compiled once per resource generation.
 * No Fists owner, sibling ability or render-time source parser is installed. */
final class NativeThundercrashEffects {
    static final double STEP_SECONDS=1./60;
    static final String CATALOG="destiny2mod:native_skills/arc/thundercrash_complete/catalog.json";
    static final String SHA256="23ca547fc08d14bfa4f423a936fb1797b9d928da9d5e3c4413625601b6cf8e58";
    record Key(int sequence,int work) {}
    final NativeFistsWholeActionScene.SourceData scenes;
    final Map<Integer,NativeThermiteSourceTimeline.Plan> timelines;
    final Map<Integer,NativeSolarRoutes.Definition> routes;
    final Map<Integer,NativeFistsAllocationRoutes.Prepared> allocationRoutes;
    final Map<Integer,NativeFistsVisualChannels.Graph> graphs;
    final Map<Integer,Integer> wrapperGraphs;
    final Map<Integer,List<Integer>> wrapperSequences;
    final Map<Key,NativeFistsBodyMaterialStack.SourceDefinition> bodies;
    final Map<Key,NativeSolarWork16.Definition> children;
    final Map<Long,Integer> childReferences;
    final Map<NativeFistsVisualOriginalWork3.SourceKey,NativeFistsVisualOriginalWork3.Source> setters;
    final Map<String,NativeFistsVisualInputCells.Layout> cells;
    final Map<Key,JsonObject> contracts;
    final Map<String,String> particleModels;
    final Map<Key,NativeFistsSurfaceResponse.Definition> surfaces;
    final NativeFistsSurfaceProjection.Sources projections;
    final Map<Integer,NativeSolarDynamicParticles.Source> dynamicParticles;
    final Map<Integer,NativeFistsTopRootConditionStorage.Source> conditions;
    final Map<Integer,NativeFistsSurfaceSequenceSettings.Source> sequenceSettings;
    final Map<Key,NativeSolarWork6.Definition> audioWorks;
    final List<JsonObject> audioProfiles;
    final Map<Key,NativeFistsWork13.Definition> feedbackWorks;
    final Map<Integer,NativeFistsFeedbackSourceDefinitions.Definition> feedbackDefinitions;
    record ContactActor(int schema,int wrapper,int selector) {}
    record ContactCurve(byte[] code,List<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4> constants,int[] bindings) {
        float sample(float input,java.util.function.IntFunction<float[]> actualBound){
            return NativeSolarGraphExpressions.evaluate(code,constants,index->index==0?new float[]{input,input,input,input}
                :actualBound.apply(bindings[index-1]))[0];
        }
    }
    private static ContactCurve contactCurve(JsonObject curve){
        var constants=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
        for(var raw:curve.getAsJsonArray("constants_bits")){var words=raw.getAsJsonArray();constants.add(new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4((int)words.get(0).getAsLong(),(int)words.get(1).getAsLong(),(int)words.get(2).getAsLong(),(int)words.get(3).getAsLong()));}
        var input=curve.getAsJsonArray("bound_indices");var indices=new int[input.size()];for(int i=0;i<indices.length;i++)indices[i]=input.get(i).getAsInt();
        return new ContactCurve(HexFormat.of().parseHex(curve.get("code").getAsString()),constants,indices);
    }
    record Contact(int sequence,int work,int frame,int shape,float radius,float length,float split,
                   List<ContactActor> actors,List<Integer> gameplayComponents,Map<String,float[]> creation,
                   ContactCurve sizeCurve,ContactCurve weightCurve,ContactCurve feedbackWeight,ContactCurve angle,int feedback,float feedbackScale,List<NativeFistsWork13.ParameterCurve> feedbackCurves) {}
    final Map<Key,Contact> contacts;
    final NativeFistsSurfaceLocalChannels.Source localChannels;
    final Map<Integer,NativeFistsAllocationLifetime.Definition> lifetimes;
    final Map<Key,NativeFistsActionCamera.Prepared> cameras;
    final Map<Key,NativeFistsHudOwnership.Settings> hudWorks;
    final Map<Key,JsonObject> equipmentWorks;
    final Set<Key> activationRequests;
    final Map<Integer,Double> activationTimes;
    final Map<Key,Integer> equipmentMasks;
    final NativeFistsEquipmentRequests.Unit.Sources equipment;
    final Map<Integer,NativeSolarMcFlareRenderer.Definition> flares;

    NativeThundercrashEffects(NativeSolarSourceAssets assets)throws IOException {
        var auxiliary=assets.parameter("arc_thundercrash_auxiliary").getAsJsonArray("works");
        var flareSources=new LinkedHashMap<Integer,NativeSolarMcFlareRenderer.Definition>();
        for(var value:auxiliary){
            var row=value.getAsJsonObject();
            if(row.get("kind").getAsInt()!=39)continue;
            var raw=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original_resource").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
            int count=raw.getInt(0x20),at=Math.toIntExact(0x38+raw.getLong(0x28));
            if(count<0||at<0||(long)at+count*12>raw.capacity())throw new IOException("Invalid source flare element table");
            var elements=new ArrayList<NativeSolarWork39.Element>(count);var parameters=new ArrayList<String>(count+1);parameters.add(HexFormat.of().withUpperCase().toHexDigits(raw.getInt(0x18)));
            for(int i=0;i<count;i++){int off=at+i*12;elements.add(new NativeSolarWork39.Element(raw.getInt(off),raw.getInt(off+4),raw.getInt(off+8)));parameters.add(HexFormat.of().withUpperCase().toHexDigits(raw.getInt(off+4)));}
            int flags=(raw.get(9)!=0?1:0)|(raw.get(10)!=0?2:0)|(raw.get(12)!=0?4:0)|(raw.get(13)!=0?8:0);
            var definition=new NativeSolarMcFlareRenderer.Definition(parameters,elements,flags);
            int tag=hex(row,"tag");flareSources.putIfAbsent(tag,definition);
        }
        flares=java.util.Collections.unmodifiableMap(flareSources);
        var sourceContracts=assets.parameter("arc_thundercrash_work_contracts");
        assets.installEmitters("arc_thundercrash_emitters");
        scenes=NativeFistsWholeActionScene.prepareSources(assets,List.of("arc_thundercrash_timeline"));
        var plans=LinkedHashMap.<Integer,NativeThermiteSourceTimeline.Plan>newLinkedHashMap(scenes.sequences().size());
        for(var entry:scenes.sequences().entrySet())
            plans.put(entry.getKey(),new NativeThermiteSourceTimeline.Plan(entry.getValue()));
        timelines=java.util.Collections.unmodifiableMap(plans);
        var workSources=new LinkedHashMap<Key,JsonObject>();
        for(var item:sourceContracts.getAsJsonArray("works")){
            var row=item.getAsJsonObject();workSources.put(new Key(hex(row,"sequence"),row.get("work").getAsInt()),row);
        }
        contracts=workSources;
        setters=NativeFistsVisualOriginalWork3.prepareConstantSetters(sourceContracts);
        cells=NativeFistsVisualInputCells.prepare(sourceContracts.getAsJsonObject("input_cells"));
        var bodySources=new LinkedHashMap<Key,NativeFistsBodyMaterialStack.SourceDefinition>();
        for(var item:assets.parameter("arc_thundercrash_body_materials").getAsJsonArray("works")){
            var source=NativeFistsBodyMaterialStack.prepare(item.getAsJsonObject(),assets);
            bodySources.put(new Key(source.sequence(),source.work()),source);
        }
        bodies=bodySources;
        var routeSources=new LinkedHashMap<Integer,NativeSolarRoutes.Definition>();
        for(var item:assets.parameter("arc_thundercrash_routes").getAsJsonArray("sequences")){
            var row=item.getAsJsonObject();var source=NativeSolarRoutes.read(row);routeSources.put(source.sequence(),source);
        }
        routes=routeSources;
        var preparedRoutes=new LinkedHashMap<Integer,NativeFistsAllocationRoutes.Prepared>();
        routes.forEach((key,value)->preparedRoutes.put(key,NativeFistsAllocationRoutes.prepare(value)));
        allocationRoutes=preparedRoutes;
        var domains=assets.parameter("arc_thundercrash_owned_domains");
        var graphSources=new LinkedHashMap<Integer,NativeFistsVisualChannels.Graph>();
        domains.getAsJsonObject("graphs").entrySet().forEach(e->{
            var graph=e.getValue().getAsJsonObject();
            var original=graph.getAsJsonObject("default_parent_import_range");
            graphSources.put(Integer.parseUnsignedInt(e.getKey(),16),new NativeFistsVisualChannels.Graph(graph,original.get("first").getAsShort(),original.get("last").getAsShort()));
        });
        graphs=graphSources;
        var byWrapper=new LinkedHashMap<Integer,Integer>();var bySequence=new LinkedHashMap<Integer,List<Integer>>();
        for(var item:domains.getAsJsonArray("wrappers")){
            var row=item.getAsJsonObject();int wrapper=hex(row,"wrapper");var g=row.getAsJsonArray("graphs");
            if(g.size()==1)byWrapper.put(wrapper,Integer.parseUnsignedInt(g.get(0).getAsString(),16));
            var selected=new LinkedHashSet<Integer>();
            for(var seq:row.getAsJsonArray("sequences")){
                int id=Integer.parseUnsignedInt(seq.getAsString(),16);
                // Wrapper membership alone is not evidence of a request.
                if(timelines.containsKey(id))selected.add(id);
            }
            bySequence.put(wrapper,List.copyOf(selected));
        }
        wrapperGraphs=byWrapper;wrapperSequences=bySequence;
        var childSources=new LinkedHashMap<Key,NativeSolarWork16.Definition>();var references=new LinkedHashMap<Long,Integer>();
        for(var item:domains.getAsJsonArray("edges")){
            var row=item.getAsJsonObject();if(row.get("kind").getAsInt()!=16)continue;
            int sequence=hex(row,"sequence");var source=child(row);
            childSources.put(new Key(sequence,source.workIndex()),source);
            references.putIfAbsent(source.resource().hash64(),hex(row,"target"));
        }
        children=childSources;childReferences=references;
        var geometry=new LinkedHashMap<String,String>();
        for(var item:assets.parameter("arc_thundercrash_geometry").getAsJsonArray("bindings")){
            var row=item.getAsJsonObject();var models=row.getAsJsonArray("models");
            String particle=row.get("particle").getAsString(),model=models.get(0).getAsString();
            geometry.put(particle,model);
        }
        particleModels=geometry;
        var surfaceSource=assets.parameter("arc_thundercrash_surface_response");
        var responses=new LinkedHashMap<Key,NativeFistsSurfaceResponse.Definition>();
        for(var item:surfaceSource.getAsJsonArray("works")){
            var row=item.getAsJsonObject();var key=new Key(hex(row,"sequence"),row.get("work").getAsInt());
            var tree=surfaceSource.getAsJsonObject("trees").getAsJsonObject(row.get("resource").getAsString());
            var raw=HexFormat.of().parseHex(row.get("raw128").getAsString());
            responses.put(key,NativeFistsSurfaceResponse.prepare(key.sequence(),key.work(),row.get("offset").getAsInt(),raw,tree,false));
        }
        surfaces=responses;
        projections=NativeFistsSurfaceProjection.prepare(assets.parameter("arc_thundercrash_surface_projection"));
        var instanceInputs=assets.parameter("arc_thundercrash_instance_inputs");
        dynamicParticles=NativeFistsSurfaceDynamicSources.prepare(instanceInputs.getAsJsonObject("dynamic"));
        conditions=NativeFistsTopRootConditionStorage.prepare(instanceInputs.getAsJsonObject("conditions"));
        sequenceSettings=NativeFistsSurfaceSequenceSettings.prepare(instanceInputs.getAsJsonObject("settings"));
        for(var source:dynamicParticles.values()){
            var root=conditions.get(source.sequence());
            for(var entry:source.entries())for(var candidate:entry.candidates()){
                if(candidate.particle()!=-1)assets.particle(HexFormat.of().withUpperCase().toHexDigits(candidate.particle()));
                for(int bit:candidate.requiredBits())requireCondition(root,bit);
                for(int bit:candidate.excludedBits())requireCondition(root,bit);
            }
        }
        var audio=assets.parameter("arc_thundercrash_audio");
        audioProfiles=List.of(audio,assets.parameter("arc_thundercrash_surface_audio"));
        var sounds=new LinkedHashMap<Key,NativeSolarWork6.Definition>();
        for(var value:audio.getAsJsonArray("works")){
            var row=value.getAsJsonObject();var key=new Key(hex(row,"sequence"),row.get("work").getAsInt());
            var placements=new ArrayList<NativeSolarWork6.Route>();
            for(var raw:row.getAsJsonArray("routes")){var r=raw.getAsJsonObject();placements.add(new NativeSolarWork6.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),hex(r,"socket_name")));}
            var parameters=new ArrayList<NativeSolarWork6.Parameter>();
            for(var raw:row.getAsJsonArray("parameters")){var r=raw.getAsJsonObject();parameters.add(new NativeSolarWork6.Parameter(r.get("offset").getAsInt(),hex(r,"name"),r.get("bound_input").getAsInt()));}
            sounds.put(key,new NativeSolarWork6.Definition(key.sequence(),key.work(),row.get("offset").getAsInt(),hex(row,"sound"),hex(row,"entry_event"),hex(row,"companion_event"),placements,parameters));
        }
        audioWorks=sounds;
        var feedback=assets.parameter("arc_thundercrash_feedback");
        var requests=new LinkedHashMap<Key,NativeFistsWork13.Definition>();
        for(var value:feedback.getAsJsonArray("callers")){
            var source=NativeFistsWork13.prepare(value.getAsJsonObject());
            requests.put(new Key(source.sequence(),source.work()),source);
        }
        feedbackWorks=requests;
        var definitions=new LinkedHashMap<Integer,NativeFistsFeedbackSourceDefinitions.Definition>();
        for(var value:feedback.getAsJsonArray("definitions")){var row=value.getAsJsonObject();definitions.put(hex(row,"tag"),NativeFistsFeedbackSourceDefinitions.decode(row));}
        feedbackDefinitions=definitions;
        var contactSources=new LinkedHashMap<Key,Contact>();
        for(var value:assets.parameter("arc_thundercrash_contacts").getAsJsonArray("works")){
            var row=value.getAsJsonObject();var key=new Key(hex(row,"sequence"),row.get("work").getAsInt());
            var shape=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("shape_raw32").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
            int kind=shape.getInt(0);
            if(kind!=2&&kind!=3)throw new IOException("Unknown selected contact shape");
            var actors=new ArrayList<ContactActor>();
            for(var item:row.getAsJsonArray("actors")){
                var actor=item.getAsJsonObject();int schema=hex(actor,"schema"),wrapper=hex(actor,"wrapper");
                if(schema!=0x80803f31&&schema!=0x80803f32)throw new IOException("Contact actor is outside the selected closure");
                actors.add(new ContactActor(schema,wrapper,actor.get("selector").isJsonNull()?-1:actor.get("selector").getAsInt()));
            }
            var components=new ArrayList<Integer>();
            for(var item:row.getAsJsonArray("components"))components.add(hex(item.getAsJsonObject(),"component"));
            var creation=new LinkedHashMap<String,float[]>();
            for(var item:row.getAsJsonArray("creation")){
                var c=item.getAsJsonObject();var words=c.getAsJsonArray("value_bits");var vector=new float[4];
                for(int i=0;i<4;i++)vector[i]=Float.intBitsToFloat((int)words.get(i).getAsLong());
                creation.put(c.get("key").getAsString(),vector);
            }
            var curves=row.getAsJsonObject("curves");
            var response=row.get("feedback").isJsonNull()?null:row.getAsJsonObject("feedback");
            ContactCurve angle=null;
            if(!row.get("angle").isJsonNull()){
                var a=row.getAsJsonObject("angle");var constants=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
                for(var angleValue:a.getAsJsonArray("constants_bits")){var bits=angleValue.getAsJsonArray();constants.add(new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4((int)bits.get(0).getAsLong(),(int)bits.get(1).getAsLong(),(int)bits.get(2).getAsLong(),(int)bits.get(3).getAsLong()));}
                angle=new ContactCurve(HexFormat.of().parseHex(a.get("code").getAsString()),List.copyOf(constants),new int[0]);
            }
            contactSources.put(key,new Contact(key.sequence(),key.work(),row.get("frame_selector").getAsInt(),kind,shape.getFloat(4),kind==3?shape.getFloat(8):0,kind==3?shape.getFloat(12):0,
                List.copyOf(actors),List.copyOf(components),Collections.unmodifiableMap(creation),contactCurve(curves.getAsJsonObject("200")),
                contactCurve(curves.getAsJsonObject("152")),response==null?null:contactCurve(curves.getAsJsonObject("384")),
                angle,response==null?-1:hex(response,"feedback"),
                Float.intBitsToFloat(hex(row,"feedback_scale_bits")),response==null?List.of():NativeFistsWork13.prepareCurves(response)));
        }
        contacts=contactSources;
        localChannels=NativeFistsSurfaceLocalChannels.prepare(assets.parameter("arc_thundercrash_local_channels"));
        var timers=new LinkedHashMap<Integer,NativeFistsAllocationLifetime.Definition>();
        for(var value:assets.parameter("arc_thundercrash_lifetimes").getAsJsonArray("wrappers")){
            var row=value.getAsJsonObject();int wrapper=hex(row,"wrapper");var timerRows=row.getAsJsonArray("timers");
            timers.put(wrapper,new NativeFistsAllocationLifetime.Definition(timerRows.get(0).getAsJsonObject()));
        }
        lifetimes=timers;
        var view=assets.parameter("arc_thundercrash_view_requests");
        var tracks=new LinkedHashMap<String,com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.Source>();
        for(var entry:view.getAsJsonObject("tracks").entrySet())
            tracks.put(entry.getKey(),com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.prepareTrack(entry.getValue().getAsJsonObject()));
        var cameraRequests=new LinkedHashMap<Key,NativeFistsActionCamera.Prepared>();
        for(var value:view.getAsJsonArray("cameras")){
            var row=value.getAsJsonObject();var key=new Key(hex(row,"sequence"),row.get("work").getAsInt());
            var raw=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original608").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
            var track=Objects.requireNonNull(tracks.get(row.get("track").getAsString()));
            var curve=row.getAsJsonObject("fov");var constants=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
            for(var v:curve.getAsJsonArray("constants_bits")){var a=v.getAsJsonArray();constants.add(new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4((int)a.get(0).getAsLong(),(int)a.get(1).getAsLong(),(int)a.get(2).getAsLong(),(int)a.get(3).getAsLong()));}
            byte[] code=HexFormat.of().parseHex(curve.get("code").getAsString());
            var sourceIndices=curve.getAsJsonArray("bound_indices");int[] indices=new int[sourceIndices.size()];for(int i=0;i<indices.length;i++)indices[i]=sourceIndices.get(i).getAsInt();
            cameraRequests.put(key,new NativeFistsActionCamera.Prepared(row.get("offset").getAsInt(),row.get("track").getAsString(),raw.getFloat(0x20),raw.getFloat(0x48),
                pitch->com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.sample(track,pitch),
                (seconds,bound)->{
                    var result=NativeSolarGraphExpressions.evaluate(code,constants,index->index==0?new float[]{seconds,seconds,seconds,seconds}:bound.apply(indices[index-1]));
                    for(float v:result)if(!Float.isFinite(v))return 0f;
                    return result[0];
                },119041298L));
        }
        cameras=cameraRequests;
        var programs=new LinkedHashMap<Integer,com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram>();
        var hudGson=new com.google.gson.Gson();
        for(var entry:view.getAsJsonObject("hud_programs").entrySet()){
            var program=hudGson.fromJson(entry.getValue(),com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram.class);
            program.init();programs.put(Integer.parseUnsignedInt(entry.getKey(),16),program);
        }
        var hudSources=new LinkedHashMap<Key,NativeFistsHudOwnership.Settings>();
        var equipmentSources=new LinkedHashMap<Key,JsonObject>();
        var hudSettings=view.getAsJsonObject("hud_definitions");
        for(var value:view.getAsJsonArray("hud")){
            var row=value.getAsJsonObject();var key=new Key(hex(row,"sequence"),row.get("work").getAsInt());
            var work=scenes.sequences().get(key.sequence()).getAsJsonArray("works").get(key.work()).getAsJsonObject();
            var declaration=new JsonObject();
            declaration.add("offset",work.get("offset"));declaration.add("flags",work.get("flags"));
            var resource=row.get("resource").getAsString();
            declaration.addProperty("HUD_resource",resource);
            var settings=hudSettings.getAsJsonObject(resource);
            int program=hex(settings,"program");
            hudSources.put(key,NativeFistsHudOwnership.Settings.from(declaration,settings,program,program==-1?null:programs.get(program)));
            equipmentSources.put(key,declaration);
        }
        hudWorks=hudSources;
        var activations=new LinkedHashSet<Key>();
        var masks=new LinkedHashMap<Key,Integer>();
        for(var entry:contracts.entrySet()){
            var key=entry.getKey();var contract=entry.getValue();int kind=contract.get("kind").getAsInt();
            if(kind!=18&&kind!=19&&kind!=61)continue;
            if(kind==19){activations.add(key);continue;}
            byte[] bytes=HexFormat.of().parseHex(contract.get("original_work_bytes").getAsString());
            if(kind==61){masks.put(key,(bytes[36]!=0?3:0)|(bytes[37]!=0?4:0));continue;}
            var work=scenes.sequences().get(key.sequence()).getAsJsonArray("works").get(key.work()).getAsJsonObject();
            var row=new JsonObject();
            row.add("offset",work.get("offset"));row.add("flags",work.get("flags"));
            row.addProperty("actor_selector",Byte.toUnsignedInt(bytes[32]));
            row.addProperty("action",HexFormat.of().withUpperCase().toHexDigits(ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt(36)));
            row.addProperty("source_hold_last",bytes[0x2A]!=0);
            equipmentSources.put(key,row);
        }
        equipmentWorks=equipmentSources;equipmentMasks=masks;activationRequests=activations;
        var times=new LinkedHashMap<Integer,Double>();
        for(var key:activations){
            times.putIfAbsent(key.sequence(),timelines.get(key.sequence()).fixedWorkStartSeconds(key.work(),STEP_SECONDS));
        }
        activationTimes=times;
        equipment=new NativeFistsEquipmentRequests.Unit.Sources(){
            public JsonObject definition(int sequence,int work,int kind){return Objects.requireNonNull(equipmentWorks.get(new Key(sequence,work)));}
            public NativeFistsHudOwnership.Unit hud(NativeFistsEquipmentRequests.Host host,int work){
                return new NativeFistsHudOwnership.Unit(host.actualEquipmentOwner(),host.actualPaidCast(),host.actualSequenceAllocation(),host.sourceSequence(),work,host.actualSourceContext(),host::sourceNow,
                    hudWorks.get(new Key(host.sourceSequence(),work)));
            }
        };
    }
    void install(NativeSolarSourceAssets assets)throws IOException {
        assets.registerParticleModels(particleModels);
        dynamicParticles.values().forEach(assets::registerDynamicParticles);
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"arc_thundercrash_auxiliary");
    }
    private static void requireCondition(NativeFistsTopRootConditionStorage.Source root,int bit)throws IOException {
        if(root==null||bit<0||bit>=root.capacity())throw new IOException("Dynamic particle has no actual source condition storage");
    }
    private static NativeSolarWork16.Definition child(JsonObject row)throws IOException {
        var raw=HexFormat.of().parseHex(row.get("raw").getAsString());var b=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        var rows=row.getAsJsonArray("creation_inputs");
        var inputs=new ArrayList<NativeSolarWork16.CreationInput>(rows.size());
        for(var item:rows){
            var input=item.getAsJsonObject();var expression=input.getAsJsonObject("expression");var indices=expression.getAsJsonArray("bound_indices");
            int index=indices.get(0).getAsInt();
            inputs.add(new NativeSolarWork16.CreationInput(hex(input,"key"),index,input.get("offset").getAsInt()));
        }
        float[] displacement=new float[4],rotation=new float[4];for(int i=0;i<4;i++){displacement[i]=b.getFloat(0x30+i*4);rotation[i]=b.getFloat(0x40+i*4);}
        return new NativeSolarWork16.Definition(hex(row,"sequence"),row.get("work").getAsInt(),row.get("offset").getAsInt(),Byte.toUnsignedInt(b.get(0x67)),
            new NativeSolarWork16.Reference(b.getInt(0x70),b.getInt(0x74),b.getLong(0x78)),b.getInt(0xb0),displacement,rotation,
            b.getFloat(0xb4),b.getFloat(0xb8),b.getFloat(0xbc),b.getFloat(0xc0),null,inputs,b.get(0x65)!=0);
    }
    private static int hex(JsonObject row,String key){return Integer.parseUnsignedInt(row.get(key).getAsString(),16);}
}
