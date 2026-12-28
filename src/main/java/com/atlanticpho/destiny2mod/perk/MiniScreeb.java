package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.ability.MeleeCombat;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

/** Non-persistent ally owned by an impact, never a world spawn. The impact condition
 * comes from 2483028035. Movement and damage units retain the MC tuning. */
public final class MiniScreeb extends Entity {
    private static final double RANGE=12, SPEED=.45, CONTACT=1;
    private static final int LIFE=60;
    private ShotContext shot;
    private ServerPlayer owner;
    private LivingEntity target;
    private long expires;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Long> DETONATION =
            SynchedEntityData.defineId(MiniScreeb.class,net.minecraft.network.syncher.EntityDataSerializers.LONG);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Long> BIRTH =
            SynchedEntityData.defineId(MiniScreeb.class,net.minecraft.network.syncher.EntityDataSerializers.LONG);
    public long birthTick(){return entityData.get(BIRTH);}
    public static final int FUSE_UPDATES=4;
    private int blastUpdates;
    public long detonationTick(){return entityData.get(DETONATION);}
    public boolean armed(){return blastUpdates>0;}

    public MiniScreeb(EntityType<? extends MiniScreeb> type, Level level){super(type,level);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){builder.define(DETONATION,-1L).define(BIRTH,-1L);}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override protected void readAdditionalSaveData(CompoundTag tag){}
    @Override public boolean isAlliedTo(Entity other){
        return owner!=null && (other==owner || owner.isAlliedTo(other) ||
            other instanceof MiniScreeb friend && friend.owner==owner);
    }

    public static void impact(ServerPlayer p,ShotContext shot,HitResult hit){
        if(shot==null || !p.getUUID().equals(shot.shooterId()) || !p.isAlive() ||
            WeaponModEffects.key(shot.weaponSnapshot())!=2483028035L || hit.getType()==HitResult.Type.MISS)return;
        var level=p.serverLevel();
        Vec3 normal=hit instanceof BlockHitResult b ? Vec3.atLowerCornerOf(b.getDirection().getNormal()) : Vec3.ZERO;
        Vec3 base=hit.getLocation().add(normal.scale(.26));
        // MC placement projects the native three-way cone onto the impact plane.
        double axisY=normal.lengthSqr()>0?normal.y:1;
        double radius=2.5*Math.tan(Math.toRadians(8));
        for(int i=0;i<3;i++){
            var friend=new MiniScreeb(ModRegistry.MINI_SCREEB.get(),level);
            friend.owner=p;
            friend.shot=shot;
            friend.entityData.set(BIRTH,level.getGameTime());
            friend.expires=level.getGameTime()+LIFE;
            double angle=Math.toRadians(200+120*i);
            double across=radius*Math.cos(angle),other=radius*Math.sin(angle);
            Vec3 offset=normal.x!=0?base.add(0,-normal.x*other,across):base.add(across,normal.z*other,-axisY*other);
            if(!MeleeCombat.visible(p,base,offset))offset=base;
            friend.setPos(offset.subtract(0,friend.getBbHeight()*.5,0));
            if(!level.noCollision(friend)){
                if(offset==base)continue;
                friend.setPos(base.subtract(0,friend.getBbHeight()*.5,0));
                if(!level.noCollision(friend))continue;
            }
            level.addFreshEntity(friend);
        }
    }

    private boolean reachable(LivingEntity e){
        return e!=null && e.level()==level() && !e.isRemoved() && MeleeCombat.enemy(owner,e)
            && distanceToSqr(e)<=RANGE*RANGE && MeleeCombat.visible(owner,getBoundingBox().getCenter(),e.getBoundingBox().getCenter());
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide)return;
        if(owner==null || !owner.isAlive() || owner.isRemoved() || owner.level()!=level() ||
            owner.isSpectator() || (!armed()&&level().getGameTime()>=expires)){discard();return;}
        // 80E29748 -> 80A7807C. Two countdown updates, activation, completion.
        // Commit at the trigger location, even if the triggering target leaves.
        if(armed()){
            if(--blastUpdates==0){
                var at=getBoundingBox().getCenter();
                // A short-lived entity can disappear between two client frames.
                // Only the committed damage branch owns its independent final pulse.
                com.atlanticpho.destiny2mod.network.ServerTraitEffect.send(owner.serverLevel(),
                    com.atlanticpho.destiny2mod.network.ServerTraitEffect.Phase.SUMMON_BURST,getId(),at,at,8);
                discard();
                var gun=shot.weaponSnapshot();
                PerkBallistics.splashDamage(owner,shot,at,3.5,PerkBallistics.units(gun,65),
                    PerkBallistics.units(gun,32.5f),null,.55f);
            }
            return;
        }
        Vec3 at=getBoundingBox().getCenter();
        boolean contact=false;
        if(!reachable(target)){
            target=null;
            double best=RANGE*RANGE;
            for(var e:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(RANGE))){
                double d=distanceToSqr(e);
                boolean close=e.getBoundingBox().distanceToSqr(at)<=CONTACT*CONTACT;
                if((d<best||close)&&reachable(e)){
                    if(close){contact=true;break;}
                    target=e;best=d;
                }
            }
        }else contact=target.getBoundingBox().distanceToSqr(at)<=CONTACT*CONTACT
            ||!level().getEntitiesOfClass(LivingEntity.class,new AABB(at.x-CONTACT,at.y-CONTACT,at.z-CONTACT,at.x+CONTACT,at.y+CONTACT,at.z+CONTACT),
                e->e!=target&&e.getBoundingBox().distanceToSqr(at)<=CONTACT*CONTACT&&reachable(e)).isEmpty();
        if(contact){
            blastUpdates=FUSE_UPDATES;
            entityData.set(DETONATION,level().getGameTime()+FUSE_UPDATES);
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        Vec3 horizontal=target==null ? Vec3.ZERO :
            target.position().subtract(position()).multiply(1,0,1).normalize().scale(SPEED);
        double dy=onGround()&&horizontalCollision&&target!=null ? .42 : Math.max(-1,getDeltaMovement().y-.08);
        Vec3 step=horizontal.add(0,dy,0);
        if(!level().hasChunkAt(net.minecraft.core.BlockPos.containing(position().add(step)))){discard();return;}
        if(horizontal.horizontalDistanceSqr()>1e-8)
            setYRot((float)Math.toDegrees(Math.atan2(-horizontal.x,horizontal.z)));
        setDeltaMovement(step);
        move(MoverType.SELF,step);
    }
}
