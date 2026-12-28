package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.nio.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;

/** Geometry1, layout 12. Prepare exactly the primary indexed triangle part
 * requested by the beam definition. No dependency on another effect's state. */
final class NativeOverloadField {
    OverloadWork[] secondary;
    private static final class Stream {
        String resource;
        int size;
        ByteBuffer read(ResourceManager manager,int expected){
            if(size!=expected)throw new IllegalArgumentException("Invalid field stream size");
            try(var input=manager.open(ResourceLocation.parse(resource))){
                byte[] data=new byte[size];
                if(input.readNBytes(data,0,size)!=size)
                    throw new IllegalArgumentException("Invalid field stream "+resource);
                return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            }catch(IOException ex){throw new IllegalArgumentException(resource,ex);}
        }
    }
    Stream vertex,index;
    float[] scale,translation,uv;
    NativeMuzzleFlash.Texture[] textures;
    private transient float[][] normals;
    NativePerkParticles.Layer prepare(ResourceManager manager){
        if(scale.length!=4||translation.length!=4||uv.length!=4||textures.length!=3)
            throw new IllegalArgumentException("Invalid field bindings");
        var layer=new NativePerkParticles.Layer();
        var verts=vertex.read(manager,35776);
        var indices=index.read(manager,11520);
        layer.vertices=new float[verts.remaining()/32][5];
        normals=new float[layer.vertices.length][3];
        for(int i=0;i<layer.vertices.length;i++){
            var v=layer.vertices[i];
            v[0]=verts.getFloat()*scale[0]+translation[0];
            v[2]=-(verts.getFloat()*scale[1]+translation[1]);
            v[1]=verts.getFloat()*scale[2]+translation[2];
            v[3]=verts.getFloat()*uv[0]+uv[2];v[4]=verts.getFloat()*uv[1]+uv[3];
            var n=normals[i];n[0]=verts.getFloat();n[2]=-verts.getFloat();n[1]=verts.getFloat();
        }
        layer.indices=new int[indices.remaining()/2];
        for(int i=0;i<layer.indices.length;i++)layer.indices[i]=Short.toUnsignedInt(indices.getShort());
        layer.samplers=new NativeMipTexture.Sampler[textures.length];
        for(int i=0;i<textures.length;i++){
            layer.samplers[i]=NativeMuzzleFlash.sourceSampler(textures[i]);
        }
        if(secondary!=null)for(var work:secondary){
            work.prepare(manager);
        }
        return layer;
    }
    // Pixel 80C33666 derives facing and distance from the view vector.
    // Interpolate those two terms across the MC position/UV/color stream.
    void emit(NativePerkParticles.Layer layer,PoseStack pose,VertexConsumer out,Vec3 eye,float radius,float[] values){
        var matrix=pose.last().pose();
        
        for(int i=0;i<layer.vertices.length;i++){
            var v=layer.vertices[i];var n=normals[i];
            float x=v[0]*radius,y=v[1]*radius,z=v[2]*radius;
            double dx=eye.x-x,dy=eye.y-y,dz=eye.z-z;
            double len2=dx*dx+dy*dy+dz*dz,dot=dx*n[0]+dy*n[1]+dz*n[2];
            float facing=(float)Math.min(1,5.319148*dot*dot/Math.max(1e-10,len2));
            float distance=(float)Math.clamp(Math.sqrt(len2)*.363636-.090909,0,1);
            int k=i*2;
            values[k]=facing;values[k+1]=distance;
        }
        for(int i:layer.indices){
            int k=i*2;var v=layer.vertices[i];
            out.addVertex(matrix,v[0]*radius,v[1]*radius,v[2]*radius).setUv(v[3],v[4]).setColor(values[k],values[k+1],1f,1f);
        }
    }
}
