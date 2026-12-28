package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.StasisCrystalEntity;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Stasis inventory identities and event conditions follow the local skill catalogue.
 * Tick windows, chances, energy, caps, damage and distances are Minecraft balancing. */
@EventBusSubscriber(modid="destiny2mod")
public final class StasisPassives {
    private StasisPassives(){}
    public static final long GRIM=1920417385L,DIVE=2934767476L,SHROUD=2934767477L,WINTER=4184589900L,
        STORM=1563930741L,TECTONIC=2031919264L,CRYO=2031919265L,LANCE=3866705246L,
        BOLTS=668903196L,FROSTPULSE=668903197L,WATCHER=2642597904L,GLACIAL=2651551055L;
    static final long CHAINS=537774540L,TORMENT=537774541L,FRACTURES=537774542L,IMPETUS=537774543L,
        REVERSAL=2368990400L,CHILL=2368990401L,RENDING=2483898428L,CONDUCTION=2483898429L,
        RIME=2483898430L,HUNGER=2483898431L,REFRACTION=3469412968L,DURANCE=3469412969L,
        HEDRONS=3469412970L,FISSURES=3469412971L,BONDS=3469412974L,SHARDS=3469412975L;
    private static final Set<Long> ASPECTS=Set.of(GRIM,DIVE,SHROUD,WINTER,STORM,TECTONIC,CRYO,LANCE,BOLTS,FROSTPULSE,WATCHER,GLACIAL);
    private static final Set<Long> FRAGMENTS=Set.of(CHAINS,TORMENT,FRACTURES,IMPETUS,REVERSAL,CHILL,RENDING,CONDUCTION,RIME,HUNGER,REFRACTION,DURANCE,HEDRONS,FISSURES,BONDS,SHARDS);
    static boolean implemented(String category,long id){
        return "aspect".equals(category)?ASPECTS.contains(id):"fragment".equals(category)&&FRAGMENTS.contains(id);
    }
    static boolean active(Player p){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return l.element()==GuardianElement.STASIS&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
    }
    public static boolean has(Player p,long id){
        if(!active(p))return false;
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return l.aspects().contains(id)||l.fragments().contains(id);
    }
    // freeze_rift.pattern.tft, 80C38F7A W5 at +0.2 s; the W6 start is immediate.
    private record RiftWave(long due, Vec3 position, Vec3 facing) {}
    static final class State {
        final java.util.ArrayDeque<RiftWave> riftWaves=new java.util.ArrayDeque<>();
        final ServerLevel level;
        int armor;
        long armorUntil,shroudUntil,shardsUntil,hedronsUntil,impetusUntil,nextLance;
        boolean bursting;
        final List<Shard> drops=new ArrayList<>();
        final StasisActions actions=new StasisActions();
        State(ServerPlayer p){level=p.serverLevel();}
    }
    static final class Shard {
        Vec3 point;
        final long end;
        final long event=GuardianElementFx.nextId();
        Shard(Vec3 point,long end){this.point=point;this.end=end;}
        void sync(ServerPlayer p,int remaining){
            // Common MC dispatch key for the pickup shared by all harvest sources.
            GuardianElementFx.send(p,TECTONIC,GuardianElement.STASIS,remaining>0?"field_actor":"field_stop",
                point,Vec3.ZERO,0,remaining,event);
        }
    }
    private static final Map<ServerPlayer,State> STATES=new IdentityHashMap<>();
    static State state(ServerPlayer p){
        var s=STATES.get(p);
        if(s!=null&&s.level!=p.level()){clear(p);s=null;}
        if(s==null){s=new State(p);STATES.put(p,s);}
        return s;
    }
    static long now(ServerPlayer p){return p.level().getGameTime();}
    static void clear(ServerPlayer p){
        var s=STATES.remove(p);
        if(s!=null){
            for(var drop:s.drops)drop.sync(p,0);
            s.actions.clear(p);
        }
    }
    private static boolean harvest(Player p){return has(p,GRIM)||has(p,TECTONIC)||has(p,GLACIAL);}
    public static int armor(ServerPlayer p){
        var s=STATES.get(p);
        int weapon=weaponArmor(p);
        if(!active(p))return Math.min(5,weapon);
        int subclass=s==null||s.level!=p.level()||s.armorUntil<=now(p)?0:s.armor;
        return Math.min(subclass+weapon,has(p,RIME)?8:5);
    }
    private static int weaponArmor(ServerPlayer p){
        var tag=p.getPersistentData();
        return tag.getLong("d2_x_frost_until")>now(p)?Math.clamp(tag.getInt("d2_x_frost"),0,8):0;
    }
    /** Rimestealer is independent of equipped subclass. No harvest/shard passives are granted. */
    public static void grantFromWeapon(ServerPlayer p,int count){
        if(count<=0||p.isSpectator()||!p.isAlive())return;
        boolean rime=active(p)&&has(p,RIME);
        var tag=p.getPersistentData();
        int other=Math.max(0,armor(p)-weaponArmor(p));
        tag.putInt("d2_x_frost",Math.min((rime?8:5)-other,weaponArmor(p)+count));
        tag.putLong("d2_x_frost_until",now(p)+(rime?260:180));
    }
    public static void shatterRefund(ServerPlayer p){VoidPassives.grenadeEnergy(p,45);}
    public static void grant(ServerPlayer p,int count){
        if(!active(p)||count<=0)return;
        var s=state(p);boolean rime=has(p,RIME);
        int prior=s.armorUntil>now(p)?s.armor:0;
        s.armor=Math.min(Math.max(0,(rime?8:5)-weaponArmor(p)),prior+count);
        s.armorUntil=now(p)+(rime?260:180);
    }
    static void shard(ServerPlayer p,Vec3 point){
        var drop=new Shard(point,now(p)+300);
        state(p).drops.add(drop);
        drop.sync(p,300);
    }
    private static void collect(ServerPlayer p,State s,long now){
        double radius=has(p,CONDUCTION)?12:1.6;
        for(var it=s.drops.iterator();it.hasNext();){
            var drop=it.next();
            if(drop.end<=now){drop.sync(p,0);it.remove();continue;}
            Vec3 delta=p.getBoundingBox().getCenter().subtract(drop.point);
            if(delta.lengthSqr()>radius*radius||!MeleeCombat.visible(p,drop.point,p.getEyePosition()))continue;
            if(delta.lengthSqr()>2.56){
                drop.point=drop.point.add(delta.normalize().scale(.45));
                drop.sync(p,(int)(drop.end-now));
                continue;
            }
            drop.sync(p,0);
            it.remove();
            NativeMeleeGameplay.refundTicks(p,has(p,HUNGER)?130:65);
            com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalPickup(p,com.atlanticpho.destiny2mod.component.WeaponElement.STASIS);
            if(harvest(p))grant(p,1);
        }
    }
    public static int slowTicks(ServerPlayer p,int ticks){return has(p,DURANCE)?Math.min(1200,ticks+ticks/2):ticks;}
    public static void slowed(ServerPlayer p){
        if(has(p,SHROUD))state(p).shroudUntil=now(p)+60;
    }
    public static void froze(ServerPlayer p,LivingEntity enemy){
        if(!active(p))return;
        if(has(p,HEDRONS))state(p).hedronsUntil=now(p)+200;
        if(enemy instanceof Mob&&has(p,FROSTPULSE))VoidPassives.classEnergy(p,50);
    }
    public static void classCast(ServerPlayer p){
        if(has(p,SHROUD)){
            GuardianElementFx.send(p,SHROUD,GuardianElement.STASIS,"impact",p.position(),p.getLookAngle(),0,0,GuardianElementFx.nextId());
            for(var t:StasisActions.near(p,p.position(),8))SkillElementCombat.slow(p,t,60,ArmorStat.CLASS);
        }
        if(has(p,FROSTPULSE)){
            GuardianElementFx.send(p,FROSTPULSE,GuardianElement.STASIS,"impact",p.position(),p.getLookAngle(),0,0,GuardianElementFx.nextId());
            state(p).riftWaves.addLast(new RiftWave(now(p)+4,p.position(),p.getLookAngle()));
            int frozen=0;
            for(var t:StasisActions.near(p,p.position(),6)){
                if(StasisCrystalCombat.frozen(t))continue;
                SkillElementCombat.freeze(p,t,50,ArmorStat.CLASS);
                if(StasisCrystalCombat.frozen(t))frozen++;
            }
            if(frozen>0)grant(p,frozen);
        }
    }
    public static void applyStats(Player p,List<Integer> totals){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(l.element()==GuardianElement.STASIS&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())){
            totals.set(ArmorStat.HEALTH.ordinal(),applyStat(p,l,ArmorStat.HEALTH,totals.get(ArmorStat.HEALTH.ordinal())));
            totals.set(ArmorStat.SUPER.ordinal(),applyStat(p,l,ArmorStat.SUPER,totals.get(ArmorStat.SUPER.ordinal())));
            totals.set(ArmorStat.GRENADE.ordinal(),applyStat(p,l,ArmorStat.GRENADE,totals.get(ArmorStat.GRENADE.ordinal())));
            totals.set(ArmorStat.MELEE.ordinal(),applyStat(p,l,ArmorStat.MELEE,totals.get(ArmorStat.MELEE.ordinal())));
            totals.set(ArmorStat.CLASS.ordinal(),applyStat(p,l,ArmorStat.CLASS,totals.get(ArmorStat.CLASS.ordinal())));
        }
    }
    private static int bonus(GuardianLoadout l,long key){return l.aspects().contains(key)||l.fragments().contains(key)?10:0;}
    public static int applyStat(Player p,GuardianLoadout l,ArmorStat stat,int value){
        int delta=switch(stat){
            case HEALTH -> bonus(l,IMPETUS)+bonus(l,CONDUCTION)
            +(p instanceof ServerPlayer sp&&hedrons(sp)?20:0);
            case SUPER -> bonus(l,CONDUCTION)-bonus(l,BONDS);
            case GRENADE -> -bonus(l,TORMENT);
            case MELEE -> bonus(l,DURANCE)-2*bonus(l,HUNGER);
            case CLASS -> bonus(l,CHAINS);
            case WEAPONS -> 0;
        };
        return Math.clamp(value+delta,0,200);
    }
    private static boolean hedrons(ServerPlayer p){
        var s=STATES.get(p);return s!=null&&s.level==p.level()&&s.hedronsUntil>now(p)&&has(p,HEDRONS);
    }
    public static int handling(ServerPlayer p){
        var s=STATES.get(p);
        return (hedrons(p)?30:0)+(s!=null&&s.level==p.level()&&s.impetusUntil>now(p)&&has(p,IMPETUS)?25:0);
    }
    public static double slide(Player p){return has(p,CRYO)?1.55:1;}
    public static float primary(net.minecraft.world.damagesource.DamageSource source){
        return source.getEntity() instanceof ServerPlayer p&&has(p,RENDING)&&source instanceof ShotContext.GunDamageSource gun
            &&GunDataAccess.ammoType(gun.shot().weaponSnapshot())==AmmoType.PRIMARY?1.5f:1;
    }
    public static double radius(Entity p,double value){return p instanceof ServerPlayer sp&&has(sp,FISSURES)?value*1.4:value;}
    public static float damage(Entity p,float value){return p instanceof ServerPlayer sp&&has(sp,FISSURES)?value*1.25f:value;}
    public static void crystal(ServerPlayer p,Vec3 pos){
        if(!active(p))return;
        if(has(p,SHARDS)){
            var s=state(p);long time=now(p);
            s.shardsUntil=Math.min(time+220,Math.max(s.shardsUntil,time)+100);
        }
        if(has(p,TECTONIC))shard(p,pos.add(0,.5,0));
        lance(p,pos);
    }
    private static void lance(ServerPlayer p,Vec3 pos){
        if(!has(p,LANCE))return;
        var s=state(p);long time=now(p);
        if(time>=s.nextLance&&s.actions.drop(p,pos,time))s.nextLance=time+100;
    }
    static void burst(ServerPlayer p,LivingEntity victim){
        burst(p,victim,ArmorStat.MELEE,3,6);
    }
    private static void burst(ServerPlayer p,LivingEntity victim,ArmorStat stat,double range,float amount){
        var s=state(p);
        if(s.bursting)return;
        s.bursting=true;
        try{
            SkillElementCombat.splash(p,victim.getBoundingBox().getCenter(),radius(p,range),damage(p,amount),
                stat,GuardianElement.STASIS,null,victim);
        }finally{s.bursting=false;}
    }
    public static boolean shatter(ServerPlayer p,LivingEntity victim,boolean melee){
        return shatter(p,victim,melee,ArmorStat.MELEE,3,6);
    }
    static boolean shatter(ServerPlayer p,LivingEntity victim,boolean melee,ArmorStat stat,double range,float amount){
        if(!StasisCrystalCombat.breakFreeze(victim))return false;
        if(active(p)){
            if(melee&&has(p,FRACTURES))grant(p,1);
            if(has(p,BOLTS))StasisActions.seeker(p,victim);
            lance(p,victim.position());
            burst(p,victim,stat,range,amount);
        }
        return true;
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent event){
        if(event.isCanceled())return;
        if(StasisCrystalCombat.frozen(event.getEntity()))event.setAmount(event.getAmount()*primary(event.getSource()));
        if(event.getEntity() instanceof ServerPlayer p&&armor(p)>0&&!event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
            event.setAmount(event.getAmount()*(1-.045f*armor(p)));
    }
    // After vanilla mitigation, before overshield (HIGH) and Guardian shield (LOW).
    // Count an incoming attack once even when it crosses both shield and health.
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void takingDamage(LivingDamageEvent.Pre event){
        if(!(event.getNewDamage()>0)||!Float.isFinite(event.getNewDamage()))return;
        var target=event.getEntity();var src=event.getSource();
        if(target instanceof ServerPlayer hurt&&active(hurt)&&src.getEntity() instanceof LivingEntity attacker&&attacker!=hurt&&!attacker.isAlliedTo(hurt)){
            boolean frost=armor(hurt)>0;
            if(has(hurt,TORMENT))VoidPassives.grenadeEnergy(hurt,frost?24:12);
            if(frost){
                if(has(hurt,GRIM))VoidPassives.classEnergy(hurt,12);
                if(has(hurt,GLACIAL))VoidPassives.grenadeEnergy(hurt,12);
                if(has(hurt,TECTONIC))NativeMeleeGameplay.refundTicks(hurt,12);
            }
        }
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0)return;
        var target=event.getEntity();var src=event.getSource();
        if(!(src.getEntity() instanceof ServerPlayer p)||p==target||!active(p)||p.isAlliedTo(target))return;
        var s=STATES.get(p);if(s!=null&&s.bursting)return;
        var ability=src instanceof ArmorEffects.AbilityDamageSource a?a:null;
        boolean skill=ability!=null&&ability.stat==ArmorStat.MELEE;
        boolean melee=skill||ability==null&&src.getDirectEntity()==p&&src.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK);
        if(melee){
            if(target.isAlive()&&StasisCrystalCombat.frozen(target))shatter(p,target,true);
            if(has(p,REVERSAL)&&armor(p)>0)SkillElementCombat.slow(p,target,50,ArmorStat.MELEE);
            if(skill&&SkillElementCombat.sourceElement(src)==GuardianElement.STASIS&&has(p,IMPETUS)){
                var gun=p.getMainHandItem();
                if(gun.getItem() instanceof GunItem){int cap=GunDataAccess.magazineSize(gun);SharedPerkEffects.refill(gun,cap,cap);}
                state(p).impetusUntil=now(p)+100;
            }
        }
    }
    /** OrbEvents samples this before the shatter removes the freeze. A Bonds orb
     * replaces the ordinary ability orb on the same lethal event. */
    public static boolean kill(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getSource().getEntity() instanceof ServerPlayer p)||!active(p))return false;
        var victim=event.getEntity();var src=event.getSource();
        if(p==victim||p.level()!=victim.level()||p.isAlliedTo(victim)||victim.isSpectator())return false;
        boolean frozen=StasisCrystalCombat.frozen(victim);
        boolean slowed=StasisStatusEffects.slowed(victim);
        boolean weapon=src instanceof ShotContext.GunDamageSource;
        boolean ice=src instanceof ShotContext.GunDamageSource gun&&gun.element()==WeaponElement.STASIS;
        boolean kinetic=src instanceof ShotContext.GunDamageSource gun&&gun.element()==WeaponElement.KINETIC;
        boolean skill=src instanceof ArmorEffects.AbilityDamageSource&&SkillElementCombat.sourceElement(src)==GuardianElement.STASIS;
        if((frozen||slowed)&&has(p,REFRACTION))VoidPassives.classEnergy(p,80);
        boolean bonds=frozen&&has(p,BONDS);
        if(ice||skill)lance(p,victim.position());
        int stacks=armor(p);
        if(has(p,GRIM)&&(frozen||slowed)||has(p,CHAINS)&&stacks>0&&p.getRandom().nextFloat()<.25f
            ||ice&&has(p,CHILL)&&p.getRandom().nextFloat()<.25f)shard(p,victim.getBoundingBox().getCenter());
        if(frozen){
            boolean melee=src instanceof ArmorEffects.AbilityDamageSource a?a.stat==ArmorStat.MELEE:
                src.getDirectEntity()==p&&src.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK);
            shatter(p,victim,melee);
        }else if(weapon&&(ice||kinetic)&&stacks>0&&victim instanceof Mob&&harvest(p)&&p.getRandom().nextFloat()<.08f*stacks)
            burst(p,victim);
        return bonds;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        if(!active(p)||!p.isAlive()||p.isRemoved()||p.isSpectator()){
            if(STATES.containsKey(p))clear(p);
            return;
        }
        var s=state(p);long time=now(p);
        while(!s.riftWaves.isEmpty()&&s.riftWaves.getFirst().due()<=time){
            var wave=s.riftWaves.removeFirst();
            GuardianElementFx.send(p,FROSTPULSE,GuardianElement.STASIS,"impact_child",wave.position(),wave.facing(),0,0,GuardianElementFx.nextId());
        }
        if(s.shroudUntil>time&&has(p,SHROUD))VoidPassives.classEnergy(p,1);
        if(s.shardsUntil>time&&has(p,SHARDS))VoidPassives.grenadeEnergy(p,3);
        if(!s.drops.isEmpty())collect(p,s,time);
        s.actions.tick(p,s,time);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer viewer&&e.getTarget() instanceof ServerPlayer owner){
            var state=STATES.get(owner);
            if(state!=null&&state.level==viewer.level())state.actions.track(owner,viewer);
        }
    }
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e){
        for(var p:List.copyOf(STATES.keySet()))clear(p);
    }
}
