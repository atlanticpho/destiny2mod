package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;

/** Actual MC scene attachments for a complete grenade frame. The host surface
 * adapter reconstructs geometric normals from the captured scene depth. Vanilla
 * MC has no PBR material buffer. Its source-compatible world view uses a
 * nonmetal rough surface; the earlier accepted normal view stays separate.
 * None of these scene inputs replaces an authored grenade texture or program.
 * All textures and FBOs here have a single resize/reload lifetime.
 */
final class NativeSolarMcFrameTargets implements AutoCloseable {
    static final float[] CLEAR_BLACK={0,0,0,0};
    static final int[] CLEAR_UINT={0,0,0,0};
    private static final float[] CLEAR_DIFFUSE={1,0,0,0};
    record Target(String name,int width,int height,int format,NativeSolarMaterialGl.TextureView view,
                  NativeSolarMaterialGl.Framebuffer framebuffer) {}
    private final Map<String,Target> targets=new LinkedHashMap<>();
    private final Map<String,NativeSolarMaterialGl.Framebuffer> combinations=new HashMap<>();
    private final FrameTarget.Attachments owned=new FrameTarget.Attachments();
    private int width,height,depthFormat,sourceFramebuffer,sourceReadBuffer;
    private final int[] sourceDrawBuffers=new int[GL11.glGetInteger(GL20.GL_MAX_DRAW_BUFFERS)];
    private float[] depthProjection;
    private boolean displayEncodedColour;
    boolean displayEncodedColour(){return displayEncodedColour;}
    private Target diffuseFraction;
    private boolean hasOpaqueMaterial;
    private int surfaceProgram,compositionProgram,fullscreenVao,linearSampler;
    private Target scene,worldBeforeSolar,depthSample,depthRaster,normals,roughWorldNormals,surface,linearDepth,emptyAttractor,geometryClassification;

    private final int uHasOpaqueMaterial,uMode,uViewport,uDisplacementScale,uFieldOrigin,uFieldDistanceScale,uScreenColourStrength,uSceneDepth,uCharacterView,uInverseClip,uProjectionDepth,uEye;
    NativeSolarMcFrameTargets(NativeSolarMaterialGl device) { surfaceProgram=device.hostRasterProgram(SURFACE_VERTEX,SURFACE_PIXEL);compositionProgram=device.hostRasterProgram(SURFACE_VERTEX,COMPOSITION_PIXEL);
        uHasOpaqueMaterial=GL20.glGetUniformLocation(compositionProgram,"HasOpaqueMaterial");
        uMode=GL20.glGetUniformLocation(compositionProgram,"Mode");
        uViewport=GL20.glGetUniformLocation(compositionProgram,"Viewport");
        uDisplacementScale=GL20.glGetUniformLocation(compositionProgram,"DisplacementScale");
        uFieldOrigin=GL20.glGetUniformLocation(compositionProgram,"FieldOrigin");
        uFieldDistanceScale=GL20.glGetUniformLocation(compositionProgram,"FieldDistanceScale");
        uScreenColourStrength=GL20.glGetUniformLocation(compositionProgram,"ScreenColourStrength");
        uSceneDepth=GL20.glGetUniformLocation(surfaceProgram,"SceneDepth");
        uCharacterView=GL20.glGetUniformLocation(surfaceProgram,"CharacterView");
        uInverseClip=GL20.glGetUniformLocation(surfaceProgram,"InverseClip");
        uProjectionDepth=GL20.glGetUniformLocation(surfaceProgram,"ProjectionDepth");
        uEye=GL20.glGetUniformLocation(surfaceProgram,"Eye");
        for(int i=0;i<4;i++){
            String name=switch(i){case 0->"Base";case 1->"Effect";case 2->"Second";default->"BeforeEmission";};
            GL41.glProgramUniform1i(compositionProgram,GL20.glGetUniformLocation(compositionProgram,name),i);
        }
        GL41.glProgramUniform1i(compositionProgram,GL20.glGetUniformLocation(compositionProgram,"DiffuseFraction"),3);
    }

    /** Call within MaterialGl's saved complete-frame scope, before binding any
     * grenade target. Capture the current renderer's actual FBO, including an
     * installed shader renderer's FBO when it provides the same scene contract.
     */
    private NativeSolarMaterialGl.Framebuffer characterSurface;
    void prepareCharacterSurface(){
        characterSurface=framebuffer(List.of(normals,surface,linearDepth,roughWorldNormals,geometryClassification),false);
    }
    void capture(NativeSolarMcFrame camera) {capture(camera,false);}
    @NativeRenderLayout.FrameEntry
    void capture(NativeSolarMcFrame camera,boolean characterView) {
        int source=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        if(source==0)throw new IllegalStateException("A texture-backed MC scene framebuffer is required");
        int color=attachment(source,GL30.GL_COLOR_ATTACHMENT0),depth=attachment(source,GL30.GL_DEPTH_ATTACHMENT);
        if(color==0||depth==0)throw new IllegalStateException("MC scene color/depth attachments are absent");
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,depth);
        int format=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);
        int w=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH);
        int h=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
        if(w!=camera.width()||h!=camera.height()||!SceneDepth.supported(format))
            throw new IllegalStateException("MC captured projection and depth attachment differ");
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,color);
        int colourFormat=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);
        //Vanilla's normalized colour target is display RGB. Native emission
        //is exposed linear radiance. Float HDR hosts retain their own transfer.
        //This sRGB bridge is an explicit MC display policy, not native globals.
        displayEncodedColour=colourFormat==GL11.GL_RGBA8||colourFormat==GL11.GL_RGB8
                ||colourFormat==GL11.GL_RGBA||colourFormat==GL11.GL_RGB;
        if(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH)!=w
                ||GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT)!=h)
            throw new IllegalStateException("MC color/depth dimensions differ");
        for(int i=0;i<sourceDrawBuffers.length;i++)sourceDrawBuffers[i]=GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i);
        ensure(w,h,format);hasOpaqueMaterial=false;sourceFramebuffer=source;depthProjection=camera.mcDepthProjection();
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);
        sourceReadBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        captureHostColour(source);
        copy(scene,worldBeforeSolar);
        FrameTarget.blit(source,depthSample.framebuffer().framebuffer(),width,height,GL11.GL_DEPTH_BUFFER_BIT);
        FrameTarget.blit(source,depthRaster.framebuffer().framebuffer(),width,height,GL11.GL_DEPTH_BUFFER_BIT);
        if(SceneDepth.packed(format))FrameTarget.blit(source,depthRaster.framebuffer().framebuffer(),width,height,GL11.GL_STENCIL_BUFFER_BIT);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);GL11.glReadBuffer(sourceReadBuffer);
        reconstructSurface(camera,false,characterView);
    }

    // World session installation is already inside the complete saved GL scope.
    // Only shared surfaces are prepared. capture() still uses the actual draw
    // attachment, which can differ after a resize or Iris pipeline replacement.
    void prepareWorld(com.mojang.blaze3d.pipeline.RenderTarget main) {
        int depth=main.getDepthTextureId();
        if(depth<=0)return;
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,depth);
        int w=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH);
        int h=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
        int format=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);
        if(w<=0||h<=0||!SceneDepth.supported(format))return;
        ensure(w,h,format);
        framebuffer(List.of(normals,surface,linearDepth,roughWorldNormals),false);
    }
    void prepareViewport(int w,int h,int format) {
        ensure(w,h,format);
        createTarget("mc_solar_display_rgb",w,h,GL30.GL_RGBA16F);

    }
    private void ensure(int w,int h,int format) {
        if(width==w&&height==h&&depthFormat==format)return;
        closeTargets();width=w;height=h;depthFormat=format;
        scene=createTarget("scene",w,h,GL30.GL_RGBA16F);
        worldBeforeSolar=createTarget("world_before_solar",w,h,GL30.GL_RGBA16F);
        depthSample=createTarget("depth_sample",w,h,format);
        depthRaster=createTarget("depth_raster",w,h,format);
        normals=createTarget("surface_normals",w,h,GL30.GL_RGBA16F);
        roughWorldNormals=createTarget("source_rough_world_normals",w,h,GL30.GL_RGBA16F);
        surface=createTarget("surface_material",w,h,GL11.GL_RGBA8);
        linearDepth=createTarget("linear_depth",w,h,GL30.GL_R32F);
        emptyAttractor=createTarget("mc_external_attractor_empty",1,1,GL30.GL_RGBA32F);
        geometryClassification=createTarget("mc_ordinary_world_classification",w,h,GL30.GL_RGBA8UI);
        // World geometry is ordinary. Character canvases publish their own
        // coverage during the depth reconstruction pass, before particles.
        clearUnsigned(geometryClassification,CLEAR_UINT);
        // No external attractors have been registered by the MC host. This is
        // an actual empty accumulated field, not a substitute source asset.
        clear(emptyAttractor,CLEAR_BLACK);
        if(fullscreenVao==0)fullscreenVao=GL30.glGenVertexArrays();
    }

    /** Final world colour includes the hand draw performed after AFTER_LEVEL.
     * Preserve world depth samples for radial/post effects, but take the actual
     * hand raster depth for a source overlay on the posed first-person mesh.
     */
    @NativeRenderLayout.FrameEntry
    void captureCompletedColour() {
        int source=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        if(source==0)throw new IllegalStateException("A completed MC texture framebuffer is required");
        int colour=attachment(source,GL30.GL_COLOR_ATTACHMENT0),depth=attachment(source,GL30.GL_DEPTH_ATTACHMENT);
        if(colour==0||depth==0)throw new IllegalStateException("Completed MC scene colour/depth is absent");
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,colour);
        if(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH)!=width
                ||GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT)!=height)
            throw new IllegalStateException("Completed MC scene changed dimensions during one frame");
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,depth);
        if(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT)!=depthFormat)
            throw new IllegalStateException("Completed MC hand depth changed format during one frame");
        sourceFramebuffer=source;
        for(int i=0;i<sourceDrawBuffers.length;i++)sourceDrawBuffers[i]=GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);
        sourceReadBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        captureHostColour(source);
        FrameTarget.blit(source,depthRaster.framebuffer().framebuffer(),width,height,GL11.GL_DEPTH_BUFFER_BIT);
        if(SceneDepth.packed(depthFormat))FrameTarget.blit(source,depthRaster.framebuffer().framebuffer(),width,height,GL11.GL_STENCIL_BUFFER_BIT);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);GL11.glReadBuffer(sourceReadBuffer);
    }

    Target createTarget(String name,int w,int h,int format) {
        Target old=targets.get(name);
        if(old!=null) {
            if(old.width()!=w||old.height()!=h||old.format()!=format)
                throw new IllegalStateException("Target descriptor changed without resizing the frame");
            return old;
        }
        if(w<1||h<1)throw new IllegalArgumentException("Positive target dimensions required");
        int texture=owned.texture();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
        //Vanilla may report its unsized GL_DEPTH_COMPONENT internal format.
        //TexStorage only accepts sized formats. Retain the host's format via
        //the same mutable depth allocation instead of guessing a bit depth.
        if(format==GL11.GL_DEPTH_COMPONENT)
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,format,w,h,0,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,(java.nio.ByteBuffer)null);
        else GL42.glTexStorage2D(GL11.GL_TEXTURE_2D,1,format,w,h);
        FrameTarget.configure(GL11.GL_NEAREST,SceneDepth.supported(format));
        boolean unsigned=format==GL30.GL_R32UI||format==GL30.GL_RGBA8UI||format==GL30.GL_RGBA32UI;
        var view=new NativeSolarMaterialGl.TextureView(texture,GL11.GL_TEXTURE_2D,1,"2D",unsigned?"uint":"float",
                new int[4],new NativeSolarMaterialGl.StorageIdentity("texture",texture),true);
        int fbo=owned.framebuffer();GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,fbo);
        var attachment=new NativeSolarMaterialGl.Attachment(view,0,null);
        boolean depth=SceneDepth.supported(format);
        FrameTarget.attach(depth?SceneDepth.attachment(format)
                :GL30.GL_COLOR_ATTACHMENT0,texture);
        GL11.glDrawBuffer(depth?GL11.GL_NONE:GL30.GL_COLOR_ATTACHMENT0);
        try{FrameTarget.checkDraw();}catch(IllegalStateException error){throw new IllegalStateException("Incomplete MC grenade target="+name
                +" format=0x"+Integer.toHexString(format)+" size="+w+"x"+h+" GLerror=0x"+Integer.toHexString(GL11.glGetError()),error);}
        var framebuffer=new NativeSolarMaterialGl.Framebuffer(fbo,depth?List.of():List.of(attachment),depth?attachment:null,w,h);
        Target result=new Target(name,w,h,format,view,framebuffer);targets.put(name,result);return result;
    }

    NativeSolarMaterialGl.Framebuffer framebuffer(List<Target> colors,boolean depthTest) {
        return framebuffer(colors,depthTest?depthRaster:null);
    }
    /** The low-resolution source particle pass owns a matching quarter-size
     * depth attachment. It cannot attach the full-size world depth implicitly.
     */
    NativeSolarMaterialGl.Framebuffer framebuffer(List<Target> colors,Target actualDepth) {
        if(colors.isEmpty()||colors.size()>8)
            throw new IllegalArgumentException("One to eight colour attachments required");
        Target first=colors.getFirst();StringBuilder key=new StringBuilder(actualDepth==null?"color:":"depth:"+actualDepth.view().texture()+":");
        for(Target target:colors){if(target.width()!=first.width()||target.height()!=first.height())
                throw new IllegalArgumentException("MRT dimensions differ");key.append(target.view().texture()).append('/');}
        if(actualDepth!=null&&(!SceneDepth.supported(actualDepth.format())||first.width()!=actualDepth.width()||first.height()!=actualDepth.height()))
            throw new IllegalArgumentException("Color and actual depth attachment dimensions or format differ");
        var old=combinations.get(key.toString());if(old!=null)return old;
        int fbo=owned.framebuffer();GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,fbo);
        List<NativeSolarMaterialGl.Attachment> attachments=new ArrayList<>();int[] draws=new int[colors.size()];
        for(int i=0;i<colors.size();i++){
            var target=colors.get(i);draws[i]=GL30.GL_COLOR_ATTACHMENT0+i;
            FrameTarget.attach(draws[i],target.view().texture());
            attachments.add(new NativeSolarMaterialGl.Attachment(target.view(),0,null));
        }
        NativeSolarMaterialGl.Attachment depth=null;
        if(actualDepth!=null){depth=new NativeSolarMaterialGl.Attachment(actualDepth.view(),0,null);
            FrameTarget.attach(SceneDepth.attachment(actualDepth.format()),actualDepth.view().texture());}
        GL20.glDrawBuffers(draws);FrameTarget.checkDraw();
        var result=new NativeSolarMaterialGl.Framebuffer(fbo,attachments,depth,first.width(),first.height());
        combinations.put(key.toString(),result);return result;
    }

    Map<String,Object> resources() {
        Map<String,Object> result=new HashMap<>();put(result,"3:15:texture",depthSample);
        put(result,"3:18:texture",normals);put(result,"3:19:texture",surface);
        put(result,"3:23:texture",geometryClassification);
        put(result,"1:18:texture",emptyAttractor);put(result,"1:19:texture",emptyAttractor);
        return Map.copyOf(result);
    }
    Target scene(){return scene;}
    Target hardwareDepth(){return depthSample;}
    Target rasterDepth(){return depthRaster;}
    Target normals(){return normals;}
    Target roughWorldNormals(){return roughWorldNormals;}
    Target surface(){return surface;}
    /** Fraction of resolved colour that additional lights can illuminate. MC terrain
     * already in the captured scene starts at one. Clear only on the first native draw. */
    Target diffuseFractionForWrite(){
        if(!hasOpaqueMaterial){
            diffuseFraction=createTarget("opaque_diffuse_fraction",width,height,GL30.GL_R16F);
            clear(diffuseFraction,CLEAR_DIFFUSE);
            hasOpaqueMaterial=true;
        }
        return diffuseFraction;
    }
    Target linearDepth(){return linearDepth;}
    float[] depthProjection(){return depthProjection;}
    /** Mesh coverage writes the actual shared raster depth. Refresh sampling
     * and linear depth without erasing previously composed source normals or
     * surface rows from another live cast in this same frame.
     */
    void refreshRasterDepth(NativeSolarMcFrame camera) {
        FrameTarget.blit(depthRaster.framebuffer().framebuffer(),depthSample.framebuffer().framebuffer(),width,height,GL11.GL_DEPTH_BUFFER_BIT);
        reconstructSurface(camera,true,false);
    }
    int width(){return width;}
    int height(){return height;}
    int depthFormat(){return depthFormat;}
    int fullscreenVao(){return fullscreenVao;}
    static void put(Map<String,Object> resources,String key,Target target) {
        resources.put(key,new NativeSolarOwnedMaterialBindings.SourceResourceView("2D",target.view().scalarKind(),target.view()));
    }
    void clear(Target target,float[] rgba) {
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,target.framebuffer().framebuffer());
        GL30.glColorMaski(0,true,true,true,true);GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL30.glClearBufferfv(GL11.GL_COLOR,0,rgba);
    }
    void clearUnsigned(Target target,int[] rgba) {
        if(!target.view().scalarKind().equals("uint"))throw new IllegalArgumentException("Unsigned target required");
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,target.framebuffer().framebuffer());
        GL30.glColorMaski(0,true,true,true,true);GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL30.glClearBufferuiv(GL11.GL_COLOR,0,rgba);
    }
    void copy(Target source,Target destination) {
        if(source==destination)throw new IllegalArgumentException("A scene copy must not alias");
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source.framebuffer().framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,destination.framebuffer().framebuffer());
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL30.glBlitFramebuffer(0,0,source.width(),source.height(),0,0,destination.width(),destination.height(),
                GL11.GL_COLOR_BUFFER_BIT,GL11.GL_NEAREST);
    }
    void present(Target completed) {present(completed,false);}
    void present(Target completed,boolean preserveHdrHue) {
        present(completed,preserveHdrHue?Composition.HDR_HUE_ENCODE:Composition.DISPLAY_ENCODE);
    }
    void presentCharacter(Target completed){
        present(completed,Composition.MENU_HDR_ENCODE);
    }
    @NativeRenderLayout.FrameEntry
    private void present(Target completed,Composition encode) {
        if(displayEncodedColour) {
            var display=createTarget("mc_solar_display_rgb",width,height,GL30.GL_RGBA16F);
            compose(encode,completed,completed,null,display);completed=display;
        }
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,completed.framebuffer().framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,sourceFramebuffer);GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);
        try{GL30.glBlitFramebuffer(0,0,completed.width(),completed.height(),0,0,width,height,GL11.GL_COLOR_BUFFER_BIT,GL11.GL_NEAREST);}
        finally{GL20.glDrawBuffers(sourceDrawBuffers);}
    }

    /** Host composition of retained outputs. In particular a radial pass's
     * alpha is remaining scene transmission, not ordinary source opacity.
     * The displacement mode uses the source signed XY-pair encoding/scale.
     */
    enum Composition { ADD, TRANSMISSION, LIGHT, DISTORTION, FIELD_ORIGIN, BLOOM_EXTRACT, BLOOM_BLUR, BLOOM_COMPOSE, DISPLAY_DECODE, DISPLAY_ENCODE, EVENT_HDR_DISPLAY, LEGACY_EVENT_DISTORTION, SCREEN_HDR_DISPLAY, BLADE_SCREEN_READABILITY, HDR_HUE_ENCODE, BLOOM_WEIGHTED, MENU_HDR_ENCODE, FIELD_HDR_DISPLAY, BLOOM_DETAIL, LIGHT_DETAIL, SCREEN_ADDITION }
    /** The following colour-grade consumer expects display-range linear RGB.
     * Resolve a high-range source screen before that consumer can clip it.
     * Float HDR hosts retain their own transfer; source shaders are unchanged. */
    Target normalizedScreenHdr(Target hdr,float actualColourStrength) {
        if(!displayEncodedColour||!(actualColourStrength>0))return hdr;
        var output=createTarget("mc_screen_hdr_display_range",width,height,GL30.GL_RGBA16F);
        compose(Composition.SCREEN_HDR_DISPLAY,hdr,hdr,null,output,new float[3],1,null,actualColourStrength);

        return output;
    }
    /** A 0..1 host cannot display the raw 80C0D3F5 result. Use the
     * same quarter-frame flash coverage as impactScreenReadability, but
     * compress only positive light, measured against the actual input to
     * the additive draw. A zero LUT leaves the scene exactly unchanged.
     * Mutually exclusive with normalizedScreenHdr within this frame. */
    Target additiveScreenDisplay(Target before,Target added) {
        if(!displayEncodedColour)return added;
        var output=createTarget("mc_screen_hdr_display_range",width,height,GL30.GL_RGBA16F);
        compose(Composition.SCREEN_ADDITION,before,added,null,output);

        return output;
    }
    /** Map only light added above the captured linear world. A smooth shoulder
     * fits the added RGB ray into the available display range; terrain, sky and
     * pixels whose light decreased retain their original contrast. */
    Target fieldDisplay(Target hdr){
        if(!displayEncodedColour)return hdr;
        var output=createTarget("mc_field_hdr_display",width,height,GL30.GL_RGBA16F);
        compose(Composition.FIELD_HDR_DISPLAY,worldBeforeSolar,hdr,null,output);
        return output;
    }
    /** MC display coverage for transient high-gain impact screens.
     * Keep the completed actors, particles and world readable underneath the
     * fully executed native blur/grade. The source work and strength stay intact. */
    Target impactScreenReadability(Target beforeScreen,Target processed) {
        if(!displayEncodedColour)return processed;
        var output=createTarget("mc_blade_screen_readability",width,height,GL30.GL_RGBA16F);
        compose(Composition.BLADE_SCREEN_READABILITY,beforeScreen,processed,null,output);

        return output;
    }
    // Decoding consumes its input before presentation writes the same scratch.
    // The hand pass begins only after the world presentation has finished.
    private void captureHostColour(int source) {
        var input=displayEncodedColour?createTarget("mc_solar_display_rgb",width,height,GL30.GL_RGBA16F):scene;
        FrameTarget.blit(source,input.framebuffer().framebuffer(),width,height,GL11.GL_COLOR_BUFFER_BIT);
        if(displayEncodedColour)compose(Composition.DISPLAY_DECODE,input,input,null,scene);
    }

    /** MC display adaptation, not a recovered Destiny post process. Only
     * positive Solar energy above unit luminance contributes. Keep the actual
     * world/occlusion and perform glare before the first-person hand draw.
     * Radius/weights are explicit MC settings; source colours stay unchanged.
     */
    Target solarGlare(Target hdr) {return solarGlare(hdr,false);}
    Target solarGlare(Target hdr,boolean weighted) {
        return solarGlare(hdr,weighted,false);
    }
    Target solarGlare(Target hdr,boolean weighted,boolean detail) {
        return solarGlare(hdr,worldBeforeSolar,"mc_solar",weighted,detail&&displayEncodedColour);
    }
    /** A late source draw starts from the already presented world and hands.
     * Extract only its new HDR energy, so world glare is not applied twice. */
    Target solarGlare(Target hdr,Target baseline,String prefix) {
        return solarGlare(hdr,baseline,prefix,false,false);
    }
    private Target solarGlare(Target hdr,Target baseline,String prefix,boolean weighted,boolean detail) {
        int quarterW=Math.max(1,width/4),quarterH=Math.max(1,height/4);
        var extracted=createTarget(prefix+"_glare_extract",quarterW,quarterH,GL30.GL_RGBA16F);
        var near=createTarget(prefix+"_glare_near",quarterW,quarterH,GL30.GL_RGBA16F);
        var middle=createTarget(prefix+"_glare_middle",Math.max(1,width/8),Math.max(1,height/8),GL30.GL_RGBA16F);
        var wide=createTarget(prefix+"_glare_wide",Math.max(1,width/16),Math.max(1,height/16),GL30.GL_RGBA16F);
        var output=createTarget(prefix+"_hdr_display",width,height,GL30.GL_RGBA16F);
        compose(weighted?Composition.BLOOM_WEIGHTED:Composition.BLOOM_EXTRACT,baseline,hdr,null,extracted);
        compose(Composition.BLOOM_BLUR,baseline,extracted,null,near);
        compose(Composition.BLOOM_BLUR,baseline,near,null,middle);
        compose(Composition.BLOOM_BLUR,baseline,middle,null,wide);
        compose(detail?Composition.BLOOM_DETAIL:Composition.BLOOM_COMPOSE,hdr,near,wide,output,new float[3],1,null,0,baseline);
        return output;
    }
    void composeWorldLight(Target base,Target diffuse,Target specular,Target output,boolean aspectLight) {
        compose(aspectLight&&displayEncodedColour?Composition.LIGHT_DETAIL:Composition.LIGHT,base,diffuse,specular,output);
    }
    void compose(Composition mode,Target base,Target effect,Target second,Target output) {
        compose(mode,base,effect,second,output,new float[3]);
    }
    void compose(Composition mode,Target base,Target effect,Target second,Target output,float[] originShift) {
        compose(mode,base,effect,second,output,originShift,1);
    }
    void compose(Composition mode,Target base,Target effect,Target second,Target output,float[] originShift,float fieldDistanceScale) {
        compose(mode,base,effect,second,output,originShift,fieldDistanceScale,null);
    }
    /** The published legacy event adapter has its own height-based UV scale.
     * Keep it separate from the shared particle distortion policy. Its second
     * native output is retained as metadata, as in the existing MRT adapter. */
    void composeLegacyEventDistortion(Target base,Target effect,Target output,float viewportHeightScale) {
        if(!Float.isFinite(viewportHeightScale)||viewportHeightScale<0)
            throw new IllegalArgumentException("Published event distortion scale required");
        compose(Composition.LEGACY_EVENT_DISTORTION,base,effect,null,output,new float[3],1,
                new float[]{viewportHeightScale*output.height()/output.width(),viewportHeightScale});
    }
    private void compose(Composition mode,Target base,Target effect,Target second,Target output,float[] originShift,float fieldDistanceScale,float[] displacementScale) {
        compose(mode,base,effect,second,output,originShift,fieldDistanceScale,displacementScale,0);
    }
    private void compose(Composition mode,Target base,Target effect,Target second,Target output,float[] originShift,float fieldDistanceScale,float[] displacementScale,float screenColourStrength) {
        compose(mode,base,effect,second,output,originShift,fieldDistanceScale,displacementScale,screenColourStrength,null);
    }
    private void compose(Composition mode,Target base,Target effect,Target second,Target output,float[] originShift,float fieldDistanceScale,float[] displacementScale,float screenColourStrength,Target baseline) {
        if(originShift.length!=3)throw new IllegalArgumentException("Three-dimensional field origin required");
        if(base.view().texture()==output.view().texture()||effect.view().texture()==output.view().texture()
                ||second!=null&&second.view().texture()==output.view().texture()
                ||baseline!=null&&baseline.view().texture()==output.view().texture())
            throw new IllegalArgumentException("MC composition cannot sample its draw attachment");
        boolean lighting=mode==Composition.LIGHT||mode==Composition.LIGHT_DETAIL;
        if(lighting&&second==null)throw new IllegalArgumentException("Both source light outputs are required");
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,output.framebuffer().framebuffer());
        GL11.glViewport(0,0,output.width(),output.height());GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_STENCIL_TEST);GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);GL30.glDisablei(GL11.GL_BLEND,0);GL30.glColorMaski(0,true,true,true,true);
        GL11.glDepthMask(false);GL41.glBindProgramPipeline(0);GL20.glUseProgram(compositionProgram);GL30.glBindVertexArray(fullscreenVao);
        sample(0,base);sample(1,effect);
        if(second!=null)sample(2,second);
        if(baseline!=null)sample(3,baseline);
        if(lighting){
            GL20.glUniform1i(uHasOpaqueMaterial,hasOpaqueMaterial?1:0);
            if(hasOpaqueMaterial)sample(3,diffuseFraction);
        }
        GL20.glUniform1i(uMode,mode.ordinal());
        GL20.glUniform2f(uViewport,output.width(),output.height());
        GL20.glUniform2f(uDisplacementScale,
                displacementScale==null?0.1328125f:displacementScale[0],
                displacementScale==null?0.1328125f*width/height:displacementScale[1]);
        GL20.glUniform3fv(uFieldOrigin,originShift);
        GL20.glUniform1f(uFieldDistanceScale,fieldDistanceScale);
        GL20.glUniform1f(uScreenColourStrength,screenColourStrength);
        GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);GL20.glUseProgram(0);
    }
    private void sample(int unit,Target target) {
        if(linearSampler==0){linearSampler=GL33.glGenSamplers();
            GL33.glSamplerParameteri(linearSampler,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
            GL33.glSamplerParameteri(linearSampler,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
            GL33.glSamplerParameteri(linearSampler,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
            GL33.glSamplerParameteri(linearSampler,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);}
        GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);GL33.glBindSampler(unit,linearSampler);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,target.view().texture());
    }

    @NativeRenderLayout.FrameEntry
    private void reconstructSurface(NativeSolarMcFrame camera,boolean retainSurface,boolean characterView) {
        var target=characterSurface!=null?characterSurface:framebuffer(List.of(normals,surface,linearDepth,roughWorldNormals),false);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,target.framebuffer());GL11.glViewport(0,0,width,height);
        GL20.glDrawBuffers(retainSurface?new int[]{GL11.GL_NONE,GL11.GL_NONE,GL30.GL_COLOR_ATTACHMENT2}
                :characterSurface==null?new int[]{GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1,GL30.GL_COLOR_ATTACHMENT2,GL30.GL_COLOR_ATTACHMENT3}
                :new int[]{GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1,GL30.GL_COLOR_ATTACHMENT2,GL30.GL_COLOR_ATTACHMENT3,GL30.GL_COLOR_ATTACHMENT4});
        GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_STENCIL_TEST);GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDepthMask(false);
        for(int i=0;i<target.colors().size();i++){GL30.glDisablei(GL11.GL_BLEND,i);GL30.glColorMaski(i,true,true,true,true);}
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(surfaceProgram);GL30.glBindVertexArray(fullscreenVao);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);GL33.glBindSampler(0,0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,depthSample.view().texture());
        GL20.glUniform1i(uSceneDepth,0);
        GL20.glUniform1i(uCharacterView,characterView?1:0);
        GL20.glUniformMatrix4fv(uInverseClip,false,camera.mcInverseClipToSource());
        GL20.glUniform4fv(uProjectionDepth,camera.mcDepthProjection());
        GL20.glUniform4fv(uEye,camera.cameraSource());
        GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);GL20.glUseProgram(0);
    }
    private static int attachment(int fbo,int attachment) {
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,fbo);
        if(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE)!=GL11.GL_TEXTURE)return 0;
        return GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME);
    }
    private void closeTargets(){
        owned.close();
        characterSurface=null;
        targets.clear();
        combinations.clear();
        width=height=depthFormat=0;
    }
    @Override public void close(){closeTargets();
        if(linearSampler!=0)GL33.glDeleteSamplers(linearSampler);
        if(fullscreenVao!=0)GL30.glDeleteVertexArrays(fullscreenVao);surfaceProgram=compositionProgram=fullscreenVao=linearSampler=0;}

    private static final String SURFACE_VERTEX="""
        #version 430 core
        void main(){vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(p*2.0-1.0,0.0,1.0);}
        """;
    private static final String SURFACE_PIXEL="""
        #version 430 core
        uniform sampler2D SceneDepth;
        uniform mat4 InverseClip;
        uniform vec4 ProjectionDepth,Eye;
        layout(location=0)out vec4 Normal;
        layout(location=1)out vec4 Surface;
        layout(location=2)out float LinearDepth;
        layout(location=3)out vec4 RoughWorldNormal;
        layout(location=4)out uvec4 GeometryClassification;
        uniform bool CharacterView;
        vec3 world(ivec2 pixel,ivec2 size){
          // A one-texel axis has only one depth sample. Project that depth
          // along the adjacent ray to retain a nonzero screen-space tangent.
          float d=texelFetch(SceneDepth,clamp(pixel,ivec2(0),size-1),0).x;
          vec4 p=InverseClip*vec4((vec2(pixel)+0.5)/vec2(size)*2.0-1.0,d*2.0-1.0,1.0);return p.xyz/p.w;}
        vec3 tangent(ivec2 p,ivec2 size,vec3 c,ivec2 stepPixel){
          // Compare the shorter depth derivative only where both neighbours
          // exist. A clamped copy of the centre used to win at every edge.
          if(any(lessThan(p-stepPixel,ivec2(0))))return world(p+stepPixel,size)-c;
          if(any(greaterThanEqual(p+stepPixel,size)))return c-world(p-stepPixel,size);
          vec3 a=c-world(p-stepPixel,size),b=world(p+stepPixel,size)-c;
          return dot(a,a)<dot(b,b)?a:b;
        }
        void main(){ivec2 p=ivec2(gl_FragCoord.xy),size=textureSize(SceneDepth,0);float d=texelFetch(SceneDepth,p,0).x;
          vec3 c=world(p,size);
          vec3 n=cross(tangent(p,size,c,ivec2(1,0)),tangent(p,size,c,ivec2(0,1)));
          float length2=dot(n,n);if(length2>0.0)n*=inversesqrt(length2);if(dot(n,Eye.xyz-c)<0.0)n=-n;
          // MC adapter: the isolated portrait has only actor geometry. The
          // original 80A5E0DF t3.y bit 5 test excludes uncovered/background pixels.
          GeometryClassification=uvec4(0u,CharacterView&&d<1.0?32u:0u,0u,0u);
          Normal=vec4(n*0.5+0.5,1.0);Surface=vec4(0.0,1.0,0.0,d<1.0?1.0:0.0);
          // A5A756 decodes direction AND lobe width from this RGB vector:
          // length(rgb*2-1)*4-3, then (1-.9*x)^4. Unit length produces
          // a narrow specular lobe. Length .75 supplies the intended rough
          // MC surface. Keep the accepted legacy view separately addressable.
          RoughWorldNormal=vec4(n*0.375+0.5,1.0);
          float z=((d*2.0-1.0)*ProjectionDepth.w-ProjectionDepth.y)/(ProjectionDepth.x-(d*2.0-1.0)*ProjectionDepth.z);
          LinearDepth=abs(ProjectionDepth.z*z+ProjectionDepth.w);}
        """;
    private static final String COMPOSITION_PIXEL="""
        #version 430 core
        uniform sampler2D Base,Effect,Second,DiffuseFraction,BeforeEmission;
        uniform int Mode,HasOpaqueMaterial;
        uniform vec2 Viewport,DisplacementScale;
        uniform vec3 FieldOrigin;
        uniform float FieldDistanceScale,ScreenColourStrength;
        layout(location=0)out vec4 Result;
        // The MRT stores half floats. An overflow is not a valid radiance
        // sample. Inf/Inf would otherwise poison every level of the blur.
        bool invalidEnergy(vec3 c){return any(isinf(c))||any(isnan(c));}
        vec4 solarEnergy(vec2 uv){
          vec3 delta=texture(Effect,uv).rgb-texture(Base,uv).rgb;
          if(invalidEnergy(delta))return vec4(0);
          delta=max(delta,vec3(0));
          float luminance=dot(delta,vec3(.2126,.7152,.0722));
          vec3 energy=delta*(1.0-1.0/max(luminance,1.0));
          // Karis weighting for sparse subpixel streaks. Uniform emitters
          // keep the same radiance after normalisation.
          float weight=Mode==15?1.0/(1.0+luminance):1.0;
          return vec4(energy*weight,weight);}
        void main(){vec2 uv=gl_FragCoord.xy/Viewport;vec4 effect=texture(Effect,uv);
          if(Mode==8){vec4 base=texture(Base,uv);vec3 c=max(base.rgb,vec3(0));
            Result=vec4(mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c)),base.a);return;}
          if(Mode==9||Mode==14||Mode==16){vec4 base=texture(Base,uv);vec3 c=max(base.rgb,vec3(0));
            // Fit the native RGB ray to the display cube. Independent clipping on
            // blit bleaches the sustained flare. Leave in-gamut colours alone.
            if(Mode==14)c/=max(1.0,max(c.r,max(c.g,c.b)));
            // MC character target: preserve differing highlight intensities
            // with the same unit-exposure curve as the event HDR resolve.
            // Apply before sRGB conversion. Coverage stays premultiplied.
            if(Mode==16)c/=1.0+max(c.r,max(c.g,c.b));
            Result=vec4(mix(12.92*c,1.055*pow(c,vec3(1.0/2.4))-.055,step(vec3(.0031308),c)),base.a);return;}
          // The three event PS outputs have original alpha0/additive blend.
          // Match native_skill_hdr_resolve.fsh's existing MC unit-exposure
          // range conversion; preserve the already displayed background.
          if(Mode==10){vec4 base=texture(Base,uv);vec3 exposed=effect.rgb;
            float peak=max(max(max(exposed.r,exposed.g),exposed.b),0.0);
            Result=vec4(base.rgb+exposed/(1.0+peak),base.a);return;}
          // MC screen range policy: the original white-LUT colour branch
          // adds at most strength times the scene through two positive nine
          // tap sums. A single gain bound preserves grey luminance contrasts;
          // per-pixel peak division would turn all high-range greys white.
          if(Mode==17||Mode==20){
            vec3 b=min(texture(Base,uv).rgb,effect.rgb);
            vec3 d=max(effect.rgb-b,vec3(0));
            float peak=max(d.r,max(d.g,d.b));
            float room=max(0.0,1.0-max(b.r,max(b.g,b.b)));
            if(Mode==20)room*=.25;
            Result=vec4(b+d*(room/max(room+peak,1e-6)),effect.a);return;}
          if(Mode==12){Result=vec4(effect.rgb/(1.0+ScreenColourStrength),effect.a);return;}
          // Explicit MC display coverage: retain75% of the completed world,
          // actors and particles; the original screen chain contributes25%.
          if(Mode==13){vec4 base=texture(Base,uv);Result=vec4(mix(base.rgb,effect.rgb,.25),base.a);return;}
          if(Mode==5||Mode==15){vec4 sum=vec4(0);vec2 pixel=1.0/vec2(textureSize(Effect,0));
            for(int y=0;y<4;y++)for(int x=0;x<4;x++)sum+=solarEnergy(uv+(vec2(x,y)-1.5)*pixel);
            Result=vec4(sum.w>0.0?min(sum.rgb/sum.w,vec3(65504.0)):vec3(0),0);return;}
          if(Mode==6){vec3 sum=vec3(0);vec2 pixel=1.5/vec2(textureSize(Effect,0));
            for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++)
              sum+=texture(Effect,uv+vec2(x,y)*pixel).rgb*(x==0?.5:.25)*(y==0?.5:.25);
            Result=vec4(sum,0);return;}
          if(Mode==18){
            // MC LDR aspect resolve. Use the local excess radiance for
            // exposure rather than normalising each pixel to its own peak.
            // Fine filaments can still reach white over a coloured surface.
            ivec2 p=ivec2(gl_FragCoord.xy);
            vec4 base=texelFetch(Base,p,0);
            vec3 original=texelFetch(BeforeEmission,p,0).rgb;
            if(invalidEnergy(base.rgb))base.rgb=original;
            vec3 floorRGB=min(original,base.rgb);
            vec3 wide=texture(Second,uv).rgb;
            float nearPeak=max(effect.r,max(effect.g,effect.b));
            float widePeak=max(wide.r,max(wide.g,wide.b));
            vec3 lit=(base.rgb-floorRGB)/(1.0+nearPeak);
            // Bound the two additive halos independently before presentation.
            vec3 glow=.25*effect.rgb/(1.0+nearPeak)+.18*wide/(1.0+widePeak);
            Result=vec4(floorRGB+lit+glow,base.a);return;}
          if(Mode==7){ivec2 p=ivec2(gl_FragCoord.xy);
            vec4 base=texelFetch(Base,p,0);
            if(invalidEnergy(base.rgb))base=texelFetch(BeforeEmission,p,0);
            Result=vec4(min(base.rgb+.25*effect.rgb+.18*texture(Second,uv).rgb,vec3(65504.0)),base.a);return;}
          if(Mode==3){vec2 delta=(effect.xy-effect.zw)*DisplacementScale;
            Result=texture(Base,clamp(uv+vec2(delta.x,-delta.y),vec2(0),vec2(1)));return;}
          if(Mode==11){vec2 delta=(effect.xy-effect.zw)*DisplacementScale;
            Result=texture(Base,clamp(uv+delta,vec2(0),vec2(1)));return;}
          vec4 base=texture(Base,uv);
          if(Mode==4){Result=vec4((base.xyz-FieldOrigin*effect.w)*FieldDistanceScale,base.w);return;}
          if(Mode==0)Result=vec4(base.rgb+effect.rgb,base.a);
          else if(Mode==1)Result=vec4(effect.rgb+base.rgb*effect.a,base.a);
          else {
            float diffuse=HasOpaqueMaterial!=0?texelFetch(DiffuseFraction,ivec2(gl_FragCoord.xy),0).r:1.0;
            vec3 specular=texture(Second,uv).rgb;
            if(Mode==19){
              // Keep reflected MC lighting in the remaining display range.
              // Source emissive surfaces and particle filaments are drawn later.
              vec3 reflected=base.rgb*effect.rgb*diffuse+specular;
              float peak=max(reflected.r,max(reflected.g,reflected.b));
              float room=max(0.0,1.0-max(base.r,max(base.g,base.b)));
              Result=vec4(base.rgb+reflected*room/max(room+peak,1e-6),base.a);return;}
            Result=vec4(base.rgb*(vec3(1)+effect.rgb*diffuse)+specular,base.a);
          }}
        """;
}
