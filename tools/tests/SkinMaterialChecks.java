package com.atlanticpho.destiny2mod.client.skin;

import java.awt.image.BufferedImage;
import java.util.*;
import net.minecraft.resources.ResourceLocation;

/** Does not initialize a Minecraft window or upload textures. */
public final class SkinMaterialChecks {
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static ResourceLocation id(String text){return ResourceLocation.parse(text);}
    private static ClientSkinManager.MaterialSet material(ClientSkinManager.Key key,String name){
        return new ClientSkinManager.MaterialSet(key,id("test:"+name),id("test:"+name+"_n"),id("test:"+name+"_s"),
            id("test:"+name+"_r"),id("test:"+name+"_m"),id("test:"+name+"_emission"),id("test:"+name+"_i"),null,Set.of());
    }
    public static void main(String[] args)throws Exception{
        ResourceLocation base=id("pack_a:textures/gun/same.png"),other=id("pack_b:textures/gun/same.png"),geo=id("pack_a:gun/same");
        var request=new ClientSkinManager.Request(base,geo,"destiny2_shared:123");
        var a=new ClientSkinManager.Key(request,"source-a",3);
        var b=new ClientSkinManager.Key(new ClientSkinManager.Request(other,geo,"destiny2_shared:123"),"source-a",3);
        var c=new ClientSkinManager.Key(new ClientSkinManager.Request(base,geo,"destiny2_shared:456"),"source-a",3);
        check(!a.digest().equals(b.digest()),"Namespace collision");check(!a.digest().equals(c.digest()),"Shader collision");
        check(!a.digest().equals(new ClientSkinManager.Key(request,"source-b",3).digest()),"Source hash ignored");
        check(!a.digest().equals(new ClientSkinManager.Key(request,"source-a",4).digest()),"Cache version ignored");
        long epoch=ClientSkinManager.generation();ClientSkinManager.MaterialSet first=material(a,"first"),second=material(c,"second");
        check(ClientSkinManager.publish(first,epoch)&&ClientSkinManager.publish(second,epoch),"Atomic publication failed");
        check(ClientSkinManager.get(request)==first,"Another shader replaced per-stack selection");
        check(ClientSkinManager.get(c.request())==second,"Second shader not independently cached");
        check(ClientSkinManager.apply(base).equals(base),"Factory adopted last used skin");
        check(ClientSkinManager.forColor(first.color()).channel("_s").equals(first.specular()),"Specular channel lost");
        check(!first.roughness().equals(first.specular()),"LabPBR was incorrectly reused as roughness");
        ClientSkinManager.clearAll();check(!ClientSkinManager.publish(first,epoch),"Old asynchronous result survived reload");
        check(ClientSkinManager.get(request)==null,"Reload left skin selected");

        var channels=new HashMap<String,BufferedImage>();
        BufferedImage color=new BufferedImage(2,2,BufferedImage.TYPE_INT_ARGB),spec=new BufferedImage(2,2,BufferedImage.TYPE_INT_ARGB),emission=new BufferedImage(2,2,BufferedImage.TYPE_INT_ARGB);
        color.setRGB(0,0,0x80ffffff);color.setRGB(1,0,0xffffffff);color.setRGB(0,1,0);color.setRGB(1,1,0xffffffff);
        spec.setRGB(0,0,0xff40e600);spec.setRGB(1,0,0xff90e500);
        emission.setRGB(0,0,0x400080ff);emission.setRGB(1,0,0xff000000);emission.setRGB(0,1,0xff00ffff);
        channels.put("color",color);channels.put("specular",spec);channels.put("emission",emission);
        var finish=SkinApplier.class.getDeclaredMethod("finishChannels",Map.class);finish.setAccessible(true);finish.invoke(null,channels);
        check((channels.get("roughness").getRGB(0,0)&255)==191,"Roughness must be 255 minus smoothness R");
        check((channels.get("metal").getRGB(0,0)&255)==255,"LabPBR 230 conductor not recognized");
        check((channels.get("metal").getRGB(1,0)&255)==0,"Dielectric F0 interpreted as metalness");
        check(emission.getRGB(0,0)>>>24==64,"Emission opacity overwritten");
        check(emission.getRGB(1,0)==0,"Opaque black emission remained");
        check(emission.getRGB(0,1)>>>24==0,"Emission filled transparent geometry hole");
        check((channels.get("normal").getRGB(1,1)&0xffffff)==0x8080ff,"Neutral normal channel order wrong");
        var path=com.atlanticpho.destiny2mod.item.WeaponShaderService.resource("destiny2_shared:123");
        check(path.toString().equals("destiny2_shared:shaders/123.json"),"Preset namespace path incorrect");
        check(!com.atlanticpho.destiny2mod.item.WeaponShaderService.valid("../secret"),"Invalid preset path accepted");
        System.out.println("SKIN_MATERIAL_CHECKS_PASS namespace=true stack=true allChannels=true labpbr=true reload=true");
    }
}
