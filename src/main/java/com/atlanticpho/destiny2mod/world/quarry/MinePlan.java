package com.atlanticpho.destiny2mod.world.quarry;

import java.util.*;
import static com.atlanticpho.destiny2mod.world.quarry.MineData.*;

/** Deterministic, per-region terrain solution shared by all four starts. */
record MinePlan(int x, int y, int z, int turn, int end, int portal, byte[] cuts) {
    static final int LIMIT=168, NONE=-1000;
    private static final int[] RIM=new int[257*257];
    private static final int RIM_SIZE;
    static {
        int count=0;
        Arrays.fill(RIM,-1);
        for(int a=-120;a<=120;a++) for(int b=-120;b<=120;b++) {
            int r=a*a+b*b;
            if(r>88*88 && r<120*120) RIM[index(a,b)]=count++;
        }
        RIM_SIZE=count;
    }
    MinePlan {
        if(cuts.length!=RIM_SIZE || turn<0 || turn>3) throw new IllegalArgumentException("Invalid mine plan");
    }
    int u(int a,int b) {return QuarryPlan.dx(a-x,b-z,-turn);}
    int v(int a,int b) {return QuarryPlan.dx(b-z,x-a,-turn);}
    int wx(int u,int v) {return x+QuarryPlan.dx(u,v,turn);}
    int wz(int u,int v) {return z+QuarryPlan.dx(v,-u,turn);}
    int ramp(double s) {return y-1+(int)Math.rint((end-y+1)*Math.clamp((s-120)/40,0,1));}
    int floor(int u,int v) {
        var c=QuarryStructure.mine.at(u,v);
        if(c!=null) return y+c.floor();
        double s=along(u,v);
        if(s>=120 && s<162 && width(u,v)<5) return ramp(s);
        if(Math.abs(u)>120 || Math.abs(v)>120) return NONE;
        int i=RIM[index(u,v)];
        return i<0 || cuts[i]==0?NONE:y+cuts[i]-2;
    }
    interface Preference {int at(int x,int z,int h);}
    private record Fit(int x,int z,int base,int rotation,int end,double score){}
    static Optional<MinePlan> choose(long seed,int rx,int rz,QuarryHeights.Samples h,Preference pref,MineData data,int min,int max,java.util.function.Predicate<MinePlan> conflicts) {
        int[] coords=QuarryPlan.candidates(seed,rx,rz);
        var order=new ArrayList<Integer>();
        for(int j=0;j<8;j+=2) {
            int x=16*coords[j]+8,z=16*coords[j+1]+8;
            int priority=pref.at(x,z,h.ground(x,z));
            if(priority>=0 && !h.flooded(x,z)) order.add(priority>0?0:order.size(),j);
        }
        for(int i:order) {
            int x=16*coords[i]+8,z=16*coords[i+1]+8;
            var fits=new ArrayList<Fit>();
            fit(x,z,h,pref,data,min,max,fits);
            fits.sort(Comparator.comparingDouble(Fit::score));
            for(var pick:fits){
                var candidate=new MinePlan(x,pick.base,z,pick.rotation,pick.end,portal(h,pick),edges(h,pick,seed));
                if(!conflicts.test(candidate))return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }
    private static void fit(int x,int z,QuarryHeights.Samples h,Preference pref,MineData data,int min,int max,List<Fit> fits) {
        for(int a=-80;a<=80;a+=32) for(int b=-80;b<=80;b+=32) {
            if(a*a+b*b<=8100 && (h.flooded(x+a,z+b) || pref.at(x+a,z+b,h.ground(x+a,z+b))<0))return;
        }
        int lo=min+104,hi=max-223;
        if(lo>hi)return;
        // Reject flooded sites before sampling the outer rim or allocating the fit workspace.
        for(int a=-90;a<=90;a++) {
            int limit=(int)Math.sqrt(8100-a*a);
            for(int b=-limit;b<=limit;b++)if(h.flooded(x+a,z+b))return;
        }
        int[] levels=new int[25000];int n=0;
        for(int a=-120;a<=120;a++) {
            int outer=(int)Math.sqrt(14400-a*a);
            int inner=Math.abs(a)>=96 ? -1 : (int)Math.sqrt(9215-a*a);
            for(int b=-outer;b< -inner;b++)levels[n++]=h.ground(x+a,z+b);
            for(int b=Math.max(1,inner+1);b<=outer;b++)levels[n++]=h.ground(x+a,z+b);
        }
        Arrays.sort(levels,0,n);
        int aim=Math.clamp(levels[(n-1)/5]-22,lo,hi);
        int[] exit=new int[100];
        orientation: for(int k=0;k<4;k++) {
            int cap=hi,cnt=0,m=0;
            for(int u=65;u<=165;u++) for(int v=-74;v<=0;v++) {
                double s=along(u,v),w=width(u,v);
                if(s<80 || s>166 || w>=17) continue;
                int a=x+QuarryPlan.dx(u,v,k),b=z+QuarryPlan.dx(v,-u,k);
                if(h.flooded(a,b))continue orientation;
                int g=h.ground(a,b);
                if(s>=100 && s<=120 && w<=12.5) cap=Math.min(cap,g-20);
                if(s>=158 && s<=162 && w<=4) exit[cnt++]=g;
            }
            Arrays.sort(exit,0,cnt);
            int e=exit[(cnt-1)/2],spread=Math.max(e-exit[0],exit[cnt-1]-e);
            if(spread>3 || cap<lo) continue;
            for(int u=-88;u<=88;u++) for(int v=-88;v<=88;v++) {
                int r=u*u+v*v;if(r<1296 || r>7744)continue;
                levels[m++]=h.ground(x+QuarryPlan.dx(u,v,k),z+QuarryPlan.dx(v,-u,k))-data.at(u,v).floor();
            }
            Arrays.sort(levels,0,m);
            int bottom=Math.max(lo,e-31);
            cap=Math.min(cap,Math.min(e+33,levels[(m-1)/100]+2));
            if(bottom>cap)continue;
            int b=Math.clamp(aim,bottom,cap),diff=e-b+1;
            double penalty=0;int count=0;
            for(int u=110;u<156;u++) for(int v=-60;v< -34;v++) {
                double s=along(u,v);if(s<120 || s>160 || width(u,v)>4) continue;
                int grade=b-1+(int)Math.rint(diff*(s-120)/40);
                int g=h.ground(x+QuarryPlan.dx(u,v,k),z+QuarryPlan.dx(v,-u,k));
                penalty+=Math.abs(g-grade);count++;
            }
            double score=3*Math.abs(aim-b)+Math.abs(diff)+2*spread+penalty/(4*count);
            fits.add(new Fit(x,z,b,k,e,score));
        }
    }
    // One common daylight station for the whole road. Do not re-bury it beyond a hollow.
    private static int portal(QuarryHeights.Samples h,Fit f) {
        int daylight=150;
        for(int u=105;u<148;u++) for(int v=-57;v< -30;v++) {
            double s=along(u,v);
            if(s<120 || s>=daylight || width(u,v)>=5)continue;
            int x=f.x+QuarryPlan.dx(u,v,f.rotation),z=f.z+QuarryPlan.dx(v,-u,f.rotation);
            int grade=f.base-1+(int)Math.rint((f.end-f.base+1)*(s-120)/40);
            if(h.ground(x,z)<grade+13) daylight=(int)s;
        }
        return daylight;
    }
    private static double smooth(double d) {
        double v=Math.clamp(d,0,1);
        return v*v*(3-2*v);
    }
    private static final int[] RADII={88,90,94,96,100,106,110,115,120}, CAPS={-1,2,18,29,42,46,52,76,96};
    private static double lip(double r) {
        for(int i=1;i<RADII.length;i++) if(r<=RADII[i])
            return CAPS[i-1]+(CAPS[i]-CAPS[i-1])*(r-RADII[i-1])/(RADII[i]-RADII[i-1]);
        return 96;
    }
    private static byte[] edges(QuarryHeights.Samples h,Fit f,long seed) {
        var out=new byte[RIM_SIZE];
        double phase=Math.floorMod(seed+31L*f.x+23L*f.z,628)/100.;
        for(int u=-120;u<=120;u++) for(int v=-120;v<=120;v++) {
            int i=RIM[index(u,v)];
            if(i<0)continue;
            int a=QuarryPlan.dx(u,v,f.rotation),b=QuarryPlan.dx(v,-u,f.rotation);
            int x=f.x+a,z=f.z+b,g=h.ground(x,z);
            double radius=Math.hypot(a,b);
            double wave=Math.sin(.11*a+.05*b+phase)+.6*Math.sin(.16*b-.08*a)+.45*Math.cos(.04*a-.23*b);
            double cut=(g-f.base-lip(radius+wave*smooth((radius-88)/7)))*(1-smooth((radius-108)/12));
            if(cut<.5)continue;
            int dry=8;
            for(int dx=-7;dx<=7;dx++) for(int dz=-7;dz<=7;dz++) {
                int dist=Math.max(Math.abs(dx),Math.abs(dz));
                if(dist<dry && h.flooded(x+dx,z+dz)) dry=dist;
            }
            int amount=(int)Math.rint(cut*smooth((dry-3)/5.0));
            if(amount>0) out[i]=(byte)Math.clamp(g-amount-f.base+2,1,127);
        }
        return out;
    }
}
