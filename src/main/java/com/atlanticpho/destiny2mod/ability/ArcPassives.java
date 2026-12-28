package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.util.*;
import com.atlanticpho.destiny2mod.network.ArcAspectEvent;
import com.atlanticpho.destiny2mod.network.ArcAspectEvent.Kind;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Inventory identities and triggers follow guardian_skill_definitions. Distances,
 * damage, recovery and time windows are MC gameplay tuning. No fabricated FX. */
@EventBusSubscriber(modid="destiny2mod")
public final class ArcPassives {
    static final long FLOW=4194622036L,TEMPEST=4194622037L,CURRENT=4194622038L,ASCENSION=4194622039L;
    public static final long TOUCH=1656549672L,JUGGERNAUT=1656549673L,KNOCKOUT=1656549674L,KEEP=1656549675L;
    static final long SENTRY=1293395728L,MIND=1293395729L,SURGE=1293395730L,SOUL=1293395731L;
    static final long FOCUS=1727069360L,FREQUENCY=1727069361L,DISCHARGE=1727069362L,IONS=1727069363L,
        SHOCK=1727069364L,MOMENTUM=1727069365L,RESISTANCE=1727069366L,BEACONS=1727069367L,
        MAGNITUDE=1727069374L,RECHARGE=1727069375L,VOLTS=3277705904L,BRILLIANCE=3277705905L,
        AMPLITUDE=3277705906L,FEEDBACK=3277705907L,INSTINCT=3478354816L,HASTE=3478354817L;
    private static final Set<Long> ASPECTS=Set.of(FLOW,TEMPEST,CURRENT,ASCENSION,TOUCH,JUGGERNAUT,KNOCKOUT,KEEP,SENTRY,MIND,SURGE,SOUL);
    private static final Set<Long> FRAGMENTS=Set.of(FOCUS,FREQUENCY,DISCHARGE,IONS,SHOCK,MOMENTUM,RESISTANCE,BEACONS,MAGNITUDE,RECHARGE,VOLTS,BRILLIANCE,AMPLITUDE,FEEDBACK,INSTINCT,HASTE);
    static boolean implemented(String category,long id){
        return category.equals("aspect")?ASPECTS.contains(id):category.equals("fragment")&&FRAGMENTS.contains(id);
    }
    private static final SourcePerkBridge BRIDGE=new SourcePerkBridge();
    private static long actorId=1L<<56;
    public static final double TRACE_SPEED=.65;
    private static ArcAspectEvent event(ServerPlayer p,long id,Kind type,Vec3 pos,Entity target){
        return new ArcAspectEvent(id,p.getId(),p.getUUID(),type,now(p),pos,target==null?-1:target.getId(),
            target==null?p.getUUID():target.getUUID(),type==Kind.TEMPEST_RELEASE?p.position():pos);
    }
    private static long show(ServerPlayer p,Kind type,Vec3 pos,Entity target){
        long id=++actorId;
        NetworkHandler.sendToTrackingEntityAndSelf(event(p,id,type,pos,target),p);
        return id;
    }
    private static void end(ServerPlayer p,long id){
        if(id!=0)NetworkHandler.sendToTrackingEntityAndSelf(event(p,id,Kind.STOP,p.position(),null),p);
    }
    private static final class Trace {
        final long id;
        Vec3 position;
        Trace(long id,Vec3 position){this.id=id;this.position=position;}
    }
    private static final class State {
        final net.minecraft.server.level.ServerLevel level;
        final GuardianLoadout loadout;
        State(ServerPlayer p,GuardianLoadout l){level=p.serverLevel();loadout=l;}
        int sprint,charge,kills;
        long dodge,lethal,frequency,feedback,knockout,instinct,rapid,focus,traceAt,sentryUntil,sentryNext;
        long pulseAt;
        float shield;
        Vec3 sentry;
        boolean firstHit;
        long shieldId,sentryId,surgeId;
        final List<Trace> traces=new ArrayList<>();
        void retire(ServerPlayer p){
            end(p,shieldId);end(p,sentryId);end(p,surgeId);
            for(var trace:traces)end(p,trace.id);
        }
        final List<TempestWave> waves=new ArrayList<>();
        final List<Aftershock> shocks=new ArrayList<>();
    }
    /** 80C32EDB W1 starts at .066s. 80C385FE +0x6C/70 = 30 source units/s.
     * The cast owns an immutable sweep. Only the advancing front can hit new targets. */
    private static final class TempestWave {
        final Vec3 origin, direction;
        final double length;
        final Set<UUID> struck=new HashSet<>();
        int ticks;
        double front;
        TempestWave(Vec3 from,Vec3 end){
            origin=from;
            direction=end.subtract(from).normalize();
            length=end.distanceTo(from);
        }
        boolean advance(ServerPlayer p){
            double elapsed=++ticks/20.0-.066;
            if(elapsed<=0)return false;
            double next=Math.min(length,NativeSkillMetric.blocks(elapsed*30));
            Vec3 start=origin.add(direction.scale(front)),end=origin.add(direction.scale(next));
            // Preserve the original MC corridor. Clip the advancing segment again
            // so a solid block placed during the cast cannot be hit through.
            var obstruction=p.level().clip(new net.minecraft.world.level.ClipContext(
                start.add(0,.4,0),end.add(0,.4,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,p));
            boolean blocked=obstruction.getType()==HitResult.Type.BLOCK;
            if(blocked)next=Math.min(next,obstruction.getLocation().subtract(origin).dot(direction));
            double reach=next==length&&!blocked?length+1:next;
            for(var t:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(2))){
                if(struck.contains(t.getUUID())||!MeleeCombat.enemy(p,t))continue;
                var delta=t.position().subtract(origin);
                double along=delta.dot(direction);
                if(along<front||along>reach||delta.subtract(direction.scale(along)).lengthSqr()>3)continue;
                if(!MeleeCombat.visible(p,start.add(0,1,0),t.getBoundingBox().getCenter()))continue;
                struck.add(t.getUUID());
                SourcePerkBridge.abilityJolt(p,t);
                ArmorEffects.hurt(p,t,ArmorStat.MELEE,16,p.damageSources().playerAttack(p));
                t.push(0,.5,0);t.hurtMarked=true;
            }
            front=next;
            return blocked||front>=length;
        }
    }
    private record Aftershock(long at,Vec3 position){}
    private static final Map<ServerPlayer,State> STATES=new IdentityHashMap<>();
    private static final class Companion {
        ServerPlayer caster;
        final net.minecraft.server.level.ServerLevel level;
        long until,next,id;
        Companion(ServerPlayer caster){this.caster=caster;level=caster.serverLevel();}
    }
    private static final Map<ServerPlayer,Companion> SOULS=new IdentityHashMap<>();
    static GuardianLoadout active(ServerPlayer p){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return l.element()==GuardianElement.ARC&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())
            &&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&p.isAlive()&&!p.isRemoved()
            &&!p.isSpectator()&&!p.hasDisconnected()&&GuardianPlayerInstances.canPublish(p)?l:null;
    }
    static boolean has(ServerPlayer p,long id){
        var l=active(p);return l!=null&&(l.aspects().contains(id)||l.fragments().contains(id));
    }
    private static State state(ServerPlayer p){
        var l=active(p);var s=STATES.get(p);
        if(s!=null&&(p.serverLevel()!=s.level||!s.loadout.equals(l))){STATES.remove(p);s.retire(p);s=null;}
        if(s==null&&l!=null&&(!l.fragments().isEmpty()||l.aspects().getFirst()!=0||l.aspects().getLast()!=0)){
            s=new State(p,l);STATES.put(p,s);
        }
        return s;
    }
    static void clear(ServerPlayer p){
        var s=STATES.remove(p);
        if(s!=null)s.retire(p);
        SOULS.entrySet().removeIf(entry->{
            if(entry.getKey()!=p&&entry.getValue().caster!=p)return false;
            end(entry.getKey(),entry.getValue().id);return true;
        });
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){STATES.clear();SOULS.clear();}
    private static long now(ServerPlayer p){return p.level().getGameTime();}
    private static void amplify(ServerPlayer p){
        p.setData(ModAttachmentTypes.AMPLIFIED.get(),Math.max(300,p.getData(ModAttachmentTypes.AMPLIFIED.get())));
        GuardianAbilities.sync(p);
    }
    private static void bolt(ServerPlayer p,int n){BRIDGE.boltCharge(p,n);}
    public static int boltGain(ServerPlayer p,int n){return BRIDGE.amplified(p)&&has(p,FREQUENCY)?n+1:n;}
    public static void applyStats(Player p,List<Integer> totals){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(l.element()==GuardianElement.ARC&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())){
            int loss=l.fragments().contains(FOCUS)?10:0;
            totals.set(ArmorStat.CLASS.ordinal(),applyStat(p,l,ArmorStat.CLASS,totals.get(ArmorStat.CLASS.ordinal()),loss));
            totals.set(ArmorStat.WEAPONS.ordinal(),applyStat(p,l,ArmorStat.WEAPONS,totals.get(ArmorStat.WEAPONS.ordinal()),loss));
            totals.set(ArmorStat.HEALTH.ordinal(),applyStat(p,l,ArmorStat.HEALTH,totals.get(ArmorStat.HEALTH.ordinal()),loss));
            totals.set(ArmorStat.MELEE.ordinal(),applyStat(p,l,ArmorStat.MELEE,totals.get(ArmorStat.MELEE.ordinal()),loss));
            totals.set(ArmorStat.GRENADE.ordinal(),applyStat(p,l,ArmorStat.GRENADE,totals.get(ArmorStat.GRENADE.ordinal()),loss));
            totals.set(ArmorStat.SUPER.ordinal(),applyStat(p,l,ArmorStat.SUPER,totals.get(ArmorStat.SUPER.ordinal()),loss));
        }
    }
    public static int applyStat(Player p,GuardianLoadout l,ArmorStat stat,int value){
        int loss=(stat==ArmorStat.HEALTH||stat==ArmorStat.WEAPONS||stat==ArmorStat.CLASS)&&l.fragments().contains(FOCUS)?10:0;
        return applyStat(p,l,stat,value,loss);
    }
    private static int applyStat(Player p,GuardianLoadout l,ArmorStat stat,int value,int loss){
        var f=l.fragments();
        int delta=switch(stat){
            case CLASS -> (f.contains(VOLTS)?10:0)-loss;
            case WEAPONS -> -loss;
            case HEALTH -> (f.contains(FEEDBACK)?10:0)+(p.isSprinting()&&f.contains(HASTE)?30:0)-loss;
            case MELEE -> (f.contains(RESISTANCE)?10:0)-(f.contains(DISCHARGE)?10:0);
            case GRENADE -> f.contains(SHOCK)?-10:0;
            case SUPER -> f.contains(BRILLIANCE)?10:0;
        };
        return Math.clamp(value+delta,0,200);
    }
    public static int weaponBonus(ServerPlayer p,boolean reload){
        var s=STATES.get(p);if(s==null||!s.loadout.equals(active(p)))return 0;
        boolean amp=BRIDGE.amplified(p);
        return (amp&&reload&&s.loadout.aspects().contains(FLOW)?40:0)+(s.frequency>now(p)?(amp?40:20):0);
    }
    public static void pickedAmmo(ServerPlayer p){
        if(!has(p,MOMENTUM)||!GuardianSlideEvents.isSliding(p))return;
        var gun=p.getMainHandItem();
        if(gun.getItem() instanceof GunItem)SharedPerkEffects.refill(gun,Integer.MAX_VALUE,GunDataAccess.magazineSize(gun));
        bolt(p,1);
    }
    static void dodged(ServerPlayer p){
        var s=state(p);if(s==null)return;
        if(has(p,CURRENT))s.lethal=now(p)+200;
        if(has(p,FLOW))s.dodge=now(p)+12;
    }
    static double reach(ServerPlayer p,double base){
        var s=state(p);return s!=null&&(s.lethal>now(p)||s.knockout>now(p))?base+1.5:base;
    }
    public static void classCast(ServerPlayer p){
        if(has(p,KEEP))for(var ally:allies(p,10))bolt(ally,3);
    }
    private static List<ServerPlayer> allies(ServerPlayer p,double radius){
        var list=p.level().getEntitiesOfClass(ServerPlayer.class,p.getBoundingBox().inflate(radius),
            t->t!=p&&t.isAlive()&&!t.isSpectator()&&p.isAlliedTo(t)&&p.distanceToSqr(t)<=radius*radius);
        list.add(p);return list;
    }
    static void soul(ServerPlayer caster,ServerPlayer recipient){
        if(!has(caster,SOUL))return;
        var s=SOULS.get(recipient);
        if(s!=null&&s.caster!=caster&&s.level==caster.serverLevel()&&s.level==s.caster.serverLevel()
                &&now(caster)<s.until&&has(s.caster,SOUL)){
            s.caster=caster;
            s.until=now(caster)+260;
            return;
        }
        if(s==null||s.caster!=caster||s.level!=caster.serverLevel()){
            if(s!=null)end(recipient,s.id);
            s=new Companion(caster);SOULS.put(recipient,s);
            s.id=show(recipient,Kind.SOUL,recipient.position(),null);
        }
        s.until=now(caster)+260;
    }
    private static boolean critical(LivingEntity e){return e.getHealth()<=e.getMaxHealth()*.3f;}
    static List<LivingEntity> enemies(ServerPlayer p,Vec3 at,double radius){
        double diameter=2d*radius;
        return p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(at,diameter,diameter,diameter),
            t->MeleeCombat.enemy(p,t)&&t.distanceToSqr(at)<=radius*radius&&MeleeCombat.visible(p,at,t.getBoundingBox().getCenter()));
    }
    private static void blind(ServerPlayer p,Vec3 at){for(var t:enemies(p,at,5))MeleeCombat.blind(t,ArcAbilityRules.BLIND_TICKS);}
    private static void burst(ServerPlayer p,Vec3 at,double radius,float amount,boolean jolt){
        for(var t:enemies(p,at,radius)){
            if(jolt)SourcePerkBridge.abilityJolt(p,t);
            ArmorEffects.hurt(p,t,ArmorStat.CLASS,amount,p.damageSources().indirectMagic(p,p));
        }
    }
    private static void trace(ServerPlayer p,State s,Vec3 position){
        if(s.traceAt>now(p))return;
        s.traceAt=now(p)+10;s.traces.add(new Trace(show(p,Kind.TRACE,position,null),position));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void kill(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
        var s=state(p);if(s==null)return;
        var t=e.getEntity();if(t==p||t.isAlliedTo(p))return;var src=e.getSource();long tick=now(p);
        boolean jolted=SourcePerkBridge.jolted(t),blind=t.getData(ModAttachmentTypes.ARC_BLIND.get())>0;
        boolean ability=src instanceof ArmorEffects.AbilityDamageSource d&&d.powered
            &&(SkillElementCombat.sourceElement(src)==null||SkillElementCombat.sourceElement(src)==GuardianElement.ARC);
        boolean arcGun=false,kinetic=false;
        if(src instanceof ShotContext.GunDamageSource gun){
            arcGun=gun.element()==WeaponElement.ARC;kinetic=gun.element()==WeaponElement.KINETIC;
            if((arcGun&&has(p,BEACONS)&&BRIDGE.amplified(p)&&GunDataAccess.ammoType(gun.shot().weaponSnapshot())!=AmmoType.PRIMARY)
                ||(blind&&gun.precision()&&has(p,BRILLIANCE)))blind(p,t.getBoundingBox().getCenter());
        }
        if(has(p,SENTRY)&&(arcGun||kinetic||ability))s.charge=Math.min(6,s.charge+1);
        if(jolted&&has(p,FLOW))amplify(p);
        if(jolted&&has(p,TEMPEST))bolt(p,1);
        if(src instanceof ArmorEffects.AbilityDamageSource d&&d.stat==ArmorStat.MELEE&&has(p,KNOCKOUT)){
            amplify(p);SourceHealing.heal(p,p,t.getMaxHealth()>40?10:6);
        }
        if(VoidFinisher.isStrike(src)&&has(p,VOLTS)){amplify(p);bolt(p,1);}
        if(has(p,MIND)&&(ability||jolted||blind)||has(p,IONS)&&(jolted||SourcePerkBridge.boltMarked(t))
            ||has(p,DISCHARGE)&&arcGun&&p.getRandom().nextFloat()<.25f)trace(p,s,t.position());
        if(has(p,AMPLITUDE)&&BRIDGE.amplified(p)){
            if(tick>=s.rapid)s.kills=0;
            s.rapid=tick+100;
            if(++s.kills>=2){s.kills=0;OrbEvents.spawn(p,t.position(),false);}
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void incoming(LivingIncomingDamageEvent e){
        if(e.isCanceled())return;
        var src=e.getSource();
        if(src.getEntity() instanceof ServerPlayer p&&src instanceof ArmorEffects.AbilityDamageSource d&&d.stat==ArmorStat.MELEE){
            var s=state(p);
            if(s!=null)e.setAmount(e.getAmount()*(s.knockout>now(p)?1.4f:1)*(s.feedback>now(p)?1.5f:1));
        }
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var s=state(p);if(s==null)return;
        var from=src.getSourcePosition();
        if(s.shield>0&&from!=null&&p.getLookAngle().dot(from.subtract(p.position()))>0){
            float blocked=Math.min(s.shield,e.getAmount());s.shield-=blocked;
            if(s.shield<=0){
                NetworkHandler.sendToTrackingEntityAndSelf(event(p,s.shieldId,Kind.SHIELD_BROKEN,p.position(),null),p);
                s.shieldId=0;p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),AbilityRules.COOLDOWN);GuardianAbilities.sync(p);}
            bolt(p,1);
            if(blocked>=e.getAmount()){e.setCanceled(true);return;}
            e.setAmount(e.getAmount()-blocked);
        }
        if(s.dodge>now(p)&&BRIDGE.amplified(p))e.setAmount(e.getAmount()*.6f);
        if(has(p,RESISTANCE)&&enemies(p,p.getBoundingBox().getCenter(),8).size()>=3)e.setAmount(e.getAmount()*.75f);
    }
    public static void brokeShield(ServerPlayer p){
        if(has(p,KNOCKOUT))state(p).knockout=now(p)+120;
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0)return;
        var t=e.getEntity();var src=e.getSource();
        if(t instanceof ServerPlayer hurt){
            var s=state(hurt);
            if(s!=null){
                if(has(hurt,FEEDBACK)&&src.getDirectEntity() instanceof LivingEntity&&src.getDirectEntity()==src.getEntity()
                        &&(src.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK)
                        ||src.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)))s.feedback=now(hurt)+100;
                if(has(hurt,INSTINCT)&&critical(hurt)&&s.instinct<=now(hurt)){
                    s.instinct=now(hurt)+200;burst(hurt,hurt.getBoundingBox().getCenter(),5,6,true);
                }
            }
        }
        if(!(src.getEntity() instanceof ServerPlayer p)||p==t)return;
        var s=state(p);if(s==null)return;
        if(has(p,KNOCKOUT)&&critical(t))s.knockout=now(p)+120;
        if(!(src instanceof ArmorEffects.AbilityDamageSource d))return;
        if(d.stat==ArmorStat.GRENADE&&has(p,SHOCK))SourcePerkBridge.abilityJolt(p,t);
        if(d.stat!=ArmorStat.MELEE)return;
        if(has(p,FREQUENCY))s.frequency=now(p)+100;
        if(has(p,CURRENT)){
            if(SourcePerkBridge.jolted(t)){
                MeleeCombat.blind(t,60);
                show(p,Kind.BLIND,t.getBoundingBox().getCenter(),t);
            }
            if(s.lethal>now(p)){
                s.lethal=0;SourcePerkBridge.abilityJolt(p,t);
                show(p,Kind.JOLT,t.getBoundingBox().getCenter(),t);
                s.shocks.add(new Aftershock(now(p)+10,t.getBoundingBox().getCenter()));
            }
        }
    }
    // Input precedence runs on the server before the ordinary slot consumes energy.
    static boolean request(ServerPlayer p,int slot){
        if(slot!=1&&slot!=2&&slot!=4)return false;
        var s=state(p);if(s==null)return false;
        if(slot==1){
            if(!has(p,SENTRY)||s.charge<6)return false;
            if(!VoidGrenadeCharge.free(p))return true;
            var position=p.getEyePosition().add(p.getLookAngle().scale(1.5));
            if(!MeleeCombat.visible(p,p.getEyePosition(),position))return true;
            end(p,s.sentryId);
            s.sentry=position;
            s.sentryId=show(p,Kind.SENTRY,position,null);
            s.charge=0;s.sentryNext=now(p);s.sentryUntil=now(p)+200;s.firstHit=true;
            return true;
        }
        if(!GuardianSlideEvents.isSliding(p)||!has(p,TEMPEST)&&!has(p,SURGE))return false;
        if(!NativeMeleeAnimations.eligible(p)||p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0
            ||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0
            ||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return true;
        boolean surge=has(p,SURGE);
        var dir=Vec3.directionFromRotation(0,p.getYRot());var origin=p.position();var end=origin;
        for(int i=1;i<=(surge?12:20);i++){
            var next=origin.add(dir.scale(i*.5));
            if(!p.level().noCollision(p,p.getBoundingBox().move(next.subtract(origin)).expandTowards(0,1.2,0)))break;
            end=next;
        }
        if(end.equals(origin))return true;
        GuardianSlideEvents.cancelForAbility(p);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.MELEE_COOLDOWN);
        SourcePerkBridge.abilityUsed(p,"melee");
        show(p,surge?Kind.SURGE:Kind.TEMPEST,origin,null);
        if(surge){
            p.teleportTo(p.serverLevel(),end.x,end.y,end.z,p.getYRot(),p.getXRot());amplify(p);bolt(p,1);
        }
        var center=surge?end.add(0,1,0):origin.add(0,1,0);
        // 32ED3/32EDB are release owners, independent of the number of victims.
        if(surge){
            var active=state(p);
            end(p,active.surgeId);
            active.surgeId=show(p,Kind.SURGE_RELEASE,end,null);
        }else show(p,Kind.TEMPEST_RELEASE,end,null);
        if(!surge)state(p).waves.add(new TempestWave(origin,end));
        else for(var t:enemies(p,center,5)){
            SourcePerkBridge.abilityJolt(p,t);
            float absorption=t.getAbsorptionAmount();
            if(ArmorEffects.hurt(p,t,ArmorStat.MELEE,16,p.damageSources().playerAttack(p))){
                var kind=absorption>t.getAbsorptionAmount()?Kind.SURGE_ABSORBED:Kind.SURGE_HIT;
                NetworkHandler.sendToTrackingEntityAndSelf(event(p,state(p).surgeId,kind,t.getBoundingBox().getCenter(),t),p);
            }
        }
        ArcAbilities.sync(p);return true;
    }
    static boolean ascend(ServerPlayer p){
        if(p.onGround()||!has(p,ASCENSION))return false;
        if(!VoidGrenadeCharge.free(p)||p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0||p.isInWaterOrBubble())return true;
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),ArcClassAbilities.choice(p,"class")==1?440:360);
        ArmorEffects.classCast(p);GuardianMobility.cancel(p);
        show(p,Kind.ASCEND,p.position(),null);
        var v=p.getDeltaMovement();p.setDeltaMovement(v.x,.85,v.z);p.hurtMarked=true;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
        for(var ally:allies(p,8))amplify(ally);
        burst(p,p.getBoundingBox().getCenter(),6,10,true);GuardianAbilities.sync(p);return true;
    }
    static void pulse(ServerPlayer p,Vec3 at){
        if(has(p,TOUCH)){var s=state(p);if(now(p)>=s.pulseAt){s.pulseAt=now(p)+24;trace(p,s,at);}}
    }
    static void flashBounce(ServerPlayer p,Vec3 at){blind(p,at);}
    private static LivingEntity closest(ServerPlayer p,Vec3 at,double range,boolean forward){
        LivingEntity best=null;double d=Double.MAX_VALUE;
        for(var t:enemies(p,at,range)){
            if(forward&&t.position().subtract(p.position()).dot(p.getLookAngle())<0)continue;
            if(t.distanceToSqr(at)<d){d=t.distanceToSqr(at);best=t;}
        }
        return best;
    }
    static Vec3 stormStep(ServerPlayer p,Vec3 at){
        var t=closest(p,at,10,false);
        if(t==null)return at;
        var diff=t.position().subtract(at);
        return at.add(diff.scale(Math.min(1,.18/Math.max(.01,diff.length()))));
    }
    private static boolean zap(ServerPlayer p,LivingEntity t,float amount){
        // Scale with grenade stats, but do not classify the companion as a thrown grenade.
        return ArmorEffects.hurt(p,t,ArmorStat.CLASS,amount*ArmorStatRules.damage(ArmorStat.GRENADE,ArmorEffects.value(p,ArmorStat.GRENADE)),
            p.damageSources().indirectMagic(p,p));
    }
    private static void companions(ServerPlayer p,long time){
        var c=SOULS.get(p);if(c==null)return;
        if(time>=c.until||c.level!=p.serverLevel()||c.level!=c.caster.serverLevel()||!has(c.caster,SOUL)||!p.isAlive()){
            SOULS.remove(p);end(p,c.id);return;
        }
        if(time<c.next)return;
        c.next=time+(BRIDGE.amplified(p)?7:14);
        var t=closest(p,p.getEyePosition(),16,true);
        if(t!=null){
            var hit=t.getBoundingBox().getCenter();
            if(zap(p,t,4))show(p,BRIDGE.amplified(p)?Kind.SOUL_AMPLIFIED:Kind.SOUL_SHOT,hit,t);
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!GuardianPlayerInstances.canPublish(p))return;
        long time=now(p);companions(p,time);
        if(p.tickCount%40==0&&BarricadeEntity.keepCover(p))bolt(p,1);
        var s=state(p);if(s==null)return;
        if(s.surgeId!=0&&!BRIDGE.amplified(p)){end(p,s.surgeId);s.surgeId=0;}
        for(int i=s.waves.size()-1;i>=0;i--)if(s.waves.get(i).advance(p))s.waves.remove(i);
        s.sprint=p.isSprinting()?s.sprint+1:0;
        if(s.sprint>=20&&has(p,FOCUS))s.focus=time+30;
        if(has(p,JUGGERNAUT)&&s.sprint>=20&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0){
            if(s.shield<=0){
                s.shield=BRIDGE.amplified(p)?20:10;
                s.shieldId=show(p,Kind.SHIELD,p.position(),null);
            }
        }else if(s.shieldId!=0){end(p,s.shieldId);s.shieldId=0;s.shield=0;}
        if(p.tickCount%10==0){
            int recovery=(s.focus>time?5:0)+(has(p,FLOW)&&BRIDGE.amplified(p)?10:0)
                +(has(p,SOUL)&&allies(p,12).size()>1?5:0);
            if(recovery>0)VoidPassives.classEnergy(p,recovery);
            if(has(p,RECHARGE)&&critical(p)){VoidPassives.grenadeEnergy(p,10);NativeMeleeGameplay.refundTicks(p,10);}
        }
        for(int i=s.traces.size()-1;i>=0;i--){
            var trace=s.traces.get(i);var pos=trace.position;var delta=p.position().subtract(pos);
            if(delta.lengthSqr()>1){
                if(delta.lengthSqr()>96*96){s.traces.remove(i);end(p,trace.id);}
                else trace.position=pos.add(delta.normalize().scale(TRACE_SPEED));
                continue;
            }
            s.traces.remove(i);end(p,trace.id);
            VoidPassives.grenadeEnergy(p,100);NativeMeleeGameplay.refundTicks(p,100);VoidPassives.classEnergy(p,100);
            com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalPickup(p,com.atlanticpho.destiny2mod.component.WeaponElement.ARC);
            if(has(p,MIND))amplify(p);
            if(has(p,DISCHARGE))bolt(p,1);
        }
        for(int i=s.shocks.size()-1;i>=0;i--){
            var shock=s.shocks.get(i);if(time<shock.at())continue;
            s.shocks.remove(i);show(p,Kind.SHOCK,shock.position(),null);burst(p,shock.position(),3,8,false);
        }
        if(s.sentry==null)return;
        if(time>=s.sentryUntil){end(p,s.sentryId);s.sentryId=0;s.sentry=null;return;}
        if(time<s.sentryNext)return;
        s.sentryNext=time+20;
        var first=closest(p,s.sentry,16,false);if(first==null)return;
        var at=first.getBoundingBox().getCenter();
        if(zap(p,first,6)){
            bolt(p,1);if(s.firstHit){s.firstHit=false;blind(p,at);}
            int links=0;
            for(var other:enemies(p,at,5))if(other!=first&&zap(p,other,4)){bolt(p,1);if(++links>=2)break;}
        }
    }
    private ArcPassives(){}
}
