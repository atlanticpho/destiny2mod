package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Actual Work4 callbacks and actual shared MC Batch over shipped source rows.
 * Explicit poses/camera are test inputs; this checks lifecycle and retirement,
 * not pixels, water deformation, source group scheduling or user acceptance. */
public final class NativeFistsParticleRepeatChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static final class Host implements NativeSolarWarlockMeleeParticleScene.Host,NativeSolarMcParticleScene.Inputs {
        final JsonObject emitter;
        final NativeSolarFloatMath math;
        final NativeSolarObjectChannels.Snapshot channels=NativeSolarObjectChannels.writeOriginal(List.of());
        long now=NativeSolarGrenadePhaseClock.toSourceTicks(100f);
        Host(JsonObject emitter,NativeSolarFloatMath math){this.emitter=emitter;this.math=math;}
        @Override public Object identity(){return this;}
        @Override public int scope(){return 4;}
        @Override public int sequence(){return hex(emitter.get("sequence").getAsString());}
        @Override public int actorId(){return 19;}
        @Override public long sourceNow(){return now;}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return this;}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return channels;}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
            return List.of(new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1}));
        }
        @Override public float[] motion(){return new float[4];}
        @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot snapshot,float delta){
            return new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),math);
        }
        @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses){
            check(!poses.isEmpty(),"Actual source selector had no explicit fixture pose");return new NativeSolarSourceInputs.Bounds(0,0,0,1);
        }
        @Override public NativeSolarSourceInputs.View camera(){return new NativeSolarSourceInputs.View(0,0,10,1);}
        @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->math.squareRoot((x*x+y*y)+z*z);}
        @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds actual){return 0;}
        @Override public int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node owner){return 0;}
        @Override public int ownerViewClass(){return 0;}
        @Override public int ownerViewMask(){return 255;}
        @Override public boolean forceVisible(int viewClass,int viewMask){return false;}
    }
    private static JsonObject emitter(NativeSolarSourceAssets assets,String sequence,int work)throws java.io.IOException {
        for(var raw:assets.parameter("arc_fists_all_action_emitters").getAsJsonArray("works")){
            var row=raw.getAsJsonObject();
            if(row.get("sequence").getAsString().equals(sequence)&&row.get("work_index").getAsInt()==work)return row;
        }
        throw new AssertionError("Actual source emitter absent: "+sequence+":"+work);
    }
    private static void exercise(NativeSolarSourceAssets assets,NativeSolarFloatMath math,String sequence,int work,int expectedCategory)throws java.io.IOException {
        var source=emitter(assets,sequence,work);var host=new Host(source,math);
        var batch=new NativeSolarWarlockMeleeParticleScene.Batch(assets,()->17,new NativeSolarGrenadeOwner.Identity(19,work+1));
        var scene=new NativeSolarWarlockMeleeParticleScene(host,batch);
        check(source.getAsJsonArray("particles").size()==1,"Focused original Work should contain one source particle");
        byte[] original56=HexFormat.of().parseHex(source.get("original56").getAsString());
        var raw=ByteBuffer.wrap(original56).order(ByteOrder.LITTLE_ENDIAN);
        var definition=new NativeSolarWorkClock.SourceDefinition(Byte.toUnsignedInt(raw.get(28)),raw.getInt(8),
            raw.getFloat(12),raw.getFloat(16),raw.getFloat(20),raw.getFloat(24));
        check(definition.kind()==4,"Actual emitter is not original Work4");
        var clock=new NativeSolarWorkClock.State(0);
        clock.started(NativeSolarWorkClock.start(definition,new NativeSolarWorkClock.SharedRandom(17),0,0,duration->duration));
        assets.registerParticleWork(source);
        var installed=batch.sourceDefinition(host.sequence(),work);
        check(installed.sequence()==host.sequence()&&installed.workIndex()==work,"Allocator crossed the actual source Work");
        var actual=batch.createWork(installed,clock,scene);
        var callbacks=actual.callbacks();callbacks.start08(work,clock,0);
        var first=actual.originalEffects().getFirst();
        var collected=batch.collect(0);
        check(collected.size()==1&&collected.getFirst().effect()==first,"Actual Batch did not collect the source allocation");
        byte[] cpu=collected.getFirst().cpuSource().originalSource();
        check(Byte.toUnsignedInt(cpu[0x14E])==expectedCategory,"Fixture selected another original particle category");
        long tail=NativeSolarGrenadePhaseClock.toSourceTicks(ByteBuffer.wrap(cpu).order(ByteOrder.LITTLE_ENDIAN).getFloat(0x128));
        check(tail>0&&first.remainingClock78==tail,"Actual CPU128 tail was substituted");
        batch.consumeInitialBirth(first);host.now+=NativeSolarGrenadePhaseClock.toSourceTicks(.25f);
        callbacks.end10(work,clock);batch.stopMcWork(host,work);
        long firstDeadline=host.now+tail;
        check(first.restartClock80==firstDeadline&&(first.flagsAC&1)==0,"END did not retain its original stop deadline");
        batch.expireStoppedTails(firstDeadline-1);
        check(actual.originalEffects().size()==1&&!batch.empty(),"MC world receiver lost its original tail before deadline");
        // A real START while that allocation is retained must restart the same
        // original weak chain and rearm its initial source publication.
        host.now++;callbacks.start08(work,clock,0);
        check(actual.originalEffects().getFirst()==first&&batch.collect(0).size()==1,"Repeated START allocated another retained chain");
        check((first.flagsAC&1)!=0&&first.restartClock80==host.now&&batch.initialBirthPending(first),"Repeated START failed to republish its actual source birth");
        callbacks.end10(work,clock);batch.stopMcWork(host,work);
        long restartedDeadline=host.now+tail;
        batch.expireStoppedTails(restartedDeadline+1);
        check(!batch.empty()&&actual.originalEffects().getFirst()==first,"Uncollected first birth was retired after a short Work ended");
        check(batch.collect(0).getFirst().effect()==first,"Retained initial birth was not collectible");
        batch.consumeInitialBirth(first);
        check(Math.abs(batch.consumeEmissionSeconds(first,0)-.25f)<1e-6,"Pending active emission interval was lost across retained START");
        check(batch.consumeEmissionSeconds(first,0)==0,"Consumed active interval repeated during the stopped tail");
        batch.expireStoppedTails(restartedDeadline+1);
        check(batch.empty()&&actual.originalEffects().isEmpty(),"Consumed stopped source tail was not retired at its actual deadline");
        host.now=restartedDeadline+2;callbacks.start08(work,clock,0);
        var afterDrain=actual.originalEffects().getFirst();
        check(afterDrain!=first&&!afterDrain.identity.equals(first.identity),"START reused an already-retired MC identity");
        // STOP is a distinct original contract: its bit6 forbids reuse even
        // while the preceding allocation's CPU tail remains in this Batch.
        callbacks.stop18(work,clock);batch.stopMcWork(host,work);
        check((afterDrain.flagsAC&0x40)!=0,"STOP failed to mark the original retained head");
        host.now++;callbacks.start08(work,clock,0);
        check(actual.originalEffects().getFirst()!=afterDrain&&batch.collect(0).size()==2,"START after STOP reused a forbidden chain or discarded its live tail");
        batch.clearMcWorld();check(batch.empty()&&actual.originalEffects().isEmpty(),"World cleanup retained an actual source allocation");
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=2)throw new IllegalArgumentException("Actual assets directory and existing source math DLL required");
        Path root=Path.of(args[0]);
        ResourceProvider provider=location->{Path path=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);var math=new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath());
        exercise(assets,math,"80C3D844",2,15);
        exercise(assets,math,"80C3D844",5,17);
        exercise(assets,math,"80C3B9B0",23,17);
        System.out.println("PASS NativeFistsParticleRepeatChecks: "+checks+" checks; actual Work4/Batch, original category15/17 tail, retained START, initial birth, STOP and drain; visual_acceptance=false");
    }
}
