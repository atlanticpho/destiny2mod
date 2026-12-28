import com.atlanticpho.destiny2mod.enemy.skiff.SkiffFlightPlan;
import static com.atlanticpho.destiny2mod.enemy.skiff.SkiffFlightPlan.*;

public final class SkiffFlightPlanCheck {
    static int checks;
    static void check(boolean value,String message) { ++checks;if(!value)throw new AssertionError(message); }
    public static void main(String[] args) {
        check(phase(0)==Phase.APPROACH,"Start in approach");
        check(phase(APPROACH_TICKS-1)==Phase.APPROACH,"Approach must finish before hover");
        check(phase(APPROACH_TICKS)==Phase.HOLD,"Hover boundary");
        check(phase(RELEASE_TICK-1)==Phase.HOLD,"Cargo retained through last hover tick");
        check(phase(RELEASE_TICK)==Phase.DEPART,"Release before departing");
        check(phase(END_TICK-1)==Phase.DEPART&&phase(END_TICK)==Phase.FINISHED,"Departure removal boundary");
        check(approachProgress(0)==0&&approachProgress(APPROACH_TICKS)==1,"Arrive at exact waypoint");
        check(departProgress(RELEASE_TICK)==0&&departProgress(END_TICK)==1,"Depart from exact waypoint");
        check(approachProgress(-50)==0&&departProgress(END_TICK+100)==1,"Out-of-range save times clamp");
        double prior=0;
        for(int tick=0;tick<=APPROACH_TICKS;tick++) {
            double p=approachProgress(tick);check(p>=prior&&p<=1,"Approach monotonic");prior=p;
        }
        prior=0;
        for(int tick=RELEASE_TICK;tick<=END_TICK;tick++) {
            double p=departProgress(tick);check(p>=prior&&p<=1,"Departure monotonic");prior=p;
        }
        System.out.println("Skiff flight plan: "+checks+" checks passed");
    }
}
