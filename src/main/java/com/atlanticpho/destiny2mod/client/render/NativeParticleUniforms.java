package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;

/** Closed source vector expressions. Host 0/1 use MC's unpaused wrapped clock. */
final class NativeParticleUniforms {
    private static final float[] JITTER_F={4.67f,2.99f,1.08f,1.35f}, JITTER_P={.52f,.37f,.16f,.79f};
    private static final float[] WANDER_F={4.08f,1.02f,3f/5.37f,3f/9.67f}, WANDER_G={1.83f,3.09f,.39f,.87f};
    private static final float[] WANDER_P={.92f,.33f,.26f,.54f}, WANDER_Q={.12f,.37f,.16f,.79f}, WANDER_W={.02f,.02f,.28f,.28f};
    static final class Expression {
        String op,key;
        float[] value;
        float[][] constants;
        Expression arg;
        Expression[] args;
        int[] components;
        boolean splat;
        boolean reads(String name){
            if(name.equals(key)||arg!=null&&arg.reads(name))return true;
            if(args!=null)for(var child:args)if(child.reads(name))return true;
            return false;
        }
    }
    private static float[] spline(float[][] c,float[] x){
        int bank=c.length==10&&x[0]>=c[9][0]?4:0;
        float[] knots=c[c.length==10?(bank==4?9:8):4];
        int bits=0;
        for(int i=0;i<4;i++){
            boolean selected=(x[i]>=knots[i])^(i<3&&x[i+1]>=knots[i+1]);
            if(selected){
                float value=(c[bank][i]*x[i]+c[bank+1][i])*(x[i]*x[i])+(c[bank+2][i]*x[i]+c[bank+3][i]);
                bits^=Float.floatToRawIntBits(value);
            }
        }
        float[] result=new float[4];Arrays.fill(result,Float.intBitsToFloat(bits));return result;
    }
    static float[] evaluate(Expression n,float time) {
        return evaluate(n,time,java.util.Map.of(),0);
    }
    static float[] evaluate(Expression n,float time,java.util.Map<String,Float> inputs) {
        return evaluate(n,time,inputs,0);
    }
    static float[] evaluate(Expression n,float time,java.util.Map<String,Float> inputs,float longitudinal) {
        String op=n.op;
        if(op.equals("constant"))return n.value.clone();
        if(op.equals("beam_input")||op.equals("skill_input")||op.equals("projectile_input")){
            float[] out=new float[4];
            if("longitudinal".equals(n.key))Arrays.fill(out,longitudinal);
            else {
                var value=inputs.get(n.key);
                if(value==null||!Float.isFinite(value))throw new IllegalArgumentException("Unbound input "+n.key);
                Arrays.fill(out,value);
            }
            return out;
        }
        if(op.equals("host_scalar"))return new float[]{time,time,time,time};
        if(n.args!=null) {
            // Each evaluated operand is private to this invocation, including constants.
            float[] out=evaluate(n.args[0],time,inputs,longitudinal);
            float[] right=evaluate(n.args[1],time,inputs,longitudinal);
            if(op.equals("spline8_chain"))return right[0]>=n.constants[8][0]?spline(n.constants,right):out;
            if(op.equals("splice")) {var c=n.components;for(int i=0;i<c.length;i++)out[c[i]]=right[i];return out;}
            if(op.equals("merge13")) {System.arraycopy(right,0,out,1,3);return out;}
            if(op.equals("merge22")) {System.arraycopy(right,0,out,2,2);return out;}
            float[] third=n.args.length>2?evaluate(n.args[2],time,inputs,longitudinal):null;
            if(op.equals("dot")){Arrays.fill(out,(out[0]*right[0]+out[2]*right[2])+(out[1]*right[1]+out[3]*right[3]));return out;}
            for(int i=0;i<4;i++)out[i]=switch(op){
                case "add"->out[i]+right[i];case "subtract"->out[i]-right[i];
                case "multiply"->out[i]*right[i];case "divide"->out[i]/right[i];
                case "min"->Math.min(out[i],right[i]);case "max"->Math.max(out[i],right[i]);
                case "mad"->out[i]*right[i]+third[i];case "lerp"->right[i]+(out[i]-right[i])*third[i];
                case "cubic"->(right[0]*out[i]+right[1])*out[i]*out[i]+right[2]*out[i]+right[3];
                default->throw new IllegalArgumentException("Unsupported source vector expression "+op);
            };return out;
        }
        float[] a=evaluate(n.arg,time,inputs,longitudinal);
        if(op.equals("spline4")||op.equals("spline8"))return spline(n.constants,a);
        float[] out=new float[4];
        if(op.equals("gradient4")){
            var c=n.constants;float[] weights=new float[4];
            for(int i=0;i<4;i++){float span=(i<3?c[5][i+1]:1)-c[5][i],offset=a[i]-c[5][i];weights[i]=Math.clamp(Math.abs(span)>1e-4f?offset/span:offset>=0?1:0,0,1);}
            for(int i=0;i<4;i++)out[i]=c[0][i]+((c[i+1][0]*weights[0]+c[i+1][2]*weights[2])+(c[i+1][1]*weights[1]+c[i+1][3]*weights[3]));
            return out;
        }
        if(op.equals("jitter")){
            float[] frequency=JITTER_F,phase=JITTER_P;
            for(int i=0;i<4;i++){float x=a[0]*frequency[i]+phase[i];x-=(float)Math.rint(x);out[i]=(Math.abs(x)*-16+8)*(x*.25f);}
            float v=(out[0]+out[2])+(out[1]+out[3])+.5f;Arrays.fill(out,(-2*v+3)*(v*v));return out;
        }
        if(op.equals("select")||op.equals("swizzle")){
            var c=n.components;
            if(n.splat)Arrays.fill(out,a[c[0]]);
            else for(int i=0;i<c.length;i++)out[i]=a[c[i]];return out;
        }
        if(op.equals("wander")){
            float[] f=WANDER_F,g=WANDER_G;
            float[] p=WANDER_P,q=WANDER_Q,w=WANDER_W;
            for(int i=0;i<4;i++){float x=a[0]*f[i]+p[i],y=a[0]*g[i]+q[i];x-=(float)Math.rint(x);y-=(float)Math.rint(y);out[i]=((Math.abs(y)*-16+8)*y*w[i])*((Math.abs(x)*-16+8)*x);}
            Arrays.fill(out,(out[0]+out[2])+(out[1]+out[3])+.5f);return out;
        }
        for(int i=0;i<4;i++)out[i]=switch(op){
            case "sign_preserve_zero_nan"->a[i]==0f||Float.isNaN(a[i])?a[i]:Math.copySign(1f,a[i]);
            case "saturate"->Math.clamp(a[i],0,1);case "negate"->-a[i];case "fraction"->a[i]-(float)Math.floor(a[i]);
            case "splat_x"->a[0];case "cos_rotations"->cosCycle(a[i]+.25f);
            case "sincos_rotations"->cosCycle(a[i/2]+(i%2==1?.25f:0));
            case "lerp_const"->{float x=n.constants[0][i],y=n.constants[1][i];yield x+a[i]*(y-x);}
            default->throw new IllegalArgumentException("Unsupported source vector expression "+op);
        };return out;
    }
    static float cosCycle(float x){x-=(float)Math.rint(x);float v=(Math.abs(x)*-16+8)*x;return (Math.abs(v)*.225f+.775f)*v;}
}
