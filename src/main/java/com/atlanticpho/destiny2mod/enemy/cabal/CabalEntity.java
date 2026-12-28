package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.enemy.fallen.*;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static com.atlanticpho.destiny2mod.enemy.cabal.CabalRegistry.Kind.*;

/** One server controller for ranked assemblies. Only changes of action and shield state go on the wire. */
public final class CabalEntity extends Monster implements FallenChampion.Host {
    private static final Vec3 DROP_OFFSET=new Vec3(0,0,1.85);
    private static final EntityDataAccessor<Byte> WARD=SynchedEntityData.defineId(CabalEntity.class,EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Long> ACTION=SynchedEntityData.defineId(CabalEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> DISARMED=SynchedEntityData.defineId(CabalEntity.class,EntityDataSerializers.BOOLEAN);
    public final CabalRegistry.Profile profile;
    private final CabalRegistry.Kind kind;
    public final FallenWard ward=new FallenWard(this,WARD);
    private final FallenElementShield solar;
    private final FallenChampion barrier;
    CabalDuty duty;
    private final CabalTactics tactics;
    private int cooldown,shots,disabled,stun,immunity,leap,delivery;
    private float guard=24;

    CabalEntity(EntityType<? extends Monster> type,Level world,CabalRegistry.Profile p){
        super(type,world);
        profile=p;kind=p.kind();tactics=new CabalTactics(this);
        if(kind==BRACUS_ZAHN)encounter=new ZahnEncounter(this);
        xpReward=kind.hp>=400?40:5+p.rank()*5;
        barrier=kind==BARRIER_COLOSSUS?new FallenChampion(false):null;
        solar=kind==CENTURION?new FallenElementShield(WeaponElement.SOLAR,22+8*p.rank()):null;
        if(kind==HARVESTER||kind==DROP_POD)setNoGravity(true);
        if(kind==DROP_POD){xpReward=0;setPersistenceRequired();return;}
        if(kind.speed>0)goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.7){
            @Override public boolean canUse(){return lock==0&&getTarget()==null&&!hasRestriction()&&super.canUse();}
        });
        targetSelector.addGoal(1,new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
        targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(this,IronGolem.class,true));
        cooldown=6+random.nextInt(13);
        syncWard();
    }
    static AttributeSupplier.Builder attributes(CabalRegistry.Profile p){
        var k=p.kind();
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH,k.hp*switch(p.rank()){case 1->1.5;case 2->2.25;case 3->3.25;default->1;})
                .add(Attributes.FOLLOW_RANGE,Math.max(36,k.range+10)).add(Attributes.MOVEMENT_SPEED,k.speed)
                .add(Attributes.ATTACK_DAMAGE,(k==GLADIATOR?10:5)+p.rank()*2)
                .add(Attributes.KNOCKBACK_RESISTANCE,k.speed==0||k==GOLIATH?1:k.hp>90?.65:.18);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(GUN,(byte)0);b.define(WARD,(byte)0);b.define(ACTION,-1L);b.define(DISARMED,false);
    }
    public float actionAge(float partial){
        long start=entityData.get(ACTION);
        return start<0?-1:level().getGameTime()-(start>>>8)+partial;
    }
    // Event and server clock travel together. Layer IDs are independent of the gun slot.
    private static final EntityDataAccessor<Byte> GUN=SynchedEntityData.defineId(CabalEntity.class,EntityDataSerializers.BYTE);
    private static final String[] ACTIONS={"attack","fire","new_target","flinch","melee","melee_close","melee_alt",
            "melee_leap","ultra_aoe","deploy","field","recover","down","stun_exit","brace","throw_grenade","evade_left",
            "evade_right","jump_up_high_enter","victory_taunt","jump_up_high_exit","drop_pod","new_target1","new_target2","melee_close1","melee1","delivery","pod_land"};
    private static final int ATTACK=0,FIRE=1,ACQUIRE=2,FLINCH=3,MELEE=4,CLOSE=5,ALT=6,POUNCE=7,SLAM=8,
            DEPLOY=9,FIELD=10,RECOVER=11,DOWN=12,RESTORE=13,BRACE=14,THROW=15,LEFT=16,RIGHT=17,JUMP=18,VICTORY=19,LAND=20,POD_EXIT=21,ACQUIRE_2=22,ACQUIRE_3=23,CLOSE_2=24,MELEE_2=25,DELIVERY=26,POD_LAND=27;
    private int lastTarget,guardDelay=34,fieldTicks,flinchDelay,lock,release,sequence,lastFlash=-10;
    private boolean airborne;
    private ZahnEncounter encounter;
    private int actionId(){return (int)(entityData.get(ACTION)&255);}
    public String track(){
        int code=actionId();
        if(code==FIRE)return switch(gun()){case 1->"fire1";case 2->"fire2";default->"fire";};
        return code<ACTIONS.length?ACTIONS[code]:"idle";
    }
    public int gun(){return entityData.get(GUN);}
    private void action(int id){
        if(id==ACQUIRE){
            // Authored cumulative weights are equal halves or thirds in these pools.
            if(kind==GLADIATOR)id=switch(random.nextInt(3)){case 1->ACQUIRE_2;case 2->ACQUIRE_3;default->ACQUIRE;};
            else if((kind==COLOSSUS||kind==BARRIER_COLOSSUS||kind==CENTURION||kind==WAR_BEAST)&&random.nextBoolean())id=ACQUIRE_2;
        }else if(kind==GLADIATOR&&(id==CLOSE||id==MELEE)&&random.nextBoolean())id=id==CLOSE?CLOSE_2:MELEE_2;
        entityData.set(ACTION,(level().getGameTime()<<8)|id);
    }
    private void begin(int id,int hold){
        action(id);lock=hold;getNavigation().stop();
    }
    public boolean deployed(){return kind==PHALANX&&actionId()==FIELD;}
    public int fieldFlash(){return lastFlash+4-tickCount;}
    public PhalanxField field(){return field(0);}
    public PhalanxField field(float partial){
        if(kind!=PHALANX||shieldDown()||!isAlive())return null;
        return switch(actionId()){
            case FIELD -> PhalanxSurfaces.LARGE;
            case FIRE -> {
                int frame=(int)(actionAge(partial)*1.5f);
                yield frame>=0&&frame<PhalanxSurfaces.RECOIL.length?PhalanxSurfaces.RECOIL[frame]:PhalanxSurfaces.SMALL;
            }
            case DEPLOY,RECOVER,RESTORE,DOWN -> null;
            default -> PhalanxSurfaces.SMALL;
        };
    }
    public void blockShot(float amount,LivingEntity attacker,Vec3 contact){
        if(level().isClientSide||field()==null||!(amount>0&&Float.isFinite(amount)))return;
        var local=contact.subtract(position()).yRot(yBodyRot*Mth.DEG_TO_RAD);
        boolean core=Math.abs(local.x-(deployed()?0:.44))<.22&&Math.abs(local.y-1.46)<.23;
        guard-=core?amount*4:amount;
        if(tickCount-lastFlash>=3){level().broadcastEntityEvent(this,(byte)107);lastFlash=tickCount;}
        if(guard<=0){
            disabled=75;fieldTicks=0;release=0;entityData.set(DISARMED,true);begin(DOWN,25);
        }
        if(tactics.hostile(attacker)){setTarget(attacker);if(duty!=null)duty.contact(this,attacker);}
    }
    private boolean shieldStep(LivingEntity target){
        if(disabled>0){
            if(--disabled==0){
                guard=24;entityData.set(DISARMED,false);guardDelay=45;begin(RESTORE,21);
            }
            return true;
        }
        if(actionId()==RESTORE||actionId()==RECOVER){
            if(lock>0)return true;
            entityData.set(ACTION,-1L);
        }
        if(actionId()==DEPLOY){
            if(lock==0){action(FIELD);fieldTicks=90;}
            return true;
        }
        if(deployed()){
            getNavigation().stop();
            if(--fieldTicks<=0||!tactics.hostile(target)||distanceToSqr(target)<9
                    ||!getSensing().hasLineOfSight(target)||getLookAngle().dot(target.position().subtract(position()).normalize())<.35){
                fieldTicks=0;begin(RECOVER,11);guardDelay=85;
            }
            return true;
        }
        if(guardDelay>0)guardDelay--;
        return false;
    }

    public boolean shieldDown(){return entityData.get(DISARMED);}
    @Override public boolean isAlliedTo(Entity other){return other instanceof CabalEntity||super.isAlliedTo(other);}
    @Override public boolean isPushable(){return !deployed()&&kind!=SCORPIUS&&kind!=GOLIATH&&kind!=HARVESTER&&kind!=DROP_POD&&super.isPushable();}
    @Override public FallenWard championWard(){return ward;}
    @Override public void stopChampionAttack(){shots=release=lock=0;cancelRack();cooldown=12;entityData.set(ACTION,-1L);}
    @Override public void syncWard(){
        if(encounter!=null)ward.show(encounter.guarded()?FallenWard.BARRIER:0);
        else if(solar!=null)ward.show(solar.fraction()>0?FallenWard.SOLAR:0,solar.fraction());
        else if(barrier!=null)ward.show(barrier.stunned()?FallenWard.STUN:barrier.guarding()?FallenWard.BARRIER:0);
        else if(kind==UNSTOPPABLE_INCENDIOR)ward.show(stun>0?FallenWard.STUN:0);
    }
    @Override public void handleEntityEvent(byte id){if(id==107){lastFlash=tickCount;return;}if(!ward.event(id))super.handleEntityEvent(id);}
    @Override public void tick(){
        super.tick();
        if(solar!=null)ward.advance(ward.vitality());
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(kind==DROP_POD&&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        if(source.getEntity() instanceof CabalEntity)return false;
        if(encounter!=null&&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
            if(encounter.guarded())return false;
            amount=encounter.limit(amount);
        }
        if(field()!=null&&amount>0&&!level().isClientSide&&!source.is(DamageTypeTags.BYPASSES_SHIELD)
                &&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
            var attacker=source.getEntity() instanceof LivingEntity from?from:null;
            var origin=attacker==null?source.getSourcePosition():attacker.getEyePosition();
            if(origin!=null){
                var center=getBoundingBox().getCenter();
                double hit=field().clip(this,origin,center);
                if(hit>=0){blockShot(amount,attacker,origin.lerp(center,hit));return false;}
            }
        }
        if(barrier!=null&&barrier.guarding())invulnerableTime=0;
        boolean hit=super.hurt(source,amount);
        if(hit&&duty!=null&&!level().isClientSide&&source.getEntity() instanceof LivingEntity foe&&tactics.hostile(foe))
            duty.contact(this,foe);
        if(hit&&isAlive()&&!level().isClientSide&&lock==0&&release==0&&flinchDelay==0&&kind.speed>0
                &&kind!=PHALANX&&kind!=GOLIATH&&kind!=WAR_BEAST&&stun==0&&(barrier==null||!barrier.guarding())){
            flinchDelay=45;
            if(amount>getMaxHealth()*.1&&onGround()&&(kind==CENTURION||kind==LEGIONARY||kind==GLADIATOR||kind==INCENDIOR||kind==BRACUS_ZAHN)){
                boolean left=random.nextBoolean();
                Vec3 step=new Vec3(left?.35:-.35,.14,0).yRot(-yBodyRot*Mth.DEG_TO_RAD);
                if(tactics.safeStep(step.scale(4))){
                    begin(left?LEFT:RIGHT,16);setDeltaMovement(step);
                }
            }else begin(FLINCH,6);
        }
        return hit;
    }
    public float absorb(DamageSource source,float amount){
        if(solar!=null)return FallenElementShield.absorb(this,solar,source,amount);
        if(barrier!=null)return barrier.absorb(this,source,amount);
        if(kind==UNSTOPPABLE_INCENDIOR&&stun==0&&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return amount*.35f;
        return amount;
    }
    public void stagger(){
        if(kind!=UNSTOPPABLE_INCENDIOR||immunity>0||level().isClientSide||!isAlive())return;
        stun=80;immunity=120;stopChampionAttack();getNavigation().stop();syncWard();
    }
    private boolean suspended(){
        if(solar!=null){solar.tick();syncWard();}
        if(barrier!=null){boolean stopped=barrier.tick(this);syncWard();return stopped||barrier.guarding();}
        if(kind==UNSTOPPABLE_INCENDIOR){
            if(immunity>0)immunity--;
            if(immunity==0&&getData(ModAttachmentTypes.ARC_BLIND.get())>0)stagger();
            if(stun>0){if(--stun==0)syncWard();return true;}
        }
        return kind==PHALANX&&shieldStep(getTarget());
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(duty!=null){
            if(duty.until>0&&level().getGameTime()>=duty.until){discard();return;}
            if(duty.descent(this))return;
        }
        if(missileRest>0)missileRest--;
        if(lock>0)lock--;
        if(flinchDelay>0)flinchDelay--;
        if(encounter!=null&&encounter.tick()){getNavigation().stop();return;}
        if(suspended()){cancelRack();getNavigation().stop();return;}
        if(cooldown>0)cooldown--;
        if(leap>0)leap--;
        var target=getTarget();
        if(kind==DROP_POD){dropStep((int)actionAge(0));return;}
        if(kind==HARVESTER){transport(target);return;}
        if(release>0&&--release==0)strike(target);
        if(lock>0){cancelRack();return;}
        if(actionId()==POD_EXIT){
            // Keep the entry dimension through jump_up_high_exit. Do not
            // let a target acquired on the first grounded tick replace it.
            begin(POD_LAND,kind==INCENDIOR?28:16);
            return;
        }
        if(actionId()==POD_LAND)entityData.set(ACTION,-1L);
        if(!tactics.hostile(target)){
            if(target!=null)setTarget(null);
            if(lastTarget!=0)tactics.reset();
            if(lastTarget!=0&&kind.speed>0&&kind!=PHALANX)action(VICTORY);
            cancelRack();lastTarget=0;
            if(duty!=null)duty.idle(this);
            return;
        }
        // Resolve locomotion and awareness before requesting a weapon.
        // One transition per sync step: don't overwrite acquire / land with
        // a simultaneous trigger, or transfer a salvo to a different target.
        boolean changed=lastTarget!=target.getId();
        if(changed){
            cancelRack();tactics.reset();lastTarget=target.getId();
        }
        if(!tactics.observe(target)){cancelRack();return;}
        if(duty!=null)duty.contact(this,target);
        boolean moved=false;
        if(onGround()&&airborne){airborne=false;action(LAND);moved=true;}
        else if(!onGround()&&getDeltaMovement().y>.1&&!airborne){airborne=true;action(JUMP);moved=true;}
        else if(changed&&kind.speed>0&&kind!=PHALANX&&kind!=GOLIATH){action(ACQUIRE);moved=true;}
        else if(changed&&kind==SCORPIUS){action(ATTACK);moved=true;}
        double dx=target.getX()-getX(),dz=target.getZ()-getZ(),d2=distanceToSqr(target);
        float yaw=(float)(Mth.atan2(dz,dx)*Mth.RAD_TO_DEG)-90;
        float facing=Mth.approachDegrees(getYRot(),yaw,kind==GOLIATH?3:18);
        setYRot(facing);setYBodyRot(facing);
        if(kind==GOLIATH){
            setYHeadRot(Mth.approachDegrees(getYHeadRot(),yaw,6));
            setXRot(Mth.clamp((float)(Mth.atan2(getY()+5.24-target.getY(.5),Math.sqrt(dx*dx+dz*dz))*Mth.RAD_TO_DEG),-12,22));
        }else setYHeadRot(facing);
        boolean melee=kind==WAR_BEAST||kind==GLADIATOR;
        boolean close=d2<kind.range*kind.range;
        tactics.position(target,d2);
        if(moved||Math.abs(Mth.wrapDegrees(yaw-facing))>18){cancelRack();return;}
        if((kind==COLOSSUS||kind==BARRIER_COLOSSUS)&&rackStep(target,d2,facing,close))return;
        if(melee&&leap==0&&cooldown==0&&!close&&d2<30&&onGround()){
            var push=new Vec3(dx,0,dz).normalize().scale(.48);
            if(!tactics.safeStep(push.scale(6).add(0,.8,0)))return;
            setDeltaMovement(push.x,.32,push.z);leap=44;begin(POUNCE,25);release=11;cooldown=35;return;
        }
        if(!close||cooldown>0||disabled>0)return;
        engage(target,d2,facing);
    }
    private void strike(LivingEntity victim){
        int code=actionId();
        if(code==SLAM){
            for(var target:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(4),
                    t->t!=this&&canAttack(t)&&!isAlliedTo(t))){
                if(distanceToSqr(target)<=25&&getSensing().hasLineOfSight(target)){
                    doHurtTarget(target);target.knockback(1.1,getX()-target.getX(),getZ()-target.getZ());
                }
            }
        }else if(tactics.hostile(victim)&&victim.getId()==lastTarget&&getSensing().hasLineOfSight(victim)){
            if(code==THROW){
                var port=position().add(new Vec3(.74,getBbHeight()*.84,1).yRot(-getYRot()*Mth.DEG_TO_RAD));
                if(WalkerCombatRules.clearRay(level(),this,getEyePosition(),port))
                    CaptainProjectileEntity.fire(this,port,victim.getBoundingBox().getCenter(),CaptainRound.CABAL_GRENADE,7,(ServerLevel)level());
            }else if(distanceToSqr(victim)<=Math.pow(2.25+getBbWidth()*.6,2))doHurtTarget(victim);
        }
    }
    // 80E13E53: 3518 requires equality of staged_firing and flag
    // 18C64C65 (off on all four controllers); 3523 exits on mismatch.
    // MC uses actual primary fire clip occupancy as its stage signal.
    private boolean primaryFiring(){
        return actionId()==FIRE&&actionAge(0)*1.5f<(gun()==1?17:2);
    }
    private int missileLock,missileRest,missileGap,rack;
    private void cancelRack(){
        if(rack>0)missileRest=44;
        missileLock=rack=missileGap=0;
    }
    private boolean rackStep(LivingEntity target,double d2,float yaw,boolean visible){
        if(missileRest>0)return false;
        if(!visible||!onGround()||d2<36||d2>625){cancelRack();return false;}
        if(rack==0){
            if(missileLock<30)missileLock++;
            if(missileLock<30||primaryFiring())return false;
            rack=2;missileLock=0;
        }else if(primaryFiring()){
            cancelRack();return false;
        }
        if(missileGap>0&&--missileGap>0)return true;
        var muzzle=position().add(new Vec3(rack==2?.74:-.74,2.66,.63).scale(getScale()).yRot(-yaw*Mth.DEG_TO_RAD));
        if(!WalkerCombatRules.clearRay(level(),this,getEyePosition(),muzzle)
                ||!CaptainProjectileEntity.launchMissile(this,muzzle,target,6+profile.rank(),(ServerLevel)level())){
            cancelRack();return false;
        }
        if(--rack==0)missileRest=100;
        else missileGap=7;
        return true;
    }
    private void engage(LivingEntity target,double d2,float facing){
        if(kind==BRACUS_ZAHN){
            if(d2<17){begin(SLAM,44);release=17;cooldown=55;return;}
            if(d2>55&&d2<370&&shots%7==4&&sequence!=shots){
                sequence=shots;begin(THROW,48);release=21;cooldown=55;return;
            }
        }
        if(kind.speed>0&&kind!=GOLIATH&&kind!=PHALANX&&d2<5.8){
            int move=kind==WAR_BEAST?ATTACK:kind==GLADIATOR?(shots++%2==0?CLOSE:ALT):MELEE;
            begin(move,kind==WAR_BEAST?19:22);release=kind==WAR_BEAST?6:10;cooldown=Math.max(kind.delay,lock);
            return;
        }
        if(kind==LEGIONARY&&d2>=36&&d2<=225&&shots%9==6&&sequence!=shots){
            sequence=shots;begin(THROW,48);release=21;cooldown=54;return;
        }
        if(kind==WAR_BEAST||kind==GLADIATOR){
            if(d2<7){begin(kind==WAR_BEAST?ATTACK:MELEE,22);release=9;cooldown=26;}
            return;
        }
        if(kind==PHALANX&&shots>0&&guardDelay==0&&d2>=16&&onGround()){
            begin(DEPLOY,28);return;
        }
        int mode=switch(kind){
            case BRACUS_ZAHN -> d2>400?0:d2>100?1:2;
            case CENTURION -> d2>225?1:0;
            case BARRIER_COLOSSUS,COLOSSUS -> d2>400?1:0;
            default -> 0;
        };
        fire((ServerLevel)level(),target,facing,mode);
    }
    // Firing sockets are the forward extremity of the selected, posed weapon
    // at release. Fixed vehicle ports and MC burst timings are encounter adapters.
    private void fire(ServerLevel server,LivingEntity target,float yaw,int slot){
        var round=switch(kind){
            case LEGIONARY->CaptainRound.CABAL_RIFLE;
            case PHALANX->CaptainRound.CABAL_SLUG;
            case PSION->CaptainRound.CABAL_SNIPER;
            case CENTURION->slot==1?CaptainRound.CABAL_LAUNCHER:CaptainRound.CABAL_HEAVY;
            case GOLIATH->shots%6==0?CaptainRound.GOLIATH_MAIN:shots%6==3?CaptainRound.GOLIATH_MORTAR:CaptainRound.GOLIATH_MG;
            case SCORPIUS->CaptainRound.CABAL_SCORPIUS;
            case COLOSSUS,BARRIER_COLOSSUS->slot==1?CaptainRound.CABAL_RAIL:CaptainRound.CABAL_ROTARY;
            case BRACUS_ZAHN->slot==0?CaptainRound.ZAHN_SNIPER:slot==1?CaptainRound.CABAL_RIFLE:CaptainRound.ZAHN_HEAVY;
            case INCENDIOR,UNSTOPPABLE_INCENDIOR->CaptainRound.CABAL_FLAME;
            default->throw new IllegalStateException(kind.name());
        };
        Vec3 local=switch(round){
            case CABAL_RIFLE->kind==BRACUS_ZAHN?new Vec3(-.685,2.204,1.224):new Vec3(-.602,2,1.642);
            case CABAL_SLUG->new Vec3(-.536,1.854,1.098);
            case CABAL_SNIPER->new Vec3(-.093,1.125,1.797);
            case CABAL_HEAVY->new Vec3(-.602,2.055,1.734);
            case CABAL_LAUNCHER->new Vec3(-.605,1.973,1.976);
            case CABAL_ROTARY->new Vec3(-.761,1.159,1.827);
            case CABAL_RAIL->new Vec3(-.701,1.364,1.502);
            case CABAL_FLAME->new Vec3(-.521,1.413,1.563);
            case ZAHN_SNIPER->new Vec3(-.691,2.178,2.04);
            case ZAHN_HEAVY->new Vec3(-.683,2.26,1.316);
            case CABAL_SCORPIUS->new Vec3(shots%2==0?.3:-.3,1.32,1.12);
            case GOLIATH_MAIN->new Vec3(-2.066,1.02,4.4525).xRot(-getXRot()*Mth.DEG_TO_RAD)
                    .add(0,4.22,.69).yRot((yaw-getYHeadRot())*Mth.DEG_TO_RAD).add(0,0,-1.94);
            case GOLIATH_MORTAR->new Vec3(2,5.16,1.42);
            case GOLIATH_MG->new Vec3(shots%2==0?2.83:-2.83,2.37,4);
            default->throw new IllegalStateException(round.name());
        };
        var muzzle=position().add(local.scale(getScale()).yRot(-yaw*Mth.DEG_TO_RAD));
        cooldown=6;
        var aim=tactics.aim(target,muzzle,round);
        if(!tactics.clear(muzzle,aim,round)){
            if(round==CaptainRound.GOLIATH_MORTAR||round==CaptainRound.GOLIATH_MAIN)shots++;
            else tactics.obstructed();
            return;
        }
        float damage=switch(round){
            case GOLIATH_MAIN->16;case GOLIATH_MORTAR,ZAHN_SNIPER->11;
            case CABAL_SNIPER,CABAL_RAIL,CABAL_MISSILE->6;case CABAL_HEAVY,CABAL_LAUNCHER,ZAHN_HEAVY->7;default->3;
        };
        if(CaptainProjectileEntity.fire(this,muzzle,aim,round,damage+profile.rank(),server)){
            // Commit weapon and action together only on an actual release.
            if(gun()!=slot)entityData.set(GUN,(byte)slot);
            shots++;
            if(kind!=GOLIATH)action(FIRE);
            cooldown=switch(round){
                case CABAL_RIFLE->shots%3==0?24:8;
                case CABAL_LAUNCHER->shots%4==0?42:9;
                case CABAL_RAIL->23;
                case GOLIATH_MG->6;
                case GOLIATH_MAIN,GOLIATH_MORTAR->24;
                case ZAHN_HEAVY->18;
                default->kind.delay+(shots%8==0&&kind.delay<10?21:0);
            };
        }else if(round==CaptainRound.GOLIATH_MORTAR)shots++; // Unreachable arc must not stall the turret.
    }
    void retreat(boolean start){
        stopChampionAttack();begin(start?JUMP:FLINCH,10);
        syncWard();
    }
    public boolean phaseShield(){return kind==BRACUS_ZAHN&&ward.active()==FallenWard.BARRIER;}
    // Track the landing point, so even observers outside the high-altitude
    // tracking range receive frame zero. The shell is visual until impact.
    public float descentOffset(float partial){return CabalDropSequence.height(actionAge(partial));}
    @Override public boolean isPickable(){
        return (kind!=DROP_POD||actionAge(0)>=CabalDropSequence.IMPACT)&&super.isPickable();
    }
    boolean prepareDrop(){
        var box=getBoundingBox();
        double rise=Math.min(CabalDropSequence.height(0),level().getMaxBuildHeight()-box.maxY);
        if(rise<8||!level().hasChunksAt(net.minecraft.core.BlockPos.containing(box.minX,box.minY,box.minZ),
                net.minecraft.core.BlockPos.containing(box.maxX,box.maxY,box.maxZ))
                ||level().getBlockCollisions(this,box.expandTowards(0,rise,0)).iterator().hasNext()
                ||!level().getBlockCollisions(this,box.move(0,-.1,0)).iterator().hasNext()
                ||!level().getEntitiesOfClass(CabalEntity.class,box,e->e!=this&&e.kind==DROP_POD).isEmpty())return false;
        action(DELIVERY);
        delivery=1;
        return true;
    }
    public static boolean callDropPod(ServerLevel server,Vec3 landing,float yaw,LivingEntity target){
        var pod=CabalRegistry.ALL.get("cabal_drop_pod").get().create(server);
        if(pod==null)return false;
        pod.moveTo(landing,yaw,0);
        if(!pod.prepareDrop())return false;
        pod.setTarget(target);
        return server.addFreshEntity(pod);
    }
    @Override public void travel(Vec3 input){
        if(kind!=DROP_POD)super.travel(input);
    }
    void dropStep(int elapsed){
        if(delivery==0){
            if(!prepareDrop())discard();
            return;
        }
        if(elapsed<delivery)return;
        if(delivery<=CabalDropSequence.IMPACT&&elapsed>=CabalDropSequence.IMPACT){
            delivery=elapsed+1;
            if(level().getBlockCollisions(this,getBoundingBox()).iterator().hasNext()
                    ||!level().getBlockCollisions(this,getBoundingBox().move(0,-.1,0)).iterator().hasNext()){
                discard();return;
            }
            setOnGround(true);
            var area=getBoundingBox().inflate(0,.2,0);
            String team=getTeam()==null?"":getTeam().getName();
            for(var victim:level().getEntitiesOfClass(LivingEntity.class,area)){
                if(isAlliedTo(victim)||!WalkerCombatRules.canDamage(this,getUUID(),team,victim)
                        ||!WalkerCombatRules.clearRay(level(),this,getBoundingBox().getCenter(),victim.getBoundingBox().getCenter()))continue;
                victim.hurt(damageSources().mobAttack(this),18);
                victim.knockback(1.2,getX()-victim.getX(),getZ()-victim.getZ());
            }
            level().gameEvent(this,net.minecraft.world.level.gameevent.GameEvent.HIT_GROUND,blockPosition());
            return;
        }
        delivery=elapsed+1;
        if(elapsed<CabalDropSequence.RELEASE)return;
        var target=getTarget();
        discard(); // Retire the shell before checking the real exit volumes.
        for(int slot=0;slot<3;slot++){
            var unit=CabalRegistry.ALL.get(slot==0?"cabal_incendior_base":"cabal_psion_base").get().create(level());
            if(unit==null)continue;
            for(int attempt=0;attempt<6;attempt++){
                var offset=DROP_OFFSET.yRot((slot*120+attempt*60-getYRot())*Mth.DEG_TO_RAD);
                unit.moveTo(position().add(offset),getYRot(),0);
                var box=unit.getBoundingBox();
                if(!level().noCollision(unit,box)||!level().isUnobstructed(unit)
                        ||!level().getBlockCollisions(unit,box.move(0,-.6,0)).iterator().hasNext())continue;
                if(target!=null&&target.isAlive()&&unit.canAttack(target))unit.setTarget(target);
                if(!CabalDelivery.deploy(this,unit,slot,false))continue;
                unit.begin(POD_EXIT,slot==0?7:4); // 10 and 6 source frames at 30 Hz
                addRelief(unit);
                break;
            }
        }
    }
    private void transport(LivingEntity target){
        if(delivery==0){
            if(duty==null&&(onGround()||!level().noCollision(this,getBoundingBox().move(0,-5,0)))){
                setDeltaMovement(0,.25,0);return;
            }
            setDeltaMovement(Vec3.ZERO);
            if(target==null&&duty==null)return;
            action(ATTACK);
        }
        if(delivery>=82){
            setDeltaMovement(0,.33,0);
            if(++delivery>165)discard();
            return;
        }
        if(++delivery%12!=0||delivery<24||delivery>60)return;
        var unit=CabalRegistry.ALL.get(delivery==60?"cabal_phalanx_base":"cabal_legionary_base").get().create(level());
        if(unit==null)return;
        var offset=CabalDelivery.exit(delivery,getYRot());
        unit.moveTo(position().add(offset),getYRot(),0);
        if(level().noCollision(unit,unit.getBoundingBox())&&CabalDelivery.deploy(this,unit,delivery/12-2,true)){
            if(tactics.hostile(target))unit.setTarget(target);
            addRelief(unit);
        }
    }
    private void addRelief(CabalEntity unit){
        if(level().addFreshEntity(unit)&&unit.duty!=null&&com.atlanticpho.destiny2mod.world.quarry.MineSector.isWatch(unit.duty.site))
            CabalDefense.get((ServerLevel)level()).trackRelief(unit);
    }
    @Override public void addAdditionalSaveData(CompoundTag t){
        super.addAdditionalSaveData(t);
        if(duty!=null)t.put("CabalDuty",duty.save());
        if(solar!=null)solar.save(t);
        if(barrier!=null)barrier.save(t);
        if(encounter!=null)encounter.save(t);
        t.putInt("FieldTicks",fieldTicks);t.putInt("GunSlot",gun());
        t.putInt("ShieldDown",disabled);t.putFloat("Guard",guard);t.putInt("Stun",stun);
        t.putInt("Immunity",immunity);t.putInt("Delivery",delivery);
        if(kind==DROP_POD)t.putBoolean("PodClip",true);
        if(actionId()==POD_EXIT||actionId()==POD_LAND){
            t.putBoolean("PodLanding",actionId()==POD_LAND);
            t.putInt("PodHold",lock);
        }
    }
    @Override public void readAdditionalSaveData(CompoundTag t){
        super.readAdditionalSaveData(t);
        if(t.contains("CabalDuty"))CabalDuty.load(t.getCompound("CabalDuty")).assign(this);
        if(solar!=null&&t.contains("ElementPool"))solar.read(t);
        if(barrier!=null)barrier.read(t);
        disabled=Math.clamp(t.getInt("ShieldDown"),0,75);entityData.set(DISARMED,disabled>0);
        if(t.contains("Guard"))guard=Math.clamp(t.getFloat("Guard"),0,24);
        stun=Math.clamp(t.getInt("Stun"),0,80);immunity=Math.clamp(t.getInt("Immunity"),0,120);
        delivery=Math.clamp(t.getInt("Delivery"),0,165);
        if(encounter!=null)encounter.load(t);
        entityData.set(GUN,(byte)Math.clamp(t.getInt("GunSlot"),0,kind==BRACUS_ZAHN?2:kind==CENTURION||kind==COLOSSUS||kind==BARRIER_COLOSSUS?1:0));
        if(kind==PHALANX){
            fieldTicks=Math.clamp(t.getInt("FieldTicks"),0,90);
            if(disabled>0)action(DOWN);
            else if(fieldTicks>0)action(FIELD);
        }
        if((kind==INCENDIOR||kind==PSION)&&t.contains("PodHold")){
            boolean land=t.getBoolean("PodLanding");
            int length=land?(kind==INCENDIOR?28:16):(kind==INCENDIOR?7:4);
            lock=Math.clamp(t.getInt("PodHold"),0,length);
            long start=Math.max(0L,level().getGameTime()-length+lock);
            entityData.set(ACTION,(start<<8)|(land?POD_LAND:POD_EXIT));
        }
        if(kind==DROP_POD&&delivery>0){
            // The former descent counter used 100..107 for an impacted shell.
            if(!t.contains("PodClip"))delivery=delivery>=100?CabalDropSequence.IMPACT+1:0;
            if(delivery>0){
                entityData.set(ACTION,((Math.max(0L,level().getGameTime()-delivery+1))<<8)|DELIVERY);
                setOnGround(delivery>CabalDropSequence.IMPACT);
            }
        }
        if(delivery>0&&kind==HARVESTER)entityData.set(ACTION,(level().getGameTime()-delivery)<<8);
        syncWard();
    }
}