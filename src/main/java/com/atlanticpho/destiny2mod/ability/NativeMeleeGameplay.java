package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.Payload;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** MC gameplay for source-bound native melee presentation. Release ticks and
 * numerical parameters are bundled MC choices, never inferred native events. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeMeleeGameplay {
    public enum Mode { PROJECTILE, STRIKE, PROXIMITY_KNIFE, HAMMER_STRIKE, SHIELD_BASH, PHANTOM_SURGE, BALL_LIGHTNING, CHAIN_LIGHTNING }
    /** Optional, explicit MC mechanics. Zero means unused, never a native default. */
    public record Mechanics(int maxCharges,int sprintTicks,double reach,int blindTicks,int amplifiedTicks,int boltCharges,
        int radiantTicks,double radiantMultiplier,int armTicks,double triggerRadius,int trapTicks,double coneDegrees,
        double coneReach,float coneDamage,double voidBonusMultiplier,float hitShield,float killShield,int shieldTicks,
        double killEnergyFraction,int freezeHits,int freezeWindowTicks,int freezeTicks) {}
    public record Profile(long inventoryHash,GuardianClass guardianClass,GuardianElement element,int releaseTick,int cooldownTicks,
        double speed,int projectiles,double spreadDegrees,Payload payload,int dashTicks,double dashSpeed,int delayedTicks,
        float delayedDamage,double delayedRadius,double pickupEnergyFraction,Mode mode,Mechanics mechanics){ }
    private static final class Profiles {private static final Map<Long,Profile> VALUES=load();}
    public static Profile profile(long inventoryHash){return Profiles.VALUES.get(inventoryHash);}
    public static Collection<Profile> profiles(){return Profiles.VALUES.values();}
    private static Map<Long,Profile> load(){
        var profiles=new LinkedHashMap<Long,Profile>();
        try(var stream=NativeMeleeGameplay.class.getResourceAsStream("/data/destiny2mod/guardian_native_melee_gameplay.json")){
            if(stream==null)throw new IllegalStateException("Missing native melee gameplay adapters");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                var absentMechanics=new JsonObject();
                for(var raw:root.getAsJsonArray("entries")){
                    var row=raw.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();
                    var kind=GuardianClass.valueOf(row.get("character_class").getAsString().toUpperCase(Locale.ROOT));
                    var element=GuardianElement.byId(row.get("element").getAsString()).orElseThrow();
                    var motion=row.getAsJsonObject("source_projectile");
                    int release=motion==null?row.get("release_tick").getAsInt():(int)Math.ceil(motion.get("request_seconds").getAsDouble()*20);
                    int cooldown=row.get("cooldown_ticks").getAsInt();
                    double speed=motion==null?row.get("speed").getAsDouble():NativeSkillMetric.blocks(motion.get("speed_source_units_per_second").getAsDouble())/20;
                    int count=row.get("projectiles").getAsInt();double spread=row.get("spread_degrees").getAsDouble();
                    var p=row.getAsJsonObject("payload");
                    double gravity=p.get("gravity").getAsDouble();
                    if(hash==852252789L){
                        speed=NativeThrowingHammerSourceMotion.initialSpeedBlocksPerTick();
                        gravity=NativeThrowingHammerSourceMotion.hostGravityBlocksPerTickSquared();
                    }
                    var payload=new Payload("melee",element,p.get("direct_damage").getAsFloat(),p.get("splash_damage").getAsFloat(),p.get("splash_radius").getAsDouble(),
                        p.get("lifetime_ticks").getAsInt(),gravity,p.get("drag").getAsDouble(),p.get("freeze_ticks").getAsInt(),p.get("slow_ticks").getAsInt(),
                        p.get("scorch_stacks").getAsInt(),p.get("volatile_ticks").getAsInt(),p.get("bounces").getAsInt(),p.get("recoverable").getAsBoolean(),p.get("knockback").getAsDouble(),
                        p.get("ignite_scorched").getAsBoolean(),p.get("tracking_radius").getAsDouble(),p.get("tracking_turn").getAsDouble(),0);
                    int dashTicks=integer(row,"dash_ticks"),delayedTicks=integer(row,"delayed_ticks");
                    double dashSpeed=number(row,"dash_speed"),delayedRadius=number(row,"delayed_radius"),pickup=number(row,"pickup_energy_fraction");
                    float delayedDamage=(float)number(row,"delayed_damage");
                    var mode=row.has("mode")?Mode.valueOf(row.get("mode").getAsString().toUpperCase(Locale.ROOT)):Mode.PROJECTILE;
                    var m=row.has("mechanics")?row.getAsJsonObject("mechanics"):absentMechanics;
                    var mechanics=new Mechanics(m.has("max_charges")?integer(m,"max_charges"):1,integer(m,"sprint_ticks"),number(m,"reach"),
                        integer(m,"blind_ticks"),integer(m,"amplified_ticks"),integer(m,"bolt_charges"),integer(m,"radiant_ticks"),
                        m.has("radiant_multiplier")?number(m,"radiant_multiplier"):1,integer(m,"arm_ticks"),number(m,"trigger_radius"),integer(m,"trap_ticks"),
                        number(m,"cone_degrees"),number(m,"cone_reach"),(float)number(m,"cone_damage"),m.has("void_bonus_multiplier")?number(m,"void_bonus_multiplier"):1,
                        (float)number(m,"hit_shield"),(float)number(m,"kill_shield"),integer(m,"shield_ticks"),number(m,"kill_energy_fraction"),integer(m,"freeze_hits"),integer(m,"freeze_window_ticks"),integer(m,"freeze_ticks"));
                    var profile=new Profile(hash,kind,element,release,cooldown,speed,count,spread,payload,dashTicks,dashSpeed,delayedTicks,delayedDamage,delayedRadius,pickup,mode,mechanics);
                    profiles.put(hash,profile);
                }
            }
        }catch(java.io.IOException ex){throw new IllegalStateException("Cannot load native melee gameplay",ex);}
        return Map.copyOf(profiles);
    }
    private static int integer(JsonObject row,String key){return row.has(key)?row.get(key).getAsInt():0;}
    private static double number(JsonObject row,String key){return row.has(key)?row.get(key).getAsDouble():0;}
    /** Minimum measured horizontal travel per tick, explicitly MC validation. */
    public static final double SPRINT_MIN_DISTANCE=.02;
    private record Sprint(ServerLevel level,GuardianClass kind,GuardianElement element,long started,long last,Vec3 position) {}
    private static final Map<ServerPlayer,Sprint> SPRINTS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> LAST_TICK=new WeakHashMap<>();
    private static int capacity(ServerPlayer owner,Profile profile){
        return profile.inventoryHash()==2028772231L&&StasisPassives.has(owner,StasisPassives.STORM)?2:profile.mechanics().maxCharges();
    }
    private static CompoundTag chargesTag(ServerPlayer owner,Profile profile){
        var data=owner.getPersistentData();String key="d2_melee_charges_"+profile.inventoryHash();
        if(!data.contains(key)){var state=new CompoundTag();state.putInt("available",capacity(owner,profile));data.put(key,state);}
        return data.getCompound(key);
    }
    /** Reserve charges persist through cancel/selection cleanup; cleanup never mints energy. */
    public static int charges(ServerPlayer owner,Profile profile){
        if(profile==null)return 0;if(capacity(owner,profile)==1)return owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0?1:0;
        var tag=chargesTag(owner,profile);int count=Math.clamp(tag.getInt("available"),0,capacity(owner,profile));
        int remaining=Math.clamp(tag.getInt("remaining"),0,profile.cooldownTicks());
        // Existing energy-return consumers publish through MELEE_COOLDOWN. An
        // external full refill restores one spent charge, not both reserves.
        if(count==0)remaining=Math.min(remaining,owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()));
        if(count<capacity(owner,profile)&&remaining<=0){count++;remaining=count==capacity(owner,profile)?0:profile.cooldownTicks();}
        tag.putInt("available",count);tag.putInt("remaining",remaining);return count;
    }
    static int rechargeTicks(ServerPlayer p){
        var entry=NativeMeleeAnimations.selected(p);
        var profile=entry==null?null:profile(entry.inventoryHash());
        if(profile==null||capacity(p,profile)==1)return p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        int missing=capacity(p,profile)-charges(p,profile);
        return missing==0?0:chargesTag(p,profile).getInt("remaining")+(missing-1)*profile.cooldownTicks();
    }
    /** Fractional recharge must also reach a hidden reserve while the first charge is ready. */
    static void refundTicks(ServerPlayer owner,int ticks){
        var selected=NativeMeleeAnimations.selected(owner);
        var profile=selected==null?null:profile(selected.inventoryHash());
        int cooldown=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        if(profile!=null&&capacity(owner,profile)>1){
            int before=charges(owner,profile);
            if(before==capacity(owner,profile))return;
            var tag=chargesTag(owner,profile);
            tag.putInt("remaining",Math.max(0,tag.getInt("remaining")-ticks));
            int after=charges(owner,profile);
            owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),after>0?0:tag.getInt("remaining"));
        }else if(cooldown>0)owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),Math.max(0,cooldown-ticks));
        if(cooldown!=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()))ArcAbilities.sync(owner);
    }
    /** One accepted energy-return event restores one charge. A spare charge
     * already publishes cooldown zero, so that scalar alone cannot refill it. */
    static void restoreOneCharge(ServerPlayer owner,Profile profile){
        if(capacity(owner,profile)>1){
            charges(owner,profile);
            restoreOneCharge(chargesTag(owner,profile),capacity(owner,profile));
        }
        owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
    }
    /** The actual saved charge mutation, independent of player/world setup. */
    static int restoreOneCharge(CompoundTag state,int maximum){
        int restored=Math.min(maximum,state.getInt("available")+1);
        state.putInt("available",restored);
        if(restored==maximum)state.putInt("remaining",0);
        return restored;
    }
    public static boolean ready(ServerPlayer player,Profile profile){
        if(profile==null||!belongs(player,player.serverLevel(),profile)||player.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())!=0||charges(player,profile)<=0)return false;
        if(profile.mechanics().sprintTicks()>0){var sprint=SPRINTS.get(player);long now=player.level().getGameTime();
            return player.isSprinting()&&sprint!=null&&sprint.level()==player.serverLevel()&&sprint.kind()==profile.guardianClass()
                &&sprint.element()==profile.element()&&now-sprint.last()<=1&&now-sprint.started()>=profile.mechanics().sprintTicks();}
        return true;
    }
    public static void spend(ServerPlayer player,Profile profile){
        if(!ready(player,profile))return;
        if(capacity(player,profile)>1){
            int before=charges(player,profile);var tag=chargesTag(player,profile);
            if(before==capacity(player,profile))tag.putInt("remaining",profile.cooldownTicks());
            tag.putInt("available",before-1);player.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),before>1?0:Math.max(1,tag.getInt("remaining")));
        }else player.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),profile.cooldownTicks());
        SourcePerkBridge.abilityUsed(player,"melee",SkillElementCombat.weaponElement(profile.element()));
    }
    private static final Map<ServerPlayer,LinkedHashSet<Long>> RELEASES=new WeakHashMap<>();
    private static final class Dash {
        final ServerPlayer owner;final ServerLevel level;final Profile profile;final long castIdentity;final Vec3 direction;final Set<UUID> hit=new HashSet<>();int age;boolean rewardedKill;
        final NativeCastTranslations.Track path;final boolean phantomAir;
        double step(){
            if(path==null)return profile.dashSpeed();
            // Warp only the forward curve to the MC sweep window and range.
            // This dash remains the sole owner of displacement and hit tests.
            double scale=(double)path.duration/profile.dashTicks();
            return (path.blocks(age*scale)-path.blocks((age-1)*scale))
                    *profile.dashSpeed()*profile.dashTicks()/path.blocks(path.duration);
        }
        Dash(ServerPlayer owner,Profile profile,long castIdentity,boolean phantomAir){this.owner=owner;this.level=owner.serverLevel();this.profile=profile;this.castIdentity=castIdentity;
            this.phantomAir=profile.mode()==Mode.PHANTOM_SURGE&&phantomAir;
            path=profile.mode()==Mode.PHANTOM_SURGE?NativeCastTranslations.phantom(this.phantomAir):null;
            Vec3 look=owner.getLookAngle();direction=profile.mode()==Mode.PROJECTILE?look.normalize():new Vec3(look.x,0,look.z).normalize();}
    }
    private static final class Sticky {
        final ServerPlayer owner;final ServerLevel level;final LivingEntity target;final Profile profile;final long until;
        Vec3 point;
        Sticky(ServerPlayer owner,ServerLevel level,LivingEntity target,Profile profile,long until){this.owner=owner;this.level=level;this.target=target;this.profile=profile;this.until=until;point=target.getBoundingBox().getCenter();}
    }
    private static final Map<ServerPlayer,Dash> DASHES=new WeakHashMap<>();
    private static final Map<ServerPlayer,List<Sticky>> STICKIES=new IdentityHashMap<>();
    private static final Map<ServerPlayer,Set<GuardianSkillProjectileEntity>> PROJECTILES=new IdentityHashMap<>();
    public static void launched(ServerPlayer owner,GuardianSkillProjectileEntity projectile){
        PROJECTILES.computeIfAbsent(owner,k->new LinkedHashSet<>()).add(projectile);
    }
    public static void removed(ServerPlayer owner,GuardianSkillProjectileEntity projectile){
        var live=PROJECTILES.get(owner);
        if(live!=null&&live.remove(projectile)&&live.isEmpty())PROJECTILES.remove(owner);
    }
    public static void release(ServerPlayer owner,long inventoryHash,long castIdentity){
        release(owner,inventoryHash,castIdentity,false);
    }
    static void release(ServerPlayer owner,long inventoryHash,long castIdentity,boolean phantomAir){
        var profile=profile(inventoryHash);if(profile==null||castIdentity<=0||!owner.isAlive()||owner.isRemoved())return;
        if(!belongs(owner,owner.serverLevel(),profile))return;
        var seen=RELEASES.computeIfAbsent(owner,k->new LinkedHashSet<>());if(!seen.add(castIdentity))return;
        while(seen.size()>64)seen.remove(seen.iterator().next());
        if(profile.dashTicks()>0){
            SPRINTS.remove(owner);var dash=new Dash(owner,profile,castIdentity,phantomAir);DASHES.put(owner,dash);
            if(inventoryHash==852252788L)NativeHammerStrikeEvents.released(owner,castIdentity,owner.getEyePosition(),dash.direction);
            return;
        }
        if(profile.mode()==Mode.CHAIN_LIGHTNING){ArcClassAbilities.chainLightning(owner,castIdentity);return;}
        if(profile.mode()==Mode.STRIKE){strike(owner,profile,castIdentity);return;}
        Vec3 forward=owner.getLookAngle().normalize(),origin=owner.getEyePosition();
        if(profile.mode()!=Mode.BALL_LIGHTNING)origin=origin.add(forward.scale(.35)).add(0,-.15,0);
        for(int i=0;i<profile.projectiles();i++){
            double offset=(i-(profile.projectiles()-1)/2d)*profile.spreadDegrees();
            Vec3 direction=forward.yRot((float)Math.toRadians(offset));
            // Three source-described bolts are distinct MC entities. Their
            // source helix trajectory has not been recovered.
            var projectile=GuardianSkillProjectileEntity.spawn(owner,inventoryHash,origin,direction.scale(profile.speed()),profile.payload(),castIdentity,i);
            if(projectile!=null&&(inventoryHash==1470370539L||inventoryHash==1470370538L))NativeSolarWarlockMeleeEvents.released(projectile,i);
        }
        if(profile.mode()!=Mode.BALL_LIGHTNING&&inventoryHash!=2543177538L
                &&inventoryHash!=com.atlanticpho.destiny2mod.network.SolarWarlockMeleeLifecyclePacket.CELESTIAL)
            owner.level().playSound(null,owner.blockPosition(),SoundEvents.SNOWBALL_THROW,SoundSource.PLAYERS,.55f,profile.element()==GuardianElement.STASIS?.65f:1.05f);
    }
    public static void recoverHammer(ServerPlayer owner,boolean hitTarget){
        var profile=profile(852252789L);if(profile==null||owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()!=GuardianElement.SOLAR)return;
        int cooldown=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        double fraction=Math.min(1,profile.pickupEnergyFraction()+.2*ArmorStatRules.high(ArmorEffects.value(owner,ArmorStat.MELEE)));
        owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),Math.max(0,cooldown-(int)Math.round(profile.cooldownTicks()*fraction)));
        if(hitTarget)SolarPassives.BRIDGE.cure(owner,1);
        GuardianAbilities.sync(owner);
    }
    private static boolean belongs(ServerPlayer owner,ServerLevel level,Profile profile){
        return owner.isAlive()&&!owner.isRemoved()&&owner.serverLevel()==level&&GuardianPlayerInstances.canPublish(owner)
            &&!owner.hasDisconnected()&&!owner.isSpectator()&&!owner.isPassenger()&&!owner.isSleeping()&&!owner.isFallFlying()
            &&owner.containerMenu==owner.inventoryMenu&&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==profile.guardianClass()
            &&owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()==profile.element()
            &&owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).guardianClass()==profile.guardianClass()
            &&!SourcePerkBridge.suppressed(owner);
    }
    private static void strike(ServerPlayer owner,Profile profile,long identity){
        Vec3 from=owner.getEyePosition(),to=from.add(owner.getLookAngle().scale(profile.mechanics().reach()));
        LivingEntity best=null;Vec3 impact=null;double nearest=from.distanceToSqr(to)+1e-6;
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(.35),t->MeleeCombat.enemy(owner,t))){
            var box=target.getBoundingBox().inflate(.2);Vec3 point=box.contains(from)?from:box.clip(from,to).orElse(null);
            if(point!=null&&from.distanceToSqr(point)<nearest&&MeleeCombat.visible(owner,from,point)){best=target;impact=point;nearest=from.distanceToSqr(point);}
        }
        if(best!=null&&SkillElementCombat.hurt(owner,best,ArmorStat.MELEE,profile.element(),profile.payload().directDamage(),owner)){
            SkillElementCombat.apply(owner,best,profile.payload(),from);NativeMeleeStatuses.hit(owner,best,profile,impact);
            if(profile.inventoryHash()==2716335210L){
                disorientImpact(owner,profile.inventoryHash(),identity,impact);
            }else GuardianElementFx.send(owner,profile.inventoryHash(),profile.element(),"impact",impact,owner.getLookAngle(),.7f,10,GuardianElementFx.nextId());
        }
    }
    private static void disorientImpact(ServerPlayer owner,long inventory,long cast,Vec3 impact){
        ArcGrenadeContactPacket.send(owner,inventory,cast,impact,owner.getLookAngle());
        // 80C35601 Work1, sphere 9138. Its two BA85 selectors split player and nonplayer recipients.
        double radius=NativeSkillMetric.blocks(9.0);
        double diameter=2d*radius;
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(impact,diameter,diameter,diameter),e->MeleeCombat.enemy(owner,e))){
            if(target.getBoundingBox().distanceToSqr(impact)<=radius*radius&&MeleeCombat.visible(owner,impact,target.getBoundingBox().getCenter()))
                ArcGrenadeContactPacket.selectedRecipient(owner,inventory,cast,target,impact,-1);
        }
    }
    /** Called only at the shared entity's swept collision, before generic damage.
     * True consumes that transport; the resulting trap owns its own lifetime. */
    public static boolean projectileImpact(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point){
        return NativeProximityKnifeGameplay.projectileImpact(projectile,direct,point)
            ||NativeHunterSolarKnifeGameplay.projectileImpact(projectile,direct,point);
    }
    /** Called after an accepted real projectile hit, never for a preview. */
    /** A real swept collision owns this visual event, independently of whether
     * damage succeeds. Only these two source-owned Solar melee layers consume
     * it. The twelve-tick packet window is an MC transport choice; their source
     * particles still expire at the recorded half-second age. */
    public static void projectileVisualImpact(GuardianSkillProjectileEntity projectile,Vec3 point){
        long hash=projectile.inventoryHash();
        if(projectile.payload()==null||!"melee".equals(projectile.payload().kind())||(hash!=1470370538L&&hash!=1470370539L))return;
        var profile=profile(hash);
        if(profile==null||!(projectile.getOwner() instanceof ServerPlayer owner)
            ||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected()||!GuardianPlayerInstances.canPublish(owner)
            ||projectile.level()!=owner.serverLevel())return;
        // impact() has already checked the launched projectile's validOwner.
        // Opening a menu after launch does not undo that real collision.
        GuardianElementFx.send(owner,hash,profile.element(),"impact",point,projectile.launchDirection(),0,12,GuardianElementFx.nextId());
    }
    public static void projectileHit(GuardianSkillProjectileEntity projectile,LivingEntity target,Vec3 point){
        var profile=profile(projectile.inventoryHash());
        if(profile!=null&&projectile.getOwner() instanceof ServerPlayer owner&&belongs(owner,owner.serverLevel(),profile)){
            NativeMeleeStatuses.hit(owner,target,profile,point);
            if(profile.inventoryHash()==2299867342L)
                ArcGrenadeContactPacket.selectedRecipient(owner,profile.inventoryHash(),projectile.castIdentity(),target,point,-1);
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer owner))return;
        long now=owner.level().getGameTime();if(Objects.equals(LAST_TICK.put(owner,now),now))return;
        var loadout=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&owner.isSprinting()&&!SourcePerkBridge.suppressed(owner)){
            var sprint=SPRINTS.get(owner);boolean continuous=sprint!=null&&sprint.level()==owner.serverLevel()&&sprint.kind()==loadout.guardianClass()&&sprint.element()==loadout.element()&&now-sprint.last()<=1
                &&owner.position().subtract(sprint.position()).horizontalDistanceSqr()>=SPRINT_MIN_DISTANCE*SPRINT_MIN_DISTANCE;
            SPRINTS.put(owner,new Sprint(owner.serverLevel(),loadout.guardianClass(),loadout.element(),continuous?sprint.started():now,now,owner.position()));
        }else SPRINTS.remove(owner);
        for(var profile:profiles())if(profile.guardianClass()==loadout.guardianClass()&&profile.element()==loadout.element()&&capacity(owner,profile)>1){
            var tag=chargesTag(owner,profile);if(tag.getInt("available")<capacity(owner,profile))
                tag.putInt("remaining",Math.max(0,tag.getInt("remaining")-ArmorEffects.step(owner,ArmorStat.MELEE)));
            charges(owner,profile);
        }
        var dash=DASHES.get(owner);if(dash!=null){
            if(!belongs(owner,dash.level,dash.profile))endDash(dash,true);
            else if(dash.age++>=dash.profile.dashTicks())endDash(dash,false);
            else dash(dash);
        }
        var pending=STICKIES.get(owner);
        if(pending==null)return;
        for(var sticky:List.copyOf(pending)){
            if(STICKIES.get(owner)!=pending)break;
            if(!belongs(owner,sticky.level,sticky.profile)||sticky.target.level()!=sticky.level){pending.remove(sticky);continue;}
            if(!sticky.target.isRemoved())sticky.point=sticky.target.getBoundingBox().getCenter();
            if(owner.level().getGameTime()>=sticky.until){
                pending.remove(sticky);
                SkillElementCombat.splash(owner,sticky.point,sticky.profile.delayedRadius(),sticky.profile.delayedDamage(),ArmorStat.MELEE,sticky.profile.element(),null,null);
                for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,new AABB(sticky.point,sticky.point).inflate(sticky.profile.delayedRadius()),t->MeleeCombat.enemy(owner,t)))
                    if(target.getBoundingBox().distanceToSqr(sticky.point)<=sticky.profile.delayedRadius()*sticky.profile.delayedRadius()
                        &&MeleeCombat.visible(owner,sticky.point,target.getBoundingBox().getCenter()))SkillElementCombat.slow(owner,target,sticky.profile.payload().slowTicks());
            }
        }
        if(pending.isEmpty())STICKIES.remove(owner,pending);
    }
    private static void dash(Dash dash){
        var owner=dash.owner;Vec3 from=owner.position().add(0,owner.getBbHeight()*.55,0),motion=dash.direction.scale(dash.step()),to=from.add(motion);
        if(!owner.level().hasChunkAt(BlockPos.containing(to))||!owner.level().getWorldBorder().isWithinBounds(owner.getBoundingBox().move(motion))){endDash(dash,true);return;}
        var block=owner.level().clip(new net.minecraft.world.level.ClipContext(from,to,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner));
        Vec3 stop=block.getType()==HitResult.Type.MISS?to:block.getLocation();var barrier=BarricadeEntity.trace(owner.level(),from,stop);
        if(barrier!=null)stop=barrier.getLocation();
        if(dash.age==1&&dash.profile.mode()==Mode.PHANTOM_SURGE){
            // The selected 20E3+D8 action actor belongs to the attacker (245298
            // 73A751..73A8BE). Keep the existing phase IDs for the two variants.
            // MC starts it on the first admitted sweep, including an empty sweep.
            // The payload carries the clipped step even if interpolation resets.
            GuardianElementFx.send(owner,dash.profile.inventoryHash(),dash.profile.element(),
                    dash.phantomAir?"impact_child":"impact",from,stop.subtract(from),.8f,10,GuardianElementFx.nextId());
        }
        var hits=new ArrayList<LivingEntity>();
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,stop).inflate(.5),t->MeleeCombat.enemy(owner,t)&&!dash.hit.contains(t.getUUID()))){
            var box=target.getBoundingBox().inflate(.3);Vec3 point=box.contains(from)?from:box.clip(from,stop).orElse(null);
            if(point!=null&&MeleeCombat.visible(owner,from,point))hits.add(target);
        }
        hits.sort(Comparator.comparingDouble(t->t.getBoundingBox().distanceToSqr(from)));
        for(var best:hits){
            dash.hit.add(best.getUUID());dashHit(dash,best,from);
            if(dash.profile.mode()!=Mode.PHANTOM_SURGE){endDash(dash,false);return;}
        }
        if(DASHES.get(owner)!=dash||!belongs(owner,dash.level,dash.profile)){endDash(dash,true);return;}
        if(barrier!=null||block.getType()!=HitResult.Type.MISS){endDash(dash,false);return;}
        // Actual movement is computed by the server's collision solver. The
        // position packet only publishes the accepted result to this player.
        Vec3 before=owner.position();owner.move(MoverType.SELF,motion);Vec3 moved=owner.position().subtract(before);
        owner.connection.teleport(owner.getX(),owner.getY(),owner.getZ(),owner.getYRot(),owner.getXRot());owner.fallDistance=0;
        owner.connection.resetPosition();
        if(moved.lengthSqr()<motion.lengthSqr()*.2)endDash(dash,false);
    }
    private static void endDash(Dash dash,boolean cancelled){
        if(!DASHES.remove(dash.owner,dash))return;
        if(dash.profile.inventoryHash()==852252788L)NativeHammerStrikeEvents.dashEnded(dash.owner,dash.castIdentity,cancelled);
        stopMotion(dash.owner);
    }
    private static void shield(ServerPlayer owner,float amount,int ticks){
        if(amount>0&&ticks>0)SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.MELEE,amount,ticks);
    }
    private static void dashHit(Dash dash,LivingEntity target,Vec3 from){
        var owner=dash.owner;var profile=dash.profile;var m=profile.mechanics();float damage=profile.payload().directDamage();
        if(!belongs(owner,dash.level,profile))return;
        if(profile.inventoryHash()==852252788L){NativeHammerStrikeEvents.contact(owner,dash.castIdentity,target,from,dash.direction);return;}
        if(profile.mode()==Mode.PHANTOM_SURGE&&SourcePerkBridge.hasVoidDebuff(target))damage*=m.voidBonusMultiplier();
        if(!SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,profile.element(),damage,owner))return;
        SkillElementCombat.apply(owner,target,profile.payload(),from);
        if(profile.mode()!=Mode.PHANTOM_SURGE)
            GuardianElementFx.send(owner,profile.inventoryHash(),profile.element(),"impact",
                    target.getBoundingBox().getCenter(),dash.direction,.8f,10,GuardianElementFx.nextId());
        if(profile.delayedTicks()>0)STICKIES.computeIfAbsent(owner,k->new ArrayList<>()).add(new Sticky(owner,dash.level,target,profile,owner.level().getGameTime()+profile.delayedTicks()));
        if(profile.mode()==Mode.SHIELD_BASH&&target.isAlive())SourcePerkBridge.suppress(owner,target,ArmorStat.MELEE);
        shield(owner,m.hitShield(),m.shieldTicks());
        if(!target.isAlive()){
            // Phantom's extra reward is once per cast; hitting several targets
            // still grants the separate source-described per-hit shield.
            if(profile.mode()!=Mode.PHANTOM_SURGE||!dash.rewardedKill){
                dash.rewardedKill=true;shield(owner,m.killShield(),m.shieldTicks());
                int refund=(int)Math.round(profile.cooldownTicks()*m.killEnergyFraction());
                if(refund>0){owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),Math.max(0,owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())-refund));GuardianAbilities.sync(owner);}
            }
        }
    }
    private static void stopMotion(ServerPlayer owner){
        if(owner.isRemoved())return;owner.setDeltaMovement(Vec3.ZERO);owner.hurtMarked=true;if(!owner.hasDisconnected())owner.connection.send(new ClientboundSetEntityMotionPacket(owner));
    }
    public static void clear(ServerPlayer owner){
        var dash=DASHES.get(owner);if(dash!=null)endDash(dash,true);
        STICKIES.remove(owner);RELEASES.remove(owner);SkillElementCombat.clear(owner,ArmorStat.MELEE);
        SourcePerkBridge.clearAbilityOvershield(owner,ArmorStat.MELEE);
        NativeProximityKnifeGameplay.clear(owner);
        SPRINTS.remove(owner);LAST_TICK.remove(owner);NativeMeleeStatuses.clear(owner);
        var live=PROJECTILES.remove(owner);
        if(live!=null)live.forEach(GuardianSkillProjectileEntity::discard);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){DASHES.clear();STICKIES.clear();PROJECTILES.clear();RELEASES.clear();SPRINTS.clear();LAST_TICK.clear();}
    private NativeMeleeGameplay(){}
}
