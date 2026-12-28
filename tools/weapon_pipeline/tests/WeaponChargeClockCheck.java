import com.atlanticpho.destiny2mod.combat.WeaponChargeClock;
import java.util.concurrent.atomic.AtomicLong;

public final class WeaponChargeClockCheck {
    static void check(boolean v,String message) { if(!v)throw new AssertionError(message); }
    public static void main(String[] args) {
        var now=new AtomicLong(); var c=new WeaponChargeClock(now::get);
        check(!c.ready("a"),"unrequested shot ready"); c.begin("a",800);
        now.set(799_999_999); check(!c.consume("a"),"early shot passed");
        c.begin("a",1); check(!c.ready("a"),"duplicate request shortened duration");
        now.set(800_000_000); check(!c.consume("b"),"wrong request passed");
        check(c.consume("a"),"completed charge rejected"); check(!c.consume("a"),"replayed charge passed");
        c.begin("b",500); now.set(1_000_000_000); c.clear(); now.set(2_000_000_000);
        check(!c.ready("b"),"cancelled charge survived"); c.begin("c",1000);
        now.set(2_900_000_000L); c.begin("d",500); check(!c.ready("d"),"new weapon inherited elapsed charge");
        now.set(3_400_000_000L); check(c.ready("d"),"new weapon duration ignored");
        for(long invalid:new long[]{0,-1,60001,Long.MAX_VALUE}) {
            boolean rejected=false; try{c.begin("x",invalid);}catch(IllegalArgumentException e){rejected=true;}
            check(rejected,"invalid duration accepted");
        }
        System.out.println("WEAPON_CHARGE_CLOCK_PASS");
    }
}
