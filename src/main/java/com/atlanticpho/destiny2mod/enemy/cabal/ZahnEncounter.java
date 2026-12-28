package com.atlanticpho.destiny2mod.enemy.cabal;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Arena-independent MC encounter adapter. Thresholds, placements and the delivery
 * socket are not values from a destination's mission script. No world-wide boss state. */
final class ZahnEncounter {
    private static final Vec3 LANDING_OFFSET=new Vec3(0,0,11);
    private final CabalEntity boss;
    private int phase;
    private UUID guard,carrier;
    ZahnEncounter(CabalEntity owner){boss=owner;}
    boolean guarded(){return guard!=null;}
    float limit(float damage){
        if(phase>=2)return damage;
        return Math.max(0,Math.min(damage,boss.getHealth()-threshold()));
    }
    private float threshold(){return boss.getMaxHealth()*(2-phase)/3f;}
    private CabalEntity spawn(String name,int side,int forward){
        var add=CabalRegistry.ALL.get(name).get().create(boss.level());
        if(add==null)return null;
        for(int i=0;i<4;i++){
            Vec3 p=boss.position().add(new Vec3(side,0,forward).yRot(-boss.getYRot()*.017453292f+i*1.5707964f));
            if(!boss.level().hasChunkAt(net.minecraft.core.BlockPos.containing(p)))continue;
            add.moveTo(p,boss.getYRot(),0);
            var box=add.getBoundingBox();
            if(!boss.level().noCollision(add,box)||boss.level().noCollision(add,box.move(0,-1,0))
                    ||!boss.level().isUnobstructed(add))continue;
            add.setTarget(boss.getTarget());
            if(boss.level().addFreshEntity(add))return add;
        }
        return null;
    }
    boolean tick(){
        var level=(ServerLevel)boss.level();
        if(!guarded()){
            if(phase>=2||boss.getHealth()>threshold()+.001f||boss.getTarget()==null)return false;
            var unit=spawn("cabal_incendior_elite",phase==0?-5:5,5);
            if(unit==null)return false;
            guard=unit.getUUID();
            phase++;
            unit.setGlowingTag(true);
            spawn("cabal_scorpius_base",-6,0);
            if(phase==2){
                spawn("cabal_scorpius_base",6,0);
                for(int i=0;i<4;i++){
                    var landing=boss.position().add(LANDING_OFFSET.yRot(-boss.getYRot()*.017453292f+i*1.5707964f));
                    if(CabalEntity.callDropPod(level,landing,boss.getYRot(),boss.getTarget()))break;
                }
            }
            boss.retreat(true);
            Vec3 jump=new Vec3(0,.57,-.48).yRot(-boss.getYRot()*.017453292f);
            if(boss.onGround()&&level.noCollision(boss,boss.getBoundingBox().move(jump.scale(2))))boss.setDeltaMovement(jump);
            level.broadcastEntityEvent(boss,(byte)105);
            return true;
        }
        if(carrier==null){
            var unit=level.getEntity(guard);
            if(unit!=null&&unit.isAlive()&&unit.distanceToSqr(boss)<96*96){
                if(boss.tickCount%40==0&&boss.getTarget() instanceof Player p)
                    p.displayClientMessage(Component.translatable("combat.destiny2mod.zahn.guard"),true);
                return true;
            }
            if(unit!=null)unit.setGlowingTag(false);
            Player p=unit instanceof CabalEntity c&&c.getLastHurtByMob() instanceof Player killer?killer:
                    level.getNearestPlayer(boss,48);
            if(p!=null&&!p.isSpectator())carrier=p.getUUID();
        }
        Player player=carrier==null?null:level.getPlayerByUUID(carrier);
        if(player!=null&&player.isAlive()&&!player.isSpectator()&&player.distanceToSqr(boss)<96*96){
            if(player.distanceToSqr(boss)>25){
                if(boss.tickCount%20==0)player.displayClientMessage(Component.translatable("combat.destiny2mod.zahn.charge"),true);
                return true;
            }
        }
        guard=carrier=null;
        boss.retreat(false);
        level.broadcastEntityEvent(boss,(byte)104);
        return true;
    }
    void save(CompoundTag t){
        t.putInt("ZahnPhase",phase);
        if(guard!=null)t.putUUID("ZahnGuard",guard);
        if(carrier!=null)t.putUUID("ZahnCarrier",carrier);
    }
    void load(CompoundTag t){
        phase=Math.clamp(t.getInt("ZahnPhase"),0,2);
        guard=t.hasUUID("ZahnGuard")?t.getUUID("ZahnGuard"):null;
        carrier=t.hasUUID("ZahnCarrier")?t.getUUID("ZahnCarrier"):null;
    }
}