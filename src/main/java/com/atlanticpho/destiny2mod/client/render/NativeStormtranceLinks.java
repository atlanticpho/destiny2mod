package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** MC placement for the current discharge. The projectile and chain actors consume
 * external slots 14 and 15. Their Work clocks, geometry and materials are authored. */
final class NativeStormtranceLinks {
    private static final class Link {
        final int target;
        final GuardianPoseSockets.Socket palm;
        NativeArcGrenadePhases.Phase phase;

        Link(int target, GuardianPoseSockets.Socket palm) {
            this.target = target;
            this.palm = palm;
        }
    }

    private final List<Link> links = new ArrayList<>();
    private int primary = -1;
    private long lastStrike = -1;
    private NativeSkillCastClock strikeClock;
    private NativeSkillCastClock aimClock;
    private Vec3 hitPoint;

    void strike(NativeArcAbilityAudioPacket packet) {
        if (packet.serverTick() < lastStrike) return;
        if (packet.phase() != NativeArcAbilityAudioPacket.DISCHARGE_TARGET) {
            clearLinks();
            if(packet.phase()==NativeArcAbilityAudioPacket.DISCHARGE_OFF){hitPoint=null;aimClock=null;}
            lastStrike = packet.serverTick();
            return;
        }
        double received = NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if (lastStrike == packet.serverTick() && primary == packet.targetId()) {
            strikeClock.observePublication(packet.publishedTick(), received);
            return;
        }
        clearLinks();
        lastStrike = packet.serverTick();
        primary = packet.targetId();
        strikeClock = new NativeSkillCastClock(packet.serverTick(), packet.publishedTick(), received);
        if(packet.dischargePoint()!=null){
            hitPoint=packet.dischargePoint();aimClock=strikeClock;
        }
        links.add(new Link(primary, GuardianPoseSockets.Socket.LEFT_PALM));
        links.add(new Link(primary, GuardianPoseSockets.Socket.RIGHT_PALM));
        for (int target : packet.chainTargets()) links.add(new Link(target, null));
    }

    void frame(AbstractClientPlayer caster, long cast, float partial) {
        if (links.isEmpty()) return;
        var primaryActor = caster.level().getEntity(primary);
        if (primaryActor == null) { stop(); return; }
        var mc = Minecraft.getInstance();
        boolean firstPerson = mc.getCameraEntity() == caster && mc.options.getCameraType().isFirstPerson();
        for (var link : links) {
            var target = caster.level().getEntity(link.target);
            if (target == null) {
                if (link.phase != null && !link.phase.closed) link.phase.stop();
                link.phase = null;
                continue;
            }
            Vec3 from;
            if (link.palm == null) {
                from = center(primaryActor, partial);
            } else {
                var view = firstPerson ? GuardianPoseSockets.View.FIRST_PERSON : GuardianPoseSockets.View.THIRD_PERSON;
                var socket = firstPerson
                        ? (link.palm == GuardianPoseSockets.Socket.LEFT_PALM ? GuardianPoseSockets.Socket.LEFT_HAND : GuardianPoseSockets.Socket.RIGHT_HAND)
                        : link.palm;
                var sample = GuardianPoseSockets.current(caster, view, socket);
                if (sample.isEmpty()) continue;
                from = sample.get().worldPosition();
            }
            var to = center(target, partial);
            if (from.distanceToSqr(to) == 0) continue;
            if (link.phase == null) {
                int seed = 31 * (Long.hashCode(lastStrike) + 31 * link.target) + (link.palm == null ? 0 : link.palm.ordinal()+1);
                float ageSeconds = (float)(strikeClock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial)) / 20);
                link.phase = NativeArcGrenadePhases.stormArc(caster, cast, link.palm != null, seed, from, to, ageSeconds);
            } else if (!link.phase.closed) {
                link.phase.particles.chainEndpoints(from, to);
            }
        }
    }

    private static Vec3 center(Entity actor, float partial) {
        return actor.getPosition(partial).add(actor.getBoundingBox().getCenter().subtract(actor.position()));
    }

    Vec3 direction(AbstractClientPlayer caster,float partial,float holdSeconds){
        if(hitPoint!=null&&aimClock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial))<holdSeconds*20){
            var delta=hitPoint.subtract(caster.getEyePosition(partial));
            if(delta.lengthSqr()>0)return delta.normalize();
        }
        return caster.getViewVector(partial);
    }

    private void clearLinks() {
        for (var link : links) {
            if (link.phase != null && !link.phase.closed) link.phase.stop();
        }
        links.clear();
        primary = -1;
        strikeClock = null;
    }
    void stop(){clearLinks();hitPoint=null;aimClock=null;}
}
