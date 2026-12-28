package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.atlanticpho.destiny2mod.patrol.PatrolData.Site;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.*;

/** Server-only planning for one Skiff. No units enter the world until all exits and the flight corridor fit. */
final class FallenAirSupport {
    private static final Vec3[] FORWARD={new Vec3(0,0,1),new Vec3(-1,0,0),new Vec3(0,0,-1),new Vec3(1,0,0)};
    record Sortie(FallenSkiffEntity ship,List<Mob> cargo,BlockPos entry){}
    private static boolean clear(ServerLevel level,AABB box){
        if(box.minY<level.getMinBuildHeight()||box.maxY>=level.getMaxBuildHeight()
                ||!level.getWorldBorder().isWithinBounds(box)
                ||!level.hasChunksAt(BlockPos.containing(box.minX-1,box.minY,box.minZ-1),
                BlockPos.containing(box.maxX+1,box.maxY,box.maxZ+1)))return false;
        return level.noCollision(null,box)&&!level.containsAnyLiquid(box);
    }
    private static boolean corridor(ServerLevel l,Vec3 hover,Vec3 forward,FallenSkiffEntity ship){
        var half=ship.getBbWidth()/2;
        var body=new AABB(hover.x-half,hover.y-5,hover.z-half,hover.x+half,
                hover.y+ship.getBbHeight(),hover.z+half);
        if(!clear(l,body.expandTowards(forward.scale(-28))))return false;
        var segment=forward.scale(10).add(0,3,0);
        for(int i=0;i<4;i++){
            if(!clear(l,body.move(segment.scale(i)).expandTowards(segment)))return false;
        }
        for(int i=-28;i<=40;i+=4){
            var p=BlockPos.containing(hover.x+forward.x*i,hover.y+Math.max(0,i)*.3,hover.z+forward.z*i);
            if(!FallenPlacement.allowed(l,p))return false;
        }
        return true;
    }
    private static boolean landing(ServerLevel l,Site s,FallenInfantryEntity unit,Vec3 exit,int ground){
        for(int dy=3;dy>=-3;dy--){
            var foot=new Vec3(exit.x,ground+dy,exit.z);
            if(!FallenPlacement.roomAt(l,unit,foot,s))continue;
            var descent=unit.getBoundingBox().expandTowards(0,exit.y-foot.y,0);
            return exit.y>foot.y&&clear(l,descent);
        }
        return false;
    }
    static Sortie plan(ServerLevel l,Site s,List<BlockPos> entries,List<FallenFormations.Unit> roster,int wave){
        if(!FallenEncounters.enabled(l)||entries.isEmpty())return null;
        var ship=EnemyEntities.FALLEN_SKIFF.get().create(l);
        if(ship==null)return null;
        List<FallenInfantryEntity> troops=new ArrayList<>();
        for(var role:roster){
            if(!(role.create(l) instanceof FallenInfantryEntity soldier))return null;
            troops.add(soldier);
        }
        int orientation=s==null?0:(int)(s.id().getLeastSignificantBits()&3);
        for(int facing=0;facing<4;facing++){
            int turn=(orientation+facing+wave*2)&3;
            float yaw=90f*turn;
            var forward=FORWARD[turn];
            var offsets=new ArrayList<Vec3>(troops.size());
            for(int i=0;i<troops.size();i++)offsets.add(FallenSkiffEntity.exitOffset(troops.get(i),i,yaw));
            var approach=forward.scale(28);
            var departure=forward.scale(40);
            var lead=forward.scale(3);
            for(var entry:entries){
                if(!FallenPlacement.allowed(l,entry))continue;
                var base=Vec3.atBottomCenterOf(entry).subtract(lead);
                if(base.y+16+ship.getBbHeight()+12>=l.getMaxBuildHeight()||base.y+11<l.getMinBuildHeight())continue;
                for(int r=0;r<=8;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z+=Math.abs(x)==r?1:2*r){
                    var hover=base.add(x,16,z);
                    if(!l.hasChunkAt(BlockPos.containing(hover.x-approach.x,hover.y,hover.z-approach.z))
                            ||!l.hasChunkAt(BlockPos.containing(hover.x+departure.x,hover.y,hover.z+departure.z)))continue;
                    boolean ok=true;
                    for(int i=0;i<troops.size()&&ok;i++){
                        var unit=troops.get(i);
                        ok=landing(l,s,unit,hover.add(offsets.get(i)),entry.getY());
                        for(int j=0;ok&&j<i;j++)ok=!unit.getBoundingBox().intersects(troops.get(j).getBoundingBox());
                    }
                    if(!ok||!corridor(l,hover,forward,ship))continue;
                    if(!ship.configureInfantryDrop(base.add(x,0,z),yaw,troops))return null;
                    return new Sortie(ship,List.copyOf(troops),entry);
                }
            }
        }
        return null;
    }
    private FallenAirSupport(){}
}
