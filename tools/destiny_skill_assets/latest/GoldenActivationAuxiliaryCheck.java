package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Runs production callbacks with independently missing source selectors.
 * Controlled pose publication is a caller fixture, not a render verdict. */
public final class GoldenActivationAuxiliaryCheck {
    private static final NativeSolarWork33.Pose POSE=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
    public static void main(String[] args)throws Exception {
        var root=java.nio.file.Path.of(args[0]);
        net.minecraft.server.packs.resources.ResourceProvider provider=id->{
            var path=root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());
            return java.nio.file.Files.isRegularFile(path)?Optional.of(new net.minecraft.server.packs.resources.Resource(null,()->java.nio.file.Files.newInputStream(path))):Optional.empty();
        };
        var assets=NativeSolarSourceAssets.read(provider);var floats=new NativeSolarFloatMath(java.nio.file.Path.of(args[1]));
        check(assets,new NativeSolarOriginalMath(floats),floats);
    }
    static void check(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,NativeSolarFloatMath floats)throws Exception {
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"hunter_golden_activation_auxiliary");
        flareNearGate(assets);
        assets.installEmitters("hunter_golden_activation_emitters","hunter_golden_activation_geometry");
        ownedParticles(assets,math,floats);
        var screens=new NativeSolarMcScreenFrame(assets,math);
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new Matrix4f().lookAt(0,0,1,0,0,0,0,1,0),
            new Matrix4f().perspective(1.2f,16f/9,.05f,256),new Vec3(0,0,1)),
            new NativeSolarMcSpace(Vec3.ZERO,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK),1280,720);
        var frame=new NativeSolarMcFrameBindings.Frame(camera,new NativeSolarMcFrameBindings.Environment(0,1f/60,1,0,1,
            new float[4],new float[]{0,1,0,0},new float[4],1,new float[16]),Map.of(),Map.of(),Map.of(),Map.of());
        int cases=0,frames=0;
        for(var value:assets.parameter("hunter_golden_activation_auxiliary").getAsJsonArray("works")){
            var row=value.getAsJsonObject();int seq=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);
            int index=row.get("work").getAsInt(),selector=row.get("route").getAsInt(),kind=row.get("kind").getAsInt();
            if(selector!=1&&selector!=2)throw new AssertionError("Unexpected own auxiliary selector");
            // Repeat each source with both end/stop; root publication is
            // independent of the selected chest/hand for every transition.
            for(boolean rootReady:new boolean[]{false,true})for(boolean cancel:new boolean[]{false,true}){
                var ready=new HashSet<Integer>();if(rootReady)ready.add(0);
                long[] sourceTicks={0};
                var host=new NativeSolarWarlockMeleeAuxiliary.Host(){
                    @Override public long sourceNow(){return sourceTicks[0];}
                    @Override public NativeSolarGrenadeFactory.Resources resource(){throw new AssertionError("No GL factory in finite source callback check");}
                    @Override public NativeSolarOriginalMath originalMath(){return math;}
                    @Override public NativeSolarFloatMath math(){return floats;}
                    @Override public int sequence(){return seq;}
                    @Override public int actorId(){return 1;}
                    @Override public List<NativeSolarWork33.Pose> poses(int requested){return ready.contains(requested)?List.of(POSE):List.of();}
                    @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
                    @Override public NativeSolarMcSpace space(){return new NativeSolarMcSpace(Vec3.ZERO,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);}
                    @Override public float[] cameraPoint(){return POSE.positionScale();}
                    @Override public int ownerViewClass(){return 0;}
                    @Override public int ownerViewMask(){return 255;}
                    @Override public int sourceWrapper(){throw new AssertionError("A wrapper cannot replace selected resource");}
                };
                var auxiliary=new NativeSolarWarlockMeleeAuxiliary(host);
                var original=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original_work").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
                var clock=new NativeSolarWorkClock.State(original.getFloat(0x14));clock.remainingTicks=NativeSolarGrenadePhaseClock.toSourceTicks(clock.selectedDuration);
                var callback=auxiliary.create(new NativeThermiteSourceTimeline.Work(index,kind,List.of(),row),clock);
                callback.start08(index,clock,0);
                if(!auxiliary.released()||visible(auxiliary)!=0)throw new AssertionError("Root publication admitted missing actual selector "+index);
                ready.add(selector);sourceTicks[0]+=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);tick(callback,index,clock);frames+=visible(auxiliary);
                if(auxiliary.released()||visible(auxiliary)!=1)throw new AssertionError("Ready own selector stayed blocked by unrelated root "+index);
                if(kind==33&&!rootReady&&!cancel)sourceViewGate(auxiliary.lights().getFirst(),floats,row);
                ready.remove(selector);sourceTicks[0]+=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);tick(callback,index,clock);
                // Work23 queues allocated inputs. Its collector resolves the pose and rejects missing samples.
                var missingView=new NativeSolarMcScreenFrame.View(List.of(),frame,1,new float[3],auxiliary.screens(),1);
                if(!screens.collect(List.of(missingView)).effects().isEmpty()||!auxiliary.lights().isEmpty()||!auxiliary.flares().isEmpty())
                    throw new AssertionError("Missing next-frame source pose retained visible allocation "+index);
                ready.add(selector);sourceTicks[0]+=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);tick(callback,index,clock);frames+=visible(auxiliary);
                if(visible(auxiliary)!=1)throw new AssertionError("Republished own selector failed to resume "+index);
                if(cancel)callback.stop18(index,clock);else callback.end10(index,clock);
                if(!auxiliary.released()||visible(auxiliary)!=0)throw new AssertionError("Source end/stop leaked allocation "+index);
                var references=NativeSolarWarlockMeleeAuxiliary.class.getDeclaredField("references");references.setAccessible(true);
                if(((NativeSolarWork23.OwnerReferences)references.get(auxiliary)).originalCount()!=0)throw new AssertionError("Source owner references leaked "+index);
                // A never-ready Work ending before the pose appears must
                // never create its effect on a later callback.
                ready.remove(selector);callback.start08(index,clock,0);callback.stop18(index,clock);
                ready.add(selector);sourceTicks[0]+=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);tick(callback,index,clock);
                if(!auxiliary.released()||visible(auxiliary)!=0)throw new AssertionError("Ended pending Work was resurrected "+index);
                cases++;
            }
        }
        if(cases!=40||frames!=80)throw new AssertionError("Own Golden auxiliary inventory changed");
        System.out.println("GOLDEN_ACTIVATION_AUXILIARY_PASS source_works=10 cases="+cases+" actual_frame_samples="+frames+" independent_selectors=1,2 missing_ready_missing=true root_independent=true end_stop_released=true pending_not_resurrected=true GL=false client=false visual=false");
    }
    private static int visible(NativeSolarWarlockMeleeAuxiliary auxiliary){return auxiliary.lights().size()+auxiliary.screens().size()+auxiliary.flares().size();}
    private static void ownedParticles(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,NativeSolarFloatMath floats)throws Exception {
        NativeHunterGoldenActivationPresentation.loadSource(assets);int cycles=0,births=0,gpu=0;
        var expected=Map.ofEntries(Map.entry(3,"80C38BC5"),Map.entry(5,"80C38BDC"),Map.entry(7,"80C38BDE"),Map.entry(27,"80C38C29"),Map.entry(34,"80C347FB"),Map.entry(37,"80C34809"),Map.entry(2,"80C38BBF"),Map.entry(10,"80C38BE2"),Map.entry(13,"80C38BEA"),Map.entry(14,"80C38BFA"),Map.entry(15,"80C38C02"),Map.entry(16,"80C38C08"),Map.entry(17,"80C38C12"),Map.entry(18,"80C38C1A"),Map.entry(19,"80C38C21"));
        for(var value:assets.parameter("hunter_golden_activation_emitters").getAsJsonArray("works")){
            var emitter=value.getAsJsonObject();int index=emitter.get("work_index").getAsInt();if(!expected.containsKey(index))continue;
            int sequence=Integer.parseUnsignedInt(emitter.get("sequence").getAsString(),16);
            var particle=emitter.getAsJsonArray("particles").get(0).getAsJsonObject();
            String tag=expected.get(index);var selectors=new LinkedHashSet<Integer>();for(var selector:particle.getAsJsonArray("selectors"))selectors.add(selector.getAsInt());
            var required=switch(index){case 2,3,10,17->Set.of(2,3);case 5,7->Set.of(2);case 27->Set.of(4,5,3);case 34,37->Set.of(1);default->Set.of(2,1);};
            if(!particle.get("particle").getAsString().equals(tag)||!required.equals(selectors)||particle.get("dynamic_index").getAsInt()!=-1)throw new AssertionError("Own Golden selector/source changed "+index);
            var definition=assets.particle(tag);var cpu=assets.cpu(definition.requireSlot(0));
            if(!NativeBladeBarrageFlightInputs.requiredCpuChannels(cpu).isEmpty()||cpu.originalSource()[0x154]!=(index==34?1:index==2?2:0))throw new AssertionError("Golden own particle gained an unknown input/geometry consumer "+index);
            for(String stage:List.of("Vertex","Pixel"))assets.stage(definition.requireSlot(24),stage);
            if(index==27)for(int slot:new int[]{8,12,20})assets.stage(definition.requireSlot(slot),"Compute");
            if(index==34){var model=assets.parameter("hunter_golden_activation_geometry").getAsJsonObject("particle_models").get(tag).getAsString();if(!model.equals("80D8A366")||assets.model(model).getAsJsonArray("meshes").get(0).getAsJsonObject().getAsJsonArray("parts").get(0).getAsJsonObject().get("index_count").getAsInt()!=2880||assets.modelBufferStride("80D8A362")!=32)throw new AssertionError("Original Work34 model transport missing");}
            for(int ownerView:(index==3||index==5?new int[]{0,1}:new int[]{1}))for(boolean cancel:new boolean[]{false,true}){
                long[] now={0};var inputs=new NativeSolarMcParticleScene.Inputs(){
                    @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot channels,float dt){float t=NativeSolarWorkClock.ticksToSeconds(now[0]);return new NativeSolarParticleCpu.Inputs(Map.of(0,t,1,t),Map.of(),Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),floats);}
                    @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses){return new NativeSolarSourceInputs.Bounds(0,0,0,3);}
                    @Override public NativeSolarSourceInputs.View camera(){return new NativeSolarSourceInputs.View(8,9,10,1);}
                    @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->floats.squareRoot(x*x+y*y+z*z);}
                    @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
                    @Override public int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node ignored){return 0;}
                    @Override public int ownerViewClass(){return ownerView;}
                    @Override public int ownerViewMask(){return 255;}
                    @Override public boolean forceVisible(int flags,int mask){return(flags&mask&0x78)!=0;}
                };
                Object identity=new Object();var host=new NativeSolarWarlockMeleeParticleScene.Host(){
                    @Override public Object identity(){return identity;}
                    @Override public int scope(){return 0;}
                    @Override public int sequence(){return sequence;}
                    @Override public int actorId(){return 1;}
                    @Override public long sourceNow(){return now[0];}
                    @Override public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}
                    @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
                    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String source){if(!selectors.contains(selector)||!source.equals(tag))throw new AssertionError("Foreign pose/source request");return List.of(POSE);}
                    @Override public float[] motion(){return new float[4];}
                };
                var batch=new NativeSolarWarlockMeleeParticleScene.Batch(assets,()->73,new NativeSolarGrenadeOwner.Identity(1,71));
                var scene=new NativeSolarWarlockMeleeParticleScene(host,batch);byte[] original=HexFormat.of().parseHex(emitter.get("original56").getAsString());var raw=ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN);
                var clock=new NativeSolarWorkClock.State(0);clock.started(NativeSolarWorkClock.startParticle(new NativeSolarWorkClock.SourceDefinition(4,raw.getInt(8),raw.getFloat(12),raw.getFloat(16),raw.getFloat(20),raw.getFloat(24)),new NativeSolarWorkClock.SharedRandom(73),0,0));
                var declared=assets.particleWorkDefinition(sequence,index);
                if(declared.sequence()!=sequence||declared.workIndex()!=index)throw new AssertionError("Foreign Work in finite fixture");
                var work=new NativeSolarWork4(declared,assets.particleWorkInitialState(sequence,index),clock,batch.effects(),scene);
                work.callbacks().start08(index,clock,0);work.flagsOriginalSlot58();var collected=batch.collect(1f/60);
                if(collected.size()!=1||!collected.getFirst().source().tag().equals(tag))throw new AssertionError("Actual Work4 allocator failed own declaration "+index);
                var effect=collected.getFirst().effect();
                if(index==3||index==5){
                    if(effect.definitionFlags44!=0x10004||(effect.flagsAC&0x100000)!=0||!collected.getFirst().visible())
                        throw new AssertionError("Own Golden Work3/5 actual owner-view creation gate differs");
                    if(!cancel)System.out.println("GOLDEN_NEW_PARTICLE_VIEW_GATE sequence="+Integer.toHexString(sequence)+" work="+index+" ownerViewClass="+ownerView+" source_CPU_flags44="+Integer.toHexString(effect.definitionFlags44)+" actual_creation_flags="+Integer.toHexString(effect.flagsAC)+" visible="+collected.getFirst().visible()+" colour_submission_not_executed=true");
                }
                batch.consumeInitialBirth(effect);now[0]=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
                if(cancel)work.callbacks().stop18(index,clock);else work.callbacks().end10(index,clock);
                if((effect.flagsAC&1)!=0||cancel&&(effect.flagsAC&0x40)==0)throw new AssertionError("Original Golden end/stop emission flags failed "+index);
                if(effect.restartClock80!=now[0]+effect.remainingClock78)throw new AssertionError("Original Golden tail deadline changed "+index);
                // Mirror the last interval consumed by NativeSolarMcParticleRecords.advance before retirement.
                batch.consumeEmissionSeconds(effect,1f/60);
                batch.expireStoppedTails(effect.restartClock80);if(!batch.empty())throw new AssertionError("Original tail deadline did not release own Golden Work "+index);cycles++;
            }
            var sampled=SolarSuperParticleBirthCheck.sample(assets,math,floats,tag,new SolarSuperParticleBirthCheck.Inventory("hunter_golden_activation_emitters",emitter,particle),2);
            if(sampled!=(index!=27?SolarSuperParticleBirthCheck.Birth.CPU:SolarSuperParticleBirthCheck.Birth.GPU))throw new AssertionError("Original Golden CPU/GPU birth choice changed "+index);if(sampled==SolarSuperParticleBirthCheck.Birth.CPU)births++;else gpu++;
        }
        if(cycles!=68||births!=28||gpu!=2)throw new AssertionError("Two-variant Golden owned particle inventory changed");
        System.out.println("GOLDEN_ACTIVATION_OWN_PARTICLES_PASS variants=2 owned_works=15 actual_Work4_allocator_lifecycle_cycles="+cycles+" actual_CPU_birth_geometry_pack_samples="+births+" GPU_emitter_metadata_only="+gpu+" GPU_output_executed=false geometry1_original_model=80D8A366 geometry2_original=80C38BBF named_channels=0 new_textures=0 new_models=0 GL=false client=false visual=false");
    }
    private static void flareNearGate(NativeSolarSourceAssets assets)throws Exception{
        var row=assets.parameter("80C3C506").getAsJsonObject("arrays").getAsJsonObject("defaults").getAsJsonArray("values").get(4).getAsJsonArray();
        float a=row.get(0).getAsFloat(),b=row.get(1).getAsFloat(),c=row.get(2).getAsFloat(),d=row.get(3).getAsFloat();
        if(a!=5||b!=10||c!=20||d!=40)throw new AssertionError("Original Golden flare range changed");
        float fourBlocks=4*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
        for(float distance:new float[]{0,fourBlocks,5,7.5f,10,20,30,40,41}){
            float weight=NativeSolarWork39Placement.rangeWeight(distance,a,b,c,d);
            if((distance<=5||distance>=40)&&weight!=0)throw new AssertionError("Original flare range gate was bypassed");
            System.out.println("GOLDEN_ORIGINAL_FLARE_RANGE main=80C3C506 near_start="+a+" near_end="+b+" far_start="+c+" far_end="+d+" controlled_source_distance="+distance+" actual_production_range_weight="+weight+" R38_source_camera_points_recorded=false MC_run=false");
        }
        if(NativeSolarWork39.visibilityByte(1)!=0||NativeSolarWork39.visibilityByte(0)!=1)throw new AssertionError("Original visible-byte complement changed");
        System.out.println("GOLDEN_ORIGINAL_FLARE_VISIBILITY source_visible1_becomes_visibility54=0 zero_allows_render_gate=true query0_is_not_colour_proof=true");
    }
    private static void sourceViewGate(NativeSolarMcLightFrame.Input actual,NativeSolarFloatMath floats,JsonObject row){
        int flags=Byte.toUnsignedInt(actual.source().originalWork()[0x50]);if(flags!=2)throw new AssertionError("Golden Work8 original view flags changed");
        var actors=new NativeSolarActorState.Registry();actors.publish(1,2,0,-1,0,null);
        for(boolean firstPerson:new boolean[]{false,true}){
            int[] routeReads={0};var sampled=NativeSolarLightView.sample(actual.state(),actors,1,new NativeSolarLightView.Viewer(1,firstPerson?0:1,POSE.positionScale()),
                (selector,mode)->{routeReads[0]++;return new NativeSolarLightView.RoutedPose(1,0,POSE);},floats);
            boolean suppressed=(sampled.flags()&1)!=0;
            if(suppressed!=firstPerson||routeReads[0]!=(firstPerson?0:1))throw new AssertionError("Actual original view gate was bypassed");
            System.out.println("GOLDEN_ORIGINAL_LIGHT_VIEW_GATE sequence="+row.get("sequence").getAsString()+" work=8 source50="+flags+" first_person="+firstPerson+" required_mask="+(firstPerson?1:2)+" output_suppressed="+suppressed+" route_reads="+routeReads[0]+" production_reader=true GL=false");
        }
    }
    private static void tick(NativeSolarSequenceOwner.Callbacks callback,int index,NativeSolarWorkClock.State clock){clock.remainingTicks=Math.max(0,clock.remainingTicks-NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));callback.tick30(index,clock,1f/60);}
    private GoldenActivationAuxiliaryCheck(){}
}
