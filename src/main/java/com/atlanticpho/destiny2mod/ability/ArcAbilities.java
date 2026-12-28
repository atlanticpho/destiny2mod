package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.*;
import java.util.*;

/** Server-owned ability simulation: clients submit only the requested slot. */
@EventBusSubscriber(modid="destiny2mod")
public final class ArcAbilities {
    private static final class State {
        final ServerPlayer owner;
        final net.minecraft.server.level.ServerLevel level;
        final GuardianClass guardianClass;
        State(ServerPlayer p){owner=p;level=p.serverLevel();guardianClass=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());}
        boolean belongsTo(ServerPlayer p){return owner==p&&level==p.serverLevel()&&guardianClass==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());}
        int sprint,action,elapsed,thunderPower;
        GuardianActionPacket actionPacket;
        ArcLoadout.Grenade paidGrenade;
        long slideReadyUntil=-1;
        boolean dashResolved,movementIntent,lastSlamReady;
        final SprintCharge charge=new SprintCharge();
        Vec3 previous,direction;
        final List<Grenade> grenades=new ArrayList<>();
    }
    private static final class Grenade {
        Vec3 pos,velocity,normal=new Vec3(0,1,0);int age,pulseAge;boolean landed;
        /** 风暴手雷本次的落雷总数（落地时掷一次，3 波均分，余数给前几波）。 */
        int bolts;
        final boolean enhanced,extended;
        boolean bounced;
        final ArcLoadout.Grenade kind;
        final long castIdentity;
        final PulseGrenadeEntity visual;
        Grenade(ServerPlayer owner,Vec3 p,Vec3 v,long paidCast,ArcLoadout.Grenade kind){
            enhanced=ArcPassives.has(owner,ArcPassives.TOUCH);
            extended=ArcPassives.has(owner,ArcPassives.MAGNITUDE);
            castIdentity=paidCast;pos=p;velocity=v;this.kind=kind;
            visual=new PulseGrenadeEntity(com.atlanticpho.destiny2mod.registry.ModRegistry.PULSE_GRENADE.get(),owner.level());visual.setGrenade(kind,owner,paidCast);
            visual.setPos(p);visual.setDeltaMovement(v);
        }
    }
    private static final Map<UUID,State> states=new HashMap<>();
    public static void movementInput(ServerPlayer p,GuardianActionMovementPacket input){
        var s=states.get(p.getUUID());
        if(s!=null&&s.belongsTo(p)&&s.action==7&&eligible(p)&&input.matches(s.actionPacket))s.movementIntent=input.moving();
    }
    private static State state(ServerPlayer p){
        var s=states.get(p.getUUID());
        if(s!=null&&!s.belongsTo(p)){cancel(s.owner);s=null;}
        if(s==null){s=new State(p);states.put(p.getUUID(),s);}return s;
    }
    public static void slideStarted(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!GuardianLoadouts.isArc(p))return;
        var s=states.get(p.getUUID());if(s!=null&&s.belongsTo(p))s.slideReadyUntil=ArcAbilityRules.charged(s.sprint)?p.level().getGameTime()+ArcAbilityRules.SLIDE_GRACE:-1;
    }
    private static boolean slideReady(ServerPlayer p,State s){return GuardianSlideEvents.isSliding(p)&&ArcExpansionRules.slideChargeWindow(p.level().getGameTime(),s.slideReadyUntil);}
    public static boolean ballisticReady(ServerPlayer p){
        var state=states.get(p.getUUID());
        return eligible(p)&&!p.onClimbable()&&ArcMobilityRules.slamReady(p.onGround(),
            state!=null&&state.belongsTo(p)?state.sprint:0);
    }
    public static boolean eligible(ServerPlayer p) {
        return grenadeEligible(p)&&!p.isInWaterOrBubble()&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.TITAN;
    }
    private static boolean grenadeEligible(ServerPlayer p) {
        return GuardianLoadouts.isArc(p)&&p.isAlive()&&!p.isSpectator()&&!p.getAbilities().flying&&!p.isPassenger()&&!p.isSleeping()
            &&!p.isFallFlying()&&!p.isInLava()&&!com.atlanticpho.destiny2mod.combat.SourcePerkBridge.suppressed(p)
            &&p.containerMenu==p.inventoryMenu&&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get());
    }
    public static void sync(ServerPlayer p) {
        if(!GuardianPlayerInstances.canPublish(p))return;
        State s=states.get(p.getUUID());if(s!=null&&!s.belongsTo(p))s=null;
        var melee=ArcLoadout.melee(p);
        boolean slam=melee==ArcLoadout.Melee.BALLISTIC&&ballisticReady(p);
        if(s!=null)s.lastSlamReady=slam;
        int progress=melee==ArcLoadout.Melee.BALLISTIC?(slam?ArcAbilityRules.SPRINT_TICKS:0):s==null?0:s.sprint;
        NetworkHandler.sendToClientPlayer(new ArcAbilityStatePacket(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),
            p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            VoidPassives.siphonEquipped(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()))?VoidPassives.siphonReady(p):
            (slam||melee==ArcLoadout.Melee.SEISMIC&&ArcAbilityRules.charged(progress)),
            ArcLoadout.grenade(p).ordinal(),melee.ordinal(),progress),p);
    }
    public static void request(ServerPlayer p,int slot) {
        if(!GuardianPlayerInstances.claim(p))return;
        if(!(slot==AbilitySlot.GRENADE.ordinal()?grenadeEligible(p):eligible(p))||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0)return;
        var selectedGrenade=slot==AbilitySlot.GRENADE.ordinal()?ArcLoadout.grenade(p):null;
        if(selectedGrenade==ArcLoadout.Grenade.SKIP){HunterSkills.skip(p);return;}
        State s=state(p);
        boolean slideCharge=slot==2&&slideReady(p,s);
        if(GuardianSlideEvents.isSliding(p)&&!slideCharge)return;
        int busy=p.getData(ModAttachmentTypes.ARC_BUSY.get());
        if(slot==AbilitySlot.GRENADE.ordinal()) {
            if(!ArcAbilityRules.canUse(true,p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),busy))return;
            s.paidGrenade=selectedGrenade;
            int cost=selectedGrenade.cooldown;
            if(selectedGrenade==ArcLoadout.Grenade.LIGHTNING&&ArcPassives.has(p,ArcPassives.TOUCH))cost=VoidGrenadeCharge.spendDouble(p,cost);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),cost);
            com.atlanticpho.destiny2mod.perk.SharedPerkEffects.grenadeUsed(p);
            start(p,s,6,ArcAbilityRules.THROW_TICKS);
            NativeArcAbilityEvents.oneShot(p,s.actionPacket.instance(),NativeGrenadeAnimations.inventory(selectedGrenade));
        } else if(slot==AbilitySlot.MELEE.ordinal()) {
            if(ArcLoadout.melee(p)==ArcLoadout.Melee.BALLISTIC){ArcMobility.slam(p);return;}
            if(ArcLoadout.melee(p)==ArcLoadout.Melee.THUNDERCLAP){thunder(p,false);return;}
            if(!ArcAbilityRules.canUse(true,p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),busy))return;
            if(!slideCharge&&(!p.isSprinting()||!ArcAbilityRules.charged(s.sprint))) {
                p.displayClientMessage(Component.literal("地震打击：持续奔跑蓄势后释放"),true);return;
            }
            if(slideCharge){
                if(!p.level().noCollision(p,p.getDimensions(Pose.STANDING).makeBoundingBox(p.position())))return;
                GuardianSlideEvents.cancelForAbility(p);
            }
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.MELEE_COOLDOWN);
            com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityUsed(p,"melee");
            GuardianMobility.cancel(p);
            p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(),0);
            s.direction=p.getLookAngle().normalize();s.previous=p.position();
            start(p,s,7,ArcAbilityRules.STRIKE_TICKS);
            NativeArcAbilityEvents.start(p,s.actionPacket.instance(),2708585277L);
        }
        sync(p);
    }
    private static void start(ServerPlayer p,State s,int action,int duration) {
        boolean sameCast=s.action==14&&action==15;
        s.action=action;s.elapsed=0;s.sprint=0;s.slideReadyUntil=-1;s.charge.reset();s.dashResolved=false;s.movementIntent=false;
        float dx=action==7?(float)s.direction.x:0,dz=action==7?(float)s.direction.z:0;
        int presentation=action==6?NativeGrenadeAnimations.action(p)
            :action==7?NativeTitanDashAnimations.seismicAction(p.onGround()):action;
        if(action==7)duration=NativeTitanDashAnimations.action(presentation).duration();
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),duration);
        s.actionPacket=sameCast?GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.ARC,s.actionPacket,action,p.level().getGameTime(),ArcExpansionRules.THUNDER_RELEASE_BODY,dx,dz)
            :GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.ARC,presentation,p.level().getGameTime(),
                    action==6?NativeGrenadeAnimations.THROW_POSE_TICKS:duration,dx,dz);
        GuardianActionAuthority.send(p,s.actionPacket);
    }
    public static void basicMelee(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p))return;
        if(ArcLoadout.melee(p)==ArcLoadout.Melee.BALLISTIC&&ballisticReady(p)&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0){ArcMobility.slam(p);return;}
        var charged=states.get(p.getUUID());if(charged!=null&&!charged.belongsTo(p))charged=null;
        if(ArcLoadout.melee(p)==ArcLoadout.Melee.SEISMIC&&charged!=null&&ArcAbilityRules.charged(charged.sprint)&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0){request(p,2);return;}
        if(!eligible(p)||GuardianSlideEvents.isSliding(p)||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0)return;
        if(!p.getMainHandItem().isEmpty()&&!(p.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.api.item.IGun))return;
        var s=state(p);start(p,s,9,12);sync(p);
    }
    private static void velocity(ServerPlayer p,Vec3 v) {
        p.setDeltaMovement(v);p.hurtMarked=true;p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }
    public static void thunder(ServerPlayer p,boolean release){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!eligible(p)||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||ArcLoadout.melee(p)!=ArcLoadout.Melee.THUNDERCLAP)return;
        var s=state(p);
        if(release){if(s.action==14)finishThunderCharge(p,s);return;}
        if(!p.onGround()||GuardianSlideEvents.isSliding(p)||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||!ArcAbilityRules.canUse(true,p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get())))return;
        start(p,s,14,ArcExpansionRules.THUNDER_CHARGE);
        // The selected charge actor starts its root sound beside its body action (W5 and W6).
        if(s.actionPacket!=null)NativeArcAbilityEvents.start(p,s.actionPacket.instance(),2708585279L);
        sync(p);
    }
    private static void finishThunderCharge(ServerPlayer p,State s){
        if(p.onGround()){
            s.thunderPower=s.elapsed;s.direction=p.getLookAngle().normalize();
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.MELEE_COOLDOWN);
            com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityUsed(p,"melee");
            // Both release branches use the hold that was accepted by this action.
            long began=s.actionPacket.start();
            NativeArcAbilityEvents.end(p,s.actionPacket.instance());
            start(p,s,15,ArcExpansionRules.THUNDER_RELEASE);
            publishThunderRelease(p,s,NativeArcAbilityAudioPacket.COMMIT,began);
        }else{
            NativeArcAbilityEvents.stop(p,s.actionPacket.instance());
            s.action=0;
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
            GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.ARC,s.actionPacket);
        }
        sync(p);
    }
    private static void publishThunderRelease(ServerPlayer p,State s,int phase,long began){
        if(s.actionPacket!=null)NetworkHandler.sendToTrackingEntityAndSelf(new NativeArcAbilityAudioPacket(
                p.getId(),s.actionPacket.instance(),2708585279L,phase,began,p.level().getGameTime(),0,0,
                new NativeArcAbilityAudioPacket.Release(p.position(),s.direction,s.thunderPower)),p);
    }
    private static void thunderHit(ServerPlayer p,State s){
        s.direction=p.getLookAngle().normalize();
        publishThunderRelease(p,s,NativeArcAbilityAudioPacket.RELEASE_ATTACK,s.actionPacket.start());
        var center=p.position().add(0,1,0);double radius=ArcExpansionRules.thunderRange(s.thunderPower);
        directionalBlast(p,center,s.direction,radius,ArcExpansionRules.thunderDamage(s.thunderPower),0,com.atlanticpho.destiny2mod.armor.ArmorStat.MELEE,null);
    }
    private static void directionalBlast(ServerPlayer p,Vec3 center,Vec3 normal,double radius,float damage,int blind,com.atlanticpho.destiny2mod.armor.ArmorStat stat,Grenade recipientSource){
        double diameter=2d*radius;
        for(var victim:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,diameter,diameter,diameter),x->enemy(p,x))){
            Vec3 delta=victim.getBoundingBox().getCenter().subtract(center);double distance=delta.length();
            if((normal!=null?!ArcExpansionRules.inCone(distance,delta.normalize().dot(normal),radius):distance>radius)||!visible(p,center,victim.getBoundingBox().getCenter()))continue;
            boolean electric=recipientSource!=null&&recipientSource.kind==ArcLoadout.Grenade.LIGHTNING;
            if(recipientSource!=null&&!electric)
                ArcGrenadeContactPacket.selectedRecipient(p,recipientSource.visual.inventoryHash(),recipientSource.castIdentity,victim,center,-1);
            boolean applied=com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,victim,stat,damage,p.damageSources().indirectMagic(p,p));
            if(applied&&electric&&recipientSource.enhanced){
                if(recipientSource.pulseAge==0)com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityJolt(p,victim);
                com.atlanticpho.destiny2mod.combat.SourcePerkBridge.addBoltCharge(p,1);
            }
            if(blind>0){victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,blind,0,false,false,true));victim.setData(ModAttachmentTypes.ARC_BLIND.get(),blind);if(victim instanceof Mob m){m.setTarget(null);m.getNavigation().stop();}}
        }
    }
    public static void cancel(ServerPlayer p) {
        State s=states.get(p.getUUID());
        if(s!=null&&s.owner==p)states.remove(p.getUUID(),s);else s=null;
        if(s!=null)for(var grenade:s.grenades)grenade.visual.discard();
        if(s==null)return;
        NativeArcFlashbangEvents.cancel(p);
        NativeArcLightningEvents.cancel(p);
        NativeArcPulseEvents.cancel(p);
        if(s.actionPacket!=null)NativeArcAbilityEvents.stop(p,s.actionPacket.instance());
        // The shared action budget may now belong to a non-Arc cast. Only retire our own state.
        GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.ARC);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
    }
    private static boolean enemy(ServerPlayer p,LivingEntity e) {
        return e!=p&&e.isAlive()&&!e.isSpectator()&&!p.isAlliedTo(e)
            &&(!(e instanceof Player other)||p.canHarmPlayer(other));
    }
    private static boolean visible(ServerPlayer p,Vec3 from,Vec3 to) {
        return p.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS
            &&BarricadeEntity.trace(p.level(),from,to)==null;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(!GuardianPlayerInstances.claim(p))return;
        var prior=states.get(p.getUUID());
        // Check before any old release, grenade or sprint state can act on a replacement player.
        if(prior!=null&&!prior.belongsTo(p)){cancel(prior.owner);sync(p);return;}
        int g=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),m=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        if(g>0)p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),Math.max(0,g-com.atlanticpho.destiny2mod.armor.ArmorEffects.step(p,com.atlanticpho.destiny2mod.armor.ArmorStat.GRENADE)));
        else if(VoidGrenadeCharge.spareCharging(p))VoidGrenadeCharge.recharge(p,com.atlanticpho.destiny2mod.armor.ArmorEffects.step(p,com.atlanticpho.destiny2mod.armor.ArmorStat.GRENADE));
        if(m>0)p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),Math.max(0,m-com.atlanticpho.destiny2mod.armor.ArmorEffects.step(p,com.atlanticpho.destiny2mod.armor.ArmorStat.MELEE)));
        if(!GuardianLoadouts.isArc(p)||!p.isAlive()||p.isSpectator()||!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            ){cancel(p);if(p.tickCount%5==0||g==1||m==1)sync(p);return;}
        State s=state(p);boolean ended=false,dashFinished=s.dashResolved;
        if(s.action!=0&&(!(s.action==6?grenadeEligible(p):eligible(p))
                ||s.action==14&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)) {
            if(s.action==7||s.action==14)NativeArcAbilityEvents.stop(p,s.actionPacket.instance());
            s.action=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
            GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.ARC);ended=true;
        }
        boolean wasCharged=ArcAbilityRules.charged(s.sprint);
        if(slideReady(p,s)&&eligible(p)&&s.action==0&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0)s.sprint=ArcAbilityRules.SPRINT_TICKS;
        else s.sprint=s.charge.sample(eligible(p)&&s.action==0&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0
            &&!GuardianSlideEvents.isSliding(p),p.isSprinting(),p.getX(),p.getZ());
        if(s.action!=0) {
            s.elapsed++;
            if(s.action==14){
                boolean grounded=p.onGround();
                if(grounded){p.setSprinting(false);velocity(p,new Vec3(0,p.getDeltaMovement().y,0));}
                if(!grounded || s.elapsed>=ArcExpansionRules.THUNDER_CHARGE)finishThunderCharge(p,s);
            }
            if(s.action==15&&s.elapsed==ArcExpansionRules.THUNDER_HIT_TICK)thunderHit(p,s);
            if(s.action==9&&s.elapsed==6){
                MeleeCombat.strike(p,3,6,false);
            }
            if(s.action==6&&s.elapsed==ArcAbilityRules.RELEASE_TICK) {
                Vec3 direction=p.getLookAngle();
                // Start at the eye so a nearby wall cannot be skipped by a spawn offset.
            var grenade=new Grenade(p,p.getEyePosition(),direction.scale(.85).add(0,.12,0),s.actionPacket.instance(),s.paidGrenade);
            if(p.level().addFreshEntity(grenade.visual))s.grenades.add(grenade);
                s.paidGrenade=null;
            }
            if(s.action==7&&!s.dashResolved&&s.elapsed>=ArcAbilityRules.DASH_START) {
                dash(p,s);

            }
            int duration=switch(s.action){
                case 6 -> ArcAbilityRules.THROW_TICKS;
                case 15 -> ArcExpansionRules.THUNDER_RELEASE;
                default -> s.actionPacket.duration();
            };
            if(s.action==7&&s.dashResolved&&NativeTitanDashAnimations.movementRecovery(s.actionPacket.bodyAction(),s.elapsed,s.movementIntent)){
                NativeArcAbilityEvents.end(p,s.actionPacket.instance());
                s.action=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
                GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.ARC,s.actionPacket);ended=true;
            } else if(s.action!=0&&s.elapsed>=duration) {
                if(s.action==7)NativeArcAbilityEvents.end(p,s.actionPacket.instance());
                s.action=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);ended=true;
            } else if(s.action!=0)p.setData(ModAttachmentTypes.ARC_BUSY.get(),duration-s.elapsed);
        }
        for(var it=s.grenades.iterator();it.hasNext();){var grenade=it.next();if(!grenade(p,grenade)){grenade.visual.discard();it.remove();}}
        if(ended||dashFinished!=s.dashResolved||p.tickCount%5==0||g==1||m==1||wasCharged!=ArcAbilityRules.charged(s.sprint)
            ||ArcLoadout.melee(p)==ArcLoadout.Melee.BALLISTIC&&s.lastSlamReady!=ballisticReady(p))sync(p);
    }
    private static void miss(ServerPlayer p,State s) {
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.missCooldown());finishDash(p,s);
    }
    private static void finishDash(ServerPlayer p,State s) {
        // End propulsion, not the animation: keep the authored landing/recovery and camera.
        s.dashResolved=true;
        velocity(p,p.getDeltaMovement().multiply(.25,1,.25));

    }
    private static void dash(ServerPlayer p,State s) {
        Vec3 from=s.previous.add(0,.9,0),to=p.position().add(0,.9,0);s.previous=p.position();
        LivingEntity target=null;Vec3 contact=null;double nearest=Double.MAX_VALUE;
        for(var candidate:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(.8),x->enemy(p,x))) {
            var box=candidate.getBoundingBox().inflate(.35);
            var hit=box.contains(from)?Optional.of(from):box.clip(from,to);
            if(hit.isPresent()&&from.distanceToSqr(hit.get())<nearest&&visible(p,from,candidate.getBoundingBox().getCenter())) {
                target=candidate;contact=hit.get();nearest=from.distanceToSqr(contact);
            }
        }
        if(target!=null) {
            // The original 38E9 row supplies the contact point and normal to selector 5.
            // Project the swept shoulder center onto the unexpanded recipient surface.
            var bounds=target.getBoundingBox();
            var point=new Vec3(Math.clamp(contact.x,bounds.minX,bounds.maxX),
                    Math.clamp(contact.y,bounds.minY,bounds.maxY),Math.clamp(contact.z,bounds.minZ,bounds.maxZ));
            Vec3 normal=contact.subtract(point);
            if(normal.lengthSqr()==0){
                var face=net.minecraft.core.Direction.getNearest(s.direction.reverse());
                point=switch(face){
                    case WEST,EAST -> new Vec3(face==net.minecraft.core.Direction.WEST?bounds.minX:bounds.maxX,point.y,point.z);
                    case DOWN,UP -> new Vec3(point.x,face==net.minecraft.core.Direction.DOWN?bounds.minY:bounds.maxY,point.z);
                    case NORTH,SOUTH -> new Vec3(point.x,point.y,face==net.minecraft.core.Direction.NORTH?bounds.minZ:bounds.maxZ);
                };
                normal=Vec3.atLowerCornerOf(face.getNormal());
            }
            ArcGrenadeContactPacket.send(p,2708585277L,s.actionPacket.instance(),point,normal);
            Vec3 center=target.getBoundingBox().getCenter();
            // The amplified bonus expands blindness only, never splash damage.
            double radius=ArcAbilityRules.BLAST_RADIUS*(p.getData(ModAttachmentTypes.AMPLIFIED.get())>0?1.5:1);
            double diameter=2d*radius;
            for(var victim:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,diameter,diameter,diameter),x->enemy(p,x))) {
                var pointAt=victim.getBoundingBox().getCenter();
                double distance=pointAt.distanceTo(center);
                if(distance>radius||!visible(p,center,pointAt))continue;
                if(distance<=ArcAbilityRules.BLAST_RADIUS)
                    com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,victim,com.atlanticpho.destiny2mod.armor.ArmorStat.MELEE,victim==target?ArcAbilityRules.STRIKE_DAMAGE:ArcAbilityRules.SPLASH_DAMAGE,p.damageSources().playerAttack(p));
                MeleeCombat.blind(victim,ArcAbilityRules.BLIND_TICKS);
            }
            finishDash(p,s);return;
        }
        if(p.horizontalCollision){
            var body=p.getBoundingBox();
            var contactFace=seismicWallContact(body,s.direction,p.level().getBlockCollisions(p,body.inflate(1.0E-6)));
            if(contactFace!=null)ArcGrenadeContactPacket.send(p,2708585277L,s.actionPacket.instance(),
                    contactFace.getLocation(),Vec3.atLowerCornerOf(contactFace.getDirection().getNormal()));
            miss(p,s);return;
        }
        // Minecraft movement handles solid blocks; no teleport or forced collision bypass.
        var velocity=s.direction.scale(ArcAbilityRules.DASH_SPEED);
        if(s.elapsed>=ArcAbilityRules.DASH_START+ArcAbilityRules.DASH_TICKS){
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.missCooldown());
            s.dashResolved=true;
            velocity(p,velocity.multiply(.25,1,.25));
        }else velocity(p,velocity);
    }
    // The 38E9 sweep publishes selector 5 for a surface even when its target handle is -1.
    // Take the face that actually stopped the MC body, including a partial block or a glancing hit.
    static BlockHitResult seismicWallContact(AABB body,Vec3 direction,Iterable<VoxelShape> collisions){
        final double tolerance=1.0E-7;
        var center=body.getCenter();
        BlockHitResult nearest=null;
        double best=Double.POSITIVE_INFINITY;
        for(var shape:collisions)for(var box:shape.toAabbs()){
            if(Math.min(body.maxY,box.maxY)-Math.max(body.minY,box.minY)<=tolerance)continue;
            boolean overlapX=Math.min(body.maxX,box.maxX)-Math.max(body.minX,box.minX)>tolerance;
            boolean overlapZ=Math.min(body.maxZ,box.maxZ)-Math.max(body.minZ,box.minZ)>tolerance;
            Direction face;
            if(overlapZ&&direction.x>0&&Math.abs(body.maxX-box.minX)<=tolerance)face=Direction.WEST;
            else if(overlapZ&&direction.x<0&&Math.abs(body.minX-box.maxX)<=tolerance)face=Direction.EAST;
            else if(overlapX&&direction.z>0&&Math.abs(body.maxZ-box.minZ)<=tolerance)face=Direction.NORTH;
            else if(overlapX&&direction.z<0&&Math.abs(body.minZ-box.maxZ)<=tolerance)face=Direction.SOUTH;
            else continue;
            Vec3 point=new Vec3(Math.clamp(center.x,box.minX,box.maxX),Math.clamp(center.y,box.minY,box.maxY),Math.clamp(center.z,box.minZ,box.maxZ));
            double distance=center.distanceToSqr(point);
            if(distance<best){
                best=distance;
                nearest=new BlockHitResult(point,face,BlockPos.containing(point.relative(face,-tolerance)),false);
            }
        }
        return nearest;
    }
    private static boolean grenade(ServerPlayer p,Grenade g) {
        if(++g.age>220||g.visual.isRemoved()||!p.serverLevel().hasChunkAt(net.minecraft.core.BlockPos.containing(g.pos)))return false;
        if(!g.landed) {
            Vec3 end=g.pos.add(g.velocity);
            var hit=p.level().clip(new ClipContext(g.pos,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            Vec3 stop=hit.getType()==HitResult.Type.MISS?end:hit.getLocation();
            var wall=BarricadeEntity.trace(p.level(),g.pos,stop);
            if(wall!=null){g.pos=wall.getLocation().subtract(g.velocity.normalize().scale(.04));g.normal=g.velocity.normalize().reverse();g.landed=g.kind!=ArcLoadout.Grenade.FLASHBANG;g.velocity=g.velocity.scale(-.4);}
            else if(hit.getType()!=HitResult.Type.MISS){
                g.normal=Vec3.atLowerCornerOf(hit.getDirection().getNormal());g.pos=stop.add(g.normal.scale(.06));
                if(g.kind==ArcLoadout.Grenade.FLASHBANG)g.velocity=g.velocity.subtract(g.normal.scale(2*g.velocity.dot(g.normal))).scale(.4);
                else g.landed=true;
            }
            else {g.pos=end;g.velocity=g.velocity.add(0,-.035,0);if(g.age>=60)g.landed=true;}
            // MC collider adapter for the 2AA1 terminal-2 support counter. Preserve
            // the first qualifying sweep through later bounces and client tracking.
            if((hit.getType()!=HitResult.Type.MISS||wall!=null)&&g.normal.y>.3f)g.visual.supportedContact();
            if(g.enhanced&&!g.bounced&&g.kind==ArcLoadout.Grenade.FLASHBANG&&(hit.getType()!=HitResult.Type.MISS||wall!=null)){
                g.bounced=true;ArcPassives.flashBounce(p,g.pos);
            }
            if(g.kind==ArcLoadout.Grenade.FLASHBANG&&g.age>=ArcExpansionRules.FLASH_FUSE)g.landed=true;
            g.visual.setPos(g.pos);
            // The visual carrier does not run projectile physics; publish the authoritative
            // velocity for flight orientation/trails, including reflected flashbang bounces.
            g.visual.setDeltaMovement(g.landed?Vec3.ZERO:g.velocity);
            if(g.landed){
                g.visual.setEmissionDirection(g.normal);
                g.visual.detonate();
                if(g.kind==ArcLoadout.Grenade.STORM)ArcGrenadeContactPacket.trackedField(p,g.visual);
            }
        }
        if(g.landed) {
            if(g.kind==ArcLoadout.Grenade.STORM) {
                // 500ms 后开始落雷：半径 4 格内随机落点，分 3 波共 15–20 道（每波 5–7 道，同一 tick 全部结算）。
                if(g.pulseAge==0){
                    // 本次落雷总数（12–17）落地时掷一次，3 波里均分（余数给前几波）。
                    g.bolts=ArcAbilityRules.STORM_BOLTS_MIN+p.level().random.nextInt(ArcAbilityRules.STORM_BOLTS_MAX-ArcAbilityRules.STORM_BOLTS_MIN+1);
                }
                int elapsed=g.pulseAge-ArcAbilityRules.STORM_DELAY;
                if(elapsed>=0&&elapsed%ArcAbilityRules.STORM_WAVE_INTERVAL==0&&elapsed/ArcAbilityRules.STORM_WAVE_INTERVAL<ArcAbilityRules.STORM_WAVES)
                    stormWave(p,g,g.bolts,elapsed/ArcAbilityRules.STORM_WAVE_INTERVAL);
                if(g.enhanced&&elapsed>=0){
                    g.pos=ArcPassives.stormStep(p,g.pos);g.visual.setPos(g.pos);
                }
                if(g.pulseAge>=ArcAbilityRules.STORM_TICKS&&(g.pulseAge-ArcAbilityRules.STORM_TICKS)%10==0)stormStrike(p,g);
                return ++g.pulseAge<ArcAbilityRules.STORM_TICKS+(g.extended?20:0)+(g.enhanced?60:0);
            }
            if(g.kind==ArcLoadout.Grenade.FLASHBANG){
                if(g.pulseAge==0){
                    NativeArcFlashbangEvents.detonated(p,g.castIdentity,g.visual.getId(),g.visual.getUUID(),g.pos);
                    directionalBlast(p,g.pos,null,4,5,ArcExpansionRules.FLASH_BLIND,com.atlanticpho.destiny2mod.armor.ArmorStat.GRENADE,g);
                }
                return ++g.pulseAge<12;
            }
            if(g.kind==ArcLoadout.Grenade.PULSE&&g.pulseAge==0)
                NativeArcPulseEvents.detonated(p,g.castIdentity,g.visual.getId(),g.visual.getUUID(),g.pos);
            if(g.kind==ArcLoadout.Grenade.LIGHTNING&&g.pulseAge==0)
                NativeArcLightningEvents.detonated(p,g.castIdentity,g.visual.getId(),g.visual.getUUID(),g.pos);
            if(g.pulseAge%ArcAbilityRules.PULSE_INTERVAL==0){
                if(g.kind==ArcLoadout.Grenade.LIGHTNING){directionalBlast(p,g.pos,g.normal,4,6,0,com.atlanticpho.destiny2mod.armor.ArmorStat.GRENADE,g);}
                else pulse(p,g);
            }
            return ++g.pulseAge<pulseLifetime(g.extended);
        }
        return true;
    }
    /** 一波落雷：半径 5 格内**同时**落下若干道（同一 tick 全部结算，每道各自随机取点）。 */
    static int pulseLifetime(boolean extended){
        return ArcAbilityRules.PULSE_INTERVAL*(ArcAbilityRules.PULSE_COUNT+(extended?3:0));
    }
    private static void stormWave(ServerPlayer p,Grenade grenade,int total,int wave) {
        // 整颗手雷的总数均分到各波：12–17 → 例如 14 就是 5/5/4。
        int per=total/ArcAbilityRules.STORM_WAVES;
        int count=per+(wave<total%ArcAbilityRules.STORM_WAVES?1:0);
        for(int i=0;i<count;i++)stormStrike(p,grenade);
    }
    /** 单道落雷：区内随机取点、贴地校正后小范围伤害并播竖直电弧特效。 */
    private static void stormStrike(ServerPlayer p,Grenade grenade) {
        Vec3 center=grenade.pos;
        var random=p.level().random;
        double angle=random.nextDouble()*Math.PI*2,spread=Math.sqrt(random.nextDouble())*ArcAbilityRules.STORM_RADIUS;
        if(grenade.enhanced&&grenade.pulseAge>=ArcAbilityRules.STORM_TICKS)spread*=.2;
        Vec3 point=center.add(Math.cos(angle)*spread,0,Math.sin(angle)*spread);
        var hit=p.level().clip(new ClipContext(point.add(0,2,0),point.add(0,-1.5,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        Vec3 at=hit.getType()==HitResult.Type.MISS?point:hit.getLocation();
        double reach=ArcAbilityRules.STORM_STRIKE_RADIUS+.5;
        double diameter=2d*reach;
        for(var victim:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(at,diameter,diameter,diameter),x->enemy(p,x)))
            if(victim.getBoundingBox().getCenter().distanceTo(at)<=reach&&visible(p,at,victim.getBoundingBox().getCenter())){
                ArcGrenadeContactPacket.selectedRecipient(p,grenade.visual.inventoryHash(),grenade.castIdentity,victim,at,grenade.pulseAge);
                com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,victim,com.atlanticpho.destiny2mod.armor.ArmorStat.GRENADE,ArcAbilityRules.STORM_STRIKE_DAMAGE,p.damageSources().indirectMagic(p,p));
            }
    }

    private static void pulse(ServerPlayer p,Grenade grenade) {
        Vec3 center=grenade.pos;
        double radius=ArcAbilityRules.PULSE_RADIUS;
        double diameter=2d*radius;
        for(var victim:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,diameter,diameter,diameter),x->enemy(p,x))) {
            Vec3 nearest=new Vec3(Math.clamp(center.x,victim.getBoundingBox().minX,victim.getBoundingBox().maxX),
                Math.clamp(center.y,victim.getBoundingBox().minY,victim.getBoundingBox().maxY),Math.clamp(center.z,victim.getBoundingBox().minZ,victim.getBoundingBox().maxZ));
            if(nearest.distanceTo(center)<=radius&&visible(p,center,victim.getBoundingBox().getCenter())){
                float amount=ArcAbilityRules.PULSE_DAMAGE*(grenade.enhanced?1+.1f*(grenade.pulseAge/ArcAbilityRules.PULSE_INTERVAL):1);
                if(com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,victim,com.atlanticpho.destiny2mod.armor.ArmorStat.GRENADE,amount,p.damageSources().indirectMagic(p,p))){
                    ArcGrenadeContactPacket.selectedRecipient(p,grenade.visual.inventoryHash(),grenade.castIdentity,victim,center,grenade.pulseAge);
                    if(grenade.enhanced)ArcPassives.pulse(p,victim.position());
                }
            }
        }
        // The tracked grenade draws the expanding shell; only loose motes use particles.
    }
    @SubscribeEvent public static void blind(EntityTickEvent.Post e) {
        if(e.getEntity() instanceof LivingEntity living&&!living.level().isClientSide) {
            int ticks=living.getData(ModAttachmentTypes.ARC_BLIND.get());
            if(ticks>0){living.setData(ModAttachmentTypes.ARC_BLIND.get(),ticks-1);
                if(living instanceof Mob mob){mob.setTarget(null);mob.getNavigation().stop();}}
        }
    }
    @SubscribeEvent public static void blindTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent e) {
        if(!e.getEntity().level().isClientSide&&e.getEntity().getData(ModAttachmentTypes.ARC_BLIND.get())>0)
            e.setNewAboutToBeSetTarget(null);
    }
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e){states.clear();}
    private ArcAbilities(){}
}
