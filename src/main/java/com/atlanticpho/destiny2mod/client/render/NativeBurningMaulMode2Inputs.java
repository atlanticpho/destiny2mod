package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import net.minecraft.world.entity.LivingEntity;

/** Own W41/42/43 source consumers. The protected native2C0 writer is still
 * unavailable:5033 is explicitly driven by the same paid MC remaining fraction.
 * Neither the root4F66 zero nor an invented native constant is supplied. */
final class NativeBurningMaulMode2Inputs {
    static final Set<Integer> WORKS=Set.of(41,42,43);
    private static boolean installed;
    static List<JsonObject> install(NativeSolarSourceAssets assets)throws IOException {
        installed=false;var c=assets.parameter("burning_maul_mode2");
        var result=new ArrayList<JsonObject>(c.getAsJsonArray("works").size());
        for(var value:c.getAsJsonArray("works")) {
            var row=value.getAsJsonObject();
            result.add(row);
        }
        assets.registerParticleModels(NativeBurningMaulMode2Geometry.bindings(assets));
        for(var row:result)assets.registerParticleWork(row);
        installed=true;return result;
    }
    static boolean admits(int work){return installed&&WORKS.contains(work);}

    /** Retain only an actual same-owner/cast sample across its packet retirement.
     * END/STOP is authoritative zero; missing first publication stays absent. */
    static final class State {
        private Float value;private long sampledPublication=-1;private boolean ended;
        Float update(long expected,long inventory,long cast,int remaining,int maximum,long publication,double sourceTick,boolean actualEnd) {
            if(actualEnd){ended=true;return value=0f;}
            if(ended)return value;
            if(inventory==2747500760L&&cast==expected&&remaining>=0&&maximum>0&&remaining<=maximum
                    &&publication>=0&&Double.isFinite(sourceTick)&&publication>=sampledPublication) {
                double elapsed=Math.max(0,sourceTick-publication);
                value=(float)Math.clamp((remaining-elapsed)/maximum,0d,1d);sampledPublication=publication;
            }
            return value;
        }
        private Float sample(NativeBurningMaulPresentation.Cast cast) {
            boolean end=cast.mode6F0()==0;
            var actual=cast.owner instanceof LivingEntity living?NativeRoamingSuperClient.state(living):null;
            return actual==null?update(cast.id.cast(),0,0,0,0,-1,cast.simulationTime*20,end)
                :update(cast.id.cast(),actual.inventoryHash(),actual.castId(),actual.remaining(),actual.maximum(),actual.serverTick(),cast.simulationTime*20,end);
        }
        boolean available(NativeBurningMaulPresentation.Cast cast){return sample(cast)!=null;}
        void append(NativeBurningMaulPresentation.Cast cast,List<NativeSolarObjectChannels.Row> rows) {
            var actual=sample(cast);if(actual!=null)rows.add(new NativeSolarObjectChannels.Row(0x5033FF29,
                NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(actual))));
        }
        Map<String,Object> diagnostic(){return Map.of("MC_adapter","SAME_PAID_MAUL_AUTHORITATIVE_REMAINING_FRACTION",
            "available",value!=null,"last_value",value==null?"absent":value,"last_publication_tick",sampledPublication,
            "actual_END_or_STOP",ended,"native_2C0_writer_recovered",false);}
    }
    private NativeBurningMaulMode2Inputs(){}
}
