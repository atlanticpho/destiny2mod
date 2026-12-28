package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedInputSources;

/** The selected C310A4 actor's retained import, not a guessed publisher value.
 * 1449B60 -> 14179B0 -> 1417A60 copies the original runtime template before
 * E03C0/E2680. E3560's publication branch retains this four-lane current value.
 * MC has no additional 9EA publisher; that dynamic native input is not restored.
 */
final class NativeTripmineRecipientGraph {
    static final int RESOURCE = 0x80C310A4, KEY = 0x9EAFCBCF, INDEX = 24;
    private static final float LIMIT = 1.0e9f;
    private final NativeSolarNamedGraph graph;

    NativeTripmineRecipientGraph(long actualActorAllocation) {
        graph = new NativeSolarNamedGraph(new NativeSolarNamedGraph.Owner(actualActorAllocation, RESOURCE),
                NativeSolarNamedInputSources.source(RESOURCE));
        graph.initializeOriginalE03C0();
        // The actual C31066 creation request writes only keys 0EFD/DCF6/CCC9,
        // none of which address channel24. Other getters/stages remain in the
        // existing explicit MC recipient bridge; this projection owns only24.
        advanceOriginalRetainedImport();
    }

    void advanceOriginalRetainedImport() {
        if (!graph.isOriginalDirty(INDEX)) return;
        var channel = graph.source().channels().get(INDEX);
        var current = graph.current(INDEX);
        boolean changed = graph.takePublicationSlot(channel.publicationSlot());
        var retained = new NativeSolarNamedGraph.Vec4(clamp(current.xBits()), clamp(current.yBits()),
                clamp(current.zBits()), clamp(current.wBits()));
        graph.storeOriginalStageResult(INDEX, retained, changed);
        graph.forwardOriginalChannel(INDEX);
    }

    NativeSolarNamedGraph.Vec4 currentOriginalImport() { return graph.current(INDEX); }

    private static int clamp(int bits) {
        return Float.floatToRawIntBits(NativeSolarGraphExpressions.min(
                NativeSolarGraphExpressions.max(Float.intBitsToFloat(bits), -LIMIT), LIMIT));
    }
}
