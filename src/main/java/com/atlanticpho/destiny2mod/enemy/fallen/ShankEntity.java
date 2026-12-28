package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.network.CaptainShotPayload;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.enemy.walker.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Flight, engagement distances and damage are MC gameplay policy.
 * Only selector events cross the network. No generated bone animation. */
public final class ShankEntity extends FlyingMob implements Enemy {
    public enum Kind {
        STANDARD("shank",18,14,23,4), TRACER("tracer",24,26,58,9),
        EXPLODER("exploder",16,0,0,16), HEAVY("heavy",95,18,13,6), REPEATER("repeater",30,15,7,3);
        public final String asset;
        final int hp,range,delay,damage;
        Kind(String asset,int hp,int range,int delay,int damage){
            this.asset=asset;this.hp=hp;this.range=range;this.delay=delay;this.damage=damage;
        }
        public String id(){return this==STANDARD?"fallen_shank":"fallen_"+asset+"_shank";}
        public String rig(){return this==HEAVY?"heavy":"shank";}
    }

    private static final EntityDataAccessor<Long> EVENT=SynchedEntityData.defineId(ShankEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> SHOT=SynchedEntityData.defineId(ShankEntity.class,EntityDataSerializers.LONG);
    public final Kind kind;
    private int cooldown,evade,tracked=-1;
    private boolean rightGun, sight;
    private int side, nextProbe, avoidUntil, nextSight, lastSight;
    private int retargetAt, turnAt, nextAlert, searchUntil;
    private net.minecraft.core.BlockPos investigate;
    void investigate(net.minecraft.core.BlockPos point){
        if(tickCount<nextAlert)return;
        investigate=point;
        searchUntil=tickCount+30;
        nextAlert=tickCount+40;
    }
    private double rememberedX,rememberedY,rememberedZ;
    private float lift;
    public CaptainRound round(){
        return switch(kind){
            case STANDARD,REPEATER -> CaptainRound.SHANK;
            case TRACER -> CaptainRound.TRACER;
            case HEAVY -> rightGun?CaptainRound.HEAVY_RIGHT:CaptainRound.HEAVY_LEFT;
            case EXPLODER -> CaptainRound.DETONATION;
        };
    }

    static EntityType<ShankEntity> createType(Kind kind){
        ShankPose.register(kind.rig());
        return EntityType.Builder.<ShankEntity>of((t,l)->new ShankEntity(t,l,kind),MobCategory.MONSTER)
                .sized(kind==Kind.HEAVY?3.5f:1.15f,kind==Kind.HEAVY?2.55f:.86f)
                .clientTrackingRange(12).updateInterval(2).build(kind.id());
    }
    static AttributeSupplier.Builder attributes(Kind kind){
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,kind.hp)
                .add(Attributes.FOLLOW_RANGE,40).add(Attributes.MOVEMENT_SPEED,.25);
    }
    private ShankEntity(EntityType<? extends ShankEntity> type,Level level,Kind kind){
        super(type,level);
        this.kind=kind;
        if(!level.isClientSide&&level.getDifficulty()==net.minecraft.world.Difficulty.HARD){elementShield=newShield();syncWard();}
        setNoGravity(true);
        xpReward=kind==Kind.HEAVY?10:3;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(WARD,(byte)0);b.define(EVENT,0L);b.define(SHOT,-1L);
    }
    public long action(){return entityData.get(EVENT);}
    public long shot(){return entityData.get(SHOT);}
    @Override protected void registerGoals(){

        targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(this,net.minecraft.world.entity.animal.IronGolem.class,true));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public boolean canAttack(LivingEntity target){
        return !isAlliedTo(target)&&FallenSquads.allowed(this,target)&&super.canAttack(target);
    }
    @Override public boolean isAlliedTo(Entity e){
        return e instanceof ShankEntity||e instanceof FallenInfantryEntity||e instanceof FallenWalkerEntity||e instanceof FallenUnitEntity||super.isAlliedTo(e);
    }
    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
        super.addAdditionalSaveData(tag);
        if(elementShield!=null)elementShield.save(tag);
        tag.putBoolean("DifficultyShield",elementShield!=null);
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
        super.readAdditionalSaveData(tag);
        if(tag.contains("DifficultyShield"))elementShield=tag.getBoolean("DifficultyShield")?newShield():null;
        if(elementShield!=null&&tag.contains("ElementPool"))elementShield.read(tag);
        syncWard();
    }
    @Override public void handleEntityEvent(byte status){
        if(!ward.event(status))super.handleEntityEvent(status);
    }
    FallenElementShield elementShield;
    private FallenElementShield newShield(){
        return (kind==Kind.STANDARD||kind==Kind.HEAVY)?new FallenElementShield(
            com.atlanticpho.destiny2mod.component.WeaponElement.SOLAR,kind==Kind.HEAVY?35:10):null;
    }
    public float shieldFraction(){return elementShield==null?0:elementShield.fraction();}
    private static final EntityDataAccessor<Byte> WARD=SynchedEntityData.defineId(ShankEntity.class,EntityDataSerializers.BYTE);
    public final FallenWard ward=new FallenWard(this,WARD);
    int etherId;
    void syncWard(){
        ward.show(shieldFraction()>0?FallenWard.SOLAR:etherId>0?FallenWard.ETHER:(byte)0,shieldFraction());
    }

    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity()!=null&&isAlliedTo(source.getEntity()))return false;
        if(etherId!=0&&EtherLinks.protectedFrom(this,source))return false;
        float shield=shieldFraction();
        if(!super.hurt(source,amount)&&shieldFraction()>=shield)return false;
        if(!level().isClientSide&&isAlive()&&source.getEntity() instanceof LivingEntity attacker
                &&attacker!=getTarget()&&canAttack(attacker)){
            var current=getTarget();
            // A second attacker must not continually restart the acquisition delay.
            // Keep a live firing solution unless the new threat is materially closer.
            if(current==null||!current.isAlive()||!canAttack(current)
                    ||tickCount>=retargetAt&&(!sight||distanceToSqr(attacker)<.64*distanceToSqr(current))
                    &&getSensing().hasLineOfSight(attacker)){
                setTarget(attacker);
            }
        }
        if(!level().isClientSide&&tickCount>=nextAlert&&source.getEntity() instanceof LivingEntity attacker&&canAttack(attacker)){
            nextAlert=tickCount+40;
            FallenInfantryEntity.alertNearby(this);
        }
        if(!level().isClientSide&&isAlive()&&evade==0&&kind!=Kind.EXPLODER){
            evade=36;
            entityData.set(EVENT,(level().getGameTime()<<2)|(getRandom().nextBoolean()?2L:3L));
        }
        return true;
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide&&(kind==Kind.STANDARD||kind==Kind.HEAVY))ward.advance(ward.vitality());
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(elementShield!=null){elementShield.tick();syncWard();}
        if(cooldown>0)cooldown--;
        if(evade>0)evade--;
        var target=FallenSquads.acquire(this);
        if(target==null||!target.isAlive()||!canAttack(target)){
            if(target!=null)setTarget(null);
            tracked=-1;
            if(investigate!=null&&tickCount<searchUntil){
                double x=investigate.getX()+.5-getX(),z=investigate.getZ()+.5-getZ();
                double len=Math.sqrt(x*x+z*z);
                if(len>2){
                    float yaw=(float)Math.toDegrees(Math.atan2(-x,z));
                    setYRot(yaw);yBodyRot=yHeadRot=yaw;
                    double dy=horizontalCollision?.15:Mth.clamp((investigate.getY()+1.5-getY())*.09,-.1,.12);
                    setDeltaMovement(x*.15/len,dy,z*.15/len);
                    return;
                }
            }
            investigate=null;
            if(FallenSquads.idle(this))return;
            setDeltaMovement(getDeltaMovement().scale(.72));
            return;
        }
        investigate=null;
        int now=tickCount,lane=Math.floorMod(getId(),7);
        boolean bomb=kind==Kind.EXPLODER,heavy=kind==Kind.HEAVY;
        boolean acquire=tracked!=target.getId();
        if(acquire){
            boolean entering=tracked==-1;
            tracked=target.getId();
            retargetAt=now+14+lane;
            turnAt=now;lift=0;
            side=(getId()&1)==0?1:-1;
            if(entering){
                cooldown=Math.max(cooldown,12+(bomb?0:lane));
                entityData.set(EVENT,(level().getGameTime()<<2)|1);
            }else cooldown=Math.max(cooldown,2);
            nextSight=avoidUntil=0;nextProbe=now+lane;
            lastSight=now;
        }
        var center=getBoundingBox().getCenter();
        var contact=target.getBoundingBox().getCenter();
        double range=bomb?2:kind.range+5;
        boolean ready=cooldown==0&&center.distanceToSqr(contact)<=range*range;
        if(now>=nextSight||ready&&sight){
            sight=getSensing().hasLineOfSight(target);nextSight=now+4;
            if(sight)lastSight=now;
            if(sight||acquire){
                rememberedX=contact.x;rememberedY=contact.y;rememberedZ=contact.z;
            }
        }
        if(!sight&&now-lastSight>60){
            setTarget(null);tracked=-1;setDeltaMovement(getDeltaMovement().scale(.6));return;
        }
        double dx=rememberedX-center.x,dz=rememberedZ-center.z;
        double horizontal=Math.max(.001,Math.sqrt(dx*dx+dz*dz));
        double x=dx/horizontal,z=dz/horizontal;
        float yaw=(float)Math.toDegrees(Math.atan2(-x,z));
        setYRot(yaw);yBodyRot=yHeadRot=yaw;
        double distance=bomb||!sight?0:kind.range+(lane-3)*.48;
        double move=Mth.clamp((horizontal-distance)*.065,bomb?0:-.14,bomb?.30:heavy?.12:.21);
        double strafe=evade>28?((action()&3)==2?.19:-.19):0;
        if(!bomb&&strafe==0&&horizontal>4&&kind!=Kind.TRACER)
            strafe=side*(heavy?.028:kind==Kind.REPEATER?.095:.066)*Mth.sin((now+lane*19)*.045f);
        double altitude=bomb?0:(heavy?3:kind==Kind.TRACER?3.7:1.9)+(lane-3)*.26;
        double vertical=Mth.clamp((rememberedY-center.y+altitude)*.13,-.20,.20);
        // Probe only the projected hull along the chosen route, staggered across the group.
        // Collision recovery uses local blocks, never searches all nearby entities.
        if(now>=nextProbe){
            nextProbe=now+6+lane%3;
            double reach=move*5;
            if(horizontalCollision||!sight||Math.abs(reach)>.2&&
                    level().getBlockCollisions(this,getBoundingBox().move(x*reach,vertical*4,z*reach)).iterator().hasNext()){
                // A continuously renewed avoidance window cannot also be the
                // turn timer. Check the lateral hull at corners and along walls.
                var box=getBoundingBox();
                if(now>=turnAt&&(horizontalCollision||!sight)){
                    double left=-z*side*.9,forward=x*side*.9;
                    if(level().getBlockCollisions(this,box.move(left,0,forward)).iterator().hasNext()
                            &&!level().getBlockCollisions(this,box.move(-left,0,-forward)).iterator().hasNext())
                        side=-side;
                    turnAt=now+10;
                }
                avoidUntil=now+10;
                if(!level().getBlockCollisions(this,box.move(0,.75,0)).iterator().hasNext())lift=.18f;
                else if(!level().getBlockCollisions(this,box.move(0,-.6,0)).iterator().hasNext())lift=-.13f;
                else lift=0;
            }
        }
        if(now<avoidUntil){
            strafe=side*(heavy?.13:.19);
            vertical=lift;move*=.45;
        }
        var prev=getDeltaMovement();
        setDeltaMovement(Mth.lerp(.38,prev.x,x*move-z*strafe),Mth.lerp(.38,prev.y,vertical),
                         Mth.lerp(.38,prev.z,z*move+x*strafe));
        if(!ready||!sight)return;
        if(bomb){
            if(WalkerCombatRules.clearRay(level(),this,center,contact))detonate((ServerLevel)level(),center);
            return;
        }
        var round=round();
        Vec3 origin=ShankPose.release(this,round);
        if(!WalkerCombatRules.clearRay(level(),this,center,origin)||!WalkerCombatRules.clearRay(level(),this,origin,contact)){
            // One blocked pod must not silence both sides.
            if(heavy)rightGun=!rightGun;
            cooldown=3;avoidUntil=now+7;
            if(lift==0)nextProbe=now+1;
            return;
        }
        if(CaptainProjectileEntity.fire(this,origin,contact,round,kind.damage,(ServerLevel)level())){
            if(heavy)rightGun=!rightGun;
            cooldown=kind.delay;
            entityData.set(SHOT,level().getGameTime());
        }
    }
    private void detonate(ServerLevel level,Vec3 center){
        NetworkHandler.sendToPlayersNear(level,center,new CaptainShotPayload(getId(),0,
                CaptainRound.DETONATION,center,null,true));
        level.playSound(null,blockPosition(),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.HOSTILE,1,1);
        for(var target:level.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(4))){
            if(!WalkerCombatRules.canDamage(this,getUUID(),"",target))continue;
            double distance=target.getBoundingBox().getCenter().distanceTo(center);
            if(distance<4&&WalkerCombatRules.exposedTo(level,this,center,target))
                target.hurt(damageSources().mobAttack(this),kind.damage*(1f-(float)distance/4));
        }
        discard();
    }
}