package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import static com.atlanticpho.destiny2mod.gametest.CollectionPerkProbe.gun;

/** Assert the consumer after activation, including the first invalid tick and duplicate delivery. */
final class PerkOutcomes {
    private static void check(boolean valid,String msg){if(!valid)throw new AssertionError(msg);}
    private static void close(double got,double expected,String key){
        check(Math.abs(got-expected)<.0001,key+" got "+got+", expected "+expected);
    }
    static void charge(ServerPlayer p,ItemStack gun){
        aim(p,true);
        try{
            var held=java.util.List.of(gun);
            for(int i=1;i<=36;i++){
                HeatWeapons.tick(p,held);RenegadesExotics.charge(p,held);
                close(RenegadesExotics.heirloomTier(RenegadesExotics.aimCharge(gun)),i<10?0:i<24?1:i<36?2:3,"ADS tier "+i);
                close(HeatWeapons.state(gun).heat(),i*.0015,"charge heat "+i);
            }
        }finally{aim(p,false);}
    }
    private static void aim(ServerPlayer p,boolean value){
        ModSyncedEntityData.IS_AIMING_KEY.setValue(p,value);
        ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,value?1f:0f);
    }
    private static void tick(ServerPlayer p,ItemStack g,long time,boolean held){
        var s=SourcePerkEffects.selected(g);
        SourceExpandedPerks.tick(p,g,s,time,held);
        g.set(ModDataComponents.PERK_ACTIVE.get(),s);
    }
    private static float punch(ServerPlayer p,Zombie z){
        var event=new LivingIncomingDamageEvent(z,new DamageContainer(p.damageSources().playerAttack(p),10));
        RollWorld.incoming(event);return event.getAmount();
    }
    private static void pellets(ServerPlayer p,ItemStack g,Zombie z,Zombie other,boolean plus){
        var shot=ShotContext.capture(p,g);
        int need=plus?10:12;
        if(plus)SourceExpandedPerks.hit(p,shot.nextProjectile(),other,false);
        for(int i=1;i<need;i++){
            var pellet=shot.nextProjectile();
            SourceExpandedPerks.hit(p,pellet,z,false);
            SourceExpandedPerks.hit(p,pellet,z,false);
        }
        close(punch(p,z),10,"incomplete spread");
        SourceExpandedPerks.hit(p,shot.nextProjectile(),z,false);
        check(SharedPerkEffects.state(g).getLong("batch_r_punch")==p.level().getGameTime()+60,"three second window");
    }
    static void exercise(ServerPlayer p){
        var inv=p.getInventory();long now=p.level().getGameTime();
        var target=new Zombie(p.serverLevel());var other=new Zombie(p.serverLevel());
        target.setPos(p.position().add(0,0,5));other.setPos(p.position().add(1,0,5));
        try{
            for(boolean plus:new boolean[]{false,true}){
                inv.clearContent();inv.selected=0;aim(p,false);
                var slug=gun(p,0,1168625549L,0,plus?788178929L:2679249093L,0);
                tick(p,slug,now,true);
                pellets(p,slug,target,other,plus);
                close(punch(p,target),25,"shotgun punch");close(punch(p,target),10,"consumed punch");
                pellets(p,slug,target,other,plus);
                inv.selected=1;tick(p,slug,now,false);inv.selected=0;
                close(punch(p,target),10,"stow removes punch");

                var sword=gun(p,0,2490460292L,plus?2581144697L:4132187021L,0,0);
                var a=gun(p,1,1523151869L,0,0,0);var b=gun(p,2,1168625549L,0,0,0);
                a.set(ModDataComponents.GUN_RESERVE.get(),0);b.set(ModDataComponents.GUN_RESERVE.get(),0);
                var sw=SourcePerkEffects.selected(sword);
                sw.putBoolean("batch_x_light_sword",true);sword.set(ModDataComponents.PERK_ACTIVE.get(),sw);
                for(int i=0;i<3;i++){
                    var attack=ShotContext.capture(p,sword);
                    SourceExpandedPerks.hit(p,attack,target,false);SourceExpandedPerks.hit(p,attack,other,false);
                    if(i==0)close(SharedPerkEffects.state(sword).getLong("batch_r_edge")-now,plus?40:30,"harvest window");
                    for(var item:java.util.List.of(a,b))close(AmmoEconomy.count(item),i==2?Math.ceil(AmmoEconomy.cap(item)*.025):0,"split harvest");
                }

                inv.clearContent();
                var box=gun(p,0,1271275406L,0,plus?23371658L:2551157718L,0);
                aim(p,true);
                var state=SourcePerkEffects.selected(box);state.putBoolean("aim",true);box.set(ModDataComponents.PERK_ACTIVE.get(),state);
                int delay=plus?28:30;
                tick(p,box,now,true);tick(p,box,now+delay-1,true);
                close(SharedPerkEffects.aimAssistFalloff(box),1,"early box");
                tick(p,box,now+delay,true);
                close(SharedPerkEffects.aimAssistFalloff(box),1.1,"box falloff");
                SharedPerkEffects.fired(p,box);
                var round=ShotContext.capture(p,box);
                close(SourceExpandedPerks.damage(round,target,true,now),1.35,"box precision");
                close(SourceExpandedPerks.damage(round,target,false,now),1,"box body");
                SharedPerkEffects.fired(p,box);
                close(SourceExpandedPerks.damage(ShotContext.capture(p,box),target,true,now),1,"box spent");
                for(long hash:plus?new long[]{3974407819L}:new long[]{2866798147L,777589556L}){
                    var focus=gun(p,0,hash==777589556L?1983149589L:2302346155L,hash,0,0);
                    int hold=plus?18:20;
                    aim(p,true);tick(p,focus,now,true);tick(p,focus,now+hold-1,true);
                    close(SourceExpandedPerks.flinch(focus),1,"flinch before");
                    tick(p,focus,now+hold,true);close(SourceExpandedPerks.flinch(focus),.65,"flinch after");
                    aim(p,false);tick(p,focus,now+hold+1,true);close(SourceExpandedPerks.flinch(focus),1,"flinch released");
                }
                var moving=gun(p,0,1501688142L,plus?2717805783L:588594999L,0,0);
                p.setSprinting(false);
                var speed=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
                var key=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","source_movement_perks");
                for(boolean scoped:new boolean[]{false,true,false}){
                    aim(p,scoped);SharedPerkEffects.tick(new PlayerTickEvent.Post(p));
                    close(SharedPerkEffects.state(moving).getDouble("stat_1345609583"),scoped?(plus?11:10):0,"moving target");
                    double ads=SharedPerkEffects.type(moving)==WeaponType.SIDEARM?.85:.75;
                    var bonus=speed.getModifier(key);
                    close(bonus==null?0:bonus.amount(),scoped?.1*(1-ads)/ads:0,"movement attribute");
                }
                var fuse=gun(p,0,3591141932L,plus?2613226185L:4019266109L,0,0);
                var cd=ModAttachmentTypes.GRENADE_COOLDOWN.get();p.setData(cd,900);
                SourceExpandedPerks.elementalPickup(p,WeaponElement.ARC);
                close(SharedPerkEffects.state(fuse).getLong("batch_x_demolition_until")-now,160,"first trace");
                SourceExpandedPerks.elementalPickup(p,WeaponElement.STASIS);
                close(SharedPerkEffects.state(fuse).getLong("batch_x_demolition_until")-now,240,"extend shard");
                SourceExpandedPerks.elementalPickup(p,WeaponElement.VOID);
                close(SharedPerkEffects.state(fuse).getLong("batch_x_demolition_until")-now,320,"breach cap");
                SharedPerkEffects.fired(p,fuse);var shot=ShotContext.capture(p,fuse);
                var first=shot.nextProjectile();
                SourceExpandedPerks.hit(p,first,target,false);int once=p.getData(cd);
                SourceExpandedPerks.hit(p,first,target,false);check(p.getData(cd)==once&&once<900,"one bolt once");
                SourceExpandedPerks.hit(p,shot.nextProjectile(),target,false);check(p.getData(cd)<once,"next bolt");
                var rocket=gun(p,0,1851777734L,0,plus?2275087323L:3194351027L,0);
                var raw=launch(p,rocket);SourceExpandedPerks.orbPickup(p);
                SharedPerkEffects.fired(p,rocket);
                var active=launch(p,rocket);
                close(active.directDamage()/raw.directDamage(),1.25,"explosive light direct");
                close(active.blastDamage()/raw.blastDamage(),1.25,"explosive light blast");
                close(active.radius()/raw.radius(),1.5,"explosive light radius");
                SharedPerkEffects.fired(p,rocket);
                close(launch(p,rocket).blastDamage(),raw.blastDamage(),"spent orb");
            }
        }finally{aim(p,false);target.discard();other.discard();WeaponPerkEvents.clear(p);inv.clearContent();}
    }
    private static MountaintopGrenade.Ballistics launch(ServerPlayer p,ItemStack gun){
        var projectile=MountaintopGrenade.launch(p,gun,ShotContext.capture(p,gun));
        try{return projectile.ballistics();}finally{projectile.discard();}
    }
}
