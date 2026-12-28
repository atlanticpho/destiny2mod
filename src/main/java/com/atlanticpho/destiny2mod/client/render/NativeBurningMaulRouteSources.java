package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import java.io.IOException;
import java.util.*;

/** Exact route/cache bytes from the one selected source sequences. */
final class NativeBurningMaulRouteSources {
    private static final Map<Integer,NativeSolarRoutes.Definition> ALL=new LinkedHashMap<>();
    static void install(NativeSolarSourceAssets assets)throws IOException{ALL.clear();append(assets.parameter("burning_maul_routes"));append(assets.parameter("burning_maul_contact_routes"));append(assets.parameter("burning_maul_windup_routes"));append(assets.parameter("burning_maul_attack_fx_routes"));append(assets.parameter("burning_maul_terminal_routes"));}
    private static void append(com.google.gson.JsonObject table){for(var item:table.getAsJsonArray("sequences")){var row=item.getAsJsonObject();int seq=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);var groups=new ArrayList<NativeSolarRoutes.Group>();for(var e:row.getAsJsonArray("groups")){var g=e.getAsJsonObject();var a=g.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(g.get("offset").getAsInt(),a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt(),a.get(3).getAsInt(),a.get(4).getAsInt()));}var routes=new ArrayList<NativeSolarRoutes.Route>();for(var e:row.getAsJsonArray("routes")){var r=e.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),r.get("start").getAsInt(),r.get("count").getAsInt(),r.get("flags").getAsInt(),Integer.parseUnsignedInt(r.get("name").getAsString(),16),r.get("actor").getAsInt()));}var flags=new ArrayList<Integer>();for(var f:row.getAsJsonArray("flags"))flags.add(f.getAsInt());ALL.put(seq,new NativeSolarRoutes.Definition(seq,groups,routes,poses(row.getAsJsonArray("poses")),flags,poses(row.getAsJsonArray("external"))));}}
    private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var result=new ArrayList<NativeSolarWork33.Pose>();for(var e:rows){var a=e.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat((int)a.get(i).getAsLong());p[i]=Float.intBitsToFloat((int)a.get(i+4).getAsLong());}result.add(new NativeSolarWork33.Pose(q,p));}return List.copyOf(result);}
    static NativeSolarRoutes.Definition require(int sequence){return Objects.requireNonNull(ALL.get(sequence),"Selected Burning Maul route not staged");}
    private NativeBurningMaulRouteSources(){}
}
