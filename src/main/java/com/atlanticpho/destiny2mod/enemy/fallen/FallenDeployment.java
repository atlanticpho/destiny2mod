package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
import java.util.*;

public final class FallenDeployment {
    public enum Mode {DIRECT,GROUND,SHIP,PIKE,HEAVY_PIKE}
    private static int mounted(ServerLevel level,FallenVariant v,Vec3 pos,float yaw,int count,boolean heavy){
        if(!com.atlanticpho.destiny2mod.mobility.PikeEntity.canPilot(v.species()))return 0;
        var type=heavy?com.atlanticpho.destiny2mod.mobility.MobilityEntities.HEAVY_PIKE
                      :com.atlanticpho.destiny2mod.mobility.MobilityEntities.PIKE;
        int placed=0;
        for(int i=0;i<count;i++){
            var bike=type.get().create(level);
            var pilot=FallenRegistry.type(v.species()).get().create(level);
            if(bike==null||pilot==null)break;
            var center=pos.add(new Vec3((i%4-(Math.min(count,4)-1)*.5)*5,0,-5*(i/4)).yRot(-yaw*net.minecraft.util.Mth.DEG_TO_RAD));
            var ground=findLanding(level,bike,center,12);
            if(ground==null)continue;
            bike.moveTo(ground.x,ground.y,ground.z,yaw,0);
            if(!bike.canDeploy())continue;
            pilot.moveTo(ground.x,ground.y,ground.z,yaw,0);
            pilot.setVariant(v);pilot.setPersistenceRequired();
            if(!level.addFreshEntity(bike))continue;
            if(!level.addFreshEntity(pilot)||!pilot.startRiding(bike)){
                pilot.discard();bike.discard();continue;
            }
            placed++;
        }
        return placed;
    }
    public static boolean valid(ServerLevel level,Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z)&&level.hasChunkAt(BlockPos.containing(p))&&level.getWorldBorder().isWithinBounds(BlockPos.containing(p))&&p.y>=level.getMinBuildHeight()&&p.y+4<level.getMaxBuildHeight();}
    public static Vec3 findLanding(ServerLevel level,Entity entity,Vec3 center,int seed){
        for(int i=0;i<25;i++){
            int n=(i+seed)%25;double x=center.x+(n%5-2)*1.2,z=center.z+(n/5-2)*1.2;
            for(int dy=2;dy>=-5;dy--){Vec3 p=new Vec3(x,Math.floor(center.y)+dy,z);if(!valid(level,p))continue;
                entity.setPos(p);var below=BlockPos.containing(p.add(0,-.1,0));
                var box=entity.getBoundingBox();
                if(!level.hasChunksAt(BlockPos.containing(box.minX-.01,box.minY-.01,box.minZ-.01),
                        BlockPos.containing(box.maxX+.01,box.maxY+.01,box.maxZ+.01)))continue;
                if(level.getBlockState(below).isFaceSturdy(level,below,net.minecraft.core.Direction.UP)
                        &&level.noCollision(entity,box)&&!level.containsAnyLiquid(box)
                        &&level.getEntities(entity,box,e->e instanceof net.minecraft.world.entity.LivingEntity).isEmpty())return p;
            }
        }return null;
    }
    public static int deploy(ServerLevel level,FallenVariant v,Vec3 pos,float yaw,int count,Mode mode){
        count=Math.clamp(count,1,12);if(v==null||!valid(level,pos))return 0;
        if(mode==Mode.PIKE||mode==Mode.HEAVY_PIKE)return mounted(level,v,pos,yaw,count,mode==Mode.HEAVY_PIKE);
        if(mode==Mode.SHIP&&count>8){
            int first=deploy(level,v,pos,yaw,8,mode);
            if(first==0)return 0;
            return first+deploy(level,v,pos.add(new Vec3(16,0,0).yRot((float)-Math.toRadians(yaw))),yaw,count-8,mode);
        }
        if(mode==Mode.GROUND){
            var portal=FallenRegistry.PORTAL.get().create(level);if(portal==null)return 0;
            Vec3 ground=findLanding(level,portal,pos,12);if(ground==null)return 0;
            portal.moveTo(ground.x,ground.y,ground.z,yaw,0);portal.configure(v,count);
            if(!level.noCollision(portal.getBoundingBox()))return 0;return level.addFreshEntity(portal)?count:0;
        }
        var squad=UUID.randomUUID();
        var units=new ArrayList<FallenInfantryEntity>();
        for(int i=0;i<count;i++){
            var unit=FallenRegistry.type(v.species()).get().create(level);if(unit==null)continue;
            Vec3 p=findLanding(level,unit,pos,i);if(p==null)break;
            unit.moveTo(p.x,p.y,p.z,yaw,0);unit.setVariant(v);unit.setPersistenceRequired();
            if(mode==Mode.SHIP||count>1)FallenSquads.assign(unit,squad,mode==Mode.SHIP?FallenSquads.Order.REINFORCEMENT:FallenSquads.Order.GARRISON,pos,i,0);
            // Register immediately so following members cannot reuse occupied ground.
            if(level.addFreshEntity(unit))units.add(unit);
        }
        if(mode==Mode.SHIP&&!units.isEmpty()){
            var ship=EnemyEntities.FALLEN_SKIFF.get().create(level);
            if(ship==null||pos.y+30>=level.getMaxBuildHeight()||!ship.configureInfantryDrop(pos,yaw,units)||!valid(level,ship.position())||!level.addFreshEntity(ship)){units.forEach(Entity::discard);return 0;}
        }return units.size();
    }
    private FallenDeployment(){}
}
