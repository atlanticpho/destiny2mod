package com.atlanticpho.destiny2mod.world.quarry;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.Direction;

/** Authored in the same local frame as the blueprint. Each post holds five mobile defenders. */
public record FallenPosts(List<BlockPos> posts,List<Mount> mounts) {
    public record Mount(BlockPos anchor,BlockPos aim,boolean rotary){}
    private record Layout(List<BlockPos> posts,List<Mount> mounts,List<BlockPos> extra){}
    private static BlockPos p(int x,int y,int z){return new BlockPos(x,y,z);}
    private static Mount tripod(BlockPos base,BlockPos aim){return new Mount(base,aim,false);}
    private static Mount rotary(BlockPos base,BlockPos aim){return new Mount(base,aim,true);}
    private static final Map<String,Layout> LOCAL=Map.of(
        "5A",new Layout(List.of(p(-14,0,3),p(15,0,-5)),
            List.of(tripod(p(9,1,3),p(23,0,3))),List.of(p(13,0,9))),
        "5B",new Layout(List.of(p(-10,1,6),p(8,0,-6)),
            List.of(tripod(p(-14,1,5),p(-25,1,-2))),List.of(p(16,0,-7))),
        "6A",new Layout(List.of(p(-16,0,-1),p(16,-1,6)),
            List.of(tripod(p(-18,1,-14),p(-32,1,-14))),List.of(p(5,0,10))),
        "6B",new Layout(List.of(p(-23,2,-4),p(18,-3,-4)),
            List.of(tripod(p(-4,2,0),p(-11,0,12))),List.of(p(12,0,-9))),
        "7A",new Layout(List.of(p(-29,1,2),p(-12,0,12),p(13,0,-7),p(30,-1,3)),
            List.of(tripod(p(-22,1,-12),p(-40,0,0)),rotary(p(31,0,-11),p(41,-2,-4))),
            List.of(p(34,0,6),p(-8,1,17))),
        "7B",new Layout(List.of(p(-28,-1,3),p(-11,4,-7),p(14,2,2),p(32,-4,2)),
            List.of(tripod(p(28,-5,4),p(42,-6,4)),rotary(p(-20,2,-7),p(-34,-2,-6))),
            List.of(p(-10,3,17),p(36,-5,14))));
    static FallenPosts resolve(CabalSitePiece.Plan plan,BlockPos first){
        var layout=LOCAL.get(plan.site().id);
        if(layout==null)return new FallenPosts(List.of(first),List.of());
        java.util.function.Function<BlockPos,BlockPos> at=b->plan.at(b.getX(),b.getY(),b.getZ());
        var guns=new ArrayList<Mount>();
        for(var m:layout.mounts){
            var a=at.apply(m.anchor);
            // Tripods centre on an intersection of four cells, rotary mounts on a cell centre.
            if(!m.rotary)a=a.offset(plan.turn()==1||plan.turn()==2?1:0,0,plan.turn()>=2?1:0);
            guns.add(new Mount(a,at.apply(m.aim),m.rotary));
        }
        return new FallenPosts(layout.posts.stream().map(at).toList(),List.copyOf(guns));
    }
    // Extend the immutable palette-backed columns once during site preparation. All four rotations
    // then use the normal worldgen, chunk ownership, block entity and loot seed paths.
    static void prepare(CabalSite site){
        var layout=LOCAL.get(site.id);
        if(layout==null)return;
        for(var b:layout.extra){
            var c=site.get(b.getX(),b.getZ());
            int n=c.levels().length;
            if(n==0||c.fringe()!=0||c.levels()[n-1]!=b.getY()-1)throw new IllegalStateException("Cache floor "+site.id+" "+b);
            var y=Arrays.copyOf(c.levels(),n+1);
            var states=Arrays.copyOf(c.states(),n+1);
            y[n]=(byte)b.getY();
            var dir=Math.abs(b.getX())>Math.abs(b.getZ())?(b.getX()>0?Direction.WEST:Direction.EAST)
                    :(b.getZ()>0?Direction.NORTH:Direction.SOUTH);
            short key=0;
            for(var state:site.palette[0]){
                if(state.is(Blocks.CHEST)&&state.getValue(ChestBlock.FACING)==dir)break;
                key++;
            }
            if(key==site.palette[0].length)throw new IllegalStateException("Missing chest facing "+dir);
            states[n]=key;
            site.grid[site.radius+b.getX()][site.radius+b.getZ()]=new CabalSite.Column(c.h(),c.flags(),y,states);
        }
    }
}
