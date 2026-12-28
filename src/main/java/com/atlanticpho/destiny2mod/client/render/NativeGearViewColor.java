package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import java.util.*;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Source shell MRT emission, then its independent view colour before scene lighting. */
public final class NativeGearViewColor {
    private static final Gson GSON=new Gson();
    /** Immutable inputs of the stack whose vertices are being submitted. No
     * stack reference, main-hand lookup or mutable view global survives here. */
    public record InputSnapshot(int roundsLoaded,float aim,boolean firstPerson){
        public static final InputSnapshot NONE=new InputSnapshot(-1,0,false);
        public InputSnapshot{
            if(roundsLoaded < -1||!Float.isFinite(aim)||aim<0||aim>1)throw new IllegalArgumentException("Invalid source shell inputs");
            if(!firstPerson)aim=0;
        }
        public static InputSnapshot capture(net.minecraft.world.item.ItemStack stack,boolean firstPerson,float aim){
            if(stack==null||stack.isEmpty())return NONE;
            var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            if(gun==null)return NONE;
            int rounds=Math.clamp((long)gun.getCurrentAmmoCount(stack)+(gun.hasBulletInBarrel(stack)?1:0),0,Integer.MAX_VALUE);
            return new InputSnapshot(rounds,aim,firstPerson);
        }
    }
    private record Binding(ResourceLocation mask,float[][] fields,int count,ResourceLocation raw,
                           NativeMaterialTime.Expression[] emissions,float[] scales,int rawDyeMask){}
    private static volatile Map<ResourceLocation,Binding> bindings=Map.of();
    public static final net.minecraft.server.packs.resources.PreparableReloadListener INSTANCE=
            new SimplePreparableReloadListener<Map<ResourceLocation,Binding>>(){
        @Override protected Map<ResourceLocation,Binding> prepare(ResourceManager resources,ProfilerFiller profiler){
            var next=new HashMap<ResourceLocation,Binding>();
            ClientSkinManager.materialResources(resources,ClientSkinManager.MaterialFiles.VIEW).forEach((id,resource)->{
                var color=id.withPath(path->path.substring(0,path.length()-".view.json".length())+".png");
                load(resources,id,resource).ifPresent(value->next.put(color,value));
            });
            return Map.copyOf(next);
        }
        @Override protected void apply(Map<ResourceLocation,Binding> data,ResourceManager resources,ProfilerFiller profiler){
            bindings=data;
        }
    };
    private static long configuredDraws,configuredEmissionDraws;
    private static float[][] lastEmissionColors=new float[0][];
    private static int lastEmissionRounds=-1;
    private static float lastEmissionAim;
    private static boolean lastEmissionFirstPerson;
    private static final String[] VIEW_FIELDS=java.util.stream.IntStream.range(0,8*6).mapToObj(i->"ViewColor["+i+"]").toArray(String[]::new);
    private static final String[] EMISSION_FIELDS=java.util.stream.IntStream.range(0,8).mapToObj(i->"ShellEmission["+i+"]").toArray(String[]::new);
    private NativeGearViewColor(){}
    public static long configuredDraws(){return configuredDraws;}
    public static long configuredEmissionDraws(){return configuredEmissionDraws;}
    public static int lastEmissionRounds(){return lastEmissionRounds;}
    public static float lastEmissionAim(){return lastEmissionAim;}
    public static boolean lastEmissionFirstPerson(){return lastEmissionFirstPerson;}
    public static float[][] lastEmissionColors(){return Arrays.stream(lastEmissionColors).map(float[]::clone).toArray(float[][]::new);}
    /** Cache only resource-owned metadata. A skin's texture IDs are resolved from
     * its currently published owner at each draw, never retained in this cache. */
    private static Binding binding(ResourceLocation color){return binding(color,false);}
    private static Binding binding(ResourceLocation color,boolean fullPbr){
        if(color==null)return null;
        var material=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        ResourceLocation source=color;
        if(material!=null){
            // The full dye producer owns all sixteen texture units. Its existing
            // route stays independent until the shared live-raw contract is added.
            if(!material.nativeGbuffer()||(!fullPbr&&material.dynamicMaterial()!=null))return null;
            source=material.key().request().base();
            if(com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(source)!=null)return null;
        }
        var value=bindings.get(source);
        if(value!=null&&material!=null&&value.rawDyeMask()!=0&&material.dyeRawColor()==null)return null;
        return value;
    }
    /** Shell coverage and raw emission are separate authored inputs, not
     * derivable from the factory normal/roughness/metal suffixes. */
    static boolean hasView(ResourceLocation color){return binding(color)!=null;}
    static void materialReads(ResourceLocation color,boolean preview,java.util.function.Consumer<ResourceLocation> read){
        boolean pbr=!preview&&MeshShaders.isIrisShaderPackInUse();
        if(pbr&&!hasPbrShellEmission(color))return;
        var b=binding(color,pbr);
        if(b==null)return;
        read.accept(b.mask());
        if(b.emissions().length!=0)read.accept(b.raw());
    }
    private static boolean resident(ResourceLocation id){
        var texture=Minecraft.getInstance().getTextureManager().getTexture(id,null);
        return texture!=null&&PreparedTextureUploads.ready(texture);
    }
    public static boolean hasLiveEmission(ResourceLocation color){
        var binding=binding(color);return binding!=null&&binding.emissions().length>0;
    }
    /** Original UV-separable first MRT only. The independent view-colour term
     * needs actual surface N/V and is not baked into an Iris atlas. */
    public static boolean hasPbrShellEmission(ResourceLocation color){
        var owner=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        if(owner==null||owner.dynamicMaterial()==null)return false;
        var binding=binding(color,true);return binding!=null&&binding.emissions().length>0;
    }
    public record PbrShell(ResourceLocation mask,ResourceLocation raw,float[][] colors,int rawDyeMask){
        public PbrShell{colors=Arrays.stream(colors).map(float[]::clone).toArray(float[][]::new);}
        @Override public float[][] colors(){return Arrays.stream(colors).map(float[]::clone).toArray(float[][]::new);}
    }
    /** Evaluate from this draw's immutable inputs, never global main-hand state. */
    public static PbrShell pbrShell(ResourceLocation color,InputSnapshot inputs,double seconds){
        if(inputs.roundsLoaded()<0||!hasPbrShellEmission(color))return null;
        var binding=binding(color,true);
        if(!resident(binding.mask())||!resident(binding.raw()))return null;
        var values=new float[binding.emissions().length][];
        for(int i=0;i<values.length;i++){
            var value=evaluateEmission(binding.emissions()[i],seconds,inputs);
            for(float component:value)if(!Float.isFinite(component))throw new IllegalStateException("Nonfinite original PBR shell emission");
            values[i]=new float[]{value[0],value[1],value[2],binding.scales()[i]};
        }
        return new PbrShell(binding.mask(),binding.raw(),values,binding.rawDyeMask());
    }
    private static Optional<Binding> load(ResourceManager resources,ResourceLocation metadata,
                                          net.minecraft.server.packs.resources.Resource resource){
        try(var reader=resource.openAsReader()){
            var json=JsonParser.parseReader(reader).getAsJsonObject();
            String schema=json.get("schema").getAsString();
            boolean live="destiny_native_gear_view_v2".equals(schema);
            var programs=json.getAsJsonArray("programs");
            var fields=new float[programs.size()*6][4];int index=0;
            for(var program:programs){
                var values=program.getAsJsonObject().getAsJsonArray("fields");
                for(var value:values){
                    var vector=value.getAsJsonArray();
                    for(int i=0;i<4;i++){
                        fields[index][i]=vector.get(i).getAsFloat();
                    }index++;
                }
            }
            var mask=ResourceLocation.parse(json.get("mask").getAsString());
            ResourceLocation raw=null;int rawDyeMask=0;
            NativeMaterialTime.Expression[] emissions;float[] scales;
            if(live){
                raw=ResourceLocation.parse(json.get("raw_color").getAsString());
                var rows=json.getAsJsonArray("emission_programs");
                emissions=new NativeMaterialTime.Expression[rows.size()];scales=new float[rows.size()];
                for(int i=0;i<rows.size();i++){
                    var row=rows.get(i).getAsJsonObject();
                    emissions[i]=GSON.fromJson(row.get("expression"),NativeMaterialTime.Expression.class);
                    if(row.has("raw_color_uses_dye")&&row.get("raw_color_uses_dye").getAsBoolean())rawDyeMask|=1<<i;
                    scales[i]=row.get("raw_color_scale").getAsFloat();
                }
            }else{
                emissions=new NativeMaterialTime.Expression[0];scales=new float[0];
            }
            return Optional.of(new Binding(mask,fields,programs.size(),raw,emissions,scales,rawDyeMask));
        }catch(Exception e){Destiny2Mod.LOGGER.error("Invalid native view-colour material {}",metadata,e);return Optional.empty();}
    }
    public static void configure(ShaderInstance shader,ResourceLocation color){
        configure(shader,color,InputSnapshot.NONE);
    }
    /** Rounds are captured from the rendered stack before this buffered draw. */
    public static void configure(ShaderInstance shader,ResourceLocation color,int roundsLoaded){
        configure(shader,color,new InputSnapshot(roundsLoaded,0,false));
    }
    static float[] evaluateEmission(NativeMaterialTime.Expression expression,double seconds,InputSnapshot inputs){
        if(inputs.roundsLoaded()<0)throw new IllegalArgumentException("Unbound rendered-stack shell inputs");
        return expression.evaluate(seconds,inputs.aim(),Map.of("32CC5402",NativeObjectChannels.splat(inputs.roundsLoaded())));
    }
    public static void configure(ShaderInstance shader,ResourceLocation color,InputSnapshot inputs){
        Objects.requireNonNull(inputs,"Rendered-stack shell inputs");
        var binding=binding(color);
        if(binding!=null&&!resident(binding.mask()))binding=null;
        shader.safeGetUniform("ViewColorCount").set(binding==null?0:binding.count());
        var mc=Minecraft.getInstance();
        boolean emission=binding!=null&&binding.emissions().length>0&&inputs.roundsLoaded()>=0&&mc.level!=null&&resident(binding.raw());
        shader.safeGetUniform("ShellEmissionCount").set(emission?binding.emissions().length:0);
        var material=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        int rawDyeMask=emission&&material!=null?binding.rawDyeMask():0;
        shader.safeGetUniform("ShellEmissionDyeRawMask").set(rawDyeMask);
        if(binding==null)return;
        mc.getTextureManager().getTexture(binding.mask()).setFilter(false,false);
        RenderSystem.setShaderTexture(1,binding.mask());
        for(int i=0;i<binding.fields().length;i++){
            float[] value=binding.fields()[i];shader.safeGetUniform(VIEW_FIELDS[i]).set(value[0],value[1],value[2],value[3]);
        }
        if(binding.count()>0)configuredDraws++;
        if(emission){
            double seconds=(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.0;
            var colors=new float[binding.emissions().length][];
            for(int i=0;i<colors.length;i++){
                float[] value=evaluateEmission(binding.emissions()[i],seconds,inputs);
                for(float v:value)if(!Float.isFinite(v))throw new IllegalStateException("Nonfinite original shell emission");
                colors[i]=value;
                shader.safeGetUniform(EMISSION_FIELDS[i]).set(value[0],value[1],value[2],binding.scales()[i]);
            }
            if(rawDyeMask!=0){
                // NativeDye 0/1 does not use unit 11. RGB is the selected skin's
                // unnormalised colour; low weight bits still come from original raw.A.
                RenderSystem.setShaderTexture(11,material.dyeRawColor());
                mc.getTextureManager().getTexture(material.dyeRawColor()).setFilter(false,false);
            }
            RenderSystem.setShaderTexture(10,binding.raw());
            mc.getTextureManager().getTexture(binding.raw()).setFilter(false,false);
            lastEmissionColors=colors;lastEmissionRounds=inputs.roundsLoaded();lastEmissionAim=inputs.aim();
            lastEmissionFirstPerson=inputs.firstPerson();configuredEmissionDraws++;
        }
    }
}
