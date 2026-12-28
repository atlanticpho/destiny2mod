package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.*;
import java.util.EnumMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Server-thread cast ownership. Weak identity keys never alias respawned Entity.equals objects. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class GuardianActionAuthority {
    public enum Channel { BARRICADE,ARC,MOBILITY,FISTS,CLASS,GLIDE,HUNTER_JUMP,HUNTER_BLINK,HUNTER_THROW,LIFT,SLIDE,AIR_JUMP }
    private static final class Actor {
        final ServerLevel level;
        final EnumMap<Channel,GuardianActionPacket> packets=new EnumMap<>(Channel.class);
        final EnumMap<Channel,GuardianActionPacket> stops=new EnumMap<>(Channel.class);
        GuardianActionPacket barrier;
        Actor(ServerPlayer p){level=p.serverLevel();}
    }
    private static final WeakIdentityMap<ServerPlayer,Actor> actors=new WeakIdentityMap<>();
    // Never reset on death, dimension or logout; no old session packet can outrank a new cast.
    private static long nextCast,nextPublication;
    private static long allocate(){if(nextCast==GuardianActionIdentity.MAX_CAST)throw new IllegalStateException("Guardian cast sequence exhausted");return ++nextCast;}
    private static long publish(){if(nextPublication==GuardianActionIdentity.MAX_PUBLICATION)throw new IllegalStateException("Guardian publication sequence exhausted");return ++nextPublication;}
    public static boolean mayPublish(ServerPlayer p){return GuardianPlayerInstances.canPublish(p);}
    private static Actor actor(ServerPlayer p){
        var a=actors.get(p);if(a==null||a.level!=p.serverLevel()){a=new Actor(p);actors.put(p,a);}return a;
    }
    public static GuardianActionPacket begin(ServerPlayer p,Channel channel,int action,long start,int duration,float dx,float dz){
        return begin(p,channel,action,start,duration,dx,dz,Float.NaN);
    }
    public static GuardianActionPacket begin(ServerPlayer p,Channel channel,int action,long start,int duration,float dx,float dz,float facing){
        return begin(p,channel,action,start,duration,dx,dz,facing,action);
    }
    public static GuardianActionPacket begin(ServerPlayer p,Channel channel,int action,long start,int duration,float dx,float dz,float facing,int bodyAction){
        if(!mayPublish(p))return null;
        var packet=new GuardianActionPacket(p.getId(),action,start,duration,dx,dz,GuardianActionIdentity.of(allocate(),publish()),facing,start,bodyAction);
        var a=actor(p);a.stops.remove(channel);a.packets.put(channel,packet);return packet;
    }
    /** A real stage of the same cast. Refuse a retired/stale stage rather than inventing a new cast. */
    public static GuardianActionPacket phase(ServerPlayer p,Channel channel,GuardianActionPacket previous,int action,long start,int duration,float dx,float dz){
        return phase(p,channel,previous,action,start,duration,dx,dz,action);
    }
    public static GuardianActionPacket phase(ServerPlayer p,Channel channel,GuardianActionPacket previous,int action,long start,int duration,float dx,float dz,int bodyAction){
        return phase(p,channel,previous,action,start,duration,dx,dz,bodyAction,start);
    }
    public static GuardianActionPacket phase(ServerPlayer p,Channel channel,GuardianActionPacket previous,int action,long start,int duration,float dx,float dz,int bodyAction,long layerStart){
        if(!mayPublish(p)||previous==null)return null;
        var a=actors.get(p);
        if(a==null||a.level!=p.serverLevel()||a.packets.get(channel)!=previous)return null;
        var packet=new GuardianActionPacket(p.getId(),action,start,duration,dx,dz,
            GuardianActionIdentity.of(GuardianActionIdentity.cast(previous.instance()),publish()),Float.NaN,start,bodyAction,layerStart);
        a.packets.put(channel,packet);return packet;
    }
    public static GuardianActionPacket tracking(ServerPlayer p,Channel channel){
        var a=actors.get(p);return mayPublish(p)&&a!=null&&a.level==p.serverLevel()?a.packets.get(channel):null;
    }
    public static void send(ServerPlayer p,GuardianActionPacket packet){
        if(packet!=null&&packet.instance()>0&&packet.entityId()==p.getId()&&mayPublish(p))NetworkHandler.sendToTrackingEntityAndSelf(packet.publishedAt(p.level().getGameTime()),p);
    }
    public static void stop(ServerPlayer p,Channel channel){stop(p,channel,GuardianActionPacket.STOP);}
    public static void stop(ServerPlayer p,Channel channel,GuardianActionPacket expected){
        var a=actors.get(p);if(a!=null&&a.packets.get(channel)==expected)stop(p,channel);
    }
    public static void stop(ServerPlayer p,Channel channel,int control){
        var a=actors.get(p);if(a==null)return;
        var original=a.packets.remove(channel);if(original==null)return;
        // Removal is confined to p's exact object; only its current connection may publish.
        var stop=new GuardianActionPacket(p.getId(),control,original.start(),0,0,0,original.instance());
        a.stops.put(channel,stop);send(p,stop);
    }
    /** Only a naturally completed Hunter Blink body leaves its original FP recovery alive.
     * STOP duration carries the accepted body duration; ordinary cancellation remains zero.
     * The marker survives tracking replay without interpreting publication/receive time. */
    public static void completeHunterBlink(ServerPlayer p,GuardianActionPacket expected){
        var a=actors.get(p);
        if(expected==null||!mayPublish(p)||a==null||a.level!=p.serverLevel()
            ||GuardianLoadouts.current(p).guardianClass()!=com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER
            ||a.packets.get(Channel.HUNTER_BLINK)!=expected
            ||expected.action()!=GuardianActionPacket.HUNTER_BLINK
            ||expected.duration()!=HunterActionRules.BLINK_TICKS
            ||p.level().getGameTime()-expected.start()<expected.duration())return;
        a.packets.remove(Channel.HUNTER_BLINK);
        var stop=new GuardianActionPacket(p.getId(),GuardianActionPacket.STOP,expected.start(),
            expected.duration(),0,0,expected.instance());
        a.stops.put(Channel.HUNTER_BLINK,stop);send(p,stop);
    }
    /** Authoritative lifecycle barrier: retire all casts allocated through this server event. */
    public static void clear(ServerPlayer p){
        if(!mayPublish(p)){actors.remove(p);return;}
        var a=actor(p);a.packets.clear();a.stops.clear();
        a.barrier=new GuardianActionPacket(p.getId(),GuardianActionPacket.CLEAR_ALL,p.level().getGameTime(),0,0,0,
            GuardianActionIdentity.of(allocate(),publish()));
        send(p,a.barrier);
    }
    /** Read-only replay, including controls missed while the observer was outside tracking range. */
    public static java.util.List<GuardianActionPacket> trackingPackets(ServerPlayer p){
        var a=actors.get(p);if(!mayPublish(p)||a==null||a.level!=p.serverLevel())return java.util.List.of();
        var result=new java.util.ArrayList<GuardianActionPacket>();
        if(a.barrier!=null)result.add(a.barrier);result.addAll(a.stops.values());
        long now=p.level().getGameTime();
        for(var packet:a.packets.values())if((double)now-packet.start()>=-2&&(double)now-packet.start()<packet.duration())result.add(packet);
        result.sort(java.util.Comparator.comparingLong(packet->GuardianActionIdentity.publication(packet.instance())));
        return java.util.List.copyOf(result);
    }
    @net.neoforged.bus.api.SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer viewer&&e.getTarget() instanceof ServerPlayer p)
            for(var packet:trackingPackets(p))NetworkHandler.sendToClientPlayer(packet.publishedAt(p.level().getGameTime()),viewer);
    }
    static void forgetAll(){actors.clear();} // allocator intentionally stays monotonic across integrated sessions
    private GuardianActionAuthority(){}
}
