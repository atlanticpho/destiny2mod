package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

/** Only the hunter and their allies receive the priority outline. */
final class VoidProwl {
    static final long INVENTORY=187655375L;
    private static final Map<ServerPlayer,Mark> ACTIVE=new IdentityHashMap<>();
    private record Cloud(Vec3 center,long until,Set<UUID> entered){}
    private static final class Mark {
        final ServerLevel level;
        final List<Cloud> clouds=new ArrayList<>();
        final Set<ServerPlayer> recipients=Collections.newSetFromMap(new IdentityHashMap<>());
        Mob target;
        long next;
        boolean invisible;
        Mark(ServerLevel level){this.level=level;}
    }
    private static boolean equipped(GuardianLoadout l){
        return l!=null&&l.element()==GuardianElement.VOID&&l.guardianClass()==GuardianClass.HUNTER&&l.aspects().contains(INVENTORY);
    }
    private static void send(ServerPlayer owner,ServerPlayer viewer,Mob mob){
        if(!viewer.hasDisconnected()&&!viewer.isRemoved())
            NetworkHandler.sendToClientPlayer(new VoidPriorityPacket(owner.getUUID(),mob==null?VoidPriorityPacket.CLEAR:mob.getUUID()),viewer);
    }
    private static void reset(ServerPlayer p,Mark mark){
        for(var viewer:mark.recipients)send(p,viewer,null);
        mark.recipients.clear();mark.target=null;
    }
    private static boolean ally(ServerPlayer p,ServerPlayer viewer){
        return viewer.level()==p.level()&&NativeGrenadeGameplay.healingAlly(p,viewer)&&viewer.distanceToSqr(p)<=32*32;
    }
    private static void publish(ServerPlayer p,Mark mark){
        mark.recipients.removeIf(viewer->{
            if(!viewer.hasDisconnected()&&!viewer.isRemoved()&&ally(p,viewer))return false;
            send(p,viewer,null);return true;
        });
        for(var viewer:mark.level.players())if(ally(p,viewer)&&mark.recipients.add(viewer))send(p,viewer,mark.target);
    }
    static void tick(ServerPlayer p){
        var mark=ACTIVE.get(p);
        if(!equipped(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()))||VoidPassives.active(p)==null){
            if(mark!=null)clear(p);
            return;
        }
        if(mark==null||mark.level!=p.level()){
            if(mark!=null)reset(p,mark);
            mark=new Mark(p.serverLevel());ACTIVE.put(p,mark);
        }
        long now=mark.level.getGameTime();
        var current=mark.target;
        if(current!=null&&(current.level()!=p.level()||!VoidFinisher.combatant(p,current)||p.distanceToSqr(current)>24*24))reset(p,mark);
        boolean invisible=p.hasEffect(MobEffects.INVISIBILITY);
        if(now>=mark.next||invisible&&!mark.invisible){
            var candidates=mark.level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(18),
                m->VoidFinisher.combatant(p,m)&&p.distanceToSqr(m)<=18*18&&p.hasLineOfSight(m));
            var target=MeleeCombat.nearestToPlayer(p,candidates);
            if(target!=mark.target){reset(p,mark);mark.target=target;}
            mark.next=now+(target==null?20:160);
        }
        mark.invisible=invisible;
        if(mark.target!=null)publish(p,mark);
        for(int i=mark.clouds.size()-1;i>=0;i--)if(now>=mark.clouds.get(i).until())mark.clouds.remove(i);
        for(var cloud:mark.clouds){
            var c=cloud.center();
            if(!mark.level.hasChunkAt(net.minecraft.core.BlockPos.containing(c)))continue;
            if(now%5==0)for(var mob:mark.level.getEntitiesOfClass(Mob.class,new AABB(c,c).inflate(4),
                m->VoidFinisher.combatant(p,m)&&m.distanceToSqr(c)<=16&&MeleeCombat.visible(p,c,m.getBoundingBox().getCenter())))
                SkillElementCombat.weaken(p,mob,ArmorStat.CLASS,60);
            enter(p,p,cloud);
            for(var viewer:mark.level.getEntitiesOfClass(ServerPlayer.class,new AABB(c,c).inflate(Math.nextUp(4.0))))
                if(viewer!=p&&!cloud.entered().contains(viewer.getUUID())&&NativeGrenadeGameplay.healingAlly(p,viewer))enter(p,viewer,cloud);
        }
    }
    private static void enter(ServerPlayer owner,ServerPlayer viewer,Cloud cloud){
        if(!cloud.entered().contains(viewer.getUUID())&&viewer.getBoundingBox().distanceToSqr(cloud.center())<=16&&MeleeCombat.visible(owner,cloud.center(),viewer.getEyePosition())
            &&cloud.entered().add(viewer.getUUID()))VoidPassives.grantInvisibility(viewer,owner==viewer?INVENTORY:0);
    }
    static void killed(ServerPlayer killer,LivingEntity victim){
        if(!(victim instanceof Mob))return;
        for(var entry:ACTIVE.entrySet()){
            var p=entry.getKey();var mark=entry.getValue();
            if(mark.target!=victim)continue;
            reset(p,mark);
            if(mark.level!=victim.level()||!ally(p,killer)||!equipped(VoidPassives.active(p)))continue;
            VoidAspectRuntime.flash(p,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SMOKE,80,
                    victim.getBoundingBox().getCenter(),net.minecraft.world.phys.Vec3.ZERO,-1,1);
            mark.clouds.add(new Cloud(victim.getBoundingBox().getCenter(),mark.level.getGameTime()+80,new HashSet<>()));
            reward(p);
            for(var viewer:mark.level.players())if(viewer!=p&&ally(p,viewer)&&p.distanceToSqr(viewer)<=144)reward(viewer);
        }
    }
    private static void reward(ServerPlayer viewer){
        viewer.addEffect(new MobEffectInstance(VoidStatusEffects.PROWL,120,0,false,false,true));
        VoidPassives.grenadeEnergy(viewer,100);NativeMeleeGameplay.refundTicks(viewer,100);VoidPassives.classEnergy(viewer,100);
    }
    static void changed(ServerPlayer p,GuardianLoadout next){if(!equipped(next))retire(p);}
    private static void retire(ServerPlayer p){
        var mark=ACTIVE.remove(p);
        if(mark!=null)reset(p,mark);
    }
    static void clear(ServerPlayer p){
        retire(p);p.removeEffect(VoidStatusEffects.PROWL);
        for(var entry:ACTIVE.entrySet())if(entry.getValue().recipients.remove(p))send(entry.getKey(),p,null);
    }
    static void stopped(){ACTIVE.clear();}
    private VoidProwl(){}
}
