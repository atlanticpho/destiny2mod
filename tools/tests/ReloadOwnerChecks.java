package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.minecraft.server.packs.resources.Resource;

/** Real PNG ownership, rejected-generation cleanup and pinned curve identity. */
public final class ReloadOwnerChecks {
    private static int checks;
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
        checks++;
    }
    private static Resource png(int argb)throws Exception{
        var image=new BufferedImage(260,140,BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0,0,argb);
        var bytes=new ByteArrayOutputStream();
        ImageIO.write(image,"png",bytes);
        byte[] raw=bytes.toByteArray();
        return new Resource(null,()->new ByteArrayInputStream(raw));
    }
    private static void released(NativeImage image){
        try{image.getPixelRGBA(0,0);throw new AssertionError("Leaked native pixels");}
        catch(IllegalStateException expected){checks++;}
    }
    private static void collection()throws Exception{
        var type=Class.forName("com.atlanticpho.destiny2mod.client.collection.CollectionAssets$Pixels");
        var read=type.getDeclaredMethod("read",Resource.class,boolean.class,type,byte[].class);
        read.setAccessible(true);
        var full=type.getDeclaredField("image");full.setAccessible(true);
        var mip=type.getDeclaredField("small");mip.setAccessible(true);
        var a=png(0xffab1245);var b=png(0xffab1246);var scratch=new byte[131];
        var old=(AutoCloseable)read.invoke(null,a,false,null,scratch);
        var image=(NativeImage)full.get(old);var small=(NativeImage)mip.get(old);
        int pixel=image.getPixelRGBA(0,0);
        var next=(AutoCloseable)read.invoke(null,a,false,old,scratch);
        check(full.get(next)==image&&mip.get(next)==small,"same data should share both CPU images");
        try(var rejected=(AutoCloseable)read.invoke(null,a,false,next,scratch)){
            check(full.get(rejected)==image,"preparation shares live lease");
        }
        old.close();old.close();
        check(image.getPixelRGBA(0,0)==pixel&&small.getWidth()>0,"new owner lost shared pixels");
        try(var changed=(AutoCloseable)read.invoke(null,b,false,next,scratch)){
            check(full.get(changed)!=image&&mip.get(changed)!=small,"changed content aliased");
            check(((NativeImage)full.get(changed)).getPixelRGBA(0,0)!=pixel,"changed content not decoded");
        }
        next.close();
        released(image);released(small);
        try(var reloaded=(AutoCloseable)read.invoke(null,a,false,next,scratch)){
            check(full.get(reloaded)!=image,"expired pixels retained");
        }
    }
    private static void curves(Path assets)throws Exception{
        var scratch=new byte[16384];
        Path file;
        try(var paths=Files.find(assets,4,(p,a)->a.isRegularFile()&&p.getFileName().toString().matches("[a-f0-9]{64}[.]json")
            &&p.getParent().endsWith("native/controls"))){
            file=paths.findFirst().orElseThrow();
        }
        Path local=assets.relativize(file);
        String name=local.getName(0)+":"+local.subpath(1,local.getNameCount()).toString().replace((char)92,'/');
        String sha;
        try(var stream=Files.newInputStream(file)){sha=PreparedContent.sha256(stream,scratch);}
        var first=NativeProgressiveController.preparedClip(name,sha,scratch);
        var second=NativeProgressiveController.preparedClip(name,sha,scratch);
        check(first==second,"immutable curve not reused");
        check(first.sample(.25f,first.controlCount())!=second.sample(.25f,second.controlCount()),"shared mutable sample");
        try{
            NativeProgressiveController.preparedClip(name,"0".repeat(64),scratch);
            throw new AssertionError("missing digest rejection");
        }catch(IllegalArgumentException ex){check(ex.getMessage().contains("Changed source control payload"),"unexpected rejection");}
    }
    public static void main(String[] args)throws Exception{
        collection();curves(Path.of(args[0]));
        System.out.println("ReloadOwnerChecks PASS checks="+checks);
    }
}
