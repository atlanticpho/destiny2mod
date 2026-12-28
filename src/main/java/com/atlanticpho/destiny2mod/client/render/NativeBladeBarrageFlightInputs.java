package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.nio.*;
import java.security.*;
import java.util.*;

/** Actual BF20/B75 initializer and BEF9 zero-duration getter. The real MC
 * projectile identity is an explicit entity2C adapter; it is never a held or
 * paid-cast ID. This does not recover the later source message scheduler. */
final class NativeBladeBarrageFlightInputs {
    private static boolean installed;
    private static float initializedTimer108;
    private final Map<String,float[]> inputs;
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var source=assets.parameter("hunter_blade_flight_channel_inputs");
        var timer=component(source.getAsJsonObject("timer"));
        initializedTimer108=timer.getFloat(2848+0x64);installed=true;
    }
    NativeBladeBarrageFlightInputs(int actualProjectile){
        if(!installed||actualProjectile<0)throw new IllegalArgumentException("Installed source and actual accepted projectile required");
        int state=actualProjectile*0x19660D+0x3C6EF35F;
        float phase=(float)(state>>>16)*Float.intBitsToFloat(0x37800080);
        float timer108=initializedTimer108;
        inputs=Map.of("D3583E54",new float[]{phase,phase,phase,phase},"C4173DA8",new float[]{timer108,timer108,timer108,timer108});
    }
    Map<String,float[]> current(){
        // This MC adapter owns only BDFF90's initialized snapshot. Native
        // creation-context overrides/restart/message writers of108 are not
        // closed; no claim is made that original live108 stays zero forever.
        // Its actual initialized108 is positive0, so BDE240 returns positive0
        // before reading104. No timer start or Tripmine delay is substituted.
        return inputs;
    }
    static Set<Integer> requiredCpuChannels(NativeSolarSourceAssets.Cpu source){
        boolean gpu=(source.flags()&0x10)!=0;
        var result=new LinkedHashSet<Integer>();
        // GPU records do not run the CPU per-record stages. Their emitter
        // still genuinely executes initialization7/0 and each-frame stage1.
        for(int stage:gpu?new int[]{7,0,1}:new int[]{7,0,1,6,2,3,4,5})for(String key:source.channelKeys(stage))result.add(Integer.parseUnsignedInt(key,16));
        return Set.copyOf(result);
    }
    private static ByteBuffer component(JsonObject source)throws IOException {
        byte[] raw=Base64.getDecoder().decode(source.get("original_base64").getAsString());
        return ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
    }
}
