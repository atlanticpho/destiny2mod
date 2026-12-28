package com.atlanticpho.destiny2mod.world.quarry;

import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;

/** Immutable, packaged block blueprint. No preview terrain, world coordinates or seed. */
final class QuarryData {
    record Column(int x, int z, int kind, int h, int end, short[] levels, byte[] blocks, byte[] landing) {
        boolean isA() { return z*.965926-x*.258819>0; }
        int grade(int delta) { return 54+Math.round(Math.min(25,h)*delta/25f); }
    }
    final boolean[][] flight=new boolean[321][201];
    final Column[][] map = new Column[321][201];
    final List<Column> feet = new ArrayList<>();
    final String[] palette;

    static DataInputStream stream(String file) throws IOException {
        var raw=Objects.requireNonNull(QuarryData.class.getResourceAsStream("/data/destiny2mod/quarry/"+file+".bin.gz"),file);
        try{return new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)));}
        catch(IOException|RuntimeException failure){
            try{raw.close();}catch(IOException close){failure.addSuppressed(close);}
            throw failure;
        }
    }

    QuarryData() throws IOException {
        try (var in = stream("static_v7")) {
            in.readInt();
            palette = new String[in.readInt()];
            for (int i=0;i<palette.length;i++) palette[i]=in.readUTF();
            List<Column> approach=new ArrayList<>(), ramp=new ArrayList<>();
            for (int n=in.readInt();n>0;n--) {
                int x=in.readShort(), z=in.readShort(), kind=in.readUnsignedByte(), h=in.readShort(), end=in.readShort();
                short[] levels=new short[in.readUnsignedShort()];
                byte[] blocks=new byte[levels.length];
                for (int i=0;i<levels.length;i++) {
                    levels[i]=in.readShort();
                    blocks[i]=in.readByte();
                }
                Column c=new Column(x,z,kind,h,end,levels,blocks,kind==8 && x>=100 ? new byte[51] : null);
                if (kind==7 && c.isA()) approach.add(c);
                if (c.landing!=null) ramp.add(c);
                map[x+160][z+100]=c;
                if (kind==6) feet.add(c);
            }
            // Intersect the one-step-per-block envelopes of the actual A approach. This
            // keeps the last bend walkable even when the rear hillside falls away.
            for (var r:ramp) for(int delta=-25;delta<=25;delta++) {
                int h=r.h;
                for(var a:approach) {
                    int distance=Math.abs(a.x-r.x)+Math.abs(a.z-r.z);
                    int grade=a.grade(delta);
                    h=Math.clamp(h,grade-distance,grade+distance);
                }
                r.landing[delta+25]=(byte)h;
            }
        }
    }
    void protectFlight(int x,int z) {
        // Include the passenger width and the crown of a neighbouring tree. No rock is
        // removed here. This is used exclusively for late foliage at the launch lips.
        for(long a=Math.max(-160,x-3L);a<=Math.min(160,x+3L);a++)
            for(long b=Math.max(-100,z-3L);b<=Math.min(100,z+3L);b++)
                flight[(int)a+160][(int)b+100]=true;
    }
    Column get(int x,int z) {
        return Math.abs(x)<=160 && Math.abs(z)<=100 ? map[x+160][z+100] : null;
    }
}