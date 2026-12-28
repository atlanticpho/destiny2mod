import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.ability.MeleeInput;
public class FistsChecks {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        var key=new MeleeInput();
        check(key.update(true,true,true)==0,"Press must wait for tap/hold distinction");
        check(key.update(false,false,true)==4,"Short release must punch");
        check(key.update(false,false,true)==0,"Release must not repeat");
        int holds=0;
        for(int i=0;i<40;i++)if(key.update(true,true,true)==2)holds++;
        check(holds==1,"Holding C must request one charged attack");
        check(key.update(false,false,true)==0,"Hold release must not also punch");
        check(key.update(false,true,true)==4,"Fast click between ticks lost");
        key.update(true,true,true);key.update(false,false,false);
        check(key.update(false,false,true)==0,"Opening a screen must cancel a pending punch");
        check(!FistsRules.canActivate(true,FistsRules.CHARGE-1,0),"Partial charge activates super");
        check(!FistsRules.canActivate(true,FistsRules.CHARGE,1),"Super interrupts another cast");
        check(!FistsRules.canActivate(false,FistsRules.CHARGE,0),"Invalid player activates super");
        check(FistsRules.canActivate(true,FistsRules.CHARGE,0),"Full super rejected");
        int energy=FistsRules.DURATION;
        for(int i=0;i<100;i++)energy=FistsRules.spend(energy,FistsRules.PUNCH_COST);
        check(energy==0,"Repeated attacks underflow energy");
        check(FistsRules.spend(10,-1)==10,"Negative cost grants energy");
        check(FistsRules.canShoulder(13,0,4,false,600),"LMB must ignore C cooldown");
        check(!FistsRules.canShoulder(13,0,4,true,600),"C must respect its own cooldown");
        check(!FistsRules.canShoulder(11,3,3,false,0),"LMB retriggers before 200ms");
        check(!FistsRules.canShoulder(11,4,4,false,600),"Held LMB restarts and charges the same unfinished attack");
        check(!FistsRules.canShoulder(11,100,100,false,0),"Only the authoritative recovery transition admits the next attack");
        check(!FistsRules.canShoulder(12,8,10,false,0),"Shoulder cancels a leap");
        check(FistsRules.chargedCooldown(600)==300,"C cooldown not halved");
        check(Math.abs(FistsRules.DAMAGE_MULTIPLIER-.4)<1e-6,"Super reduction is not 60 percent");
        for(double yaw=0;yaw<6.28;yaw+=.12){
            double x=4.8*Math.cos(yaw),z=4.8*Math.sin(yaw),dx=.7*Math.cos(yaw),dz=.7*Math.sin(yaw);
            double scale=FistsRules.leapStepScale(x,z,dx,dz);
            check(Math.abs(Math.hypot(x+dx*scale,z+dz*scale)-5)<1e-6,"Leap exceeds range at diagonal heading");
        }
        check(FistsRules.leapStepScale(0,0,.4,.4)==1,"Short leap incorrectly clipped");
        System.out.println("PASS: tap/hold single dispatch, menu cancellation, super gating and bounded energy");
    }
}
