package com.atlanticpho.destiny2mod.client.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Coordinate invariance against the production raster boundary. No game,
 * GL context, native particle formula replacement or appearance assertion. */
public final class NativeParticleDrawSpaceChecks {
    static int checks;
    static void near(float actual,float expected,float tolerance){
        if(!Float.isFinite(actual)||Math.abs(actual-expected)>tolerance)
            throw new AssertionError(actual+" != "+expected+" tolerance="+tolerance);
        checks++;
    }
    static void vector(Vector4f a,Vector4f b,float tolerance){
        for(int i=0;i<4;i++)near(a.get(i),b.get(i),tolerance);
    }
    public static void main(String[] args){
        Random random=new Random(651017);
        for(int trial=0;trial<256;trial++){
            float scale=new float[]{.75f,1f,2f}[trial%3];
            float[] offset={random.nextFloat()*16-8,random.nextFloat()*16-8,random.nextFloat()*4-2};
            float[] shift={offset[0]/scale,offset[1]/scale,offset[2]/scale};
            var eye=new Vector3f(.2f,-3.6f,1.62f);
            var view=new Matrix4f().lookAt(eye,new Vector3f(.1f,1,.5f),new Vector3f(0,0,1));
            var clip=new Matrix4f().perspective(1.2f,16f/9f,.05f,1000f,true).mul(view);
            var rigid=new Matrix4f().translation(.4f,1.2f,.3f).rotateXYZ(.2f,-.3f,.1f);
            Map<String,float[]> local=new HashMap<>();
            local.put("2:2:vec4",new float[]{eye.x,eye.y,eye.z,1});
            local.put("2:8:mat4",view.get(new float[16]));
            local.put("2:12:mat4",new Matrix4f(view).invert().get(new float[16]));
            local.put("2:20:mat4",clip.get(new float[16]));
            local.put("2:32:mat4",new Matrix4f(clip).invert().get(new float[16]));
            local.put("8:0:mat4",rigid.get(new float[16]));
            float[] clock={7.25f,0,0,0};local.put("1:0:float",clock);
            Map<String,float[]> before=new HashMap<>();local.forEach((key,value)->before.put(key,value.clone()));
            var world=NativeSolarMcFrameBindings.worldRasterScalars(local,shift,NativeSolarMcFrameBindings.worldCamera(local,shift));
            if(world.get("1:0:float")!=clock)throw new AssertionError("Clock ownership changed");
            for(var e:before.entrySet())for(int lane=0;lane<e.getValue().length;lane++)
                near(local.get(e.getKey())[lane],e.getValue()[lane],0);
            for(int i=0;i<8;i++){
                var point=new Vector4f(random.nextFloat()*2-1,random.nextFloat()*2-1,random.nextFloat()*2,1);
                var original=rigid.transform(new Vector4f(point));
                var moved=new Matrix4f().set(world.get("8:0:mat4")).transform(new Vector4f(point));
                vector(new Matrix4f().set(world.get("2:20:mat4")).transform(new Vector4f(moved)),
                        clip.transform(new Vector4f(original)),.00002f);
                vector(new Matrix4f().set(world.get("2:8:mat4")).transform(new Vector4f(moved)),
                        view.transform(new Vector4f(original)),.00002f);
                for(int axis=0;axis<3;axis++){
                    near(world.get("2:2:vec4")[axis]-moved.get(axis),eye.get(axis)-original.get(axis),.000002f);
                    // One physical point in the producer basis, independently
                    // obtained from the local-to-common affine relationship.
                    float physical=original.get(axis)*scale+offset[axis];
                    near(moved.get(axis)*scale,physical,.000004f);
                    float commonEye=eye.get(axis)*scale+offset[axis];
                    for(int cascade=0;cascade<4;cascade++){
                        double step=Math.scalb(1.,cascade);
                        double producer=(physical-Math.floor(commonEye/step)*step)/step;
                        double consumer=(moved.get(axis)-Math.floor((commonEye/scale)/(step/scale))*(step/scale))/(step/scale);
                        near((float)consumer,(float)producer,.000004f);
                    }
                }
            }
            var inverse=new Matrix4f().set(world.get("2:12:mat4"));
            vector(inverse.transform(new Vector4f(0,0,0,1)),new Vector4f(world.get("2:2:vec4")),.00001f);
        }
        System.out.println("PASS NativeParticleDrawSpaceChecks: "+checks+" coordinate, clip, camera-relative, ownership and cascade checks; no visual acceptance");
    }
}
