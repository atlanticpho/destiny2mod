package com.atlanticpho.destiny2mod.mobility;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;

/** Server-simulated personal vehicle. Clients send bounded controls, never vehicle positions. */
public class SparrowEntity extends Entity {
    private static final EntityDataAccessor<String> COLLECTION=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.STRING);
    public String collectionId(){return com.atlanticpho.destiny2mod.collection.CollectionCatalogue.base(collectionAppearance());}
    public String collectionAppearance(){return entityData.get(COLLECTION);}
    public void collectionId(String id){entityData.set(COLLECTION,id);}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){
        super.onSyncedDataUpdated(key);
        if(level().isClientSide&&key.equals(COLLECTION))com.atlanticpho.destiny2mod.collection.CollectionPresentation.prepareClient.accept(this,collectionId());
    }
    private static final EntityDataAccessor<Optional<UUID>> OWNER=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> BOOST=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> HEALTH=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.FLOAT);
    // Normalized longitudinal engine output. Coasting, lateral dodges and gravity
    // move the chassis but do not feed the acceleration channel.
    private static final EntityDataAccessor<Float> DRIVE=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.FLOAT);
    public float driveOutput(){return entityData.get(DRIVE);}
    private static final EntityDataAccessor<Float> GROUND_SPEED=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> GESTURE=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> GESTURE_SINCE=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> RIDE_PHASE=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> RIDE_SINCE=SynchedEntityData.defineId(SparrowEntity.class,EntityDataSerializers.LONG);
    public static final int MOUNTING=1, DISMOUNTING=2, TRANSITION_TICKS=12;
    public static final double BODY_HEIGHT=1.9; // MC player collision height (1.8) plus saddle offset (.1).
    private float throttle,strafe,speed,sideSpeed,heading;private boolean braking;
    private int rideTicks;
    private long lastInput;private int emptyTicks,nextDodge;private float dodgeSpeed;
    private Vec3 target;private float targetYaw;private int lerpSteps;
    public SparrowEntity(EntityType<? extends SparrowEntity> type,Level level){super(type,level);blocksBuilding=true;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(COLLECTION,"");b.define(OWNER,Optional.empty());b.define(BOOST,false);b.define(HEALTH,40f);b.define(GROUND_SPEED,0f);b.define(DRIVE,0f);b.define(GESTURE,-1);b.define(GESTURE_SINCE,0L);b.define(RIDE_PHASE,0);b.define(RIDE_SINCE,0L);}
    public int ridePhase(){return entityData.get(RIDE_PHASE);}
    public float rideAge(float partial){return (float)(level().getGameTime()-entityData.get(RIDE_SINCE)+partial);}
    @Override protected void addPassenger(Entity passenger){super.addPassenger(passenger);if(!level().isClientSide){park();rideTicks=0;entityData.set(RIDE_PHASE,MOUNTING);entityData.set(RIDE_SINCE,level().getGameTime());}}
    public void requestDismount(ServerPlayer player){
        if(level().isClientSide||player.getVehicle()!=this||!player.getUUID().equals(ownerId())||ridePhase()==DISMOUNTING)return;
        park();rideTicks=0;entityData.set(RIDE_PHASE,DISMOUNTING);entityData.set(RIDE_SINCE,level().getGameTime());
    }
    public UUID ownerId(){return entityData.get(OWNER).orElse(null);}
    public boolean boosting(){return entityData.get(BOOST);}
    protected float durability(){return 40;}
    protected final void health(float value){entityData.set(HEALTH,value);}
    protected final float health(){return entityData.get(HEALTH);}
    public float healthFraction(){return health()/durability();}
    protected boolean personal(){return true;}
    protected double seatOffset(){return -.95;}
    protected double seatHeight(){return .10;}
    protected float motorScale(){return 1;}
    protected void driver(UUID id){entityData.set(OWNER,Optional.ofNullable(id));}
    public boolean accepts(net.minecraft.world.entity.player.Player p){return p.getUUID().equals(ownerId());}
    public float groundSpeed(){return entityData.get(GROUND_SPEED);}
    public int gesture(){return entityData.get(GESTURE);}
    public long gestureStarted(){return entityData.get(GESTURE_SINCE);}
    public static int gestureTicks(int kind){return switch(kind){case 0,1->27;case 2->40;case 3->45;default->0;};}
    public static String gestureClip(int kind){return switch(kind){case 0->"driver_emote_left";case 1->"driver_emote_right";case 2->"driver_emote_front";case 3->"driver_emote_back";default->"driver_seated";};}
    public void gesture(ServerPlayer player,int kind){
        if(level().isClientSide||ridePhase()!=0||kind<0||kind>3||!player.isAlive()||player.isSpectator()
                ||!player.getUUID().equals(ownerId())||player.getVehicle()!=this)return;
        if(gesture()>=0&&level().getGameTime()-gestureStarted()<gestureTicks(gesture()))return;
        entityData.set(GESTURE,kind);entityData.set(GESTURE_SINCE,level().getGameTime());
    }
    public void park(){throttle=strafe=speed=sideSpeed=dodgeSpeed=0;braking=true;entityData.set(BOOST,false);entityData.set(GROUND_SPEED,0f);entityData.set(DRIVE,0f);entityData.set(GESTURE,-1);setDeltaMovement(0,getDeltaMovement().y,0);}
    @Override protected void removePassenger(Entity passenger){super.removePassenger(passenger);if(!level().isClientSide){park();entityData.set(RIDE_PHASE,0);}}
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger){
        var box=getBoundingBox();double cx=getX(),cz=getZ();
        for(int i=0;i<6;i++){
            double x=switch(i){case 0,4->box.minX-.4;case 1,5->box.maxX+.4;default->cx;};
            double z=switch(i){case 2,4->box.minZ-.4;case 3,5->box.maxZ+.4;default->cz;};
            Vec3 exit=new Vec3(x,getY(),z);
            if(!level().hasChunkAt(net.minecraft.core.BlockPos.containing(exit)))continue;
            var floor=level().clip(new net.minecraft.world.level.ClipContext(exit.add(0,1,0),exit.add(0,-1.5,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
            if(floor.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK||floor.getDirection()!=net.minecraft.core.Direction.UP)continue;
            Vec3 feet=floor.getLocation();var bounds=passenger.getDimensions(Pose.STANDING).makeBoundingBox(feet);
            if(!level().getWorldBorder().isWithinBounds(bounds)||!level().noCollision(passenger,bounds)||!level().getFluidState(net.minecraft.core.BlockPos.containing(feet)).isEmpty())continue;
            var sight=level().clip(new net.minecraft.world.level.ClipContext(position().add(0,1,0),feet.add(0,1,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
            if(sight.getType()==net.minecraft.world.phys.HitResult.Type.MISS)return feet;
        }
        // No safe supported exit: keep the rider's existing clear position, never teleport through a roof.
        return passenger.position();
    }
    public void configure(ServerPlayer player){entityData.set(OWNER,Optional.of(player.getUUID()));collectionId(com.atlanticpho.destiny2mod.collection.CollectionCatalogue.appearance(player,"sparrow"));heading=player.getYRot();setYRot(heading);}
    public void input(ServerPlayer player,int forward,int turn,boolean boost){
        input(player,forward,turn,boost,false,0);
    }
    public void input(ServerPlayer player,int forward,int sideways,boolean boost,boolean brake,int dodge){
        if(ridePhase()!=0||!player.getUUID().equals(ownerId())||player.getVehicle()!=this||!player.isAlive())return;
        steer(player.getYRot(),forward,sideways,boost,brake,dodge);
    }
    protected final void steer(float yaw,float forward,float sideways,boolean boost,boolean brake,int dodge){
        throttle=Mth.clamp(forward,-1,1);strafe=Mth.clamp(sideways,-1,1);braking=brake;
        if(Float.isFinite(yaw))heading=Mth.wrapDegrees(yaw);
        lastInput=level().getGameTime();entityData.set(BOOST,boost&&!brake&&forward>=0);
        if(dodge!=0&&tickCount>=nextDodge){dodgeSpeed=Integer.signum(dodge)*.55f;nextDodge=tickCount+16;}
    }
    // Vanilla swept collision resolves slabs, stairs and a single block, only when grounded.
    @Override public float maxUpStep(){return 1.05f;}
    @Override protected boolean canAddPassenger(Entity passenger){return getPassengers().isEmpty()&&passenger.getUUID().equals(ownerId());}
    // Deliberately no controlling passenger: vanilla client vehicle-position packets cannot move this entity.
    @Override protected void positionRider(Entity passenger,MoveFunction move){
        if(!hasPassenger(passenger))return;
        // MC's seated model raises the hip above the passenger origin. Match the
        // original saddle location, rather than placing the feet on the saddle.
        Vec3 seat=position().add(Vec3.directionFromRotation(0,getYRot()).scale(seatOffset()));
        move.accept(passenger,seat.x,getY()+seatHeight(),seat.z);
        if(passenger instanceof LivingEntity living)living.setYBodyRot(getYRot());
    }
    @Override public boolean isPickable(){return true;}
    @Override public boolean canBeCollidedWith(){return true;}
    @Override public boolean canCollideWith(Entity other){return !isPassengerOfSameVehicle(other)&&other.canBeCollidedWith();}
    @Override public boolean hurt(DamageSource source,float amount){
        if(level().isClientSide||isRemoved()||!Float.isFinite(amount)||amount<=0)return false;
        float health=Math.max(0,entityData.get(HEALTH)-amount);entityData.set(HEALTH,health);markHurt();if(health<=0){ejectPassengers();discard();}return true;
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps){target=new Vec3(x,y,z);targetYaw=yaw;lerpSteps=Math.max(1,steps);}
    public static net.minecraft.world.phys.AABB footprint(Vec3 pos,float yaw,double height){
        return footprint(pos,yaw,height,.57,1.65);
    }
    protected net.minecraft.world.phys.AABB body(float yaw){return footprint(position(),yaw,BODY_HEIGHT);}
    protected static net.minecraft.world.phys.AABB footprint(Vec3 pos,float yaw,double height,double width,double length){
        double angle=Math.toRadians(yaw),x=Math.abs(Math.cos(angle))*width+Math.abs(Math.sin(angle))*length,z=Math.abs(Math.sin(angle))*width+Math.abs(Math.cos(angle))*length;
        return new net.minecraft.world.phys.AABB(pos.x-x,pos.y,pos.z-z,pos.x+x,pos.y+height,pos.z+z);
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){if(lerpSteps>0){setPos(position().lerp(target,1.0/lerpSteps));setYRot(getYRot()+Mth.wrapDegrees(targetYaw-getYRot())/lerpSteps);lerpSteps--;}setBoundingBox(body(getYRot()));return;}
        var owner=personal()?(ownerId()==null?null:level().getPlayerByUUID(ownerId())):getFirstPassenger();
        if(owner==null||!owner.getUUID().equals(ownerId())||!owner.isAlive()||owner.isSpectator()||owner.level()!=level()){
            if(isVehicle())ejectPassengers();
            if(personal()){discard();return;}
        }
        if(ridePhase()!=0&&(rideAge(0)>=TRANSITION_TICKS||++rideTicks>=TRANSITION_TICKS)){
            if(ridePhase()==DISMOUNTING)for(var passenger:List.copyOf(getPassengers()))passenger.stopRiding();
            entityData.set(RIDE_PHASE,0);
        }
        if(getPassengers().isEmpty()){if(personal()&&++emptyTicks>100){discard();return;}}else emptyTicks=0;
        if(gesture()>=0&&(getPassengers().isEmpty()||level().getGameTime()-gestureStarted()>=gestureTicks(gesture())))entityData.set(GESTURE,-1);
        if(!isVehicle()||level().getGameTime()-lastInput>6){throttle=strafe=0;braking=true;heading=getYRot();entityData.set(BOOST,false);}
        float rotated=getYRot()+Mth.clamp(Mth.wrapDegrees(heading-getYRot()),-6f,6f);
        var rotatedBox=body(rotated);
        if(rotated!=getYRot()){
            if(level().getWorldBorder().isWithinBounds(rotatedBox)&&level().noCollision(this,rotatedBox))setYRot(rotated);
            else rotatedBox=body(getYRot());
        }
        setBoundingBox(rotatedBox);
        float max=motorScale()*(float)(double)(boosting()?SyncConfig.SPARROW_BOOST_SPEED.get():SyncConfig.SPARROW_SPEED.get());
        float desired=braking?0:boosting()?max:throttle>=0?throttle*max:throttle*max*.28f;
        speed=Mth.approach(speed,desired,braking||throttle<0?.12f:throttle==0&&!boosting()?.018f:.045f);
        sideSpeed=Mth.approach(sideSpeed,braking?0:strafe*.16f,.04f);
        double yaw=Math.toRadians(getYRot()),side=sideSpeed+dodgeSpeed;
        Vec3 motion=new Vec3(-Math.sin(yaw)*speed-Math.cos(yaw)*side,Math.max(-1.5,getDeltaMovement().y-.08),Math.cos(yaw)*speed-Math.sin(yaw)*side);
        dodgeSpeed*=.78f;
        var swept=getBoundingBox().expandTowards(motion).expandTowards(0,maxUpStep(),0);
        if(!level().hasChunksAt(net.minecraft.core.BlockPos.containing(swept.minX,swept.minY,swept.minZ),net.minecraft.core.BlockPos.containing(swept.maxX,swept.maxY,swept.maxZ))||!level().getWorldBorder().isWithinBounds(swept)){speed=sideSpeed=dodgeSpeed=0;motion=new Vec3(0,motion.y,0);}
        Vec3 before=position();setDeltaMovement(motion);move(MoverType.SELF,motion);if(horizontalCollision){speed*=.4f;sideSpeed*=.4f;dodgeSpeed=0;}if(verticalCollision)setDeltaMovement(getDeltaMovement().multiply(1,0,1));
        // The control input establishes intent. Resolve the motor's actual
        // longitudinal output *after* collision, separately from ground speed.
        float cruise=motorScale()*SyncConfig.SPARROW_SPEED.get().floatValue();
        float forward=braking||throttle<=0&&!boosting()?0:Mth.clamp(speed/cruise,0,1);
        float extra=boosting()&&max>cruise?Mth.clamp((speed-cruise)/(max-cruise),0,1):0;
        entityData.set(DRIVE,(forward+extra)*.5f);
        float actual=(float)position().subtract(before).horizontalDistance();if(Math.abs(actual-groundSpeed())>.005f||actual==0)entityData.set(GROUND_SPEED,actual);
        if(isInWater()||isInLava()||getY()<level().getMinBuildHeight()-8){ejectPassengers();discard();}
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}
}
