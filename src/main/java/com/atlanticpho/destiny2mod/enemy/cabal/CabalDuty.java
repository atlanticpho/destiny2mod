package com.atlanticpho.destiny2mod.enemy.cabal;

import java.util.*;
import com.atlanticpho.destiny2mod.world.quarry.MineSector;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Assigned once per spawned unit. Unassigned spawn eggs, raid units and ordinary pods stay independent. */
final class CabalDuty {
    enum Role { GUARD, GUN, PATROL, CARRIER, RELIEF }
    final UUID site;
    final Role role;
    final BlockPos home;
    final List<BlockPos> route;
    final long until;
    final int slot;
    boolean descending;
    private boolean reported;
    private int next;
    private int waypoint;
    private int direction=1;
    private final boolean mine;
    private int nextAlarm;
    CabalDuty(UUID site,Role role,BlockPos home,List<BlockPos> route,long until,int slot){
        mine=MineSector.isWatch(site);
        waypoint=route.isEmpty()?0:Math.clamp((long)slot*4,0,route.size()-1);
        this.site=site;this.role=role;this.home=home;this.route=route;this.until=until;this.slot=slot;
    }
    void assign(CabalEntity mob){
        mob.duty=this;mob.setPersistenceRequired();
        mob.restrictTo(home,role==Role.PATROL?54:role==Role.RELIEF?64:MineSector.isServicePlatform(site)?7:32);
    }
    boolean descent(CabalEntity mob){
        if(!descending)return false;
        mob.fallDistance=0;
        if(mob.onGround()){descending=false;return false;}
        mob.getNavigation().stop();
        mob.setDeltaMovement(0,-.36,0);
        return true;
    }
    void contact(CabalEntity mob,LivingEntity target){
        if(role==Role.RELIEF||role==Role.CARRIER)return;
        if(reported){
            if(mine&&mob.tickCount>=nextAlarm){
                nextAlarm=mob.tickCount+40;
                CabalDefense.get((ServerLevel)mob.level()).alarm(site,target);
            }
            return;
        }
        reported=true;
        var level=(ServerLevel)mob.level();
        CabalDefense.get(level).alarm(site,target);
        // A contact alerts nearby posts, never unrelated spawn eggs or the next installation.
        for(var ally:level.getEntitiesOfClass(CabalEntity.class,mob.getBoundingBox().inflate(22),
                other->other!=mob&&other.duty!=null&&site.equals(other.duty.site)
                    &&other.duty.role!=Role.CARRIER&&other.getTarget()==null&&other.isAlive())){
            if(!ally.canAttack(target)||ally.isAlliedTo(target))continue;
            if(ally.getSensing().hasLineOfSight(target))ally.setTarget(target);
        }
    }
    void idle(CabalEntity mob){
        if((role==Role.PATROL&&route.isEmpty())||role==Role.GUN||role==Role.CARRIER||mob.tickCount<next||!mob.onGround())return;
        next=mob.tickCount+24+(slot%7);
        BlockPos dest=home;
        if(role==Role.PATROL&&mine){
            var point=route.get(waypoint);
            if(point.closerToCenterThan(mob.position(),2.3)){
                if(waypoint==route.size()-1)direction=-1;
                if(waypoint==0)direction=1;
                waypoint=Math.clamp(waypoint+direction*6,0,route.size()-1);
            }
            dest=route.get(waypoint);
        }else if(role==Role.PATROL){
            int i=(int)((mob.level().getGameTime()/240)%route.size());
            var point=route.get(i);
            var offset=point.offset(slot%3*2-2,0,slot/3*2-1);
            if(!mob.level().hasChunkAt(offset))return;
            dest=mob.level().getBlockState(offset.below()).isSolidRender(mob.level(),offset.below())?offset:point;
        }
        if(!mob.level().hasChunkAt(dest)||dest.closerToCenterThan(mob.position(),role==Role.RELIEF?5:1.6))return;
        mob.getNavigation().moveTo(dest.getX()+.5,dest.getY(),dest.getZ()+.5,role==Role.RELIEF?1.1:.82);
    }
    CompoundTag save(){
        var t=new CompoundTag();
        t.putUUID("Site",site);t.putString("Role",role.name());t.putLong("Home",home.asLong());
        t.putLong("Until",until);t.putInt("Slot",slot);t.putBoolean("Descending",descending);
        if(mine&&role==Role.PATROL){t.putInt("Waypoint",waypoint);t.putInt("Direction",direction);}
        t.putLongArray("Route",route.stream().mapToLong(BlockPos::asLong).toArray());
        return t;
    }
    static CabalDuty load(CompoundTag t){
        var duty=new CabalDuty(t.getUUID("Site"),Role.valueOf(t.getString("Role")),BlockPos.of(t.getLong("Home")),
                Arrays.stream(t.getLongArray("Route")).mapToObj(BlockPos::of).toList(),t.getLong("Until"),t.getInt("Slot"));
        if(duty.mine&&duty.role==Role.PATROL&&!duty.route.isEmpty()){
            duty.waypoint=Math.clamp(t.getInt("Waypoint"),0,duty.route.size()-1);
            duty.direction=t.getInt("Direction")<0?-1:1;
        }
        duty.descending=t.getBoolean("Descending");return duty;
    }
}
