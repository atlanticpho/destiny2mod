package com.atlanticpho.destiny2mod.combat;

/** MC same-contact damage instances. The existing Clarity reference shares are
 * preserved; this does not decode native delays between the three instances.
 * One immutable plan belongs to the accepted attack, never to live stack buffs. */
public record SourceSwordDamageInstances(float main, float secondary, int count) {
    public SourceSwordDamageInstances {
        if (!Float.isFinite(main) || !Float.isFinite(secondary) || main <= 0 || secondary < 0
                || count != 1 && count != 3 || count == 1 && secondary != 0)
            throw new IllegalArgumentException("Invalid sword damage instances");
    }
    public static SourceSwordDamageInstances plan(boolean revved, boolean heavy, boolean continued, float totalScale) {
        if (!revved) return new SourceSwordDamageInstances(totalScale, 0, 1);
        // The accepted aggregate already contains the main-hit continuation
        // bonus. Redistribute it without applying the bonus to secondary hits.
        double main = (heavy ? 1054 : 539) * (!heavy && continued ? 1.33 : 1);
        double side = heavy ? 198 : 135;
        double sum = main + 2 * side;
        return new SourceSwordDamageInstances((float)(totalScale * main / sum),
            (float)(totalScale * side / sum), 3);
    }
    public float multiplier(int instance) {
        if (instance < 0 || instance >= count) throw new IndexOutOfBoundsException(instance);
        return instance == 0 ? main : secondary;
    }
}
