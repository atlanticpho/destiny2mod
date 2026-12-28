package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import java.lang.management.ManagementFactory;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Reference traversal stays in tests. This is a CPU microbenchmark, not a frame time. */
public final class SkinPaletteParityChecks {
    static final int COUNT=48;
    static final class Bone extends BedrockPart {
        Bone(String name,Bone parent){super(name);this.parent=parent;}
    }
    static final Bone[] bones=new Bone[COUNT];
    static final Map<String,Bone> rig=new HashMap<>();
    static SourceMeshSkinning skin;
    static SourceMeshSkinning.Definition definition;
    static volatile float[] result;
    static Matrix4f global(String name){
        var path=new ArrayDeque<BedrockPart>();
        var seen=new HashSet<BedrockPart>();
        for(BedrockPart p=rig.get(name);p!=null;p=p.getParent()){
            if(!seen.add(p))throw new AssertionError();
            path.push(p);
        }
        var stack=new PoseStack();
        while(!path.isEmpty())path.pop().translateAndRotateAndScale(stack);
        return new Matrix4f(stack.last().pose());
    }
    static float[] reference(){
        Matrix4f inverse=global("3").invert();
        var positions=new Matrix4f[COUNT];
        var normals=new Matrix3f[COUNT];
        for(int i=0;i<COUNT;i++){
            positions[i]=new Matrix4f(inverse).mul(global(definition.bones.get(i))).mul(definition.inverseBind[i]);
            normals[i]=new Matrix3f(positions[i]).invert().transpose();
        }
        float[] output=new float[COUNT*32];
        for(int i=0;i<COUNT;i++){
            positions[i].get(output,i*32);
            new Matrix4f().set(normals[i]).get(output,i*32+16);
        }
        return output;
    }
    static void measure(boolean prior,int iterations){
        var mx=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
        long id=Thread.currentThread().threadId();
        long bytes=mx.getThreadAllocatedBytes(id);
        long before=System.nanoTime();
        for(int i=0;i<iterations;i++){
            bones[1].zRot=i*.0003f;
            result=prior?reference():skin.captureGpuPalette();
        }
        long elapsed=System.nanoTime()-before;
        long allocated=mx.getThreadAllocatedBytes(id)-bytes;
        if(iterations>=5000)System.out.printf(Locale.ROOT,"%s %.2f us/sample, %d B/sample%n",
            prior?"reference":"shared",elapsed/1000.0/iterations,allocated/iterations);
    }
    public static void main(String[] args){
        var source=new PolyMeshItem.Skinning();
        source.schema=1;source.space="json_model_pixels";source.bind_axes="flat_object_bind_axes";
        source.bones=new ArrayList<>();source.inverse_bind=new ArrayList<>();
        for(int i=0;i<COUNT;i++){
            var name=Integer.toString(i);
            var b=bones[i]=new Bone(name,i==0?null:bones[(i-1)/2]);
            b.setPos(i*.13f,-i*.05f,i*.11f);
            b.xRot=.012f*i;b.zRot=.004f*i;
            b.xScale=i==7?-1.2f:1.02f;b.yScale=.97f;
            rig.put(name,b);source.bones.add(name);
            source.inverse_bind.add(List.of(1f,0f,0f,0f,0f,1f,0f,0f,0f,0f,1f,0f,.1f*i,-.3f*i,0f,1f));
        }
        source.weights=List.of(List.of(List.of(1f,1f)));
        definition=new SourceMeshSkinning.Definition(source,1,List.of(0));
        skin=new SourceMeshSkinning(definition);
        skin.bind("3",rig::get);
        for(int i=0;i<256;i++){
            bones[i%COUNT].yRot=.005f*i;
            int mismatch=Arrays.mismatch(reference(),skin.captureGpuPalette());
            if(mismatch!=-1)throw new AssertionError(i+" index "+mismatch);
        }
        System.out.println("PASS 256 samples, 48 bones, bitwise position and normal parity");
        for(int rounds:new int[]{2000,5000,5000,5000}){measure(true,rounds);measure(false,rounds);}
    }
}
