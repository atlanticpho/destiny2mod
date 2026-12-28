package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.enemy.fallen.FallenPlacement;
import com.atlanticpho.destiny2mod.world.quarry.CabalPosts;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import static com.atlanticpho.destiny2mod.enemy.cabal.CabalDuty.Role.*;

/** Use the existing pod impact and Harvester doors. No replacement infantry at ground level. */
final class CabalDelivery {
    private static boolean space(ServerLevel l,AABB b){
        return b.maxY<l.getMaxBuildHeight()&&l.getWorldBorder().isWithinBounds(b)
                &&l.hasChunksAt(BlockPos.containing(b.minX-1,b.minY,b.minZ-1),BlockPos.containing(b.maxX+1,b.maxY,b.maxZ+1))
                &&!l.getBlockCollisions(null,b).iterator().hasNext()&&!l.containsAnyLiquid(b);
    }
    static Vec3 exit(int tick,float yaw){
        return new Vec3(tick%24==0?-3:3,-3,tick<48?-4:4).yRot(-yaw*net.minecraft.util.Mth.DEG_TO_RAD);
    }
    static boolean dispatch(ServerLevel l,CabalPosts p,int wave,LivingEntity target){
        boolean pod=p.size()==1;
        CabalEntity legionary=null,phalanx=null;
        for(int i=0;i<p.drops().size();i++){
            var at=p.drops().get((wave+i)%p.drops().size());
            if(!l.isPositionEntityTicking(at)||!FallenPlacement.allowed(l,at)||FallenPlacement.nearby(l,at,10))continue;
            var craft=CabalRegistry.ALL.get(pod?"cabal_drop_pod":"cabal_harvester").get().create(l);
            if(craft==null)return false;
            var center=Vec3.atBottomCenterOf(at);
            craft.moveTo(center.add(0,pod?0:10,0),p.yaw(),0);
            double rise=pod?(p.sector()==null?0:Math.min(CabalDropSequence.height(0),
                    l.getMaxBuildHeight()-craft.getBoundingBox().maxY-.01)):30;
            var corridor=craft.getBoundingBox().expandTowards(0,rise,0);
            if(!space(l,corridor)||p.sector()!=null&&!l.getEntitiesOfClass(LivingEntity.class,corridor,LivingEntity::isAlive).isEmpty())continue;
            if(pod&&!craft.prepareDrop())continue;
            if(!pod){
                if(legionary==null)legionary=CabalDefense.unit(l,"legionary");
                if(phalanx==null)phalanx=CabalDefense.unit(l,"phalanx");
                if(legionary==null||phalanx==null)return false;
                if(!exits(l,p,craft,at,legionary,phalanx))continue;
            }
            if(pod&&!podFloor(l,at))continue;
            var rally=p.sector()!=null
                    ?(pod?p.routes().getFirst().getFirst():p.posts().getLast())
                    :(pod?p.site().first():at.equals(p.drops().getFirst())?p.posts().get(2):p.posts().get(1));
            new CabalDuty(p.watchId(),CARRIER,rally,List.of(),l.getGameTime()+1800,wave).assign(craft);
            if(target!=null&&target.isAlive()&&craft.canAttack(target))craft.setTarget(target);
            if(l.addFreshEntity(craft))return true;
        }
        return false;
    }
    private static boolean podFloor(ServerLevel l,BlockPos origin){
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            var b=origin.offset(x,0,z);
            if(!FallenPlacement.allowed(l,b)||!FallenPlacement.footing(l,b))return false;
        }
        return true;
    }
    private static boolean exits(ServerLevel l,CabalPosts posts,CabalEntity craft,BlockPos at,CabalEntity legionary,CabalEntity phalanx){
        for(int t=24;t<=60;t+=12){
            var unit=t==60?phalanx:legionary;
            var foot=craft.position().add(exit(t,craft.getYRot())).with(net.minecraft.core.Direction.Axis.Y,at.getY());
            boolean clear=false;
            for(int dy=0;dy<=(posts.sector()==null?0:1);dy++){
                var landing=foot.add(0,-dy,0);
                var pos=BlockPos.containing(landing);
                if(!l.isPositionEntityTicking(pos)||!FallenPlacement.roomAt(l,unit,landing,posts.site()))continue;
                var descent=unit.getBoundingBox().expandTowards(0,7+dy,0);
                if(!space(l,descent))continue;
                if(posts.sector()!=null){
                    if(!l.getEntitiesOfClass(LivingEntity.class,descent,LivingEntity::isAlive).isEmpty())continue;
                    boolean flat=true;
                    for(var cell:BlockPos.betweenClosed(pos.offset(-1,0,-1),pos.offset(1,0,1)))
                        if(!FallenPlacement.footing(l,cell)){flat=false;break;}
                    if(!flat)continue;
                }
                clear=true;break;
            }
            if(!clear)return false;
        }
        return true;
    }
    static boolean deploy(CabalEntity source,CabalEntity unit,int slot,boolean descend){
        if(source.duty==null)return true;
        var d=source.duty;
        var l=(ServerLevel)source.level();
        if(!FallenPlacement.allowed(l,unit.blockPosition())||!space(l,unit.getBoundingBox())
                ||!l.getEntitiesOfClass(LivingEntity.class,unit.getBoundingBox(),e->e!=source&&e.isAlive()).isEmpty())return false;
        var order=new CabalDuty(d.site,RELIEF,d.home,List.of(),d.until,slot);
        order.descending=descend;order.assign(unit);return true;
    }
    private CabalDelivery(){}
}
