package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.client.shader.NativeDyeFields;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeDecals;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth;
import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;

/** Complete source PlayerGear scope on the GPU. Raster correspondence is built once, never per frame. */
public final class NativeDynamicDye {
    public static final int MAX_RECIPES=32;
    private static final int[] DETAIL_UNITS={3,6,4,9,5,10};
    private static final String[] FIELD_NAMES=uniformNames("DyeFields",63),RECIPE_NAMES=uniformNames("DyeRecipes",MAX_RECIPES*4);
    private static String[] uniformNames(String name,int count){
        String[] result=new String[count];
        for(int i=0;i<count;i++)result[i]=name+"["+i+"]";
        return result;
    }
    private static long configuredBindings;
    private static float[][] lastFields;
    public static long configuredBindings(){return configuredBindings;}
    public static float[][] lastFields(){return lastFields==null?null:Arrays.stream(lastFields).map(float[]::clone).toArray(float[][]::new);}
    public record Prepared(int width,int height,com.atlanticpho.destiny2mod.client.render.NativeFloatMapTexture.Staging mapping,JsonObject[] rows,float[][] recipes,BufferedImage[] details,
                           ResourceLocation[] sharedDetails,ResourceLocation albedo,ResourceLocation stack,ResourceLocation normal,boolean nativeUv){}
    public record Binding(ResourceLocation mapping,ResourceLocation[] details,ResourceLocation albedo,ResourceLocation stack,
                          ResourceLocation normal,ResourceLocation fallbackColor,ResourceLocation fallbackNormal,
                          ResourceLocation fallbackSpecular,ResourceLocation fallbackMaterial,Program program){}
    public static final class Program {
        private final float[][] constants=new float[63][];
        private final Map<Integer,NativeMaterialTime.Expression> dynamic=new LinkedHashMap<>();
        private final float[][] recipes;
        private final boolean nativeUv;
        public Program(JsonObject[] rows,float[][] recipes,boolean nativeUv){
            this.recipes=recipes;
            this.nativeUv=nativeUv;
            for(int dye=0;dye<3;dye++){
                for(int field=0;field<21;field++)constants[dye*21+field]=vector(rows[dye].getAsJsonObject("fields").getAsJsonArray(NativeDyeFields.NAMES.get(field)));
                for(var entry:NativeDyeFields.outputs(rows[dye]).entrySet())dynamic.put(dye*21+NativeDyeFields.NAMES.indexOf(entry.getKey()),entry.getValue());
            }
        }
        private long lastFrame=-1;
        private float[][] current;
        // An immutable snapshot may be retained by the PBR owner for change detection.
        // Static vectors never change. Evaluate just the time expressions once per frame.
        float[][] frame(long frame,double seconds){
            if(frame<=0 || frame!=lastFrame || current==null){
                current=snapshot(seconds);
                lastFrame=frame;
            }
            return current;
        }
        private float[][] snapshot(double seconds){
            var fields=constants.clone();
            for(var entry:dynamic.entrySet()){
                var value=entry.getValue().evaluate(seconds);
                for(float v:value)if(!Float.isFinite(v))throw new IllegalStateException("Nonfinite source dye scope output");
                fields[entry.getKey()]=value;
            }
            return fields;
        }
        public float[][] evaluate(double seconds){
            return Arrays.stream(snapshot(seconds)).map(float[]::clone).toArray(float[][]::new);
        }
        float[][] recipes(){return recipes;}
        int uvMode(){return nativeUv?3:2;}
    }
    static Prepared prepare(JsonObject manifest,NativeDyeSynth.Sources sources,ResourceLocation[] sharedDetails,
                            ResourceLocation albedo,ResourceLocation stack,ResourceLocation normal,List<NativeDyeDecals.Input> decals)throws IOException{
        var rows=sources.rows;
        var slots=sources.slots;
        int w=slots.getWidth(),h=slots.getHeight();
        var staging = new com.atlanticpho.destiny2mod.client.render.NativeFloatMapTexture.Staging(w,h);
        try {
        var mapping=staging.pixels();
        var details=new BufferedImage[6];
        for(int i=0;i<details.length;i++)if(sharedDetails[i]==null)details[i]=sources.detail(i);
        record Recipe(float x,float y,float mask,float gain,float kind,float r,float g,float b,float tr,float tg,float tb,float iridescence,float scale,float bias){}
        var recipes=new ArrayList<float[]>();var keys=new HashMap<Recipe,Integer>();
        for(var element:manifest.getAsJsonArray("charts")){
            var chart=element.getAsJsonObject();var recipe=chart.getAsJsonObject("recipe");
            boolean textureSlots="texture".equals(recipe.get("dye_selection").getAsString());
            var decode=vector(chart.getAsJsonArray("normal_decode"));
            var light=NativeDyeSynth.staticEmission(chart.has("emission")&&!chart.get("emission").isJsonNull()?chart.getAsJsonObject("emission"):null);
            float kind=light==null||light.get("dynamic").getAsBoolean()?0:"dye".equals(light.get("kind").getAsString())?2:1;
            var fixed=kind==1?light.getAsJsonArray("color"):null;
            var tint=chart.getAsJsonArray("color_tint");
            double[] baseMetallic=NativeDyeSynth.baseMetallicScaleBias(chart);
            var key=new Recipe(decode[0],decode[1],kind==0?1:light.get("mask_power").getAsFloat(),kind==0?0:light.get("gain").getAsFloat(),
                    kind,fixed==null?0:fixed.get(0).getAsFloat(),fixed==null?0:fixed.get(1).getAsFloat(),fixed==null?0:fixed.get(2).getAsFloat(),
                    tint==null?1:tint.get(0).getAsFloat(),tint==null?1:tint.get(1).getAsFloat(),tint==null?1:tint.get(2).getAsFloat(),
                    chart.has("base_iridescence")?chart.get("base_iridescence").getAsFloat():-1,(float)baseMetallic[0],(float)baseMetallic[1]);
            Integer index=keys.get(key);
            if(index==null){
                index=recipes.size()/4;keys.put(key,index);
                recipes.add(new float[]{key.x(),key.y(),key.mask(),key.gain()});
                recipes.add(new float[]{kind,key.r(),key.g(),key.b()});
                recipes.add(new float[]{key.tr(),key.tg(),key.tb(),key.iridescence()});
                recipes.add(new float[]{key.scale(),key.bias(),0,0});
            }
            if(index>=MAX_RECIPES)throw new IOException("Too many distinct native dye material recipes");
            int[] r=ints(chart.getAsJsonArray("rect"));var covered=new boolean[r[2]*r[3]];
            for(var te:chart.getAsJsonArray("triangles")){
                var t=vector(te.getAsJsonArray());double det=(t[3]-t[5])*(t[0]-t[4])+(t[4]-t[2])*(t[1]-t[5]);if(Math.abs(det)<1e-9)continue;
                int x0=Math.max(r[0],(int)Math.floor(Math.min(t[0],Math.min(t[2],t[4])))),x1=Math.min(r[0]+r[2]-1,(int)Math.ceil(Math.max(t[0],Math.max(t[2],t[4]))));
                int y0=Math.max(r[1],(int)Math.floor(Math.min(t[1],Math.min(t[3],t[5])))),y1=Math.min(r[1]+r[3]-1,(int)Math.ceil(Math.max(t[1],Math.max(t[3],t[5]))));
                for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){
                    double a=((t[3]-t[5])*(x+.5-t[4])+(t[4]-t[2])*(y+.5-t[5]))/det;
                    double b=((t[5]-t[1])*(x+.5-t[4])+(t[0]-t[4])*(y+.5-t[5]))/det,c=1-a-b;if(Math.min(a,Math.min(b,c))< -1e-6)continue;
                    int slot=textureSlots?slots.getRGB(x,y)&255:(int)t[12];if(slot<0||slot>=6)continue;
                int p=(y*w+x)*4;
                mapping.put(p,(float)(a*t[6]+b*t[8]+c*t[10])).put(p+1,(float)(a*t[7]+b*t[9]+c*t[11]));
                mapping.put(p+2,slot).put(p+3,index+1);covered[(y-r[1])*r[2]+x-r[0]]=true;
                }
            }
            gutter(mapping,w,h,r,covered,manifest.get("gutter").getAsInt());
        }
        NativeDyeDecals.mapDynamic(decals,recipes,MAX_RECIPES*4,mapping,w,manifest.get("gutter").getAsInt(),rows);
        return new Prepared(w,h,staging,rows,recipes.toArray(float[][]::new),details,sharedDetails,albedo,stack,normal,
                manifest.has("detail_uv_convention")&&"native_d3d".equals(manifest.get("detail_uv_convention").getAsString()));
        }catch(IOException|RuntimeException|Error failure){staging.close();throw failure;}
    }
    /** All categorical metadata uses nearest sampling. Original detail textures retain their own size and identity. */
    public static void configure(ShaderInstance shader,Binding binding){
        var mc=Minecraft.getInstance();double seconds=mc.level==null?System.nanoTime()*1e-9:(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.0;
        var fields=binding.program.frame(ClientEvent.frameSeq(),seconds);
        for(int i=0;i<fields.length;i++){var f=fields[i];shader.safeGetUniform(FIELD_NAMES[i]).set(f[0],f[1],f[2],f[3]);}
        for(int i=0;i<binding.program.recipes.length;i++){var f=binding.program.recipes[i];shader.safeGetUniform(RECIPE_NAMES[i]).set(f[0],f[1],f[2],f[3]);}
        for(int i=0;i<6;i++)RenderSystem.setShaderTexture(DETAIL_UNITS[i],binding.details[i]);
        RenderSystem.setShaderTexture(8,binding.mapping);RenderSystem.setShaderTexture(11,binding.albedo);
        // NativeGearShader scopes these extra units outside Mojang's fixed 0..11 texture cache.
        shader.setSampler("Sampler12",mc.getTextureManager().getTexture(binding.stack).getId());
        shader.setSampler("Sampler13",mc.getTextureManager().getTexture(binding.normal).getId());
        shader.setSampler("Sampler14",mc.getTextureManager().getTexture(binding.fallbackNormal).getId());
        shader.setSampler("Sampler15",mc.getTextureManager().getTexture(binding.fallbackMaterial).getId());
        shader.safeGetUniform("NativeDye").set(binding.program.nativeUv?3:2);lastFields=fields;configuredBindings++;
    }
    private static void gutter(java.nio.FloatBuffer map,int width,int height,int[] r,boolean[] covered,int margin){
        int w=r[2],h=r[3];
        // Save the previous pass only for neighbours already visited in scan order.
        boolean[] above=new boolean[w];
        for(int pass=0;pass<margin;pass++){
            for(int y=0;y<h;y++){
                boolean left=false;
                for(int x=0;x<w;x++){
                    int i=y*w+x;
                    boolean old=covered[i],up=y>0&&above[x],west=left;
                    above[x]=old;
                    left=old;
                    if(old)continue;
                    int from=west?i-1:x+1<w&&covered[i+1]?i+1:up?i-w:y+1<h&&covered[i+w]?i+w:-1;
                    if(from<0)continue;
                    map.put(((y+r[1])*width+x+r[0])*4,map,((from/w+r[1])*width+from%w+r[0])*4,4);
                    covered[i]=true;
                }
            }
        }
        for(int y=-margin;y<h+margin;y++)for(int x=-margin;x<w+margin;x++)if(x<0||x>=w||y<0||y>=h){
            int dx=r[0]+x,dy=r[1]+y;if(dx>=0&&dy>=0&&dx<width&&dy<height)
                map.put((dy*width+dx)*4,map,((r[1]+Math.clamp(y,0,h-1))*width+r[0]+Math.clamp(x,0,w-1))*4,4);
        }
    }
    private static float[] vector(JsonArray values){var result=new float[values.size()];for(int i=0;i<result.length;i++){result[i]=values.get(i).getAsFloat();}return result;}
    private static int[] ints(JsonArray values){var result=new int[values.size()];for(int i=0;i<result.length;i++)result[i]=values.get(i).getAsInt();return result;}
    private NativeDynamicDye(){}
}
