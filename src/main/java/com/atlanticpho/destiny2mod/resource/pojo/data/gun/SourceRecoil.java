package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

/** Source arithmetic with an explicitly versioned Minecraft aim adapter. */
public final class SourceRecoil {
    public int schema;
    public String adapter, units;
    @com.google.gson.annotations.SerializedName("extra_scale_curves")
    public java.util.List<String> extraScaleCurves;
    @com.google.gson.annotations.SerializedName("angular_motion")
    public MotionSpec angularMotion;
    public boolean supported() {
        return schema == 1 && ("mc_angular_impulse_v1".equals(adapter)
            || ("source_angular_motion_mc_v2".equals(adapter)&&angularMotion!=null
                &&(angularMotion.schema==1||angularMotion.schema==2))) && "radians".equals(units);
    }
    public boolean hasAngularMotion() { return supported()&&"source_angular_motion_mc_v2".equals(adapter); }
    public static final class Expression {
        public String op,curve;
        public double value;
        public Expression[] args;
        public float evaluate(java.util.function.ToDoubleFunction<String> stats,float previous) {
            double result=switch(op) {
                case "constant" -> value;
                case "curve" -> stats.applyAsDouble(curve);
                case "previous_fraction" -> previous;
                case "saturate" -> Math.clamp(args[0].evaluate(stats,previous),0,1);
                case "multiply" -> args[0].evaluate(stats,previous)*args[1].evaluate(stats,previous);
                case "divide_zero_safe" -> {float a=args[0].evaluate(stats,previous),b=args[1].evaluate(stats,previous);yield b==0?0:a/b;}
                case "burst_interval" -> {float a=args[0].evaluate(stats,previous),b=args[1].evaluate(stats,previous),c=args[2].evaluate(stats,previous);
                    yield b==0?0:1f/b-(c>1&&a>0?c/a:0);}
                default -> throw new IllegalArgumentException("Unbound source recoil expression: "+op);
            };
            if(!Double.isFinite(result)||!Float.isFinite((float)result))throw new IllegalArgumentException("Nonfinite source recoil parameter");
            return (float)result;
        }
    }
    public static final class MotionSpec {
        public int schema;
        public String selection,bridge,zoom_policy,fraction_multiplier_policy,fraction_decay_policy;
        public String zero_cap_policy;
        public String aim_policy;
        public Expression growth,provider,recovery_time,angle_cap,outward_speed,return_speed;
        public Expression[] growth_branches;
        @com.google.gson.annotations.JsonAdapter(NativeRecoilProvider.RecoilAdapter.class)
        private NativeRecoilProvider.Branches provider_branches;
        public boolean usesShotAim() { return "mc_source_shot_delta_v1".equals(aim_policy); }
        public float[] source_fraction_bounds;
        public float provider_epsilon;
        public int branch(float ads,boolean onGround,boolean crouching) {
            if("source_branches_identical".equals(selection))return 0;
            return (ads>.5f?2:0)+(onGround&&crouching?1:0);
        }
        public float growth(int branch,java.util.function.ToDoubleFunction<String> values,float previous) {
            return schema==1?growth.evaluate(values,previous):growth_branches[branch].evaluate(values,previous);
        }
        public float provider(int branch,java.util.function.ToDoubleFunction<String> values,float previous) {
            if(schema==1)return provider.evaluate(values,previous);
            return provider_branches.evaluate(branch, previous);
        }
    }
    public static double sampleDegrees(double first, double second, double random) {
        return Math.toDegrees(first + (second-first)*random);
    }
}
