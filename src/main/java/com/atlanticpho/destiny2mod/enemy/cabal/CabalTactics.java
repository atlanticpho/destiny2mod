package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import static com.atlanticpho.destiny2mod.enemy.cabal.CabalRegistry.Kind.*;

/** Per-soldier state. Movement decisions are staggered, sight and action interrupts are immediate. */
final class CabalTactics {
    private final CabalEntity mob;
    private final CabalRegistry.Kind kind;
    private Vec3 seen;
    private int lost, nextMove, maneuverUntil, blockedUntil;
    CabalTactics(CabalEntity mob){this.mob=mob;kind=mob.profile.kind();}

    boolean hostile(LivingEntity target){
        return target!=null && target.isAlive() && target.level()==mob.level() && !target.isSpectator()
                && !(target instanceof Player p && p.isCreative()) && !mob.isAlliedTo(target) && mob.canAttack(target);
    }
    void reset(){
        seen=null;lost=nextMove=maneuverUntil=blockedUntil=0;
        mob.getNavigation().stop();
    }
    void obstructed(){
        if(blockedUntil<=mob.tickCount)nextMove=0;
        blockedUntil=mob.tickCount+24;
    }
    // Ranged units may see over a sill while the actual firing socket is behind it.
    boolean clear(Vec3 muzzle, Vec3 aim, CaptainRound round){
        var eye=mob.getEyePosition();
        if(!WalkerCombatRules.clearRay(mob.level(),mob,eye,muzzle))return false;
        var v=round.aim(aim.subtract(muzzle));
        if(v.lengthSqr()<1e-10)return false;
        var end=muzzle.add(v.scale(Math.min(2,Math.min(3,muzzle.distanceTo(aim))/v.length())));
        return WalkerCombatRules.clearRay(mob.level(),mob,muzzle,end);
    }
    // A short lead only. Never use it to turn an exposed shot into a shot through a wall.
    Vec3 aim(LivingEntity target,Vec3 muzzle,CaptainRound round){
        var center=target.getBoundingBox().getCenter();
        Vec3 velocity=target.getDeltaMovement().multiply(1,0,1);
        if(velocity.lengthSqr()<.001||round.speed<=0)return center;
        var lead=velocity.scale(Math.min(6,muzzle.distanceTo(center)/round.speed));
        if(lead.lengthSqr()>4)lead=lead.normalize().scale(2);
        var predicted=center.add(lead);
        return WalkerCombatRules.clearRay(mob.level(),mob,center,predicted)?predicted:center;
    }
    boolean safeStep(Vec3 delta){
        var world=mob.level();
        var box=mob.getBoundingBox().expandTowards(delta);
        if(!world.getWorldBorder().isWithinBounds(box)
                ||!world.hasChunksAt(BlockPos.containing(box.minX-1,box.minY-2,box.minZ-1),
                                     BlockPos.containing(box.maxX+1,box.maxY+1,box.maxZ+1))
                ||!world.noCollision(mob,box)||world.containsAnyLiquid(box))return false;
        for(int i=1;i<=3;i++){
            var pos=BlockPos.containing(mob.position().add(delta.x*i/3,0,delta.z*i/3)).below();
            var ground=world.getBlockState(pos);
            if(!ground.isFaceSturdy(world,pos,net.minecraft.core.Direction.UP)
                    ||!ground.getFluidState().isEmpty()||ground.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
                    ||ground.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)
                    ||world.getBlockState(pos.above()).is(net.minecraft.tags.BlockTags.FIRE))return false;
        }
        return true;
    }
    private boolean step(Vec3 offset, double speed){
        if(!safeStep(offset))return false;
        var p=mob.position().add(offset);
        if(!mob.isWithinRestriction(BlockPos.containing(p)))return false;
        if(!mob.getNavigation().moveTo(p.x,p.y,p.z,speed))return false;
        maneuverUntil=mob.tickCount+16;
        return true;
    }
    private void approach(Vec3 point,double speed){
        if(mob.tickCount<nextMove)return;
        nextMove=mob.tickCount+10+(mob.getId()&7);
        if(mob.level().hasChunkAt(BlockPos.containing(point)) && mob.isWithinRestriction(BlockPos.containing(point)))
            mob.getNavigation().moveTo(point.x,point.y,point.z,speed);
        else mob.getNavigation().stop();
    }
    boolean observe(LivingEntity target){
        if(mob.getSensing().hasLineOfSight(target)){
            seen=target.position();lost=0;
            return true;
        }
        if(++lost>=50){
            mob.setTarget(null);reset();
        }else if(kind.speed>0&&seen!=null&&mob.position().distanceToSqr(seen)>2){
            approach(seen,1);
        }else mob.getNavigation().stop();
        return false;
    }
    void position(LivingEntity target, double distanceSq){
        if(kind.speed==0)return;
        boolean beast=kind==WAR_BEAST;
        double preferred=switch(kind){
            case PHALANX -> 8;
            case INCENDIOR,UNSTOPPABLE_INCENDIOR -> 5;
            case LEGIONARY -> 13;
            case GLADIATOR,WAR_BEAST -> 1.65;
            default -> kind.range*.9;
        };
        int now=mob.tickCount;
        var nav=mob.getNavigation();
        if(distanceSq<(beast||kind==GLADIATOR?preferred*preferred:5.8)&&kind!=PSION){nav.stop();maneuverUntil=0;return;}
        if(maneuverUntil>now&&!nav.isDone())return;
        boolean back=kind==PSION&&distanceSq<100;
        boolean side=blockedUntil>now||kind==CENTURION&&distanceSq<49;
        boolean flank=beast&&distanceSq>49&&distanceSq<225;
        if((side||back||flank)&&now>=nextMove&&mob.onGround()){
            var f=target.position().subtract(mob.position()).multiply(1,0,1).normalize();
            var lateral=new Vec3(f.z,0,-f.x).scale((mob.getId()&1)==0?2.5:-2.5);
            var along=f.scale(back?-3:flank?3:0);
            if(step(along.add(lateral),1.12)||step(along.subtract(lateral),1.12)){
                nextMove=now+(flank?42:20);blockedUntil=0;return;
            }
            if(distanceSq<=preferred*preferred)nextMove=now+12;
        }
        if(distanceSq>preferred*preferred)approach(target.position(),beast?1.18:1);
        else nav.stop();
    }
}
