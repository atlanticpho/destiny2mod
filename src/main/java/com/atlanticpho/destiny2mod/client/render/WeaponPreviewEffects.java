package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Weapon-local flash and arc geometry; does not move the character or gun. */
public final class WeaponPreviewEffects {
 private static final ResourceLocation WHITE=ResourceLocation.parse("destiny2mod:class_weapons/fx/white.png");
    private static final float[] COS=new float[25],SIN=new float[25];
    static {for(int i=0;i<=24;i++){double a=i*Math.PI/12;COS[i]=(float)Math.cos(a);SIN[i]=(float)Math.sin(a);}}
 public static void draw(PoseStack pose,MultiBufferSource buffers,boolean arc,float age,boolean powered,long phase){
  float flash=age<0?0:Math.max(0,1-age/1.7f);
  float burst=age<0?0:Math.max(0,1-age/1.3f);
        if(burst==0&&(!arc||flash==0&&!powered))return;
  var b=buffers.getBuffer(MeshRenderTypes.emissiveTriangles(WHITE));
  float y=arc?-.1682f:-.0661f,z=arc?-.552f:-.571f;
  if(burst>0){
   // Soft white core, warm/cool fringe and irregular sparks; no solid cone.
   float strength=burst;
   for(int plane=0;plane<3;plane++)flare(pose,b,y,z-.018f,arc?.045f:.083f,strength,arc,plane,phase);
   for(int ray=0;ray<(arc?5:9);ray++){
    double angle=ray*2.39996+phase*.27;float radius=(arc?.055f:.11f)*strength;
    float x1=(float)Math.cos(angle)*radius,y1=y+(float)Math.sin(angle)*radius;
    int core=color(1,arc?.85f:.8f,arc?1:.48f,strength);
    vertex(pose,b,0,y,z-.022f,core);vertex(pose,b,x1,y1,z-.024f,0xff000000);
    vertex(pose,b,.002f,y+.002f,z-.02f,core);
   }
  }

  if(arc){
   float strength=powered?.8f:flash*.8f;
   for(int strand=0;strand<3;strand++)for(int i=0;i<10;i++){
    float a=-.17f-i*.038f,c=a-.038f;
    float x=(strand-1)*.022f;
    float y0=y+.025f+(float)Math.sin(i*4.7+phase*.9+strand)*.016f;
    float y1=y+.025f+(float)Math.sin((i+1)*4.7+phase*.9+strand)*.016f;
    int color=color(.18f,.65f,1,strength);float w=.0018f;
    vertex(pose,b,x-w,y0,a,color);vertex(pose,b,x+w,y0,a,color);vertex(pose,b,x+w,y1,c,color);
    vertex(pose,b,x-w,y0,a,color);vertex(pose,b,x+w,y1,c,color);vertex(pose,b,x-w,y1,c,color);
   }
  }
 }
 private static void flare(PoseStack p,VertexConsumer b,float y,float z,float radius,float strength,boolean arc,int plane,long phase){
  for(int i=0;i<24;i++){
   int a=i,c=i+1;
   float r0=radius*(.85f+.15f*(float)Math.sin(i*7+phase));
   float r1=radius*(.85f+.15f*(float)Math.sin((i+1)*7+phase));
   for(int ring=0;ring<3;ring++){
    float inner=ring/3f,outer=(ring+1)/3f;
    int inside=ring==0?color(1,1,arc?1:.85f,strength):color(arc?.3f:1,arc?.7f:.38f,arc?1:.035f,strength*(1-inner));
    int outside=ring==2?0xff000000:color(arc?.3f:1,arc?.7f:.38f,arc?1:.035f,strength*(1-outer));
    radial(p,b,y,z,a,r0*inner,plane,inside);radial(p,b,y,z,a,r0*outer,plane,outside);radial(p,b,y,z,c,r1*outer,plane,outside);
    radial(p,b,y,z,a,r0*inner,plane,inside);radial(p,b,y,z,c,r1*outer,plane,outside);radial(p,b,y,z,c,r1*inner,plane,inside);
   }
  }
 }
 private static void radial(PoseStack p,VertexConsumer b,float y,float z,int a,float r,int plane,int color){
  float u=COS[a]*r,v=SIN[a]*r;
  vertex(p,b,plane==2?0:u,y+(plane==1?0:v),z+(plane==0?0:plane==1?v:u),color);
 }
 private static int color(float r,float g,float b,float strength){return 0xff000000|((int)(r*strength*255)<<16)|((int)(g*strength*255)<<8)|(int)(b*strength*255);}
 private static void vertex(PoseStack p,VertexConsumer b,float x,float y,float z,int color){
  b.addVertex(p.last(),x,y,z).setColor(color).setUv(.5f,.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p.last(),0,1,0);
 }
 private WeaponPreviewEffects(){}
}
