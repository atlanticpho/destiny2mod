package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.*;

/** Preserve original projectile radiance above one after Iris has finalized.
 * The ordinary source pass supplies the body. This second, depth-tested pass
 * accumulates only light for an explicit MC bloom adapter, never a HUD overlay
 * or an invented original particle/shader layer. */
public final class NativeProjectileHdr {
    private static final List<Runnable> DRAWS=new ArrayList<>();
    private static final PostProcess.Bloom BLOOM=new PostProcess.Bloom();
    private static ShaderInstance blur,composite;
    private static boolean unbounded,hasBounds;
    private static float minX,minY,maxX,maxY;
    private static ProjectileHdrRegion.Rect previous=ProjectileHdrRegion.EMPTY;

    /** CPU timings describe submission work, not GPU completion. Pixel counts
     * describe actual scissored workloads; asynchronous GPU profiling is owned
     * by the render benchmark, not a glFinish/readback in normal rendering. */
    private NativeProjectileHdr(){}

    static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_projectile_blur"),DefaultVertexFormat.POSITION_TEX),s->blur=s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_projectile_bloom"),DefaultVertexFormat.POSITION_TEX),s->composite=s);
        release();
    }
    static void release(){
        BLOOM.close();
        previous=ProjectileHdrRegion.EMPTY;
        begin();
    }
    static void begin(){
        DRAWS.clear();unbounded=hasBounds=false;
    }
    /** Compatibility path: an unknown footprint always receives the original
     * full-screen HDR work, so callers cannot accidentally truncate light. */
    static void add(Runnable draw){addBatch(draw,1,0,Float.NaN,Float.NaN,Float.NaN,Float.NaN);}

    /** A batch retains its source order and all geometry. Bounds must enclose
     * every vertex after the exact P*MV*pose transform and divide by clip w.
     * Pass NaN for a near-plane crossing, w<=0, or any uncertain projection. */
    static void addBatch(Runnable draw,int sourceDraws,long sourceQuads,
        float left,float bottom,float right,float top){
        if(blur==null||composite==null)return;
        DRAWS.add(draw);
        if(!Float.isFinite(left)||!Float.isFinite(bottom)||!Float.isFinite(right)
            ||!Float.isFinite(top)||left>right||bottom>top){unbounded=true;return;}
        if(!hasBounds){minX=left;minY=bottom;maxX=right;maxY=top;hasBounds=true;}
        else{minX=Math.min(minX,left);minY=Math.min(minY,bottom);maxX=Math.max(maxX,right);maxY=Math.max(maxY,top);}
    }

    static void finish(){
        if(DRAWS.isEmpty())return;
        var mc=Minecraft.getInstance();var main=mc.getMainRenderTarget();
        var region=unbounded||!hasBounds?ProjectileHdrRegion.full(main.width,main.height)
            :ProjectileHdrRegion.fromNdc(main.width,main.height,minX,minY,maxX,maxY);
        if(region.empty()){
            DRAWS.clear();return;
        }
        var state=new PostProcess.State();
        boolean borrowed=false;
        try{
            RenderSystem.disableScissor();
            if(!BLOOM.matches(main)){
                BLOOM.resize(main,false);
                previous=ProjectileHdrRegion.EMPTY;
            }
            var a=BLOOM.first();var b=BLOOM.second();
            var clearRegion=region.union(previous);
            var halfRegion=region.scaled(main.width,main.height,a.width,a.height);
            var halfClear=clearRegion.scaled(main.width,main.height,a.width,a.height);
            // All old work bounds are cleared, including contraction/movement.
            // Both blur intermediates are cleared before their inputs can be
            // sampled; pixels outside their current support remain exact zero.
            PostProcess.clear(BLOOM.hdr(),clearRegion);PostProcess.clear(a,halfClear);PostProcess.clear(b,halfClear);
            borrowed=BLOOM.bindReadOnlyDepth(main);
            BLOOM.hdr().bindWrite(true);PostProcess.scissor(region);
            RenderSystem.enableDepthTest();RenderSystem.depthFunc(GL11.GL_LEQUAL);RenderSystem.depthMask(false);
            // A packed depth/stencil source is borrowed for its depth aspect
            // only. Never allow a caller's stencil operations to mutate it.
            GL11.glDisable(GL11.GL_STENCIL_TEST);
            for(var draw:DRAWS)draw.run();
            BLOOM.blur(blur,halfRegion);
            main.bindWrite(true);PostProcess.scissor(region);RenderSystem.enableBlend();
            RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE,GlStateManager.SourceFactor.ZERO,GlStateManager.DestFactor.ONE);
            RenderSystem.setShaderTexture(0,b.getColorTextureId());
            PostProcess.quad(composite);
            previous=region;
        }finally{
            if(borrowed)BLOOM.detachDepth();
            DRAWS.clear();main.bindWrite(true);
            state.close();
        }
    }
}
