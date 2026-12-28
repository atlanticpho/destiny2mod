package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Set;

/** Original same-owner Work19 commit. This is the held-actor creation gate,
 * not proof of the separate FP controller's READY notification time. */
record NativeHunterGoldenCreation(float sourceSeconds,float thirdPersonVisibleSeconds) {
    static NativeHunterGoldenCreation read(JsonObject presentation){
        JsonArray works=presentation.getAsJsonArray("native_held_creation");
        if(works==null||works.size()!=2)throw new IllegalArgumentException("Both original Golden commit Works required");
        var sources=new HashSet<String>();Integer common=null;
        for(var value:works){
            var row=value.getAsJsonObject();sources.add(row.get("sequence").getAsString());
            byte[] original=HexFormat.of().parseHex(row.get("original56").getAsString());
            if(original.length!=56||Byte.toUnsignedInt(original[0x1C])!=19)
                throw new IllegalArgumentException("Original Golden Work19 header required");
            var bytes=ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN);
            int start=bytes.getInt(0xC);
            if(start!=bytes.getInt(0x10)||common!=null&&start!=common)
                throw new IllegalArgumentException("Golden commit cannot use a guessed/ranged activation time");
            common=start;
        }
        float seconds=Float.intBitsToFloat(common);
        if(!sources.equals(Set.of("80C38C62","80C38C69"))||!Float.isFinite(seconds)||seconds<0)
            throw new IllegalArgumentException("Actual original Golden activation commit required");
        var visibility=presentation.getAsJsonObject("native_tp_activation_visibility");
        if(visibility==null||!visibility.get("source_clip").getAsString().equals("80A8AD8C")
                ||visibility.get("hide_event").getAsInt()!=13||visibility.get("show_event").getAsInt()!=14
                ||visibility.get("target_mask").getAsInt()!=3||visibility.get("hidden_from_frame").getAsInt()!=0)
            throw new IllegalArgumentException("Original Golden TP visibility events required");
        float visible=visibility.get("shown_at_frame").getAsFloat()/visibility.get("source_fps").getAsFloat();
        if(!Float.isFinite(visible)||visible<seconds)throw new IllegalArgumentException("Original TP visibility time required");
        return new NativeHunterGoldenCreation(seconds,visible);
    }
    boolean createdAt(double acceptedActivationAgeTicks){
        return Double.isFinite(acceptedActivationAgeTicks)&&acceptedActivationAgeTicks>=(double)sourceSeconds*20;
    }
    /** Explicit MC child-creation adapter. The recovered D82510 child factory
     * requests its own READY immediately on successful creation. We bind that
     * known child behavior to MC's actual admitted Work19 creation; the native
     * dynamic 2D9A method-table link is still not claimed as recovered. */
    double mcFirstPersonChildAge(double acceptedActivationAgeTicks){
        return createdAt(acceptedActivationAgeTicks)?acceptedActivationAgeTicks-(double)sourceSeconds*20:Double.NaN;
    }
    boolean thirdPersonVisibleAt(double acceptedActivationAgeTicks){
        return createdAt(acceptedActivationAgeTicks)&&acceptedActivationAgeTicks>=(double)thirdPersonVisibleSeconds*20;
    }
}
