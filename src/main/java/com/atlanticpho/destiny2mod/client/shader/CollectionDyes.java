package com.atlanticpho.destiny2mod.client.shader;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import static com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth.*;

/** Factory UV pages stay shared. Resolve the source gear stack and channel
 * selectors once per resource version for the MC entity vertex format. */
public final class CollectionDyes {
    private final JsonObject presets,channels;
    private final ResourceManager resources;
    public CollectionDyes(ResourceManager resources)throws IOException{
        this.resources=resources;
        presets=read("dye_presets");
        channels=read("dye_channels");
    }
    private static ResourceLocation path(String key){
        return ResourceLocation.fromNamespaceAndPath("destiny2mod","collections/"+key);
    }
    private JsonObject read(String name)throws IOException{
        try(var reader=resources.getResourceOrThrow(path(name+".json")).openAsReader()){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
    public static final ResourceLocation SUBSTRATE=path("dye/substrate.png");
    public record Paint(int[] color,int[] emission,int[] reflected){}
    public Map<String,Paint> prepare(String id,int count)throws IOException{
        byte[] mask;
        try(var stream=resources.getResourceOrThrow(path("dye/"+id+".bin")).open()){
            mask=stream.readAllBytes();
        }
        var slots=channels.getAsJsonArray(id);
        if(mask.length!=4*count||slots.size()!=3)throw new IOException("Invalid collection channels "+id);
        int[] first=new int[count];
        var offsets=new it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap();
        offsets.defaultReturnValue(-1);
        for(int i=0;i<count;i++){
            int slot=mask[4*i]&255,a=mask[4*i+1]&255,r=mask[4*i+2]&255;
            if(slot>=6)throw new IOException("Invalid collection dye slot "+id);
            if(a<40){first[i]=-1;continue;}
            int previous=offsets.putIfAbsent((slot<<16)|(a<<8)|r,i);
            first[i]=previous<0?i:previous;
        }
        var result=new HashMap<String,Paint>();
        for(var row:presets.entrySet()){
            Surface[] surfaces=new Surface[6];
            for(int i=0;i<6;i++){
                var fields=row.getValue().getAsJsonObject().getAsJsonObject(slots.get(i/2).getAsString());
                surfaces[i]=Surface.read(fields,i%2==0?"Primary":"Secondary");
            }
            int[] color=new int[count],glow=new int[count],reflected=new int[count];
            for(int i=0;i<count;i++){
                int source=first[i];
                if(source<0){color[i]=glow[i]=-1;continue;}
                if(source!=i){
                    color[i]=color[source];glow[i]=glow[source];reflected[i]=reflected[source];
                    continue;
                }
                long pair=paint(surfaces[mask[4*i]&255],(mask[4*i+1]&255)/255.,(mask[4*i+2]&255)/255.);
                reflected[i]=(int)pair;
                color[i]=(int)pair|0xff000000;
                glow[i]=(int)(pair>>>32);
            }
            result.put(row.getKey(),new Paint(color,glow,reflected));
        }
        return Map.copyOf(result);
    }
    private static long paint(Surface s,double alpha,double gloss){
        double wear=remap(sat((alpha-.188235298)*1.231884),s.wear());
        double rough=mix(remap(gloss,s.wornRoughness()),remap(gloss,s.roughness()),wear);
        double metal=mix(sat(s.worn()[3]),sat(s.params()[3]),wear);
        int rgb=255,emission=255;
        var light=s.emissive();
        boolean lit=light[0]+light[1]+light[2]>0;
        for(int i=0;i<3;i++){
            double tint=mix(s.wornTint()[i],s.tint()[i],wear);
            // Approximate reflected light on the existing shaded base under Iris.
            double specular=(.04+.12*metal)*(1-rough);
            rgb=rgb<<8|(int)Math.round(srgb(sat(mix(tint,1,specular)))*255);
            emission=emission<<8|(lit?(int)Math.round(srgb(sat(light[i]))*255):255);
        }
        int weight=(int)Math.round(255*(.09+.15*metal)*(1-.6*rough));
        return (long)emission<<32 | Integer.toUnsignedLong((weight<<24)|(rgb&0xffffff));
    }
}
