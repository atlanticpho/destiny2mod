package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import java.util.UUID;

/** Server-authoritative species/weapon combat and delivery. Native pose data is shared with rendering. */
public final class FallenInfantryEntity extends Monster {
    static EntityType<FallenInfantryEntity> createType(String species){
        FallenAssets.registerSpecies(species);
        float height=species.equals("captain")?3.6F:species.equals("dreg")?2.0F:2.5F;
        return EntityType.Builder.<FallenInfantryEntity>of(FallenInfantryEntity::new,MobCategory.MONSTER)
            .sized(species.equals("captain")?1.05F:.7F,height).clientTrackingRange(12).updateInterval(2).build("fallen_"+species);
    }
    private static final EntityDataAccessor<String> VARIANT=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> CLIP=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Long> CLIP_START=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<String> PREVIOUS_CLIP=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Long> PREVIOUS_START=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DELIVERY=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SHIELD=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> FIRE_YAW=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> CLOAK=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.BOOLEAN);
    // One edge per successful blink. The tracker sends its move before the dirty data.
    private static final EntityDataAccessor<Boolean> BLINK_EDGE=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.BOOLEAN);
    private final CaptainCombat captain;
    private String speciesKey;
    private AABB cullingSource, cullingBox;
    private UUID carrier;
    private int cooldown,attackTicks,attackDuration,hitTick,unhurtTicks,transitTicks,burst;
    private boolean muzzleBlocked;
    private int sidestepUntil;
    private int engaged=-1, nextPath, nextSight, withdrawUntil, pathMode, lastSeen, approachSide;
    private double knownX,knownY,knownZ;
    private boolean sight;
    private float attackYaw;
    private float landingYaw;
    private double landingAppliedSeconds;
    private boolean attackHit;
    private boolean shotReleased;
    private int flinchCooldown, nextAlert;
    private BlockPos investigate;
    private int investigateAt;
    private final FallenPoseMixer poseMixer=new FallenPoseMixer();
    private double cachedPoseClock=Double.NaN;
    private float[][] cachedPose;
    // Minecraft activity policy: 0 locomotion, 1 melee, 2 fire, 3 flinch.
    // These inputs select source clips; they do not author limb animation.
    public FallenInfantryEntity(EntityType<? extends FallenInfantryEntity> type,Level level) {
        super(type,level);xpReward=12;
        captain=!level.isClientSide&&species().equals("captain")?new CaptainCombat():null;
    }
    public static AttributeSupplier.Builder attributes() {return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.FOLLOW_RANGE,40).add(Attributes.KNOCKBACK_RESISTANCE,.2);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {super.defineSynchedData(b);b.define(WARD,(byte)0);b.define(VARIANT,"");b.define(CLIP,"");b.define(CLIP_START,0L);b.define(PREVIOUS_CLIP,"");b.define(PREVIOUS_START,0L);b.define(ACTION,0);b.define(DELIVERY,0);b.define(SHIELD,0F);b.define(CLOAK,false);b.define(FIRE_YAW,0F);b.define(BLINK_EDGE,false);}
    public String species() {
        if(speciesKey==null){
            var path=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
            speciesKey=path.startsWith("fallen_")?path.substring(7):"dreg";
        }
        return speciesKey;
    }
    public FallenVariant variant() {
        var actual=FallenVariant.ALL.get(entityData.get(VARIANT));
        return actual!=null?actual:FallenVariant.defaultFor(species());
    }
    public void setVariant(FallenVariant v) {
        if(v==null||!v.species().equals(species()))throw new IllegalArgumentException("Variant does not match entity species");
        if(captain!=null)captain.reset();
        investigate=null;engaged=-1;cooldown=burst=flinchCooldown=unhurtTicks=0;
        poseMixer.reset();cachedPoseClock=Double.NaN;
        entityData.set(VARIANT,v.id());float hp=switch(species()){case "captain"->100;case "dreg"->28;case "wretch"->36;default->44;};
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(species().equals("marauder")?.32:.27);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(v.damage());setHealth(hp);entityData.set(SHIELD,species().equals("captain")?40F:0F);clearAction();setClip(FallenAssets.variant(v).idle(),true);entityData.set(PREVIOUS_CLIP,"");
    }
    public int deliveryPhase() {return entityData.get(DELIVERY);}
    @Override public void handleEntityEvent(byte event){
        if(ward.event(event))return;
        super.handleEntityEvent(event);
    }
    public float shield() {return entityData.get(SHIELD);}
    public boolean cloaked() {return entityData.get(CLOAK);}
    public boolean combatReady() {return isAlive()&&deliveryPhase()==0;}
    @Override public boolean isControlledByLocalInstance() {
        // Vanilla Mob.NoAI also disables LivingEntity.travel. Cargo must keep
        // server-side gravity/collision while goals and combat remain stopped.
        return !level().isClientSide&&(deliveryPhase()==2||deliveryPhase()==4)||super.isControlledByLocalInstance();
    }
    @Override public void travel(Vec3 input) {
        super.travel(deliveryPhase()==2||deliveryPhase()==4?Vec3.ZERO:input);
    }
    public String poseClip() {String s=entityData.get(CLIP);return s.isEmpty()?FallenAssets.variant(variant()).idle():s;}
    public double poseSeconds(float partial) {
        if(deliveryPhase()==3)return 0; // Attached cargo uses the measured mount pose.
        double t=Math.max(0,(level().getGameTime()-entityData.get(CLIP_START)+partial)/20.0);
        return FallenAssets.clip(variant(),poseClip()).playbackSeconds(t);
    }
    public int combatAction() {return entityData.get(ACTION);}
    private double actionElapsed() {return Math.max(0,(level().getGameTime()-entityData.get(CLIP_START))/20.0);}
    private void clearAction() {attackTicks=0;shotReleased=true;entityData.set(ACTION,0);}
    private void haltForAction() {
        getNavigation().stop();
        {
            // MoveControl ticks after customServerAiStep. Discard a pending path or strafe order too.
            getMoveControl().setWantedPosition(getX(),getY(),getZ(),0);
            setXxa(0);setZza(0);
        }
        setDeltaMovement(0,getDeltaMovement().y,0);
    }
    private void setClip(String name,boolean restart) {
        if(name==null||name.isEmpty())throw new IllegalArgumentException("A playable source clip is required");
        if(restart||!name.equals(entityData.get(CLIP))){
            if(!entityData.get(CLIP).isEmpty())poseFrame(0);
            entityData.set(PREVIOUS_CLIP,entityData.get(CLIP));entityData.set(PREVIOUS_START,entityData.get(CLIP_START));
            entityData.set(CLIP,name);entityData.set(CLIP_START,level().getGameTime());
            cachedPoseClock=Double.NaN;
        }
    }
    private float[][] poseFrame(float partial) {
        double clock=level().getGameTime()+partial;
        if(cachedPoseClock==clock)return cachedPose;
        var selected=variant();
        var bank=FallenAssets.bank(selected.species());var clip=FallenAssets.clip(selected,poseClip());
        double seconds=poseSeconds(partial);
        cachedPose=poseMixer.sampleCaptain(poseClip(),entityData.get(CLIP_START),clock,clip,seconds,
                bank.names().length,combatAction()==0?6:4,deliveryPhase()!=0);
        cachedPoseClock=clock;return cachedPose;
    }
    public float[] poseBone(int bone,float partial) {return poseFrame(partial)[bone];}
    // Client-side data changes can arrive after the tracking notification.
    private static long clientOutfitRevision;
    public static long clientOutfitRevision(){return clientOutfitRevision;}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if(key==VARIANT&&level().isClientSide)clientOutfitRevision++;
        super.onSyncedDataUpdated(key);
        if (key == BLINK_EDGE && level().isClientSide && lerpSteps > 0) {
            // Consume the actual network destination, without predicting or changing the codec base.
            setPos(lerpTargetX(),lerpTargetY(),lerpTargetZ());
            setYRot(lerpTargetYRot());
            setXRot(lerpTargetXRot());
            lerpSteps=0;
            setOldPosAndRot();
            yBodyRotO=yBodyRot=getYRot();
        }
        if(key==CLIP||key==CLIP_START||key==DELIVERY||key==VARIANT)cachedPoseClock=Double.NaN;
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(6,new WaterAvoidingRandomStrollGoal(this,.7){@Override public boolean canUse(){return !FallenSquads.managed(mob)&&super.canUse();}});goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,12));goalSelector.addGoal(8,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
        targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(this,IronGolem.class,true));
    }
    @Override public boolean canAttack(LivingEntity target) {return combatReady()&&!isAlliedTo(target)&&FallenSquads.allowed(this,target)&&super.canAttack(target);}
    @Override public boolean isAlliedTo(Entity other) {return other instanceof FallenInfantryEntity||other instanceof ShankEntity||other instanceof FallenWalkerEntity||other instanceof FallenUnitEntity||super.isAlliedTo(other);}
    public boolean beginDelivery(UUID owner,int phase) {
        if(level().isClientSide||deliveryPhase()!=0||owner==null||(phase!=1&&phase!=3))return false;
        if(captain!=null){captain.reset();burst=0;}
        investigate=null;engaged=-1;carrier=owner;transitTicks=0;clearAction();setClip(FallenAssets.variant(variant()).idle(),true);entityData.set(DELIVERY,phase);setNoAi(true);setNoGravity(true);setTarget(null);getNavigation().stop();entityData.set(CLOAK,false);return true;
    }
    public boolean insideSkiff(float partial){
        if(deliveryPhase()!=1)return false;
        var clip=FallenAssets.clip(variant(),poseClip());
        return (level().getGameTime()-entityData.get(CLIP_START)+partial)*1.5<clip.egressFrame();
    }
    @Override public boolean canBeHitByProjectile(){return !insideSkiff(0)&&super.canBeHitByProjectile();}
    @Override public boolean isPickable(){return !insideSkiff(0)&&super.isPickable();}
    /** Same authored root and facing as skiffPose, evaluated without entering flight. */
    public Vec3 previewExit(Vec3 socket,float yaw,int availableTicks){
        String name=FallenAssets.choose(variant(),"skiff_exit",0,"");
        if(name.isEmpty())return socket;
        var clip=FallenAssets.clip(variant(),name);
        float[] root=clip.root(Math.min(availableTicks,Math.ceil(clip.length()*20))/20d);
        return socket.add(new Vec3(root[0],root[1],root[2]).yRot(-yaw*net.minecraft.util.Mth.DEG_TO_RAD));
    }
    public void skiffPose(Vec3 socket,float yaw,int ticks){
        if(deliveryPhase()!=1)return;
        String name=FallenAssets.choose(variant(),"skiff_exit",0,"");
        if(name.isEmpty()){setPos(socket);return;}
        if(!poseClip().equals(name))setClip(name,true);
        long start=level().getGameTime()-ticks;
        // Hold frame zero while travelling. Rebase once at the actual start, including after chunk reload.
        if(Math.abs(entityData.get(CLIP_START)-start)>1)entityData.set(CLIP_START,start);
        var clip=FallenAssets.clip(variant(),name);
        float[] root=clip.root(Math.max(0,ticks)/20d);
        setPos(socket.add(new Vec3(root[0],root[1],root[2]).yRot(-yaw*net.minecraft.util.Mth.DEG_TO_RAD)));
        setDeltaMovement(Vec3.ZERO);
        setYRot(yaw+root[3]);yBodyRot=yHeadRot=getYRot();
        if(ticks>=Math.ceil(clip.length()*20))releaseDelivery();
    }
    public void releaseDelivery() {if(deliveryPhase()!=1&&deliveryPhase()!=3)return;setOnGround(false);entityData.set(DELIVERY,2);carrier=null;transitTicks=0;setNoGravity(false);setNoAi(true);fallDistance=0;setClip(FallenAssets.choose(variant(),"airborne",random.nextDouble(),FallenAssets.variant(variant()).idle()),true);}
    public void finishGroundDelivery() {entityData.set(DELIVERY,0);carrier=null;setNoGravity(false);setNoAi(false);transitTicks=0;setClip(FallenAssets.variant(variant()).idle(),true);}
    private void beginLanding() {
        String clip=FallenAssets.choose(variant(),"airborne_land_high",random.nextDouble(),"");
        // Water and variants with undecoded source landings retain the existing
        // immediate release. A reference pose is never presented as an action.
        if(isInWater()||clip.isEmpty()){finishGroundDelivery();return;}
        entityData.set(DELIVERY,4);carrier=null;transitTicks=0;landingYaw=getYRot();landingAppliedSeconds=0;
        setDeltaMovement(0,getDeltaMovement().y,0);setClip(clip,true);
    }
    private void tickLanding() {
        var clip=FallenAssets.clip(variant(),poseClip());
        double elapsed=Math.max(0,(level().getGameTime()-entityData.get(CLIP_START))/20.0);
        double toSeconds=Math.min(elapsed,clip.length());
        float[] from=clip.root(landingAppliedSeconds),to=clip.root(toSeconds);
        Vec3 delta=new Vec3(to[0]-from[0],to[1]-from[1],to[2]-from[2]).yRot((float)-Math.toRadians(landingYaw));
        setDeltaMovement(0,getDeltaMovement().y,0);
        if(delta.lengthSqr()<4)move(MoverType.SELF,delta);
        landingAppliedSeconds=toSeconds;setYRot(landingYaw+to[3]);yBodyRot=getYRot();
        if(elapsed>clip.length())finishGroundDelivery();
    }
    @Override public void tick() {
        super.tick();
        if(combatAction()==2)yBodyRotO=yBodyRot=entityData.get(FIRE_YAW);
        if(level().isClientSide){
            if(shield()>0||ward.showing())ward.advance(shield()/40);
            return;
        }
        if(entityData.get(VARIANT).isEmpty())setVariant(FallenVariant.defaultFor(species()));
        if(deliveryPhase()!=0) {
            entityData.set(CLOAK,false);fallDistance=0;setTarget(null);getNavigation().stop();transitTicks++;
            if(deliveryPhase()==2&&(onGround()||isInWater()))beginLanding();
            else if(deliveryPhase()==4)tickLanding();
            else if(deliveryPhase()==1&&level() instanceof ServerLevel s&&carrier!=null&&s.getEntity(carrier) instanceof com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity ship&&ship.hasReleasedCargo())releaseDelivery();
            else if((deliveryPhase()==1||deliveryPhase()==3)&&transitTicks>100&&level() instanceof ServerLevel s&&(carrier==null||s.getEntity(carrier)==null))releaseDelivery();
        }
        if(species().equals("captain")&&combatReady()&&++unhurtTicks>120&&shield()<40)entityData.set(SHIELD,Math.min(40,shield()+.25F));
    }
    public void leavePike(){
        if(!isAlive())return;
        clearAction();cooldown=12;engaged=-1;
        setClip(FallenAssets.variant(variant()).idle(),true);
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();if(!combatReady())return;
        if(getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.PikeEntity bike){
            if(combatAction()!=0)clearAction();
            getNavigation().stop();
            entityData.set(CLOAK,false);
            setClip(bike.heavy?"mc.heavy_pike":"mc.pike",false);
            yBodyRot=yHeadRot=bike.getYRot();setYRot(yBodyRot);
            bike.pilot(this,FallenSquads.acquire(this));
            return;
        }
        if(cooldown>0)cooldown--;
        if(flinchCooldown>0)flinchCooldown--;
        var v=variant();var target=FallenSquads.acquire(this);
        if(attackTicks>0){haltForAction();tickMelee(target);return;}
        if(combatAction()==2||combatAction()==3){tickImpulse(target);return;}
        if(target==null||!target.isAlive()||!canAttack(target)){
            if(captain!=null){captain.lostTarget(this);burst=0;}
            if(engaged!=-1){engaged=-1;burst=0;getNavigation().stop();}
            if(target!=null)setTarget(null);
            if(investigate!=null&&tickCount>=investigateAt){
                getNavigation().moveTo(investigate.getX()+.5,investigate.getY(),investigate.getZ()+.5,1);
                investigate=null;
            }else if(investigate==null)FallenSquads.idle(this);
            entityData.set(CLOAK,false);updateLocomotionPose();return;
        }
        investigate=null;
        getLookControl().setLookAt(target,25,25);
        float yaw=(float)(Math.atan2(target.getZ()-getZ(),target.getX()-getX())*180/Math.PI)-90;
        setYRot(yaw);yBodyRot=yaw;
        if(captain!=null){
            if(!captain.sameTarget(target))burst=0;
            switch(captain.decide(this,v,target,cooldown)){
                case CLOSE -> startMelee("melee");
                case FAR -> startMelee("melee_far");
                case FIRE -> startFire();
                case HOLD -> { haltForAction(); updateLocomotionPose(); }
                case BLINK -> {
                    haltForAction();
                    entityData.set(BLINK_EDGE,!entityData.get(BLINK_EDGE));
                    burst=0;
                    updateLocomotionPose();
                }
                case MOVE -> updateLocomotionPose();
            }
            return;
        }
        // MC tactical decisions. New paths are issued at state changes and staggered
        // intervals. A hold or recovery never cancels a retreat on its next tick.
        int now=tickCount;
        boolean melee=v.melee(),stealth=species().equals("marauder");
        int lane=Math.floorMod(getId(),5);
        if(engaged!=target.getId()){
            engaged=target.getId();
            getNavigation().stop();
            burst=pathMode=nextPath=nextSight=withdrawUntil=sidestepUntil=0;
            muzzleBlocked=false;
            approachSide=(getId()&1)==0?1:-1;
            lastSeen=now;
            knownX=target.getX();knownY=target.getY();knownZ=target.getZ();
            if(!melee)cooldown=Math.max(cooldown,3+lane);
        }
        double d2=distanceToSqr(target);
        boolean ready=cooldown==0&&d2<=v.range()*v.range();
        if(now>=nextSight||ready&&sight){
            sight=getSensing().hasLineOfSight(target);
            nextSight=now+3;
            if(sight){
                knownX=target.getX();knownY=target.getY();knownZ=target.getZ();lastSeen=now;
            }
        }
        if(!sight&&now-lastSeen>60){
            entityData.set(CLOAK,false);setTarget(null);engaged=-1;getNavigation().stop();updateLocomotionPose();return;
        }
        if(stealth)unhurtTicks++;
        entityData.set(CLOAK,stealth&&d2>16&&cooldown<10&&unhurtTicks>30);
        boolean wounded=species().equals("dreg")&&getHealth()<getMaxHealth()*.4f;
        boolean precision=v.family().equals("scope_rifle");
        double preferred=precision?17:v.heavy()?13:stealth?6:8;
        if(!melee&&sight&&now>=withdrawUntil&&d2<preferred*preferred*(wounded?.91:.30)&&pathMode!=2)
            withdrawUntil=now+(wounded?22:12);
        boolean retreat=!melee&&now<withdrawUntil&&d2<preferred*preferred;
        // Begin the sidestep after the authored firing clip actually ends.
        // Eye sight alone does not mean the weapon clears a low wall.
        if(muzzleBlocked){
            muzzleBlocked=false;
            if(sight&&!retreat){
                sidestepUntil=now+10+lane;
                approachSide=-approachSide;
                nextPath=now;
            }
        }
        boolean sidestep=now<sidestepUntil&&sight&&!retreat;
        if(ready&&sight&&!retreat&&!sidestep){
            if(melee)startMelee("melee");else startFire();
            entityData.set(CLOAK,false);pathMode=0;return;
        }
        boolean flank=!sight||stealth&&cloaked()&&d2>49;
        int mode=retreat?2:sidestep?4:flank?3:melee||d2>preferred*preferred?1:0;
        if(mode==0){
            if(!getNavigation().isDone())getNavigation().stop();
        }else if(mode!=pathMode||now>=nextPath){
            nextPath=now+(melee?7:12)+lane;
            double dx=knownX-getX(),dz=knownZ-getZ(),len=Math.max(.1,Math.sqrt(dx*dx+dz*dz));
            dx/=len;dz/=len;
            double x=knownX,z=knownZ,y=knownY;
            if(retreat){
                double back=wounded?6:3.5;
                x=getX()-back*dx-approachSide*dz*2;
                z=getZ()-back*dz+approachSide*dx*2;
                y=getY();
            }else if(sidestep){
                x=getX()-approachSide*dz*2.5;
                z=getZ()+approachSide*dx*2.5;
                y=getY();
            }else if(flank&&len>3){
                double offset=approachSide*Math.min(stealth?4:2.5,len*.3);
                x-=offset*dz;z+=offset*dx;
            }else if(melee&&len>4){
                x-=(lane-2)*.48*dz;z+=(lane-2)*.48*dx;
            }
            if(!getNavigation().moveTo(x,y,z,stealth?1.35:melee?1.15:retreat?1.1:1.0)){
                if(!sidestep)approachSide=-approachSide;
                else sidestepUntil=now;
                if(retreat)withdrawUntil=now;
            }
        }
        pathMode=mode;
        updateLocomotionPose();
    }
    private void updateLocomotionPose() {
        var v=variant();var data=FallenAssets.variant(v);
        Vec3 velocity=getDeltaMovement().multiply(1,0,1);double speed=velocity.horizontalDistance();
        if(speed>.012&&onGround()){
            Vec3 local=velocity.yRot((float)Math.toRadians(yBodyRot));
            String role=FallenAssets.locomotionRole(local.x,local.z,speed);
            String selected=FallenAssets.choose(v,role,0,data.walk());
            setClip(selected,false);return;
        }
        boolean idle=FallenAssets.hasRole(v,"idle",poseClip());
        double elapsed=(level().getGameTime()-entityData.get(CLIP_START))/20.0;
        if(!idle||elapsed>=FallenAssets.clip(v,poseClip()).length())
            setClip(FallenAssets.choose(v,"idle",random.nextDouble(),data.idle()),idle);
    }
    private void startMelee(String role) {
        var a=FallenAssets.choose(variant(),role,random.nextDouble(),captain==null?FallenAssets.variant(variant()).attack():"");
        if(a.isEmpty()){cooldown=20;return;}
        attackDuration=Math.max(1,(int)Math.ceil(FallenAssets.clip(variant(),a).length()*20));
        attackTicks=attackDuration;hitTick=Math.max(5,(int)(attackDuration*.45));attackHit=false;attackYaw=getYRot();getNavigation().stop();entityData.set(CLOAK,false);
        entityData.set(ACTION,1);setClip(a,true);haltForAction();
        if(captain!=null){
            // MC contact policy at 30 Hz. Near clips carry event 1 at sample 12/15.
            // Far sword trails begin at 15/17. Neither event is proof of damage dispatch.
            int sample=role.equals("melee_far")?(a.endsWith("80FE32AC")?17:15):variant().melee()?15:12;
            hitTick=(sample*2+2)/3-1;
            cooldown=Math.max(cooldown,34);
            burst=0;
        }else cooldown=variant().cooldown();
    }
    private void tickMelee(LivingEntity target) {
        int elapsed=attackDuration-attackTicks;
        var a=captain!=null||FallenAssets.hasRole(variant(),"melee",poseClip())?poseClip():"";
        if(!a.isEmpty()) {
            var clip=FallenAssets.clip(variant(),a);float[] from=clip.root(elapsed/20.0),to=clip.root((elapsed+1)/20.0);
            Vec3 delta=new Vec3(to[0]-from[0],to[1]-from[1],to[2]-from[2]).yRot((float)-Math.toRadians(attackYaw));
            if(captain!=null)delta=captain.constrain(delta,this,target);
            if(delta.lengthSqr()<4)move(MoverType.SELF,delta);setYRot(attackYaw+to[3]);yBodyRot=getYRot();
        }
        if(!attackHit&&elapsed>=hitTick) {
            attackHit=true;
            double reach=captain==null?variant().range()+.5:variant().melee()?3.3:2.5;
            if(target!=null&&(captain==null?target.getId()==engaged:target.isAlive()&&captain.sameTarget(target))&&canAttack(target)
                    &&distanceToSqr(target)<=reach*reach&&getSensing().hasLineOfSight(target)) {
                Vec3 toward=target.position().subtract(position()).multiply(1,0,1).normalize();
                if(toward.dot(getLookAngle().multiply(1,0,1).normalize())>0.2){target.hurt(damageSources().mobAttack(this),captain==null?variant().damage():8);target.knockback(.35,getX()-target.getX(),getZ()-target.getZ());}
            }
        }
        if(--attackTicks==0){clearAction();setClip(FallenAssets.variant(variant()).idle(),true);}
    }
    public Vec3 muzzleWorld(){return muzzleWorld(0);}
    public Vec3 muzzleWorld(float partial) {
        var selected=variant();
        var data=FallenAssets.variant(selected);
        var bank=FallenAssets.bank(selected.species());
        float body=level().isClientSide?net.minecraft.util.Mth.rotLerp(partial,yBodyRotO,yBodyRot):yBodyRot;
        float rotation=(float)-Math.toRadians(firingYaw(body));
        Vec3 origin=level().isClientSide?getPosition(partial):position();
        if(data.muzzle_anchor()==null)
            return origin.add(FallenAssets.socket(selected,poseClip(),poseSeconds(partial)).yRot(rotation));
        // Transform one socket from leaf to root using the already sampled arm/weapon pose.
        var frames=poseFrame(partial);
        var point=new org.joml.Vector3f(data.muzzle_anchor());
        for(var bone=bank.bones()[data.muzzle_bone()];bone!=null;bone=bone.parent()){
            var p=frames[bone.index()];
            point.rotateX(p[3]).rotateY(p[4]).rotateZ(p[5]).add(bone.x()+p[0],bone.y()+p[1],bone.z()+p[2]);
            var parent=bone.parent();
            if(parent!=null)point.sub(parent.x(),parent.y(),parent.z());
        }
        return origin.add(new Vec3(-point.x/16,point.y/16,-point.z/16).yRot(rotation));
    }
    private void startFire() {
        String clip=FallenAssets.choose(variant(),"fire_1",random.nextDouble(),"");
        if(clip.isEmpty()){cooldown=20;return;}
        entityData.set(FIRE_YAW,yBodyRot);
        entityData.set(ACTION,2);shotReleased=false;haltForAction();setClip(clip,true);
    }
    // Use one actor transform for the socket and visible body. Native bone channels stay untouched.
    public float firingYaw(float bodyYaw) {
        return combatAction()==2?entityData.get(FIRE_YAW):bodyYaw;
    }
    private void tickImpulse(LivingEntity target) {
        if(combatAction()==2){
            yBodyRot=entityData.get(FIRE_YAW);
            setYRot(yBodyRot);
        }
        haltForAction();double elapsed=actionElapsed();
        if(combatAction()==2&&!shotReleased&&elapsed>=.1){
            shotReleased=true;
            if(target!=null&&target.isAlive()&&canAttack(target)
                    &&(captain==null?canRelease(target):captain.canRelease(this,target,entityData.get(FIRE_YAW)))&&getSensing().hasLineOfSight(target))fire(target);
            else cooldown=Math.max(cooldown,10);
        }
        if(elapsed>=FallenAssets.clip(variant(),poseClip()).length()){
            // Allow a decision and release after the clip, even under sustained fire.
            if(combatAction()==3)flinchCooldown=20;
            clearAction();setClip(FallenAssets.variant(variant()).idle(),true);
        }
    }
    private boolean canRelease(LivingEntity target){
        if(engaged!=target.getId()||distanceToSqr(target)>variant().range()*variant().range())return false;
        double dx=target.getX()-getX(),dz=target.getZ()-getZ();
        double yaw=Math.toRadians(entityData.get(FIRE_YAW));
        double dot=dz*Math.cos(yaw)-dx*Math.sin(yaw);
        return dot>0&&dot*dot>=(variant().family().equals("scope_rifle")?.96:.82)*(dx*dx+dz*dz);
    }
    // Share the point of contact only. No live target, aiming or shooting
    // permission is transferred, and receiving an alert cannot relay it.
    static void alertNearby(Mob victim){
        BlockPos point=victim.blockPosition();
        for(Mob ally:victim.level().getEntitiesOfClass(Mob.class,victim.getBoundingBox().inflate(14,6,14),
                mob->(mob instanceof FallenInfantryEntity||mob instanceof ShankEntity)
                        &&mob.isAlive()&&!mob.isNoAi()&&mob.getTarget()==null)){
            if(ally==victim||ally.distanceToSqr(victim)<9||ally.distanceToSqr(victim)>196)continue;
            if(ally instanceof FallenInfantryEntity ground){
                if(ground.investigate!=null||!ground.combatReady()||ground.combatAction()!=0||ground.tickCount<ground.nextAlert)continue;
                ground.investigate=point;
                ground.investigateAt=ground.tickCount+1+Math.floorMod(ground.getId(),7);
                ground.nextAlert=ground.tickCount+32;
            }else if(ally instanceof ShankEntity drone)drone.investigate(point);
        }
    }
    private void playFlinch() {
        if(isPassenger()||!combatReady()||combatAction()==3||flinchCooldown>0)return;
        String clip=FallenAssets.choose(variant(),"flinch",random.nextDouble(),"");if(clip.isEmpty())return;
        clearAction();entityData.set(ACTION,3);cooldown=Math.max(cooldown,10);haltForAction();setClip(clip,true);
    }
    private void fire(LivingEntity target) {
        var v=variant();Vec3 muzzle=muzzleWorld();
        // A posed barrel inside a wall must not shoot through it.
        if(!WalkerCombatRules.clearRay(level(),this,getEyePosition(),muzzle)){
            muzzleBlocked=captain==null;
            cooldown=10;return;
        }
        if(v.species().equals("captain")){
            if(CaptainProjectileEntity.fire(this,muzzle,target.getBoundingBox().getCenter())){
                var round=CaptainRound.forWeapon(v.weapon());
                cooldown=v.cooldown();
                if(++burst>=round.salvo(distanceToSqr(target))){
                    if(!v.heavy())cooldown+=24;
                    burst=0;
                }
            }
            else cooldown=10;
            return;
        }
        if(!WalkerCombatRules.clearRay(level(),this,muzzle,target.getBoundingBox().getCenter())){
            muzzleBlocked=true;cooldown=6;nextSight=0;return;
        }
        var shot=EnemyEntities.WALKER_PROJECTILE.get().create(level());if(shot==null)return;
        var kind=v.heavy()?WalkerProjectileEntity.Kind.CANNON:WalkerProjectileEntity.Kind.MACHINE_GUN;
        Vec3 aim=target.getBoundingBox().getCenter().subtract(muzzle);
        double speed=v.heavy()?1.2:2.4;
        if(v.heavy())aim=aim.add(0,.025*Math.pow(aim.length()/speed,2)*.5,0);
        double spread=v.family().equals("scope_rifle")?.006:v.species().equals("dreg")?.035:.015;
        Vec3 velocity=aim.normalize().add(random.nextGaussian()*spread,random.nextGaussian()*spread,random.nextGaussian()*spread).normalize().scale(speed);
        shot.launch(this,kind,muzzle,velocity,v.damage());
        if(level().addFreshEntity(shot))finishShot(v);
    }
    private void finishShot(FallenVariant v) {
        cooldown=v.cooldown();if(!v.heavy()&&!v.family().equals("scope_rifle")&&++burst>=3){cooldown+=24;burst=0;}
    }
    private static final EntityDataAccessor<Byte> WARD=SynchedEntityData.defineId(FallenInfantryEntity.class,EntityDataSerializers.BYTE);
    public final FallenWard ward=new FallenWard(this,WARD);
    int etherId;
    void syncWard(){
        ward.show(etherId>0?FallenWard.ETHER:(byte)0);
    }

    @Override public boolean hurt(DamageSource source,float amount) {
        if(!Float.isFinite(amount)||amount<=0||isInvulnerableTo(source))return false;
        if(insideSkiff(0)&&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        if(source.getEntity()!=null&&isAlliedTo(source.getEntity()))return false;
        if(etherId!=0&&EtherLinks.protectedFrom(this,source))return false;
        float beforeShield=shield();
        boolean accepted=super.hurt(source,amount);
        boolean shieldChanged=!level().isClientSide&&shield()<beforeShield;
        if((accepted||shieldChanged)&&!level().isClientSide) {
            unhurtTicks=0;entityData.set(CLOAK,false);
            if(source.getEntity() instanceof LivingEntity attacker){
                setLastHurtByMob(attacker);
                if(tickCount>=nextAlert&&combatReady()&&canAttack(attacker)){
                    nextAlert=tickCount+40;
                    alertNearby(this);
                }
            }
            if(shieldChanged&&!accepted)level().broadcastEntityEvent(this,(byte)2);
            if(captain!=null && source.getEntity() instanceof LivingEntity attacker && combatReady())
                captain.threat(this,attacker,source);
            playFlinch();
            if(captain!=null&&shieldChanged&&shield()==0){
                // Count the withdrawal from the end of the actual interrupted/remaining clip.
                double remaining=combatAction()==0?0:FallenAssets.clip(variant(),poseClip()).length()-actionElapsed();
                captain.shieldBroken(tickCount+(int)Math.ceil(Math.max(0,remaining)*20));
                burst=0;
            }
        }
        return accepted||shieldChanged;
    }
    /** Called only from final damage Pre, after Incoming cancellation and armor
     * mitigation. Shield multipliers affect shield consumption, never health spill. */
    void shieldRemaining(float value){entityData.set(SHIELD,value);}
    @Override public void addAdditionalSaveData(CompoundTag t) {super.addAdditionalSaveData(t);t.putString("Variant",variant().id());t.putInt("FallenDelivery",deliveryPhase());t.putFloat("FallenShield",shield());t.putInt("FallenRecharge",Math.min(121,unhurtTicks));t.putString("FallenClip",poseClip());t.putLong("FallenClipStart",entityData.get(CLIP_START));if(carrier!=null)t.putUUID("FallenCarrier",carrier);t.putInt("FallenCooldown",cooldown);t.putFloat("FallenLandingYaw",landingYaw);t.putDouble("FallenLandingApplied",landingAppliedSeconds);}
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);var v=FallenVariant.ALL.get(t.getString("Variant"));if(v==null||!v.species().equals(species()))v=FallenVariant.defaultFor(species());
        float hp=getHealth();setVariant(v);setHealth(Math.min(hp,getMaxHealth()));if(species().equals("captain")&&t.contains("FallenShield"))entityData.set(SHIELD,Math.max(0,Math.min(40,t.getFloat("FallenShield"))));
        unhurtTicks=Math.clamp(t.getInt("FallenRecharge"),0,121);
        int delivery=Math.clamp(t.getInt("FallenDelivery"),0,4);entityData.set(DELIVERY,delivery);carrier=t.hasUUID("FallenCarrier")?t.getUUID("FallenCarrier"):null;
        setNoGravity(delivery==1||delivery==3);if(delivery!=0)setNoAi(true);cooldown=Math.clamp(t.getInt("FallenCooldown"),0,200);
        // Never replay attack damage after reload; only delivery clips may resume.
        clearAction();setClip(FallenAssets.variant(v).idle(),true);entityData.set(PREVIOUS_CLIP,"");
        if(delivery==1){
            String saved=t.getString("FallenClip");
            if(FallenAssets.hasRole(v,"skiff_exit",saved)){setClip(saved,true);entityData.set(CLIP_START,t.getLong("FallenClipStart"));}
        }
        if(delivery==2){
            String saved=t.getString("FallenClip");
            if(FallenAssets.hasRole(v,"airborne",saved)){
                setClip(saved,true);entityData.set(CLIP_START,Math.clamp(t.getLong("FallenClipStart"),0L,level().getGameTime()));
            }else setClip(FallenAssets.choose(v,"airborne",0,FallenAssets.variant(v).idle()),true);
        }
        if(delivery==4){
            String saved=t.getString("FallenClip");
            if(FallenAssets.hasRole(v,"airborne_land_high",saved)){
                setClip(saved,true);entityData.set(CLIP_START,Math.clamp(t.getLong("FallenClipStart"),0L,level().getGameTime()));
                float yaw=t.getFloat("FallenLandingYaw");landingYaw=Float.isFinite(yaw)?yaw:getYRot();
                double applied=t.getDouble("FallenLandingApplied");
                double elapsed=(level().getGameTime()-entityData.get(CLIP_START))/20.0;
                landingAppliedSeconds=Double.isFinite(applied)?Math.clamp(applied,0,Math.min(elapsed,FallenAssets.clip(v,saved).length())):0;
            }else finishGroundDelivery();
        }
    }
    @Override public AABB getBoundingBoxForCulling(){
        // Vanilla AABBs are immutable. Movement, resizes and teleports replace them.
        var box=getBoundingBox();
        if(box!=cullingSource){
            cullingBox=box.inflate(3);
            cullingSource=box;
        }
        return cullingBox;
    }
}
