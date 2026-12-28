package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Server-side lifecycle foundation; no Minecraft entity or combat scheduler is registered.
 * Target selection, terrain navigation, projectiles and HP remain adapter responsibilities.
 * Tick lengths are explicitly supplied by the adapter, not claimed retail AI constants.
 */
public final class WalkerLifecycle {
    public enum Phase { CARRIED, FALLING, LANDING, ACTIVE, COLLAPSING, EXPOSED, RECOVERING, DYING, WRECK, REMOVED }
    public enum Event { RELEASED, LANDED, LEG_BROKEN, CORE_OPENED, CORE_CLOSED, DEFEATED, DETACH_LEGS_AND_TURRET, REMOVE }
    public enum Leg { LEFT_FRONT, LEFT_MIDDLE, LEFT_REAR, RIGHT_FRONT, RIGHT_MIDDLE, RIGHT_REAR }
    public record Timings(int landing, int collapse, int exposed, int recovery, int death, int wreck) {
        public Timings {
            if (landing < 1 || collapse < 1 || exposed < 1 || recovery < 1 || death < 1 || wreck < 1)
                throw new IllegalArgumentException("Every phase requires a positive duration");
        }
    }
    /** Serial is an action-instance token: a completion for an interrupted action is stale. */
    public record View(Phase phase, int elapsed, long serial, int brokenLegs, WalkerAction action,
                       boolean weaponsEnabled, boolean weakpointOpen) {}
    public record Signal(Event event, int leg, long serial) {}
    /** Persistence contains state only; already-delivered signals must never replay on load. */
    public record Snapshot(Phase phase, int elapsed, long serial, int brokenLegs, WalkerAction combatAction) {}

    private final Timings timings;
    private final boolean leaveWreck;
    private final List<Signal> pending = new ArrayList<>();
    private Phase phase;
    private int elapsed;
    private int brokenLegs;
    private long serial = 1;
    private WalkerAction combatAction = WalkerAction.IDLE;

    public WalkerLifecycle(Timings timings, boolean carried, boolean leaveWreck) {
        this.timings = Objects.requireNonNull(timings);
        this.leaveWreck = leaveWreck;
        phase = carried ? Phase.CARRIED : Phase.ACTIVE;
    }

    /** An active walker can be picked up; never interrupt a stagger or resurrect a wreck. */
    public boolean beginTransport() {
        if (phase != Phase.ACTIVE) return false;
        enter(Phase.CARRIED);
        return true;
    }

    public Snapshot snapshot() { return new Snapshot(phase, elapsed, serial, brokenLegs, combatAction); }

    public static WalkerLifecycle restore(Timings timings, boolean leaveWreck, Snapshot snapshot) {
        Objects.requireNonNull(snapshot);
        WalkerLifecycle restored = new WalkerLifecycle(timings, false, leaveWreck);
        restored.phase = Objects.requireNonNull(snapshot.phase());
        restored.elapsed = Math.max(0, snapshot.elapsed());
        restored.serial = Math.max(1, snapshot.serial());
        restored.brokenLegs = snapshot.brokenLegs() & 0x3f;
        restored.combatAction = snapshot.combatAction() != null && isCombatAction(snapshot.combatAction())
                ? snapshot.combatAction() : WalkerAction.IDLE;
        return restored;
    }

    public boolean release() {
        if (phase != Phase.CARRIED) return false;
        enter(Phase.FALLING);
        emit(Event.RELEASED, -1);
        return true;
    }

    /** Called from server collision, never from an animation end or a client packet. */
    public boolean landed() {
        if (phase != Phase.FALLING) return false;
        enter(Phase.LANDING);
        emit(Event.LANDED, -1);
        return true;
    }

    /** Damage routing must call this only on the positive -> zero leg-armor HP edge. */
    public boolean breakLeg(Leg leg) {
        Objects.requireNonNull(leg);
        if (phase != Phase.ACTIVE && phase != Phase.COLLAPSING
                && phase != Phase.EXPOSED && phase != Phase.RECOVERING) return false;
        int bit = 1 << leg.ordinal();
        if ((brokenLegs & bit) != 0) return false;
        brokenLegs |= bit;
        // Concurrent hits can destroy another leg during an existing stagger.
        // Record the damage without restarting or extending the exposure timer.
        if (phase == Phase.ACTIVE) enter(Phase.COLLAPSING);
        emit(Event.LEG_BROKEN, leg.ordinal());
        return true;
    }

    /** Called once the LivingEntity's authoritative health reaches zero. */
    public boolean kill() {
        if (phase == Phase.DYING || phase == Phase.WRECK || phase == Phase.REMOVED) return false;
        if (phase == Phase.EXPOSED) emit(Event.CORE_CLOSED, -1);
        // Do not defer reward ownership to client animation completion.
        enter(Phase.DYING);
        emit(Event.DEFEATED, -1);
        return true;
    }

    public boolean requestCombatAction(WalkerAction action) {
        Objects.requireNonNull(action);
        if (phase != Phase.ACTIVE || !isCombatAction(action)) return false;
        if (combatAction != action) {
            combatAction = action;
            elapsed = 0;
            ++serial;
        }
        return true;
    }

    /** Future server combat scheduler can finish a sequence using its captured serial. */
    public boolean finishCombatAction(long expectedSerial) {
        if (phase != Phase.ACTIVE || serial != expectedSerial || combatAction == WalkerAction.IDLE) return false;
        return requestCombatAction(WalkerAction.IDLE);
    }

    public void tick() {
        if (phase == Phase.REMOVED) return;
        if (elapsed < Integer.MAX_VALUE) ++elapsed;
        switch (phase) {
            case LANDING -> { if (elapsed >= timings.landing()) enter(Phase.ACTIVE); }
            case COLLAPSING -> {
                if (elapsed >= timings.collapse()) { enter(Phase.EXPOSED); emit(Event.CORE_OPENED, -1); }
            }
            case EXPOSED -> {
                if (elapsed >= timings.exposed()) { enter(Phase.RECOVERING); emit(Event.CORE_CLOSED, -1); }
            }
            case RECOVERING -> { if (elapsed >= timings.recovery()) enter(Phase.ACTIVE); }
            case DYING -> {
                if (elapsed >= timings.death()) {
                    if (leaveWreck) { enter(Phase.WRECK); emit(Event.DETACH_LEGS_AND_TURRET, -1); }
                    else { enter(Phase.REMOVED); emit(Event.REMOVE, -1); }
                }
            }
            case WRECK -> { if (elapsed >= timings.wreck()) { enter(Phase.REMOVED); emit(Event.REMOVE, -1); } }
            default -> { }
        }
    }

    public View view() {
        WalkerAction action = switch (phase) {
            case CARRIED -> null; // Source hanging selector CBD06F6B still needs semantic confirmation.
            case FALLING -> WalkerAction.AIRBORNE;
            case LANDING -> WalkerAction.LAND;
            case ACTIVE -> combatAction;
            case COLLAPSING -> WalkerAction.EXPOSE_ENTER;
            case EXPOSED -> WalkerAction.EXPOSE_LOOP;
            case RECOVERING -> WalkerAction.EXPOSE_EXIT;
            case DYING -> WalkerAction.DEATH;
            case WRECK, REMOVED -> null;
        };
        return new View(phase, elapsed, serial, brokenLegs, action,
                        phase == Phase.ACTIVE, phase == Phase.EXPOSED);
    }

    /** Consume on the server owner thread; the renderer receives only immutable View data. */
    public List<Signal> drainSignals() {
        List<Signal> result = List.copyOf(pending);
        pending.clear();
        return result;
    }

    private void enter(Phase next) {
        phase = next;
        elapsed = 0;
        ++serial;
        combatAction = WalkerAction.IDLE;
    }

    private void emit(Event event, int leg) { pending.add(new Signal(event, leg, serial)); }

    private static boolean isCombatAction(WalkerAction action) {
        return switch (action) {
            case IDLE, MOVE_FRONT, MOVE_BACK, MOVE_LEFT, MOVE_RIGHT, TURN_LEFT, TURN_RIGHT,
                 FIRE_ENTER, FIRE_LOOP, FIRE_EXIT, SPAWN_SHANK_ENTER, SPAWN_SHANK_LOOP,
                 SPAWN_SHANK_EXIT, EMP, SURPRISE_FRONT -> true;
            default -> false;
        };
    }
}
