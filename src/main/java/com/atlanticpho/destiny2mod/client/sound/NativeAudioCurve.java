package com.atlanticpho.destiny2mod.client.sound;

import com.google.gson.JsonObject;

/** Current 245048 Wwise conversion table (Set / prepare / ConvertInternal).
 * Coefficients and float grouping come from the current executable, including
 * its signed linear-muting dB conversion. No game input is inferred here. */
public final class NativeAudioCurve {
    public final String parameter;
    public final int property,accumulation;
    private final int scaling;
    private final float[] x,y,magnitude,delta;
    private final int[] interpolation;

    public NativeAudioCurve(JsonObject source){
        parameter=source.get("parameter").getAsString();property=source.get("property").getAsInt();
        accumulation=source.get("accumulation").getAsInt();scaling=source.get("scaling").getAsInt();
        var points=source.getAsJsonArray("points");int count=points.size();
        x=new float[count];y=new float[count];interpolation=new int[count];magnitude=new float[count];delta=new float[count];
        for(int i=0;i<count;i++){
            var row=points.get(i).getAsJsonObject();x[i]=row.get("x").getAsFloat();y[i]=row.get("y").getAsFloat();
            interpolation[i]=row.get("interpolation").getAsInt();
        }
        prepareSegments();
    }
    /** A running voice owns its two endpoints. No temporary JSON schema. */
    public NativeAudioCurve(float from,float to,int curve){
        if(!Float.isFinite(from)||!Float.isFinite(to)||curve<0||curve>9)
            throw new IllegalArgumentException("Invalid audio transition");
        parameter="00000000";property=0;accumulation=1;scaling=0;
        x=new float[]{0,1};y=new float[]{from,to};interpolation=new int[]{curve,curve};
        magnitude=new float[1];delta=new float[1];
        prepareSegments();
    }
    private void prepareSegments(){
        for(int i=0;i<x.length-1;i++){
            float d=y[i+1]-y[i],m=1f/(x[i+1]-x[i]);
            switch(interpolation[i]){
                case 9 -> m=0;
                case 4 -> m=d*m;
                case 1,7 -> m=m*1.5707963705062866f;
                case 3,5 -> m=m*3.1415927410125732f;
                case 2 -> d=d*-.5f;
                case 6 -> d=d*.5f;
            }
            magnitude[i]=m;delta[i]=d;
        }
    }

    public float sample(float input){
        if(!Float.isFinite(input))throw new IllegalArgumentException("Nonfinite original audio input");
        float value;
        if(input<x[0])value=y[0];
        else if(input>=x[x.length-1])value=y[y.length-1];
        else{
            int i=0;while(i+1<x.length&&input>=x[i+1])i++;
            float t=(input-x[i])*magnitude[i],d=delta[i],a=y[i],b=y[i+1];
            value=switch(interpolation[i]){
                case 0 -> {float q=1f-t;float z=q*q;z=z*(q*d);yield b-z;}
                case 1 -> {
                    float q=.3647562265396118f-t*.11610551178455353f;
                    float z=.11610550433397293f-t*.036957528442144394f;
                    q=q*t;z=z*t;z=z*t;q=q-z;
                    z=.9867605566978455f-t*.3140956461429596f;
                    q=q+z;q=q*t;q=q*d;yield q+a;
                }
                case 2 -> {float z=(t-3f)*t;z=z*d;yield z+a;}
                case 3 -> {
                    float q=t>1.5707963705062866f?3.1415927410125732f-t:t;
                    float z=q*q,p=.004153162706643343f-z*.00009181827044812962f;
                    p=p*z;p=p-.0833241418004036f;p=p*z;p=p+.4999983012676239f;p=p*q;
                    if(t>1.5707963705062866f)p=1f-p;
                    p=p*d;yield p+a;
                }
                case 4 -> t+a;
                case 5 -> {
                    float z=t*t,p=z*.0004848339883610606f;
                    p=p-.0196138396859169f;p=p*z;p=p+.2476747922897339f;p=p*z;p=p+.0006967021618038416f;
                    p=Math.min(p,1f);p=p*d;yield p+a;
                }
                case 6 -> {float z=(t+1f)*t;z=z*d;yield z+a;}
                case 7 -> {
                    float z=t*t,p=.04148774966597557f-z*.0012712094467133284f;
                    p=p*z;p=p-.49991244077682495f;p=p*z;p=p+.9999933242797852f;p=p*d;yield b-p;
                }
                case 8 -> {float z=t*t,p=t*d;z=z*p;yield z+a;}
                case 9 -> a;
                default -> throw new IllegalStateException();
            };
        }
        return scaling==2?linearMutingDb(value):value;
    }

    /** Original signed gain domain: negative uses 1+x; positive uses 1-x.
     * This is deliberately not log10(1+x), nor a direct dB interpretation. */
    public static float linearMutingDb(float value){
        float sign=value<0?1f:-1f,v=Math.max(-1f,Math.min(value,1f));
        float linear=sign*v+1f;int bits=Float.floatToRawIntBits(linear);
        float mantissa=Float.intBitsToFloat((bits&0x7fffff)+0x3f800000);
        float cube=mantissa*mantissa;cube=cube*mantissa;cube=cube-1f;
        float denominator=mantissa+1f,q=denominator*denominator;denominator=q*denominator;
        cube=cube*1.1581186056137085f;cube=cube/denominator;cube=cube*20f;
        float exponent=(float)((bits>>>23)&255);exponent=exponent-127f;exponent=exponent*6.020600318908691f;
        return (cube+exponent)*sign;
    }
}
