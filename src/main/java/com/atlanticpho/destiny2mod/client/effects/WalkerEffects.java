package com.atlanticpho.destiny2mod.client.effects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;

/** Adapter for the future Walker renderer; caller supplies an already animated bone pose. */
public final class WalkerEffects {
    private WalkerEffects() {}
    public static void projectile(PoseStack pose,MultiBufferSource buffers,int kind,double seconds,int detail) {
        WalkerCombatGeometry.projectile(kind,seconds,detail,sink(pose,buffers));
    }
    public static void pulse(PoseStack pose,MultiBufferSource buffers,double progress,double radius,boolean warning) {
        WalkerCombatGeometry.pulse(progress,radius,warning,sink(pose,buffers));
    }
    public static void impact(PoseStack pose,MultiBufferSource buffers,int kind,double progress,long seed) {
        WalkerCombatGeometry.impact(kind,progress,seed,sink(pose,buffers));
    }
    public static void engine(PoseStack pose,MultiBufferSource buffers,double seconds,double exposure,
                              double distance,long seed,EffectGeometry.Point localCenter,double radius,double halfLength) {
        WalkerEffectGeometry.engine(seconds,exposure,distance,seed,localCenter,radius,halfLength,sink(pose,buffers));
    }
    public static void legCharge(PoseStack pose,MultiBufferSource buffers,double seconds,double charge,
                                 double distance,long seed,EffectGeometry.Point start,EffectGeometry.Point end,double spread) {
        WalkerEffectGeometry.legCharge(seconds,charge,distance,seed,start,end,spread,sink(pose,buffers));
    }
    private static EffectGeometry.Sink sink(PoseStack pose,MultiBufferSource buffers) {
        return new EffectGeometry.Sink(){
            private VertexConsumer out;
            public void quad(EffectGeometry.Point a,EffectGeometry.Point b,EffectGeometry.Point c,EffectGeometry.Point d,EffectGeometry.Tint tint){
                if(out==null)out=buffers.getBuffer(VolumetricEffects.MATERIAL);
            vertex(out,pose,a,tint,0,0);vertex(out,pose,b,tint,1,0);vertex(out,pose,c,tint,1,1);vertex(out,pose,d,tint,0,1);
            }
        };
    }
    private static void vertex(VertexConsumer out,PoseStack pose,EffectGeometry.Point p,EffectGeometry.Tint c,float u,float v) {
        out.addVertex(pose.last(),(float)p.x(),(float)p.y(),(float)p.z()).setColor(c.r(),c.g(),c.b(),c.alpha())
                .setUv(u,v).setLight(LightTexture.FULL_BRIGHT);
    }
}
