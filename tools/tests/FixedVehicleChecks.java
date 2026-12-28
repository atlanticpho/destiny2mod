package com.atlanticpho.destiny2mod.client.collection;

import com.atlanticpho.destiny2mod.client.sanctuary.FixedMeshChecks;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;

public final class FixedVehicleChecks {
    record Entry(String kind,String model){}
    record Model(CollectionAssets.Part[] parts){}
    static long corners;
    static int verify(CollectionAssets.Part[] input){
        var pose=new PoseStack();
        pose.mulPose(new org.joml.Quaternionf().rotationXYZ(.85f,-.2f,.35f));
        pose.scale(.5f,.5f,.5f);
        var charts=CollectionAssets.bakeCharts(input);
        int[] paint=new int[Arrays.stream(input).mapToInt(p->p.vertices().length).sum()];
        for(int i=0;i<paint.length;i++)paint[i]=Integer.rotateLeft(i*17137,19);
        int expected=0;
        for(int j=0,offset=0;j<input.length;j++){
            var p=input[j];
            if(j==0||!Objects.equals(p.texture(),input[j-1].texture())||!Objects.equals(p.emission(),input[j-1].emission())){
                var c=charts[expected++];
                if(!c.color().equals(p.texture())||!Objects.equals(c.emission(),p.emission())||c.firstVertex()!=offset)
                    throw new AssertionError("material order / vertex offset");
            }
            offset+=p.vertices().length;
        }
        if(charts.length!=expected)throw new AssertionError("wrong number of charts");
        for(int pass=0;pass<3;pass++){
            boolean glow=pass==1;
            int light=glow?0xf000f0:0x700020;
            FixedMeshChecks.compare("paint pass "+pass,VertexFormat.Mode.TRIANGLES,out->{
                int offset=0;
                for(var part:input){
                    if(!glow||part.emission()!=null)for(var tri:part.triangles())for(int i:tri){
                        var v=part.vertices()[i];
                        out.addVertex(pose.last(),v[0],v[1],v[2]).setColor(paint[offset+i]).setUv(v[6],v[7])
                            .setOverlay(0xa0000).setLight(light).setNormal(pose.last(),v[3],v[4],v[5]);
                        corners++;
                    }
                    offset+=part.vertices().length;
                }
            },out->{
                for(var chart:charts)if(!glow||chart.emission()!=null){
                    try(var frame=chart.geometry().pose(pose.last())){
                        frame.emit(out,paint,chart.firstVertex(),-1,0xa0000,light);
                    }
                }
            });
        }
        for(var c:charts)c.close();
        return charts.length;
    }
    public static void main(String[] args)throws Exception{
        var root=Path.of(args[0]);
        var gson=new GsonBuilder().registerTypeAdapter(ResourceLocation.class,
            (JsonDeserializer<ResourceLocation>)(v,t,c)->ResourceLocation.parse(v.getAsString())).create();
        int sparrows=0,ships=0,parts=0,charts=0;
        for(var e:gson.fromJson(Files.readString(root.resolve("collections/catalogue.json")),Entry[].class)){
            if(e.kind.equals("sparrow"))sparrows++;
            else if(e.kind.equals("ship"))ships++;
            else continue;
            var input=gson.fromJson(Files.readString(root.resolve(ResourceLocation.parse(e.model).getPath())),Model.class).parts();
            parts+=input.length;
            charts+=verify(input);
        }
        if(sparrows==0||ships==0)throw new AssertionError("missing catalogue assets");
        long real=corners;
        var a=ResourceLocation.parse("example:a");var b=ResourceLocation.parse("example:b");
        float[][] v={{1,1,1,0,1,0,0,0},{0,1,0,1,0,0,1,0},{1,0,1,0,0,1,0,1}};
        int[][] f={{1,0,2}};
        var x=new CollectionAssets.Part(a,v,f,b,false);
        var y=new CollectionAssets.Part(a,v,f,null,false);
        var z=new CollectionAssets.Part(b,v,f,null,false);
        if(verify(new CollectionAssets.Part[]{x,x,y,z,x})!=4)throw new AssertionError("nonadjacent merge");
        System.out.printf("PASS sparrows=%d ships=%d parts=%d charts=%d corners=%d mixed=%d%n",
            sparrows,ships,parts,charts,real,corners-real);
    }
}
