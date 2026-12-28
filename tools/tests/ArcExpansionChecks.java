import com.atlanticpho.destiny2mod.ability.ArcExpansionRules;
import com.atlanticpho.destiny2mod.ability.ArcAbilityRules;
public final class ArcExpansionChecks {
    static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);}
    public static void main(String[] args){
        long start=200,end=start+ArcAbilityRules.SLIDE_GRACE;
        check(ArcExpansionRules.slideChargeWindow(start,end),"Priming lost on entering slide");
        check(ArcExpansionRules.slideChargeWindow(start+9,end),"Priming lost before 500ms");
        check(!ArcExpansionRules.slideChargeWindow(start+10,end),"Priming survives past 500ms");
        check(!ArcExpansionRules.slideChargeWindow(start,-1),"Unprimed slide gains charge");
        check(ArcAbilityRules.missCooldown()==200&&ArcAbilityRules.MELEE_COOLDOWN==600,"Hit/miss cooldown contract");
        check(ArcExpansionRules.THUNDER_HIT_TICK==5&&4/20f<ArcExpansionRules.THUNDER_HIT_SECONDS&&5/20f>=ArcExpansionRules.THUNDER_HIT_SECONDS,"Selected 20E3 delay precedes the physical release actor on tick 5");
        check(ArcExpansionRules.thunderDamage(-20)==10&&ArcExpansionRules.thunderDamage(80)==32,"Charge damage clamp");
        check(ArcExpansionRules.thunderRange(0)==3&&ArcExpansionRules.thunderRange(40)==7,"Visual/hit range endpoints");
        check(ArcExpansionRules.inCone(7,1,7),"Maximum-range forward target missed");
        check(!ArcExpansionRules.inCone(7.01,1,7),"Target beyond range hit");
        check(!ArcExpansionRules.inCone(3,0,7)&&!ArcExpansionRules.inCone(3,-1,7),"Side/rear target hit");
        System.out.println("PASS: slide priming boundary, miss refund, Thunderclap range/damage and forward cone");
    }
}
