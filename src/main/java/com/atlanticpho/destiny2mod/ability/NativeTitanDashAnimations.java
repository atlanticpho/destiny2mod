package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_SHIELD_BASH;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_SEISMIC_UNSUPPORTED;

/** Each charged Titan dash keeps its own item-selected3427/38D8/20E3 primary.
 * Original3696 method18 reads the actual support receiver before selecting
 * 3427.field16 or field24. MC support is sampled by the server at acceptance;
 * absence of a native object in MC is not an absent support-state provider.
 * These are conditional TP body adaptations. Seismic includes the original
 * compositor/rig/auxiliary result for its selected70B98292 action. Independent
 * native FP, Shield Bash auxiliary and native gameplay clocks remain unbound. */
public final class NativeTitanDashAnimations {
    /** Existing Seismic wire identity and the separately reserved Shield Bash ID. */
    public static final int SEISMIC_STRIKE=7,SHIELD_BASH=NATIVE_SHIELD_BASH;
    public static final String SHIELD_BASH_CLIP="native_245048_shield_bash_a964";
    public static final String SEISMIC_STRIKE_CLIP="native_245048_seismic_strike_a6a7";
    public static final String SEISMIC_UNSUPPORTED_CLIP="native_245048_seismic_strike_a831";

    public static boolean seismic(int action){return action==SEISMIC_STRIKE||action==NATIVE_SEISMIC_UNSUPPORTED;}
    public static boolean nativeAction(int action){return seismic(action)||action==SHIELD_BASH;}
    /** Host support adapter for original CDC840/+1E9; not a native enum claim.
     * Pass the server's accepted onGround state. verticalCollisionBelow only
     * describes the last move's downward collision: a horizontal player packet
     * clears it before restoring onGround from the accepted movement packet. */
    public static int seismicAction(boolean support){return support?SEISMIC_STRIKE:NATIVE_SEISMIC_UNSUPPORTED;}

    /** Original clip event47 enables B31870's movement-command recovery.
     * A6A7 publishes it at source frame23, A831 at25 (30Hz). Their marker
     * 50..51 intervals are 0..7 / 0..8, both mapped to modifier+30=.26s;
     * subsequent source time advances at rate1. This is an event gate, not
     * a replacement clip duration. With no movement the full clip survives.
     * MC input means actual forward/left intent, never dash velocity. */
    public static boolean movementRecovery(int bodyAction,double elapsedTicks,boolean moving){
        if(!moving||!seismic(bodyAction))return false;
        int movementEnd=bodyAction==SEISMIC_STRIKE?7:8;
        int recoveryFrame=bodyAction==SEISMIC_STRIKE?23:25;
        double eventTick=20.0*(0.26f+(recoveryFrame-movementEnd)/30.0);
        return elapsedTicks>=eventTick;
    }

    public static NativeMeleeAnimations.Entry action(int action){
        return switch(action){
            case SHIELD_BASH->new NativeMeleeAnimations.Entry(4220332375L,GuardianClass.TITAN,GuardianElement.VOID,
                "圣盾强袭",SHIELD_BASH_CLIP,SHIELD_BASH,24);
            // Source primary selects49/72 controls; the original compositor
            // supplies owned defaults, then the rig/auxiliary solver completes
            // the body. Neither missing controls nor hinges are hand-authored.
            case SEISMIC_STRIKE->new NativeMeleeAnimations.Entry(2708585277L,GuardianClass.TITAN,GuardianElement.ARC,
                "地震打击",SEISMIC_STRIKE_CLIP,SEISMIC_STRIKE,22);
            case NATIVE_SEISMIC_UNSUPPORTED->new NativeMeleeAnimations.Entry(2708585277L,GuardianClass.TITAN,GuardianElement.ARC,
                "地震打击",SEISMIC_UNSUPPORTED_CLIP,NATIVE_SEISMIC_UNSUPPORTED,17);
            default->null;
        };
    }

    private NativeTitanDashAnimations(){}
}
