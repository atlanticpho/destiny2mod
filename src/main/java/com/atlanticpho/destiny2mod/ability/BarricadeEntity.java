package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.network.syncher.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import java.util.UUID;

/** Cardinal-facing projectile barrier; living entities pass through its contact volume. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class BarricadeEntity extends Entity {
    private static final EntityDataAccessor<Float> HP=SynchedEntityData.defineId(BarricadeEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> RALLY=SynchedEntityData.defineId(BarricadeEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SOURCE_STABLE=SynchedEntityData.defineId(BarricadeEntity.class,EntityDataSerializers.BOOLEAN);
    public UUID owner;
    boolean bastion;
    final java.util.Set<UUID> sourceAudience=new java.util.HashSet<>();
    private int sourceOwnerId=-1,sourceLifetime=AbilityRules.LIFETIME;
    private long sourceHash,sourceCast,sourceBirth,sourceDeadline;
    public int sourceOwnerId(){return sourceOwnerId;}
    public long sourceHash(){return sourceHash;}
    public long sourceCast(){return sourceCast;}
    public long sourceBirth(){return sourceBirth;}
    public long sourceDeadline(){return sourceDeadline;}
    void bindSourceLifecycle(int ownerId,long hash,long cast,int duration){
        if(sourceCast!=0||level().isClientSide||duration<1||duration>1200)throw new IllegalStateException("Barricade lifecycle may be bound once by its real server placement");
        var source=NativeTitanBarricadeSources.of(hash);
        arcField=source!=null&&source.element()==GuardianElement.ARC;
        sourceOwnerId=ownerId;sourceHash=hash;sourceCast=cast;sourceLifetime=duration;
        sourceBirth=level().getGameTime();sourceDeadline=sourceBirth+duration;
        entityData.set(SOURCE_STABLE,NativeBarricadeGeometry.supports(hash));refreshBox();
    }
    // Retain only targets actually diverted by this wall. A mob changing
    // targets on its own must never be reset by an unrelated retirement.
    private final java.util.Map<Mob,LivingEntity> diverted=new java.util.IdentityHashMap<>();
    private boolean arcField;
    private final java.util.Map<UUID,Integer> lastContactDamage=new java.util.HashMap<>();
    public BarricadeEntity(EntityType<? extends BarricadeEntity> type,Level level){super(type,level);setNoGravity(true);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(HP,AbilityRules.HEALTH);b.define(RALLY,false);b.define(SOURCE_STABLE,false);}
    public boolean rally(){return entityData!=null&&entityData.get(RALLY);}
    /** Paid source-owned basic barricades use their shared indexed render-surface MC bridge. */
    public boolean nativeStableGeometryEnabled(){return entityData!=null&&entityData.get(SOURCE_STABLE);}
    private long stableGeometryHash(){return rally()?NativeBarricadeGeometry.RALLY:NativeBarricadeGeometry.TOWER;}
    public void setRally(boolean rally){entityData.set(RALLY,rally);refreshBox();}
    public double wallWidth(){return nativeStableGeometryEnabled()?NativeBarricadeGeometry.localBounds(stableGeometryHash()).getXsize():rally()?BarricadeGeometry.RALLY_WIDTH:3;}
    public double wallHeight(){return nativeStableGeometryEnabled()?NativeBarricadeGeometry.localBounds(stableGeometryHash()).maxY:rally()?1.05:2;}
    @Override public EntityDimensions getDimensions(Pose pose){return EntityDimensions.scalable((float)wallWidth(),(float)wallHeight());}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if(RALLY.equals(key)||SOURCE_STABLE.equals(key)){refreshDimensions();refreshBox();}
    }
    @Override protected AABB makeBoundingBox() {
        // setPos/movement must not restore the registered 3x2 towering-box dimensions.
        return nativeStableGeometryEnabled()?NativeBarricadeGeometry.bounds(stableGeometryHash(),position(),getYRot())
            :BarricadeGeometry.slice(position(),getYRot(),-wallWidth()/2,wallWidth()/2,wallHeight());
    }
    public java.util.Optional<Vec3> clip(Vec3 from,Vec3 to){return nativeStableGeometryEnabled()
        ?NativeBarricadeGeometry.clip(stableGeometryHash(),position(),getYRot(),from,to):rally()
        ?BarricadeGeometry.clipRally(position(),getYRot(),from,to,wallWidth())
        :BarricadeGeometry.clip(position(),getYRot(),from,to,wallWidth(),wallHeight());}
    public float health(){return entityData.get(HP);}
    private NativeBarricadeGeometry.Surface placed;
    private Vec3 placedAt;
    private float placedYaw;
    private long placedShape;
    private NativeBarricadeGeometry.Surface placedSurface(){
        long shape=stableGeometryHash();
        if(placed==null||placedShape!=shape||placedYaw!=getYRot()||!position().equals(placedAt)){
            placed=NativeBarricadeGeometry.place(shape,position(),getYRot());
            placedAt=position();placedYaw=getYRot();placedShape=shape;
        }
        return placed;
    }
    public void refreshBox(){setBoundingBox(nativeStableGeometryEnabled()&&!level().isClientSide
            ?placedSurface().bounds():makeBoundingBox());}
    public boolean touches(AABB body,Vec3 previousCenter){return nativeStableGeometryEnabled()
            ?NativeBarricadeGeometry.touches(placedSurface(),body,previousCenter)
            :BarricadeGeometry.touches(position(),getYRot(),body,previousCenter,wallWidth(),wallHeight(),rally());}
    @Override public boolean isPickable(){return true;}
    // Movement passes through; isPickable and explicit traces still intercept projectiles.
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public boolean canCollideWith(Entity other){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean hurt(DamageSource source,float amount) {
        if(level().isClientSide||!isAlive()||!Float.isFinite(amount)||amount<=0)return false;
        amount=com.atlanticpho.destiny2mod.armor.TechsecEffect.constructDamage(source,amount);
        amount=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.constructHit(source,this,amount);
        entityData.set(HP,Math.max(0,health()-amount));
        NativeBarricadeEvents.hurt(this);
        if(health()<=0){
            // Use the construct's paid source item, not the owner's current element.
            // Arc break audio remains absent until its own original event is bound.
            var boundSource=NativeTitanBarricadeSources.of(sourceHash);
            if(boundSource==null||boundSource.element()!=GuardianElement.ARC)
                level().playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.GLASS_BREAK,net.minecraft.sounds.SoundSource.PLAYERS,.7f,.7f);
            discard();
        }
        return true;
    }
    /** MC bridge expressed in wall space. Only actual friendly, deployed
     * Arc walls grant cover, independently of the currently selected skill. */
    private boolean behind(net.minecraft.world.entity.player.Player player){
        return arcField&&behindDeployedWall(player);
    }
    boolean behindDeployedWall(net.minecraft.world.entity.player.Player player){
        if(!isAlive()||level().getGameTime()>=sourceDeadline||!player.isAlive()||player.isSpectator())return false;
        Vec3 local=BarricadeGeometry.local(player.position(),position(),getYRot());
        if(local.z>=0||local.z< -3||Math.abs(local.x)>wallWidth()*.5||Math.abs(local.y)>1)return false;
        Vec3 chest=player.getBoundingBox().getCenter();
        return level().clip(new net.minecraft.world.level.ClipContext(chest,position().add(0,.75,0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,player)).getType()==HitResult.Type.MISS;
    }
    public static boolean rallyCover(net.minecraft.server.level.ServerPlayer player){return cover(player,false);}
    public static boolean keepCover(net.minecraft.server.level.ServerPlayer player){return cover(player,true);}
    private static boolean cover(net.minecraft.server.level.ServerPlayer player,boolean keep){
        for(var wall:player.level().getEntitiesOfClass(BarricadeEntity.class,player.getBoundingBox().inflate(4),b->keep||b.rally())){
            if(!wall.behind(player)||wall.owner==null)continue;
            var caster=player.level().getPlayerByUUID(wall.owner);
            if(caster instanceof net.minecraft.server.level.ServerPlayer p&&caster.isAlive()&&(caster==player||caster.isAlliedTo(player))
                &&(!keep||ArcPassives.has(p,ArcPassives.KEEP)))return true;
        }
        return false;
    }
    private boolean canDivert(Mob mob,net.minecraft.world.entity.player.Player caster){
        if(mob.level()!=level()||!mob.isAlive()||mob.isRemoved()||mob.distanceToSqr(this)>16*16
            ||!mob.canAttack(caster)||mob.isAlliedTo(caster)||!mob.hasLineOfSight(caster))return false;
        return BarricadeGeometry.local(mob.position(),position(),getYRot()).z>0;
    }
    private void releaseTargets(boolean covered){
        if(diverted.isEmpty())return;
        var it=diverted.entrySet().iterator();
        while(it.hasNext()){
            var pair=it.next();var mob=pair.getKey();var old=pair.getValue();
            var current=mob.getTarget();
            if(current==null||!current.getUUID().equals(owner)||!mob.isAlive()||mob.isRemoved()||mob.level()!=level()){it.remove();continue;}
            if(covered&&current instanceof net.minecraft.world.entity.player.Player p&&canDivert(mob,p))continue;
            it.remove();
            mob.setTarget(old!=null&&old.isAlive()&&old.level()==level()&&mob.canAttack(old)?old:null);
        }
    }
    @Override public void tick() {
        super.tick();refreshBox();
        if(!level().isClientSide) {
            var player=owner==null?null:level().getPlayerByUUID(owner);
            if((sourceCast>0?level().getGameTime()>=sourceDeadline:tickCount>=sourceLifetime)||player==null||!player.isAlive()
                ||player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN){discard();return;}
            var server=(net.minecraft.server.level.ServerLevel)level();
            boolean covered=behind(player);
            releaseTargets(covered);
            if(covered)for(var mob:server.getEntitiesOfClass(Mob.class,getBoundingBox().inflate(16))){
                if(mob instanceof net.minecraft.world.entity.monster.Enemy&&!mob.isSpectator()&&!player.isAlliedTo(mob)
                        &&mob.getTarget()!=player&&canDivert(mob,player)){
                    var previousTarget=mob.getTarget();
                    mob.setTarget(player);
                    if(mob.getTarget()==player)diverted.put(mob,previousTarget);
                }
            }
        }
    }
    private static final java.util.Map<Level,java.util.Set<BarricadeEntity>> deployed=new java.util.IdentityHashMap<>();
    static void discardOwned(net.minecraft.server.level.ServerPlayer owner){
        var retiring=new java.util.ArrayList<BarricadeEntity>();
        for(var entry:deployed.entrySet())if(entry.getKey().getServer()==owner.getServer())
            for(var wall:entry.getValue())if(owner.getUUID().equals(wall.owner))retiring.add(wall);
        retiring.forEach(BarricadeEntity::discard);
    }
    @net.neoforged.bus.api.SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void join(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(!event.getLevel().isClientSide&&event.getEntity() instanceof BarricadeEntity wall)
            deployed.computeIfAbsent(event.getLevel(),ignored->new java.util.HashSet<>()).add(wall);
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(!event.getLevel().isClientSide&&event.getEntity() instanceof BarricadeEntity wall)
            deployed.computeIfPresent(event.getLevel(),(level,walls)->{walls.remove(wall);return walls.isEmpty()?null:walls;});
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        if(!event.getLevel().isClientSide())deployed.remove(event.getLevel());
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void contact(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof LivingEntity target)||target.level().isClientSide||!deployed.containsKey(target.level())
                ||!target.isAlive()||target.isSpectator())return;
        var box=target.getBoundingBox();
        var delta=new Vec3(target.xo-target.getX(),target.yo-target.getY(),target.zo-target.getZ());
        var previous=box.getCenter().add(delta);
        for(var wall:target.level().getEntitiesOfClass(BarricadeEntity.class,box.expandTowards(delta).inflate(1e-6)))
            wall.contact(target,box,previous);
    }
    private void contact(LivingEntity target,AABB box,Vec3 previous){
        if(isRemoved()||owner==null||(sourceCast>0?level().getGameTime()>=sourceDeadline:tickCount>=sourceLifetime)
                ||tickCount-lastContactDamage.getOrDefault(target.getUUID(),-10)<10)return;
        var player=level().getPlayerByUUID(owner);
        if(player==null||!player.isAlive()||target==player||player.isAlliedTo(target)
                ||player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN
                ||target instanceof net.minecraft.world.entity.player.Player other&&!player.canHarmPlayer(other))return;
        if(touches(box,previous)&&target.hurt(damageSources().indirectMagic(this,player),4f))
            lastContactDamage.put(target.getUUID(),tickCount);
    }
    // Temporary constructs deliberately expire after a chunk reload instead of persisting offline.
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override public void remove(RemovalReason reason){
        if(!isRemoved()){releaseTargets(false);NativeBarricadeEvents.removed(this);}
        super.remove(reason);
    }
    public static EntityHitResult trace(Level level,Vec3 from,Vec3 to) {
        BarricadeEntity nearest=null;Vec3 point=null;double distance=Double.MAX_VALUE;
        for(var wall:level.getEntitiesOfClass(BarricadeEntity.class,new AABB(from,to).inflate(.2),Entity::isAlive)) {
            var hit=wall.clip(from,to);
            if(hit.isPresent()&&from.distanceToSqr(hit.get())<distance){distance=from.distanceToSqr(hit.get());nearest=wall;point=hit.get();}
        }
        return nearest==null?null:new EntityHitResult(nearest,point);
    }
    public static double tracerRange(Level level,Vec3 from,Vec3 direction,double range) {
        var hit=trace(level,from,from.add(direction.scale(range)));
        return hit==null?range:from.distanceTo(hit.getLocation());
    }
}
