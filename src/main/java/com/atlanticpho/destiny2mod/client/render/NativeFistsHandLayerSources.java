package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
/** Original W13-16 and an independent selector3 projection. No pose/input fallback. */
final class NativeFistsHandLayerSources {
 private static NativeSolarRoutes.Definition left;
 static void install(NativeSolarSourceAssets assets)throws IOException{
  var source=assets.parameter("arc_fists_start_routes");var groups=new ArrayList<NativeSolarRoutes.Group>();
  for(var v:source.getAsJsonArray("groups")){var g=v.getAsJsonObject();var f=g.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(g.get("offset").getAsInt(),f.get(0).getAsInt(),f.get(1).getAsInt(),f.get(2).getAsInt(),f.get(3).getAsInt(),f.get(4).getAsInt()));}
  var r=source.getAsJsonArray("routes").get(3).getAsJsonObject();var g=groups.get(3);
  // Rebase only firstRoute. Pose indices, cache template bits and source offset
  // remain exact. This projection is queried only with an actual current left draw.
  groups.set(3,new NativeSolarRoutes.Group(g.sourceOffset(),g.start(),g.count(),0,1,g.flags()));var flags=new ArrayList<Integer>();for(var v:source.getAsJsonArray("flags"))flags.add(v.getAsInt());
  left=new NativeSolarRoutes.Definition(0x80C3D860,groups,List.of(new NativeSolarRoutes.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),r.get("start").getAsInt(),r.get("count").getAsInt(),r.get("flags").getAsInt(),Integer.parseUnsignedInt(r.get("name").getAsString(),16),r.get("actor").getAsInt())),poses(source.getAsJsonArray("poses")),flags,poses(source.getAsJsonArray("external")));
 }
 private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var out=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows){var a=row.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(a.get(i).getAsInt());p[i]=Float.intBitsToFloat(a.get(i+4).getAsInt());}out.add(new NativeSolarWork33.Pose(q,p));}return out;}
 static NativeSolarRoutes.Definition left(){return Objects.requireNonNull(left,"Original Fists hand source not installed");}
 static void clear(){left=null;}
 private NativeFistsHandLayerSources(){}
}
