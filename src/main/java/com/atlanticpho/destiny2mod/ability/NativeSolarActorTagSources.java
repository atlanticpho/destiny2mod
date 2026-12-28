package com.atlanticpho.destiny2mod.ability;

/** Actual-owned9775/9779 literal storage. Never infers a tag from an MC mob type. */
public final class NativeSolarActorTagSources {
    private NativeSolarActorTagSources() {}
    public static NativeSolarActorState.TagComponent forOwnedWrapper(int originalWrapper) {
        return switch (originalWrapper) {
            case 0x80A5A74D -> new NativeSolarActorState.TagComponent(0x80C3A2E6,new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000},new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000},new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000});
            case 0x80A5A77F -> new NativeSolarActorState.TagComponent(0x80C35723,new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000},new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000},new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00010000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000});
            case 0x80A5A7BD -> null;
            case 0x80C372C1 -> null;
            case 0x80C3293C -> null;
            case 0x80C3BA57 -> null;
            case 0x80A5AD9E -> null;
            case 0x80C3A65F -> null;
            case 0x80C3BA81 -> null;
            case 0x80C3BA83 -> null;
            case 0x80C304C9 -> null;
            case 0x80C3BA42 -> null;
            case 0x80D93275 -> null;
            case 0x80C3BA86 -> null;
            default -> throw new IllegalArgumentException("Unknown original Solar wrapper");
        };
    }
}
