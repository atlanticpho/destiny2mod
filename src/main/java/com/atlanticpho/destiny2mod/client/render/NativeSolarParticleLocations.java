package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The actual Work4 selector arrays and6910 location spans. Source groups are
 * sampled through the already implemented actor/socket Routes. No missing
 * physical location becomes an identity or a duplicate of location zero. */
final class NativeSolarParticleLocations {
    record Span(int first,int count) {}
    record Source(int initialCount,int totalCount,int[] CPUSelectors,Span birth,Span render,List<Span> derived,
                  int geometry,int endpointA,int endpointB) {
        Source {CPUSelectors=CPUSelectors.clone();derived=List.copyOf(derived);}
        @Override public int[] CPUSelectors(){return CPUSelectors.clone();}
        int birthSelector(){return CPUSelectors[birth.first()];}
        static Source read(byte[] originalCPU) {
            ByteBuffer raw=ByteBuffer.wrap(originalCPU).order(ByteOrder.LITTLE_ENDIAN);
            int count=raw.getInt(0x18),first=Math.toIntExact(0x30+raw.getLong(0x20));
            int[] selectors=new int[count];for(int i=0;i<count;i++)selectors[i]=Byte.toUnsignedInt(raw.get(first+i));
            int extra=raw.getInt(0x28),extraFirst=Math.toIntExact(0x40+raw.getLong(0x30));
            List<Span> derived=new ArrayList<>();for(int i=0;i<extra;i++)derived.add(new Span(
                    Byte.toUnsignedInt(raw.get(extraFirst+i*2)),Byte.toUnsignedInt(raw.get(extraFirst+i*2+1))));
            int total=Byte.toUnsignedInt(raw.get(0x49));
            int actualWorkSelectorCount=total-extra;
            for(int selector:selectors)if(selector>=actualWorkSelectorCount)throw new IllegalArgumentException("Original CPU location selector exceeds Work4 selector array");
            return new Source(actualWorkSelectorCount,total,selectors,
                    new Span(Byte.toUnsignedInt(raw.get(0x38)),Byte.toUnsignedInt(raw.get(0x39))),
                    new Span(Byte.toUnsignedInt(raw.get(0x3A)),Byte.toUnsignedInt(raw.get(0x3B))),derived,
                    Byte.toUnsignedInt(raw.get(0x154)),Byte.toUnsignedInt(raw.get(0x42)),Byte.toUnsignedInt(raw.get(0x43)));
        }
    }
    record Bound(Source source,List<List<NativeSolarWork33.Pose>> inputLocations) {
        Bound {inputLocations=inputLocations.stream().map(List::copyOf).toList();
            if(inputLocations.size()!=source.initialCount())throw new IllegalArgumentException("Actual source location arrays required");}
        int birthCount(){return spanCount(source.birth());}
        boolean hasBirthInputs(){
            int n=birthCount();
            if(n==0)return false;
            if(source.birth().count()==0)throw new IllegalArgumentException("Owned empty-span location provider requires its actual input domain");
            return true;
        }
        int renderCount(){return spanCount(source.render());}
        // Physical anchors come from this Work's live routes. Derived anchors
        // are produced by the emitter program, outside these input arrays.
        boolean hasEndpointInputs(){
            return source.geometry()!=6 || hasInput(source.endpointA()) && hasInput(source.endpointB());
        }
        private boolean hasInput(int slot){return slot>=source.initialCount() || !inputLocations.get(slot).isEmpty();}
        int spanCount(Span span) { return spanCount(span,inputLocations); }
        private int spanCount(Span span,List<List<NativeSolarWork33.Pose>> locations) {
            int count=100000; //18FD8A8 literal, including the actual empty-span branch.
            for(int i=span.first();i<span.first()+span.count();i++) {
                if(i<0||i>=source.CPUSelectors.length)throw new IllegalArgumentException("Original location span exceeds CPU selector array");
                count=Math.min(count,locations.get(source.CPUSelectors[i]).size());
            }
            return count;
        }
        /** C2EB90 resolves a physical metadata row's first actual pose. The
         * native CPU interpreter reads one pose; GPU CB9 retains whole arrays. */
        Map<Integer,NativeSolarParticleCpu.Transform> initialTransforms() {
            Map<Integer,NativeSolarParticleCpu.Transform> result=new LinkedHashMap<>();
            for(int i=0;i<inputLocations.size();i++)if(!inputLocations.get(i).isEmpty()) {
                var pose=inputLocations.get(i).getFirst();result.put(i,new NativeSolarParticleCpu.Transform(pose.positionScale(),pose.rotation()));
            }
            return Map.copyOf(result);
        }
        List<NativeSolarWork33.Pose> birthInputs() {
            int n=birthCount();if(n==0)return List.of();
            if(source.birth().count()==0)throw new IllegalArgumentException("Owned empty-span location provider requires its actual input domain");
            return List.copyOf(inputLocations.get(source.CPUSelectors[source.birth().first()]).subList(0,n));
        }
        short[] offsetsAndCounts(List<List<NativeSolarWork33.Pose>> locations,boolean duplicateOriginalBit14) {
            short[] result=new short[source.totalCount()*2];int base=0;
            for(int slot=0;slot<source.totalCount();slot++) {
                int count=slot<source.initialCount()?locations.get(slot).size():spanCount(source.derived().get(slot-source.initialCount()),locations);
                if(base>0x7fff||count>255)throw new IllegalArgumentException("Original location metadata domain exceeded");
                result[slot*2]=(short)base;result[slot*2+1]=(short)count;
                base+=duplicateOriginalBit14?count*2:count;
            }
            return result;
        }
    }
    private NativeSolarParticleLocations() {}
}
