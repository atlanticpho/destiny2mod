package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Compare every indexed skill clip with MC's own sample converter. */
public final class PreparedAudioClipParityChecks {
    public static void main(String[] args)throws Exception{
        var assets=Path.of(args[0]);
        ResourceProvider source=id->Optional.of(new Resource(null,()->Files.newInputStream(
                assets.resolve(id.getNamespace()).resolve(id.getPath()))));
        var media=new LinkedHashSet<ResourceLocation>();
        for(String dir:List.of("solar","native_skills")){
            try(var files=Files.walk(assets.resolve("destiny2mod").resolve(dir))){
                for(Path p:files.filter(t->t.getFileName().toString().matches(".*audio.*[.]json")).sorted().toList()){
                    try(var reader=Files.newBufferedReader(p)){
                        var doc=JsonParser.parseReader(reader);
                        if(!doc.isJsonObject())continue;
                        var entries=doc.getAsJsonObject().get("media");
                        if(entries==null||!entries.isJsonArray())continue;
                        for(var entry:entries.getAsJsonArray()){
                            if(entry.isJsonObject()&&entry.getAsJsonObject().has("resource"))
                                media.add(ResourceLocation.parse(entry.getAsJsonObject().get("resource").getAsString()));
                        }
                    }
                }
            }
        }
        var decoder=new PreparedAudioClip.Decoder();
        long samples=0;
        int mono=0,stereo=0,pages=0;
        var scratch=new byte[32768];
        for(var id:media){
            var clip=decoder.prepare(source,id,null);
            if(decoder.prepare(source,id,scratch)!=clip)throw new AssertionError("reload "+id);
            if(clip.channels==1)mono++;else stereo++;
            if(clip.channels*clip.frames()>16384)pages++;
            try(var stream=new JOrbisAudioStream(source.open(id))){
                if(stream.getFormat().getChannels()!=clip.channels)throw new AssertionError("channels "+id);
                var ref=stream.readAll().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
                if(ref.remaining()!=clip.channels*clip.frames())throw new AssertionError("length "+id);
                for(int i=0;ref.hasRemaining();i++){
                    if(clip.sample(i)!=ref.get())throw new AssertionError("sample "+i+" "+id);
                    samples++;
                }
            }
        }
        if(mono==0||pages==0)throw new AssertionError("Insufficient inputs");
        System.out.println("PASS clips="+media.size()+" mono="+mono+" stereo="+stereo+" multiPage="+pages+" samples="+samples);
    }
}
