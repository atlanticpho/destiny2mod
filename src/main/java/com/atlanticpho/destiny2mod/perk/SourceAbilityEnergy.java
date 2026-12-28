package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;

/** Chunk returns use the selected original ability identity, separately from
 * this MOD's cooldown length. Arc source receipt: status-source/Arc.csv.
 * Class abilities other than the explicitly listed Thruster remain the MC
 * unscaled adapter until their source chunk values are present. */
public final class SourceAbilityEnergy {
    private SourceAbilityEnergy(){}
    public static double scalar(ServerPlayer p,String slot){
        if(slot.equals("grenade"))return switch(ArcLoadout.grenade(p)){
            case PULSE,STORM->.625;case FLASHBANG->.875;case LIGHTNING->.5;case SKIP->.75;};
        if(slot.equals("melee"))return switch(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())){
            case TITAN->switch(ArcLoadout.melee(p)){case SEISMIC->.8;case THUNDERCLAP->.9;case BALLISTIC->.7;};
            case HUNTER->{
                var selected=NativeMeleeAnimations.selected(p);
                yield selected!=null&&selected.inventoryHash()==2716335210L?.9:1;
            }
            case WARLOCK->ArcClassAbilities.choice(p,"melee")==0?.7:.9;
        };
        return 1;
    }
}
