package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.client.animation.GuardianActionDefinitions;

/** Actual action resolution, including the empty-import regression. A retained
 * MC action is deliberately not treated as a newly imported native action. */
public final class HunterMinorDispatchCheck {
    public static void main(String[] args){
        int checks=0;
        for(var pair:new Object[][]{{9,"basic_melee"},{25,"combination_blow"},
                {49,"native_245048_snare_a8d8"},{61,"native_245048_weighted_knife_ab51"},
                {62,"native_245048_knife_trick_ab11"},{179,"native_245048_snare_a80a"},{180,"native_245048_snare_a80a"}}){
            int action=(int)pair[0];String expected=(String)pair[1];
            var resolved=GuardianActionDefinitions.resolve(action,false,false,0,0,0);
            if(resolved==null||!resolved.clip().equals(expected))throw new AssertionError("Action "+action+" resolved "+resolved);
            checks++;
        }
        if(NativeMeleeAnimations.action(9)!=null||NativeMeleeAnimations.action(25)!=null)
            throw new AssertionError("An empty imported clip still intercepts a retained MC action");
        System.out.println("HunterMinorDispatchCheck passed: "+(checks+1)+" actual source/MC dispatch cases; native gap remains explicit.");
    }
    private HunterMinorDispatchCheck(){}
}
