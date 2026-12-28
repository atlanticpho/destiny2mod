package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.level.LevelEvent;
import java.util.*;

/** Orders survive chunk unload. Threats and paths are owned by the loaded level only. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class FallenSquads {
    public enum Order {
        GARRISON(24), EXPLODERS(32), PATROL(40), REINFORCEMENT(52), ELITE(32), EVENT(56), BOSS(40);
        final int range;
        Order(int range){this.range=range;}
    }
    private static final String KEY="D2Squad";
    private static final Map<ServerLevel,Map<UUID,Group>> groups=new IdentityHashMap<>();
    private static final Map<Mob,Member> members=new IdentityHashMap<>();
    private static final class Group {
        final UUID id;
        final Vec3 home;
        final List<Vec3> route;
        int size;
        UUID threat;
        Vec3 contact;
        long until,reported;
        boolean engaged;
        Group(CompoundTag t){
            route=Arrays.stream(t.getLongArray("Route")).mapToObj(n->Vec3.atBottomCenterOf(BlockPos.of(n))).toList();
            id=t.getUUID("Id");home=Vec3.atBottomCenterOf(BlockPos.of(t.getLong("Home")));
        }
    }
    private record Member(Group group,Order order,int slot,long end,Vec3 post){}
    static void assign(Mob mob,UUID id,Order order,Vec3 home,int slot,long end){
        var t=new CompoundTag();
        t.putUUID("Id",id);t.putLong("Home",BlockPos.containing(home).asLong());
        t.putString("Order",order.name());t.putInt("Slot",slot);t.putLong("End",end);
        mob.getPersistentData().put(KEY,t);
        mob.setPersistenceRequired();
    }
    static void attach(Mob mob,UUID id,Order order,BlockPos home,int slot,long end,List<BlockPos> route){
        assign(mob,id,order,Vec3.atBottomCenterOf(home),slot,end);
        var tag=mob.getPersistentData().getCompound(KEY);
        tag.putBoolean("Encounter",true);
        if(order==Order.GARRISON||order==Order.ELITE)tag.putLong("Post",mob.blockPosition().asLong());
        if(!route.isEmpty())tag.putLongArray("Route",route.stream().mapToLong(BlockPos::asLong).toArray());
    }
    static UUID encounter(Mob mob){
        var member=members.get(mob);
        return member!=null&&mob.getPersistentData().getCompound(KEY).getBoolean("Encounter")?member.group.id:null;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void join(EntityJoinLevelEvent event){
        if(!(event.getLevel() instanceof ServerLevel level)||!(event.getEntity() instanceof Mob mob)
                ||!(mob instanceof FallenInfantryEntity||mob instanceof ShankEntity||mob instanceof FallenUnitEntity))return;
        var t=mob.getPersistentData().getCompound(KEY);
        if(!t.hasUUID("Id")||members.containsKey(mob)||t.getInt("Slot")<0)return;
        if(t.getBoolean("Encounter")&&!FallenEncounters.admit(level,t.getUUID("Id"),mob.getUUID())){
            event.setCanceled(true);
            return;
        }
        Order order;
        try{order=Order.valueOf(t.getString("Order"));}catch(IllegalArgumentException invalid){return;}
        var g=groups.computeIfAbsent(level,l->new HashMap<>()).computeIfAbsent(t.getUUID("Id"),i->new Group(t));
        g.size++;
        members.put(mob,new Member(g,order,t.getInt("Slot"),t.getLong("End"),
                t.contains("Post")?Vec3.atBottomCenterOf(BlockPos.of(t.getLong("Post"))):null));
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event){
        if(!(event.getLevel() instanceof ServerLevel level)||!(event.getEntity() instanceof Mob mob))return;
        var m=members.remove(mob);
        if(m==null)return;
        if(--m.group.size==0&&groups.containsKey(level))groups.get(level).remove(m.group.id);
        if(mob.getRemovalReason()!=null&&(mob.getRemovalReason().shouldDestroy()
                ||mob.getRemovalReason()==Entity.RemovalReason.CHANGED_DIMENSION))
            FallenEncounters.removed(level,m.group.id,mob);
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel() instanceof ServerLevel level){
            groups.remove(level);
            members.keySet().removeIf(m->m.level()==level);
        }
    }
    static boolean managed(Mob mob){return members.containsKey(mob);}
    static boolean inside(Mob mob,Vec3 pos){
        var m=members.get(mob);
        return m==null||inRange(m,pos,m.order.range);
    }
    private static boolean inRange(Member m,Vec3 pos,int range){
        if(m.post!=null)return m.post.distanceToSqr(pos)<=range*range;
        if(m.group.home.distanceToSqr(pos)<=range*range)return true;
        for(var waypoint:m.group.route)if(waypoint.distanceToSqr(pos)<=range*range)return true;
        return false;
    }
    static boolean allowed(Mob mob,LivingEntity target){
        var m=members.get(mob);
        if(m==null)return true;
        int range=m.order.range;
        return inRange(m,mob.position(),range+4)&&inRange(m,target.position(),range);
    }
    static LivingEntity acquire(Mob mob){
        var own=mob.getTarget();
        var m=members.get(mob);
        if(m==null)return own;
        var l=(ServerLevel)mob.level();
        long now=l.getGameTime();
        if(m.end>0&&now>=m.end){mob.discard();return null;}
        var g=m.group;
        if(own!=null&&(!own.isAlive()||!mob.canAttack(own))){mob.setTarget(null);own=null;}
        if((now+mob.getId())%5!=0)return own;
        if(own!=null&&mob.getSensing().hasLineOfSight(own)){
            if(!g.engaged){
                FallenEncounters.engage(l,g.id,mob.blockPosition());
                g.engaged=true;
            }
            // Retain focus unless someone threatens the objective or a member is under fire.
            if(g.until<=now||own.getUUID().equals(g.threat)||mob.hurtTime>0
                    ||m.order==Order.EVENT&&own.distanceToSqr(g.home)+9<g.contact.distanceToSqr(g.home)){
                g.threat=own.getUUID();g.contact=own.position();g.reported=now;g.until=now+100;
            }
        }
        if(now<g.until&&now-g.reported<=20&&g.threat!=null&&(own==null||m.order==Order.EVENT||m.order==Order.REINFORCEMENT)
                &&l.getEntity(g.threat) instanceof LivingEntity enemy&&enemy!=own&&enemy.isAlive()
                &&mob.canAttack(enemy)&&mob.getSensing().hasLineOfSight(enemy)){
            mob.setTarget(enemy);return enemy;
        }
        return own;
    }
    static boolean idle(Mob mob){
        var m=members.get(mob);
        if(m==null)return false;
        long now=mob.level().getGameTime();
        var g=m.group;
        boolean flying=mob instanceof ShankEntity||mob instanceof FallenUnitEntity unit&&unit.kind.role==FallenUnitEntity.Role.EYE;
        if(!flying&&(now+mob.getId())%24!=0)return true;
        var p=m.post!=null?m.post:g.home;
        if(!inRange(m,mob.position(),m.order.range+4)){
            // Break pursuit first, even when another squad member can still see the target.
            mob.setTarget(null);
        }else if(now<g.until&&g.contact!=null){
            var delta=g.contact.subtract(p);
            double reach=switch(m.order){case GARRISON -> 7;case EVENT -> 5;default -> 19;};
            p=p.add(delta.lengthSqr()>reach*reach?delta.normalize().scale(reach):delta);
        }else if(m.order==Order.PATROL&&!g.route.isEmpty()){
            int leg=Math.floorMod(now/240+g.id.hashCode(),g.route.size());
            p=g.route.get(leg);
        }else if(m.order==Order.PATROL){
            int stage=(int)((now/160+(g.id.getLeastSignificantBits()&3))&3);
            p=p.add(stage<2?9:-9,0,stage==0||stage==3?8:-8);
        }
        double angle=m.slot*2.39996323;
        double radius=m.slot==0||m.post!=null?0:2+Math.sqrt(m.slot);
        p=p.add(radius*Math.cos(angle),flying?2:0,radius*Math.sin(angle));
        if(!FallenDeployment.valid((ServerLevel)mob.level(),p)){
            if(flying)mob.setDeltaMovement(Vec3.ZERO);else mob.getNavigation().stop();
            return true;
        }
        if(flying){
            Vec3 delta=p.subtract(mob.position());
            mob.setDeltaMovement(delta.lengthSqr()<1?Vec3.ZERO:mob.horizontalCollision?
                    new Vec3(0,.16,0):delta.normalize().scale(.15));
        }else if(mob.distanceToSqr(p)>3){
            mob.getNavigation().moveTo(p.x,p.y,p.z,m.order==Order.REINFORCEMENT?1.15:.78);
        }else mob.getNavigation().stop();
        return true;
    }
    private FallenSquads(){}
}