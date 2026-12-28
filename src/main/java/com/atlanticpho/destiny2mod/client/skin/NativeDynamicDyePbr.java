package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.render.NativeGearViewColor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.opengl.*;
import java.io.IOException;
import java.util.*;

/** Run the original live dye producer once into the existing Iris PBR owner.
 * Private FBO only: it never changes a world/hand Gbuffer or Iris's main-bound
 * flag, never submits weapon geometry, and never rebuilds a CPU atlas. */
public final class NativeDynamicDyePbr {
    private static final Map<ResourceLocation,Entry> ENTRIES=new HashMap<>();
    private static int program,vao,fieldsLocation,recipesLocation,modeLocation,shellCountLocation,shellMaskLocation,shellColorsLocation;
    private static boolean failed;
    private static long updates,skippedFrames,unchangedFields;
    private static double lastSeconds;
    private static float[][] lastFields;
    private static final int[] UNITS={0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15};
    private static long shellUpdates;
    private static NativeGearViewColor.InputSnapshot lastShellInputs=NativeGearViewColor.InputSnapshot.NONE;
    private static float[][] lastShellColors=new float[0][];
    private static ResourceLocation lastShellColor;
    private static final class Entry {
        final ClientSkinManager.MaterialSet material;
        final int[] attachments;
        int fbo;final int width,height;
        long frame=Long.MIN_VALUE;float[][] fields,shellColors;
        NativeGearViewColor.InputSnapshot inputs=NativeGearViewColor.InputSnapshot.NONE;
        Entry(ClientSkinManager.MaterialSet material,int[] attachments,int width,int height){
            this.material=material;this.attachments=attachments;this.width=width;this.height=height;
        }
        void close(){if(fbo!=0){GL30.glDeleteFramebuffers(fbo);fbo=0;}}
    }
    private record PreparedProgram(int id,int vertexArray,int fields,int recipes,int mode,int shellCount,int shellMask,int shellColors){
        void close(){GL20.glDeleteProgram(id);GL30.glDeleteVertexArrays(vertexArray);}
    }
    public static long updates(){return updates;}
    public static long skippedFrames(){return skippedFrames;}
    public static long unchangedFields(){return unchangedFields;}
    public static double lastSeconds(){return lastSeconds;}
    public static float[][] lastFields(){return lastFields==null?null:Arrays.stream(lastFields).map(float[]::clone).toArray(float[][]::new);}
    public static boolean failed(){return failed;}
    public static long shellUpdates(){return shellUpdates;}
    public static NativeGearViewColor.InputSnapshot lastShellInputs(){return lastShellInputs;}
    public static ResourceLocation lastShellColor(){return lastShellColor;}
    public static float[][] lastShellColors(){return Arrays.stream(lastShellColors).map(float[]::clone).toArray(float[][]::new);}
    static void release(Collection<ResourceLocation> textures){
        var iterator=ENTRIES.entrySet().iterator();
        while(iterator.hasNext()){var entry=iterator.next();if(textures.contains(entry.getKey())){entry.getValue().close();iterator.remove();}}
    }
    public static void clear(){
        RenderSystem.assertOnRenderThreadOrInit();
        ENTRIES.values().forEach(Entry::close);ENTRIES.clear();
        failed=false;lastFields=null;
    }
    /** Shader-resource generation only. Material/world retirement owns FBOs,
     * while this shared program survives until the next successful reload. */
    public static void prepareProgram(ResourceProvider resources)throws IOException{
        RenderSystem.assertOnRenderThreadOrInit();
        int hostProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        PreparedProgram candidate;
        try{candidate=createProgram(resources);}
        finally{GL20.glUseProgram(hostProgram);}
        boolean published=false;
        try{
            clear();int previousProgram=program,previousVao=vao;
            program=candidate.id();vao=candidate.vertexArray();fieldsLocation=candidate.fields();recipesLocation=candidate.recipes();
            modeLocation=candidate.mode();shellCountLocation=candidate.shellCount();shellMaskLocation=candidate.shellMask();shellColorsLocation=candidate.shellColors();
            published=true;
            // Restore the host before retiring the old ID. If it is currently
            // bound, GL retains that binding until its real consumer releases it.
            if(previousProgram!=0)GL20.glDeleteProgram(previousProgram);
            if(previousVao!=0)GL30.glDeleteVertexArrays(previousVao);
        }finally{if(!published)candidate.close();}
    }
    /** Call at material selection before Iris submits any surface using it. */
    public static void update(ResourceLocation color){update(color,NativeGearViewColor.InputSnapshot.NONE);}
    public static void update(ResourceLocation color,NativeGearViewColor.InputSnapshot inputs){
        Objects.requireNonNull(inputs,"Rendered-stack shell inputs");
        var material=ClientSkinManager.forColor(color);
        if(material==null||material.dynamicMaterial()==null)return;
        RenderSystem.assertOnRenderThread();
        DyeResidency.use(material);
        if(program==0)throw new IllegalStateException("Live dye program was not prepared by the shader-resource generation");
        var iterator=ENTRIES.values().iterator();
        while(iterator.hasNext()){var old=iterator.next();if(ClientSkinManager.forColor(old.material.color())!=old.material){old.close();iterator.remove();}}
        var mc=Minecraft.getInstance();
        var tm=mc.getTextureManager();var texture=tm.getTexture(color);
        if(!(texture instanceof DynamicTexture dynamic)||dynamic.getPixels()==null)return;
        // Resolve through TextureManager before entering raw GL. A source texture
        // may load lazily and legitimately update Mojang's current texture cache.
        int[] ids={texture.getId(),tm.getTexture(material.normal()).getId(),tm.getTexture(material.specular()).getId()};
        var entry=ENTRIES.get(color);long frame=ClientEvent.frameSeq();
        boolean sameOwner=entry!=null&&entry.material==material&&Arrays.equals(entry.attachments,ids);
        if(sameOwner&&frame>0&&entry.frame==frame&&entry.inputs.equals(inputs)){skippedFrames++;return;}
        double seconds=mc.level==null?System.nanoTime()*1e-9:(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.0;
        var fields=material.dynamicMaterial().program().frame(frame,seconds);
        var shell=mc.level==null?null:NativeGearViewColor.pbrShell(color,inputs,seconds);
        var shellColors=shell==null?new float[0][]:shell.colors();
        if(sameOwner&&Arrays.deepEquals(entry.fields,fields)&&Arrays.deepEquals(entry.shellColors,shellColors)){
            entry.frame=frame;entry.inputs=inputs;unchangedFields++;return;
        }
        var b=material.dynamicMaterial();
        ResourceLocation[] input={b.fallbackColor(),shell==null?b.fallbackColor():shell.mask(),shell==null?b.fallbackColor():shell.raw(),b.details()[0],b.details()[2],b.details()[4],b.details()[1],b.fallbackSpecular(),b.mapping(),b.details()[3],b.details()[5],b.albedo(),b.stack(),b.normal(),b.fallbackNormal(),b.fallbackMaterial()};
        int[] inputIds=new int[input.length];
        for(int i=0;i<input.length;i++)inputIds[i]=tm.getTexture(input[i]).getId();
        // Capture before creation/binding too. Raw GL operations are balanced so
        // Mojang/Iris state caches continue to describe the same original state.
        try(var state=new State()){
            if(!sameOwner){
                if(entry!=null)entry.close();
                entry=new Entry(material,ids,dynamic.getPixels().getWidth(),dynamic.getPixels().getHeight());
                entry.fbo=GL30.glGenFramebuffers();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,entry.fbo);
                for(int i=0;i<ids.length;i++)GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+i,GL11.GL_TEXTURE_2D,ids[i],0);
                GL20.glDrawBuffers(new int[]{GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1,GL30.GL_COLOR_ATTACHMENT2});
                int status=GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
                if(status!=GL30.GL_FRAMEBUFFER_COMPLETE){entry.close();throw new IllegalStateException("Live dye MRT incomplete: "+status);}
                ENTRIES.put(color,entry);
            }else GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,entry.fbo);
            state.prepare(entry.width,entry.height);GL20.glUseProgram(program);GL30.glBindVertexArray(vao);
            for(int i=0;i<UNITS.length;i++){
                int id=inputIds[i];
                for(int output:ids)if(id==output)throw new IllegalStateException("Live dye attachment/input feedback");
                GL13.glActiveTexture(GL13.GL_TEXTURE0+UNITS[i]);GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);GL33.glBindSampler(UNITS[i],0);
            }
            GL20.glUniform4fv(fieldsLocation,flatten(fields));
            GL20.glUniform4fv(recipesLocation,flatten(b.program().recipes()));
            GL20.glUniform1i(modeLocation,b.program().uvMode());
            GL20.glUniform1i(shellCountLocation,shellColors.length);
            GL20.glUniform1i(shellMaskLocation,shell==null?0:shell.rawDyeMask());
            if(shellColors.length>0)GL20.glUniform4fv(shellColorsLocation,flatten(shellColors));
            GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);
            // DynamicTexture currently has level 0 only. If a consumer has
            // allocated an actual mip chain, keep those sampled levels live too.
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            for(int id:ids){
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);
                if(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL)>0
                        &&GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,1,GL11.GL_TEXTURE_WIDTH)>0)
                    GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
            }
            entry.frame=frame;entry.fields=fields;entry.inputs=inputs;entry.shellColors=shellColors;
            lastFields=fields;lastSeconds=seconds;updates++;
            if(shell!=null){lastShellInputs=inputs;lastShellColors=shellColors;lastShellColor=color;shellUpdates++;}
        }catch(Exception error){failed=true;Destiny2Mod.LOGGER.error("Original dynamic dye PBR producer failed; retaining last valid material",error);}
    }
    private static float[] flatten(float[][] rows){
        float[] out=new float[rows.length*4];for(int i=0;i<rows.length;i++)System.arraycopy(rows[i],0,out,i*4,4);return out;
    }
    private static PreparedProgram createProgram(ResourceProvider resources)throws IOException{
        int vertex=compile(GL20.GL_VERTEX_SHADER,read(resources,"destiny2mod","shaders/program/native_dye_pbr.vsh")),fragment=0,linked=0,vertexArray=0;
        try{
            fragment=compile(GL20.GL_FRAGMENT_SHADER,read(resources,"destiny2mod","shaders/program/native_dye_pbr.fsh")
                .replace("#moj_import <destiny2_native_gbuffer.glsl>",read(resources,"minecraft","shaders/include/destiny2_native_gbuffer.glsl"))
                .replace("#moj_import <destiny2_native_dye.glsl>",read(resources,"minecraft","shaders/include/destiny2_native_dye.glsl")));
            linked=GL20.glCreateProgram();GL20.glAttachShader(linked,vertex);GL20.glAttachShader(linked,fragment);GL20.glLinkProgram(linked);
            if(GL20.glGetProgrami(linked,GL20.GL_LINK_STATUS)==0)throw new IOException(GL20.glGetProgramInfoLog(linked));
            GL20.glDetachShader(linked,vertex);GL20.glDetachShader(linked,fragment);
            vertexArray=GL30.glGenVertexArrays();GL20.glUseProgram(linked);
            for(int unit:UNITS)GL20.glUniform1i(GL20.glGetUniformLocation(linked,"Sampler"+unit),unit);
            var candidate=new PreparedProgram(linked,vertexArray,GL20.glGetUniformLocation(linked,"DyeFields[0]"),
                GL20.glGetUniformLocation(linked,"DyeRecipes[0]"),GL20.glGetUniformLocation(linked,"NativeDye"),
                GL20.glGetUniformLocation(linked,"ShellEmissionCount"),GL20.glGetUniformLocation(linked,"ShellEmissionDyeRawMask"),GL20.glGetUniformLocation(linked,"ShellEmission[0]"));
            if(candidate.fields()<0||candidate.recipes()<0||candidate.mode()<0||candidate.shellCount()<0||candidate.shellMask()<0||candidate.shellColors()<0)throw new IOException("Live source dye uniforms missing");
            linked=vertexArray=0;return candidate;
        }finally{GL20.glDeleteShader(vertex);if(fragment!=0)GL20.glDeleteShader(fragment);if(linked!=0)GL20.glDeleteProgram(linked);if(vertexArray!=0)GL30.glDeleteVertexArrays(vertexArray);}
    }
    private static int compile(int kind,String source)throws IOException{
        int id=GL20.glCreateShader(kind);
        try{
            GL20.glShaderSource(id,source);GL20.glCompileShader(id);
            if(GL20.glGetShaderi(id,GL20.GL_COMPILE_STATUS)==0)throw new IOException(GL20.glGetShaderInfoLog(id));
            return id;
        }catch(IOException|RuntimeException|Error error){GL20.glDeleteShader(id);throw error;}
    }
    private static String read(ResourceProvider resources,String namespace,String path)throws IOException{
        var resource=resources.getResource(ResourceLocation.fromNamespaceAndPath(namespace,path)).orElseThrow(()->new IOException("Missing "+path));
        try(var reader=resource.openAsReader()){var result=new StringBuilder();char[] chunk=new char[4096];int count;while((count=reader.read(chunk))>=0)result.append(chunk,0,count);return result.toString();}
    }
    /** Preserve indexed blend/masks and sampler objects, not just texture IDs.
     * Bind no RenderTarget: Iris's isMainBound must remain exactly as it was. */
    public static final class State implements AutoCloseable {
        final int[] units;
        final int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        final int shader=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),vertexArray=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        final int arrayBuffer=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        final int[] viewport=new int[4],scissorBox=new int[4],textures,samplers,polygon=new int[2];
        final boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST),srgb=GL11.glIsEnabled(GL30.GL_FRAMEBUFFER_SRGB),discard=GL11.glIsEnabled(GL30.GL_RASTERIZER_DISCARD),depthMask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        final boolean[] blend=new boolean[3];final byte[][] masks=new byte[3][4];
        State(){this(UNITS);}
        public State(int[] units){
            this.units=units.clone();textures=new int[units.length];samplers=new int[units.length];
            GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX,scissorBox);GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygon);
            try(var stack=org.lwjgl.system.MemoryStack.stackPush()){
                var mask=stack.malloc(4);
                for(int i=0;i<3;i++){
                    blend[i]=GL30.glIsEnabledi(GL11.GL_BLEND,i);
                    GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,i,mask);
                    mask.get(0,masks[i]);
                }
            }
            for(int i=0;i<units.length;i++){GL13.glActiveTexture(GL13.GL_TEXTURE0+units[i]);textures[i]=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);samplers[i]=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,units[i]);}
            GL13.glActiveTexture(active);
        }
        public void prepare(int width,int height){
            GL11.glViewport(0,0,width,height);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);GL11.glDepthMask(false);GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_FILL);
            for(int i=0;i<3;i++){GL30.glDisablei(GL11.GL_BLEND,i);GL30.glColorMaski(i,true,true,true,true);}
        }
        public int viewportWidth(){return viewport[2];}
        public int viewportHeight(){return viewport[3];}
        public void close(){
            for(int i=0;i<units.length;i++){GL13.glActiveTexture(GL13.GL_TEXTURE0+units[i]);GL11.glBindTexture(GL11.GL_TEXTURE_2D,textures[i]);GL33.glBindSampler(units[i],samplers[i]);}
            GL13.glActiveTexture(active);GL20.glUseProgram(shader);GL30.glBindVertexArray(vertexArray);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,arrayBuffer);GL11.glScissor(scissorBox[0],scissorBox[1],scissorBox[2],scissorBox[3]);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GL11.glViewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            enabled(GL11.GL_DEPTH_TEST,depth);enabled(GL11.GL_CULL_FACE,cull);enabled(GL11.GL_SCISSOR_TEST,scissor);enabled(GL30.GL_FRAMEBUFFER_SRGB,srgb);enabled(GL30.GL_RASTERIZER_DISCARD,discard);GL11.glDepthMask(depthMask);GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,polygon[0]);
            for(int i=0;i<3;i++){if(blend[i])GL30.glEnablei(GL11.GL_BLEND,i);else GL30.glDisablei(GL11.GL_BLEND,i);GL30.glColorMaski(i,masks[i][0]!=0,masks[i][1]!=0,masks[i][2]!=0,masks[i][3]!=0);}
        }
        static void enabled(int kind,boolean value){if(value)GL11.glEnable(kind);else GL11.glDisable(kind);}
    }
    private NativeDynamicDyePbr(){}
}
