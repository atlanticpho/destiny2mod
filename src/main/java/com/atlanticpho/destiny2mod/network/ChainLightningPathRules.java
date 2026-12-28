package com.atlanticpho.destiny2mod.network;

import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Bounded visual data only; does not select targets, apply damage or change skill range. */
public final class ChainLightningPathRules {
    public static final int MAX_HITS=5,DURATION_TICKS=10;
    public static final double WORLD_BOUND=30_000_000,MAX_FIRST_DISTANCE=8,MAX_JUMP_DISTANCE=6.1;

    private ChainLightningPathRules() {}

    public static boolean valid(int casterId,long serverTime,Vec3 origin,List<Vec3> points) {
        if(casterId<0||serverTime<0||!point(origin)||points==null||points.isEmpty()||points.size()>MAX_HITS)return false;
        Vec3 previous=origin;
        for(int i=0;i<points.size();i++) {
            var current=points.get(i);
            double limit=i==0?MAX_FIRST_DISTANCE:MAX_JUMP_DISTANCE;
            if(!point(current)||previous.distanceToSqr(current)>limit*limit)return false;
            previous=current;
        }
        return true;
    }

    private static boolean point(Vec3 point) {
        return point!=null&&Double.isFinite(point.x)&&Double.isFinite(point.y)&&Double.isFinite(point.z)
            &&Math.abs(point.x)<=WORLD_BOUND&&Math.abs(point.y)<=WORLD_BOUND&&Math.abs(point.z)<=WORLD_BOUND;
    }
}
