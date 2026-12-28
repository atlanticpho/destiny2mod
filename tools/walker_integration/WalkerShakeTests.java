import com.atlanticpho.destiny2mod.enemy.walker.WalkerImpactShake;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerImpactShake.Angles;

/** Standalone common-math regression; no Minecraft/client bootstrap or Gradle. */
public final class WalkerShakeTests {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static void zero(double age, double distance, double intensity) {
        check(WalkerImpactShake.sample(age, distance, intensity).equals(Angles.ZERO),
                "Expected zero: age=" + age + " distance=" + distance + " intensity=" + intensity);
    }
    private static double magnitude(Angles a) {
        return Math.sqrt(a.pitch()*a.pitch() + a.yaw()*a.yaw() + a.roll()*a.roll());
    }
    public static void main(String[] args) {
        check(WalkerImpactShake.RADIUS == 32 && WalkerImpactShake.DURATION_TICKS == 24,
                "Landing shake contract is 32 blocks / 24 ticks");
        zero(-.01, 0, 1); zero(0, -.01, 1); zero(0, 0, 0); zero(0, 0, -1);
        zero(24, 0, 1); zero(240, 0, 1); zero(0, 32, 1); zero(0, 320, 1);
        check(magnitude(WalkerImpactShake.sample(0, 0, 1)) > 0, "Impact starts immediately");
        check(magnitude(WalkerImpactShake.sample(Math.nextDown(24.0), 0, 1)) > 0,
                "Last sub-tick before cutoff is still sampled");
        check(magnitude(WalkerImpactShake.sample(0, Math.nextDown(32.0), 1)) > 0,
                "Point immediately inside radius is still sampled");
        for (double invalid : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            zero(invalid, 0, 1); zero(0, invalid, 1); zero(0, 0, invalid);
        }
        for (double age : new double[] {0, .5, 3.25, 12, 23.5}) {
            double previous = Double.POSITIVE_INFINITY;
            for (double distance : new double[] {0, 4, 8, 16, 24, 31.9, 32}) {
                double current = magnitude(WalkerImpactShake.sample(age, distance, 1));
                check(current < previous, "Distance attenuation is strictly decreasing at age " + age);
                previous = current;
            }
            Angles full = WalkerImpactShake.sample(age, 4, 1);
            check(full.equals(WalkerImpactShake.sample(age, 4, 100)), "Intensity is capped");
            check(Math.abs(magnitude(WalkerImpactShake.sample(age, 4, .5)) / magnitude(full) - .5) < 1e-12,
                    "Half intensity halves angular magnitude");
        }
        for (int frame = 0; frame < 240; frame++) {
            Angles a = WalkerImpactShake.sample(frame / 10.0, 0, 1);
            check(Double.isFinite(a.pitch()+a.yaw()+a.roll()) && Math.abs(a.pitch()) <= 2.25
                    && Math.abs(a.yaw()) <= .45 && Math.abs(a.roll()) <= .8,
                    "Finite bounded angle, frame " + frame);
        }
        Angles reference = WalkerImpactShake.sample(3.25, 7, .8);
        for (int i = 0; i < 100; i++) {
            WalkerImpactShake.sample(i % 24, i % 32, 1);
            zero(24, 0, 1);
            check(reference.equals(WalkerImpactShake.sample(3.25, 7, .8)),
                    "Repeated/out-of-order sampling must not accumulate or retain another impulse");
        }
        System.out.println("PASS WalkerShakeTests: " + checks + " common-math checks; no client/event integration tested");
    }
}
