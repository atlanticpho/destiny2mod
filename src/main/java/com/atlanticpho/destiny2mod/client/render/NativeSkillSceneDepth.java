package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL45;
import org.lwjgl.system.MemoryStack;

/** Copies actual MC scene depth without sampling the current draw attachment.
 * The projection overload supplies the original PS 1/(depth*y+x) equation in
 * clip-w units. It does not choose a near/far plane or an emitter schedule. */
final class NativeSkillSceneDepth {
    private final SceneDepth snapshot=new SceneDepth();
    private boolean copied;
    private float[] depthConstants;

    int capture(){
        copied=false;depthConstants=null;
        int result=snapshot.capture();
        copied=true;
        return result;
    }

    // Minecraft folds view bob, recoil and damage rotations into the projection.
    // For P * affineView, clip.z = ratio * clip.w + b still holds. Check the
    // spatial rows for proportionality instead of assuming the optical axis is Z.
    static double depthRatio(Matrix4f p){
        double x=p.m03(),y=p.m13(),z=p.m23();
        double norm=x*x+y*y+z*z;
        if(!p.isFinite()||norm==0)throw new IllegalArgumentException("Expected a finite perspective projection");
        double ratio=(x*p.m02()+y*p.m12()+z*p.m22())/norm;
        double eps=8.0*Math.ulp((float)(Math.sqrt(norm)*Math.max(1.0,Math.abs(ratio))));
        if(Math.abs(p.m02()-ratio*x)>eps||Math.abs(p.m12()-ratio*y)>eps||Math.abs(p.m22()-ratio*z)>eps)
            throw new IllegalArgumentException("Oblique projection has no reciprocal depth constants");
        return ratio;
    }

    /** Use the exact projection used to render the world depth being copied. */
    int capture(Matrix4f projection){
        RenderSystem.assertOnRenderThread();
        copied=false;depthConstants=null;
        double ratio=depthRatio(projection);
        var caps=GL.getCapabilities();
        if((caps.OpenGL45||caps.GL_ARB_clip_control)
            &&(GL11.glGetInteger(GL45.GL_CLIP_DEPTH_MODE)!=GL45.GL_NEGATIVE_ONE_TO_ONE
                ||GL11.glGetInteger(GL45.GL_CLIP_ORIGIN)!=GL45.GL_LOWER_LEFT))
            throw new IllegalStateException("Unsupported MC clip-depth/origin convention");
        double low,high;
        try(var stack=MemoryStack.stackPush()){
            var range=stack.mallocDouble(2);GL11.glGetDoublev(GL11.GL_DEPTH_RANGE,range);low=range.get(0);high=range.get(1);
        }
        double scale=(high-low)*.5,offset=(high+low)*.5;
        double b=projection.m32()-ratio*projection.m33();
        // depth = offset + scale * (ratio + b / clip.w).
        float x=(float)(-(offset+scale*ratio)/(scale*b)),y=(float)(1/(scale*b));
        if(scale==0||!Float.isFinite(x)||!Float.isFinite(y)||y==0)
            throw new IllegalArgumentException("Degenerate MC depth range/projection");
        int result=capture();depthConstants=new float[]{x,y,0,0};return result;
    }

    float[] sourceDepthConstants(){
        if(!copied||depthConstants==null)throw new IllegalStateException("Capture the source projection before requesting depth constants");
        return depthConstants.clone();
    }

    /** Source PS first normalizes gl_FragCoord then multiplies back to texels.
     * The snapshot and gl_FragCoord both have GL lower-left origin: no Y flip. */
    float[] pixelSizeRow(){
        if(!copied)throw new IllegalStateException("Scene depth has not been captured");
        return new float[]{width(),height(),1f/width(),1f/height()};
    }
    int width(){return copied?snapshot.width():0;}
    int height(){return copied?snapshot.height():0;}

    void close(){
        snapshot.close();
        copied=false;depthConstants=null;
    }
}
