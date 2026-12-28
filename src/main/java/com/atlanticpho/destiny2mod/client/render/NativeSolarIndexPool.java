package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

/** Actual B9ADF0/13E59D0/13F52D0/294000 allocator semantics for one non-reserved partition. */
final class NativeSolarIndexPool<T> {
    record Initialization(int namespace,int capacity,boolean threeBitGeneration,int generationMask) {
        Initialization {
            if(capacity<1||capacity>8192||namespace<0||namespace>(threeBitGeneration?0x3fff:0x3ff))
                throw new IllegalArgumentException("Original registered pool partition required");
        }
    }
    private final Initialization source;
    private final ArrayList<T> values;
    private final int[] next,generation;
    private int freeHead,count;

    NativeSolarIndexPool(Initialization actual) {
        source=Objects.requireNonNull(actual);values=new ArrayList<>(actual.capacity());
        next=new int[actual.capacity()];generation=new int[actual.capacity()];
        //298DC0 memset-clears the complete new allocation before297970/B9ACE0.
        for(int i=0;i<actual.capacity();i++)values.add(null);
        resetOriginalB9Adf0();
    }
    int allocateOriginal13F52d0(IntFunction<T> sourceRecord) {
        if(freeHead==-1)return -1;
        int index=freeHead;freeHead=next[index];
        generation[index]=(generation[index]+1)&source.generationMask();
        int handle=encode(index);
        try {
            values.set(index,Objects.requireNonNull(sourceRecord.apply(handle)));
        } catch(RuntimeException|Error failure) {
            next[index]=freeHead;freeHead=index;
            throw failure;
        }
        count++;
        return handle;
    }
    T resolve(int handle) {
        if(handle==-1)return null;
        int index=handle&0x1fff;
        return index<values.size()&&encode(index)==handle?values.get(index):null;
    }
    T require(int handle) { return Objects.requireNonNull(resolve(handle),"Original pool handle is absent or retired"); }
    void releaseOriginal294000(int handle) {
        require(handle);int index=handle&0x1fff;
        generation[index]=(generation[index]+1)&source.generationMask();
        values.set(index,null);next[index]=freeHead;freeHead=index;count--;
    }
    /** Source pool bitmap iteration is ascending, independent of allocation/free chronology. */
    List<Integer> originalHandlesAscending() {
        var result=new ArrayList<Integer>(count);
        for(int index=0;index<values.size();index++)if(values.get(index)!=null)result.add(encode(index));
        return List.copyOf(result);
    }
    int originalCount() { return count; }
    /**293C10/2992E0 release occupied slots, then293B50 reseeds every generation. */
    void rebuildOriginal293B50(int actualSeed27Ad1b8,int actualPoolNameHash90) {
        for(int handle:originalHandlesAscending())releaseOriginal294000(handle);
        resetOriginalB9Adf0();
        if(source.generationMask()!=0) {
            int seed=originalHashFour1143000(actualSeed27Ad1b8,actualPoolNameHash90);
            for(int index=0;index<generation.length;index++) {
                generation[index]=seed&0xfffffffe;
                seed=originalHashFour1143000(seed,index);
            }
        } else java.util.Arrays.fill(generation,0); //Owned pools have52=0: payload memset includes generations.
    }
    /**1143000 length4 ->14029D0 table[3]=1402AFE, then1402B40 finalizer. */
    private static int originalHashFour1143000(int seed,int word) {
        int b=seed-0x21524111+4,c=b,a=b+Integer.reverseBytes(word);
        c=(b^c)-Integer.rotateLeft(b,14);
        a=(a^c)-Integer.rotateLeft(c,11);
        b=(a^b)-Integer.rotateLeft(a,25);
        c=(b^c)-Integer.rotateLeft(b,16);
        a=(a^c)-Integer.rotateLeft(c,4);
        b=(a^b)-Integer.rotateLeft(a,14);
        return (b^c)-Integer.rotateLeft(b,24);
    }
    /**293A10 restores a caller-retained generic handle during renderer rebuild. */
    void restoreOriginal293A10(int handle,T replacement) {
        if(source.threeBitGeneration())throw new IllegalArgumentException("293A10 generic rebuild needs its original eight-bit partition");
        int index=handle&0x1fff;
        if(handle==-1||index>=values.size()||((handle>>>13)&0x3ff)!=source.namespace())
            throw new IllegalArgumentException("Original rebuild handle belongs to another pool");
        if(values.get(index)==null) {
            int previous=-1,current=freeHead;
            while(current!=index) {
                if(current<0)throw new IllegalStateException("Original rebuild index is not free");
                previous=current;current=next[current];
            }
            if(previous<0)freeHead=next[index];else next[previous]=next[index];
            count++;
        }
        generation[index]=((generation[index]&0xffffff00)|((handle>>>23)&255))&source.generationMask();
        values.set(index,Objects.requireNonNull(replacement));
    }
    int originalIndexE792e0(int handle) { require(handle);return handle&0x1fff; }
    /** B9ADF0 resets the free chain, not the separately stored generation counters. */
    void resetOriginalB9Adf0() {
        for(int index=0;index<values.size();index++) {
            values.set(index,null);next[index]=index+1<values.size()?index+1:-1;
        }
        freeHead=0;count=0;
    }
    private int encode(int index) {
        int upper=source.threeBitGeneration()
                ?(((generation[index]&7)|0xfffffff0)<<14)|(source.namespace()&0x3fff)
                :((generation[index]&255)<<10)|(source.namespace()&0x3ff);
        return (upper<<13)|index;
    }
}
