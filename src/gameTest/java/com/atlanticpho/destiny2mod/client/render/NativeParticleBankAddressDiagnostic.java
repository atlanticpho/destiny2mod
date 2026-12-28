package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.JsonParser;
import java.nio.file.*;
import java.util.*;
/** Development regression for source u8 row addresses and legacy MC allocation keys. */
public final class NativeParticleBankAddressDiagnostic {
    public static void main(String[] args)throws Exception {
        int programs=0,large=0,wide=0;
        try(var files=Files.walk(Path.of(args[0]))) {
            for(var path:files.filter(p->p.getFileName().toString().equals("decoded.json")||p.getParent().getFileName().toString().equals("cpu")&&p.getFileName().toString().endsWith(".json")).toList()) {
                var source=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                float[] supplied={7,11,13,17};
                var state=new NativeSolarParticleCpu.State(source,3,Map.of(5*64,supplied),Map.of());
                var record=state.allocateMcRecord(9,Map.of());record.importMcEmitter(state);
                for(var tested:List.of(state,record)) {
                    if(!Arrays.equals(tested.originalRow(5,0),supplied))throw new IllegalStateException("Legacy host bank5 allocation changed");
                    for(int index=0;index<Math.min(256,source.getAsJsonArray("constants").size());index++) {
                        var expected=source.getAsJsonArray("constants").get(index).getAsJsonArray();var actual=tested.originalRow(3,index);
                        for(int lane=0;lane<4;lane++)if(Float.floatToRawIntBits(actual[lane])!=Float.floatToRawIntBits(expected.get(lane).getAsFloat()))throw new IllegalStateException("Original constant aliases another bank");
                    }
                }
                if(source.getAsJsonArray("constants").size()>256){
                    wide++;
                    if(record.originalWrittenMask(4,0)!=0)throw new IllegalStateException("Constant tail entered bank 4");
                    float[] value=record.originalRow(3,255);
                    state.supplyOriginalRow(3,255,new float[]{7,8,9,10});
                    if(!Arrays.equals(record.originalRow(3,255),value))throw new IllegalStateException("Unpublished write leaked to record");
                    record.importMcEmitter(state);
                    if(!Arrays.equals(record.originalRow(3,255),state.originalRow(3,255)))throw new IllegalStateException("Emitter update lost");
                }
                programs++;if(source.getAsJsonArray("constants").size()>64)large++;
            }
        }
        if(programs==0||large==0)throw new IllegalStateException("Large original constant tables were not exercised");
        System.out.println("DEVELOPMENT_BANK_DIAGNOSTIC_PASS programs="+programs+" large_constant_tables="+large+" over_256="+wide+" visual_acceptance=false");
    }
}
