package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

/** Original ten particle Works including four hand layers, born only from the actual paid F event.
 * Named MC joint correspondence and paid-root start time remain explicit adapters.
 * Audio scheduling is not an input. END preserves original tails; STOP destroys them. */
public final class NativeFistsStartPresentation {
    private record Key(UUID owner, long parent) {}

    private static final class Accepted {
        final Key key;
        final AbstractClientPlayer owner;
        final long identity, startTick;
        final NativeSkillCastClock clock;
        final Vec3 origin;
        final boolean restored;
        boolean stopped, hostEnded;
        String reason = "awaiting_actual_paid_socket";
        int starts, ends, records;
        double sourceTime;
        long sourceTick;
        final Map<Integer, Integer> workStarts = new LinkedHashMap<>(), workEnds = new LinkedHashMap<>(),
            workRecords = new LinkedHashMap<>(), workBlockedStarts = new LinkedHashMap<>();

        Accepted(AbstractClientPlayer owner, NativeFistsHostFacts.Fact start) {
            var p = start.packet();
            this.owner = owner;
            identity = p.paidIdentity();
            key = new Key(owner.getUUID(), GuardianActionIdentity.cast(identity));
            startTick = p.actionStart();
            origin = p.ownerPosition();
            clock = start.newClock();
            restored = start.restored();
        }
        Accepted(Accepted pending) {
            owner = pending.owner;
            key = pending.key;
            identity = pending.identity;
            startTick = pending.startTick;
            clock = pending.clock;
            restored = true;
            origin = pending.origin;
            hostEnded = pending.hostEnded;
            reason = pending.reason;
            sourceTime = pending.sourceTime;
            sourceTick = pending.sourceTick;
        }
    }

    private static final Map<Key, Accepted> ACCEPTED = new LinkedHashMap<>();
    private static final Map<Key, Cast> CASTS = new LinkedHashMap<>();
    // GuardianActionAuthority's allocator never resets on death, dimension,
    // logout or integrated-server restart. One watermark replaces cast history.
    private static final Map<UUID, Long> TERMINALS = new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;

    private static void sync() {
        var actual = Minecraft.getInstance().level;
        if (level != actual) {
            for (var c : CASTS.values())c.close();
            CASTS.clear();
            ACCEPTED.clear();
            TERMINALS.clear();
            level = actual;
        }
    }

    static void accept(AbstractClientPlayer owner, NativeFistsHostFacts.Fact fact) {
        sync();
        var p = fact.packet();
        var key = new Key(owner.getUUID(), GuardianActionIdentity.cast(p.paidIdentity()));
        if (p.kind() == NativeFistsHostFactPacket.PAID_START) {
            if (ACCEPTED.containsKey(key) || retired(level, key.owner(), key.parent()) || !owner.isAlive() || owner.isRemoved())
                return;
            ACCEPTED.put(key, new Accepted(owner, fact));
        } else if (p.kind() == NativeFistsHostFactPacket.HARD_STOP || p.kind() == NativeFistsHostFactPacket.NATURAL_END) {
            var a = ACCEPTED.get(key);
            if (a == null) {
                rememberTerminal(key);
                return;
            }
            if (p.kind() == NativeFistsHostFactPacket.HARD_STOP)retire(key, "explicit_STOP");
            else {
                a.hostEnded = true;
                if (!a.stopped)a.reason = "source_tail_after_END";
            }
        }
    }

    static boolean retired(ClientLevel actual, UUID owner, long parent) {
        return level == actual && parent>0 && parent <= TERMINALS.getOrDefault(owner, 0L);
    }

    private static void rememberTerminal(Key key) {
        TERMINALS.merge(key.owner(), key.parent(), Math::max);
    }

    static Runnable preserveLiveEpisodes(ClientLevel actual) {
        if (actual == null || level != actual)return() -> {};
        var saved = new LinkedHashMap<Key, Accepted>();
        for (var e : ACCEPTED.entrySet()) {
            var accepted = e.getValue();
            if (!accepted.stopped && !accepted.hostEnded && actual.getEntity(accepted.owner.getId()) == accepted.owner)
                saved.put(e.getKey(), new Accepted(accepted));
        }
        var terminal = new LinkedHashMap<>(TERMINALS);
        for (var key : CASTS.keySet())if (!saved.containsKey(key))terminal.merge(key.owner(), key.parent(), Math::max);
        return() -> {
            if (Minecraft.getInstance().level == actual) {
                level = actual;
                ACCEPTED.putAll(saved);
                terminal.forEach((owner, cast) -> TERMINALS.merge(owner, cast, Math::max));
            }
        };
    }

    static void install(NativeSolarGrenadeFactory.Resources value) {
        resources = Objects.requireNonNull(value);
    }

    static void clear() {
        for (var key : List.copyOf(ACCEPTED.keySet()))retire(key, "source_assets_clear");
        CASTS.clear();
        ACCEPTED.clear();
        TERMINALS.clear();
        resources = null;
        level = null;
        NativeFistsWholeEquipmentHost.clear("source_assets_clear");
    }

    private static void retire(Key key, String reason) {
        var a = ACCEPTED.get(key);
        var c = CASTS.get(key);
        if (c != null) {
            NativeFistsHostFacts.stopPresentation(c, reason);
            c.close();
        }
        complete(key, a, c, reason);
    }

    static void detach(AbstractClientPlayer owner) {
        for (var accepted : List.copyOf(ACCEPTED.values())) {
            if (accepted.owner == owner) retire(accepted.key, "owner_or_instance_retired");
        }
    }

    private static void capture(Accepted a, Cast c) {
            a.workStarts.clear();
            a.workStarts.putAll(c.scene.actualStarts);
            a.workEnds.clear();
            a.workEnds.putAll(c.scene.actualEnds);
            a.workBlockedStarts.clear();
            a.workBlockedStarts.putAll(c.scene.blockedStarts);
            a.workRecords.clear();
            a.workRecords.putAll(c.scene.actualRecordCounts());
            a.records = a.workRecords.values().stream().mapToInt(Integer::intValue).sum();
    }
    private static void complete(Key key, Accepted a, Cast c, String reason) {
        if(a!=null&&c!=null)capture(a,c);
        if (a != null) {
            a.stopped = true;
            a.reason = reason;
            a.records = 0;
            for (int work : NativeFistsWholeStartupScene.WORKS)a.workRecords.put(work, 0);
        }
        Map<String, Object> summary = a == null ? Map.of() : retirementSummary(a, reason);
        if (c != null) {
            c.close();
            NativeFistsHostFacts.retire(c, reason, summary);
        } else if (a != null)NativeFistsHostFacts.retirePending(a.owner, a.identity, reason, summary);
        CASTS.remove(key);
        ACCEPTED.remove(key);
        if (!"owner_or_instance_retired".equals(reason)) rememberTerminal(key);
    }

    static Map<String, Object> retirementSummary(Cast actual, String reason) {
        return retirementSummary(actual.accepted, reason);
    }

    private static Map<String, Object> retirementSummary(Accepted a, String reason) {
        var row = new LinkedHashMap<String, Object>();
        row.put("owner", a.owner.getId());
        row.put("owner_uuid", a.key.owner().toString());
        row.put("cast", a.identity);
        row.put("parent_cast", a.key.parent());
        row.put("inventory_hash", 119041299L);
        row.put("source_sequence", "80C3D860");
        row.put("starts", a.starts);
        row.put("ends", a.ends);
        row.put("records", 0);
        row.put("work_starts", Map.copyOf(a.workStarts));
        row.put("work_ends", Map.copyOf(a.workEnds));

        row.put("work_blocked_starts", Map.copyOf(a.workBlockedStarts));
        row.put("host_ended", a.hostEnded);
        row.put("stopped", true);
        row.put("retired", true);
        row.put("reason", reason);
        row.put("source_time_seconds", a.sourceTime);
        row.put("source_tick", a.sourceTick);
        row.put("visual_acceptance", false);
        return Map.copyOf(row);
    }

    private static GuardianPoseSockets.View view(AbstractClientPlayer owner) {
        var mc = Minecraft.getInstance();
        return owner == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson() ? GuardianPoseSockets.View.FIRST_PERSON
            : GuardianPoseSockets.View.THIRD_PERSON;
    }

    private static boolean actualPaidSockets(Accepted a) {
        int kind = GuardianActionClient.actionKind(a.owner);
        return Set.of(10, 11, 12, 13, 16).contains(kind) && GuardianActionIdentity.cast(GuardianActionClient.actionInstance(a.owner)) == a.key.parent();
    }

    static boolean hasPendingOrLive(){
        if(!CASTS.isEmpty())return true;
        for(var accepted:ACCEPTED.values())if(!accepted.stopped)return true;
        return false;
    }
    static List<Cast> liveCasts(float partial) throws IOException {
        if(!hasPendingOrLive())return List.of();
        sync();
        if (resources == null || level == null)return List.of();
        var live = new ArrayList<Cast>();
        double ordinal = NativeSkillClientClock.eventOrdinal(partial);
        for (var a : List.copyOf(ACCEPTED.values())) {
            if (a.stopped)continue;
            var owner = level.getEntity(a.owner.getId());
            if (owner != a.owner || owner.isRemoved() || !owner.isAlive()) {
                retire(a.key, "owner_or_instance_retired");
                continue;
            }
            double age = a.clock.elapsedTicks(ordinal) / 20.;
            a.sourceTime = age;
            a.sourceTick = NativeSolarGrenadePhaseClock.toSourceTicks((float)age);
            var c = CASTS.get(a.key);
            if (c == null) {
                c = new Cast(a, age);
                CASTS.put(a.key, c);
            } else c.refreshSockets();
            // Missing physical locations stop new births, never the source
            // clock or the collector. Existing records use their own last
            // actual locations through Records.advance/packTransforms.
            if (a.hostEnded)c.scene.endPaidOwner("actual_paid_END");
            c.advance(age);
            a.starts = c.scene.starts;
            a.ends = c.scene.ends;
            a.sourceTime = c.frameAge;
            a.sourceTick = c.sourceNow();

            if (c.scene.released() && c.batch.empty() && NativeFistsHostFacts.wholeOwnerReleased(c)) {
                complete(a.key, a, c, "source_records_drained");
                continue;
            }
            a.reason = !c.socketsReady ? "detached_tail_without_new_births" : a.hostEnded ? "source_tail_after_END"
                : "active";
            live.add(c);
        }
        return List.copyOf(live);
    }

    static boolean hasActiveMcSurface(AbstractClientPlayer player) {
        return NativeFistsBodyMaterialStack.actualTargets().stream().anyMatch(t -> t.actualTarget() == player);
    }

    public static List<Map<String, Object>> snapshot() {
        sync();
        var out = new ArrayList<Map<String, Object>>();
        for (var a : ACCEPTED.values()) {
            var cast=CASTS.get(a.key);
            if(cast!=null)capture(a,cast);
            var r = new LinkedHashMap<String, Object>();
            r.put("owner", a.owner.getId());
            r.put("owner_uuid", a.key.owner().toString());
            r.put("cast", a.identity);
            r.put("parent_cast", a.key.parent());
            r.put("inventory_hash", 119041299L);
            r.put("source_sequence", "80C3D860");
            var works=NativeFistsWholeStartupScene.WORKS.stream().sorted().toList();
            r.put("source_work_set",works);
            r.put("server_tick", a.startTick);
            r.put("birth_tick", a.startTick);
            r.put("starts", a.starts);
            r.put("ends", a.ends);
            r.put("work_starts", new LinkedHashMap<>(a.workStarts));
            r.put("work_ends", new LinkedHashMap<>(a.workEnds));
            r.put("records", a.records);
            r.put("record_scope", "published original effect entries, not CPU live/GL execution counts");

            r.put("actual_MC_entity_frame",cast==null?Map.of():cast.ownerFrame.snapshot());
            r.put("actual_Work28_material_state", cast==null?Map.of():cast.body.snapshot());
            r.put("actual_Work2_HUD_settings", cast==null?Map.of():cast.hud.snapshot());
            r.put("actual_complete_startup_owner", cast==null?Map.of():cast.scene.snapshot());
            r.put("host_ended", a.hostEnded);
            r.put("stopped", a.stopped);
            r.put("reason", a.reason);
            r.put("source_time_seconds", a.sourceTime);
            r.put("source_tick", a.sourceTick);
            r.put("MC_named_socket_bridge", true);
            r.put("native_creator_phase_verified", false);
            r.put("visual_acceptance", false);
            out.add(r);
            var counters = new ArrayList<Map<String, Object>>();
            for (int work : works) {
                var c = new LinkedHashMap<String, Object>();
                c.put("work", work);
                c.put("starts", a.workStarts.getOrDefault(work, 0));
                c.put("ends", a.workEnds.getOrDefault(work, 0));
                c.put("records", a.workRecords.getOrDefault(work, 0));
                c.put("blocked_starts", a.workBlockedStarts.getOrDefault(work, 0));

                counters.add(c);
            }
            r.put("work_counters", List.copyOf(counters));
        }
        return List.copyOf(out);
    }

    @NativeRenderLayout.Root(catalog=NativeFistsStartSourceAssetPins.CATALOG)
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final Accepted accepted;
        final AbstractClientPlayer owner;
        final NativeSolarGrenadeOwner.Identity id;
        final NativeSolarMcSpace space;
        final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs;
        final NativeFistsWholeStartupScene scene;
        final NativeSolarActorState.Registry registry = new NativeSolarActorState.Registry();
        final NativeFistsStartPoseBridge ownerFrame;
        final NativeFistsStartBodySurface body;
        final NativeFistsStartHudOwnership hud;
        final Map<Integer, NativeSolarMcSockets.CapturedPose> actualSockets = new LinkedHashMap<>();
        int poseRevision;
        long poseFrame = Long.MIN_VALUE;
        double simulationAge, frameAge, birthWindowStart, lastFrame = Double.NaN;
        float delta;
        boolean socketsReady, closed;
        Cast(Accepted a, double currentAge) throws IOException {
            if (!Double.isFinite(currentAge) || currentAge<0)throw new IllegalArgumentException("Actual Fists presentation age required");
            simulationAge = frameAge = birthWindowStart = currentAge;
            accepted = a;
            owner = a.owner;
            id = new NativeSolarGrenadeOwner.Identity(owner.getId(), a.identity);
            space = new NativeSolarMcSpace(a.origin, NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            random = new NativeSolarWorkClock.SharedRandom((int)(a.identity ^ a.startTick));
            batch = new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),() -> {
                random.originalNextUpper16();
                return random.state();
            }, id);
            ownerFrame = new NativeFistsStartPoseBridge(owner, a.identity, space, resources.math());
            body = new NativeFistsStartBodySurface(this);
            hud = new NativeFistsStartHudOwnership(this);
            refreshSockets();
            registry.publish(owner.getId(), a.identity, 0, - 1, 0x80C310AB, null);
            var actual = NativeFistsHostFacts.createStartupOwner(this);
            inputs = actual.startup.inputs;
            var events = new NativeFistsWholeStartupEvents(this, actual.startup.audio,
                actual.startup.children, actual.startup.feedback);
            actual.startPersistent();
            scene = new NativeFistsWholeStartupScene(this, resources, events);
        }
        boolean refreshSockets() {
            long frame = GuardianPoseSockets.frame();
            if (poseFrame == frame)return socketsReady;
            poseFrame = frame;
            poseRevision++;
            actualSockets.clear();
            socketsReady = false;
            float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            ownerFrame.refresh(partial);
            if (!actualPaidSockets(accepted))return false;
            var v = view(owner);
            for (var entry : Map.of(3, GuardianPoseSockets.Socket.LEFT_HAND, 4, GuardianPoseSockets.Socket.RIGHT_HAND,
                7, GuardianPoseSockets.Socket.CHEST).entrySet()) if (NativeSolarMcSockets.matchesCurrentDraw(owner,
                v, entry.getValue())){
                var socket=NativeSolarMcSockets.phaseHandPoseSnapshot(owner,v,entry.getValue(),space);
                if(socket.isPresent())actualSockets.put(entry.getKey(),socket.get());
            }
            socketsReady = ownerFrame.available();
            return socketsReady;
        }
        boolean routeAvailable(int selector) {
            return switch (selector) {
                case 3, 4, 7 -> actualSockets.containsKey(selector);
                case 5, 6, 8, 9 -> ownerFrame.available();
                default -> throw new IllegalArgumentException("Unselected Fists route");
            };
        }
        boolean admitsSourceStart() {
            return ownerFrame.available() && Long.compareUnsigned(sourceNow(), NativeSolarGrenadePhaseClock.toSourceTicks((float)birthWindowStart)) >= 0;
        }
        boolean leftSocketReady() {
            return actualSockets.containsKey(3);
        }
        boolean admitsSourceStart(int work) {
            return admitsSourceStart() && NativeFistsStartRoutes.selectors(work).stream().allMatch(this::routeAvailable);
        }
        NativeSolarFloatMath math() {
            return resources.math();
        }
        NativeSolarMcSpace space() {
            return space;
        }
        long sourceNow() {
            return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationAge);
        }
        NativeSolarRoutes.Socket socket(int name, int selector) {
            if (name == NativeSolarSockets.EMPTY_NAME && selector == 0)return ownerFrame.emptyNameSocket();
            int index = name == 0x98DA9A6B ? 3 : name == 0xBB30B1A8 ? 4 : name == 0x6DFE676D ? 7 : - 1;
            var rows = NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r -> r.name28() == name
                && r.condition20() == 0).toList();
            if (selector != 0 || index<0 || rows.size() != 1)throw new IllegalArgumentException("Unadmitted startup named socket");
            var local = rows.getFirst().local();
            return new NativeSolarRoutes.Socket() {
                public boolean componentPresent() {
                    return true;
                }
                public boolean descriptorPresent() {
                    return true;
                }
                public NativeSolarRoutes.SocketSample sample(int count, int mode) {
                    if (count <= 0)return new NativeSolarRoutes.SocketSample(List.of(), null);
                    var actual = Objects.requireNonNull(actualSockets.get(index));
                    return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(actual.pose(),
                        local)), null);
                }
            };
        }

        public NativeSolarGrenadeOwner.Identity identity() {
            return id;
        }
        public NativeSkillParticleBatch particles() {
            return batch;
        }
        public void refreshParticlePlacements() {
            batch.refreshPlacements();
        }
        public float frameDeltaSeconds(float ignored) {
            return delta;
        }
        public double frameSeconds(double ignored) {
            return accepted.startTick / 20. + frameAge;
        }
        boolean restored() { return accepted.restored; }

        void advance(double age) {
            birthWindowStart = Double.isNaN(lastFrame) ? birthWindowStart : lastFrame;
            frameAge = Math.max(age, Double.isNaN(lastFrame) ? age : lastFrame);
            delta = Double.isNaN(lastFrame) ? 0 :(float)(frameAge - lastFrame);
            lastFrame = frameAge;
            long step = NativeSolarGrenadePhaseClock.toSourceTicks(1f / 60);
            while (simulationAge + 1. / 60 <= frameAge && scene.active()) {
                simulationAge += 1. / 60;
                scene.advance(step);
            }
            if (!scene.active())simulationAge = frameAge;
            scene.frame(sourceNow());
            batch.expireStoppedTails(sourceNow());
        }
        void close() {
            if (closed)return;
            closed = true;
            scene.close();
            NativeArcStartCameraWork.retire(owner, id.cast(), NativeFistsWholeStartupScene.SEQUENCE, 1, sourceNow());
            batch.clearMcWorld();
        }
        // Actual per-CPU source bounds/view/scale/host/named inputs are supplied
        // by the complete owner. A zero sphere or socket0 is never a fallback.
    }

    private NativeFistsStartPresentation() {}
}
