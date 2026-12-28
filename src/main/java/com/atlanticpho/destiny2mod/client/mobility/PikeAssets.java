package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.mobility.PikeEntity;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

final class PikeAssets extends SimplePreparableReloadListener<Map<String,PikeAssets.Body>> {
    static volatile Map<String,Body> bodies=Map.of();
    static final class Body implements AutoCloseable {
        final FixedMesh.Chart[][] levels=new FixedMesh.Chart[2][];
        PreparedTextureImages.Batch pending;
        void attach(){
            if(pending==null)return;
            try(var batch=pending;var binding=batch.bind()){
                for(var charts:levels)for(var chart:charts)
                    Minecraft.getInstance().getTextureManager().getTexture(chart.color());
            }finally{pending=null;}
        }
        @Override public void close(){
            if(pending!=null)pending.close();
            for(var charts:levels)if(charts!=null)for(var chart:charts)if(chart!=null)chart.close();
        }
    }
    static Body body(PikeEntity entity){return bodies.get(entity.getType().builtInRegistryHolder().key().location().getPath());}
    private static int count(DataInputStream input,int limit)throws IOException{
        int n=input.readInt();
        if(n<1||n>limit)throw new IOException("Bad Pike mesh count "+n);
        return n;
    }
    @Override protected Map<String,Body> prepare(ResourceManager resources,ProfilerFiller profiler){
        var next=new HashMap<String,Body>();
        try{
            for(var type:MobilityClient.pikeTypes()){
                var key=type.builtInRegistryHolder().key().location();
                String name=key.getPath();
                var model=key.withPath("models/pike/"+name+".bin.gz");
                var body=new Body();
                next.put(name,body);
                Set<ResourceLocation> colors=new LinkedHashSet<>();
                try(var raw=resources.open(model);var input=new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)))){
                    for(int level=0;level<body.levels.length;level++){
                        var charts=body.levels[level]=new FixedMesh.Chart[count(input,32)];
                        for(int i=0;i<charts.length;i++){
                            var color=ResourceLocation.parse("destiny2mod:textures/entity/pike/"+new String(input.readNBytes(8),java.nio.charset.StandardCharsets.US_ASCII)+".png");
                            colors.add(color);
                            int vertices=count(input,65536);
                            float[] data=new float[vertices*8];
                            int[] indices=new int[count(input,131072)*3];
                            // File order is xyz/normal/uv. Write the chart's xyz/uv/normal layout directly.
                            for(int offset=0;offset<data.length;offset+=8)for(int k=0;k<8;k++){
                                float value=input.readFloat();
                                if(!Float.isFinite(value))throw new IOException("Bad Pike vertex");
                                data[offset+(k<3?k:k<6?k+2:k-3)]=value;
                            }
                            for(int k=0;k<indices.length;k++)indices[k]=Objects.checkIndex(input.readInt(),vertices);
                            var mesh=FixedMesh.indexedTriangles(data,indices);
                            charts[i]=new FixedMesh.Chart(mesh,color,null,0);
                        }
                    }
                    if(input.read()!=-1)throw new IOException("Unexpected Pike data");
                }
                var old=bodies.get(name);
                body.pending=PreparedTextureImages.preparePending(resources,old==null?null:old.pending,colors.toArray(ResourceLocation[]::new)).stageForReset();
            }
            return Map.copyOf(next);
        }catch(IOException|RuntimeException|Error error){
            next.values().forEach(Body::close);
            throw new IllegalStateException("Pike body load failed",error);
        }
    }
    @Override protected void apply(Map<String,Body> next,ResourceManager resources,ProfilerFiller profiler){
        next.values().forEach(body->body.pending.finishReset());
        bodies.values().forEach(Body::close);
        bodies=next;
        var level=Minecraft.getInstance().level;
        if(level!=null)for(var entity:level.entitiesForRendering())if(entity instanceof PikeEntity bike)body(bike).attach();
    }
}