package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server-confirmed transient action, sent to the actor and tracking players. */
public record GuardianActionPacket(int entityId,int action,long start,int duration,float dx,float dz,long instance,float facing,long serverPublishedTick,int bodyAction,long layerStart) implements CustomPacketPayload {
    public GuardianActionPacket(int entityId,int action,long start,int duration,float dx,float dz,long instance,float facing,long serverPublishedTick,int bodyAction){this(entityId,action,start,duration,dx,dz,instance,facing,serverPublishedTick,bodyAction,start);}
    /** Gameplay identity and an accepted body selection may differ (Fists/Seismic).
     * Tracking replay must retain that selection, not resample the observer's ground state. */
    public GuardianActionPacket(int entityId,int action,long start,int duration,float dx,float dz,long instance,float facing,long serverPublishedTick){this(entityId,action,start,duration,dx,dz,instance,facing,serverPublishedTick,action);}
    /** Historical Java callers retain source compatibility; actual server sends
     * replace this with the real publication tick, including tracking replay. */
    public GuardianActionPacket(int entityId,int action,long start,int duration,float dx,float dz,long instance,float facing){this(entityId,action,start,duration,dx,dz,instance,facing,start);}
    public GuardianActionPacket publishedAt(long tick){return new GuardianActionPacket(entityId,action,start,duration,dx,dz,instance,facing,tick,bodyAction,layerStart);}
    /** Non-dodge actions retain their existing client-facing policy. Imported dodges send a frozen actor yaw. */
    public GuardianActionPacket(int entityId,int action,long start,int duration,float dx,float dz,long instance){this(entityId,action,start,duration,dx,dz,instance,Float.NaN);}
    /** Source compatibility for historical offline fixtures only. Production reception rejects identity zero. */
    public GuardianActionPacket(int entityId,int action,long start,int duration,float dx,float dz){this(entityId,action,start,duration,dx,dz,0);}
    public static final int STOP=0,AIR_JUMP=1,SLIDE=2,ROCKET_LIFT=5,STOP_SLIDE=8;
    // Control message: start is the accepted lift's start, not the stop event's time.
    // 50/51 are control messages, not playable animation IDs.
    public static final int STOP_LIFT=50,CLEAR_ALL=51;
    public static final int GAMBLER_DODGE=23,HUNTER_JUMP=34;
    // 23/41 are retired authored dodge profiles; retained as reserved wire IDs.
    public static final int MARKSMAN_DODGE=41,HUNTER_BLINK=42,SKIP_THROW=43,
        ARC_STAFF_GUARD=44,ARC_STAFF_AIR_SLAM=45,ARC_STAFF_SWEEP_REVERSE=46,
        NATIVE_MARKSMAN_DODGE=47,NATIVE_GAMBLER_DODGE=48,NATIVE_SNARE_BOMB=49;
    // Four source-anatomical directions; 50/51 remain lifecycle control messages.
    public static final int NATIVE_MARKSMAN_BACK=52,NATIVE_MARKSMAN_LEFT=53,NATIVE_MARKSMAN_RIGHT=54;
    public static final int NATIVE_GAMBLER_BACK=55,NATIVE_GAMBLER_LEFT=56,NATIVE_GAMBLER_RIGHT=57;
    // IDs identify distinct source clips; dx/dz carries their server-selected world axis.
    public static final int NATIVE_PENUMBRAL_BLAST=58,NATIVE_SHIELD_THROW=59,NATIVE_POCKET_SINGULARITY=60,
        NATIVE_WEIGHTED_KNIFE=61,NATIVE_KNIFE_TRICK=62,NATIVE_THROWING_HAMMER=63,
        NATIVE_CELESTIAL_FIRE=64,NATIVE_INCINERATOR_SNAP=65;
    public static final int NATIVE_SHADOWSHOT=66,NATIVE_NOVA_BOMB=67,NATIVE_GATHERING_STORM=68,NATIVE_STORMS_EDGE=69;
    public static final int NATIVE_GRENADE_THROW=70,NATIVE_GRENADE_CROUCH=71,NATIVE_GRENADE_WARLOCK=72,NATIVE_GRENADE_WARLOCK_CROUCH=73;
    public static final int NATIVE_SHIVER_STRIKE=74,NATIVE_SILENCE_AND_SQUALL=75,NATIVE_TWILIGHT_ARSENAL=76;
    // 77..177 are stable source-clip identities from the bundled registry.
    // Unsupported/undecoded identities stay reserved and are rejected by it.
    public static final int NATIVE_HAMMER_STRIKE=178,NATIVE_PROXIMITY_KNIFE=179,NATIVE_LIGHTWEIGHT_KNIFE=180;
    public static final int NATIVE_HAMMER_OF_SOL_ATTACK=181;
    // Actual Maul 2BCA requests. Names retain source identity while their
    // input-mode and hit-event consumers are verified independently.
    public static final int NATIVE_MAUL_AAF9=182,NATIVE_MAUL_AAEB=183,
        NATIVE_MAUL_AAEE=184,NATIVE_MAUL_AAE9=185;
    public static final int NATIVE_GOLDEN_READY=186,NATIVE_GOLDEN_FIRE=187,NATIVE_GOLDEN_PUT_AWAY=188;
    public static final int NATIVE_SHIELD_BASH=189;
    public static final int NATIVE_ARC_STAFF_A92A=190,NATIVE_ARC_STAFF_A933=191,NATIVE_ARC_STAFF_A92D=192;
    public static final int NATIVE_SEISMIC_UNSUPPORTED=193;
    /** Source bank row selected by F675E58D under Stormtrance category C6BFE289. */
    public static final int CRACKSHOT_SUPPORTED=914,CRACKSHOT_AIR=915;
    public static final int STORM_GLIDE_ENTER_BODY=911,STORM_GLIDE_EXIT_BODY=913;
    public static boolean stormGlideBody(int body){return body==STORM_GLIDE_ENTER_BODY||body==STORM_GLIDE_EXIT_BODY;}
    public static final int STORM_GLIDE_EXIT_TICKS=17; // 25 source intervals at 30 fps.
    public static final int NATIVE_WITHERING_BLADE=194;
    public static final int NATIVE_PHANTOM_SURGE=195;
    public static final int NATIVE_PHANTOM_SURGE_AIR=196;
    public static final int MAX_ACTION=NATIVE_PHANTOM_SURGE_AIR;
    public static final Type<GuardianActionPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_action"));
    public static final StreamCodec<ByteBuf,GuardianActionPacket> STREAM_CODEC=new StreamCodec<>() {
        public GuardianActionPacket decode(ByteBuf b){
            int entity=ByteBufCodecs.VAR_INT.decode(b),action=ByteBufCodecs.VAR_INT.decode(b);
            long start=ByteBufCodecs.VAR_LONG.decode(b);
            int duration=ByteBufCodecs.VAR_INT.decode(b);
            float dx=ByteBufCodecs.FLOAT.decode(b),dz=ByteBufCodecs.FLOAT.decode(b);
            long instance=ByteBufCodecs.VAR_LONG.decode(b);
            float facing=ByteBufCodecs.FLOAT.decode(b);
            long published=ByteBufCodecs.VAR_LONG.decode(b);
            int body=ByteBufCodecs.VAR_INT.decode(b);
            long layerStart=body==STORM_GLIDE_EXIT_BODY?ByteBufCodecs.VAR_LONG.decode(b):start;
            return new GuardianActionPacket(entity,action,start,duration,dx,dz,instance,facing,published,body,layerStart);
        }
        public void encode(ByteBuf b,GuardianActionPacket p){ByteBufCodecs.VAR_INT.encode(b,p.entityId());ByteBufCodecs.VAR_INT.encode(b,p.action());
            ByteBufCodecs.VAR_LONG.encode(b,p.start());ByteBufCodecs.VAR_INT.encode(b,p.duration());ByteBufCodecs.FLOAT.encode(b,p.dx());
            ByteBufCodecs.FLOAT.encode(b,p.dz());ByteBufCodecs.VAR_LONG.encode(b,p.instance());ByteBufCodecs.FLOAT.encode(b,p.facing());ByteBufCodecs.VAR_LONG.encode(b,p.serverPublishedTick());ByteBufCodecs.VAR_INT.encode(b,p.bodyAction());
            if(p.bodyAction()==STORM_GLIDE_EXIT_BODY)ByteBufCodecs.VAR_LONG.encode(b,p.layerStart());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianActionPacket packet,IPayloadContext context){context.enqueueWork(()->
        com.atlanticpho.destiny2mod.client.GuardianActionClient.receive(packet));}
}
