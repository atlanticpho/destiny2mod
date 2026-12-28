package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Changes one OGG without changing its referencing profile. */
public final class AudioBankReloadChecks {
    public static void main(String[] args) throws Exception {
        var owner=NativeSourceAudioResources.class;
        var key=ResourceLocation.parse("test:bank.json");
        var sample=ResourceLocation.parse("test:sound.ogg");
        var manifests=owner.getDeclaredMethod("sameInputs",Map.class,List.class,byte[].class);
        manifests.setAccessible(true);
        var input=Class.forName(owner.getName()+"$Input").getDeclaredConstructors()[0];
        input.setAccessible(true);
        var prior=List.of(input.newInstance(key,PreparedContent.sha256(new byte[]{1})));
        byte[] scratch=new byte[32768];
        for(byte b:new byte[]{1,2}){
            var pack=Map.of(key,new Resource(null,()->new ByteArrayInputStream(new byte[]{b})));
            if((Boolean)manifests.invoke(null,pack,prior,scratch)!=(b==1))throw new AssertionError("digest");
        }
        if((Boolean)manifests.invoke(null,Map.of(),prior,scratch))throw new AssertionError("removal");
        Path[] file={Path.of(args[0])};
        var manager=(ResourceManager)Proxy.newProxyInstance(owner.getClassLoader(),new Class[]{ResourceManager.class},
            (o,m,a)->{
                if(!m.getName().equals("open")||!a[0].equals(sample))throw new AssertionError(m);
                return Files.newInputStream(file[0]);
            });
        var decoder=new PreparedAudioClip.Decoder();
        var original=decoder.prepare(manager,sample,scratch);
        var profile=new NativeSolarMcAudioPlayback.Profile(1,"test",original.channels,false,Map.of(),
                Map.of(),Map.of("entry",original),Map.of(),Map.of());
        var banks=new NativeSourceAudioResources.Banks(List.of(),Map.of(key,Map.of("entry",sample)),
                Map.of(),Map.of(key,profile),Map.of(),Map.of(),null,Map.of(),Map.of(),null);
        var refresh=owner.getDeclaredMethod("refreshMedia",ResourceManager.class,NativeSourceAudioResources.Banks.class,
            PreparedAudioClip.Decoder.class,Map.class,byte[].class);
        refresh.setAccessible(true);
        if(refresh.invoke(null,manager,banks,decoder,new HashMap<>(),scratch)!=banks)throw new AssertionError("unchanged");
        file[0]=Path.of(args[1]);
        var next=(NativeSourceAudioResources.Banks)refresh.invoke(null,manager,banks,decoder,new HashMap<>(),scratch);
        var replaced=next.playback().get(key).media().get("entry");
        if(replaced==original||banks.playback().get(key).media().get("entry")!=original||
                replaced!=decoder.prepare(manager,sample,scratch))throw new AssertionError("media-only reload");
        System.out.println("PASS unchanged, changed, removed manifest, replaced media and previous profile isolation");
    }
}
