package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.difficulty.EnemyRank;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.Locale;

/** MC combat adapter. Catalog IDs are also the offline mesh keys. */
public final class FallenUnitEntity extends Monster implements FallenChampion.Host {
    public enum Role { EYE, BRIG, TURRET, CARGO, OVERLOAD, BOSS, MELEE, RIFLE }
    public enum Kind {
        SERVITOR(Role.EYE,1.9,2.4,70), EXILE_SERVITOR(Role.EYE,4.9,6.2,380),
        PRIME_SERVITOR(Role.EYE,5,6,540), BARRIER_SERVITOR(Role.EYE,2,2.6,210),
        BRIG(Role.BRIG,3.6,6,320), FACTORY_BRIG(Role.BRIG,9,15,900), EXILE_BRIG(Role.BRIG,9,15,1100),
        ROTARY_TURRET(Role.TURRET,2.4,2.8,110), TRIPOD_TURRET(Role.TURRET,2,1.85,65),
        HAULER(Role.CARGO,3,3.3,140), STANDARD_HAULER(Role.CARGO,3,2.3,120), TREASURE_HAULER(Role.CARGO,3,3.3,180),
        OVERLOAD_CAPTAIN(Role.OVERLOAD,1,2.7,180), OVERLOAD_CAPTAIN_ELITE(Role.OVERLOAD,1,2.7,220),
        OVERLOAD_CAPTAIN_MINIBOSS(Role.OVERLOAD,1,2.7,270), OVERLOAD_CAPTAIN_BOSS(Role.OVERLOAD,1,2.7,340),
        AVAROKK(Role.BOSS,1.6,4,720), SPECIAL3_VANDAL(Role.RIFLE,.85,2.25,55), SPECIAL3_WRETCH(Role.MELEE,.85,2.45,55);
        public final Role role;
        final float width,height,hp;
        private final String key=name().toLowerCase(Locale.ROOT);
        Kind(Role role,double w,double h,int hp){this.role=role;width=(float)w;height=(float)h;this.hp=hp;}
        public String key(){return key;}
        public boolean fixed(){return role==Role.TURRET||role==Role.CARGO;}
        public EntityType<FallenUnitEntity> type(){
            return EntityType.Builder.<FallenUnitEntity>of((t,l)->new FallenUnitEntity(t,l,this),MobCategory.MONSTER)
                    .sized(width,height).clientTrackingRange(16).updateInterval(2).build("fallen_"+key());
        }
        public AttributeSupplier.Builder attributes(){
            return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.FOLLOW_RANGE,48)
                .add(Attributes.MOVEMENT_SPEED,fixed()?0:role==Role.BRIG?.18:.3)
                .add(Attributes.KNOCKBACK_RESISTANCE,fixed()||width>2?1:.25)
                .add(Attributes.ATTACK_DAMAGE,role==Role.BOSS?14:7);
        }
    }
    public final Kind kind;
    private static final EntityDataAccessor<Integer> SHOT=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LINK_A=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LINK_B=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LINK_C=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.INT);
    final EtherLinks links;
    private static final EntityDataAccessor<Long> EVADE=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.LONG);
    private int rockets,armBurst,armWait,rackWait,jetTicks,jetWait,lowerCount;
    private Vec3 mark,drift;
    public int evadeAge(){
        long event=entityData.get(EVADE);
        return event==0?32:(int)(level().getGameTime()-(event>>>1));
    }
    public boolean evadeLeft(){return (entityData.get(EVADE)&1)!=0;}

    // MC movement and fire policy. Source poses are independent from swept horizontal travel.
    private boolean jets(ServerLevel level,LivingEntity target,boolean visible,double d){
        if(jetWait>0)jetWait--;
        if(jetTicks==0&&jetWait==0&&hurtTime>0&&visible&&onGround()&&!exposed()&&d>49&&rockets==0){
            jetWait=20;
            Vec3 axis=target.position().subtract(position());
            Vec3 side=new Vec3(-axis.z,0,axis.x).normalize();
            if(side.lengthSqr()<.5)return false;
            int sign=random.nextBoolean()?1:-1;
            for(int i=0;i<2;i++,sign=-sign){
                var delta=side.scale(sign*Math.min(5,getBbWidth()*1.15));
                var end=position().add(delta);
                var swept=getBoundingBox().expandTowards(delta).inflate(0,getBbHeight()*.12,0);
                swept=swept.setMinY(getY()+.01);
                if(!FallenDeployment.valid(level,end)||!FallenSquads.inside(this,end)
                        ||!level.getWorldBorder().isWithinBounds(swept)||!level.hasChunksAt(net.minecraft.core.BlockPos.containing(swept.minX,swept.minY,swept.minZ),
                                net.minecraft.core.BlockPos.containing(swept.maxX,swept.maxY,swept.maxZ))
                        ||!level.noCollision(this,swept)||!level.getEntities(this,swept,e->e instanceof LivingEntity&&e.isAlive()).isEmpty()
                        ||!level.getBlockState(net.minecraft.core.BlockPos.containing(end.x,end.y-.1,end.z)).blocksMotion())continue;
                getNavigation().stop();
                jetTicks=32;jetWait=115+random.nextInt(25);drift=delta.scale(1./12);
                entityData.set(EVADE,level.getGameTime()<<1|(sign<0?1L:0L));
                armBurst=0;
                break;
            }
        }
        if(jetTicks==0)return false;
        --jetTicks;
        boolean thrust=jetTicks>=11&&jetTicks<23;
        Vec3 move=thrust?drift:Vec3.ZERO;
        setDeltaMovement(move.x,getDeltaMovement().y,move.z);
        return true;
    }
    private void cancelSalvo(){rockets=armBurst=0;mark=null;}
    private CaptainRound brigRound(LivingEntity target,double distance){
        boolean large=kind!=Kind.BRIG;
        var top=large?CaptainRound.LARGE_SHELL:CaptainRound.BRIG_SHELL;
        var arm=large?CaptainRound.LARGE_BURST:CaptainRound.BRIG_BURST;
        var lower=large?CaptainRound.LARGE_BRIG:CaptainRound.BRIG;
        if(exposed()&&hover>0&&hover<=56&&top.inRange(distance)){
            cancelSalvo();
            return top;
        }
        if(large&&!exposed()&&rackWait==0&&armBurst==0&&CaptainRound.LARGE_RACK.inRange(distance)){
            mark=target.position();rockets=3;rackWait=140+random.nextInt(40);
        }
        if(rockets>0)return CaptainRound.LARGE_RACK;
        if(!lower.inRange(distance)){cancelSalvo();return null;}
        // The envelopes overlap. Prefer the arm inside its band. Outside it give
        // the forward pair the opening burst. Re-evaluate at the next burst boundary.
        if(armBurst==0&&armWait==0&&arm.inRange(distance)
                &&(distance>=arm.nearSq&&distance<=arm.farSq||lowerCount>=2))armBurst=3;
        if(armBurst>0)return arm;
        if((lowerCount&1)!=0)return large?CaptainRound.LARGE_RIGHT:CaptainRound.BRIG_RIGHT;
        return lower;
    }
    private int brigDelay(CaptainRound shot){
        if(shot==CaptainRound.LARGE_RACK){
            if(--rockets>0)return 2;
            mark=null;return 16;
        }
        if(armBurst>0){
            if(--armBurst>0)return 5;
            lowerCount=0;armWait=54;return 16;
        }
        if(shot==CaptainRound.BRIG_SHELL||shot==CaptainRound.LARGE_SHELL)return 10;
        lowerCount++;
        return 8;
    }
    private int reload,blink,sequence,lockTarget,lockTicks,hover;
    private static final EntityDataAccessor<Long> SPECIAL=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.LONG);
    private static final int PULSE=1,SHIFT=2,RALLY=3,STAGGER=4;
    private int pulseReady,rallies,lockedEnemy;
    private boolean greaterEye(){return kind==Kind.PRIME_SERVITOR||kind==Kind.EXILE_SERVITOR;}
    private int special(){return (int)(entityData.get(SPECIAL)&7);}
    public String specialTrack(){
        return switch(special()){
            case PULSE -> "pulse";
            case SHIFT -> "blink";
            case RALLY -> "rally";
            case STAGGER -> "stun";
            default -> null;
        };
    }
    public int specialAge(){return (int)(level().getGameTime()-(entityData.get(SPECIAL)>>>3));}
    private void cancelSpecial(){
        if(special()!=0)entityData.set(SPECIAL,0L);
        lockedEnemy=0;
    }
    private void beginSpecial(int code,LivingEntity target){
        entityData.set(SPECIAL,(level().getGameTime()<<3)|code);
        lockedEnemy=target==null?0:target.getId();
        getNavigation().stop();
        if(links!=null&&code==SHIFT)links.clear();
        sequence=0;
        reload=8;
    }
    void interrupted(){
        if(kind.role==Role.OVERLOAD)beginSpecial(STAGGER,null);
    }
    // MC encounter decisions. A hit is scheduled once, with a new range/visibility check at impact.
    private boolean specialCombat(ServerLevel level,LivingEntity target,double distance,boolean visible){
        boolean eye=greaterEye(),boss=kind==Kind.AVAROKK;
        int code=special();
        if(code==STAGGER||code!=0&&lockedEnemy!=target.getId()){
            cancelSpecial();reload=8;
            return true;
        }
        if(code==0){
            boolean disrupted=champion!=null&&champion.disrupted();
            if(disrupted)return false;
            if(boss&&rallies<2&&getHealth()<=getMaxHealth()*(rallies==0?.67f:.34f)){
                beginSpecial(RALLY,target);
            }else if(visible&&tickCount>=pulseReady&&distance<(eye?64:boss?25:10)){
                beginSpecial(PULSE,target);
                pulseReady=tickCount+(eye?145:boss?100:120);
            }else if(!boss&&blink==0&&(!visible||hurtTime>0||distance<(eye?49:36))){
                blink=eye?145:82;
                beginSpecial(SHIFT,target);
            }else return false;
            return true;
        }
        if(eye)setDeltaMovement(Vec3.ZERO);
        int age=specialAge();
        if(code==SHIFT&&age==(eye?8:18)){
            for(int i=0;i<5;i++){
                double angle=random.nextDouble()*Math.PI*2;
                Vec3 next=position().add(Math.cos(angle)*7,eye?0:1,Math.sin(angle)*7);
                if(!FallenDeployment.valid(level,next)||!FallenSquads.inside(this,next))continue;
                var box=getBoundingBox().move(next.subtract(position()));
                if(!level.getWorldBorder().isWithinBounds(box)||!level.hasChunksAt(
                        net.minecraft.core.BlockPos.containing(box.minX,box.minY,box.minZ),
                        net.minecraft.core.BlockPos.containing(box.maxX,box.maxY,box.maxZ))
                        ||!level.noCollision(this,box)||!level.getEntities(this,box,e->e instanceof LivingEntity).isEmpty())continue;
                if(eye){
                    if(level.containsAnyLiquid(box))continue;
                    teleportTo(next.x,next.y,next.z);
                    break;
                }
                if(randomTeleport(next.x,next.y,next.z,true))break;
            }
        }
        if(code==PULSE&&age==23){
            double radius=eye?8:boss?5:3.5;
            for(Player p:level.getEntitiesOfClass(Player.class,getBoundingBox().inflate(radius))){
                if(!canAttack(p)||distanceToSqr(p)>radius*radius||!hasLineOfSight(p))continue;
                if(p.hurt(damageSources().mobAttack(this),eye?9:boss?14:7))p.knockback(eye?1.5:1,getX()-p.getX(),getZ()-p.getZ());
            }
        }
        if(code==RALLY&&age==23){
            rallies++;
            var battle=FallenSquads.encounter(this);
            if(battle!=null){
                FallenEncounters.rally(level,battle,this);
                return true;
            }
            // Two bounded waves, no invulnerability if the room has no valid reinforcement space.
            var guard=FallenRegistry.UNITS.get(Kind.SPECIAL3_VANDAL).get().create(level);
            if(guard!=null){
                Vec3 spot=FallenDeployment.findLanding(level,guard,position().add(4,0,0),12);
                if(spot!=null){guard.setPos(spot);guard.setTarget(target);level.addFreshEntity(guard);}
            }
            var drone=FallenRegistry.SHANKS.get(ShankEntity.Kind.HEAVY).get().create(level);
            if(drone!=null){
                Vec3 spot=position().add(-4,2,0);
                drone.setPos(spot);
                if(FallenDeployment.valid(level,spot)&&level.noCollision(drone,drone.getBoundingBox())){
                    drone.setTarget(target);level.addFreshEntity(drone);
                }
            }
        }
        if(age>=(code==SHIFT?(eye?16:50):47)){cancelSpecial();reload=6;}
        return true;
    }
    private void lift(boolean engaged){
        if(!exposed()||!engaged){
            if(hover>0)setNoGravity(false);
            hover=0;
            return;
        }
        if(hover<=0&&!onGround())return;
        if(hover==0)setNoGravity(true);
        if(++hover<=56){
            getNavigation().stop();
            setDeltaMovement(0,hover<13?.15:0,0);
            resetFallDistance();
        }else{
            setNoGravity(false);
            if(hover>=90)hover=0;
        }
    }
    private void fieryBurst(ServerLevel level){
        double radius=kind.width*.5+2.4;
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,getX(),getY(.1),getZ(),
                28,radius*.45,.25,radius*.45,.035);
        for(var target:level.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(radius),
                e->e!=this&&distanceToSqr(e)<radius*radius&&canAttack(e))){
            if(!getSensing().hasLineOfSight(target))continue;
            if(target.hurt(damageSources().mobAttack(this),12)){
                target.knockback(1.1,getX()-target.getX(),getZ()-target.getZ());
                target.igniteForSeconds(2);
            }
        }
    }
    final FallenChampion champion;
    public int shotAge(){return (int)level().getGameTime()-entityData.get(SHOT);}
    private FallenUnitEntity(EntityType<? extends Monster> type,Level level,Kind kind){
        super(type,level);
        this.kind=kind;
        if(!level.isClientSide&&level.getDifficulty()==net.minecraft.world.Difficulty.HARD)elementShield=newShield();
        links=kind.role==Role.EYE&&!level.isClientSide?new EtherLinks(this):null;
        champion=kind.role==Role.OVERLOAD||kind==Kind.BARRIER_SERVITOR?new FallenChampion(kind.role==Role.OVERLOAD):null;
        if(!level.isClientSide){
            EnemyRank rank=switch(kind){
                case AVAROKK,FACTORY_BRIG,EXILE_BRIG,PRIME_SERVITOR,OVERLOAD_CAPTAIN_BOSS -> EnemyRank.BOSS;
                case BRIG,EXILE_SERVITOR,OVERLOAD_CAPTAIN_MINIBOSS,BARRIER_SERVITOR -> EnemyRank.ULTRA;
                case OVERLOAD_CAPTAIN,OVERLOAD_CAPTAIN_ELITE,SPECIAL3_VANDAL,SPECIAL3_WRETCH,SERVITOR -> EnemyRank.MAJOR;
                default -> EnemyRank.MINOR;
            };
            EnemyAttachmentTypes.setRank(this,rank);
            xpReward=switch(rank){case MINOR->5;case MAJOR->10;case ULTRA->20;case BOSS->40;};
        }
        if(kind.role==Role.EYE)setNoGravity(true);
        if(elementShield!=null)syncWard();
        if(kind.role!=Role.CARGO){
            targetSelector.addGoal(1,new HurtByTargetGoal(this));
            targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
        }
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(SPECIAL,0L);b.define(WARD,(byte)0);b.define(SHOT,-1000);b.define(EVADE,0L);
        b.define(LINK_A,0);b.define(LINK_B,0);b.define(LINK_C,0);
    }
    void link(int slot,int id){entityData.set(slot==0?LINK_A:slot==1?LINK_B:LINK_C,id);}
    @Override public void tick(){
        super.tick();
        if(!level().isClientSide){
            if(isNoAi()||!isAlive()){if(links!=null)links.clear();cancelSpecial();}
            return;
        }
        if(kind==Kind.SERVITOR)ward.advance(ward.vitality());
        if(kind.role==Role.BRIG){
            int age=evadeAge();
            if(age>=6&&age<=22&&isAlive()){
                Vec3 back=getLookAngle().multiply(-1,0,-1).normalize().scale(getBbWidth()*.51);
                double height=getBbHeight()*.52;
                level().addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                        getX()+back.x,getY()+height,getZ()+back.z,back.x*.05,-.22,back.z*.05);
            }
            return;
        }
    }
    public int linkTarget(int slot){
        return entityData.get(slot==0?LINK_A:slot==1?LINK_B:LINK_C);
    }
    public boolean hasLinks(){
        return kind.role==Role.EYE&&(linkTarget(0)!=0||linkTarget(1)!=0||linkTarget(2)!=0);
    }
    @Override public void onRemovedFromLevel(){
        if(!level().isClientSide&&links!=null)links.clear();
        super.onRemovedFromLevel();
    }
    @Override public void die(DamageSource source){
        super.die(source);
        if(!level().isClientSide&&!isAlive()&&links!=null)links.clear();
    }
    @Override public boolean isAlliedTo(Entity e){
        return e instanceof FallenUnitEntity||e instanceof FallenInfantryEntity||e instanceof ShankEntity
            ||e instanceof FallenWalkerEntity||super.isAlliedTo(e);
    }
    @Override public boolean canAttack(LivingEntity e){
        return !isAlliedTo(e)&&FallenSquads.allowed(this,e)&&super.canAttack(e);
    }
    @Override public boolean isPushable(){return !kind.fixed()&&super.isPushable();}
    FallenElementShield elementShield;
    private FallenElementShield newShield(){
        return (kind==Kind.SERVITOR)?new FallenElementShield(
            com.atlanticpho.destiny2mod.component.WeaponElement.VOID,30):null;
    }
    public float shieldFraction(){return elementShield==null?0:elementShield.fraction();}
    private static final EntityDataAccessor<Byte> WARD=SynchedEntityData.defineId(FallenUnitEntity.class,EntityDataSerializers.BYTE);
    public final FallenWard ward=new FallenWard(this,WARD);
    int etherId;
    @Override public FallenWard championWard(){return ward;}
    @Override public void stopChampionAttack(){interrupted();if(links!=null)links.clear();}
    @Override public void syncWard(){
        ward.show(champion!=null&&champion.stunned()?FallenWard.STUN:
                champion!=null&&champion.guarding()?FallenWard.BARRIER:
                shieldFraction()>0?FallenWard.VOID:etherId>0?FallenWard.ETHER:(byte)0,shieldFraction());
    }

    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity()!=null&&isAlliedTo(source.getEntity()))return false;
        if(etherId!=0&&EtherLinks.protectedFrom(this,source))return false;
        if((kind.role==Role.BRIG||kind.role==Role.TURRET)&&source instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource gun
                &&gun.precision()&&!exposed())amount/=Math.max(1,gun.shot().headMultiplier());
        boolean guarding=champion!=null&&champion.guarding();
        if(guarding)invulnerableTime=0;
        boolean hit=super.hurt(source,amount);
        if(guarding)invulnerableTime=0;
        return hit;
    }
    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
        super.addAdditionalSaveData(tag);
        if(elementShield!=null)elementShield.save(tag);
        tag.putBoolean("DifficultyShield",elementShield!=null);
        if(champion!=null)champion.save(tag);
        if(kind==Kind.AVAROKK)tag.putInt("AvarokkRallies",rallies);
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
        super.readAdditionalSaveData(tag);
        if(tag.contains("DifficultyShield"))elementShield=tag.getBoolean("DifficultyShield")?newShield():null;
        if(elementShield!=null&&tag.contains("ElementPool"))elementShield.read(tag);
        syncWard();
        if(champion!=null){champion.read(tag);syncWard();if(champion.stunned())interrupted();}
        if(kind==Kind.AVAROKK)rallies=Math.clamp(tag.getInt("AvarokkRallies"),0,2);
        if(kind.role==Role.BRIG)setNoGravity(false);
    }
    @Override public void handleEntityEvent(byte status){
        if(ward.event(status))return;
        super.handleEntityEvent(status);
    }
    public boolean exposed(){return kind.role==Role.BRIG&&getHealth()<=getMaxHealth()*.25f;}
    public float pivot(){return kind==Kind.TRIPOD_TURRET?1.038f:.45f;}

    private CaptainRound nextRound(){
        return switch(kind){
            case SERVITOR,BARRIER_SERVITOR -> CaptainRound.EYE;
            case EXILE_SERVITOR -> CaptainRound.EXILE_EYE;
            case PRIME_SERVITOR -> sequence%4==3?CaptainRound.PRIME_EYE:CaptainRound.EXILE_EYE;
            case TRIPOD_TURRET -> CaptainRound.TRIPOD;
            case ROTARY_TURRET -> CaptainRound.ROTARY;
            case AVAROKK -> CaptainRound.FORK;
            case SPECIAL3_VANDAL -> CaptainRound.LONG;
            default -> CaptainRound.TUBE;
        };
    }
    private Vec3 muzzle(CaptainRound round){
        var port=CompanySockets.port(kind,round);
        if(port==null)return position().add(0,kind.height*.71,0).add(getLookAngle().scale(kind.width*.48));
        Vec3 point=new Vec3(port.rx(),port.ry(),port.rz());
        if(kind.role==Role.TURRET){
            float h=pivot();
            point=new Vec3(port.x(),port.y()-h,port.z()).xRot(getXRot()*net.minecraft.util.Mth.DEG_TO_RAD)
                    .add(0,h,0).add(port.rx()-port.x(),port.ry()-port.y(),port.rz()-port.z());
        }
        return position().add(new Vec3(-point.x,point.y+port.origin(),-point.z)
                .yRot(-getYRot()*net.minecraft.util.Mth.DEG_TO_RAD).scale(getScale()));
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(elementShield!=null){elementShield.tick();syncWard();}
        if(kind.role==Role.CARGO)return;
        if(reload>0)reload--;
        if(blink>0)blink--;
        boolean stopped=champion!=null&&champion.tick(this);
        if(champion!=null)syncWard();
        if(stopped){
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        var server=(ServerLevel)level();
        var target=FallenSquads.acquire(this);
        if(target==null||!target.isAlive()||!canAttack(target)){
            cancelSpecial();
            if(target!=null)setTarget(null);
            if(links!=null)links.clear();
            if(kind.role==Role.BRIG){lift(false);cancelSalvo();jetTicks=lockTarget=0;}
            lockTarget=lockTicks=0;
            if(!kind.fixed()&&!FallenSquads.idle(this)&&kind.role==Role.EYE)setDeltaMovement(Vec3.ZERO);
            return;
        }
        var role=kind.role;
        lookAt(target,role==Role.TURRET?6:20,15);
        yHeadRot=yBodyRot=getYRot();
        boolean visible=getSensing().hasLineOfSight(target);
        double d=distanceToSqr(target);
        if((greaterEye()||role==Role.BOSS||role==Role.OVERLOAD)&&specialCombat(server,target,d,visible))return;
        if(role==Role.BRIG){
            if(armWait>0)armWait--;
            if(rackWait>0)rackWait--;
            if(lockTarget!=target.getId()||!visible){cancelSalvo();lowerCount=0;lockTarget=target.getId();}
            if(jets(server,target,visible,d))return;
            lift(visible);
        }
        if(role==Role.EYE){
            links.update();
            Vec3 delta=target.position().subtract(position());
            double speed=d<64?-.08:d>400||!visible?.12:0;
            Vec3 step=new Vec3(delta.x,0,delta.z).normalize().scale(speed).add(0,Math.clamp((delta.y+1.5)*.05,-.09,.09),0);
            setDeltaMovement(champion!=null&&champion.guarding()?Vec3.ZERO:horizontalCollision?new Vec3(0,.1,0):step);
        }else if(role==Role.TURRET){
            if(!visible||lockTarget!=target.getId()){
                lockTarget=target.getId();lockTicks=sequence=0;
            }
            if(!visible||++lockTicks<32)return;
        }else if(!kind.fixed()){
            if((hover==0||hover>56)&&(tickCount+getId())%15==0){
                if(!visible||d>(role==Role.MELEE?3:324))getNavigation().moveTo(target,1.05);
                else getNavigation().stop();
            }
        }
        if(reload>0||!visible)return;
        if(!kind.fixed()&&role!=Role.EYE&&d<Math.pow(1.65+kind.width*.5,2)){
            if(role==Role.BRIG){cancelSalvo();fieryBurst(server);reload=40;}
            else{doHurtTarget(target);reload=24;}
        }else{
            if(role==Role.MELEE||getLookAngle().dot(target.getEyePosition().subtract(getEyePosition()).normalize())<.94)return;
            var round=role==Role.BRIG?brigRound(target,d):nextRound();
            if(round==null)return;
            var origin=muzzle(round);
            // Use the same center-mass sight test as infantry and Shanks. Converging
            // impact sprites on the player's camera saturates the whole first-person view.
            Vec3 aim=target.getBoundingBox().getCenter();
            if(round==CaptainRound.LARGE_RACK){
                // 80E12356 -> rocket_fire -> fx: paired at 0, .10 and .20 seconds.
                // Lock the ground mark once. A moving player can leave the footprint.
                Vec3 toward=mark.subtract(origin).multiply(1,0,1).normalize();
                Vec3 across=new Vec3(-toward.z,0,toward.x);
                Vec3 center=mark.add(toward.scale((rockets-2)*1.9)).add(0,-.12,0);
                aim=center.add(across.scale(1.1));
                Vec3 v=round.aim(aim.subtract(origin));
                if(v==Vec3.ZERO||!com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules.clearRay(level(),this,origin,origin.add(v.scale(2)))){
                    cancelSalvo();reload=6;return;
                }
                // Same animated launcher rim. The secondary disperses to the opposite side.
                if(!CaptainProjectileEntity.fire(this,origin,center.subtract(across.scale(1.1)),round,4,server)){
                    cancelSalvo();reload=6;return;
                }
            }else if(!com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules.clearRay(level(),this,origin,aim)){
                if(role==Role.BRIG){armBurst=0;armWait=15;reload=4;}
                return;
            }
            if(!CaptainProjectileEntity.fire(this,origin,aim,round,
                    round==CaptainRound.LARGE_RACK||role==Role.OVERLOAD&&champion.disrupted()?4:role==Role.TURRET?3:round==CaptainRound.BRIG_BURST||round==CaptainRound.LARGE_BURST?4:kind.hp>=300?10:6,server)){
                if(round==CaptainRound.LARGE_RACK){cancelSalvo();reload=6;}
                return;
            }
            sequence++;
            reload=switch(role){
                case TURRET -> sequence%(kind==Kind.ROTARY_TURRET?6:3)==0
                        ?Math.max(10,32-lockTicks/8):kind==Kind.ROTARY_TURRET?5:8;
                case EYE -> kind==Kind.PRIME_SERVITOR?(sequence%4==0?48:13):kind==Kind.EXILE_SERVITOR?30:44;
                case BRIG -> brigDelay(round);
                case OVERLOAD -> champion.disrupted()?30:sequence%3==0?30:12;
                case BOSS -> sequence%3==0?32:10;
                default -> 24;
            };
        }
        entityData.set(SHOT,(int)server.getGameTime());
    }
}