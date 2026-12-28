package com.atlanticpho.destiny2mod.resource.manager;

import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** Numeric fields of static client assets. No per-number boxing or persistent parse cache. */
public final class ResourceNumbers {
    private ResourceNumbers() {}
    private static final double[] TEN = {1,1e1,1e2,1e3,1e4,1e5,1e6,1e7,1e8,1e9,1e10,
            1e11,1e12,1e13,1e14,1e15,1e16,1e17,1e18,1e19,1e20,1e21,1e22};

    /** Match Float.parseFloat for native tracks, (float)Double.parseDouble for Gson fields.
     * The first 15 significant digits and the power of ten are exactly representable.
     * For a discarded tail the relative error is below 1e-14 (under 91 double ulps).
     * Only return a fast result if both ends of the enclosing interval round identically.
     * Keep JDK parsing for midpoint cases, unusual syntax and extreme scales. */
    public static float decimal(String text, boolean viaDouble) {
        return decimalSlice(text,viaDouble);
    }
    static float decimalSlice(CharSequence text, boolean viaDouble) {
        int n=text.length(), i=0;
        boolean negative=n!=0 && text.charAt(0)=='-';
        if(negative)i++;
        long mantissa=0;
        int scale=0;
        boolean dot=false, digits=false, truncated=false;
        while(i<n){
            char c=text.charAt(i++);
            if(c=='.' && !dot){dot=true;continue;}
            if(c=='e'||c=='E'){
                boolean minus=i<n&&text.charAt(i)=='-';
                if(minus||i<n&&text.charAt(i)=='+')i++;
                if(i==n)return standard(text,viaDouble);
                int exponent=0;
                while(i<n){
                    int digit=text.charAt(i++)-'0';
                    if(digit<0||digit>9||exponent>100)return standard(text,viaDouble);
                    exponent=exponent*10+digit;
                }
                scale+=minus?exponent:-exponent;
                break;
            }
            if(c<'0'||c>'9')return standard(text,viaDouble);
            digits=true;
            if(dot)scale++;
            if(mantissa<100_000_000_000_000L)mantissa=mantissa*10+(c-'0');
            else{scale--;truncated=true;}
        }
        if(!digits || scale<=-TEN.length || scale>=TEN.length)return standard(text,viaDouble);
        double v=scale==0?mantissa:scale>0?mantissa/TEN[scale]:mantissa*TEN[-scale];
        if(truncated || (!viaDouble && scale!=0 && mantissa!=0)){
            double radius=Math.ulp(v)*(truncated?128:1);
            if((float)(v-radius)!=(float)(v+radius))return standard(text,viaDouble);
        }
        return (float)(negative?-v:v);
    }
    private static float standard(CharSequence token,boolean viaDouble){
        String text=token.toString();
        return viaDouble?(float)Double.parseDouble(text):Float.parseFloat(text);
    }
    public static float next(JsonReader in)throws IOException {
        return decimal(in.nextString(),true);
    }
    // Reuse only the bounded numeric row, never the returned data or reader.
    // Long arrays can grow locally but cannot enlarge a worker's scratch.
    private static final ThreadLocal<float[]> FLOAT_ROW=ThreadLocal.withInitial(()->new float[32]);
    private static final ThreadLocal<int[]> INT_ROW=ThreadLocal.withInitial(()->new int[8]);
    public static float[] floats(JsonReader in,boolean viaDouble)throws IOException {
        in.beginArray();
        float[] row=FLOAT_ROW.get(), data=row;
        int n=0;
        while(in.hasNext()){
            if(n==data.length)data=Arrays.copyOf(data,n*2);
            data[n++]=in instanceof GeometryReader geometry?geometry.nextFloat(viaDouble):decimal(in.nextString(),viaDouble);
        }
        in.endArray();
        return data!=row && n==data.length?data:Arrays.copyOf(data,n);
    }
    public static int[] ints(JsonReader in)throws IOException {
        in.beginArray();
        int[] row=INT_ROW.get(),data=row;
        int n=0;
        while(in.hasNext()){
            if(n==data.length)data=Arrays.copyOf(data,n*2);
            data[n++]=in.nextInt();
        }
        in.endArray();
        return data!=row && n==data.length?data:Arrays.copyOf(data,n);
    }
    public static GsonBuilder arrays(GsonBuilder builder){
        return builder.registerTypeAdapter(float[].class,new TypeAdapter<float[]>(){
            public float[] read(JsonReader in)throws IOException{return floats(in,true);}
            public void write(JsonWriter out,float[] values)throws IOException{
                out.beginArray();for(float v:values)out.value(v);out.endArray();
            }
        }.nullSafe()).registerTypeAdapter(int[].class,new TypeAdapter<int[]>(){
            public int[] read(JsonReader in)throws IOException{return ints(in);}
            public void write(JsonWriter out,int[] values)throws IOException{
                out.beginArray();for(int v:values)out.value(v);out.endArray();
            }
        }.nullSafe());
    }

    /** Only for the numeric vectors and corner indices in the geometry reader. */
    public static GsonBuilder vectors(GsonBuilder builder){
        return builder.registerTypeAdapter(new TypeToken<List<Float>>(){}.getType(),new TypeAdapter<List<Float>>(){
            public List<Float> read(JsonReader in)throws IOException{return FloatArrayList.wrap(floats(in,true));}
            public void write(JsonWriter out,List<Float> values)throws IOException{
                out.beginArray();for(Float v:values)out.value(v);out.endArray();
            }
        }.nullSafe()).registerTypeAdapter(new TypeToken<List<Integer>>(){}.getType(),new TypeAdapter<List<Integer>>(){
            public List<Integer> read(JsonReader in)throws IOException{return IntArrayList.wrap(ints(in));}
            public void write(JsonWriter out,List<Integer> values)throws IOException{
                out.beginArray();for(Integer v:values)out.value(v);out.endArray();
            }
        }.nullSafe());
    }
}
