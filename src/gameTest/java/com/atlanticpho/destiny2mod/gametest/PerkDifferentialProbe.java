package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import java.util.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Controlled callback comparisons. A state difference is not an effect assertion. */
final class PerkDifferentialProbe {
    private static final List<String> phases=List.of("ready","shot","body","precision","kill","reload","guard","stow","holster","return","sprint","critical","combat","empty","recovery",
            "class_stowed","sever","shield","break","melee","grenade","elements","orb","pickup","overflow","slide","ads","other","ready_other","crouch","nearby","held_class","splash","low_health","heated","cooled","shielded","amplified","boss","projectiles","sword","breach","miss","frozen");
    private static void tick(ServerPlayer p,ItemStack g,long t,boolean held){
        var s=SharedPerkEffects.state(g);
        SharedPerkEffects.motion(g,s,t,p.getDeltaMovement().horizontalDistance());
        SourcePerkEffects.tick(p,g,s,t,held);
        SourceConditionalPerks.tick(p,g,s,t,held);
        SourceExpandedPerks.tick(p,g,s,t,held);
        g.set(ModDataComponents.PERK_ACTIVE.get(),s);
    }
    private static void snapshot(List<Map<String,String>> out,ServerPlayer p,ItemStack g,Zombie z,long time){
        var s=SharedPerkEffects.state(g);
        Map<String,String> row=new TreeMap<>();
        for(String k:s.getAllKeys()){
            if(k.equals("batch_selection")||k.equals("batch_bait_hits")||s.hasUUID(k))continue;
            row.put(k,s.get(k).getAsString());
        }
        var shot=ShotContext.capture(p,g);
        row.put("@element",GunDataAccess.element(g).id);
        row.put("@sever",String.valueOf(z.getPersistentData().getLong("batch_r_sever")));
        row.put("@disrupt",String.valueOf(z.getPersistentData().contains("d2_x_disruption")));
        row.put("@overshield",String.valueOf(com.atlanticpho.destiny2mod.combat.SourcePerkBridge.overshieldAmount(p)));
        row.put("@specialCredit",String.valueOf(SourceExpandedPerks.impromptuPercent(p,AmmoType.SPECIAL)));
        row.put("@reloadRounds",String.valueOf(SharedPerkEffects.reloadRounds(g,1)));
        row.put("@ammo",String.valueOf(g.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)));
        row.put("@reserve",String.valueOf(g.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0)));
        row.put("@frost",String.valueOf(com.atlanticpho.destiny2mod.ability.StasisPassives.armor(p)));
        row.put("@playerHP",String.valueOf(p.getHealth()));
        row.put("@super",String.valueOf(p.getData(ModAttachmentTypes.SUPER_CHARGE.get())));
        row.put("@heat",String.valueOf(com.atlanticpho.destiny2mod.combat.HeatWeapons.state(g).heat()));
        row.put("@volatile",String.valueOf(com.atlanticpho.destiny2mod.combat.SkillElementCombat.volatileMarked(z)));
        row.put("@shieldDamage",String.valueOf(SourceExpandedPerks.shieldDamage(shot,z,10)));
        row.put("@hp",String.valueOf(z.getHealth()));
        row.put("@burn",String.valueOf(z.getRemainingFireTicks()));
        row.put("@grenade",String.valueOf(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())));
        row.put("@class",String.valueOf(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())));
        row.put("@melee",String.valueOf(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())));
        row.put("@target",z.getActiveEffects().toString());
        row.put("@armorBypass",String.valueOf(RollWorld.armorBypass(g)));
        for(String param:List.of("aim_zoom","aim_velocity","reload_speed","magazine","handling","recoil"))
            row.put("@sum_"+param,String.valueOf(WeaponStats.sum(g,param)));
        row.put("@payload",String.valueOf(PerkBallistics.payload(g)));
        row.put("@pierce",String.valueOf(PerkBallistics.piercing(g)));
        row.put("@speed",String.valueOf(RollEffects.projectileSpeed(g)));
        row.put("@radius",String.valueOf(RollWorld.radius(shot)));
        row.put("@guard",String.valueOf(SourceExpandedPerks.lunge(g)));
        row.put("@growth",String.valueOf(SharedPerkEffects.coneGrowth(p,g)));
        row.put("@hip",String.valueOf(SourceExpandedPerks.accuracy(g,false)));
        row.put("@rate",String.valueOf(SourceExpandedPerks.fireInterval(g)));
        row.put("@charge",String.valueOf(SourceExpandedPerks.chargeScale(g)));
        for(boolean crit:new boolean[]{false,true}){
            float mult=SharedPerkEffects.damage(g,time)*SourceConditionalPerks.damage(shot,z,crit,time)*SourceExpandedPerks.damage(shot,z,crit,time);
            if(!Float.isFinite(mult))throw new AssertionError("nonfinite damage");
            row.put(crit?"@precision":"@body",Float.toString(mult));
        }
        for(String action:List.of("aim","draw","put_away","reload")){
            float value=SharedPerkEffects.time(g,action);
            if(!Float.isFinite(value)||value<=0)throw new AssertionError("invalid action time "+action);
            row.put("@"+action,Float.toString(value));
        }
        for(String k:List.of("4188031367","943549884","155624089","1240592695","1345609583","2714457168")){
            double value=SourcePerkEffects.stat(g,s,time,k)+SourceConditionalPerks.stat(g,s,k)+SourceExpandedPerks.stat(g,s,time,k);
            if(!Double.isFinite(value))throw new AssertionError("invalid "+k);
            row.put("@"+k,Double.toString(value));
        }
        out.add(row);
    }
    private static List<Map<String,String>> exercise(ServerPlayer p,ItemStack original,ResourceLocation key,int i){
        var g=original.copy();var selected=key==null?List.<ResourceLocation>of():List.of(key);
        g.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,
            i==0?selected:List.of(),0,i==1?selected:List.of(),0,i==2?selected:List.of(),0,0,0,0,
            WeaponPerkData.MasterworkStat.STABILITY,List.of()));
        g.remove(ModDataComponents.PERK_ACTIVE.get());
        var inv=p.getInventory();inv.clearContent();inv.selected=0;inv.setItem(0,g);
        g.set(ModDataComponents.GUN_AMMO.get(),Math.max(1,GunDataAccess.magazineSize(g)/2));
        g.set(ModDataComponents.GUN_RESERVE.get(),100);
        long now=p.level().getGameTime();
        var victim=new Zombie(p.serverLevel());victim.setPos(p.position().add(0,0,4));
        var result=new ArrayList<Map<String,String>>();
        try{
            tick(p,g,now,true);snapshot(result,p,g,victim,now);
            var test=SharedPerkEffects.state(g);
            if(SharedPerkEffects.has(g,"perpetual_motion",1428297954L,2014892510L)){
                int second=SharedPerkEffects.has(g,"",2014892510L)?180:200;
                for(int n=0;n<=second+10;n++){
                    SharedPerkEffects.motion(g,test,now+n,n>second?0:.1);
                    if(test.getInt("motion")!=(n<40||n==second+10?0:n<second?1:2))
                        throw new AssertionError("Perpetual Motion boundary "+n);
                }
            }
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),300);
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
            SharedPerkEffects.fired(p,g);var first=ShotContext.capture(p,g);
            if(SharedPerkEffects.firefly(g)){
                var before=GunDataAccess.element(first.weaponSnapshot());
                var blast=PerkBallistics.detonation(first,WeaponElement.SOLAR);
                if(GunDataAccess.element(blast.weaponSnapshot())!=WeaponElement.SOLAR||before!=GunDataAccess.element(first.weaponSnapshot()))
                    throw new AssertionError("Firefly element leaked");
            }
            snapshot(result,p,g,victim,now);
            WeaponPerkEvents.onHit(p,first,victim,false);snapshot(result,p,g,victim,now);
            SharedPerkEffects.fired(p,g);var second=ShotContext.capture(p,g);
            WeaponPerkEvents.onHit(p,second,victim,true);snapshot(result,p,g,victim,now);
            WeaponPerkEvents.onKill(new LivingDeathEvent(victim,second.damageSource(p.damageSources().playerAttack(p),true)));
            snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(g));
            WeaponPerkEvents.onReloadFinished(p,g);snapshot(result,p,g,victim,now);
            SourceExpandedPerks.guardDamage(p,20,true,true);
            snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            inv.selected=1;WeaponPerkEvents.weaponChanged(p);tick(p,g,now+1,false);snapshot(result,p,g,victim,now+1);
            tick(p,g,now+71,false);snapshot(result,p,g,victim,now+71);
            inv.selected=0;WeaponPerkEvents.weaponChanged(p);tick(p,g,now+81,true);snapshot(result,p,g,victim,now+81);
            p.setSprinting(true);p.setDeltaMovement(0,0,.31);
            tick(p,g,now+82,true);tick(p,g,now+202,true);
            snapshot(result,p,g,victim,now+202);
            p.setSprinting(false);p.setDeltaMovement(0,0,0);p.setShiftKeyDown(true);p.setHealth(2);
            tick(p,g,now+203,true);snapshot(result,p,g,victim,now+203);
            for(int k=0;k<=10;k++){
                long n=now+204+k*50;
                p.getPersistentData().putLong("d2_perk_combat_last",n);
                tick(p,g,n,true);
            }
            snapshot(result,p,g,victim,now+704);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            tick(p,g,now+705,true);snapshot(result,p,g,victim,now+705);
            p.setHealth(p.getMaxHealth());p.setShiftKeyDown(false);tick(p,g,now+800,true);
            snapshot(result,p,g,victim,now+800);
            // Independent event series. Recreate the roll, never carry simulated future deadlines back.
            g.remove(ModDataComponents.PERK_ACTIVE.get());
            p.getPersistentData().remove("d2_x_last_kill_weapon");
            p.getPersistentData().remove("d2_x_last_weapon_kill");
            g.set(ModDataComponents.GUN_RESERVE.get(),100);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            inv.selected=1;tick(p,g,now,false);
            SourceExpandedPerks.abilityUsed(p,"class",WeaponElement.ARC);
            snapshot(result,p,g,victim,now);
            inv.selected=0;tick(p,g,now,true);
            var live=ShotContext.capture(p,g);
            SourceExpandedPerks.hit(p,live,victim,false);snapshot(result,p,g,victim,now);
            SourceExpandedPerks.shieldHit(p,live,victim,true,false,false);snapshot(result,p,g,victim,now);
            SourceExpandedPerks.shieldHit(p,live,victim,true,true,false);snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            SourceExpandedPerks.skillHit(p,WeaponElement.ARC,"melee",true);snapshot(result,p,g,victim,now);
            SourceExpandedPerks.abilityUsed(p,"grenade",WeaponElement.SOLAR);
            SourceExpandedPerks.skillHit(p,WeaponElement.SOLAR,"grenade",true);
            snapshot(result,p,g,victim,now);
            SourceExpandedPerks.elementalDamage(p,WeaponElement.VOID);
            SourceExpandedPerks.elementalDebuff(p);
            SourceExpandedPerks.elementalPickup(p);
            snapshot(result,p,g,victim,now);
            SourceExpandedPerks.orbPickup(p);snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_RESERVE.get(),0);
            SourceExpandedPerks.ammoPickup(p,AmmoType.HEAVY);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            SourceExpandedPerks.boltCharge(p,true);
            RollEffects.collected(p,AmmoType.SPECIAL);
            snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_RESERVE.get(),100);
            SharedPerkEffects.ammoPickup(p);
            snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_RESERVE.get(),100);g.set(ModDataComponents.GUN_AMMO.get(),0);
            var slide=p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SLIDE_STATE.get());
            slide.active=true;tick(p,g,now,true);slide.active=false;snapshot(result,p,g,victim,now);
            var ads=com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY;
            var aiming=com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.IS_AIMING_KEY;
            aiming.setValue(p,true);ads.setValue(p,1f);SharedPerkEffects.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));tick(p,g,now+40,true);snapshot(result,p,g,victim,now+40);ads.setValue(p,0f);aiming.setValue(p,false);
            g.remove(ModDataComponents.PERK_ACTIVE.get());
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            inv.selected=1;tick(p,g,now,false);
            var alt=CollectionPerkProbe.gun(p,1,2558925366L,0,0,0);
            var altB=CollectionPerkProbe.gun(p,2,1094998581L,0,0,0);
            for(var source:List.of(alt,altB)){
                if(ShotContext.weaponId(source).equals(ShotContext.weaponId(g)))continue;
                inv.selected=source==alt?1:2;
                var hit=ShotContext.capture(p,source);
                SourceExpandedPerks.hit(p,hit,victim,true);
                SourceExpandedPerks.kill(p,hit,victim,false);
            }
            snapshot(result,p,g,victim,now);
            inv.selected=0;tick(p,g,now,true);snapshot(result,p,g,victim,now);
            g.remove(ModDataComponents.PERK_ACTIVE.get());
            p.setShiftKeyDown(true);p.setPose(net.minecraft.world.entity.Pose.CROUCHING);
            SharedPerkEffects.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            snapshot(result,p,g,victim,now);p.setShiftKeyDown(false);p.setPose(net.minecraft.world.entity.Pose.STANDING);
            var nearby=new ArrayList<Zombie>();
            try{
                for(int index=0;index<3;index++){
                    var z=new net.minecraft.world.entity.monster.Husk(net.minecraft.world.entity.EntityType.HUSK,p.serverLevel());
                    z.setPos(p.position().add(index-1,0,2));z.setNoAi(true);z.setNoGravity(true);
                    if(!p.serverLevel().addFreshEntity(z))throw new AssertionError("spawn bystander");
                    nearby.add(z);
                }
                var witness=nearby.getFirst();
                SharedPerkEffects.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));snapshot(result,p,g,witness,now);
                result.getLast().put("@lock",String.valueOf(RollWorld.lock(p,g,true,witness.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize())!=null));
                SourceExpandedPerks.abilityUsed(p,"class",WeaponElement.ARC);
                tick(p,g,now,true);snapshot(result,p,g,witness,now);
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
                p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
                p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),300);
                var attack=ShotContext.capture(p,g);
                SourceExpandedPerks.shieldHit(p,attack,victim,true,true,false);
                WeaponPerkEvents.onKill(new LivingDeathEvent(victim,attack.damageSource(p.damageSources().playerAttack(p),true)));
                snapshot(result,p,g,witness,now);
            }finally{nearby.forEach(Zombie::discard);}
            victim.setHealth(1);
            victim.setData(ModAttachmentTypes.ARC_BLIND.get(),30);
            snapshot(result,p,g,victim,now);
            if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(g)){
                var meter=new net.minecraft.nbt.CompoundTag();meter.putFloat("heat",.85f);
                g.set(ModDataComponents.GUN_HEAT.get(),meter);
            }
            snapshot(result,p,g,victim,now);
            SourceExpandedPerks.orbPickup(p);snapshot(result,p,g,victim,now);
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION,30,1));
            victim.setAbsorptionAmount(5);snapshot(result,p,g,victim,now);
            p.setData(ModAttachmentTypes.AMPLIFIED.get(),100);p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION,30,2));
            p.setAbsorptionAmount(10);
            p.getPersistentData().putLong("d2_x_conductor",now+100);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            tick(p,g,now,true);snapshot(result,p,g,victim,now);
            com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.setRank(victim,com.atlanticpho.destiny2mod.difficulty.EnemyRank.BOSS);
            var damage=new net.neoforged.neoforge.common.damagesource.DamageContainer(
                    ShotContext.capture(p,g).damageSource(p.damageSources().playerAttack(p),false),10);
            var incoming=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(victim,damage);
            SourcePerkEffects.incoming(incoming);
            snapshot(result,p,g,victim,now);result.getLast().put("@bossDamage",String.valueOf(incoming.getAmount()));
            var salvo=ShotContext.capture(p,g);
            var data=GunDataAccess.gunData(g).orElseThrow();
            int bolts=data.getTimedVolley()!=null?data.getTimedVolley().projectileCount:Math.max(1,data.getBulletData().getBulletAmount());
            for(int index=0;index<bolts;index++)SourceExpandedPerks.hit(p,salvo.nextProjectile(),victim,false);
            snapshot(result,p,g,victim,now);
            if(SharedPerkEffects.type(g)==WeaponType.SWORD){
                var s=SharedPerkEffects.state(g);s.putBoolean("batch_x_powered_sword",true);s.putBoolean("batch_x_light_sword",true);g.set(ModDataComponents.PERK_ACTIVE.get(),s);
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
                SourceExpandedPerks.guardDamage(p,10,true,false);
                p.setHealth(p.getMaxHealth()*.5f);
                g.set(ModDataComponents.GUN_RESERVE.get(),0);
                for(int strike=0;strike<3;strike++){
                    ExoticSwordEffects.started(g,false,false,false,true);
                    var swing=ShotContext.capture(p,g);
                    ExoticSwordEffects.hit(p,swing);
                    ExoticSwordEffects.kill(p,swing);
                    SourceExpandedPerks.hit(p,ShotContext.capture(p,g),victim,false);
                }
            }
            snapshot(result,p,g,victim,now);
            p.setAbsorptionAmount(0);
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,30));
            RollEffects.breach(p);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,g),victim,false);
            snapshot(result,p,g,victim,now);
            g.set(ModDataComponents.GUN_AMMO.get(),0);
            p.getRandom().setSeed(4096);
            RollWorld.missed(p,ShotContext.capture(p,g));
            snapshot(result,p,g,victim,now);
            com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.freeze(victim,40,p);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,g),victim,false);
            snapshot(result,p,g,victim,now);
            if(result.size()!=phases.size())throw new AssertionError("phase count");
            return result;
        }finally{WeaponPerkEvents.clear(p);victim.discard();inv.clearContent();}
    }
    static void run(java.util.function.Supplier<ServerPlayer> players){
        var seen=new TreeSet<String>();
        var report=new StringBuilder("perk,weapon,column,"+String.join(",",phases)+"\n");
        var pools=new TreeMap<String,ResourceLocation>();
        for(var id:WeaponPerkRegistry.getPools().keySet())pools.put(id.getPath(),id);
        for(var entry:pools.entrySet()){
            var pool=WeaponPerkRegistry.getPools().get(entry.getValue());
            var name=entry.getKey();
            var item=name.equals("mindbendersambition")?ModRegistry.MINDBENDERS_GUN.get():
                    name.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(name).value();
            var base=new ItemStack(item);((GunItem)item).initializeStoredComponents(base);
            var cols=List.of(pool.trait1(),pool.trait2(),pool.origin());
            for(int col=0;col<cols.size();col++)for(var ref:cols.get(col)){
                var id=ref.contains(":")?ResourceLocation.parse(ref):ResourceLocation.fromNamespaceAndPath("destiny2mod",ref);
                if(!seen.add(id.getPath()))continue;
                try{
                    var neutral=exercise(players.get(),base,null,col);
                    var trial=exercise(players.get(),base,id,col);
                    report.append(id.getPath()).append(',').append(name).append(',').append(col);
                    for(int phase=0;phase<phases.size();phase++){
                        var a=neutral.get(phase);var b=trial.get(phase);
                        var keys=new TreeSet<>(a.keySet());keys.addAll(b.keySet());
                        keys.removeIf(k->Objects.equals(a.get(k),b.get(k)));
                        report.append(',').append(String.join("|",keys));
                    }
                    report.append('\n');
                }catch(Exception|AssertionError e){throw new AssertionError(name+" "+id,e);}
            }
        }
        // 115 packaged pools after replacing the legacy roll with inventory 951529995.
        if(seen.size()!=414)throw new AssertionError("unexpected trait count "+seen.size());
        try{java.nio.file.Files.writeString(java.nio.file.Path.of("perk-differential.csv"),report);}
        catch(java.io.IOException ex){throw new AssertionError(ex);}
    }
}
