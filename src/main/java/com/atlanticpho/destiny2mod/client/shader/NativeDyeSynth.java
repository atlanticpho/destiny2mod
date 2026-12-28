package com.atlanticpho.destiny2mod.client.shader;

import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;

/** Source PlayerGear material synthesis. Inputs are neutral source plates, never factory-tinted RGB. */
public final class NativeDyeSynth {
    public static final String SCHEMA = "destiny_native_dye_v1";
    public static final int VERSION = 11;
    private static final double[] DEFAULT_BASE_METALLIC = {7.96875,0};
    @FunctionalInterface public interface ImageLoader { BufferedImage load(String path) throws IOException; }
    public record Output(BufferedImage color, BufferedImage normal, BufferedImage specular, BufferedImage emission,
                         BufferedImage emissionWeights, float emissionWeightScale, BufferedImage material,
                         BufferedImage rawColor) {}
    // Compile the two subslots once per selected dye. The per-texel loop reads plain vectors.
    record Surface(double[] params, double[] worn, double[] wear, double[] advanced,
                           double[] tint, double[] wornTint, double[] roughness, double[] wornRoughness,
                           double[] specAa, double[] emissive) {
        static Surface read(JsonObject fields,String prefix){
            return new Surface(field(fields,prefix+"MaterialParams"),field(fields,prefix+"WornMaterialParameters"),
                field(fields,prefix+"WearRemap"),field(fields,prefix+"MaterialAdvancedParams"),
                field(fields,prefix+"AlbedoTint"),field(fields,prefix+"WornAlbedoTint"),
                field(fields,prefix+"RoughnessRemap"),field(fields,prefix+"WornRoughnessRemap"),
                field(fields,"SpecAaTransform"),field(fields,prefix+"EmissiveTintColorAndIntensityBias"));
        }
    }
    record Dye(Surface primary, Surface secondary, double[] diffuseTransform, double[] normalTransform, BufferedImage diffuse, BufferedImage normal, boolean[] dynamic) {}
    private NativeDyeSynth() {}

    public static void validateSize(JsonObject manifest,int w,int h)throws IOException{
        // A 2K source plate is not a 2K combined atlas. The native-density
        // importer packs several unchanged source crops into a larger container.
        String density=manifest.has("texel_density")?manifest.get("texel_density").getAsString():"";
        int maximum=("source_crop_1_to_1".equals(density)||"selected_source_crop_1_to_1".equals(density)||"scaled_native_atlas".equals(density))?8192:2048;
        if (w<=0 || h<=0 || w>maximum || h>maximum) throw new IOException("Native dye atlas exceeds its declared density budget");
    }

    public static Output synthesize(JsonObject manifest, JsonObject preset, ImageLoader weaponTextures,
                                    ImageLoader presetTextures) throws IOException {
        return synthesize(manifest,preset,weaponTextures,presetTextures,List.of());
    }

    public static Output synthesize(JsonObject manifest, JsonObject preset, ImageLoader weaponTextures,
                                    ImageLoader presetTextures, List<NativeDyeDecals.Input> decals) throws IOException {
        return synthesize(manifest,prepare(manifest,preset,weaponTextures,presetTextures,decals),weaponTextures,decals);
    }

    /** Request-local source samples shared by UV mapping and CPU synthesis. */
    public static final class Sources {
        public final JsonObject[] rows;
        public final boolean fullMaterial;
        public final BufferedImage slots;
        private final Dye[] dyes;
        private Sources(JsonObject[] rows,boolean fullMaterial,BufferedImage slots,Dye[] dyes) {
            this.rows=rows;this.fullMaterial=fullMaterial;this.slots=slots;this.dyes=dyes;
        }
        public BufferedImage detail(int index){return index%2==0?dyes[index/2].diffuse:dyes[index/2].normal;}
    }
    public static Sources prepare(JsonObject manifest,JsonObject preset,ImageLoader weaponTextures,
                                  ImageLoader presetTextures,List<NativeDyeDecals.Input> decals)throws IOException {
        if(decals.size()!=(manifest.has("decal_inputs")?manifest.getAsJsonArray("decal_inputs").size():0))
            throw new IOException("Missing prepared decal inputs");
        int w=manifest.get("width").getAsInt(), h=manifest.get("height").getAsInt();
        validateSize(manifest,w,h);
        var slots=load(weaponTextures,manifest.getAsJsonObject("inputs"),"slots",w,h);
        Dye[] dyes=new Dye[3];
        var selected=NativeDyeFields.selected(manifest,preset);
        boolean fullMaterial=NativeDyeFields.requiresMaterial(selected);
        for (JsonElement e:manifest.getAsJsonArray("default_dyes")) {
            JsonObject original=e.getAsJsonObject();
            int index=NativeDyeFields.channelIndex(manifest,original.get("channel").getAsString());
            if(index<0) continue;
            JsonObject row=selected[index];
            ImageLoader loader=row==original?weaponTextures:presetTextures;
            JsonArray textures=row.getAsJsonArray("textures");
            boolean[] dynamic=new boolean[2];
            if(row.has("tfx")&&row.getAsJsonObject("tfx").has("Pixel")){
                JsonObject program=row.getAsJsonObject("tfx").getAsJsonObject("Pixel");
                if(program.has("outputs"))for(var entry:program.getAsJsonObject("outputs").entrySet()){
                    JsonObject output=entry.getValue().getAsJsonObject();String field=output.has("field")?output.get("field").getAsString():"";
                    if(field.equals("PrimaryEmissiveTintColorAndIntensityBias"))dynamic[0]=true;
                    else if(field.equals("SecondaryEmissiveTintColorAndIntensityBias"))dynamic[1]=true;
                }
            }
            if(fullMaterial)Arrays.fill(dynamic,false);
            var fields=NativeDyeFields.evaluate(row,0);
            dyes[index]=new Dye(Surface.read(fields,"Primary"),Surface.read(fields,"Secondary"),
                field(fields,"DetailDiffuseTransform"),field(fields,"DetailNormalTransform"),
                loader.load(textures.get(0).getAsString()),loader.load(textures.get(1).getAsString()),dynamic);
        }
        for(Dye dye:dyes) if(dye==null) throw new IOException("Missing native dye channel");
        return new Sources(selected,fullMaterial,slots,dyes);
    }
    public static Output synthesize(JsonObject manifest,Sources sources,ImageLoader weaponTextures,
                                    List<NativeDyeDecals.Input> decals)throws IOException {
        var slots=sources.slots;
        int w=slots.getWidth(),h=slots.getHeight();
        Dye[] dyes=sources.dyes;
        boolean nativeUv=manifest.has("detail_uv_convention")&&"native_d3d".equals(manifest.get("detail_uv_convention").getAsString());
        JsonObject inputs=manifest.getAsJsonObject("inputs"), factory=manifest.getAsJsonObject("factory");
        BufferedImage albedo=load(weaponTextures,inputs,"albedo",w,h), stack=load(weaponTextures,inputs,"gstack",w,h);
        BufferedImage normals=load(weaponTextures,inputs,"normal",w,h);
        BufferedImage color=copy(load(weaponTextures,factory,"color",w,h));
        BufferedImage normal=copy(load(weaponTextures,factory,"normal",w,h));
        BufferedImage specular=copy(load(weaponTextures,factory,"specular",w,h));
        BufferedImage emission=copy(load(weaponTextures,factory,"emission",w,h));
        BufferedImage material=factory.has("material")?copy(load(weaponTextures,factory,"material",w,h)):new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        BufferedImage rawColor=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        boolean animated=Arrays.stream(dyes).anyMatch(d->d.dynamic[0]||d.dynamic[1]);
        BufferedImage weightImage=animated?new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB):null;
        float[] weights=animated?new float[w*h]:null;float weightScale=0;
        BufferedImage[] maps={color,normal,specular,emission,material,rawColor};
        Map<JsonObject,boolean[]> chartCoverage=animated?new IdentityHashMap<>():null;
        for(JsonElement element:manifest.getAsJsonArray("charts")) {
            JsonObject chart=element.getAsJsonObject(); JsonObject recipe=chart.getAsJsonObject("recipe");
            double[] decode=vector(chart.getAsJsonArray("normal_decode"));
            double[] baseMetallic=baseMetallicScaleBias(chart);
            JsonObject light=staticEmission(chart.has("emission")&&!chart.get("emission").isJsonNull()?chart.getAsJsonObject("emission"):null);
            var lighting=Light.read(light);
            boolean textureSlots="texture".equals(recipe.get("dye_selection").getAsString());
            double[] tint=chart.has("color_tint")?vector(chart.getAsJsonArray("color_tint")):null;
            if(tint!=null&&tint.length!=3)throw new IOException("Invalid forward source color tint");
            boolean keepEmission=light==null&&chart.has("preserve_factory_emission")&&chart.get("preserve_factory_emission").getAsBoolean();
            int[] rect=ints(chart.getAsJsonArray("rect")); boolean[] covered=new boolean[rect[2]*rect[3]];
            for(JsonElement te:chart.getAsJsonArray("triangles")) {
                double[] t=vector(te.getAsJsonArray());
                double det=(t[3]-t[5])*(t[0]-t[4])+(t[4]-t[2])*(t[1]-t[5]);
                if(Math.abs(det)<1e-9)continue;
                int x0=Math.max(rect[0],(int)Math.floor(Math.min(t[0],Math.min(t[2],t[4]))));
                int x1=Math.min(rect[0]+rect[2]-1,(int)Math.ceil(Math.max(t[0],Math.max(t[2],t[4]))));
                int y0=Math.max(rect[1],(int)Math.floor(Math.min(t[1],Math.min(t[3],t[5]))));
                int y1=Math.min(rect[1]+rect[3]-1,(int)Math.ceil(Math.max(t[1],Math.max(t[3],t[5]))));
                for(int y=y0;y<=y1;y++) for(int x=x0;x<=x1;x++) {
                    double a=((t[3]-t[5])*(x+.5-t[4])+(t[4]-t[2])*(y+.5-t[5]))/det;
                    double b=((t[5]-t[1])*(x+.5-t[4])+(t[0]-t[4])*(y+.5-t[5]))/det,c=1-a-b;
                    if(Math.min(a,Math.min(b,c))< -1e-6)continue;
                    int slot=textureSlots ? slots.getRGB(x,y)&255 : (int)t[12];
                    if(slot<0 || slot>=6)continue;
                    double u=a*t[6]+b*t[8]+c*t[10],v=a*t[7]+b*t[9]+c*t[11];
                    Dye dye=dyes[slot/2];Surface surface=slot%2==0?dye.primary:dye.secondary;
                    double[] dd=dye.diffuseTransform,dn=dye.normalTransform;
                    double dv=v*dd[1]+dd[3],nv=v*dn[1]+dn[3];
                    double[] detail=sample(dye.diffuse,u*dd[0]+dd[2],nativeUv?1-dv:dv,true);
                    double[] detailNormal=sample(dye.normal,u*dn[0]+dn[2],nativeUv?1-nv:nv,false);
                    double[] gs=rgba(stack.getRGB(x,y),false);
                    double[][] result=shade(rgba(albedo.getRGB(x,y),true),gs,
                        rgba(normals.getRGB(x,y),false),detail,detailNormal,surface,decode,lighting,baseMetallic);
                    // Verified forward PlayerGear 15 multiplies the dye-active
                    // source color by its owned cb4 RGB before view lighting.
                if(tint!=null && gs[3]>=40.0/255){
                        for(int k=0;k<3;k++)result[0][k]*=tint[k];
                    }
                    int alpha=color.getRGB(x,y)>>>24;
                    color.setRGB(x,y,encode(result[0],true,alpha));
                    normal.setRGB(x,y,encode(result[1],false,255));
                    int glow=keepEmission?specular.getRGB(x,y)>>>24:(int)Math.round(result[2][3]*255);
                    specular.setRGB(x,y,encode(result[2],false,glow));
                    if(!keepEmission)emission.setRGB(x,y,encode(result[3],true,max(result[3])>0?alpha:0));
                    material.setRGB(x,y,materialPixel(gs,surface.params,surface.worn,surface.wear,surface.advanced,
                        chart.has("base_iridescence")?chart.get("base_iridescence").getAsDouble():-1,baseMetallic)
                        |(int)Math.round(sat(result[4][3])*255));
                    // RGB is the neutral lit color C; A is source gstack.R, NOT mesh coverage.
                    // The dynamic shader needs both to assemble original o0 and o2 at draw time.
                    rawColor.setRGB(x,y,encode(result[5],true,(stack.getRGB(x,y)>>16)&255));
                if(animated&&dye.dynamic[slot%2]&&lighting!=null&&lighting.fixed==null){
                    float weight=(float)(gs[3]>=40.0/255?Math.pow(sat((gs[2]-.156862751)*1.18604648),lighting.power)
                            *lighting.gain*remap(sat((gs[3]-.188235298)*1.231884),surface.wear):0);
                        weight=Math.max(0,weight);weights[y*w+x]=weight;weightScale=Math.max(weightScale,weight);
                        weightImage.setRGB(x,y,(weight>0?alpha:0)<<24|slot<<16);
                        emission.setRGB(x,y,0); // Dynamic E replaces only this dye's contribution.
                        specular.setRGB(x,y,0xff000000|(specular.getRGB(x,y)&0xffffff));
                    }
                    covered[(y-rect[1])*rect[2]+x-rect[0]]=true;
                }
            }
            // Fill only this material's chart edges. Never borrow a neighbouring part's dye.
            if(animated)chartCoverage.put(chart,covered.clone());
            gutter(maps,rect,covered,manifest.get("gutter").getAsInt());
        }
        if(animated){
            if(weightScale>0)for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                int encoded=Math.min(65535,Math.round(weights[y*w+x]/weightScale*65535));
                weightImage.setRGB(x,y,weightImage.getRGB(x,y)|encoded);
            }
            BufferedImage[] weightMaps={weightImage};
            // Atlas gutters are categorical: copy nearest complete (slot, weight), never average slots.
            for(JsonElement ce:manifest.getAsJsonArray("charts")){
                int[] r=ints(ce.getAsJsonObject().getAsJsonArray("rect"));boolean[] coverage=chartCoverage.get(ce.getAsJsonObject());
                gutter(weightMaps,r,coverage,manifest.get("gutter").getAsInt());
            }
        }
        int margin=manifest.get("gutter").getAsInt();
        for(var input:decals)NativeDyeDecals.apply(input,dyes,margin,color,specular,material,rawColor);
        if(manifest.has("constant_dyes"))for(var e:manifest.getAsJsonArray("constant_dyes")){
            var tile=e.getAsJsonObject();
            int index=NativeDyeFields.channelIndex(manifest,tile.get("channel").getAsString());
            constantSurface(tile,dyes[index].primary,margin,color,specular,material,rawColor,emission);
        }
        return new Output(color,normal,specular,emission,weightImage,Math.max(1e-12f,weightScale),material,rawColor);
    }

    // Texture-free thermal pixels use the selected b7 primary constants.
    // No entity plate, vertex selector, or detail texture participates here.
    private static void constantSurface(JsonObject tile,Surface surface,int margin,BufferedImage color,
                                        BufferedImage spec,BufferedImage material,BufferedImage raw,BufferedImage glow){
        int[] r=ints(tile.getAsJsonArray("rect"));
        var base=vector(tile.getAsJsonArray("base"));
        for(int i=0;i<3;i++)base[i]=surface.tint[i]*sat(base[i]*4)+sat(base[i]-.25);
        var packed=gbuffer(base,vector(tile.getAsJsonArray("glow")),1);
        double smooth=remap(sat(tile.get("smooth").getAsDouble()),surface.roughness);
        double aa=sat(surface.advanced[1]);
        if(aa>1e-4)smooth=Math.min(smooth,(-2*aa-.2)*smooth*-5.00250101-2*aa);
        double metal=sat(surface.params[3]),index=surface.advanced[0];
        double code=index>=0&&metal<=.0500000007?(index+128.5)/256:0;
        double scalar=emissionScalar(packed[1][3]);
        var light=new double[]{packed[0][0]*scalar,packed[0][1]*scalar,packed[0][2]*scalar};
        int s=encode(new double[]{smooth,metal>=.5?1:10./255,0},false,max(light)>0?Math.max(1,(int)Math.round(sat(max(light))*254)):255);
        int m=encode(new double[]{code,metal,packed[1][3]},false,255);
        for(int y=r[1]-margin;y<r[1]+r[3]+margin;y++)for(int x=r[0]-margin;x<r[0]+r[2]+margin;x++){
            color.setRGB(x,y,encode(packed[0],true,255));spec.setRGB(x,y,s);material.setRGB(x,y,m);
            raw.setRGB(x,y,encode(base,true,255));glow.setRGB(x,y,encode(light,true,max(light)>0?255:0));
        }
    }
    /** R=Gbuffer0.A, G=continuous metalness; caller adds native Gbuffer2.Y in B. */
    public static int materialPixel(double[] gs,JsonObject fields,String prefix,double baseIndex){
        return materialPixel(gs,fields,prefix,baseIndex,DEFAULT_BASE_METALLIC);
    }
    public static double[] baseMetallicScaleBias(JsonObject chart){
        double[] result=chart.has("base_metallic_scale_bias")?vector(chart.getAsJsonArray("base_metallic_scale_bias")):DEFAULT_BASE_METALLIC.clone();
        return result;
    }
    public static int materialPixel(double[] gs,JsonObject fields,String prefix,double baseIndex,double[] baseMetallic){
        return materialPixel(gs,field(fields,prefix+"MaterialParams"),field(fields,prefix+"WornMaterialParameters"),
            field(fields,prefix+"WearRemap"),field(fields,prefix+"MaterialAdvancedParams"),baseIndex,baseMetallic);
    }
    private static int materialPixel(double[] gs,double[] params,double[] worn,double[] wearRemap,double[] advanced,
                                     double baseIndex,double[] baseMetallic){
        boolean active=gs[3]>=40.0/255;
        double wear=remap(sat((gs[3]-.188235298)*1.231884),wearRemap);
        double metal=active?mix(sat(worn[3]),sat(params[3]),wear):sat(gs[3]*baseMetallic[0]+baseMetallic[1]);
        // The source gates its index on the unworn material parameter, not interpolated metalness.
        double gate=active?sat(params[3]):sat(gs[3]*baseMetallic[0]+baseMetallic[1]);
        double index=active?advanced[0]:baseIndex;
        double encoded=gate<=.0500000007?(index+128.5)/256:0;
        return 0xff000000|((int)Math.round(sat(encoded)*255)<<16)|((int)Math.round(sat(metal)*255)<<8);
    }

    /** Source equations before scene lighting. Exposed for numerical tests against original PS outputs. */
    public static JsonObject staticEmission(JsonObject emission) {
        if(emission==null||!emission.get("dynamic").getAsBoolean()||!emission.has("factory_snapshot"))return emission;
        // The exporter only emits this snapshot after every selected source
        // expression input has a provider. Unknown dynamics retain their gap.
        var snapshot=emission.getAsJsonObject("factory_snapshot");
        double gain=snapshot.get("gain").getAsDouble();
        var resolved=emission.deepCopy();resolved.addProperty("dynamic",false);
        resolved.add("color",resolved.getAsJsonObject("factory_snapshot").get("color"));resolved.addProperty("gain",gain);
        return resolved;
    }

    public static double[][] shade(double[] albedo,double[] gs,double[] n,double[] detail,double[] dn,
                                    JsonObject fields,String pre,double[] decode,JsonObject emission) {
        return shade(albedo,gs,n,detail,dn,fields,pre,decode,emission,DEFAULT_BASE_METALLIC);
    }
    public static double[][] shade(double[] albedo,double[] gs,double[] n,double[] detail,double[] dn,
                                    JsonObject fields,String pre,double[] decode,JsonObject emission,double[] baseMetallic) {
        return shade(albedo,gs,n,detail,dn,Surface.read(fields,pre),decode,Light.read(staticEmission(emission)),baseMetallic);
    }
    private record Light(double power,double gain,double[] fixed){
        static Light read(JsonObject e){
            if(e==null||e.get("dynamic").getAsBoolean())return null;
            return new Light(e.get("mask_power").getAsDouble(),e.get("gain").getAsDouble(),
                    "dye".equals(e.get("kind").getAsString())?null:vector(e.getAsJsonArray("color")));
        }
    }
    private static double[][] shade(double[] albedo,double[] gs,double[] n,double[] detail,double[] dn,
                                    Surface surface,double[] decode,Light emission,double[] baseMetallic) {
        double[] params=surface.params,worn=surface.worn;
        double wear=remap(sat((gs[3]-.188235298)*1.231884),surface.wear);
        boolean active=gs[3]>=40.0/255;
        double[] tint=surface.tint,wt=surface.wornTint,color=new double[4];
        for(int i=0;i<3;i++)color[i]=active?mix(overlay(mix(wt[i],overlay(wt[i],detail[i]),sat(worn[0])),albedo[i]),
                overlay(mix(tint[i],overlay(tint[i],detail[i]),sat(params[0])),albedo[i]),wear):albedo[i];
        double detailRough=sat(detail[3]*sat(gs[1]*4)+sat(gs[1]-.25));
        double[] r=surface.roughness,wr=surface.wornRoughness;
        double rough=mix(mix(remap(gs[1],wr),remap(detailRough,wr),sat(worn[2])),
            mix(remap(gs[1],r),remap(detailRough,r),sat(params[2])),wear);
        double[] spec=surface.specAa,advanced=surface.advanced;
        double amount=mix(sat(worn[1]),sat(params[1]),wear),cavity=sat(dn[2]+spec[2]);
        rough=Math.min(rough,1+amount*(cavity-1));
        double aa=sat(advanced[1]);if(aa>1e-4)rough=Math.min(rough,(-2*aa-.2)*rough*-5.00250101-2*aa);
        if(!active)rough=gs[1];
        double metal=active?mix(sat(worn[3]),sat(params[3]),wear):sat(gs[3]*baseMetallic[0]+baseMetallic[1]);
        double nx=n[0]*decode[0]+decode[1],ny=n[1]*decode[0]+decode[1];
        if(active){nx+=(dn[0]*spec[0]+spec[1])*amount;ny+=(dn[1]*spec[0]+spec[1])*amount;}
        double nz=Math.sqrt(Math.max(0,1-nx*nx-ny*ny)),length=Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(length<1e-12){nx=ny=0;length=1;}
        double[] glow=new double[4];
        if(emission!=null) {
            double mask=Math.pow(sat((gs[2]-.156862751)*1.18604648),emission.power);
            double gain=emission.gain;
            if(emission.fixed==null) {
                double[] et=surface.emissive;
                if(active&&et[3]!=0)for(int i=0;i<3;i++)glow[i]=et[i]*gain*mask*wear;
            } else {for(int i=0;i<3;i++)glow[i]=emission.fixed[i]*gain*mask;}
        }
        double[] rawColor=color;
        double[][] packed=gbuffer(rawColor,glow,gs[0]);color=packed[0];
        double scalar=emissionScalar(packed[1][3]);
        for(int i=0;i<3;i++)glow[i]=color[i]*scalar;
        double radiance=max(glow),glowByte=radiance>0?Math.max(1,Math.round(sat(radiance)*254)):255;
        // LabPBR 1.3: unknown source conductor IDs use generic metal 255, dielectric F0=10.
        // The source o1 vector radius encodes SMOOTHNESS (debug_specular_smoothness), not roughness.
        return new double[][]{color,new double[]{nx/length*.5+.5,ny/length*.5+.5,sat(gs[0]),1},
            new double[]{sat(rough),metal>=.5?1:10.0/255,0,glowByte/255},glow,packed[1],rawColor};
    }
    /** Original PlayerGear MRT packing, excluding its separate scene-driven auxiliary emission. */
    public static double[][] gbuffer(double[] color,double[] emission,double sourceAo){
        double[] combined=new double[4];
        double gain=1-sat(Math.max(color[0]+emission[0],Math.max(color[1]+emission[1],color[2]+emission[2]))-1);
        for(int i=0;i<3;i++)combined[i]=color[i]*gain+emission[i];
        double peak=Math.max(1,max(combined));for(int i=0;i<3;i++)combined[i]/=peak;
        double encoded=.5*(sat(sourceAo)+sat(Math.log(Math.max(0,max(emission))+.0078125)/Math.log(2)*.0769230798+.538461566));
        return new double[][]{combined,new double[]{emission[0],emission[1],emission[2],encoded}};
    }
    /** Latest deferred consumer; scene exposure remains the renderer's explicit MC adapter. */
    public static double emissionScalar(double encoded){return Math.pow(2,sat(encoded*2-1.00784314)*13-7)-.0078125;}
    private static void gutter(BufferedImage[] images,int[] r,boolean[] covered,int margin){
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
                    for(BufferedImage image:images)image.setRGB(x+r[0],y+r[1],image.getRGB(from%w+r[0],from/w+r[1]));
                    covered[i]=true;
                }
            }
        }
        for(BufferedImage im:images)for(int y=-margin;y<h+margin;y++)for(int x=-margin;x<w+margin;x++){
            if(x>=0&&x<w&&y>=0&&y<h)continue;
            int dx=r[0]+x,dy=r[1]+y;if(dx>=0&&dy>=0&&dx<im.getWidth()&&dy<im.getHeight())
                im.setRGB(dx,dy,im.getRGB(r[0]+Math.max(0,Math.min(w-1,x)),r[1]+Math.max(0,Math.min(h-1,y))));
        }
    }
    private static BufferedImage load(ImageLoader loader,JsonObject fields,String key,int w,int h)throws IOException{
        BufferedImage image=loader.load(fields.get(key).getAsString());
        if(image==null||image.getWidth()!=w||image.getHeight()!=h)throw new IOException("Native dye texture size mismatch: "+key);return image;
    }
    private static BufferedImage copy(BufferedImage image){
        int w=image.getWidth(),h=image.getHeight();
        var out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        // Populate the independent synthesis target directly, without a
        // second atlas-sized array for the conversion.
        int[] target=((java.awt.image.DataBufferInt)out.getRaster().getDataBuffer()).getData();
        image.getRGB(0,0,w,h,target,0,w);
        return out;
    }
    private static double[] sample(BufferedImage image,double u,double v,boolean srgb){
        double x=u*image.getWidth()-.5,y=(1-v)*image.getHeight()-.5;int ix=(int)Math.floor(x),iy=(int)Math.floor(y);double fx=x-ix,fy=y-iy;double[] out=new double[4];
        for(int b=0;b<2;b++)for(int a=0;a<2;a++){double[] c=rgba(image.getRGB(Math.floorMod(ix+a,image.getWidth()),Math.floorMod(iy+b,image.getHeight())),srgb);double weight=(a==0?1-fx:fx)*(b==0?1-fy:fy);for(int k=0;k<4;k++)out[k]+=c[k]*weight;}return out;
    }
    private static final double[] LINEAR_BYTES=java.util.stream.IntStream.range(0,256).mapToDouble(i->linear(i/255.0)).toArray();
    private static double[] rgba(int value,boolean srgb){
        int r=value>>16&255,g=value>>8&255,b=value&255;
        return new double[]{srgb?LINEAR_BYTES[r]:r/255.0,srgb?LINEAR_BYTES[g]:g/255.0,
            srgb?LINEAR_BYTES[b]:b/255.0,(value>>>24)/255.0};
    }
    private static int encode(double[] c,boolean srgb,int alpha){int value=(alpha&255)<<24;for(int i=0;i<3;i++)value|=((int)Math.round(sat(srgb?srgb(c[i]):c[i])*255))<<(16-i*8);return value;}
    private static double[] field(JsonObject fields,String key){return vector(fields.getAsJsonArray(key));}
    static double[] vector(JsonArray array){double[] a=new double[array.size()];for(int i=0;i<a.length;i++)a[i]=array.get(i).getAsDouble();return a;}
    static int[] ints(JsonArray array){int[] a=new int[array.size()];for(int i=0;i<a.length;i++)a[i]=array.get(i).getAsInt();return a;}
    private static double max(double[] a){return Math.max(a[0],Math.max(a[1],a[2]));}
    static double sat(double v){return Math.max(0,Math.min(1,v));}
    static double mix(double a,double b,double t){return a+(b-a)*t;}
    static double remap(double value,double[] r){return sat(r[2]+r[3]*sat(r[0]+r[1]*value));}
    static double overlay(double a,double b){return sat(a*sat(b*4)+sat(b-.25));}
    private static double linear(double v){return v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4);}
    static double srgb(double v){return v<=.0031308?v*12.92:1.055*Math.pow(v,1/2.4)-.055;}
}
