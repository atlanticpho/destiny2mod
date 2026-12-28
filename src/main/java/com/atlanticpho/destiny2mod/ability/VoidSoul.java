package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;

/** One companion per accepted Void rift. Its cast owns the waiting, flight
 * and drain states. The anchor is a gameplay position, not a native emitter. */
final class VoidSoul {
    private static final Map<ServerPlayer,VoidSoul> SOULS=new IdentityHashMap<>();
    private final long cast,until;
    private final long visual=GuardianElementFx.nextId();
    private final boolean healing;
    private Vec3 position;
    private LivingEntity destination;
    private boolean anchored;
    private long nextPulse;
    private final Map<LivingEntity,Long> draining=new IdentityHashMap<>();

    private VoidSoul(long id,boolean healing,long until){cast=id;this.healing=healing;this.until=until;}
    static void create(ServerPlayer p,long cast,boolean healing,long until){
        var l=VoidPassives.active(p);
        if(l!=null&&l.guardianClass()==GuardianClass.WARLOCK&&l.aspects().contains(VoidKeywords.CHILD))
        {
            clear(p);
            var soul=new VoidSoul(cast,healing,until);SOULS.put(p,soul);
            VoidAspectRuntime.show(p,soul.visual,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SOUL,
                    until,p.getEyePosition(),Vec3.ZERO,-1,healing?1:0);
        }
    }
    static void launch(ServerPlayer p,LivingEntity target){
        var s=SOULS.get(p);
        if(s==null||s.position!=null||p.distanceToSqr(target)>32*32
            ||!MeleeCombat.visible(p,p.getEyePosition(),target.getBoundingBox().getCenter()))return;
        s.position=p.getEyePosition().add(new Vec3(-.64,.32,0).yRot((float)Math.toRadians(-p.getYRot())));s.destination=target;
    }
    static void tick(ServerPlayer p,long cast){
        var s=SOULS.get(p);
        if(s==null||s.cast!=cast||s.position==null)return;
        if(!s.anchored){
            var target=s.destination;
            if(target.isRemoved()||target.level()!=p.level()||!MeleeCombat.enemy(p,target)
                ||p.distanceToSqr(target)>32*32){clear(p);return;}
            Vec3 goal=target.getBoundingBox().getCenter(),delta=goal.subtract(s.position);
            boolean arrived=delta.lengthSqr()<=1;
            Vec3 next=arrived?goal:s.position.add(delta.normalize());
            if(!p.level().hasChunkAt(net.minecraft.core.BlockPos.containing(next))
                ||!MeleeCombat.visible(p,s.position,next)){clear(p);return;}
            s.position=next;
            VoidAspectRuntime.show(p,s.visual,arrived?com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.DRAIN:
                    com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.FLIGHT,s.until,next,delta,target.getId(),s.healing?1:0);
            if(!arrived)return;
            s.anchored=true;s.destination=null;
        }
        long now=p.level().getGameTime();
        if(now<s.nextPulse)return;
        s.nextPulse=now+20;
        s.draining.entrySet().removeIf(e->e.getValue()<=now||e.getKey().isRemoved());
        var center=s.position;
        float damage=3*ArmorStatRules.damage(ArmorStat.GRENADE,ArmorEffects.value(p,ArmorStat.GRENADE));
        int hits=0;
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,8,8,8),e->MeleeCombat.enemy(p,e))){
            if(target.getBoundingBox().distanceToSqr(center)>16||!MeleeCombat.visible(p,center,target.getBoundingBox().getCenter()))continue;
            // A lethal pulse fires the death callback synchronously inside hurt.
            s.draining.put(target,now+20);
            if(!SkillElementCombat.hurt(p,target,ArmorStat.CLASS,GuardianElement.VOID,damage,p)){
                s.draining.remove(target);continue;
            }
            if(SOULS.get(p)!=s)return;
            VoidAspectRuntime.link(p,center,target,false,18);
            hits++;
            if(target.isAlive()){
                SkillElementCombat.weaken(p,target,ArmorStat.CLASS,25);
                SourcePerkBridge.suppress(p,target,ArmorStat.CLASS,10);
            }
        }
        if(hits==0)return;
        if(s.healing){VoidPassives.grenadeEnergy(p,20*hits);NativeMeleeGameplay.refundTicks(p,20*hits);}
        else p.heal(hits);
    }
    static void killed(ServerPlayer p,LivingEntity target){
        var s=SOULS.get(p);if(s==null)return;
        var until=s.draining.remove(target);
        if(until!=null&&until>p.level().getGameTime())VoidPassives.classEnergy(p,80);
    }
    static void retire(ServerPlayer p,long cast){
        var s=SOULS.get(p);
        if(s!=null&&s.cast==cast)clear(p);
    }
    static void clear(ServerPlayer p){
        var soul=SOULS.remove(p);
        if(soul!=null)VoidAspectRuntime.stop(soul.visual);
    }
    static void stopped(){SOULS.clear();}
}
