package com.atlanticpho.destiny2mod.client.render;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Actual161A320/E792E0 authority records used by child creation. Unregistered. */
final class NativeSolarCreationAuthority {
    static final class Record {
        private final int sourceRecord;
        private int flags130;
        Record(int originalRecord,int originalFlags130) {
            if(originalRecord==-1)throw new IllegalArgumentException("Use an explicit query miss");
            sourceRecord=originalRecord;flags130=originalFlags130&65535;
        }
        int originalRecord() { return sourceRecord; }
        int originalFlags130() { return flags130; }
        void storeOriginalFlags130(int value) { flags130=value&65535; }
    }
    private record Query(Record record) {}
    private final Map<Integer,Query> records=new LinkedHashMap<>();
    private final Map<Integer,Boolean> entityBits32a3680=new LinkedHashMap<>();

    /** A real source-map lookup publishes either its actual record or its confirmed miss. */
    void storeOriginalQuery(int componentOwner,Record actualOrNull) {
        if(componentOwner==-1)throw new IllegalArgumentException("Invalid authority map key");
        records.put(componentOwner,new Query(actualOrNull));
    }
    Record originalRecord(int componentOwner) {
        return Objects.requireNonNull(records.get(componentOwner),
                "The actual authority-record query has not been supplied").record();
    }
    /**799720 returns true on the actual map miss, otherwise record130 bit0. */
    boolean original799720(int componentOwner) {
        Record record=originalRecord(componentOwner);
        return record==null||(record.flags130&1)!=0;
    }
    boolean original79c5e0(int actualEntity,NativeSolarActorScene scene) {
        return originalRecord(scene.originalEntityMainOwner4C(actualEntity))!=null;
    }
    boolean original79b600(int owner,int definition94,boolean flag383) {
        if((definition94&0x10)==0)return true;
        var record=originalRecord(owner);
        return record!=null&&(record.flags130&0x80)==0?(record.flags130&1)!=0:flag383;
    }
    /**79D3F0 writes entity bitset32A3680 from this exact authority lookup. */
    boolean original79d3f0(int actualEntity,NativeSolarActorScene scene) {
        boolean value=original799720(scene.originalEntityMainOwner4C(actualEntity));
        entityBits32a3680.put(actualEntity,value);return value;
    }
    void storeOriginalEntityBit32a3680(int entity,boolean actualValue) { entityBits32a3680.put(entity,actualValue); }
    boolean originalEntityBit32a3680(int entity) {
        return Objects.requireNonNull(entityBits32a3680.get(entity),"Actual entity authority bit was not published");
    }
    void forgetExternal(int entity){records.remove(entity);entityBits32a3680.remove(entity);}
    void forgetOriginalOwner(int owner) { records.remove(owner); }
}
