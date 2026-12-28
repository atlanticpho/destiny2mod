package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.patrol.PatrolData;
import com.atlanticpho.destiny2mod.patrol.PatrolData.Site;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;

/** Bounded search around an authored entrance. No column loading or terrain edits. */
public final class FallenPlacement {
    public static boolean nearby(ServerLevel l,BlockPos p,int distance){
        for(var player:l.players())if(player.isAlive()&&!player.isSpectator()&&p.closerToCenterThan(player.position(),distance))return true;
        return false;
    }
    public static boolean loaded(ServerLevel l,BlockPos p){
        return l.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4)!=null;
    }
    public static boolean footing(ServerLevel l,BlockPos p){
        if(!loaded(l,p)||!l.getWorldBorder().isWithinBounds(p))return false;
        var below=p.below();
        var state=l.getBlockState(below);
        return !state.hasBlockEntity()&&state.isFaceSturdy(l,below,Direction.UP)&&state.getFluidState().isEmpty()
                &&!state.is(Blocks.MAGMA_BLOCK)&&!state.is(Blocks.CACTUS)&&!state.is(Blocks.CAMPFIRE);
    }
    public static boolean allowed(ServerLevel l,BlockPos p){
        return PatrolData.get(l).events.allowed(l,p);
    }
    public static boolean room(ServerLevel l,Mob mob,BlockPos p,Site site){
        // Even footprints straddle a grid line, so a 2-wide unit uses exactly 2 support cells per axis.
        double shift=((int)Math.ceil(mob.getBbWidth())&1)==0?0:.5;
        return roomAt(l,mob,new Vec3(p.getX()+shift,p.getY(),p.getZ()+shift),site);
    }
    public static boolean roomAt(ServerLevel l,Mob mob,Vec3 atFoot,Site site){
        var p=BlockPos.containing(atFoot);
        if(atFoot.y<l.getMinBuildHeight()+1||atFoot.y+mob.getBbHeight()>l.getMaxBuildHeight()||!loaded(l,p))return false;
        mob.setPos(atFoot);
        for(var player:l.players())if(!player.isSpectator()&&player.isAlive()&&player.distanceToSqr(mob)<36)return false;
        var box=mob.getBoundingBox();
        if(!l.getWorldBorder().isWithinBounds(box))return false;
        if(site!=null&&(box.intersects(new AABB(site.beacon()))||box.intersects(new AABB(site.chest()))
                ||box.intersects(new AABB(site.first()))||box.intersects(new AABB(site.second()))))return false;
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,p.getY(),box.minZ),
                BlockPos.containing(box.maxX-.0001,p.getY(),box.maxZ-.0001))){
            if(!footing(l,at)||!allowed(l,at)||l.getBlockState(at).is(Blocks.FIRE))return false;
        }
        // Keep collision queries off an adjacent, sleeping chunk.
        if(!l.hasChunksAt(BlockPos.containing(box.minX-1,box.minY,box.minZ-1),
                BlockPos.containing(box.maxX+1,box.maxY,box.maxZ+1)))return false;
        return l.noCollision(mob,box)&&!l.containsAnyLiquid(box)
                &&l.getEntities(mob,box.inflate(.1),other->other instanceof LivingEntity).isEmpty();
    }
    public static boolean position(ServerLevel l,Mob mob,BlockPos anchor,Site site,int slot,List<Mob> reserved){
        // Search outward, preferring the actual height of the route over a roof or basement.
        for(int radius=0;radius<=4;radius++){
            int size=radius==0?1:radius*8;
            for(int i=0;i<size;i++){
                int j=(i+slot*5)%size;
                int side=radius==0?0:j/(radius*2),offset=radius==0?0:j%(radius*2)-radius;
                int x=switch(side){case 0->offset;case 1->radius;case 2->-offset;default->-radius;};
                int z=switch(side){case 0->-radius;case 1->offset;case 2->radius;default->-offset;};
                for(int y=0;y<3;y++){
                    var at=anchor.offset(x,y==2?-1:y,z);
                    if(!room(l,mob,at,site))continue;
                    boolean free=true;
                    for(var other:reserved)if(other.getBoundingBox().inflate(.2).intersects(mob.getBoundingBox())){free=false;break;}
                    if(free)return true;
                }
            }
        }
        return false;
    }
    private FallenPlacement(){}
}
