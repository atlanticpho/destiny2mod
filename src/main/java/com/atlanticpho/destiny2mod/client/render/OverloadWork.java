package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;

/** 80C37C3E work indices are stable within this source sequence. The material
 * inputs and CPU tracks come from the same generation as the geometry1 model. */
final class OverloadWork {
    int work;
    String particle,cpu,material;
    float delay,lifetime;
    NativeMuzzleFlash.Texture[] textures;
    Track[] variants;
    transient NativePerkParticles.Layer layer;
    static final class Track {
        float life,count;
        float[][] frames;
        float at(float t,int lane){
            float x=Math.clamp(t,0,1)*(frames.length-1);
            int i=Math.min((int)x,frames.length-2);
            return frames[i][lane]+(frames[i+1][lane]-frames[i][lane])*(x-i);
        }
    }
    void prepare(ResourceManager manager){
        int expected=switch(work){case 1,3,4,5->2;case 6->1;case 14->0;default->throw new IllegalArgumentException("Invalid overload work "+work);};
        if(!Float.isFinite(delay)||delay<0||textures.length!=expected||variants.length!=(expected==2?8:0))
            throw new IllegalArgumentException("Invalid emitter "+particle);
        if(expected<2&&(!Float.isFinite(lifetime)||lifetime<=0))throw new IllegalArgumentException("Missing lifetime");
        for(var track:variants){
            if(!(track.life>0&&track.life<=1&&track.count>=0&&track.count<=2)||track.frames.length<2)
                throw new IllegalArgumentException("Invalid CPU track "+cpu);
            for(float[] f:track.frames){
                if(f.length!=12)throw new IllegalArgumentException("Invalid particle layout");
                for(float v:f)if(!Float.isFinite(v))throw new IllegalArgumentException("Invalid particle input");
            }
        }
        layer=new NativePerkParticles.Layer();
        layer.samplers=new NativeMipTexture.Sampler[expected];
        for(int i=0;i<expected;i++){
            layer.samplers[i]=NativeMuzzleFlash.sourceSampler(textures[i]);
        }
    }
    private static float random(int seed){
        seed^=seed>>>16;seed*=0x7feb352d;seed^=seed>>>15;seed*=0x846ca68b;
        return ((seed^(seed>>>16))>>>8)*0x1p-24f;
    }
    private static void quad(PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer v,float half,float r,float g,float b,float alpha){
        var m=pose.last().pose();
        v.addVertex(m,-half,-half,0).setUv(0,1).setColor(r,g,b,alpha);
        v.addVertex(m, half,-half,0).setUv(1,1).setColor(r,g,b,alpha);
        v.addVertex(m, half, half,0).setUv(1,0).setColor(r,g,b,alpha);
        v.addVertex(m,-half, half,0).setUv(0,0).setColor(r,g,b,alpha);
    }
    static float quota(float distance,float channel){
        return (200-175*Math.clamp(.04f*distance-.2f,0,1))*(.25f+.75f*Math.clamp(channel,0,1));
    }
    // GPU 80C3364F writes 3 to row 3.x. 80C33653 increments normalized age
    // by dt / row 3.x. 80C33655 scales the billboards by random size and age.
    // MC substitutes a deterministic ballistic path for depth collisions.
    private int sparks(PoseStack pose,MultiBufferSource.BufferSource buffers,int seed,float age,Vec3 eye,boolean local){
        if(age>=lifetime)return 0;
        float t=age/lifetime;
        int n=(int)(quota((float)eye.length(),local?1:0)+random(seed));
        var type=NativePerkParticles.overloadType(layer,26,null,t,0);
        if(type==null)return 0;
        var vertices=buffers.getBuffer(type);
        var rot=Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        float sizeFactor=.001f+.999f*Math.clamp((.171669f*t+.534213f)*t*t-1.705882f*t+1,0,1);
        float mix=Math.clamp((1.956522f-.478261f*t)*t*t-2.478261f*t+1,0,1);
        for(int i=0;i<n;i++){
            int key=seed+11*i;
            float y=2*random(key+1)-1,angle=6.2831853f*random(key+2);
            double radial=Math.sqrt(1-y*y),travel=(6+34*random(key+3))*(-Math.expm1(-6*age))/6;
            float a=random(key+4),b=random(key+5);
            float size=(.002f+.018f*Math.clamp((1.473685f-.236842f*a)*a*a+1-2.236842f*a,0,1))*(2-t)*sizeFactor;
            float r=.091502f-.059768f*b,g=.050809f+.075156f*b,blue=.023520f+.40565f*b;
            float lo=Math.clamp(2*a,0,1),hi=Math.clamp(2*a-1,0,1);
            pose.pushPose();
            try{pose.translate(radial*Math.cos(angle)*travel,y*travel-2*age*age,radial*Math.sin(angle)*travel);
            pose.mulPose(rot);
            quad(pose,vertices,size,r+mix*(.050983f+.135636f*lo+.81338f*hi-r),
                g+mix*(.271313f+.299085f*lo+.184174f*hi-g),blue+mix*(.689489f+.310511f*lo-.447183f*hi-blue),1-t);
            }finally{pose.popPose();}
        }
        buffers.endBatch(type);return n;
    }
    int emit(PoseStack pose,MultiBufferSource.BufferSource buffers,int seed,float age,Vec3 eye,boolean local){
        age-=delay;
        if(age<0)return 0;
        // 80C31FF6 writes zero in all four lanes. No framebuffer work.
        if(work==14)return 0;
        seed+=work*1009;
        if(work==6)return sparks(pose,buffers,seed,age,eye,local);
        int count=(int)(variants[seed&7].count+random(seed)),drawn=0;
        for(int i=0;i<count;i++){
            Track track=variants[(seed+i)&7];
            if(age>=track.life)continue;
            float t=age/track.life;
            var type=NativePerkParticles.overloadType(layer,20+work,track,t,age);
            if(type==null)continue;
            pose.pushPose();
            try{
                pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
                if(work==4)pose.mulPose(Axis.ZP.rotation(6.2831853f*track.at(t,6)));
                // 80C33649 multiplies +/-1 corners by v4.y and rotates by v5.x*tau + v2.w.
                if(work==5)pose.mulPose(Axis.ZP.rotation(6.282f*track.at(t,10)+track.at(t,11)));
                quad(pose,buffers.getBuffer(type),track.at(t,0)*(work==5?1f:.5f),track.at(t,1),track.at(t,2),track.at(t,3),1);
            }finally{pose.popPose();}
            buffers.endBatch(type);drawn++;
        }
        return drawn;
    }
}
