import com.atlanticpho.destiny2mod.ability.ThundercrashRules;
import com.atlanticpho.destiny2mod.ability.FistsRules;
public class ThundercrashChecks {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args){
        double[] direction={0,0,1};
        var reverse=ThundercrashRules.steer(0,0,1,0,0,-1,1);
        check(reverse[2]>0,"Camera reversal instantly reverses missile");
        for(int t=0;t<60;t++){
            direction=ThundercrashRules.steer(direction[0],direction[1],direction[2],1,0,0,t);
            double length=Math.sqrt(direction[0]*direction[0]+direction[1]*direction[1]+direction[2]*direction[2]);
            check(Math.abs(length-1)<1e-8,"Steering changes speed");
            check(ThundercrashRules.speed(t)>=.65&&ThundercrashRules.speed(t)<=1.15,"Unbounded acceleration");
        }
        check(direction[0]>.5&&direction[1]<-.4,"Cannot steer sideways / late flight does not descend");
        check(ThundercrashRules.budget(63.9,1.15)<.101,"Overshoots travel budget");
        check(ThundercrashRules.budget(65,1)==0,"Exhausted range still propels");
        check(ThundercrashRules.DURATION>ThundercrashRules.CAST+ThundercrashRules.FLIGHT+ThundercrashRules.IMPACT,"Recovery cut by energy expiry");
        check(FistsRules.actionTicks(17)==16&&FistsRules.actionTicks(18)==60&&FistsRules.actionTicks(19)==17,"Source start/recovery boundary differs");
        check(ThundercrashRules.startBody(true)==113&&ThundercrashRules.startBody(false)==117,"Ground and airborne entry must keep distinct source requests");
        check(ThundercrashRules.contactBody(true)==120&&ThundercrashRules.contactBody(false)==118,"Support contact and other impact must keep distinct source requests");
        check(!ThundercrashRules.body(17,120)&&!ThundercrashRules.body(19,113),"Start/contact body requests are not interchangeable");
        for(int action=17;action<=19;action++)check(!FistsRules.canShoulder(action,20,20,false,0),"Roaming attack allowed in missile state");
        System.out.println("PASS: bounded flight, inertial steering, downward decay, recovery and action gates");
    }
}
