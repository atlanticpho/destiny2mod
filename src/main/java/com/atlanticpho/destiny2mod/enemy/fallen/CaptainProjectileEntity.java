package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildSteering;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import com.atlanticpho.destiny2mod.network.CaptainShotPayload;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.EventHooks;

/** Server collision only. Display uses launch and terminal events, also for sub-tick hits. */
public final class CaptainProjectileEntity extends Projectile {
    private final Predicate<Entity> candidates=this::canHitEntity;
    private CaptainRound round;
    private UUID shooter;
    private String team;
    private Vec3 origin;
    private double remaining;
    private float damage;

    public CaptainProjectileEntity(EntityType<? extends CaptainProjectileEntity> type,Level level){super(type,level);}
    @Override public boolean broadcastToPlayer(ServerPlayer player){return false;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){}
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}

    public static boolean fire(FallenInfantryEntity actor,Vec3 muzzle,Vec3 target) {
        if(!(actor.level() instanceof ServerLevel level))return false;
        var variant=actor.variant();
        var round=CaptainRound.forWeapon(variant.weapon());
        return fire(actor,muzzle,target,round,variant.damage(),level);
    }

    public static boolean fire(Entity actor,Vec3 muzzle,Vec3 target,CaptainRound round,float damage,ServerLevel level) {
        return fire(actor,muzzle,target,round,damage,level,null);
    }

    public static boolean launchMissile(Entity actor,Vec3 muzzle,LivingEntity target,float damage,ServerLevel level){
        return fire(actor,muzzle,target.getBoundingBox().getCenter(),CaptainRound.CABAL_MISSILE,damage,level,target);
    }

    private static boolean fire(Entity actor,Vec3 muzzle,Vec3 target,CaptainRound round,float damage,ServerLevel level,LivingEntity lock){
        var velocity=round.aim(target.subtract(muzzle));
        if(!(velocity.lengthSqr()>0))return false;
        var shot=EnemyEntities.CAPTAIN_PROJECTILE.get().create(level);
        if(shot==null)return false;
        shot.setOwner(actor);
        shot.shooter=actor.getUUID();
        shot.team=actor.getTeam()==null?"":actor.getTeam().getName();
        shot.round=round;
        shot.damage=damage;
        shot.remaining=round.distance;
        shot.origin=muzzle;
        if(round==CaptainRound.CABAL_MISSILE){shot.lockTarget=lock;shot.anchor=muzzle;shot.transmitted=shot.missileCourse=velocity;}
        shot.setPos(muzzle);
        shot.setDeltaMovement(velocity);
        if(!level.addFreshEntity(shot))return false;
        NetworkHandler.sendToPlayersNear(level,muzzle,new CaptainShotPayload(shot.getId(),actor.getId(),round,muzzle,velocity,false));
        return true;
    }

    // 80E1C609 -> 80E1C5F5 (80802960), base+448 and first
    // authored saturate(spline4) * 1.7. Age in seconds is the MC clock.
    private LivingEntity lockTarget;
    private Vec3 transmitted,missileCourse;
    private int lastCorrection;
    private static double turnStrength(double seconds){
        double x=Math.min(1,seconds);
        double gain=x<.193333 ? (-1.310936*x+5.425862)*x*x :
                x<.31 ? ((-589.255859*x+442.036957)*x-102.894745)*x+7.822136 :
                x<.693333 ? ((2.322445*x-6.404182)*x+4.586747)*x-.025638 :
                ((18.270599*x-44.814880)*x+34.850204)*x-7.859264;
        return Math.clamp(gain,0,1)*1.7;
    }
    // 2960 age and distance programs are independent of the nested
    // speed program. The latter reads the active-time accumulator before
    // increment, including after a lock was lost. See NativeSwarmMcMotion.
    private static double distanceGain(double distance){
        double x=Math.min(1,distance*.08333300054073334);
        if(x<.75)return 0;
        return Math.clamp(((-23.99985504*x+75.99963379)*x-73.49969482)*x+22.49991989,0,1);
    }
    private int activeTicks;
    private double velocityRatio=1;
    private Vec3 anchor;
    private Vec3 guidance(ServerLevel level,Vec3 start){
        var target=lockTarget;
        if(target!=null&&(target.level()!=level||target.isRemoved()||!hostile(target)))lockTarget=target=null;
        double x=0,y=0,z=0;
        if(target!=null){
            x=target.getX()-start.x;
            y=target.getY(.5)-start.y;
            z=target.getZ()-start.z;
        }
        double len=Math.sqrt(x*x+y*y+z*z);
        double strength=distanceGain(NativeSkillMetric.sourceUnits(len))*turnStrength((tickCount-1)*.05)
                *Math.min(1,NativeSolarChildSteering.periodicSeconds(level.getGameTime()*33660L));
        if(target!=null||activeTicks>0){
            double u=Math.min(1,activeTicks/40.0);
            // Original per-step cap is 45 source units/s, or 15 times initial speed.
            velocityRatio+=Math.clamp((1+5*u*u*(3-2*u)-velocityRatio)*strength,-15,15);
            activeTicks++;
        }
        if(strength>0&&len>1e-6){
            var v=missileCourse;
            double dot=Math.clamp((x*v.x+y*v.y+z*v.z)/(len*round.speed),-1,1);
            double angle=Math.acos(dot);
            if(angle>1e-6){
                double limit=2.61799383*strength*.05;
                if(dot<-.999999){
                    // Choose a stable perpendicular for the antiparallel case.
                    Vec3 side=v.cross(Math.abs(v.y)<.9*round.speed?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();
                    missileCourse=v.scale(Math.cos(limit)).add(side.scale(round.speed*Math.sin(limit)));
                }else{
                    double w=angle<=limit?1:Math.sin(limit)/Math.sin(angle);
                    double a=angle<=limit?0:Math.cos(limit)-w*dot;
                    double b=w*round.speed/len;
                    missileCourse=new Vec3(a*v.x+b*x,a*v.y+b*y,a*v.z+b*z);
                }
            }
        }
        Vec3 next=missileCourse.scale(velocityRatio);
        // The launch prediction uses the free-flight curve. After a correction
        // both ends extrapolate the transmitted velocity until drift warrants
        // another update. Never issue a fresh muzzle or an unconditional tick packet.
        double dt=lastCorrection==0?CaptainRound.missileTravel(tickCount):tickCount-lastCorrection+1;
        double dx=start.x+next.x-anchor.x-transmitted.x*dt;
        double dy=start.y+next.y-anchor.y-transmitted.y*dt;
        double dz=start.z+next.z-anchor.z-transmitted.z*dt;
        if(tickCount-lastCorrection>=4&&dx*dx+dy*dy+dz*dz>.0144){
            NetworkHandler.sendToPlayersNear(level,start,new CaptainShotPayload(getId(),-tickCount,round,start,next,false));
            anchor=start;transmitted=next;lastCorrection=tickCount;
        }
        return next;
    }

    private boolean hostile(LivingEntity target){
        var owner=getOwner();
        if(round!=null&&round.ordinal()>=CaptainRound.CABAL_SLUG.ordinal()&&target instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity)return false;
        if(owner instanceof net.minecraft.server.level.ServerPlayer player){
            return target.isAlive()&&!target.isSpectator()&&target!=player&&!player.isAlliedTo(target)
                    &&!target.isAlliedTo(player)&&!player.isPassengerOfSameVehicle(target)
                    &&(!(target instanceof net.minecraft.world.entity.player.Player p)||!p.isCreative()&&player.canHarmPlayer(p));
        }
        return WalkerCombatRules.canDamage(owner,shooter,team,target);
    }
    @Override protected boolean canHitEntity(Entity target){
        return target instanceof LivingEntity living&&target.canBeHitByProjectile()&&hostile(living);
    }

    @Override public void tick(){
        if(!(level() instanceof ServerLevel server)||round==null){discard();return;}
        super.tick();
        Vec3 start=position(),velocity=getDeltaMovement();
        double limit=round.speed+round.gravity*round.ticks;
        if(round==CaptainRound.CABAL_MISSILE){
            velocity=guidance(server,start);
            setDeltaMovement(velocity);
            limit=round.speed*6;
        }
        Vec3 step=velocity.add(0,-round.gravity*.5,0);
        double length=step.length();
        if(!(length>0&&length<=limit+1e-5)){end(server,start,false);return;}
        if(length>remaining)step=step.scale(remaining/length);
        Vec3 next=start.add(step);
        if(!server.hasChunkAt(BlockPos.containing(next))){end(server,start,false);return;}
        var block=server.clip(new ClipContext(start,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        Vec3 stop=block.getType()==HitResult.Type.MISS?next:block.getLocation();
        // The Entity overload returns the surface intersection, not the target's feet.
        var entity=ProjectileUtil.getEntityHitResult(this,start,stop,getBoundingBox().expandTowards(step).inflate(1),
                candidates,start.distanceToSqr(stop)+1e-8);
        HitResult hit=entity==null?block:entity;
        if(hit.getType()!=HitResult.Type.MISS&&!EventHooks.onProjectileImpact(this,hit)){
            Vec3 point=hit.getLocation();
            setPos(point);
            end(server,point,true,round.airborne()?surface(server,hit):0);
            if(round.splash()>0){
                // MC combat balance remains separate from the source flight record.
                Vec3 center=hit instanceof BlockHitResult b?point.relative(b.getDirection(),.03):point;
                final double radius=round.splash();
                double diameter=2d*radius;
                for(var target:server.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,diameter,diameter,diameter))){
                    if(!hostile(target))continue;
                    double distance=round.company()?Math.sqrt(target.getBoundingBox().distanceToSqr(center)):target.getBoundingBox().getCenter().distanceTo(center);
                    if(distance<=radius&&WalkerCombatRules.exposedTo(server,this,center,target))
                        hurtTarget(target,damage*(float)(1-.5*distance/radius));
                }
            }else if(entity!=null&&entity.getEntity() instanceof LivingEntity living&&hostile(living))hurtTarget(living,damage);
            return;
        }
        setPos(next);
        if(round.gravity!=0)setDeltaMovement(velocity.add(0,-round.gravity,0));
        remaining-=length;
        if(remaining<=0||tickCount>=round.ticks)end(server,next,false);
    }

    private void hurtTarget(LivingEntity target,float amount){
        target.hurt(getOwner() instanceof LivingEntity owner?damageSources().mobProjectile(this,owner)
            :damageSources().thrown(this,getOwner()),amount);
    }

    // Map MC's actual contact to a verified row, before the hit changes shields or blocks.
    static int surface(ServerLevel level,HitResult hit){
        if(hit instanceof EntityHitResult target){
            if(target.getEntity() instanceof LivingEntity living){
                if(living.isBlocking()||living.getAbsorptionAmount()>0)return 6;
                return living.getArmorValue()>0?2:1;
            }
            return 8;
        }
        if(!(hit instanceof BlockHitResult block))return 8;
        var state=level.getBlockState(block.getBlockPos());
        var sound=state.getSoundType(level,block.getBlockPos(),null);
        if(sound==net.minecraft.world.level.block.SoundType.METAL||
           sound==net.minecraft.world.level.block.SoundType.CHAIN||
           sound==net.minecraft.world.level.block.SoundType.ANVIL)return 2;
        if(state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL))return 3;
        if(state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE))return 4;
        if(state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE))return 5;
        if(state.is(net.minecraft.world.level.block.Blocks.BARRIER))return 7;
        return 8;
    }

    private void end(ServerLevel level,Vec3 point,boolean hit){end(level,point,hit,0);}
    private void end(ServerLevel level,Vec3 point,boolean hit,int surface){
        var packet=new CaptainShotPayload(getId(),0,round,point,null,hit,surface);
        for(var player:level.players())if(player.distanceToSqr(origin)<64*64||player.distanceToSqr(point)<64*64)
            NetworkHandler.sendToClientPlayer(packet,player);
        discard();
    }
}
