package com.atlanticpho.destiny2mod.world.quarry;

import com.google.gson.*;
import com.atlanticpho.destiny2mod.patrol.PatrolData;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Static authoring data. The sole chunk owning the beacon carries a five-integer placement. */
public final class PatrolVenues {
    private PatrolVenues() {}
    private record Layout(String id,int event,BlockPos beacon,BlockPos first,BlockPos second,BlockPos reward,
                          List<BlockPos> targets,List<BlockPos> entrances) {}
    private static Layout[] layouts;
    private static BlockPos point(JsonElement e) {
        var a=e.getAsJsonArray();
        return new BlockPos(a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt());
    }
    private static List<BlockPos> points(JsonElement e) {
        var result=new ArrayList<BlockPos>();
        for(var p:e.getAsJsonArray())result.add(point(p));
        return List.copyOf(result);
    }
    static void prepare() throws IOException {
        try(var r=new InputStreamReader(Objects.requireNonNull(PatrolVenues.class.getResourceAsStream(
                "/data/destiny2mod/quarry/patrol_venues.json")),StandardCharsets.UTF_8)) {
            var json=JsonParser.parseReader(r).getAsJsonObject();
            var all=new Layout[CabalSite.IDS.length+1];
            for(int i=0;i<all.length;i++){
                String name=i==CabalSite.IDS.length?"Q":CabalSite.IDS[i];
                var a=json.getAsJsonObject(name);
                var v=new Layout(name,a.get("event").getAsInt(),point(a.get("beacon")),point(a.get("first")),
                        point(a.get("second")),point(a.get("reward")),points(a.get("targets")),points(a.get("entrances")));
                all[i]=v;
            }
            layouts=all;
        }
    }
    private static BlockPos at(BlockPos p,int x,int y,int z,int turn){
        return new BlockPos(x+QuarryPlan.dx(p.getX(),p.getZ(),turn),y+p.getY(),z+QuarryPlan.dx(p.getZ(),-p.getX(),turn));
    }
    static void bind(ChunkAccess chunk,int index,int x,int y,int z,int turn) {
        var b=at(layouts[index].beacon,x,y,z,turn);
        if(chunk.getPos().equals(new ChunkPos(b)))chunk.setData(QuarryFinish.VENUE,new int[]{index,x,y,z,turn});
    }
    public static PatrolData.Site read(ChunkAccess chunk) {
        if(!chunk.hasData(QuarryFinish.VENUE))return null;
        var a=chunk.getData(QuarryFinish.VENUE);
        if(a.length!=5||a[0]<0||a[0]>=layouts.length||a[4]<0||a[4]>3)return null;
        var site=resolve(a[0],a[1],a[2],a[3],a[4]);
        return new ChunkPos(site.beacon()).equals(chunk.getPos())?site:null;
    }
    static PatrolData.Site resolve(int index,int x,int y,int z,int turn) {
        var v=layouts[index];
        java.util.function.Function<BlockPos,BlockPos> f=p->at(p,x,y,z,turn);
        var arrivals=v.entrances.stream().map(f).toList();
        return new PatrolData.Site(new UUID(BlockPos.asLong(x,y,z),((long)index<<2)|turn),
                f.apply(v.beacon),f.apply(v.first),f.apply(v.second),f.apply(v.reward),arrivals.getFirst(),
                v.id,v.event,v.targets.stream().map(f).toList(),arrivals);
    }
}
