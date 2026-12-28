package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.MeshRenderTypes;
import com.atlanticpho.destiny2mod.client.render.NativeGearRenderer;
import com.google.gson.*;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.GlStateBackup;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Isolated real Gear draw: actual atlas and CompositeState, unchanged pose and clock.
 * This proves material pixel consumption, not visibility of the original full mesh.
 * Test code only; no probe flag or synthetic colour enters the shipped shader.
 */
public final class SourceShellPixelProbe {
    private static final int SIZE=8;
    private record Point(int x,int y,int program,int weight){}
    private record SavedUniform(Uniform uniform,float[] floats,Integer integer){
        void restore(){if(integer!=null)uniform.set(integer);else uniform.set(floats);}
    }
    private SourceShellPixelProbe(){}
    private static void require(boolean value,String reason){if(!value)throw new AssertionError("Shell pixel probe: "+reason);}
    private static ResourceLocation sibling(ResourceLocation texture,String suffix){
        var path=texture.getPath();return texture.withPath(path.substring(0,path.length()-4)+suffix);
    }
    private static NativeImage image(Minecraft mc,ResourceLocation location)throws Exception{
        var texture=mc.getTextureManager().getTexture(location,null);
        if(texture instanceof net.minecraft.client.renderer.texture.DynamicTexture dynamic&&dynamic.getPixels()!=null){
            var old=dynamic.getPixels();var copy=new NativeImage(old.getWidth(),old.getHeight(),false);copy.copyFrom(old);return copy;
        }
        try(var input=mc.getResourceManager().getResourceOrThrow(location).open()){return NativeImage.read(input);}
    }
    /** Call with the actual stack and either its live or opaque fallback colour resource. */
    public static JsonObject run(Minecraft mc,ItemStack stack,ResourceLocation color){return run(mc,stack,color,false,0,true);}
    public static JsonObject run(Minecraft mc,ItemStack stack,ResourceLocation color,boolean firstPerson,float aim,boolean requireContribution){
        var owner=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        require(owner==null||owner.nativeGbuffer()&&owner.dynamicMaterial()==null,"static native owner required");
        var source=owner==null?color:owner.key().request().base();
        var saved=new State();TextureTarget target=null;
        net.minecraft.client.renderer.RenderType type=null;ShaderInstance shader=null;
        List<SavedUniform> uniforms=List.of();
        Map<String,Object> samplerState=null;
        try{
            JsonObject binding;
            try(var reader=mc.getResourceManager().getResourceOrThrow(sibling(source,".view.json")).openAsReader()){
                binding=JsonParser.parseReader(reader).getAsJsonObject();
            }
            require("destiny_native_gear_view_v2".equals(binding.get("schema").getAsString()),"runtime source contract missing");
            var maskId=ResourceLocation.parse(binding.get("mask").getAsString());
            var rawId=ResourceLocation.parse(binding.get("raw_color").getAsString());
            int count=binding.getAsJsonArray("emission_programs").size();
            int expectedDyeMask=0;
            if(owner!=null)for(int i=0;i<count;i++){
                var entry=binding.getAsJsonArray("emission_programs").get(i).getAsJsonObject();
                if(entry.has("raw_color_uses_dye")&&entry.get("raw_color_uses_dye").getAsBoolean())expectedDyeMask|=1<<i;
            }
            float[][] expressions=new float[count][];float[] rawScales=new float[count];
            var inputs=com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.InputSnapshot.capture(stack,firstPerson,aim);
            double seconds=(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.;
            for(int i=0;i<count;i++){
                var entry=binding.getAsJsonArray("emission_programs").get(i).getAsJsonObject();
                var expression=new Gson().fromJson(entry.get("expression"),com.atlanticpho.destiny2mod.client.render.NativeMaterialTime.Expression.class);
                float rounds=inputs.roundsLoaded();expressions[i]=expression.evaluate(seconds,aim,Map.of("32CC5402",new float[]{rounds,rounds,rounds,rounds}));
                rawScales[i]=entry.get("raw_color_scale").getAsFloat();
            }
            var points=new Point[count+1];int width,height;
            var scores=new double[count+1];
            try(var mask=image(mc,maskId);var raw=image(mc,rawId);var albedo=image(mc,color);
                var dyed=owner!=null&&expectedDyeMask!=0?image(mc,owner.dyeRawColor()):null){
                width=mask.getWidth();height=mask.getHeight();
                require(raw.getWidth()==width&&raw.getHeight()==height&&albedo.getWidth()==width&&albedo.getHeight()==height,"atlas dimensions differ");
                for(int y=0;y<height;y++)for(int x=0;x<width;x++){
                    int m=mask.getPixelRGBA(x,y),a=albedo.getPixelRGBA(x,y),r=raw.getPixelRGBA(x,y);
                    if((a>>>24)<26)continue;
                    int program=(m>>>8)&255,weight=((m>>>16)&255)*256+(r>>>24);
                    if(program==0){if(points[0]==null)points[0]=new Point(x,y,0,0);}
                    else if(program<=count&&(m>>>24)>=128&&weight>0){
                        double score=weight;
                        if(dyed!=null&&(expectedDyeMask&(1<<(program-1)))!=0){
                            int dye=dyed.getPixelRGBA(x,y);
                            score=rawRgbDelta(r,dye,rawScales[program-1],expressions[program-1],weight);
                        }
                        if(points[program]==null||score>scores[program]){points[program]=new Point(x,y,program,weight);scores[program]=score;}
                    }
                }
            }
            for(int i=0;i<points.length;i++)require(points[i]!=null,"missing real source texel for program "+i);
            target=new TextureTarget(SIZE,SIZE,false,Minecraft.ON_OSX);
            // Preserve emitted HDR values rather than allowing RGBA8 to hide a difference.
            GlStateManager._bindTexture(target.getColorTextureId());
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_RGBA16F,SIZE,SIZE,0,GL11.GL_RGBA,GL11.GL_FLOAT,0L);
            target.setClearColor(0,0,0,0);
            type=NativeGearRenderer.select(color,MeshRenderTypes.entityCutoutTriangles(color),stack,firstPerson,aim);
            require(NativeGearRenderer.owns(type),"production native RenderType unavailable");
            // Snapshot before CompositeState configures the material. Reflection
            // remains confined to this dev-only helper, not the shipped runtime.
            var shaderField=NativeGearRenderer.class.getDeclaredField("shader");shaderField.setAccessible(true);
            shader=(ShaderInstance)shaderField.get(null);uniforms=snapshot(mc,shader);
            samplerState=new HashMap<>(samplers(shader));
            type.setupRenderState();require(shader==RenderSystem.getShader(),"production shader instance changed");
            require(shader!=null&&(shader.getName().equals("d2_gear_surface")||shader.getName().equals("minecraft:d2_gear_surface")),"unexpected production shader");
            require(RenderSystem.getShaderTexture(1)==mc.getTextureManager().getTexture(maskId).getId(),"CompositeState replaced source mask");
            require(RenderSystem.getShaderTexture(10)==mc.getTextureManager().getTexture(rawId).getId(),"CompositeState replaced original raw/weight texture");
            var dyeMaskUniform=shader.getUniform("ShellEmissionDyeRawMask");
            require(dyeMaskUniform!=null&&dyeMaskUniform.getIntBuffer().get(0)==expectedDyeMask,"actual per-program raw RGB route differs from source metadata");
            if(expectedDyeMask!=0)require(RenderSystem.getShaderTexture(11)==mc.getTextureManager().getTexture(owner.dyeRawColor()).getId(),"selected skin raw RGB not bound");
            var countUniform=shader.getUniform("ShellEmissionCount");
            require(countUniform!=null&&countUniform.getIntBuffer().get(0)==count,"source emission program not active");
            shader.setDefaultUniforms(VertexFormat.Mode.TRIANGLES,new Matrix4f(),new Matrix4f(),mc.getWindow());
            RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.disableBlend();
            GlStateManager._disableScissorTest();RenderSystem.colorMask(true,true,true,true);
            GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);
            for(int key:new int[]{GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS})GlStateManager._pixelStore(key,0);
            GlStateManager._pixelStore(GL11.GL_PACK_ALIGNMENT,1);
            var samples=new JsonArray();
            for(var point:points){
                float u=(point.x()+.5f)/width,v=(point.y()+.5f)/height;
                countUniform.set(count);float[] live=draw(shader,target,u,v);
                countUniform.set(0);float[] frozen=draw(shader,target,u,v);
                int changed=0;float maximum=0;
                for(int p=0;p<SIZE*SIZE;p++){
                    boolean different=false;
                    for(int c=0;c<4;c++){
                        require(Float.isFinite(live[p*4+c])&&Float.isFinite(frozen[p*4+c]),"nonfinite GPU pixel");
                        float delta=Math.abs(live[p*4+c]-frozen[p*4+c]);maximum=Math.max(maximum,delta);different|=delta>1e-4f;
                    }
                    if(different)changed++;
                }
                require(point.program()==0?changed==0:!requireContribution||changed==SIZE*SIZE,"coverage/consumer mismatch for original program "+point.program()+": "+changed);
                countUniform.set(count);dyeMaskUniform.set(0);float[] factoryRaw=draw(shader,target,u,v);dyeMaskUniform.set(expectedDyeMask);
                int rgbRoutePixels=0;float rgbRouteMaximum=0;
                for(int p=0;p<SIZE*SIZE;p++){
                    boolean different=false;for(int c=0;c<4;c++){
                        float delta=Math.abs(live[p*4+c]-factoryRaw[p*4+c]);rgbRouteMaximum=Math.max(rgbRouteMaximum,delta);different|=delta>1e-5f;
                    }if(different)rgbRoutePixels++;
                }
                boolean usesDyedRaw=point.program()>0&&(expectedDyeMask&(1<<(point.program()-1)))!=0;
                if(!usesDyedRaw)require(rgbRoutePixels==0,"uncoloured original program borrowed skin raw RGB");
                if(usesDyedRaw&&scores[point.program()]>0)require(rgbRoutePixels==SIZE*SIZE,"actual selected RGB did not reach final pixels");
                var row=new JsonObject();row.addProperty("program",point.program());row.addProperty("atlas_x",point.x());row.addProperty("atlas_y",point.y());
                row.addProperty("weight_u16",point.weight());row.addProperty("changed_pixels",changed);row.addProperty("max_rgba_delta",maximum);
                row.addProperty("uses_dyed_raw",usesDyedRaw);row.addProperty("raw_rgb_route_pixels",rgbRoutePixels);row.addProperty("raw_rgb_route_maximum",rgbRouteMaximum);
                row.addProperty("actual_source_weight_texture_preserved",true);
                var a=new JsonArray();var b=new JsonArray();for(int c=0;c<4;c++){a.add(live[(SIZE*SIZE/2)*4+c]);b.add(frozen[(SIZE*SIZE/2)*4+c]);}
                row.add("live_rgba",a);row.add("frozen_rgba",b);samples.add(row);
            }
            var report=new JsonObject();report.addProperty("status","passed");report.addProperty("color",color.toString());
            report.addProperty("complete_composite_state",true);report.addProperty("same_pose_textures_clock",true);report.addProperty("hdr_target","RGBA16F");
            report.addProperty("first_person",firstPerson);report.addProperty("aim",aim);report.addProperty("expected_dye_raw_mask",expectedDyeMask);
            report.addProperty("source_manifest",source.toString());report.addProperty("full_mesh_visibility_verified",false);report.addProperty("scope","Actual source atlas texels through unchanged production Gear shader; only runtime ShellEmissionCount toggled");report.add("samples",samples);
            return report;
        }catch(RuntimeException|Error e){throw e;}catch(Exception e){throw new IllegalStateException("Shell pixel probe",e);}
        finally{
            try{
                if(shader!=null){
                    for(var uniform:uniforms)uniform.restore();
                    if(samplerState!=null){var map=samplers(shader);map.clear();map.putAll(samplerState);shader.markDirty();}
                    shader.apply();shader.clear();
                }
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Restore probe shader samplers",e);
            }finally{
                try{if(type!=null)type.clearRenderState();}
                finally{try{if(target!=null)target.destroyBuffers();}finally{saved.restore();}}
            }
        }
    }
    /** Choose a texel where original MRT packing retains a measurable RGB term;
     * bright fixed emission can correctly suppress the raw-colour term entirely. */
    private static double rawRgbDelta(int source,int dye,float scale,float[] emission,int weight){
        double[][] c=new double[2][3];double[] e=new double[3];
        for(int i=0;i<3;i++){
            double a=((source>>>(i*8))&255)/255.,b=((dye>>>(i*8))&255)/255.;
            c[0][i]=(a<=.04045?a/12.92:Math.pow((a+.055)/1.055,2.4))*scale;
            c[1][i]=b<=.04045?b/12.92:Math.pow((b+.055)/1.055,2.4);
            e[i]=emission[i]*weight/65535.;
        }
        for(var rgb:c){
            double gain=1-Math.clamp(Math.max(rgb[0]+e[0],Math.max(rgb[1]+e[1],rgb[2]+e[2]))-1,0,1);
            for(int i=0;i<3;i++)rgb[i]=rgb[i]*gain+e[i];
            double peak=Math.max(1,Math.max(rgb[0],Math.max(rgb[1],rgb[2])));for(int i=0;i<3;i++)rgb[i]/=peak;
        }
        return Math.max(Math.abs(c[0][0]-c[1][0]),Math.max(Math.abs(c[0][1]-c[1][1]),Math.abs(c[0][2]-c[1][2])));
    }
    @SuppressWarnings("unchecked")
    private static Map<String,Object> samplers(ShaderInstance shader)throws ReflectiveOperationException{
        var field=ShaderInstance.class.getDeclaredField("samplerMap");field.setAccessible(true);
        return (Map<String,Object>)field.get(shader);
    }
    private static List<SavedUniform> snapshot(Minecraft mc,ShaderInstance shader)throws Exception{
        var rows=new ArrayList<SavedUniform>();
        try(var reader=mc.getResourceManager().getResourceOrThrow(ResourceLocation.withDefaultNamespace("shaders/core/d2_gear_surface.json")).openAsReader()){
            for(var item:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("uniforms")){
                var value=item.getAsJsonObject();var uniform=shader.getUniform(value.get("name").getAsString());if(uniform==null)continue;
                if("int".equals(value.get("type").getAsString())){
                    require(uniform.getCount()==1,"unsupported integer vector in probe snapshot");rows.add(new SavedUniform(uniform,null,uniform.getIntBuffer().get(0)));
                }else{
                    float[] copy=new float[uniform.getCount()];for(int i=0;i<copy.length;i++)copy[i]=uniform.getFloatBuffer().get(i);rows.add(new SavedUniform(uniform,copy,null));
                }
            }
        }
        return rows;
    }
    private static float[] draw(ShaderInstance shader,TextureTarget target,float u,float v){
        target.clear(Minecraft.ON_OSX);target.bindWrite(true);
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
        for(float[] p:new float[][]{{-1,-1},{3,-1},{-1,3}})
            b.addVertex(p[0],p[1],-.5f).setColor(255,255,255,255).setUv(u,v).setOverlay(0).setLight(0xf000f0).setNormal(0,0,1);
        shader.apply();BufferUploader.draw(b.buildOrThrow());shader.clear();
        var pixels=BufferUtils.createFloatBuffer(SIZE*SIZE*4);GL11.glReadPixels(0,0,SIZE,SIZE,GL11.GL_RGBA,GL11.GL_FLOAT,pixels);
        float[] result=new float[SIZE*SIZE*4];pixels.get(result);return result;
    }
    /** Also restore the raw GL bindings, not only RenderSystem's texture map. */
    private static final class State {
        final GlStateBackup common=new GlStateBackup();
        final ShaderInstance shader=RenderSystem.getShader();
        final int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        final int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),program=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        final int vao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),vbo=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING),ibo=GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING);
        final int packBuffer=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        final int[] viewport=new int[4],mapped=new int[16],textures=new int[16],samplers=new int[16];
        final int[] packKeys={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS},pack=new int[4];
        final float[] clear=new float[4];
        State(){
            GlStateManager._backupGlState(common);GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE,clear);
            for(int i=0;i<pack.length;i++)pack[i]=GL11.glGetInteger(packKeys[i]);
            for(int i=0;i<16;i++){
                mapped[i]=RenderSystem.getShaderTexture(i);GlStateManager._activeTexture(GL13.GL_TEXTURE0+i);
                textures[i]=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);samplers[i]=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,i);
            }
            GlStateManager._activeTexture(active);
        }
        void restore(){
            BufferUploader.invalidate();GlStateManager._glBindVertexArray(vao);GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER,vbo);
            if(vao!=0||ibo!=0)GlStateManager._glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,ibo);
            GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,packBuffer);
            for(int i=0;i<pack.length;i++)GlStateManager._pixelStore(packKeys[i],pack[i]);
            GlStateManager._restoreGlState(common);GlStateManager._clearColor(clear[0],clear[1],clear[2],clear[3]);
            for(int i=0;i<16;i++){
                RenderSystem.setShaderTexture(i,mapped[i]);GlStateManager._activeTexture(GL13.GL_TEXTURE0+i);
                GlStateManager._bindTexture(textures[i]);GL33.glBindSampler(i,samplers[i]);
            }
            RenderSystem.setShader(()->shader);GlStateManager._glUseProgram(program);GlStateManager._activeTexture(active);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            require(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==draw&&GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING)==read,"framebuffer restoration");
            require(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)==active&&GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==program,"shader/active texture restoration");
            int[] actualViewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,actualViewport);
            require(Arrays.equals(actualViewport,viewport),"viewport restoration");
            try{for(int i=0;i<16;i++){
                require(RenderSystem.getShaderTexture(i)==mapped[i],"RenderSystem texture restoration "+i);
                GlStateManager._activeTexture(GL13.GL_TEXTURE0+i);
                require(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)==textures[i]&&GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,i)==samplers[i],"actual texture/sampler restoration "+i);
            }}finally{GlStateManager._activeTexture(active);}
        }
    }
}
