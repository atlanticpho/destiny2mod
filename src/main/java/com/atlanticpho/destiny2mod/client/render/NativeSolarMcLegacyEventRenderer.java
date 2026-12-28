package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.system.MemoryStack;

/** Existing admitted event streams drawn into the shared Solar scene. The
 * original linked wrappers, per-draw arrays, textures and six corner IDs are
 * retained; ShaderInstance.apply never selects a different host framebuffer.
 * The caller owns the complete source-device GL scope and target lifetime. */
final class NativeSolarMcLegacyEventRenderer implements AutoCloseable {
    private static final int STRIDE=5*Float.BYTES;
    private final Map<Integer,int[]> attributes=new HashMap<>();
    private int vao,vbo,previousPosition=-1,previousUv=-1;

    void render(List<NativeSolarLayerRuntime.SharedLegacyEvent> live,RenderLevelStageEvent event,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){
        if(live.isEmpty())return;
        RenderSystem.assertOnRenderThread();ensureGeometry();
        int sceneDepth=live.stream().anyMatch(draw->draw.material().requires_scene_depth)
                ?NativeSolarLayerRuntime.captureSharedLegacyDepth(event):-1;

        // These four capabilities are outside the complete source scope's
        // retained raster-state list; restore them here after this adapter.
        int[] extraCaps={GL30.GL_RASTERIZER_DISCARD,GL11.GL_COLOR_LOGIC_OP,
                GL13.GL_SAMPLE_COVERAGE,GL11.GL_POLYGON_OFFSET_POINT};
        boolean[] extraState=new boolean[extraCaps.length];
        for(int i=0;i<extraCaps.length;i++)extraState[i]=GL11.glIsEnabled(extraCaps[i]);
        try {
            for(int first=0;first<live.size();){
                var draw=live.get(first);
                if("source_distortion_two_mrt".equals(draw.material().output)){
                    distortion(draw,event,sceneDepth,targets,scene);first++;continue;
                }
                int end=first;
                while(end<live.size()&&"source_color_additive".equals(live.get(end).material().output)){
                    if(!NativeSolarLayerRuntime.admittedSharedLegacyColor(live.get(end)))
                        throw new IllegalArgumentException("Unadmitted shared legacy color material");
                    end++;
                }
                if(end==first)throw new IllegalArgumentException("Unadmitted shared legacy source output");
                color(live.subList(first,end),event,sceneDepth,targets,scene);first=end;
            }
        } finally {
            for(int i=0;i<extraCaps.length;i++)if(extraState[i])GL11.glEnable(extraCaps[i]);else GL11.glDisable(extraCaps[i]);
        }
    }

    private void color(List<NativeSolarLayerRuntime.SharedLegacyEvent> live,RenderLevelStageEvent event,
            int sceneDepth,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){
        var hdr=targets.createTarget("legacy_event_source_hdr",scene.width(),scene.height(),GL30.GL_RGBA32F);
        var display=targets.createTarget("legacy_event_source_display",scene.width(),scene.height(),GL30.GL_RGBA16F);
        targets.clear(hdr,new float[]{0,0,0,0});
        var output=targets.framebuffer(List.of(hdr),true);
        for(var draw:live){
            var shader=NativeSolarLayerRuntime.prepareSharedLegacy(draw,event,sceneDepth);
            raster(output,1);draw(shader);NativeSolarLayerRuntime.sharedLegacySubmitted(draw);
        }
        // Retain the existing exposed-HDR-to-scene policy and original alpha0
        // additive behavior without clipping source radiance in a host RGBA8 FBO.
        targets.compose(NativeSolarMcFrameTargets.Composition.EVENT_HDR_DISPLAY,scene,hdr,null,display);
        targets.copy(display,scene);
    }

    private void distortion(NativeSolarLayerRuntime.SharedLegacyEvent draw,RenderLevelStageEvent event,
            int sceneDepth,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){
        var material=draw.material();var adapter=material.compositor;
        if(!"80A5B6A5".equals(material.tag)||adapter==null||adapter.mc_depth_edge_guard_blocks!=0)
            throw new IllegalArgumentException("Unadmitted shared legacy two-target source");
        var offset=targets.createTarget("legacy_event_source_offset",scene.width(),scene.height(),GL30.GL_RGBA16F);
        var display=targets.createTarget("legacy_event_source_distorted",scene.width(),scene.height(),GL30.GL_RGBA16F);
        targets.clear(offset,new float[]{0,0,0,0});
        var output=targets.framebuffer(List.of(offset),true);
        var shader=NativeSolarLayerRuntime.prepareSharedLegacy(draw,event,sceneDepth);
        raster(output,1);draw(shader);
        targets.composeLegacyEventDistortion(scene,offset,display,adapter.mc_viewport_height_scale);
        targets.copy(display,scene);
        NativeSolarLayerRuntime.sharedLegacySubmitted(draw);
        NativeSolarLayerRuntime.sharedLegacyMrtSubmitted();
    }

    private static void raster(NativeSolarMaterialGl.Framebuffer output,int colors){
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,output.framebuffer());
        GL11.glViewport(0,0,output.originalWidth(),output.originalHeight());
        GL11.glEnable(GL11.GL_DEPTH_TEST);GL11.glDepthFunc(GL11.GL_LEQUAL);GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_STENCIL_TEST);GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);
        GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);GL11.glDisable(GL13.GL_SAMPLE_ALPHA_TO_COVERAGE);
        GL11.glDisable(GL13.GL_SAMPLE_COVERAGE);GL11.glDisable(GL32.GL_SAMPLE_MASK);
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);GL11.glDisable(GL11.GL_POLYGON_OFFSET_LINE);
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_POINT);GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_FILL);
        int[] buffers=new int[colors];
        for(int i=0;i<colors;i++){
            buffers[i]=GL30.GL_COLOR_ATTACHMENT0+i;GL30.glColorMaski(i,true,true,true,true);GL30.glEnablei(GL11.GL_BLEND,i);
        }
        GL20.glDrawBuffers(buffers);
        GL14.glBlendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL20.glBlendEquationSeparate(GL14.GL_FUNC_ADD,GL14.GL_FUNC_ADD);
    }

    private void draw(NativeSkillSourceShader shader){
        shader.bindRawSource();GL30.glBindVertexArray(vao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,vbo);
        int[] locations=attributes.computeIfAbsent(shader.getId(),program->new int[]{
                GL20.glGetAttribLocation(program,"Position"),GL20.glGetAttribLocation(program,"UV0")});
        if(locations[0]<0)throw new IllegalStateException("Original event corner-ID attribute is unavailable");
        if(previousPosition>=0)GL20.glDisableVertexAttribArray(previousPosition);
        if(previousUv>=0)GL20.glDisableVertexAttribArray(previousUv);
        GL20.glEnableVertexAttribArray(locations[0]);GL20.glVertexAttribPointer(locations[0],3,GL11.GL_FLOAT,false,STRIDE,0L);
        if(locations[1]>=0){GL20.glEnableVertexAttribArray(locations[1]);GL20.glVertexAttribPointer(locations[1],2,GL11.GL_FLOAT,false,STRIDE,3L*Float.BYTES);}
        previousPosition=locations[0];previousUv=locations[1];
        GL11.glDrawArrays(GL11.GL_TRIANGLES,0,6);
    }

    private void ensureGeometry(){
        if(vao!=0)return;
        vao=GL30.glGenVertexArrays();vbo=GL15.glGenBuffers();GL30.glBindVertexArray(vao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,vbo);
        try(var stack=MemoryStack.stackPush()){
            var vertices=stack.mallocFloat(6*5);
            // Position.x is the existing wrapper's SV_VertexID transport.
            for(int corner:new int[]{0,1,2,2,1,3})vertices.put(corner).put(0).put(0).put(0).put(0);
            vertices.flip();GL15.glBufferData(GL15.GL_ARRAY_BUFFER,vertices,GL15.GL_STATIC_DRAW);
        }
    }

    @Override public void close(){
        RenderSystem.assertOnRenderThreadOrInit();
        if(vao!=0)GL30.glDeleteVertexArrays(vao);if(vbo!=0)GL15.glDeleteBuffers(vbo);
        vao=vbo=0;previousPosition=previousUv=-1;attributes.clear();
    }
}
