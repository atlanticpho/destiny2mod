package com.atlanticpho.destiny2mod.world.quarry;

import java.util.*;

/** Seed-only candidate ordering. The same immutable plan is used on both sides of the shaft. */
record QuarryPlan(int x, int y, int z, int turn, int rearA, int rearB) {
    static final int REGION=128, SALT=0x4d1726;
    static int dx(int x,int z,int r) {
        return switch(r & 3) { case 0 -> x; case 1 -> -z; case 2 -> -x; default -> z; };
    }
    int wx(int u,int v) { return x+dx(u,v,turn); }
    int wz(int u,int v) { return z+dx(v,-u,turn); }
    int u(int wx,int wz) { return dx(wx-x,wz-z,-turn); }
    int v(int wx,int wz) { return dx(wz-z,x-wx,-turn); }
    int floor(QuarryData.Column c) {
        if (c.landing()!=null) return y+c.landing()[rearA-y-54+25];
        if (c.kind()!=7) return y+c.h();
        int delta=(c.isA() ? rearA : rearB)-y-54;
        return y+c.grade(delta);
    }
    static int[] candidates(long seed,int rx,int rz) {
        Random random=new Random(seed ^ (rx*341873128712L+rz*132897987541L+SALT));
        int[] c=new int[8];
        for(int i=0;i<4;i++) {
            c[2*i]=rx*REGION+32+(i%2)*32+random.nextInt(32);
            c[2*i+1]=rz*REGION+32+(i/2)*32+random.nextInt(32);
        }
        return c;
    }
    interface Terrain {
        int ground(int x,int z); // first free Y
        default int bearing(int x,int z) {return ground(x,z);}
        boolean flooded(int x,int z,int y);
        int preference(int x,int z,int y);
    }
    private record Option(QuarryPlan plan,int score) {}
    static Optional<QuarryPlan> select(long seed,int rx,int rz,Terrain t,QuarryData data,int minY,int maxY) {
        var options=new ArrayList<Option>();
        int[] centers=candidates(seed,rx,rz);
        for(int i=0;i<8;i+=2) {
            int x=centers[i]*16+8,z=centers[i+1]*16+8, mid=t.ground(x,z);
            int pref=t.preference(x,z,mid);
            if (pref<0 || t.flooded(x,z,mid)) continue;
            boolean wet=false;
            for (int a=-72;a<=72 && !wet;a+=24) for (int b=-72;b<=72;b+=24) {
                if (a*a+b*b>74*74) continue;
                if (t.flooded(x+a,z+b,t.ground(x+a,z+b))) { wet=true; break; }
            }
            if (wet) continue;
            for(int r=0;r<4;r++) {
                var p=new QuarryPlan(x,0,z,r,0,0);
                int lo=Integer.MAX_VALUE,hi=Integer.MIN_VALUE;
                for(int j=0;j<data.feet.size();j+=67) {
                    var c=data.feet.get(j);
                    int h=t.ground(p.wx(c.x(),c.z()),p.wz(c.x(),c.z()))-c.h();
                    lo=Math.min(lo,h); hi=Math.max(hi,h);
                }
                int cover=t.ground(p.wx(-111,6),p.wz(-111,6))-lo-42;
                int score=4*(hi-lo)+Math.max(0,-cover)*8+Math.abs(mid-lo-47)-pref*15;
                options.add(new Option(p,score));
            }
        }
        options.sort(Comparator.comparingInt(Option::score));
        next: for (var option:options) {
            var p=option.plan;
            int y=maxY-175;
            for(int a=-128;a<=152;a+=8) for(int b=-88;b<=88;b+=8) {
                var c=data.get(a,b);
                if(c==null) continue;
                int x=p.wx(a,b),z=p.wz(a,b),h=t.ground(x,z);
                if (t.flooded(x,z,h) || t.preference(x,z,h)<0) continue next;
            }
            for(var c:data.feet) {
                int h=t.bearing(p.wx(c.x(),c.z()),p.wz(c.x(),c.z()));
                y=Math.min(y,h-c.h());
                if (y<minY+69) continue next;
            }
            int a=t.ground(p.wx(144,54),p.wz(144,54));
            int b=t.ground(p.wx(152,25),p.wz(152,25));
            if (Math.max(Math.abs(a-y-54),Math.abs(b-y-54))>25) continue;
            // A real rock roof above the receiver, no fabricated hill over the chamber.
            for(int u=-116;u<=-100;u+=8) for(int v=-4;v<=12;v+=8)
                y=Math.min(y,t.ground(p.wx(u,v),p.wz(u,v))-42);
            if (y<minY+69 || Math.max(Math.abs(a-y-54),Math.abs(b-y-54))>25) continue;
            return Optional.of(new QuarryPlan(p.x,y,p.z,p.turn,a,b));
        }
        return Optional.empty();
    }
}