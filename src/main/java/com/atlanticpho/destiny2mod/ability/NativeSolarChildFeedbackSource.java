package com.atlanticpho.destiny2mod.ability;

import java.util.function.LongPredicate;

/** Actual C304BF/A782 3F70 payload consumers. Source conversion; unregistered. */
public final class NativeSolarChildFeedbackSource {
    public static final int CHILD_CONTACT = 0x80C304BF;
    public static final int PATTERN_WORK_29 = 0x80A5A782;
    private static final float EPSILON = Float.intBitsToFloat(0x38d1b717);
    private static final float DEGREE_SCALE = Float.intBitsToFloat(0x3c8efa35);

    private NativeSolarChildFeedbackSource() {}

    public record ActionRow(int sourceOffset, long positiveResourceHash, int flags48,
                            int flags49, int flags4A, int selector4B) {}

    /** These are results of specific original actor/interface queries. The MC
     * bridge must map the actual actor state; absent providers are not true. */
    public record Receiver(boolean actor1612350Flag40, boolean interface2C3EPresent,
                           boolean predicate846A40, boolean predicate1743860,
                           boolean owner854730Flag40, boolean source854750Valid,
                           float context54, float context5C, boolean context60Bit0) {}

    private static final float[] FACTORS={0.5f,0.5f,0.5f,0.5f,0.25f,0.2f,1.0f,0.1f,1.0f,1.0f};
    private static final ActionRow[] CONTACT_ROWS=rows(CHILD_CONTACT), PATTERN_ROWS=rows(PATTERN_WORK_29);
    public static ActionRow[] actions(int component){return preparedRows(component).clone();}
    private static ActionRow[] preparedRows(int component){
        return switch(component){
            case CHILD_CONTACT -> CONTACT_ROWS;
            case PATTERN_WORK_29 -> PATTERN_ROWS;
            default -> throw new IllegalArgumentException("Unknown original 3F70 child component");
        };
    }
    private static ActionRow[] rows(int component) {
        return switch (component) {
            case CHILD_CONTACT -> new ActionRow[] {
                new ActionRow(848, 0x313b9edec96d0000L, 1, 4, 0x42, 1),
                new ActionRow(944, 0x313b9edec96d0000L, 1, 2, 0x42, 1),
                new ActionRow(1040, 0x313b9edec96d0000L, 1, 8, 0x42, 1),
                new ActionRow(1136, 0x7275f05ca06e0000L, 0, 4, 0x41, 0),
                new ActionRow(1232, 0xf518f1c253a80000L, 0, 8, 0x41, 0)
            };
            case PATTERN_WORK_29 -> new ActionRow[] {
                new ActionRow(768, 0xaff572cefbac0000L, 1, 4, 0x52, 1),
                new ActionRow(864, 0x2ceb3ff62e890000L, 1, 2, 0x52, 1),
                new ActionRow(960, 0x2ceb3ff62e890000L, 1, 8, 0x52, 1),
                new ActionRow(1056, 0x24023f4274be0000L, 0, 4, 0x41, 0),
                new ActionRow(1152, 0x12fa6a3f19130000L, 0, 8, 0x41, 0)
            };
            default -> throw new IllegalArgumentException("Unknown original 3F70 child component");
        };
    }

    /** EDC9C0 visits authored order, then publishes only the first admitted
     * action through AB7C60. All actual alternate references are absent. The
     * C304BF's first hash has an explicit original FFFFFFFF/C0000000 package
     * record. Its loader materialization remains separate: it still passes
     * the real resolver, and is not substituted with another audio resource. */
    public static ActionRow selectAction(int component, float actualCombinedScalar,
                                         Receiver receiver, LongPredicate actualResourceAvailable) {
        return selectAction(preparedRows(component),actualCombinedScalar,receiver,actualResourceAvailable);
    }

    /** Use rows resolved from the owning component during resource preparation. */
    public static ActionRow selectAction(ActionRow[] rows, float actualCombinedScalar,
                                         Receiver receiver, LongPredicate actualResourceAvailable) {
        if (receiver == null || actualResourceAvailable == null)
            throw new IllegalArgumentException("Original receiver and resource resolver required");
        if (!(actualCombinedScalar > 0.0f)) return null;
        boolean first=true,available=false;
        long previous=0;
        for (ActionRow row : rows) {
            if(first||previous!=row.positiveResourceHash){
                previous=row.positiveResourceHash;first=false;
                available=actualResourceAvailable.test(previous);
            }
            if(!available)continue;
            if (!actionReceiverAdmitted(row,receiver.actor1612350Flag40,receiver.interface2C3EPresent)) continue;
            if ((row.flags4A & 0x10) != 0 && !receiver.predicate846A40) continue;
            if ((row.flags4A & 0x40) != 0 && receiver.predicate1743860) continue;
            if ((row.flags48 & 1) != 0 && !receiver.owner854730Flag40) continue;
            if ((row.flags49 & 1) != 0 && !(receiver.context5C > EPSILON)) continue;
            if ((row.flags49 & 2) != 0 && !(receiver.context54 > EPSILON)) continue;
            if ((row.flags49 & 4) != 0 && !receiver.context60Bit0) continue;
            if ((row.flags49 & 8) != 0 && receiver.context60Bit0) continue;
            if (row.selector4B == 1 && !receiver.source854750Valid) continue;
            return row;
        }
        return null;
    }

    /** EDD3E0's first two receiver requirements. They can reject the action
     * independently of resource availability and the later context predicates. */
    public static boolean actionReceiverAdmitted(ActionRow row, boolean actor1612350Flag40,
                                                 boolean interface2C3EPresent) {
        return ((row.flags4A & 1) == 0 || actor1612350Flag40)
                && ((row.flags4A & 2) == 0 || interface2C3EPresent);
    }

    /** 16EB590 -> EDB360 before E88E70. The first two fields are receiver IDs;
     * these ten scalar slots start at +8. A782 has no 3FB5 override. */
    public static void scaleFeedback(int component, float[] parameters4Through34) {
        if (component == CHILD_CONTACT) {
            for (int i = 0; i < FACTORS.length; ++i) parameters4Through34[i + 1] *= FACTORS[i];
        }
    }

    /** EDBDE0's 3FC6 amount, forwarded as XMM3 to actual 2C2F/FA2C70.
     * Both authored range endpoints are equal. Its heading comes separately
     * from the actor's inverse orientation and original context40 direction. */
    public static float responseAngle(int component, float incomingScale, float context20) {
        float degrees = switch (component) {
            case CHILD_CONTACT -> 50.0f;
            case PATTERN_WORK_29 -> 100.0f;
            default -> throw new IllegalArgumentException("Unknown original 3FC6 payload");
        };
        float angle = degrees * DEGREE_SCALE;
        angle *= incomingScale; // actual byte0=1
        return angle * context20;
    }

    /** EDC220 3FC7 amount before the actor/body direction bridge. The source
     * byte0 and byte2 are zero. A player receiver multiplies by authored +10=0
     * and its actual player modifier; ordinary finite values suppress impulse. */
    public static float impulseAmount(int component, float context1C, float context20,
                                      boolean actualPlayerReceiver, float actualPlayerModifier) {
        float amount = switch (component) {
            case CHILD_CONTACT -> 2.0f;
            case PATTERN_WORK_29 -> (6.0f - 0.0f) * context1C + 0.0f;
            default -> throw new IllegalArgumentException("Unknown original 3FC7 payload");
        };
        amount *= context20;
        if (actualPlayerReceiver) {
            amount *= 0.0f;
            amount *= actualPlayerModifier;
        }
        return amount;
    }

    /** ECDF20's related actor output410 uses the same interpolation divided by
     * authored maximum, then original lower/upper clamp [0,12]. */
    public static float relatedActor410(int component, float context1C, float context20) {
        float maximum = component == CHILD_CONTACT ? 2.0f : 6.0f;
        float minimum = component == CHILD_CONTACT ? 2.0f : 0.0f;
        if (component != CHILD_CONTACT && component != PATTERN_WORK_29)
            throw new IllegalArgumentException("Unknown original 3FC7 payload");
        float value = (maximum - minimum) * context1C + minimum;
        value /= maximum;
        value *= context20;
        if (!(value - 0.0f >= 0.0f)) value = 0.0f;
        return value - 12.0f >= 0.0f ? 12.0f : value;
    }
}
