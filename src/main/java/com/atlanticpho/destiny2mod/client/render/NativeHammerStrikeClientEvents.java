package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.HammerStrikeLifecyclePacket;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

/** Validated replayable world-event inbox. This is transport state and makes
 * no claim to render source assets before their selection is admitted. */
public final class NativeHammerStrikeClientEvents {
    private static ClientLevel level;
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,HammerStrikeLifecyclePacket>> EVENTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){EVENTS.clear();TOMBSTONES.clear();level=actual;}if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(HammerStrikeLifecyclePacket p){sync();if(level==null||p.ownerId()<0||p.castIdentity()<=0||p.phase()<0||p.phase()>5||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction()))return;var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;if(!EVENTS.containsKey(id)&&EVENTS.size()>=256)retire(EVENTS.keySet().iterator().next(),"capacity");EVENTS.computeIfAbsent(id,k->new LinkedHashMap<>()).putIfAbsent(p.phase(),p);if(p.phase()==HammerStrikeLifecyclePacket.STOP)retire(id,"server_stop");else if(p.phase()==HammerStrikeLifecyclePacket.CAST_END&&!p.released())retire(id,"pre_release_cancel");}
    static boolean hasPending(){return !EVENTS.isEmpty();}
    static Map<NativeSolarGrenadeOwner.Identity,Map<Integer,HammerStrikeLifecyclePacket>> snapshot(){sync();if(level==null)return Map.of();for(var e:List.copyOf(EVENTS.entrySet())){
            var owner=level.getEntity(e.getKey().owner());
            if(owner!=null&&(!owner.isAlive()||owner.isRemoved())){retire(e.getKey(),"owner_removed");continue;}
            long deadline=0;
            for(var packet:e.getValue().values())deadline=Math.max(deadline,packet.deadline());
            if(level.getGameTime()>deadline+140)retire(e.getKey(),"source_tail_watchdog");
        }
        var out=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,Map<Integer,HammerStrikeLifecyclePacket>>();EVENTS.forEach((k,v)->out.put(k,Map.copyOf(v)));return Map.copyOf(out);}

    static void retire(NativeSolarGrenadeOwner.Identity id,String reason){EVENTS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+300);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static void clear(){EVENTS.clear();TOMBSTONES.clear();level=null;}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeHammerStrikeClientEvents(){}
}
