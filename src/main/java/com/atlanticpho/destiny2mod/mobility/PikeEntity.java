package com.atlanticpho.destiny2mod.mobility;

import com.atlanticpho.destiny2mod.enemy.fallen.CaptainProjectileEntity;
import com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** World vehicles use the Sparrow motor and input validation, without personal summon ownership. */
public final class PikeEntity extends SparrowEntity {
    public final boolean heavy;
    private int ready, side=1, blocked, nextSalvo;
    public PikeEntity(EntityType<? extends PikeEntity> type,Level level,boolean heavy){
        super(type,level);
        this.heavy=heavy;
        health(durability());
    }
    @Override protected boolean personal(){return false;}
    @Override protected float durability(){return heavy?110:65;}
    @Override protected float motorScale(){return heavy?.74f:.92f;}
    @Override protected double seatOffset(){return heavy?-.90:-.23;}
    @Override protected double seatHeight(){return heavy?.30:.46;}
    @Override protected AABB body(float yaw){
        return footprint(position(),yaw,2,heavy?1.28:.64,heavy?1.74:1.81);
    }
    @Override public boolean accepts(Player p){return !isVehicle()&&p.isAlive()&&!p.isSpectator();}
    @Override protected boolean canAddPassenger(Entity e){return e instanceof Player player?accepts(player):!isVehicle()&&e instanceof FallenInfantryEntity pilot
                &&pilot.combatReady()&&canPilot(pilot.species());}
    @Override protected void addPassenger(Entity e){
        super.addPassenger(e);
        if(!level().isClientSide)driver(e.getUUID());
    }
    @Override protected void removePassenger(Entity e){
        super.removePassenger(e);
        if(!level().isClientSide){
            driver(null);blocked=0;
            if(e instanceof FallenInfantryEntity pilot)pilot.leavePike();
        }
    }
    @Override public InteractionResult interact(Player player,InteractionHand hand){
        if(!accepts(player)||player.isPassenger())return InteractionResult.PASS;
        if(player instanceof ServerPlayer p)MobilityService.mount(p,this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    // MC weapon adapter. Both heavy ports are measured from the source chassis.
    void fire(ServerPlayer driver,boolean secondary){
        if(tickCount<ready||ridePhase()!=0||driver.getVehicle()!=this||!driver.isAlive()
                ||driver.isSpectator()||!driver.getUUID().equals(ownerId()))return;
        var front=Vec3.directionFromRotation(0,getYRot());
        var aim=driver.getLookAngle();
        if(!(front.dot(aim)>.56))return;
        boolean salvo=heavy&&secondary;
        var round=salvo?CaptainRound.BRIG_SHELL:heavy?CaptainRound.HEAVY_LEFT:CaptainRound.SHANK;
        var point=driver.pick(Math.min(60,round.distance),1,false).getLocation();
        shoot(driver,point,front,round,salvo);
    }
    private boolean shoot(LivingEntity driver,Vec3 point,Vec3 front,CaptainRound round,boolean salvo){
        var center=position().add(0,heavy?.93:.92,0);
        var base=center.add(front.scale(heavy?1.42:1.56));
        boolean fired=false;
        for(int i=0;i<(salvo?2:1);i++){
            side=-side;
            double offset=side*(heavy?1.17:.26);
            var muzzle=base.add(front.z*offset,0,-front.x*offset);
            if(!WalkerCombatRules.clearRay(level(),this,center,muzzle)||point.subtract(muzzle).dot(front)<=0)continue;
            var barrel=heavy&&!salvo&&side>0?CaptainRound.HEAVY_RIGHT:round;
            fired |= CaptainProjectileEntity.fire(driver,muzzle,point,barrel,salvo?10:heavy?7:4,(net.minecraft.server.level.ServerLevel)level());
        }
        if(fired)ready=tickCount+(salvo?38:heavy?6:4);
        return fired;
    }
    public boolean canDeploy(){
        var box=body(getYRot()).expandTowards(0,.55,0);
        return level().hasChunksAt(net.minecraft.core.BlockPos.containing(box.minX,box.minY,box.minZ),
                net.minecraft.core.BlockPos.containing(box.maxX,box.maxY,box.maxZ))
                &&level().getWorldBorder().isWithinBounds(box)&&level().noCollision(this,box)&&!level().containsAnyLiquid(box);
    }
    public static boolean canPilot(String species){
        return species.equals("dreg")||species.equals("vandal");
    }
    // Server-authoritative mounted combat. Use infantry perception and never request navigation for the rider.
    public void pilot(FallenInfantryEntity rider,LivingEntity target){
        if(level().isClientSide||getFirstPassenger()!=rider||ridePhase()!=0)return;
        if(healthFraction()<=.22f||blocked>35){
            rider.stopRiding();
            return;
        }
        if(target==null||!target.isAlive()||!rider.canAttack(target)){
            steer(getYRot(),0,0,false,true,0);
            return;
        }
        var delta=target.position().subtract(position());
        float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
        float angle=Math.abs(Mth.wrapDegrees(yaw-getYRot()));
        double d2=delta.horizontalDistanceSqr();
        boolean aim=rider.getSensing().hasLineOfSight(target);
        int flank=((tickCount/48+getId())&1)==0?1:-1;
        boolean advance=angle<48&&(d2>324||!aim);
        if(horizontalCollision&&(advance||angle>48))blocked++;
        else if(groundSpeed()>.04f||aim&&d2<324)blocked=0;
        boolean avoid=blocked>3;
        float gas=avoid?-.5f:advance?.65f:d2<64?-.6f:0;
        steer(yaw,gas,avoid?flank:aim&&angle<30?flank*.7f:0,
                advance&&!avoid&&d2>900&&angle<12,false,avoid?flank:0);
        if(!aim||angle>12||tickCount<ready||d2<4||d2>1600)return;
        var point=target.getBoundingBox().getCenter();
        if(!WalkerCombatRules.clearRay(level(),this,position().add(0,.92,0),point))return;
        boolean salvo=heavy&&d2>144&&tickCount>=nextSalvo;
        if(shoot(rider,point,Vec3.directionFromRotation(0,getYRot()),
                salvo?CaptainRound.BRIG_SHELL:heavy?CaptainRound.HEAVY_LEFT:CaptainRound.SHANK,salvo)&&salvo)nextSalvo=tickCount+105;
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag){
        tag.putFloat("Hull",health());tag.putInt("Salvo",Math.max(0,nextSalvo-tickCount));
        tag.putInt("Reload",Math.max(0,ready-tickCount));
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){
        nextSalvo=tickCount+Math.clamp(tag.getInt("Salvo"),0,105);float hp=tag.getFloat("Hull");
        health(Float.isFinite(hp)&&hp>0?Math.min(hp,durability()):durability());
        ready=tickCount+Math.clamp(tag.getInt("Reload"),0,38);
    }
}