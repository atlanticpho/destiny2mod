import com.atlanticpho.destiny2mod.enemy.walker.WalkerAction;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerArmor;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle;
import static com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.*;

/** Standalone JVM regression checks; no mod bootstrap or Gradle required. */
public final class WalkerEntityChecks {
    private static int count;
    private static void check(boolean result, String message) {
        ++count;
        if (!result) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        Timings timing = new Timings(2, 3, 4, 2, 3, 2);
        WalkerLifecycle lifecycle = new WalkerLifecycle(timing, false, false);
        WalkerArmor armor = new WalkerArmor();
        for (Leg leg : Leg.values()) check(armor.health(leg) == 80, "Fresh independent armor");
        for (float bad : new float[] {Float.NaN, Float.POSITIVE_INFINITY, -1, 0})
            check(!armor.damage(lifecycle, Leg.LEFT_FRONT, bad), "Invalid damage rejected");
        check(armor.damage(lifecycle, Leg.LEFT_FRONT, 30), "Partial armor damage accepted");
        check(armor.health(Leg.LEFT_FRONT) == 50 && armor.health(Leg.RIGHT_FRONT) == 80, "Damage remains local");
        check(lifecycle.view().phase() == Phase.ACTIVE, "Partial damage does not stagger");
        check(armor.damage(lifecycle, Leg.LEFT_FRONT, 10000), "Overkill clamps and breaks");
        check(lifecycle.view().brokenLegs() == 1 && armor.health(Leg.LEFT_FRONT) == 0, "HP/mask agree");
        lifecycle.tick();
        long serial = lifecycle.view().serial();
        check(!armor.damage(lifecycle, Leg.LEFT_FRONT, 10), "Repeated break rejected");
        check(armor.damage(lifecycle, Leg.RIGHT_REAR, 80), "Concurrent other leg breaks");
        check(lifecycle.view().serial() == serial && lifecycle.view().elapsed() == 1, "No stagger restart");
        WalkerLifecycle restored = WalkerLifecycle.restore(timing, false, lifecycle.snapshot());
        check(restored.view().equals(lifecycle.view()), "Snapshot round trip retains phase timer/action/mask/serial");
        check(restored.drainSignals().isEmpty(), "No replay of delivered events");
        restored.tick(); restored.tick();
        check(restored.view().weakpointOpen(), "Resumed collapse reaches exposure at original deadline");
        WalkerLifecycle exposed = WalkerLifecycle.restore(timing, false, restored.snapshot());
        for (int i = 0; i < 4; i++) exposed.tick();
        check(!exposed.view().weakpointOpen() && exposed.view().phase() == Phase.RECOVERING, "Core closes on schedule after load");
        check(!exposed.beginTransport(), "Transport cannot cancel recovery");
        exposed.tick(); exposed.tick();
        check(exposed.beginTransport(), "Active entity can become cargo");
        check(!armor.damage(exposed, Leg.RIGHT_FRONT, 80), "Transport protects remaining armor");
        check(exposed.view().brokenLegs() == 33, "Transport retains broken mask");
        check(exposed.release() && !exposed.release(), "Release once only");
        check(!exposed.view().weaponsEnabled(), "Falling cannot fight");
        for (int i = 0; i < 500; i++) exposed.tick();
        check(exposed.view().phase() == Phase.FALLING, "Timer never invents ground collision");
        check(exposed.landed(), "Server collision starts landing");
        exposed.tick(); check(!exposed.view().weaponsEnabled(), "Landing animation gates AI");
        exposed.tick(); check(exposed.view().weaponsEnabled(), "Landing completion enables AI");
        WalkerArmor loadedArmor = new WalkerArmor();
        int mask = loadedArmor.restore(new float[] {65, Float.NaN, -20, 1000, 25, 30}, 1);
        check(mask == 5 && loadedArmor.health(Leg.LEFT_FRONT) == 0, "Broken mask overrides stale HP");
        check(loadedArmor.health(Leg.LEFT_MIDDLE) == 80 && loadedArmor.health(Leg.RIGHT_FRONT) == 80, "Invalid/out-of-range HP repaired");
        check(loadedArmor.health(Leg.RIGHT_MIDDLE) == 25, "Partial armor saved independently");
        exposed.kill(); exposed.tick();
        WalkerLifecycle dying = WalkerLifecycle.restore(timing, false, exposed.snapshot());
        dying.tick(); dying.tick();
        check(dying.view().phase() == Phase.REMOVED, "Loaded death completes without replaying defeat");
        check(dying.drainSignals().stream().noneMatch(s -> s.event() == Event.DEFEATED), "No duplicate death side effects on restore");
        WalkerLifecycle invalid = WalkerLifecycle.restore(timing, false,
                new Snapshot(Phase.ACTIVE, -3, -1, -1, WalkerAction.DEATH));
        check(invalid.view().elapsed() == 0 && invalid.view().serial() == 1 && invalid.view().brokenLegs() == 63,
                "Malformed counters and mask bounded");
        check(invalid.view().action() == WalkerAction.IDLE, "Lifecycle action cannot enter through combat snapshot");
        System.out.println("Walker entity state: " + count + " checks passed");
    }
}
