package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import org.apache.commons.math3.analysis.interpolation.LinearInterpolator;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;

/** Authored aim curves. Linear segments preserve extrema on uneven time keys. */
@com.google.gson.annotations.JsonAdapter(GunRecoil.Reader.class)
public class GunRecoil {
    // A natural spline through (0,0), (30ms,2deg), (330ms,0)
    // overshoots to about 6deg. That is not an authored recoil impulse.
    private static final LinearInterpolator INTERPOLATOR = new LinearInterpolator();
    @SerializedName("pitch")
    @Nullable
    private GunRecoilKeyFrame[] pitch;
    @SerializedName("yaw")
    @Nullable
    private GunRecoilKeyFrame[] yaw;

    private transient double[] pitchTimes, yawTimes;
    private transient float maximumPitch;
    public float maximumPitch(){return maximumPitch;}

    static final class Reader implements com.google.gson.JsonDeserializer<GunRecoil> {
        @Override public GunRecoil deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type type,
                                                com.google.gson.JsonDeserializationContext context) {
            var source = json.getAsJsonObject();
            var recoil = new GunRecoil();
            recoil.setPitch(context.deserialize(source.get("pitch"), GunRecoilKeyFrame[].class));
            recoil.setYaw(context.deserialize(source.get("yaw"), GunRecoilKeyFrame[].class));
            return recoil;
        }
    }

    private static GunRecoilKeyFrame[] ordered(GunRecoilKeyFrame[] frames) {
        if (frames == null) return null;
        java.util.Arrays.sort(frames);
        int size = 0;
        for (var frame : frames) {
            if (size > 0 && time(frames[size-1]) == time(frame)) size--;
            frames[size++] = frame;
        }
        return size == frames.length ? frames : java.util.Arrays.copyOf(frames, size);
    }

    private static double time(GunRecoilKeyFrame frame) {
        return frame.getTime() * 1000.0 + 30.0;
    }

    private static double[] timeline(GunRecoilKeyFrame[] frames) {
        if (frames == null || frames.length == 0) return null;
        double[] times = new double[frames.length + 1];
        for (int i = 0; i < frames.length; i++) times[i+1] = time(frames[i]);
        return times;
    }

    public GunRecoilKeyFrame[] getPitch() {
        return this.pitch;
    }

    public void setPitch(@Nullable GunRecoilKeyFrame[] pitch) {
        this.pitch = ordered(pitch);
        pitchTimes = timeline(this.pitch);
        maximumPitch=0;
        if(this.pitch!=null)for(var frame:this.pitch){
            var values=frame.getValue();
            maximumPitch=Math.max(maximumPitch,Math.max(Math.abs(values[0]),Math.abs(values[1])));
        }
    }

    public GunRecoilKeyFrame[] getYaw() {
        return this.yaw;
    }

    public void setYaw(@Nullable GunRecoilKeyFrame[] yaw) {
        this.yaw = ordered(yaw);
        yawTimes = timeline(this.yaw);
    }

    @Nullable
    public PolynomialSplineFunction genPitchSplineFunction(float modifier) {
        return this.getSplineFunction(this.pitch, pitchTimes, modifier);
    }

    @Nullable
    public PolynomialSplineFunction genYawSplineFunction(float modifier) {
        return this.getSplineFunction(this.yaw, yawTimes, modifier);
    }

    private PolynomialSplineFunction getSplineFunction(GunRecoilKeyFrame[] keyFrames, double[] times, float modifier) {
        int i;
        if (keyFrames == null || keyFrames.length == 0) {
            return null;
        }
        double[] values = new double[keyFrames.length + 1];
        for (i = 0; i < keyFrames.length; ++i) {
            float[] value = keyFrames[i].getValue();
            values[i + 1] = ((double) value[0] + Math.random() * (double) (value[1] - value[0])) * (double) modifier;
        }
        return INTERPOLATOR.interpolate(times, values);
    }
}
