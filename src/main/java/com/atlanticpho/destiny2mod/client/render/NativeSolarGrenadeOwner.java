package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.SolarGrenadeLifecyclePacket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** One MC Solar Grenade cast owns its actual assembled nodes until their server lifecycle ends.
 * This receiver does not enable the incomplete source renderer or draw substitute effects. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSolarGrenadeOwner {
    public record Identity(int owner,long cast) {}
    public record Snapshot(Identity identity,SolarGrenadeLifecyclePacket cast,SolarGrenadeLifecyclePacket release,
            SolarGrenadeLifecyclePacket field,boolean castEnded,boolean stopped,Vec3 currentProjectilePoint,
            Vec3 currentProjectileVelocity,boolean projectileTracked) {}
    enum Scope { CAST,PROJECTILE,FIELD,RELATED }
    private record Seen(long lastTick,long retainUntil,boolean terminal) {}
    private static final class Allocation {
        final Scope scope;final NativeSolarSequenceAssembly assembly;final NativeSolarChildActors children;
        final java.util.LinkedHashSet<Integer> enabledSequences=new java.util.LinkedHashSet<>();
        Allocation(Scope scope,NativeSolarSequenceAssembly assembly,NativeSolarChildActors children) {
            this.scope=scope;this.assembly=assembly;this.children=children;
        }
    }
    private static final class Cast {
        final Identity identity;final Map<Integer,SolarGrenadeLifecyclePacket> phases=new LinkedHashMap<>();
        final Map<Long,Allocation> allocations=new LinkedHashMap<>();
        long lastFrame=Long.MIN_VALUE;boolean ended,stopped;
        Cast(Identity actualIdentity){identity=actualIdentity;}
    }
    private static final int LIMIT=256;
    private static final Map<Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<Identity,Seen> SEEN=new LinkedHashMap<>();
    private static ClientLevel level;

    public static void receive(SolarGrenadeLifecyclePacket p) {
        sync();if(level==null||!valid(p))return;
        var key=new Identity(p.ownerId(),p.castIdentity());var seen=SEEN.get(key);
        boolean terminal=p.phase()==SolarGrenadeLifecyclePacket.STOP
                ||p.phase()==SolarGrenadeLifecyclePacket.CAST_END&&!p.released();
        if(seen!=null&&seen.terminal())return;
        if(!CASTS.containsKey(key)&&CASTS.size()>=LIMIT)retire(CASTS.values().iterator().next());
        var cast=CASTS.computeIfAbsent(key,Cast::new);
        var old=cast.phases.get(p.phase());
        if(old!=null&&p.serverTick()<=old.serverTick())return;
        cast.phases.put(p.phase(),p);
        if(!SEEN.containsKey(key)&&SEEN.size()>=1024)SEEN.remove(SEEN.keySet().iterator().next());
        SEEN.put(key,new Seen(seen==null?p.serverTick():Math.max(seen.lastTick(),p.serverTick()),level.getGameTime()+1240,terminal));
        if(p.phase()==SolarGrenadeLifecyclePacket.CAST_END) {
            cast.ended=true;
            if(terminal){cast.stopped=true;retire(cast);}
            //A released projectile or field survives normal animation completion.
        } else if(p.phase()==SolarGrenadeLifecyclePacket.FIELD) {
            //The same-tick factory must copy the actual pending95B99 values
            //before the projectile's graph/scope is unlinked. Retirement runs
            //after that creation and before any source frame/draw advances.
        }
        else if(terminal){cast.stopped=true;retire(cast);}
    }
    /**Same live allocation is retained by Work16/29, graph/frame samplers and draw collectors. */
    static void attachOriginalAssembly(Identity identity,Scope scope,NativeSolarSequenceAssembly assembly,
                                       NativeSolarChildActors actualChildren) {
        sync();var cast=Objects.requireNonNull(CASTS.get(identity),"Actual server cast is not live");
        if(cast.stopped||SEEN.get(identity).terminal())throw new IllegalStateException("Terminal cast cannot acquire an actor");
        if(scope==Scope.CAST&&cast.ended)throw new IllegalStateException("Original cast presentation already ended");
        int packetPhase=switch(scope){case CAST->SolarGrenadeLifecyclePacket.CAST;case PROJECTILE->SolarGrenadeLifecyclePacket.RELEASE;case FIELD->SolarGrenadeLifecyclePacket.FIELD;case RELATED->-1;};
        if(packetPhase!=-1) {
            var accepted=cast.phases.get(packetPhase);
            if(accepted==null||accepted.deadline()<=level.getGameTime())
                throw new IllegalStateException("Actual server phase has not started or already expired");
        }
        if(scope==Scope.PROJECTILE&&cast.phases.containsKey(SolarGrenadeLifecyclePacket.FIELD))
            throw new IllegalStateException("Original projectile already reached its field");
        long allocation=assembly.originalNode().actor().allocation();
        if(cast.allocations.putIfAbsent(allocation,new Allocation(Objects.requireNonNull(scope),assembly,
                Objects.requireNonNull(actualChildren)))!=null)throw new IllegalArgumentException("Source allocation is already attached");
    }
    /**MC job adapter for actualenableOriginalComponentJobs; no native thread ID or pool handle is copied. */
    static void enableOriginalSequence(Identity identity,long allocation,int sequence,boolean enabled) {
        var entry=Objects.requireNonNull(Objects.requireNonNull(CASTS.get(identity)).allocations.get(allocation));
        entry.assembly.require(sequence);
        if(enabled)entry.enabledSequences.add(sequence);else entry.enabledSequences.remove(sequence);
    }
    static List<NativeSolarSequenceAssembly> originalAssemblies(Identity identity) {
        sync();var cast=CASTS.get(identity);if(cast==null)return List.of();
        return cast.allocations.values().stream().map(a->a.assembly).toList();
    }
    public static List<Snapshot> snapshots() {
        sync();if(level==null)return List.of();var result=new ArrayList<Snapshot>();
        for(var c:CASTS.values()) {
            var latest=latestPhase(c);if(latest==null||latest.deadline()<=level.getGameTime())continue;
            var release=c.phases.get(SolarGrenadeLifecyclePacket.RELEASE);
            var entity=release==null?null:level.getEntity(release.projectileId());
            boolean tracked=entity instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile
                    &&projectile.inventoryHash()==SolarGrenadeLifecyclePacket.INVENTORY_HASH
                    &&projectile.birthGameTime()==release.serverTick();
            result.add(new Snapshot(c.identity,c.phases.get(SolarGrenadeLifecyclePacket.CAST),release,
                    c.phases.get(SolarGrenadeLifecyclePacket.FIELD),c.ended,c.stopped,
                    tracked?entity.position():release==null?null:release.position(),tracked?entity.getDeltaMovement():null,tracked));
        }
        return result;
    }
    private static SolarGrenadeLifecyclePacket latestPhase(Cast cast) {
        var latest=cast.phases.get(SolarGrenadeLifecyclePacket.FIELD);
        if(latest==null)latest=cast.phases.get(SolarGrenadeLifecyclePacket.RELEASE);
        if(latest==null)latest=cast.phases.get(SolarGrenadeLifecyclePacket.CAST);
        return latest;
    }
    private static boolean valid(SolarGrenadeLifecyclePacket p) {
        return p.ownerId()>=0&&p.castIdentity()>0&&p.phase()>=0&&p.phase()<=SolarGrenadeLifecyclePacket.STOP
                &&p.serverTick()>=0&&p.deadline()>=p.serverTick()&&p.deadline()-p.serverTick()<=1200
                &&p.serverTick()-level.getGameTime()<=1200&&p.projectileId()>=-1&&p.fieldIdentity()>=0
                &&point(p.position())&&vector(p.direction())&&vector(p.normal())&&Float.isFinite(p.radius())&&p.radius()>=0&&p.radius()<=16
                &&(p.phase()!=SolarGrenadeLifecyclePacket.RELEASE||p.projectileId()>=0&&p.released())
                &&(p.phase()!=SolarGrenadeLifecyclePacket.FIELD||p.fieldIdentity()>0&&p.released());
    }
    private static boolean point(Vec3 p) { return vectorFinite(p)&&Math.abs(p.x)<=30_000_000&&Math.abs(p.y)<=30_000_000&&Math.abs(p.z)<=30_000_000; }
    private static boolean vector(Vec3 p) { return vectorFinite(p)&&p.lengthSqr()<=256; }
    private static boolean vectorFinite(Vec3 p) { return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z); }
    private static void sync() {
        var current=Minecraft.getInstance().level;
        if(level!=current){for(var c:List.copyOf(CASTS.values()))retire(c);CASTS.clear();SEEN.clear();level=current;}
    }
    private static void retireScope(Cast cast,Scope scope) {
        for(var a:List.copyOf(cast.allocations.values()))if(a.scope==scope)retireAllocation(cast,a);
    }
    private static void retireAllocation(Cast cast,Allocation allocation) {
        var node=allocation.assembly.originalNode();
        //An ordinary entity owns its related component allocations too. Destroy all their Work
        //states before the shared container retires the entity, rather than leaving stale jobs.
        for(var entry:List.copyOf(cast.allocations.values())) {
            var other=entry.assembly.originalNode();
            if(entry!=allocation&&(!node.ownsOriginalEntity()||entry.children!=allocation.children
                    ||other.originalEntity2C()!=node.originalEntity2C()))continue;
            for(var sequence:entry.assembly.originalSequences())sequence.destroyOriginal10Ec610();
            cast.allocations.remove(other.actor().allocation());
        }
        if(!node.actor().retired())allocation.children.retireOriginalActor(node.actor().sourceId());
    }
    private static void retire(Cast cast) {
        for(var a:List.copyOf(cast.allocations.values()))retireAllocation(cast,a);
        CASTS.remove(cast.identity,cast);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
        sync();if(level==null)return;long now=level.getGameTime();
        NativeSolarGrenadeFactory.beforeMcTick(level,snapshots());
        SEEN.values().removeIf(s->now>=s.retainUntil());
        for(var c:List.copyOf(CASTS.values())) {
            if(c.ended)retireScope(c,Scope.CAST);
            if(c.phases.containsKey(SolarGrenadeLifecyclePacket.FIELD))retireScope(c,Scope.PROJECTILE);
            //MC client time synchronization can move gameTime backwards.
            //Keep a high-water mark: never feed a negative delta or replay
            //the same source interval when the clock catches up.
            if(c.lastFrame!=Long.MIN_VALUE&&now<=c.lastFrame)continue;
            long previous=c.lastFrame;c.lastFrame=now;
            var latest=latestPhase(c);
            if(latest==null)latest=c.phases.get(SolarGrenadeLifecyclePacket.CAST_END);
            if(now>=latest.deadline()){retire(c);continue;}
            if(previous==Long.MIN_VALUE)continue;
            float seconds=NativeSolarMcClock.seconds(now-previous);
            long delta=NativeSolarMcClock.sourceTicks(now-previous);
            long sourceNow=NativeSolarMcClock.sourceTicks(now);
            for(var a:List.copyOf(c.allocations.values())) {
                if(a.assembly.originalNode().actor().retired()) {
                    c.allocations.remove(a.assembly.originalNode().actor().allocation());continue;
                }
                a.assembly.originalNode().graphOwner().updateOriginalFrame((float)now/20.0f,seconds);
                for(int sequence:List.copyOf(a.enabledSequences))a.assembly.frameOriginal9479(sequence,delta,sourceNow);
            }
        }
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) {
        for(var c:List.copyOf(CASTS.values()))retire(c);CASTS.clear();SEEN.clear();level=null;
    }
    private NativeSolarGrenadeOwner(){}
}
