package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;

/** Shared owned colour/feedback branch. The RGB matrix keeps the
 * 76B2A0/779FB0 controls/order with explicit MC luminance, and D518 is the
 * actual health-overlay shader. Source row5/7 have a bounded MC display policy.
 * MC supplies the viewport and an untextured health mask.
 * The original world's grading stack and unrelated health HUD are
 * not inputs to this skill. All construction/drawing remains gated.
 */
final class NativeSolarMcColourFeedback implements AutoCloseable {
    private static final String[] NEUTRAL_ROWS={"65:4:vec4","65:5:vec4","65:6:vec4","65:22:vec4","65:7:vec4","65:8:vec4","65:9:vec4","65:10:vec4","65:11:vec4","65:12:vec4","65:13:vec4","65:14:vec4"};
    /** Host values are explicit:4 is the captured245048 contrast setting at
     * RVA297C97C, not a claimed BSS default. Vignette baseline matches the
     * owned neutral screen profile; its centre/shape is the MC viewport.
     */
    record Settings(float contrastResponse,float vignetteLow,float vignetteHigh) {
        Settings {
            if(!Float.isFinite(contrastResponse)||!Float.isFinite(vignetteLow)||!Float.isFinite(vignetteHigh)
                    ||vignetteHigh<=vignetteLow)throw new IllegalArgumentException("Actual MC colour settings required");
        }
        static Settings mc(){return new Settings(4.0f,0.8f,1.3f);}
    }
    record Parameters(float[] colourMatrix,boolean colourActive,Map<String,float[]> overlayProviders,
                      float[] sourceRow5,float[] sourceRow7) {
        Parameters {
            colourMatrix=colourMatrix.clone();overlayProviders=java.util.Collections.unmodifiableMap(overlayProviders);
            sourceRow5=sourceRow5.clone();sourceRow7=sourceRow7.clone();
        }
    }
    record Result(NativeSolarMcFrameTargets.Target colour,
                  NativeSolarMcFrameTargets.Target multiplier,NativeSolarMcFrameTargets.Target additive,
                  Parameters parameters) {}
    private static final float EPSILON=Float.intBitsToFloat(0x38D1B717);
    private final NativeSolarMaterialGl device;
    private final NativeSolarOriginalMath originalMath;
    private final NativeSolarFloatMath scalarMath;
    private final NativeSolarSourceAssets.Stage overlayVertex,overlayPixel;
    private final NativeSolarMaterialGl.RasterPipeline overlayPipeline;
    private final int compositionProgram,uScene,uMultiplier,uAdditive,uViewport,uColourMatrix,uColourActive,uSourceRow5,uSourceRow7;
    private boolean closed;

    NativeSolarMcColourFeedback(NativeSolarSourceAssets assets,NativeSolarMaterialGl actualDevice,
                               NativeSolarOriginalMath math,NativeSolarFloatMath scalarMath) throws IOException {
        device=Objects.requireNonNull(actualDevice);originalMath=Objects.requireNonNull(math);
        this.scalarMath=Objects.requireNonNull(scalarMath);
        overlayVertex=assets.stage("80C0D518","Vertex");overlayPixel=assets.stage("80C0D518","Pixel");
        // Retain the actual matrix consumer as a source dependency. Its first
        //three dot products are applied directly to MC display RGB below;
        //the absent original world-grading CB7 list contributes no rows.
        assets.stage("80C0D2F5","Vertex");assets.stage("80C0D2F5","Pixel");
        overlayPipeline=device.createRaster(assets.stageText("80C0D518","Vertex"),assets.stageText("80C0D518","Pixel"));
        compositionProgram=device.hostRasterProgram(COMPOSITE_VERTEX,COMPOSITE_PIXEL);
        uScene=GL20.glGetUniformLocation(compositionProgram,"Scene");
        uMultiplier=GL20.glGetUniformLocation(compositionProgram,"Multiplier");
        uAdditive=GL20.glGetUniformLocation(compositionProgram,"Additive");
        uViewport=GL20.glGetUniformLocation(compositionProgram,"Viewport");
        uColourMatrix=GL20.glGetUniformLocation(compositionProgram,"ColourMatrix");
        uColourActive=GL20.glGetUniformLocation(compositionProgram,"ColourActive");
        uSourceRow5=GL20.glGetUniformLocation(compositionProgram,"SourceRow5");
        uSourceRow7=GL20.glGetUniformLocation(compositionProgram,"SourceRow7");
    }

    /** Call once after world/light/particle composition and before presenting
     * the completed frame. The caller chooses ordering with the owned LUT and
     * radial passes; this method does not resample clocks or change work state.
     */
    Result frame(NativeSolarMcScreenFrame.Frame screens,
                 NativeSolarMcFrameBindings.Frame frame,
                 NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target input,Settings settings) {
        if(closed)throw new IllegalStateException("Retired grenade colour renderer");
        if(input.width()!=frame.camera().width()||input.height()!=frame.camera().height())
            throw new IllegalArgumentException("Colour input and MC camera must share a viewport");
        Parameters parameters=collect(screens,frame.camera(),settings,scalarMath);

        int w=targets.width(),h=targets.height();
        var multiplier=targets.createTarget("solar_feedback_multiplier",w,h,GL30.GL_RGBA16F);
        var additive=targets.createTarget("solar_feedback_additive",w,h,GL30.GL_RGBA16F);
        var mask=targets.createTarget("mc_feedback_untextured_mask",1,1,GL11.GL_RGBA8);
        var empty=targets.createTarget("mc_feedback_absent_health_hud",1,1,GL11.GL_RGBA8);
        targets.clear(mask,new float[]{1,1,1,1});targets.clear(empty,new float[4]);
        Map<String,Object> resources=new HashMap<>(targets.resources());
        texture(resources,"65:0:texture",mask);texture(resources,"65:1:texture",empty);texture(resources,"65:2:texture",empty);
        var providers=NativeRenderBindings.duringBind(frame.scalarProviders(),parameters.overlayProviders());
        var vertex=NativeSolarOwnedMaterialBindings.bindActual(overlayVertex.prepared(),
                providers,frame.vertexBuffers(),resources,originalMath,new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(false,-1));
        var pixel=NativeSolarOwnedMaterialBindings.bindActual(overlayPixel.prepared(),
                providers,frame.pixelBuffers(),resources,originalMath,new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(true,0));
        var mrt=targets.framebuffer(List.of(multiplier,additive),false);
        rasterState(w,h,2);device.bindRaster(overlayPipeline,vertex,pixel);
        // D518's original VS uses vertex_id to generate the four strip corners.
        device.drawArrays(targets.fullscreenVao(),mrt,GL11.GL_TRIANGLE_STRIP,0,4,1);
        device.sourceWriteReadBarrier(GL42.GL_FRAMEBUFFER_BARRIER_BIT|GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
        var output=targets.createTarget("solar_colour_feedback",w,h,GL30.GL_RGBA16F);
        if(input.view().storage().equals(output.view().storage()))throw new IllegalArgumentException("Colour feedback input aliases output");
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,output.framebuffer().framebuffer());rasterState(w,h,1);
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(compositionProgram);GL30.glBindVertexArray(targets.fullscreenVao());
        sample(uScene,0,input);sample(uMultiplier,1,multiplier);sample(uAdditive,2,additive);
        GL20.glUniform2f(uViewport,w,h);
        GL20.glUniformMatrix4fv(uColourMatrix,false,parameters.colourMatrix());
        // Matrix-only flashes lack the additive LUT draw. Limit their RGB
        // lift separately on LDR hosts and never apply both conversions.
        int gradeMode=!parameters.colourActive()?0:targets.displayEncodedColour()&&screens.colour()==null?2:1;
        GL20.glUniform1i(uColourActive,gradeMode);
        GL20.glUniform4fv(uSourceRow5,parameters.sourceRow5());
        GL20.glUniform4fv(uSourceRow7,parameters.sourceRow7());
        GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);GL20.glUseProgram(0);
        device.sourceWriteReadBarrier(GL42.GL_FRAMEBUFFER_BARRIER_BIT|GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
        return new Result(output,multiplier,additive,parameters);
    }

    @NativeRenderLayout.FrameEntry
    static Parameters collect(NativeSolarMcScreenFrame.Frame screens,
                              NativeSolarMcFrame camera,
                              Settings settings,NativeSolarFloatMath math) {
        Objects.requireNonNull(screens);
        var screenParameters=NativeSolarScreenColourParameters.collect(screens.effects(),settings.contrastResponse(),settings.vignetteLow(),settings.vignetteHigh(),math);
        // Current admitted effects do not enable this separate native mask
        // provider. Check the gated result, not inactive nonzero source data.
        var secondary=screenParameters.sourceRows8to11();
        for(int lane=0;lane<12;lane++)if(secondary[lane]!=0)throw new IllegalArgumentException("Active source secondary colour mask has no MC provider");
        float[] shape=screenParameters.shape();float[] sourceRow7=screenParameters.sourceRow7();
        Map<String,float[]> providers=new HashMap<>();
        float w=camera.width(),h=camera.height();
        ellipse(providers,41,0,w,h,shape[2],shape[3],shape[0],shape[1],shape[4],shape[5],screenParameters.vignetteHigh(),screenParameters.vignetteLow(),sourceRow7[2]);
        // MC health context: black vignette, no global hurt/death textures,
        //no global colour wash, no external overlay, no extra screen fading.
        vector(providers,"65:2:vec4",w,h,1/w,1/h);
        vector(providers,"65:3:vec4",0,0,0,1);
        for(String key:NEUTRAL_ROWS)vector(providers,key,0,0,0,0);
        vector(providers,"65:21:vec4",0.5f,0.5f,0.5f,0);
        scalar(providers,"65:80:float",1);
        ellipse(providers,65,15,w,h,1,1,0,0,0,0,1,0,0);
        ellipse(providers,65,23,w,h,1,1,0,0,0,0,1,0,0);
        // 31C2 feedback curves belong to the native recipient presentation
        // queues. Sampling a curve does not authorize a health-HUD draw for
        // the caster. The previous projection of every feedback origin into
        // D518 rows7..14 fabricated that recipient and its screen geometry.
        // Only actual Work23 screen parameters enter this compositor.
        return new Parameters(screenParameters.colourMatrix(),screenParameters.colourActive(),providers,screenParameters.sourceRow5(),sourceRow7);
    }

    /** Exact769DC0 scalar grouping. Row0.zw are immutable(1,1), not(0,1). */
    private static void ellipse(Map<String,float[]> p,int scope,int start,float width,float height,
                                float innerX,float innerY,float outerX,float outerY,float offsetX,float offsetY,
                                float high,float low,float strength) {
        float halfX=width*0.5f,halfY=height*0.5f;
        float x=Math.max(1,halfX*innerX),y=Math.max(1,halfY*innerY);
        float ox=halfX*outerX,oy=halfY*outerY;
        if(ox<0)ox=Math.max(halfX-x,0);if(oy<0)oy=Math.max(halfY-y,0);
        float xx=x*x,yy=y*y;
        vector(p,scope+":"+start+":vec4",halfX*offsetX+halfX,halfY*offsetY+halfY,1,1);
        vector(p,scope+":"+(start+1)+":vec4",yy,xx,yy*ox,xx*oy);
        scalar(p,scope+":"+((start+2)*4)+":float",(xx*oy)*oy+(yy*ox)*ox-yy*xx);
        vector(p,scope+":"+(start+3)+":vec4",1/(ox+x),1/(oy+y),1/Math.max(ox,EPSILON),1/Math.max(oy,EPSILON));
        float inv=1/Math.max(high-low,EPSILON);
        vector(p,scope+":"+(start+4)+":vec4",inv,-low*inv,-strength,1);
    }
    private static void rasterState(int w,int h,int colors) {
        GL11.glViewport(0,0,w,h);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_STENCIL_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);
        GL11.glDepthMask(false);for(int i=0;i<colors;i++){GL30.glDisablei(GL11.GL_BLEND,i);GL30.glColorMaski(i,true,true,true,true);}
    }
    private void sample(int key,int unit,NativeSolarMcFrameTargets.Target target) {
        GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);GL33.glBindSampler(unit,0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,target.view().texture());GL20.glUniform1i(key,unit);
    }
    private static void texture(Map<String,Object> p,String key,NativeSolarMcFrameTargets.Target value) {
        p.put(key,new NativeSolarOwnedMaterialBindings.SourceResourceView("2D","float",value.view()));
    }
    private static void vector(Map<String,float[]> p,String key,float x,float y,float z,float w){p.put(key,new float[]{x,y,z,w});}
    private static void scalar(Map<String,float[]> p,String key,float value){vector(p,key,value,value,value,value);}

    @Override public void close(){closed=true;}

    private static final String COMPOSITE_VERTEX="""
        #version 430 core
        void main(){vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(p*2.0-1.0,0.0,1.0);}
        """;
    static String mcSourceFilterShader(){return COMPOSITE_PIXEL;}
    private static final String COMPOSITE_PIXEL="""
        #version 430 core
        uniform sampler2D Scene,Multiplier,Additive;
        uniform mat4 ColourMatrix;
        uniform vec4 SourceRow5,SourceRow7;
        uniform vec2 Viewport;
        uniform int ColourActive;
        layout(location=0)out vec4 Result;
        // MC display policy, not original names/semantics of these source rows:
        // row5.xyz = gain/threshold/pixel radius; row7.xy adds per-axis radius.
        // Rec709 luminance preserves the actual scene hue in the bright pass.
        vec3 mcSourceBright(vec2 uv){vec3 c=texture(Scene,uv).rgb;
          float l=dot(c,vec3(0.2126,0.7152,0.0722));
          return c*(max(l-SourceRow5.y,0.0)/max(l,1e-8));}
        vec3 mcSourceFilter(vec2 uv,vec3 original){
          if(SourceRow5.x<=0.0)return original;
          vec2 radius=max(vec2(SourceRow5.z)+SourceRow7.xy,vec2(0));
          if(all(lessThanEqual(radius,vec2(0))))return original;
          vec2 d=radius/Viewport;vec3 sum=mcSourceBright(uv)*4.0;
          sum+=(mcSourceBright(uv+vec2(d.x,0))+mcSourceBright(uv-vec2(d.x,0))
              +mcSourceBright(uv+vec2(0,d.y))+mcSourceBright(uv-vec2(0,d.y)))*2.0;
          sum+=mcSourceBright(uv+d)+mcSourceBright(uv-d)
              +mcSourceBright(uv+vec2(d.x,-d.y))+mcSourceBright(uv+vec2(-d.x,d.y));
          return original+SourceRow5.x*(sum/16.0);}
        void main(){vec2 uv=gl_FragCoord.xy/Viewport;vec4 source=texture(Scene,uv);vec3 colour=mcSourceFilter(uv,source.rgb);
          // D2F5 mode1: saturation follows each matrix dot product. The
          // original CB7 world-grade list is absent in this MC skill adapter.
          if(ColourActive!=0){
            vec3 grade=(ColourMatrix*vec4(colour,1.0)).rgb;
            colour=clamp(grade,vec3(0),vec3(1));
            if(ColourActive==2){
              // Keep the original gain, cross-channel terms, negative
              // offsets and downstream vignette. A positive offset (e.g.
              // 80C2FCCE) alone can saturate the entire sky. Only its
              // additional light uses the MC quarter-coverage shoulder.
              vec3 lift=max(ColourMatrix[3].rgb,vec3(0));
              float peak=max(lift.r,max(lift.g,lift.b));
              vec3 unlit=clamp(grade-lift,vec3(0),vec3(1));
              colour=mix(unlit,colour,1.0/(1.0+4.0*peak));
            }
          }
          colour=colour*texture(Multiplier,uv).rgb+texture(Additive,uv).rgb;
          Result=vec4(colour,source.a);}
        """;
}
