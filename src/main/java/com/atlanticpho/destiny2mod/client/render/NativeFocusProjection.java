package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Same-frame hand-only dolly projection. Source 1293443 projects focus onto
 * camera forward before DE5C10; MC camera forward is -Z. World FOV is unchanged.
 */
public final class NativeFocusProjection implements AutoCloseable {
    private final Matrix4f saved;
    private final VertexSorting sorting;
    public static double lastFocusMetres=Double.NaN,lastRatio=1;
    public static String invalidFocusDetail="";
    public static long applied;
    private NativeFocusProjection(Matrix4f saved,VertexSorting sorting){this.saved=saved;this.sorting=sorting;}

    /** Convert the validated static camera once, keeping the dynamic pose per draw. */
    public static org.joml.Matrix4fc prepareReference(float[][] reference){
        var result=new Matrix4f();
        for(int r=0;r<4;r++)for(int c=0;c<4;c++)result.set(c,r,reference[r][c]);
        return result.determineProperties();
    }

    public static void translateEye(PoseStack rendered,NativeHandFov camera,float phase){
        if(camera==null)return;
        double distance=camera.dollyModelBlocks(phase);if(distance==0)return;
        // Apply in camera space, not the tilted weapon/throw/slide frame.
        var view=new Matrix4f(RenderSystem.getModelViewMatrix());
        var adjustment=new Matrix4f(view).invert().translate(0,0,(float)-distance).mul(view);
        rendered.last().pose().set(adjustment.mul(rendered.last().pose()));
    }

    private static void applyPath(BedrockPart part,PoseStack pose){
        if(part.getParent()!=null)applyPath(part.getParent(),pose);
        part.translateAndRotateAndScale(pose);
    }

    public static NativeFocusProjection begin(PoseStack rendered,BedrockGunModel model,NativeHandFov camera,float phase){
        lastFocusMetres=Double.NaN;lastRatio=1;
        var binding=camera==null?null:camera.focusBinding();
        if(binding==null)return new NativeFocusProjection(null,null);
        var part=model.getNode(binding.bone);
        if(part==null)throw new IllegalStateException("Missing native focus bone: "+binding.bone);
        var pose=new PoseStack();
        var reference=binding.referenceMatrix();
        if(reference!=null){
            // 129341B reads provider positions before the first-person render
            // instance applies D5D2F0. Using the ADS eye here couples the
            // projection to its own placement a second time.
            pose.last().pose().set(reference);
        }else pose.last().pose().set(rendered.last().pose());
        applyPath(part,pose);
        var view=reference!=null?new Matrix4f():new Matrix4f(RenderSystem.getModelViewMatrix());
        var point=view.mul(pose.last().pose())
            .transformPosition(new Vector3f(binding.point[0],binding.point[1],binding.point[2]));
        double focus=reference!=null?camera.sourceFocusMetres(-point.z):camera.focusMetres(-point.z,phase);
        double ratio=camera.dollyTangentRatio(phase,focus);
        lastFocusMetres=focus;lastRatio=ratio;

        // A point behind the hand camera cannot define a drawable perspective.
        // Keep the uncorrected projection and expose the diagnostic, rather than
        // silently reuse a stale focus from a different weapon/frame.
        if(!point.isFinite()||!Double.isFinite(ratio)||ratio<=0||ratio==1)return new NativeFocusProjection(null,null);
        var saved=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var corrected=new Matrix4f(saved);corrected.m00((float)(saved.m00()/ratio));corrected.m11((float)(saved.m11()/ratio));
        RenderSystem.setProjectionMatrix(corrected,sorting);applied++;
        return new NativeFocusProjection(saved,sorting);
    }
    @Override public void close(){if(saved!=null)RenderSystem.setProjectionMatrix(saved,sorting);}
}
