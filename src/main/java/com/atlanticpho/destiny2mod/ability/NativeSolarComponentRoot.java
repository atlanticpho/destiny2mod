package com.atlanticpho.destiny2mod.ability;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Original owner flags0 and per-component condition storage. Source-only. */
public final class NativeSolarComponentRoot {
    public record Pair(int key,int value) {}
    public record Condition(List<Pair> pairs) {
        public Condition { pairs=List.copyOf(pairs); }
    }
    public record Definition(int component,List<Condition> conditions) {
        public Definition {
            conditions=List.copyOf(conditions);
            if(conditions.size()>512)throw new IllegalArgumentException("Original condition notification capacity exceeded");
        }
    }
    /** Actual1449120 input: at0 required pairs; at1C changed pairs. */
    public record Selection(List<Pair> required,List<Pair> changed) {
        public Selection { required=List.copyOf(required);changed=List.copyOf(changed); }
    }
    public interface Notification {
        /**144B860 filters actual registered bindings by this component allocation before233E70. */
        void publishOriginal144B860(int component,int[] actualChangedBits);
    }
    public static final class Conditions {
        private final Definition source;
        private final int[] bits;
        private Conditions(Definition definition) {
            source=Objects.requireNonNull(definition);int n=source.conditions().size();
            bits=new int[(n*4+31)>>>5];
            //1449B60 zeroes the allocation prefix. DA1F0 then8A24B0 sets[0,n),
            //and8A1880 clears[n,4n). These are four packed bits per source row.
            for(int i=0;i<n;i++)bits[i>>>5]|=1<<(i&31);
        }
        public boolean originalDee10(int index) {
            if(index<0 || index>=source.conditions().size())throw new IllegalArgumentException("Original condition index outside component");
            return (bits[index>>5]&(1<<(index&31)))!=0;
        }
        /**144B630 changes packed counters; publication is a distinct1449D70 call. */
        public void changeOriginal144B630(Selection input,boolean increment) {
            for(int i=0;i<source.conditions().size();i++) {
                List<Pair> pairs=source.conditions().get(i).pairs();
                boolean selected=true;
                for(Pair required:input.required())if(!pairs.contains(required)){selected=false;break;}
                if(!selected)continue;
                selected=false;
                for(Pair changed:input.changed()) {
                    boolean matchingKey=false,matchingPair=false;
                    for(Pair pair:pairs)if(pair.key()==changed.key()) {
                        matchingKey=true;
                        if(pair.value()==changed.value()){matchingPair=true;break;}
                    }
                    //1449120 selects a present key whose current value differs.
                    if(matchingKey&&!matchingPair){selected=true;break;}
                }
                if(!selected)continue;
                int at=source.conditions().size()+i*3,word=at>>5,shift=at&31;
                int value=counter(at)+(increment?1:-1);
                //Preserve the original unmasked add/write, including crossing a dword.
                bits[word]=(bits[word]&~(7<<shift))|(value<<shift);
                int crossing=shift-29;
                if(crossing>0)bits[word+1]=(bits[word+1]&(-1<<crossing))|(value>>(3-crossing));
            }
        }
        /**1449D70 recomputes accepted rows and dispatches only changes, or its force mask. */
        public void publishOriginal1449D70(boolean force,Notification sink) {
            Objects.requireNonNull(sink);int n=source.conditions().size();int[] changed=new int[16];
            if(force)Arrays.fill(changed,-1);
            else for(int i=0;i<n;i++)if(originalDee10(i))changed[i>>5]|=1<<(i&31);
            boolean any=force;
            for(int i=0;i<n;i++) {
                int mask=1<<(i&31),word=i>>5;
                if(counter(n+i*3)==0)bits[word]|=mask;else bits[word]&=~mask;
                if(!force) {
                    if((bits[word]&mask)!=0)changed[word]^=mask;
                    any|=(changed[word]&mask)!=0;
                }
            }
            if(any)sink.publishOriginal144B860(source.component(),changed);
        }
        private int counter(int at) {
            int word=at>>5,shift=at&31,value=(bits[word]>>>shift)&7,crossing=shift-29;
            if(crossing>0)value|=(bits[word+1]&((1<<crossing)-1))<<(3-crossing);
            return value;
        }
    }
    private int flags0;
    private final Map<Integer,Conditions> components=new LinkedHashMap<>();
    public NativeSolarComponentRoot(int originalFlags0) { flags0=originalFlags0; }
    public int originalFlags0() { return flags0; }
    public void storeOriginalFlags0(int actualFlags) { flags0=actualFlags; }
    public boolean inactiveD7470() { return (flags0&2)!=0; }
    /** DA1F0 is called separately for each actual component, not once per entity. */
    public Conditions initializeOriginalDa1f0(Definition source) {
        Conditions state=new Conditions(source);
        if(components.putIfAbsent(source.component(),state)!=null)throw new IllegalArgumentException("Original component conditions already initialized");
        return state;
    }
    public Conditions originalConditions(int component) {
        return Objects.requireNonNull(components.get(component),"Original component condition allocation is absent");
    }
}
