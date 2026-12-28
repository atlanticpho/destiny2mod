package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Original9432 four-slot state and3434E0 material selection. Unregistered. */
final class NativeSolarModelOverrides {
    record Definition(int sourceResource,int mask8,int maskC,short[] additional10,
                      short[] replacement40,int[] originalMaterials,float priority84,int shaderConstant80) {
        Definition {
            if(additional10.length!=24||replacement40.length!=24)
                throw new IllegalArgumentException("Original6CEF material index arrays require24 entries");
            additional10=additional10.clone();replacement40=replacement40.clone();originalMaterials=originalMaterials.clone();
        }
        /** Current3ABEE0 copies five consecutive u32 entries. The authored
         * index already addresses the flat list; it is not a bundle ordinal. */
        int[] originalMaterialBundle5(int firstIndex) {
            if(firstIndex<0||firstIndex>originalMaterials.length-5)
                throw new IllegalArgumentException("Incomplete original five-material bundle");
            return java.util.Arrays.copyOfRange(originalMaterials,firstIndex,firstIndex+5);
        }
    }
    record Entry(int exactHandle,Definition definition,int componentOwner24,int originalWorkIndex) {
        Entry { Objects.requireNonNull(definition); }
    }
    interface Pool { Entry originalEntry(int actualHandle); }
    record Slot(int originalFlags16,int exactHandle) {}
    /** actualMaterialResource retains the existing non-Fists MC callers'
     * first-slot compatibility value. It is not a native variant decision. */
    record Selection(int slot,boolean additional,int sourceMaterialIndex,int actualMaterialResource,Entry entry) {
        int[] originalMaterialBundle5(){return entry.definition().originalMaterialBundle5(sourceMaterialIndex);}
    }

    static final class State {
        private final int[] flags16,handles9C;
        State(int[] actualInitialFlags16,int[] actualInitialHandles9C) {
            if(actualInitialFlags16.length!=4||actualInitialHandles9C.length!=4)
                throw new IllegalArgumentException("Actual9432 constructor/source slots required");
            flags16=actualInitialFlags16.clone();handles9C=actualInitialHandles9C.clone();
            for(int flag:flags16)if((flag&~65535)!=0)throw new IllegalArgumentException("Original slot flag word required");
        }

        /**1448F80 reads incoming priority first, then prefers the first actual invalid slot. */
        int appendOriginal(int incoming,int originalFlag94,int originalFlag95,Pool actualPool) {
            Objects.requireNonNull(actualPool);
            float incomingPriority=actualPool.originalEntry(incoming).definition().priority84();
            int selected=-1;
            for(int slot=0;slot<4;slot++) {
                int existing=handles9C[slot];
                if(existing==-1) { selected=slot;break; }
                float priority=actualPool.originalEntry(existing).definition().priority84();
                if(!(priority>incomingPriority))continue;
                if(selected==-1||priority>actualPool.originalEntry(handles9C[selected]).definition().priority84())
                    selected=slot;
            }
            if(selected!=-1) {
                flags16[selected]=(originalFlag94&255)|((originalFlag95&255)<<8);
                handles9C[selected]=incoming;
            }
            return selected;
        }

        /** DCB70 removes only the first exact handle and leaves its flag bytes unchanged. */
        void removeOriginal(int exactHandle) {
            if(exactHandle==-1)return;
            for(int slot=0;slot<4;slot++)if(handles9C[slot]==exactHandle) {
                handles9C[slot]=-1;return;
            }
        }
        int handle(int slot){return handles9C[slot];}
        boolean hasOccupiedSlot() {
            for(int handle:handles9C)if(handle!=-1)return true;
            return false;
        }
        List<Slot> originalDCBB0() {
            return List.of(new Slot(flags16[0],handles9C[0]),new Slot(flags16[1],handles9C[1]),
                    new Slot(flags16[2],handles9C[2]),new Slot(flags16[3],handles9C[3]));
        }

        /**
         *3434E0 receives the actual draw mask and pass ordinal. No mask or
         * material is fabricated when the source wrote no override index.
         */
        Selection selectOriginal(int originalMaterialOrdinal,int originalPassOrdinal,int originalDrawMask,Pool actualPool) {
            if(originalMaterialOrdinal<0||originalMaterialOrdinal>=24||originalPassOrdinal<0)
                throw new IllegalArgumentException("Original material/pass ordinal required");
            int slot;boolean additional;
            if(originalPassOrdinal==0&&(originalDrawMask&0x1E01)==1) {
                int bits=(originalDrawMask>>>1)&15;
                if(bits==0)return null;
                slot=Integer.numberOfTrailingZeros(bits);additional=false;
            } else {
                int bits=(originalDrawMask>>>5)&15;
                if(bits==0)return null;
                int ordinal=originalPassOrdinal-((originalDrawMask&0x1E01)==1?1:0);
                if(ordinal<0)return null;
                slot=-1;
                for(int candidate=0;candidate<4;candidate++)if((bits&(1<<candidate))!=0)
                    if(ordinal--==0) { slot=candidate;break; }
                if(slot==-1)throw new IllegalArgumentException("Original draw pass exceeds its mask");
                additional=true;
            }
            Entry entry=Objects.requireNonNull(actualPool.originalEntry(handles9C[slot]));
            Definition definition=entry.definition();
            int index=additional?definition.additional10[originalMaterialOrdinal]
                    :definition.replacement40[originalMaterialOrdinal];
            if(index==-1)return null;
            if(index<0||index>=definition.originalMaterials.length)
                throw new IllegalArgumentException("Original material index leaves its owned list");
            return new Selection(slot,additional,index,definition.originalMaterials[index],entry);
        }
    }
    private NativeSolarModelOverrides() {}
}
