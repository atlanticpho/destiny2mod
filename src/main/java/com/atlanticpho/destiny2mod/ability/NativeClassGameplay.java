package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.SolarRiftLifecyclePacket;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Server class abilities for source-bound casts. Ticks, movement and damage
 * scaling are explicit MC adapters; visual events carry no substitute particles. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeClassGameplay {
    public enum Mode { TOWERING, RALLY, HEALING_RIFT, EMPOWERING_RIFT, ACROBAT, PHOENIX }
    public record Profile(long inventoryHash,GuardianClass guardianClass,GuardianElement element,Mode mode,
        int releaseTick,int cooldownTicks,int durationTicks,double radius,float healing,int buffTicks,double weaponMultiplier,
        int motionTimeout,double horizontalSpeed,double launchSpeed,double diveSpeed) {}
    private static final class Profiles {static final Map<Long,Profile> VALUES=load();}
    public static Profile profile(long inventoryHash){return Profiles.VALUES.get(inventoryHash);}
    public static Collection<Profile> profiles(){return Profiles.VALUES.values();}
    private static Map<Long,Profile> load(){
        var result=new LinkedHashMap<Long,Profile>();
        try(var stream=NativeClassGameplay.class.getResourceAsStream("/data/destiny2mod/guardian_native_class_gameplay.json")){
            if(stream==null)throw new IllegalStateException("Missing native class gameplay adapters");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                for(var raw:root.getAsJsonArray("entries")){
                    var row=raw.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();
                    var kind=GuardianClass.valueOf(row.get("character_class").getAsString().toUpperCase(Locale.ROOT));
                    var element=GuardianElement.byId(row.get("element").getAsString()).orElseThrow();
                    var mode=Mode.valueOf(row.get("mode").getAsString().toUpperCase(Locale.ROOT));
                    int release=row.get("release_tick").getAsInt(),cooldown=row.get("cooldown_ticks").getAsInt();
                    int duration=row.get("duration_ticks").getAsInt(),buff=row.get("buff_ticks").getAsInt(),timeout=row.get("motion_timeout_ticks").getAsInt();
                    double radius=row.get("radius").getAsDouble(),multiplier=row.get("weapon_multiplier").getAsDouble();
                    float healing=row.get("healing_per_pulse").getAsFloat();
                    double horizontal=row.get("horizontal_speed").getAsDouble(),launch=row.get("launch_speed").getAsDouble(),dive=row.get("dive_speed").getAsDouble();
                    var profile=new Profile(hash,kind,element,mode,release,cooldown,duration,radius,healing,buff,multiplier,timeout,horizontal,launch,dive);
                    result.put(hash,profile);
                }
            }
        }catch(java.io.IOException ex){throw new IllegalStateException("Cannot load native class gameplay",ex);}
        return Map.copyOf(result);
    }
    private static boolean belongs(ServerPlayer owner,ServerLevel level,Profile profile){
        var loadout=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&!owner.isSpectator()&&owner.serverLevel()==level&&GuardianPlayerInstances.canPublish(owner)
            &&loadout.guardianClass()==profile.guardianClass()&&loadout.element()==profile.element()
            &&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==profile.guardianClass();
    }
    private static boolean canMove(ServerPlayer owner){return !owner.isPassenger()&&!owner.isSleeping()&&!owner.isFallFlying()
        &&!owner.getAbilities().flying&&!owner.isInWaterOrBubble()&&!owner.isInLava();}
    public static boolean ready(ServerPlayer owner,Profile profile){
        if(profile==null||!belongs(owner,owner.serverLevel(),profile)||!canMove(owner)||SourcePerkBridge.suppressed(owner)
            ||owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())!=0||MOTIONS.containsKey(owner))return false;
        if(profile.mode()==Mode.PHOENIX)return !owner.onGround();
        if(!owner.onGround())return false;
        return switch(profile.mode()){
            case TOWERING,RALLY->GuardianAbilities.placement(owner,profile.mode()==Mode.RALLY)!=null;
            default->true;
        };
    }
    public static void spend(ServerPlayer owner,Profile profile){
        if(!ready(owner,profile))return;
        owner.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),profile.cooldownTicks());
        SourcePerkBridge.abilityUsed(owner,"class",SkillElementCombat.weaponElement(profile.element()));
        ArmorEffects.classCast(owner);
    }
    private static final Map<ServerPlayer,LinkedHashSet<Long>> RELEASES=new WeakHashMap<>();
    private record Rift(ServerPlayer owner,ServerLevel level,Profile profile,Vec3 position,long started,long until,long effectId,long castIdentity,Set<UUID> audience) {}
    private record BuffGrant(ServerLevel level,Profile profile,long until,double multiplier) {}
    private static final class Empower {
        final Map<ServerPlayer,BuffGrant> grants=new WeakHashMap<>();
        long externalUntil,publishedUntil;
        Empower(LivingEntity target){externalUntil=publishedUntil=target.getPersistentData().getLong("d2_empowered_until");}
    }
    private static final Map<ServerPlayer,Rift> RIFTS=new WeakHashMap<>();
    private static final Map<LivingEntity,Empower> EMPOWERED=new WeakHashMap<>();
    private static final Map<ServerPlayer,Map<ServerPlayer,BuffGrant>> RADIANT=new WeakHashMap<>();
    private static final Map<ServerPlayer,List<BarricadeEntity>> BARRIERS=new WeakHashMap<>();
    private static final class Motion {
        final ServerPlayer owner;final ServerLevel level;final Profile profile;final Vec3 direction;final double startY;int age;double vertical;boolean departed;
        Motion(ServerPlayer owner,Profile profile){this.owner=owner;level=owner.serverLevel();this.profile=profile;
            startY=owner.getY();
            double yaw=Math.toRadians(owner.getYRot());direction=new Vec3(Math.sin(yaw),0,-Math.cos(yaw));
            vertical=profile.mode()==Mode.ACROBAT?profile.launchSpeed():-profile.diveSpeed();departed=profile.mode()==Mode.PHOENIX;}
    }
    private static final Map<ServerPlayer,Motion> MOTIONS=new WeakHashMap<>();
    public static void release(ServerPlayer owner,long hash,long castIdentity){
        var profile=profile(hash);if(profile==null||castIdentity<=0||!belongs(owner,owner.serverLevel(),profile)||SourcePerkBridge.suppressed(owner))return;
        var seen=RELEASES.computeIfAbsent(owner,k->new LinkedHashSet<>());if(!seen.add(castIdentity))return;
        while(seen.size()>64)seen.remove(seen.iterator().next());
        switch(profile.mode()){
            case TOWERING,RALLY->{
                if(!owner.onGround())return;
                var barrier=GuardianAbilities.placement(owner,profile.mode()==Mode.RALLY);if(barrier==null)return;
                barrier.owner=owner.getUUID();
                if(owner.serverLevel().addFreshEntity(barrier)){
                    BARRIERS.computeIfAbsent(owner,k->new ArrayList<>()).add(barrier);
                    if(profile.element()==GuardianElement.SOLAR)SolarAspects.placed(owner,barrier);
                    if(profile.element()==GuardianElement.VOID)VoidPassives.bastionCast(owner,barrier);
                    if(NativeTitanBarricadeSources.supports(hash))NativeBarricadeEvents.placed(owner,hash,castIdentity,barrier,profile.durationTicks());
                    // Emit only after the server has actually placed the construct.
                    // Native layers select this MC event explicitly by inventory hash.
                    GuardianElementFx.send(owner,profile.inventoryHash(),profile.element(),"impact",barrier.position(),
                        owner.getLookAngle(),0,1,GuardianElementFx.nextId());
                    if(profile.element()!=GuardianElement.VOID)owner.level().playSound(null,barrier.blockPosition(),SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,.5f,1.3f);
                }
            }
            case HEALING_RIFT,EMPOWERING_RIFT->{
                if(!owner.onGround())return;
                long now=owner.level().getGameTime();
                var rift=new Rift(owner,owner.serverLevel(),profile,owner.position(),now,now+profile.durationTicks(),GuardianElementFx.nextId(),castIdentity,new HashSet<>());
                var previous=RIFTS.get(owner);if(previous!=null)retire(previous);
                RIFTS.put(owner,rift);pulse(rift);
                if(profile.element()==GuardianElement.VOID)VoidSoul.create(owner,castIdentity,profile.mode()==Mode.HEALING_RIFT,rift.until());
                if(sharedRift(rift))SolarRiftLifecyclePacket.publish(owner,rift.level(),riftPacket(rift,SolarRiftLifecyclePacket.DEPLOY,now),rift.audience());
                GuardianElementFx.send(owner,profile.inventoryHash(),profile.element(),"field_start",rift.position(),Vec3.ZERO,(float)profile.radius(),profile.durationTicks(),rift.effectId());
                if(profile.element()!=GuardianElement.VOID)owner.level().playSound(null,owner.blockPosition(),SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,.55f,.9f);
            }
            case ACROBAT,PHOENIX->{
                if(!canMove(owner)||profile.mode()==Mode.PHOENIX&&owner.onGround()||profile.mode()==Mode.ACROBAT&&!owner.onGround())return;
                if(profile.mode()==Mode.PHOENIX&&SolarPassives.heat(owner))SolarPassives.restore(owner,owner,50,2);
                MOTIONS.put(owner,new Motion(owner,profile));owner.setSprinting(false);
            }
        }
    }
    private static boolean ally(ServerPlayer owner,LivingEntity target){
        return target.isAlive()&&!target.isSpectator()&&(target==owner||owner.isAlliedTo(target)
            ||target instanceof Player player&&(!owner.canHarmPlayer(player)||!owner.server.isPvpAllowed()));
    }
    private static List<LivingEntity> allies(ServerPlayer owner,Vec3 origin,double radius){
        double diameter=2d*radius;
        return owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(origin,diameter,diameter,diameter),
            target->ally(owner,target)&&target.getBoundingBox().distanceToSqr(origin)<=radius*radius
                &&MeleeCombat.visible(owner,origin.add(0,.2,0),target.getBoundingBox().getCenter()));
    }
    static boolean empoweringCredit(ServerPlayer killer,LivingEntity target){
        for(var f:RIFTS.values()){
            var p=f.profile();
            if(p.mode()!=Mode.EMPOWERING_RIFT||p.element()!=GuardianElement.SOLAR
                ||f.level()!=target.level()||f.level()!=killer.level()||f.until()<=f.level().getGameTime()
                ||!belongs(f.owner(),f.level(),p)||!ally(f.owner(),killer)||target==killer||killer.isAlliedTo(target))continue;
            if(target.getBoundingBox().distanceToSqr(f.position())<=p.radius()*p.radius()
                &&MeleeCombat.visible(f.owner(),f.position().add(0,.2,0),target.getBoundingBox().getCenter()))return true;
        }
        return false;
    }
    private static void pulse(Rift rift){
        var owner=rift.owner();long now=rift.level().getGameTime();
        for(var target:allies(owner,rift.position(),rift.profile().radius())){
            if(rift.profile().mode()==Mode.HEALING_RIFT)SourceHealing.heal(owner,target,rift.profile().healing());
            else{
                long until=now+rift.profile().buffTicks();
                // Track every source even when another grant/external buff is
                // longer. Removing its last writer must reveal the next grant.
                var state=EMPOWERED.computeIfAbsent(target,Empower::new);
                state.grants.put(owner,new BuffGrant(rift.level(),rift.profile(),until,rift.profile().weaponMultiplier()));
                refreshEmpower(target,state);
                if(rift.profile().element()==GuardianElement.SOLAR&&target instanceof ServerPlayer recipient)
                    SolarPassives.empower(recipient,now);
            }
        }
    }
    private static void landed(Motion motion){
        var owner=motion.owner;var profile=motion.profile;
        for(var target:allies(owner,owner.position(),profile.radius())){
            if(profile.mode()==Mode.PHOENIX){
                SourceHealing.heal(owner,target,profile.healing());
                if(target instanceof ServerPlayer player)SolarPassives.aided(owner,player);
            }
            else if(target instanceof ServerPlayer player){
                long until=owner.level().getGameTime()+SolarPassives.duration(player,profile.buffTicks());
                SolarPassives.aided(owner,player);
                RADIANT.computeIfAbsent(player,k->new WeakHashMap<>()).put(owner,new BuffGrant(motion.level,profile,until,profile.weaponMultiplier()));
            }
        }
        if(profile.mode()==Mode.PHOENIX&&SolarPassives.heat(owner))
            for(var mob:SolarPassives.enemies(owner,owner.position(),profile.radius()))
                SkillElementCombat.scorch(owner,mob,40,ArmorStat.CLASS);
        GuardianElementFx.send(owner,profile.inventoryHash(),profile.element(),"impact",owner.position(),owner.getLookAngle(),(float)profile.radius(),1,GuardianElementFx.nextId());
        owner.level().playSound(null,owner.blockPosition(),SoundEvents.BEACON_POWER_SELECT,SoundSource.PLAYERS,.5f,1.2f);
    }
    private static void step(Motion motion){
        var owner=motion.owner;var profile=motion.profile;
        if(!belongs(owner,motion.level,profile)||!canMove(owner)||SourcePerkBridge.suppressed(owner)||motion.age++>=profile.motionTimeout()){
            MOTIONS.remove(owner);stopMotion(owner);return;
        }
        if(motion.departed&&motion.age>1&&owner.onGround()){
            MOTIONS.remove(owner);stopMotion(owner);landed(motion);return;
        }
        double horizontal=profile.mode()==Mode.ACROBAT&&motion.age<=8?profile.horizontalSpeed():0;
        Vec3 delta=motion.direction.scale(horizontal).add(0,motion.vertical,0),destination=owner.position().add(delta);
        if(!owner.level().hasChunkAt(BlockPos.containing(destination))||!owner.level().getWorldBorder().isWithinBounds(owner.getBoundingBox().move(delta))){
            MOTIONS.remove(owner);stopMotion(owner);return;
        }
        owner.move(MoverType.SELF,delta);
        if(owner.getY()>motion.startY+.04)motion.departed=true;
        owner.fallDistance=0;owner.setDeltaMovement(Vec3.ZERO);owner.hurtMarked=true;
        owner.connection.teleport(owner.getX(),owner.getY(),owner.getZ(),owner.getYRot(),owner.getXRot());
        owner.connection.send(new ClientboundSetEntityMotionPacket(owner));
        motion.vertical=profile.mode()==Mode.PHOENIX?-profile.diveSpeed():Math.max(-profile.diveSpeed(),motion.vertical-.08);
        if(motion.departed&&owner.onGround()&&motion.age>1){MOTIONS.remove(owner);stopMotion(owner);landed(motion);}
        else if(!motion.departed&&motion.age>=8){MOTIONS.remove(owner);stopMotion(owner);}
    }
    private static void stopMotion(ServerPlayer owner){
        if(owner.isRemoved())return;owner.setDeltaMovement(Vec3.ZERO);owner.hurtMarked=true;
        owner.connection.send(new ClientboundSetEntityMotionPacket(owner));
    }
    private static boolean validGrant(ServerPlayer owner,LivingEntity target,BuffGrant grant){
        return target.isAlive()&&!target.isRemoved()&&target.level()==grant.level()
            &&target.level().getGameTime()<grant.until()&&belongs(owner,grant.level(),grant.profile());
    }
    /** Reconcile only the deadline last published by this service. An external
     * writer remains independent and is restored when the last skill leaves. */
    private static boolean refreshEmpower(LivingEntity target,Empower state){
        long current=target.getPersistentData().getLong("d2_empowered_until");
        if(current!=state.publishedUntil)state.externalUntil=current;
        state.grants.entrySet().removeIf(e->!validGrant(e.getKey(),target,e.getValue()));
        long until=state.externalUntil;
        for(var grant:state.grants.values())until=Math.max(until,grant.until());
        if(until>target.level().getGameTime()){if(current!=until)target.getPersistentData().putLong("d2_empowered_until",until);}
        else if(current==state.publishedUntil)target.getPersistentData().remove("d2_empowered_until");
        state.publishedUntil=until>target.level().getGameTime()?until:0;
        return !state.grants.isEmpty();
    }
    public static double radiantMultiplier(ServerPlayer player){
        double passive=SolarPassives.radiantMultiplier(player);
        var grants=RADIANT.get(player);if(grants==null)return passive;
        grants.entrySet().removeIf(e->!validGrant(e.getKey(),player,e.getValue()));
        if(grants.isEmpty()){RADIANT.remove(player);return passive;}
        double multiplier=passive;
        for(var grant:grants.values())multiplier=Math.max(multiplier,grant.multiplier());
        return multiplier;
    }
    static void extendRadiance(ServerPlayer player,long now){
        var grants=RADIANT.get(player);
        if(grants!=null)grants.replaceAll((caster,g)->g.until()<=now?g:
            new BuffGrant(g.level(),g.profile(),SolarPassives.extend(g.until(),now),g.multiplier()));
    }
    public static boolean radiant(ServerPlayer player){return radiantMultiplier(player)>1;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void radiantDamage(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getSource() instanceof ShotContext.GunDamageSource)||!(event.getSource().getEntity() instanceof ServerPlayer player))return;
        double multiplier=Math.max(radiantMultiplier(player),Math.max(NativeMeleeStatuses.radiantMultiplier(player),NativeRoamingSupers.weaponMultiplier(player)));
        // One handler applies the strongest live grant. Separate per-source
        // listeners would multiply Light Knife and Well/Song in either order.
        // ArmorEffects has already applied Empowering Rift's existing 1.2.
        double existing=player.getPersistentData().getLong("d2_empowered_until")>player.level().getGameTime()?1.2:1;
        event.setAmount((float)(event.getAmount()*Math.max(existing,multiplier)/existing));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer owner))return;
        var rift=RIFTS.get(owner);
        if(rift!=null){
            if(!belongs(owner,rift.level(),rift.profile())||owner.level().getGameTime()>=rift.until())retire(rift);
            else{
                if(owner.level().getGameTime()>rift.started()&&(owner.level().getGameTime()-rift.started())%10==0)pulse(rift);
                if(rift.profile().element()==GuardianElement.VOID)VoidSoul.tick(owner,rift.castIdentity());
            }
        }
        var motion=MOTIONS.get(owner);if(motion!=null)step(motion);
        var barriers=BARRIERS.get(owner);
        if(barriers!=null){
            barriers.removeIf(Entity::isRemoved);
            for(var barrier:barriers)if(barrier.bastion)VoidPassives.bastionPulse(owner,barrier);
            if(barriers.isEmpty())BARRIERS.remove(owner);
        }
            }
    @SubscribeEvent public static void expireGrants(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        RADIANT.entrySet().removeIf(e->{e.getValue().entrySet().removeIf(g->!validGrant(g.getKey(),e.getKey(),g.getValue()));return e.getValue().isEmpty();});
        EMPOWERED.entrySet().removeIf(e->!refreshEmpower(e.getKey(),e.getValue()));
    }
    /** Lifecycle cleanup only. A normal body-animation end leaves a placed
     * Rift or an already released landing motion running until its own end. */
    private static boolean sharedRift(Rift rift){
        long hash=rift.profile().inventoryHash();
        return switch(rift.profile().element()){
            case SOLAR -> hash==SolarRiftLifecyclePacket.HEALING||hash==SolarRiftLifecyclePacket.EMPOWERING;
            case VOID -> SolarRiftLifecyclePacket.voidRift(hash);
            default -> false; // Arc fields have their own authoritative deployment.
        };
    }
    private static SolarRiftLifecyclePacket riftPacket(Rift rift,int phase,long published){
        return new SolarRiftLifecyclePacket(phase,rift.owner().getId(),rift.owner().getUUID(),rift.profile().inventoryHash(),
            rift.castIdentity(),rift.effectId(),rift.started(),published,rift.until(),rift.position());
    }
    private static void retire(Rift rift){
        if(!RIFTS.remove(rift.owner(),rift))return;
        if(rift.profile().element()==GuardianElement.VOID)VoidSoul.retire(rift.owner(),rift.castIdentity());
        if(sharedRift(rift))SolarRiftLifecyclePacket.publish(rift.owner(),rift.level(),riftPacket(rift,SolarRiftLifecyclePacket.STOP,rift.level().getGameTime()),rift.audience());
        GuardianElementFx.send(rift.owner(),rift.profile().inventoryHash(),rift.profile().element(),"field_stop",rift.position(),Vec3.ZERO,(float)rift.profile().radius(),0,rift.effectId());
    }
    @SubscribeEvent public static void fieldChunk(net.neoforged.neoforge.event.level.ChunkWatchEvent.Sent event){
        var viewer=event.getPlayer();
        long now=event.getLevel().getGameTime();
        for(var rift:RIFTS.values()){
            if(rift.level()!=event.getLevel()||!sharedRift(rift)||now>=rift.until()
                    ||event.getPos().x!=(net.minecraft.util.Mth.floor(rift.position().x)>>4)
                    ||event.getPos().z!=(net.minecraft.util.Mth.floor(rift.position().z)>>4))continue;
            rift.audience().add(viewer.getUUID());
            NetworkHandler.sendToClientPlayer(riftPacket(rift,SolarRiftLifecyclePacket.DEPLOY,now),viewer);
        }
    }
    @SubscribeEvent public static void trackRift(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(!(event.getEntity() instanceof ServerPlayer viewer)||!(event.getTarget() instanceof ServerPlayer owner))return;
        var rift=RIFTS.get(owner);if(rift==null||!sharedRift(rift)||!belongs(owner,rift.level(),rift.profile()))return;
        long now=rift.level().getGameTime();if(now>=rift.until())return;
        rift.audience().add(viewer.getUUID());
        NetworkHandler.sendToClientPlayer(riftPacket(rift,SolarRiftLifecyclePacket.DEPLOY,now),viewer);
    }
    static void retireBastion(ServerPlayer owner){
        var walls=BARRIERS.get(owner);
        if(walls!=null)for(var wall:walls)wall.bastion=false;
    }
    public static void clear(ServerPlayer owner){
        var rift=RIFTS.get(owner);if(rift!=null)retire(rift);RELEASES.remove(owner);if(MOTIONS.remove(owner)!=null)stopMotion(owner);
        var barriers=BARRIERS.remove(owner);if(barriers!=null)barriers.forEach(Entity::discard);
        RADIANT.entrySet().removeIf(e->{e.getValue().remove(owner);e.getValue().entrySet().removeIf(g->!validGrant(g.getKey(),e.getKey(),g.getValue()));return e.getValue().isEmpty();});
        EMPOWERED.entrySet().removeIf(e->{
            e.getValue().grants.remove(owner);return !refreshEmpower(e.getKey(),e.getValue());
        });
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){
        EMPOWERED.forEach((target,state)->{state.grants.clear();refreshEmpower(target,state);});
        RIFTS.clear();MOTIONS.clear();RELEASES.clear();RADIANT.clear();EMPOWERED.clear();BARRIERS.clear();
    }
    private NativeClassGameplay(){}
}
