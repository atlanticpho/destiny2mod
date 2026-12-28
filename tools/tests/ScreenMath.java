package com.atlanticpho.destiny2mod.client.render;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import com.google.gson.JsonParser;
import java.nio.file.*;
import java.util.Random;
import static com.atlanticpho.destiny2mod.client.render.NativeSolarAd9eScreen.ScreenRecord;

public final class ScreenMath {
    static void equal(float expected, float actual) {
        if (Float.floatToRawIntBits(expected)!=Float.floatToRawIntBits(actual))
            throw new AssertionError(expected+" vs "+actual);
    }
    static Object field(Object value,String key)throws Exception {
        var f=value.getClass().getDeclaredField(key); f.setAccessible(true); return f.get(value);
    }
    public static void main(String[] args)throws Exception {
        var random=new Random(932135);
        for (int i=0;i<12000;i++) {
            var v=new Matrix4f().rotateXYZ(random.nextFloat(),random.nextFloat(),random.nextFloat())
                    .translate(random.nextFloat(),random.nextFloat(),random.nextFloat());
            var f=NativeSolarMcFrame.sourceView(v,new Matrix4f().perspective(1.1f,1.5f,.1f,100),1200,800);
            var a=new Vector4f(random.nextFloat(),random.nextFloat(),random.nextFloat(),1);
            float old=-new Matrix4f().set(f.sourceView()).transform(new Vector4f(a)).z;
            var m=f.viewMatrix();
            equal(old,-org.joml.Math.fma(m.m02(),a.x,org.joml.Math.fma(m.m12(),a.y,org.joml.Math.fma(m.m22(),a.z,m.m32()))));
            var p=new Matrix4f().set(f.sourceClipFromWorld()).transform(new Vector4f(a));
            var q=f.clipMatrix().transform(a);
            equal(p.x,q.x);equal(p.y,q.y);equal(p.z,q.z);equal(p.w,q.w);
            var inv=f.sourceInverseView();equal(inv[8],f.inverseViewMatrix().m20());equal(inv[9],f.inverseViewMatrix().m21());equal(inv[10],f.inverseViewMatrix().m22());
        }
        for(int i=0;i<5000;i++){
            int n=1+random.nextInt(50);
            var a=new ScreenRecord[n];var b=new ScreenRecord[n+17];
            for(int j=0;j<n;j++){
                int h=random.nextInt(12);
                var v=a[j]=new ScreenRecord(h,h,random.nextFloat(),random.nextBoolean(),random.nextInt(4),random.nextInt(5),random.nextFloat());
                b[j]=new ScreenRecord(h,h,v.age,v.parameterModeNonzero,v.category,v.priority,v.weight);
            }
            int count=NativeSolarAd9eScreen.aggregate(a,n);
            if(count!=NativeSolarAd9eScreen.aggregate(b,n))throw new AssertionError();
            for(int j=0;j<count;j++){
                if(a[j].originalHandle!=b[j].originalHandle)throw new AssertionError();
                equal(a[j].weight,b[j].weight);
            }
        }
        int tables=0,rasters=0;
        try(var fs=Files.walk(Path.of(args[0],"destiny2mod/native_skills/solar_full"))) {
            for(Path file:fs.filter(p->p.getFileName().toString().equalsIgnoreCase("renderstates.json")).toList()){
                var doc=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                var states=new NativeSolarGlRenderStates.Prepared(doc);
                for(var b:(Object[])field(states,"blends"))if(((Object[])field(b,"targets")).length!=8)throw new AssertionError();
                for(var d:(Object[])field(states,"depths"))if(d==null)throw new AssertionError();
                for(var entry:doc.getAsJsonArray("raster_states")){
                    var row=entry.getAsJsonObject();
                    var r=((Object[][])field(states,"rasters"))[row.get("raster_index").getAsInt()][row.get("depth_bias_index").getAsInt()];
                    var raw=row.getAsJsonObject("descriptor");
                    if(!field(r,"units").equals(raw.get("depth_bias").getAsInt()))throw new AssertionError();
                    equal((float)field(r,"clampValue"),Float.intBitsToFloat(raw.get("depth_bias_clamp_bits").getAsInt()));
                    equal((float)field(r,"factor"),Float.intBitsToFloat(raw.get("slope_scaled_depth_bias_bits").getAsInt()));
                    rasters++;
                }
                tables++;
            }
        }
        if(tables==0)throw new AssertionError();
        System.out.println("PASS 12000 camera comparisons, 5000 aggregate prefix pairs, "+tables+" tables, "+rasters+" raster rows. No GL.");
    }
}
