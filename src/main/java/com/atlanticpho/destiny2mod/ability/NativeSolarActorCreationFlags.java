package com.atlanticpho.destiny2mod.ability;

/** Actual160E0B0,1458320,D92C0 and1459280 field writes.
 * Other component callbacks may write the same live fields between these stages. */
public final class NativeSolarActorCreationFlags {
    private NativeSolarActorCreationFlags() {}

    /**160E0B0 explicitly clears the context before its individual stores. */
    public static final class Context {
        public int relation20=-1;
        public int ownership38=-1;
        public boolean allowInactive54;
        public int physics64=-1;
        public int namespace68=0x811C9DC5;
        public int flags6C;
        public int mode6E=3;
        public long original70=-1L;
    }

    /**1458320 is called only for a newly allocated entity, not a related component owner. */
    public static int original1458320(int context6C,int definition94) {
        int flags=1;
        if((context6C&0x100)!=0)flags|=0x100000;
        if((context6C&2)!=0)flags|=0x80;
        if((context6C&0x40)!=0)flags|=0x800000;
        if((context6C&0x80)!=0)flags|=0x200;
        if((context6C&0x10)!=0)flags|=0x100;
        if((definition94&0x80)!=0||(context6C&0x20)!=0)flags|=0x1000;
        if((definition94&0x400)!=0)flags|=0x4000;
        return flags;
    }

    /**144ACC0 initializes the allocation root before component constructors. */
    public static int original144acc0() { return 1; }
    /**D936C is after144B1B0 constructors; retain any other bits they actually wrote. */
    public static int componentRootAfterOriginalD936c(int actualRoot0) { return actualRoot0&~1; }
    /**D937D..9387 changes only an entity still carrying its allocation bit. */
    public static int entityAfterOriginalD937d(int actualEntity4) {
        return (actualEntity4&1)!=0?(actualEntity4&~1)|2:actualEntity4;
    }
    /**14596F6 queries an actual component on entity+4C, not an authority predicate. */
    public static int entityAfterOriginal145970f(int actualEntity4,boolean actual79c5e0) {
        return actual79c5e0?actualEntity4|0x8000:actualEntity4&~0x8000;
    }
    /**1459751 follows owned activation/publication callbacks; retain their other writes. */
    public static int entityAfterOriginal1459751(int actualEntity4) { return actualEntity4&~2; }
    /**636F30 writes the newly related allocation root, not entity+4. */
    public static int relatedRootFromDefinition94(int actualRoot0,int definition94) {
        return (actualRoot0&~0x18)|((definition94&0x1000)!=0?8:0)|((definition94&0x2000)!=0?0x10:0);
    }
}
