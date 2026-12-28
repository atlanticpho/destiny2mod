package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Ordered actual S2C facts and the concrete same-paid owner coordinator. This
 * class sends no requests and never changes gameplay, energy or action state. */
public final class NativeFistsHostFacts {
    record Key(UUID owner, long cast) {}

    record Fact(NativeFistsHostFactPacket packet, double receivedOrdinal, LivingEntity actualTarget, boolean childAllocation,
        long childId, long publicationTick, boolean restored) {
        Fact(NativeFistsHostFactPacket actual, double ordinal, LivingEntity target) {
            this(actual, ordinal, target, false, 0, actual.serverTick(), false);
        }
        Fact publishedAt(long tick, double ordinal) {
            return new Fact(packet, ordinal, actualTarget, childAllocation, childId, tick, true);
        }
        Fact restoring() {
            return new Fact(packet, receivedOrdinal, actualTarget, childAllocation, childId, publicationTick, true);
        }
        NativeSkillCastClock newClock() {
            // PAID_START/ACTION describe an action already in progress at
            // publication. Impact, launch, landing and terminal facts create
            // new episodes at the event, not at the previous action's start.
            long episodeStart = packet.kind()==NativeFistsHostFactPacket.PAID_START
                ||packet.kind()==NativeFistsHostFactPacket.ACTION?packet.actionStart():packet.serverTick();
            return childAllocation ? new NativeSkillCastClock(0, 0, receivedOrdinal) : new NativeSkillCastClock(
                episodeStart, publicationTick, receivedOrdinal);
        }
        static Fact childNow(Fact actualParent, long actualAllocation) {
            return childNow(actualParent, actualAllocation, 0);
        }
        static Fact childNow(Fact actualParent, long actualAllocation, double elapsedTicks) {
            var mc = Minecraft.getInstance();
            float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
            return new Fact(actualParent.packet(), NativeSkillClientClock.eventOrdinal(partial) - elapsedTicks,
                actualParent.actualTarget(), true, actualAllocation, actualParent.publicationTick(), actualParent.restored());
        }
    }

    private static final class State {
        final ClientLevel world;
        final AbstractClientPlayer owner;
        final Fact paidStart;
        final List<Fact> pending = new ArrayList<>();
        final List<Fact> currentPhase = new ArrayList<>(4);
        int reception;
        final NativeFistsAbilityStateQuantity.State lifecycle;
        NativeFistsWholeOwner runtime;
        long sequence;
        boolean terminal, retirementRequested;
        String retirementReason = "";
        Map<String, Object> retiredStartup = Map.of();
        State(ClientLevel world, AbstractClientPlayer owner, Fact start) {
            this.world = world;
            this.owner = owner;
            paidStart = start;
            sequence = start.packet().eventSequence();
            lifecycle = new NativeFistsAbilityStateQuantity.State(world, lifecycleFact(start));
        }

        void remember(Fact fact) {
            var p = fact.packet();
            switch (p.kind()) {
                case NativeFistsHostFactPacket.ACTION -> {
                    if (p.mcAction() != com.atlanticpho.destiny2mod.ability.FistsRules.SLAM_LANDING) currentPhase.clear();
                    currentPhase.add(fact);
                }
                case NativeFistsHostFactPacket.LAUNCHED, NativeFistsHostFactPacket.LANDED,
                     NativeFistsHostFactPacket.STARTUP_IMPACT -> currentPhase.add(fact);
            }
        }
    }

    private record Pulse(long paid,long sequence){}
    private static final Map<java.util.UUID,Pulse> lastPulse=new LinkedHashMap<>();
    private static final Map<Key, State> STATES = new LinkedHashMap<>();
    private record Retired(Map<String, Object> host, Map<String, Object> startup) {}

    private static Retired lastRetired = new Retired(Map.of(), Map.of());
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeFistsWholeOwner.Bindings bindings;
    private static ClientLevel world;
    private static NativeFistsSurfaceProjection.Pool surfacePool;

    static void install(NativeSolarGrenadeFactory.Resources actualResources, NativeFistsWholeOwner.Bindings actualBindings) {
        sync();
        resources = Objects.requireNonNull(actualResources);
        bindings = Objects.requireNonNull(actualBindings);
    }

    private static void sync() {
        var actual = Minecraft.getInstance().level;
        if (actual == world)return;
        lastPulse.clear();clearOwners("actual_client_world_changed");
        world = actual;
        surfacePool = world == null ? null : new NativeFistsSurfaceProjection.Pool(world);
    }

    /** Call in the ordinary actual world render frame before any paid source
     * advancement. Independent projection tails remain after paid END. */
    static void worldFrame(float actualPartial) {
        sync();
        observeActualOwnerStops(actualPartial);
        if (surfacePool != null)surfacePool.beginFrame(world, GuardianPoseSockets.frame(),
            NativeSkillClientClock.eventOrdinal(actualPartial) / 20.0);
        // Phase entry selects the foreground body action. Deliver accepted
        // facts before entity drawing; particle collection runs after it.
        for (var state : List.copyOf(STATES.values())) {
            if (state.pending.isEmpty() || state.runtime == null || state.runtime.released()
                || !state.owner.isAlive() || state.owner.isRemoved())continue;
            for (var fact : List.copyOf(state.pending))state.runtime.fact(fact);
            state.pending.clear();
        }
    }

    private static void observeActualOwnerStops(float partial) {
        if (world == null)return;
        for (var state : List.copyOf(STATES.values())) {
            String reason = state.owner.level() != world ? "actual_MC_owner_world_detached" : state.owner.isRemoved()
                ? "actual_MC_owner_removed" : world.getEntity(state.owner.getId()) != state.owner ? "actual_MC_owner_instance_replaced"
                : !state.owner.isAlive() ? "actual_MC_owner_dead" : null;
            if (reason == null)continue;
            state.terminal = true;
            state.lifecycle.actualMcStop(reason, NativeSkillClientClock.eventOrdinal(partial));
            if (state.runtime != null)state.runtime.hardStop(reason);
            NativeFistsStartPresentation.detach(state.owner);
        }
    }

    static Runnable preserveLiveEpisodes(ClientLevel actualWorld) {
        sync();
        if (actualWorld == null || world != actualWorld)return() -> {};
        var saved = new LinkedHashMap<Key, State>();
        for (var e : STATES.entrySet()) {
            var state = e.getValue();
            if (state.world != actualWorld || state.terminal || state.retirementRequested || state.owner.isRemoved()
                || !state.owner.isAlive())continue;
            var copy = new State(state.world, state.owner, state.paidStart.restoring());
            copy.sequence = state.sequence;
            for (var fact : state.currentPhase) copy.currentPhase.add(fact.restoring());
            if (state.runtime == null)copy.pending.addAll(state.pending);
            else copy.pending.addAll(copy.currentPhase);
        copy.reception=state.reception;
            for (var fact : copy.currentPhase)copy.lifecycle.accept(actualWorld, lifecycleFact(fact));
            copy.lifecycle.copyEnergy(state.lifecycle);
            saved.put(e.getKey(), copy);
        }
        return() -> {
            if (Minecraft.getInstance().level != actualWorld)return;
            sync();
            for (var e : saved.entrySet())if (e.getValue().owner.level() == actualWorld && actualWorld.getEntity(e.getValue().owner.getId()) == e.getValue().owner)STATES.putIfAbsent(e.getKey(),
                e.getValue());
        };
    }

    static NativeFistsSurfaceProjection.Pool surfacePool() {
        sync();
        return Objects.requireNonNull(surfacePool, "Actual surface projection world required");
    }

    public static void receive(NativeFistsHostFactPacket packet) {
        sync();
        var mc = Minecraft.getInstance();
        if (world == null)return;
        if(packet.kind()==NativeFistsHostFactPacket.AFTERSHOCK){
            var last=lastPulse.get(packet.ownerUuid());
            if(last!=null&&(packet.paidIdentity()<last.paid()||packet.paidIdentity()==last.paid()&&packet.eventSequence()<=last.sequence()))return;
            lastPulse.put(packet.ownerUuid(),new Pulse(packet.paidIdentity(),packet.eventSequence()));
            emitAftershock(packet);
        }
        var entity = world.getEntity(packet.ownerId());
        if (!(entity instanceof AbstractClientPlayer owner) || !owner.getUUID().equals(packet.ownerUuid()))
            return;
        var key = new Key(packet.ownerUuid(), GuardianActionIdentity.cast(packet.paidIdentity()));
        double ordinal = NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));
        LivingEntity target = null;
        if (packet.targetId() >= 0) {
            var e = world.getEntity(packet.targetId());
            if (e instanceof LivingEntity living && living.getUUID().equals(packet.targetUuid()))target = living;
        }
        var fact = new Fact(packet, ordinal, target);
        if (packet.kind() == NativeFistsHostFactPacket.PAID_START) {
            if (NativeFistsStartPresentation.retired(world, packet.ownerUuid(), key.cast()))return;
            var old = STATES.get(key);
            if (old != null)return;
            var state = new State(world, owner, fact);
        state.reception++;
            STATES.put(key, state);
            NativeFistsStartPresentation.accept(owner, fact);
            return;
        }
        var state = STATES.get(key);
        if (state == null || state.world != world || state.owner != owner || state.paidStart.packet().paidIdentity() != packet.paidIdentity()
            || state.terminal || packet.eventSequence() <= state.sequence)return;
        accept(state, fact);
    }

    public static void receiveTracking(NativeFistsTrackingPacket packet) {
        sync();
        if (world == null) return;
        var start = packet.facts().getFirst();
        if (!(world.getEntity(start.ownerId()) instanceof AbstractClientPlayer owner)
                || !owner.getUUID().equals(start.ownerUuid()) || !owner.isAlive()) return;
        var key = new Key(owner.getUUID(), GuardianActionIdentity.cast(start.paidIdentity()));
        var previous = STATES.get(key);
        if(previous!=null&&previous.owner==owner){
            if(previous.terminal||packet.watermark()<=previous.sequence)return;
            GuardianActionClient.receive(packet.current());
            double now=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            for(var event:packet.facts())if(event.eventSequence()>previous.sequence)
                accept(previous,new Fact(event,now-(packet.current().serverPublishedTick()-event.serverTick()),null).restoring());
            previous.sequence=packet.watermark();
            previous.lifecycle.observeEnergy(packet.energy(),now);
            return;
        }
        if (previous != null) {
            NativeFistsStartPresentation.detach(previous.owner);
            if (STATES.get(key) == previous && released(previous)) retireState(previous);
        }
        if (NativeFistsStartPresentation.retired(world, key.owner(), key.cast())) return;
        GuardianActionClient.receive(packet.current());

        var mc = Minecraft.getInstance();
        double now = NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));
        long published = packet.current().serverPublishedTick();
        var paid = new Fact(start, now, null).publishedAt(published, now);
        var state = new State(world, owner, paid);
        state.reception++;
        STATES.put(key, state);
        NativeFistsStartPresentation.accept(owner, paid);
        for (var event : packet.facts().subList(1, packet.facts().size())) {
            long age = published - event.serverTick();
            accept(state, new Fact(event, now - age, null).restoring());
        }
        state.sequence = packet.watermark();
        state.lifecycle.observeEnergy(packet.energy(), now);
    }

    private static void accept(State state, Fact fact) {
        var packet = fact.packet();
        boolean lifecycleChanged = state.lifecycle.accept(world, lifecycleFact(fact));
        state.sequence = packet.eventSequence();
        state.reception++;
        state.pending.add(fact);
        state.remember(fact);
        if (lifecycleChanged && state.runtime != null)state.runtime.actualLifecycleChanged();
        if (packet.kind() == NativeFistsHostFactPacket.NATURAL_END || packet.kind() == NativeFistsHostFactPacket.HARD_STOP) {
            state.terminal = true;
            NativeFistsStartPresentation.accept(state.owner, fact);
        }
    }

    public static void observeEnergy(AbstractClientPlayer owner, int energy) {
        sync();
        if (world == null || energy <= 0) return;
        for (var state : STATES.values()) {
            if (state.owner == owner && !state.terminal) {
                state.lifecycle.observeEnergy(energy, NativeSkillClientClock.eventOrdinal(0));
            }
        }
    }

    private static void emitAftershock(NativeFistsHostFactPacket packet) {
        // World-local MC cue for a new authoritative pulse. It can play after
        // paid END or outside the caster's entity tracking range.
        var point = packet.point();
        var normal = packet.hasSurfaceNormal() ? packet.surfaceNormal() : new net.minecraft.world.phys.Vec3(0, 1, 0);
        var axis = Math.abs(normal.y) > .9 ? new net.minecraft.world.phys.Vec3(1, 0, 0)
            : new net.minecraft.world.phys.Vec3(0, 1, 0).cross(normal).normalize();
        var tangent = normal.cross(axis);
        var spark = net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK;
        for (int i = 0; i < 24; i++) {
            double angle = i * (2 * Math.PI) / 24;
            var direction = axis.scale(Math.cos(angle)).add(tangent.scale(Math.sin(angle)));
            var position = point.add(direction.scale(.35));
            world.addParticle(spark, position.x, position.y, position.z, direction.x * .22, .04, direction.z * .22);
        }
    }

    private static NativeFistsAbilityStateQuantity.ActualFact lifecycleFact(Fact actual) {
        var p = actual.packet();
        var kind = switch (p.kind()) {
            case NativeFistsHostFactPacket.PAID_START -> NativeFistsAbilityStateQuantity.Kind.PAID_START;
            case NativeFistsHostFactPacket.ACTION -> NativeFistsAbilityStateQuantity.Kind.ACTION;
            case NativeFistsHostFactPacket.NATURAL_END -> NativeFistsAbilityStateQuantity.Kind.NATURAL_END;
            case NativeFistsHostFactPacket.HARD_STOP -> NativeFistsAbilityStateQuantity.Kind.HARD_STOP;
            default -> NativeFistsAbilityStateQuantity.Kind.OTHER;
        };
        return new NativeFistsAbilityStateQuantity.ActualFact(p.ownerUuid(), p.ownerId(), p.paidIdentity(),
            p.actionIdentity(), p.eventSequence(), kind, p.mcAction(), p.remainingSuperTicks(), p.serverTick(), actual.receivedOrdinal());
    }



    static NativeFistsWholeOwner createStartupOwner(NativeFistsStartPresentation.Cast actual) {
        sync();
        if (resources == null || bindings == null)throw new IllegalStateException("Complete Fists engine/source bindings not installed");
        var key = new Key(actual.owner.getUUID(), GuardianActionIdentity.cast(actual.identity().cast()));
        var state = Objects.requireNonNull(STATES.get(key), "Actual Fists paid host fact has not arrived");
        if (state.owner != actual.owner || state.paidStart.packet().paidIdentity() != actual.identity().cast())
            throw new IllegalArgumentException("Different real Fists paid/source owner");
        if (state.runtime != null)throw new IllegalStateException("One real paid Fists runtime only");
        var runtime = new NativeFistsWholeOwner(actual, resources, state.paidStart, bindings, List.copyOf(state.pending),
            state.lifecycle);
        state.runtime = runtime;
        return runtime;
    }

    /** Camera Works belong to the paid presentation, not its current body
     * action. Natural END still owns its source camera until that Work ends;
     * a newer paid presentation supersedes older independent effect tails. */
    static long cameraPresentationIdentity(AbstractClientPlayer actual) {
        sync();
        if (world == null || actual.level() != world || actual.isRemoved() || !actual.isAlive())return 0;
        long identity = 0;
        for (var state : STATES.values()) {
            if (state.owner != actual || state.retirementRequested)continue;
            long candidate = state.paidStart.packet().paidIdentity();
            if (GuardianActionIdentity.cast(candidate) > GuardianActionIdentity.cast(identity))identity = candidate;
        }
        return identity;
    }

    private static boolean released(State state) {
        return state.runtime == null || state.runtime.released() &&(surfacePool == null || surfacePool.stamps().stream().noneMatch(s -> s.host.actualPaidOwner() == state.runtime.paid));
    }

    static boolean wholeOwnerReleased(NativeFistsStartPresentation.Cast actual) {
        sync();
        var state = actualState(actual);
        return state != null && state.runtime != null && released(state);
    }

    private static State actualState(NativeFistsStartPresentation.Cast actual) {
        var state = STATES.get(new Key(actual.owner.getUUID(), GuardianActionIdentity.cast(actual.identity().cast())));
        return state != null && state.owner == actual.owner && state.paidStart.packet().paidIdentity() == actual.identity().cast()
            && state.runtime != null && state.runtime.paid == actual ? state : null;
    }

    static void stopPresentation(NativeFistsStartPresentation.Cast actual, String reason) {
        var state = actualState(actual);
        if (state == null)return;
        state.terminal = true;
        state.lifecycle.actualMcStop(reason, NativeSkillClientClock.eventOrdinal(0));
        state.runtime.hardStop(reason);
    }

    static void retire(NativeFistsStartPresentation.Cast actual, String reason, Map<String, Object> startup) {
        var state = actualState(actual);
        if (state == null)return;
        requestRetirement(state, reason, startup);
        if (released(state))retireState(state);
    }

    static void retirePending(AbstractClientPlayer actual, long rawIdentity, String reason, Map<String,
        Object> startup) {
        var state = STATES.get(new Key(actual.getUUID(), GuardianActionIdentity.cast(rawIdentity)));
        if (state == null || state.owner != actual || state.paidStart.packet().paidIdentity() != rawIdentity || state.runtime != null)
            return;
        state.terminal = true;
        state.lifecycle.actualMcStop(reason, NativeSkillClientClock.eventOrdinal(0));
        requestRetirement(state, reason, startup);
        retireState(state);
    }

    private static void requestRetirement(State state, String reason, Map<String, Object> startup) {
        state.retirementRequested = true;
        state.retirementReason = Objects.requireNonNull(reason);
        state.retiredStartup = Map.copyOf(startup);
    }

    private static void retireState(State state) {
        var key = new Key(state.owner.getUUID(), GuardianActionIdentity.cast(state.paidStart.packet().paidIdentity()));
        var row = new LinkedHashMap<String, Object>();
        row.put("actual_owner_uuid", key.owner().toString());
        row.put("parent_cast", key.cast());
        row.put("retired", true);
        row.put("retirement_reason", state.retirementReason);
        row.put("retirement_frame", GuardianPoseSockets.frame());
        row.put("received_actual_fact_count",state.reception);
        row.put("actual_lifecycle_quantity", state.lifecycle.snapshot());
        if (state.runtime != null) {
            var owner = state.runtime;
            var phases = owner.phases.stream().map(p -> Map.<String, Object>of("actual_allocation", p.allocation.id(),
                "source_sequence", String.format("%08X", p.sequence), "ended", p.ended, "closed", p.closed,
                "released", p.released())).toList();
            row.put("retired_complete_owner", Map.of("actual_raw_paid_identity", owner.paid.identity().cast(),
                "ended", owner.actualPaidEnded(), "stopped", owner.actualHardStopped(), "released", true,
                "phases", phases));
            owner.retire();
        }
        row.put("retired_startup", state.retiredStartup);
        row.put("visual_acceptance", false);
        // This explicit DTO contains only scalar/string values and immutable
        // receipt/counter lists. It never retains the former owner/context.
        lastRetired = new Retired(Map.copyOf(row), state.retiredStartup);
        state.pending.clear();
        STATES.remove(key, state);
    }

    public static Map<String, Object> lastRetiredSnapshot() {
        return lastRetired.host();
    }

    static Map<String, Object> lastRetiredStartup() {
        return lastRetired.startup();
    }

    public static boolean hasPendingOrLive() {
        sync();
        return surfacePool != null && !surfacePool.released() || STATES.values().stream().anyMatch(s -> s.runtime == null
            && !s.terminal || s.runtime != null && !s.runtime.released());
    }

    static List<NativeSolarMcParticleCollector.Source> liveSources(float partial) {
        sync();
        observeActualOwnerStops(partial);
        var out = new ArrayList<NativeSolarMcParticleCollector.Source>();
        for (var state : List.copyOf(STATES.values())) {
            if (state.runtime == null)continue;
            if (state.retirementRequested && released(state)) {
                retireState(state);
                continue;
            }
            var runtime = state.runtime;
            if (runtime.released())continue;
            if (state.owner.isRemoved() || state.owner.level() != world || world.getEntity(state.owner.getId()) != state.owner)runtime.hardStop("actual_owner_removed_or_replaced");
            runtime.frame(partial);
            if (!runtime.released())out.add(runtime.paid);
        }
        return out;
    }

    private static NativeFistsWholeOwner actualOwner(NativeFistsStartPresentation.Cast actual) {
        sync();
        var state = STATES.get(new Key(actual.owner.getUUID(), GuardianActionIdentity.cast(actual.identity().cast())));
        return state != null && state.runtime != null && state.runtime.paid == actual ? state.runtime : null;
    }

    static List<NativeSolarMcLightFrame.Input> lights(NativeFistsStartPresentation.Cast actual) {
        var owner = actualOwner(actual);
        return owner == null ? List.of() : owner.lights();
    }

    static void screens(NativeFistsStartPresentation.Cast actual,List<NativeSolarMcScreenFrame.Input> out) {
        var owner=actualOwner(actual);
        if(owner!=null)owner.screens(out);
    }

    static List<NativeSolarFlares.Owner> flareOwners(NativeFistsStartPresentation.Cast actual) {
        var owner = actualOwner(actual);
        return owner == null ? List.of() : owner.flareOwners();
    }

    public static List<Map<String, Object>> snapshot() {
        sync();
        var out = new ArrayList<Map<String, Object>>();
        for (var e : STATES.entrySet()) {
            var s = e.getValue();
            var r = new LinkedHashMap<String, Object>();
            r.put("actual_owner_uuid", e.getKey().owner().toString());
            r.put("parent_cast", e.getKey().cast());
            r.put("received_actual_fact_count",s.reception);
            r.put("actual_lifecycle_quantity", s.lifecycle.snapshot());
            r.put("native_action_event_semantics_verified", false);
            r.put("visual_acceptance", false);
            r.put("shared_world_water_normal_receiver", NativeSolarMcWaterSurfaceReceiver.snapshot());
            if (s.runtime != null)r.put("actual_complete_owner", s.runtime.snapshot());
            out.add(Map.copyOf(r));
        }
        return List.copyOf(out);
    }

    private static void clearOwners(String reason) {
        for (var state : STATES.values()) {
            state.lifecycle.actualMcStop(reason, state.paidStart.receivedOrdinal());
            if (state.runtime != null) {
                state.runtime.hardStop(reason);
                state.runtime.paid.close();
            }
            requestRetirement(state, reason, state.runtime == null ? Map.of() : NativeFistsStartPresentation.retirementSummary(state.runtime.paid,
                reason));
        }
        if (surfacePool != null)surfacePool.clearActualWorld(world, reason);
        for (var state : List.copyOf(STATES.values()))retireState(state);
        STATES.clear();
        surfacePool = null;
    }

    public static void clear(String reason) {
        lastPulse.clear();clearOwners(reason);
        resources = null;
        bindings = null;
        world = null;
    }

    private NativeFistsHostFacts() {}
}
