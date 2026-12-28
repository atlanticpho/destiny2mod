package com.atlanticpho.destiny2mod.ability;

import java.util.function.IntPredicate;

/** C304C9's own C304C0 target definition. Source conversion only; unregistered. */
public final class NativeSolarChildTargetSource {
    public static final int OWNER = 0x80C304C9;
    public static final int COMPONENT = 0x80C304C0;
    public static final int TERMINAL_9_FALLBACK = 0x80C304BF;
    public static final int ACTOR_FALLBACK = 0x80C3293C;
    public static final int DEFINITION_FLAGS_48 = 0x2A00A;
    public static final float DEFINITION_AGE_GATE_6C = 0.5f;
    public static final float DEFINITION_TERMINAL_70 = 10.0f;
    public static final int DEFINITION_COUNT_THRESHOLD_74 = -1;
    public static final byte DEFINITION_TERMINAL_MODE_78 = 1;

    private NativeSolarChildTargetSource() {}

    public record Action(int sourceOffset,int word28,java.util.List<Integer> reverseTerminalKinds) {}
    private static final int[] sourceTypes={0x80C36519,0x80C335F9,0x80C3A721};
    private static Action[] group(int first,int second,int third){
        return new Action[]{new Action(first,0x80,java.util.List.of(9,10)),
            new Action(second,0x4904,java.util.List.of(9,2,0)),new Action(third,0x100,java.util.List.of(9,2))};
    }
    private static final Action[][] sourceActions={group(15104,14552,14000),group(11360,10808,10256),group(7616,7064,6512)};

    /** BDF300 and BD6290 reverse the authored groups and action arrays. Type
     * matching and the complete other original action conditions are required. */
    public static Action select(IntPredicate actualTypeAncestryMatchesSourceTag,
                                IntPredicate completeOriginalActionPredicate) {

        for (int group = 0; group < sourceTypes.length; ++group) {
            if (!actualTypeAncestryMatchesSourceTag.test(sourceTypes[group])) continue;
            for (int ordinal = 0; ordinal < 3; ++ordinal) {
                int offset = sourceActions[group][ordinal].sourceOffset();
                if (completeOriginalActionPredicate.test(offset)) {
                    return sourceActions[group][ordinal];
                }
            }
        }
        return null;
    }

    /** BD6767..BD6A9F. These are original predicate results, not MC categories.
     * This is only word28; the surrounding BD6290 filters remain required. */
    public static boolean word28(int authoredWord, boolean actor6f2bb0Valid,
                                 boolean predicateA3e590, boolean predicate1742d10,
                                 int actorResourceClass8, int relation1650210) {
        return switch (authoredWord) {
            case 0x80 -> actor6f2bb0Valid && predicateA3e590 && predicate1742d10;
            case 0x100 -> !(actor6f2bb0Valid && predicateA3e590 && predicate1742d10);
            case 0x4904 -> !(actor6f2bb0Valid && predicateA3e590 && predicate1742d10)
                    && relation1650210 != 1
                    && (actor6f2bb0Valid && (actorResourceClass8 == 12 || predicateA3e590)
                        || relation1650210 == 0);
            default -> throw new IllegalArgumentException("Unknown original child action word28");
        };
    }

    /** BDE660..BDE6A0; original contact gate and dispatch flags govern kind2. */
    public static boolean terminal2Admitted(int originalDispatchFlags, boolean contact14) {
        return (originalDispatchFlags & 4) == 0 && contact14;
    }

    /** All three actual kind0 payloads have byte0=1, byte1=0 and references
     * +10/+38=-1. BE5960's last branch requests original BDE040; actor removal
     * remains the authority/lifecycle continuation owned by that native route. */
    public static boolean terminal0RequestsOriginalBde040() { return true; }

    /** BE5AAC/BE4440: only the second/third groups select expression28 indexes
     * 0/1, both source 0.3. Every target108 gets that value; current104 is reset.
     * A null result is the first group's index -1, which performs no such write. */
    public static Float terminal0EveryTarget108(int sourceGroupOffset) {
        return switch (sourceGroupOffset) {
            case 6144 -> null;
            case 6240, 6336 -> 0.3f;
            default -> throw new IllegalArgumentException("Unknown original child contact group");
        };
    }
}
