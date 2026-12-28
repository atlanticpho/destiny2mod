package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.Map;
import java.util.HashMap;

/** Frozen AD20 parameter buffers consumed by18EF7F0 and1EED53; unregistered. */
final class NativeSolarWork39Parameters {
    private static final String[] TAGS = {"80A5AD1C", "80C3A160", "80C3A161", "80C3A162"};
    static String[] defaultTags() { return TAGS.clone(); }
    private final NativeSolarSourceTfx.Parameter[] sources;
    private final NativeSolarWork39Pass.ScopeInput[][] scopes;
    NativeSolarWork39Parameters(NativeSolarSourceAssets assets,java.util.List<String> tags)throws IOException {
        // An AD20 without elements still runs its main and auxiliary passes.
        if(tags.isEmpty())throw new IllegalArgumentException("Actual main source parameters required");
        sources=new NativeSolarSourceTfx.Parameter[tags.size()];
        scopes=new NativeSolarWork39Pass.ScopeInput[tags.size()][];
        for(int i=0;i<tags.size();i++){
            sources[i]=NativeSolarSourceTfx.Parameter.prepare(assets.parameter(tags.get(i)));
            var keys=new java.util.LinkedHashSet<String>();
            sources[i].program().collectInputs(keys);
            scopes[i]=NativeSolarWork39Pass.scopeInputs(keys);
        }
    }
    /**18EF7F0 binds this frame's19107B0 snapshot and clears scope69 before writing progress54. */
    float[] main(NativeSolarWork39Frame.Data frame, Map<String, float[]> originalProviders,
                 NativeSolarSourceTfx.OriginalMath math) {
        return bind(0, providers(frame, originalProviders,0), math);
    }

    /** Source row order is AD1D, AD1E, AD1F; no omitted or coalesced flare elements. */
    float[][] elements(NativeSolarWork39Frame.Data frame, Map<String, float[]> originalProviders,
                       NativeSolarSourceTfx.OriginalMath math) {
        float[][] rows=new float[sources.length-1][];
        for(int i=0;i<rows.length;i++)
            rows[i]=bind(i+1,providers(frame,originalProviders,i+1),math);
        return rows;
    }

    private Map<String,float[]> providers(NativeSolarWork39Frame.Data frame,
                                                  Map<String,float[]> scene,int index) {
        var actualParameter=sources[index];
        var result = new HashMap<String,float[]>();
        // Opcode92 runs only for object-channel inputs in this actual program.
        // A different flare's main or element inputs are not this consumer's.
        for(var input:actualParameter.channels()) {
            String key=input.providerKey();var channels=frame.originalObjectChannels();
            var value=channels==null?com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(0):channels.originalOp92(input.hash());
            result.put(key,new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())});
        }
        for(var input:scopes[index])input.progress(frame.progress48(),result);
        return NativeRenderBindings.duringBind(scene,result);
    }

    private float[] bind(int index, Map<String, float[]> providers, NativeSolarSourceTfx.OriginalMath math) {
        return sources[index].bind(providers,math);
    }
}
