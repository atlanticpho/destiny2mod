import com.atlanticpho.destiny2mod.ability.ArcAbilityRules;
import com.atlanticpho.destiny2mod.ability.SprintCharge;
import com.atlanticpho.destiny2mod.ability.PulseAppearance;
public final class ArcAbilityChecks {
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    public static void main(String[] args) {
        check(ArcAbilityRules.canUse(true,0,0),"Ready request refused");
        check(!ArcAbilityRules.canUse(false,0,0),"Wrong class accepted");
        check(!ArcAbilityRules.canUse(true,1,0),"Repeated request bypasses charge");
        check(!ArcAbilityRules.canUse(true,0,1),"Overlapping cast accepted");
        check(!ArcAbilityRules.canUse(true,-1,0),"Invalid cooldown accepted");
        check(!ArcAbilityRules.charged(29)&&ArcAbilityRules.charged(30),"Sprint threshold boundary");
        int pulses=0;
        for(int age=-1;age<250;age++)if(ArcAbilityRules.pulseDue(age))pulses++;
        check(pulses==ArcAbilityRules.PULSE_COUNT,"Extra pulses or missing first/last pulse");
        // Preserve the MOD's existing 12/9 tuning while replacing its renderer.
        // This is a gameplay regression fixture, not evidence of original D2 timing.
        int[] expectedPulseTicks={0,12,24,36,48,60,72,84,96};
        check(ArcAbilityRules.PULSE_INTERVAL==12&&ArcAbilityRules.PULSE_COUNT==9,
            "Visual work changed the MOD pulse tuning");
        for(int age=-1;age<=120;age++) {
            boolean expected=false;
            for(int tick:expectedPulseTicks)if(age==tick)expected=true;
            check(ArcAbilityRules.pulseDue(age)==expected,"Pulse schedule changed at tick "+age);
        }
        int lastPulse=ArcAbilityRules.PULSE_INTERVAL*(ArcAbilityRules.PULSE_COUNT-1);
        check(ArcAbilityRules.pulseDue(0)&&ArcAbilityRules.pulseDue(lastPulse)
            &&!ArcAbilityRules.pulseDue(lastPulse+1)
            &&!ArcAbilityRules.pulseDue(ArcAbilityRules.PULSE_INTERVAL*ArcAbilityRules.PULSE_COUNT),
            "Pulse lifetime boundary");
        check(ArcAbilityRules.RELEASE_TICK>0&&ArcAbilityRules.RELEASE_TICK<ArcAbilityRules.THROW_TICKS,"Throw release timing");
        check(ArcAbilityRules.missCooldown()==200,"Miss refund must leave ten seconds");
        check(ArcAbilityRules.DASH_SPEED*ArcAbilityRules.DASH_TICKS<=6,"Unbounded dash distance");
        check(ArcAbilityRules.DASH_START>0,"Shoulder wind-up missing");
        check(ArcAbilityRules.DASH_START+ArcAbilityRules.DASH_TICKS<ArcAbilityRules.STRIKE_TICKS,
            "Propulsion must end before landing/recovery and camera restoration");
        var charge=new SprintCharge();int ready=0;
        for(int i=0;i<=30;i++)ready=charge.sample(true,true,i*.02,0);
        check(ArcAbilityRules.charged(ready),"Slow actual sprint never becomes ready");
        check(ArcAbilityRules.charged(charge.sample(true,true,.6,0)),"Single missing movement packet erased charge");
        check(ArcAbilityRules.charged(charge.sample(true,true,.6,0)),"Two-tick packet gap erased charge");
        for(int i=2;i<=SprintCharge.PACKET_GRACE;i++)ready=charge.sample(true,true,.6,0);
        check(ready==0,"Standing at a wall retains charge");
        charge.reset();double x=0;
        for(int i=0;i<50;i++){if(i%3==0)x+=.24;ready=charge.sample(true,true,x,0);}
        check(ArcAbilityRules.charged(ready),"Batched movement packets prevent charging");
        check(charge.sample(true,false,x+.1,0)==0,"Walking counts as sprint");
        charge.reset();x=0;
        for(int i=0;i<60;i++){if(i%5==0)x+=.3;ready=charge.sample(true,true,x,0);}
        check(ArcAbilityRules.charged(ready),"Four-tick movement packet gaps erase sustained sprint");
        charge.reset();x=0;
        for(int i=0;i<60;i++){if(i%6==0)x+=1.68;ready=charge.sample(true,true,x,0);}
        check(ArcAbilityRules.charged(ready),"Batched normal-speed sprint mistaken for teleport");
        charge.reset();charge.sample(true,true,0,0);
        for(int i=1;i<=29;i++)ready=charge.sample(true,true,i*.01,0);
        check(ready==29,"Slow movement is incorrectly speed-gated");
        for(int i=0;i<SprintCharge.PACKET_GRACE;i++)check(charge.sample(true,true,.29,0)==29,"Standing completes partial charge");
        check(charge.sample(true,true,.29,0)==0,"Wall stop fails to clear progress");
        charge.reset();charge.sample(true,true,0,0);
        for(int i=0;i<100;i++)check(charge.sample(true,true,0,0)==0,"Stationary sprint grants charge");
        check(charge.sample(true,true,Double.NaN,0)==0,"Nonfinite movement accepted");
        check(charge.sample(true,true,x+10,0)==0,"Teleport counts as sprint");
        for(float age=0;age<120;age+=.25f){
            check(PulseAppearance.radius(age)>=0&&PulseAppearance.radius(age)<=3,"Pulse shell exceeds damage radius");
            check(PulseAppearance.shellAlpha(age)>=0&&PulseAppearance.shellAlpha(age)<=1,"Invalid pulse opacity");
        }
        check(PulseAppearance.radius(1)<PulseAppearance.radius(4)&&PulseAppearance.radius(4)<PulseAppearance.radius(9),"Pulse shell must expand");
        check(PulseAppearance.flash(0)==1&&PulseAppearance.flash(5)==0
            &&PulseAppearance.flash(ArcAbilityRules.PULSE_INTERVAL)==1,"Pulse flash not synchronized with damage");
        float lifetime=ArcAbilityRules.PULSE_INTERVAL*ArcAbilityRules.PULSE_COUNT;
        check(!PulseAppearance.alive(-1)&&PulseAppearance.alive(lifetime-1)&&!PulseAppearance.alive(lifetime),
            "Pulse visual lifetime boundary");
        System.out.println("PASS: Arc ability gating, independent charge rules, pulse lifetime and bounded dash");
    }
}
