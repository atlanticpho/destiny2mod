package com.atlanticpho.destiny2mod.range;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

public final class RangeLoadedIndexChecks {
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args){
        var data=new RangeData();data.ai=true;data.movement=false;data.targetEpoch=19;
        data.loadedTargets.add(UUID.randomUUID());
        var saved=data.save(new CompoundTag(),null);var loaded=RangeData.load(saved,null);
        check(loaded.ai&&!loaded.movement&&loaded.targetEpoch==19,"World settings and target epoch changed");
        check(loaded.loadedTargets.isEmpty(),"Loaded target identities must reconstruct from actual joins");
        check(!saved.contains("LoadedTargets"),"Ephemeral target lookup must not become persistent membership");
        System.out.println("PASS: range loaded lookup persistence; world=false entities=false");
    }
}
