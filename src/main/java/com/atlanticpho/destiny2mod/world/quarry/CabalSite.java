package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.building.door.DoorType;
import com.atlanticpho.destiny2mod.world.vex.VexDevices;
import net.minecraft.core.BlockPos;
import java.io.*;
import java.util.*;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Baked block states and cut/fill constraints. Static mod data, prepared once at registry setup. */
final class CabalSite {
    static final int BURIED=1, PIER=2, ROAD=4, PIT=8;
    record Column(int h, int flags, byte[] levels, short[] states) {
        int fringe() { return flags>>>4; }
        boolean is(int flag) { return (flags&flag)!=0; }
    }
    record Door(DoorType type, int x, int y, int z, Direction facing) {}
    static final String[] IDS={"A1","A2","A3","B1","B2","B3","C1","C2","C3","D1","D2","D3","H","R",
            "1A","1B","1C","2A","2B","2C","3A","3B","3C","4A","4B","4C","5A","5B","6A","6B","7A","7B",
            "S1","S2","S3","S4","S5","S6","M1","M2","M3","M4","M5","L1","L2","L3"};
    // Saved plans refer to the append-only index above. Family offsets include a terminal sentinel.
    static final int[] START={0,3,6,9,12,13,14,17,20,23,26,28,30,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46};
    static final int FIRST_PATROL=START[6];
    static final int[] scaleRadius=new int[3];
    static int scale(int index) {
        if(index<32) return index<26?0:index<30?1:2;
        return index<38?0:index<43?1:2;
    }
    static final CabalSite[] sites=new CabalSite[IDS.length];
    private static int maxSmallRadius;
    static int smallRadius() { return maxSmallRadius; }
    final BlockState[][] palette;
    final int minY,maxY;
    final List<BlockPos> nodes;
    final int[][] probes;
    final String id;
    final int cx,cz,radius;
    final Column[][] grid;
    final Door[] doors;

    static void prepare() throws Exception {
        read("patrol",0,FIRST_PATROL);
        read("patrol_factions",FIRST_PATROL,sites.length);
        maxSmallRadius=Arrays.stream(sites,0,12).mapToInt(site->site.radius).max().orElseThrow();
        for(int i=FIRST_PATROL;i<sites.length;i++)
            scaleRadius[scale(i)]=Math.max(scaleRadius[scale(i)],sites[i].radius);
    }
    private static void read(String name,int start,int end) throws Exception {
        try (var in=QuarryData.stream(name)) {
            in.readInt();
            var palette=new BlockState[4][in.readUnsignedShort()];
            for(int i=0;i<palette[0].length;i++) {
                var state=BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(),in.readUTF(),false).blockState();
                for(var rot:Rotation.values()) palette[rot.ordinal()][i]=state.rotate(rot);
            }
            in.readUnsignedByte();
            for(int i=start;i<end;i++) sites[i]=new CabalSite(in,i,palette);
        }
    }

    private CabalSite(DataInputStream in,int index,BlockState[][] palette) throws IOException {
        this.palette=palette;
        var objectives=new ArrayList<BlockPos>();
        int low=-16, high=40;
        id=in.readUTF();
        cx=in.readByte();
        cz=in.readByte();
        int r=0;
        record At(int x,int z,Column col) {}
        var cells=new java.util.LinkedHashMap<Integer,At>();
        for(int n=in.readUnsignedShort();n>0;n--) {
            int x=in.readByte(),z=in.readByte(),h=in.readByte(),flags=in.readUnsignedByte();
            r=Math.max(r,Math.max(Math.abs(x),Math.abs(z)));
            low=Math.min(low,h-1);
            high=Math.max(high,h);
            byte[] y=new byte[in.readUnsignedByte()];
            short[] states=new short[y.length];
            for(int i=0;i<y.length;i++) {
                y[i]=in.readByte();
                states[i]=in.readShort();
                low=Math.min(low,y[i]);
                high=Math.max(high,y[i]);
                
            }
            cells.put((x<<8)|(z&255),new At(x,z,new Column(h,flags,y,states)));
        }
        for(var cell:cells.values()){
            var column=cell.col;
            for(int i=0;i<column.levels.length;i++)if(palette[0][column.states[i]].is(VexDevices.NODE.get()))
                objectives.add(new BlockPos(cell.x,column.levels[i],cell.z));
        }
        nodes=List.copyOf(objectives);
        minY=low;
        maxY=high;
        // Resolve the sample grid to authored positions once, excluding the blending fringe.
        var inner=cells.values().stream().filter(a->a.col.fringe()==0).toList();
        var samples=new LinkedHashSet<At>();
        if(index>=FIRST_PATROL) {
            var xs=inner.stream().mapToInt(At::x).summaryStatistics();
            var zs=inner.stream().mapToInt(At::z).summaryStatistics();
            int n=scale(index)==0?3:5;
            for(int i=0;i<n;i++) for(int j=0;j<n;j++) {
                int tx=xs.getMin()+(xs.getMax()-xs.getMin())*(2*i+1)/(2*n);
                int tz=zs.getMin()+(zs.getMax()-zs.getMin())*(2*j+1)/(2*n);
                At nearest=inner.getFirst();
                int best=Integer.MAX_VALUE;
                for(var cell:inner){
                    int dx=cell.x-tx,dz=cell.z-tz,distance=dx*dx+dz*dz;
                    if(distance<best){nearest=cell;best=distance;}
                }
                samples.add(nearest);
            }
        }
        probes=samples.stream().map(a->new int[]{a.x+cx,a.z+cz,a.col.h}).toArray(int[][]::new);
        radius=r;
        grid=new Column[2*r+1][2*r+1];
        for(var a:cells.values()) grid[a.x+r][a.z+r]=a.col;
        FallenPosts.prepare(this);
        CabalPosts.prepare(this);
        doors=new Door[in.readUnsignedByte()];
        for(int i=0;i<doors.length;i++) doors[i]=new Door(DoorType.valueOf(in.readUTF()),
                in.readByte(),in.readByte(),in.readByte(),Direction.from2DDataValue(-in.readByte()));
    }

    Column get(int u,int v) {
        return Math.abs(u)>radius || Math.abs(v)>radius ? null : grid[u+radius][v+radius];
    }
}
