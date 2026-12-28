package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.google.gson.annotations.SerializedName;

/** Explicit source-camera to MC vertical hand-projection adapter. */
public final class NativeHandFov {
    @SerializedName("ads_fov_degrees") private Double ads;
    @SerializedName("ads_uses_engine_default") private boolean adsUsesEngineDefault;
    @SerializedName("hip_fov_degrees") private Double hip;
    @SerializedName("default_hip_horizontal_degrees") private Double defaultHip;
    @SerializedName("default_ads_horizontal_degrees") private Double defaultAds;
    @SerializedName("fov_axis") private String axis;
    @SerializedName("ads_curve_samples") private double[] curve;
    @SerializedName("pose_curve_samples") private double[] poseCurve;
    @SerializedName("dolly") private Dolly dolly;
    @SerializedName("mc_projection_calibration") private ProjectionCalibration calibration;
    @SerializedName("model_units_per_metre") private double modelUnits=16;
    public float reticleDepthScale(){return (float)(modelUnits/16);}
    private static final double REFERENCE_ASPECT = (double)(16f/9f);

    private static final class ProjectionCalibration {
        @SerializedName("ads_horizontal_degrees") double adsHorizontal;
    }

    private static final class Dolly {
        @SerializedName("distance_metres") double distance;
        @SerializedName("focus_distance_metres") double focus;
        @SerializedName("model_units_per_metre") double units;
        @SerializedName("curve_samples") double[] samples;
        @SerializedName("focus_binding") FocusBinding binding;
    }
    public static final class FocusBinding {
        @SerializedName("bone") public String bone;
        @SerializedName("point_blocks") public float[] point;
        /** Row-major source sampling-camera frame; excludes the ADS eye transform. */
        @SerializedName("reference_matrix") public float[][] reference;
        private transient org.joml.Matrix4fc referenceTransform;
        public org.joml.Matrix4fc referenceMatrix(){return referenceTransform;}
    }
    public FocusBinding focusBinding(){return dolly==null?null:dolly.binding;}
    public boolean hasPoseCurve(){return poseCurve!=null;}
    public float poseProgress(float progress){return poseCurve==null?progress:(float)sample(poseCurve,progress);}
    /** The rendered point already includes the dolly translation; undo it once. */
    public double focusMetres(double viewDepthBlocks,double progress){
        return dolly==null?0:(viewDepthBlocks-dollyModelBlocks(progress))*16/dolly.units;
    }
    public double dollyTangentRatio(double progress,double focus){
        double denominator=focus+dollyMetres(progress);
        // Original DE5C10 guard. In particular a missing/zero focus is not an
        // invitation to clamp to an arbitrary near-plane distance.
        return dolly==null||focus==0||denominator<=.0001||!Double.isFinite(focus)?1:focus/denominator;
    }
    private static double sample(double[] values,double progress) {
        double phase=Math.clamp(progress,0,1)*1000;int i=Math.min(999,(int)phase);
        return values[i]+(values[i+1]-values[i])*(phase-i);
    }
    private double dollyMetres(double progress) {
        return dolly==null?0:dolly.distance*sample(dolly.samples,progress);
    }
    /** Eye retreat is equivalent to moving the first-person model away in view space. */
    public double dollyModelBlocks(double progress) {
        return dolly==null?0:dollyMetres(progress)*dolly.units/16.0;
    }

    public void prepareFocus() {
        var binding=focusBinding();
        if(binding!=null&&binding.reference!=null){
            binding.referenceTransform=com.atlanticpho.destiny2mod.client.render.NativeFocusProjection.prepareReference(binding.reference);
            binding.reference=null;
        }
    }
    public double sourceFocusMetres(double depthBlocks){return dolly==null?0:depthBlocks*16/dolly.units;}

    public double resolve(double incoming, double progress) {
        // Zero/absent source hip FOV inherits the engine default. Water/death
        // modifiers of the incoming 70-degree MC hand lens remain independent.
        double environment = Math.tan(Math.toRadians(incoming) / 2) / Math.tan(Math.toRadians(70) / 2);
        if (axis != null) {
            double phase = Math.clamp(progress, 0, 1) * 1000;
            int index = Math.min(999, (int)phase);
            double t = curve[index] + (curve[index+1]-curve[index])*(phase-index);
            // Native DE4C30/36A100 interpolate the authored angle itself.
            // A zero/unspecified source angle uses the explicitly bound native
            // default. Legacy packs without that binding retain MC framing.
            double from = hip == null
                ? (defaultHip!=null?defaultHip:Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(70)/2)*REFERENCE_ASPECT))) : hip;
            double to = ads == null
                ? (defaultAds!=null?defaultAds:Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(70)/2)*REFERENCE_ASPECT))) : ads;
            // Source zero/inherit fields remain untouched. This optional image-measured
            // MC projection replaces only an unresolved inherited ADS framing.
            if(ads==null&&adsUsesEngineDefault&&calibration!=null)to=calibration.adsHorizontal;
            double angle = from + (to-from)*t;
            // Native DE5C10 preserves the focus plane while moving the eye.
            // Animated focus is evaluated in the hand draw, after this frame's
            // animation update. Never consume a previous-frame focus here.
            double correction=dolly==null||dolly.binding!=null?1:dollyTangentRatio(progress,dolly.focus);
            return Math.toDegrees(2*Math.atan(environment*Math.tan(Math.toRadians(angle)/2)*correction/REFERENCE_ASPECT));
        }
        double from = Math.tan(Math.toRadians(hip == null ? 70 : hip) / 2);
        double to = Math.tan(Math.toRadians(ads == null ? 70 : ads) / 2);
        double t = Math.clamp(progress, 0, 1);
        double tangent = environment / ((1-t)/from + t/to);
        return Math.toDegrees(2*Math.atan(tangent));
    }
}
