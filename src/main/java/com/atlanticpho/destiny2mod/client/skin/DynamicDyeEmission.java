package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeFields;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;

/** Original per-dye TFX evaluated at draw time; the atlas stores only slot/weight/coverage. */
public final class DynamicDyeEmission {
    private static long configuredGearBindings;
    private static final String[] DYE_UNIFORMS={"Dye0","Dye1","Dye2","Dye3","Dye4","Dye5"};
    private static float[][] lastGearColors=new float[6][4];
    public static long configuredGearBindings(){return configuredGearBindings;}
    public static float[][] lastGearColors(){return Arrays.stream(lastGearColors).map(float[]::clone).toArray(float[][]::new);}
    public record Binding(ResourceLocation weights,ResourceLocation rawColor,Program program) {}
    public static final class Program {
        private final NativeMaterialTime.Expression[] colors;
        private final float weightScale;
        private Program(NativeMaterialTime.Expression[] colors,float scale){this.colors=colors;this.weightScale=scale;}
        public float weightScale(){return weightScale;}
        public float[][] evaluate(double seconds){
            float[][] result=new float[6][];
            for(int i=0;i<6;i++){
                result[i]=colors[i].evaluate(seconds);
                for(float value:result[i])if(!Float.isFinite(value))throw new IllegalStateException("Nonfinite source dye TFX result");
            }
            return result;
        }
        public JsonObject toJson(){var out=new JsonObject();out.addProperty("version",2);out.addProperty("weight_scale",weightScale);out.add("colors",new Gson().toJsonTree(colors));return out;}
    }
    private DynamicDyeEmission(){}
    public static Program read(JsonObject json){
        float scale=json.get("weight_scale").getAsFloat();
        var colors=new Gson().fromJson(json.get("colors"),NativeMaterialTime.Expression[].class);
        return new Program(colors,scale);
    }
    public static Program compile(JsonObject manifest,JsonObject preset,float scale){
        return compile(NativeDyeFields.selected(manifest,preset),scale);
    }
    static Program compile(JsonObject[] selected,float scale){
        var colors=new NativeMaterialTime.Expression[6];
        var gson=new Gson();
        for(int index=0;index<selected.length;index++){
            int start=index*2;
            var row=selected[index];
            if(row.has("tfx")&&row.getAsJsonObject("tfx").has("Pixel")){
                var program=row.getAsJsonObject("tfx").getAsJsonObject("Pixel");
                if(program.has("outputs"))for(var entry:program.getAsJsonObject("outputs").entrySet()){
                    var output=entry.getValue().getAsJsonObject();String field=output.get("field").getAsString();
                    int part=switch(field){case "PrimaryEmissiveTintColorAndIntensityBias"->0;case "SecondaryEmissiveTintColorAndIntensityBias"->1;default->throw new IllegalArgumentException("Unimplemented dynamic dye field "+field);};
                    colors[start+part]=gson.fromJson(output.get("expression"),NativeMaterialTime.Expression.class);
                }
            }
            for(int part=0;part<2;part++){
                if(colors[start+part]!=null)continue;
                String field=part==0?"PrimaryEmissiveTintColorAndIntensityBias":"SecondaryEmissiveTintColorAndIntensityBias";
                var constant=new NativeMaterialTime.Expression();
                constant.op="constant";
                constant.value=gson.fromJson(row.getAsJsonObject("fields").get(field),float[].class);
                colors[start+part]=constant;
            }
        }
        return new Program(colors,scale);
    }
    /** Bind original dye tint inputs for the owning stack, including shared MC Frame-time adaptation. */
    public static float[][] configure(ShaderInstance shader,Binding binding){
        var mc=Minecraft.getInstance();
        double seconds=mc.level==null?System.nanoTime()*1e-9:(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.0;
        float[][] colors=binding.program().evaluate(seconds);
        shader.safeGetUniform("WeightScale").set(binding.program().weightScale());
        shader.safeGetUniform("DyeWeightScale").set(binding.program().weightScale());
        for(int i=0;i<6;i++){float[] c=colors[i];shader.safeGetUniform(DYE_UNIFORMS[i]).set(c[0],c[1],c[2],c[3]);}
        return colors;
    }
    /** Gear's lit pass must assemble time-varying o0/o2, not add raw E over a stale base. */
    public static boolean applyNativeGear(ShaderInstance shader,ResourceLocation baseTexture,int rawUnit,int weightsUnit){
        var set=ClientSkinManager.forColor(baseTexture);
        if(set!=null&&set.dynamicMaterial()!=null){NativeDynamicDye.configure(shader,set.dynamicMaterial());return true;}
        Binding binding=set==null?null:set.dynamicEmission();
        shader.safeGetUniform("NativeDye").set(binding==null?0:1);
        RenderSystem.setShaderTexture(rawUnit,binding==null?baseTexture:binding.rawColor());
        RenderSystem.setShaderTexture(weightsUnit,binding==null?baseTexture:binding.weights());
        if(binding==null)return false;
        lastGearColors=configure(shader,binding);configuredGearBindings++;return true;
    }
}
