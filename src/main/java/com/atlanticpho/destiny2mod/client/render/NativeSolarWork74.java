package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.HexFormat;

/** Original B82D property Work. AF7D90 registers1807680 start and542EB0
 * tick; end/stop are null. Interface4/property resolution is an explicit host
 * input, separate from an MC energy adapter or any visual shader channel. */
final class NativeSolarWork74 extends NativeSolarSequenceOwner.Callbacks {
    interface Property {
        boolean originalWeak294C60Valid();
        float originalScalar446FE0();
        void originalWrite420(float amount,int operation,float limit,int flag);
    }
    interface Inputs {
        /** Null is a real interface/provider miss, never a fabricated handle. */
        Property originalActorInterface4(int sourceIndex,boolean resolve150);
    }
    record Definition(int index,boolean resolve150,int flag,NativeHudCurve curve){
        static Definition read(JsonObject row){
            byte[] raw=HexFormat.of().parseHex(row.get("original104").getAsString());
            if(raw.length!=104||Byte.toUnsignedInt(raw[28])!=74)throw new IllegalArgumentException("Original Work74 record required");
            return new Definition(raw[0x24],raw[0x25]!=0,Byte.toUnsignedInt(raw[0x26]),new NativeHudCurve(row.getAsJsonObject("curve").getAsJsonObject("expression")));
        }
    }
    private final Definition source;private final Inputs inputs;private Property actual;
    private NativeSolarWork74(Definition source,Inputs inputs){super(START|TICK);this.source=source;this.inputs=inputs;}
    static NativeSolarSequenceOwner.Callbacks callbacks(Definition source,Inputs inputs){return new NativeSolarWork74(source,inputs);}
    @Override void start08(int i,NativeSolarWorkClock.State s,float elapsed){actual=inputs.originalActorInterface4(source.index(),source.resolve150());}
    @Override void tick30(int i,NativeSolarWorkClock.State s,float dt){
        if(actual==null||!actual.originalWeak294C60Valid())return;
        float value=source.curve().evaluateScalar(actual.originalScalar446FE0());
        // 542EB0: real delta * original9205 scalar; operation6, limit1, source flag.
        actual.originalWrite420(dt*value,6,1f,source.flag());
    }
}
