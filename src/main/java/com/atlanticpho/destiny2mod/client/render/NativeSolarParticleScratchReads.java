package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.util.*;

/** Source-only liveness proof for a pure scratch copy. No value is invented:
 * an omitted copy has no CPU-stage or descriptor consumer anywhere in the
 * same original program, including later records sharing that scratch bank. */
final class NativeSolarParticleScratchReads {
    private static final Set<String> KNOWN=Set.of("constant","read","random","host_scalar","channel","scene_vector",
        "read_transform","offset_transform","world_offset_transform","rotate_transform_about_reference","rotate_transform_in_reference_axes",
        "rotate_vector_axis_angle","spline8_chain","merge13","merge22","merge31","add","subtract","multiply","divide","min","max",
        "cubic","lerp","mad","normalize_xyz","length4","spline4","spline8","gradient4","jitter","wander","cos_rotations",
        "sincos_rotations","swizzle","saturate","negate","fraction","splat_x","lerp_const");
    static List<Set<Integer>> unconsumedCopies(JsonObject source){
        var none=new ArrayList<Set<Integer>>();for(int i=0;i<8;i++)none.add(Set.of());
        Map<Integer,Integer> reads=new HashMap<>();
        for(var stage:source.getAsJsonArray("stages"))for(var write:stage.getAsJsonArray())
            if(!reads(write.getAsJsonObject().getAsJsonObject("expression"),reads))return List.copyOf(none);
        // Host birth/update/attribute consumers address the complete source
        // descriptor table. Four lanes is a conservative upper bound, even
        // for scalar descriptors and descriptors beginning in the prior row.
        for(var descriptor:source.getAsJsonArray("descriptors")){
            var pair=descriptor.getAsJsonArray();if(pair.get(0).getAsInt()!=2)continue;
            int first=pair.get(1).getAsInt();for(int i=0;i<4;i++){int scalar=first+i;reads.merge(scalar/4,1<<(scalar%4),(a,b)->a|b);}
        }
        var result=new ArrayList<Set<Integer>>();
        for(var stage:source.getAsJsonArray("stages")){
            var dead=new HashSet<Integer>();
            for(var element:stage.getAsJsonArray()){
                var write=element.getAsJsonObject();if(!write.has("target")||!write.has("offset"))continue;
                var target=write.getAsJsonArray("target");var expression=write.getAsJsonObject("expression");
                if(target.get(0).getAsInt()!=2||!"read".equals(expression.get("op").getAsString()))continue;
                int mask=NativeSolarParticleCpu.originalWriteMask(target.get(2).getAsInt());
                if((reads.getOrDefault(target.get(1).getAsInt(),0)&mask)==0)dead.add(write.get("offset").getAsInt());
            }
            result.add(Set.copyOf(dead));
        }
        return List.copyOf(result);
    }
    private static boolean reads(JsonObject expression,Map<Integer,Integer> output){
        if(expression==null||!expression.has("op")||!KNOWN.contains(expression.get("op").getAsString()))return false;
        if("read".equals(expression.get("op").getAsString())){
            var a=expression.getAsJsonArray("address");if(a==null||a.size()!=3)return false;
            if(a.get(0).getAsInt()==2)output.merge(a.get(1).getAsInt(),NativeSolarParticleCpu.originalReadMask(a.get(2).getAsInt()),(x,y)->x|y);
        }
        for(var value:expression.entrySet()){
            var child=value.getValue();
            if(child.isJsonObject()&&child.getAsJsonObject().has("op")&&!reads(child.getAsJsonObject(),output))return false;
            if(child.isJsonArray())for(var item:child.getAsJsonArray())
                if(item.isJsonObject()&&item.getAsJsonObject().has("op")&&!reads(item.getAsJsonObject(),output))return false;
        }
        return true;
    }
    private NativeSolarParticleScratchReads(){}
}
