package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Resource-owned fallback/chart declarations. Selecting a material never reads
 * metadata, starts a skin bake, decodes an image or creates a texture. */
public final class SourceOpaqueFallback extends SimplePreparableReloadListener<Map<ResourceLocation,SourceOpaqueFallback.Definition>> {
    public record Chart(int x,int y,int width,int height) {
        int[] rect(){return new int[]{x,y,width,height};}
    }
    public record Definition(ResourceLocation base,ResourceLocation fallback,boolean merged,
                             boolean metadataPresent,Map<String,Chart> charts) {
        public Definition {charts=Map.copyOf(charts);}
    }
    /** Source is the exact currently published skin, or the selected factory
     * atlas. Original always exposes the display's factory C without GL work. */
    public record Identity(ResourceLocation original,ResourceLocation selected,ResourceLocation source,
                           ResourceLocation geometry,NativeLensRenderer.Profile profile,
                           ItemDisplayContext context,Definition definition,boolean atlasRequested) {}
    public static final SourceOpaqueFallback INSTANCE=new SourceOpaqueFallback();
    private static volatile Map<ResourceLocation,Definition> definitions=Map.of();
    private static final Set<String> LOGGED=new HashSet<>();
    private static long selectedDraws;
    private SourceOpaqueFallback(){}
    public static long selectedDraws(){return selectedDraws;}
    @Override protected Map<ResourceLocation,Definition> prepare(ResourceManager resources,ProfilerFiller profiler){
        var prepared=new LinkedHashMap<ResourceLocation,Definition>();
        ClientSkinManager.materialResources(resources,ClientSkinManager.MaterialFiles.OPAQUE).forEach((id,resource)->{
            String path=id.getPath();
            var base=id.withPath(path.substring(0,path.length()-".opaque_fallback.json".length())+".png");
            try(var reader=resource.openAsReader()){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                if(root.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Unsupported fallback schema "+id);
                var result=ResourceLocation.parse(root.get("texture").getAsString());
                if(DyeBlockPixels.resource(resources,result).isEmpty())throw new IllegalArgumentException("Missing fallback atlas "+result);
                boolean merged=root.has("merged_into_main")&&root.get("merged_into_main").getAsBoolean();
                if(merged&&!result.equals(base))throw new IllegalArgumentException("Merged source opaque atlas must use its primary texture");
                var charts=new LinkedHashMap<String,Chart>();
                if(root.has("layers"))for(var row:root.getAsJsonArray("layers")){
                    var layer=row.getAsJsonObject();var rect=layer.getAsJsonArray("rect");
                    charts.put(layer.get("material").getAsString(),new Chart(rect.get(0).getAsInt(),rect.get(1).getAsInt(),rect.get(2).getAsInt(),rect.get(3).getAsInt()));
                }
                prepared.put(base,new Definition(base,result,merged,true,charts));
            }catch(IOException failure){throw new IllegalStateException("Unable to load fallback declaration "+id,failure);}
        });
        return Map.copyOf(prepared);
    }
    @Override protected void apply(Map<ResourceLocation,Definition> prepared,ResourceManager resources,ProfilerFiller profiler){
        definitions=prepared;
        LOGGED.clear();
    }
    public static Definition resolve(ResourceLocation base){
        if(base==null)return null;
        return definitions.get(base);
    }
    static boolean mergedIntoMain(ResourceLocation base){var definition=base==null?null:resolve(base);return definition!=null&&definition.merged();}
    public static Identity identity(ItemStack stack,ResourceLocation base,ResourceLocation geometry,
                                    ItemDisplayContext context,boolean realtimeAvailable){
        return identity(stack,base,geometry,context,realtimeAvailable,null);
    }
    static Identity identity(ItemStack stack,ResourceLocation base,ResourceLocation geometry,
                             ItemDisplayContext context,boolean realtimeAvailable,Identity previous){
        var gun=IGun.getIGunOrNull(stack);var id=gun==null?null:gun.getGunId(stack);
        var profile=id==null?null:NativeLensRenderer.profile(id);
        var definition=resolve(base);
        boolean live=realtimeAvailable||id!=null&&NativeLensRenderer.perWeaponSourceOpaqueAvailable(id,context.firstPerson());
        var selected=live||definition==null?base:definition.fallback();
        ClientSkinManager.MaterialSet material=null;
        String shader=stack.getOrDefault(ModDataComponents.GUN_SKIN.get(),"factory");
        boolean requestedSkin=!shader.isBlank()&&!shader.equals("factory")&&com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(stack);
        if(selected!=null&&requestedSkin)material=ClientSkinManager.get(new ClientSkinManager.Request(selected,geometry,shader));
        var source=material==null?selected:material.color();
        boolean provisionalSkin=material==null&&requestedSkin;
        boolean requested=!provisionalSkin&&gun!=null&&(!java.util.Objects.equals(selected,base)||SourceOpaquePbrAtlas.hasThermal(profile)||definition!=null&&definition.merged());
        if(previous!=null&&previous.original==base&&previous.selected==selected&&previous.source==source
                &&previous.geometry==geometry&&previous.profile==profile&&previous.context==context
                &&previous.definition==definition&&previous.atlasRequested==requested)return previous;
        return new Identity(base,selected,source,geometry,profile,context,definition,requested);
    }
    public static ResourceLocation textureFor(ItemStack stack,ResourceLocation base,
            ResourceLocation geometry,ItemDisplayContext context,boolean realtimeAvailable){
        var identity=identity(stack,base,geometry,context,realtimeAvailable);
        WeaponResourcePreparation.requestDisplay(stack,identity);
        return selectTexture(stack,identity);
    }
    public static final class Display {
        private final ResourceLocation texture;
        final WeaponResourcePreparation.Material material;
        private Display(ResourceLocation texture,WeaponResourcePreparation.Material material){
            this.texture=texture;this.material=material;
        }
        public ResourceLocation texture(){return texture;}
    }
    public static Display displayFor(ItemStack stack,com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance display,
                                     ItemDisplayContext context,boolean realtimeAvailable){
        var base=display.getBaseModelTexture();var geometry=display.getGeoLocation();
        var identity=identity(stack,base,geometry,context,realtimeAvailable);
        var texture=selectTexture(stack,identity);
        var material=WeaponResourcePreparation.requestDisplay(stack,identity,display,!java.util.Objects.equals(texture,identity.source()));
        return new Display(texture,material);
    }
    static ResourceLocation selectTexture(ItemStack stack,Identity identity){
        if(!java.util.Objects.equals(identity.selected(),identity.original()))selectedDraws++;
        return identity.atlasRequested()?SourceOpaquePbrAtlas.select(stack,identity.original(),identity.source(),
                identity.geometry(),identity.profile(),identity.context()):identity.source();
    }
}
