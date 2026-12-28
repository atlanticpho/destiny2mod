package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/** Recovered source float4 interpolation; each parameter owns its velocity. */
public final class NativeParameterInterpolation {
    private static final float EPSILON = 1.0e-4f;
    private NativeParameterInterpolation() {}

    public record State(float[] value, float[] velocity, boolean active) {}

    public static final class Spec {
        final int mode;
        final float[] parameters;
        final boolean resetOpposingVelocity;

        public Spec(int mode,boolean reset,float first,float second) {
            this.mode=mode;resetOpposingVelocity=reset;
            parameters=mode==3?new float[]{first}:new float[]{first,second};
        }
        public Spec(JsonObject data) {
            mode = data.get("mode").getAsInt();
            if (mode < 1 || mode > 7) throw new IllegalArgumentException("Unsupported interpolation mode");
            if ((mode == 3 || mode == 4) && !data.has("reset_opposing_velocity"))
                throw new IllegalArgumentException("Missing source velocity reset setting");
            resetOpposingVelocity = data.has("reset_opposing_velocity") && data.get("reset_opposing_velocity").getAsBoolean();
            if (mode <= 2) parameters = array(data.getAsJsonArray("rates"), mode);
            else if (mode <= 4) parameters = array(data.getAsJsonArray("accelerations"), mode - 2);
            else if (mode == 5) parameters = new float[]{data.get("damping_ratio").getAsFloat(), data.get("frequency").getAsFloat()};
            else parameters = array(data.getAsJsonArray("half_lives"), mode - 5);
            for (float value : parameters)
                if (!Float.isFinite(value) || value < 0) throw new IllegalArgumentException("Invalid interpolation parameter");
        }

        private static float[] array(JsonArray data, int count) {
            if (data == null || data.size() != count) throw new IllegalArgumentException("Invalid interpolation parameter count");
            float[] result = new float[count];
            for (int i = 0; i < count; i++) result[i] = data.get(i).getAsFloat();
            return result;
        }
    }

    public static State step(Spec spec, float[] previous, float[] target, float dt, float[] velocity) {
        validate(previous); validate(target);
        if (velocity != null) validate(velocity);
        if (!Float.isFinite(dt) || dt < 0) throw new IllegalArgumentException("Invalid interpolation time");
        int mode = spec.mode;
        float[] result = new float[4], nextVelocity = new float[4];
        if(velocity==null)velocity=nextVelocity;
        else if(mode<=2||mode>=6)System.arraycopy(velocity,0,nextVelocity,0,4);
        boolean active = false;
        if (mode <= 2) {
            for (int i = 0; i < 4; i++) {
                float rate = spec.parameters[mode == 1 || target[i] > previous[i] ? 0 : 1];
                float limit = rate * dt;
                result[i] = previous[i] + clamp(target[i] - previous[i], -limit, limit);
                active |= Math.abs(target[i] - result[i]) > EPSILON;
            }
        } else if (mode <= 4) {
            if(mode==4){
                boolean allZero = true;
                for(int i=0;i<4;i++)allZero &= Math.abs(spec.parameters[target[i]>previous[i]?0:1])<=EPSILON;
                if(allZero){
                    System.arraycopy(target,0,result,0,4);
                    return new State(result,nextVelocity,false);
                }
            }
            for (int i = 0; i < 4; i++) {
                float delta = target[i] - previous[i], v = velocity[i];
                float a=spec.parameters[mode==3||target[i]>previous[i]?0:1];
                if (v * delta < 0) {
                    if (spec.resetOpposingVelocity) v = 0;
                    else if (mode == 4) a = Math.max(spec.parameters[0], spec.parameters[1]);
                }
                if (dt <= EPSILON) {
                    result[i] = previous[i]; nextVelocity[i] = v; active = true; continue;
                }
                float desired = (float) Math.sqrt((2 * a) * Math.abs(delta));
                if (delta < 0) desired = -desired;
                float wanted = (desired - v) * (1 / dt);
                float acceleration = clamp(wanted, -a, a);
                float v1 = clamp(v + acceleration * dt, -Float.MAX_VALUE, Float.MAX_VALUE);
                float p1 = clamp(previous[i] + (v1 + (.5f * acceleration) * dt) * dt, -Float.MAX_VALUE, Float.MAX_VALUE);
                boolean done = Math.abs(wanted) <= 2 * a && (target[i] - p1) * delta <= EPSILON;
                result[i] = done ? target[i] : p1;
                nextVelocity[i] = done ? 0 : v1;
                active |= !done;
            }
        } else if (mode == 5) {
            spring(spec.parameters[0],spec.parameters[1],dt,previous,target,velocity,result,nextVelocity);
            for(int i=0;i<4;i++){
                active |= Math.abs(target[i] - result[i]) > EPSILON || Math.abs(nextVelocity[i]) > EPSILON;
            }
        } else {
            for (int i = 0; i < 4; i++) {
                float halfLife = spec.parameters[mode == 6 || target[i] > previous[i] ? 0 : 1];
                float alpha = halfLife <= 0 ? 1 : 1 - (float) Math.exp((dt * (float) -Math.log(2)) / halfLife);
                result[i] = previous[i] + alpha * (target[i] - previous[i]);
                active |= Math.abs(target[i] - result[i]) > EPSILON;
            }
        }
        if(!active)System.arraycopy(target,0,result,0,4);
        return new State(result, nextVelocity, active);
    }

    private static void spring(float damping,float frequency,float dt,float[] before,float[] target,float[] velocity,
                               float[] position,float[] speed){
        float z=Math.max(0,damping),omega=frequency*(float)(2*Math.PI);
        if(z<.9999f){
            float damp=z*omega,w=(float)Math.sqrt(1-z*z)*omega;
            if(Math.abs(w)>EPSILON){
                float phase=w*dt,cos=(float)Math.cos(phase),sin=(float)Math.sin(phase),decay=(float)Math.exp(-(damp*dt));
                for(int i=0;i<4;i++){
                    float delta=before[i]-target[i],c=(damp*delta+velocity[i])/w;
                    position[i]=target[i]+(c*sin+delta*cos)*decay;
                    speed[i]=-((c*damp+w*delta)*sin+(damp*delta-c*w)*cos)*decay;
                }
                return;
            }
        }else if(z>1.0001f){
            float root=(float)Math.sqrt(z*z-1)*omega,negative=-(z*omega),r1=negative-root,r2=root+negative,divisor=r1-r2;
            if(Math.abs(divisor)>EPSILON){
                float e1=(float)Math.exp(r1*dt),e2=(float)Math.exp(r2*dt);
                for(int i=0;i<4;i++){
                    float delta=before[i]-target[i],c1=(velocity[i]-r2*delta)/divisor,c2=delta-c1;
                    position[i]=target[i]+(c2*e2+c1*e1);
                    speed[i]=(c2*r2)*e2+(c1*r1)*e1;
                }
                return;
            }
        }else{
            float decay=(float)Math.exp(-(omega*dt));
            for(int i=0;i<4;i++){
                float delta=before[i]-target[i],c=omega*delta+velocity[i];
                position[i]=target[i]+(c*dt+delta)*decay;
                speed[i]=((1-dt*omega)*c-omega*delta)*decay;
            }
            return;
        }
        System.arraycopy(before,0,position,0,4);
        System.arraycopy(velocity,0,speed,0,4);
    }

    static void validate(float[] vector) {
        if (vector == null || vector.length != 4) throw new IllegalArgumentException("Expected float4");
        for (float value : vector) if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite parameter value");
    }

    private static float clamp(float value, float min, float max) { return Math.min(Math.max(value, min), max); }
}
