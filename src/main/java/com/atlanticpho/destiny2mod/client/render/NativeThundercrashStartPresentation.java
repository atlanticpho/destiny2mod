package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.NativeThundercrashPhasePacket;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;

/** Network entry for the complete paid Thundercrash, including independent
 * tails. Resource preparation belongs to NativeSolarResourceGeneration. */
public final class NativeThundercrashStartPresentation {
    private record Key(UUID owner,long paid){}
    private static final class Accepted {
        final AbstractClientPlayer owner;
        final NativeThundercrashPhases events;
        final NativeSkillCastClock clock;
        NativeThundercrashOwner runtime;
        Accepted(AbstractClientPlayer owner,NativeThundercrashPhasePacket packet){
            this.owner=owner;events=new NativeThundercrashPhases(packet);
            clock=new NativeSkillCastClock(packet.rootStart(),packet.publishedTick(),NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
        }
        Accepted(Accepted previous){
            owner=previous.owner;clock=previous.clock;
            events=new NativeThundercrashPhases(previous.events.latest(),true);
        }
    }
    private static final Map<UUID,Long> completed=new HashMap<>();
    private static final Map<Key,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static ClientLevel level;
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeThundercrashEffects source;
    private static NativeFistsMcAudioPlayback.PreparedSource audio;
    static boolean enabled(){return NativeThundercrashStartSourceAssetPins.RUNTIME_ADMITTED;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var entry:ACCEPTED.values())if(entry.runtime!=null)entry.runtime.close();ACCEPTED.clear();completed.clear();level=actual;}}
    public static void receivePhase(NativeThundercrashPhasePacket packet){
        sync();if(level==null)return;
        if(!(level.getEntity(packet.ownerId()) instanceof AbstractClientPlayer owner)||!owner.getUUID().equals(packet.ownerUuid()))return;
        var key=new Key(packet.ownerUuid(),GuardianActionIdentity.cast(packet.paidIdentity()));
        var accepted=ACCEPTED.get(key);
        if(accepted==null){
            if(packet.phase()>=NativeThundercrashPhasePacket.END||owner.isRemoved()||!owner.isAlive())return;
            if(key.paid()<=completed.getOrDefault(key.owner(),0L))return;
            ACCEPTED.put(key,new Accepted(owner,packet));
        }else if(accepted.owner==owner&&accepted.events.accept(packet))
            accepted.clock.observePublication(packet.publishedTick(),NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
    }
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||actual!=level)return()->{};
        // Resource reloading does not replay expired one-shot Works. The latest
        // authoritative publication is retained only for a still-active owner.
        var saved=new LinkedHashMap<Key,Accepted>();var done=Map.copyOf(completed);
        for(var row:ACCEPTED.entrySet()){var old=row.getValue();var packet=old.events.latest();
            if(packet.phase()<NativeThundercrashPhasePacket.END)saved.put(row.getKey(),old.runtime==null?old:new Accepted(old));
        }
        return()->{if(Minecraft.getInstance().level==actual){level=actual;ACCEPTED.putAll(saved);completed.putAll(done);}};
    }
    static void install(NativeSolarGrenadeFactory.Resources value,NativeThundercrashEffects prepared,NativeFistsMcAudioPlayback.PreparedSource sounds){
        var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();resources=value;source=prepared;audio=sounds;
        for(var clip:sounds.clips().values())clip.bind(com.atlanticpho.destiny2mod.ability.ArcSuperSelection.inventory(
                com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,1));
        SkillAudioMedia.publish(sounds.clips().values());
    }
    static void clear(){if(audio!=null)SkillAudioMedia.retire(audio.clips().values());for(var entry:ACCEPTED.values())if(entry.runtime!=null)entry.runtime.close();ACCEPTED.clear();completed.clear();level=null;resources=null;source=null;audio=null;}
    static boolean hasPendingOrLive(){return !ACCEPTED.isEmpty();}
    static List<NativeThundercrashOwner> liveCasts(float partial){
        sync();if(resources==null||level==null)return List.of();
        var live=new ArrayList<NativeThundercrashOwner>();
        for(var row:List.copyOf(ACCEPTED.entrySet())){
            var entry=row.getValue();
            if(entry.owner.isRemoved()||!entry.owner.isAlive()||level.getEntity(entry.owner.getId())!=entry.owner){if(entry.runtime!=null)entry.runtime.close();ACCEPTED.remove(row.getKey());completed.merge(row.getKey().owner(),row.getKey().paid(),Math::max);continue;}
            if(entry.runtime==null)entry.runtime=new NativeThundercrashOwner(entry.owner,entry.events,resources,source,audio,entry.clock);
            entry.runtime.advance();
            if(entry.runtime.released()){entry.runtime.close();ACCEPTED.remove(row.getKey());completed.merge(row.getKey().owner(),row.getKey().paid(),Math::max);}else live.add(entry.runtime);
        }
        return List.copyOf(live);
    }
    static long activePaid(AbstractClientPlayer owner){sync();for(var entry:ACCEPTED.entrySet())if(entry.getValue().owner==owner)return entry.getKey().paid();return 0;}
    public static List<Map<String,Object>> snapshot(){sync();return ACCEPTED.values().stream().map(e->e.runtime==null?Map.<String,Object>of("owner",e.owner.getId(),"pending_events",e.events.pendingCount(),"retired",false):e.runtime.snapshot()).toList();}
    private NativeThundercrashStartPresentation(){}
}
