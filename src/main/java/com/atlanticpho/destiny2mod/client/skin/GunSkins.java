package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.Util;

/** A shared bake is selected by the current stack's shader component, never a global last skin. */
public final class GunSkins {
    private static final SkinLoadRequests<ClientSkinManager.Request> REQUESTS=new SkinLoadRequests<>();
    private GunSkins(){}
    public static void clearPending(){REQUESTS.clear();}
    public static boolean failed(ItemStack stack,ResourceLocation base,ResourceLocation geometry){
        if(stack==null)return false;
        String shader=stack.get(ModDataComponents.GUN_SKIN.get());
        return shader!=null&&REQUESTS.hasFailed(new ClientSkinManager.Request(base,geometry,shader),ClientSkinManager.generation());
    }
    public static ResourceLocation textureFor(ItemStack stack,GunDisplayInstance display){
        return textureFor(stack,display==null?null:display.getBaseModelTexture(),display==null?null:display.getGeoLocation());
    }
    public static ResourceLocation textureFor(ItemStack stack,ResourceLocation base,ResourceLocation geometry){
        var material=materialFor(stack,base,geometry);return material==null?base:material.color();
    }
    public static ClientSkinManager.MaterialSet materialFor(ItemStack stack,ResourceLocation base,ResourceLocation geometry){
        if(stack==null||base==null||!com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(stack))return null;
        String shader=stack.get(ModDataComponents.GUN_SKIN.get());
        if(shader==null||shader.isBlank()||shader.equals("factory"))return null;
        var request=new ClientSkinManager.Request(base,geometry,shader);
        var ready=ClientSkinManager.get(request);if(ready!=null){DyeResidency.use(ready);return ready;}
        long generation=ClientSkinManager.generation();
        var ticket=REQUESTS.begin(request,generation,Util.getMillis());if(ticket==null)return null;
        SkinApplier.applyAsync(base,geometry,shader,generation,()->{
            if(!REQUESTS.succeeded(request,ticket,ClientSkinManager.generation()))return;
            com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.inventoryChanged();
        },error->{
            boolean permanent=error instanceof IllegalArgumentException || error instanceof com.google.gson.JsonParseException
                    || error instanceof java.io.FileNotFoundException;
            if(REQUESTS.failed(request,ticket,ClientSkinManager.generation(),Util.getMillis(),permanent))
                Destiny2Mod.LOGGER.warn("[D2] Shader {} on {}: {}",shader,base,error);
        });
        return null;
    }
}
