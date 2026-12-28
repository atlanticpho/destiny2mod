package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;

/** Read-count fixture at the resource lookup boundary. Presence must not
 * evaluate a stack's live heat/vent curves; actual resolution still must. */
public final class HeatWeaponPresenceChecks {
    private static int checks;
    private static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    private static final class Definition extends GunData {
        HeatWeaponProfile heat;
        int heatReads,statReads;
        @Override public HeatWeaponProfile getHeatWeapon(){heatReads++;return heat;}
        @Override public NativePerkStats getNativePerkStats(){statReads++;return null;}
    }
    public static void main(String[] args){
        check(!HeatWeapons.configured(null),"A missing gun definition cannot become a heat weapon");
        var data=new Definition();
        check(!HeatWeapons.configured(data)&&data.heatReads==1&&data.statReads==0,"An absent heat profile must not request dynamic stats");
        data.heat=new HeatWeaponProfile();data.heat.useSourceHeatCurves=true;data.heat.useSourceVentCurve=true;
        for(int read=0;read<20;read++)check(HeatWeapons.configured(data),"Dynamic parameter configuration cannot change weapon identity");
        check(data.heatReads==21&&data.statReads==0,"Presence checks evaluated heat/vent curves or skipped the actual definition lookup");
        boolean missingStatsRejected=false;
        // These branches resolve only the definition. No stack is inspected,
        // so the fixture does not initialize Minecraft's item registries.
        try{HeatWeapons.resolve(data,null);}catch(IllegalArgumentException expected){
            missingStatsRejected=expected.getMessage().equals("Heat weapon is missing its owned source stat curves");
        }
        check(missingStatsRejected&&data.statReads==1,"Actual dynamic resolution must retain its original missing-input failure");
        data.heat.useSourceHeatCurves=false;
        check(HeatWeapons.resolve(data,null)==data.heat&&data.statReads==1,"Static heat profile should retain its original identity without dynamic stats");
        data.heat=null;
        check(HeatWeapons.resolve(data,null)==null&&data.statReads==1,"An absent profile must remain absent on the operational path too");
        System.out.println("PASS: heat weapon presence versus dynamic resolution "+checks+" checks; world=false curves_not_evaluated_for_presence=true");
    }
}
