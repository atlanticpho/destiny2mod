package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;

/** Projection of C2F812's own copied graph import. This MC field has no
 * additional foreign graph publisher. Preserve its authored cached value;
 * this neither invents the native dynamic writer nor uses CPU query failure. */
final class NativeWellFieldGraph {
    static final int RESOURCE=0x80C3BFE8,KEY=0x658992DF,INDEX=11;
    static final int GATE_KEY=0xC7C7DE6D,GATE_INDEX=18;
    private static NativeSolarNamedGraph.Vec4 originalInitial;
    private static NativeSolarNamedGraph.Vec4 originalGateInitial;
    final long actualFieldEvent;
    private NativeSolarNamedGraph.Vec4 current;
    private NativeSolarNamedGraph.Vec4 currentGate;
    private boolean dirty=true;

    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        var source=assets.parameter("well_field_graph_initialization").get("original_source_hex").getAsString();
        // 80C3BFE8 stores the two retained vectors in its 16-byte value array at 0xA00.
        var initial=initialValue(source,INDEX);
        originalGateInitial=initialValue(source,GATE_INDEX);
        originalInitial=initial;
    }
    private static NativeSolarNamedGraph.Vec4 initialValue(String source,int index){
        int start=(0xA00+16*index)*2;
        var raw=ByteBuffer.wrap(HexFormat.of().parseHex(source,start,start+32)).order(ByteOrder.LITTLE_ENDIAN);
        return new NativeSolarNamedGraph.Vec4(raw.getInt(),raw.getInt(),raw.getInt(),raw.getInt());
    }
    static void clearSource(){originalInitial=null;originalGateInitial=null;}
    NativeWellFieldGraph(long actualFieldEvent){
        if(actualFieldEvent<=0)throw new IllegalStateException("Actual deployed Well required");
        this.actualFieldEvent=actualFieldEvent;current=originalInitial;currentGate=originalGateInitial;advanceOriginalRetainedImport();
    }
    /** E3560: publication-slot branch reads the cached row, clamps it and
     * clears its dirty bit; no bytecode, interpolator or special index writes
     * this import. Reuse the existing MC finite-graph clamp contract. */
    void advanceOriginalRetainedImport(){
        if(!dirty)return;current=clamp(current);currentGate=clamp(currentGate);dirty=false;
    }
    NativeSolarNamedGraph.Vec4 currentOriginalImport(){return current;}
    NativeSolarNamedGraph.Vec4 currentGateOriginalImport(){return currentGate;}
    private static NativeSolarNamedGraph.Vec4 clamp(NativeSolarNamedGraph.Vec4 value){return new NativeSolarNamedGraph.Vec4(clamp(value.xBits()),clamp(value.yBits()),clamp(value.zBits()),clamp(value.wBits()));}
    private static int clamp(int bits){return Float.floatToRawIntBits(NativeSolarGraphExpressions.min(
            NativeSolarGraphExpressions.max(Float.intBitsToFloat(bits),-1e9f),1e9f));}
}
