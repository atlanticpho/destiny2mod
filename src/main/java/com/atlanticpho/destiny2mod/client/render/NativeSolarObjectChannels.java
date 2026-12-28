package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/** Actual19107B0 object-channel payload; no native pointer is invented. Unregistered. */
final class NativeSolarObjectChannels {
    record Row(int name,NativeSolarNamedGraph.Vec4 value) { Row { Objects.requireNonNull(value); } }
    static final class Snapshot {
        private final List<Row> rows;
        private final java.util.function.IntFunction<NativeSolarNamedGraph.Vec4> actualLazy;
        private final java.util.LinkedHashMap<Integer,Row> actuallyRead;
        private Snapshot(List<Row> actualRows) { actuallyRead=null;rows=List.copyOf(actualRows);actualLazy=null; }
        private Snapshot(java.util.function.IntFunction<NativeSolarNamedGraph.Vec4> actual){actuallyRead=new java.util.LinkedHashMap<>();rows=List.of();actualLazy=Objects.requireNonNull(actual);}
        List<Row> rows() { return actualLazy==null?rows:List.copyOf(actuallyRead.values()); }
        boolean strictLazy(){return actualLazy!=null;}
        /** F42810 continues through all names; a later equal name replaces the earlier result. */
        Optional<NativeSolarNamedGraph.Vec4> query(int originalHash) {
            if(actualLazy!=null){var value=Objects.requireNonNull(actualLazy.apply(originalHash),"Actual selected object-channel provider required");actuallyRead.put(originalHash,new Row(originalHash,value));return Optional.of(value);}
            NativeSolarNamedGraph.Vec4 value=null;
            for(Row row:rows)if(row.name()==originalHash)value=row.value();
            return Optional.ofNullable(value);
        }
        /**52742D..52746D initializes op92's output to float4(0) beforeF42810. */
        NativeSolarNamedGraph.Vec4 originalOp92(int originalHash) {
            return query(originalHash).orElseGet(()->NativeSolarNamedGraph.Vec4.broadcastBits(0));
        }
    }
    static final class Buffer {
        private NativeSolarNamedGraph graph58;
        private final int[] originalGlobalNames297C0F0;
        private final List<Supplier<NativeSolarNamedGraph.Vec4>> local80;
        /** All four names and local references come from the actual initialized6E14 binding. */
        Buffer(NativeSolarNamedGraph actualGraphOrNull,int[] actualInitializedNames,
               List<Supplier<NativeSolarNamedGraph.Vec4>> actualLocalReferences) {
            if(actualInitializedNames.length!=4||actualLocalReferences.size()!=4)
                throw new IllegalArgumentException("Original6E14 requires four local ports");
            graph58=actualGraphOrNull;originalGlobalNames297C0F0=actualInitializedNames.clone();
            // A null reference is an actual D77400 invalid-handle branch, not an unbound supplier.
            local80=new ArrayList<>(actualLocalReferences);
        }
        void storeOriginalGraph58(NativeSolarNamedGraph actualGraphOrNull) { graph58=actualGraphOrNull; }
        void storeOriginalLocalReference80(int index,Supplier<NativeSolarNamedGraph.Vec4> actualReferenceOrNull) {
            local80.set(index,actualReferenceOrNull);
        }
        int originalCountD77510() { return (graph58==null?0:graph58.source().channels().size())+4; }
        /** Sample at the original renderer frame stage, after that frame's actual graph stages. */
        Snapshot snapshotOriginal19107B0() {
            List<Row> rows=new ArrayList<>(originalCountD77510());
            if(graph58!=null)for(var channel:graph58.source().channels())
                rows.add(new Row(channel.key(),graph58.current(channel.index())));
            for(int index=0;index<4;index++) {
                var ref=local80.get(index);
                rows.add(new Row(originalGlobalNames297C0F0[index],ref==null
                        ?NativeSolarNamedGraph.Vec4.broadcastBits(0):Objects.requireNonNull(ref.get())));
            }
            return writeOriginal(rows);
        }
    }
    static Snapshot writeOriginal(List<Row> rows) { return new Snapshot(rows); }
    /** Opt-in MC source context. Only a real original consumer queries a key.
     * Unresolved Fists providers throw; they never become op92 scratch zero. */
    static Snapshot strictLazy(java.util.function.IntFunction<NativeSolarNamedGraph.Vec4> actualProvider){return new Snapshot(actualProvider);}
    private NativeSolarObjectChannels() {}
}
