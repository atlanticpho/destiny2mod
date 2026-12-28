package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Uses the existing persisted shader id and the shared material owner. No draw-time I/O. */
public final class ArmorDyes {
    private ArmorDyes() {}
    private static final Set<ClientSkinManager.Request> pending=new HashSet<>(), failed=new HashSet<>();
    private static final Map<ClientSkinManager.Request, IdentityHashMap<ArmorArtAssets.Art,ArmorArtAssets.Art>> variants=new HashMap<>();
    private static final Map<ClientSkinManager.Request,IdentityHashMap<ArmorArtAssets.Art,Integer>> wearers=new HashMap<>();
    private static final Set<ClientSkinManager.Request> waiting=new LinkedHashSet<>();
    private static final int PARALLEL_BAKES=2;
    private static long epoch;
    private static boolean draining;

    public record Binding(ClientSkinManager.Request request,ArmorArtAssets.Art art,long epoch){}
    public static long epoch(){return epoch;}
    static boolean worn(ClientSkinManager.Request request){return wearers.containsKey(request);}
    static void clear(){
        epoch++;
        pending.clear();failed.clear();waiting.clear();variants.clear();wearers.clear();
    }
    static void unbind(ClientSkinManager.Request request){
        variants.remove(request);
        if(worn(request))waiting.add(request);
    }
    public static void release(Binding binding){
        if(binding==null||binding.epoch()!=epoch)return;
        var active=wearers.get(binding.request());
        if(active==null)return;
        active.computeIfPresent(binding.art(),(art,n)->n==1?null:n-1);
        if(active.isEmpty()){
            wearers.remove(binding.request());
            waiting.remove(binding.request());
        }
    }
    public static Binding replace(Binding old,ItemStack stack,ArmorArtAssets.Art base){
        var shader=base==null?null:stack.get(ModDataComponents.GUN_SKIN.get());
        if(shader==null||shader.equals("factory")||shader.isBlank()){
            release(old);
            return null;
        }
        if(old!=null&&old.epoch()==epoch&&old.art()==base&&old.request().shader().equals(shader))return old;
        release(old);
        var request=new ClientSkinManager.Request(base.texture(),null,shader);
        wearers.computeIfAbsent(request,k->new IdentityHashMap<>()).merge(base,1,Integer::sum);
        if(!pending.contains(request)&&!failed.contains(request)){
            var bound=variants.get(request);
            if(bound==null||!bound.containsKey(base))waiting.add(request);
        }
        return new Binding(request,base,epoch);
    }
    // Admission runs only for changed slots, invalidations and completions.
    // One shared texture can serve several distinct fitted meshes.
    public static void drain(){
        if(draining||waiting.isEmpty())return;
        draining=true;
        try{
            while(!waiting.isEmpty()&&pending.size()<PARALLEL_BAKES){
                var it=waiting.iterator();
                var request=it.next();it.remove();
                if(!worn(request)||pending.contains(request)||failed.contains(request))continue;
                if(!ClientSkinManager.dyeableArmor(request.base()))continue;
                if(bindCurrent(request))continue;
                String shader=request.shader();
                if(!com.atlanticpho.destiny2mod.item.WeaponShaderService.valid(shader)){failed.add(request);continue;}
                String id=shader.contains(":")?shader:"destiny2_shared:"+shader;
                boolean present=false;
                for(var preset:ClientSkinManager.shaderPresets())if(id.equals(preset.id())){present=true;break;}
                if(!present){
                    failed.add(request);continue;
                }
                long version=epoch;
                pending.add(request);
                SkinApplier.applyAsync(request.base(),null,shader,ClientSkinManager.generation(),()->{
                    if(version!=epoch)return;
                    pending.remove(request);
                    bindCurrent(request);
                    drain();
                },error->{
                    if(version!=epoch)return;
                    pending.remove(request);failed.add(request);
                    Destiny2Mod.LOGGER.warn("Cannot prepare armor shader {} on {}: {}",shader,request.base(),error);
                    drain();
                });
            }
        }finally{draining=false;}
    }
    private static boolean bindCurrent(ClientSkinManager.Request request){
        var active=wearers.get(request);
        if(active==null)return false;
        var material=ClientSkinManager.get(request);
        if(material==null)return false;
        var existing=variants.get(request);
        for(var art:active.keySet())if(existing==null||!existing.containsKey(art))bind(request,art,material);
        return true;
    }
    private static void bind(ClientSkinManager.Request request,ArmorArtAssets.Art base,ClientSkinManager.MaterialSet material){
        // The independent fitted arms, cloth, FP geometry and unlocked glow retain their owners.
        var dyed=new ArmorArtAssets.Art(material.color(),base.emissiveTexture(),base.batches(),base.cloth(),base.armBinds(),
            base.armCoverage(),base.firstPerson(),base.bounds(),base.fittedArm());
        variants.computeIfAbsent(request,k->new IdentityHashMap<>()).put(base,dyed);
    }
    public static ArmorArtAssets.Art selected(ItemStack stack,ArmorArtAssets.Art base){
        if(base==null)return null;
        var shader=stack.get(ModDataComponents.GUN_SKIN.get());
        if(shader==null||shader.isBlank()||shader.equals("factory"))return base;
        var request=new ClientSkinManager.Request(base.texture(),null,shader);
        var byArt=variants.get(request);
        if(byArt!=null)DyeResidency.use(ClientSkinManager.get(request));
        return byArt==null?base:byArt.getOrDefault(base,base);
    }
}
