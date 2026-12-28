package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.tags.DamageTypeTags;

/** Compiled 245298 80C35E50:32E9. Source event+48 is 14 little-endian words.
 * The two 4105 kind tests are disabled. The remaining gate is 854CD6..854D77.
 * The MC adapter never assigns fabricated source bit numbers to damage types. */
final class NativeTwilightAdjustment {
    interface TaggedEvent {
        int originalWord(int index);
    }
    static boolean accepts(TaggedEvent event){
        int w9=event.originalWord(9),w10=event.originalWord(10);
        return (w9&0x80000002)==0&&(w10&0x200)==0&&
                ((event.originalWord(7)&0xD6000000)|(event.originalWord(8)&0x5FFFF946)
                        |(w9&0x6D6FEFFD)|(w10&0x1D5F))!=0;
    }
    static boolean applies(DamageSource source){
        if(source instanceof TaggedEvent original)return accepts(original);
        // MC combatant policy for untagged events. No player, environmental,
        // void, command or resistance-bypassing damage.
        return source.getEntity() instanceof Enemy&&!source.is(DamageTypeTags.BYPASSES_RESISTANCE)
                &&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }
    // 80C35B17 Work2 publishes 1 - normalized age. 8632 input 1 inverts
    // this again. Preserve both adjacent spline boundaries and float rounding.
    static float multiplier(long heldTicks){
        float input=1f-Math.clamp(heldTicks/60f,0f,1f);
        float t=1f-input;
        float amount=t<.5f?0f:t>=.5000010132789612f?1f:
                Math.clamp(986895.0625f*t-493447.53125f,0f,1f);
        return .5f+(.7f-.5f)*amount;
    }
    private NativeTwilightAdjustment(){}
}
