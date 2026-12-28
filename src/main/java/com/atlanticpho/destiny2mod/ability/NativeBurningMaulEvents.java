package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Authority-only lifecycle witnesses from the existing normal paid super.
 * This does not convert its current MC attacks into native graph inputs. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBurningMaulEvents {
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long id,start,deadline;final int maximum;
        final Map<Long,BurningMaulLifecyclePacket> events=new LinkedHashMap<>();
        final Map<String,BurningMaulActorPacket> actors=new LinkedHashMap<>();int ordinal,remaining;boolean ended;
        Cast(ServerPlayer p,GuardianActionPacket a,int maximum){owner=p;level=p.serverLevel();id=a.instance();start=a.start();this.maximum=maximum;remaining=maximum;deadline=start+maximum+400;}
    }
    private static final Map<Key,Cast> CASTS=new LinkedHashMap<>();

    public static void actor(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack,int stage,int definition,int ordinal,
            net.minecraft.world.phys.Vec3 point,net.minecraft.world.phys.Vec3 forward,net.minecraft.world.phys.Vec3 normal){
        var c=find(owner,attack.parent());if(c==null||c.ended)return;
        var key=attack.identity()+":"+stage+":"+definition+":"+ordinal;if(c.actors.containsKey(key))return;
        long tick=c.level.getGameTime();var packet=new BurningMaulActorPacket(owner.getId(),c.id,attack.identity(),attack.action(),stage,definition,ordinal,tick,tick,point,forward,normal);
        c.actors.put(key,packet);

        for(var viewer:c.level.players())if(viewer==owner||viewer.distanceToSqr(point)<96*96)sendActor(viewer,packet);
    }
    private static void sendActor(ServerPlayer viewer,BurningMaulActorPacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(BurningMaulActorPacket.TYPE))NetworkHandler.sendToClientPlayer(p.publishedAt(viewer.serverLevel().getGameTime()),viewer);}
    public static void accepted(ServerPlayer owner,GuardianActionPacket action,int maximum){
        if(action==null||action.action()!=119||action.instance()<=0||maximum<=0)return;
        var key=new Key(owner.getUUID(),action.instance());if(CASTS.containsKey(key))return;
        if(CASTS.size()>=256){var oldest=CASTS.entrySet().iterator().next();stop(oldest.getKey(),oldest.getValue());}
        var c=new Cast(owner,action,maximum);CASTS.put(key,c);publish(c,BurningMaulLifecyclePacket.CAST,-1,c.start);
    }
    private static Cast find(ServerPlayer owner,long cast){var c=CASTS.get(new Key(owner.getUUID(),cast));return c!=null&&c.level==owner.serverLevel()?c:null;}
    public static void held(ServerPlayer owner,long cast,int remaining){var c=find(owner,cast);if(c!=null&&!c.ended){c.remaining=remaining;publish(c,BurningMaulLifecyclePacket.HELD,-1,c.level.getGameTime());}}
    public static void attack(ServerPlayer owner,long cast,int remaining,boolean secondary){var c=find(owner,cast);if(c!=null&&!c.ended){c.remaining=remaining;publish(c,secondary?BurningMaulLifecyclePacket.SECONDARY:BurningMaulLifecyclePacket.PRIMARY,c.ordinal++,c.level.getGameTime());}}
    public static void castEnded(ServerPlayer owner,long cast,boolean released){var c=find(owner,cast);if(c==null)return;
        if(!released){stop(new Key(owner.getUUID(),cast),c);return;}publish(c,BurningMaulLifecyclePacket.CAST_END,-1,c.level.getGameTime());}
    public static void ended(ServerPlayer owner,long cast,boolean invalid){var c=find(owner,cast);if(c==null||c.ended)return;
        if(invalid){stop(new Key(owner.getUUID(),cast),c);return;}c.ended=true;c.remaining=0;publish(c,BurningMaulLifecyclePacket.END,-1,c.level.getGameTime());}
    private static void publish(Cast c,int phase,int ordinal,long tick){
        long key=Integer.toUnsignedLong(phase)<<32|Integer.toUnsignedLong(ordinal);if(c.events.containsKey(key))return;
        var p=new BurningMaulLifecyclePacket(c.owner.getId(),c.id,phase,ordinal,tick,Math.max(tick,c.deadline),c.owner.getEyePosition(),c.owner.getLookAngle(),c.remaining,c.maximum,c.level.getGameTime());c.events.put(key,p);

        for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(c.owner)<96*96)c.delivery.publish(viewer,c.events.values(),p,NativeBurningMaulEvents::send);
    }
    private static void send(ServerPlayer viewer,BurningMaulLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(BurningMaulLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p.publishedAt(viewer.serverLevel().getGameTime()),viewer);}
    private static void publishStop(Cast c){c.remaining=0;publish(c,BurningMaulLifecyclePacket.STOP,-1,c.level.getGameTime());}
    private static void stop(Key key,Cast c){publishStop(c);CASTS.remove(key,c);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(e.getEntity()instanceof ServerPlayer viewer)for(var c:CASTS.values())if(c.level==viewer.serverLevel()&&e.getTarget()==c.owner){c.delivery.catchUp(viewer,c.events.values(),NativeBurningMaulEvents::send);for(var p:c.actors.values())sendActor(viewer,p);}}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        for(var it=CASTS.values().iterator();it.hasNext();){
            var c=it.next();
            if(c.level.getGameTime()>c.deadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner)){
                publishStop(c);
                it.remove();
            }
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){CASTS.clear();}
    private NativeBurningMaulEvents(){}
}
