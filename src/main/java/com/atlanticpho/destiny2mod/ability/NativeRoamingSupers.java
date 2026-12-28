package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket;
import com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Fourteen catalog supers, with explicitly MC-owned controls, numbers, collision
 * and clocks. Source cast clips remain independent of these gameplay adapters.
 * No aspect/fragment or original projectile/VFX completeness is asserted. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeRoamingSupers {
    /** MC player-scale tuning, separate from native cast639C and projectile speed. */
    public record PlayerMovement(double speedBonus,double jumpBonus) {}
    private static final PlayerMovement NO_PLAYER_MOVEMENT=new PlayerMovement(0,0);
    private static final Map<Long,ResourceLocation> ROAMING_MOVEMENT=Map.of(
        4260353952L,ResourceLocation.parse("destiny2mod:sentinel_shield_movement"),
        1656118680L,ResourceLocation.parse("destiny2mod:nova_warp_movement"),
        NativeSolarSuperMovement.HAMMER_OF_SOL,ResourceLocation.parse("destiny2mod:hammer_of_sol_movement"),
        NativeSolarSuperMovement.BURNING_MAUL,ResourceLocation.parse("destiny2mod:burning_maul_movement"));
    public record Profile(long inventoryHash,GuardianClass kind,GuardianElement element,String behaviour,
        int releaseTick,int durationTicks,int primaryCooldown,int secondaryCooldown,int primaryCost,int secondaryCost,
        float damage,float heavyDamage,double radius,double range,double speed,int flightTicks,double gravity,int projectiles,int ammo,
        int freezeTicks,int scorchStacks,int volatileTicks,float healPerPulse,double weaponMultiplier,double resistance,
        float fieldHealth,double teleportRange,int chargeTicks,int crystalCount,int crystalLifetimeTicks,float crystalHealth,float shatterDamage,
        PlayerMovement playerMovement) {}
    /** Source identity is the normal cast identity; eventId is the FX lifecycle ID.
     * Field supers allow ordinary weapons and publish zero SUPER_ACTIVE. */
    public enum VoidAction {
        NONE, SLASH, BACKHAND, UPPERCUT, AERIAL_SLASH, AERIAL_HEAVY,
        BASH, SWEEP, FINISHER, AIR_BASH, AIR_FINISHER, GUARD, THROW,
        CHARGE, BURST, WARP_FORWARD, WARP_BACK, WARP_LEFT, WARP_RIGHT, QUAKE_STRIKE, QUAKE_SLAM, QUAKE_AIR_STRIKE, QUAKE_AIR_SLAM, WRATH_FIRE, WRATH_SHATTER, QUAKE_END
    }
    public record State(long inventoryHash,long castIdentity,int remainingTicks,int maximumTicks,boolean blocking,
        boolean charging,String behaviour,int ammo,long eventId,long chargeStart,VoidAction action,long actionStart) {}
    private static final class Profiles { static final Map<Long,Profile> VALUES=load(); }
    public static Profile profile(long hash){return Profiles.VALUES.get(hash);}
    public static Collection<Profile> profiles(){return Profiles.VALUES.values();}
    private static Map<Long,Profile> load(){
        var result=new LinkedHashMap<Long,Profile>();
        try(var stream=NativeRoamingSupers.class.getResourceAsStream("/data/destiny2mod/guardian_native_roaming_supers.json")){
            if(stream==null)throw new IllegalStateException("Missing MC roaming super adapters");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                for(var value:root.getAsJsonArray("entries")){
                    var r=value.getAsJsonObject();
                    var p=new Profile(r.get("inventory_hash").getAsLong(),GuardianClass.valueOf(r.get("character_class").getAsString().toUpperCase(Locale.ROOT)),
                        GuardianElement.byId(r.get("element").getAsString()).orElseThrow(),r.get("behaviour").getAsString(),
                        i(r,"release_tick"),i(r,"duration_ticks"),i(r,"primary_cooldown_ticks"),i(r,"secondary_cooldown_ticks"),i(r,"primary_energy_ticks"),i(r,"secondary_energy_ticks"),
                        f(r,"damage"),f(r,"heavy_damage"),d(r,"radius"),d(r,"range"),r.has("source_projectile_speed")?NativeSkillMetric.blocks(d(r,"source_projectile_speed"))/20:d(r,"speed"),i(r,"flight_ticks"),
                        r.has("source_projectile_gravity_scale")?NativeSkillMetric.projectileGravityPerTickSquared(d(r,"source_projectile_gravity_scale")):d(r,"gravity"),i(r,"projectiles"),i(r,"ammo"),
                        i(r,"freeze_ticks"),i(r,"scorch_stacks"),i(r,"volatile_ticks"),f(r,"healing_per_pulse"),d(r,"weapon_multiplier"),d(r,"resistance"),
                        f(r,"field_health"),d(r,"teleport_range"),i(r,"charge_ticks"),i(r,"crystal_count"),i(r,"crystal_lifetime_ticks"),f(r,"crystal_health"),f(r,"shatter_damage"),playerMovement(r));
                    result.put(p.inventoryHash(),p);
                }
            }
        }catch(java.io.IOException ex){throw new IllegalStateException("Cannot load roaming adapters",ex);}
        return Map.copyOf(result);
    }
    private static int i(JsonObject r,String k){return r.get(k).getAsInt();}
    private static float f(JsonObject r,String k){return r.get(k).getAsFloat();}
    private static double d(JsonObject r,String k){return r.get(k).getAsDouble();}
    private static PlayerMovement playerMovement(JsonObject row){
        if(!row.has("player_movement")){
            return NO_PLAYER_MOVEMENT;
        }
        var movement=row.getAsJsonObject("player_movement");
        var result=new PlayerMovement(d(movement,"movement_speed_bonus"),d(movement,"jump_strength_bonus"));
        return result;
    }
    private static void movementAttribute(AttributeInstance attribute,ResourceLocation id,double amount,AttributeModifier.Operation operation){
        if(attribute==null)return;
        var existing=attribute.getModifier(id);
        if(amount==0){if(existing!=null)attribute.removeModifier(id);return;}
        if(existing!=null&&existing.amount()==amount&&existing.operation()==operation)return;
        attribute.removeModifier(id);
        attribute.addTransientModifier(new AttributeModifier(id,amount,operation));
    }
    private static void playerMovement(ServerPlayer owner,long inventory,PlayerMovement movement){
        // Vanilla synchronizes these attributes to local prediction. Keep base
        // values and every unrelated armor/perk/potion modifier untouched.
        for(var entry:ROAMING_MOVEMENT.entrySet()){
            boolean selected=entry.getKey()==inventory;
            movementAttribute(owner.getAttribute(Attributes.MOVEMENT_SPEED),entry.getValue(),selected?movement.speedBonus():0,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            movementAttribute(owner.getAttribute(Attributes.JUMP_STRENGTH),entry.getValue(),selected?movement.jumpBonus():0,AttributeModifier.Operation.ADD_VALUE);
        }
    }
    private static PlayerMovement liftMovement(LivingEntity owner){
        // Lift's existing server/local prediction shares this exact caller.
        // The synced modifier is the paid-state grant; no client action can
        // create it and no native animation/pose reader advances gameplay.
        var attribute=owner.getAttribute(Attributes.JUMP_STRENGTH);
        if(attribute==null||!owner.isAlive()||owner.isRemoved())return NO_PLAYER_MOVEMENT;
        for(var entry:ROAMING_MOVEMENT.entrySet())if(attribute.getModifier(entry.getValue())!=null)return Profiles.VALUES.get(entry.getKey()).playerMovement();
        return NO_PLAYER_MOVEMENT;
    }
    public static double positiveLiftVelocityScale(LivingEntity owner){
        var movement=liftMovement(owner);var attribute=owner.getAttribute(Attributes.JUMP_STRENGTH);
        // Reuse the one configured jump increment and actual synced MC base;
        // no independent lift multiplier can drift away from the grant.
        double base=attribute==null?0:attribute.getBaseValue();
        return base>0?1+movement.jumpBonus()/base:1;
    }
    public static double liftHorizontalControlScale(LivingEntity owner){return 1+liftMovement(owner).speedBonus();}
    /** Reads actual grants/attributes/velocity only. The batch observer derives
     * acceleration from consecutive ticks; this does not advance any motion. */
    public record PlayerMovementStatus(long tick,long inventoryHash,long castIdentity,boolean paidServerCast,int remainingTicks,
        double speedBase,double speedValue,double jumpBase,double jumpValue,double ownSpeedBonus,double ownJumpBonus,
        double positiveLiftVelocityScale,double liftControlScale,Vec3 velocity,boolean onGround,boolean sprinting) {}
    public static PlayerMovementStatus playerMovementStatus(LivingEntity owner){
        long inventory=0;double speedBonus=0,jumpBonus=0;
        var speed=owner.getAttribute(Attributes.MOVEMENT_SPEED);var jump=owner.getAttribute(Attributes.JUMP_STRENGTH);
        for(var entry:ROAMING_MOVEMENT.entrySet()){
            var s=speed==null?null:speed.getModifier(entry.getValue());var j=jump==null?null:jump.getModifier(entry.getValue());
            if(s!=null||j!=null){inventory=entry.getKey();speedBonus=s==null?0:s.amount();jumpBonus=j==null?0:j.amount();break;}
        }
        var cast=owner instanceof ServerPlayer player?CASTS.get(player):null;
        boolean paid=cast!=null&&cast.p.inventoryHash()==inventory&&cast.valid();
        return new PlayerMovementStatus(owner.level().getGameTime(),inventory,paid?cast.identity:0,paid,paid?cast.remaining():0,
            speed==null?Double.NaN:speed.getBaseValue(),speed==null?Double.NaN:speed.getValue(),
            jump==null?Double.NaN:jump.getBaseValue(),jump==null?Double.NaN:jump.getValue(),speedBonus,jumpBonus,
            positiveLiftVelocityScale(owner),liftHorizontalControlScale(owner),owner.getDeltaMovement(),owner.onGround(),owner.isSprinting());
    }
    private record Reservation(Profile profile,ServerLevel level,long expires,long castIdentity,long firstPrimaryTick) {}
    private static final Map<ServerPlayer,Reservation> PENDING=new WeakHashMap<>();
    private record HammerThrow(int ordinal,long releaseAt,float damage) {}
    private static final class Cast {
        long primaryPress,secondaryPress;
        final ServerPlayer owner;final ServerLevel level;final Profile p;final long identity,eventId,start;final Vec3 origin;
        final Set<GuardianSkillProjectileEntity> projectiles=Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<StasisCrystalEntity> crystals=Collections.newSetFromMap(new IdentityHashMap<>());
        VoidAction voidAction=VoidAction.NONE;
        long actionStart=-1;
        long wrathEvent,wrathRelease=-1,wrathRepeat=-1;
        Vec3 lastPosition;
        Vec3 travel=Vec3.ZERO;
        Vec3 slamHeading;
        double slamDistance;
        NativeCastTranslations.Track slamTrack;
        void animate(VoidAction action){
            slamHeading=action==VoidAction.QUAKE_AIR_SLAM?Vec3.directionFromRotation(0,owner.getYRot()):null;
            slamTrack=slamHeading==null?null:NativeCastTranslations.slam();
            slamDistance=0;
            voidAction=action;actionStart=action==VoidAction.NONE?-1:level.getGameTime();
        }
        final int initialTicks;
        final boolean enhancedDeadshot;
        long until,nextPrimary,nextSecondary,guardUntil,chargeStart=-1,nextBeam,nextPulse,invisibleUntil;int ammo,hits;float fieldHealth;
        com.atlanticpho.destiny2mod.network.GuardianActionPacket hammerAction;
        final Deque<HammerThrow> pendingHammers;
        boolean maulSlamRequested,extraShield,modifiedShield;
        NativeCastTranslations.AttackMotion maulMotion;
        LivingEntity beamTarget;int beamHits;long pendingBeamStart=-1,beamStartTick=-1;
        final List<Long> beamDamageTicks=new ArrayList<>();
        ChaosReachBeamStartPacket beamFrame;
        final MobEffectInstance priorInvisibility;final long priorInvisibilityUntil;
        final Map<LivingEntity,WardShield> shields=new WeakHashMap<>();
        Cast(ServerPlayer owner,Profile p,long id,Vec3 origin){this.owner=owner;level=owner.serverLevel();this.p=p;identity=id;this.origin=origin;
            extraShield=p.behaviour().equals("sentinel_shield")&&VoidKeywords.bulwark(owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()));
            pendingHammers=p.inventoryHash()==NativeSolarSuperMovement.HAMMER_OF_SOL?new ArrayDeque<>():null;
            // Resolve the paid upgrade once. Late observers need the same denominator
            // throughout the extra duration, including after the base clock expires.
            boolean knock=p.element()==GuardianElement.SOLAR&&SolarPassives.has(owner,SolarPassives.KNOCK);
            enhancedDeadshot=knock&&p.behaviour().equals("golden_deadshot");
            initialTicks=p.durationTicks()+(knock&&p.behaviour().equals("golden_marksman")?80:0);
            start=level.getGameTime();until=start+initialTicks;
            eventId=GuardianElementFx.nextId();ammo=p.ammo();fieldHealth=p.fieldHealth();
            var invisible=owner.getEffect(MobEffects.INVISIBILITY);priorInvisibility=invisible==null?null:new MobEffectInstance(invisible);
            priorInvisibilityUntil=invisible==null?0:start+invisible.getDuration();}
        int remaining(){return (int)Math.max(0,until-level.getGameTime());}
        WellOfRadianceFxPacket deployedWell(){
            return WellOfRadianceFxPacket.deploy(owner,identity,eventId,origin,fieldHealth,p.fieldHealth());
        }
        boolean field(){return p.behaviour().equals("ward_of_dawn")||p.behaviour().equals("well_of_radiance");}
        boolean valid(){return belongs(owner,level,p)&&remaining()>0&&!SourcePerkBridge.suppressed(owner)&&(!field()||level.hasChunkAt(BlockPos.containing(origin)));}
    }
    private static final Map<ServerPlayer,Cast> CASTS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> LAST_RELEASE=new WeakHashMap<>();
    private static boolean belongs(ServerPlayer owner,ServerLevel level,Profile p){
        var selected=NativeSuperAnimations.selected(owner);var loadout=GuardianLoadouts.current(owner);
        return owner.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&GuardianPlayerInstances.canPublish(owner)&&owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&!owner.isSpectator()
            &&owner.serverLevel()==level&&loadout.guardianClass()==p.kind()&&loadout.element()==p.element()
            &&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==p.kind()&&selected!=null&&selected.inventoryHash()==p.inventoryHash();
    }
    public static boolean ready(ServerPlayer owner,Profile p){
        return p!=null&&belongs(owner,owner.serverLevel(),p)&&!SourcePerkBridge.suppressed(owner)&&!owns(owner)&&!PENDING.containsKey(owner)
            &&owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())>=FistsRules.CHARGE;
    }
    /** Only the normal kernel calls this; previews never obtain a release reservation. */
    public static void spend(ServerPlayer owner,Profile p){
        if(!ready(owner,p))return;
        if(NativeHunterSuperAuthority.owns(p.inventoryHash())&&!NativeHunterSuperAuthority.reserve(owner,p.inventoryHash(),p.releaseTick()))return;
        owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.spend(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get()),FistsRules.CHARGE));
        var packet=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        var selected=packet==null?null:NativeSuperAnimations.selectedAction(owner,packet.action());
        long identity=packet!=null&&selected!=null&&packet.action()==selected.action()?packet.instance():0;
        // Hunter reservation has already authenticated the activation on this channel.
        long firstPrimary=NativeHunterGoldenActions.owns(p.inventoryHash())?NativeHunterGoldenActions.firstShotTick(packet):0;
        PENDING.put(owner,new Reservation(p,owner.serverLevel(),owner.level().getGameTime()+100,identity,firstPrimary));
        if(p.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK&&identity>0)
            NativeDaybreakFxEvents.activation(owner,packet);
        if(p.inventoryHash()==1081893461L&&identity>0)NativeArcAbilityEvents.start(owner,identity,p.inventoryHash());
        if(p.inventoryHash()==2274196887L&&identity>0)
            NetworkHandler.sendToTrackingEntityAndSelf(WellOfRadianceFxPacket.start(owner,packet),owner);
        if(p.inventoryHash()==NativeSolarSuperMovement.HAMMER_OF_SOL||p.inventoryHash()==NativeSolarSuperMovement.BURNING_MAUL)
            NativeSolarSuperMovement.accepted(owner,p.inventoryHash(),packet);
        if(p.inventoryHash()==2747500761L)NativeHammerOfSolEvents.accepted(owner,packet,p.durationTicks());
        if(p.inventoryHash()==2747500760L)NativeBurningMaulEvents.accepted(owner,packet,p.durationTicks());
        SourcePerkBridge.abilityUsed(owner,"super",SkillElementCombat.weaponElement(p.element()));FistsAbilities.sync(owner);
    }
    public static void cancelPending(ServerPlayer owner){
        NativeHunterSuperAuthority.cancel(owner);NativeWellOfRadianceLanding.forget(owner);
        var pending=PENDING.remove(owner);
        if(pending!=null){
            if(pending.profile().inventoryHash()==NativeWarlockSuperMovement.DAYBREAK)
                NativeDaybreakFxEvents.cancelActivation(owner,pending.castIdentity());
            if(pending.profile().inventoryHash()==1081893461L)NativeArcAbilityEvents.stop(owner,pending.castIdentity());
            if(pending.profile().inventoryHash()==2274196887L&&pending.castIdentity()>0)
                com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket.stop(owner,pending.castIdentity());
            NativeSolarSuperMovement.clear(owner,"paid_windup_cancelled");
        }
    }
    static boolean ownsMovementPhase(ServerPlayer owner,long inventory,long identity){
        var pending=PENDING.get(owner);
        if(pending!=null&&pending.profile().inventoryHash()==inventory&&pending.castIdentity()==identity
            &&pending.expires()>=owner.level().getGameTime()&&belongs(owner,pending.level(),pending.profile()))return true;
        return ownsReleasedMovementPhase(owner,inventory,identity);
    }
    static boolean ownsReleasedMovementPhase(ServerPlayer owner,long inventory,long identity){
        var cast=CASTS.get(owner);return cast!=null&&cast.p.inventoryHash()==inventory&&cast.identity==identity&&cast.valid();
    }
    /** Idempotent normal release; canceled windups cannot generate late effects. */
    public static void release(ServerPlayer owner,long hash,long castIdentity){
        var reserved=PENDING.get(owner);var p=profile(hash);
        if(reserved==null||p==null||reserved.profile()!=p||reserved.level()!=owner.serverLevel()||reserved.expires()<owner.level().getGameTime()
            ||castIdentity<=0||reserved.castIdentity()>0&&reserved.castIdentity()!=castIdentity||Objects.equals(LAST_RELEASE.get(owner),castIdentity)||!belongs(owner,owner.serverLevel(),p)||SourcePerkBridge.suppressed(owner))return;
        if(NativeWellOfRadianceLanding.defer(owner,hash,castIdentity))return;
        if(NativeHunterSuperAuthority.owns(hash)&&!NativeHunterSuperAuthority.release(owner,hash,castIdentity))return;
        PENDING.remove(owner);LAST_RELEASE.put(owner,castIdentity);
        if(owns(owner)){
            if(hash==2274196887L)com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket.stop(owner,castIdentity);
            return;
        }
        Vec3 origin=owner.position();
        if(p.behaviour().equals("ward_of_dawn")||p.behaviour().equals("well_of_radiance")){
            var ground=owner.level().clip(new ClipContext(origin.add(0,1,0),origin.add(0,-6,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
            if(ground.getType()==HitResult.Type.MISS){
                if(hash==2274196887L)com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket.stop(owner,castIdentity);
                return;
            }origin=ground.getLocation().add(0,.03,0);
        }
        var c=new Cast(owner,p,castIdentity,origin);CASTS.put(owner,c);playerMovement(owner,p.inventoryHash(),p.playerMovement());NativeHunterSuperMovement.update(owner);NativeWarlockSuperMovement.refresh(owner);publishBudget(c);
        if(p.element()==GuardianElement.VOID&&p.kind()==GuardianClass.TITAN)VoidPassives.bastionCast(owner,null);
        if(p.behaviour().equals("spectral_blades"))enterSpectralCloak(c);
        if(p.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK)NativeDaybreakEquipmentActions.released(owner,castIdentity);
        if(NativeHunterGoldenActions.owns(hash)){
            c.nextPrimary=reserved.firstPrimaryTick();
            NativeHunterGoldenActions.released(owner,hash,castIdentity);
        }
        if(p.inventoryHash()==2747500761L)NativeHammerOfSolEvents.held(owner,castIdentity,c.remaining());
        if(p.inventoryHash()==2747500760L)NativeBurningMaulEvents.held(owner,castIdentity,c.remaining());
        if(p.inventoryHash()==2274196884L)com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.send(owner,castIdentity,true);
        if(p.inventoryHash()==WellOfRadianceFxPacket.INVENTORY)NetworkHandler.sendToTrackingEntityAndSelf(c.deployedWell(),owner);
        fx(c,c.field()?"field_start":"super_start",origin,owner.getLookAngle(),(float)p.radius(),c.initialTicks,c.eventId);
        if(c.field()){
            if(p.behaviour().equals("well_of_radiance"))area(c,origin,p.radius(),p.damage(),false);
            c.nextPulse=c.level.getGameTime()+10;
            pulseField(c);
        }
    }
    public static boolean ownsSong(ServerPlayer owner,long cast){
        var c=CASTS.get(owner);
        return c!=null&&c.identity==cast&&c.p.inventoryHash()==SongOfFlameFxPacket.INVENTORY&&c.valid();
    }
    public static void attachSong(ServerPlayer owner,long cast,GuardianSkillProjectileEntity child){
        if(ownsSong(owner,cast))CASTS.get(owner).projectiles.add(child);
        else child.discard();
    }
    public static SongOfFlameFxPacket trackingSong(ServerPlayer owner){
        var cast=CASTS.get(owner);
        if(cast==null||cast.p.inventoryHash()!=SongOfFlameFxPacket.INVENTORY||!cast.valid())return null;
        return new SongOfFlameFxPacket(SongOfFlameFxPacket.RESUME,owner.getId(),cast.identity,cast.start,
            cast.level.getGameTime(),-1,-1,owner.position(),owner.getLookAngle());
    }
    public static WellOfRadianceFxPacket trackingWell(ServerPlayer owner){
        var cast=CASTS.get(owner);
        if(cast!=null)return cast.p.inventoryHash()==WellOfRadianceFxPacket.INVENTORY&&cast.valid()?cast.deployedWell():null;
        var pending=PENDING.get(owner);
        if(pending==null||pending.profile().inventoryHash()!=WellOfRadianceFxPacket.INVENTORY
            ||!ownsMovementPhase(owner,WellOfRadianceFxPacket.INVENTORY,pending.castIdentity())
            ||SourcePerkBridge.suppressed(owner))return null;
        var action=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        return action!=null&&action.instance()==pending.castIdentity()?WellOfRadianceFxPacket.start(owner,action):null;
    }
    /** Any live shape or deployed field owned by this service. */
    public static boolean owns(ServerPlayer owner){return CASTS.containsKey(owner);}
    /** Weapon-replacing forms; Song of Flame and deployed fields retain normal guns. */
    public static boolean active(ServerPlayer owner){return consumesWeapons(owner);}
    /** Named actor event from the shield modifier. No ordinary collision implies this event. */
    public static boolean shieldModifier(ServerPlayer owner,int event,int namespace,boolean active){
        var c=CASTS.get(owner);
        if(c==null||c.p.inventoryHash()!=4260353952L||!c.valid()||event!=0x7F4BA6E0||namespace!=0x142BFCE9)return false;
        c.modifiedShield=active;
        return true;
    }
    public static boolean modifiedShield(ServerPlayer owner,long identity){
        var c=CASTS.get(owner);
        return c!=null&&c.identity==identity&&c.modifiedShield&&c.valid();
    }
    public static boolean consumesWeapons(ServerPlayer owner){var c=CASTS.get(owner);return c!=null&&!c.field()&&!c.p.behaviour().equals("song_of_flame");}
    /** MC inventory adaptation: a replaced gun stays in the hotbar, but its
     * weight, ADS and reload sprint rules no longer own player movement.
     * This does not supply the original super's speed or jump modifiers. */
    public static boolean replacesHeldGun(LivingEntity entity){
        if(!(entity instanceof ServerPlayer owner)||!owner.isAlive()||owner.isRemoved())return false;
        var cast=CASTS.get(owner);
        if(cast!=null)return cast.valid()&&!cast.field()&&!cast.p.behaviour().equals("song_of_flame");
        // Legacy Arc/Fists forms have no native Cast and already use this budget.
        return owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0;
    }
    public static State trackingState(ServerPlayer owner){
        var c=CASTS.get(owner);return c==null?null:new State(c.p.inventoryHash(),c.identity,c.remaining(),Math.max(c.remaining(),c.initialTicks),
            c.guardUntil>c.level.getGameTime(),c.chargeStart>=0,c.p.behaviour(),c.ammo,c.eventId,c.chargeStart,c.voidAction,c.actionStart);
    }
    /** 5/2/4 primary, 6 secondary, 1 shield/flame alternate, 3 cancel.
     * A consumed request remains true during cooldown, preventing gun fallthrough. */
    public static boolean request(ServerPlayer owner,int slot){
        // Ordinary gun input uses the existing slot5 packet only to retire put-away.
        if(NativeDaybreakEquipmentActions.beforeInput(owner)&&slot==5)return true;
        if(NativeWellOfRadianceLanding.pending(owner)){if(slot==3)NativeWellOfRadianceLanding.cancel(owner);return true;}
        var c=CASTS.get(owner);if(c==null)return false;if(!c.valid()){if(c.remaining()==0)finishNormally(owner);else clear(owner);return true;}
        if(slot==3){cancel(owner);return true;}if(c.field())return false;
        long now=c.level.getGameTime();String mode=c.p.behaviour();
        if(mode.equals("song_of_flame")&&(slot==5||slot==6))return false;
        if(slot==1){
            if(mode.equals("sentinel_shield")||mode.equals("song_of_flame")){
                if(mode.equals("sentinel_shield")&&now>=c.nextSecondary&&(c.extraShield||c.remaining()>c.p.secondaryCost()+1)){
                    c.guardUntil=0;c.animate(VoidAction.THROW);
                }
                if(c.extraShield&&now>=c.nextSecondary){
                    c.extraShield=false;c.nextSecondary=now+4;shoot(c,c.p.heavyDamage(),2,0);
                }else if(now>=c.nextSecondary&&budget(c,c.p.secondaryCost())){c.nextSecondary=now+c.p.secondaryCooldown();shoot(c,c.p.heavyDamage(),mode.equals("sentinel_shield")?2:0,mode.equals("song_of_flame")?1:0);}
                if(c.voidAction==VoidAction.THROW&&c.actionStart==now)publishBudget(c);
                return true;
            }
            return consumesWeapons(owner);
        }
        boolean secondary=slot==6,primary=slot==5||slot==2||slot==4;
        if(!primary&&!secondary)return false;
        if(secondary&&(mode.equals("golden_deadshot")||mode.equals("golden_marksman"))){
            NativeHunterGoldenActions.aim(owner,c.identity,true);return true;
        }
        if(mode.equals("sentinel_shield")&&secondary){if(c.guardUntil<=now)c.animate(VoidAction.GUARD);c.guardUntil=now+10;c.chargeStart=-1;publishBudget(c);return true;}
        if(mode.equals("nova_warp")&&primary){if(c.chargeStart<0&&now>=c.nextPrimary){c.chargeStart=now;c.animate(VoidAction.CHARGE);}publishBudget(c);return true;}
        if(mode.equals("chaos_reach"))return true;
        if(mode.equals("hammer_of_sol")){
            var casting=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
            if(casting!=null&&casting.action()==86&&now<casting.start()+casting.duration())return true;
        }
        if(mode.equals("burning_maul")){
            if(secondary){
                c.maulSlamRequested=true;
                if(maulAttackLocked(c,now)||now<c.nextSecondary)return true;
                c.maulSlamRequested=false;
            }else if(maulAttackLocked(c,now)||c.maulSlamRequested)return true;
        }
        if(mode.equals("daybreak")){NativeDaybreakActions.request(owner,c.identity,slot);return true;}
        if(c.wrathRelease>=0||c.wrathRepeat>=0)return true;
        if(now<(secondary?c.nextSecondary:c.nextPrimary))return true;
        int cost=secondary?c.p.secondaryCost():c.p.primaryCost();
        int releaseWindow=mode.equals("hammer_of_sol")?NativeHammerOfSolSourceMotion.basicReleaseTicks():
                mode.equals("winters_wrath")&&!secondary?WRATH_WINDUP+WRATH_INTERVAL:1;
        if(c.remaining()<=cost+releaseWindow){finishNormally(owner);return true;}
        if(NativeHunterGoldenActions.owns(c.p.inventoryHash())
            &&(c.ammo==0||NativeHunterGoldenActions.shot(owner,c.p.inventoryHash(),c.identity)==null))return true;
        c.until-=cost;
        if(secondary)c.nextSecondary=now+c.p.secondaryCooldown();else c.nextPrimary=now+c.p.primaryCooldown();
        c.guardUntil=0;
        if(c.p.inventoryHash()==2747500760L){
            var attack=NativeBurningMaulAttackActions.begin(owner,c.identity,secondary);
            if(attack==null)throw new IllegalStateException("Paid Maul attack lost its owned action");
            c.maulMotion=NativeCastTranslations.attack(attack,owner.getYRot(),GuardianActionAuthority.Channel.HUNTER_THROW);
            NativeBurningMaulEvents.attack(owner,c.identity,c.remaining(),secondary);
        }
        switch(mode){
            case "golden_deadshot","golden_marksman"->{
                goldenShot(c);c.ammo--;
                if(c.ammo==0)c.until=Math.max(now+2,NativeHunterGoldenActions.shotEnd(owner,c.identity));
            }
            case "spectral_blades"->{
                if(primary)clearInvisibility(c);
                boolean chain=c.voidAction==VoidAction.SLASH&&now-c.actionStart<=2*c.p.primaryCooldown();
                c.animate(!owner.onGround()?(secondary?VoidAction.AERIAL_HEAVY:VoidAction.AERIAL_SLASH):
                    secondary?VoidAction.UPPERCUT:chain?VoidAction.BACKHAND:VoidAction.SLASH);
                lunge(c,secondary?.82:.65);
                melee(c,secondary?c.p.heavyDamage():c.p.damage(),secondary?c.p.radius():c.p.range(),secondary);
                if(secondary)enterSpectralCloak(c);
            }
            case "burning_maul"->{/* The owned action schedules its selected20E3 contact.
                Source heavy38E9 has zero target-query length. Do not substitute
                a profile-radius AOE or the former stationary80tick burn. */}
            case "hammer_of_sol"->startHammerThrow(c,secondary?c.p.heavyDamage():c.p.damage());
            case "glacial_quake"->{
                boolean air=!owner.onGround();
                c.animate(secondary?(air?VoidAction.QUAKE_AIR_SLAM:VoidAction.QUAKE_SLAM):
                    (air?VoidAction.QUAKE_AIR_STRIKE:VoidAction.QUAKE_STRIKE));
                Vec3 point=secondary?groundAhead(c,3):owner.getEyePosition();
                GuardianElementFx.send(owner,c.p.inventoryHash(),GuardianElement.STASIS,secondary?"impact_child":"impact",
                    point,owner.getLookAngle(),air?(float)c.p.radius():0,0,GuardianElementFx.nextId());
                if(secondary){area(c,point,c.p.radius(),c.p.heavyDamage(),true);crystals(c,point);}
                else{dash(c,2.5);melee(c,c.p.damage(),c.p.range(),false);}
            }
            case "sentinel_shield"->{
                boolean chain=now-c.actionStart<=2*c.p.primaryCooldown();
                c.animate(!owner.onGround()?(chain&&c.voidAction==VoidAction.AIR_BASH?VoidAction.AIR_FINISHER:VoidAction.AIR_BASH):
                    chain&&c.voidAction==VoidAction.BASH?VoidAction.SWEEP:
                    chain&&c.voidAction==VoidAction.SWEEP?VoidAction.FINISHER:VoidAction.BASH);
                lunge(c,c.voidAction==VoidAction.FINISHER?.69:.48);
                melee(c,c.p.damage(),c.p.range(),false);
            }
            case "song_of_flame"->shoot(c,c.p.damage(),0,0);
            case "winters_wrath"->{
                c.animate(secondary?VoidAction.WRATH_SHATTER:VoidAction.WRATH_FIRE);
                c.wrathEvent=GuardianElementFx.nextId();
                if(secondary){
                    shatter(c,c.p.radius());
                    wrathCue(c,"impact_child");
                }else{
                    c.wrathRelease=now+WRATH_WINDUP;
                    wrathCue(c,"wrath_prepare");
                }
            }
            case "nova_warp"->{if(secondary)warp(c);}
            default->{}
        }
        publishBudget(c);return true;
    }
    static void acceptDaybreakSwing(ServerPlayer owner,long parent,NativeDaybreakActions.Swing swing,int slot){
        var c=CASTS.get(owner);
        if(c==null||c.identity!=parent||c.p.inventoryHash()!=NativeWarlockSuperMovement.DAYBREAK||!c.valid())return;
        boolean secondary=slot==6;
        int cost=secondary?c.p.secondaryCost():c.p.primaryCost();
        if(c.remaining()-cost<=swing.releaseTick()){finishNormally(owner);return;}
        if(!NativeDaybreakActions.start(owner,parent,swing,()->shoot(c,secondary?c.p.heavyDamage():c.p.damage(),0,0)))return;
        c.until-=cost;
        publishBudget(c);
    }
    public static void bindPress(ServerPlayer owner,int slot,long press){
        var c=CASTS.get(owner);
        if(c==null)return;
        if(slot==5)c.primaryPress=press;else if(slot==6)c.secondaryPress=press;
    }
    public static boolean acceptsPress(ServerPlayer owner,int slot,long press,boolean release){
        var c=CASTS.get(owner);
        if(c==null||!(slot==5&&c.primaryPress==press||slot==6&&c.secondaryPress==press))return false;
        if(release)bindPress(owner,slot,0);
        return true;
    }
    public static boolean releaseInput(ServerPlayer owner,int slot){
        var c=CASTS.get(owner);if(c==null)return false;
        if(slot==6&&NativeHunterGoldenActions.owns(c.p.inventoryHash())){NativeHunterGoldenActions.aim(owner,c.identity,false);return true;}
        if(c.p.behaviour().equals("sentinel_shield")&&slot==6){c.guardUntil=0;if(c.voidAction==VoidAction.GUARD)c.animate(VoidAction.NONE);publishBudget(c);return true;}
        if(c.p.behaviour().equals("nova_warp")&&(slot==5||slot==2||slot==4)){
            if(c.chargeStart>=0&&c.valid())novaBurst(c);return true;
        }
        return consumesWeapons(owner);
    }
    public static boolean hold(ServerPlayer owner,int slot){
        var c=CASTS.get(owner);if(c==null)return false;
        if(c.p.behaviour().equals("sentinel_shield")&&slot==6&&c.valid()&&c.guardUntil>c.level.getGameTime()){c.guardUntil=c.level.getGameTime()+10;return true;}
        return consumesWeapons(owner);
    }
    private static void novaBurst(Cast c){
        long charge=Math.max(0,c.level.getGameTime()-c.chargeStart);c.chargeStart=-1;
        if(c.level.getGameTime()<c.nextPrimary||!budget(c,c.p.primaryCost())){
            c.animate(VoidAction.NONE);
            // Even a rejected detonation ends the published hold immediately.
            publishBudget(c);
            return;
        }
        c.animate(VoidAction.BURST);
        double fraction=Math.clamp(charge/(double)Math.max(1,c.p.chargeTicks()),0,1);c.nextPrimary=c.level.getGameTime()+c.p.primaryCooldown();
        area(c,c.owner.position().add(0,.8,0),c.p.radius()*(.5+.5*fraction),(float)(c.p.damage()+(c.p.heavyDamage()-c.p.damage())*fraction),false);
        publishBudget(c);
    }
    private static boolean budget(Cast c,int ticks){if(c.remaining()<=ticks+1)return false;c.until-=ticks;return true;}
    private static boolean maulAttackLocked(Cast c,long now){
        var action=GuardianActionAuthority.tracking(c.owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        return action!=null&&action.action()==119&&now<action.start()+action.duration()
            ||NativeBurningMaulAttackActions.busy(c.owner);
    }
    private static void publishBudget(Cast c){
        c.owner.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),c.field()?0:c.remaining());
        // Publish the paid identity before its shared energy update selects a local viewpoint.
        com.atlanticpho.destiny2mod.network.GuardianRoamingSuperStatePacket.send(c.owner);
        FistsAbilities.sync(c.owner);
    }
    private static boolean ally(ServerPlayer owner,LivingEntity target){return target.isAlive()&&!target.isSpectator()&&(target==owner||owner.isAlliedTo(target)
        ||target instanceof Player p&&(!owner.canHarmPlayer(p)||!owner.server.isPvpAllowed()));}
    private static boolean visible(Cast c,Vec3 from,LivingEntity target){return target.level()==c.level&&MeleeCombat.visible(c.owner,from,target.getBoundingBox().getCenter());}
    private static List<LivingEntity> enemies(Cast c,Vec3 point,double radius){
        double diameter=2d*radius;
        return c.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,diameter,diameter,diameter),t->MeleeCombat.enemy(c.owner,t)
            &&t.getBoundingBox().distanceToSqr(point)<=radius*radius&&visible(c,point,t));
    }
    private static boolean damage(Cast c,LivingEntity target,float amount,boolean freeze){
        if(!c.valid()||!MeleeCombat.enemy(c.owner,target))return false;
        boolean accepted=SkillElementCombat.hurt(c.owner,target,ArmorStat.SUPER,c.p.element(),amount,null);
        if(accepted&&target.isAlive()){
            if(c.p.behaviour().equals("nova_warp"))
                com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.selectedRecipient(c.owner,c.p.inventoryHash(),c.identity,target,c.owner.position(),-1);
            if(freeze&&c.p.freezeTicks()>0)SkillElementCombat.freeze(c.owner,target,c.p.freezeTicks(),ArmorStat.SUPER);
            if(c.p.scorchStacks()>0)SkillElementCombat.scorch(c.owner,target,c.p.scorchStacks(),ArmorStat.SUPER);
            if(c.p.volatileTicks()>0)SkillElementCombat.volatileMark(c.owner,target,c.p.volatileTicks(),ArmorStat.SUPER);
        }
        return accepted;
    }
    private static void area(Cast c,Vec3 point,double radius,float amount,boolean freeze){
        for(var target:enemies(c,point,radius))damage(c,target,amount,freeze);
        fx(c,"impact",point,Vec3.ZERO,(float)radius,8,GuardianElementFx.nextId());
    }
    private static void melee(Cast c,float amount,double range,boolean heavy){
        Vec3 eye=c.owner.getEyePosition(),dir=c.owner.getLookAngle();
        for(var target:enemies(c,eye,range)){
            Vec3 offset=target.getBoundingBox().getCenter().subtract(eye);
            if(offset.lengthSqr()<.01||offset.normalize().dot(dir)>.25){
                if(damage(c,target,amount,false)&&heavy&&c.p.behaviour().equals("spectral_blades"))weaken(c,target,100,1.15);
            }
        }
        fx(c,"impact",eye.add(dir.scale(Math.min(range,2))),dir,(float)range,5,GuardianElementFx.nextId());
    }
    private record Ray(Vec3 end,LivingEntity target) {}
    /** Loaded server collider ray; entities beyond a block/barricade are never considered. */
    private static Vec3 colliderEnd(Cast c,Vec3 eye,Vec3 dir,double distance){
        Vec3 end=eye;
        for(double step=.5;step<=distance+.001;step+=.5){Vec3 next=eye.add(dir.scale(step));
            if(!c.level.hasChunkAt(BlockPos.containing(next)))break;end=next;}
        var block=c.level.clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,c.owner));
        if(block.getType()!=HitResult.Type.MISS)end=block.getLocation();
        var barrier=BarricadeEntity.trace(c.level,eye,end);if(barrier!=null)end=barrier.getLocation();
        return end;
    }
    private static Ray ray(Cast c,double distance,double inflation){
        return ray(c,c.owner.getEyePosition(),c.owner.getLookAngle().normalize(),distance,inflation);
    }
    private static Ray ray(Cast c,Vec3 eye,Vec3 dir,double distance,double inflation){
        Vec3 end=colliderEnd(c,eye,dir,distance);
        LivingEntity best=null;Vec3 contact=end;double nearest=eye.distanceToSqr(end);
        for(var target:c.level.getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(inflation+1),t->MeleeCombat.enemy(c.owner,t))){
            var bounds=target.getBoundingBox();
            var direct=bounds.clip(eye,end);
            Vec3 point;
            if(bounds.contains(eye))point=eye;
            else if(direct.isPresent())point=direct.get();
            else {
                var assisted=bounds.inflate(inflation).clip(eye,end);
                if(assisted.isEmpty()||!visible(c,eye,target))continue;
                point=assisted.get();
            }
            double ds=eye.distanceToSqr(point);if(ds<=nearest){nearest=ds;best=target;contact=point;}
        }
        return new Ray(contact,best);
    }
    private record FiringLine(Vec3 origin,Vec3 direction) {}
    /** Only ranged attacks use the shoulder camera. Ground-targeted movement,
     * melee and AOE retain the original eye/body selection above. */
    private static FiringLine firingLine(Cast c,double distance,double inflation){
        Vec3 eye=c.owner.getEyePosition(),forward=c.owner.getLookAngle().normalize();
        if(!NativeThirdPersonView.isShoulder(c.owner))return new FiringLine(eye,forward);
        var sight=NativeThirdPersonAim.ray(c.owner,forward,distance);
        var selected=ray(c,sight.origin(),sight.direction(),distance,inflation);
        return new FiringLine(eye,ProjectileMuzzle.direction(eye,selected.end(),sight.direction()));
    }
    private static void goldenShot(Cast c){
        double radiant=Math.max(NativeClassGameplay.radiantMultiplier(c.owner),Math.max(NativeMeleeStatuses.radiantMultiplier(c.owner),weaponMultiplier(c.owner)));
        if(c.p.behaviour().equals("golden_marksman")){
            var line=firingLine(c,c.p.range(),.05);Vec3 eye=line.origin(),end=colliderEnd(c,eye,line.direction(),c.p.range());var hits=new ArrayList<Map.Entry<LivingEntity,Vec3>>();
            int previousOrbs=c.owner.getPersistentData().getInt("d2_super_orbs");Vec3 precisionOrb=null;
            for(var target:c.level.getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(1),t->MeleeCombat.enemy(c.owner,t))){
                var hit=target.getBoundingBox().inflate(.05).clip(eye,end);if(hit.isPresent()&&visible(c,eye,target))hits.add(Map.entry(target,hit.get()));}
            hits.sort(Comparator.comparingDouble(e->e.getValue().distanceToSqr(eye)));
            for(int i=0;i<Math.min(8,hits.size());i++){
                var hit=hits.get(i);
                boolean precision=hit.getValue().y>=hit.getKey().getY()+hit.getKey().getBbHeight()*.75;
                if(damage(c,hit.getKey(),(float)((precision?c.p.heavyDamage():c.p.damage())*radiant),false)&&precision&&precisionOrb==null)precisionOrb=hit.getKey().position();
                goldenContact(c,hit.getValue(),hit.getKey(),line.direction());}
            // MC adapter: one existing super orb per paid precision shot, even
            // if the penetrating ray hits several heads. A kill callback may
            // already have emitted this shot's orb; reuse its shared cap of 7.
            var data=c.owner.getPersistentData();
            if(precisionOrb!=null&&c.valid()&&previousOrbs<7&&data.getInt("d2_super_orbs")==previousOrbs){
                data.putInt("d2_super_orbs",previousOrbs+1);data.putLong("d2_orb_spawn",c.level.getGameTime());OrbEvents.spawn(c.owner,precisionOrb,true);
            }
            fx(c,"beam",eye,end,.05f,3,GuardianElementFx.nextId());goldenContact(c,end,null,line.direction());return;
        }
        var line=firingLine(c,c.p.range(),.05);var ray=ray(c,line.origin(),line.direction(),c.p.range(),.05);var target=ray.target();float amount=c.p.damage();
            if(target!=null){boolean precision=c.p.behaviour().equals("golden_marksman")&&ray.end().y>=target.getY()+target.getBbHeight()*.75;
            if(precision)amount=c.p.heavyDamage();if(damage(c,target,(float)(amount*radiant),false)&&c.p.behaviour().equals("golden_deadshot")&&!target.isAlive()){
                c.ammo=Math.min(c.p.ammo()+1,c.ammo+1);c.until=Math.min(c.start+c.p.durationTicks()+100,c.until+20);}}
        fx(c,"beam",c.owner.getEyePosition(),ray.end(),.05f,3,GuardianElementFx.nextId());
        goldenContact(c,ray.end(),target,line.direction());
    }
    /** Native contact particles consume an actual hit, not the end of an air
     * miss. This MC frame adapter does not alter the accepted ray or damage. */
    private static void goldenContact(Cast cast,Vec3 point,LivingEntity recipient,Vec3 incoming){
        Vec3 eye=cast.owner.getEyePosition(),normal;
        if(recipient!=null){
            var box=recipient.getBoundingBox().inflate(.05);
            double min=Math.abs(point.x-box.minX);
            int closest=0;
            double d=Math.abs(point.x-box.maxX);
            if(d<min){min=d;closest=1;}
            d=Math.abs(point.y-box.minY);
            if(d<min){min=d;closest=2;}
            d=Math.abs(point.y-box.maxY);
            if(d<min){min=d;closest=3;}
            d=Math.abs(point.z-box.minZ);
            if(d<min){min=d;closest=4;}
            d=Math.abs(point.z-box.maxZ);
            if(d<min){min=d;closest=5;}
            normal=switch(closest){case 0->new Vec3(-1,0,0);case 1->new Vec3(1,0,0);case 2->new Vec3(0,-1,0);
                case 3->new Vec3(0,1,0);case 4->new Vec3(0,0,-1);default->new Vec3(0,0,1);};
        }else{
            var end=point.add(incoming.scale(.001));
            var hit=cast.level.clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,cast.owner));
            var barrier=BarricadeEntity.trace(cast.level,eye,end);
            if(barrier!=null&&barrier.getLocation().distanceToSqr(point)<1e-5)normal=incoming.scale(-1);
            else if(hit.getType()!=HitResult.Type.MISS&&hit.getLocation().distanceToSqr(point)<1e-5)
                normal=Vec3.atLowerCornerOf(hit.getDirection().getNormal());
            else return;
        }
        fx(cast,"impact",point,normal,.35f,5,GuardianElementFx.nextId());
    }
    // MC input adapter. Staff 80C393B8 rows 7/8 produce 3196D then 3197D.
    // Quantize the two visible muzzle groups (W11 blocks G5 by .165 s).
    // Both 31A93 Work16 records belong to G1. The second alone has flight audio.
    private static final int WRATH_WINDUP=2,WRATH_INTERVAL=Math.round(.165f*20);
    private static void wrathCue(Cast c,String phase){
        var owner=c.owner;
        GuardianElementFx.send(owner,c.p.inventoryHash(),GuardianElement.STASIS,phase,
                owner.getEyePosition().add(owner.getLookAngle()),owner.getLookAngle(),0,0,c.wrathEvent);
    }
    private static void wrathPair(Cast c){
        Vec3 forward=c.owner.getLookAngle().normalize();
        Vec3 lateral=Vec3.directionFromRotation(0,c.owner.getYRot()+90);
        var eye=c.owner.getEyePosition();
        var aim=eye.add(forward.scale(c.p.range()));
        var payload=new GuardianSkillProjectileEntity.Payload("super_child",GuardianElement.STASIS,c.p.damage(),
                c.p.damage()*.35f,1.5,c.p.flightTicks(),c.p.gravity(),1,c.p.freezeTicks(),0,0,0,0,false,.25,false,0,0,0);
        for(int work=0;work<c.p.projectiles();work++){
            // Source local offsets (+.5,-.3,0) / (+.5,-.1,0) in the MC aim frame.
            var from=eye.add(forward.scale(NativeSkillMetric.blocks(.5))).add(lateral.scale(NativeSkillMetric.blocks(work==0?-.3:-.1)));
            var projectile=GuardianSkillProjectileEntity.spawnWrath(c.owner,from,aim.subtract(from).normalize().scale(c.p.speed()),payload,c.identity,work);
            if(projectile!=null&&!projectile.isRemoved())c.projectiles.add(projectile);
        }
    }
    private static void shoot(Cast c,float amount,int bounces,int trackingOverride){
        if(c.p.inventoryHash()==2274196884L&&trackingOverride==0)
            com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.primary(c.owner,c.identity);
        spawnProjectiles(c,amount,bounces,trackingOverride,-1);
    }
    private static void startHammerThrow(Cast c,float damage){
        var source=NativeSequenceAnimations.action(181);
        var action=GuardianActionAuthority.begin(c.owner,GuardianActionAuthority.Channel.HUNTER_THROW,181,
            c.level.getGameTime(),source.duration(),0,0,c.owner.getYRot());
        if(action==null)return;
        c.hammerAction=action;
        GuardianActionAuthority.send(c.owner,action);
        int ordinal=NativeHammerOfSolEvents.attack(c.owner,c.identity,c.remaining(),action.instance());
        if(ordinal>=0)c.pendingHammers.addLast(new HammerThrow(ordinal,action.start()+NativeHammerOfSolSourceMotion.basicReleaseTicks(),damage));
    }
    private static void spawnProjectiles(Cast c,float amount,int bounces,int trackingOverride,int hammerOrdinal){
        Vec3 dir=c.owner.getLookAngle().normalize();
        boolean song=c.p.behaviour().equals("song_of_flame");
        var selected=song&&trackingOverride==0?NativeMeleeAnimations.selected(c.owner):null;
        var melee=selected==null?null:NativeMeleeGameplay.profile(selected.inventoryHash());
        int count=song&&trackingOverride==1?1:melee!=null?melee.projectiles()+2:c.p.projectiles();
        boolean rays=c.p.element()==GuardianElement.SOLAR&&SolarPassives.has(c.owner,SolarPassives.BEAMS);
        double flightSpeed=c.p.inventoryHash()==2747500761L?NativeHammerOfSolSourceMotion.initialSpeedBlocksPerTick():c.p.speed();
        double flightGravity=c.p.inventoryHash()==2747500761L?NativeHammerOfSolSourceMotion.hostGravityBlocksPerTickSquared():c.p.gravity();
        dir=NativeThirdPersonAim.skillDirection(c.owner,c.owner.getEyePosition(),dir,flightSpeed*c.p.flightTicks());
        Vec3 side=dir.cross(new Vec3(0,1,0));if(side.lengthSqr()<1e-8)side=new Vec3(1,0,0);else side=side.normalize();
        // Song uses guidance to distinguish its secondary from melee bolts.
        boolean tracking=trackingOverride==1||c.p.behaviour().equals("daybreak")||rays&&hammerOrdinal>=0;
        var payload=new GuardianSkillProjectileEntity.Payload("super_child",c.p.element(),amount,amount*.35f,1.5,c.p.flightTicks(),flightGravity,1,
            c.p.freezeTicks(),0,c.p.scorchStacks(),c.p.volatileTicks(),bounces,false,.25,false,tracking?(rays?14:10):0,tracking?(rays?.14:.08):0,0);
        for(int n=0;n<count;n++){
            Vec3 heading=dir.add(side.scale((n-(count-1)*.5)*.12)).normalize();
            var projectile=hammerOrdinal>=0?GuardianSkillProjectileEntity.spawnHammerOfSol(c.owner,c.owner.getEyePosition().add(heading.scale(.25)).add(0,-.1,0),heading.scale(flightSpeed),payload,c.identity,hammerOrdinal+n):GuardianSkillProjectileEntity.spawn(c.owner,c.p.inventoryHash(),c.owner.getEyePosition().add(heading.scale(.25)).add(0,-.1,0),heading.scale(flightSpeed),payload,c.identity);
            if(projectile!=null&&!projectile.isRemoved()){c.projectiles.add(projectile);}
        }
    }
    private static Vec3 groundAhead(Cast c,double distance){
        var ray=ray(c,distance,.1);Vec3 point=ray.end();
        var ground=c.level.clip(new ClipContext(point.add(0,1,0),point.add(0,-6,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,c.owner));
        return ground.getType()==HitResult.Type.MISS?c.owner.position().add(0,.1,0):ground.getLocation().add(0,.08,0);
    }
    /** Sweep the real player box in .2-block steps; movement cannot teleport through a wall. */
    // Host impulse. The normal player travel solver owns collision and drag.
    private static void lunge(Cast c,double impulse){
        var owner=c.owner;
        if(owner.isPassenger()||owner.isSleeping()||owner.isFallFlying())return;
        var look=owner.getLookAngle();
        var move=look.multiply(1,0,1).normalize().scale(impulse);
        owner.setDeltaMovement(move.x,owner.onGround()?owner.getDeltaMovement().y:
            Math.clamp(look.y*impulse,-.4,.4),move.z);
        owner.hurtMarked=true;
        owner.connection.send(new ClientboundSetEntityMotionPacket(owner));
    }
    private static void warp(Cast c){
        var facing=Vec3.directionFromRotation(0,c.owner.getYRot());
        var left=new Vec3(facing.z,0,-facing.x);
        var movement=c.travel.multiply(1,0,1);
        double f=movement.dot(facing),l=movement.dot(left);
        boolean lateral=Math.abs(l)>Math.abs(f);
        c.animate(movement.lengthSqr()<1e-4?VoidAction.WARP_FORWARD:
            lateral?(l>0?VoidAction.WARP_LEFT:VoidAction.WARP_RIGHT):
            f<0?VoidAction.WARP_BACK:VoidAction.WARP_FORWARD);
        var dir=movement.lengthSqr()<1e-4?c.owner.getLookAngle():movement.normalize();
        dash(c,c.p.teleportRange(),dir);
        c.lastPosition=c.owner.position();c.travel=Vec3.ZERO;
    }
    // AB91 contains forward travel while the regular airborne solver owns Y.
    // Consume a blocked interval once. Never accumulate a delayed push through a wall.
    private static void advanceSlam(Cast c,long now){
        var owner=c.owner;
        if(owner.isPassenger()||owner.isSleeping()||owner.isFallFlying()||owner.getAbilities().flying){
            c.slamHeading=null;return;
        }
        double elapsed=now-c.actionStart;
        double distance=c.slamTrack.blocks(elapsed);
        var move=c.slamHeading.scale(distance-c.slamDistance);
        c.slamDistance=distance;
        if(elapsed>=c.slamTrack.duration)c.slamHeading=null;
        if(!moveRoot(owner,move))c.slamHeading=null;
    }
    static boolean moveRoot(ServerPlayer owner,Vec3 move){
        if(move.lengthSqr()<1e-12)return true;
        if(owner.isPassenger()||owner.isSleeping()||owner.isFallFlying()||owner.getAbilities().flying)return false;
        var level=owner.serverLevel();
        var before=owner.position();
        var next=before.add(move);
        if(!level.hasChunkAt(BlockPos.containing(next))||!level.getWorldBorder().isWithinBounds(owner.getBoundingBox().move(move))
                ||BarricadeEntity.trace(level,before.add(0,.8,0),next.add(0,.8,0))!=null)return false;
        boolean grounded=owner.onGround();
        owner.move(net.minecraft.world.entity.MoverType.SELF,move);
        if(before.distanceToSqr(owner.position())<1e-12)return false;
        var flags=java.util.EnumSet.of(net.minecraft.world.entity.RelativeMovement.X_ROT,
            net.minecraft.world.entity.RelativeMovement.Y_ROT);
        if(Math.abs(owner.getY()-before.y)<1e-8){
            flags.add(net.minecraft.world.entity.RelativeMovement.Y);
            if(grounded&&!level.noCollision(owner,owner.getBoundingBox().move(0,-1e-5,0)))owner.setOnGround(true);
        }
        owner.connection.teleport(owner.getX(),owner.getY(),owner.getZ(),owner.getYRot(),owner.getXRot(),flags);
        // PlayerTickEvent.Post still runs inside ServerPlayer.doTick. The listener
        // restores firstGoodXYZ on return, so publish the collision-resolved position now.
        owner.connection.resetPosition();
        return true;
    }
    private static void dash(Cast c,double range){dash(c,range,c.owner.getLookAngle());}
    private static void dash(Cast c,double range,Vec3 dir){
        var owner=c.owner;if(owner.isPassenger()||owner.isSleeping()||owner.isFallFlying())return;
        Vec3 start=owner.position(),to=start;
        for(double step=.2;step<=range+.001;step+=.2){Vec3 candidate=start.add(dir.scale(step));var box=owner.getBoundingBox().move(candidate.subtract(start));
            if(!c.level.hasChunkAt(BlockPos.containing(candidate))||!c.level.getWorldBorder().isWithinBounds(box)||!c.level.noCollision(owner,box)
                ||BarricadeEntity.trace(c.level,to.add(0,.8,0),candidate.add(0,.8,0))!=null)break;to=candidate;}
        if(to.distanceToSqr(start)<.01)return;
        owner.connection.teleport(to.x,to.y,to.z,owner.getYRot(),owner.getXRot());owner.setDeltaMovement(Vec3.ZERO);owner.fallDistance=0;owner.hurtMarked=true;
        owner.connection.send(new ClientboundSetEntityMotionPacket(owner));
        fx(c,"impact",to.add(0,.8,0),dir,.7f,5,GuardianElementFx.nextId());
    }
    private static void crystals(Cast c,Vec3 center){
        if(c.p.crystalCount()==0)return;
        var p=new SourceChargeGrenade();p.parameterSource="minecraft_adapter";p.crystalCount=c.p.crystalCount();p.crystalSpacing=1;
        p.crystalLifetimeTicks=c.p.crystalLifetimeTicks();p.crystalHealth=c.p.crystalHealth();p.freezeTicks=Math.max(1,c.p.freezeTicks());p.freezeRadius=c.p.radius();
        p.shatterRadius=c.p.radius();p.shatterDamage=c.p.shatterDamage();p.unchargedCrystalMultiplier=1;p.rapidShatterCount=1;p.rapidShatterWindowTicks=1;p.refillRounds=1;
        Vec3 heading=Vec3.directionFromRotation(0,c.owner.getYRot());
        var side=new Vec3(-heading.z,0,heading.x);
        var first=NativeGrenadeGameplay.plant(c.owner,center,null,p,0,true);
        if(first==null)return;
        c.crystals.add(first);
        for(int sign=-1;sign<=1;sign+=2){
            var last=first;
            for(int i=1;i<=(p.crystalCount-1)/2;i++){
                var seed=center.add(side.scale(sign*i*1.5)).add(heading.scale(i*.5));
                last=NativeGrenadeGameplay.plant(c.owner,seed,last.position(),p,i,true);
                if(last==null)break;
                c.crystals.add(last);
            }
        }
    }
    private static void shatter(Cast c,double radius){
        Vec3 center=c.owner.position().add(0,.8,0);
        for(var target:enemies(c,center,radius))if(StasisCrystalCombat.frozen(target)&&damage(c,target,c.p.heavyDamage(),false)){
            StasisPassives.shatter(c.owner,target,false,ArmorStat.SUPER,2,c.p.shatterDamage());}
        for(var crystal:c.level.getEntitiesOfClass(StasisCrystalEntity.class,c.owner.getBoundingBox().inflate(radius)))if(!crystal.isRemoved()&&crystal.distanceToSqr(center)<radius*radius&&MeleeCombat.visible(c.owner,center,crystal.position().add(0,.5,0)))shatterCrystal(c,crystal);
        fx(c,"impact",center,Vec3.ZERO,(float)radius,8,GuardianElementFx.nextId());
    }
    private static void shatterCrystal(Cast c,StasisCrystalEntity crystal){
        if(!crystal.formed()||crystal.isRemoved())return;
        Vec3 point=crystal.position().add(0,.5,0);crystal.fracture();c.crystals.remove(crystal);
        StasisPassives.crystal(c.owner,point);
        area(c,point,StasisPassives.radius(c.owner,3),StasisPassives.damage(c.owner,c.p.shatterDamage()),false);
    }
    private static final class Burn {
        final Cast cast;final long until,eventId;Vec3 point,direction;
        Burn(Cast cast,Vec3 point,long until,long eventId){this.cast=cast;this.point=point;this.until=until;this.eventId=eventId;
            direction=cast.owner.getLookAngle().multiply(1,0,1);if(direction.lengthSqr()<1e-8)direction=new Vec3(0,0,1);else direction=direction.normalize();}
        Cast cast(){return cast;}Vec3 origin(){return point;}long until(){return until;}long eventId(){return eventId;}
    }
    /** Server ground-following fire wave. Its native effect geometry is unresolved. */
    private static void moveBurn(Burn b){
        var c=b.cast;
        LivingEntity target=null;
        double best=0;
        for(var candidate:enemies(c,b.point.add(0,.5,0),8)){
            double distance=candidate.distanceToSqr(b.point);
            if(target==null||Double.compare(distance,best)<0){target=candidate;best=distance;}
        }
        if(target!=null){Vec3 desired=target.position().subtract(b.point).multiply(1,0,1);if(desired.lengthSqr()>.04)b.direction=b.direction.lerp(desired.normalize(),.15).normalize();}
        Vec3 next=b.point.add(b.direction.scale(.18));if(!c.level.hasChunkAt(BlockPos.containing(next))||!MeleeCombat.visible(c.owner,b.point.add(0,.3,0),next.add(0,.3,0)))return;
        var floor=c.level.clip(new ClipContext(next.add(0,.5,0),next.add(0,-1,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,c.owner));
        if(floor.getType()!=HitResult.Type.MISS&&Math.abs(floor.getLocation().y-b.point.y)<.6)b.point=floor.getLocation().add(0,.08,0);
    }
    private static final List<Burn> BURNS=new ArrayList<>();
    private record Weakening(Cast cast,long until,double multiplier) {
        boolean active(long now){return until>now&&CASTS.get(cast.owner)==cast&&cast.valid();}
    }
    private static final Map<LivingEntity,List<Weakening>> WEAKENED=new WeakHashMap<>();
    private static void weaken(Cast c,LivingEntity target,int ticks,double multiplier){
        var states=WEAKENED.computeIfAbsent(target,k->new ArrayList<>());states.removeIf(s->s.cast()==c);states.add(new Weakening(c,c.level.getGameTime()+ticks,multiplier));
    }
    public static boolean weakened(LivingEntity target){
        var states=WEAKENED.get(target);
        if(states==null)return false;
        long now=target.level().getGameTime();
        for(int i=0;i<states.size();i++){
            var effect=states.get(i);
            if(effect.active(now)&&MeleeCombat.enemy(effect.cast().owner,target))return true;
        }
        return false;
    }
    private static final class WardShield {float remaining;long until;WardShield(float remaining,long until){this.remaining=remaining;this.until=until;}}
    private static boolean inField(Cast c,LivingEntity target){return target.level()==c.level&&target.getBoundingBox().distanceToSqr(c.origin)<=c.p.radius()*c.p.radius()
        &&visible(c,c.origin.add(0,.5,0),target);}
    private static List<Cast> alliedEffects(LivingEntity target){return CASTS.values().stream().filter(c->c.valid()&&ally(c.owner,target)
        &&(c.field()?inField(c,target):c.p.behaviour().equals("song_of_flame")&&target.distanceToSqr(c.owner)<=c.p.radius()*c.p.radius()&&visible(c,c.owner.getEyePosition(),target))).toList();}
    public static double weaponMultiplier(LivingEntity target){return alliedEffects(target).stream().mapToDouble(c->c.p.weaponMultiplier()).max().orElse(1);}
    public static boolean stasisImmune(LivingEntity target){return alliedEffects(target).stream().anyMatch(c->c.p.behaviour().equals("well_of_radiance"));}
    static boolean inWard(ServerPlayer p){
        for(var c:CASTS.values())if(c.p.behaviour().equals("ward_of_dawn")&&c.valid()&&ally(c.owner,p)&&inField(c,p))return true;
        return false;
    }
    private static void pulseField(Cast c){
        double diameter=2d*c.p.radius();
        for(var target:c.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(c.origin,diameter,diameter,diameter),t->ally(c.owner,t)&&inField(c,t))){
            if(c.p.healPerPulse()>0)SourceHealing.heal(c.owner,target,c.p.healPerPulse());
            if(c.p.behaviour().equals("well_of_radiance")&&target instanceof ServerPlayer recipient)
                SolarPassives.aided(c.owner,recipient);
            // Independent pool: cleanup cannot erase another perk/weapon's shield.
            if(c.p.behaviour().equals("ward_of_dawn")){var shield=c.shields.computeIfAbsent(target,k->new WardShield(0,0));shield.remaining=Math.max(shield.remaining,4.5f);shield.until=c.level.getGameTime()+15;}
        }
        if(c.p.behaviour().equals("ward_of_dawn"))for(var target:enemies(c,c.origin.add(0,.5,0),c.p.radius()))weaken(c,target,15,1.15);
    }
    // AFF7 Work 19 reads the live target frame 0.1 seconds after firing starts.
    private static final int BEAM_CHILD_DELAY_TICKS=2;
    @SubscribeEvent public static void trackBeam(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(!(event.getEntity() instanceof ServerPlayer viewer)||!(event.getTarget() instanceof ServerPlayer owner))return;
        var cast=CASTS.get(owner);
        if(cast==null||cast.beamFrame==null||cast.level!=viewer.serverLevel()||!cast.valid())return;
        var frame=cast.beamFrame;
        NetworkHandler.sendToClientPlayer(new ChaosReachBeamStartPacket(frame.actorId(),frame.castIdentity(),frame.rayTick(),
            frame.sampledTick(),frame.endpoint(),frame.direction(),false,frame.energyFraction(),cast.beamDamageTicks),viewer);
    }
    private static void beam(Cast c,long now){
        boolean hitTick=now>=c.nextBeam;
        boolean childDue=c.pendingBeamStart>=0&&now-c.pendingBeamStart>=BEAM_CHILD_DELAY_TICKS;
        if(c.beamStartTick<0){c.beamStartTick=now;c.pendingBeamStart=now;}
        var line=firingLine(c,c.p.range(),.2);
        var ray=ray(c,line.origin(),line.direction(),c.p.range(),.2);
        if(hitTick){
            c.nextBeam=now+5;
            if(ray.target()!=c.beamTarget){c.beamTarget=ray.target();c.beamHits=0;}
            if(ray.target()!=null){
                var target=ray.target();int prior=target.invulnerableTime;
                target.invulnerableTime=0;
                if(damage(c,target,c.p.damage(),false)){
                    c.beamDamageTicks.add(now);
                    if(++c.beamHits%4==0)SourcePerkBridge.abilityJolt(c.owner,target);
                }else target.invulnerableTime=prior;
            }
        }
        // MC adapter: accepted damage is owned by this paid cast, not by a ray
        // intersection. Its short source modifier and interpolation are restored
        // from these events for a player who starts observing an existing beam.
        c.beamFrame=new ChaosReachBeamStartPacket(c.owner.getId(),c.identity,
            c.beamStartTick,now,ray.end(),ray.end().subtract(line.origin()),childDue,
            (float)c.remaining()/Math.max(c.remaining(),c.initialTicks),
            !c.beamDamageTicks.isEmpty()&&c.beamDamageTicks.getLast()==now?List.of(now):List.of());
        NetworkHandler.sendToTrackingEntityAndSelf(c.beamFrame,c.owner);
        if(childDue)c.pendingBeamStart=-1;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        for(var pending:List.copyOf(PENDING.entrySet()))
            if(pending.getValue().expires()<pending.getKey().level().getGameTime()||!belongs(pending.getKey(),pending.getValue().level(),pending.getValue().profile()))cancelPending(pending.getKey());
        Set<ServerPlayer> flameRecovery=null;
        for(var c:List.copyOf(CASTS.values())){
            if(!c.valid()){if(c.remaining()==0)finishNormally(c.owner);else clear(c.owner);continue;}long now=c.level.getGameTime();
            if(!c.field()&&c.p.element()==GuardianElement.SOLAR&&now%3==0&&SolarPassives.sun(c.owner))c.until++;
            if(c.p.behaviour().equals("nova_warp")){
                if(c.lastPosition!=null)c.travel=c.owner.position().subtract(c.lastPosition);
                c.lastPosition=c.owner.position();
            }
            if(c.voidAction==VoidAction.GUARD&&now>=c.guardUntil){c.animate(VoidAction.NONE);publishBudget(c);}
            var movement=c.p.playerMovement();
            // The guard and the charging stance forgo their travel bonus.
            playerMovement(c.owner,c.p.inventoryHash(),c.guardUntil>now||c.chargeStart>=0?NO_PLAYER_MOVEMENT:movement);
            if(c.maulMotion!=null&&!c.maulMotion.advance(c.owner))c.maulMotion=null;
            if(c.maulSlamRequested&&now>=c.nextSecondary&&!maulAttackLocked(c,now)){
                request(c.owner,6);
                if(CASTS.get(c.owner)!=c)continue;
            }
            if(c.pendingHammers!=null){
                while(!c.pendingHammers.isEmpty()&&c.pendingHammers.peekFirst().releaseAt()<=now){
                    var hammer=c.pendingHammers.removeFirst();
                    spawnProjectiles(c,hammer.damage(),0,0,hammer.ordinal());
                }
            }
            if(c.hammerAction!=null&&now>=c.hammerAction.start()+c.hammerAction.duration()){
                GuardianActionAuthority.stop(c.owner,GuardianActionAuthority.Channel.HUNTER_THROW,c.hammerAction);c.hammerAction=null;
            }
            if(c.wrathRelease>=0&&now>=c.wrathRelease){
                c.wrathRelease=-1;c.wrathRepeat=now+WRATH_INTERVAL;
                wrathCue(c,"impact");
                wrathPair(c);
            }else if(c.wrathRepeat>=0&&now>=c.wrathRepeat){
                c.wrathRepeat=-1;
                wrathPair(c);
            }
            c.projectiles.removeIf(Entity::isRemoved);c.crystals.removeIf(Entity::isRemoved);
            if(c.p.behaviour().equals("chaos_reach"))beam(c,now);
            if(c.chargeStart>=0&&now-c.chargeStart>=Math.max(1,c.p.chargeTicks()))novaBurst(c);
            if(c.guardUntil>now&&now%5==0)c.until-=2;
            if(c.slamHeading!=null)advanceSlam(c,now);
            if(c.p.behaviour().equals("glacial_quake")&&c.owner.isSprinting()){
                for(var crystal:c.level.getEntitiesOfClass(StasisCrystalEntity.class,c.owner.getBoundingBox().inflate(.35)))shatterCrystal(c,crystal);
                for(var target:enemies(c,c.owner.position().add(0,.8,0),1.4))if(StasisCrystalCombat.frozen(target)&&damage(c,target,c.p.shatterDamage(),false))StasisPassives.shatter(c.owner,target,false,ArmorStat.SUPER,2,c.p.shatterDamage());
            }
            if(c.field()&&now>=c.nextPulse){c.nextPulse=now+10;pulseField(c);}
            if(c.p.behaviour().equals("song_of_flame")&&now%10==0){
                for(var player:c.level.getEntitiesOfClass(ServerPlayer.class,c.owner.getBoundingBox().inflate(c.p.radius()),target->ally(c.owner,target)
                    &&target.distanceToSqr(c.owner)<=c.p.radius()*c.p.radius()&&visible(c,c.owner.getEyePosition(),target))){
                    if(flameRecovery==null)flameRecovery=Collections.newSetFromMap(new IdentityHashMap<>());
                    flameRecovery.add(player);
                }
            }
            if(now%5==0)publishBudget(c);
        }
        // Explicit MC adapter: one extra ten-tick recovery per ten server ticks
        // for all three base cooldowns. Overlapping Songs never multiply it.
        if(flameRecovery!=null)for(var player:flameRecovery)SolarPassives.energy(player,10);
        for(var b:List.copyOf(BURNS)){
            if(!(CASTS.get(b.cast().owner)==b.cast())||!b.cast().valid()||b.cast().level.getGameTime()>=b.until()){
                fx(b.cast(),"field_stop",b.origin(),Vec3.ZERO,0,0,b.eventId());BURNS.remove(b);continue;}
            moveBurn(b);if(b.cast().level.getGameTime()%10==0)area(b.cast(),b.origin(),b.cast().p.radius(),b.cast().p.damage()*.35f,false);
        }
        WEAKENED.entrySet().removeIf(e->{
            var target=e.getKey();
            if(!target.isAlive())return true;
            var states=e.getValue();
            long now=target.level().getGameTime();
            for(int i=states.size()-1;i>=0;i--)if(!states.get(i).active(now))states.remove(i);
            return states.isEmpty();
        });
    }
    /** Actual weapon damage, damage resistance, a directional shield and dome
     * crossing protection. Buffs are queried from live owner states, so death or
     * equipment changes remove grants without overwriting another producer. */
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void incoming(LivingIncomingDamageEvent event){
        if(event.isCanceled()||event.getAmount()<=0)return;var target=event.getEntity();DamageSource source=event.getSource();
        if(source instanceof ShotContext.GunDamageSource gun&&source.getEntity() instanceof ServerPlayer attacker
            &&(gun.element()==com.atlanticpho.destiny2mod.component.WeaponElement.SOLAR||gun.element()==com.atlanticpho.destiny2mod.component.WeaponElement.KINETIC)
            &&MeleeCombat.enemy(attacker,target)){
            ServerPlayer caster=null;
            for(var c:CASTS.values())if(c.p.behaviour().equals("song_of_flame")&&c.valid()&&ally(c.owner,attacker)
                &&attacker.distanceToSqr(c.owner)<=c.p.radius()*c.p.radius()&&visible(c,c.owner.getEyePosition(),attacker)){caster=c.owner;break;}
            if(caster!=null)SkillElementCombat.scorch(caster,target,10,ArmorStat.SUPER);
        }
        if(source.getEntity() instanceof ServerPlayer attacker&&MeleeCombat.enemy(attacker,target)){
            var states=WEAKENED.get(target);double weak=1;
            if(states!=null){
                long tick=target.level().getGameTime();
                for(int i=0;i<states.size();i++){
                    var effect=states.get(i);
                    if(effect.active(tick))weak=Math.max(weak,effect.multiplier());
                }
            }
            if(weak>1){
                double existing=SourceDivinityCombat.active(target)?SourceDivinityProfile.WEAKEN:VoidHunterAbilities.standardWeakened(target)?VoidHunterAbilities.WEAKEN_MULTIPLIER:1;
                if(weak>existing)event.setAmount((float)(event.getAmount()*weak/existing));
            }
        }
        // Use the attacker position for the explicit MC dome crossing rule: an
        // already-arrived projectile's impact position is inside the protected volume.
        Vec3 origin=source.getEntity()!=null?source.getEntity().getBoundingBox().getCenter():source.getSourcePosition();
        double resistance=0;float strongest=0;List<WardShield> shields=null;
        for(var c:CASTS.values()){
            if(!c.valid())continue;
            var shield=c.shields.get(target);
            if(shield!=null&&shield.until>target.level().getGameTime()&&shield.remaining>0){
                if(shields==null)shields=new ArrayList<>();
                shields.add(shield);strongest=Math.max(strongest,shield.remaining);
            }
            if(c.owner==target&&!c.field()){
                resistance=Math.max(resistance,c.p.resistance());
                if(c.enhancedDeadshot)
                    resistance=Math.max(resistance,.35);
            }
            if(ally(c.owner,target)&&c.p.behaviour().equals("song_of_flame")&&target.distanceToSqr(c.owner)<=c.p.radius()*c.p.radius()&&visible(c,c.owner.getEyePosition(),target))resistance=Math.max(resistance,c.p.resistance());
            if(c.p.behaviour().equals("ward_of_dawn")&&ally(c.owner,target)&&inField(c,target)&&origin!=null&&origin.distanceToSqr(c.origin)>c.p.radius()*c.p.radius()){
                c.fieldHealth-=event.getAmount();event.setAmount(0);if(c.fieldHealth<=0)c.until=c.level.getGameTime();break;
            }
            if(c.level==target.level()&&c.p.behaviour().equals("sentinel_shield")&&c.guardUntil>c.level.getGameTime()&&origin!=null&&ally(c.owner,target)
                &&target.distanceToSqr(c.owner)<=c.p.radius()*c.p.radius()){
                Vec3 forward=c.owner.getLookAngle(),toward=origin.subtract(c.owner.getEyePosition()),behind=target.getBoundingBox().getCenter().subtract(c.owner.getEyePosition());
                if(toward.lengthSqr()>1e-6&&toward.normalize().dot(forward)>.35&&(target==c.owner||behind.dot(forward)<.5))resistance=Math.max(resistance,.9);
            }
        }
        if(resistance>0)event.setAmount((float)(event.getAmount()*(1-resistance)));

        float used=Math.min(strongest,event.getAmount());if(used>0){for(var shield:shields)shield.remaining=Math.max(0,shield.remaining-used);event.setAmount(event.getAmount()-used);}
    }
    /** Server invisibility is queried separately from presentation; no unrelated
     * vanilla potion is removed by cleanup. Client can use trackingState. */
    public static boolean spectralInvisible(ServerPlayer owner){var c=CASTS.get(owner);return c!=null&&c.valid()&&c.invisibleUntil>c.level.getGameTime();}
    private static void fx(Cast c,String phase,Vec3 position,Vec3 direction,float radius,int duration,long id){
        // These attacks already sent the selected cast above. A melee range, dash
        // radius or shatter radius is not an airborne-attack selector.
        if(phase.equals("impact")&&(c.p.behaviour().equals("glacial_quake")||c.p.behaviour().equals("winters_wrath")))return;
        GuardianElementFx.send(c.owner,c.p.inventoryHash(),c.p.element(),phase,position,direction,radius,duration,id);
    }
    public static void cancel(ServerPlayer owner){
        var c=CASTS.get(owner);if(c!=null&&c.p.behaviour().equals("chaos_reach")&&c.valid()){
            int refund=(int)((long)FistsRules.CHARGE*c.remaining()/c.p.durationTicks()/2); // explicit MC 50% retention cap
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())+refund));
        }
        finishNormally(owner);
    }
    /** The paid lifetime ends first; the own short put-away is only presentation. */
    private static void finishNormally(ServerPlayer owner){
        var c=CASTS.get(owner);
        boolean putAway=c!=null&&c.p.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK
            &&belongs(owner,c.level,c.p)&&!SourcePerkBridge.suppressed(owner);
        boolean goldenPutAway=c!=null&&NativeHunterGoldenActions.owns(c.p.inventoryHash())
            &&belongs(owner,c.level,c.p)&&!SourcePerkBridge.suppressed(owner);
        long inventory=c==null?0:c.p.inventoryHash();
        long parent=c==null?0:c.identity;clear(owner,false);
        if(putAway)NativeDaybreakEquipmentActions.putAway(owner,parent);
        if(goldenPutAway)NativeHunterGoldenActions.putAway(owner,inventory,parent);
    }
    /** Death, disconnect, selected-super/loadout changes never refund energy. */
    public static void clear(ServerPlayer owner){
        clear(owner,true);
    }
    private static void clear(ServerPlayer owner,boolean interrupted){
        NativeDaybreakEquipmentActions.clear(owner);
        NativeHunterGoldenActions.clear(owner);
        NativeHunterSuperMovement.clear(owner);
        NativeDaybreakActions.end(owner);NativeWarlockSuperMovement.clear(owner);
        cancelPending(owner);NativeSolarSuperMovement.clear(owner,"super_lifecycle_clear");playerMovement(owner,0,NO_PLAYER_MOVEMENT);var c=CASTS.remove(owner);if(c==null)return;
        if(c.p.inventoryHash()==1081893461L||c.p.element()==GuardianElement.VOID){
            if(interrupted)NativeArcAbilityEvents.stop(owner,c.identity);else NativeArcAbilityEvents.end(owner,c.identity);
        }
        if(NativeHunterGoldenActions.owns(c.p.inventoryHash()))NativeHunterGoldenActions.ended(owner,c.identity);
        if(c.p.inventoryHash()==2274196884L)com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.send(owner,c.identity,false);
        if(c.p.inventoryHash()==2274196887L){
            if(interrupted)com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket.stop(owner,c.identity);
            else com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket.end(owner,c.identity);
        }
        if(c.p.inventoryHash()==2747500761L)NativeHammerOfSolEvents.ended(owner,c.identity,!owner.isAlive()||owner.isRemoved()||owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(owner));
        if(c.p.inventoryHash()==2747500760L){NativeBurningMaulAttackActions.ended(owner,c.identity);NativeBurningMaulEvents.ended(owner,c.identity,!owner.isAlive()||owner.isRemoved()||owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(owner));}
        fx(c,c.field()?"field_stop":"super_stop",c.origin,Vec3.ZERO,0,0,c.eventId);
        if(c.hammerAction!=null)GuardianActionAuthority.stop(owner,GuardianActionAuthority.Channel.HUNTER_THROW,c.hammerAction);
        // Released sword waves and Solar hammers own their contact and end phases.
        boolean independentFlight=c.p.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK
            ||c.p.inventoryHash()==NativeSolarSuperMovement.HAMMER_OF_SOL;
        if(interrupted||!independentFlight)c.projectiles.forEach(Entity::discard);
        c.crystals.forEach(Entity::discard);c.projectiles.clear();c.crystals.clear();
        for(var b:List.copyOf(BURNS))if(b.cast()==c){fx(c,"field_stop",b.origin(),Vec3.ZERO,0,0,b.eventId());BURNS.remove(b);}
        WEAKENED.entrySet().removeIf(e->{e.getValue().removeIf(s->s.cast()==c);return e.getValue().isEmpty();});
        c.shields.clear();
        clearInvisibility(c);
        owner.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);FistsAbilities.sync(owner);
        if(!interrupted&&c.p.inventoryHash()==2021620139L&&belongs(owner,c.level,c.p)&&!SourcePerkBridge.suppressed(owner))
            com.atlanticpho.destiny2mod.network.GuardianRoamingSuperStatePacket.quakeEnd(owner,c.identity);
        else com.atlanticpho.destiny2mod.network.GuardianRoamingSuperStatePacket.send(owner);
        SourcePerkBridge.clearAbilitySuppression(owner,ArmorStat.SUPER);
        SkillElementCombat.clear(owner,ArmorStat.SUPER);
    }
    private static void enterSpectralCloak(Cast c){
        int ticks=c.remaining();
        if(ticks<=0)return;
        long now=c.level.getGameTime();
        if(c.invisibleUntil<=now){
            var prior=c.owner.getEffect(MobEffects.INVISIBILITY);
            if(prior==null||(!prior.isInfiniteDuration()&&prior.getDuration()<ticks&&prior.getAmplifier()==0)){
                if(c.owner.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,ticks,0,false,false,true)))
                    c.invisibleUntil=now+ticks;
            }
        }
    }
    private static void clearInvisibility(Cast c){
        var owner=c.owner;var invisible=owner.getEffect(MobEffects.INVISIBILITY);long now=owner.level().getGameTime();
        if(c.invisibleUntil>now&&invisible!=null&&invisible.getAmplifier()==0&&Math.abs(invisible.getDuration()-(c.invisibleUntil-now))<=1){
            owner.removeEffect(MobEffects.INVISIBILITY);if(c.priorInvisibility!=null&&c.priorInvisibilityUntil>now)
                owner.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,(int)(c.priorInvisibilityUntil-now),c.priorInvisibility.getAmplifier(),c.priorInvisibility.isAmbient(),c.priorInvisibility.isVisible(),c.priorInvisibility.showIcon()));
        }
        c.invisibleUntil=0;
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){
        for(var c:List.copyOf(CASTS.values()))clear(c.owner);CASTS.clear();PENDING.clear();LAST_RELEASE.clear();BURNS.clear();WEAKENED.clear();
    }
    private NativeRoamingSupers(){}
}
