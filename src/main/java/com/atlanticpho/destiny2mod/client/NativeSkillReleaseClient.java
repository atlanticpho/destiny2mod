package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianSkillReleasePacket;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** A release retires only the held prop of that actor, skill and server cast.
 * It neither schedules gameplay nor hides the already flying world entity. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSkillReleaseClient {
    // All action STARTs are bounded to 240 ticks. Keep pending releases longer
    // than that to support release-before-START and late tracking replay.
    private static final int KEEP_TICKS=260,MAX_CASTS_PER_ACTOR=8,MAX_ACTORS=512;
    private record Release(long inventoryHash,long identity,long serverTick,long received,double receivedOrdinal) {}
    private static boolean ownClockInventory(long hash){return hash==4016776974L||hash==4016776973L;}
    private static final class Actor {
        WeakReference<AbstractClientPlayer> reference;
        long acceptedCast,releasedCast;
        final TreeMap<Long,Release> releases=new TreeMap<>();
        Actor(AbstractClientPlayer player){if(player!=null)reference=new WeakReference<>(player);}
    }
    private static final Map<Integer,Actor> actors=new HashMap<>();
    private static ClientLevel world;
    private static void updateWorld(ClientLevel level){if(world!=level){actors.clear();world=level;}}
    private static Actor actor(int entityId,AbstractClientPlayer player) {
        var old=actors.get(entityId);
        // A weak reference that once identified an actor may never bind a new
        // instance. Only a release received with no actor starts pending.
        if(old!=null&&old.reference!=null&&old.reference.get()!=player){actors.remove(entityId);old=null;}
        if(old==null) {
            if(actors.size()>=MAX_ACTORS)return null;
            old=new Actor(player);actors.put(entityId,old);
        }else if(old.reference==null&&player!=null)old.reference=new WeakReference<>(player);
        return old;
    }
    /** Called only after GuardianActionClient has accepted and installed START. */
    public static void started(AbstractClientPlayer player,long identity) {
        var mc=Minecraft.getInstance();updateWorld(mc.level);
        if(mc.level==null||player.level()!=mc.level||mc.level.getEntity(player.getId())!=player||!GuardianActionIdentity.valid(identity))return;
        var state=actor(player.getId(),player);if(state==null)return;
        state.acceptedCast=Math.max(state.acceptedCast,GuardianActionIdentity.cast(identity));
        state.releases.headMap(state.acceptedCast,false).clear();
        if(state.releases.containsKey(state.acceptedCast))state.releasedCast=state.acceptedCast;
    }
    public static void receive(GuardianSkillReleasePacket packet) {
        var mc=Minecraft.getInstance();updateWorld(mc.level);
        if(mc.level==null||packet.entityId()<0||!GuardianActionIdentity.valid(packet.castIdentity())
            ||packet.inventoryHash()<=0||packet.inventoryHash()>0xffffffffL||packet.serverTick()<0)return;
        var entity=mc.level.getEntity(packet.entityId());
        if(entity!=null&&!(entity instanceof AbstractClientPlayer))return;
        var player=entity instanceof AbstractClientPlayer p?p:null;
        if(player!=null&&(!player.isAlive()||player.isRemoved()))return;
        var state=actor(packet.entityId(),player);if(state==null)return;
        if(player!=null) {
            long current=GuardianActionClient.actionInstance(player);
            if(GuardianActionIdentity.valid(current))state.acceptedCast=Math.max(state.acceptedCast,GuardianActionIdentity.cast(current));
        }
        long cast=GuardianActionIdentity.cast(packet.castIdentity());
        if(cast<state.acceptedCast||cast==state.releasedCast)return;
        // A duplicate cannot refresh expiry or change the skill attached to a
        // cast. Separate future releases can arrive before their own STARTs.
        if(state.releases.containsKey(cast))return;
        if(cast==state.acceptedCast)state.releasedCast=cast;
        state.releases.put(cast,new Release(packet.inventoryHash(),packet.castIdentity(),packet.serverTick(),mc.level.getGameTime(),
            ownClockInventory(packet.inventoryHash())?NativeSkillClientClock.receiptOrdinal():Double.NaN));
        while(state.releases.size()>MAX_CASTS_PER_ACTOR)state.releases.pollFirstEntry();
        com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets.prepareTrackedProp(packet.inventoryHash());
        com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.stasisRelease(player,packet.castIdentity(),packet.inventoryHash());
        com.atlanticpho.destiny2mod.client.render.NativeVoidGrenadeAudio.release(player,packet.inventoryHash(),cast);
        if(player!=null&&(com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.voidSuper(packet.inventoryHash())
                ||packet.inventoryHash()==2028772231L||packet.inventoryHash()==2021620139L
                ||packet.inventoryHash()==3683904166L||packet.inventoryHash()==2625980631L))
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.superReleased(player,packet.castIdentity(),packet.inventoryHash());
    }
    private static Release currentRelease(AbstractClientPlayer player,long inventoryHash) {
        var mc=Minecraft.getInstance();updateWorld(mc.level);
        if(inventoryHash<=0||mc.level==null||player.level()!=mc.level||mc.level.getEntity(player.getId())!=player)return null;
        long current=GuardianActionClient.actionInstance(player);if(!GuardianActionIdentity.valid(current))return null;
        var state=actors.get(player.getId());
        if(state==null)return null;
        if(state.reference==null)state.reference=new WeakReference<>(player);
        else if(state.reference.get()!=player){actors.remove(player.getId());return null;}
        var release=state.releases.get(GuardianActionIdentity.cast(current));
        return release!=null&&com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.heldPropFamily(release.inventoryHash())
            ==com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.heldPropFamily(inventoryHash)?release:null;
    }
    /** Evidence of the actual authority packet, independent of presentation time. */
    public static boolean releaseReceived(AbstractClientPlayer player,long inventoryHash) {
        return currentRelease(player,inventoryHash)!=null;
    }
    /** Actual authority event time for same-cast development diagnostics. */
    public static long releaseServerTick(AbstractClientPlayer player,long inventoryHash) {
        var release=currentRelease(player,inventoryHash);return release==null?-1:release.serverTick();
    }
    public static boolean released(AbstractClientPlayer player,long inventoryHash) {
        var release=currentRelease(player,inventoryHash);
        if(inventoryHash==375052471L)return NativeBladeBarrageSalvoClient.heldReleased(player,release!=null);
        if(release==null)return false;
        int action=GuardianActionClient.actionKind(player);
        if(release.inventoryHash()==inventoryHash
                &&(action==179&&inventoryHash==4016776973L||action==180&&inventoryHash==4016776974L)) {
            // These two actions and their source Works share the publication-
            // anchored continuous clock. An early authority receipt must not
            // hide an actually rendered pre-release pose. Consume the real
            // event timestamp; do not derive it from a clip percentage.
            var mc=Minecraft.getInstance();
            return NativeSkillClientClock.serverTicks(player.getId(),GuardianActionClient.actionInstance(player),
                mc.getTimer().getGameTimeDeltaPartialTick(false))+1e-8>=release.serverTick();
        }
        // Preserve the existing receipt policy of all other accepted skills.
        return true;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event) {
        var mc=Minecraft.getInstance();updateWorld(mc.level);if(mc.level==null)return;
        long now=mc.level.getGameTime();
        actors.entrySet().removeIf(entry->{
            var state=entry.getValue();var entity=mc.level.getEntity(entry.getKey());
            if(state.reference!=null) {
                var player=state.reference.get();
                if(player==null||entity!=player||!player.isAlive()||player.isRemoved()||player.level()!=mc.level)return true;
            }else if(entity instanceof AbstractClientPlayer player)state.reference=new WeakReference<>(player);
            else if(entity!=null)return true;
            state.releases.values().removeIf(release->{double age=ownClockInventory(release.inventoryHash())
                ?NativeSkillClientClock.receiptOrdinal()-release.receivedOrdinal():(double)now-release.received();return age< -2||age>=KEEP_TICKS;});
            // Keep START ordering for the lifetime of the tracked actor, even without a release.
            return state.acceptedCast==0&&state.releases.isEmpty();
        });
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){actors.clear();world=null;}
    private NativeSkillReleaseClient(){}
}
