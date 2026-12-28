package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket.*;

/** One paid cast's event stream. Tracking reads the current episode without advancing it. */
final class NativeFistsServerFacts {

    static final class Episode {
        private long sequence;
        private NativeFistsHostFactPacket start, action, slam, launch, landing, startupImpact;
        private boolean ended;

        void start(ServerPlayer player, GuardianActionPacket root, Vec3 aim, boolean airborne) {
            start = publish(player, root.instance(), root, PAID_START, null, player.position(), aim, false, null, airborne);
        }

        void action(ServerPlayer player, GuardianActionPacket current, Vec3 aim, boolean airborne) {
            action = send(player, current, ACTION, null, player.position(), aim, false, null, airborne);
            if (current.action() == FistsRules.SLAM_FLIGHT) {
                slam = action;
                launch = landing = null;
            } else if (current.action() != FistsRules.SLAM_LANDING) {
                slam = launch = landing = null;
            }
        }

        void launched(ServerPlayer player, GuardianActionPacket current, Vec3 aim, boolean airborne) {
            launch = send(player, current, LAUNCHED, null, player.position(), aim, false, null, airborne);
        }

        void impact(ServerPlayer player, GuardianActionPacket current, int kind, Vec3 point, Vec3 aim, boolean airborne) {
            var hit = player.level().clip(new ClipContext(point.add(0, .25, 0), point.add(0, -.75, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 normal = hit instanceof BlockHitResult block && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                ? Vec3.atLowerCornerOf(block.getDirection().getNormal()) : null;
            var fact = send(player, current, kind, null, point, aim, false, normal, airborne);
            if (kind == LANDED) landing = fact;
            if (kind == STARTUP_IMPACT) startupImpact = fact;
        }

        void contact(ServerPlayer player, GuardianActionPacket current, LivingEntity target, Vec3 point,
                boolean applied, Vec3 aim, boolean airborne) {
            send(player, current, CONTACT, target, point, aim, applied, null, airborne);
        }

        void blast(ServerPlayer player, GuardianActionPacket current, Vec3 point, double radius, float damage,
                Vec3 aim, boolean airborne) {
            MeleeCombat.blast(player, point, radius, damage,
                (target, position, applied) -> contact(player, current, target, position, applied, aim, airborne));
        }

        void finish(ServerPlayer player, GuardianActionPacket current, boolean natural, Vec3 aim) {
            if (ended) return;
            if (current != null) {
                send(player, current, natural ? NATURAL_END : HARD_STOP, null, player.position(), aim, false, null, false);
            }
            ended = true;
        }

        void track(ServerPlayer owner, ServerPlayer observer, GuardianActionPacket current) {
            int energy = owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
            if (start == null || current == null || ended || energy <= 0) return;
            var facts = new ArrayList<NativeFistsHostFactPacket>(5);
            facts.add(start);
            if (current.action() == FistsRules.STARTUP && startupImpact != null) facts.add(startupImpact);
            if (slam != null && slam != action) facts.add(slam);
            if (launch != null) facts.add(launch);
            if (landing != null) facts.add(landing);
            if (action != null) facts.add(action);
            facts.sort(Comparator.comparingLong(NativeFistsHostFactPacket::eventSequence));
            long now = owner.level().getGameTime();
            NetworkHandler.sendToClientPlayer(new NativeFistsTrackingPacket(current.publishedAt(now),
                energy, sequence, facts), observer);
        }

        private NativeFistsHostFactPacket send(ServerPlayer player, GuardianActionPacket current, int kind,
                LivingEntity target, Vec3 point, Vec3 aim, boolean applied, Vec3 normal, boolean airborne) {
            return publish(player, start.paidIdentity(), current, kind, target, point, aim, applied, normal, airborne);
        }

        private NativeFistsHostFactPacket publish(ServerPlayer player, long paid, GuardianActionPacket current, int kind,
                LivingEntity target, Vec3 point, Vec3 aim, boolean applied, Vec3 normal, boolean airborne) {
            var packet = new NativeFistsHostFactPacket(player.getId(), player.getUUID(), paid, current.instance(),
                ++sequence, kind, current.action(), current.start(), current.duration(),
                player.getData(ModAttachmentTypes.SUPER_ACTIVE.get()), player.level().getGameTime(),
                target == null ? -1 : target.getId(), target == null ? NO_TARGET : target.getUUID(),
                player.position(), point, aim, normal != null, normal == null ? Vec3.ZERO : normal,
                applied, airborne, target == null ? null : target.getBoundingBox());
            if (GuardianPlayerInstances.canPublish(player)) {
                if (kind == AFTERSHOCK) {
                    for (var viewer : player.serverLevel().players()) {
                        if ((viewer == player || viewer.distanceToSqr(point) < 64 * 64)
                                && viewer.connection.hasChannel(NativeFistsHostFactPacket.TYPE)) {
                            NetworkHandler.sendToClientPlayer(packet, viewer);
                        }
                    }
                } else if (!ended) {
                    NetworkHandler.sendToTrackingEntityAndSelf(packet, player);
                }
            }
            return packet;
        }
    }

    private NativeFistsServerFacts() {}
}
