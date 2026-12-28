package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.google.gson.Gson;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

/** Static selector tables belong to reload. Only a branch reference is scoped to a model draw. */
public final class WeaponArt extends SimplePreparableReloadListener<Map<ResourceLocation,WeaponArt.Profile>> {
    public record Part(String entity,ResourceLocation texture,boolean optical,int viewFlags) {}
    private record RawPart(String entity,String texture,boolean optical,int viewFlags) {}
    private record Spec(int schema,boolean bow,int initial,Map<String,Integer> choices,
                        Map<Integer,List<String>> branches,Map<String,RawPart> parts,Map<Integer,RawView> views) {}
    private record RawView(float[] view,NativeHandFov camera) {}
    public record Branch(Set<String> hidden,Map<String,Part> selected,Matrix4fc eyeDelta,NativeHandFov camera) {}
    public static NativeHandFov camera(ItemStack stack,NativeHandFov base){
        var item=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        var branch=item==null?null:select(item.getGunId(stack),stack);
        return branch!=null&&branch.camera!=null?branch.camera:base;
    }
    public record Profile(boolean bow,Branch base,Branch ordinary,Map<ResourceLocation,Branch> choices,Set<ResourceLocation> textures){}
    private static Map<ResourceLocation,Profile> profiles=Map.of();
    private static Branch active;
    public static final Part HIDDEN=new Part("",null,false,0);
    public static Part part(String name){
        if(active==null||name==null)return null;
        return active.hidden.contains(name)?HIDDEN:active.selected.get(name);
    }
    public static Branch select(ResourceLocation gun,ItemStack stack){
        var p=profiles.get(gun);
        if(p==null)return null;
        var slots=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if(slots==null)return p.base;
        if(!p.bow)return slots.barrel()==null?p.base:p.choices.getOrDefault(slots.barrel(),p.base);
        var one=slots.selectedTrait1();var two=slots.selectedTrait2();
        if(one==null&&two==null)return p.base;
        if(one!=null&&p.choices.containsKey(one))return p.choices.get(one);
        return two==null?p.ordinary:p.choices.getOrDefault(two,p.ordinary);
    }
    public static Branch enter(ResourceLocation gun,ItemStack stack){
        var old=active;active=select(gun,stack);return old;
    }
    public static void restore(Branch previous){active=previous;}
    static void reads(ResourceLocation gun,Set<ResourceLocation> textures){
        var p=profiles.get(gun);
        if(p!=null)textures.addAll(p.textures);
    }
    @Override protected Map<ResourceLocation,Profile> prepare(ResourceManager manager,ProfilerFiller profiler){
        var result=new HashMap<ResourceLocation,Profile>();var gson=new Gson();
        String suffix="_art_switch.json";
        NativeResourceIndex.json(manager,id->id.getPath().endsWith(suffix)).forEach((id,resource)->{
            try(var reader=resource.openAsReader()){
                Spec s=gson.fromJson(reader,Spec.class);
                if(s.schema!=1||s.branches.isEmpty()||s.parts.isEmpty())throw new IllegalArgumentException("Empty region");
                var textures=new HashSet<ResourceLocation>();
                var parts=new HashMap<String,Part>();
                s.parts.forEach((name,raw)->{
                    var tex=raw.texture==null?null:ResourceLocation.parse(raw.texture);
                    if(tex!=null&&textures.add(tex)&&manager.getResource(tex).isEmpty())
                        throw new IllegalArgumentException("Missing plate "+tex);
                    if(name.startsWith("d2art_") && raw.optical==(tex!=null))
                        throw new IllegalArgumentException("Invalid art surface "+name);
                    parts.put(name,new Part(raw.entity,tex,raw.optical,raw.viewFlags));
                });
                var branches=new HashMap<Integer,Branch>();
                s.branches.forEach((index,entities)->{
                    var selected=new HashMap<String,Part>();var hidden=new HashSet<String>();var seen=new HashSet<String>();
                    parts.forEach((n,p)->{
                        if(entities.contains(p.entity)){selected.put(n,p);seen.add(p.entity);}
                        else hidden.add(n);
                    });
                    if(!seen.containsAll(entities))throw new IllegalArgumentException("Unbound art region "+index);
                    RawView view=s.views==null?null:s.views.get(index);
                    Matrix4f eye=null;
                    if(view!=null){
                        if(view.view.length!=16)throw new IllegalArgumentException("Invalid sight transform");
                        eye=new Matrix4f().set(view.view);
                        if(!eye.isFinite()||!eye.isAffine()||Math.abs(eye.determinant3x3()-1)>.0001f)
                            throw new IllegalArgumentException("Non-rigid sight transform");
                        if(view.camera!=null)view.camera.prepareFocus();
                    }
                    branches.put(index,new Branch(Set.copyOf(hidden),Map.copyOf(selected),eye,view==null?null:view.camera));
                });
                var ids=new HashMap<ResourceLocation,Branch>();
                s.choices.forEach((plug,index)->ids.put(ResourceLocation.parse(plug),Objects.requireNonNull(branches.get(index))));
                var base=Objects.requireNonNull(branches.get(s.initial));
                var gun=id.withPath(id.getPath().substring(7,id.getPath().length()-suffix.length()));
                result.put(gun,new Profile(s.bow,base,s.bow?Objects.requireNonNull(branches.get(0)):base,Map.copyOf(ids),Set.copyOf(textures)));
            }catch(Exception ex){throw new IllegalArgumentException("Weapon art "+id,ex);}
        });
        return Map.copyOf(result);
    }
    @Override protected void apply(Map<ResourceLocation,Profile> prepared,ResourceManager manager,ProfilerFiller profiler){
        profiles=prepared;
    }
}
