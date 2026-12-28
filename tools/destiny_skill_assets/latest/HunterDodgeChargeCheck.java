package com.atlanticpho.destiny2mod.ability;

import net.minecraft.nbt.CompoundTag;

/** Executes the actual saved-charge refund path without a player or world. */
public final class HunterDodgeChargeCheck {
    public static void main(String[] args){
        int checks=0;
        for(int count=0;count<=2;count++)for(int remaining:new int[]{1,215,600}){
            var state=new CompoundTag();state.putInt("available",count);state.putInt("remaining",count==2?0:remaining);
            int restored=NativeMeleeGameplay.restoreOneCharge(state,2);
            if(restored!=Math.min(2,count+1)||state.getInt("available")!=restored)
                throw new AssertionError("Dodge must restore exactly one missing charge");
            if(state.getInt("remaining")!=(restored==2?0:remaining))
                throw new AssertionError("Dodge changed the other pending recharge clock");
            checks++;
        }
        var once=new CompoundTag();once.putInt("available",1);once.putInt("remaining",237);
        NativeMeleeGameplay.restoreOneCharge(once,2);
        if(once.getInt("available")!=2||once.getInt("remaining")!=0)
            throw new AssertionError("The real one-spare-charge regression remains");
        System.out.println("HunterDodgeChargeCheck passed: "+(checks+1)+" saved-charge cases; no player/world/client created.");
    }
    private HunterDodgeChargeCheck(){}
}
