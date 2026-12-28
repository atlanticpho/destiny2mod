package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** Actual Lens declarations and original binding-call parity; no GL context. */
public final class NativeLensTextureReadsChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("unlisted_test",path);}
    private static ResourceLocation png(NativeLensRenderer.Texture texture){
        var source=ResourceLocation.parse(texture.texture);
        return ResourceLocation.fromNamespaceAndPath(source.getNamespace(),"textures/"+source.getPath()+".png");
    }
    private static void originalSample(List<ResourceLocation> reads,NativeLensRenderer.Texture texture,int anisotropy){
        // sampledTexture(t, ..., 0) delegates to resolve(base,mips): only that
        // overload returns the original SimpleTexture RL for zero/one mip.
        if(anisotropy==0&&(texture.mips==null||texture.mips.length<2))reads.add(png(texture));
    }
    /** Independent enumeration of the original finishLenses binding order.
     * Deliberately does not use any NativeLensTextureReads predicate. */
    private static List<ResourceLocation> originalBindings(NativeLensRenderer.Layer l,ResourceLocation color,ResourceLocation normal){
        var reads=new ArrayList<ResourceLocation>();
        boolean gear="d2_lens_gear_cube_v1".equals(l.program),pattern="d2_lens_gear_pattern_v1".equals(l.program);
        if(pattern&&l.gear_variant==46)return reads;
        if(!pattern||!(l.gear_variant==16||l.gear_variant==48||l.gear_variant==57)){
            if(l.mask_lod==null)reads.add(color);else originalSample(reads,l.mask,l.mask_anisotropy);
        }
        if(l.gear_variant!=54&&l.gear_variant!=55)for(var face:l.faces)originalSample(reads,face,0);
        boolean flow="d2_gear_flow_v1".equals(l.program),mask="d2_emissive_mask_v1".equals(l.program);
        if(mask||flow)reads.add(png(l.gstack));
        if("d2_body_gear_add_v1".equals(l.program)||"d2_body_gear_depth_v1".equals(l.program))reads.add(png(l.gstack));
        if(flow)for(int j=0;j<3;j++)originalSample(reads,l.flow_textures[j],0);
        if(gear||pattern){
            if(!pattern||(!java.util.Set.of(26,31,46,48,53,56,57,58,59).contains(l.gear_variant)&&(l.gear_variant<36||l.gear_variant>=40))){
                if(!pattern||l.gear_variant!=54&&l.gear_variant!=55)reads.add(normal); // Actual captured normal bypasses sampledTexture, even with many mips.
                if(!pattern||l.gear_variant!=43){
                    if(l.gstack_anisotropy>0)originalSample(reads,l.gstack,l.gstack_anisotropy);else reads.add(png(l.gstack));
                }
            }
            if(pattern&&(l.gear_variant==26||l.gear_variant==27||l.gear_variant==32||l.gear_variant==34||l.gear_variant==52||l.gear_variant==56)){
                for(int j=0;j<3;j++)if(l.gear_variant!=52&&l.gear_variant!=56)originalSample(reads,l.flow_textures[j],0);
            }
            if(pattern&&l.pattern_aux!=null)originalSample(reads,l.pattern_aux,0);
        }
        if(pattern&&l.gear_variant==59){originalSample(reads,l.gstack,0);originalSample(reads,l.normal,0);}
        if(pattern&&l.gear_variant==43)originalSample(reads,l.gstack,0);
        // Linear mip and overwritten bindings do not require SimpleTexture reads.
        if(pattern&&(l.gear_variant==54||l.gear_variant==55))originalSample(reads,l.normal,l.normal_anisotropy);
        // detail_normal always takes the original anisotropic NativeMipTexture path.
        if(pattern&&(l.gear_variant==44||l.gear_variant==45||l.gear_variant>=60)){
            for(var texture:l.pattern_textures)originalSample(reads,texture,0);
        }
        return reads;
    }
    private static List<ResourceLocation> actual(NativeLensRenderer.Layer layer,ResourceLocation color,ResourceLocation normal){
        var result=new ArrayList<ResourceLocation>();NativeLensTextureReads.directReads(layer,color,normal,result::add);return result;
    }
    private static void parity(NativeLensRenderer.Layer layer,ResourceLocation color,ResourceLocation normal,String label){
        var expected=originalBindings(layer,color,normal);var prepared=actual(layer,color,normal);
        check(prepared.equals(expected),label+" direct read/order mismatch expected="+expected+" actual="+prepared);
    }
    private static NativeLensRenderer.Texture texture(String name,int levels){
        var texture=new NativeLensRenderer.Texture();texture.texture="unlisted_test:native/"+name;
        if(levels>=0){texture.mips=new NativeLensRenderer.Texture[levels];for(int i=0;i<levels;i++)texture.mips[i]=texture(name+"_mip"+i,-1);}
        return texture;
    }
    private static NativeLensRenderer.Layer layer(String program,int variant,int levels){
        var l=new NativeLensRenderer.Layer();l.program=program;l.gear_variant=variant;l.faces=new NativeLensRenderer.Texture[0];
        l.mask=texture("new_mask",levels);l.normal=texture("new_normal",levels);l.gstack=texture("new_gstack",levels);
        l.flow_textures=new NativeLensRenderer.Texture[]{texture("new_flow0",levels),texture("new_flow1",levels),texture("new_flow2",levels)};
        l.pattern_aux=texture("new_aux",levels);l.detail_normal=texture("new_detail",2);
        l.pattern_textures=new NativeLensRenderer.Texture[]{texture("new_pattern0",levels),texture("new_pattern1",levels)};
        return l;
    }
    private static void boundaries(){
        var color=id("textures/actual_dyed_color.png");var normal=id("textures/actual_dyed_normal.png");
        var basic=layer("d2_lens_radial_cube_v1",0,-1);
        check(actual(basic,color,null).equals(List.of(color)),"only actual selected draw, empty faces, captured color override");
        var neverQueued=layer("d2_emissive_mask_v1",0,-1);
        check(!actual(basic,color,null).contains(png(neverQueued.gstack)),"other profile layers are not preparation roots");
        for(int levels:new int[]{-1,0,1,2}){
            basic.mask=texture("mask_levels"+levels,levels);basic.mask_lod=new float[4];
            check(actual(basic,color,null).equals(levels<2?List.of(png(basic.mask)):List.of()),"mask zero/one mips direct, multi-mip native-only levels="+levels);
        }
        basic.mask_anisotropy=1;
        check(actual(basic,color,null).isEmpty(),"authored anisotropic sampler never requests SimpleTexture image");
        var gear=layer("d2_lens_gear_cube_v1",0,3);
        check(actual(gear,color,normal).equals(List.of(color,normal,png(gear.gstack))),"captured normal and non-anisotropic raw gstack remain direct despite multi-mips");
        gear.gstack_anisotropy=4;
        check(actual(gear,color,normal).equals(List.of(color,normal)),"native anisotropic gstack excluded while captured normal retained");
        var fortyEight=layer("d2_lens_gear_pattern_v1",48,3);fortyEight.mask_lod=new float[4];
        check(actual(fortyEight,color,normal).isEmpty(),"variant48 samples native linear mips without unused direct normal/gstack bindings");
        var detail=layer("d2_lens_gear_pattern_v1",54,2);detail.normal_anisotropy=1;
        check(!actual(detail,color,normal).contains(png(detail.normal))&&!actual(detail,color,normal).contains(png(detail.detail_normal)),"detail anisotropic source reads excluded without a duplicate captured normal");
        check(!actual(detail,color,normal).contains(normal),"detail normal uses native sampler instead of captured normal");
        var repeated=layer("d2_lens_radial_cube_v1",0,0);repeated.faces=new NativeLensRenderer.Texture[]{repeated.mask,repeated.mask};
        check(actual(repeated,png(repeated.mask),null).equals(List.of(png(repeated.mask),png(repeated.mask),png(repeated.mask))),"binding list preserves duplicate calls; frame scope owns deduplication");
        for(int variant=0;variant<=65;variant++)for(int levels:new int[]{-1,1,2})for(int anisotropy:new int[]{0,1}){
            var l=layer("d2_lens_gear_pattern_v1",variant,levels);l.mask_lod=new float[4];
            l.mask_anisotropy=anisotropy;l.normal_anisotropy=anisotropy;l.gstack_anisotropy=anisotropy;
            parity(l,color,normal,"new declaration variant="+variant+" mips="+levels+" anisotropy="+anisotropy);
        }
    }
    private static String body(String source,String signature){
        int start=source.indexOf(signature);check(start>=0,"missing production entry "+signature);
        start=source.indexOf('{',start);int depth=1,end=start+1;
        while(end<source.length()&&depth>0){char c=source.charAt(end++);if(c=='{')depth++;else if(c=='}')depth--;}
        check(depth==0,"unbalanced production entry "+signature);return source.substring(start+1,end-1).replaceAll("\\s+","");
    }
    private static void productionReaderContract(Path assets)throws Exception{
        var java=assets.getParent().getParent().resolve("java/com/atlanticpho/destiny2mod/client/render");
        var source=Files.readString(java.resolve("NativeLensRenderer.java"));
        var compact=source.replaceAll("\\s+","");
        check(compact.contains("@SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)publicstaticvoidbegin("),"frame owner begins before ordinary Pre observers");
        check(compact.contains("@SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)publicstaticvoidend("),"frame owner retires after ordinary Post observers");
        var begin=body(source,"public static void begin(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre");
        check(begin.indexOf("closeFrameImages();")<begin.indexOf("frameImages=PreparedTextureImages.prepare("),"Pre retires previous owner before new empty frame scope");
        check(begin.contains("PreparedTextureImages.prepare(Minecraft.getInstance().getResourceManager(),net.minecraft.Util.backgroundExecutor());"),"frame owner starts empty, with no profile texture scan");
        check(body(source,"public static void end(net.neoforged.neoforge.client.event.RenderFrameEvent.Post").contains("closeFrameImages();"),"Post closes frame owner");
        check(body(source,"private static void closeFrameImages()").contains("frameImages=null;if(images!=null)images.close();"),"frame owner retires its reference before release");
        var prepare=body(source,"private static void prepareImages(Draw draw)");
        check(prepare.contains("NativeLensTextureReads.directReads(draw.layer,draw.colorTexture,draw.normalTexture,"),"actual captured layer and overrides are preparation roots");
        check(prepare.contains("textures.getTexture(location,null)==null)images.request(net.minecraft.Util.backgroundExecutor(),location)"),"resident exact texture bypasses CPU request without changing upload location");
        check(prepare.contains("images==null||!layerAvailable(draw.layer)")&&compact.contains("returnshader!=null&&shaderFor(layer)!=null;"),"unvisited/unsupported draws submit no preparation");
        check(source.replaceAll("\\s+","").contains("QUEUE.add(draw);if(drawn==null||drawn.material==null)prepareImages(draw);"),"preparation starts when actual draw queues, before later geometry flush");
        check(source.split("PreparedTextureImages\\.prepare\\(",-1).length==2,"no late/preview scope creation inside an unknown Iris child");
        var finish=body(source,"private static void finishLenses(boolean opaqueOnly)");
        for(var predicate:List.of("directGstack","gearNormals","patternFlow","linearFlow","normal59","gstack43","detailNormals","patternTextures"))
            check(finish.contains("NativeLensTextureReads."+predicate+"(l)"),"binding and preparation share actual predicate "+predicate);
        check(finish.contains("RenderSystem.setShaderTexture(7,d.normalTexture)"),"captured normal still uses original direct texture upload path");
        check(finish.contains("NativeLensTextureReads.linearMask(l)?linearMipTexture(l.mask")&&finish.contains("l.gear_variant==48){RenderSystem.setShaderTexture(8,linearMipTexture(l.gstack"),"variant48 selects native linear mask and gstack without overwritten direct reads");
        var mip=Files.readString(java.resolve("NativeMipTexture.java")).replaceAll("\\s+","");
        check(mip.contains("if(mips==null||mips.length<2)returnbase;"),"original mip reader's direct SimpleTexture boundary remains unchanged");
        check(source.replaceAll("\\s+","").contains("returnanisotropy==0?sampledTexture(t):NativeMipTexture.resolve(t,srgb,lod,anisotropy,wrap);"),"authored anisotropic path bypasses SimpleTexture regardless of mip count");
        check(compact.contains("returnNativeLensTextureReads.directSample(t)?texture(t):NativeMipTexture.resolve(texture(t),t.mips);"),"real sampled binding uses the same direct-image boundary as preparation");
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>2)throw new IllegalArgumentException("assetsdir [report]");
        var assets=Path.of(args[0]).toAbsolutePath().normalize();var gson=new Gson();
        var programs=new LinkedHashMap<String,Integer>();var variants=new LinkedHashSet<Integer>();var distinct=new LinkedHashSet<ResourceLocation>();
        int profiles=0,layers=0,calls=0;var documents=new ArrayList<Map<String,Object>>();
        try(var paths=Files.walk(assets)){
            for(var path:paths.filter(Files::isRegularFile).filter(p->p.getFileName().toString().endsWith("_lens.json"))
                    .filter(p->assets.relativize(p).toString().replace('\\','/').contains("/native/")).sorted().toList()){
                NativeLensRenderer.Profile profile;try(var reader=Files.newBufferedReader(path)){profile=gson.fromJson(reader,NativeLensRenderer.Profile.class);}
                check(profile!=null&&profile.layers!=null,"actual profile has layers "+path);profiles++;int profileCalls=0;
                NativeLensRenderer.prepare(profile);
                boolean depth=false;
                if(profile.distortions!=null)for(var distortion:profile.distortions)depth|=distortion.enabled();
                for(var layer:profile.layers)depth|="d2_body_band_depth_v1".equals(layer.program)
                    ||"d2_body_gear_depth_v1".equals(layer.program);
                check(depth==profile.usesSceneDepth,"prepared scene-depth demand "+path);
                for(int i=0;i<profile.layers.length;i++){
                    var layer=profile.layers[i];var color=png(layer.mask);var normal=layer.normal==null?null:png(layer.normal);
                    parity(layer,color,normal,path+"#"+i);var reads=actual(layer,color,normal);
                    var selectedColor=id("textures/captured_new_color_"+i+".png");var selectedNormal=id("textures/captured_new_normal_"+i+".png");
                    parity(layer,selectedColor,selectedNormal,path+"#"+i+" captured override");
                    layers++;calls+=reads.size();profileCalls+=reads.size();distinct.addAll(reads);
                    programs.merge(layer.program,1,Integer::sum);if("d2_lens_gear_pattern_v1".equals(layer.program))variants.add(layer.gear_variant);
                }
                documents.add(Map.of("uses_scene_depth",profile.usesSceneDepth,"profile",assets.relativize(path).toString().replace('\\','/'),"layers",profile.layers.length,"direct_calls",profileCalls));
            }
        }
        check(profiles>0&&layers>0,"actual Lens declarations visited");boundaries();productionReaderContract(assets);
        var report=new LinkedHashMap<String,Object>();report.put("checks",checks);report.put("profiles",profiles);report.put("layers",layers);
        report.put("direct_binding_calls",calls);report.put("distinct_direct_images",distinct.size());report.put("programs",programs);report.put("pattern_variants",variants);
        report.put("documents",documents);report.put("actual_gl_upload",false);report.put("actual_frame_execution",false);
        if(args.length==2)Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));
        System.out.println("NativeLensTextureReadsChecks PASS checks="+checks+" profiles="+profiles+" layers="+layers+" direct_calls="+calls+" actual_GL=false actual_frame_execution=false");
    }
}
