package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.mojang.serialization.Codec;

/** Current playable choices only. Official catalogue gaps never alias an existing skill. */
public final class GuardianSkillOptions {
    public static final Codec<Integer> GRENADE_SELECTION = Codec.intRange(0, ArcLoadout.Grenade.values().length - 1);
    // Rifts use 900 ticks; the former 600-tick codec rejected legitimate saved state.
    public static final Codec<Integer> CLASS_COOLDOWN = Codec.intRange(0, 72000);

    public static int maxChoice(GuardianClass kind, int slot) {
        boolean titan=kind==GuardianClass.TITAN, hunter=kind==GuardianClass.HUNTER;
        return switch(slot) {
            case 0 -> titan?1:0;
            case 1 -> titan?2:1;
            case 2 -> hunter?3:0;
            case 3 -> titan?2:hunter?0:1;
            case 4 -> hunter?4:3;
            default -> -1;
        };
    }
    public static boolean valid(GuardianClass kind,int slot,int choice) {
        return choice>=0 && choice<=maxChoice(kind,slot);
    }
    private GuardianSkillOptions() {}
}
