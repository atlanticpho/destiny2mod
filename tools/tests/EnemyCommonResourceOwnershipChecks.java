package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler;
import java.util.LinkedHashMap;

/** Compile and run with the gameTest instrumented classes for source-read counters.
 * Actual packaged common data. Entity registration prepares its referenced
 * species; subsequent animation/geometry reads perform no resource I/O. */
public final class EnemyCommonResourceOwnershipChecks {
    public static void main(String[] args){
        if(!FallenAssets.sourceReads().isEmpty())throw new AssertionError("Fixture did not begin before common data loading");
        var species=FallenVariant.ALL.values().stream().map(FallenVariant::species).distinct().toList();
        var banks=new LinkedHashMap<String,FallenAssets.Bank>();
        for(String name:species){FallenAssets.registerSpecies(name);banks.put(name,FallenAssets.bank(name));}
        var prepared=FallenAssets.sourceReads();
        if(prepared.size()!=species.size()+1||prepared.values().stream().anyMatch(count->count!=1))
            throw new AssertionError("Registration did not load exactly one bank per referenced species plus variant metadata: "+prepared);
        for(int frame=0;frame<32;frame++)for(var variant:FallenVariant.ALL.values()){
            var definition=FallenAssets.variant(variant);var bank=FallenAssets.bank(variant.species());
            if(bank!=banks.get(variant.species()))throw new AssertionError("Animation lookup replaced registered common data");
            if(FallenAssets.clip(variant,definition.idle()).bone(0,0).length!=6)throw new AssertionError("Actual packaged pose did not sample");
        }
        for(String name:species)FallenAssets.registerSpecies(name);
        if(!prepared.equals(FallenAssets.sourceReads()))throw new AssertionError("Animation lookups reopened packaged common resources");
        var walker=WalkerPoseSampler.loadDefault();int walkerReads=WalkerPoseSampler.defaultSourceReads();
        if(walkerReads!=1||walker.boneCount()==0||walker.cubeCount()==0)throw new AssertionError("Walker physical source did not decode once");
        for(int frame=0;frame<64;frame++){
            if(WalkerPoseSampler.loadDefault()!=walker)throw new AssertionError("Walker source owner changed between poses");
            walker.sample("80BFB5C1",frame/30.0,null,0);
        }
        if(WalkerPoseSampler.defaultSourceReads()!=walkerReads)throw new AssertionError("Walker poses reopened packaged physical data");
        System.out.println("PASS EnemyCommonResourceOwnershipChecks: actual_species="+species.size()+" variants="+FallenVariant.ALL.size()
            +" resource_reads="+prepared+" walker_reads="+walkerReads+" performance_measured=false client=false");
    }
}
