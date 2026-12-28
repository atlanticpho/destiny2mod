import com.atlanticpho.destiny2mod.combat.ServerShotClock;
import com.atlanticpho.destiny2mod.combat.ServerBurstCadence;
import java.util.concurrent.atomic.AtomicLong;

public final class ServerCadenceCheck {
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        AtomicLong now = new AtomicLong();
        ServerShotClock clock = new ServerShotClock(now::get);
        ServerBurstCadence burst = new ServerBurstCadence(now::get);
        for (int shot = 0; shot < 3; shot++) {
            now.set(shot * 100_000_000L);
            check(clock.remainingMillis(100) == 0, "intra-burst round rejected: " + shot);
            clock.accept(burst.afterAccepted("weapon:a", 3, 100, 400));
        }
        now.set(300_000_000L);
        check(clock.remainingMillis(100) > 0, "fourth round bypasses burst gap");
        check(clock.remainingMillis(20) > 0, "swap bypasses burst gap");
        now.set(600_000_000L);
        check(clock.remainingMillis(100) == 0, "next burst never becomes ready");
        check(burst.afterAccepted("weapon:a", 3, 100, 400) == 100, "new burst starts mid-sequence");
        check(burst.afterAccepted("weapon:b", 2, 90, 500) == 90, "swap inherits old round index");
        check(burst.afterAccepted("weapon:b", 2, 90, 500) == 500, "two-round burst count ignored");
        now.set(2_000_000_000L);
        check(burst.afterAccepted("weapon:b",2,90,500)==90,"idle/reload resumed a partial burst");
        now.set(0);clock=new ServerShotClock(now::get);burst=new ServerBurstCadence(now::get);
        int accepted=0;
        for (int ms=0;ms<=6000;ms++) {
            now.set(ms*1_000_000L);
            if(clock.remainingMillis(100)==0) {
                clock.accept(burst.afterAccepted("weapon:a",3,100,400));accepted++;
            }
        }
        check(accepted==31,"jitter accumulates extra burst rounds: "+accepted);
        System.out.println("SERVER_CADENCE_PASS");
    }
}
