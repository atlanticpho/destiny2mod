import com.atlanticpho.destiny2mod.client.animation.GuardianGaitPose;
import com.atlanticpho.destiny2mod.client.animation.GuardianGaitPose.State;
import com.atlanticpho.destiny2mod.client.animation.GuardianGaitPose.Snapshot;

/** Pure gait checks; no client, renderer, OpenGL, or tick-rate-dependent rendering state. */
public final class GuardianGaitChecks {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static void near(float expected, float actual, String message) {
        check(Math.abs(expected - actual) < .00001f, message + ": " + actual);
    }
    private static void finite(Snapshot pose) {
        for (float value : new float[]{pose.movement(), pose.sprint(), pose.airborne(), pose.forward(),
            pose.right(), pose.turn(), pose.landing(), pose.falling(), pose.weight(), pose.torsoPitch(),
            pose.torsoRoll(), pose.knee(Float.NaN), pose.elbow(Float.POSITIVE_INFINITY), pose.legPitch(.3f)})
            check(Float.isFinite(value), "Nonfinite pose");
        check(pose.movement() >= 0 && pose.movement() <= 1, "Movement escaped blend range");
        check(pose.airborne() >= 0 && pose.airborne() <= 1, "Airborne escaped blend range");
        check(pose.landing() >= 0 && pose.landing() <= 1, "Landing escaped blend range");
        check(pose.forward() * pose.forward() + pose.right() * pose.right() <= 1.00001f,
            "Direction blending creates a transient diagonal speed boost");
        check(Math.abs(pose.torsoRoll()) <= Math.toRadians(8.51), "Excessive lateral body tilt");
    }
    private static void ground(State state, float amount, boolean sprint, double x, double z, float yaw) {
        state.update(amount, sprint, true, x, 0, z, yaw, true);
    }

    public static void main(String[] args) {
        var forward = GuardianGaitPose.direction(0, .2, 0);
        near(1, forward.forward(), "Yaw-zero forward direction");
        near(0, forward.right(), "Forward leaked strafe");
        var right = GuardianGaitPose.direction(-.2, 0, 0);
        near(1, right.right(), "Right direction sign");
        var facingWest = GuardianGaitPose.direction(-.2, 0, 90);
        near(1, facingWest.forward(), "Direction not relative to body yaw");
        var diagonal = GuardianGaitPose.direction(-.2, .2, 0);
        near(1, diagonal.forward() * diagonal.forward() + diagonal.right() * diagonal.right(),
            "Diagonal direction has an unintended speed boost");
        near(diagonal.forward(), diagonal.right(), "Diagonal direction is asymmetric");
        near(-1, GuardianGaitPose.direction(0, -.2, 0).forward(), "Backward direction sign");
        near(0, GuardianGaitPose.direction(.00001, 0, 0).right(), "Idle network jitter causes lean");
        near(0, GuardianGaitPose.direction(Double.NaN, 1, 0).forward(), "NaN direction escaped");
        near(0, GuardianGaitPose.direction(1, 1, Float.NaN).right(), "NaN yaw escaped");

        State gait = new State();
        for (int i = 0; i < 8; i++) ground(gait, 1, false, 0, .2, 0);
        float walkPitch = gait.sample(1).torsoPitch();
        for (int i = 0; i < 8; i++) ground(gait, 1, true, 0, .3, 0);
        check(gait.sample(1).torsoPitch() > walkPitch, "Sprint does not increase forward balance");
        near((float)Math.toRadians(10), gait.sample(1).torsoPitch(), "Sprint exceeds tuning");
        for (int i = 0; i < 8; i++) ground(gait, 1, true, -.2, .2, 0);
        check(gait.sample(1).torsoRoll() < 0, "Strafe has no lateral balance");
        check(gait.sample(1).torsoPitch() < Math.toRadians(10), "Diagonal has full forward lean");
        for (int i = 0; i < 8; i++) ground(gait, 0, false, 0, 0, i * 15);
        near(0, gait.sample(1).torsoPitch(), "Stopped player retains forward lean");
        near(0, gait.sample(1).torsoRoll(), "Standing turn incorrectly produces running lean");
        near(0, gait.sample(1).knee((float)Math.PI), "Stopped player retains bent knees");
        near(0, gait.sample(1).elbow(0), "Stopped player retains bent elbows");
        State yawWrap = new State();
        ground(yawWrap, 1, true, 0, .2, 179);
        ground(yawWrap, 1, true, 0, .2, -179);
        near(2f / 30, yawWrap.sample(1).turn(), "Yaw wrap produced a 358-degree turn");

        State jump = new State();
        ground(jump, 0, false, 0, 0, 0);
        for (int i = 0; i < 5; i++) jump.update(0, false, false, 0, .25, 0, 0, true);
        near(1, jump.sample(1).airborne(), "Standing jump did not reach airborne pose");
        float raisedKnee = jump.sample(1).knee(0);
        for (int i = 0; i < 5; i++) jump.update(0, false, false, 0, -.8, 0, 0, true);
        check(jump.sample(1).knee(0) < raisedKnee, "Falling does not prepare leg extension");
        var beforeLanding = jump.sample(1);
        ground(jump, 0, false, 0, 0, 0);
        check(jump.sample(0).equals(beforeLanding), "Landing discontinuity at frame boundary");
        check(jump.sample(1).landing() > .9f, "Landing has no impact response");
        near(.75f, jump.sample(1).airborne(), "Landing snaps out of airborne pose");
        for (int i = 0; i < 8; i++) ground(jump, 0, false, 0, 0, 0);
        near(0, jump.sample(1).landing(), "Landing response did not settle");
        near(0, jump.sample(1).knee(0), "Landing knees did not return to rest");

        State slowFrames = new State(), fastFrames = new State();
        for (int tick = 0; tick < 80; tick++) {
            boolean grounded = tick < 10 || tick > 30;
            for (State state : new State[]{slowFrames, fastFrames})
                state.update(tick < 50 ? 1 : 0, tick < 20, grounded, -.1, grounded ? 0 : -.4,
                    .2, tick * 3, true);
            for (int frame = 0; frame < 2; frame++) finite(slowFrames.sample(frame / 2f));
            for (int frame = 0; frame < 12; frame++) finite(fastFrames.sample(frame / 12f));
            check(slowFrames.sample(.625f).equals(fastFrames.sample(.625f)),
                "Render frequency changed the sampled pose");
        }
        check(fastFrames.sample(-1).equals(fastFrames.sample(0)), "Negative partial tick extrapolates");
        check(fastFrames.sample(2).equals(fastFrames.sample(1)), "Large partial tick extrapolates");
        finite(fastFrames.sample(Float.NaN));
        finite(fastFrames.sample(Float.POSITIVE_INFINITY));
        fastFrames.update(Float.NaN, true, false, Double.NaN, Double.POSITIVE_INFINITY, 0, Float.NaN, true);
        finite(fastFrames.sample(.5f));
        fastFrames.update(1, true, false, 100, -100, 0, 0, true);
        ground(fastFrames, 0, false, 0, 0, 0);
        near(0, fastFrames.sample(1).landing(), "Teleport caused a false landing impulse");
        State suppressed = new State();
        suppressed.update(1, true, false, 0, -.8, .2, 0, true);
        for (int i = 0; i < 30; i++) suppressed.update(1, true, false, 0, -.8, .2, 0, false);
        check(suppressed.sample(1).weight() < .001, "Suppressed action retains gait weight");
        ground(suppressed, 0, false, 0, 0, 0);
        near(0, suppressed.sample(1).landing(), "Returning from an authored action creates impact");
        check(Float.isFinite(GuardianGaitPose.knee(Float.NaN, Float.NaN, Float.POSITIVE_INFINITY, 2)),
            "Invalid direct knee input escaped");
        check(Float.isFinite(GuardianGaitPose.elbow(Float.NaN, -1, 2, Float.NaN)),
            "Invalid direct elbow input escaped");
        System.out.println("PASS: " + checks + " gait checks; directions, stop, sprint, turn wrap, air/landing, frame independence, invalid inputs");
    }
}
