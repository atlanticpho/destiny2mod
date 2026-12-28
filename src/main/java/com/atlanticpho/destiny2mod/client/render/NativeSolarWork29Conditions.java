package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.Objects;

/** Actual owned211B predicates:42CB/976E and42D5/920D. Unregistered. */
final class NativeSolarWork29Conditions {
    record Source(int sequence,int original91b3Offset,int[] requiredTags,int originalInputKey,
                  boolean invertScalarComparison) {
        Source { requiredTags=requiredTags.clone();if(requiredTags.length!=14)throw new IllegalArgumentException(); }
    }
    interface Queries {
        /** BA38E0(entity+4C)->D85E0; includes the original invalid identity branch. */
        int originalPredicateEntity(int selectedTarget);
        /**0940F0 merges actual runtime30/runtime68/definition68; null is real977A query miss. */
        int[] actualMerged977ATags(int predicateEntity);
        /**D7020 reads original named storage viaD62D0 thenD4FA0; null means both queries missed. */
        NativeSolarNamedGraph.Vec4 actualD7020(int predicateEntity,int key);
        /** Only external MC targets may replace an unknown native tag taxonomy with
         * the host's actual damageable-entity decision. Null preserves source tags. */
        default Boolean mcRequiredTagAdmission(int predicateEntity){return null;}
    }
    private NativeSolarWork29Conditions() {}
    static boolean admits(Source source,int selectedTarget,Queries query) {
        Objects.requireNonNull(source);Objects.requireNonNull(query);
        int entity=query.originalPredicateEntity(selectedTarget);
        if(entity==-1)return false; // First42CB ->0941E0, then91B3 AND short-circuit.
        Boolean host=query.mcRequiredTagAdmission(entity);
        boolean any=host!=null&&host;
        if(host==null) {
            int[] tags=query.actualMerged977ATags(entity);if(tags==null)return false;
            if(tags.length!=14)throw new IllegalArgumentException("Original fourteen tag words required");
            for(int word=0;word<14&&!any;word++)any=(tags[word]&source.requiredTags()[word])!=0;
        }
        if(!any)return false;
        var value=query.actualD7020(entity,source.originalInputKey());
        float scalar=0.0f; //256A30 zeroes its input scratch before D7020's no-write miss.
        if(value!=null) {
            if(Float.isFinite(Float.intBitsToFloat(value.xBits()))&&Float.isFinite(Float.intBitsToFloat(value.yBits()))
                    &&Float.isFinite(Float.intBitsToFloat(value.zBits()))&&Float.isFinite(Float.intBitsToFloat(value.wBits())))
                scalar=Float.intBitsToFloat(value.xBits());
        }
        boolean greater=scalar>0.5f; //42D5 mode5; source second curve constant(.5,0,0,1).
        return source.invertScalarComparison()?!greater:greater;
    }
}
