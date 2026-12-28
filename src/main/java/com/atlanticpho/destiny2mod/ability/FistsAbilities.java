package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import static com.atlanticpho.destiny2mod.ability.FistsRules.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

/** Roaming Fists of Havoc. Requests never contain positions, hits, damage or energy. */
@EventBusSubscriber(modid="destiny2mod")
public final class FistsAbilities {
    private static final String GRAVITY_RESTORE="destiny2mod:thundercrash_gravity_restore";
    private static void restoreGravity(ServerPlayer p){
        var data=p.getPersistentData();if(data.contains(GRAVITY_RESTORE)){p.setNoGravity(data.getBoolean(GRAVITY_RESTORE));data.remove(GRAVITY_RESTORE);}
    }
    @SubscribeEvent public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)restoreGravity(p);}
    private abstract static class Cast {
        final ServerPlayer owner;
        final ServerLevel level;
        GuardianActionPacket actionPacket;
        int phase;

        Cast(ServerPlayer owner) {
            this.owner = owner;
            level = owner.serverLevel();
        }

        boolean belongsTo(ServerPlayer player) {
            return owner == player && level == player.serverLevel();
        }
    }

    private static final class FistsCast extends Cast {
        final Vec3 aim;
        final boolean airborne;
        final NativeFistsServerFacts.Episode presentation = new NativeFistsServerFacts.Episode();
        Strike strike;
        long lastShoulder = -RETRIGGER;

        FistsCast(ServerPlayer player) {
            super(player);
            aim = player.getLookAngle().normalize();
            airborne = !player.onGround();
        }
    }

    private static final class Strike {
        final FistsRules.Attack attack;
        final Vec3 aim;
        final boolean airborne;
        final Vec3 origin, target;
        final boolean sprinting;
        final Set<UUID> contacted = new HashSet<>();
        boolean launched, movementIntent;

        Strike(ServerPlayer player, FistsRules.Attack attack, boolean airborne) {
            this.attack = attack;
            this.airborne = airborne;
            sprinting = player.isSprinting();
            aim = player.getLookAngle().normalize();
            origin = player.position();
            target = attack.action() == SLAM_FLIGHT ? slamTarget(player, origin, aim) : origin;
        }
    }

    private static final class CrashCast extends Cast {
        final boolean priorGravity;
        final Vec3 origin;
        final int rootBody;
        long paidIdentity,rootStart,eventSequence;
        NativeThundercrashPhasePacket presentation;
        final List<NativeThundercrashPhasePacket.Hit> hits=new ArrayList<>();
        Vec3 direction, previous, target;
        double travelled;

        CrashCast(ServerPlayer player) {
            super(player);
            priorGravity = player.isNoGravity();
            origin=player.position();rootBody=ThundercrashRules.startBody(player.onGround());
            direction = player.getLookAngle().normalize();
            previous = player.position();
        }
    }

    private static final class Aftershock {
        final NativeFistsServerFacts.Episode presentation;
        final GuardianActionPacket sourceAction;
        final Vec3 center, aim;
        final boolean airborne;
        long nextTick;
        int pulses;

        Aftershock(FistsCast cast, Strike strike, Vec3 center) {
            presentation = cast.presentation;
            sourceAction = cast.actionPacket;
            this.center = center;
            aim = strike.aim;
            airborne = strike.airborne;
            nextTick = cast.level.getGameTime() + AFTERSHOCK_INTERVAL;
        }

        boolean tick(ServerPlayer player, long now) {
            if (now < nextTick) return false;
            presentation.impact(player, sourceAction, NativeFistsHostFactPacket.AFTERSHOCK, center, aim, airborne);
            MeleeCombat.blast(player, center, AFTERSHOCK_RADIUS, 6);
            nextTick += AFTERSHOCK_INTERVAL;
            return ++pulses == AFTERSHOCK_COUNT;
        }
    }

    private static final Map<UUID, Cast> casts = new HashMap<>();
    private static final WeakIdentityMap<ServerPlayer, List<Aftershock>> aftershocks = new WeakIdentityMap<>();
    private static final ResourceLocation BONUS=ResourceLocation.parse("destiny2mod:fists_mobility");
    private static void mobility(ServerPlayer p,boolean active){
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);var jump=p.getAttribute(Attributes.JUMP_STRENGTH);
        if(speed!=null){speed.removeModifier(BONUS);if(active)speed.addTransientModifier(new AttributeModifier(BONUS,FistsRules.SPEED_BONUS,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
        if(jump!=null){jump.removeModifier(BONUS);if(active)jump.addTransientModifier(new AttributeModifier(BONUS,FistsRules.JUMP_BONUS,AttributeModifier.Operation.ADD_VALUE));}
    }
    public static void movementInput(ServerPlayer p, GuardianActionMovementPacket input) {
        if (casts.get(p.getUUID()) instanceof FistsCast cast && cast.belongsTo(p)
                && cast.actionPacket != null && cast.actionPacket.action() == SHOULDER
                && ArcAbilities.eligible(p) && input.matches(cast.actionPacket)) {
            cast.strike.movementIntent = input.moving();
        }
    }

    public static void sync(ServerPlayer p) {
        if (GuardianPlayerInstances.canPublish(p)) NetworkHandler.sendToTrackingEntityAndSelf(packet(p), p);
    }

    private static SuperStatePacket packet(ServerPlayer p) {
        int remaining=p.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
        var cast=casts.get(p.getUUID());
        boolean paid=cast!=null&&cast.belongsTo(p)&&cast.actionPacket!=null||ArcClassAbilities.ownsSuper(p);
        int selection=cast instanceof CrashCast?1:cast instanceof FistsCast?0:ArcSuperSelection.selected(p);
        return new SuperStatePacket(p.getId(),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),
                paid&&GuardianLoadouts.isArc(p)?remaining:0,selection);
    }

    public static void request(ServerPlayer p, int slot) {
        if (!GuardianPlayerInstances.claim(p) || !ArcAbilities.eligible(p)) return;
        var prior = casts.get(p.getUUID());
        if (prior != null && !prior.belongsTo(p)) {
            cancel(prior.owner);
            prior = null;
        }
        if (slot == 3) {
            if (prior == null) activate(p);
            return;
        }
        if (!(prior instanceof FistsCast cast) || cast.actionPacket == null || cast.actionPacket.action() != IDLE) return;
        if (slot != 2 && slot != 5 && slot != 6) return;
        long now = cast.level.getGameTime();
        if (slot != 6 && !FistsRules.canShoulder(IDLE, (int)(now - cast.lastShoulder),
                slot == 2, p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()))) return;

        boolean grounded = p.onGround();
        var attack = FistsRules.attack(slot != 6, grounded);
        int energy = p.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
        if (!attack.affordable(energy)) return;
        var strike = new Strike(p, attack, !grounded);
        cast.strike = strike;
        if (slot != 6) cast.lastShoulder = now;
        setEnergy(p, energy - attack.cost());
        fistsAction(cast, attack.action(), attack.duration(), attack.body());
        if (slot == 2) {
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(), FistsRules.chargedCooldown(ArcAbilityRules.MELEE_COOLDOWN));
            ArcAbilities.sync(p);
        }
        sync(p);
    }

    private static void activate(ServerPlayer p) {
        if (!FistsRules.canActivate(!com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(p)
                    && p.getData(ModAttachmentTypes.ABILITY_CAST.get()) == 0,
                p.getData(ModAttachmentTypes.SUPER_CHARGE.get()), p.getData(ModAttachmentTypes.ARC_BUSY.get()))) return;
        int selection = ArcSuperSelection.selected(p);
        if (selection == 1) {
            var cast = new CrashCast(p);
            publishAction(cast, 17, ThundercrashRules.CAST, cast.rootBody, cast.direction);
            if (cast.actionPacket == null) return;
            begin(p, cast, ThundercrashRules.DURATION);
            cast.paidIdentity=cast.actionPacket.instance();cast.rootStart=cast.actionPacket.start();
            crashPresentation(cast,NativeThundercrashPhasePacket.START);
        } else {
            var cast = new FistsCast(p);
            publishAction(cast, STARTUP, CAST, STARTUP, cast.aim);
            if (cast.actionPacket == null) return;
            begin(p, cast, DURATION);
            mobility(p, true);
            cast.presentation.start(p, cast.actionPacket, cast.aim, cast.airborne);
        }
    }

    private static void begin(ServerPlayer p, Cast cast, int lifetime) {
        casts.put(p.getUUID(), cast);
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(), 0);
        p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(), 0);
        setEnergy(p, lifetime);
        sync(p);
    }

    private static void setEnergy(ServerPlayer p, int energy) {
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), energy);
        p.setData(ModAttachmentTypes.ARC_BUSY.get(), energy);
    }

    private static Vec3 slamTarget(ServerPlayer p, Vec3 origin, Vec3 direction) {
        Vec3 eye = p.getEyePosition(), end = eye.add(direction.scale(LEAP_RANGE));
        var hit = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 aim = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().subtract(direction.scale(.4));
        Vec3 offset = aim.subtract(origin);
        return offset.length() > LEAP_RANGE ? origin.add(offset.normalize().scale(LEAP_RANGE)) : aim;
    }

    private static void publishAction(Cast cast, int action, int duration, int body, Vec3 aim) {
        var p = cast.owner;
        long start = cast.level.getGameTime();
        var channel = GuardianActionAuthority.Channel.FISTS;
        cast.phase = 0;
        cast.actionPacket = cast.actionPacket == null
            ? GuardianActionAuthority.begin(p, channel, action, start, duration, (float)aim.x, (float)aim.z, Float.NaN, body)
            : GuardianActionAuthority.phase(p, channel, cast.actionPacket, action, start, duration, (float)aim.x, (float)aim.z, body);
        GuardianActionAuthority.send(p, cast.actionPacket);
    }

    private static void fistsAction(FistsCast cast, int action, int duration, int body) {
        var strike = cast.strike;
        Vec3 aim = strike == null ? cast.aim : strike.aim;
        publishAction(cast, action, duration, body, aim);
        if (cast.actionPacket != null) {
            cast.presentation.action(cast.owner, cast.actionPacket, aim, strike == null ? cast.airborne : strike.airborne);
        }
    }

    public static void cancel(ServerPlayer p) {
        aftershocks.remove(p);
        finish(p, false);
    }

    private static void finish(ServerPlayer p, boolean natural) {
        var cast = casts.get(p.getUUID());
        if (cast == null || cast.owner != p) return;
        casts.remove(p.getUUID(), cast);
        setEnergy(p, 0);
        if (cast instanceof CrashCast crash) {
            restoreGravity(p);
            if (cast.actionPacket != null) {
                crashPresentation(crash,natural?NativeThundercrashPhasePacket.END:NativeThundercrashPhasePacket.STOP);
            }
        } else if (cast instanceof FistsCast fists) {
            mobility(p, false);
            fists.presentation.finish(p, cast.actionPacket, natural, fists.aim);
        }
        GuardianActionAuthority.stop(p, GuardianActionAuthority.Channel.FISTS);
        sync(p);
        ArcAbilities.sync(p);
    }

    private static void velocity(ServerPlayer p, Vec3 v) {
        p.setDeltaMovement(v);
        p.hurtMarked = true;
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    private static void leapVelocity(ServerPlayer p, Strike strike, Vec3 v) {
        Vec3 offset = p.position().subtract(strike.origin);
        double scale = FistsRules.leapStepScale(offset.x, offset.z, v.x, v.z);
        velocity(p, new Vec3(v.x * scale, v.y, v.z * scale));
    }

    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !GuardianPlayerInstances.claim(p)) return;
        var cast = casts.get(p.getUUID());
        if (cast != null && !cast.belongsTo(p)) {
            cancel(cast.owner);
            return;
        }
        if (cast != null && cast.actionPacket == null) {
            cancel(p);
            return;
        }

        if (!ArcAbilities.eligible(p)) {
            if (cast != null || aftershocks.get(p) != null) cancel(p);
            if (!GuardianLoadouts.isArc(p) && !NativeRoamingSupers.owns(p)) {
                var loadout = p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
                if (p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()) && p.isAlive() && !p.isRemoved()
                        && !p.hasDisconnected() && !p.isSpectator()
                        && loadout.guardianClass() == p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())
                        && !com.atlanticpho.destiny2mod.combat.SourcePerkBridge.suppressed(p)) recharge(p);
            }
            return;
        }

        if (cast == null) {
            recharge(p);
        } else {
            int energy = FistsRules.spend(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()), 1);
            setEnergy(p, energy);
            cast.phase++;
            if (cast instanceof CrashCast crash) {
                if (energy == 0) finish(p, true);
                else {
                    int before=crash.actionPacket.action();
                    crashTick(p, crash);
                    if (p.tickCount % 3 == 0 && casts.get(p.getUUID())==crash
                            && !(before==18&&crash.actionPacket.action()==19)) sync(p);
                }
            } else {
                var fists = (FistsCast)cast;
                tickFists(p, fists, energy);
                if (energy == 0) finish(p, true);
                else if (p.tickCount % 5 == 0) sync(p);
            }
        }

        var pulses = aftershocks.get(p);
        if (pulses != null) {
            long now = p.serverLevel().getGameTime();
            pulses.removeIf(shock -> shock.tick(p, now));
            if (pulses.isEmpty()) aftershocks.remove(p);
        }
    }

    private static void recharge(ServerPlayer p) {
        int charge = p.getData(ModAttachmentTypes.SUPER_CHARGE.get());
        if (charge < CHARGE) p.setData(ModAttachmentTypes.SUPER_CHARGE.get(), charge + 1);
        if (p.tickCount % 20 == 0 || charge == CHARGE - 1) sync(p);
    }

    private static void tickFists(ServerPlayer p, FistsCast cast, int energy) {
        int action = cast.actionPacket.action(), phase = cast.phase;
        var strike = cast.strike;
        if (action == STARTUP && phase == STARTUP_IMPACT) {
            Vec3 center = p.position().add(0, .1, 0);
            cast.presentation.impact(p, cast.actionPacket, NativeFistsHostFactPacket.STARTUP_IMPACT, center, cast.aim, cast.airborne);
            cast.presentation.blast(p, cast.actionPacket, center, 4, 12, cast.aim, cast.airborne);
        } else if (action == SHOULDER && phase <= 6) {
            Vec3 aim = strike.aim;
            if (!p.horizontalCollision) velocity(p, new Vec3(aim.x * .7, Math.clamp(aim.y * .4, -.15, .15), aim.z * .7));
            // Sweep the same reach as the former single-target strike. Contact
            // ownership is per shoulder action, never per tick or whole super.
            Vec3 from = p.getEyePosition(), to = from.add(aim.scale(3.2));
            var sweep = new net.minecraft.world.phys.AABB(from,to).inflate(.35);
            for (var target : cast.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,sweep,
                    t -> !strike.contacted.contains(t.getUUID()) && MeleeCombat.enemy(p,t))) {
                var box = target.getBoundingBox().inflate(.2);
                Vec3 point = box.contains(from) ? from : box.clip(from,to).orElse(null);
                if (point == null || !MeleeCombat.visible(p,from,point)) continue;
                strike.contacted.add(target.getUUID());
                boolean applied = com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,target,
                    com.atlanticpho.destiny2mod.armor.ArmorStat.SUPER,18,p.damageSources().playerAttack(p),true);
                target.knockback(.35,-aim.x,-aim.z);
                cast.presentation.contact(p,cast.actionPacket,target,point,applied,aim,strike.airborne);
            }
        } else if (action == SLAM_FLIGHT && tickSlam(p, cast, strike)) {
            return;
        }
        boolean recovered = action == SHOULDER
            && NativeTitanDashAnimations.movementRecovery(strike.attack.body(), phase, strike.movementIntent);
        if (energy > 0 && action != IDLE && (recovered || phase >= cast.actionPacket.duration())) {
            cast.strike = null;
            fistsAction(cast, IDLE, energy, IDLE);
        }
    }

    private static boolean tickSlam(ServerPlayer p, FistsCast cast, Strike strike) {
        int phase = cast.phase;
        if (phase < 2) return false;
        if (!strike.launched) {
            strike.launched = true;
            Vec3 remaining = strike.target.subtract(p.position());
            double launchY = strike.airborne ? Math.min(0, p.getDeltaMovement().y)
                : .65 + Math.clamp((strike.target.y - strike.origin.y) / 18, -.15, .15);
            p.setOnGround(false);
            leapVelocity(p, strike, new Vec3(remaining.x / 9, launchY, remaining.z / 9));
            cast.presentation.launched(p, cast.actionPacket, strike.aim, strike.airborne);
        } else if (phase >= 4 && p.onGround()) {
            velocity(p, Vec3.ZERO);
            p.fallDistance = 0;
            Vec3 center = p.position().add(0, .1, 0);
            cast.presentation.impact(p, cast.actionPacket, NativeFistsHostFactPacket.LANDED, center, strike.aim, strike.airborne);
            cast.presentation.blast(p, cast.actionPacket, center, 5, strike.airborne || strike.sprinting ? 32 : 24, strike.aim, strike.airborne);
            aftershocks.computeIfAbsent(p, ignored -> new ArrayList<>()).add(new Aftershock(cast, strike, center));
            fistsAction(cast, SLAM_LANDING, strike.attack.recovery(), SLAM_LANDING);
            return true;
        } else if (strike.airborne && phase < 2 + strike.attack.anticipation()) {
            velocity(p, Vec3.ZERO);
        } else if (!strike.airborne && phase < 11 && !p.horizontalCollision && !p.verticalCollision) {
            Vec3 remaining = strike.target.subtract(p.position());
            double launchY = .65 + Math.clamp((strike.target.y - strike.origin.y) / 18, -.15, .15);
            leapVelocity(p, strike, new Vec3(remaining.x / (11 - phase), launchY - (phase - 2) * .11, remaining.z / (11 - phase)));
        } else if (!p.onGround()) {
            velocity(p, new Vec3(0, -1.1, 0));
        }
        return false;
    }

    private static void crashTick(ServerPlayer p,CrashCast s){
        p.fallDistance=0;p.setSprinting(false);
        if(s.actionPacket.action()==17){
            // A brief upward launch before steering becomes active; vanilla block collision still applies.
            if(s.actionPacket.bodyAction()==ThundercrashRules.GROUND_START_BODY&&s.phase>=3&&s.phase<ThundercrashRules.CAST)
                velocity(p,new Vec3(0,.42,0));
            if(s.phase>=ThundercrashRules.CAST){
                s.previous=p.position();s.direction=p.getLookAngle().normalize();p.getPersistentData().putBoolean(GRAVITY_RESTORE,s.priorGravity);p.setNoGravity(true);
                publishAction(s,18,ThundercrashRules.FLIGHT,18,s.direction);
                crashPresentation(s,NativeThundercrashPhasePacket.FLIGHT);
            }
            return;
        }
        if(s.actionPacket.action()==19){
            if(s.phase==6||s.phase==12){crashBlast(p,s,5,8);crashPresentation(s,NativeThundercrashPhasePacket.CONTACT);}
            if(s.phase>=NativeSequenceAnimations.action(s.actionPacket.bodyAction()).duration())finish(p,true);
            return;
        }
        if(s.actionPacket.action()!=18)return;
        s.travelled+=p.position().distanceTo(s.previous);
        Vec3 aim=p.getLookAngle();double[] turn=ThundercrashRules.steer(s.direction.x,s.direction.y,s.direction.z,aim.x,aim.y,aim.z,s.phase);
        s.direction=new Vec3(turn[0],turn[1],turn[2]);
        double speed=ThundercrashRules.budget(s.travelled,ThundercrashRules.speed(s.phase));
        if(s.phase>=ThundercrashRules.FLIGHT||speed<=0){velocity(p,p.getDeltaMovement().scale(.25));finish(p,true);return;}
        Vec3 from=s.previous.add(0,.9,0),to=p.position().add(0,.9,0).add(s.direction.scale(speed));
        if(!p.level().getWorldBorder().isWithinBounds(net.minecraft.core.BlockPos.containing(to))||!p.level().hasChunkAt(net.minecraft.core.BlockPos.containing(to))){velocity(p,Vec3.ZERO);cancel(p);return;}
        // Swept body volume prevents fast flight skipping thin blocks or small entities.
        var sweep=new net.minecraft.world.phys.AABB(from,to).inflate(.32,.9,.32);
        Vec3 impact=null;double nearest=Double.MAX_VALUE;boolean supportingSurface=false;
        for(var shape:p.level().getBlockCollisions(p,sweep))for(var box:shape.toAabbs()){
            var expanded=box.inflate(.3,.85,.3);var hit=expanded.contains(from)?Optional.of(from):expanded.clip(from,to);
            if(hit.isPresent()&&from.distanceToSqr(hit.get())<nearest){
                impact=hit.get();nearest=from.distanceToSqr(impact);
                // MC contact support adapter: only entry through the upper
                // face selects native result4 / request+C0 / DEC7.
                supportingSurface=to.y<from.y&&Math.abs(impact.y-expanded.maxY)<1e-6;
            }
        }
        for(var victim:p.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,sweep,x->MeleeCombat.enemy(p,x))){
            var box=victim.getBoundingBox().inflate(.3,.6,.3);var hit=box.contains(from)?Optional.of(from):box.clip(from,to);
            if(hit.isPresent()&&from.distanceToSqr(hit.get())<nearest){impact=hit.get();nearest=from.distanceToSqr(impact);supportingSurface=false;}
        }
        if(impact!=null){
            s.target=impact.subtract(s.direction.scale(.08));restoreGravity(p);velocity(p,Vec3.ZERO);
            crashBlast(p,s,ThundercrashRules.RADIUS,ThundercrashRules.DAMAGE);
            int body=ThundercrashRules.contactBody(supportingSurface);
            publishAction(s,19,NativeSequenceAnimations.action(body).duration(),body,s.direction);
            crashPresentation(s,NativeThundercrashPhasePacket.CONTACT);sync(p);return;
        }
        s.previous=p.position();velocity(p,s.direction.scale(speed));
    }
    private static void crashBlast(ServerPlayer player,CrashCast cast,double radius,float damage){
        cast.hits.clear();
        MeleeCombat.blast(player,cast.target,radius,damage,(target,point,accepted)->
            cast.hits.add(new NativeThundercrashPhasePacket.Hit(target.getId(),target.getUUID(),point,target.getBoundingBox(),accepted)));
    }
    private static void crashPresentation(CrashCast cast,int phase){
        var action=cast.actionPacket;
        if(action==null||cast.paidIdentity==0)return;
        cast.presentation=new NativeThundercrashPhasePacket(cast.owner.getId(),cast.owner.getUUID(),cast.paidIdentity,
            action.instance(),++cast.eventSequence,phase,cast.rootBody,action.bodyAction(),cast.rootStart,
            phase>=NativeThundercrashPhasePacket.END?cast.owner.level().getGameTime():action.start(),
            cast.owner.level().getGameTime(),cast.origin,cast.target==null?cast.owner.position():cast.target,cast.direction,
            phase==NativeThundercrashPhasePacket.CONTACT?cast.hits:List.of());
        if(GuardianPlayerInstances.canPublish(cast.owner))NetworkHandler.sendToTrackingEntityAndSelf(cast.presentation,cast.owner);
    }
    @SubscribeEvent public static void kill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){
        if(e.getSource().getEntity() instanceof ServerPlayer p&&ArcAbilities.eligible(p)&&!casts.containsKey(p.getUUID())&&e.getEntity()!=p&&!p.isAlliedTo(e.getEntity())
            &&(!(e.getEntity() instanceof net.minecraft.world.entity.player.Player other)||p.canHarmPlayer(other))){
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,p.getData(ModAttachmentTypes.SUPER_CHARGE.get())+com.atlanticpho.destiny2mod.armor.ArmorEffects.superGain(p,120)));sync(p);
        }
    }
    @SubscribeEvent public static void resist(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre e){
        if(e.getEntity() instanceof ServerPlayer p&&owns(p)&&!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))e.setNewDamage(e.getNewDamage()*FistsRules.DAMAGE_MULTIPLIER);
    }
    @SubscribeEvent public static void fall(net.neoforged.neoforge.event.entity.living.LivingFallEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&owns(p))e.setDamageMultiplier(0);
    }
    private static boolean owns(ServerPlayer p){var s=casts.get(p.getUUID());return s!=null&&s.belongsTo(p)&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0;}
    public static GuardianActionPacket trackingAction(ServerPlayer p){
        var s=casts.get(p.getUUID());return GuardianPlayerInstances.canPublish(p)&&s!=null&&s.belongsTo(p)?s.actionPacket:null;
    }
    @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer observer&&e.getTarget() instanceof ServerPlayer p&&GuardianPlayerInstances.canPublish(p)){
            NetworkHandler.sendToClientPlayer(packet(p),observer);
            if (casts.get(p.getUUID()) instanceof FistsCast cast && cast.belongsTo(p)) {
                cast.presentation.track(p, observer, cast.actionPacket);
            }
            if(casts.get(p.getUUID()) instanceof CrashCast cast&&cast.belongsTo(p)&&cast.presentation!=null)
                NetworkHandler.sendToClientPlayer(cast.presentation.published(p.level().getGameTime()),observer);
        }
    }
    @SubscribeEvent public static void command(net.neoforged.neoforge.event.RegisterCommandsEvent e){
        e.getDispatcher().register(net.minecraft.commands.Commands.literal("d2").then(net.minecraft.commands.Commands.literal("super").requires(s->s.hasPermission(2))
            .then(net.minecraft.commands.Commands.literal("ready").executes(c->{var p=c.getSource().getPlayerOrException();p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);sync(p);return 1;}))));
    }
    @SubscribeEvent public static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent e){for(var p:e.getServer().getPlayerList().getPlayers())cancel(p);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){casts.clear();aftershocks.clear();}
    private FistsAbilities(){}
}
