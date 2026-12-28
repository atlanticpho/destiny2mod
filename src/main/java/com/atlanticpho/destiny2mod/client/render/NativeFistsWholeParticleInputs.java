package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;

/** Allocation-local source bounds/descriptor inputs for all Fists sequences.
 * Named355 is computed from this effect's actual selected location array and
 * actual render camera, never stored in a global object/material channel map.
 * Other named values and scene references must come from the owning actor. */
final class NativeFistsWholeParticleInputs implements NativeSolarMcParticleScene.Inputs {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    interface Host {
        NativeSolarMcSpace space();
        NativeSolarFloatMath math();
        /** Transfers a fresh, writable map to this CPU invocation. */
        Map<String,Float> actualNamedInputs(NativeSolarSourceAssets.Cpu actualCpu);
        Map<Integer,float[]> actualSceneVectors(NativeSolarSourceAssets.Cpu actualCpu);
        int ownerViewClass();
        int ownerViewMask();
        boolean forceVisible(int value,int mask);
    }
    private final Host host;
    private final NativeSolarSourceInputs.OriginalLength length;
    NativeFistsWholeParticleInputs(Host actualHost){host=Objects.requireNonNull(actualHost);length=(x,y,z)->sourceLength(host.math(),x,y,z);}
    public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){throw new IllegalStateException("Actual per-allocation bounds/flags required for Fists CPU inputs");}
    public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt,NativeSolarSourceInputs.Bounds actualBounds,int actualFlags){
        Objects.requireNonNull(actualBounds);Objects.requireNonNull(channels);
        var names=host.actualNamedInputs(cpu);
        for(var row:channels.rows())names.put(HEX.toHexDigits(row.name()),Float.intBitsToFloat(row.value().xBits()));
        var keys=cpu.channelKeys();
        for(String key:keys)if(key.equalsIgnoreCase("3557489A")){
            var actual=NativeFistsNamedSemanticInputs.systemCameraDistance(cpu.distanceProgram(),actualBounds,camera(),actualFlags,length);
            names.put(key,actual.sourceDistance().scaledSurfaceDistance());
        }
        for(String key:keys)if(!names.containsKey(key))throw new IllegalStateException("Original Fists actor named input is not bound: "+key);
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return new NativeSolarParticleCpu.Inputs(NativeFistsSourceHostScalars.mcWorld(partial).scalars(),names,Objects.requireNonNull(host.actualSceneVectors(cpu)),host.math());
    }
    public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){throw new IllegalStateException("Full actual CPU-selector location arrays required, not only a birth-span list");}
    public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound actual){return NativeFistsSourceBounds.current(cpu,actual,host.math());}
    public NativeSolarSourceInputs.View camera(){var p=host.space().positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
    public NativeSolarSourceInputs.OriginalLength originalLength(){return length;}
    public float initialSceneScalar(NativeSolarSourceInputs.Bounds actualBounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
    public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node owner){return NativeFistsSourceBounds.creationFlags(cpu);}
    public int ownerViewClass(){return host.ownerViewClass();}
    public int ownerViewMask(){return host.ownerViewMask();}
    public boolean forceVisible(int value,int mask){return host.forceVisible(value,mask);}
    /** Current190C980 operation order, including native RSQRTPS estimate and
     * original NaN/+Infinity branches. This is not SQRTSS and not FMA. */
    static float sourceLength(NativeSolarFloatMath math,float x,float y,float z){
        float square=y*y+x*x;square+=z*z;
        float estimate=math.reciprocalSqrtEstimate(square);
        float halfSquare=.5f*square;
        float correction=estimate*estimate;correction*=halfSquare;
        float refined=.5f-correction;refined*=estimate;refined+=estimate;
        if(Float.isNaN(refined))refined=estimate;
        return refined==Float.POSITIVE_INFINITY?0f:refined*square;
    }
}
