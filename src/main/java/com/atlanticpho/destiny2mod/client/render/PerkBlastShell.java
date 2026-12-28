package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Geometry-1 expansion, with the source layout 12 mesh in the installed pack.
 * Prepared once per reload. No per-birth vertex arrays or file access. */
final class PerkBlastShell {
    String vertexBuffer,indexBuffer,palette;
    float[] positionScale,uvTransform,turns;
    float seconds;
    private transient float[] angle;

    private static ByteBuffer read(ResourceManager resources,String path)throws IOException{
        try(var stream=resources.open(ResourceLocation.parse(path))){
            return ByteBuffer.wrap(stream.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
        }
    }

    void prepare(ResourceManager resources,NativePerkParticles.Layer layer,
                 Map<ResourceLocation,BlockTexture> blocks){
        if(!(seconds>0)||!Float.isFinite(seconds)||turns.length!=8||positionScale.length!=4||uvTransform.length!=4)
            throw new IllegalArgumentException("Invalid mesh explosion inputs");
        angle=new float[turns.length];
        for(int i=0;i<turns.length;i++){
            angle[i]=6.282f*turns[i];
        }
        try{
            var vb=read(resources,vertexBuffer);
            layer.vertices=new float[vb.remaining()/32][5];
            for(var vertex:layer.vertices){
                for(int i=0;i<3;i++)vertex[i]=vb.getFloat()*positionScale[i];
                for(int i=0;i<2;i++)vertex[3+i]=vb.getFloat()*uvTransform[i]+uvTransform[i+2];
                vb.position(vb.position()+12);
            }
            var ib=read(resources,indexBuffer);
            layer.indices=new int[ib.remaining()/2];
            for(int i=0;i<layer.indices.length;i++)layer.indices[i]=ib.getShort()&65535;
            layer.prepareTextures(resources,blocks);
            var key=ResourceLocation.parse(palette);
            var table=blocks.get(key);
            if(table==null){
                try(var stream=resources.open(key)){
                    table=BlockTexture.bc1ColorLevel(256,64,BlockTexture.payload(stream,BlockTexture.blocks(256)*BlockTexture.blocks(64)*8));
                }
                blocks.put(key,table);
            }
            layer.samplers=new NativeMipTexture.Sampler[]{layer.samplers[0],
                NativeMipTexture.colorTable(key,table),layer.samplers[1]};
        }catch(IOException e){throw new UncheckedIOException(e);}
    }

    private static float cubic(float t,float a,float b,float c,float d){
        return Math.clamp((a*t+b)*t*t+c*t+d,0f,1f);
    }

    // 80A5C463, stage 4. The two continuous UV transforms have independent scales.
    static void sample(float t,float[] result){
        result[0]=6+2*t;
        result[1]=cubic(t,-.209302f,-.581395f,1.790698f,0);
        result[2]=cubic(t,.479272f,-1.445939f,1.966667f,0);
        result[3]=.9f*cubic(t,-.717949f,1.717949f,0,0);
        result[4]=-.5f*cubic(t,-1.928571f,2.857143f,.071429f,0);
        result[5]=t<.2333330065f?cubic(t,-5.322784f,1.688048f,.081633f,.953333f)
                :cubic(t,-1.710686f,5.470378f,-5.839468f,2.08311f);
        result[6]=1+74*cubic(t,1.651316f,-2.302632f,-.348684f,1);
        float mix=cubic(t,2,-3,0,1);
        result[7]=.08022f+.036751f*mix;
        result[8]=.283149f+.250127f*mix;
    }

    boolean draw(NativePerkParticles.Layer layer,PoseStack pose,MultiBufferSource.BufferSource buffers,
                 RenderType type,ShaderInstance shader,float age,int seed,double distance,float[] result){
        float t=age/seconds;
        float visibility=(float)Math.clamp(Math.min(distance*.333332986-1,5-distance*.05),0,1);
        if(t>.999f||visibility<=0)return false;
        sample(t,result);
        if(result[4]+result[5]<1e-6f)return false;
        shader.safeGetUniform("CageScroll").set(result[0],.5f,0f,result[1]);
        shader.safeGetUniform("CageMask").set(result[3],result[4],result[5],result[6]);
        shader.safeGetUniform("CageColor").set(result[7],result[8],1f);
        var sink=buffers.getBuffer(type);
        pose.pushPose();
        try{
            float size=.5f+3*result[2];
            pose.scale(size,.5f+3.06f*result[2],size);
            pose.mulPose(com.mojang.math.Axis.YP.rotation(angle[seed]));
            var matrix=pose.last().pose();
            for(int index:layer.indices){
                var p=layer.vertices[index];
                sink.addVertex(matrix,p[1],p[2],-p[0]).setUv(p[3],p[4]).setColor(1f,1f,1f,visibility);
            }
        }finally{pose.popPose();}
        buffers.endBatch(type);
        return true;
    }
}
