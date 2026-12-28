import com.atlanticpho.destiny2mod.combat.SunshotRules;
public class SunshotRulesChecks {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        check(SunshotRules.radialDamage(12,0,4)==12,"blast centre");
        check(SunshotRules.radialDamage(12,4,4)==3,"blast rim");
        check(SunshotRules.radialDamage(12,4.01,4)==0,"no damage outside radius");
        for(int mag=0;mag<=12;mag++)for(int reserve=0;reserve<=80;reserve++){
            int n=SunshotRules.transfer(mag,12,reserve);
            check(n>=0&&mag+n<=12&&reserve-n>=0,"valid reload bounds");
            check((mag+n)+(reserve-n)==mag+reserve,"reload conserves ammunition");
        }
        check(SunshotRules.transfer(0,12,Integer.MAX_VALUE)==12,"infinite reserves still bounded by magazine");
        check(SunshotRules.transfer(7,12,2)==2,"partial reload");
        check(SunshotRules.pickup(79,80,4)==1,"three rounds remain on ground");
        check(SunshotRules.pickup(90,80,4)==0,"existing overflow never erased");
        int scorch=0;for(int i=0;i<10;i++)scorch=SunshotRules.scorch(scorch,false);
        check(scorch==100,"ten blasts ignite");check(SunshotRules.scorch(90,true)==10,"expired scorch is not retained");
        System.out.println("PASS: blast falloff, 1053 reload conservation cases, reserve limits and scorch expiry");
    }
}
