package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HexFormat;

/** Three actual91D1 work/channel templates and structurally decoded expressions. Unregistered. */
final class NativeSolarWork2Sources {
    record Source(int sourceOffset,NativeSolarWork2.Definition definition,int[] originalValueBits,
                  int originalActiveReferences,JsonObject expression) {
        @Override public int[] originalValueBits() { return originalValueBits.clone(); }
        NativeSolarWork2.Channel newOriginalChannel() {
            float[] value=new float[4];
            for(int lane=0;lane<4;lane++)value[lane]=Float.intBitsToFloat(originalValueBits[lane]);
            return new NativeSolarWork2.Channel(value,originalActiveReferences);
        }
    }
    static Source require(int sequence,int work) {
        if(sequence==0x80C357D6&&work==21) return new Source(30728,NativeSolarWork2.Definition.read(hex("c59d1c81000003002000000000000000000000000000803e0000803e02000000ff0000000000000000000000c59d1c810f000000000000004000000000000000010000000000000060000000000000000100000000000000010000000000000000000000000000000000000000000000")),new int[]{0x00000000,0x00000000,0x00000000,0x00000000},0,JsonParser.parseString("{\"op\":\"swizzle\",\"components\":[0,0,0,0],\"arg\":{\"op\":\"saturate\",\"arg\":{\"op\":\"cubic\",\"args\":[{\"op\":\"swizzle\",\"components\":[0,0,0,0],\"arg\":{\"op\":\"saturate\",\"arg\":{\"op\":\"swizzle\",\"components\":[0,0,0,0],\"arg\":{\"op\":\"input\",\"key\":\"original_progress_input0\"}}}},{\"op\":\"constant_bits\",\"words\":[0,0,1065353216,0]}]}}}").getAsJsonObject());
        if(sequence==0x80C357D6&&work==35) return new Source(39016,NativeSolarWork2.Definition.read(hex("c59d1c8100001700200000000000000000000000000000000000000002000000ff0000000000000001000000c59d1c8109000000000000004000000000000000010000000000000050000000000000000200000000000000010000000000000001000000000000006000000000000000")),new int[]{0x00000000,0x00000000,0x00000000,0x00000000},0,JsonParser.parseString("{\"op\":\"noise31\",\"arg\":{\"op\":\"floor\",\"arg\":{\"op\":\"guarded_divide\",\"args\":[{\"op\":\"input\",\"key\":\"414428AF\"},{\"op\":\"constant_bits\",\"words\":[1048576000,1048576000,1048576000,1048576000]}]}}}").getAsJsonObject());
        if(sequence==0x80C3115E&&work==4) return new Source(14568,NativeSolarWork2.Definition.read(hex("1e8da3a8000004000000000000000000000000003333333f3333333f02000000ff0000000000000000000000c59d1c810f000000000000004000000000000000010000000000000060000000000000000100000000000000010000000000000000000000000000000000000000000000")),new int[]{0x00000000,0x00000000,0x00000000,0x00000000},0,JsonParser.parseString("{\"op\":\"swizzle\",\"components\":[0,0,0,0],\"arg\":{\"op\":\"saturate\",\"arg\":{\"op\":\"cubic\",\"args\":[{\"op\":\"swizzle\",\"components\":[0,0,0,0],\"arg\":{\"op\":\"saturate\",\"arg\":{\"op\":\"swizzle\",\"components\":[0,0,0,0],\"arg\":{\"op\":\"input\",\"key\":\"original_progress_input0\"}}}},{\"op\":\"constant_bits\",\"words\":[0,0,1065353216,0]}]}}}").getAsJsonObject());
        throw new IllegalArgumentException("Unowned original Work2");
    }
    private static byte[] hex(String value) { return HexFormat.of().parseHex(value); }
    private NativeSolarWork2Sources() {}
}
