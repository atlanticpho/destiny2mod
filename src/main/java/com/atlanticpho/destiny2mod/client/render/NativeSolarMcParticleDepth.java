package com.atlanticpho.destiny2mod.client.render;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL43;

/** Real MC depth transport for the retained source passes. Radial half RG
 * and quarter max/min/mean/relative-mean are separate layouts.
 * Pass-specific t10 selection remains with its actual consumer.
 * every authored particle depth-fade formula remains in the original shader.
 */
final class NativeSolarMcParticleDepth implements AutoCloseable {
    private int program,halfProgram,rasterProgram;
    NativeSolarMcParticleDepth(NativeSolarMaterialGl device){
        program=device.hostComputeProgram(SOURCE);halfProgram=device.hostComputeProgram(HALF_SOURCE);
        rasterProgram=device.hostRasterProgram(RASTER_VERTEX,RASTER_PIXEL);
    }
    /** 18E7C00/D345 selects the farthest of four raw depth taps. Native
     * reversed-depth min becomes MC forward-depth max. Each level uses its
     * actual input/output ratio, including odd and one-pixel dimensions.
     */
    NativeSolarMcFrameTargets.Target halfRaster(NativeSolarMcFrameTargets targets) {
        return downsampleRaster(targets,targets.hardwareDepth(),"particle_half_raster_depth");
    }
    /** A captured hand pass supplies its own real raster depth. It does not
     * replace the original world-depth samples used by radial effects. */
    NativeSolarMcFrameTargets.Target handHalfRaster(NativeSolarMcFrameTargets targets) {
        return downsampleRaster(targets,targets.rasterDepth(),"particle_half_raster_depth_raster");
    }
    NativeSolarMcFrameTargets.Target quarterRaster(NativeSolarMcFrameTargets targets) {
        return downsampleRaster(targets,halfRaster(targets),"particle_quarter_raster_depth");
    }
    private NativeSolarMcFrameTargets.Target downsampleRaster(NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target input,String name) {
        var output=rasterStorage(targets,input,name);int width=output.width(),height=output.height();
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,output.framebuffer().framebuffer());
        GL11.glDrawBuffer(GL11.GL_NONE);GL11.glViewport(0,0,width,height);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDisable(GL11.GL_STENCIL_TEST);GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_FILL);GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(GL11.GL_ALWAYS);GL11.glDepthMask(true);
        GL20.glStencilMaskSeparate(GL11.GL_FRONT,-1);GL20.glStencilMaskSeparate(GL11.GL_BACK,-1);
        GL30.glClearBufferfi(GL30.GL_DEPTH_STENCIL,0,1,0);
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(rasterProgram);
        bind(rasterProgram,"RawDepth",0,input);
        GL20.glUniform2i(GL20.glGetUniformLocation(rasterProgram,"InputSize"),input.width(),input.height());
        GL20.glUniform2i(GL20.glGetUniformLocation(rasterProgram,"OutputSize"),width,height);
        GL30.glBindVertexArray(targets.fullscreenVao());GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);GL20.glUseProgram(0);
        return output;
    }
    private static NativeSolarMcFrameTargets.Target rasterStorage(NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target input,String name){
        return targets.createTarget(name,Math.max(1,(input.width()&0xffff)>>>1),Math.max(1,(input.height()&0xffff)>>>1),GL30.GL_DEPTH32F_STENCIL8);
    }
    private static NativeSolarMcFrameTargets.Target reducedStorage(NativeSolarMcFrameTargets targets,boolean quarter){
        int shift=quarter?2:1;
        return targets.createTarget(quarter?"quarter_max_min_mean_relative_depth":"radial_half_min_max_depth",
                Math.max(1,(targets.width()&0xffff)>>>shift),Math.max(1,(targets.height()&0xffff)>>>shift),quarter?GL30.GL_RGBA16F:GL30.GL_RG16F);
    }
    void prepareTargets(NativeSolarMcFrameTargets targets,boolean quarter){
        var half=rasterStorage(targets,targets.hardwareDepth(),"particle_half_raster_depth");
        if(quarter)rasterStorage(targets,half,"particle_quarter_raster_depth");
        reducedStorage(targets,quarter);
    }
    /** Original radial input has two lanes at half resolution. This MC scene
     * transport never aliases the separate volumetric coverage layout. */
    NativeSolarMcFrameTargets.Target halfMinMax(NativeSolarMcFrameTargets targets) {
        var output=reducedStorage(targets,false);int w=output.width(),h=output.height();
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(halfProgram);
        bind(halfProgram,"RawDepth",0,targets.hardwareDepth());
        GL20.glUniform4fv(GL20.glGetUniformLocation(halfProgram,"ProjectionDepth"),targets.depthProjection());
        GL20.glUniform2i(GL20.glGetUniformLocation(halfProgram,"SceneSize"),targets.width(),targets.height());
        GL20.glUniform2i(GL20.glGetUniformLocation(halfProgram,"OutputSize"),w,h);
        GL42.glBindImageTexture(0,output.view().texture(),0,false,0,GL15_WRITE_ONLY,GL30.GL_RG16F);
        GL43.glDispatchCompute((w+7)>>>3,(h+7)>>>3,1);
        GL42.glMemoryBarrier(GL42.GL_SHADER_IMAGE_ACCESS_BARRIER_BIT|GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
        GL20.glUseProgram(0);return output;
    }
    NativeSolarMcFrameTargets.Target reduce(NativeSolarMcFrameTargets targets) {
        var output=reducedStorage(targets,true);int w=output.width(),h=output.height();
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(program);
        bind(program,"RawDepth",0,targets.hardwareDepth());
        GL20.glUniform4fv(GL20.glGetUniformLocation(program,"ProjectionDepth"),targets.depthProjection());
        GL20.glUniform2i(GL20.glGetUniformLocation(program,"SceneSize"),targets.width(),targets.height());
        GL20.glUniform2i(GL20.glGetUniformLocation(program,"OutputSize"),w,h);
        GL42.glBindImageTexture(0,output.view().texture(),0,false,0,GL15_WRITE_ONLY,GL30.GL_RGBA16F);
        GL43.glDispatchCompute((w+7)>>>3,(h+7)>>>3,1);
        GL42.glMemoryBarrier(GL42.GL_SHADER_IMAGE_ACCESS_BARRIER_BIT|GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
        GL20.glUseProgram(0);return output;
    }
    private void bind(int selected,String uniform,int unit,NativeSolarMcFrameTargets.Target target) {
        GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);GL11.glBindTexture(GL11.GL_TEXTURE_2D,target.view().texture());
        org.lwjgl.opengl.GL33.glBindSampler(unit,0);
        GL20.glUniform1i(GL20.glGetUniformLocation(selected,uniform),unit);
    }
    @Override public void close(){program=halfProgram=rasterProgram=0;}
    private static final int GL15_WRITE_ONLY=0x88b9;
    private static final String RASTER_VERTEX="""
        #version 430
        void main(){vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(p*2.0-1.0,0.0,1.0);}
        """;
    private static final String RASTER_PIXEL="""
        #version 430
        uniform sampler2D RawDepth;
        uniform ivec2 InputSize,OutputSize;
        float sourceDepth(ivec2 at){
            // D3D Load outside the reverse-depth image returns0: the matching
            // host forward-depth transport is1, not a clamped edge sample.
            if(any(lessThan(at,ivec2(0)))||any(greaterThanEqual(at,InputSize)))return 1.0;
            return texelFetch(RawDepth,ivec2(at.x,InputSize.y-1-at.y),0).x;
        }
        void main(){
            vec2 at=vec2(gl_FragCoord.x,float(OutputSize.y)-gl_FragCoord.y)*vec2(InputSize)/vec2(OutputSize);
            float a=sourceDepth(ivec2(at+vec2(-0.5,-0.5))),b=sourceDepth(ivec2(at+vec2(0.5,-0.5)));
            float c=sourceDepth(ivec2(at+vec2(-0.5,0.5))),d=sourceDepth(ivec2(at+vec2(0.5,0.5)));
            gl_FragDepth=max(a,max(b,max(c,d)));
        }
        """;
    /** D32D/D33F use top-left source pixel centers and actual size ratios.
     * The host projection converts raw MC depth; source Load's absent reverse
     * depth zero becomes host forward depth one, including at odd dimensions.
     */
    private static final String DEPTH_TRANSPORT="""
        uniform sampler2D RawDepth;
        uniform ivec2 SceneSize,OutputSize;
        uniform vec4 ProjectionDepth;
        float rawAt(ivec2 at){
            if(any(lessThan(at,ivec2(0)))||any(greaterThanEqual(at,SceneSize)))return 1.0;
            return texelFetch(RawDepth,ivec2(at.x,SceneSize.y-1-at.y),0).x;
        }
        float linearAt(float raw){
            float ndc=raw*2.0-1.0;
            float z=(ndc*ProjectionDepth.w-ProjectionDepth.y)/(ProjectionDepth.x-ndc*ProjectionDepth.z);
            return abs(ProjectionDepth.z*z+ProjectionDepth.w);
        }
        vec4 rawQuad(vec2 at){
            return vec4(rawAt(ivec2(at+vec2(-0.5,-0.5))),rawAt(ivec2(at+vec2(0.5,-0.5))),
                        rawAt(ivec2(at+vec2(-0.5,0.5))),rawAt(ivec2(at+vec2(0.5,0.5))));
        }
        vec4 linearQuad(vec2 at){vec4 d=rawQuad(at);return vec4(linearAt(d.x),linearAt(d.y),linearAt(d.z),linearAt(d.w));}
        float quadMean(vec4 d){vec2 pairs=(d.xy+d.zw)*0.5;return (pairs.x+pairs.y)*0.5;}
        float quadMin(vec4 d){vec2 pairs=min(d.xy,d.zw);return min(pairs.x,pairs.y);}
        float quadMax(vec4 d){vec2 pairs=max(d.xy,d.zw);return max(pairs.x,pairs.y);}
        """;
    private static final String HALF_SOURCE="""
        #version 430
        layout(local_size_x=8,local_size_y=8)in;
        """+DEPTH_TRANSPORT+"""
        layout(rg16f,binding=0)writeonly uniform image2D MinMaxDepth;
        void main(){
            ivec2 outputAt=ivec2(gl_GlobalInvocationID.xy);
            if(any(greaterThanEqual(outputAt,OutputSize)))return;
            vec2 center=vec2(float(outputAt.x)+0.5,float(OutputSize.y-outputAt.y)-0.5);
            vec4 raw=rawQuad((center/vec2(OutputSize))*vec2(SceneSize));
            imageStore(MinMaxDepth,outputAt,vec4(linearAt(quadMin(raw)),linearAt(quadMax(raw)),0.0,0.0));
        }
        """;
    private static final String SOURCE="""
        #version 430
        layout(local_size_x=8,local_size_y=8)in;
        """+DEPTH_TRANSPORT+"""
        layout(rgba16f,binding=0)writeonly uniform image2D DepthStatistics;
        void main(){
            ivec2 outputAt=ivec2(gl_GlobalInvocationID.xy);
            if(any(greaterThanEqual(outputAt,OutputSize)))return;
            vec2 center=vec2(float(outputAt.x)+0.5,float(OutputSize.y-outputAt.y)-0.5);
            vec4 upperRight=linearQuad(((center+vec2(0.25,-0.25))/vec2(OutputSize))*vec2(SceneSize));
            vec4 upperLeft=linearQuad(((center+vec2(-0.25,-0.25))/vec2(OutputSize))*vec2(SceneSize));
            vec4 lowerLeft=linearQuad(((center+vec2(-0.25,0.25))/vec2(OutputSize))*vec2(SceneSize));
            vec4 lowerRight=linearQuad(((center+vec2(0.25,0.25))/vec2(OutputSize))*vec2(SceneSize));
            float mean=quadMean(upperLeft)+quadMean(upperRight);
            mean=quadMean(lowerLeft)+mean;mean=quadMean(lowerRight)+mean;mean*=0.25;
            float minimum=min(quadMin(upperLeft),min(quadMin(upperRight),min(quadMin(lowerRight),quadMin(lowerLeft))));
            float maximum=max(quadMax(upperLeft),max(quadMax(upperRight),max(quadMax(lowerLeft),quadMax(lowerRight))));
            imageStore(DepthStatistics,outputAt,vec4(maximum,minimum,mean,clamp((mean-minimum)/max(0.0001,maximum-minimum),0.0,1.0)));
        }
        """;
}
