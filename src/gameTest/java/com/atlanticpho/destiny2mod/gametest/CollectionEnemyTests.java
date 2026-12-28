package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.ability.GuardianLoadout;
import com.atlanticpho.destiny2mod.ability.StasisPassives;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.perk.*;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_lament_instances") @PrefixGameTestTemplate(false)
public final class CollectionEnemyTests {
    private static net.minecraft.world.item.ItemStack fixed(net.minecraft.server.level.ServerPlayer p,long id){
        var g=new net.minecraft.world.item.ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.GENERATED_GUNS.get("weapon_"+id).value());
        ((GunItem)g.getItem()).initializeStoredComponents(g);ShotContext.ensureWeaponId(g);
        p.getInventory().setItem(0,g);return g;
    }
    @GameTest(template="empty") public static void immutableConeAndIntrinsicOwners(GameTestHelper h){
        var player=shooter(h);var sphere=fixed(player,1363238943L);
        var judgment=fixed(player,4103414242L);
        var foreign=fixed(player,2819552809L);
        var k=ModDataComponents.WEAPON_PERK_DATA.get();
        foreign.set(k,sphere.get(k));
        if(SourceEffigyOrbCombat.transmutation(ShotContext.capture(player,foreign)))throw new AssertionError("foreign orb");
        foreign.set(k,judgment.get(k));
        if(SourceDivinityCombat.judgment(foreign))throw new AssertionError("foreign judgment");
        var gun=fixed(player,2819552809L);
        var shot=ShotContext.capture(player,gun);shot.sampleDispersion(player,gun);
        var up=new Vec3(0,5,0);
        var ray=shot.projectile().direct(up);
        var child=shot.nextProjectile();child.sampleDispersion(player,gun);
        if(!shot.projectile().hasDispersion()||!ray.equals(child.projectile().direct(up))||
                Math.abs(ray.length()-5)>1e-7)throw new AssertionError("volley axis");
        var offset=new WeaponAccuracy.Offset(.05,1.7);
        if(Math.abs(offset.apply(up).dot(up)/25-Math.cos(.05))>1e-7)throw new AssertionError("vertical cone");
        var hip=fixed(player,70083888L);
        var grip=net.minecraft.resources.ResourceLocation.parse("destiny2mod:source_1866048759");
        hip.set(k,new com.atlanticpho.destiny2mod.component.WeaponPerkData(null,null,null,java.util.List.of(grip),0,
                java.util.List.of(),0,java.util.List.of(),0,0,0,0,
                com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.STABILITY,java.util.List.of()));
        SharedPerkEffects.fired(player,hip);
        var accepted=ShotContext.capture(player,hip);accepted.sampleDispersion(player,hip);
        var tested=WeaponShotGeometry.query(player);
        var effective=com.atlanticpho.destiny2mod.item.GunDataAccess.effectiveRange(hip);
        if(Math.abs(tested.assistRange()/effective-1.2)>.0001)throw new AssertionError("hip assist reach");
        var victim=new Zombie(h.getLevel());victim.setPos(player.position().add(0,0,8));
        var center=victim.getBoundingBox().getCenter();
        fixed(player,4103414242L);
        if(!accepted.assistedPrecision(victim,center.add(0,victim.getBbHeight()*.14,0))
                ||accepted.assistedPrecision(victim,center.add(0,-.1,0))
                ||accepted.assistedPrecision(victim,center.add(1,.23,0)))throw new AssertionError("hip precision snapshot");
        var query=new WeaponShotGeometry.Query(player,.3,15);
        if(query.marginAt(12)!=.3||Math.abs(query.marginAt(30)-.15)>.00001)throw new AssertionError("assist falloff");
        h.succeed();
    }
    @GameTest(template="empty") public static void intrinsicPrecisionAndReload(GameTestHelper h){
        var p=shooter(h);var target=new Zombie(h.getLevel());target.setPos(p.position().add(0,0,2));
        var whisper=fixed(p,1983149589L);whisper.set(ModDataComponents.GUN_RESERVE.get(),9);
        for(int i=0;i<3;i++){
            whisper.set(ModDataComponents.GUN_AMMO.get(),2-i);
            SourceExpandedPerks.fired(p,whisper);var shot=ShotContext.capture(p,whisper);
            SourceExpandedPerks.hit(p,shot,target,true);SourceExpandedPerks.hit(p,shot,target,true);
            h.assertTrue(whisper.get(ModDataComponents.GUN_AMMO.get())==(i==2?3:2-i),"White Nail counts a round once, index "+i);
        }
        h.assertTrue(whisper.get(ModDataComponents.GUN_RESERVE.get())==6,"White Nail consumes reserve");
        var scout=fixed(p,2188764214L);scout.set(ModDataComponents.GUN_AMMO.get(),4);
        for(int i=0;i<2;i++){SourceExpandedPerks.fired(p,scout);SourceExpandedPerks.hit(p,ShotContext.capture(p,scout),target,true);}
        h.assertTrue(scout.get(ModDataComponents.GUN_AMMO.get())==5&&SourceExpandedPerks.stat(scout,SharedPerkEffects.state(scout),p.level().getGameTime(),"1240592695")>=8,"Cranial Spike");
        var ace=fixed(p,347366834L);ace.set(ModDataComponents.GUN_AMMO.get(),13);
        SourceExpandedPerks.kill(p,ShotContext.capture(p,ace),target,false);SourceExpandedPerks.reloaded(p,ace);
        for(int i=0;i<7;i++){
            SourceExpandedPerks.fired(p,ace);
            h.assertTrue(SharedPerkEffects.state(ace).getBoolean("batch_ace_shot")==(i<6),"Ace charges "+i);
        }
        var ns=new java.util.concurrent.atomic.AtomicLong();var clock=new WeaponChargeClock(ns::get);
        clock.begin("draw",600);ns.set(599999999);h.assertTrue(!clock.perfectRelease("draw"),"undercharged");
        ns.set(600000000);h.assertTrue(clock.perfectRelease("draw"),"full draw");
        ns.set(1100000001);h.assertTrue(!clock.perfectRelease("draw"),"overheld");
        target.discard();WeaponPerkEvents.clear(p);h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=50) public static void attachedTrapAndPerfectArrow(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"TrapQA")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,20,1))));
        var host=new Zombie(h.getLevel()){
            final java.util.List<Long> hits=new java.util.ArrayList<>();
            @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource src,float amount){
                hits.add(level().getGameTime());return true;
            }
        };
        host.setPos(p.position().add(0,0,2));
        long startTick=p.level().getGameTime();
        var mine=fixed(p,2376481550L);
        h.assertTrue(RollWorld.trap(p,ShotContext.capture(p,mine),new net.minecraft.world.phys.EntityHitResult(host),host.position()),"mine attached");
        var arrow=fixed(p,3588934839L);
        var s=SourcePerkEffects.selected(arrow);s.putBoolean("perfect_draw",true);arrow.set(ModDataComponents.PERK_ACTIVE.get(),s);
        SourceExpandedPerks.hit(p,ShotContext.capture(p,arrow),host,true);
        h.runAfterDelay(15,()->{
            // GameTest runs before ServerTickEvent.Post. Include the placement tick,
            // exclude the current tick whose trap scan has not run yet.
            var expected=new java.util.ArrayList<Long>();
            for(long tick=startTick;tick<p.level().getGameTime();tick++){
                if(tick%10==0)expected.add(tick);
                if(tick==startTick+11)expected.add(tick);
            }
            h.assertTrue(host.hits.equals(expected),"expected mine/poison ticks "+expected+", got "+host.hits);
            host.discard();WeaponPerkEvents.clear(p);h.succeed();
        });
    }
    @GameTest(template="empty") public static void frameAndPayloadEffects(GameTestHelper h){
        var p=shooter(h);
        try{
            for(long id:new long[]{1523151869L,1094998581L,92459755L,417164956L}){
                var g=new net.minecraft.world.item.ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.GENERATED_GUNS.get("weapon_"+id).value());
                ((GunItem)g.getItem()).initializeStoredComponents(g);
                if(id==1523151869L){
                    g.set(ModDataComponents.GUN_AMMO.get(),1);float loaded=SharedPerkEffects.reloadScalar(g);
                    g.set(ModDataComponents.GUN_AMMO.get(),0);
                    if(SharedPerkEffects.reloadScalar(g)>=loaded)throw new AssertionError("empty rapid frame");
                }
                if(id==1094998581L&&!SharedPerkEffects.lightweight(g))throw new AssertionError("light bow");
                if(id==92459755L&&SharedPerkEffects.horizontalRecoil(g)>=1)throw new AssertionError("slug precision");
                if(id==417164956L&&(RollEffects.projectileSpeed(g)>=1||SourceExpandedPerks.stat(g,SourcePerkEffects.selected(g),p.level().getGameTime(),"943549884")>=0))
                    throw new AssertionError("explosive payload");
            }
        }finally{WeaponPerkEvents.clear(p);}
        h.succeed();
    }
    @GameTest(template="empty") public static void originAndLightEffects(GameTestHelper h){
        var p=shooter(h);p.getInventory().selected=0;long now=p.level().getGameTime();
        var target=new Zombie(h.getLevel());target.setPos(p.position().add(0,0,1));
        try{
            for(boolean plus:new boolean[]{false,true}){
                var rocket=CollectionPerkProbe.gun(p,0,1851777734L,0,plus?2275087323L:3194351027L,0);
                SourceExpandedPerks.elementalPickup(p);
                if(SharedPerkEffects.state(rocket).getInt("batch_explosive_light")!=0)throw new AssertionError("elemental pickup counted as orb");
                for(int n=0;n<9;n++)SourceExpandedPerks.orbPickup(p);
                int maximum=plus?7:6;
                if(SharedPerkEffects.state(rocket).getInt("batch_explosive_light")!=maximum)throw new AssertionError("light cap");
                for(int n=0;n<=maximum;n++){
                    SourceExpandedPerks.fired(p,rocket);
                    var shot=ShotContext.capture(p,rocket);
                    if(SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_light_shot")!=(n<maximum))throw new AssertionError("light consumption");
                }
                var fluid=CollectionPerkProbe.gun(p,0,3210792817L,0,0,plus?1186131696L:2839173408L);
                var s=SourcePerkEffects.selected(fluid);SourceExpandedPerks.tick(p,fluid,s,now,true);
                if(SourceExpandedPerks.stat(fluid,s,now,"155624089")<(plus?25:20))throw new AssertionError("cold Omolon");
                var orbit=CollectionPerkProbe.gun(p,0,1523151869L,0,0,plus?2407733996L:642688932L);
                s=SourcePerkEffects.selected(orbit);p.setSprinting(true);
                SourceExpandedPerks.tick(p,orbit,s,now,true);SourceExpandedPerks.tick(p,orbit,s,now+20,true);
                orbit.set(ModDataComponents.PERK_ACTIVE.get(),s.copy());
                if(SourceExpandedPerks.ammoCredit(p)!=(plus?2:1))throw new AssertionError("orbit ammo credit");
                p.setSprinting(false);SourceExpandedPerks.tick(p,orbit,s,now+21,true);orbit.set(ModDataComponents.PERK_ACTIVE.get(),s);
                if(SourceExpandedPerks.ammoCredit(p)!=0||SourceExpandedPerks.flinch(orbit)>=1)throw new AssertionError("orbit after sprint");
                var vent=CollectionPerkProbe.gun(p,0,1419158093L,0,0,plus?4280607931L:1309453587L);
                s=SourcePerkEffects.selected(vent);p.setSprinting(true);SourceExpandedPerks.tick(p,vent,s,now,true);
                vent.set(ModDataComponents.PERK_ACTIVE.get(),s);p.setSprinting(false);
                if(RollEffects.vent(vent)<=1)throw new AssertionError("sprint vent");
                var feather=CollectionPerkProbe.gun(p,0,3210792817L,0,0,plus?1023334711L:3129239575L);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,feather),target,false);
                if(SourceExpandedPerks.movementScalar(p,feather)<=1)throw new AssertionError("feather kill");
                var loyal=CollectionPerkProbe.gun(p,0,1863583117L,0,0,plus?2957461671L:1164078247L);
                s=SourcePerkEffects.selected(loyal);RollEffects.swordEnergy(loyal,s,.3);
                if(s.getInt("batch_hot_shot")!=(plus?2:1))throw new AssertionError("low energy threshold");
                RollEffects.swordEnergy(loyal,s,.31);
                if(s.getInt("batch_hot_shot")!=0)throw new AssertionError("high energy");
                var branch=CollectionPerkProbe.gun(p,0,1346714574L,0,0,plus?2544048574L:2489430594L);
                p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianElement.SOLAR));
                p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),400);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,branch),target,false);
                if(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>=400)throw new AssertionError("light branch grenade");
            }
        }finally{WeaponPerkEvents.clear(p);p.getInventory().clearContent();target.discard();}
        h.succeed();
    }
    @GameTest(template="empty") public static void independentWeaponStates(GameTestHelper h){
        var p=shooter(h);long now=p.level().getGameTime();
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(
            p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianElement.SOLAR));
        var target=new Zombie(h.getLevel());target.setPos(p.position().add(0,0,1));
        try{
            var rime=CollectionPerkProbe.gun(p,0,3146657388L,1955165503L,0,0);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,rime),target,false);
            if(StasisPassives.armor(p)!=0)throw new AssertionError("unfrozen frost");
            StasisCrystalCombat.freeze(target,40,p);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,rime),target,false);
            WeaponPerkEvents.weaponChanged(p);
            if(StasisPassives.armor(p)!=1)throw new AssertionError("weapon armor lost on swap");
            StasisPassives.grantFromWeapon(p,10);
            if(StasisPassives.armor(p)!=5)throw new AssertionError("weapon armor cap");
            p.getPersistentData().putLong("d2_x_frost_until",now);
            if(StasisPassives.armor(p)!=0)throw new AssertionError("weapon armor expiration");
            var thorn=CollectionPerkProbe.gun(p,0,3973202132L,2921090754L,0,0);
            var shot=ShotContext.capture(p,thorn);
            SourceExpandedPerks.kill(p,shot,target,false);
            SourceExpandedPerks.kill(p,shot,target,false);
            if(SourcePerkEffects.selected(thorn).getList("batch_remnants",10).size()!=1)
                throw new AssertionError("duplicate kill granted a second remnant");
            var other=new Zombie(h.getLevel());other.setPos(p.position().add(12,0,0));
            SourceExpandedPerks.kill(p,shot,other,false);
            var status=SourcePerkEffects.selected(thorn);
            if(status.getList("batch_remnants",10).size()!=2)throw new AssertionError("remnants overwritten");
            SourceExpandedPerks.tick(p,thorn,status,now,true);
            if(status.getList("batch_remnants",10).size()!=1||status.getLong("batch_r_devourer")<=now)
                throw new AssertionError("remnant pickup");
            SourceExpandedPerks.tick(p,thorn,status,now+161,false);
            if(status.contains("batch_remnants"))throw new AssertionError("stale remnant");
        }finally{StasisCrystalCombat.clearOwned(p);target.discard();WeaponPerkEvents.clear(p);}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=60) public static void thornSameTickRefresh(GameTestHelper h){
        var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ThornQA")){
            @Override public boolean hasDisconnected(){return false;}
        };
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,1,1))));
        var gun=CollectionPerkProbe.gun(player,0,3973202132L,2921090754L,0,0);
        var target=new Zombie(h.getLevel()){
            int hits;
            @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
                if(source instanceof ShotContext.GunDamageSource)hits++;
                return true;
            }
        };
        target.setPos(player.position().add(0,0,2));
        for(int i=0;i<2;i++)WeaponPerkEvents.onHit(player,ShotContext.capture(player,gun),target,false);
        h.runAfterDelay(9,()->h.assertTrue(target.hits==0,"early poison"));
        h.runAfterDelay(14,()->h.assertTrue(target.hits==1,"double or missing first tick: "+target.hits));
        h.runAfterDelay(49,()->{
            try{h.assertTrue(target.hits==4,"expected one four-hit poison: "+target.hits);}
            finally{target.discard();WeaponPerkEvents.clear(player);}
            h.succeed();
        });
    }
    @GameTest(template="empty") public static void naniteRapidHitCredit(GameTestHelper h){
        var p=shooter(h);
        var gun=CollectionPerkProbe.gun(p,0,3824673936L,3242533954L,0,0);
        var target=new Zombie(h.getLevel());target.setPos(p.position().add(0,0,2));
        try{
            var shot=ShotContext.capture(p,gun);
            for(int i=0;i<12;i++)WeaponPerkEvents.onHit(p,shot,target,false);
            h.assertTrue(!target.getPersistentData().contains("batch_n_nanites"),"duplicate hit created stacks");
            for(int i=0;i<11;i++)WeaponPerkEvents.onHit(p,ShotContext.capture(p,gun),target,false);
            int count=target.getPersistentData().getInt("batch_n_nanites");
            h.assertTrue(count==2||count==3,"twelve independent hits failed");
            h.succeed();
        }finally{target.discard();WeaponPerkEvents.clear(p);}
    }
    @GameTest(template="empty") public static void serverIngressCadence(GameTestHelper h){
        var arrival=new com.atlanticpho.destiny2mod.combat.ServerShotClock();
        var processed=new com.atlanticpho.destiny2mod.combat.ServerShotClock();
        int rejected=0;
        for(long ms:new long[]{63,130,198,264,331,399,466,552,604,677,745,809,877,946,1010,1077}){
            long at=ms*1_000_000L,run=Math.max(410_000_000L,at);
            if(arrival.remainingAt(60,at)!=0)throw new AssertionError("valid shot throttled");
            arrival.acceptAt(60,at);
            if(arrival.remainingAt(60,at)==0)throw new AssertionError("duplicate admitted");
            if(processed.remainingAt(60,run)>0)rejected++;
            else processed.acceptAt(60,run);
        }
        if(rejected!=5)throw new AssertionError("stalled server baseline "+rejected);
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=65) public static void naniteSwarmFlight(GameTestHelper h){
        // Delayed effects are owned by a connected player. The default test connection is closed.
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SwarmQA")){
            @Override public boolean hasDisconnected(){return false;}
        };
        // The five-block path must clear the fixture boundary and the outside terrain.
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,12,1))));
        var gun=CollectionPerkProbe.gun(p,0,3824673936L,3242533954L,0,0);
        var shot=ShotContext.capture(p,gun);
        var level=h.getLevel();
        var dead=new Zombie(level);dead.setPos(p.position());
        var target=new Zombie(level);
        target.setNoAi(true);target.setNoGravity(true);target.setPos(p.position().add(0,0,5));
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        target.setHealth(1000);target.setInvulnerable(true);level.addFreshEntity(target);
        var wall=BlockPos.containing(p.position().add(0,.9,3));
        var original=level.getBlockState(wall);
        h.assertTrue(original.isAir()&&com.atlanticpho.destiny2mod.ability.MeleeCombat.visible(p,dead.getBoundingBox().getCenter(),target.getBoundingBox().getCenter()),"blocked flight fixture");
        String stacks="batch_n_nanites";
        SourceExpandedPerks.kill(p,shot,dead,false);
        h.runAfterDelay(6,()->{
            if(target.getPersistentData().getInt(stacks)!=0)throw new AssertionError("non-precision swarm");
            SourceExpandedPerks.kill(p,shot,dead,true);
        });
        h.runAfterDelay(8,()->{
            if(target.getPersistentData().getInt(stacks)!=0)throw new AssertionError("instant nanite contact");
            level.setBlockAndUpdate(wall,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        });
        h.runAfterDelay(14,()->{
            level.setBlockAndUpdate(wall,original);
            if(target.getPersistentData().getInt(stacks)!=0)throw new AssertionError("nanite crossed new wall");
        });
        h.runAfterDelay(18,()->target.setPos(p.position().add(1,0,5)));
        h.runAfterDelay(50,()->{
            try{
                int n=target.getPersistentData().getInt(stacks);
                h.assertTrue(n==8,"expected eight arrivals after one blocked launch, got "+n+" alive="+target.isAlive()+" pos="+target.position()+" visible="+com.atlanticpho.destiny2mod.ability.MeleeCombat.visible(p,dead.getBoundingBox().getCenter(),target.getBoundingBox().getCenter()));
                h.succeed();
            }finally{target.discard();dead.discard();WeaponPerkEvents.clear(p);}
        });
    }
    @GameTest(template="empty")
    public static void heatImpactOnly(GameTestHelper h){
        var p=shooter(h);var mob=new Zombie(h.getLevel());
        var balanced=fixed(p,2873508409L);
        var dynamic=fixed(p,3984776322L);
        var ordinary=fixed(p,1363238943L);
        var shot=ShotContext.capture(p,dynamic);
        try{
            if(SourceExpandedPerks.heatImpact(balanced,mob,0)!=1||
                SourceExpandedPerks.heatImpact(dynamic,mob,0)!=1.15f||
                SourceExpandedPerks.heatImpact(dynamic,p,0)!=1.025f||
                SourceExpandedPerks.heatImpact(balanced,p,0)!=1)
                throw new AssertionError("Heat frame on minor/player");
            for(var rank:com.atlanticpho.destiny2mod.difficulty.EnemyRank.values()){
                if(rank==com.atlanticpho.destiny2mod.difficulty.EnemyRank.MINOR)continue;
                com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.setRank(mob,rank);
                if(SourceExpandedPerks.heatImpact(ordinary,mob,0)!=1||
                    SourceExpandedPerks.heatImpact(balanced,mob,0)!=1.15f||
                    Math.abs(SourceExpandedPerks.heatImpact(dynamic,mob,0)-1.3225f)>.00001f||
                    SourceExpandedPerks.heatImpact(dynamic,mob,1)!=1||
                    Math.abs(SourceExpandedPerks.heatImpact(dynamic,mob,.5f)-1.16125f)>.00001f)
                    throw new AssertionError("Impact share "+rank);
            }
            long now=p.level().getGameTime();
            float direct=SourceExpandedPerks.damage(shot,mob,false,now,0);
            float blast=SourceExpandedPerks.damage(shot,mob,false,now,1);
            if(Math.abs(direct/blast-1.3225f)>.0001f)throw new AssertionError("Impact applied twice or missing");
            h.succeed();
        }finally{mob.discard();p.discard();}
    }
    private static FakePlayer shooter(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"CollectionQA"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,3,1))));
        p.setYRot(0);p.setXRot(0);p.setOnGround(true);p.getInventory().selected=0;
        return p;
    }
    @GameTest(template="empty") public static void reissuedTraitConsumers(GameTestHelper h){
        var p=shooter(h);var target=new Zombie(h.getLevel());long now=p.level().getGameTime();
        try{
            var zen=CollectionPerkProbe.gun(p,0,1863583117L,1748774930L,0,0);
            double start=WeaponStats.recoil(zen);
            SharedPerkEffects.fired(p,zen);
            WeaponPerkEvents.onHit(p,ShotContext.capture(p,zen),target,false);
            if(WeaponStats.recoil(zen)>=start||SourceExpandedPerks.flinch(zen)>=1)throw new AssertionError("zen");
            var sway=CollectionPerkProbe.gun(p,0,1419158093L,3060983774L,2963273944L,0);
            SharedPerkEffects.fired(p,sway);
            if(SourceExpandedPerks.coneGrowth(sway)>.81)throw new AssertionError("enhanced sway");
            ExoticWeaponEffects.kill(p,ShotContext.capture(p,sway),target,false);
            if(ExoticWeaponEffects.damage(sway,now+150)<=1||ExoticWeaponEffects.damage(sway,now+160)!=1)
                throw new AssertionError("enhanced Master of Arms");
            var element=CollectionPerkProbe.gun(p,0,2563668388L,64332393L,0,0);
            var solar=com.atlanticpho.destiny2mod.component.WeaponElement.SOLAR;
            var arc=com.atlanticpho.destiny2mod.component.WeaponElement.ARC;
            SourceExpandedPerks.abilityUsed(p,"grenade",solar);
            if(SourceExpandedPerks.element(element,arc)!=arc)throw new AssertionError("class variant fired on grenade");
            SourceExpandedPerks.abilityUsed(p,"class",solar);
            if(SourceExpandedPerks.element(element,arc)!=solar)throw new AssertionError("class variant");
            var genesis=CollectionPerkProbe.gun(p,0,2884596447L,1658784563L,0,0);
            genesis.set(ModDataComponents.GUN_AMMO.get(),0);
            genesis.set(ModDataComponents.GUN_RESERVE.get(),1);
            SourceExpandedPerks.shieldHit(p,ShotContext.capture(p,genesis),target,false,true,false);
            if(genesis.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)!=1)throw new AssertionError("shield break refill");
            var eye=CollectionPerkProbe.gun(p,0,3961462214L,0,3719974635L,0);
            var state=SourcePerkEffects.selected(eye);
            state.putDouble("batch_x_eye_strength",1);eye.set(ModDataComponents.PERK_ACTIVE.get(),state);
            if(SourceExpandedPerks.accuracy(eye,true)>.56||SourceExpandedPerks.stat(eye,state,now,"943549884")<35)
                throw new AssertionError("eye strength");
            var focused=CollectionPerkProbe.gun(p,0,1983149589L,777589556L,0,0);
            state=SourcePerkEffects.selected(focused);state.putBoolean("batch_x_distraction",true);
            focused.set(ModDataComponents.PERK_ACTIVE.get(),state);
            if(SourceExpandedPerks.flinch(focused)>=1)throw new AssertionError("no distractions");
            var rewind=CollectionPerkProbe.gun(p,0,3824673936L,2578928832L,0,0);
            rewind.set(ModDataComponents.GUN_RESERVE.get(),3);
            rewind.set(ModDataComponents.GUN_AMMO.get(),0);
            SharedPerkEffects.fired(p,rewind);
            WeaponPerkEvents.onHit(p,ShotContext.capture(p,rewind),target,false);
            if(rewind.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)!=1)throw new AssertionError("rewind");
            h.succeed();
        }finally{WeaponPerkEvents.clear(p);}
    }
    @GameTest(template="empty") public static void perkEventBoundaries(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,225,0));
        PerkEventBoundaries.run(p);
        h.succeed();
    }
    @GameTest(template="empty") public static void compareIndividualTraitCallbacks(GameTestHelper h){
        PerkDifferentialProbe.run(()->{
            var player=shooter(h);
            player.setPos(player.position().add(0,190,0));
            return player;
        });
        h.succeed();
    }
    @GameTest(template="empty") public static void headstoneRankAndPrecision(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();
        var floor=h.absolutePos(new BlockPos(2,117,2));
        p.setPos(Vec3.atCenterOf(floor).add(0,2,-4));
        var surface=new java.util.HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
        for(int i=0;i<3;i++){
            var site=floor.above(7*i);
            surface.put(site,level.getBlockState(site));
            level.setBlockAndUpdate(site,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            var target=new Zombie(level);target.setPos(Vec3.atBottomCenterOf(site.above()));
            var gun=CollectionPerkProbe.gun(p,0,1094998581L,i==1?124408337L:1171887445L,0,0);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),target,i!=0);
        }
        h.runAfterDelay(5,()->{
            var blocks=level.getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity.class,
                new net.minecraft.world.phys.AABB(floor).inflate(3,17,3),e->e.planter()==p.getId());
            try{
                if(blocks.size()!=2)throw new AssertionError("headstone count "+blocks.size());
                for(var e:blocks){
                    int height=e.blockPosition().getY()-floor.getY();
                    if(height!=(e.quake()?15:8))throw new AssertionError("headstone height "+height+" large="+e.quake());
                }
            }finally{
                blocks.forEach(net.minecraft.world.entity.Entity::discard);
                surface.forEach(level::setBlockAndUpdate);p.getInventory().clearContent();
            }
            h.succeed();
        });
    }
    @GameTest(template="empty") public static void clusterCountAndDamage(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,145,0));
        class Counter extends Zombie{
            int hits;double sum;
            Counter(int offset){
                super(h.getLevel());setNoGravity(true);setNoAi(true);
                setPos(p.position().add(offset,0,2));h.getLevel().addFreshEntity(this);
            }
            @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
                if(source instanceof ShotContext.GunDamageSource){hits++;sum+=amount;return true;}
                return false;
            }
        }
        var base=new Counter(0);var enhanced=new Counter(14);
        for(var z:java.util.List.of(base,enhanced)){
            var launcher=CollectionPerkProbe.gun(p,0,1851777734L,z==base?1275731761L:2091001077L,0,0);
            RollWorld.explosion(p,ShotContext.capture(p,launcher),z.getBoundingBox().getCenter(),null);
        }
        h.runAfterDelay(9,()->{
            try{
                if(base.hits!=8||enhanced.hits!=8||base.sum<=0||Math.abs(enhanced.sum/base.sum-1.1)>.0001)
                    throw new AssertionError("cluster count or scale "+base.hits+" "+enhanced.hits+" "+base.sum+" "+enhanced.sum);
            }finally{base.discard();enhanced.discard();p.getInventory().clearContent();}
            h.succeed();
        });
    }
    @GameTest(template="empty",batch="equipment_impact") public static void weaponImpactAllies(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,141,0));
        EquipmentPlugTests.allies(p);h.succeed();
    }
    @GameTest(template="empty",batch="equipment_impact") public static void weaponSiphonOrbs(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,135,0));
        EquipmentPlugTests.siphonOrbs(p);h.succeed();
    }
    @GameTest(template="empty",batch="native_gear") public static void gearOrigins(GameTestHelper h){
        var player=shooter(h);player.setPos(player.position().add(0,116,0));
        GearNativeProbe.origins(player);h.succeed();
    }
    @GameTest(template="empty",batch="native_gear") public static void gearBlade(GameTestHelper h){
        var player=shooter(h);player.setPos(player.position().add(0,120,0));
        GearNativeProbe.blade(player);h.succeed();
    }
    @GameTest(template="empty",batch="ore_index") public static void naturalOreAndChest(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,129,0));GearNativeProbe.oreIndex(p);h.succeed();
    }
    @GameTest(template="empty",batch="native_gear") public static void gearDetectors(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,124,0));GearNativeProbe.detectors(p);h.succeed();
    }
    @GameTest(template="empty",batch="native_gear",timeoutTicks=65) public static void adhesiveTracksOnce(GameTestHelper h){
        var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"AdhesiveQA")){
            @Override public boolean hasDisconnected(){return false;}
        };
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,117,1))));
        var fired=GearNativeProbe.sticky(player);
        long start=h.getLevel().getGameTime();
        class Marker extends Zombie{
            int hits;long when;
            Marker(){super(h.getLevel());setNoAi(true);setNoGravity(true);}
            @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource damage,float amount){
                if(damage instanceof ShotContext.GunDamageSource gun&&gun.element()==com.atlanticpho.destiny2mod.component.WeaponElement.KINETIC){
                    hits++;when=level().getGameTime();
                }
                return true;
            }
        }
        var host=new Marker();var old=new Marker();
        host.setPos(player.position().add(0,0,1));old.setPos(host.position());h.getLevel().addFreshEntity(host);h.getLevel().addFreshEntity(old);
        var point=host.getBoundingBox().getCenter();
        com.atlanticpho.destiny2mod.perk.RollWorld.impact(player,fired,point,host);
        com.atlanticpho.destiny2mod.perk.RollWorld.impact(player,fired.nextProjectile(),point,old);
        host.setPos(host.position().add(0,9,0));
        h.runAfterDelay(19,()->{
            try{
                if(host.hits!=1||host.when-start!=16||old.hits!=0||host.getPersistentData().getLong("d2_x_exhaust_until")!=host.when+100)
                    throw new AssertionError("adhesive contacts="+host.hits+" elapsed="+(host.when-start)+" old="+old.hits);
                h.succeed();
            }finally{host.discard();old.discard();}
        });
    }
    @GameTest(template="empty") public static void nativeEquipmentSockets(GameTestHelper h){
        var p=shooter(h);
        p.setPos(p.position().add(0,155,0));
        EquipmentPlugTests.run(p);
        h.succeed();
    }
    @GameTest(template="empty") public static void perkOutputs(GameTestHelper h){
        var p=shooter(h);p.setPos(p.position().add(0,170,0));
        PerkOutcomes.exercise(p);
        h.succeed();
    }
    @GameTest(template="empty") public static void crossPoolPerks(GameTestHelper h){
        var p=shooter(h);
        try{
            p.setPos(p.position().add(0,120,0));
            CollectionPerkProbe.run(p);
            h.succeed();
        }finally{WeaponPerkEvents.clear(p);}
    }
    @GameTest(template="empty") public static void enhancedArsenalAssistUsesActualDamageAndOneCreditPerEnemy(GameTestHelper h){
        var helper=shooter(h);var killer=shooter(h);
        var gun=CollectionPerkProbe.gun(helper,0,4248569242L,2817499044L,0,0);
        var other=CollectionPerkProbe.gun(killer,0,4248569242L,2817499044L,0,0);
        var assist=ShotContext.capture(helper,gun);
        var finish=ShotContext.capture(killer,other);
        var tick=new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,h.getLevel().getServer());
        var id="d2_ammo_generation_progress";
        helper.getPersistentData().putInt(id,90);
        for(int i=0;i<4;i++){
            var mob=new Zombie(h.getLevel());mob.setNoAi(true);mob.setPos(helper.position().add(0,0,2));
            h.getLevel().addFreshEntity(mob);
            try{
                for(int hit=0;hit<2;hit++){
                    mob.invulnerableTime=0;
                    if(!mob.hurt(assist.damageSource(helper.damageSources().playerAttack(helper),false),1)||!mob.isAlive())
                        throw new AssertionError("assist hit rejected");
                }
                helper.getInventory().selected=1;
                if(i==0){
                    var canceled=new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(mob,
                        finish.damageSource(killer.damageSources().playerAttack(killer),false),new java.util.ArrayList<>(),true);
                    com.atlanticpho.destiny2mod.item.AmmoEconomy.drops(canceled);canceled.setCanceled(true);
                }else{
                    if(i==2)mob.setHealth(mob.getMaxHealth());
                    mob.invulnerableTime=0;
                    var owner=i==3?helper:killer;
                    var shot=i==3?assist:finish;
                    if(!mob.hurt(shot.damageSource(owner.damageSources().playerAttack(owner),false),2000)||mob.isAlive())
                        throw new AssertionError("finisher hit rejected");
                }
                com.atlanticpho.destiny2mod.item.AmmoEconomy.flush(tick);
                int actual=helper.getPersistentData().getInt(id);
                if(actual!=(i==0?90:i==3?10:0))throw new AssertionError("assist points case "+i+" got "+actual);
                if(i==1&&(helper.getPersistentData().getInt("d2_special_drought")!=1
                        ||helper.getPersistentData().getInt("d2_heavy_drought")!=1))
                    throw new AssertionError("one threshold crossing expected");
                helper.getInventory().selected=0;
            }finally{mob.discard();}
        }
        if(killer.getPersistentData().getInt(id)!=20)throw new AssertionError("killer credit lost or doubled");
        h.succeed();
    }
    @GameTest(template="empty") public static void hatchlingContinuesBeyondTenAndSurvivesReload(GameTestHelper h){
        var p=shooter(h);var gun=CollectionPerkProbe.gun(p,0,2558925366L,0,831391274L,0);
        for(int i=1;i<=15;i++){
            var target=new Zombie(h.getLevel());
            SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),target,false);
            if(i==2||i==10)SourceExpandedPerks.reloaded(p,gun);
            if(RenegadesExotics.effects(p).threadlings()!=i/3)throw new AssertionError("Hatchling chain "+i);
        }
        var state=SharedPerkEffects.state(gun);
        state.putLong("batch_r_hatch_chain",p.level().getGameTime());
        state.putInt("batch_n_hatch_chain",2);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
        SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),new Zombie(h.getLevel()),false);
        if(RenegadesExotics.effects(p).threadlings()!=5)throw new AssertionError("expired chain");
        SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),new Zombie(h.getLevel()),true);
        if(RenegadesExotics.effects(p).threadlings()!=6)throw new AssertionError("precision hatch");
        h.succeed();
    }
    @GameTest(template="empty") public static void realKillRetainsAmmoCreditAcrossDraw(GameTestHelper h){
        var p=shooter(h);
        var gun=CollectionPerkProbe.gun(p,0,3326135421L,2360347339L,0,2327629476L);
        var other=CollectionPerkProbe.gun(p,1,424291879L,0,438098033L,0);
        var zombie=new Zombie(h.getLevel());
        zombie.setPos(p.position().add(0,0,2));zombie.setHealth(1);zombie.setNoAi(true);
        h.getLevel().addFreshEntity(zombie);
        try{
            var shot=ShotContext.capture(p,gun);
            if(!zombie.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),100)||zombie.isAlive())
                throw new AssertionError("lethal attack rejected");
            if(SourceExpandedPerks.impromptuPercent(p,com.atlanticpho.destiny2mod.component.AmmoType.SPECIAL)!=15)throw new AssertionError("kill did not grant ammo credit");
            p.getInventory().selected=1;
            WeaponPerkEvents.weaponChanged(p);
            if(SourceExpandedPerks.impromptuPercent(p,com.atlanticpho.destiny2mod.component.AmmoType.SPECIAL)!=15)throw new AssertionError("drawing another weapon removed ammo credit");
            if(SourceExpandedPerks.damage(ShotContext.capture(p,other),zombie,false,p.level().getGameTime())<=1)
                throw new AssertionError("harmony did not activate from a gun kill");
            WeaponPerkEvents.clear(p);
            if(SourceExpandedPerks.impromptuPercent(p,com.atlanticpho.destiny2mod.component.AmmoType.SPECIAL)!=0)throw new AssertionError("credit leaked after cleanup");
            h.succeed();
        }finally{zombie.discard();WeaponPerkEvents.clear(p);}
    }
    @GameTest(template="empty",timeoutTicks=40) public static void actualLastRoundRestoresPrimaryOnHit(GameTestHelper h){
        var p=shooter(h);
        var gun=CollectionPerkProbe.gun(p,0,3326135421L,3418782618L,0,0);
        gun.set(ModDataComponents.GUN_AMMO.get(),1);
        var zombie=new Zombie(h.getLevel());
        zombie.setPos(p.position().add(0,0,2));zombie.setNoAi(true);zombie.setNoGravity(true);
        h.getLevel().addFreshEntity(zombie);
        float health=zombie.getHealth();
        try{
            ((GunItem)gun.getItem()).shoot(null,gun,()->0f,()->0f,p);
        }catch(RuntimeException|Error ex){zombie.discard();throw ex;}
        h.runAfterDelay(3,()->{
            try{
                if(zombie.getHealth()>=health)throw new AssertionError("target was not hit");
                if(gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)!=1)
                    throw new AssertionError("no last-round refill");
                h.succeed();
            }finally{zombie.discard();WeaponPerkEvents.clear(p);}
        });
    }
    @GameTest(template="empty") public static void honedMagazineAndExoticShots(GameTestHelper h){
        var p=shooter(h);var gun=fixed(p,3211806999L);long now=p.level().getGameTime();
        var target=new Zombie(h.getLevel());
        try{
            gun.set(ModDataComponents.GUN_AMMO.get(),4);gun.set(ModDataComponents.GUN_RESERVE.get(),0);
            GunItem.reload(p,gun);
            h.assertTrue(!p.getPersistentData().contains("d2_magazine_reload"),"ordinary reload full");
            p.setShiftKeyDown(true);GunItem.reload(p,gun);
            var plan=p.getPersistentData().getCompound("d2_magazine_reload");
            h.assertTrue(plan.getBoolean("hone")&&!RollEffects.honedLoaded(gun),"wait for native feed");
            plan.putLong("feed",now);GunItem.tickReload(p,gun);GunItem.tickReload(p,gun);
            h.assertTrue(RollEffects.honedLoaded(gun)&&gun.get(ModDataComponents.GUN_AMMO.get())==1&&
                    gun.get(ModDataComponents.GUN_RESERVE.get())==0,"single feed without reserve");
            SharedPerkEffects.fired(p,gun);var charged=ShotContext.capture(p,gun);
            SharedPerkEffects.fired(p,gun);var ordinary=ShotContext.capture(p,gun);
            h.assertTrue(!RollEffects.honedLoaded(gun)&&SourceExpandedPerks.damage(charged,target,true,now)>
                    3*SourceExpandedPerks.damage(ordinary,target,true,now),"honed once");
            var xeno=fixed(p,1395261499L);var shot=ShotContext.capture(p,xeno);
            h.assertTrue(PerkBallistics.direct(shot,target,100,false)==shot.impactDamage(target,100,false)*.5f,"pyrotoxin impact split");
            h.assertTrue(PerkBallistics.piercing(fixed(p,3973202132L)),"Thorn penetration");
        }finally{WeaponPerkEvents.clear(p);}
        h.succeed();
    }
    @GameTest(template="empty") public static void airAssaultAndPayloads(GameTestHelper h){
        var p=shooter(h);long now=p.level().getGameTime();
        try{
            for(boolean enhanced:new boolean[]{false,true}){
                var g=CollectionPerkProbe.gun(p,0,1731355324L,enhanced?2898218424L:3722653512L,0,0);
                var target=new Zombie(h.getLevel());var shot=ShotContext.capture(p,g);
                p.setOnGround(true);SourceExpandedPerks.kill(p,shot,target,false);
                var s=SharedPerkEffects.state(g);
                double one=SourceExpandedPerks.stat(g,s,now,"2714457168");
                if(one!=(enhanced?32:30))throw new AssertionError("Air Assault ground "+one);
                p.setOnGround(false);SourceExpandedPerks.kill(p,shot,target,false);s=SharedPerkEffects.state(g);
                if(SourceExpandedPerks.stat(g,s,now,"2714457168")!=2*one||
                        SourceExpandedPerks.stat(g,s,now+100,"2714457168")!=0)throw new AssertionError("Air Assault cap/expiry");
                var stats=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(g).orElseThrow().getNativePerkStats();
                double before=stats.valueFor(g,"airborne",false);
                var updated=s.copy();updated.putDouble("stat_2714457168",2*one);
                g.set(ModDataComponents.PERK_ACTIVE.get(),updated);
                if(!(stats.valueFor(g,"airborne",false)<before))throw new AssertionError("airborne curve");
                var base=CollectionPerkProbe.gun(p,0,412265080L,0,0,0);
                int size=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(base);
                int reserve=com.atlanticpho.destiny2mod.item.WeaponReserveRules.forWeapon(base).capacity();
                var bipod=CollectionPerkProbe.gun(p,0,412265080L,0,enhanced?2282937672L:1439600632L,0);
                if(com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(bipod)!=size+1||
                    com.atlanticpho.destiny2mod.item.WeaponReserveRules.forWeapon(bipod).capacity()<=reserve||
                    RollWorld.radius(ShotContext.capture(p,bipod))>=1)throw new AssertionError("Bipod");
                var lasting=CollectionPerkProbe.gun(p,0,412265080L,enhanced?1167468626L:3927722942L,0,0);
                if(RollWorld.radius(ShotContext.capture(p,lasting))<=1)throw new AssertionError("Lasting radius");
            }
        }finally{WeaponPerkEvents.clear(p);}
        h.succeed();
    }
    @GameTest(template="empty") public static void attachedRocketFollowsAndExpires(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();p.setPos(p.position().add(0,70,0));
        var gun=CollectionPerkProbe.gun(p,0,412265080L,3927722942L,0,0);
        var target=new Zombie(level);target.setNoAi(true);target.setNoGravity(true);
        target.setPos(p.position().add(0,.6,4));level.addFreshEntity(target);
        var rocket=com.atlanticpho.destiny2mod.entity.MountaintopGrenade.launch(p,gun,ShotContext.capture(p,gun));
        try{
            float health=target.getHealth();
            for(int n=0;n<6&&!rocket.isStuck()&&!rocket.isRemoved();n++)rocket.tick();
            if(!rocket.isStuck()||rocket.isRemoved())throw new AssertionError("rocket did not attach");
            var initial=rocket.position();target.setPos(target.position().add(2,0,0));
            for(int n=1;n<60;n++)rocket.tick();
            if(rocket.isRemoved()||rocket.position().distanceTo(initial.add(2,0,0))>.001||target.getHealth()!=health)
                throw new AssertionError("early detonation or lost carrier");
            rocket.tick();
            if(!rocket.isRemoved()||target.getHealth()>=health)throw new AssertionError("fuse did not damage carrier");
        }finally{rocket.discard();target.discard();WeaponPerkEvents.clear(p);}
        h.succeed();
    }
    @GameTest(template="empty") public static void rocketGuidanceAndLoot(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();
        // Above the template ceiling, so an otherwise valid lock is not behind a barrier.
        p.setPos(p.position().add(0,60,0));
        var gun=CollectionPerkProbe.gun(p,0,412265080L,3977735242L,1275731761L,0);
        var target=new Zombie(level);target.setNoAi(true);target.setNoGravity(true);
        target.setPos(p.position().add(0,.6,4));level.addFreshEntity(target);
        var brick=new com.atlanticpho.destiny2mod.entity.AmmoPickupEntity(
            com.atlanticpho.destiny2mod.enemy.EnemyEntities.AMMO_PICKUP.get(),level);
        brick.configure(com.atlanticpho.destiny2mod.component.AmmoType.HEAVY,1);
        brick.setNoGravity(true);brick.setPos(p.getEyePosition().add(0,0,3));level.addFreshEntity(brick);
        try {
            var look=target.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize();
            if(RollWorld.lock(p,gun,false,look)!=null||!target.getUUID().equals(RollWorld.lock(p,gun,true,look)))
                throw new AssertionError("rocket ADS lock, visible="+p.hasLineOfSight(target)+" rank="+RollTrait.TRACKING.rank(gun)+" eye="+p.getEyePosition()+" center="+target.getBoundingBox().getCenter()+" locked="+RollWorld.lock(p,gun,true,look));
            var shot=ShotContext.capture(p,gun);
            var rocket=com.atlanticpho.destiny2mod.entity.MountaintopGrenade.launch(p,gun,shot);
            try {
                if(rocket.isRemoved())throw new AssertionError("launcher despawned");
                rocket.setDeltaMovement(0,0,1);target.setPos(target.position().add(2,0,0));
                RollWorld.steer(rocket,target.getUUID());
                if(rocket.getDeltaMovement().x<=0)throw new AssertionError("guidance");
            } finally {rocket.discard();}
            var scout=CollectionPerkProbe.gun(p,1,71057630L,3700496672L,0,0);
            p.getInventory().selected=1;var lootShot=ShotContext.capture(p,scout);
            gun.set(ModDataComponents.GUN_AMMO.get(),0);gun.set(ModDataComponents.GUN_RESERVE.get(),0);
            var from=p.getEyePosition();var to=from.add(0,0,5);
            if(RollWorld.loot(p,lootShot,from,to))throw new AssertionError("pickup delay bypassed");
            for(int i=0;i<10;i++)brick.tick();
            if(RollWorld.loot(p,lootShot,from,from.add(0,0,1)))throw new AssertionError("shot beyond impact");
            if(!RollWorld.loot(p,lootShot,from,to)||!brick.isRemoved()||gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)<1)
                throw new AssertionError("shot pickup and carried reload");
            var second=new com.atlanticpho.destiny2mod.entity.AmmoPickupEntity(
                    com.atlanticpho.destiny2mod.enemy.EnemyEntities.AMMO_PICKUP.get(),level);
            second.configure(com.atlanticpho.destiny2mod.component.AmmoType.HEAVY,1);
            second.setNoGravity(true);second.setPos(from.add(0,0,3));level.addFreshEntity(second);
            try{
                var plus=CollectionPerkProbe.gun(p,1,2149683300L,2840833776L,0,0);
                gun.set(ModDataComponents.GUN_AMMO.get(),0);gun.set(ModDataComponents.GUN_RESERVE.get(),0);
                for(int i=0;i<10;i++)second.tick();
                if(!RollWorld.loot(p,ShotContext.capture(p,plus),from,to)||!second.isRemoved()
                        ||gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)<1)throw new AssertionError("enhanced loot");
            }finally{second.discard();}
            h.succeed();
        } finally {target.discard();brick.discard();WeaponPerkEvents.clear(p);}
    }
    @GameTest(template="empty") public static void rollCombatConditions(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();long t=level.getGameTime();
        var center=new Zombie(level);center.setNoAi(true);center.setPos(p.position().add(0,0,2));level.addFreshEntity(center);
        var other=new Zombie(level);other.setNoAi(true);other.setPos(p.position().add(1,0,2));level.addFreshEntity(other);
        try{
            var ice=CollectionPerkProbe.gun(p,0,417164956L,3275789089L,0,0);
            var shot=ShotContext.capture(p,ice);
            SourceExpandedPerks.shieldHit(p,shot,center,false,true,false);
            if(other.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS))throw new AssertionError("mismatched shield");
            SourceExpandedPerks.shieldHit(p,shot,center,true,true,false);
            if(!other.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS))throw new AssertionError("matched shield");
            var sword=CollectionPerkProbe.gun(p,0,2490460292L,2581144697L,0,0);
            var special=CollectionPerkProbe.gun(p,1,1523151869L,2679249093L,0,0);
            special.set(ModDataComponents.GUN_RESERVE.get(),0);
            for(boolean heavy:new boolean[]{false,true,false,false}){
                if(AmmoEconomy.count(special)!=0)throw new AssertionError("miss, cleave or heavy counted as a light hit");
                var swing=SourcePerkEffects.selected(sword);
                swing.putBoolean("batch_x_light_sword",!heavy);
                sword.set(ModDataComponents.PERK_ACTIVE.get(),swing);
                var attack=ShotContext.capture(p,sword);
                WeaponPerkEvents.onHit(p,attack,center,false);
                WeaponPerkEvents.onHit(p,attack,other,false);
            }
            if(AmmoEconomy.count(special)!=(int)Math.ceil(AmmoEconomy.cap(special)*.05))throw new AssertionError("three lights");
            var orbit=CollectionPerkProbe.gun(p,0,1085743380L,0,1546142478L,0);
            SourceExpandedPerks.skillHit(p,com.atlanticpho.destiny2mod.component.WeaponElement.ARC,"grenade",true);
            if(SharedPerkEffects.state(orbit).getLong("batch_r_opposite")>t)throw new AssertionError("same side");
            SourceExpandedPerks.skillHit(p,com.atlanticpho.destiny2mod.component.WeaponElement.STASIS,"grenade",true);
            if(SharedPerkEffects.state(orbit).getLong("batch_r_opposite")<=t)throw new AssertionError("opposite side");
            var burst=CollectionPerkProbe.gun(p,0,2558925366L,0,2037312142L,0);
            SharedPerkEffects.fired(p,burst);
            var volley=ShotContext.capture(p,burst);
            WeaponPerkEvents.onHit(p,ExoticWeaponEffects.asSecondary(volley),center,false);
            if(SourceExpandedPerks.chargeScale(burst)<1)throw new AssertionError("recursive secondary");
            var first=volley.nextProjectile();
            for(int i=0;i<9;i++)WeaponPerkEvents.onHit(p,first,center,false);
            for(int i=1;i<8;i++)WeaponPerkEvents.onHit(p,volley.nextProjectile(),center,false);
            var otherVolley=ShotContext.capture(p,burst);
            WeaponPerkEvents.onHit(p,otherVolley.nextProjectile(),other,false);
            if(SourceExpandedPerks.chargeScale(burst)<1)throw new AssertionError("partial/duplicate or interleaved volley");
            WeaponPerkEvents.onHit(p,volley.nextProjectile(),center,false);
            if(SourceExpandedPerks.chargeScale(burst)>=1)throw new AssertionError("full volley");
            h.succeed();
        }finally{other.discard();center.discard();WeaponPerkEvents.clear(p);}
    }
    @GameTest(template="empty") public static void rollWindowsAndResources(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();long now=level.getGameTime();
        p.setPos(p.position().add(0,65,0));
        var a=new Zombie(level);var b=new Zombie(level);var c=new Zombie(level);
        int index=0;
        for(var e:java.util.List.of(a,b,c)){
            e.setNoAi(true);e.setNoGravity(true);e.setPos(p.position().add(++index,0,1));
            e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(500);
            e.setHealth(500);level.addFreshEntity(e);
        }
        try{
            var danger=CollectionPerkProbe.gun(p,0,1851777734L,960810156L,0,0);
            rollTick(p,danger,now);var shot=ShotContext.capture(p,danger);
            if(!RollWorld.danger(shot)||RollWorld.radius(shot)<=1)throw new AssertionError("surrounded launcher");
            var shield=CollectionPerkProbe.gun(p,0,3210792817L,1767911158L,1817983009L,0);
            p.getPersistentData().putLong("d2_perk_combat_last",now);
            for(int offset:new int[]{0,90,180,229,230,310,400,459,460,599,600}){
                if(offset<=460)p.getPersistentData().putLong("d2_perk_combat_last",now+offset);
                var combat=SourcePerkEffects.selected(shield);
                SourceExpandedPerks.tick(p,shield,combat,now+offset,offset!=230&&offset!=310);
                shield.set(ModDataComponents.PERK_ACTIVE.get(),combat);
                int expected=offset>=600?0:offset>=460?2:offset>=230?1:0;
                if(combat.getInt("batch_chaos")!=expected)throw new AssertionError("combat tier at "+offset);
            }
            p.getPersistentData().putLong("d2_perk_combat_last",now);
            RollEffects.breach(p);SourceExpandedPerks.kill(p,ShotContext.capture(p,shield),a,false);
            if(com.atlanticpho.destiny2mod.combat.SourcePerkBridge.overshieldAmount(p)<=0)throw new AssertionError("breach shield");
            var construct=CollectionPerkProbe.gun(p,0,2819552809L,1918398421L,0,0);
            rollTick(p,construct,now);
            if(SourceExpandedPerks.flinch(construct)>=1)throw new AssertionError("construct resistance");
            com.atlanticpho.destiny2mod.combat.SourcePerkBridge.clear(p);
            var turn=CollectionPerkProbe.gun(p,0,1168625549L,2000295559L,0,0);
            SourceExpandedPerks.shieldHit(p,ShotContext.capture(p,turn),a,false,true,false);
            if(com.atlanticpho.destiny2mod.combat.SourcePerkBridge.overshieldAmount(p)<=0)throw new AssertionError("turnabout");
            var fragile=CollectionPerkProbe.gun(p,0,2302346155L,1609056795L,0,0);
            var shieldKey=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.PLAYER_SHIELD.get();
            p.setData(shieldKey,0f);rollTick(p,fragile,now);
            if(!SharedPerkEffects.state(fragile).getBoolean("batch_broken"))throw new AssertionError("shield break");
            p.setData(shieldKey,50f);rollTick(p,fragile,now+1);rollTick(p,fragile,now+15);
            if(SharedPerkEffects.state(fragile).getBoolean("batch_broken"))throw new AssertionError("shield recovery");
            var air=CollectionPerkProbe.gun(p,0,3146657389L,1421772400L,0,0);
            p.setOnGround(false);rollTick(p,air,now);
            if(SourceExpandedPerks.accuracy(air,false)>=1)throw new AssertionError("airborne");
            p.setOnGround(true);rollTick(p,air,now+1);
            if(SourceExpandedPerks.accuracy(air,false)!=1)throw new AssertionError("landed");
            p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.AMPLIFIED.get(),90);
            var light=CollectionPerkProbe.gun(p,0,2531614757L,2133978453L,0,0);
            rollTick(p,light,now);
            if(!SharedPerkEffects.state(light).getBoolean("batch_light"))throw new AssertionError("light touch");
            var eddy=CollectionPerkProbe.gun(p,0,954563454L,2785334058L,0,0);rollTick(p,eddy,now);
            if(SharedPerkEffects.state(eddy).getLong("batch_r_eddy")<=now)throw new AssertionError("eddy current");
            var sword=CollectionPerkProbe.gun(p,0,1085743380L,2244851822L,1145640183L,0);
            var state=SourcePerkEffects.selected(sword);
            state.putLong("batch_r_guard",now+10);
            sword.set(ModDataComponents.PERK_ACTIVE.get(),state);
            p.setYRot(-60);p.setXRot(0);
            SourceExpandedPerks.guardDamage(p,20,true,true);
            if(SharedPerkEffects.state(sword).getLong("batch_r_counter")!=now+60
                    ||SharedPerkEffects.state(sword).getLong("batch_r_flash")!=now+50||!b.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS))
                throw new AssertionError("guard counter");
            if(b.getHealth()>=500||!b.isAlive())throw new AssertionError("flash damage or dead fixture");
            var rip=CollectionPerkProbe.gun(p,0,3984776322L,0,3244229373L,0);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,rip),a,true);
            if(b.getPersistentData().getLong("batch_r_sever")<=now)throw new AssertionError("sever area");
            var slug=CollectionPerkProbe.gun(p,0,1523151869L,2679249093L,0,0);
            SharedPerkEffects.fired(p,slug);
            var mixed=ShotContext.capture(p,slug);
            for(int i=0;i<12;i++)WeaponPerkEvents.onHit(p,mixed.nextProjectile(),i==2?b:a,false);
            var sameShot=ShotContext.capture(p,slug);
            for(int i=0;i<11;i++)WeaponPerkEvents.onHit(p,sameShot.nextProjectile(),a,false);
            if(SharedPerkEffects.state(slug).getLong("batch_r_punch")>now)throw new AssertionError("mixed/partial pellets");
            WeaponPerkEvents.onHit(p,sameShot.nextProjectile(),a,false);
            if(SharedPerkEffects.state(slug).getLong("batch_r_punch")<=now)throw new AssertionError("all pellets");
            var tribute=CollectionPerkProbe.gun(p,0,412265080L,0,113508675L,0);
            var same=ShotContext.capture(p,tribute);SourceExpandedPerks.kill(p,same,a,false);SourceExpandedPerks.kill(p,same,b,false);
            if(SharedPerkEffects.state(tribute).getLong("batch_r_tribute")>now)throw new AssertionError("tribute starts too early");
            SharedPerkEffects.fired(p,tribute);
            if(SharedPerkEffects.state(tribute).getLong("batch_r_tribute")<=now)throw new AssertionError("bank spent");
            var pack=CollectionPerkProbe.gun(p,0,1363886209L,3874977694L,0,0);
            SharedPerkEffects.fired(p,pack);
            if(!SharedPerkEffects.state(pack).getBoolean("batch_pack_shot"))throw new AssertionError("wolfpack shot");
            var envy=CollectionPerkProbe.gun(p,1,1501688142L,424370782L,0,0);
            envy.set(ModDataComponents.GUN_AMMO.get(),0);envy.set(ModDataComponents.GUN_RESERVE.get(),30);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,pack),c,false);p.getInventory().selected=1;rollTick(p,envy,now);
            if(envy.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)<=0)throw new AssertionError("envy on equip");
            p.getInventory().selected=0;
            var comp=CollectionPerkProbe.gun(p,0,2188764214L,671806388L,0,0);
            comp.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(comp));
            float full=(float)SourceExpandedPerks.stat(comp,SourcePerkEffects.selected(comp),now,"4188031367");
            comp.set(ModDataComponents.GUN_AMMO.get(),0);
            if(full<=SourceExpandedPerks.stat(comp,SourcePerkEffects.selected(comp),now,"4188031367"))throw new AssertionError("near full reload");
            var risk=CollectionPerkProbe.gun(p,0,3089417789L,1530804125L,0,0);
            p.getPersistentData().putLong("d2_x_conductor",now+100);rollTick(p,risk,now);
            if(SharedPerkEffects.state(risk).getLong("batch_r_arc")<=now)throw new AssertionError("conductor");
            var thunder=CollectionPerkProbe.gun(p,0,3325463374L,1419069769L,0,0);
            var trigger=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(thunder);
            com.atlanticpho.destiny2mod.combat.WeaponTriggerState.accept(p,true,trigger.getGunId(thunder),0,ShotContext.ensureWeaponId(thunder));
            rollTick(p,thunder,now);rollTick(p,thunder,now+40);
            if(SourceExpandedPerks.fireInterval(thunder)>=1||SourceExpandedPerks.accuracy(thunder,false)>=1)throw new AssertionError("continuous trigger");
            h.succeed();
        }finally{
            a.discard();b.discard();c.discard();WeaponPerkEvents.clear(p);
            com.atlanticpho.destiny2mod.combat.WeaponTriggerState.clear(p);
            com.atlanticpho.destiny2mod.combat.SourcePerkBridge.clear(p);
        }
    }
    private static void rollTick(FakePlayer p,net.minecraft.world.item.ItemStack item,long now){
        var s=SourcePerkEffects.selected(item);SourceExpandedPerks.tick(p,item,s,now,true);item.set(ModDataComponents.PERK_ACTIVE.get(),s);
    }
    @GameTest(template="empty") public static void nativeRollRoutes(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();long now=level.getGameTime();
        p.setPos(p.position().add(0,75,0));
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(
            p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianElement.STASIS));
        var a=new Zombie(level);a.setNoAi(true);a.setNoGravity(true);a.setPos(p.position().add(0,0,2));level.addFreshEntity(a);
        var b=new Zombie(level);b.setNoAi(true);b.setNoGravity(true);b.setPos(p.position().add(1,0,2));level.addFreshEntity(b);
        try{
            var blade=CollectionPerkProbe.gun(p,0,3049715579L,458552176L,640727985L,0);
            ShotContext.ensureWeaponId(blade);
            blade.set(ModDataComponents.GUN_AMMO.get(),20);
            SourceSwordCombat.guard(p,true);
            if(!SourceSwordCombat.guarding(p))throw new AssertionError("Praxic guard");
            var arrow=new net.minecraft.world.entity.projectile.Arrow(net.minecraft.world.entity.EntityType.ARROW,level);
            arrow.setOwner(a);arrow.setPos(p.getEyePosition().add(p.getLookAngle().scale(1.5)));
            var damage=new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().arrow(arrow,a),8);
            var incoming=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p,damage);
            PraxicBladeCombat.reflect(incoming);
            SourceSwordCombat.guard(p,false);
            if(!incoming.isCanceled()||!arrow.isRemoved())throw new AssertionError("Praxic reflection");
            p.setOnGround(true);
            for(int i=1;i<=3;i++)PraxicBladeCombat.started(p,"light_"+i,ShotContext.capture(p,blade),.5,.2);
            PraxicBladeCombat.heavy(p,true);
            var combo=SourceSwordCombat.actionState(p);
            if(combo==null||!combo.queuedHeavy()&&!combo.action().contains("heavy"))throw new AssertionError("combo "+combo);
            var grip=CollectionPerkProbe.gun(p,0,370712896L,0,1549056416L,0);
            grip.set(ModDataComponents.GUN_AMMO.get(),0);grip.set(ModDataComponents.GUN_RESERVE.get(),10);
            var grenade=SourceChargeGrenade.of(grip);var shot=ShotContext.capture(p,grip);
            for(int i=1;i<=grenade.rapidShatterCount;i++)
                if((StasisCrystalCombat.recordShatter(p,shot)>0)!=(i==grenade.rapidShatterCount))throw new AssertionError("shatter reload");
            var rime=CollectionPerkProbe.gun(p,0,3146657388L,1955165503L,0,0);
            StasisCrystalCombat.freeze(a,40,p);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,rime),a,false);
            if(StasisPassives.armor(p)<1)throw new AssertionError("frozen target");
            var eyes=CollectionPerkProbe.gun(p,0,2399110176L,1281243303L,0,0);
            var profile=SourceRocketTrackingProfile.of(eyes);
            SourceRocketTracking.armAdaptive(eyes);
            if(profile.adaptiveKillThreshold!=4||SourceRocketTracking.consumeAdaptive(eyes,profile)<=1||SourceRocketTracking.consumeAdaptive(eyes,profile)!=1)
                throw new AssertionError("adaptive consumption");
            var heir=CollectionPerkProbe.gun(p,0,1685137410L,2496039278L,0,0);
            PerkOutcomes.charge(p,heir);
            int tier=RenegadesExotics.heirloomTier(RenegadesExotics.aimCharge(heir));
            if(tier!=3||RenegadesExotics.heirloomDamage(tier)<=1||RenegadesExotics.heirloomRadius(tier,1)!=9.5)throw new AssertionError("heirloom charge");
            var charged=ShotContext.capture(p,heir);RenegadesExotics.snapshot(p,charged);
            if(RenegadesExotics.tier(charged)!=3||RenegadesExotics.aimCharge(heir)!=0)throw new AssertionError("charge not spent");
            var nest=CollectionPerkProbe.gun(p,0,4284533075L,2057080438L,0,0);
            var seed=ShotContext.capture(p,nest);RenegadesExotics.kill(p,seed,a);RenegadesExotics.kill(p,seed,b);
            var stats=RenegadesExotics.effects(p);
            if(stats.nests()!=1||stats.threadlings()!=1)throw new AssertionError("nest overlap "+stats);
            var hatch=CollectionPerkProbe.gun(p,0,3984776322L,0,102912326L,0);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,hatch),b,true);
            if(RenegadesExotics.effects(p).threadlings()<=stats.threadlings())throw new AssertionError("hatchling");
            var effigy=CollectionPerkProbe.gun(p,0,1363238943L,798520364L,0,0);
            var orb=ShotContext.capture(p,effigy);var fallen=net.minecraft.world.entity.EntityType.HUSK.create(p.serverLevel());fallen.setPos(a.position());fallen.setHealth(0);
            SourceEffigyOrbCombat.spawn(p,orb,fallen);SourceEffigyOrbCombat.spawn(p,orb,fallen);
            var drops=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,a.getBoundingBox().inflate(1),
                e->e.getItem().is(com.atlanticpho.destiny2mod.registry.ModRegistry.EFFIGY_ORB.get()));
            if(drops.size()!=1)throw new AssertionError("duplicate sphere");
            drops.forEach(net.minecraft.world.entity.Entity::discard);
            var missile=CollectionPerkProbe.gun(p,0,52683113L,1202584452L,0,0);
            b.setData(ModAttachmentTypes.ARC_BLIND.get(),50);var prime=ShotContext.capture(p,missile);
            SourceExpandedPerks.kill(p,prime,b,false);
            if(SharedPerkEffects.state(missile).getInt("batch_missiles")!=1)throw new AssertionError("micro missile");
            SourceExpandedPerks.kill(p,prime,a,false);
            if(SharedPerkEffects.state(missile).getInt("batch_missiles")!=0)throw new AssertionError("micro missile launch");
            var close=CollectionPerkProbe.gun(p,0,1085743380L,4190679284L,0,0);
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),500);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,close),a,false);
            if(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>=500)throw new AssertionError("close melee");
            var wilt=CollectionPerkProbe.gun(p,0,2873508409L,0,1134488199L,0);
            ModSyncedEntityData.IS_AIMING_KEY.setValue(p,true);ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,1f);
            rollTick(p,wilt,now);rollTick(p,wilt,now+35);SharedPerkEffects.fired(p,wilt);
            if(!SharedPerkEffects.state(wilt).getBoolean("batch_wilt"))throw new AssertionError("delayed weaken");
            SharedPerkEffects.fired(p,wilt);
            if(SharedPerkEffects.state(wilt).getBoolean("batch_wilt"))throw new AssertionError("weaken twice");
            var sniper=CollectionPerkProbe.gun(p,0,1983149589L,3337692349L,0,0);
            sniper.set(ModDataComponents.GUN_AMMO.get(),0);var miss=ShotContext.capture(p,sniper);
            p.getRandom().setSeed(100);
            for(int i=0;i<100;i++)RollWorld.missed(p,miss);
            if(sniper.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)!=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(sniper))
                throw new AssertionError("miss refund cap");
            h.succeed();
        }finally{a.discard();b.discard();WeaponPerkEvents.clear(p);SourcePerkBridge.clear(p);}
    }
    @GameTest(template="empty") public static void bewilderingBurstDelayRadiusAndDirectHit(GameTestHelper h){
        var p=shooter(h);var level=h.getLevel();
        var pos=Vec3.atCenterOf(h.absolutePos(new BlockPos(1,109,1)));
        p.setPos(pos.add(0,0,-4));
        var gun=CollectionPerkProbe.gun(p,0,52683113L,2289534249L,0,0);
        var shot=ShotContext.capture(p,gun);
        var target=new Zombie(level);target.setPos(pos);
        SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.reloaded(p,gun);
        var victims=new java.util.ArrayList<Zombie>();
        for(int x:new int[]{0,9,11}){
            var e=new net.minecraft.world.entity.monster.Husk(net.minecraft.world.entity.EntityType.HUSK,level);
            e.setPos(pos.add(x,1,0));e.setNoAi(true);e.setNoGravity(true);
            level.addFreshEntity(e);victims.add(e);
        }
        SourceExpandedPerks.hit(p,ExoticWeaponEffects.asSecondary(shot),target,false);
        if(!SharedPerkEffects.state(gun).contains("batch_r_blind"))throw new AssertionError("secondary consumed burst");
        SourceExpandedPerks.hit(p,shot,target,false);
        if(SharedPerkEffects.state(gun).contains("batch_r_blind"))throw new AssertionError("burst not consumed");
        h.runAfterDelay(16,()->{
            for(var e:victims)if(e.getHealth()!=e.getMaxHealth())throw new AssertionError("early blast");
        });
        h.runAfterDelay(19,()->{
            try{
                for(int i=0;i<3;i++){
                    var e=victims.get(i);
                    if((e.getHealth()<e.getMaxHealth())!=(i<2)||(e.getData(ModAttachmentTypes.ARC_BLIND.get())>0)!=(i<2))
                        throw new AssertionError("blast radius "+i+" hp="+e.getHealth());
                }
                h.succeed();
            }finally{victims.forEach(net.minecraft.world.entity.Entity::discard);}
        });
    }
    @GameTest(template="empty") public static void rollDelayedImpacts(GameTestHelper h){
        var level=h.getLevel();var p=shooter(h);
        var floor=h.absolutePos(new BlockPos(2,53,2));
        p.setPos(Vec3.atCenterOf(floor).add(0,2,-3));
        var sites=java.util.List.of(floor,floor.above(8));
        // Corpsebloom plants on a three-metre ring. Restore the temporary test platform.
        var surface=new java.util.HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
        for(var pos:BlockPos.betweenClosed(sites.get(1).offset(-4,0,-4),sites.get(1).offset(4,0,4))){
            surface.put(pos.immutable(),level.getBlockState(pos));
            level.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        }
        var victims=new java.util.ArrayList<Zombie>();
        for(int i=0;i<3;i++){
            var e=new net.minecraft.world.entity.monster.Husk(net.minecraft.world.entity.EntityType.HUSK,level);
            e.setPos(Vec3.atCenterOf(floor.above(18+12*i)));e.setNoAi(true);e.setNoGravity(true);
            level.addFreshEntity(e);victims.add(e);
        }
        for(int i=0;i<2;i++){
            var site=sites.get(i);
            level.setBlockAndUpdate(site,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            var target=new Zombie(level);target.setPos(Vec3.atBottomCenterOf(site.above()));
            var gun=i==0?CollectionPerkProbe.gun(p,0,3146657388L,0,124408337L,0)
                :CollectionPerkProbe.gun(p,1,1419158093L,0,2078520142L,0);
            var shot=ShotContext.capture(p,gun);
            SourceExpandedPerks.kill(p,shot,target,i==0);
            if(i==1)SourceExpandedPerks.kill(p,shot,target,false);
        }
        var rocket=CollectionPerkProbe.gun(p,2,412265080L,0,1275731761L,0);
        RollWorld.explosion(p,ShotContext.capture(p,rocket),victims.get(0).getBoundingBox().getCenter(),null);
        var beam=CollectionPerkProbe.gun(p,3,2069224589L,3504197951L,0,0);
        RollWorld.impact(p,ShotContext.capture(p,beam),victims.get(1).position(),victims.get(1));
        var blight=CollectionPerkProbe.gun(p,4,2357297366L,745965939L,0,0);
        RollWorld.explosion(p,ShotContext.capture(p,blight),victims.get(2).position(),victims.get(2));
        for(var e:victims)if(e.getHealth()!=e.getMaxHealth())throw new AssertionError("premature secondary");
        h.runAfterDelay(16,()->{
            try{
                var blocks=level.getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity.class,
                    new net.minecraft.world.phys.AABB(floor).inflate(5,12,5),e->e.planter()==p.getId());
                if(blocks.size()!=2||blocks.stream().filter(e->e.wall()&&e.bloom()&&e.travel()==4).count()!=1)throw new AssertionError("crystal variants "+blocks.size());
                for(var block:blocks){
                    double radius=block.position().subtract(Vec3.atCenterOf(floor)).horizontalDistance();
                    if(Math.abs(radius-(block.wall()?3:0))>.001)throw new AssertionError("crystal position "+radius);
                }
                blocks.forEach(net.minecraft.world.entity.Entity::discard);
                for(int i=0;i<3;i++)if(victims.get(i).getHealth()>=victims.get(i).getMaxHealth())throw new AssertionError("delayed impact "+i);
                h.succeed();
            }finally{
                victims.forEach(net.minecraft.world.entity.Entity::discard);
                level.removeBlock(floor,false);
                surface.forEach(level::setBlockAndUpdate);
                WeaponPerkEvents.clear(p);SourcePerkBridge.clear(p);
            }
        });
    }
}
