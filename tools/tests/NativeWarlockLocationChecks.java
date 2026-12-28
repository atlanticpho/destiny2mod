package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Executes the seven real emitter programs against distinct endpoint/hand/root
 * fixtures. In particular the beam's physical slot 3 is a program output, not
 * a fourth Work4 route. No renderer or user visual acceptance is inferred. */
public final class NativeWarlockLocationChecks {
    public static void main(String[] args)throws Exception{
        var root=Path.of(args[0]);
        ResourceProvider provider=id->{var path=root.resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);
        var math=new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath());
        Map<String,Float> named=new HashMap<>(Map.of("3F0AA68D",.8f,"5033FF29",.7f,"78401F5E",.3f,
                "DC44E70B",1f,"38A800CB",30f,"8B399753",2f,"A6FAFA1A",1f,"AA44923D",0f,"4CB26149",0f));
        named.put("BF8A2A4B",0f);named.put("B0E7CFA3",0f);
        var inputs=new NativeSolarParticleCpu.Inputs(Map.of(0,1f),named,Map.of(135,new float[]{0,0,0,0}),math);
        int checked=0,derived=0;
        for(String tag:List.of("80D82D41","80D82D43","80D82D46","80C3AF96","80C3AF9D","80C3AFA1","80C3AFF5",
                "80C3610D","80C36113","80C3611D","80C36121","80C36162","80C3616C","80C3616E","80C36173",
                "80C34DB6","80C3AFA5","80C3AFAA","80C3AFAF","80C3AFB2","80C3AFB5","80C3AFB8","80C3AFBF",
                "80C3AFCE","80C3AFE4","80C3AFF2","80C34D7C","80C34D90","80C34D97","80C34DA1","80C34DA7","80C34DAB")){
            var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));
            var rows=new ArrayList<List<NativeSolarWork33.Pose>>();
            for(int i=0;i<cpu.locations().initialCount();i++)rows.add(List.of(
                    new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{20-i*8,4+i,7,1})));
            var bound=new NativeSolarParticleLocations.Bound(cpu.locations(),rows);
            var banks=new HashMap<Integer,float[]>();for(int i=0;i<32;i++)banks.put(5*64+i,new float[4]);
            var state=cpu.newState(17,banks,bound.initialTransforms());
            boolean hasDerived=NativeFistsSourceBounds.usesDerivedEndpoints(bound.source());
            if(hasDerived&&NativeFistsSourceBounds.hasDerivedEndpoints(bound.source(),state))throw new AssertionError("Unproduced derived pose fabricated");
            var initial=hasDerived?new NativeSolarSourceInputs.Bounds(0,0,0,0):NativeFistsSourceBounds.current(cpu,bound,math);
            var runtime=new NativeSolarOwnedParticleRuntime(tag,cpu,state,0);
            runtime.initialize(inputs);
            if(tag.equals("80C3AFA5"))System.out.println("AFF7 W6 original emission: burst="+state.descriptor(16)
                    +" rate="+state.descriptor(10)+" capacity="+state.descriptor(17)+" flags="+Integer.toHexString(cpu.flags()));
            if(tag.equals("80C3AFA5")){
                var effect=new NativeSolarWork4.Effect(new NativeSolarWork4.Weak(1,1),0x80C3AFA5,runtime,
                        NativeSolarWork4.Weak.invalid(),1,1,0,1,cpu.flags(),0,100,1);
                var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarWarlockMeleeParticleScene$Batch$Entry");
                var constructor=type.getDeclaredConstructors()[0];constructor.setAccessible(true);
                var entry=constructor.newInstance(null,null,new int[0],tag,effect,particle,cpu,bound,initial);
                var begin=type.getDeclaredMethod("beginEmission",long.class);begin.setAccessible(true);
                var end=type.getDeclaredMethod("endEmission",long.class);end.setAccessible(true);
                var elapsed=type.getDeclaredMethod("emissionTime",long.class);elapsed.setAccessible(true);
                var stop=type.getDeclaredMethod("observeStop");stop.setAccessible(true);
                long second=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1);
                begin.invoke(entry,0L);
                if((long)elapsed.invoke(entry,second/4)!=second/4)throw new AssertionError("Late first draw lost the active prefix");
                effect.flagsAC=0;effect.restartClock80=second+effect.remainingClock78;
                stop.invoke(entry);stop.invoke(entry);
                if((long)elapsed.invoke(entry,second*2)!=second)throw new AssertionError("END lost or repeated the final active interval");
                effect.flagsAC=1;begin.invoke(entry,second*3);end.invoke(entry,second*4);
                if((long)elapsed.invoke(entry,second*5)!=second*2)throw new AssertionError("Work restart included its inactive gap");
            }
            runtime.prepareEmitterFrame(new NativeSolarOwnedParticleRuntime.CpuFrame(true,false,1f/60,1,initial,
                    new NativeSolarSourceInputs.View(0,0,10,1),NativeFistsSourceBounds.creationFlags(cpu)|1,
                    (x,y,z)->math.squareRoot(x*x+y*y+z*z),0,false,true,1,List.of(),inputs));
            if(tag.equals("80C3611D")||tag.equals("80C36121")||tag.equals("80C3610D")){
                float alpha=state.originalRow(5,2)[3];
                if(alpha!=.25f)throw new AssertionError("Unbound body alpha is not its authored quarter value: "+tag+"="+alpha);
                var changed=new HashMap<>(named);changed.put("AA44923D",1f);
                NativeSolarParticleCpu.stage(state,1,new NativeSolarParticleCpu.Inputs(Map.of(0,1f),changed,Map.of(135,new float[4]),math));
                if(state.originalRow(5,2)[3]!=1)throw new AssertionError("Discharge parent did not raise source alpha to one");
            }
            if(!NativeFistsSourceBounds.hasDerivedEndpoints(bound.source(),state))throw new AssertionError("Real stage did not produce endpoints: "+tag);
            var current=NativeFistsSourceBounds.current(cpu,bound,state,math);
            if(!Float.isFinite(current.radius()))throw new AssertionError("Invalid actual bound");
            if(hasDerived){
                derived++;
                var actual=state.originalTransform(3).position();
                if(Math.abs(actual[0]-12.1f)>1e-5||Math.abs(actual[1]-5.05f)>1e-5||Math.abs(actual[2]-6.95f)>1e-5)
                    throw new AssertionError("Original derived hand offset lost: "+Arrays.toString(actual));
                if(current.radius()<=0)throw new AssertionError("Beam bound did not include both distinct physical endpoints");
            }
            checked++;
        }
        if(derived!=2)throw new AssertionError("Wrong derived-location coverage");
        var surfaceParticles=new LinkedHashSet<String>();
        for(var work:assets.parameter("arc_warlock_surface_emitters").getAsJsonArray("works"))
            for(var particle:work.getAsJsonObject().getAsJsonArray("particles"))
                surfaceParticles.add(particle.getAsJsonObject().get("particle").getAsString());
        for(var sequence:assets.parameter("arc_warlock_surface_dynamic").getAsJsonArray("sequences"))
            for(var slot:sequence.getAsJsonObject().getAsJsonArray("entries"))
                for(var candidate:slot.getAsJsonObject().getAsJsonArray("candidates"))
                    surfaceParticles.add(candidate.getAsJsonObject().get("particle").getAsString());
        surfaceParticles.remove("FFFFFFFF");
        var surfaceNames=new HashMap<>(named);surfaceNames.put("A7A7FE43",0f);surfaceNames.put("369E2D86",0f);
        var surfaceInputs=new NativeSolarParticleCpu.Inputs(Map.of(0,1f,1,1f),surfaceNames,Map.of(135,new float[4]),math);
        for(String tag:surfaceParticles){
            var cpu=assets.cpu(assets.particle(tag).requireSlot(0));
            var rows=new ArrayList<List<NativeSolarWork33.Pose>>();
            for(int i=0;i<cpu.locations().initialCount();i++)rows.add(List.of(new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{i,2,3,1})));
            var bound=new NativeSolarParticleLocations.Bound(cpu.locations(),rows);
            var banks=new HashMap<Integer,float[]>();for(int i=0;i<32;i++)banks.put(5*64+i,new float[4]);
            var state=cpu.newState(31,banks,bound.initialTransforms());
            var initial=NativeFistsSourceBounds.current(cpu,bound,math);
            var runtime=new NativeSolarOwnedParticleRuntime(tag,cpu,state,0);runtime.initialize(surfaceInputs);
            runtime.prepareEmitterFrame(new NativeSolarOwnedParticleRuntime.CpuFrame(true,false,1f/60,1,initial,
                    new NativeSolarSourceInputs.View(0,0,10,1),NativeFistsSourceBounds.creationFlags(cpu)|1,
                    (x,y,z)->math.squareRoot(x*x+y*y+z*z),0,false,true,1,List.of(),surfaceInputs));
            if(!Float.isFinite(NativeFistsSourceBounds.current(cpu,bound,state,math).radius()))throw new AssertionError("Invalid surface bound "+tag);
        }
        System.out.println("PASS: "+surfaceParticles.size()+" surface emitter programs including all authored dynamic candidates");
        System.out.println("PASS: "+checked+" beam/body and "+surfaceParticles.size()+" surface emitter programs; 2 derived beam endpoints; full physical bounds");
    }
}
