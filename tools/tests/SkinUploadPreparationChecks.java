package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.client.shader.NativeDyeFields;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Actual NativeImage/STB checks; uses LWJGL natives but creates no GL context. */
public final class SkinUploadPreparationChecks {
    private static int checks;
    private static final String[] CHANNELS={"color","normal","specular","roughness","metal","emission","emission_weights","native_material","dye_raw_color"};
    private static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("test",path);}
    private static BufferedImage image(int width,int height,int type,int seed){
        var result=new BufferedImage(width,height,type);var random=new Random(seed);
        int[] anchors={0x00123456,0x01020304,0x7f2468ac,0x80abcdef,0xfe0102ff,0xffffffff,0xff000000,0xff808080};
        for(int y=0;y<height;y++)for(int x=0;x<width;x++){
            int index=y*width+x;result.setRGB(x,y,index<anchors.length?anchors[index]:random.nextInt());
        }
        return result;
    }
    private static NativeImage oldPng(BufferedImage image)throws Exception{
        var encoded=new ByteArrayOutputStream();check(ImageIO.write(image,"png",encoded),"fixture PNG encoder");
        return NativeImage.read(new ByteArrayInputStream(encoded.toByteArray()));
    }
    private static void same(NativeImage actual,NativeImage expected,String name){
        check(actual.getWidth()==expected.getWidth()&&actual.getHeight()==expected.getHeight(),name+" dimensions");
        for(int y=0;y<actual.getHeight();y++)for(int x=0;x<actual.getWidth();x++)
            check(actual.getPixelRGBA(x,y)==expected.getPixelRGBA(x,y),name+" pixel "+x+","+y+" actual="+Integer.toHexString(actual.getPixelRGBA(x,y))+" expected="+Integer.toHexString(expected.getPixelRGBA(x,y)));
    }
    private static void codecs()throws Exception{
        int[] types={BufferedImage.TYPE_INT_ARGB,BufferedImage.TYPE_INT_RGB,BufferedImage.TYPE_INT_BGR,
            BufferedImage.TYPE_3BYTE_BGR,BufferedImage.TYPE_4BYTE_ABGR,BufferedImage.TYPE_INT_ARGB_PRE,
            BufferedImage.TYPE_4BYTE_ABGR_PRE,BufferedImage.TYPE_BYTE_GRAY,BufferedImage.TYPE_USHORT_GRAY,
            BufferedImage.TYPE_BYTE_INDEXED,BufferedImage.TYPE_BYTE_BINARY};
        for(int type:types)for(int[] size:List.of(new int[]{3,7},new int[]{9,2},new int[]{1,5})){
            var source=image(size[0],size[1],type,type*31);
            try(var prepared=SkinUploadImages.copy(source);var expected=oldPng(source)){
                same(prepared,expected,"type "+type+" "+size[0]+"x"+size[1]);
            }
        }
        var gray=new BufferedImage(1,1,BufferedImage.TYPE_BYTE_GRAY);gray.getRaster().setSample(0,0,0,128);
        try(var pixels=SkinUploadImages.copy(gray)){
            check(pixels.getPixelRGBA(0,0)==0xff808080,"gray keeps PNG sample128 rather than getRGB sRGB conversion");
        }
    }
    @SuppressWarnings("unchecked")
    private static Map<ResourceLocation,NativeImage> owned(SkinUploadImages pixels)throws Exception{
        var field=SkinUploadImages.class.getDeclaredField("images");field.setAccessible(true);
        return new LinkedHashMap<>((Map<ResourceLocation,NativeImage>)field.get(pixels));
    }
    private static void closed(NativeImage pixels,String name){
        try{pixels.getPixelRGBA(0,0);throw new AssertionError(name+" remained allocated");}
        catch(IllegalStateException expected){checks++;}
    }
    private static void ownership()throws Exception{
        var source=image(3,2,BufferedImage.TYPE_INT_ARGB,3);var pixels=new SkinUploadImages();
        pixels.add(id("color"),source);pixels.add(id("immutable"),source);
        var allocations=owned(pixels);var original=allocations.get(id("immutable")).getPixelRGBA(0,0);
        source.setRGB(0,0,0xffffffff);
        check(allocations.get(id("color")).getPixelRGBA(0,0)==original,"prepared pixels independent of BufferedImage writer");
        check(allocations.get(id("color"))!=allocations.get(id("immutable")),"aliased source images allocate independent texture pixels");
        NativeImage accepted=pixels.transfer(id("color"),value->value);
        accepted.setPixelRGBA(0,0,0x12345678);
        check(allocations.get(id("immutable")).getPixelRGBA(0,0)==original,"attachment mutation cannot alter immutable fallback");
        try{pixels.transfer(id("immutable"),value->{throw new IllegalStateException("texture constructor fixture");});throw new AssertionError("constructor failure swallowed");}
        catch(IllegalStateException expected){check(owned(pixels).containsKey(id("immutable")),"failed receiver leaves image owned");}
        pixels.close();pixels.close();closed(allocations.get(id("immutable")),"failed/unconsumed image");
        check(accepted.getPixelRGBA(0,0)==0x12345678,"preparation close does not close successfully transferred pixels");
        accepted.close();
        try(var cancelled=new SkinUploadImages()){
            cancelled.add(id("cancelled"),source);var allocation=owned(cancelled).get(id("cancelled"));
            cancelled.close();closed(allocation,"cancelled before upload");
        }
    }
    private static Object accessor(Object record,String name)throws Exception{
        var method=record.getClass().getDeclaredMethod(name);method.setAccessible(true);return method.invoke(record);
    }
    private static Object prepare(Map<String,BufferedImage> images,NativeDynamicDye.Prepared full)throws Exception{
        var bake=Class.forName(SkinApplier.class.getName()+"$Bake");
        var constructor=bake.getDeclaredConstructor(ClientSkinManager.Key.class,Map.class,DynamicDyeEmission.Program.class,NativeDynamicDye.Prepared.class,boolean.class,Map.class);
        constructor.setAccessible(true);
        var key=new ClientSkinManager.Key(new ClientSkinManager.Request(id("textures/source.png"),id("model"),"fixture"),"source",ClientSkinManager.CACHE_VERSION);
        var program=new JsonObject();
        program.addProperty("version",2);
        program.addProperty("weight_scale",1);
        var colors=new JsonArray();
        for(int i=0;i<6;i++)colors.add(com.google.gson.JsonParser.parseString("{'op':'constant','value':[1,1,1,1]}"));
        program.add("colors",colors);
        var value=constructor.newInstance(key,images,DynamicDyeEmission.read(program),full,true,Map.of());
        var png=new ByteArrayOutputStream();
        ImageIO.write(images.get("color"),"PNG",png);
        var source=new Resource(null,()->new ByteArrayInputStream(png.toByteArray()));
        var resources=(ResourceManager)java.lang.reflect.Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),
            new Class<?>[]{ResourceManager.class},(proxy,operation,args)->switch(operation.getName()){
                case "getResourceOrThrow" -> source;
                case "getResource" -> java.util.Optional.of(source);
                default -> throw new AssertionError(operation);
            });
        var method=SkinApplier.class.getDeclaredMethod("prepareUpload",bake,ResourceManager.class);method.setAccessible(true);
        try{return method.invoke(null,value,resources);}catch(InvocationTargetException failure){throw (Exception)failure.getCause();}
    }
    private static NativeDynamicDye.Prepared full(BufferedImage[] details,ResourceLocation[] shared){
        var rows=new JsonObject[3];
        for(int i=0;i<rows.length;i++){
            rows[i]=new JsonObject();var fields=new JsonObject();
            for(String name:NativeDyeFields.NAMES){var vector=new JsonArray();for(int j=0;j<4;j++)vector.add(i+j+.25f);fields.add(name,vector);}
            rows[i].add("fields",fields);
        }
        return new NativeDynamicDye.Prepared(3,2,new float[24],rows,new float[0][],details,shared,id("albedo"),id("stack"),id("normal"),true);
    }
    @SuppressWarnings("unchecked")
    private static void preparedChannels()throws Exception{
        var channels=new LinkedHashMap<String,BufferedImage>();
        for(int i=0;i<CHANNELS.length;i++)channels.put(CHANNELS[i],image(3,2,BufferedImage.TYPE_INT_ARGB,i+1));
        channels.get("native_material").setRGB(0,0,0xa1b2c3d4);channels.get("roughness").setRGB(0,0,0xee123456);
        var details=new BufferedImage[6];var shared=new ResourceLocation[6];
        for(int i=0;i<6;i++)if((i&1)==0)details[i]=image(2,5,BufferedImage.TYPE_BYTE_GRAY,i);else shared[i]=id("shared_"+i);
        Object prepared=prepare(channels,full(details,shared));var pixels=(SkinUploadImages)accessor(prepared,"pixels");
        var allocations=owned(pixels);
        try(var release=(AutoCloseable)prepared){
            var locations=(Map<String,ResourceLocation>)accessor(prepared,"channels");
            check(locations.size()==9&&allocations.size()==16,"nine channels, three generated details, material and three immutable inputs");
            for(String channel:CHANNELS)try(var expected=oldPng(channels.get(channel))){same(allocations.get(locations.get(channel)),expected,channel);}
            check((Boolean)accessor(prepared,"emission")&&(Boolean)accessor(prepared,"coverage"),"emission/coverage prepared on worker");
            var fullUpload=accessor(prepared,"fullMaterial");var binding=(NativeDynamicDye.Binding)accessor(fullUpload,"binding");
            check(binding.details()[1].equals(shared[1])&&!allocations.containsKey(shared[1]),"shared detail not copied or claimed");
            for(int i=0;i<6;i+=2)try(var expected=oldPng(details[i])){same(allocations.get(binding.details()[i]),expected,"generated detail "+i);}
            check(allocations.get(binding.fallbackMaterial()).getPixelRGBA(0,0)==0xd4b2c356,"unchanged source material packing anchor");
            for(var pair:List.of(Map.entry("color",binding.fallbackColor()),Map.entry("normal",binding.fallbackNormal()),Map.entry("specular",binding.fallbackSpecular()))){
                check(allocations.get(locations.get(pair.getKey()))!=allocations.get(pair.getValue()),"independent "+pair.getKey()+" fallback");
                try(var expected=oldPng(channels.get(pair.getKey()))){same(allocations.get(pair.getValue()),expected,"immutable "+pair.getKey());}
            }
        }
        for(var allocation:allocations.values())closed(allocation,"unsubmitted batch");
        channels.get("emission").setRGB(0,0,0x00123456);channels.get("emission_weights").setRGB(0,0,0);
        for(String channel:List.of("emission","emission_weights"))for(int y=0;y<2;y++)for(int x=0;x<3;x++)channels.get(channel).setRGB(x,y,0x00123456);
        Object hidden=prepare(channels,null);
        try(var release=(AutoCloseable)hidden){check(!(Boolean)accessor(hidden,"emission")&&!(Boolean)accessor(hidden,"coverage"),"hidden RGB does not activate emission/coverage");}
    }
    public static void main(String[] args)throws Exception{
        codecs();ownership();preparedChannels();
        System.out.println("SkinUploadPreparationChecks PASS "+checks+" old_codec_pixels=true ownership=true full_channels=true GL_context=false");
    }
}
