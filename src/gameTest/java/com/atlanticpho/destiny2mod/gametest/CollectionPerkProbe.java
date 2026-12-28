package com.atlanticpho.destiny2mod.gametest;

import java.util.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;

/** Runs synchronously on the isolated integrated server. No desktop input or live save. */
final class CollectionPerkProbe {
    private static List<ResourceLocation> slot(long hash){
        return hash==0?List.of():List.of(ResourceLocation.fromNamespaceAndPath("destiny2mod","source_"+hash));
    }
    static ItemStack gun(ServerPlayer p,int index,long id,long first,long second,long origin){
        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_"+id));
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);
        var data=new WeaponPerkData(null,null,null,slot(first),0,slot(second),0,slot(origin),0,0,0,0,
            WeaponPerkData.MasterworkStat.STABILITY,List.of());
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),data);
        p.getInventory().setItem(index,stack);
        for(long plug:new long[]{first,second,origin})if(plug!=0)check(SharedPerkEffects.has(stack,"",plug),"Missing plug "+plug);
        return stack;
    }
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    private static int ammo(ItemStack stack){return stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);}
    private static void tick(ServerPlayer p,ItemStack gun,long now){
        var state=SourcePerkEffects.selected(gun);
        SourceExpandedPerks.tick(p,gun,state,now,p.getMainHandItem()==gun);
        gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    static void oldPools(ServerPlayer p,boolean enhanced,Zombie target,long now){
        var heat=gun(p,0,1419158093L,enhanced?1341464476L:307683764L,enhanced?3590359704L:1909124648L,0);
        tick(p,heat,now);
        var state=SharedPerkEffects.state(heat);
        float cold=SourceExpandedPerks.accuracy(heat,true);
        double range=SourceExpandedPerks.stat(heat,state,now,"1240592695");
        var meter=new net.minecraft.nbt.CompoundTag();meter.putFloat("heat",.85f);
        heat.set(ModDataComponents.GUN_HEAT.get(),meter);
        check(range>SourceExpandedPerks.stat(heat,state,now,"1240592695")
                &&cold<SourceExpandedPerks.accuracy(heat,true)
                &&SourceExpandedPerks.damage(ShotContext.capture(p,heat),target,false,now)>1,"old heat tiers");
        var cooled=gun(p,0,1419158093L,enhanced?2039482529L:3932949589L,enhanced?1523649716L:1890422124L,0);
        cooled.set(ModDataComponents.GUN_HEAT.get(),meter);
        SourceExpandedPerks.orbPickup(p);
        SourceExpandedPerks.elementalPickup(p);
        check(Math.abs(com.atlanticpho.destiny2mod.combat.HeatWeapons.state(cooled).heat()-(enhanced?.25f:.35f))<1e-5,"heat pickups");
        SharedPerkEffects.fired(p,cooled);
        var tap=SharedPerkEffects.state(cooled);
        check(SourceExpandedPerks.stat(cooled,tap,now,"155624089")>0&&SourceExpandedPerks.stat(cooled,tap,now+15,"155624089")==0,"tap trigger");
        var tool=gun(p,0,2819552809L,0,enhanced?332733060L:555281244L,0);
        SharedPerkEffects.fired(p,tool);
        var hit=ShotContext.capture(p,tool);
        WeaponPerkEvents.onHit(p,hit,target,true);
        WeaponPerkEvents.onHit(p,hit,target,true);
        var more=ShotContext.capture(p,tool);
        check(SharedPerkEffects.state(tool).getInt("batch_x_instrument")==1
                &&SourceExpandedPerks.damage(more,target,true,now)>SourceExpandedPerks.damage(more,target,false,now),"precision instrument");
        for(long hash:new long[]{2819552809L,1346714574L}){
            var risk=gun(p,0,hash,0,enhanced?2799030358L:2109543898L,0);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,risk),target,false);
            float buff=SourceExpandedPerks.damage(ShotContext.capture(p,risk),target,false,now);
            SourceExpandedPerks.skillHit(p,com.atlanticpho.destiny2mod.item.GunDataAccess.element(risk),"grenade",true);
            check(buff>1&&SourceExpandedPerks.damage(ShotContext.capture(p,risk),target,false,now)>buff,"desperate "+hash);
        }
        var wilt=gun(p,0,2873508409L,0,enhanced?2813913866L:1464081238L,0);
        SourceExpandedPerks.kill(p,ShotContext.capture(p,wilt),target,true);
        check(SharedPerkEffects.state(wilt).getLong("batch_x_withering_until")==now+(enhanced?60:80),"weaken cooldown");
        var rapid=gun(p,0,3824673936L,2578928835L,0,0);
        SharedPerkEffects.hit(p,ShotContext.capture(p,rapid),true);
        check(SharedPerkEffects.state(rapid).getInt("rapid")==1,"rapid hit alias");
        var firefly=gun(p,0,347366834L,1561789734L,0,0);
        SharedPerkEffects.kill(p,ShotContext.capture(p,firefly),true);
        check(SharedPerkEffects.state(firefly).getLong("firefly_until")>now,"firefly alias");
        check(PerkBallistics.payload(gun(p,0,3388655311L,enhanced?1551736345L:3365897133L,0,0)),"arrow payload");
    }
    static List<String> run(ServerPlayer p){
        var passed=new ArrayList<String>();
        p.getInventory().selected=0;
        var target=new Zombie(p.serverLevel());
        long now=p.level().getGameTime();
        try{
            for(boolean enhanced:new boolean[]{false,true}){
                long plug=enhanced?1563455254L:3418782618L;
                var gun=gun(p,0,1346714574L,plug,0,0);
                gun.set(ModDataComponents.GUN_RESERVE.get(),6);
                for(int i=4;i>=0;i--){
                    gun.set(ModDataComponents.GUN_AMMO.get(),i);
                    SharedPerkEffects.fired(p,gun);
                    var shot=ShotContext.capture(p,gun);
                    WeaponPerkEvents.onHit(p,shot,target,false);
                    WeaponPerkEvents.onHit(p,shot,target,false);
                }
                int expected=enhanced?4:3;
                check(ammo(gun)==expected&&AmmoEconomy.count(gun)==6-expected,"rewind duplicate/reserve "+ammo(gun)+"/"+AmmoEconomy.count(gun));
                gun.set(ModDataComponents.GUN_RESERVE.get(),1);
                gun.set(ModDataComponents.GUN_AMMO.get(),1);
                SharedPerkEffects.fired(p,gun);
                var old=ShotContext.capture(p,gun);
                WeaponPerkEvents.onHit(p,old,target,false);
                gun.set(ModDataComponents.GUN_AMMO.get(),0);
                SharedPerkEffects.fired(p,gun);
                SourceExpandedPerks.emptyMagazine(gun);
                check(ammo(gun)==1&&AmmoEconomy.count(gun)==0,"final miss");
                SharedPerkEffects.reloaded(p,gun);
                gun.set(ModDataComponents.GUN_AMMO.get(),0);
                gun.set(ModDataComponents.GUN_RESERVE.get(),2);
                WeaponPerkEvents.onHit(p,old,target,false);
                SourceExpandedPerks.emptyMagazine(gun);
                check(ammo(gun)==0&&AmmoEconomy.count(gun)==2,"late hit after reload");
                passed.add(plug+" duplicate hits, reserves, miss and reload");
                var forge=gun(p,0,3326135421L,enhanced?4096144819L:2360347339L,0,enhanced?2034764268L:2327629476L);
                var other=gun(p,1,52683113L,0,0,2327629476L);
                gun(p,12,52683113L,0,0,2327629476L);
                tick(p,forge,now);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,forge),target,false);
                tick(p,forge,now);
                check(SourceExpandedPerks.ammoCredit(p)==0&&SourceExpandedPerks.impromptuPercent(p,AmmoType.SPECIAL)==15
                        &&SourceExpandedPerks.impromptuPercent(p,AmmoType.HEAVY)==10,"impromptu meters or premature forge");
                check(SourceExpandedPerks.damage(ShotContext.capture(p,forge),target,false,now)==1,"forge before draw");
                p.getInventory().selected=1;WeaponPerkEvents.weaponChanged(p);tick(p,forge,now);tick(p,other,now);
                p.getInventory().selected=0;tick(p,other,now);tick(p,forge,now);
                var shot=ShotContext.capture(p,forge);
                check(SourceExpandedPerks.ammoCredit(p)==(enhanced?3:2),"equipped forge count");
                check(SourceExpandedPerks.damage(shot,target,false,now)>1&&SourceExpandedPerks.damage(shot,p,false,now)==1,"forge noncombatant");
                check(SharedPerkEffects.reloadScalar(forge)<1&&SourceExpandedPerks.damage(shot,target,false,now+200)==1,"forge reload/expiry");
                passed.add("forge and impromptu "+enhanced+" ready, equipped count, ammo, reload, PvE only, expiry");
                var protocol=gun(p,0,424291879L,0,0,enhanced?1513240263L:1489048135L);
                SourceExpandedPerks.abilityUsed(p,"grenade",WeaponElement.SOLAR,true);
                var s=SharedPerkEffects.state(protocol);
                check(s.getInt("batch_x_protocol")==2,"healing grenade");
                SourceExpandedPerks.skillHit(p,WeaponElement.SOLAR,"grenade",true);
                s=SharedPerkEffects.state(protocol);
                check(SourceExpandedPerks.stat(protocol,s,now,"155624089")== (enhanced?36:30)
                    &&SourceExpandedPerks.flinch(protocol)<1&&SharedPerkEffects.reloadScalar(protocol)<1&&SourceExpandedPerks.time(protocol,s,"reload",now+160)==1,"protocol");
                passed.add("protocol "+enhanced+" healing, kill, stability, reload, expiry");
                p.getInventory().clearContent();SourceExpandedPerks.clear(p);
            }
            for(boolean enhanced:new boolean[]{false,true}){
                var cascade=gun(p,2,4248569242L,0,enhanced?331667533L:3751912585L,0);
                var rifle=gun(p,0,4153087276L,0,0,0);
                rifle.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.AUTO_RIFLE);
                var bow=gun(p,1,3388655311L,0,0,0);
                bow.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.BOW);
                SourceExpandedPerks.hit(p,ShotContext.capture(p,rifle),target,true);
                p.getInventory().selected=1;
                SourceExpandedPerks.hit(p,ShotContext.capture(p,bow),target,true);
                check(!SharedPerkEffects.state(cascade).contains("batch_x_cascade_ready_until"),"cross-gun precision carry");
                SourceExpandedPerks.hit(p,ShotContext.capture(p,bow),target,true);
                p.getInventory().selected=2;
                tick(p,cascade,now);
                check(SourceExpandedPerks.fireInterval(cascade)<1,"Cascade Point on draw");
                tick(p,cascade,now+(enhanced?55:50));
                check(SourceExpandedPerks.fireInterval(cascade)==1,"Cascade Point expiry");
                passed.add("Cascade Point "+enhanced+" mixed-source rejection, bow pair, draw and expiry");
                p.getInventory().clearContent();p.getInventory().selected=0;
                var ikelos=gun(p,0,1731355324L,0,0,enhanced?1934285616L:566815328L);
                ikelos.set(ModDataComponents.GUN_AMMO.get(),0);
                int cap=GunDataAccess.magazineSize(ikelos);
                boolean infinite=AmmoEconomy.infinite(GunDataAccess.ammoType(ikelos));
                if(!infinite)ikelos.set(ModDataComponents.GUN_RESERVE.get(),cap);
                var fired=ShotContext.capture(p,ikelos);
                SourceExpandedPerks.shieldHit(p,fired,target,false,false,false);
                check(ammo(ikelos)==0,"intact shield");
                SourceExpandedPerks.shieldHit(p,fired,target,false,true,false);
                int expectedRefill=(int)Math.ceil(cap*(enhanced?.6:.5));
                check(ammo(ikelos)==expectedRefill&&AmmoEconomy.count(ikelos)==(infinite?Integer.MAX_VALUE:cap-expectedRefill),
                        "shield break "+ammo(ikelos)+"/"+AmmoEconomy.count(ikelos)+" expected "+expectedRefill);
                var high=gun(p,0,4153087276L,enhanced?1771736209L:3828510309L,enhanced?2140591236L:2319119708L,0);
                var harmony=gun(p,1,424291879L,0,enhanced?2748801589L:438098033L,0);
                tick(p,high,now);
                SharedPerkEffects.fired(p,high);
                var direct=ShotContext.capture(p,high);
                target.setPos(p.getX(),p.getY(),p.getZ());
                check(SourceExpandedPerks.damage(direct,target,false,now)==1,"flat high ground");
                target.setPos(p.getX(),p.getY()-2,p.getZ());
                check(SourceExpandedPerks.damage(direct,target,false,now)==1.15f,"elevated attack");
                WeaponPerkEvents.onHit(p,direct,target,false);
                WeaponPerkEvents.onHit(p,direct,target,false);
                check(SharedPerkEffects.state(high).getInt("batch_x_enlightened")==1&&SharedPerkEffects.time(high,"draw")<1,"enlightened duplicate");
                check(SourceExpandedPerks.damage(ShotContext.capture(p,harmony),target,false,now)==1,"harmony before kill");
                SourceExpandedPerks.kill(p,direct,target,false);
                check(SourceExpandedPerks.damage(ShotContext.capture(p,harmony),target,false,now)==1,"stowed Harmony");
                p.getInventory().selected=1;
                tick(p,harmony,now+59);
                var swapped=ShotContext.capture(p,harmony);
                int duration=enhanced?160:140;
                check(SourceExpandedPerks.damage(swapped,target,false,now+59+duration-1)==1.2f
                        &&SourceExpandedPerks.damage(swapped,target,false,now+59+duration)==1,"Harmony duration starts at draw");
                check(SourceExpandedPerks.stat(harmony,SharedPerkEffects.state(harmony),now+59,"943549884")==15,"Harmony handling");
                p.getInventory().selected=0;
                tick(p,harmony,now+60);
                var late=gun(p,1,424291879L,0,enhanced?2748801589L:438098033L,0);
                SourceExpandedPerks.kill(p,direct,target,false);
                p.getInventory().selected=1;
                tick(p,late,now+60);
                check(SourceExpandedPerks.damage(ShotContext.capture(p,late),target,false,now+60)==1,"late Harmony draw");
                p.getInventory().selected=0;
                passed.add("shield break, high ground, enlightened duplicate, harmony "+enhanced);
                p.getInventory().clearContent();SourceExpandedPerks.clear(p);
            }
            var tri=gun(p,0,1094998581L,0,4290541820L,0);
            tri.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.ARC);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,tri),target,false);
            SourceExpandedPerks.skillHit(p,WeaponElement.SOLAR,"grenade",true);
            check(SourceExpandedPerks.damage(ShotContext.capture(p,tri),target,false,now+150)==1.15f,"tricorn first tier");
            SourceExpandedPerks.skillHit(p,WeaponElement.ARC,"melee",true);
            var shot=ShotContext.capture(p,tri);
            check(SourceExpandedPerks.damage(shot,target,false,now+210)==1.5f&&SourceExpandedPerks.damage(shot,target,false,now+220)==1,"tricorn second tier");
            passed.add("4290541820 mismatched grenade, matched melee, expiry");
            for(boolean enhanced:List.of(false,true)){
                var dragon=gun(p,0,4153087276L,0,0,enhanced?73373563L:3978094547L);
                float hp=p.getHealth();
                try{
                    dragon.set(ModDataComponents.GUN_AMMO.get(),0);
                    dragon.set(ModDataComponents.GUN_RESERVE.get(),4);
                    p.setHealth(2);tick(p,dragon,now);
                    check(ammo(dragon)==4&&AmmoEconomy.count(dragon)==0&&SourceExpandedPerks.range(dragon)>1&&SourceExpandedPerks.chargeScale(dragon)<1,"dragon "+ammo(dragon)+" reserve "+AmmoEconomy.count(dragon)+" range "+SourceExpandedPerks.range(dragon));
                    dragon.set(ModDataComponents.GUN_AMMO.get(),0);dragon.set(ModDataComponents.GUN_RESERVE.get(),2);
                    tick(p,dragon,now+1);
                    check(ammo(dragon)==0,"dragon retrigger");
                    p.setHealth(hp);tick(p,dragon,now+2);
                    dragon.set(ModDataComponents.GUN_RESERVE.get(),0);p.setHealth(2);tick(p,dragon,now+3);
                    check(ammo(dragon)==0,"dragon generated ammo without reserves");
                    tick(p,dragon,now+190);check(SourceExpandedPerks.range(dragon)==1,"dragon expiry");
                }finally{p.setHealth(hp);}
                var salvage=gun(p,0,4153087276L,0,enhanced?1164602481L:3993379141L,0);
                salvage.set(ModDataComponents.GUN_AMMO.get(),0);
                salvage.set(ModDataComponents.GUN_RESERVE.get(),18);
                for(int i=0;i<12;i++){
                    SharedPerkEffects.fired(p,salvage);
                    var round=ShotContext.capture(p,salvage);
                    WeaponPerkEvents.onHit(p,round,target,false);
                    WeaponPerkEvents.onHit(p,round,target,false);
                }
                check(ammo(salvage)>0&&ammo(salvage)+AmmoEconomy.count(salvage)==18,"deconstruct refill");
                var orb=gun(p,0,4153087276L,0,enhanced?984655331L:243981275L,0);
                target.setPos(p.position());
                var level=p.serverLevel();
                var box=p.getBoundingBox().inflate(3);
                var type=com.atlanticpho.destiny2mod.armor.OrbOfPower.class;
                var existing=level.getEntitiesOfClass(type,box);
                for(int i=0;i<25;i++){
                    SharedPerkEffects.fired(p,orb);
                    WeaponPerkEvents.onHit(p,ShotContext.capture(p,orb),target,false);
                }
                var spawned=level.getEntitiesOfClass(type,box);
                spawned.removeAll(existing);
                check(spawned.size()==1,"orb cooldown "+spawned.size());
                spawned.forEach(it->it.discard());
                var lock=gun(p,0,3326135421L,0,enhanced?2939589096L:365154968L,0);
                SharedPerkEffects.fired(p,lock);
                var single=ShotContext.capture(p,lock);
                WeaponPerkEvents.onHit(p,single,target,false);
                SharedPerkEffects.fired(p,lock);
                var follow=ShotContext.capture(p,lock);
                check(SourceExpandedPerks.damage(follow,target,false,now)>SourceExpandedPerks.damage(follow,new Zombie(level),false,now),"target lock");
                SourceExpandedPerks.reloaded(p,lock);
                check(SourceExpandedPerks.damage(ShotContext.capture(p,lock),target,false,now)==1f,"target lock reset");
                var shift=gun(p,0,1271275406L,0,enhanced?4065965131L:654512643L,0);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,shift),target,false);
                SourceExpandedPerks.reloaded(p,shift);
                check(SourceExpandedPerks.damage(ShotContext.capture(p,shift),target,false,now)>1,"shift reload");
                var success=gun(p,0,1094998581L,enhanced?617966211L:2652708987L,0,0);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,success),target,false);
                check(SourceExpandedPerks.chargeScale(success)<1,"charge speed");
                var slick=gun(p,0,2302346155L,0,enhanced?1942880504L:1821614984L,0);
                var stateSlick=SharedPerkEffects.state(slick);
                check(SourceExpandedPerks.stat(slick,stateSlick,now,"943549884")>0
                     &&SourceExpandedPerks.stat(slick,stateSlick,now,"1345609583")<0,"slickdraw tradeoff");
                var lone=gun(p,0,52683113L,enhanced?2073244114L:2579169598L,0,0);
                tick(p,lone,now);
                var loneState=SharedPerkEffects.state(lone);
                check(loneState.getBoolean("batch_x_alone")&&SourceExpandedPerks.time(lone,loneState,"aim",now)<1
                     &&SourceExpandedPerks.stat(lone,loneState,now,"2715839340")>=10,"lone wolf");
                var kinetic=gun(p,0,52683113L,enhanced?1549370717L:3891536761L,0,0);
                for(int i=0;i<(enhanced?11:12);i++){
                    SharedPerkEffects.fired(p,kinetic);
                    var round=ShotContext.capture(p,kinetic);
                    WeaponPerkEvents.onHit(p,round,target,false);
                    WeaponPerkEvents.onHit(p,round,target,false);
                    boolean fired=SharedPerkEffects.state(kinetic).getLong("batch_x_tremors_until")>now;
                    check(fired==(i==(enhanced?10:11)),"kinetic tremors shot "+i);
                }
                var both=gun(p,0,3885259140L,enhanced?2613226185L:4019266109L,enhanced?2562668800L:3324494224L,0);
                var grenade=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GRENADE_COOLDOWN.get();
                int remaining=p.getData(grenade);
                try{
                    p.setData(grenade,500);
                    SourceExpandedPerks.elementalPickup(p);
                    check(SharedPerkEffects.state(both).getLong("batch_x_collective_until")==now+160&&SharedPerkEffects.state(both).getLong("batch_x_demolition_until")==now+160,"double pickup");
                    SourceExpandedPerks.elementalPickup(p);
                    SourceExpandedPerks.elementalPickup(p);
                    check(SharedPerkEffects.state(both).getLong("batch_x_collective_until")==now+320&&SharedPerkEffects.state(both).getLong("batch_x_demolition_until")==now+320,"pickup cap");
                    SharedPerkEffects.fired(p,both);
                    var firstShot=ShotContext.capture(p,both);
                    check(SourceExpandedPerks.damage(firstShot,target,false,now)==1.3f,"pickup damage");
                    SharedPerkEffects.fired(p,both);
                    var nextShot=ShotContext.capture(p,both);
                    WeaponPerkEvents.onHit(p,nextShot,target,false);
                    int once=p.getData(grenade);
                    WeaponPerkEvents.onHit(p,nextShot,target,false);
                    check(once<500&&p.getData(grenade)==once,"pellet duplicate "+once);
                    WeaponPerkEvents.onHit(p,firstShot,target,false);
                    check(p.getData(grenade)<once,"out of order refund");
                    tick(p,both,now+321);
                    check(SourceExpandedPerks.damage(ShotContext.capture(p,both),target,false,now+321)==1,"pickup expiry");
                }finally{p.setData(grenade,remaining);}
                var loose=gun(p,0,4153087276L,enhanced?561986700L:1119449540L,0,0);
                com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityJolt(p,new Zombie(p.serverLevel()));
                var looseState=SharedPerkEffects.state(loose);
                long end=now+(enhanced?110:90);
                check(SourceExpandedPerks.stat(loose,looseState,end-1,"4188031367")==50
                    &&SourceExpandedPerks.stat(loose,looseState,end-1,"1345609583")==20
                    &&SourceExpandedPerks.stat(loose,looseState,end,"4188031367")==0,"loose change");
                var closing=gun(p,0,2531614757L,0,enhanced?3955464425L:1194056669L,0);
                closing.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(closing));
                tick(p,closing,now);
                var base=SharedPerkEffects.state(closing);
                double full=SourceExpandedPerks.stat(closing,base,now,"943549884");
                float cone=SourceExpandedPerks.accuracy(closing,true);
                closing.set(ModDataComponents.GUN_AMMO.get(),1);
                check(SourceExpandedPerks.stat(closing,base,now,"943549884")>full
                    &&SourceExpandedPerks.stat(closing,base,now,"1240592695")>0
                    &&SourceExpandedPerks.accuracy(closing,true)<cone,"closing time");
                var capacitor=gun(p,0,2302346155L,0,enhanced?711234314L:3511092054L,0);
                var key=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_LOADOUT.get();
                var oldLoadout=p.getData(key);
                try{
                    for(var branch:com.atlanticpho.destiny2mod.ability.GuardianElement.values()){
                        p.setData(key,com.atlanticpho.destiny2mod.ability.GuardianLoadout.empty(oldLoadout.guardianClass(),branch));
                        tick(p,capacitor,now);
                        var state=SharedPerkEffects.state(capacitor);
                        String stat=switch(branch){
                            case ARC->"943549884";case VOID->"155624089";case SOLAR->"4188031367";case STRAND->"2714457168";case STASIS->"2715839340";
                            default->"";
                        };
                        for(String test:List.of("943549884","155624089","4188031367","2715839340","2714457168"))
                            check((SourceExpandedPerks.stat(capacitor,state,now,test)>0)==stat.equals(test),"capacitor "+branch+" "+test);
                    }
                }finally{p.setData(key,oldLoadout);}
                var start=gun(p,0,2274706510L,enhanced?834262328L:1754714824L,0,0);
                var slide=p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SLIDE_STATE.get());
                boolean sprinting=p.isSprinting(),active=slide.active;
                try{
                    slide.active=true;
                    tick(p,start,now);
                    check(SourceExpandedPerks.chargeScale(start)==1,"kickstart without sprint");
                    slide.active=false;p.setSprinting(true);
                    for(int n=1;n<=30;n++)tick(p,start,now+n);
                    p.setSprinting(false);slide.active=true;tick(p,start,now+31);
                    check(SourceExpandedPerks.chargeScale(start)<1&&SourceExpandedPerks.damage(ShotContext.capture(p,start),target,false,now+31)>1,"kickstart slide");
                    tick(p,start,now+(enhanced?55:51));
                    check(SourceExpandedPerks.chargeScale(start)==1,"kickstart duration");
                }finally{slide.active=active;p.setSprinting(sprinting);}
                var unstable=gun(p,0,1346714574L,enhanced?1926441324L:2048641572L,0,0);
                var bystander=new Zombie(p.serverLevel());
                bystander.setNoAi(true);
                bystander.setPos(p.getX()+2,p.getY()+6,p.getZ());
                var center=new Zombie(p.serverLevel());center.setPos(p.getX(),p.getY()+6,p.getZ());
                p.serverLevel().addFreshEntity(bystander);
                try{
                    SourceExpandedPerks.kill(p,ShotContext.capture(p,unstable),center,false);
                    check(com.atlanticpho.destiny2mod.combat.SkillElementCombat.volatileMarked(bystander)
                        &&p.getPersistentData().getLong("d2_x_volatile_rounds")==now+(enhanced?80:60),"destabilizing");
                }finally{bystander.discard();p.getPersistentData().remove("d2_x_volatile_rounds");}
                oldPools(p,enhanced,target,now);
                passed.add("old and current pools: fine tuning, thermal, cooling, tap, instrument, desperate, withering and reissues enhanced="+enhanced);
                passed.add("capacitor branches, kickstart slide, destabilizing enhanced="+enhanced);
                passed.add("collective damage + grenade, pellet and delayed impact, loose change, closing time enhanced="+enhanced);
                passed.add("dragon, deconstruct, attrition orbs, target lock, shift, successful warmup, slickdraw, lone wolf, kinetic tremors enhanced="+enhanced);
            }
            passed.addAll(RollCoverageProbe.run(p));
            return passed;
        }finally{p.getInventory().clearContent();SourceExpandedPerks.clear(p);}
    }
}
