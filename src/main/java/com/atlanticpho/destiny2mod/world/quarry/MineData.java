package com.atlanticpho.destiny2mod.world.quarry;

import java.io.IOException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Immutable, indexed once at common setup. Only authored cells and exposed floor heights. */
final class MineData {
    record Column(int kind, int floor, short[] levels, byte[] states) {}
    final BlockState[][] states;
    private final Column[] cols=new Column[257*257];
    static final double C=Math.cos(Math.toRadians(-19.5)), S=Math.sin(Math.toRadians(-19.5));
    static double along(int u,int v) {return u*C+v*S;}
    static double width(int u,int v) {return Math.abs(v*C-u*S);}
    static int index(int u,int v) {return (u+128)*257+v+128;}
    Column at(int u,int v) {return Math.abs(u)<=128 && Math.abs(v)<=128?cols[index(u,v)]:null;}

    MineData() throws Exception {
        try(var in=QuarryData.stream("static_v11")) {
            in.readInt();
            int n=in.readUnsignedShort();
            states=new BlockState[4][n];
            for(int j=0;j<n;j++) {
                var state=BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(),in.readUTF(),false).blockState();
                for(var rotation:Rotation.values()) states[rotation.ordinal()][j]=state.rotate(rotation);
            }
            int count=in.readInt();
            for(int j=0;j<count;j++) {
                int u=in.readShort(), v=in.readShort(), kind=in.readByte(), floor=in.readByte(), size=in.readUnsignedShort();
                var ys=new short[size];var ids=new byte[size];
                for(int i=0;i<size;i++) {
                    ys[i]=in.readShort(); ids[i]=in.readByte();
                }
                cols[index(u,v)]=new Column(kind,floor,ys,ids);
            }
        }
    }
}
