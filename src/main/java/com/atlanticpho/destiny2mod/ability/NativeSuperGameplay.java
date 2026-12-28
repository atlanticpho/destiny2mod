package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.Payload;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Explicit MC adapters for nine single-cast supers. Native clips are presentation;
 * none of these release times, numerical values or geometry claim native timing.
 * Staged integration requires super/super_child projectile routing; see README. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeSuperGameplay {
    public record Profile(long inventoryHash,GuardianClass kind,GuardianElement element,String behaviour,
        int releaseTick,int chargeCost,float damage,float pulseDamage,float delayedDamage,double radius,
        int durationTicks,int intervalTicks,int delayTicks,int projectiles,int salvos,int salvoDelayTicks,int childProjectiles,
        double speed,int flightTicks,double gravity,double trackingRadius,double trackingTurn,
        int freezeTicks,int slowTicks,int scorchStacks,int volatileTicks,double vulnerability,int debuffTicks,
        double pull,double fieldSpeed,double hopVelocity) {}
    private record Loaded(Map<Long,Profile> profiles,Map<Long,NativeStormsEdge.Config> reactivations){}
    private static final class Profiles {static final Loaded VALUES=load();}
    public static Profile profile(long hash){return Profiles.VALUES.profiles().get(hash);}
    public static Collection<Profile> profiles(){return Profiles.VALUES.profiles().values();}
    static Map<Long,NativeStormsEdge.Config> reactivations(){return Profiles.VALUES.reactivations();}
    private static Loaded load(){
        var result=new LinkedHashMap<Long,Profile>();
        var reactivations=new LinkedHashMap<Long,NativeStormsEdge.Config>();
        try(var stream=NativeSuperGameplay.class.getResourceAsStream("/data/destiny2mod/guardian_native_super_gameplay.json")){
            if(stream==null)throw new IllegalStateException("Missing MC super adapters");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                for(var value:root.getAsJsonArray("entries")){
                    var r=value.getAsJsonObject();long hash=r.get("inventory_hash").getAsLong();
                    var p=new Profile(hash,GuardianClass.valueOf(r.get("character_class").getAsString().toUpperCase(Locale.ROOT)),
                        GuardianElement.byId(r.get("element").getAsString()).orElseThrow(),r.get("behaviour").getAsString(),
                        r.get("release_tick").getAsInt(),r.get("charge_cost").getAsInt(),r.get("damage").getAsFloat(),r.get("pulse_damage").getAsFloat(),
                        r.get("delayed_damage").getAsFloat(),r.get("radius").getAsDouble(),r.get("duration_ticks").getAsInt(),
                        r.get("interval_ticks").getAsInt(),r.get("delay_ticks").getAsInt(),r.get("projectiles").getAsInt(),
                        r.get("salvos").getAsInt(),r.get("salvo_delay_ticks").getAsInt(),r.get("child_projectiles").getAsInt(),r.get("speed").getAsDouble(),
                        r.get("flight_ticks").getAsInt(),r.get("gravity").getAsDouble(),r.get("tracking_radius").getAsDouble(),
                        r.get("tracking_turn").getAsDouble(),r.get("freeze_ticks").getAsInt(),r.get("slow_ticks").getAsInt(),
                        r.get("scorch_stacks").getAsInt(),r.get("volatile_ticks").getAsInt(),r.get("vulnerability").getAsDouble(),
                        r.get("debuff_ticks").getAsInt(),r.get("pull").getAsDouble(),r.get("field_speed").getAsDouble(),r.get("hop_velocity").getAsDouble());
                    result.put(hash,p);
                    if(r.has("mc_reactivation"))reactivations.put(hash,NativeStormsEdge.readDefinition(r));
                }
            }
        }catch(java.io.IOException ex){throw new IllegalStateException("Cannot load MC super adapters",ex);}
        return new Loaded(Map.copyOf(result),Map.copyOf(reactivations));
    }
    private static boolean finite(double x,double y,double z){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
    private static boolean ownerValid(ServerPlayer owner,ServerLevel level,Profile profile){
        var selected=NativeSuperAnimations.selected(owner);
        return GuardianPlayerInstances.canPublish(owner)&&owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()
            &&(!NativeHunterSuperAuthority.owns(profile.inventoryHash())||owner.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==profile.kind())
            &&owner.serverLevel()==level&&GuardianLoadouts.current(owner).guardianClass()==profile.kind()
            &&GuardianLoadouts.current(owner).element()==profile.element()&&selected!=null&&selected.inventoryHash()==profile.inventoryHash();
    }
    public static boolean ready(ServerPlayer owner,Profile profile){
        if(profile!=null&&profile.inventoryHash()==NativeStormsEdge.INVENTORY)
            return ownerValid(owner,owner.serverLevel(),profile)&&owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0&&NativeStormsEdge.ready(owner);
        return profile!=null&&(!NativeHunterSuperAuthority.owns(profile.inventoryHash())||!NativeHunterSuperAuthority.pending(owner))&&ownerValid(owner,owner.serverLevel(),profile)
            &&owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())>=profile.chargeCost();
    }
    public static void spend(ServerPlayer owner,Profile profile){
        // Only the non-preview kernel path calls spend, after readiness succeeds.
        if(profile!=null&&profile.inventoryHash()==NativeStormsEdge.INVENTORY){
            if(ownerValid(owner,owner.serverLevel(),profile))NativeStormsEdge.spend(owner,profile.releaseTick());return;
        }
        if(!ready(owner,profile))return;
        if(NativeHunterSuperAuthority.owns(profile.inventoryHash())&&!NativeHunterSuperAuthority.reserve(owner,profile.inventoryHash(),profile.releaseTick()))return;
        owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.spend(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get()),profile.chargeCost()));
        SourcePerkBridge.abilityUsed(owner,"super",SkillElementCombat.weaponElement(profile.element()));FistsAbilities.sync(owner);
        NativeBladeBarrageEvents.started(owner,profile.inventoryHash());
    }
    private static final class Cast {
        final ServerPlayer owner;final ServerLevel level;final Profile profile;final long identity,started,expires;
        final Set<GuardianSkillProjectileEntity> projectiles=Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<GuardianSkillProjectileEntity> impacts=Collections.newSetFromMap(new IdentityHashMap<>());
        final int fanSize,fieldTicks;
        final boolean enhancedTracking;
        int launched;long nextSalvo;
        Cast(ServerPlayer owner,Profile profile,long identity){
            this.owner=owner;level=owner.serverLevel();this.profile=profile;this.identity=identity;started=level.getGameTime();nextSalvo=started;
            boolean blades=profile.behaviour().equals("blade_barrage");
            fanSize=profile.projectiles()+(blades&&SolarPassives.has(owner,SolarPassives.KNOCK)?2:0);
            enhancedTracking=blades&&SolarPassives.has(owner,SolarPassives.BEAMS);
            // Snapshot the fragment with the cast. MC uses the same +20% duration as the turret.
            int duration=profile.durationTicks();
            fieldTicks=profile.behaviour().equals("silence_squall")&&StasisPassives.has(owner,StasisPassives.DURANCE)
                ?duration+duration/5:duration;
            expires=started+profile.flightTicks()+fieldTicks+profile.salvos()*profile.salvoDelayTicks()+20;
        }
    }
    private static final List<Cast> CASTS=new ArrayList<>();
    private static final Map<ServerPlayer,Long> LAST_RELEASE=new WeakHashMap<>();
    public static void release(ServerPlayer owner,long hash,long castIdentity){
        var p=profile(hash);if(p==null||castIdentity<=0||!ownerValid(owner,owner.serverLevel(),p)||Objects.equals(LAST_RELEASE.get(owner),castIdentity))return;
        if(hash==NativeStormsEdge.INVENTORY&&!NativeStormsEdge.release(owner,castIdentity,p.releaseTick()))return;
        if(NativeHunterSuperAuthority.owns(hash)&&!NativeHunterSuperAuthority.release(owner,hash,castIdentity))return;
        LAST_RELEASE.put(owner,castIdentity);var cast=new Cast(owner,p,castIdentity);CASTS.add(cast);
        if(p.element()==GuardianElement.VOID&&p.kind()==GuardianClass.TITAN)VoidPassives.bastionCast(owner,null);
        if(p.inventoryHash()!=NativeBladeRootMotion.INVENTORY&&p.hopVelocity()>0&&owner.onGround()&&owner.level().noCollision(owner,owner.getBoundingBox().move(0,p.hopVelocity(),0))){
            var motion=owner.getDeltaMovement();owner.setDeltaMovement(motion.x,Math.max(motion.y,p.hopVelocity()),motion.z);owner.hurtMarked=true;
            owner.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(owner));
        }
        launch(cast);
    }
    private static void launch(Cast cast){
        var p=cast.profile;int salvo=cast.launched++;cast.nextSalvo=cast.level.getGameTime()+p.salvoDelayTicks();int spawned=0;
        Vec3 heading=NativeThirdPersonAim.skillDirection(cast.owner,cast.owner.getEyePosition(),cast.owner.getLookAngle().normalize(),p.speed()*p.flightTicks());
        Vec3 side=heading.cross(new Vec3(0,1,0));
        if(side.lengthSqr()<1e-6)side=new Vec3(1,0,0);else side=side.normalize();
        boolean firstSickle=p.behaviour().equals("silence_squall")&&salvo==0;
        boolean beams=cast.enhancedTracking;
        int count=cast.fanSize;
        // Sickle roles are explicit status payloads, never inferred from mesh appearance or elapsed animation time.
        int freeze=p.behaviour().equals("silence_squall")?(firstSickle?p.freezeTicks():0):p.freezeTicks();
        int slow=p.behaviour().equals("silence_squall")?(firstSickle?0:p.slowTicks()):p.slowTicks();
        var payload=new Payload("super",p.element(),p.damage(),0,0,p.flightTicks(),p.gravity(),1,
            freeze,slow,p.scorchStacks(),p.volatileTicks(),0,false,0,false,beams?Math.min(16,p.trackingRadius()+4):p.trackingRadius(),beams?Math.min(1,p.trackingTurn()+.08):p.trackingTurn(),
            p.behaviour().equals("storms_edge")?p.flightTicks():0);
        for(int i=0;i<count;i++){
            double fan=(i-(count-1)*.5)*(p.behaviour().equals("blade_barrage")?.16:.11);
            Vec3 direction=heading.add(side.scale(fan)).add(0,p.behaviour().equals("blade_barrage")?((i%2==0)?-.025:.025):0,0).normalize();
            var projectile=GuardianSkillProjectileEntity.spawn(cast.owner,p.inventoryHash(),cast.owner.getEyePosition().add(direction.scale(.25)).add(0,-.12,0),
                direction.scale(p.speed()),payload,cast.identity);
            if(projectile!=null){spawned++;if(!projectile.isRemoved())cast.projectiles.add(projectile);}
        }
        // Publish only the fan that was actually born, including a real
        // synchronous eye-sweep impact. A timer alone cannot hide held blades.
        if(p.inventoryHash()==375052471L&&spawned>0)
            com.atlanticpho.destiny2mod.network.BladeBarrageSalvoPacket.send(cast.owner,cast.identity,salvo,cast.level.getGameTime(),salvo+1>=p.salvos());
        if(p.inventoryHash()==NativeStormsEdge.INVENTORY&&spawned==0)NativeStormsEdge.launchFailed(cast.owner,cast.identity);
    }
    private static final class Field {
        long presentation;
        final Cast cast;final Entity anchor;final Vec3 direction,normal;final long started;final boolean firstSickle;
        final GuardianSkillProjectileEntity lodged;
        final Vec3 anchorOffset;final int carrierId;
        Vec3 point;long nextPulse;boolean delayed;
        Field(Cast cast,GuardianSkillProjectileEntity projectile,Entity anchor,Vec3 point){
            this.cast=cast;this.point=point;carrierId=projectile.getId();
            // MC size adapter: a normal humanoid cannot carry the deployed staff.
            this.anchor=cast.profile.inventoryHash()==NativeHunterSuperAuthority.GATHERING_STORM
                &&anchor instanceof LivingEntity unit&&unit.getBbHeight()<=2f&&unit.getBbWidth()<=1f?null:anchor;direction=projectile.launchDirection();normal=projectile.surfaceNormal();
            started=cast.level.getGameTime();nextPulse=started+cast.profile.intervalTicks();firstSickle=projectile.payload().freezeTicks()>0;
            lodged=cast.profile.inventoryHash()==NativeHunterSuperAuthority.GATHERING_STORM?projectile:null;
            anchorOffset=lodged!=null&&this.anchor instanceof LivingEntity?point.subtract(this.anchor.position()):Vec3.ZERO;
            if(lodged!=null)lodged.lodgeGatheringStorm(point);
        }
        int duration(){return cast.profile.behaviour().equals("silence_squall")&&firstSickle?1:cast.fieldTicks;}
    }
    private static final Map<ServerPlayer,Set<GuardianSkillProjectileEntity>> LIVE_PROJECTILES=new IdentityHashMap<>();
    public static void launched(ServerPlayer owner,GuardianSkillProjectileEntity projectile){
        LIVE_PROJECTILES.computeIfAbsent(owner,k->new LinkedHashSet<>()).add(projectile);
    }
    public static void removed(ServerPlayer owner,GuardianSkillProjectileEntity projectile){
        var live=LIVE_PROJECTILES.get(owner);
        if(live!=null&&live.remove(projectile)&&live.isEmpty())LIVE_PROJECTILES.remove(owner);
    }
    private static final Set<Field> FIELDS=new LinkedHashSet<>();
    /** Returns true when the deployed field takes ownership of the transport. */
    public static boolean impact(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point){
        if(!(projectile.getOwner() instanceof ServerPlayer owner)||!finite(point.x,point.y,point.z))return false;
        if(projectile.inventoryHash()==VoidAspectRuntime.TWILIGHT&&VoidAspectRuntime.returned(owner,projectile,point))return false;
        var cast=CASTS.stream().filter(c->c.owner==owner&&c.profile.inventoryHash()==projectile.inventoryHash()&&c.identity==projectile.castIdentity()).findFirst().orElse(null);
        if(cast==null||!ownerValid(owner,cast.level,cast.profile)||!cast.level.hasChunkAt(BlockPos.containing(point))||!cast.impacts.add(projectile))return false;
        if(cast.profile.inventoryHash()==NativeStormsEdge.INVENTORY){NativeStormsEdge.impact(projectile,direct,point,cast.profile);return false;}
        // MC transport: one original source-life birth per validated Blade Barrage collision.
        // Twelve ticks is the packet window, not native timing or the source particle lifetime.
        if(cast.profile.inventoryHash()==375052471L){
            NativeBladeBarrageEvents.contact(projectile,point);
            GuardianElementFx.send(owner,375052471L,cast.profile.element(),"impact",point,projectile.launchDirection(),0,12,GuardianElementFx.nextId());
        }
        var field=new Field(cast,projectile,direct,point);FIELDS.add(field);
        if(cast.profile.element()==GuardianElement.VOID){
            long event=GuardianElementFx.nextId();
            if(field.duration()>1)field.presentation=event;
            // MC mapping for the two authored tether controllers. Preserve it for tracking clients.
            boolean attached=direct instanceof LivingEntity&&(cast.profile.behaviour().equals("deadfall")||cast.profile.behaviour().equals("moebius"));
            String visual=field.presentation==0?"void_contact":attached?"field_actor":"field_start";
            GuardianElementFx.send(owner,projectile.inventoryHash(),cast.profile.element(),visual,
                    point,field.normal,(float)cast.profile.radius(),Math.max(1,field.duration()),event);
        }
        if(cast.profile.behaviour().equals("silence_squall")){
            if(field.firstSickle){
                GuardianElementFx.send(owner,cast.profile.inventoryHash(),cast.profile.element(),"impact",
                        point,field.normal,0,0,GuardianElementFx.nextId());
            }else{
                field.presentation=GuardianElementFx.nextId();
                GuardianElementFx.send(owner,cast.profile.inventoryHash(),cast.profile.element(),"field_start",
                        point,field.normal,(float)cast.profile.radius(),field.duration(),field.presentation);
            }
            burst(field,field.firstSickle?cast.profile.damage():cast.profile.pulseDamage());
        }
        else burst(field,cast.profile.damage());
        if(cast.profile.inventoryHash()==VoidAspectRuntime.TWILIGHT&&CASTS.contains(cast))
            VoidAspectRuntime.drop(owner,point,field.normal,field.direction);
        if(cast.profile.behaviour().equals("nova_cataclysm"))seekers(field);
        return field.lodged!=null;
    }
    private static List<LivingEntity> targets(Field f){
        double diameter=2d*f.cast.profile.radius();
        return f.cast.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(f.point,diameter,diameter,diameter),t->MeleeCombat.enemy(f.cast.owner,t)).stream()
            .filter(t->t.getBoundingBox().distanceToSqr(f.point)<=f.cast.profile.radius()*f.cast.profile.radius()
                &&MeleeCombat.visible(f.cast.owner,f.point.add(f.normal.scale(.06)),t.getBoundingBox().getCenter()))
            .sorted(Comparator.comparingDouble(t->t.distanceToSqr(f.point))).toList();
    }
    private static void hit(Field field,LivingEntity target,float damage){
        var p=field.cast.profile;var owner=field.cast.owner;
        if(!CASTS.contains(field.cast)||!ownerValid(owner,field.cast.level,p)||!MeleeCombat.enemy(owner,target))return;
        // Each distinct, server-created Blade Barrage transport owns one burst.
        // impact() validates the live cast and consumes its projectile identity
        // before this path. Do not let the first knife discard the other five
        // to vanilla's shared hurt cooldown; other supers keep that cooldown.
        boolean knife=p.behaviour().equals("blade_barrage");int priorInvulnerability=target.invulnerableTime;
        if(knife)target.invulnerableTime=0;
        var before=knife&&damage>0?GuardianDamageTransaction.before(target):null;
        boolean accepted=damage<=0||SkillElementCombat.hurt(owner,target,ArmorStat.SUPER,p.element(),damage,null);
        if(before!=null)NativeBladeBarrageEvents.damaged(owner,field.cast.identity,field.carrierId,before);
        if(!accepted){
            if(knife)target.invulnerableTime=priorInvulnerability;return;
        }
        if(!target.isAlive())return;
        if(damage>0&&field.started==field.cast.level.getGameTime()&&
            (p.behaviour().equals("deadfall")||p.behaviour().equals("moebius")||p.behaviour().startsWith("nova_")))
            com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.selectedRecipient(owner,p.inventoryHash(),field.cast.identity,target,field.point,-1);
        if(field.lodged!=null&&field.started==field.cast.level.getGameTime())
            SourcePerkBridge.abilityJolt(owner,target);
        if(p.behaviour().equals("silence_squall")){
            if(field.firstSickle)SkillElementCombat.freeze(owner,target,p.freezeTicks(),ArmorStat.SUPER);else SkillElementCombat.slow(owner,target,p.slowTicks(),ArmorStat.SUPER);
        }else{
            if(p.freezeTicks()>0)SkillElementCombat.freeze(owner,target,p.freezeTicks(),ArmorStat.SUPER);
            if(p.slowTicks()>0)SkillElementCombat.slow(owner,target,p.slowTicks(),ArmorStat.SUPER);
        }
        if(p.scorchStacks()>0)SkillElementCombat.scorch(owner,target,p.scorchStacks(),ArmorStat.SUPER);
        if(p.volatileTicks()>0)SkillElementCombat.volatileMark(owner,target,p.volatileTicks(),ArmorStat.SUPER);
        if(p.vulnerability()>1)weaken(field.cast,target,p.vulnerability(),p.debuffTicks());
        if(p.behaviour().equals("deadfall")||p.behaviour().equals("moebius")){
            tether(field.cast,target,15);SourcePerkBridge.suppress(owner,target,ArmorStat.SUPER);
        }
        if(p.pull()>0){
            Vec3 offset=field.point.subtract(target.getBoundingBox().getCenter());
            if(offset.lengthSqr()>.16){Vec3 movement=offset.normalize().scale(p.pull());target.push(movement.x,Math.clamp(movement.y,-.12,.12),movement.z);target.hurtMarked=true;}
        }
    }
    private static void burst(Field f,float damage){for(var target:targets(f))hit(f,target,damage);}
    private static void removeField(Field f){
        if(!FIELDS.remove(f))return;
        if(f.presentation!=0)GuardianElementFx.send(f.cast.owner,f.cast.profile.inventoryHash(),f.cast.profile.element(),
                "field_stop",f.point,Vec3.ZERO,0,0,f.presentation);
        if(f.lodged!=null&&!f.lodged.isRemoved())f.lodged.discard();
    }
    private static void seekers(Field f){
        var p=f.cast.profile;var nearby=f.cast.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(f.point,24,24,24),t->MeleeCombat.enemy(f.cast.owner,t)
            &&MeleeCombat.visible(f.cast.owner,f.point.add(f.normal.scale(.08)),t.getBoundingBox().getCenter()));
        nearby.sort(Comparator.comparingDouble(t->t.distanceToSqr(f.point)));
        var payload=new Payload("super_child",p.element(),p.pulseDamage(),p.pulseDamage(),2,60,0,1,0,0,0,0,0,false,0,false,12,.12,0);
        for(int i=0;i<p.childProjectiles();i++){
            double angle=i*Math.PI*2/Math.max(1,p.childProjectiles());Vec3 direction=nearby.isEmpty()?new Vec3(Math.sin(angle),.15,Math.cos(angle)).normalize()
                :nearby.get(i%nearby.size()).getBoundingBox().getCenter().subtract(f.point).normalize();
            // Start on the collision surface. The shared projectile's eye-to-spawn sweep must be bypassed only for
            // a verified server-derived child origin; README specifies the required spawnChild overload.
            var child=GuardianSkillProjectileEntity.spawnChild(f.cast.owner,p.inventoryHash(),f.point.add(f.normal.scale(.08)),direction.scale(.65),payload,f.cast.identity);
            if(child!=null&&!child.isRemoved())f.cast.projectiles.add(child);
        }
    }
    private static void moveStorm(Field f){
        double speed=f.cast.profile.fieldSpeed();if(speed<=0)return;
        var nearby=f.cast.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(f.point,24,24,24),t->MeleeCombat.enemy(f.cast.owner,t)
            &&MeleeCombat.visible(f.cast.owner,f.point.add(0,.2,0),t.getBoundingBox().getCenter()));
        var target=nearby.stream().min(Comparator.comparingDouble(t->t.distanceToSqr(f.point))).orElse(null);if(target==null)return;
        Vec3 offset=target.getBoundingBox().getCenter().subtract(f.point);if(offset.lengthSqr()<.16)return;
        Vec3 to=f.point.add(offset.normalize().scale(Math.min(speed,offset.length())));
        if(!f.cast.level.hasChunkAt(BlockPos.containing(to)))return;
        if(MeleeCombat.visible(f.cast.owner,f.point.add(f.normal.scale(.06)),to))f.point=to;
    }
    private static final ResourceLocation TETHER_SPEED=ResourceLocation.parse("destiny2mod:native_shadowshot_tether");
    private record Debuff(Cast cast,long until,double multiplier) {}
    private static final Map<LivingEntity,List<Debuff>> WEAKENED=new WeakHashMap<>(),TETHERED=new WeakHashMap<>();
    public static boolean weakened(LivingEntity target){
        var states=WEAKENED.get(target);return states!=null&&states.stream().anyMatch(d->valid(d,target))||NativeRoamingSupers.weakened(target);
    }
    private static void addDebuff(Map<LivingEntity,List<Debuff>> states,Cast cast,LivingEntity target,int ticks,double multiplier){
        if(ticks<=0)return;var list=states.computeIfAbsent(target,k->new ArrayList<>());list.removeIf(s->s.cast==cast);
        list.add(new Debuff(cast,cast.level.getGameTime()+ticks,multiplier));
    }
    private static void weaken(Cast cast,LivingEntity target,double multiplier,int ticks){addDebuff(WEAKENED,cast,target,ticks,multiplier);}
    private static void tether(Cast cast,LivingEntity target,int ticks){
        addDebuff(TETHERED,cast,target,ticks,1);var speed=target.getAttribute(Attributes.MOVEMENT_SPEED);
        if(speed!=null&&speed.getModifier(TETHER_SPEED)==null)speed.addTransientModifier(new AttributeModifier(TETHER_SPEED,-.65,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    static boolean tethered(LivingEntity target){
        var sources=TETHERED.get(target);
        if(sources!=null)for(var source:sources)if(valid(source,target))return true;
        return false;
    }
    private static boolean valid(Debuff d,LivingEntity target){
        return target.isAlive()&&!target.isRemoved()&&target.level()==d.cast.level&&d.until>target.level().getGameTime()
            &&ownerValid(d.cast.owner,d.cast.level,d.cast.profile)&&MeleeCombat.enemy(d.cast.owner,target);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void vulnerability(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getSource().getEntity() instanceof ServerPlayer attacker)||!MeleeCombat.enemy(attacker,event.getEntity()))return;
        var debuffs=WEAKENED.get(event.getEntity());if(debuffs==null)return;double multiplier=1;
        for(var d:debuffs)if(valid(d,event.getEntity()))multiplier=Math.max(multiplier,d.multiplier);
        // Existing Snare/Divinity listeners run at normal priority. Choose the
        // stronger known vulnerability instead of multiplying two weakening effects.
        double prior=1;
        if(SourceDivinityCombat.active(event.getEntity())){
            boolean divinity=event.getSource() instanceof ShotContext.GunDamageSource gun
                &&(SourceDivinityCombat.judgment(gun.shot().weaponSnapshot())
                    ||com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(gun.shot().weaponSnapshot(),"",1797707170L)
                    ||gun.shot().weaponId().equals("destiny2_gunpack:weapon_4103414242"));
            prior=divinity?SourceDivinityProfile.DIVINITY_WEAKEN:SourceDivinityProfile.WEAKEN;
        }else if(VoidHunterAbilities.standardWeakened(event.getEntity()))prior=VoidHunterAbilities.WEAKEN_MULTIPLIER;
        if(multiplier>prior)event.setAmount((float)(event.getAmount()*multiplier/prior));
    }
    private static void prune(Map<LivingEntity,List<Debuff>> states,boolean tether){
        for(var entry:List.copyOf(states.entrySet())){
            var target=entry.getKey();entry.getValue().removeIf(d->!valid(d,target));
            if(entry.getValue().isEmpty()){states.remove(target);if(tether){var speed=target.getAttribute(Attributes.MOVEMENT_SPEED);if(speed!=null)speed.removeModifier(TETHER_SPEED);}}
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        for(var cast:List.copyOf(CASTS)){
            if(!ownerValid(cast.owner,cast.level,cast.profile)||cast.level.getGameTime()>cast.expires){remove(cast);continue;}
            cast.projectiles.removeIf(Entity::isRemoved);
            if(cast.launched<cast.profile.salvos()&&cast.level.getGameTime()>=cast.nextSalvo)launch(cast);
        }
        for(var f:List.copyOf(FIELDS)){
            if(!FIELDS.contains(f))continue;
            long now=f.cast.level.getGameTime(),age=now-f.started;
            // The expiry burst belongs to the natural end of the server storm.
            // A local field clock may already have retired its particles when
            // field_stop arrives. Cancellation and unload have no expiry burst.
            if(age>=f.duration()&&f.cast.profile.behaviour().equals("silence_squall")&&!f.firstSickle
                    &&f.cast.level.hasChunkAt(BlockPos.containing(f.point))){
                GuardianElementFx.send(f.cast.owner,f.cast.profile.inventoryHash(),GuardianElement.STASIS,
                        "impact_child",f.point,f.normal,0,0,GuardianElementFx.nextId());
            }
            if(age>=f.duration()||f.lodged!=null&&f.lodged.isRemoved()){removeField(f);continue;}
            var p=f.cast.profile;
            if(f.lodged!=null&&f.anchor instanceof LivingEntity&&f.anchor.isAlive()&&f.anchor.level()==f.cast.level)f.point=f.anchor.position().add(f.anchorOffset);
            if(!f.cast.level.hasChunkAt(BlockPos.containing(f.point))){removeField(f);continue;}
            if(f.lodged!=null)f.lodged.setPos(f.point);
            if(p.behaviour().equals("silence_squall")&&!f.firstSickle&&age>0){
                Vec3 before=f.point;
                moveStorm(f);
                if(!before.equals(f.point))GuardianElementFx.send(f.cast.owner,p.inventoryHash(),p.element(),
                        "field_actor",f.point,f.normal,(float)p.radius(),f.duration()-(int)age,f.presentation);
            }
            if(f.lodged!=null){
                if(!f.delayed&&age>=p.delayTicks()){
                    f.delayed=true;burst(f,p.delayedDamage());f.nextPulse=now+p.intervalTicks();
                }else if(f.delayed&&now>=f.nextPulse){
                    f.nextPulse=now+p.intervalTicks();burst(f,p.pulseDamage());
                }
            }else if(now>=f.nextPulse){
                f.nextPulse=now+p.intervalTicks();
                if(p.behaviour().equals("deadfall")||p.behaviour().equals("moebius"))burst(f,0);
                else if(p.behaviour().equals("nova_vortex")||p.behaviour().equals("silence_squall"))burst(f,p.pulseDamage());
            }
        }
        prune(WEAKENED,false);prune(TETHERED,true);
    }
    private static void remove(Cast cast){
        if(cast.profile.inventoryHash()==375052471L){if(ownerValid(cast.owner,cast.level,cast.profile))NativeBladeBarrageEvents.end(cast.owner,cast.identity);else NativeBladeBarrageEvents.stop(cast.owner,cast.identity);}
        CASTS.remove(cast);for(var f:List.copyOf(FIELDS))if(f.cast==cast)removeField(f);
        cast.projectiles.forEach(p->{if(!p.isRemoved())p.discard();});cast.projectiles.clear();cast.impacts.clear();
    }
    /** Lifecycle cleanup only. Normal cast-animation completion must retain already deployed effects. */
    public static void clear(ServerPlayer owner){
        NativeStormsEdge.cancel(owner);
        NativeBladeBarrageEvents.stop(owner);
        NativeHunterSuperAuthority.cancel(owner);
        for(var cast:List.copyOf(CASTS))if(cast.owner==owner)remove(cast);LAST_RELEASE.remove(owner);
        SourcePerkBridge.clearAbilitySuppression(owner,ArmorStat.SUPER);
        SkillElementCombat.clear(owner,ArmorStat.SUPER);
        java.util.function.Predicate<Debuff> owned=d->d.cast.owner==owner;
        for(var debuffs:WEAKENED.values())debuffs.removeIf(owned);
        for(var debuffs:TETHERED.values())debuffs.removeIf(owned);
        prune(WEAKENED,false);prune(TETHERED,true);
        var remaining=LIVE_PROJECTILES.remove(owner);
        if(remaining!=null)remaining.forEach(GuardianSkillProjectileEntity::discard);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){
        for(var target:List.copyOf(TETHERED.keySet())){var speed=target.getAttribute(Attributes.MOVEMENT_SPEED);if(speed!=null)speed.removeModifier(TETHER_SPEED);}
        CASTS.clear();FIELDS.clear();LIVE_PROJECTILES.clear();LAST_RELEASE.clear();WEAKENED.clear();TETHERED.clear();
    }
    private NativeSuperGameplay(){}
}
