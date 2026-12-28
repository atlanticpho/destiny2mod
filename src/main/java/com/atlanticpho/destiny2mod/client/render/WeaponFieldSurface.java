package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** MC field geometry. Reuse only the owning beam's explicitly declared mask.
 * Keep topology independent of the lifetime of GPU textures and entities. */
final class WeaponFieldSurface {
    private record Corner(float x,float y,float z,float u,float v){}
    private static final Corner[] QUADS=mesh();
    private static Corner[] mesh(){
        int width=32,height=16,n=0;
        Corner[] vertices=new Corner[width*height*4];
        for(int y=0;y<height;y++)for(int x=0;x<width;x++)for(int k=0;k<4;k++){
            float u=(float)(x+(k==1||k==2?1:0))/width,v=(float)(y+(k>1?1:0))/height;
            double lat=Math.PI*v,lon=Math.PI*2*u;
            vertices[n++]=new Corner((float)(Math.sin(lat)*Math.cos(lon)),(float)Math.cos(lat),
                    (float)(Math.sin(lat)*Math.sin(lon)),u,v);
        }
        return vertices;
    }
    static ResourceLocation mask(ResourceLocation owner){
        var p=NativeWeaponEffectDefinitions.beam(owner);
        if(p==null||p.fieldMask==null)return null;
        var id=NativeMipTexture.resident(p.fieldMask);
        if(id==null){WeaponResourcePreparation.requestEffects(owner);return null;}
        return id;
    }
    static void emit(PoseStack pose,VertexConsumer out,float radius,float r,float g,float b,float alpha,
                     Vec3 eye,boolean rim,float phase){
        emit(pose,out,radius,r,g,b,alpha,eye,rim,phase,false);
    }
    static void emit(PoseStack pose,VertexConsumer out,float radius,float r,float g,float b,float alpha,
                     Vec3 eye,boolean rim,float phase,boolean fieldPass){
        for(var n:QUADS){
            float a=alpha;
            if(rim){
                double dx=eye.x-n.x*radius,dy=eye.y-n.y*radius,dz=eye.z-n.z*radius;
                double edge=1-Math.min(1,Math.abs(dx*n.x+dy*n.y+dz*n.z)/Math.sqrt(Math.max(1.e-10,dx*dx+dy*dy+dz*dz)));
                a*=.12f+.88f*(float)(edge*edge);
            }
            out.addVertex(pose.last().pose(),n.x*radius,n.y*radius,n.z*radius);
            if(fieldPass)out.setUv(2*n.u+phase,n.v-phase).setColor(r,g,b,a);
            else out.setColor(r,g,b,a).setUv(2*n.u+phase,n.v-phase)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(),n.x,n.y,n.z);
        }
    }
}
