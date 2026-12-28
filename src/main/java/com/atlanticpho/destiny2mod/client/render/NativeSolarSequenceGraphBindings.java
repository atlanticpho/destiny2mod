package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Actual owned wrapper9591-to95CF ports; source conversion only, not registered. */
final class NativeSolarSequenceGraphBindings {
    record Row(int wrapper, int sequence, int boundIndex, int graph, int channelIndex, int key) {}
    private record Port(Row source, NativeSolarNamedGraph graph) {}
    private static final List<Row> SOURCE = List.of(
        new Row(0x80A5A74D,0x80C3474C,0,0x80C34750,21,0xF6F1C6C2),
        new Row(0x80A5A74D,0x80C3474C,1,0x80C34750,60,0x3C7695DB),
        new Row(0x80A5A74D,0x80C3474C,2,0x80C34750,12,0xE729F6E8),
        new Row(0x80A5A74D,0x80C3474F,0,0x80C34750,21,0xF6F1C6C2),
        new Row(0x80A5A74D,0x80C3474F,1,0x80C34750,60,0x3C7695DB),
        new Row(0x80A5A74D,0x80C3474F,2,0x80C34750,48,0x72AC5D68),
        new Row(0x80A5A77F,0x80C35721,0,0x80C35726,1,0x1AACA139),
        new Row(0x80A5A77F,0x80C35721,1,0x80C35726,6,0xE729F6E8),
        new Row(0x80A5A77F,0x80C35721,2,0x80C35726,7,0xDC44E70B),
        new Row(0x80A5A7BD,0x80C3576A,0,0x80C3576B,1,0x99B1D826),
        new Row(0x80A5A7BD,0x80C3576A,1,0x80C3576B,3,0x25A3FBC0),
        new Row(0x80A5A7BD,0x80C3576A,2,0x80C3576B,0,0xDCF6345E),
        new Row(0x80A5A7BD,0x80C3576A,3,0x80C3576B,2,0x8FB45D39),
        new Row(0x80A5A7BD,0x80C3576A,4,0x80C3576B,4,0x42771EB3),
        new Row(0x80C3BA57,0x80C31066,0,0x80C31067,6,0xD9BCCAC7),
        new Row(0x80C3BA57,0x80C31066,1,0x80C31067,7,0x785EC41D),
        new Row(0x80C3BA57,0x80C31066,2,0x80C31067,8,0x520E036D),
        new Row(0x80C3BA57,0x80C31066,3,0x80C31067,9,0x9757632B),
        new Row(0x80C3BA57,0x80C31066,4,0x80C31067,2,0x0EFDDEBB),
        new Row(0x80C3BA57,0x80C31066,5,0x80C31067,4,0xDCF6345E),
        new Row(0x80C3BA57,0x80C31066,6,0x80C31067,5,0xCCC92960),
        new Row(0x80C3BA57,0x80C31066,7,0x80C31067,10,0x23F78DB7),
        new Row(0x80C3BA57,0x80C31066,8,0x80C31067,1,0xAC0E1403),
        new Row(0x80C3BA57,0x80C31066,9,0x80C31067,11,0x559A5DC4),
        new Row(0x80A5AD9E,0x80C357D6,0,0x80C357D9,5,0xE729F6E8),
        new Row(0x80A5AD9E,0x80C357D6,1,0x80C357D9,8,0xDC44E70B),
        new Row(0x80A5AD9E,0x80C357D6,2,0x80C357D9,6,0x414428AF),
        new Row(0x80A5AD9E,0x80C357D6,3,0x80C357D9,9,0x42771EB3),
        new Row(0x80A5AD9E,0x80C357D6,4,0x80C357D9,2,0xFD7DE602),
        new Row(0x80A5AD9E,0x80C357D6,5,0x80C357D9,7,0x8FB45D39),
        new Row(0x80C3A65F,0x80A5B715,0,0x80A5B716,3,0x8A4DE2D7),
        new Row(0x80C3BA81,0x80C3109E,0,0x80C310A4,25,0x8A4DE2D7),
        new Row(0x80C3BA81,0x80C3109E,1,0x80C310A4,2,0x066031AE),
        new Row(0x80C3BA81,0x80C3109E,2,0x80C310A4,7,0xDCF6345E),
        new Row(0x80C3BA81,0x80C3109E,3,0x80C310A4,4,0xCCC92960),
        new Row(0x80C3BA81,0x80C3109E,4,0x80C310A4,11,0x785EC41D),
        new Row(0x80C3BA81,0x80C3109E,5,0x80C310A4,26,0x520E036D),
        new Row(0x80C3BA81,0x80C3109E,6,0x80C310A4,27,0x270E8F60),
        new Row(0x80C3BA81,0x80C3109E,7,0x80C310A4,12,0xE0862153),
        new Row(0x80C3BA83,0x80C3109E,0,0x80C310A4,25,0x8A4DE2D7),
        new Row(0x80C3BA83,0x80C3109E,1,0x80C310A4,2,0x066031AE),
        new Row(0x80C3BA83,0x80C3109E,2,0x80C310A4,7,0xDCF6345E),
        new Row(0x80C3BA83,0x80C3109E,3,0x80C310A4,4,0xCCC92960),
        new Row(0x80C3BA83,0x80C3109E,4,0x80C310A4,11,0x785EC41D),
        new Row(0x80C3BA83,0x80C3109E,5,0x80C310A4,26,0x520E036D),
        new Row(0x80C3BA83,0x80C3109E,6,0x80C310A4,27,0x270E8F60),
        new Row(0x80C3BA83,0x80C3109E,7,0x80C310A4,12,0xE0862153),
        new Row(0x80C304C9,0x80C33EC2,0,0x80C33ECE,3,0xE729F6E8),
        new Row(0x80C304C9,0x80C33EC2,1,0x80C33ECE,0,0xDC44E70B),
        new Row(0x80C3BA42,0x80C3115E,0,0x80C31161,1,0xCCC92960),
        new Row(0x80C3BA42,0x80C3115E,1,0x80C31161,0,0xDCF6345E),
        new Row(0x80C3BA42,0x80C3115E,2,0x80C31161,4,0x0EFDDEBB));

    static final class Bound {
        private final Map<Integer, Port> ports = new HashMap<>();
        private final int wrapper;
        private final int sequence;
        private final long allocation;
        private Bound(int wrapper, int sequence, long allocation,
                      Map<Integer, NativeSolarNamedGraph> actualOwnedGraphs) {
            this.wrapper = wrapper;
            this.sequence = sequence;
            this.allocation = allocation;
            for (Row source : SOURCE) {
                if (source.wrapper() != wrapper || source.sequence() != sequence) continue;
                NativeSolarNamedGraph graph = actualOwnedGraphs.get(source.graph());
                if (graph != null && (graph.source().resourceTag() != source.graph()
                        || graph.owner().actorAllocationIdentity() != allocation)) {
                    throw new IllegalArgumentException("Original sequence input crossed actor allocation");
                }
                if (ports.put(source.boundIndex(), new Port(source, graph)) != null)
                    throw new IllegalArgumentException("Duplicate original bound input index");
            }
        }

        int originalWrapper() { return wrapper; }
        int originalSequence() { return sequence; }
        long originalAllocation() { return allocation; }

        /** A missing provider remains distinct from a valid original source-template zero. */
        NativeSolarNamedGraph.Vec4 query(int originalBoundIndex) {
            Port port=ports.get(originalBoundIndex);
            return port==null||port.graph()==null?null:port.graph().current(port.source().channelIndex());
        }

        boolean passes(int originalBoundIndex, NativeSolarSourceGroup.Range range) {
            var result=query(originalBoundIndex);
            return result!=null && range.contains(Float.intBitsToFloat(result.xBits()));
        }

        /**9205 reads current values at its original stage; never evaluates a different graph early. */
        float[] readOriginalFloat4(int originalBoundIndex) {
            var v=query(originalBoundIndex);
            if(v==null)throw new IllegalArgumentException("Missing original9205 bound input");
            return new float[]{Float.intBitsToFloat(v.xBits()), Float.intBitsToFloat(v.yBits()),
                    Float.intBitsToFloat(v.zBits()), Float.intBitsToFloat(v.wBits())};
        }
    }

    static Bound bind(int originalWrapper, int originalSequence, long actualAllocation,
                      Map<Integer, NativeSolarNamedGraph> actualOwnedGraphs) {
        return new Bound(originalWrapper, originalSequence, actualAllocation, actualOwnedGraphs);
    }
    private NativeSolarSequenceGraphBindings() {}
}
