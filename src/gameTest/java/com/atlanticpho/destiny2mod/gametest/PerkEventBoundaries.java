package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import static com.atlanticpho.destiny2mod.gametest.CollectionPerkProbe.gun;

final class PerkEventBoundaries {
    private static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    private static void tick(ServerPlayer p,ItemStack g,long now){
        var s=SourcePerkEffects.selected(g);
        SourceExpandedPerks.tick(p,g,s,now,g==p.getMainHandItem());
        g.set(ModDataComponents.PERK_ACTIVE.get(),s);
    }
    static void run(ServerPlayer p){
        var inv=p.getInventory();
        var now=p.level().getGameTime();
        var target=new Zombie(p.serverLevel());target.setPos(p.position().add(0,0,3));
        try{
            for(boolean plus:new boolean[]{false,true}){
                inv.clearContent();inv.selected=1;
                var hatch=gun(p,0,2558925366L,0,plus?102912326L:831391274L,0);
                inv.selected=0;
                var hatchShot=ShotContext.capture(p,hatch);
                for(int seed:new int[]{33,2048}){
                    int before=com.atlanticpho.destiny2mod.combat.RenegadesExotics.effects(p).threadlings();
                    p.getRandom().setSeed(seed);
                    SourceExpandedPerks.kill(p,hatchShot,target,true);
                    int after=com.atlanticpho.destiny2mod.combat.RenegadesExotics.effects(p).threadlings();
                    require(after-before==(plus&&seed==2048?2:1),"Hatchling weighted branch "+plus+"/"+seed+" got "+(after-before));
                }
                inv.selected=1;
                var aggregate=gun(p,0,1523151869L,0,plus?3192447905L:3764420437L,0);
                var agg=ShotContext.capture(p,aggregate);
                var dummy=new Zombie(p.serverLevel());
                dummy.setPos(p.position().add(0,0,2));
                var bridge=new com.atlanticpho.destiny2mod.combat.SourcePerkBridge();
                bridge.scorch(p,agg,dummy,5);
                require(bridge.debuffCount(dummy)==1,"weapon scorch");
                com.atlanticpho.destiny2mod.combat.SkillElementCombat.scorch(p,dummy,5,com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS);
                require(com.atlanticpho.destiny2mod.combat.SkillElementCombat.scorched(dummy)&&bridge.debuffCount(dummy)==1,"duplicate scorch");
                dummy.getPersistentData().putLong("batch_r_sever",now+1);
                require(bridge.debuffCount(dummy)==2,"sever missing");
                dummy.setData(ModAttachmentTypes.ARC_BLIND.get(),20);
                dummy.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,20));
                require(bridge.debuffCount(dummy)==4&&Math.abs(SourceExpandedPerks.damage(agg,dummy,false,now)-(plus?1.33:1.30))<1e-5,"aggregate limit");
                dummy.discard();
                var burst=gun(p,0,52683113L,plus?3914874605L:2289534249L,0,0);
                SourceExpandedPerks.reloaded(p,burst);
                require(!SharedPerkEffects.state(burst).contains("batch_r_blind"),"Burst requires a kill");
                var direct=ShotContext.capture(p,burst);
                SourceExpandedPerks.kill(p,direct,target,false);
                SourceExpandedPerks.reloaded(p,burst);
                long armed=now+(plus?140:120);
                require(SharedPerkEffects.state(burst).getLong("batch_r_blind")==armed,"burst duration");
                SourceExpandedPerks.hit(p,ExoticWeaponEffects.asSecondary(direct),target,false);
                require(SharedPerkEffects.state(burst).getLong("batch_r_blind")==armed,"splash consumed burst");
                SourceExpandedPerks.hit(p,direct,target,false);
                require(!SharedPerkEffects.state(burst).contains("batch_r_blind"),"direct hit did not consume burst");
                SourceExpandedPerks.reloaded(p,burst);
                require(!SharedPerkEffects.state(burst).contains("batch_r_blind"),"spent burst rearmed");
                var slice=gun(p,0,2558925366L,plus?3422796781L:923806249L,0,0);
                SourceExpandedPerks.abilityUsed(p,"class",WeaponElement.ARC);
                tick(p,slice,now);
                long end=now+(plus?180:160);
                require(SharedPerkEffects.state(slice).getLong("batch_r_slice")==end,"Slice while stowed");
                inv.selected=0;tick(p,slice,now);
                var shot=ShotContext.capture(p,slice);
                var dead=new Zombie(p.serverLevel());dead.setHealth(0);
                SourceExpandedPerks.hit(p,shot,dead,false);
                require(SharedPerkEffects.state(slice).getInt("batch_slice_count")==5,"lethal Slice");
                for(int i=1;i<=6;i++){
                    var zombie=new Zombie(p.serverLevel());
                    SourceExpandedPerks.hit(p,shot,zombie,false);
                    SourceExpandedPerks.hit(p,shot,zombie,false);
                    require((zombie.getPersistentData().getLong("batch_r_sever")>now)==(i<=5),"Slice limit "+i);
                    require(SharedPerkEffects.state(slice).getInt("batch_slice_count")==Math.max(0,5-i),"Slice repeats");
                }
                require(!SharedPerkEffects.state(slice).contains("batch_r_slice"),"spent Slice");
                var slide=gun(p,0,1851777734L,plus?2396422520L:2039302152L,0,0);
                p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active=true;tick(p,slide,now);
                p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active=false;
                var s=SharedPerkEffects.state(slide);
                require(SourceExpandedPerks.stat(slide,s,now,"155624089")== (plus?17:15)
                        &&SourceExpandedPerks.stat(slide,s,now,"943549884")== (plus?33:30)
                        &&SourceExpandedPerks.stat(slide,s,now+60,"155624089")==0,"Slideways channels");
                var transfer=gun(p,0,3366545721L,plus?2856365672L:2030760728L,0,0);
                var cooldown=ModAttachmentTypes.ABILITY_COOLDOWN.get();
                p.setData(cooldown,300);
                SourceExpandedPerks.guardDamage(p,10,false,true);
                require(p.getData(cooldown)==300,"Energy Transfer without guard");
                SourceExpandedPerks.guardDamage(p,10,true,true);
                require(p.getData(cooldown)<300,"Energy Transfer blocked");
                var genesis=gun(p,0,2884596447L,plus?1658784563L:3096702027L,0,0);
                int max=GunDataAccess.magazineSize(genesis);
                genesis.set(ModDataComponents.GUN_AMMO.get(),max+2);
                SourceExpandedPerks.shieldHit(p,ShotContext.capture(p,genesis),target,true,false,false);
                require(genesis.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==max+2,"Genesis removed overflow");
                var arsenal=gun(p,0,1168625549L,0,0,plus?1934285616L:566815328L);
                max=GunDataAccess.magazineSize(arsenal);
                arsenal.set(ModDataComponents.GUN_AMMO.get(),0);arsenal.set(ModDataComponents.GUN_RESERVE.get(),120);
                shot=ShotContext.capture(p,arsenal);
                SourceExpandedPerks.shieldHit(p,shot,target,false,false,false);
                require(arsenal.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==0,"Rasputin before break");
                SourceExpandedPerks.shieldHit(p,shot,target,false,true,false);
                require(arsenal.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==Math.ceil(max*(plus?.6:.5)),"Rasputin refill");
                require(!AmmoEconomy.infinite(GunDataAccess.ammoType(arsenal))
                        &&AmmoEconomy.count(arsenal)==120-arsenal.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),
                        "finite Rasputin reserve conservation");
                var quick=gun(p,0,1085743380L,plus?4096144819L:2360347339L,0,0);
                p.getPersistentData().remove("d2_x_impromptu_until");
                shot=ShotContext.capture(p,quick);
                SourceExpandedPerks.kill(p,shot,target,false);
                require(p.getPersistentData().getLong("d2_x_impromptu_until")==now+(plus?110:100),"ammo duration");
                SourceExpandedPerks.kill(p,shot,target,false);
                require(p.getPersistentData().getLong("d2_x_impromptu_until")==now+140,"ammo cap");
                var discord=gun(p,0,2274706510L,0,plus?906981559L:3978468247L,0);
                var other=gun(p,1,2558925366L,0,0,0);
                inv.selected=1;tick(p,discord,now);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,other),target,false);
                inv.selected=0;tick(p,discord,now);
                var active=SharedPerkEffects.state(discord);
                require(SourceExpandedPerks.stat(discord,active,now,"2714457168")==30
                        &&SourceExpandedPerks.stat(discord,active,now,"2715839340")==0,"Discord AE vs recoil");
                var roundA=ShotContext.capture(p,discord);
                var roundB=ShotContext.capture(p,discord);
                discord.set(ModDataComponents.GUN_AMMO.get(),0);
                SourceExpandedPerks.kill(p,roundA.nextProjectile(),target,false);
                require(discord.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)>0,"Discord first volley");
                discord.set(ModDataComponents.GUN_AMMO.get(),0);
                SourceExpandedPerks.kill(p,roundB.nextProjectile(),target,false);
                require(discord.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)>0,"Discord second volley");
                discord.set(ModDataComponents.GUN_AMMO.get(),0);
                SourceExpandedPerks.kill(p,roundA.nextProjectile(),target,false);
                require(discord.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==0,"Discord A-B-A double refund");
                int limit=GunDataAccess.magazineSize(discord);
                discord.set(ModDataComponents.GUN_AMMO.get(),limit+2);
                SharedPerkEffects.fired(p,discord);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,discord),target,false);
                require(discord.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==limit+2,"Discord trimmed overflow");
            }
        }finally{target.discard();inv.clearContent();WeaponPerkEvents.clear(p);com.atlanticpho.destiny2mod.combat.SourcePerkBridge.clear(p);}
    }
}
