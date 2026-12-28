package com.atlanticpho.destiny2mod.ability;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;

/** Server-thread ownership shared by every Guardian skill, including cross-skill replacements. */
final class GuardianPlayerInstances {
    private static final Map<UUID,WeakReference<ServerPlayer>> current=new HashMap<>();
    private static final WeakIdentitySet<ServerPlayer> retired=new WeakIdentitySet<>();
    private static ServerPlayer connected(ServerPlayer p){return p.server.getPlayerList().getPlayer(p.getUUID());}
    static boolean canPublish(ServerPlayer p){
        if(retired.contains(p))return false;
        var connected=connected(p);if(connected!=null&&connected!=p)return false;
        var reference=current.get(p.getUUID());var owner=reference==null?null:reference.get();
        return owner==null||owner==p;
    }
    static boolean claim(ServerPlayer p){
        if(retired.contains(p))return false;
        var connected=connected(p);
        if(connected!=null&&connected!=p){
            retired.add(p);GuardianAbilities.retirePlayer(p,false);return false;
        }
        var reference=current.get(p.getUUID());var previous=reference==null?null:reference.get();
        if(previous!=p){
            current.put(p.getUUID(),new WeakReference<>(p));
            if(previous!=null){
                retired.add(previous);
                // No skill on p has started yet: old UUID-owned deployed barriers are still old.
                GuardianAbilities.retirePlayer(previous,true);
                GuardianAbilities.clearAdoptedTransients(p);
            }
        }
        return true;
    }
    static void release(ServerPlayer p){
        var reference=current.get(p.getUUID());
        if(reference!=null&&reference.get()==p)current.remove(p.getUUID(),reference);
        retired.add(p);
    }
    static void clear(){current.clear();retired.clear();}
    private GuardianPlayerInstances(){}
}
