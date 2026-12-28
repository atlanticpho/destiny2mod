package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.ThrowingHammerLifecyclePacket;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Server-owned association through flight, actual contact, pickup and removal.
 * Numerical transport/energy/damage remain the existing explicit MC profile. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeThrowingHammerEvents {
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final ServerPlayer owner;final ServerLevel level;final long identity;long deadline,contactTick=-1;
        final Map<Integer,ThrowingHammerLifecyclePacket> phases=new LinkedHashMap<>();
        int projectile=-1;boolean released,entityContact,naturalEnd;
        Cast(ServerPlayer p,long id,long deadline){owner=p;level=p.serverLevel();identity=id;this.deadline=deadline;}
    }
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();

    public static void accepted(ServerPlayer owner,long identity,long start,int duration){
        var profile=NativeMeleeGameplay.profile(ThrowingHammerLifecyclePacket.INVENTORY_HASH);
        if(profile==null||identity<=0)return;var key=new Key(owner.getUUID(),identity);if(ACTIVE.containsKey(key))return;

        var c=new Cast(owner,identity,start+duration+profile.payload().lifetimeTicks()+20L);ACTIVE.put(key,c);
        publish(c,ThrowingHammerLifecyclePacket.CAST,start,start+duration,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO);
    }
    private static Cast find(GuardianSkillProjectileEntity p){
        if(p.inventoryHash()!=ThrowingHammerLifecyclePacket.INVENTORY_HASH||!(p.getOwner() instanceof ServerPlayer owner))return null;
        var c=ACTIVE.get(new Key(owner.getUUID(),p.castIdentity()));return c!=null&&c.owner==owner&&c.level==p.level()?c:null;
    }
    public static void released(GuardianSkillProjectileEntity p){var c=find(p);if(c==null||c.released)return;c.released=true;c.projectile=p.getId();
        publish(c,ThrowingHammerLifecyclePacket.RELEASE,p.level().getGameTime(),p.birthGameTime()+p.payload().lifetimeTicks(),p.position(),p.launchDirection(),Vec3.ZERO);}
    public static void contact(GuardianSkillProjectileEntity p,Entity direct,Vec3 point,Vec3 normal){var c=find(p);if(c==null||c.phases.containsKey(ThrowingHammerLifecyclePacket.CONTACT))return;
        c.entityContact=direct!=null;c.contactTick=p.level().getGameTime();c.deadline=c.contactTick+300;
        publish(c,ThrowingHammerLifecyclePacket.CONTACT,c.contactTick,c.contactTick+200,point,p.launchDirection(),normal);}
    /** After actual contact, C34286 owns its independent10s source lifetime,
     * including MC rebounds. Historical method name kept for compatibility;
     * the240tick flight budget must not truncate a late contact. */
    public static boolean ownsRestingLifetime(GuardianSkillProjectileEntity p){var c=find(p);return c!=null&&c.contactTick>=0&&!c.naturalEnd;}
    public static void castEnded(ServerPlayer owner,long identity,boolean released){var key=new Key(owner.getUUID(),identity);var c=ACTIVE.get(key);if(c==null||c.owner!=owner)return;
        long now=c.level.getGameTime();publish(c,ThrowingHammerLifecyclePacket.CAST_END,now,now,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO);
        if(!released&&!c.released)stop(key,c,ThrowingHammerLifecyclePacket.STOP);}
    public static void recovered(GuardianSkillProjectileEntity p){var c=find(p);if(c!=null)stop(new Key(c.owner.getUUID(),c.identity),c,ThrowingHammerLifecyclePacket.RECOVERED);}
    public static void removed(GuardianSkillProjectileEntity p,String reason){var c=find(p);if(c!=null&&!c.naturalEnd)stop(new Key(c.owner.getUUID(),c.identity),c,ThrowingHammerLifecyclePacket.STOP);}
    private static void stop(Key key,Cast c,int phase){var last=c.phases.values().stream().reduce((a,b)->b).orElseThrow();long now=c.level.getGameTime();
        publish(c,phase,now,now,last.position(),last.direction(),last.normal());ACTIVE.remove(key,c);}
    private static void publish(Cast c,int phase,long now,long deadline,Vec3 position,Vec3 direction,Vec3 normal){
        var p=new ThrowingHammerLifecyclePacket(c.owner.getId(),c.identity,phase,now,deadline,c.projectile,position,direction,normal,c.released,c.entityContact);c.phases.put(phase,p);

        for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(position)<96*96){
            if(phase!=ThrowingHammerLifecyclePacket.CAST)for(var q:c.phases.values())if(q.phase()!=phase)send(viewer,q);
            send(viewer,p);
        }
    }
    private static void send(ServerPlayer viewer,ThrowingHammerLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(ThrowingHammerLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p,viewer);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){
        if(!(e.getEntity() instanceof ServerPlayer viewer))return;
        for(var c:ACTIVE.values())if(c.level==viewer.serverLevel()&&(e.getTarget()==c.owner||e.getTarget().getId()==c.projectile))for(var p:c.phases.values())send(viewer,p);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){for(var row:List.copyOf(ACTIVE.entrySet())){var c=row.getValue();long now=c.level.getGameTime();
        if(!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner)){stop(row.getKey(),c,ThrowingHammerLifecyclePacket.STOP);continue;}
        if(now>=c.deadline){
            // The real10s event already removed the carrier. This transport
            // history deadline must not truncate independent source CPU tails
            // (C3427C permits6.05s after its head stops). Actual owner removal
            // above still cancels immediately; incomplete casts keep STOP.
            if(c.naturalEnd)ACTIVE.remove(row.getKey(),c);else stop(row.getKey(),c,ThrowingHammerLifecyclePacket.STOP);
            continue;
        }
        if(c.contactTick<0||c.naturalEnd)continue;
        var hit=c.phases.get(ThrowingHammerLifecyclePacket.CONTACT);
        // C34286 group3 and group4 are parallel, not additive: wait1 and wait9.5.
        sourcePhase(c,ThrowingHammerLifecyclePacket.MARKER,c.contactTick+20,now,hit);
        sourcePhase(c,ThrowingHammerLifecyclePacket.TERMINAL_BURST,c.contactTick+190,now,hit);
        if(now>=c.contactTick+200){
            // C34299's own Work29 starts .5s after its child was created.
            if(!c.phases.containsKey(ThrowingHammerLifecyclePacket.TERMINAL_DAMAGE)){
                var projectile=c.level.getEntity(c.projectile);
                    var carrier=projectile instanceof GuardianSkillProjectileEntity p&&find(p)==c?p:null;
                NativeThrowingHammerDamage.terminal(c.owner,c.identity,carrier==null?hit.position():carrier.position(),carrier==null?hit.normal():carrier.surfaceNormal(),carrier);
                sourcePhase(c,ThrowingHammerLifecyclePacket.TERMINAL_DAMAGE,c.contactTick+200,now,hit);
            }
            c.naturalEnd=true;sourcePhase(c,ThrowingHammerLifecyclePacket.NATURAL_END,c.contactTick+200,now,hit);
                var projectile=c.level.getEntity(c.projectile);if(projectile instanceof GuardianSkillProjectileEntity p&&find(p)==c)p.discard();
        }
    }}
    private static void sourcePhase(Cast c,int phase,long selectedTick,long now,ThrowingHammerLifecyclePacket hit){
        if(now>=selectedTick&&!c.phases.containsKey(phase)){
            // A contact starts the source clock; it does not plant the MC
            // carrier at that first point. Marker/terminal events read its
            // actual later position after physical bounces and falling.
            var entity=c.level.getEntity(c.projectile);
            var carrier=entity instanceof GuardianSkillProjectileEntity p&&find(p)==c?p:null;
            Vec3 point=carrier==null?hit.position():carrier.position();
            Vec3 direction=carrier!=null&&carrier.getDeltaMovement().lengthSqr()>1e-8?carrier.getDeltaMovement().normalize():hit.direction();
            publish(c,phase,selectedTick,c.deadline,point,direction,carrier==null?hit.normal():carrier.surfaceNormal());
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeThrowingHammerEvents(){}
}
