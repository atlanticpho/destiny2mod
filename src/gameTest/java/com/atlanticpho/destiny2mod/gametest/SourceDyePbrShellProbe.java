package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.client.skin.*;
import com.atlanticpho.destiny2mod.client.shader.*;
import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Dev-only exact-source pixel witness. Synchronous reads occur outside timing. */
final class SourceDyePbrShellProbe {
    private record Point(int x,int y,int program,int weight){}
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError("Photon shell: "+message);}
    private static BufferedImage image(Minecraft mc,ResourceLocation id)throws Exception{
        try(var stream=mc.getResourceManager().getResourceOrThrow(id).open()){return ImageIO.read(stream);}
    }
    private static double[] rgba(BufferedImage image,int x,int y,boolean linear){
        int c=image.getRGB(x,y);double[] v={(c>>>16&255)/255.,(c>>>8&255)/255.,(c&255)/255.,(c>>>24)/255.};
        if(linear)for(int i=0;i<3;i++)v[i]=linear(v[i]);return v;
    }
    private static double linear(double v){return v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4);}
    private static double display(double v){return v<=.0031308?v*12.92:1.055*Math.pow(v,1/2.4)-.055;}
    private static float[] pixel(Minecraft mc,ResourceLocation texture,int x,int y){
        int id=mc.getTextureManager().getTexture(texture).getId();
        try(var state=new NativeDynamicDyePbr.State(new int[]{0})){
            int pack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
            int[] keys={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS};
            int[] old=new int[keys.length];for(int i=0;i<keys.length;i++)old[i]=GL11.glGetInteger(keys[i]);
            int fbo=GL30.glGenFramebuffers();
            try{
                GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);for(int key:keys)GL11.glPixelStorei(key,key==GL11.GL_PACK_ALIGNMENT?1:0);
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,fbo);GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,id,0);
                GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);check(GL30.glCheckFramebufferStatus(GL30.GL_READ_FRAMEBUFFER)==GL30.GL_FRAMEBUFFER_COMPLETE,"pixel FBO incomplete");
                var value=BufferUtils.createFloatBuffer(4);GL11.glReadPixels(x,y,1,1,GL11.GL_RGBA,GL11.GL_FLOAT,value);float[] result=new float[4];value.get(result);return result;
            }finally{GL30.glDeleteFramebuffers(fbo);for(int i=0;i<keys.length;i++)GL11.glPixelStorei(keys[i],old[i]);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pack);}
        }
    }
    private static double[] sample(BufferedImage image,double u,double v,boolean linear)throws Exception{
        var method=NativeDyeSynth.class.getDeclaredMethod("sample",BufferedImage.class,double.class,double.class,boolean.class);method.setAccessible(true);
        return (double[])method.invoke(null,image,u,v,linear);
    }
    static JsonObject run(Minecraft mc,ItemStack stack,ClientSkinManager.MaterialSet owner){
        check(MeshShaders.isIrisShaderPackInUse(),"Photon required");
        check(owner!=null&&owner.dynamicMaterial()!=null&&NativeGearViewColor.hasPbrShellEmission(owner.color()),"full live shell owner absent");
        check(owner.color().equals(NativeDynamicDyePbr.lastShellColor())&&NativeDynamicDyePbr.lastShellInputs().firstPerson(),"real weapon draw did not consume its shell snapshot");
        try{
            var source=owner.key().request().base();String path=source.getPath();if(path.endsWith(".png"))path=path.substring(0,path.length()-4);
            JsonObject metadata;try(var reader=mc.getResourceManager().getResourceOrThrow(source.withPath(path+".view.json")).openAsReader()){metadata=JsonParser.parseReader(reader).getAsJsonObject();}
            var mask=image(mc,ResourceLocation.parse(metadata.get("mask").getAsString()));
            var raw=image(mc,ResourceLocation.parse(metadata.get("raw_color").getAsString()));
            var programs=metadata.getAsJsonArray("emission_programs");var points=new Point[programs.size()];int dyeMask=0;
            for(int i=0;i<programs.size();i++){var p=programs.get(i).getAsJsonObject();if(p.has("raw_color_uses_dye")&&p.get("raw_color_uses_dye").getAsBoolean())dyeMask|=1<<i;}
            var mapTexture=mc.getTextureManager().getTexture(owner.dynamicMaterial().mapping());
            var pixelsField=mapTexture.getClass().getDeclaredField("pixels");pixelsField.setAccessible(true);float[] mapping=(float[])pixelsField.get(mapTexture);
            int dyedTexels=0;
            for(int y=0;y<mask.getHeight();y++)for(int x=0;x<mask.getWidth();x++){
                int m=mask.getRGB(x,y),slot=(m>>>8&255)-1,weight=(m&255)*256+(raw.getRGB(x,y)>>>24);
                if((m>>>24)>=128&&slot>=0&&slot<points.length&&weight>0){
                    if((dyeMask&(1<<slot))!=0){dyedTexels++;check(mapping[(y*mask.getWidth()+x)*4+3]>=.5,"authored dyed shell texel lacks producer mapping");}
                    // Mid-range weights expose changes that LDR saturation hides
                    // at the brightest point. The original u16 is still exact.
                    if(points[slot]==null||Math.abs(weight-8192)<Math.abs(points[slot].weight()-8192))points[slot]=new Point(x,y,slot,weight);
                }
            }
            var other=stack.copy();other.remove(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_INSTANCE_ID.get());
            com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(other);
            other.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(),2);
            check(!com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack).equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(other)),"two independent weapon identities required");
            var otherInput=NativeGearViewColor.InputSnapshot.capture(other,true,1);
            var fallback=MeshRenderTypes.entityCutoutTriangles(owner.color());long beforeSelection=NativeDynamicDyePbr.shellUpdates();
            var hip=NativeGearRenderer.select(owner.color(),fallback,stack,true,0);
            var ads=NativeGearRenderer.select(owner.color(),fallback,other,true,1);
            var world=NativeGearRenderer.select(owner.color(),fallback,other,false,1);
            var worldInput=NativeGearViewColor.InputSnapshot.capture(other,false,1);
            other.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(),0);
            check(hip!=ads&&hip!=fallback&&ads!=fallback,"immutable input batches were merged");
            check(beforeSelection==NativeDynamicDyePbr.shellUpdates(),"selection mutated the shared GPU owner");
            var result=new JsonObject();var rows=new JsonArray();float[] first=null,last=null;int changed=0;double maxError=0;
            var binding=owner.dynamicMaterial();var albedo=image(mc,binding.albedo());var gs=image(mc,binding.stack());var normal=image(mc,binding.normal());
            var details=new BufferedImage[6];for(int i=0;i<6;i++)details[i]=image(mc,binding.details()[i]);
            for(int phase=0;phase<4;phase++){
                float aim=phase==1?1:0;var type=phase==1?ads:phase==3?world:hip;long before=NativeDynamicDyePbr.shellUpdates();
                type.setupRenderState();
                try{
                    if(phase<3)check(NativeDynamicDyePbr.shellUpdates()>before,"same-frame input change was skipped");
                    var input=phase==1?otherInput:phase==3?worldInput:NativeGearViewColor.InputSnapshot.capture(stack,true,aim);
                    // Equal evaluated fields may skip the world recompute; the
                    // first three phases must publish their precise captured input.
                    if(phase<3)check(NativeDynamicDyePbr.lastShellInputs().equals(input),"batch borrowed a mutated or later owner input");
                    var shell=NativeGearViewColor.pbrShell(owner.color(),input,NativeDynamicDyePbr.lastSeconds());
                    var fields=NativeDynamicDyePbr.lastFields();
                    for(var p:points){
                        check(p!=null,"source program lacks nonzero texels");var map=pixel(mc,binding.mapping(),p.x(),p.y());
                        boolean dyed=(dyeMask&(1<<p.program()))!=0;check(!dyed||map[3]>=.5,"dyed shell pixel has no actual source recipe");
                        double[] sourceRgb=rgba(raw,p.x(),p.y(),true);double ao;
                        if(map[3]>=.5){
                            int slot=Math.round(map[2]),channel=slot/2,part=slot%2;
                            var jsonFields=new JsonObject();for(int i=0;i<21;i++)jsonFields.add(NativeDyeFields.NAMES.get(i),new Gson().toJsonTree(fields[channel*21+i]));
                            float[] dd=fields[channel*21],dn=fields[channel*21+1];
                            var mode=binding.program().getClass().getDeclaredMethod("uvMode");mode.setAccessible(true);boolean nativeUv=(int)mode.invoke(binding.program())==3;
                            double dv=map[1]*dd[1]+dd[3],nv=map[1]*dn[1]+dn[3];
                            var recipes=binding.program().getClass().getDeclaredMethod("recipes");recipes.setAccessible(true);float[][] r=(float[][])recipes.invoke(binding.program());int recipe=(Math.round(map[3])-1)*4;
                            var sourceGs=rgba(gs,p.x(),p.y(),false);ao=sourceGs[0];
                            if(dyed)sourceRgb=NativeDyeSynth.shade(rgba(albedo,p.x(),p.y(),true),sourceGs,rgba(normal,p.x(),p.y(),false),
                                sample(details[channel*2],map[0]*dd[0]+dd[2],nativeUv?1-dv:dv,true),
                                sample(details[channel*2+1],map[0]*dn[0]+dn[2],nativeUv?1-nv:nv,false),jsonFields,part==0?"Primary":"Secondary",
                                new double[]{r[recipe][0],r[recipe][1]},null,new double[]{r[recipe+3][0],r[recipe+3][1]})[5];
                        }else ao=pixel(mc,binding.fallbackNormal(),p.x(),p.y())[2];
                        var e=shell.colors()[p.program()];if(!dyed)for(int c=0;c<3;c++)sourceRgb[c]*=e[3];
                        double[] emission={e[0]*p.weight()/65535.,e[1]*p.weight()/65535.,e[2]*p.weight()/65535.};
                        var expected=NativeDyeSynth.gbuffer(sourceRgb,emission,ao);var actual=pixel(mc,owner.color(),p.x(),p.y());var spec=pixel(mc,owner.specular(),p.x(),p.y());
                        for(int c=0;c<3;c++)maxError=Math.max(maxError,Math.abs(actual[c]-display(expected[0][c])));
                        double radiance=Math.max(expected[0][0],Math.max(expected[0][1],expected[0][2]))*NativeDyeSynth.emissionScalar(expected[1][3]);
                        double glow=radiance>0?Math.max(1,Math.floor(Math.clamp(radiance,0.,1.)*254+.5))/255.:1;
                        maxError=Math.max(maxError,Math.abs(spec[3]-glow));
                        if(p.program()==0){if(phase==0)first=actual;if(phase==1)for(int c=0;c<3;c++)if(Math.abs(first[c]-actual[c])>1./255)changed++;if(phase==2)last=actual;}
                        if(phase==3&&p.program()==0)for(int c=0;c<3;c++)check(Math.abs(first[c]-actual[c])<=1./255,"world draw borrowed first-person ADS");
                        var row=new JsonObject();row.addProperty("phase",phase);row.addProperty("aim",aim);row.addProperty("captured_rounds",input.roundsLoaded());row.addProperty("first_person",input.firstPerson());row.addProperty("program",p.program());row.addProperty("weight_u16",p.weight());row.addProperty("dyed_raw",dyed);row.addProperty("actual_mapped",map[3]>=.5);row.add("gpu_color",new Gson().toJsonTree(actual));row.add("gpu_specular",new Gson().toJsonTree(spec));rows.add(row);
                    }
                }finally{type.clearRenderState();}
            }
            check(maxError<=2./255,"original CPU/GPU shell mismatch "+maxError);check(changed>0,"actual ADS source contribution did not change PBR pixels");
            for(int c=0;c<3;c++)check(Math.abs(first[c]-last[c])<=1./255,"HIP/ADS/HIP changed owner or clock");
            check(!NativeDynamicDyePbr.failed(),"producer failed");
            result.addProperty("status","passed");result.addProperty("original_raw_weight_preserved",true);result.addProperty("selection_has_no_gpu_side_effect",true);result.addProperty("same_frame_hip_ads_hip",true);result.addProperty("two_weapon_identities_same_color",true);result.addProperty("source_dyed_shell_texels_all_mapped",dyedTexels);result.addProperty("original_cpu_gpu_max_error",maxError);result.addProperty("actual_ads_changed_channels",changed);result.addProperty("view_dependent_color_restored",false);result.add("pixels",rows);return result;
        }catch(Exception error){throw new IllegalStateException("Photon shell pixel fixture",error);}
    }
}
