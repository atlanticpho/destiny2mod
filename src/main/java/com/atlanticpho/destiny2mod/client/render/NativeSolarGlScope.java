package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL43;
import org.lwjgl.opengl.GL46;

/** Restores actual Minecraft GL state after the complete owned pass graph.
 * Only existing GL values are captured; no source camera/resource is invented.
 * Construction remains behind the same whole-skill device admission gate.
 */
final class NativeSolarGlScope implements AutoCloseable {
    private static final int GL_BLEND_COLOR=0x8005;
    // Reuse storage only, never state. Nested scopes cannot see an active
    // snapshot. Nothing in this pool owns a GL object or a resource manager.
    private static final class TextureUnit { int texture2D,texture3D,textureCube,textureBuffer,sampler; }
    private static final class BufferRange { int buffer;long offset,size; }
    private static final class ImageUnit { int texture,level,layer,access,format;boolean layered; }
    private static final class BlendTarget {
        boolean enabled,red,green,blue,alpha;
        int sourceRgb,destinationRgb,sourceAlpha,destinationAlpha,operationRgb,operationAlpha;
    }
    private static final class Slots {
        final List<TextureUnit> textures=new ArrayList<>();
        final List<BufferRange> buffers=new ArrayList<>();
        final BufferRange[] parameters={new BufferRange()};
        final List<ImageUnit> images=new ArrayList<>();
        final BlendTarget[] blendTargets=new BlendTarget[8];
        Slots(){for(int i=0;i<blendTargets.length;i++)blendTargets[i]=new BlendTarget();}
    }
    private static final ThreadLocal<Slots> SPARE=new ThreadLocal<>();
    private final Slots slots;
    private final int textureCount,bufferCount,imageCount;
    private record StencilFace(int function,int reference,int readMask,int writeMask,int fail,int depthFail,int pass) {}
    private static final int[] CAPABILITIES={GL11.GL_DEPTH_TEST,GL11.GL_STENCIL_TEST,GL11.GL_CULL_FACE,GL11.GL_SCISSOR_TEST,
        GL13.GL_SAMPLE_ALPHA_TO_COVERAGE,GL13.GL_MULTISAMPLE,GL32.GL_SAMPLE_MASK,GL32.GL_DEPTH_CLAMP,GL11.GL_LINE_SMOOTH,
        GL11.GL_POLYGON_OFFSET_FILL,GL11.GL_POLYGON_OFFSET_LINE,GL30.GL_FRAMEBUFFER_SRGB};
    private final int currentProgram,pipeline,drawFramebuffer,readFramebuffer,vao,activeTexture,copyWriteBuffer,genericSsbo,genericUniform,arrayBuffer,copyReadBuffer;
    private final int[] viewport=new int[4],scissor=new int[4],polygonMode=new int[2];
    private final float[] blendColor=new float[4];
    private final int depthFunction,cullMode,frontFace,sampleMask;
    private final boolean depthMask;
    private final boolean[] capabilities=new boolean[CAPABILITIES.length];
    private final float polygonFactor,polygonUnits,polygonClamp;
    private final boolean clampSupported;
    private final StencilFace front,back;
    private boolean closed;

    NativeSolarGlScope(int actualTextureUnitCount,int actualBufferSlotCount,int actualImageSlotCount) {
        if(actualTextureUnitCount<0 || actualBufferSlotCount<0 || actualImageSlotCount<0)
            throw new IllegalArgumentException("Actual source shader binding ranges required");
        currentProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);pipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);
        drawFramebuffer=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);readFramebuffer=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        vao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);activeTexture=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        copyWriteBuffer=GL11.glGetInteger(GL42.GL_COPY_WRITE_BUFFER_BINDING);genericSsbo=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        arrayBuffer=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);copyReadBuffer=GL11.glGetInteger(GL42.GL_COPY_READ_BUFFER_BINDING);
        GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX,scissor);
        GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygonMode);GL11.glGetFloatv(GL_BLEND_COLOR,blendColor);
        depthFunction=GL11.glGetInteger(GL11.GL_DEPTH_FUNC);depthMask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        cullMode=GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);frontFace=GL11.glGetInteger(GL11.GL_FRONT_FACE);
        sampleMask=GL30.glGetIntegeri(GL32.GL_SAMPLE_MASK_VALUE,0);
        for(int i=0;i<CAPABILITIES.length;i++)capabilities[i]=GL11.glIsEnabled(CAPABILITIES[i]);
        polygonFactor=GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_FACTOR);polygonUnits=GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_UNITS);
        clampSupported=GL.getCapabilities().OpenGL46;
        polygonClamp=clampSupported?GL11.glGetFloat(GL46.GL_POLYGON_OFFSET_CLAMP):0.0f;
        front=stencil(false);back=stencil(true);
        var spare=SPARE.get();
        if(spare!=null)SPARE.set(null);
        slots=spare==null?new Slots():spare;
        textureCount=actualTextureUnitCount;bufferCount=actualBufferSlotCount;imageCount=actualImageSlotCount;
        while(slots.textures.size()<textureCount)slots.textures.add(new TextureUnit());
        while(slots.buffers.size()<bufferCount)slots.buffers.add(new BufferRange());
        while(slots.images.size()<imageCount)slots.images.add(new ImageUnit());
        try {
            for(int unit=0;unit<textureCount;unit++){
                GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);
                var t=slots.textures.get(unit);
                t.texture2D=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                t.texture3D=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D);
                t.textureCube=GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP);
                t.textureBuffer=GL11.glGetInteger(GL31.GL_TEXTURE_BINDING_BUFFER);
                t.sampler=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,unit);
            }
        } finally { GL13.glActiveTexture(activeTexture); }
        genericUniform=GL11.glGetInteger(GL31.GL_UNIFORM_BUFFER_BINDING);
        for(int slot=0;slot<slots.parameters.length;slot++){
            var b=slots.parameters[slot];
            b.buffer=GL30.glGetIntegeri(GL31.GL_UNIFORM_BUFFER_BINDING,slot);
            if(b.buffer!=0){
                b.offset=GL32.glGetInteger64i(GL31.GL_UNIFORM_BUFFER_START,slot);
                b.size=GL32.glGetInteger64i(GL31.GL_UNIFORM_BUFFER_SIZE,slot);
            }
        }
        for(int slot=0;slot<bufferCount;slot++){
            var b=slots.buffers.get(slot);
            b.buffer=GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,slot);
            b.offset=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,slot);
            b.size=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,slot);
        }
        for(int slot=0;slot<imageCount;slot++){
            var i=slots.images.get(slot);
            i.texture=GL30.glGetIntegeri(GL42.GL_IMAGE_BINDING_NAME,slot);
            i.level=GL30.glGetIntegeri(GL42.GL_IMAGE_BINDING_LEVEL,slot);
            i.layered=GL30.glGetIntegeri(GL42.GL_IMAGE_BINDING_LAYERED,slot)!=0;
            i.layer=GL30.glGetIntegeri(GL42.GL_IMAGE_BINDING_LAYER,slot);
            i.access=GL30.glGetIntegeri(GL42.GL_IMAGE_BINDING_ACCESS,slot);
            i.format=GL30.glGetIntegeri(GL42.GL_IMAGE_BINDING_FORMAT,slot);
        }
        try(var stack=MemoryStack.stackPush()){
            var mask=stack.malloc(4);
            for(int target=0;target<slots.blendTargets.length;target++){
                GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,target,mask);
                var b=slots.blendTargets[target];
                b.enabled=GL30.glIsEnabledi(GL11.GL_BLEND,target);
                b.sourceRgb=GL30.glGetIntegeri(GL14.GL_BLEND_SRC_RGB,target);
                b.destinationRgb=GL30.glGetIntegeri(GL14.GL_BLEND_DST_RGB,target);
                b.sourceAlpha=GL30.glGetIntegeri(GL14.GL_BLEND_SRC_ALPHA,target);
                b.destinationAlpha=GL30.glGetIntegeri(GL14.GL_BLEND_DST_ALPHA,target);
                b.operationRgb=GL30.glGetIntegeri(GL20.GL_BLEND_EQUATION_RGB,target);
                b.operationAlpha=GL30.glGetIntegeri(GL20.GL_BLEND_EQUATION_ALPHA,target);
                b.red=mask.get(0)!=0;b.green=mask.get(1)!=0;b.blue=mask.get(2)!=0;b.alpha=mask.get(3)!=0;
            }
        }
    }

    private static StencilFace stencil(boolean back) {
        return new StencilFace(GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_FUNC:GL11.GL_STENCIL_FUNC),
            GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_REF:GL11.GL_STENCIL_REF),
            GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_VALUE_MASK:GL11.GL_STENCIL_VALUE_MASK),
            GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_WRITEMASK:GL11.GL_STENCIL_WRITEMASK),
            GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_FAIL:GL11.GL_STENCIL_FAIL),
            GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_PASS_DEPTH_FAIL:GL11.GL_STENCIL_PASS_DEPTH_FAIL),
            GL11.glGetInteger(back?GL20.GL_STENCIL_BACK_PASS_DEPTH_PASS:GL11.GL_STENCIL_PASS_DEPTH_PASS));
    }
    private static void restoreStencil(int face,StencilFace source) {
        GL20.glStencilFuncSeparate(face,source.function(),source.reference(),source.readMask());
        GL20.glStencilMaskSeparate(face,source.writeMask());GL20.glStencilOpSeparate(face,source.fail(),source.depthFail(),source.pass());
    }

    @Override public void close() {
        if(closed)return;
        for(int unit=0;unit<textureCount;unit++) {
            TextureUnit old=slots.textures.get(unit);GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,old.texture2D);GL11.glBindTexture(GL12.GL_TEXTURE_3D,old.texture3D);
            GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,old.textureCube);GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER,old.textureBuffer);GL33.glBindSampler(unit,old.sampler);
        }
        GL13.glActiveTexture(activeTexture);
        for(int slot=0;slot<slots.parameters.length;slot++){
            var old=slots.parameters[slot];
            if(old.buffer!=0&&old.size>0)GL30.glBindBufferRange(GL31.GL_UNIFORM_BUFFER,slot,old.buffer,old.offset,old.size);
            else GL30.glBindBufferBase(GL31.GL_UNIFORM_BUFFER,slot,old.buffer);
        }
        GL15.glBindBuffer(GL31.GL_UNIFORM_BUFFER,genericUniform);
        for(int slot=0;slot<bufferCount;slot++) {
            BufferRange old=slots.buffers.get(slot);
            if(old.buffer!=0 && old.size>0)GL30.glBindBufferRange(GL43.GL_SHADER_STORAGE_BUFFER,slot,old.buffer,old.offset,old.size);
            else GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,slot,old.buffer);
        }
        GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,genericSsbo);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,copyWriteBuffer);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,arrayBuffer);GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,copyReadBuffer);
        for(int slot=0;slot<imageCount;slot++) {
            ImageUnit old=slots.images.get(slot);GL42.glBindImageTexture(slot,old.texture,old.level,old.layered,old.layer,old.access,old.format);
        }
        for(int target=0;target<slots.blendTargets.length;target++) {
            BlendTarget old=slots.blendTargets[target];
            if(old.enabled)GL30.glEnablei(GL11.GL_BLEND,target);else GL30.glDisablei(GL11.GL_BLEND,target);
            org.lwjgl.opengl.GL40.glBlendFuncSeparatei(target,old.sourceRgb,old.destinationRgb,old.sourceAlpha,old.destinationAlpha);
            org.lwjgl.opengl.GL40.glBlendEquationSeparatei(target,old.operationRgb,old.operationAlpha);
            GL30.glColorMaski(target,old.red,old.green,old.blue,old.alpha);
        }
        GL14.glBlendColor(blendColor[0],blendColor[1],blendColor[2],blendColor[3]);GL32.glSampleMaski(0,sampleMask);
        GL11.glDepthFunc(depthFunction);GL11.glDepthMask(depthMask);GL11.glCullFace(cullMode);GL11.glFrontFace(frontFace);
        restoreStencil(GL11.GL_FRONT,front);restoreStencil(GL11.GL_BACK,back);
        GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,polygonMode[0]);
        if(clampSupported)GL46.glPolygonOffsetClamp(polygonFactor,polygonUnits,polygonClamp);else GL11.glPolygonOffset(polygonFactor,polygonUnits);
        for(int i=0;i<CAPABILITIES.length;i++)if(capabilities[i])GL11.glEnable(CAPABILITIES[i]);else GL11.glDisable(CAPABILITIES[i]);
        GL11.glViewport(viewport[0],viewport[1],viewport[2],viewport[3]);GL11.glScissor(scissor[0],scissor[1],scissor[2],scissor[3]);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,drawFramebuffer);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,readFramebuffer);
        GL30.glBindVertexArray(vao);GL20.glUseProgram(currentProgram);GL41.glBindProgramPipeline(pipeline);closed=true;
        SPARE.set(slots);
    }
}
