package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.NativeSwarmDamagePolicy;

/** Source-selection/curve development diagnostic; does not replace paid casts. */
public final class NativeSwarmDamageProbe {
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static void near(float actual,float expected,String why){check(Math.abs(actual-expected)<2e-5,why+": "+actual);}
    public static void main(String[] ignored){
        check(NativeSwarmDamagePolicy.selectWork(NativeSwarmDamagePolicy.ORDINARY_MC)==16,"ordinary absence must select only16");
        for(int kind=0;kind<32;kind++)for(int parent=0;parent<2;parent++)for(int tagged=0;tagged<2;tagged++){
            final int k=kind,p=parent,t=tagged;
            var facts=new NativeSwarmDamagePolicy.Facts(){
                public boolean hasField3c(){return p!=0;}
                public boolean kindMask18000(){return ((0x18000>>>k)&1)!=0;}
                public int[] merged977ATags(){var words=new int[14];if(t!=0)words[6]=0x8000;return words;}
            };
            int expected=tagged!=0?17:parent==0||kind==15||kind==16?16:-1;
            check(NativeSwarmDamagePolicy.selectWork(facts)==expected,"original mutually exclusive recipient predicates");
        }
        double r16=NativeSwarmDamagePolicy.sourceRadius(16,1),r17=NativeSwarmDamagePolicy.sourceRadius(17,99);
        check(Math.abs(r16-1.4)<1e-6&&r17==2,"independent source radii and fixed Work17 scale");
        near(NativeSwarmDamagePolicy.weight(16,0,1),1,"Work16 core");
        near(NativeSwarmDamagePolicy.weight(16,r16,1),0,"Work16 outer boundary");
        near(NativeSwarmDamagePolicy.weight(17,0,1),1,"Work17 core");
        near(NativeSwarmDamagePolicy.weight(17,r17,1),.2f,"Work17 own outer lerp");
        near(NativeSwarmDamagePolicy.weight(17,r17+.001,1),0,"physical admission precedes nonzero edge curve");
        near(NativeSwarmDamagePolicy.weight(16,0,0),0,"explicit zero input makes no query, not silently substituted");
        float inner=NativeSwarmDamagePolicy.weight(16,r16*.2,1),middle=NativeSwarmDamagePolicy.weight(16,r16*.5,1),outer=NativeSwarmDamagePolicy.weight(16,r16*.8,1);
        check(inner>middle&&middle>outer&&outer>0,"source curve falls across neighboring collider distances");
        boolean rejected=false;try{NativeSwarmDamagePolicy.sourceRadius(16,Double.NaN);}catch(IllegalArgumentException expected){rejected=true;}
        check(rejected,"unknown numeric input must not become0 or1");
        System.out.println("Swarm own damage policy PASS:128 source recipient combinations, independent radii, original falloff/outer lerp, explicit scale boundaries; development diagnostic only");
    }
    private NativeSwarmDamageProbe(){}
}
