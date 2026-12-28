package com.atlanticpho.destiny2mod.range;

/** First hit starts a session. Five idle seconds freeze its clock, including reload time. */
public final class RangeStats {
    public double total,last;
    public long first=-1,lastTick=-1,hits;
    public void add(double damage,long tick){if(!Double.isFinite(damage)||damage<=0)return;if(first<0)first=tick;else if(tick>lastTick+100)first+=tick-lastTick-100;total+=damage;last=damage;lastTick=tick;hits++;}
    public double seconds(long now){return first<0?0:Math.max(1,Math.min(now,lastTick+100)-first+1)/20.0;}
    public double dps(long now){return total/Math.max(1,seconds(now));}
    public void reset(){total=last=0;first=lastTick=-1;hits=0;}
}
