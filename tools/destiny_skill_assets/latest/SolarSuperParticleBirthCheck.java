package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.server.packs.resources.*;
import net.minecraft.world.phys.Vec3;
import org.joml.*;

/** Tool-only, finite samples of the actual production record-birth method.
 * Source programs, writer order, descriptors and math are unchanged. Explicit
 * MC caller fixtures are stationary local-owner/ally, paid active, no firing,
 * real original local-channel initial bits and one accepted birth interval.
 * This does not certify source event selection, emission counts, GPU output,
 * current camera/socket capture or appearance. Missing parent inputs stay absent. */
public final class SolarSuperParticleBirthCheck {
    static final List<String> CATALOGS=List.of("golden_projectile_emitters","golden_contact_emitters","hunter_golden_fx_emitters",
        "hunter_blade_fx_emitters","well_field_emitters","song_actor_emitters","daybreak_fx_emitters");
    record Inventory(String family,JsonObject work,JsonObject row){}
    enum Birth { CPU, GPU, NO_SOCKET }
    static Map<String,Inventory> inventory(NativeSolarSourceAssets assets)throws Exception {
        var inventory=new LinkedHashMap<String,Inventory>();
        for(String family:CATALOGS)for(var work:assets.parameter(family).getAsJsonArray("works"))
            for(var row:work.getAsJsonObject().getAsJsonArray("particles"))inventory.putIfAbsent(row.getAsJsonObject().get("particle").getAsString(),new Inventory(family,work.getAsJsonObject(),row.getAsJsonObject()));
        return inventory;
    }
    static void check(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,NativeSolarFloatMath sourceMath,
                      Map<String,Inventory> inventory)throws Exception {
        if(inventory.size()!=112)throw new IllegalStateException("Six-super actual particle inventory differs: "+inventory.size());
        NativeBladeBarrageFlightInputs.install(assets);
        var failures=new ArrayList<String>();int cpuBirth=0,gpuEmitter=0,noRoute=0,singleStrip=0;
        for(var item:inventory.entrySet()){
            try{
                var result=sample(assets,math,sourceMath,item.getKey(),item.getValue(),2);
                if(result==Birth.CPU){
                    cpuBirth++;int mode=Byte.toUnsignedInt(assets.cpu(assets.particle(item.getKey()).requireSlot(0)).originalSource()[0x154]);
                    if(mode==2||mode==3||mode==4){sample(assets,math,sourceMath,item.getKey(),item.getValue(),1);singleStrip++;}
                }else if(result==Birth.GPU)gpuEmitter++;
                else {
                    noRoute++;
                    System.out.println("SOURCE_NO_BIRTH_ROUTE particle="+item.getKey()+" selectors="+item.getValue().row().get("selectors")+" no carrier 819C; no CPU birth submitted");
                }
            }
            catch(Throwable error){while(error instanceof InvocationTargetException)error=error.getCause();
                failures.add(item.getKey()+"/"+assets.particle(item.getKey()).requireSlot(0)+": "+error);}
        }
        // The inventory deduplicates by particle. Exercise the second camera-distance
        // owner separately, with its own work bytes and location declarations.
        for(var work:assets.parameter("daybreak_fx_emitters").getAsJsonArray("works")){
            var parent=work.getAsJsonObject();
            for(var value:parent.getAsJsonArray("particles")){
                var row=value.getAsJsonObject();
                String tag=row.get("particle").getAsString();
                if(!tag.equals("80C346D9"))continue;
                sample(assets,math,sourceMath,tag,new Inventory("daybreak_fx_emitters",parent,row),2);
            }
        }
        scratchRegressions(assets,sourceMath);
        for(String failure:failures)System.out.println("SOURCE_BIRTH_FAILURE "+failure);
        System.out.println("SOLAR_SUPER_BIRTH_INVENTORY particles="+inventory.size()+" actual_cpu_birth_samples="+cpuBirth+
            " GPU_emitter_only="+gpuEmitter+" no_birth_route="+noRoute+" failures="+failures.size()+
            " GPU_location_metadata_checked="+gpuEmitter+" all_birth_paths_executed=false emission_counts_validated=false GPU_output_validated=false client=false visual=false");
        System.out.println("SOURCE_CPU_GEOMETRY_PACK_INVENTORY actual_cpu_geometry_pack_samples="+(cpuBirth+singleStrip)+" failures="+failures.size()+" single_strip_no_draw_samples="+singleStrip+" CPU_particles="+cpuBirth+" GPU_output_validated=false GL=false");
        if(!failures.isEmpty())throw new IllegalStateException("Actual source CPU birth samples failed: "+failures.size());
    }
    static Birth sample(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,NativeSolarFloatMath sourceMath,
            String tag,Inventory inventory,int stripBirths)throws Exception {
        var source=assets.particle(tag);var cpu=assets.cpu(source.requireSlot(0));
        var raw=ByteBuffer.wrap(cpu.originalSource()).order(ByteOrder.LITTLE_ENDIAN);
        int count=inventory.row().get("source_location_count").getAsInt();
        var declaration=cpu.locations();
        var arrays=new ArrayList<List<NativeSolarWork33.Pose>>();
        // Controlled caller locations, not substitutes for a missing native
        // derived location. Derived locations still require their source writer.
        if(inventory.family().equals("daybreak_fx_emitters")&&inventory.work().get("sequence").getAsString().equals("80C35CE3"))
            flightRoutes(assets,inventory,arrays,sourceMath);
        else for(int i=0;i<count;i++)arrays.add(List.of(new NativeSolarWork33.Pose(0,0,.1305262f,.9914449f,2+i*.5f,3,4,1)));
        var locations=new NativeSolarParticleLocations.Bound(declaration,arrays);var poses=locations.birthInputs();
        if(poses.isEmpty()&&tag.equals("80C35C9C")&&inventory.work().get("sequence").getAsString().equals("80C35CE3"))
            return Birth.NO_SOCKET;
        if(poses.isEmpty())throw new IllegalStateException("Source birth sample has no admitted caller location");
        var allocated=new HashMap<Integer,float[]>();for(int row=0;row<32;row++)allocated.put(5*64+row,new float[4]); // Actual18FD340 memset domain only.
        var state=cpu.newState(0x12345678,allocated,locations.initialTransforms());
        boolean needsDistance=cpu.channelKeys().contains(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE);
        var bounds=needsDistance?NativeFistsSourceBounds.current(cpu,locations,sourceMath):
                new NativeSolarSourceInputs.Bounds(poses.getFirst().positionScale()[0],3,4,3);
        var view=new NativeSolarSourceInputs.View(8,9,10,1);
        int flags=1|((raw.getInt(0x44)&0x10)<<15)|((raw.getInt(0x44)&0x20000)<<4);
        int geometry=Byte.toUnsignedInt(raw.get(0x154));
        // Match the real family Scene producer, including Golden mode3's
        // deliberately absent history bit. This is not a join-forcing fixture.
        boolean hunter=inventory.family().startsWith("golden_")||inventory.family().startsWith("hunter_");
        if(geometry==2||geometry==4||geometry==3&&!hunter)flags|=1<<18;
        var distance=NativeSolarSourceInputs.distance(cpu.originalSource(),bounds,view,flags,(x,y,z)->math.squareRoot(x*x+y*y+z*z));
        state.supplyOriginalDescriptor(0x20,distance.sourceFade());state.supplyOriginalDescriptor(0x33,distance.scaledSurfaceDistance());
        state.supplyOriginalDescriptor(0x28,NativeSolarSourceInputs.initialSceneScalar(false,null));
        var named=channels(assets,inventory);
        if(needsDistance)named.put(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE,distance.scaledSurfaceDistance());
        if(cpu.channelKeys().contains("790D7C72")&&inventory.work().get("sequence").getAsString().equals("80C38B6D"))
            named.put("790D7C72",flightParentInitial(assets,0x790D7C72));
        if(cpu.channelKeys().contains("DB3D4788")&&inventory.family().equals("hunter_golden_fx_emitters"))
            goldenParents(assets,named);
        if(needsDistance||named.containsKey("790D7C72")||named.containsKey("DB3D4788"))
            System.out.println("SOURCE_INPUT particle="+tag+" sequence="+inventory.work().get("sequence")+" work="+
                    inventory.work().get("work_index")+" named="+named+
                    (needsDistance?" camera_distance=controlled_view":" parent_snapshot_only=true live_writer=false"));
        var inputs=new NativeSolarParticleCpu.Inputs(Map.of(0,0f,1,0f),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),sourceMath);
        var runtime=new NativeSolarOwnedParticleRuntime(tag,cpu,state,0);
        runtime.initialize(inputs);
        byte[] work=HexFormat.of().parseHex(inventory.work().get("original56").getAsString());
        float duration=ByteBuffer.wrap(work).order(ByteOrder.LITTLE_ENDIAN).getFloat(0x18);
        runtime.prepareEmitterFrame(new NativeSolarOwnedParticleRuntime.CpuFrame(true,false,1f/60,duration,bounds,view,flags,
            (x,y,z)->math.squareRoot(x*x+y*y+z*z),0,false,true,1,List.of(),inputs));
        if((flags&(1<<19))!=0){
            boolean doubled=(flags&(1<<14))!=0;short[] metadata=locations.offsetsAndCounts(locations.inputLocations(),doubled);
            for(int slot=declaration.initialCount();slot<declaration.totalCount();slot++)if(!state.originalTransforms().containsKey(slot))
                NativeSolarUnreadParticleLocation.analyze(assets,source,cpu,declaration,slot).requireUnread(metadata,1,locations.renderCount(),doubled);
            return Birth.GPU; // Original GPU instructions/addresses checked, never executed as CPU birth shapes.
        }
        var effect=new NativeSolarWork4.Effect(new NativeSolarWork4.Weak(1,1),Integer.parseUnsignedInt(tag,16),runtime,
            NativeSolarWork4.Weak.invalid(),0,1,1,flags,raw.getInt(0x44),0,NativeSolarGrenadePhaseClock.toSourceTicks(raw.getFloat(0x128)),duration);
        var frame=new NativeSolarMcParticleScene.Collected(effect,source,cpu,poses,NativeSolarObjectChannels.writeOriginal(List.of()),
            inputs,bounds,true,1,255,locations,new float[4]);
        var records=new NativeSolarMcParticleRecords(math);var effectState=new NativeSolarMcParticleRecords.Effect(frame);
        var group=new NativeSolarMcParticleRecords.Group(poses.getFirst());
        var space=new NativeSolarMcSpace(Vec3.ZERO,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new Matrix4f().lookAt(8,9,10,0,0,0,0,1,0),
            new Matrix4f().perspective(1.2f,16f/9,.05f,256),new Vec3(8,9,10)),space,1280,720);
        var birth=NativeSolarMcParticleRecords.class.getDeclaredMethod("birth",NativeSolarMcParticleRecords.Effect.class,
            NativeSolarMcParticleRecords.Group.class,int.class,NativeSolarParticleCpu.State.class,NativeSolarMcParticleScene.Collected.class,
            int.class,int.class,NativeSolarParticleAttributes.View.class);birth.setAccessible(true);
        var inverse=camera.sourceInverseView();
        float[] direction={-inverse[8],-inverse[9],-inverse[10],0};
        var birthView=new NativeSolarParticleAttributes.View(camera.cameraSource(),direction);
        var updateView=new NativeSolarParticleAttributes.View(camera.cameraSource(),direction);
        effectState.groups.add(group);
        if(geometry==6)group.geometrySpan=NativeSolarParticleEndpointGeometry.span(frame,state,math);
        // Two real births exercise actual strip adjacency and primitiveCount;
        // this is an explicit caller interval, not certified emission counts.
        int births=geometry==2||geometry==3||geometry==4?stripBirths:1;
        for(int index=0;index<births;index++){
            var record=state.allocateMcRecord(state.originalSeed(),state.originalTransforms());
            birth.invoke(records,effectState,group,0,record,frame,index,births,birthView);state.originalSeed(record.originalSeed());
            group.records.add(new NativeSolarMcParticleRecords.Record(record));
            if(geometry==6)for(int sample=1;sample<group.geometrySpan;sample++)group.records.add(NativeSolarParticleEndpointGeometry.copy(group.records.getLast(),Byte.toUnsignedInt(raw.get(0x14B)),Byte.toUnsignedInt(raw.get(0x14C))));
        }
        for(int index=0;index<group.records.size();index+=group.geometrySpan){
            var record=group.records.get(index).state;record.importMcEmitter(state);state.originalTransforms().forEach(record::supplyOriginalTransform);
            var reference=Byte.toUnsignedInt(raw.get(0x41))<count?arrays.get(Byte.toUnsignedInt(raw.get(0x41))).getFirst():
                NativeSolarMcParticleRecords.requireTransform(record,Byte.toUnsignedInt(raw.get(0x41)));
            var attachment=Byte.toUnsignedInt(raw.get(0x40))<count?arrays.get(Byte.toUnsignedInt(raw.get(0x40))).getFirst():
                NativeSolarMcParticleRecords.requireTransform(record,Byte.toUnsignedInt(raw.get(0x40)));
            NativeSolarParticleRecordUpdate.update(record,effectState.source,new NativeSolarParticleRecordUpdate.Context(1f/60,reference,attachment,
                updateView,NativeSkillSourceSpaceCompatibility.hostParticleGravitySourceUnitsPerSecondSquared(),true,index,group.records.size(),false),inputs,math);
        }
        SolarSuperParticleGeometryCheck.packSample(assets,new NativeSolarMcParticleRecords.Updated(frame,effectState,List.of(group),true,false),math);
        return Birth.CPU;
    }
    // Only the initial, pre-message parent snapshot is available offline. Resolve
    // the import table and value row, without substituting another skill's writer.
    private static float flightParentInitial(NativeSolarSourceAssets assets,int key)throws Exception{
        var graph=assets.parameter("hunter_blade_flight_channel_inputs").getAsJsonObject("graph");
        var bytes=ByteBuffer.wrap(Base64.getDecoder().decode(graph.get("original_base64").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
        int table=graph.get("definition").getAsInt()+0x178;
        int values=graph.get("runtime").getAsInt()+0x50;
        int first=java.lang.Math.toIntExact(table+24+bytes.getLong(table+8));
        for(int i=0;i<bytes.getInt(table);i++){
            int row=first+i*12;
            if(bytes.getInt(row)==0x811C9DC5&&bytes.getInt(row+4)==key){
                int slot=bytes.getInt(row+8);
                int pos=java.lang.Math.toIntExact(values+24+bytes.getLong(values+8)+16L*slot);
                return bytes.getFloat(pos);
            }
        }
        throw new AssertionError("Missing flight parent import "+Integer.toHexString(key));
    }
    private static void goldenParents(NativeSolarSourceAssets assets,Map<String,Float> out)throws Exception{
        var graph=assets.parameter("hunter_golden_fx_graph");
        for(var value:graph.getAsJsonObject("namespace_tables").getAsJsonArray("parent")){
            var row=value.getAsJsonObject();
            String name=row.get("hash").getAsString();
            if(!name.equals("DB3D4788")&&!name.equals("BBE0B10F"))continue;
            var channel=graph.getAsJsonObject("channels").getAsJsonObject(row.get("target_hash").getAsString());
            out.put(name,Float.intBitsToFloat(channel.getAsJsonArray("original_value_initial_bits").get(0).getAsInt()));
        }
    }
    private static void flightRoutes(NativeSolarSourceAssets assets,Inventory inventory,
            List<List<NativeSolarWork33.Pose>> arrays,NativeSolarFloatMath math)throws Exception{
        var owner=new NativeSolarWork33.Pose(0,0,.1305262f,.9914449f,2,3,4,1);
        for(var value:assets.parameter("daybreak_fx_routes").getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();
            if(!row.get("sequence").equals(inventory.work().get("sequence")))continue;
            var routes=new NativeSolarRoutes(NativeSolarRoutes.read(row),new NativeSolarRoutes.Inputs(){
                public NativeSolarWork33.Pose ownerPose(){return owner;}
                public int entityPoseRevision48(){return 1;}
                public float[] actorAttachmentPosition(){return null;}
                public NativeSolarRoutes.Socket bindSocket(int name,int selector){
                    // Same flight carrier behaviour as NativeDaybreakFxPresentation.
                    return new NativeSolarRoutes.Socket(){
                        public boolean componentPresent(){return false;}
                        public boolean descriptorPresent(){return false;}
                        public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                            return new NativeSolarRoutes.SocketSample(List.of(),owner);
                        }
                    };
                }
            },math);
            var selectors=inventory.row().getAsJsonArray("selectors");
            for(int i=0;i<selectors.size();i++){
                int selector=selectors.get(i).getAsInt();
                var selected=routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0).map(p->p.pose()).toList();
                arrays.add(selected);
            }
            return;
        }
        throw new AssertionError("Flight sequence not found");
    }
    private static Map<String,Float> channels(NativeSolarSourceAssets assets,Inventory inventory)throws Exception {
        var values=new HashMap<String,Float>();String family=inventory.family();String sequence=inventory.work().get("sequence").getAsString();
        if(family.equals("hunter_golden_fx_emitters")){
            local(assets.parameter("hunter_golden_fx_work2"),values,null);values.put("7BD4DFE7",0f); // Accepted-shot bridge idle before its first187.
        }
        if(family.equals("song_actor_emitters")){
            local(assets.parameter("song_actor_work2"),values,sequence);values.put("414428AF",sequence.equals("80C34BA4")?.8f:.25f);
            values.put("E729F6E8",1f);values.put("AA39A176",1f); // Stationary local paid owner, alive.
        }
        if(family.equals("hunter_blade_fx_emitters")&&sequence.equals("80C38B6D")){
            // Same production writer, with an explicit finite fixture's
            // accepted projectile identity. No held/cast value or stub port.
            for(var entry:new NativeBladeBarrageFlightInputs(73).current().entrySet())values.put(entry.getKey(),entry.getValue()[0]);
        }
        if(family.equals("daybreak_fx_emitters")){
            values.put("DC44E70B",1f);values.put("E729F6E8",1f);
            if(sequence.equals("80C348B1"))values.put("6A68789F",0f); // Controlled grounded activation.
            else{
                values.put("0179D3CE",0f);values.put("D953C5CC",0f);
                if(sequence.equals("80C35D14")){
                    values.put("414428AF",1000f);
                    values.put("FF04497C",NativeDaybreakParentInputs.targetDistance(0,4f,null));
                }
            }
        }
        return values;
    }
    private static void local(JsonObject source,Map<String,Float> output,String sequence){for(var v:source.getAsJsonArray("channels")){
        var row=v.getAsJsonObject();if(sequence!=null&&row.has("sequence")&&!sequence.equals(row.get("sequence").getAsString()))continue;
        output.put(row.get("key").getAsString(),Float.intBitsToFloat(row.getAsJsonArray("initial_value_bits").get(0).getAsInt()));}}
    // These mutation fixtures require independent raw trees. The installed Cpu
    // deliberately retains only executable code, never an editable source AST.
    private static JsonObject scratchProgram(NativeSolarSourceAssets assets,String cpu)throws Exception {
        var index=NativeSolarSourceAssets.class.getDeclaredField("cpus");index.setAccessible(true);
        var entry=(JsonObject)((Map<?,?>)index.get(assets)).get(cpu);
        var read=NativeSolarSourceAssets.class.getDeclaredMethod("read",JsonObject.class);read.setAccessible(true);
        return com.atlanticpho.destiny2mod.resource.manager.PinnedJson.read((byte[])read.invoke(assets,entry.getAsJsonObject("AST")));
    }
    private static void scratchRegressions(NativeSolarSourceAssets assets,NativeSolarFloatMath math)throws Exception {
        var original=scratchProgram(assets,"80C354C2");
        if(!NativeSolarParticleScratchReads.unconsumedCopies(original).get(2).contains(50))throw new AssertionError("OriginalC354C2 dead-copy proof missing");
        for(String cpu:List.of("80C33F41","80C3DCC7","80C34782"))if(NativeSolarParticleScratchReads.unconsumedCopies(scratchProgram(assets,cpu)).get(2).isEmpty())
            throw new AssertionError("Previously zero-filled dead copy is not proved: "+cpu);
        var consumed=original.deepCopy();var write=new JsonObject();write.addProperty("offset",99999);var target=new JsonArray();target.add(1);target.add(0);target.add(2);write.add("target",target);
        var read=new JsonObject();read.addProperty("op","read");var address=new JsonArray();address.add(2);address.add(6);address.add(2);read.add("address",address);write.add("expression",read);consumed.getAsJsonArray("stages").get(4).getAsJsonArray().add(write);
        rejectConsumed(consumed,math);
        var descriptor=original.deepCopy();var pair=new JsonArray();pair.add(2);pair.add(22);descriptor.getAsJsonArray("descriptors").set(55,pair);rejectConsumed(descriptor,math); // Four-lane span crosses row6.
        var unknown=original.deepCopy();var unknownWrite=write.deepCopy();unknownWrite.getAsJsonObject("expression").addProperty("op","unrecovered_operation");
        unknown.getAsJsonArray("stages").get(4).getAsJsonArray().add(unknownWrite);
        if(NativeSolarParticleScratchReads.unconsumedCopies(unknown).get(2).contains(50))
            throw new AssertionError("Unknown operation incorrectly allowed dropping the scratch read");
        try{
            new NativeSolarParticleCpu.Program(unknown);
            throw new AssertionError("Malformed original CPU expression compiled");
        }catch(IllegalArgumentException expected){
            if(!"Invalid original CPU AST".equals(expected.getMessage()))throw expected;
        }
        var sideEffect=original.deepCopy();var random=new JsonObject();random.addProperty("op","random");sideEffect.getAsJsonArray("stages").get(2).getAsJsonArray().get(0).getAsJsonObject().add("expression",random);
        var state=new NativeSolarParticleCpu.State(sideEffect,17,Map.of(),Map.of());NativeSolarParticleCpu.stage(state,2,new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),math));
        if(state.originalSeed()==17)throw new AssertionError("Unused scratch RNG side effect was dropped");
        System.out.println("SOURCE_BIRTH_SCRATCH_REGRESSION_PASS old_zero_fill_CPUs=3 actual_C354C2=true consumed_read_rejected=true descriptor_span_rejected=true unknown_AST_rejected=true RNG_preserved=true");
    }
    private static void rejectConsumed(JsonObject source,NativeSolarFloatMath math){boolean rejected=false;try{
        NativeSolarParticleCpu.stage(new NativeSolarParticleCpu.State(source,17,Map.of(),Map.of()),2,new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),math));
    }catch(IllegalArgumentException expected){if(!expected.getMessage().startsWith("Original CPU read before source initialization"))throw expected;rejected=true;}
        if(!rejected)throw new AssertionError("Consumed unknown initial record lane was admitted");}
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]);try(ZipFile zip=Files.isRegularFile(root)?new ZipFile(root.toFile()):null){
            ResourceProvider provider=id->{String name="assets/"+id.getNamespace()+"/"+id.getPath();if(zip!=null){var e=zip.getEntry(name);return e==null?Optional.empty():Optional.of(new Resource(null,()->zip.getInputStream(e)));}
                var p=root.resolve(name);return Files.isRegularFile(p)?Optional.of(new Resource(null,()->Files.newInputStream(p))):Optional.empty();};
            var nativeMath=new NativeSolarFloatMath(Path.of(args[1]));var assets=NativeSolarSourceAssets.read(provider);
            check(assets,new NativeSolarOriginalMath(nativeMath),nativeMath,inventory(assets));
        }
    }
    private SolarSuperParticleBirthCheck(){}
}
