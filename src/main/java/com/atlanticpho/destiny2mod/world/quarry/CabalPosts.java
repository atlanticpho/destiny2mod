package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.patrol.PatrolData.Site;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;

/** All coordinates belong to the local blueprint, including routes and drop points. */
public record CabalPosts(Site site,int size,List<BlockPos> posts,List<BlockPos> guns,
                         List<List<BlockPos>> routes,List<BlockPos> drops,float yaw,MineSector sector){
    public CabalPosts(Site site,int size,List<BlockPos> posts,List<BlockPos> guns,
                      List<List<BlockPos>> routes,List<BlockPos> drops,float yaw){
        this(site,size,posts,guns,routes,drops,yaw,null);
    }
    public UUID watchId(){return sector==null?site.id():sector.id();}
    public int waves(){return sector==null?size:drops.isEmpty()?0:1;}
    public static CabalPosts resolve(Site s){
        int index=(int)(s.id().getLeastSignificantBits()>>>2);
        if(index<0||index>=CabalSite.FIRST_PATROL||!CabalSite.IDS[index].equals(s.variant()))return null;
        var o=BlockPos.of(s.id().getMostSignificantBits());
        return resolve(new CabalSitePiece.Plan(index,o.getX(),o.getY(),o.getZ(),(int)s.id().getLeastSignificantBits()&3,0),s);
    }
    static CabalPosts resolve(CabalSitePiece.Plan p,Site s){
        float yaw=p.turn()*90;
        // A 2x2 hardpoint pivots at the corner of a block, not its centre.
        int dx=p.turn()==1||p.turn()==2?1:0,dz=p.turn()>=2?1:0;
        if(p.index()==12)return new CabalPosts(s,1,
                List.of(p.at(-14,0,5),p.at(12,5,-12)),List.of(p.at(7,0,15).offset(dx,0,dz)),
                List.of(List.of(p.at(-7,0,16),p.at(15,0,16),p.at(16,0,1),p.at(15,0,16))),
                List.of(p.at(0,0,29),p.at(6,0,29),p.at(-6,0,29)),yaw);
        if(p.index()==13)return new CabalPosts(s,2,
                List.of(p.at(-38,0,-42),p.at(5,0,-41),p.at(-40,0,20),p.at(32,0,-41)),
                List.of(p.at(-24,0,-9).offset(dx,0,dz),p.at(-40,0,42).offset(dx,0,dz)),
                List.of(List.of(p.at(-19,0,-43),p.at(3,0,-43),p.at(19,0,-43),p.at(3,0,-43)),
                        List.of(p.at(-36,0,36),p.at(-36,0,23),p.at(-36,0,36),p.at(-33,0,43))),
                List.of(p.at(-36,0,54),p.at(-10,0,-17)),yaw);
        return new CabalPosts(s,0,List.of(s.first()),List.of(),
                List.of(List.of(s.entrances().getFirst(),s.first(),s.second(),s.entrances().getLast())),List.of(),yaw);
    }
    static void prepare(CabalSite site){
        if(site.id.equals("H")){
            cache(site,-16,0,-13,Direction.SOUTH);
            cache(site,17,0,15,Direction.WEST);
        }else if(site.id.equals("R")){
            // Preserve the upper store and underground cache. Remove the duplicate in the same building.
            cache(site,49,0,-38,null);
        }
    }
    private static void cache(CabalSite s,int x,int h,int z,Direction facing){
        var col=Objects.requireNonNull(s.get(x,z));
        var before=col.levels();var ids=col.states();
        int at=Arrays.binarySearch(before,(byte)h);
        boolean add=facing!=null;
        if(add)at=-at-1;
        if(at<=0||before[at-1]!=h-1||col.fringe()!=0
                ||(add&&at<before.length&&before[at]<=h+1)||(!add&&!s.palette[0][ids[at]].is(Blocks.CHEST)))
            throw new IllegalStateException("Invalid cache "+s.id);
        int n=before.length+(add?1:-1);
        var y=Arrays.copyOf(before,n);var states=Arrays.copyOf(ids,n);
        int start=add?at:at+1,dest=add?at+1:at;
        System.arraycopy(before,start,y,dest,n-dest);
        System.arraycopy(ids,start,states,dest,n-dest);
        if(add){
            short key=0;
            while(key<s.palette[0].length){
                var state=s.palette[0][key];
                if(state.is(Blocks.CHEST)&&state.getValue(ChestBlock.FACING)==facing)break;
                key++;
            }
            if(key==s.palette[0].length)throw new IllegalStateException("Chest facing");
            y[at]=(byte)h;states[at]=key;
        }
        s.grid[x+s.radius][z+s.radius]=new CabalSite.Column(col.h(),col.flags(),y,states);
    }
}
