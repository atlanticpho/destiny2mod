package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Actual BA38E0 presentation predicates for the six owned Work29 instances. Unregistered. */
final class NativeSolarWork29PresentationConditions {
    interface Queries {
        /** BA38E0: recipient entity+4C, then BA3930/D85E0: main component owner to entity. */
        int originalPredicateEntity(int actualRecipient);
        /** C52530/C524E0 deliberately address the original entity pool by the low thirteen bits. */
        int originalEntitySlotByte8(int originalSlot);
        int originalEntitySlotParent3c(int originalSlot);
        /** Null is the actual 977A query miss and produces fourteen zero words. */
        int[] actualMerged977ATags(int actualEntity);
    }
    interface Term { boolean evaluate(int entity,Queries queries); }
    record Row(int originalOffset,boolean invert,Term term) {
        Row { Objects.requireNonNull(term); }
        boolean evaluate(int entity,Queries queries) {
            boolean result=term.evaluate(entity,queries);return invert?!result:result;
        }
    }
    record Group(int originalOffset,int mode,List<Row> rows) implements Term {
        @Override public boolean evaluate(int entity,Queries queries) {
            boolean result=true; // BA3850 explicitly returns true for an empty group, including mode1.
            for(Row row:rows) {
                result=row.evaluate(entity,queries);
                if(mode==0&&!result||mode==1&&result)return result;
            }
            return result;
        }
    }
    record Reference(int originalOffset,int resourceTag,Group loaded) implements Term {
        Reference { Objects.requireNonNull(loaded); }
        @Override public boolean evaluate(int entity,Queries queries) { return loaded.evaluate(entity,queries); }
    }
    record TypeMask(int originalOffset,int mask) implements Term {
        @Override public boolean evaluate(int entity,Queries queries) {
            int shift=queries.originalEntitySlotByte8(entity&0x1FFF)&255;
            return ((mask>>>shift)&1)!=0; // x86 SHR masks the variable count to five bits, as Java does.
        }
    }
    record HasParent(int originalOffset) implements Term {
        @Override public boolean evaluate(int entity,Queries queries) {
            return queries.originalEntitySlotParent3c(entity&0x1FFF)!=-1;
        }
    }
    record Tags(int originalOffset,int sourceMaskOffset,int[] required,int[] excluded,
                boolean skipRequired,boolean skipExcluded) implements Term {
        @Override public boolean evaluate(int entity,Queries queries) {
            if(entity==-1)return false;
            int[] tags=queries.actualMerged977ATags(entity);
            if(tags!=null&&tags.length!=14)throw new IllegalArgumentException("Original fourteen tag words required");
            boolean hasRequired=false,hasExcluded=false;
            if(tags!=null)for(int i=0;i<14;i++) {
                hasRequired|=(tags[i]&required[i])!=0;hasExcluded|=(tags[i]&excluded[i])!=0;
            }
            return (skipRequired||hasRequired)&&(skipExcluded||!hasExcluded);
        }
    }
    record Source(int sequence,int work,Group group) {}
    private NativeSolarWork29PresentationConditions() {}
    static boolean admits(Source source,int actualRecipient,Queries queries) {
        Objects.requireNonNull(source);Objects.requireNonNull(queries);
        // All actual leaf consumers address context+4. The second BA3930 context pair is unused here.
        return source.group().evaluate(queries.originalPredicateEntity(actualRecipient),queries);
    }
}
