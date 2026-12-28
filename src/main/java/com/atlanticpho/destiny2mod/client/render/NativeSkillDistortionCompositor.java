package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.Set;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;

/** Host composition of an admitted original two-target distortion PS.
 * This class creates no particle/field geometry, source texture, or emitter.
 * Target 0 is positive/negative XY, NOT color or conventional opacity.
 * Target 1 is retained verbatim under the same native blend. Its original
 * downstream consumer is unknown; the MC resolve intentionally does not use it.
 * Instances own scratch FBOs and must be closed on reload/logout. */
public final class NativeSkillDistortionCompositor implements AutoCloseable {
    public static final String SOURCE_VERSION="245048.26.10.05.2202.v500_live.main";
    public static final String PIXEL_SHA256="8a509411e228d5dd504d20964187772faf9fc81f7ab575dd21652e878cd3a788";
    public static final String METADATA_MODE="PRESERVE_ONLY_original_consumer_unbound";
    private static final Set<String> MATERIALS=Set.of("80A5B505","80A5B518","80A5B6A5","80A5B6AC");
    // Mojang 1.21.1's GlStateManager owns exactly twelve cached texture units.
    private static final int TEXTURE_UNITS=12;
    private static ShaderInstance resolve;
    private Buffers buffers;
    private boolean drawing;

    /** Pins the actual original PS, not just a generic encoding name.
     * Configuration ownership/live dispatch are the caller's separate evidence. */
    public record SourceEncoding(String material,String version,String pixelSha256) {
        public boolean admitted(){return material!=null&&MATERIALS.contains(material)&&SOURCE_VERSION.equals(version)&&PIXEL_SHA256.equals(pixelSha256);}
    }
    /** Explicit MC host policy. The source compositor's scale is not recovered.
     * viewportHeightScale maps native XY to UV with X corrected for aspect.
     * A positive depth guard is optional MC policy, measured in view-space
     * blocks. Zero disables it. No metadata/depth meaning is invented. */
    public record McAdapter(float viewportHeightScale,float maxDepthDiscontinuityBlocks) {
        public McAdapter {
            if(!Float.isFinite(viewportHeightScale)||viewportHeightScale<0
                ||!Float.isFinite(maxDepthDiscontinuityBlocks)||maxDepthDiscontinuityBlocks<0)
                throw new IllegalArgumentException("Nonfinite/negative MC distortion adapter");
        }
    }
    /** Scene textures are immutable copies of this actual frame. The depth
     * texture is NOT the depth attachment being tested by the source draw.
     * Callback may use texture units 0..11 and must immediately submit its
     * original shader/geometry here, without MAIN_TARGET or a deferred flush.
     * It must not change framebuffer, viewport, blend, depth/write mask,
     * stencil, cull, or the caller's matrix-stack depth. */
    public record Targets(int sceneColorTexture,int sceneDepthTexture,int width,int height,int mrtFramebuffer) {}
    @FunctionalInterface public interface SourceDraw { int draw(Targets targets); }
    /** Scratch texture IDs remain available for an immediate diagnostic until
     * the next draw/resize/close. They may never be sampled by SourceDraw while
     * attached for writing. Vertex count is submission evidence, not visibility. */
    public record Result(boolean composed,String reason,int submittedVertices,int encodedOffsetTexture,int metadataTexture) {}

    /** Root may call this from its existing shader-registration hook. No
     * automatic world rendering/event subscription is installed by this helper. */
    private static int contextDrawBuffers;
    public static void register(RegisterShadersEvent event)throws IOException {
        contextDrawBuffers=GL11.glGetInteger(GL20.GL_MAX_DRAW_BUFFERS);
        resolve=null;
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_skill_mrt_resolve"),
            DefaultVertexFormat.POSITION_TEX),shader->resolve=shader);
    }

    /** Must run on the render thread at an explicitly chosen scene boundary.
     * Fail closed for unsupported/FBO-shaderpack contexts. A source callback
     * failure propagates after restoring state; there is no substitute effect. */
    public Result draw(RenderTarget scene,Matrix4f projection,SourceEncoding encoding,McAdapter adapter,SourceDraw source) {
        if(encoding==null||!encoding.admitted())return rejected("source_encoding_not_admitted");
        return drawPrepared(scene,projection,adapter,source);
    }
    Result drawPrepared(RenderTarget scene,Matrix4f projection,McAdapter adapter,SourceDraw source) {
        RenderSystem.assertOnRenderThread();
        if(drawing)throw new IllegalStateException("Nested skill distortion composition");
        if(resolve==null)return rejected("resolve_shader_unavailable");
        if(scene==null||projection==null||adapter==null||source==null)return rejected("missing_input");
        if(MeshShaders.isIrisShaderPackInUse())return rejected("iris_scene_contract_unverified");
        var caps=GL.getCapabilities();
        if(!caps.OpenGL33&&!caps.GL_ARB_sampler_objects)return rejected("sampler_objects_unavailable");
        if(scene.frameBufferId<=0||scene.getColorTextureId()<=0||scene.getDepthTextureId()<=0
            ||scene.width<=0||scene.height<=0)return rejected("scene_color_or_depth_unavailable");
        if(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)!=scene.frameBufferId)
            return rejected("scene_target_is_not_current_draw_framebuffer");
        if(GL11.glGetInteger(GL13.GL_SAMPLES)!=0)return rejected("multisample_scene_unverified");
        var viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        if(viewport[0]!=0||viewport[1]!=0||viewport[2]!=scene.width||viewport[3]!=scene.height)
            return rejected("partial_scene_viewport_unverified");
        int drawBuffers=contextDrawBuffers;
        if(drawBuffers<2)return rejected("two_draw_buffers_unavailable");
        for(int i=0;i<drawBuffers;i++)if(GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i)!=(i==0?GL30.GL_COLOR_ATTACHMENT0:GL11.GL_NONE))
            return rejected("scene_draw_buffers_not_single_color0");
        if(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,
            GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE)!=GL11.GL_TEXTURE
            ||GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,
                GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME)!=scene.getColorTextureId())return rejected("scene_color_attachment_mismatch");
        if(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,
            GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE)!=GL11.GL_TEXTURE
            ||GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,
                GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME)!=scene.getDepthTextureId())return rejected("scene_depth_attachment_mismatch");
        for(int column=0;column<4;column++)for(int row=0;row<4;row++)if(!Float.isFinite(projection.get(column,row)))
            return rejected("projection_nonfinite");
        var inverse=new Matrix4f(projection).invert();
        for(int column=0;column<4;column++)for(int row=0;row<4;row++)if(!Float.isFinite(inverse.get(column,row)))
            return rejected("projection_singular");
        drawing=true;
        try(var saved=new State(drawBuffers)) {
            RenderSystem.disableScissor();GL11.glDisable(GL11.GL_STENCIL_TEST);
            GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);
            GL11.glDisable(GL13.GL_SAMPLE_ALPHA_TO_COVERAGE);GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
            GL11.glDisable(GL11.GL_DITHER);GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_LINE);GL11.glDisable(GL11.GL_POLYGON_OFFSET_POINT);
            GL11.glDisable(GL13.GL_SAMPLE_COVERAGE);GL11.glDisable(GL32.GL_SAMPLE_MASK);
            int colorFormat=format(scene.getColorTextureId()),depthFormat=format(scene.getDepthTextureId());
            if(!colorFormatSupported(colorFormat)||!SceneDepth.supported(depthFormat))return rejected("scene_format_unverified");
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,scene.frameBufferId);
            if(GL11.glGetInteger(GL11.GL_READ_BUFFER)!=GL30.GL_COLOR_ATTACHMENT0)return rejected("scene_read_buffer_not_color0");
            ensure(scene.width,scene.height,colorFormat,depthFormat);
            // Sampleable scene depth and the source raster depth are independent
            // copies. Sampling an attached depth image is undefined even with
            // depth writes disabled, so never share that image with SourceDraw.
            FrameTarget.blit(scene.frameBufferId,buffers.sceneFbo,scene.width,scene.height,
                GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT);
            FrameTarget.blit(scene.frameBufferId,buffers.mrtFbo,scene.width,scene.height,GL11.GL_DEPTH_BUFFER_BIT);
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,buffers.mrtFbo);
            RenderSystem.viewport(0,0,scene.width,scene.height);RenderSystem.colorMask(true,true,true,true);
            GL30.glColorMaski(0,true,true,true,true);
            GL30.glClearBufferfv(GL11.GL_COLOR,0,new float[]{0,0,0,0});
            RenderSystem.enableDepthTest();RenderSystem.depthFunc(GL11.GL_LEQUAL);RenderSystem.depthMask(false);
            RenderSystem.disableCull();GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_FILL);
            // Literal source RT state: o0.w is a signed-Y magnitude, not alpha
            // opacity. Nevertheless INV_SRC_ALPHA is preserved for the displacement output.
            RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,
                GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA);GL20.glBlendEquationSeparate(GL14.GL_FUNC_ADD,GL14.GL_FUNC_ADD);
            GL30.glEnablei(GL11.GL_BLEND,0);
            setBlend(0,GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL14.GL_FUNC_ADD,GL14.GL_FUNC_ADD);
            int vertices=source.draw(new Targets(buffers.sceneColor,buffers.sceneDepth,scene.width,scene.height,buffers.mrtFbo));
            if(vertices<0)throw new IllegalArgumentException("Negative source submission count");
            if(vertices==0)return new Result(false,"no_source_geometry",0,buffers.offset,0);
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,scene.frameBufferId);
            RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableBlend();
            for(int i=0;i<drawBuffers;i++)GL30.glDisablei(GL11.GL_BLEND,i);
            RenderSystem.disableCull();RenderSystem.disableScissor();GL11.glDisable(GL11.GL_STENCIL_TEST);
            RenderSystem.colorMask(true,true,true,true);GL30.glColorMaski(0,true,true,true,true);
            // Source sampler objects must not override these MC scene samplers.
            for(int i=0;i<3;i++)GL33.glBindSampler(i,0);
            resolve.setSampler("SceneColor",buffers.sceneColor);resolve.setSampler("EncodedOffset",buffers.offset);
            resolve.setSampler("SceneDepth",buffers.sceneDepth);
            resolve.safeGetUniform("ResolveScale").set(adapter.viewportHeightScale*scene.height/scene.width,adapter.viewportHeightScale);
            resolve.safeGetUniform("DepthGuardBlocks").set(adapter.maxDepthDiscontinuityBlocks);
            resolve.safeGetUniform("InverseProjection").set(inverse);
            PostProcess.quad(resolve);
            return new Result(true,"composed_offset",vertices,buffers.offset,0);
        } finally {drawing=false;}
    }

    private static Result rejected(String reason){return new Result(false,reason,0,0,0);}
    private void ensure(int width,int height,int colorFormat,int depthFormat){
        if(buffers!=null&&buffers.width==width&&buffers.height==height&&buffers.colorFormat==colorFormat&&buffers.depthFormat==depthFormat)return;
        close();buffers=new Buffers(width,height,colorFormat,depthFormat);
    }
    @Override public void close(){
        RenderSystem.assertOnRenderThreadOrInit();
        if(buffers!=null){buffers.close();buffers=null;}
    }
    private static int format(int texture){RenderSystem.activeTexture(GL13.GL_TEXTURE0);RenderSystem.bindTexture(texture);
        return GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);}
    private static boolean colorFormatSupported(int format){return format==GL11.GL_RGBA8||format==GL11.GL_RGB8
        ||format==GL30.GL_RGBA16F||format==GL30.GL_RGBA32F;}
    private static final class Buffers implements AutoCloseable {
        final FrameTarget.Attachments owned=new FrameTarget.Attachments();
        final int width,height,colorFormat,depthFormat;
        int sceneFbo,mrtFbo,sceneColor,sceneDepth,testDepth,offset;
        Buffers(int width,int height,int colorFormat,int depthFormat){
            this.width=width;this.height=height;this.colorFormat=colorFormat;this.depthFormat=depthFormat;
            try{
                sceneColor=color(colorFormat,GL11.GL_LINEAR);sceneDepth=depth();testDepth=depth();
                offset=color(GL30.GL_RGBA16F,GL11.GL_NEAREST);
                sceneFbo=owned.framebuffer();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,sceneFbo);
                FrameTarget.attach(GL30.GL_COLOR_ATTACHMENT0,sceneColor);FrameTarget.attach(SceneDepth.attachment(depthFormat),sceneDepth);GL20.glDrawBuffers(GL30.GL_COLOR_ATTACHMENT0);FrameTarget.checkDraw();
                mrtFbo=owned.framebuffer();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,mrtFbo);
                FrameTarget.attach(GL30.GL_COLOR_ATTACHMENT0,offset);FrameTarget.attach(SceneDepth.attachment(depthFormat),testDepth);
                GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);FrameTarget.checkDraw();
            }catch(RuntimeException error){close();throw error;}
        }
        int texture(){
            int id=owned.texture();
            RenderSystem.activeTexture(GL13.GL_TEXTURE0);
            RenderSystem.bindTexture(id);
            return id;
        }
        int color(int format,int filter){
            int id=texture();
            FrameTarget.allocateColor(width,height,format,filter);
            return id;
        }
        int depth(){
            int id=texture();
            SceneDepth.allocate(width,height,depthFormat);
            return id;
        }
        @Override public void close(){owned.close();}
    }

    private static boolean indexedBlend(){var caps=GL.getCapabilities();return caps.OpenGL40||caps.GL_ARB_draw_buffers_blend;}
    private static int blendInteger(int parameter,int index){return indexedBlend()?GL30.glGetIntegeri(parameter,index):GL11.glGetInteger(parameter);}
    private static void setBlend(int index,int src,int dst,int srcAlpha,int dstAlpha,int equation,int alphaEquation){
        var caps=GL.getCapabilities();
        if(caps.OpenGL40){GL40.glBlendFuncSeparatei(index,src,dst,srcAlpha,dstAlpha);GL40.glBlendEquationSeparatei(index,equation,alphaEquation);}
        else if(caps.GL_ARB_draw_buffers_blend){ARBDrawBuffersBlend.glBlendFuncSeparateiARB(index,src,dst,srcAlpha,dstAlpha);
            ARBDrawBuffersBlend.glBlendEquationSeparateiARB(index,equation,alphaEquation);}
        // On GL3.2 without this extension the identical global state applies to all targets.
    }
    /** Restore actual GL bindings and the corresponding RenderSystem caches.
     * BufferUploader.invalidate avoids a stale lastImmediateBuffer/VAO pair.
     * ShaderInstance.clear resets lastProgramId before restoring the raw program. */
    private static final class State implements AutoCloseable {
        private static final int[] BLEND_PARAMETERS={GL14.GL_BLEND_SRC_RGB,GL14.GL_BLEND_DST_RGB,GL14.GL_BLEND_SRC_ALPHA,
                GL14.GL_BLEND_DST_ALPHA,GL20.GL_BLEND_EQUATION_RGB,GL20.GL_BLEND_EQUATION_ALPHA};
        final int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        final int program=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),vao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        final int arrayBuffer=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING),active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        final int[] viewport=new int[4],scissorBox=new int[4],polygon=new int[2],shaderTextures=new int[12];
        final int[][] textures=new int[TEXTURE_UNITS][4];final int[] samplers=new int[TEXTURE_UNITS];
        final boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST),
            srgb=GL11.glIsEnabled(GL30.GL_FRAMEBUFFER_SRGB),discard=GL11.glIsEnabled(GL30.GL_RASTERIZER_DISCARD),
            stencil=GL11.glIsEnabled(GL11.GL_STENCIL_TEST),coverage=GL11.glIsEnabled(GL13.GL_SAMPLE_ALPHA_TO_COVERAGE),
            logic=GL11.glIsEnabled(GL11.GL_COLOR_LOGIC_OP),depthMask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK),
            dither=GL11.glIsEnabled(GL11.GL_DITHER),polygonOffsetFill=GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL),
            polygonOffsetLine=GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_LINE),polygonOffsetPoint=GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_POINT),
            sampleCoverage=GL11.glIsEnabled(GL13.GL_SAMPLE_COVERAGE),sampleMask=GL11.glIsEnabled(GL32.GL_SAMPLE_MASK);
        final int depthFunc=GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        final float[] clearColor=new float[4],blendColor=new float[4];final double clearDepth=GL11.glGetDouble(GL11.GL_DEPTH_CLEAR_VALUE);
        final boolean[] blends;final byte[][] masks;final int[][] factors;
        final ShaderInstance shader=RenderSystem.getShader();final Matrix4f projection=new Matrix4f(RenderSystem.getProjectionMatrix());
        final VertexSorting sorting=RenderSystem.getVertexSorting();
        State(int drawBuffers){
            GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX,scissorBox);GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygon);
            GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE,clearColor);GL11.glGetFloatv(EXTBlendColor.GL_BLEND_COLOR_EXT,blendColor);
            blends=new boolean[drawBuffers];masks=new byte[drawBuffers][4];factors=new int[drawBuffers][6];
            try(var stack=org.lwjgl.system.MemoryStack.stackPush()){
                var mask=stack.malloc(4);
                for(int i=0;i<drawBuffers;i++){
                    blends[i]=GL30.glIsEnabledi(GL11.GL_BLEND,i);
                    GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,i,mask);
                    mask.get(0,masks[i]);
                    int j=0;for(int parameter:BLEND_PARAMETERS)factors[i][j++]=blendInteger(parameter,i);
                }
            }
            for(int i=0;i<shaderTextures.length;i++)shaderTextures[i]=RenderSystem.getShaderTexture(i);
            for(int unit=0;unit<TEXTURE_UNITS;unit++){
                RenderSystem.activeTexture(GL13.GL_TEXTURE0+unit);
                textures[unit][0]=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);textures[unit][1]=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D);
                textures[unit][2]=GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP);textures[unit][3]=GL11.glGetInteger(GL30.GL_TEXTURE_BINDING_2D_ARRAY);
                samplers[unit]=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,unit);
            }
            RenderSystem.activeTexture(active);RenderSystem.getModelViewStack().pushMatrix();
        }
        public void close(){
            var current=RenderSystem.getShader();if(current!=null)current.clear();
            RenderSystem.setShader(()->shader);GL20.glUseProgram(program);
            RenderSystem.getModelViewStack().popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(projection,sorting);
            for(int i=0;i<shaderTextures.length;i++)RenderSystem.setShaderTexture(i,shaderTextures[i]);
            for(int unit=0;unit<TEXTURE_UNITS;unit++){
                RenderSystem.activeTexture(GL13.GL_TEXTURE0+unit);RenderSystem.bindTexture(textures[unit][0]);
                GL11.glBindTexture(GL12.GL_TEXTURE_3D,textures[unit][1]);GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,textures[unit][2]);
                GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY,textures[unit][3]);GL33.glBindSampler(unit,samplers[unit]);
            }
            RenderSystem.activeTexture(active);BufferUploader.invalidate();GL30.glBindVertexArray(vao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,arrayBuffer);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            RenderSystem.depthMask(depthMask);RenderSystem.depthFunc(depthFunc);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
            if(scissor)RenderSystem.enableScissor(scissorBox[0],scissorBox[1],scissorBox[2],scissorBox[3]);else RenderSystem.disableScissor();
            enabled(GL30.GL_FRAMEBUFFER_SRGB,srgb);enabled(GL30.GL_RASTERIZER_DISCARD,discard);enabled(GL11.GL_STENCIL_TEST,stencil);
            enabled(GL13.GL_SAMPLE_ALPHA_TO_COVERAGE,coverage);enabled(GL11.GL_COLOR_LOGIC_OP,logic);
            enabled(GL11.GL_DITHER,dither);enabled(GL11.GL_POLYGON_OFFSET_FILL,polygonOffsetFill);
            enabled(GL11.GL_POLYGON_OFFSET_LINE,polygonOffsetLine);enabled(GL11.GL_POLYGON_OFFSET_POINT,polygonOffsetPoint);
            enabled(GL13.GL_SAMPLE_COVERAGE,sampleCoverage);enabled(GL32.GL_SAMPLE_MASK,sampleMask);
            RenderSystem.clearColor(clearColor[0],clearColor[1],clearColor[2],clearColor[3]);RenderSystem.clearDepth(clearDepth);
            GL14.glBlendColor(blendColor[0],blendColor[1],blendColor[2],blendColor[3]);
            if(blends[0])RenderSystem.enableBlend();else RenderSystem.disableBlend();
            int[] f=factors[0];RenderSystem.blendFuncSeparate(f[0],f[1],f[2],f[3]);GL20.glBlendEquationSeparate(f[4],f[5]);
            RenderSystem.colorMask(masks[0][0]!=0,masks[0][1]!=0,masks[0][2]!=0,masks[0][3]!=0);
            for(int i=0;i<blends.length;i++){
                if(blends[i])GL30.glEnablei(GL11.GL_BLEND,i);else GL30.glDisablei(GL11.GL_BLEND,i);
                GL30.glColorMaski(i,masks[i][0]!=0,masks[i][1]!=0,masks[i][2]!=0,masks[i][3]!=0);f=factors[i];setBlend(i,f[0],f[1],f[2],f[3],f[4],f[5]);
            }
            if(polygon[0]==polygon[1])GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,polygon[0]);
            else {GL11.glPolygonMode(GL11.GL_FRONT,polygon[0]);GL11.glPolygonMode(GL11.GL_BACK,polygon[1]);}
        }
        private static void enabled(int capability,boolean value){if(value)GL11.glEnable(capability);else GL11.glDisable(capability);}
    }
}
