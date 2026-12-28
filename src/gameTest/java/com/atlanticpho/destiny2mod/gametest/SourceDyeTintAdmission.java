package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.shader.NativeDyeFields;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.item.WeaponShaderService;
import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Test-only admission evidence, independent of SkinApplier's hasCoverage result.
 * A conservative source rectangle bound can prove zero contribution without
 * reproducing rasterization. A nonzero bound alone never passes a missing owner.
 */
final class SourceDyeTintAdmission {
    private static JsonObject json(Minecraft mc,ResourceLocation id)throws Exception{
        try(var reader=mc.getResourceManager().getResourceOrThrow(id).openAsReader()){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
    private static NativeImage image(Minecraft mc,ResourceLocation id)throws Exception{
        try(var input=mc.getResourceManager().getResourceOrThrow(id).open()){return NativeImage.read(input);}
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError("Dye tint admission: "+message);}
    static JsonObject inspect(Minecraft mc,ClientSkinManager.MaterialSet material){
        try{
            check(material.nativeGbuffer()&&material.dynamicMaterial()==null,"static native owner required");
            check(ClientSkinManager.forColor(material.color())==material,"current published owner required");
            var base=material.key().request().base();String path=base.getPath();
            check(path.endsWith(".png"),"original source base must be a PNG");
            var manifestId=base.withPath(path.substring(0,path.length()-4)+".dye.json");
            var manifest=json(mc,manifestId);
            var preset=json(mc,WeaponShaderService.resource(material.key().request().shader()));
            var selected=NativeDyeFields.selected(manifest,preset);boolean[] dynamic=new boolean[6];int programs=0;
            for(int channel=0;channel<3;channel++)for(String field:NativeDyeFields.outputs(selected[channel]).keySet()){
                int part=switch(field){case "PrimaryEmissiveTintColorAndIntensityBias"->0;case "SecondaryEmissiveTintColorAndIntensityBias"->1;default->-1;};
                check(part>=0,"full material output admitted as tint-only");
                dynamic[channel*2+part]=true;programs++;
            }
            long sourceUpperBound=0;int dyeCharts=0;var charts=new JsonArray();
            var inputs=manifest.getAsJsonObject("inputs");
            try(var gstack=image(mc,ResourceLocation.parse(inputs.get("gstack").getAsString()));
                var slots=image(mc,ResourceLocation.parse(inputs.get("slots").getAsString()))){
                for(var ce:manifest.getAsJsonArray("charts")){
                    var chart=ce.getAsJsonObject();if(!chart.has("emission")||chart.get("emission").isJsonNull())continue;
                    var emission=chart.getAsJsonObject("emission");
                    if(emission.get("dynamic").getAsBoolean()||!"dye".equals(emission.get("kind").getAsString()))continue;
                    dyeCharts++;var rect=chart.getAsJsonArray("rect");
                    int x0=rect.get(0).getAsInt(),y0=rect.get(1).getAsInt(),w=rect.get(2).getAsInt(),h=rect.get(3).getAsInt();
                    boolean textureSlot="texture".equals(chart.getAsJsonObject("recipe").get("dye_selection").getAsString());
                    boolean vertexHasDynamic=false;
                    for(var te:chart.getAsJsonArray("triangles")){
                        int slot=te.getAsJsonArray().get(12).getAsInt();
                        if(slot>=0&&slot<6&&dynamic[slot])vertexHasDynamic=true;
                    }
                    int maxA=0,maxB=0;long upper=0;
                    for(int y=y0;y<y0+h;y++)for(int x=x0;x<x0+w;x++){
                        int gs=gstack.getPixelRGBA(x,y),a=gs>>>24,b=(gs>>>16)&255;maxA=Math.max(maxA,a);maxB=Math.max(maxB,b);
                        int slot=(slots.getPixelRGBA(x,y)>>>16)&255;
                        boolean timed=textureSlot?slot<6&&dynamic[slot]:vertexHasDynamic;
                        // Original source formula requires dye-active A and a
                        // positive B mask (unless the source exponent is zero).
                        // Ignoring triangle coverage and wear only enlarges this
                        // bound; zero therefore proves no possible contribution.
                        if(timed&&a>=40&&(b>40||emission.get("mask_power").getAsDouble()==0)
                                &&emission.get("gain").getAsDouble()>0)upper++;
                    }
                    sourceUpperBound+=upper;var evidence=new JsonObject();evidence.add("rect",rect.deepCopy());
                    evidence.addProperty("gstack_a_max",maxA);evidence.addProperty("gstack_b_max",maxB);
                    evidence.addProperty("potential_dynamic_weight_texels_upper_bound",upper);charts.add(evidence);
                }
            }
            var weightId=material.color().withSuffix("_dye_weights");
            if(!material.owned().contains(weightId)){
                check(material.dynamicEmission()==null&&sourceUpperBound==0,"omitted weights without zero source proof");
                check(mc.getTextureManager().getTexture(weightId,null)==null,"stale zero-weight plate");
                var proof=new JsonObject();proof.addProperty("source_manifest",manifestId.toString());
                proof.addProperty("source_tint_program_slots",programs);proof.addProperty("source_dye_charts",dyeCharts);
                proof.add("source_dye_chart_bounds",charts);proof.addProperty("source_weight_texels_upper_bound",sourceUpperBound);
                proof.addProperty("dynamic_binding_present",false);proof.addProperty("weight_texture_omitted",true);
                proof.addProperty("classification","proven zero source contribution; no tint binding permitted");return proof;
            }
            var texture=mc.getTextureManager().getTexture(weightId,null);
            check(texture instanceof DynamicTexture,"weights must be the uploaded DynamicTexture");
            var dynamicTexture=(DynamicTexture)texture;var pixels=dynamicTexture.getPixels();check(pixels!=null,"missing CPU upload image");
            long cpuCoverage=0;for(int y=0;y<pixels.getHeight();y++)for(int x=0;x<pixels.getWidth();x++)if((pixels.getPixelRGBA(x,y)>>>24)>0)cpuCoverage++;
            // Test-only synchronous GPU read; never copied into production.
            var gpu=BufferUtils.createByteBuffer(pixels.getWidth()*pixels.getHeight()*4);int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            try{GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture.getId());GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,gpu);}
            finally{GL11.glBindTexture(GL11.GL_TEXTURE_2D,previous);}
            long gpuCoverage=0;for(int i=3;i<gpu.capacity();i+=4)if(Byte.toUnsignedInt(gpu.get(i))>0)gpuCoverage++;
            check(cpuCoverage==gpuCoverage,"actual GPU weight coverage differs from upload image");
            boolean active=material.dynamicEmission()!=null;
            check(active==(gpuCoverage>0),"binding admission differs from actual coverage");
            check(active?programs>0&&sourceUpperBound>0:sourceUpperBound==0,
                "missing dynamic binding without a zero-contribution proof, or unexpected binding");
            var out=new JsonObject();out.addProperty("source_manifest",manifestId.toString());out.addProperty("source_tint_program_slots",programs);
            out.addProperty("source_dye_charts",dyeCharts);out.add("source_dye_chart_bounds",charts);
            out.addProperty("source_weight_texels_upper_bound",sourceUpperBound);out.addProperty("uploaded_weight_covered_pixels",cpuCoverage);
            out.addProperty("actual_gpu_weight_covered_pixels",gpuCoverage);out.addProperty("dynamic_binding_present",active);
            out.addProperty("classification",active?"positive source coverage requires live tint consumer":"proven zero source contribution; no tint binding permitted");return out;
        }catch(Exception exception){throw new IllegalStateException("Cannot audit source dye tint admission",exception);}
    }
    private SourceDyeTintAdmission(){}
}
