package com.atlanticpho.destiny2mod.network;

/** Positive VAR_LONG: 31-bit cast ID and unsigned 32-bit server publication revision.
 * A cast's stages keep its ID and receive increasing global revisions. Neither is a tick.
 * Exhaustion fails explicitly; IDs never wrap or reset across integrated-server sessions.
 */
public final class GuardianActionIdentity {
    public static final long MAX_CAST=0x7fffffffL,MAX_PUBLICATION=0xffffffffL;
    public static long of(long cast,long publication){
        if(cast<1||cast>MAX_CAST||publication<1||publication>MAX_PUBLICATION)throw new IllegalArgumentException("Invalid Guardian cast/publication identity");
        return cast<<32|publication;
    }
    public static long cast(long identity){return identity>0?identity>>>32:0;}
    public static long publication(long identity){return identity&MAX_PUBLICATION;}
    public static boolean valid(long identity){return identity>0&&cast(identity)>0&&publication(identity)>0;}
    private GuardianActionIdentity(){}
}
