package com.atlanticpho.destiny2mod.world.quarry;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import net.minecraft.core.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;

/** A defense owner is local to a mine sector. All five resolve to the same patrol site. */
public record MineSector(UUID id,int index,List<Group> groups,int turn) {
    public record Group(String team,List<BlockPos> feet){}
    private record Layout(List<Group> groups,List<BlockPos> guns,List<BlockPos> route,List<BlockPos> drops){}
    private record Cache(BlockPos pos,net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> loot){}
    private static List<Layout> layouts;
    private static Map<Integer,Cache> caches;
    private static int key(int x,int z){return (x+128)*257+z+128;}
    private static BlockPos pos(JsonElement e){
        var a=e.getAsJsonArray();
        return new BlockPos(a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt());
    }
    private static List<BlockPos> points(JsonObject o,String field){
        return o.getAsJsonArray(field).asList().stream().map(MineSector::pos).toList();
    }
    static void prepare() throws IOException {
        var rows=new ArrayList<Layout>();
        var boxes=new HashMap<Integer,Cache>();
        try(var reader=new InputStreamReader(Objects.requireNonNull(MineSector.class.getResourceAsStream(
                "/data/destiny2mod/quarry/mine_posts.json")),StandardCharsets.UTF_8)){
            var json=JsonParser.parseReader(reader).getAsJsonObject();
            for(var entry:json.getAsJsonArray("sectors")){
                var o=entry.getAsJsonObject();
                var groups=new ArrayList<Group>();
                for(var g:o.getAsJsonArray("groups")){
                    var group=g.getAsJsonObject();
                    var feet=points(group,"feet");
                    String team=group.get("team").getAsString();
                    groups.add(new Group(team,feet));
                }
                var route=points(o,"route");
                rows.add(new Layout(List.copyOf(groups),points(o,"guns"),route,points(o,"drops")));
            }
            for(var entry:json.getAsJsonArray("chests")){
                var o=entry.getAsJsonObject();var p=pos(o.get("pos"));
                var tier=o.get("tier").getAsString();
                boxes.put(key(p.getX(),p.getZ()),new Cache(p,switch(tier){
                    case "field" -> CabalSitePiece.FIELD;
                    case "station" -> CabalSitePiece.BASE;
                    case "outpost" -> CabalSitePiece.OUTPOST;
                    default -> throw new IOException("Unknown chest tier "+tier);
                }));
            }
        }
        layouts=List.copyOf(rows);caches=Map.copyOf(boxes);
    }
    // Place only after the final air clear, never on later chunk loads.
    static void finish(ChunkAccess chunk,BlockPos.MutableBlockPos cursor,int base,int turn,int u,int v){
        if(u>=-47&&u<=-45&&v>=-12&&v<=-8){
            int top=base-32+(-8-v);
            for(int y=base-32;y<=top;y++){
                var p=cursor.setY(y);
                if(!chunk.getBlockState(p).isAir())continue;
                var state=y<top?Blocks.POLISHED_ANDESITE.defaultBlockState():
                        Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState()
                                .setValue(StairBlock.FACING,Rotation.values()[turn].rotate(Direction.NORTH));
                chunk.setBlockState(p,state,false);
            }
        }
        var cache=caches.get(key(u,v));
        if(cache==null)return;
        var p=cursor.setY(base+cache.pos.getY()).immutable();
        if(!chunk.getBlockState(p).isAir()||!chunk.getBlockState(p.above()).isAir()
                ||!chunk.getBlockState(p.below()).isFaceSturdy(chunk,p.below(),Direction.UP))return;
        var face=Direction.getNearest(-u,0,-v);
        var state=Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,Rotation.values()[turn].rotate(face));
        chunk.setBlockState(p,state,false);
        var chest=new ChestBlockEntity(p,state);
        chest.setLootTable(cache.loot,p.asLong()^QuarryPlan.SALT);
        chunk.setBlockEntity(chest);
    }
    static void bind(ChunkAccess chunk,MinePlan p){
        for(int i=0;i<layouts.size();i++){
            var g=layouts.get(i).groups.getFirst().feet.getFirst();
            if(chunk.getPos().x==p.wx(g.getX(),g.getZ())>>4&&chunk.getPos().z==p.wz(g.getX(),g.getZ())>>4){
                chunk.setData(QuarryFinish.SECTOR,new int[]{p.x(),p.y(),p.z(),p.turn(),i});
                return;
            }
        }
    }
    public static boolean owner(ChunkAccess chunk){return chunk.hasData(QuarryFinish.SECTOR);}
    public static CabalPosts read(ChunkAccess chunk){
        var a=chunk.getData(QuarryFinish.SECTOR);
        var site=PatrolVenues.resolve(CabalSite.IDS.length,a[0],a[1],a[2],a[3]);
        var layout=layouts.get(a[4]);
        var p=new CabalSitePiece.Plan(0,a[0],a[1],a[2],a[3],0);
        Function<BlockPos,BlockPos> at=b->p.at(b.getX(),b.getY(),b.getZ());
        var groups=layout.groups.stream().map(g->new Group(g.team,g.feet.stream().map(at).toList())).toList();
        var id=new UUID(site.id().getMostSignificantBits(),site.id().getLeastSignificantBits()|((long)(a[4]+1)<<32));
        var sector=new MineSector(id,a[4],groups,a[3]);
        int mode=switch(a[4]){case 1->2;case 2,4->1;default->0;};
        return new CabalPosts(site,mode,groups.stream().map(g->g.feet.getFirst()).toList(),
                layout.guns.stream().map(at).map(sector::pivot).toList(),
                layout.route.isEmpty()?List.of():List.of(layout.route.stream().map(at).toList()),
                layout.drops.stream().map(at).toList(),a[3]*90+(mode==2?90:0),sector);
    }
    public BlockPos pivot(BlockPos p){return p.offset(turn==1||turn==2?1:0,0,turn>=2?1:0);}
    public static boolean isWatch(UUID id){return id.getLeastSignificantBits()>>>32!=0;}
    public static boolean isServicePlatform(UUID id){return id.getLeastSignificantBits()>>>32==4;}
}
