import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatAI;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerAimSmoother;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity.Kind;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler;
import net.minecraft.world.phys.Vec3;

/** Production ballistic solver and actual packaged cannon FK, runnable without a game server. */
public final class WalkerCombatMathChecks {
    private static int checks;
    private static void check(boolean value, String message) { ++checks; if (!value) throw new AssertionError(message); }
    public static void main(String[] args) {
        var smooth = new WalkerAimSmoother();
        smooth.tick(0, 0);
        smooth.tick(10, -6);
        check(smooth.yaw(0) == 0 && smooth.yaw(0.5F) == 2.5F && smooth.yaw(1) == 5, "Packet target retains a continuous render interval");
        check(smooth.pitch(0.5F) == -1.5F, "Pitch shares the same interpolation clock");
        float boundary = smooth.yaw(1);
        smooth.tick(20, -12);
        check(smooth.yaw(0) == boundary && smooth.yaw(1) < 20, "Tick boundary is continuous even when a new packet arrives");
        for (int i = 0; i < 40; ++i) {
            float previous = smooth.yaw(1);
            smooth.tick(20, -12);
            check(smooth.yaw(0) == previous && smooth.yaw(1) >= previous && smooth.yaw(1) <= 20, "Missing packets cannot overshoot or restart interpolation");
        }
        check(Math.abs(smooth.yaw(1) - 20) < 0.0001, "Stationary aim converges without extrapolation");
        for (double distance : new double[] {8, 15, 25, 40}) for (double height : new double[] {-6, -2, 0, 5}) {
            Vec3 target = new Vec3(distance, height, 0);
            Vec3 velocity = WalkerCombatAI.ballisticVelocity(Vec3.ZERO, target);
            check(velocity != null, "Reachable shot has a low arc");
            Vec3 pos = Vec3.ZERO, motion = velocity;
            for (int i = 0; i < 120; i++) {
                Vec3 next = pos.add(motion);
                if (next.x >= distance) {
                    Vec3 crossing = pos.lerp(next, (distance - pos.x) / (next.x - pos.x));
                    check(crossing.distanceTo(target) < 0.004, "Discrete no-drag trajectory reaches intended aim plane");
                    break;
                }
                pos = next; motion = motion.add(0, -Kind.CANNON.gravity, 0);
                check(i < 119, "Trajectory reaches aim plane within TTL");
            }
        }
        check(WalkerCombatAI.ballisticVelocity(Vec3.ZERO, new Vec3(0, 5, 0)) == null, "No undefined vertical solver");
        check(WalkerCombatAI.ballisticVelocity(Vec3.ZERO, new Vec3(1000, 1000, 0)) == null, "Unreachable target rejected");
        var sampler = WalkerPoseSampler.loadDefault();
        for (float scale : new float[] {1, 2}) for (double time : new double[] {0, 0.5, 1, 2, 4}) {
            var socket = sampler.world(sampler.sample("80BFB5C1", time, null, 0), Vec3.ZERO, 0, scale)
                    .socket(WalkerPoseSampler.Socket.MACHINE_GUN_MUZZLE);
            var desired = new Vec3(0, 1.35, 9 * scale).subtract(socket.position()).normalize();
            check(socket.forward().dot(desired) > Math.cos(Math.toRadians(30)), "Packaged chin axis admits front golem at both scales");
            var one = sampler.world(sampler.sample("80BFB5C1", time, null, 0), Vec3.ZERO, 0, 1)
                    .socket(WalkerPoseSampler.Socket.MACHINE_GUN_MUZZLE);
            check(socket.position().distanceTo(one.position().scale(scale)) < 0.000001, "Physical scale applies to muzzle offset exactly once");
        }
        for (Vec3 target : new Vec3[] {new Vec3(0, 1, 25), new Vec3(-20, 3, 20), new Vec3(20, 1, 15)}) {
            float yaw = 0, pitch = 0;
            for (int tick = 0; tick < 60; tick++) {
                var pose = sampler.world(sampler.sample("80BFB5D3", 2, null, 0, yaw, pitch), Vec3.ZERO, 0, 1);
                var socket = pose.socket(WalkerPoseSampler.Socket.CANNON_MUZZLE);
                Vec3 desired = WalkerCombatAI.ballisticVelocity(socket.position(), target);
                check(desired != null, "Actual socket can reach target");
                var next = WalkerCombatAI.stepAim(yaw, pitch, socket.forward(), desired);
                check(Math.abs(next.yaw() - yaw) <= 3.001 && Math.abs(next.pitch() - pitch) <= 2.001, "Servo slew bounded");
                yaw = next.yaw(); pitch = next.pitch();
                check(Math.abs(yaw) <= 100 && pitch >= -25 && pitch <= 35, "Mechanical limits hold");
            }
            var socket = sampler.world(sampler.sample("80BFB5D3", 2, null, 0, yaw, pitch), Vec3.ZERO, 0, 1)
                    .socket(WalkerPoseSampler.Socket.CANNON_MUZZLE);
            var desired = WalkerCombatAI.ballisticVelocity(socket.position(), target);
            check(socket.forward().dot(desired.normalize()) > Math.cos(Math.toRadians(4)), "Actual canted barrel converges to ballistic direction");
        }
        System.out.println("Walker combat math: " + checks + " checks passed");
    }
}
