package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import com.google.gson.annotations.JsonAdapter;
import net.minecraft.world.item.ItemStack;

/** This barrel's original accuracy accumulator and unzoomed error endpoints.
 * MC supplies admitted discharges, their final interval, game time and pose.
 * MC support supplies the identified airborne predicate; source operation/C8 stays unbound.
 */
public final class SourceAccuracy {
    public float[] fraction_bounds;
    public Expression[] growth;
    private transient Growth lanes;
    private record Growth(Expression hip,Expression crouch,Expression ads,Expression adsCrouch) {
        Expression at(int branch) {
            return switch(branch) {
                case 0 -> hip;
                case 1 -> crouch;
                case 2 -> ads;
                case 3 -> adsCrouch;
                default -> throw new IllegalArgumentException("Unknown accuracy branch "+branch);
            };
        }
    }
    @JsonAdapter(NativeRecoilProvider.AccuracyAdapter.class)
    private NativeRecoilProvider.Branches providers;
    public Expression recovery_time, initial_error_angle, final_error_angle, airborne_error_angle;
    /** Own investments omitted by an older channel-only stat export. */
    public NativePerkStats supplemental_stats;
    private transient NativePerkStats investmentInputs;


    /** Current translator operations, preserving each float operation's order.
     * Curves consume the same owned socket investments as native perk stats.
     */
    public static final class Expression extends NativePerkStats.Curve {
        public String op;
        public float value;
        public Expression[] args;


        public float evaluate(ItemStack stack, NativePerkStats stats) {
            float result = switch (op) {
                case "constant" -> value;
                case "curve" -> (float)stats.ownedCurveValue(stack, this, false);
                case "multiply" -> args[0].evaluate(stack, stats) * args[1].evaluate(stack, stats);
                case "divide" -> args[0].evaluate(stack, stats) / args[1].evaluate(stack, stats);
                case "saturating_divide_zero_safe" -> {
                    float a = args[0].evaluate(stack, stats), b = args[1].evaluate(stack, stats);
                    yield b == 0 ? 0 : Math.clamp(a / b, 0f, 1f);
                }
                case "multiply_divide_zero_safe" -> {
                    float a = args[0].evaluate(stack, stats), b = args[1].evaluate(stack, stats), c = args[2].evaluate(stack, stats);
                    yield c == 0 ? 0 : (a * b) / c;
                }
                case "burst_interval" -> {
                    float a = args[0].evaluate(stack, stats), b = args[1].evaluate(stack, stats), c = args[2].evaluate(stack, stats);
                    yield b == 0 ? 0 : 1f / b - (c > 1 && a > 0 ? c / a : 0);
                }
                default -> throw new IllegalArgumentException("Unbound accuracy expression " + op);
            };
            if (!Float.isFinite(result)) throw new IllegalArgumentException("Nonfinite owned accuracy value");
            return result;
        }
    }

    void bind(NativePerkStats stats) {
        lanes=new Growth(growth[0],growth[1],growth[2],growth[3]);
        investmentInputs=stats;
        if(supplemental_stats!=null) {
            var merged=new NativePerkStats();merged.schema=stats.schema;merged.source=stats.source;merged.curves=stats.curves;
            merged.base=new java.util.HashMap<>(stats.base);merged.slots=new java.util.ArrayList<>(stats.slots);
            supplemental_stats.base.forEach(merged.base::putIfAbsent);
            merged.slots.addAll(supplemental_stats.slots);investmentInputs=merged;
        }
    }

    public NativePerkStats inputs(){return investmentInputs;}

    /** 6EE0C0 tests completed ADS, unlike the fire-rate selector's >0.5. */
    public int branch(float ads, boolean onGround, boolean completedCrouchPose) {
        boolean fullyAds = ads == 1f || Math.abs(1f - ads) < .0001f;
        return (fullyAds ? 2 : 0) + (onGround && completedCrouchPose ? 1 : 0);
    }

    public float recoveryRate(ItemStack stack, NativePerkStats stats) {
        float seconds = recovery_time.evaluate(stack, stats);
        return Math.abs(seconds) < .0001f ? 10000000f : 1f / seconds;
    }

    public float recover(float fraction, float seconds, ItemStack stack, NativePerkStats stats) {
        // 6EE150 continuously subtracts dt * 6E96D0's reciprocal recovery time.
        return fraction<=0?fraction:Math.clamp(fraction - seconds * recoveryRate(stack, stats), fraction_bounds[0], fraction_bounds[1]);
    }

    public float shot(float fraction, int branch, float acceptedPeriodSeconds, ItemStack stack, NativePerkStats stats) {
        return shot(fraction,branch,acceptedPeriodSeconds,stack,stats,1f);
    }

    public float shot(float fraction,int branch,float acceptedPeriodSeconds,ItemStack stack,
                      NativePerkStats stats,float growthScale) {
        float provider = providers.evaluate(branch, Math.clamp(fraction, 0f, 1f));
        float increase = lanes.at(branch).evaluate(stack, stats)*growthScale;
        // 6ECF98..6ECFBE: reciprocal final rate * recovery rate, then growth
        // plus the selected original provider, finally the source bounds.
        float recoveryDuringPeriod = acceptedPeriodSeconds * recoveryRate(stack, stats);
        return Math.clamp(recoveryDuringPeriod + (increase + provider), fraction_bounds[0], fraction_bounds[1]);
    }

    public float hipAngle(float fraction, ItemStack stack, NativePerkStats stats) {
        return hipAngle(fraction, stack, stats, 0f);
    }

    public float airborneAdditive(boolean airborne, ItemStack stack, NativePerkStats stats) {
        return airborne ? airborne_error_angle.evaluate(stack, stats) : 0f;
    }

    /** 6E9218..6E924E adds the same radians to both endpoints before interpolation. */
    public float hipAngle(float fraction, ItemStack stack, NativePerkStats stats, float additive) {
        float initial = initial_error_angle.evaluate(stack, stats) + additive;
        float last = final_error_angle.evaluate(stack, stats) + additive;
        return initial + (last - initial) * Math.clamp(fraction, 0f, 1f);
    }
}
