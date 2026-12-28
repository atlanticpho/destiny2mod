package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonObject;
import java.util.List;

/** Original selected 36F2 requests. MC input/contact chooses a known source
 * request; it does not fabricate the native 6629 mode enum or damage timing. */
public final class NativeBurningMaulAttackSource {
    public static final long INVENTORY_HASH=2747500760L;
    public static final String CONTRACT_SHA256="f50497b6cf1acf8da072d230e9ac2177be39da2fa10edd55487270cff5cb83c6";
    public record Route(int action,long request,String requestName,String clip,int duration,int sourceArray,
                        boolean upwardContact,boolean secondary) {}

    /** upwardContact uses the server-accepted onGround state at the time of the request. */
    public static Route select(boolean upwardContact,boolean secondary){
        return routes().get((upwardContact?2:0)+(secondary?1:0));
    }
    public static List<Route> routes(){return GuardianSkillDefinitions.additionalComponents().maul().get(INVENTORY_HASH).attacks();}

    static List<Route> loadDefinitions(com.google.gson.JsonObject root){
        try{
            var rows=root.getAsJsonArray("routes");
            var routes=new Route[4];
            for(var item:rows){
                var row=item.getAsJsonObject();
                boolean contact=row.get("upward_contact").getAsBoolean();
                boolean secondary=row.get("secondary").getAsBoolean();
                routes[(contact?2:0)+(secondary?1:0)]=new Route(row.get("action").getAsInt(),
                    Long.parseUnsignedLong(row.get("request").getAsString(),16),row.get("request").getAsString().toUpperCase(java.util.Locale.ROOT),row.get("clip").getAsString(),
                    row.get("duration_ticks").getAsInt(),row.get("source_array").getAsInt(),contact,secondary);
            }
            return List.of(routes);
        }catch(Exception error){throw new IllegalStateException("Cannot bind Burning Maul actual source attacks",error);}
    }
    private NativeBurningMaulAttackSource(){}
}
