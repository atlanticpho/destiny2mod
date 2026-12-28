package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Frame-owned streaming geometry shared by the body and HDR draws.
 * Only adjacent identical material layers coalesce: premultiplied order is unchanged.
 * Every particle retains its full float32 source state, indexed through UV1.
 */
final class NativeProjectileBatch extends NativeQuadBatch<NativeProjectileBatch.Draw> {
    static final int TEXELS=6;
    NativeProjectileBatch(){super(TEXELS,262144);}
    @Override Draw newDraw(){return new Draw();}
    static final class Draw extends NativeQuadBatch.Draw {
        NativeProjectileEffects.Layer layer;
        float[][] paletteUniforms;
        int particles;
        float minX,minY,maxX,maxY;
        boolean unsafeBounds;
        void reset(NativeProjectileEffects.Layer next,float[][] material){layer=next;paletteUniforms=material;particles=0;minX=minY=Float.POSITIVE_INFINITY;maxX=maxY=Float.NEGATIVE_INFINITY;unsafeBounds=false;}
        float left(){return unsafeBounds?Float.NaN:minX;}
        float bottom(){return unsafeBounds?Float.NaN:minY;}
        float right(){return unsafeBounds?Float.NaN:maxX;}
        float top(){return unsafeBounds?Float.NaN:maxY;}
    }
    void endFrame(){
        // HDR consumes the same Draw objects synchronously. Keep pooled VBOs,
        // but release the generation's layer and this frame's uniform arrays.
        for(int i=0;i<size();i++){
            Draw draw=get(i);
            draw.layer=null;
            draw.paletteUniforms=null;
        }
    }
    private final Matrix4f clip=new Matrix4f();
    private final Vector4f projected=new Vector4f();
    @Override void begin(Matrix4f framePose){
        super.begin(framePose);
        clip.set(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(pose);
    }
    int particle(NativeProjectileEffects.Layer layer,float[] s,float[] extra){
        return particle(layer,s,extra,null);
    }
    int particle(NativeProjectileEffects.Layer layer,float[] s,float[] extra,float[][] paletteUniforms){
        if(states>=CAPACITY)throw new IllegalStateException("Source particle budget exceeded");
        if(current==null||current.layer!=layer||current.paletteUniforms!=paletteUniforms){
            nextDraw();
            current.reset(layer,paletteUniforms);
        }
        int row=states++;
        parameters.put(s[3]).put(s[4]).put(s[5]).put(1);
        for(int i=6;i<10;i++)parameters.put(s[i]);
        for(int i=10;i<14;i++)parameters.put(s[i]);
        for(int i=16;i<20;i++)parameters.put(s[i]);
        for(int i=1;i<5;i++)parameters.put(extra==null?(i<=2?1:0):extra[i]);
        for(int i=5;i<9;i++)parameters.put(extra==null?(i<=6?1:0):extra[i]);
        current.particles++;
        return row;
    }
    void quad(double[] q,int offset,float u0,float u1,float visibility,int state){
        for(int i=0;i<4;i++){
            int at=offset+i*3;float x=(float)q[at],y=(float)q[at+1],z=(float)q[at+2];
            builder.addVertex(pose,x,y,z).setColor(1,1,1,visibility)
                .setUv(i<2?u0:u1,i==1||i==2?1:0).setOverlay(state).setLight(0xf000f0).setNormal(0,0,1);
            projected.set(x,y,z,1).mul(clip);
            if(!projected.isFinite()||projected.w<=0||projected.z < -projected.w)current.unsafeBounds=true;
            else{
                float ndcX=projected.x/projected.w,ndcY=projected.y/projected.w;
                current.minX=Math.min(current.minX,ndcX);current.maxX=Math.max(current.maxX,ndcX);
                current.minY=Math.min(current.minY,ndcY);current.maxY=Math.max(current.maxY,ndcY);
            }
        }
        current.quads++;
    }
}
