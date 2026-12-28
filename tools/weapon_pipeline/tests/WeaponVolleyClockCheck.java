import com.atlanticpho.destiny2mod.combat.WeaponVolleyClock;
import java.util.concurrent.atomic.AtomicLong;

public class WeaponVolleyClockCheck {
    static void check(boolean condition,String text) { if(!condition)throw new AssertionError(text); }
    public static void main(String[] args) {
        var time=new AtomicLong();var clock=new WeaponVolleyClock(7,1000.0/30,time::get);
        check(clock.drain()==1,"initial bolt");check(clock.drain()==0,"duplicate poll");
        time.set(33_000_000);check(clock.drain()==0,"must not truncate to 33 ms");
        time.set(50_000_000);check(clock.drain()==1,"first server tick");
        time.set(100_000_000);check(clock.drain()==2,"fractional absolute deadlines");
        time.set(200_000_000);check(clock.drain()==3&&clock.complete(),"last deadline");
        time.set(Long.MAX_VALUE/2);check(clock.drain()==0,"completed schedule replayed");
        for(double invalid:new double[]{0,Double.NaN,Double.POSITIVE_INFINITY,60001}) {
            try{new WeaponVolleyClock(7,invalid,time::get);throw new AssertionError("invalid timing");}
            catch(IllegalArgumentException expected){}
        }
        for(int invalid:new int[]{0,1,129}) {
            try{new WeaponVolleyClock(invalid,10,time::get);throw new AssertionError("invalid count");}
            catch(IllegalArgumentException expected){}
        }
        System.out.println("WEAPON_VOLLEY_CLOCK_PASS");
    }
}
