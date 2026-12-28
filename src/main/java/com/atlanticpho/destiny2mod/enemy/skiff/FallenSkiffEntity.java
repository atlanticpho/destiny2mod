package com.atlanticpho.destiny2mod.enemy.skiff;

import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity;

/** Server-owned Skiff with separate infantry and Walker release schedules. */
public final class FallenSkiffEntity extends Entity implements GeoEntity {
    // J4 80A8AF69 highest vertex, measured against the belly above the spider seat.
    // Keep common-side constants here; never load the client model class on a server.
    // J4 authored at 10.5 BB units/metre, unlike the 16 units/block runtime.
    public static final float MODEL_SCALE = 16f/10.5f;
    public static final double BELLY_MOUNT_Y = -.953*MODEL_SCALE;
    public static final double CARGO_HANGING_TOP = 3.471152;
    public static final double CARGO_CLEARANCE = 0.10;
    private static final double SPIDER_Z=12-4.3;
    private Vec3 walkerOffset(int age,float yaw){
        var root=SkiffPorts.exit(age).scale(cargoScale);
        return root.add(0,BELLY_MOUNT_Y-CARGO_HANGING_TOP*cargoScale-CARGO_CLEARANCE,SPIDER_Z).yRot(-yaw*Mth.DEG_TO_RAD);
    }
    public static double scaleHeight(){return CARGO_HANGING_TOP-SkiffPorts.exit(SkiffFlightPlan.HOLD_TICKS).y;}
    private static final EntityDataAccessor<Integer> FLIGHT_TICK = SynchedEntityData.defineId(FallenSkiffEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TROOPS=SynchedEntityData.defineId(FallenSkiffEntity.class,EntityDataSerializers.BOOLEAN);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Vec3 approach = Vec3.ZERO, hover = Vec3.ZERO, departure = Vec3.ZERO;
    private UUID cargo;
    private final List<UUID> infantryCargo = new ArrayList<>();
    private boolean configured, released;
    private int missingCargoTicks, blockedTicks;
    private Vec3 lerpTarget = Vec3.ZERO;
    private float lerpYaw;
    private float cargoScale = 1;
    private int lerpSteps;

    public FallenSkiffEntity(EntityType<? extends FallenSkiffEntity> type, Level level) {
        super(type, level); setNoGravity(true); noPhysics = true;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(FLIGHT_TICK, 0);builder.define(TROOPS,false); }
    public SkiffFlightPlan.Phase getPhase() { return SkiffFlightPlan.phase(clock(entityData.get(FLIGHT_TICK))); }
    public float getPhaseAge(float partialTick) { return entityData.get(FLIGHT_TICK) + partialTick; }
    public boolean infantry(){return entityData.get(TROOPS);}
    private int clock(int t){
        return infantry()&&t>=SkiffFlightPlan.APPROACH_TICKS
                ?Math.max(SkiffFlightPlan.APPROACH_TICKS,t-SkiffFlightPlan.LAST_EXIT+SkiffFlightPlan.RELEASE_TICK):t;
    }
    public boolean hasReleasedCargo() { return released; }

    public boolean configureInfantryDrop(Vec3 landing,float yaw,List<FallenInfantryEntity> units) {
        if(units.isEmpty()||units.size()>8||units.stream().map(FallenInfantryEntity::getUUID).distinct().count()!=units.size()||units.stream().anyMatch(u->u.deliveryPhase()!=0))return false;
        if(!configureDrop(landing,yaw,null))return false;
        entityData.set(TROOPS,true);
        for(var unit:units) {unit.beginDelivery(getUUID(),1);infantryCargo.add(unit.getUUID());}
        // Units can be registered after the ship, already seated for their first tracking packet.
        for(int i=0;i<units.size();i++)seat(units.get(i),i,0);
        return true;
    }
    private void positionInfantry(boolean release) {
        if(!(level() instanceof ServerLevel server))return;
        for(int i=0;i<infantryCargo.size();i++) {
            if(!(server.getEntity(infantryCargo.get(i)) instanceof FallenInfantryEntity unit)||unit.isRemoved())continue;
            if(unit.deliveryPhase()!=1)continue;
            seat(unit,i,entityData.get(FLIGHT_TICK));
            if(release)unit.releaseDelivery();
        }
    }

    private void seat(FallenInfantryEntity unit,int port,int t){
        var offset=SkiffPorts.socket(port,t).scale(MODEL_SCALE).yRot(-getYRot()*Mth.DEG_TO_RAD);
        unit.skiffPose(position().add(offset),getYRot()+((port&1)==0?-90:90),t-SkiffFlightPlan.APPROACH_TICKS-3*(port/2));
    }
    public static Vec3 exitOffset(FallenInfantryEntity unit,int port,float yaw){
        int t=SkiffFlightPlan.LAST_EXIT-1;
        var offset=SkiffPorts.socket(port,t).scale(MODEL_SCALE).yRot(-yaw*Mth.DEG_TO_RAD);
        return unit.previewExit(offset,yaw+((port&1)==0?-90:90),t-SkiffFlightPlan.APPROACH_TICKS-3*(port/2));
    }

    public boolean configureDrop(Vec3 landingPosition, float yaw, FallenWalkerEntity walker) {
        if (level().isClientSide || configured || !finite(landingPosition) || !Float.isFinite(yaw)) return false;
        if (walker != null && !walker.beginTransport(getUUID())) return false;
        Vec3 forward = new Vec3(-Math.sin(Math.toRadians(yaw)), 0, Math.cos(Math.toRadians(yaw)));
        cargoScale = walker == null ? 1 : walker.getScale();
        // Centre the final seat sample over the requested landing point, including actor displacement.
        var release=walker==null?Vec3.ZERO:walkerOffset(SkiffFlightPlan.HOLD_TICKS,yaw);
        hover = landingPosition.add(-release.x,16+scaleHeight()*(cargoScale-1),-release.z);
        approach = hover.subtract(forward.scale(28));
        departure = hover.add(forward.scale(40)).add(0, 12, 0);
        setYRot(yaw); yRotO = yaw; setPos(approach);
        cargo = walker == null ? null : walker.getUUID(); configured = true;
        if (walker != null) positionCargo(walker);
        return true;
    }

    // Walker uses the central spider seat. Side ports are independent.
    public Vec3 cargoPosition() {
        return position().add(walkerOffset(entityData.get(FLIGHT_TICK)-SkiffFlightPlan.APPROACH_TICKS,getYRot()));
    }
    private void positionCargo(FallenWalkerEntity walker) {
        cargoScale = walker.getScale();
        walker.syncSeatExit(entityData.get(FLIGHT_TICK));
        walker.setPos(cargoPosition()); walker.setDeltaMovement(Vec3.ZERO);
        // J4 Walker and Skiff use opposite forward axes.
        walker.setYRot(getYRot()+180);walker.yBodyRot=walker.yHeadRot=walker.getYRot();
    }
    private FallenWalkerEntity findCargo() {
        if (cargo == null || !(level() instanceof ServerLevel server)) return null;
        return server.getEntity(cargo) instanceof FallenWalkerEntity walker ? walker : null;
    }
    private void releaseCargo(FallenWalkerEntity walker) {
        if (released) return;
        released = true;
        if (walker != null && !walker.isRemoved()) { positionCargo(walker); walker.releaseFromTransport(); }
        positionInfantry(true);
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (lerpSteps > 0) {
                setPos(position().lerp(lerpTarget, 1.0 / lerpSteps));
                setYRot(getYRot() + Mth.wrapDegrees(lerpYaw-getYRot()) / lerpSteps--);
            }
            return;
        }
        // /summon creates a short-lived hovering prop; delivery uses the command/configureDrop.
        if (!configured) { if (tickCount > 600) discard(); return; }
        FallenWalkerEntity walker = findCargo();
        if (!released && cargo != null && walker == null) {
            // Allow separately saved chunks to load; never respawn a duplicate cargo entity.
            if (++missingCargoTicks < 100) return;
            released = true;
        } else missingCargoTicks = 0;
        int raw=entityData.get(FLIGHT_TICK);
        int ticks = clock(raw);
        if (ticks >= SkiffFlightPlan.RELEASE_TICK && !released) releaseCargo(walker);
        if (ticks >= SkiffFlightPlan.END_TICK) { discard(); return; }
        Vec3 next = ticks < SkiffFlightPlan.APPROACH_TICKS
            ? approach.lerp(hover, SkiffFlightPlan.approachProgress(ticks+1))
            : ticks < SkiffFlightPlan.RELEASE_TICK ? hover
            : hover.lerp(departure, SkiffFlightPlan.departProgress(ticks+1));
        if (!level().hasChunkAt(BlockPos.containing(next)) || !level().getWorldBorder().isWithinBounds(BlockPos.containing(next))) {
            // Departing props need not force terrain to load. Release cargo safely before removal.
            if (released || ++blockedTicks > 200) { releaseCargo(walker); discard(); }
            return;
        }
        blockedTicks = 0;
        setDeltaMovement(next.subtract(position())); setPos(next);
        if (!released && walker != null) positionCargo(walker);
        if (!released && !infantryCargo.isEmpty()) positionInfantry(false);
        if(raw>=45&&ticks<SkiffFlightPlan.RELEASE_TICK+40&&raw%16==0)coverFire((ServerLevel)level(),raw);
        entityData.set(FLIGHT_TICK,raw+1);
    }

    // MC air support policy. Leave an escape lane directly underneath the cargo.
    private void coverFire(ServerLevel level,int tick){
        var player=level.getNearestPlayer(getX(),getY(),getZ(),40,p->p instanceof net.minecraft.world.entity.player.Player v
                &&v.isAlive()&&!v.isCreative()&&!v.isSpectator());
        if(player==null)return;
        Vec3 muzzle=position().add(new Vec3((tick&16)==0?1.65:-1.65,-1.6,5.4).scale(MODEL_SCALE).yRot(-getYRot()*Mth.DEG_TO_RAD));
        Vec3 aim=player.getBoundingBox().getCenter();
        if(aim.subtract(position()).horizontalDistanceSqr()<16
                ||!com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules.clearRay(level,this,muzzle,aim))return;
        com.atlanticpho.destiny2mod.enemy.fallen.CaptainProjectileEntity.fire(this,muzzle,aim,
                com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound.ROTARY,4,level);
    }

    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps) {
        lerpTarget = new Vec3(x,y,z); lerpYaw = yaw; lerpSteps = Math.max(1,Math.min(3,steps));
    }
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(11, 7, 11); }
    @Override public boolean isPickable() { return false; }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Configured",configured); tag.putBoolean("Released",released);
        tag.putInt("FlightTick",entityData.get(FLIGHT_TICK));
        tag.putFloat("CargoScale",cargoScale);
        if (cargo != null) tag.putUUID("Cargo",cargo);
        var infantry=new net.minecraft.nbt.ListTag();
        for(UUID id:infantryCargo){var member=new CompoundTag();member.putUUID("Id",id);infantry.add(member);}tag.put("InfantryCargo",infantry);
        savePoint(tag,"Approach",approach); savePoint(tag,"Hover",hover); savePoint(tag,"Departure",departure);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        configured = tag.getBoolean("Configured"); released = tag.getBoolean("Released");
        entityData.set(FLIGHT_TICK,Math.clamp(tag.getInt("FlightTick"),0,SkiffFlightPlan.LAST_EXIT+SkiffFlightPlan.DEPART_TICKS));
        cargo = tag.hasUUID("Cargo") ? tag.getUUID("Cargo") : null;
        infantryCargo.clear();var infantry=tag.getList("InfantryCargo",net.minecraft.nbt.Tag.TAG_COMPOUND);
        for(int i=0;i<infantry.size()&&infantryCargo.size()<8;i++){
            var member=infantry.getCompound(i);
            if(!member.hasUUID("Id"))continue;
            var id=member.getUUID("Id");
            if(!infantryCargo.contains(id))infantryCargo.add(id);
        }
        entityData.set(TROOPS,!infantryCargo.isEmpty());
        cargoScale=tag.contains("CargoScale")?tag.getFloat("CargoScale"):1;
        if(!Float.isFinite(cargoScale)||cargoScale<=0)cargoScale=1;
        approach=loadPoint(tag,"Approach"); hover=loadPoint(tag,"Hover"); departure=loadPoint(tag,"Departure");
        if (!finite(approach) || !finite(hover) || !finite(departure)) configured=false;
    }
    private static void savePoint(CompoundTag tag,String name,Vec3 v) { tag.putDouble(name+"X",v.x);tag.putDouble(name+"Y",v.y);tag.putDouble(name+"Z",v.z); }
    private static Vec3 loadPoint(CompoundTag tag,String name) { return new Vec3(tag.getDouble(name+"X"),tag.getDouble(name+"Y"),tag.getDouble(name+"Z")); }
    private static boolean finite(Vec3 v) { return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
