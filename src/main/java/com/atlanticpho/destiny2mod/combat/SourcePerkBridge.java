package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Shared combat consumers. Source numbers: status-source/{Arc,Solar,Void}.csv.
 * Weapon-owned status damage uses the user rarity conversion; health effects
 * and generic subclass damage use maxHealth/200. These are explicit MC units,
 * not a decoded Destiny target-response formula. No unknown bolt AoE is invented. */
@EventBusSubscriber(modid="destiny2mod")
public final class SourcePerkBridge implements SourceExpandedPerks.Runtime {
    private static final Map<LivingEntity, Status> STATUSES=new WeakHashMap<>();
    private static final Map<ServerPlayer, Buff> BUFFS=new WeakHashMap<>();
    private static boolean emitting;
    private static final class Status {
        ShotContext jolt, scorch;
        java.lang.ref.WeakReference<ServerPlayer> joltOwner,scorchOwner;
        long joltUntil, joltNext, lastDamageTick=-1, suppressionUntil;
        float joltDamage, lastDamage;
        int stacks, burnTicks;
        double nextBurn, decayStarts, decaySample;
        long scorchImmune;
        final Map<ServerPlayer,EnumMap<ArmorStat,AbilitySuppression>> abilitySuppression=new WeakHashMap<>();
    }
    private record AbilitySuppression(net.minecraft.server.level.ServerLevel level,GuardianClass guardianClass,GuardianElement element,long until){}
    private record AbilityShield(float amount,long until,net.minecraft.server.level.ServerLevel level,
        GuardianClass guardianClass,GuardianElement element) {
        AbilityShield remaining(float value){return new AbilityShield(value,until,level,guardianClass,element);}
    }
    private static final class Buff {
        float overshield;
        final EnumMap<ArmorStat,AbilityShield> abilityShields=new EnumMap<>(ArmorStat.class);
        long shieldUntil, cureReady, cureUntil, boosterUntil, arcKillUntil,pvpUntil;
        float cureRemaining;
        java.lang.ref.WeakReference<ServerPlayer> cureOwner;
        int sprintTicks, bolt, boltHits, arcKills;
        String boltWeapon="";
        long boltHitUntil, boltCountTick=Long.MIN_VALUE;
        LivingEntity boltTarget;
        long boltAt;
        boolean regenerate;
        boolean boltPending;
        double boltEnergyRemainder;
    }
    /** Generic elemental damage is neither an ability nor a weapon-perk proc. */
    public static boolean arcDamage(DamageSource source){
        return source.is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT)
            || source instanceof GenericArcDamageSource
            || source instanceof ShotContext.GunDamageSource gun&&gun.element()==WeaponElement.ARC
            || SkillElementCombat.sourceElement(source)==GuardianElement.ARC;
    }
    private static final class GenericArcDamageSource extends DamageSource {
        GenericArcDamageSource(DamageSource source){super(source.typeHolder(),source.getDirectEntity(),source.getEntity(),source.getSourcePosition());}
    }
    /** A burn retains every weapon-source consumer, but only its final health
     * damage is nonlethal. Ignition uses an ordinary GunDamageSource. */
    public static final class ScorchDamageSource extends ShotContext.GunDamageSource {
        public ScorchDamageSource(DamageSource source,ShotContext shot){super(source,shot,false);}
    }
    /** Published PvP tick points, not a recovered engine formula. Interpolation
     * between points is an explicit MC adapter; unreported stacks 81..99 keep
     * the last observed endpoint. These are final tick points, so neither the
     * PvE non-boss multiplier nor its >=60 modifier is applied again. */
    public static float scorchPvpTick(int stacks) {
        if(stacks<=0)return 0;
        if(stacks<=30)return 3f+(5f-3f)*(stacks-1)/29;
        if(stacks<=50)return 5f+(6.5f-5f)*(stacks-30)/20;
        if(stacks<=60)return 6.5f+(7.21f-6.5f)*(stacks-50)/10;
        if(stacks<=80)return 7.21f+(8.64f-7.21f)*(stacks-60)/20;
        return 8.64f;
    }
    private static Status state(LivingEntity target){return STATUSES.computeIfAbsent(target,k->new Status());}
    private static Buff buff(ServerPlayer p){return BUFFS.computeIfAbsent(p,k->new Buff());}
    private static long now(LivingEntity e){return e.level().getGameTime();}
    @SubscribeEvent public static void start(net.neoforged.neoforge.event.server.ServerAboutToStartEvent e){SourceExpandedPerks.installRuntime(new SourcePerkBridge());}
    @Override public float shieldFraction(LivingEntity target) {
        if(target instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity fallen)return fallen.shield()/40f;
        if(target instanceof com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity drone)return drone.shieldFraction();
        if(target instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenUnitEntity unit)return unit.shieldFraction();
        if(target instanceof ServerPlayer p)return p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())/GuardianMovementEvents.MAX_SHIELD;
        return 0;
    }
    @Override public boolean scorched(LivingEntity target){return isScorched(target);}
    static boolean isScorched(LivingEntity target){var s=STATUSES.get(target);return s!=null&&s.stacks>0||SkillElementCombat.scorched(target);}
    public static int weaponScorch(LivingEntity target){
        var s=STATUSES.get(target);
        var p=s==null||s.scorchOwner==null?null:s.scorchOwner.get();
        return p!=null&&p.level()==target.level()&&!p.isRemoved()?s.stacks:0;
    }
    /** Named ability ignition consumes the status without fabricating a weapon shot. */
    public static int consumeScorchForAbility(LivingEntity target){var s=STATUSES.get(target);if(s==null)return 0;int stacks=s.stacks;s.stacks=0;s.scorch=null;return stacks;}
    @Override public boolean overshielded(LivingEntity target){return target.getAbsorptionAmount()>0||target instanceof ServerPlayer p&&overshieldAmount(p)>0;}
    @Override public boolean triggerHeld(ServerPlayer p){return WeaponTriggerState.held(p);}
    private static boolean activeSuppression(LivingEntity target,Status status){
        long now=now(target);
        status.abilitySuppression.entrySet().removeIf(entry->{
            var owner=entry.getKey();var connection=owner.server.getPlayerList().getPlayer(owner.getUUID());
            entry.getValue().values().removeIf(source->{
                var loadout=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
                return source.until()<=now||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected()||connection!=null&&connection!=owner
                    ||owner.serverLevel()!=source.level()||target.level()!=source.level()
                    ||owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=source.guardianClass()
                    ||loadout.guardianClass()!=source.guardianClass()||loadout.element()!=source.element();
            });
            return entry.getValue().isEmpty();
        });
        return status.suppressionUntil>now||!status.abilitySuppression.isEmpty();
    }
    public static boolean suppressed(LivingEntity target){var s=STATUSES.get(target);return s!=null&&activeSuppression(target,s);}
    @Override public boolean voidDebuffed(LivingEntity target) {return hasVoidDebuff(target);}
    public static boolean hasVoidDebuff(LivingEntity target) {
        var s=STATUSES.get(target);
        return s!=null&&activeSuppression(target,s)||target.hasEffect(MobEffects.WEAKNESS)||SkillElementCombat.volatileMarked(target)
            ||SkillElementCombat.abilityWeakened(target)||VoidHunterAbilities.weakened(target)
            ||NativeSuperGameplay.weakened(target)||SourceDivinityCombat.active(target);
    }
    @Override public int debuffCount(LivingEntity target) {
        var s=STATUSES.get(target);long now=now(target);int count=0;
        if(s!=null){if(s.joltUntil>now)count++;if(activeSuppression(target,s))count++;}
        if(target.getData(ModAttachmentTypes.ARC_BLIND.get())>0)count++;
        if(target.hasEffect(MobEffects.WEAKNESS)||SourceDivinityCombat.active(target)
                ||SkillElementCombat.abilityWeakened(target)||VoidHunterAbilities.weakened(target)
                ||NativeSuperGameplay.weakened(target))count++;
        if(StasisCrystalCombat.frozen(target)||target.isFullyFrozen())count++;
        if(StasisStatusEffects.slowed(target))count++;
        // Aggregate Charge counts distinct verbs across ability and weapon sources.
        if(scorched(target))count++;
        if(SkillElementCombat.volatileMarked(target))count++;
        if(com.atlanticpho.destiny2mod.perk.RollWorld.severed(target))count++;
        return count;
    }
    @Override public boolean amplified(ServerPlayer p){return p.getData(ModAttachmentTypes.AMPLIFIED.get())>0;}
    @Override public boolean speedBooster(ServerPlayer p){return hasSpeedBooster(p);}
    private static boolean hasSpeedBooster(ServerPlayer p){var b=BUFFS.get(p);return b!=null&&b.boosterUntil>now(p);}
    @Override public void jolt(ServerPlayer p,ShotContext shot,LivingEntity target) {
        applyJolt(p,target,ExoticWeaponEffects.asSecondary(shot));
    }
    public static void meleeJolt(ServerPlayer p,LivingEntity target){abilityJolt(p,target);}
    public static boolean jolted(LivingEntity t){var s=STATUSES.get(t);return s!=null&&s.joltUntil>now(t);}
    public static boolean boltMarked(LivingEntity t){
        for(var b:BUFFS.values())if(b.boltTarget==t)return true;
        return false;
    }
    public static void abilityJolt(ServerPlayer p,LivingEntity target){applyJolt(p,target,null);}
    private static void applyJolt(ServerPlayer p,LivingEntity target,ShotContext weapon){
        if(!MeleeCombat.enemy(p,target))return;
        com.atlanticpho.destiny2mod.enemy.fallen.FallenChampion.disrupt(p,target,weapon);
        var s=state(target);long now=now(target);boolean first=s.joltUntil<=now;
        s.jolt=weapon;s.joltOwner=new java.lang.ref.WeakReference<>(p);s.joltUntil=now+(target instanceof Player?100:200);
        SourceExpandedPerks.elementalDebuff(p);
        if(first){
            // Abilities mark after the triggering hit. Only later damage can discharge a fresh mark.
            s.joltDamage=weapon!=null&&s.lastDamageTick==now?s.lastDamage:0;
            s.joltNext=now;
        }
        dischargeJolt(target,s);
    }
    private static float joltUnits(ShotContext weapon,ServerPlayer owner,float units){
        return weapon==null?units*owner.getMaxHealth()/200f:PerkBallistics.units(weapon.weaponSnapshot(),units);
    }
    private static void dischargeJolt(LivingEntity target,Status s) {
        long now=now(target);var shot=s.jolt;
        if(now>=s.joltUntil||now<s.joltNext)return;
        var p=s.joltOwner==null?null:s.joltOwner.get();
        if(p==null||p.level()!=target.level()||s.joltDamage<joltUnits(shot,p,target instanceof Player?45:115))return;
        s.joltDamage=0;s.joltNext=now+16;boolean previous=emitting;emitting=true;
        try {
            boolean guardianChain=false;
            var others=target.level().getEntitiesOfClass(LivingEntity.class,target.getBoundingBox().inflate(12),t->t!=target&&MeleeCombat.enemy(p,t));
            for(var other:others)if(other.distanceToSqr(target)<=144&&MeleeCombat.visible(p,target.getBoundingBox().getCenter(),other.getBoundingBox().getCenter())) {
                guardianChain|=other instanceof Player;
                other.invulnerableTime=0;other.hurt(new GenericArcDamageSource(p.damageSources().indirectMagic(p,p)),joltUnits(shot,p,other instanceof Player?51:119));
            }
            if(!(target instanceof Player)||guardianChain){target.invulnerableTime=0;target.hurt(new GenericArcDamageSource(p.damageSources().indirectMagic(p,p)),joltUnits(shot,p,target instanceof Player?51:119));}
        } finally {emitting=previous;}
    }
    @Override public void scorch(ServerPlayer p,ShotContext shot,LivingEntity target,int stacks) {
        applyScorch(p,shot,target,stacks);
    }
    public static void applyScorch(ServerPlayer p,ShotContext shot,LivingEntity target,int stacks) {
        if(stacks<=0||!MeleeCombat.enemy(p,target))return;
        var s=state(target);double time=now(target)/20d;
        if(s.scorchImmune>now(target))return;
        if(s.stacks<=0){s.scorch=ExoticWeaponEffects.asSecondary(shot);s.scorchOwner=new java.lang.ref.WeakReference<>(p);s.nextBurn=time+.5;s.burnTicks=0;}
        s.stacks=Math.min(100,s.stacks+com.atlanticpho.destiny2mod.ability.SolarPassives.scorchStacks(p,stacks));s.decayStarts=time+(target instanceof Player?SourceExpandedPerks.SCORCH_PVP_DECAY_DELAY:SourceExpandedPerks.SCORCH_PVE_DECAY_DELAY)/20d;s.decaySample=s.decayStarts;
        com.atlanticpho.destiny2mod.ability.SolarPassives.scorched(p);
        SourceExpandedPerks.elementalDebuff(p);
        int skill=SkillElementCombat.scorchTotal(target);
        if(skill>0&&s.stacks+skill>=100){
            s.scorchImmune=now(target)+32;
            SkillElementCombat.ignite(p,target,com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS);
            return;
        }
        if(s.stacks>=100){s.stacks=0;s.scorchImmune=now(target)+32;var origin=s.scorch;s.scorch=null;
            var owner=s.scorchOwner==null?null:s.scorchOwner.get();
            if(owner!=null&&owner.level()==target.level()){
                var center=target.getBoundingBox().getCenter();
                int radius=SolarPassives.weaponIgnitionRadius(owner);
                SolarPassives.withIgnition(owner,center,radius,()->PerkBallistics.splash(owner,origin,center,
                    radius,PerkBallistics.units(origin.weaponSnapshot(),676),
                    PerkBallistics.units(origin.weaponSnapshot(),120),target,1));
            }
        }
    }
    @Override public void overshield(ServerPlayer p,float sourceHp,int ticks) {
        if(!Float.isFinite(sourceHp)||sourceHp<=0||ticks<=0)return;
        var b=buff(p);float owned=abilityShieldAmount(p,b);
        float room=Math.max(0,shieldCap(p)-owned),old=b.shieldUntil>now(p)?b.overshield:0;
        b.overshield=Math.min(room,Math.max(old,Math.min(45,sourceHp)*p.getMaxHealth()/200));b.shieldUntil=now(p)+VoidPassives.buffTicks(p,ticks);
    }
    private static float shieldCap(ServerPlayer p){return 45*p.getMaxHealth()/200;}
    private static float legacyShieldAmount(ServerPlayer p,Buff b){return b.shieldUntil>now(p)?b.overshield:0;}
    private static float abilityShieldAmount(ServerPlayer p,Buff b){
        long tick=now(p);var loadout=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        b.abilityShields.values().removeIf(s->s.until()<=tick||s.amount()<=0||!p.isAlive()||p.isRemoved()||p.hasDisconnected()
            ||p.serverLevel()!=s.level()||p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=s.guardianClass()
            ||loadout.guardianClass()!=s.guardianClass()||loadout.element()!=s.element());
        // Max-health changes also change the real cap. Permanently truncate
        // stored excess now: hiding it with min(cap,total) would let damage or
        // a later health increase reveal shield that should no longer exist.
        // Preserve valid legacy weapon shield first, then stable owned order.
        b.overshield=Math.min(shieldCap(p),legacyShieldAmount(p,b));
        float room=Math.max(0,shieldCap(p)-b.overshield),sum=0;
        for(var iterator=b.abilityShields.entrySet().iterator();iterator.hasNext();){
            var row=iterator.next();var shield=row.getValue();float kept=Math.min(shield.amount(),room);room-=kept;sum+=kept;
            if(kept<=0)iterator.remove();else if(kept<shield.amount())row.setValue(shield.remaining(kept));
        }
        return sum;
    }
    /** Cumulative within this ability channel only. Weapon grants remain in the
     * legacy bucket; the aggregate retains the existing 45 source-HP cap. */
    public static void addAbilityOvershield(ServerPlayer owner,ArmorStat kind,float sourceHp,int ticks){
        if(kind==null||!Set.of(ArmorStat.CLASS,ArmorStat.GRENADE,ArmorStat.SUPER,ArmorStat.MELEE).contains(kind)
            ||!Float.isFinite(sourceHp)||sourceHp<=0||ticks<=0||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected())return;
        var b=buff(owner);float owned=abilityShieldAmount(owner,b),legacy=legacyShieldAmount(owner,b);
        var loadout=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(loadout.guardianClass()!=owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()))return;
        var prior=b.abilityShields.get(kind);float old=prior==null?0:prior.amount();
        float addition=Math.min(sourceHp*owner.getMaxHealth()/200,Math.max(0,shieldCap(owner)-legacy-owned));
        if(old+addition<=0)return;
        long until=now(owner)+VoidPassives.buffTicks(owner,ticks);
        if(prior!=null)until=Math.max(until,prior.until());
        b.abilityShields.put(kind,new AbilityShield(old+addition,until,owner.serverLevel(),loadout.guardianClass(),loadout.element()));
    }
    /** Retires actual remaining owned shield, never subtracts an original grant
     * from a later weapon refresh or restores a pre-cast weapon snapshot. */
    public static void clearAbilityOvershield(ServerPlayer owner,ArmorStat kind){
        var b=BUFFS.get(owner);if(b!=null&&kind!=null)b.abilityShields.remove(kind);
    }
    public static float overshieldAmount(ServerPlayer p){
        var b=BUFFS.get(p);if(b==null)return 0;float owned=abilityShieldAmount(p,b);return legacyShieldAmount(p,b)+owned;
    }
    private static void consumeOvershield(ServerPlayer owner,Buff b,float amount){
        abilityShieldAmount(owner,b);
        // Stable enum order across owned channels, then the legacy weapon pool.
        // Cancellation later can only remove what this damage left in its owner.
        for(var iterator=b.abilityShields.entrySet().iterator();iterator.hasNext()&&amount>0;){
            var row=iterator.next();var shield=row.getValue();float used=Math.min(amount,shield.amount());amount-=used;
            if(used>=shield.amount())iterator.remove();else row.setValue(shield.remaining(shield.amount()-used));
        }
        if(amount>0)b.overshield=Math.max(0,legacyShieldAmount(owner,b)-amount);
    }
    @Override public void regenerate(ServerPlayer p){buff(p).regenerate=true;p.setData(ModAttachmentTypes.SHIELD_RECHARGE_DELAY.get(),0);}
    @Override public void cure(ServerPlayer p,int stacks) {
        cure(p,p,stacks);
    }
    @Override public void cure(ServerPlayer healer,ServerPlayer p,int stacks) {
        var b=buff(p);long now=now(p);if(stacks<=0||now<b.cureReady)return;
        com.atlanticpho.destiny2mod.ability.SolarPassives.aided(healer,p);
        b.cureReady=now+20;b.cureUntil=now+2;
        b.cureOwner=new java.lang.ref.WeakReference<>(healer);
        b.cureRemaining=(b.pvpUntil>now?SourceExpandedPerks.CURE_PVP_HP:SourceExpandedPerks.CURE_PVE_HP)*Math.min(stacks,3)*p.getMaxHealth()/200;
    }
    @Override public int boltCharges(ServerPlayer p){var b=BUFFS.get(p);return b==null?0:b.bolt;}
    @Override public void boltCharge(ServerPlayer p,int stacks) {addBoltCharge(p,stacks);}
    public static void addBoltCharge(ServerPlayer p,int stacks) {
        if(stacks<=0)return;stacks=ArcPassives.boltGain(p,stacks);var b=buff(p);b.bolt=Math.min(10,b.bolt+stacks);
        int cooldown=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        double energy=ArcAbilityRules.MELEE_COOLDOWN*.025*stacks*SourceAbilityEnergy.scalar(p,"melee")+b.boltEnergyRemainder;
        int whole=(int)Math.floor(energy+1e-9);int left=Math.max(0,cooldown-whole);b.boltEnergyRemainder=left==0?0:energy-whole;
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),left);
        SourceExpandedPerks.boltCharge(p,false);GuardianAbilities.sync(p);
    }
    public static void grenadeUsed(ServerPlayer p,WeaponElement element,boolean healing){
        SourceExpandedPerks.abilityUsed(p,"grenade",element,healing);
    }
    public static void abilityUsed(ServerPlayer p,String kind){abilityUsed(p,kind,WeaponElement.ARC);}
    public static void abilityUsed(ServerPlayer p,String kind,WeaponElement element){SourceExpandedPerks.abilityUsed(p,kind,element);}
    public static void abilityHit(ServerPlayer p,LivingEntity target,ArmorStat stat,boolean powered) {
        abilityHit(p,target,stat,powered,WeaponElement.ARC);
    }
    public static void abilityHit(ServerPlayer p,LivingEntity target,ArmorStat stat,boolean powered,WeaponElement element) {
        if(powered)SourceExpandedPerks.elementalDamage(p,element);
        if(stat==ArmorStat.MELEE||stat==ArmorStat.GRENADE)SourceExpandedPerks.skillHit(p,powered?element:WeaponElement.KINETIC,stat==ArmorStat.MELEE?"melee":"grenade",!target.isAlive());
        var b=buff(p);if(element==WeaponElement.ARC&&b.bolt>=10&&b.boltTarget==null){b.bolt=0;b.boltTarget=target;b.boltAt=now(p)+10;SourceExpandedPerks.boltCharge(p,true);}
    }
    public static void shieldHit(LivingEntity target,DamageSource source,float absorbed,float before,float after,boolean arcShield) {
        shieldHit(target,source,absorbed,before,after,arcShield?WeaponElement.ARC:null,false);
    }
    public static void shieldHit(LivingEntity target,DamageSource source,float absorbed,float before,float after,WeaponElement element,boolean barrier) {
        if(absorbed<=0)return;damageObserved(target,source,absorbed);
        if(before>0&&after<=0&&source.getEntity() instanceof ServerPlayer attacker&&attacker!=target)ArcPassives.brokeShield(attacker);
        if(target instanceof ServerPlayer p){buff(p).regenerate=false;if(source.getEntity() instanceof Player)buff(p).pvpUntil=now(p)+100;}
        if(source instanceof ShotContext.GunDamageSource gun&&source.getEntity() instanceof ServerPlayer p){
            if(element!=null&&gun.element()==element&&before>0&&after<=0&&!(target instanceof Player))
                com.atlanticpho.destiny2mod.ability.ArmorModEvents.shieldBroken(p);
            SourceExpandedPerks.shieldHit(p,gun.shot(),target,element!=null&&gun.element()==element,before>0&&after<=0,barrier);
        }
    }
    public static float shieldDamage(DamageSource source,LivingEntity target,float amount) {
        return source instanceof ShotContext.GunDamageSource gun?SourceExpandedPerks.shieldDamage(gun.shot(),target,amount):amount;
    }
    public static void suppress(ServerPlayer p,LivingEntity target) {
        if(!MeleeCombat.enemy(p,target))return;var s=state(target);s.suppressionUntil=Math.max(s.suppressionUntil,now(target)+(target instanceof Player?100:200));
        com.atlanticpho.destiny2mod.enemy.fallen.FallenChampion.disrupt(p,target,null);
        applySuppression(target);VoidKeywords.suppressed(p);
    }
    /** Skill-owned MC suppression; legacy weapon suppression has a separate deadline. */
    public static void suppress(ServerPlayer owner,LivingEntity target,ArmorStat kind){
        suppress(owner,target,kind,target instanceof Player?100:200);
    }
    public static void suppress(ServerPlayer owner,LivingEntity target,ArmorStat kind,int ticks){
        if(ticks<=0||!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||kind==ArmorStat.WEAPONS)return;
        var loadout=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        com.atlanticpho.destiny2mod.enemy.fallen.FallenChampion.disrupt(owner,target,null);
        var channels=state(target).abilitySuppression.computeIfAbsent(owner,k->new EnumMap<>(ArmorStat.class));
        var previous=channels.get(kind);
        long end=now(target)+ticks;
        if(previous!=null&&previous.level()==owner.level()&&previous.element()==loadout.element()
            &&previous.guardianClass()==loadout.guardianClass())end=Math.max(end,previous.until());
        channels.put(kind,new AbilitySuppression(owner.serverLevel(),loadout.guardianClass(),loadout.element(),end));
        applySuppression(target);VoidKeywords.suppressed(owner);
    }
    private static void applySuppression(LivingEntity target){
        if(target instanceof ServerPlayer other){GuardianAbilities.cancel(other);}
        else if(target instanceof Mob mob){mob.setTarget(null);mob.getNavigation().stop();}
    }
    public static void clearAbilitySuppression(ServerPlayer owner){clearAbilitySuppression(owner,null);}
    public static void clearAbilitySuppression(ServerPlayer owner,ArmorStat kind){
        for(var status:STATUSES.values()){
            if(kind==null)status.abilitySuppression.remove(owner);
            else{var sources=status.abilitySuppression.get(owner);if(sources!=null){sources.remove(kind);if(sources.isEmpty())status.abilitySuppression.remove(owner);}}
        }
    }
    private static void damageObserved(LivingEntity target,DamageSource source,float amount) {
        if(amount<=0)return;
        if(source instanceof GenericArcDamageSource&&source.getEntity() instanceof ServerPlayer p)SourceExpandedPerks.elementalDamage(p,WeaponElement.ARC);
        if(emitting)return;var s=state(target);long now=now(target);
        if(s.lastDamageTick!=now){s.lastDamageTick=now;s.lastDamage=0;}
        s.lastDamage+=amount;if(s.joltUntil>now){s.joltDamage+=amount;dischargeJolt(target,s);}
        if(source.getEntity() instanceof ServerPlayer p) {
            var b=buff(p);
            if(b.bolt>=1&&b.bolt<10&&b.boltPending&&b.boltCountTick!=now){b.boltPending=false;b.boltCountTick=now;addBoltCharge(p,1);return;}
        }
        if(source instanceof ShotContext.GunDamageSource gun&&source.getEntity() instanceof ServerPlayer p&&gun.shot().isHeldBy(p)&&!SharedPerkEffects.state(gun.shot().weaponSnapshot()).getBoolean("batch_exotic_secondary")) {
            var b=buff(p);String weapon=gun.shot().weaponId();
            if(b.bolt<1||b.bolt>=10||b.boltCountTick==now)return;
            if(!b.boltWeapon.equals(weapon)||b.boltHitUntil<=now)b.boltHits=0;
            b.boltWeapon=weapon;b.boltHitUntil=now+100;b.boltCountTick=now;
            int cap=Math.max(1,GunDataAccess.magazineSize(gun.shot().weaponSnapshot()));var type=SharedPerkEffects.type(gun.shot().weaponSnapshot());
            int threshold=type==WeaponType.SWORD||type==WeaponType.GRENADE_LAUNCHER?2:type==WeaponType.SNIPER_RIFLE&&cap==3?1:(int)Math.floor(cap*.15)+1;
            if(++b.boltHits>=threshold){b.boltHits=0;b.boltPending=true;}
        }
    }
    @SubscribeEvent public static void damaged(LivingDamageEvent.Post e){
        damageObserved(e.getEntity(),e.getSource(),e.getNewDamage());
        if(e.getNewDamage()>0&&e.getSource() instanceof ShotContext.GunDamageSource&&e.getSource().getEntity() instanceof ServerPlayer shooter){
            var b=BUFFS.get(shooter);
            if(b!=null&&b.bolt>=10&&b.boltTarget==null&&BarricadeEntity.keepCover(shooter)){
                b.bolt=0;b.boltTarget=e.getEntity();b.boltAt=now(shooter)+10;SourceExpandedPerks.boltCharge(shooter,true);
            }
        }
        if(e.getNewDamage()>0&&e.getEntity() instanceof ServerPlayer p){buff(p).regenerate=false;if(e.getSource().getEntity() instanceof Player)buff(p).pvpUntil=now(p)+100;}
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void shield(LivingDamageEvent.Pre e) {
        if(!(e.getEntity() instanceof ServerPlayer p)||e.getNewDamage()<=0||e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var b=buff(p);float shield=overshieldAmount(p);if(shield<=0)return;
        float retained=e.getSource().getEntity() instanceof Player?1:.3f;
        float damage=shieldDamage(e.getSource(),p,e.getNewDamage()),scale=damage/e.getNewDamage();
        float absorbed=Math.min(damage,shield/retained);consumeOvershield(p,b,absorbed*retained);e.setNewDamage(e.getNewDamage()-absorbed/Math.max(.0001f,scale));
        shieldHit(p,e.getSource(),absorbed,shield,overshieldAmount(p),false);
    }
    @SubscribeEvent public static void amplifiedDamage(LivingIncomingDamageEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&(p.getData(ModAttachmentTypes.AMPLIFIED.get())>0||hasSpeedBooster(p))
            &&!(e.getSource().getEntity() instanceof Player)&&!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))e.setAmount(e.getAmount()*.85f);
    }
    /** Overshield is HIGH; Guardian/Fallen shields are LOW. Clamp only the
     * remaining health damage after mitigation, damage buffs and those shields. */
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void nonlethalScorch(LivingDamageEvent.Pre e) {
        if(e.getSource() instanceof ScorchDamageSource&&e.getNewDamage()>0)
            e.setNewDamage(Math.min(e.getNewDamage(),Math.max(0,e.getEntity().getHealth()-.001f)));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void arcKill(LivingDeathEvent e) {
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
        var skillElement=SkillElementCombat.sourceElement(e.getSource());
        boolean arc=e.getSource() instanceof GenericArcDamageSource||e.getSource() instanceof ShotContext.GunDamageSource gun&&gun.element()==WeaponElement.ARC
            ||e.getSource() instanceof ArmorEffects.AbilityDamageSource a&&a.powered&&(skillElement==null||skillElement==GuardianElement.ARC);
        if(!arc)return;var b=buff(p);long now=now(p);if(b.arcKillUntil<=now)b.arcKills=0;b.arcKillUntil=now+120;
        var rank=EnemyAttachmentTypes.getRank(e.getEntity());b.arcKills+=e.getEntity() instanceof Player||rank==EnemyRank.MAJOR?50:rank==EnemyRank.MINOR?25:100;
        if(b.arcKills>=100){b.arcKills=0;p.setData(ModAttachmentTypes.AMPLIFIED.get(),300);}
    }
    @SubscribeEvent public static void target(LivingChangeTargetEvent e){if(suppressed(e.getEntity()))e.setNewAboutToBeSetTarget(null);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        for(var entry:List.copyOf(STATUSES.entrySet())) {
            var target=entry.getKey();var s=entry.getValue();long now=now(target);double time=now/20d;
            if(!target.isAlive()||target.isRemoved()){STATUSES.remove(target);continue;}
            boolean suppressed=activeSuppression(target,s);
            if(suppressed&&target instanceof Mob mob){mob.setTarget(null);mob.getNavigation().stop();}
            if(s.joltUntil<=now){s.jolt=null;s.joltOwner=null;s.joltDamage=0;}
            if(s.stacks>0&&s.scorch!=null) {
                var p=s.scorchOwner==null?null:s.scorchOwner.get();
                if(p==null||p.level()!=target.level()){s.stacks=0;s.scorch=null;s.scorchOwner=null;continue;}
                if(time>=s.decayStarts){int decay=(int)Math.floor((time-s.decaySample)*25+1e-6);s.stacks=Math.max(0,s.stacks-decay);s.decaySample+=decay/25d;}
                if(s.stacks>0&&time+1e-6>=s.nextBurn) {
                    float base=target instanceof Player?scorchPvpTick(s.stacks):SourceExpandedPerks.scorchPveTick(s.stacks,EnemyAttachmentTypes.getRank(target)==EnemyRank.BOSS);
                    float damage=PerkBallistics.units(s.scorch.weaponSnapshot(),base);
                    if(damage>0){target.invulnerableTime=0;target.hurt(new ScorchDamageSource(p.damageSources().indirectMagic(p,p),s.scorch),damage);}
                    s.nextBurn+=++s.burnTicks==1?.93:.56;
                }
            }
            if(s.stacks<=0){s.scorch=null;s.scorchOwner=null;}
            if(s.stacks<=0&&s.joltUntil<=now&&!suppressed&&s.scorchImmune<=now&&now-s.lastDamageTick>4)STATUSES.remove(target);
        }
        for(var p:event.getServer().getPlayerList().getPlayers())tickPlayer(p);
    }
    public static void tickPlayer(ServerPlayer p) {
            if(!p.isAlive())return;var b=buff(p);long now=now(p);
            if(!b.boltWeapon.isEmpty()&&!b.boltWeapon.equals(ShotContext.weaponId(p.getMainHandItem()))){b.boltHits=0;b.boltPending=false;b.boltWeapon="";}
            int amplified=p.getData(ModAttachmentTypes.AMPLIFIED.get());if(amplified>0)p.setData(ModAttachmentTypes.AMPLIFIED.get(),amplified-1);
            if(p.isSprinting()) {
                if(b.boosterUntil>now)b.boosterUntil=now+40;
                else if(amplified>0){if(++b.sprintTicks>=50)b.boosterUntil=now+40;}
                else b.sprintTicks=0;
            }else b.sprintTicks=0;
            if(b.cureRemaining>0){float heal=b.cureRemaining/(float)Math.max(1,b.cureUntil-now);SourceHealing.heal(b.cureOwner==null?null:b.cureOwner.get(),p,heal);b.cureRemaining-=heal;if(b.cureRemaining<=0)b.cureOwner=null;}
            if(b.regenerate)p.heal(ArmorEffects.rechargeRate(p)*p.getMaxHealth()/200);
            if(b.boltTarget!=null&&now>=b.boltAt){var target=b.boltTarget;b.boltTarget=null;if(target.level()==p.level()&&MeleeCombat.enemy(p,target)) {
                target.invulnerableTime=0;target.hurt(new GenericArcDamageSource(p.damageSources().indirectMagic(p,p)),(target instanceof Player?66:675)*p.getMaxHealth()/200);
            }}
    }
    public static void clear(ServerPlayer p){
        clearAbilitySuppression(p);
        BUFFS.remove(p);STATUSES.remove(p);WeaponTriggerState.clear(p);p.setData(ModAttachmentTypes.AMPLIFIED.get(),0);
        for(var s:STATUSES.values()){
            if(s.joltOwner!=null&&s.joltOwner.get()==p){s.jolt=null;s.joltOwner=null;s.joltUntil=0;s.joltDamage=0;}
            if(s.scorchOwner!=null&&s.scorchOwner.get()==p){s.scorch=null;s.scorchOwner=null;s.stacks=0;}
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void died(LivingDeathEvent e){if(!e.isCanceled()&&e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e){STATUSES.clear();BUFFS.clear();emitting=false;}
}
