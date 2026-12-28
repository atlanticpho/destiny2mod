package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.Action;
import com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.SourceKey;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import java.util.*;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

/** The three full-body bindings are sourced. Phase assignment and movement
 * are MC rules. Only contact with solid ground commits the hit. */
public final class TrappersAmbush {
    public static final long INVENTORY=187655372L;
    public static final int REQUEST=9;
    private static final int DIVE_TICKS=24;
    private static final double STEP=1.25;
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    record Body(Action windup,Action descent,Action landing) {}
    static Body bind(java.util.Map<SourceKey,Action> source){
        return new Body(source.get(new SourceKey(INVENTORY,0x61FED226)),source.get(new SourceKey(INVENTORY,0x09A5CE3E)),source.get(new SourceKey(INVENTORY,0x849121FB)));
    }
    public static boolean descent(Action action){return action==GuardianSkillDefinitions.sequences().ambush().descent();}
    public static boolean equipped(GuardianLoadout l){
        return l!=null&&l.guardianClass()==GuardianClass.HUNTER&&l.element()==GuardianElement.VOID&&l.aspects().contains(INVENTORY);
    }

    private record Cast(ServerLevel level,Body body,GuardianActionPacket packet) {}
    private static final Map<ServerPlayer,Cast> CASTS=new IdentityHashMap<>();
    static boolean active(ServerPlayer p){return CASTS.containsKey(p);}
    private static boolean eligible(ServerPlayer p){
        return equipped(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()))
            &&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
            &&GuardianMovementEvents.canMaintainAirAction(p)&&!p.isRemoved()&&!p.hasDisconnected()&&!p.isSleeping()
            &&p.containerMenu==p.inventoryMenu&&!SourcePerkBridge.suppressed(p)
            &&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0;
    }
    private static boolean supported(ServerPlayer p){
        var box=p.getBoundingBox();
        return p.level().getBlockCollisions(p,new net.minecraft.world.phys.AABB(
            box.minX,box.minY-.015,box.minZ,box.maxX,box.minY+.001,box.maxZ)).iterator().hasNext();
    }
    static void request(ServerPlayer p){
        if(active(p)||!eligible(p)||p.onGround()||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0
            ||p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0||supported(p)
            ||!IkoraLearning.learned(p,GuardianClass.HUNTER,GuardianElement.VOID,"aspect",INVENTORY))return;
        var body=GuardianSkillDefinitions.sequences().ambush();
        var windup=body.windup();
        GuardianMobility.cancel(p);
        var packet=GuardianActionAuthority.begin(p,CHANNEL,windup.id(),p.level().getGameTime(),windup.duration(),0,0);
        if(packet==null)return;
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),ArcClassAbilities.choice(p,"class")==1?440:360);
        publish(p,body,packet);
        freeze(p);
    }
    private static void freeze(ServerPlayer p){
        p.fallDistance=0;
        if(p.getDeltaMovement().lengthSqr()!=0){p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;}
    }
    private static void publish(ServerPlayer p,Body body,GuardianActionPacket packet){
        CASTS.put(p,new Cast(p.serverLevel(),body,packet));
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),packet.duration());
        GuardianActionAuthority.send(p,packet);GuardianAbilities.sync(p);
    }
    private static boolean phase(ServerPlayer p,Cast c,Action action,int duration){
        var next=GuardianActionAuthority.phase(p,CHANNEL,c.packet(),action.id(),p.level().getGameTime(),duration,0,0);
        if(next==null){clear(p);return false;}
        publish(p,c.body(),next);return true;
    }
    static void tick(ServerPlayer p){
        var c=CASTS.get(p);
        if(c==null)return;
        if(c.level()!=p.serverLevel()||GuardianActionAuthority.tracking(p,CHANNEL)!=c.packet()||!eligible(p)){
            clear(p);return;
        }
        var packet=c.packet();var body=c.body();
        long elapsed=p.level().getGameTime()-packet.start();
        if(packet.action()==body.windup().id()&&elapsed>=packet.duration()){
            if(!phase(p,c,body.descent(),DIVE_TICKS))return;
            c=CASTS.get(p);packet=c.packet();elapsed=0;
        }
        if(elapsed>=packet.duration()){clear(p);return;}
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),packet.duration()-(int)elapsed);
        if(packet.action()==body.landing().id())return;
        p.fallDistance=0;
        if(packet.action()==body.windup().id()){freeze(p);return;}
        if(!supported(p)){
            if(p.getY()-STEP<p.level().getMinBuildHeight()||!p.level().hasChunkAt(p.blockPosition())){clear(p);return;}
            p.move(MoverType.SELF,new Vec3(0,-STEP,0));
            if(CASTS.get(p)!=c||!eligible(p)){clear(p);return;}
            p.setDeltaMovement(Vec3.ZERO);
            p.connection.teleport(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());
        }else freeze(p);
        if(supported(p)&&phase(p,c,body.landing(),body.landing().duration()))impact(p);
    }
    private static void impact(ServerPlayer p){
        double stat=ArmorStatRules.high(ArmorEffects.value(p,ArmorStat.CLASS));
        float damage=(float)((VoidPassives.voidBuff(p)?18:10)*(1+.30*stat));
        var at=p.position();var eye=p.getEyePosition();
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(4),e->MeleeCombat.enemy(p,e))){
            if(!active(p)||!p.isAlive())break;
            if(target.getBoundingBox().distanceToSqr(at)<=16&&MeleeCombat.visible(p,eye,target.getBoundingBox().getCenter())
                &&SkillElementCombat.hurt(p,target,ArmorStat.CLASS,GuardianElement.VOID,damage,p)){
                p.heal(3);
                if(!target.isAlive()&&active(p))VoidPassives.ambushKill(p);
            }
        }
    }
    static void clear(ServerPlayer p){
        var c=CASTS.remove(p);
        if(c==null)return;
        boolean owns=GuardianActionAuthority.tracking(p,CHANNEL)==c.packet();
        GuardianActionAuthority.stop(p,CHANNEL,c.packet());
        if(owns){p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);ArcAbilities.sync(p);}
    }
    static void stopped(){CASTS.clear();}
    private TrappersAmbush(){}
}
