package com.atlanticpho.destiny2mod.client.render;

/** Evaluates the decoded source time-expression subset; no weapon templates. */
public final class NativeMaterialTime {
    public static final class Expression {
        public String op,kind,key; public int extern,index,count; public int[] components;
        public float[] value; public float[][] constants; public Expression arg; public Expression[] args;
        public float[] evaluate(double seconds) {
            return evaluate(seconds,0);
        }
        public float[] evaluate(double seconds,float aim) {
            return evaluate(seconds,aim,java.util.Map.of());
        }
        public float[] evaluate(double seconds,float aim,java.util.Map<String,float[]> objects) {
            if(op.equals("constant"))return value;
            if(op.equals("input")){if("object_channel".equals(kind)&&!"79FD498A".equals(key))return java.util.Objects.requireNonNull(objects.get(key),"Missing material channel");float v="object_channel".equals(kind)?aim:(float)seconds;return new float[]{v,v,v,v};}
            if(op.equals("spline8_chain")){
                var curve=args[1].evaluate(seconds,aim,objects);
                return curve[0]>=constants[8][0]?spline(curve,true):args[0].evaluate(seconds,aim,objects).clone();
            }
            if(op.equals("spline4")||op.equals("spline8"))return spline(arg.evaluate(seconds,aim,objects),op.equals("spline8"));
            float[] out=new float[4];
            if(args!=null){
                var a=args[0].evaluate(seconds,aim,objects);var b=args[1].evaluate(seconds,aim,objects);var c=args.length==3?args[2].evaluate(seconds,aim,objects):null;
                if(op.equals("dot")){float v=(a[0]*b[0]+a[2]*b[2])+(a[1]*b[1]+a[3]*b[3]);java.util.Arrays.fill(out,v);return out;}
                for(int i=0;i<4;i++)out[i]=switch(op){case "not_less_than"->!(a[i]<b[i])?1f:0f;case "multiply"->a[i]*b[i];case "divide"->a[i]/b[i];case "min"->Math.min(a[i],b[i]);case "max"->Math.max(a[i],b[i]);case "subtract"->a[i]-b[i];case "add"->a[i]+b[i];case "cubic"->((b[0]*a[i]+b[1])*a[i]+b[2])*a[i]+b[3];case "lerp"->b[i]+(a[i]-b[i])*c[i];case "mad"->a[i]*b[i]+c[i];case "merge"->i<count?a[i]:b[i-count];default->throw new IllegalArgumentException(op);};
            }else{
                var a=arg.evaluate(seconds,aim,objects);
                if(op.equals("gradient8")){
                    // Current C2ED10: the fourth interval joins the second
                    // knot bank. Degenerate intervals are inclusive steps.
                    float[][] weights=new float[2][4];
                    for(int bank=0;bank<2;bank++)for(int j=0;j<4;j++){
                        float start=constants[9+bank][j];
                        float end=j<3?constants[9+bank][j+1]:bank==0?constants[10][0]:1f;
                        float span=end-start,offset=a[j]-start;
                        weights[bank][j]=Math.abs(span)>1e-4f?Math.clamp(offset/span,0f,1f):offset>=0?1f:0f;
                    }
                    float[] products=new float[4];
                    for(int i=0;i<4;i++){
                        for(int j=0;j<4;j++)products[j]=constants[1+i][j]*weights[0][j]+constants[5+i][j]*weights[1][j];
                        out[i]=constants[0][i]+((products[0]+products[2])+(products[1]+products[3]));
                    }
                    return out;
                }else if(op.equals("gradient4")){
                        float[] weights=new float[4];
                        for(int i=0;i<4;i++){float start=constants[5][i],end=i<3?constants[5][i+1]:1;weights[i]=end==start?(a[i]>=start?1:0):Math.clamp((a[i]-start)/(end-start),0f,1f);}
                        for(int i=0;i<4;i++){out[i]=constants[0][i];for(int j=0;j<4;j++)out[i]+=constants[i+1][j]*weights[j];}
                    return out;
                }else if(op.equals("wander"))java.util.Arrays.fill(out,wander(a[0]));
                else if(op.equals("jitter"))java.util.Arrays.fill(out,jitter(a[0]));
                else if(op.equals("indexed_random")){float x=(float)Math.floor(a[0]);float a0=x*(float)(1/1.043501),a1=x*(float)(1/.794471),a2=x*(float)(1/.113777),a3=x*(float)(1/.015101);float r=(a0+a2)+(a1+a3);r-=(float)Math.floor(r);r=r*r*251f;java.util.Arrays.fill(out,r-(float)Math.floor(r));}
                else if(op.equals("sincos_rotations"))for(int i=0;i<4;i++){float x=a[i/2]+(i%2==1?.25f:0);x-=(float)Math.rint(x);float v=(Math.abs(x)*-16f+8f)*x;out[i]=(Math.abs(v)*.225f+.775f)*v;}
                else for(int i=0;i<4;i++)out[i]=switch(op){case "floor"->(float)Math.floor(a[i]);case "fract"->(float)(a[i]-Math.floor(a[i]));case "swizzle"->a[components[i]];case "negate"->-a[i];case "cos_rotations","sin_rotations"->{double v=wave(a[i]+(op.equals("cos_rotations")?.25:0));yield (float)(v*(.225*Math.abs(v)+.775));}default->Math.clamp(a[i],0f,1f);};
            }
            return out;
        }
        private float[] spline(float[] a,boolean eight){
            int bank=eight&&a[0]>=constants[9][0]?4:0;
            float[] knots=constants[eight?(bank==4?9:8):4];int bits=0;
            for(int i=0;i<4;i++)if((a[i]>=knots[i])!=(i<3&&a[i+1]>=knots[i+1])){
                float x=a[i];float polynomial=(constants[bank][i]*x+constants[bank+1][i])*(x*x)+(constants[bank+2][i]*x+constants[bank+3][i]);
                bits^=Float.floatToRawIntBits(polynomial);
            }
            float[] out=new float[4];java.util.Arrays.fill(out,Float.intBitsToFloat(bits));return out;
        }
    }
    private static double wave(double v){v-=Math.floor(v+.5);return v*(8-16*Math.abs(v));}
    static float jitter(float x){
        float[] frequencies={4.67f,2.99f,1.08f,1.35f},phases={.52f,.37f,.16f,.79f},terms=new float[4];
        for(int i=0;i<4;i++){float v=x*frequencies[i]+phases[i];v-=(float)Math.rint(v);terms[i]=(Math.abs(v)*-16f+8f)*(v*.25f);}
        float v=(terms[0]+terms[2])+(terms[1]+terms[3])+.5f;
        return (-2f*v+3f)*(v*v);
    }
    static float wander(double t){
        return (float)(.5+wave(t*4.08+.92)*wave(t*1.83+.12)*.02
            +wave(t*1.02+.33)*wave(t*3.09+.37)*.02
            +wave(t*(3/5.37)+.26)*wave(t*.39+.16)*.28
            +wave(t*(3/9.67)+.54)*wave(t*.87+.79)*.28);
    }
    private NativeMaterialTime(){}
}
