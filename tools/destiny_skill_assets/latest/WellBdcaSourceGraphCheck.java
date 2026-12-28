package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.*;

/** Tool-only BDCA graph reader. It is never a runtime/source admission or
 * an addon class. The real production readers and existing finite birth/pack
 * sample are used without changing their writer order or inventing ports. */
public final class WellBdcaSourceGraphCheck {
    public static void main(String[] args)throws Exception {
        if(args.length!=3)throw new IllegalArgumentException("base resources, staging root, source-math DLL required");
        Path base=Path.of(args[0]),stage=Path.of(args[1]),library=Path.of(args[2]);
        Path stagedResources=stage.resolve("resources");
        var reads=new TreeSet<String>();
        ResourceProvider provider=id->{
            Path relative=Path.of("assets",id.getNamespace(),id.getPath());
            Path staged=stagedResources.resolve(relative);
            Path selected=id.toString().equals(NativeWellBdcaSourceAssetPins.CATALOG)||Files.isRegularFile(staged)?staged:base.resolve(relative);
            if(!Files.isRegularFile(selected))return Optional.empty();
            reads.add(id.toString());return Optional.of(new Resource(null,()->Files.newInputStream(selected)));
        };
        var assets=NativeSolarSourceAssets.read(provider);
        // NativeSolarSourceAssets.read already installs BDCA through the staged provider.
        var nativeMath=new NativeSolarFloatMath(library);var math=new NativeSolarOriginalMath(nativeMath);
        check(assets,math,nativeMath);
        System.out.println("WELL_BDCA_RESOURCE_READS "+reads.size());
    }
    static void check(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,NativeSolarFloatMath nativeMath)throws Exception {
        NativeWellBdcaScene.loadSource(assets);
        timeline(assets.parameter("well_bdca_particles_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject());
        var geometry=assets.parameter("well_bdca_geometry").getAsJsonObject("particle_models");
        int declarations=0,cpus=0,gpu=0,models=0,shaders=0;var failures=new ArrayList<String>();
        for(var value:assets.parameter("well_bdca_emitters").getAsJsonArray("works")){
            var work=value.getAsJsonObject();
            for(var element:work.getAsJsonArray("particles")){
                var row=element.getAsJsonObject();String tag=row.get("particle").getAsString();declarations++;
                try{
                    var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));byte[] bytes=cpu.originalSource();
                    var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
                    NativeSolarParticleRecordUpdate.Source.of(bytes);
                    boolean isGpu=(raw.getInt(0x44)&0x10)!=0;
                    int mode=Byte.toUnsignedInt(bytes[0x154]),rows=Byte.toUnsignedInt(bytes[isGpu?0x14D:0x14C]);
                    if(mode!=0&&mode!=1)throw new IllegalArgumentException("Unexpected actual BDCA geometry "+mode);
                    var vertex=assets.stage(particle.requireSlot(24),"Vertex");SolarSuperParticleGeometryCheck.signature(vertex.abi(),rows);
                    assets.stageText(vertex.material(),"Vertex");assets.stageText(vertex.material(),"Pixel");shaders+=2;
                    for(int slot:new int[]{8,12,20}){
                        String compute=particle.requireSlot(slot);if(compute.equals("FFFFFFFF"))continue;
                        assets.stage(compute,"Compute");assets.stageText(compute,"Compute");shaders++;
                    }
                    if(mode==1){SolarSuperParticleGeometryCheck.model(assets,geometry.get(tag).getAsString());models++;}
                    var sampled=SolarSuperParticleBirthCheck.sample(assets,math,nativeMath,tag,
                        new SolarSuperParticleBirthCheck.Inventory("well_bdca_emitters",work,row),1);
                    boolean executed=sampled==SolarSuperParticleBirthCheck.Birth.CPU;
                    if(executed)cpus++;else if(sampled==SolarSuperParticleBirthCheck.Birth.GPU)gpu++;
                    System.out.println("WELL_BDCA_SOURCE particle="+tag+" CPU="+particle.requireSlot(0)+" mode="+mode+" CPU_birth_pack="+executed+" GPU_output_executed=false");
                }catch(Throwable error){while(error instanceof InvocationTargetException)error=error.getCause();failures.add(tag+": "+error);}
            }
        }
        // Force every new source wrapper through the production reader;
        // individual compile/GL execution is explicitly outside this tool.
        for(String failure:failures)System.out.println("WELL_BDCA_SOURCE_FAILURE "+failure);
        System.out.println("WELL_BDCA_GRAPH_CHECK declarations="+declarations+" actual_CPU_birth_pack="+cpus+
            " GPU_emitter_location_only="+gpu+" model_references="+models+
            " referenced_shader_stages="+shaders+" failures="+failures.size()+
            " GPU_output_executed=false GL=false client=false visual=false");
        if(declarations!=15||cpus!=13||gpu!=2||models!=1||!failures.isEmpty())
            throw new IllegalStateException("Incomplete staged BDCA finite reader inventory");
    }
    private static void timeline(JsonObject source)throws Exception {
        var started=new LinkedHashMap<Integer,List<Float>>();var time=new float[]{0};
        var auxiliaryKinds=Map.of(0,5,4,5,1,23,7,23,8,23,10,23,11,23,12,33);
        var auxiliaryStarts=new LinkedHashMap<Integer,List<Float>>();
        var auxiliaryEnds=new LinkedHashMap<Integer,List<Float>>();
        var auxiliaryDurations=Map.of(0,1.487197995185852f,4,.4620000123977661f,1,.5f,7,.3f,8,.5f,10,.3f,11,.5f,12,.66f);
        var auxiliaryParents=Map.of(0,3,4,4,1,2,7,6,8,6,10,7,11,7,12,7);
        for(int index:auxiliaryKinds.keySet()){
            var work=source.getAsJsonArray("works").get(index).getAsJsonObject();
            float delay=index==1?.55f:0;
            if(work.get("kind").getAsInt()!=auxiliaryKinds.get(index)||work.get("parent").getAsInt()!=auxiliaryParents.get(index)
                ||work.get("parent_packed").getAsInt()!=(auxiliaryParents.get(index)<<16)||!work.get("flags").getAsString().equals("00000000"))
                throw new AssertionError("Different original auxiliary work/group: "+index);
            for(int lane=0;lane<2;lane++)if(Float.floatToRawIntBits(work.getAsJsonArray("configured_delay_range").get(lane).getAsFloat())!=Float.floatToRawIntBits(delay)
                ||Float.floatToRawIntBits(work.getAsJsonArray("configured_duration_range").get(lane).getAsFloat())!=Float.floatToRawIntBits(auxiliaryDurations.get(index)))
                throw new AssertionError("Different original auxiliary authored clock: "+index);
        }
        var auxiliaryEdges=Map.of(1,"[131072,262144,327680,524288]",2,"[196608,65537]",3,"[1]",4,"[131073,196609,262145,327681,393217]",5,"[393216,458752]",
            6,"[458753,524289,589825]",7,"[655361,720897,786433,851969,917505,983041,1048577,1179649]");
        for(var entry:auxiliaryEdges.entrySet()){
            var group=source.getAsJsonArray("groups").get(entry.getKey()).getAsJsonObject();
            if(group.get("kind").getAsInt()!=1||!group.getAsJsonArray("children").toString().equals(entry.getValue())
                ||!group.get("start_predicate").isJsonNull()||!group.get("finish_predicate").isJsonNull()||!group.get("channel_gate").isJsonNull())
                throw new AssertionError("Different ungated original auxiliary group: "+entry.getKey());
        }
        var delayedGroup=source.getAsJsonArray("groups").get(7).getAsJsonObject();
        for(int lane=0;lane<2;lane++)if(Float.floatToRawIntBits(delayedGroup.getAsJsonArray("delay_range").get(lane).getAsFloat())!=Float.floatToRawIntBits(.7666670083999634f))
            throw new AssertionError("Different original group7 auxiliary delay");
        var host=new NativeThermiteSourceTimeline.Host(){
            @Override public float scalar(int key){throw new AssertionError("Unclosed action108 branch was incorrectly selected: "+Integer.toHexString(key));}
            @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
            @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
                if(work.kind()==4)started.computeIfAbsent(work.index(),key->new ArrayList<>()).add(time[0]);
                else if(Objects.equals(auxiliaryKinds.get(work.index()),work.kind())){
                    if(Float.floatToRawIntBits(clock.selectedDuration)!=Float.floatToRawIntBits(auxiliaryDurations.get(work.index())))
                        throw new AssertionError("Different actual selected auxiliary duration: "+work.index());
                    auxiliaryStarts.computeIfAbsent(work.index(),key->new ArrayList<>()).add(time[0]);
                }else throw new AssertionError("Unowned source callback selected: "+work.index()+" kind="+work.kind());
            }
            @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){if(auxiliaryKinds.containsKey(work.index()))auxiliaryEnds.computeIfAbsent(work.index(),key->new ArrayList<>()).add(time[0]);}
            @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){if(auxiliaryKinds.containsKey(work.index()))throw new AssertionError("Original auxiliary clock stopped instead of natural end: "+work.index());}
            @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float dt){}
            @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,boolean hidden){}
            @Override public void completed(){}
        };
        var timeline=new NativeThermiteSourceTimeline(source,17,host);timeline.start(0);
        for(int tick=1;tick<=180;tick++){time[0]=tick/60f;timeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
        if(timeline.active()||started.size()!=15||started.values().stream().anyMatch(values->values.size()!=1))throw new AssertionError("BDCA original particle tree did not start exactly once");
        float first=started.get(20).getFirst();
        var wait=source.getAsJsonArray("works").get(19).getAsJsonObject();
        float authored=wait.getAsJsonArray("configured_delay_range").get(0).getAsFloat();
        if(wait.get("kind").getAsInt()!=0||!wait.get("flags").getAsString().equals("00000004")
                ||Float.floatToRawIntBits(authored)!=Float.floatToRawIntBits(.15f))throw new AssertionError("Original blocking Work19 bytes differ");
        var serial=source.getAsJsonArray("groups").get(9).getAsJsonObject();
        if(serial.get("kind").getAsInt()!=0||!serial.getAsJsonArray("children").toString().equals("[1245185,655360]"))
            throw new AssertionError("Original Work19 -> group10 serial edge differs");
        long delay=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(authored);
        long step=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        // Actual advanceClock first decrements to0, then START_DELAYED on
        // the next step, then FINISH for duration0 on the following step.
        float expected=(Math.ceilDiv(delay,step)+2)/60f;
        if(Math.abs(first-expected)>1e-5)throw new AssertionError("BDCA original serial clock dispatch differs: "+first+" expected="+expected);
        for(int index=20;index<=24;index++)if(started.get(index).getFirst()!=first)throw new AssertionError("Original group10 parallel membership differs");
        if(started.get(2).getFirst()<.2f-1e-5||started.get(13).getFirst()<.766667f-1e-5)throw new AssertionError("Original BDCA authored group delays changed");
        if(!auxiliaryStarts.keySet().equals(auxiliaryKinds.keySet())||!auxiliaryEnds.keySet().equals(auxiliaryKinds.keySet())
            ||auxiliaryStarts.values().stream().anyMatch(values->values.size()!=1)||auxiliaryEnds.values().stream().anyMatch(values->values.size()!=1))
            throw new AssertionError("Eight exact original auxiliary/body works did not start/end exactly once");
        for(int index:auxiliaryKinds.keySet()){
            float began=auxiliaryStarts.get(index).getFirst(),ended=auxiliaryEnds.get(index).getFirst();
            long duration=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(auxiliaryDurations.get(index));
            float elapsed=(Math.ceilDiv(duration,step)+1)/60f;
            if(Math.abs((ended-began)-elapsed)>1e-5)throw new AssertionError("Original auxiliary natural-end clock differs: "+index);
            if((index==7||index==8)&&began!=started.get(9).getFirst()||(index==10||index==11||index==12)&&began!=started.get(13).getFirst())
                throw new AssertionError("Original auxiliary parallel group start differs: "+index);
            if(index==0&&began!=0||index==4&&began!=started.get(2).getFirst())throw new AssertionError("Original body overlay group start differs: "+index);
            if(index==1){long originalDelay=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(.55f);if(Math.abs(began-(Math.ceilDiv(originalDelay,step)+1)/60f)>1e-5)throw new AssertionError("Original Work1 own .55-second delay differs");}
        }
        System.out.println("WELL_BDCA_TIMELINE_PASS actual_source_tree=true work4_starts=15 once_each=true work5_start_end=2 work23_start_end=5 work33_start_end=1 auxiliary_original_durations_groups=true serial_Work19_authored_seconds="+authored+" group10_first_step_seconds="+first+" original_zero_clock_dispatch_steps=2 unknown_action108_branch_selected=false");
    }
    private WellBdcaSourceGraphCheck(){}
}
