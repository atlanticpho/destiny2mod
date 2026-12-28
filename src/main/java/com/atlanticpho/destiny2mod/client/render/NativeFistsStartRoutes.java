package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** D860 seven original selected route domains. A missing left draw cannot
 * prevent a real entity-root/right/chest route from being refreshed. Source
 * flags, upright math, named locals and EMPTY_NAME's positive result remain. */
final class NativeFistsStartRoutes {
    private static final Map<Integer,List<Integer>> WORK_SELECTORS=Map.ofEntries(
        Map.entry(11,List.of(5,6)),Map.entry(12,List.of(5,6)),
        Map.entry(13,List.of(3)),Map.entry(14,List.of(4)),Map.entry(15,List.of(3)),Map.entry(16,List.of(4)),
        Map.entry(17,List.of(4)),Map.entry(19,List.of(4)),Map.entry(20,List.of(7,6)),Map.entry(21,List.of(7,6)),
        Map.entry(22,List.of(7)),Map.entry(25,List.of(8,6)),Map.entry(26,List.of(7)),Map.entry(27,List.of(7)),
        Map.entry(29,List.of(7)),Map.entry(30,List.of(9,6)));
    private final NativeFistsStartPresentation.Cast cast;
    private final Map<Integer,NativeSolarRoutes> selected=new LinkedHashMap<>();
    static List<Integer> selectors(int work){var rows=WORK_SELECTORS.get(work);if(rows==null)throw new IllegalArgumentException("Foreign Fists Work route set");return rows;}

    NativeFistsStartRoutes(NativeFistsStartPresentation.Cast cast,NativeFistsAllocationRoutes.Prepared full){
        this.cast=cast;
        for(int selector:List.of(3,4,5,6,7,8,9)){
            var one=full.selectors().get(selector);
            selected.put(selector,new NativeSolarRoutes(one,new NativeSolarRoutes.Inputs(){
                public NativeSolarWork33.Pose ownerPose(){return cast.ownerFrame.ownerPose();}
                public int entityPoseRevision48(){return cast.poseRevision;}
                public NativeSolarRoutes.Socket bindSocket(int name,int mode){return cast.socket(name,mode);}
                public float[] actorAttachmentPosition(){return cast.ownerFrame.attachmentPosition();}
            },cast.math()));
        }
    }
    List<NativeSolarWork33.Pose> poses(int selector){
        var route=selected.get(selector);if(route==null)throw new IllegalArgumentException("Unselected Fists route "+selector);
        if(!cast.routeAvailable(selector))return List.of();var result=new ArrayList<NativeSolarWork33.Pose>();
        for(var row:route.refreshed(0,0,1))if((row.flags0()&1)!=0){result.add(java.util.Objects.requireNonNull(row.pose()));}
        return List.copyOf(result);
    }

}
