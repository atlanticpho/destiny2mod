package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;

/** Original ripple slope on actual MC water geometry. This is a normal-input
 * bridge to the existing source light pass, not a replacement ocean material. */
final class NativeSolarMcWaterSurfaceReceiver implements AutoCloseable {
    private int program, sampler;
    private static final int[] DRAW_BUFFERS={GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1};
    private final MeshStream stream=new MeshStream((program,stride)->{
        GL20.glEnableVertexAttribArray(0); GL20.glVertexAttribPointer(0,3,GL11.GL_FLOAT,false,stride,0L);
        GL20.glEnableVertexAttribArray(1); GL20.glVertexAttribPointer(1,3,GL11.GL_FLOAT,false,stride,12L);
    });
    private final NativeSolarMaterialGl device;
    NativeSolarMcWaterSurfaceReceiver(NativeSolarMaterialGl device){this.device=device;}
    private static long lastFrame=Long.MIN_VALUE;
    private static int quads,drawn,slope,normal,rough;
    private static float[] mapping;

    void frame(NativeSolarMcWorldParticleFields.Water water, ClientLevel level,
                  NativeSolarMcSpace commonSpace, NativeSolarMcSharedBindings.Frame shared,
                  NativeSolarMcFrameTargets targets) {
        lastFrame=GuardianPoseSockets.frame();
        quads=drawn=slope=normal=rough=0;mapping=null;
        if (water == null || level == null) return;
        mapping=water.view().mapping();slope=water.slope().view().texture();
        var data=NativeSolarMcWaterSurfaceGeometry.capture(level,
                Minecraft.getInstance().getBlockRenderer(),commonSpace,mapping,stream);
        if(data==null)return;
        quads=data.remaining()/(6*24);
        create();
        GL30.glBindVertexArray(stream.upload(data,program,24));
        var output = targets.framebuffer(java.util.List.of(targets.normals(), targets.roughWorldNormals()), targets.rasterDepth());
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, output.framebuffer());
        GL11.glViewport(0, 0, targets.width(), targets.height());
        GL11.glEnable(GL11.GL_DEPTH_TEST); GL11.glDepthFunc(GL11.GL_LEQUAL); GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_STENCIL_TEST); GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_SCISSOR_TEST); GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);
        for (int i = 0; i < 2; i++) { GL30.glDisablei(GL11.GL_BLEND, i); GL30.glColorMaski(i, true, true, true, true); }
        GL20.glDrawBuffers(DRAW_BUFFERS);
        GL41.glBindProgramPipeline(0); GL20.glUseProgram(program);
        GL20.glUniformMatrix4fv(uniform("SourceClip"), false, shared.values().camera().sourceClipFromWorld());
        GL20.glUniform4fv(uniform("Mapping"), mapping);
        GL20.glUniform1i(uniform("SlopeSourceYFlipped"), water.slope().view().sourceYFlipped() ? 1 : 0);
        GL13.glActiveTexture(GL13.GL_TEXTURE0); GL11.glBindTexture(GL11.GL_TEXTURE_2D, water.slope().view().texture());
        GL33.glBindSampler(0, sampler); GL20.glUniform1i(uniform("Slope"), 0);
        int count = data.remaining() / 24;

        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, count);

        GL42.glMemoryBarrier(GL42.GL_FRAMEBUFFER_BARRIER_BIT | GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
        GL20.glUseProgram(0);
        drawn=count;normal=targets.normals().view().texture();rough=targets.roughWorldNormals().view().texture();
    }

    static Map<String, Object> snapshot() {
        if(lastFrame!=GuardianPoseSockets.frame())return Map.of();
        return Map.of("frame",lastFrame,"loadedWaterQuads",quads,"drawnVertices",drawn,"nativeSlopeTexture",slope,
                "sourceMapping",mapping==null?List.of():List.of(mapping[0],mapping[1],mapping[2],mapping[3]),
                "targetNormals",normal==0?List.of():List.of(normal,rough));
    }

    /** Link the complete host transport during the shared resource setup,
     * before a short paid effect can first encounter a shader error. */
    void prepare() { create(); }

    private void create() {
        if (program != 0) return;
        program = device.hostRasterProgram(VERTEX, PIXEL);
        stream.prepare(program,24);
        sampler = GL33.glGenSamplers();
        // Original final-water s6: descriptor index5/filter20/clamp3,
        // mip bias -.5. The produced field has exactly one native mip.
        GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_NEAREST);
        GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL33.glSamplerParameterf(sampler, GL14.GL_TEXTURE_LOD_BIAS, -.5f);
        GL33.glSamplerParameterf(sampler, GL12.GL_TEXTURE_MIN_LOD, 0f);
        GL33.glSamplerParameterf(sampler, GL12.GL_TEXTURE_MAX_LOD, Float.MAX_VALUE);
    }

    private int uniform(String name) { return GL20.glGetUniformLocation(program, name); }

    /** Reader arithmetic only; permits source/axis checks without MC or GL. */
    static float[] originalUv(float[] mapping, float sourceX, float sourceY, boolean framebufferY) {
        float u = (mapping[1] - sourceY) * mapping[3];
        float v = (mapping[0] - sourceX) * mapping[2];
        return new float[]{u, framebufferY ? 1f - v : v};
    }

    static float[] originalSlopeNormal(float encodedX, float encodedY) {
        float tangent = encodedX * 2f - 1f, bitangent = encodedY * 2f - 1f;
        // Actual selected source vertices32..35: N=+Z, T=+Y,
        // tangent.w=-1, hence cross(N,T)*w gives B=+X.
        float length = (float)Math.sqrt(bitangent * bitangent + tangent * tangent + 1f);
        return new float[]{bitangent / length, tangent / length, 1f / length};
    }

    @Override public void close() {
        if (sampler != 0) GL33.glDeleteSamplers(sampler);
        stream.close();
        program = sampler = 0;
        lastFrame=Long.MIN_VALUE;mapping=null;
    }

    private static final String VERTEX = """
        #version 430 core
        layout(location=0) in vec3 SourcePosition;
        layout(location=1) in vec3 SourceNormal;
        uniform mat4 SourceClip;
        out vec3 WorldPosition,Normal;
        void main(){WorldPosition=SourcePosition;Normal=SourceNormal;
          vec4 p=SourceClip*vec4(SourcePosition,1.0);
          gl_Position=vec4(p.xy,p.z*2.0-p.w,p.w);}
        """;
    private static final String PIXEL = """
        #version 430 core
        uniform sampler2D Slope;
        uniform vec4 Mapping;
        uniform bool SlopeSourceYFlipped;
        in vec3 WorldPosition,Normal;
        layout(location=0) out vec4 EncodedNormal;
        layout(location=1) out vec4 RoughWorldNormal;
        void main(){vec2 uv=(Mapping.xy-WorldPosition.xy).yx*Mapping.zw.yx;
          if(any(lessThan(uv,vec2(0)))||any(greaterThan(uv,vec2(1))))discard;
          if(SlopeSourceYFlipped)uv.y=1.0-uv.y;
          vec2 delta=texture(Slope,uv).xy*2.0-1.0;
          vec3 n=normalize(Normal+vec3(delta.y,delta.x,0.0));
          EncodedNormal=vec4(n*0.5+0.5,1.0);
          RoughWorldNormal=vec4(n*0.375+0.5,1.0);}
        """;
}
