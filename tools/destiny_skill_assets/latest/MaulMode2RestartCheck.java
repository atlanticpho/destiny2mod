package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.google.gson.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Finite reproduction of the actual original five-second group scheduler,
 * cached Work4, publication/burst consumer, CPU birth/update and raster packing.
 * Explicit owner pose/camera and descending paid-fraction caller samples are
 * fixtures. No MC, forced birth, clock shortening, scene render or acceptance. */
public final class MaulMode2RestartCheck {
    private static final NativeSolarWork33.Pose POSE=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
    private static final class Work {
        NativeSolarWork4 source;NativeSolarWorkClock.State clock;NativeSolarWarlockMeleeParticleScene.Batch batch;
        NativeSolarWarlockMeleeParticleScene scene;NativeSolarMcParticleRecords records;
        final Set<String> epochs=new LinkedHashSet<>();final List<Long> starts=new ArrayList<>();
        int births,postEndBirths,packFrames;float minimum=1;long lastPacked=-1;boolean emptyAfterEnd;
    }
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]);ResourceProvider provider=id->{var p=root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());return Files.isRegularFile(p)?Optional.of(new Resource(null,()->Files.newInputStream(p))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);var emitters=NativeBurningMaulMode2Inputs.install(assets);
        var floats=new NativeSolarFloatMath(Path.of(args[1]));var math=new NativeSolarOriginalMath(floats);
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new Matrix4f().lookAt(8,9,10,0,0,0,0,1,0),new Matrix4f().perspective(1.2f,1,.05f,256),new Vec3(8,9,10)),new NativeSolarMcSpace(Vec3.ZERO,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK),16,16);
        long[] now={0};float[] seconds={0},fraction={1};int[] mode={1};var works=new LinkedHashMap<Integer,Work>();var definitions=new HashMap<Integer,JsonObject>();
        for(var emitter:emitters){int index=emitter.get("work_index").getAsInt();var work=new Work();works.put(index,work);definitions.put(index,emitter);
            work.batch=new NativeSolarWarlockMeleeParticleScene.Batch(assets,()->73,new NativeSolarGrenadeOwner.Identity(1,71));work.records=new NativeSolarMcParticleRecords(math);
            var inputs=new NativeSolarMcParticleScene.Inputs(){
                public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot channels,float dt){return new NativeSolarParticleCpu.Inputs(Map.of(0,seconds[0],1,seconds[0]),Map.of("8B399753",(float)mode[0],"5033FF29",fraction[0]),Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),floats);}
                public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses){return new NativeSolarSourceInputs.Bounds(0,0,0,3);}
                public NativeSolarSourceInputs.View camera(){return new NativeSolarSourceInputs.View(8,9,10,1);}public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->floats.squareRoot(x*x+y*y+z*z);}
                public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}public int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node ignored){return 0;}
                public int ownerViewClass(){return 1;}public int ownerViewMask(){return 255;}public boolean forceVisible(int flags,int mask){return false;}
            };
            work.scene=new NativeSolarWarlockMeleeParticleScene(new NativeSolarWarlockMeleeParticleScene.Host(){
                private final Object identity=new Object();public Object identity(){return identity;}public int scope(){return 0;}public int sequence(){return 0x80C3B374;}public int actorId(){return 1;}public long sourceNow(){return now[0];}
                public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}public JsonObject emitter(int sequence,int work){if(sequence!=0x80C3B374||work!=index)throw new AssertionError();return emitter;}
                public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(new byte[16],List.of());}
                public List<NativeSolarWork33.Pose> particlePoses(int selector,String source){if(selector!=(index==42?9:5))throw new AssertionError();return List.of(POSE);}public float[] motion(){return new float[4];}
            },work.batch);
        }
        var original=assets.parameter("burning_maul_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        var timeline=new NativeThermiteSourceTimeline(NativeBurningMaulSelection.visibleTimeline(original),71,new NativeThermiteSourceTimeline.Host(){
            public float scalar(int key){if(key==0x8B399753)return mode[0];if(key==0xE729F6E8)return 1;throw new AssertionError("Unclosed input "+Integer.toHexString(key));}
            public float selectDuration(NativeThermiteSourceTimeline.Work work,float selected){return selected;}
            public void start(NativeThermiteSourceTimeline.Work definition,NativeSolarWorkClock.State clock,float elapsed){var work=works.get(definition.index());if(work==null)return;
                var data=definitions.get(definition.index());if(work.source==null){var p=data.getAsJsonArray("particles").get(0).getAsJsonObject();
                    var row=new NativeSolarWork4.ParticleRow(p.get("ordinal").getAsInt(),p.get("source_offset").getAsInt(),p.get("source_location_count").getAsInt(),p.get("pose_definition_offset").getAsInt(),Integer.parseUnsignedInt(p.get("particle").getAsString(),16),-1,HexFormat.of().parseHex(p.get("original24").getAsString()));
                    work.source=new NativeSolarWork4(new NativeSolarWork4.Definition(0x80C3B374,definition.index(),data.get("source_offset").getAsInt(),List.of(row),HexFormat.of().parseHex(data.get("original56").getAsString())),HexFormat.of().parseHex(data.get("runtime40").getAsString()),clock,work.batch.effects(),work.scene);work.clock=clock;
                }else if(work.clock!=clock)throw new AssertionError("Actual scheduler replaced the cached Work clock");
                work.source.callbacks().start08(definition.index(),clock,elapsed);work.source.flagsOriginalSlot58();work.starts.add(now[0]);}
            public void end(NativeThermiteSourceTimeline.Work definition,NativeSolarWorkClock.State clock){var work=works.get(definition.index());if(work!=null&&work.source!=null)work.source.callbacks().end10(definition.index(),clock);}
            public void stop(NativeThermiteSourceTimeline.Work definition,NativeSolarWorkClock.State clock){var work=works.get(definition.index());if(work!=null&&work.source!=null)work.source.callbacks().stop18(definition.index(),clock);}
            public void update(NativeThermiteSourceTimeline.Work definition,NativeSolarWorkClock.State clock,float dt){}public void visibility(NativeThermiteSourceTimeline.Work definition,NativeSolarWorkClock.State clock,boolean visible){}public void completed(){}
        },Set.of(0x80C3B374));
        timeline.start(0);long end=-1;
        for(int frame=0;frame<1560;frame++){
            seconds[0]=(frame+1)/60f;now[0]=NativeSolarGrenadePhaseClock.toSourceTicks(seconds[0]);
            mode[0]=frame<120?1:frame<1080?2:0;fraction[0]=Math.clamp(1-(seconds[0]-2)/16,0,1);
            timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(frame==1080){end=now[0];timeline.stopAll();}
            for(var entry:works.entrySet()){var work=entry.getValue();for(var actual:work.records.advance(work.batch,camera,1f/60,NativeSkillSourceSpaceCompatibility.hostParticleGravitySourceUnitsPerSecondSquared())){
                var state=actual.collected().effect().CPU.sourceState();if(state.descriptor(10)!=0||state.descriptor(16)!=1)throw new AssertionError("Original source is not burst1/rate0");
                int births=actual.groups().stream().mapToInt(g->g.newBirths).sum();work.births+=births;if(end>=0)work.postEndBirths+=births;
                boolean live=actual.groups().stream().anyMatch(g->!g.records.isEmpty());
                if(live&&(actual.collected().effect().flagsAC&1)!=0&&mode[0]==2&&work.clock.clockState==1&&work.clock.remainingTicks>0){
                    String epoch=actual.collected().effect().identity.poolHandle()+"/"+actual.collected().effect().restartClock80;work.epochs.add(epoch);work.minimum=Math.min(work.minimum,fraction[0]);work.lastPacked=now[0];
                    var abi=assets.stage(actual.collected().source().requireSlot(24),"Vertex").abi();int rows=Byte.toUnsignedInt(actual.collected().cpuSource().originalSource()[0x14C]);int[] masks=new int[rows];
                    for(var element:abi.getAsJsonArray("signature")){var row=element.getAsJsonObject();String semantic=row.get("semantic").getAsString(),name=row.get("name").getAsString();if(row.get("output").getAsBoolean()||!semantic.startsWith("TEXCOORD")||!abi.getAsJsonObject("inputs").has(name))continue;int lane=Integer.parseInt(semantic.substring(8));for(char c:abi.getAsJsonObject("inputs").getAsJsonObject(name).get("mask").getAsString().toCharArray())masks[lane]|=1<<"xyzw".indexOf(c);}
                    for(int group=0;group<actual.groups().size();group++)NativeSolarMcParticleGeometry.packGroup(actual,group,masks,null,math);work.packFrames++;
                }
            }if(end>=0&&work.batch.empty())work.emptyAfterEnd=true;}
        }
        boolean broken=args.length>2&&args[2].equals("expect-broken");var report=new JsonObject();
        for(var entry:works.entrySet()){var work=entry.getValue();var row=new JsonObject();row.addProperty("original_timeline_starts",work.starts.size());row.addProperty("actual_births",work.births);row.addProperty("actual_packed_epochs",work.epochs.size());row.addProperty("actual_pack_frames",work.packFrames);row.addProperty("lowest_packed_MC_fraction",work.minimum);row.addProperty("last_pack_source_seconds",NativeSolarWorkClock.ticksToSeconds(work.lastPacked));row.addProperty("after_END_births",work.postEndBirths);row.addProperty("after_END_batch_empty",work.emptyAfterEnd);report.add(entry.getKey().toString(),row);
            if(work.starts.size()<3||work.postEndBirths!=0||!work.emptyAfterEnd)throw new AssertionError("Original schedule/END failure "+entry.getKey());
            if(broken){if(work.epochs.size()!=2||work.births!=1||work.minimum<.6)throw new AssertionError("Original missing-publication-consumer failure not reproduced");}
            else if(work.epochs.size()<3||work.births<3||work.minimum>=.3)throw new AssertionError("Original restart birth/low-value pack missing "+entry.getKey()+" "+row);
        }
        System.out.println((broken?"REPRODUCED_MISSING_REPUBLISH_CONSUMER ":"PASS_ACTUAL_RESTART_CONSUMER ")+report+" actual_Work4=true actual_original_group_clock=true actual_CPU_birth_update_pack=true MC=false GL=false visual=false");
    }
}
