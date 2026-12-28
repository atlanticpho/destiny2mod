package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual GunItem.shoot -> hitscan -> LivingDeathEvent, not a has-perk mock. */
@GameTestHolder("destiny2mod_effigy")
@PrefixGameTestTemplate(false)
public final class SourceEffigyRelicTests {
    @GameTest(template="empty",timeoutTicks=160)
    public static void effigyTransitionStartsTimerEvenOnCancelledInsertion(GameTestHelper h){
        var p=player(h);var gun=equip(p);var shot=ShotContext.capture(p,gun);
        var victim=target(h,p.position().add(0,0,2),1);victim.setHealth(0);
        var bus=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        var nested=target(h,p.position().add(0,0,3),1);nested.setHealth(0);
        var rejected=new java.util.concurrent.atomic.AtomicInteger();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> reject=e->{
            if(e.getEntity() instanceof ItemEntity item&&item.getItem().is(com.atlanticpho.destiny2mod.registry.ModRegistry.EFFIGY_ORB.get())
                    &&p.getUUID().equals(SourceEffigyOrbCombat.data(item.getItem()).getUUID("effigy_creator"))){
                check(p.getPersistentData().getLong("effigy_sphere_cooldown")==p.level().getGameTime()+100,
                    "state reserved before a reentrant join");
                e.setCanceled(true);
                if(rejected.incrementAndGet()==1)SourceEffigyOrbCombat.spawn(p,shot,nested);
            }
        };
        bus.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class,reject);
        try{SourceEffigyOrbCombat.spawn(p,shot,victim);}finally{bus.unregister(reject);}
        SourceEffigyOrbCombat.spawn(p,shot,victim);
        check(rejected.get()==1&&spheres(p).isEmpty()&&p.getPersistentData().getLong("effigy_sphere_cooldown")==p.level().getGameTime()+100
                &&!victim.getPersistentData().getBoolean("effigy_sphere_spawned"),
                "cancelled work retains the state timer but creates no item");
        victim.discard();var next=target(h,p.position().add(0,0,2),1);next.setHealth(0);
        SourceEffigyOrbCombat.spawn(p,shot,next);
        check(spheres(p).isEmpty()&&p.getPersistentData().getLong("effigy_sphere_cooldown")==p.level().getGameTime()+100,
                "another kill during this state cannot issue a second spawn");
        next.discard();spheres(p).forEach(Entity::discard);h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=160)
    public static void effigySecondaryEligibility(GameTestHelper h){
        var p=player(h);var gun=equip(p);var shot=ShotContext.capture(p,gun);
        var display=new net.minecraft.world.entity.decoration.ArmorStand(p.level(),p.getX(),p.getY(),p.getZ());
        display.setHealth(0);SourceEffigyOrbCombat.spawn(p,shot,display);
        check(spheres(p).isEmpty()&&!p.getPersistentData().contains("effigy_sphere_cooldown"),"noncombat display");
        var victim=target(h,p.position().add(0,0,2),1);
        SourceEffigyOrbCombat.spawn(p,shot,victim);
        victim.setHealth(0);
        for(String flag:java.util.List.of("batch_perk_splash","batch_exotic_secondary")){
            var state=new net.minecraft.nbt.CompoundTag();state.putBoolean(flag,true);
            shot.weaponSnapshot().set(com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get(),state);
            SourceEffigyOrbCombat.spawn(p,shot,victim);
            check(spheres(p).isEmpty()&&!p.getPersistentData().contains("effigy_sphere_cooldown"),flag);
        }
        var valid=ShotContext.capture(p,gun);SourceEffigyOrbCombat.spawn(p,valid,victim);
        check(spheres(p).size()==1,"real kill after rejected secondary");
        p.getPersistentData().remove("effigy_sphere_cooldown");
        SourceEffigyOrbCombat.spawn(p,valid,victim);
        check(spheres(p).size()==1&&!p.getPersistentData().contains("effigy_sphere_cooldown"),"double delivery");
        spheres(p).forEach(net.minecraft.world.entity.Entity::discard);victim.discard();h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=160)
    public static void effigyRealBeamKillCooldownAndSerializedSphere(GameTestHelper h){
        var player=player(h);var gun=equip(player);
        // Simulate a pre-migration inventory item. The original fixed intrinsic
        // must work, but no other gun can borrow it.
        gun.remove(ModDataComponents.WEAPON_PERK_DATA.get());
        var training=target(h,player.position().add(0,0,4),.01f);training.addTag("D2RangeTarget");
        aim(player,training.getBoundingBox().getCenter());shoot(player,gun);
        check(!training.isAlive()&&spheres(player).isEmpty()&&player.getPersistentData().getLong("effigy_sphere_cooldown")==0,
            "training target beam kill cannot create a sphere or spend the real-world sphere cooldown");
        var first=target(h,player.position().add(0,0,5),.01f);aim(player,first.getBoundingBox().getCenter());
        shoot(player,gun);check(!first.isAlive(),"actual beam must kill target");
        var spheres=spheres(player);check(spheres.size()==1,"one real beam kill produces exactly one sphere");
        var sphere=spheres.getFirst();String identity=ShotContext.weaponId(sphere.getItem());
        check(!identity.isEmpty()&&sphere.getItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==30
            &&ShotContext.weaponId(gun).equals(SourceEffigyOrbCombat.data(sphere.getItem()).getString("effigy_source_weapon")),"sphere has a persistent instance, original source weapon and 30 energy");
        var saved=new CompoundTag();sphere.saveWithoutId(saved);sphere.discard();
        var loaded=new ItemEntity(EntityType.ITEM,h.getLevel());loaded.load(saved);h.getLevel().addFreshEntity(loaded);
        SourceEffigyOrbCombat.entityTick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(loaded));
        check(!loaded.isRemoved()&&identity.equals(ShotContext.weaponId(loaded.getItem())),"save/load retains sphere source and lifetime without an origins map");
        var second=target(h,player.position().add(0,0,6),.01f);aim(player,second.getBoundingBox().getCenter());shoot(player,gun);
        check(!second.isAlive()&&spheres(player).size()==1,"five-second cooldown suppresses the second sphere, not the beam kill");
        long until=player.getPersistentData().getLong("effigy_sphere_cooldown");
        check(until==player.level().getGameTime()+100,"cooldown begins at state entry");
        h.runAfterDelay(99,()->{
            var early=target(h,player.position().add(3,0,3),.01f);
            var shot=ShotContext.capture(player,gun);
            early.hurt(shot.damageSource(player.damageSources().playerAttack(player),false),100);
            check(!early.isAlive()&&spheres(player).size()==1
                    &&player.getPersistentData().getLong("effigy_sphere_cooldown")==until,
                    "tick 99 must neither spawn nor extend cooldown");
            early.discard();
        });
        h.runAfterDelay(100,()->{
            SourceEffigyOrbCombat.spawn(player,ShotContext.capture(player,gun),second);
            check(spheres(player).size()==1&&player.getPersistentData().getLong("effigy_sphere_cooldown")==until,
                    "a suppressed death cannot be banked until expiry");
            var third=target(h,player.position().add(0,0,7),.01f);aim(player,third.getBoundingBox().getCenter());shoot(player,gun);
            check(!third.isAlive()&&spheres(player).size()==2,"new beam kill after five seconds generates a new sphere");
            spheres(player).forEach(Entity::discard);h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void effigyFullInventoryPickupLightDrainHeavyAndRestore(GameTestHelper h){
        var player=player(h);var gun=equip(player);String original=ShotContext.weaponId(gun);
        for(int i=1;i<36;i++)player.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        var dead=target(h,player.position().add(0,0,1),1);dead.setHealth(0);SourceEffigyOrbCombat.spawn(player,ShotContext.capture(player,gun),dead);dead.discard();
        var sphere=spheres(player).getFirst();sphere.setNoPickUpDelay();
        check(SourceEffigyOrbCombat.pickUp(player,sphere)&&sphere.isRemoved(),"full inventory still equips the relic exactly once");
        var orb=player.getMainHandItem();check(SourceEffigyOrbCombat.energyFraction(orb)==1,"new relic starts at 30 energy");
        // Production client draw packets clear ordinary gun perks on the server.
        // That cleanup must not finish the relic that has just replaced the gun.
        com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).draw(player::getMainHandItem);
        com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.clear(player);
        check(player.getMainHandItem()==orb&&!orb.isEmpty(),"actual draw plus ordinary perk clear preserves the picked-up relic");
        var victim=target(h,player.position().add(0,0,2),1024);float beforeLight=victim.getHealth();aim(player,victim.getBoundingBox().getCenter());
        SourceEffigyOrbCombat.input(player,0);
        check(victim.getHealth()==beforeLight,"windup must not deal damage");
        h.runAfterDelay(6,()->{
        SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        check(victim.getHealth()<beforeLight&&orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==29,"light input damages its target and spends one energy");
        check(SourceEffigyOrbCombat.disoriented(victim),"light contact disorients the combatant");
        float after=victim.getHealth();
        check(victim.getHealth()==after&&orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==29,"light cannot bypass the two-attacks-per-second cadence");
        player.setHealth(player.getMaxHealth()/2);float health=player.getHealth();
        SourceEffigyOrbCombat.input(player,2);SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        check(SourceEffigyOrbCombat.guarding(player)&&SourceEffigyOrbCombat.guardVisual(player),"C guard is an actual synced relic state");
        check(victim.getHealth()<after&&player.getHealth()>health,"drain damages nearby target and heals wielder");
        check(orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==29,"zero-length guard press does not charge its next quarter-second of energy");
        var pve=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
            new net.neoforged.neoforge.common.damagesource.DamageContainer(player.damageSources().mobAttack(victim),10));
        SourceEffigyOrbCombat.damage(pve);near(pve.getAmount(),2,"guard reduces PvE damage by eighty percent");
        var opponent=player(h);var pvp=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
            new net.neoforged.neoforge.common.damagesource.DamageContainer(player.damageSources().playerAttack(opponent),10));
        SourceEffigyOrbCombat.damage(pvp);near(pvp.getAmount(),5,"guard reduces PvP damage by fifty percent");
        player.setDeltaMovement(Vec3.ZERO);player.knockback(.5,1,0);check(player.getDeltaMovement().lengthSqr()==0,"guard rejects knockback");
        h.runAfterDelay(6,()->{
            SourceEffigyOrbCombat.input(player,2);SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
            check(orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==28,"held heartbeat cannot postpone the quarter-second guard drain");
            SourceEffigyOrbCombat.input(player,3);check(!SourceEffigyOrbCombat.guarding(player)&&!SourceEffigyOrbCombat.guardVisual(player),"C release ends guard on both server and synced item");
        });
        h.runAfterDelay(11,()->{
            // Vanilla MAX_HEALTH is capped at 1024. A 2000 base value silently
            // clamps, so the light+drain+945 heavy used to kill the supposedly
            // surviving fixture; applying Suppress to a dead target is invalid.
            var heavyVictim=target(h,player.position().add(0,0,2),1024);
            float prior=heavyVictim.getHealth();long now=player.level().getGameTime();var tag=SourceEffigyOrbCombat.data(orb);
            String context=" health="+prior+" alive="+heavyVictim.isAlive()+" owner="+player.position()+" target="+heavyVictim.position()
                +" distance="+heavyVictim.getBoundingBox().getCenter().distanceTo(player.position())+" visible="+com.atlanticpho.destiny2mod.ability.MeleeCombat.visible(player,player.position().add(0,.2,0),heavyVictim.getBoundingBox().getCenter())
                +" now="+now+" cooldown="+tag.getLong("effigy_next_attack")+" held="+SourceEffigyOrbCombat.holding(player)
                +" energy="+orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)+" busy="+player.getData(ModAttachmentTypes.ARC_BUSY.get())+" super="+player.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
            SourceEffigyOrbCombat.input(player,1);
            check(heavyVictim.getHealth()==prior&&!orb.isEmpty(),"slam remains pending");
            h.runAfterDelay(13,()->{
            SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
            check(heavyVictim.getHealth()<prior,"heavy input damages target; after="+heavyVictim.getHealth()+" orbEmpty="+orb.isEmpty()+" restored="+original.equals(ShotContext.weaponId(player.getMainHandItem()))+context);
            check(heavyVictim.isAlive()&&SourcePerkBridge.suppressed(heavyVictim),"heavy input suppresses surviving target; after="+heavyVictim.getHealth()+" alive="+heavyVictim.isAlive()+context);
            check(orb.isEmpty()&&original.equals(ShotContext.weaponId(player.getMainHandItem())),"heavy consumes relic and restores the exact original weapon");
            check(spheres(player).isEmpty(),"sphere attacks cannot recursively produce spheres");h.succeed();
            });
        });
        });
    }
    @GameTest(template="empty")
    public static void effigyAlliedPickupSuperBlockStowAndLifetime(GameTestHelper h){
        var creator=player(h);var gun=equip(creator);var dead=target(h,creator.position().add(0,0,1),1);
        dead.setHealth(0);SourceEffigyOrbCombat.spawn(creator,ShotContext.capture(creator,gun),dead);dead.discard();var sphere=spheres(creator).getFirst();sphere.setNoPickUpDelay();
        var ally=player(h);var allyGun=equip(ally);String before=ShotContext.weaponId(allyGun);
        ally.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),20);
        check(!SourceEffigyOrbCombat.pickUp(ally,sphere)&&!sphere.isRemoved(),"active Super cannot pick up a sphere");
        ally.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        check(SourceEffigyOrbCombat.pickUp(ally,sphere),"ally can pick up creator sphere");
        var orb=ally.getMainHandItem();ally.getInventory().selected=1;
        SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(ally));
        check(orb.isEmpty()&&before.equals(ShotContext.weaponId(ally.getInventory().getItem(0))),"stowing discards relic and restores saved gun in its original slot");
        creator.getPersistentData().remove("effigy_sphere_cooldown");var target=target(h,creator.position().add(0,0,2),1);
        target.setHealth(0);SourceEffigyOrbCombat.spawn(creator,ShotContext.capture(creator,gun),target);target.discard();var expired=spheres(creator).getFirst();
        var data=SourceEffigyOrbCombat.data(expired.getItem());data.putLong("effigy_ground_until",creator.level().getGameTime());
        expired.getItem().set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(data));
        SourceEffigyOrbCombat.entityTick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(expired));check(expired.isRemoved(),"ground lifetime is enforced from serialized deadline");
        creator.getPersistentData().remove("effigy_sphere_cooldown");var third=target(h,creator.position().add(0,0,2),1);
        third.setHealth(0);SourceEffigyOrbCombat.spawn(creator,ShotContext.capture(creator,gun),third);third.discard();var cursorSphere=spheres(creator).getFirst();cursorSphere.setNoPickUpDelay();
        check(SourceEffigyOrbCombat.pickUp(creator,cursorSphere),"creator can equip a new sphere");
        var cursor=creator.getMainHandItem();creator.getInventory().setItem(0,ItemStack.EMPTY);creator.containerMenu.setCarried(cursor);
        SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(creator));
        check(cursor.isEmpty()&&creator.containerMenu.getCarried().isEmpty()&&ShotContext.weaponId(gun).equals(ShotContext.weaponId(creator.getMainHandItem())),"inventory cursor stow cannot lose or duplicate the saved weapon");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=180)
    public static void effigyCatalystWorkshopInstanceAndSevenSecondDamage(GameTestHelper h){
        var player=player(h);var gun=equip(player);
        var sweet=com.atlanticpho.destiny2mod.workshop.Workshop.material("sweetbusiness_catalyst");
        var material=com.atlanticpho.destiny2mod.workshop.Workshop.material("ruinous_effigy_catalyst");
        player.getInventory().setItem(1,new ItemStack(sweet));
        var id=ShotContext.ensureWeaponId(gun);player.setData(ModAttachmentTypes.GLIMMER.get(),100000);
        var rejected=com.atlanticpho.destiny2mod.workshop.Workshop.execute(player,id,0,com.atlanticpho.destiny2mod.workshop.Workshop.INSTALL_CATALYST,0);
        check(!com.atlanticpho.destiny2mod.workshop.Catalyst.installed(gun)&&com.atlanticpho.destiny2mod.workshop.Workshop.count(player,sweet)==1,
            "Effigy installation rejects Sweet Business material without consuming it: "+rejected);
        player.getInventory().setItem(2,new ItemStack(material));
        var installed=com.atlanticpho.destiny2mod.workshop.Workshop.execute(player,id,0,com.atlanticpho.destiny2mod.workshop.Workshop.INSTALL_CATALYST,0);
        check(com.atlanticpho.destiny2mod.workshop.Catalyst.installed(gun)&&!com.atlanticpho.destiny2mod.workshop.Catalyst.active(gun)
            &&com.atlanticpho.destiny2mod.workshop.Workshop.count(player,material)==0&&com.atlanticpho.destiny2mod.workshop.Workshop.count(player,sweet)==1,
            "real Workshop transaction consumes only one Effigy catalyst and starts inactive: "+installed);
        var otherProgress=gun.copy();otherProgress.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),UUID.randomUUID().toString());player.getInventory().setItem(3,otherProgress);
        var inactiveVictim=target(h,player.position().add(0,0,2),.01f);var inactiveOrb=spawnAndPickUp(player,gun,inactiveVictim);
        aim(player,inactiveVictim.getBoundingBox().getCenter());SourceEffigyOrbCombat.input(player,0);fixtureContact(player);check(!inactiveVictim.isAlive(),"inactive-catalyst sphere still kills through actual light damage");
        var progressed=ItemStack.parseOptional(player.registryAccess(),SourceEffigyOrbCombat.data(inactiveOrb).getCompound("effigy_stowed"));
        check(com.atlanticpho.destiny2mod.workshop.Catalyst.progress(progressed)==1,"accepted sphere kill persists challenge progress in the serialized source gun");
        com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.contact(player,inactiveOrb,inactiveVictim);
        var repeated=ItemStack.parseOptional(player.registryAccess(),SourceEffigyOrbCombat.data(inactiveOrb).getCompound("effigy_stowed"));
        check(com.atlanticpho.destiny2mod.workshop.Catalyst.progress(repeated)==1&&com.atlanticpho.destiny2mod.workshop.Catalyst.progress(otherProgress)==0,
            "repeated death callback cannot double count or advance another Effigy instance");
        SourceEffigyOrbCombat.clear(player);gun=player.getMainHandItem();com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.fired(player,gun);
        check(com.atlanticpho.destiny2mod.workshop.Catalyst.progress(gun)==1,"relic finish restores the same gun with its awarded catalyst progress");
        near(com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.damage(ShotContext.capture(player,gun),inactiveVictim),1,"installed but inactive catalyst cannot proc");
        gun.set(ModDataComponents.CATALYST_KILLS.get(),com.atlanticpho.destiny2mod.workshop.Catalyst.goal(gun));
        var activated=com.atlanticpho.destiny2mod.workshop.Workshop.execute(player,id,gun.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0),com.atlanticpho.destiny2mod.workshop.Workshop.ACTIVATE_CATALYST,0);
        check(com.atlanticpho.destiny2mod.workshop.Catalyst.active(gun),"real Workshop activation enables completed challenge: "+activated);
        var baseTarget=target(h,player.position().add(0,0,4),1024);
        // Zombies have two innate armor points. Vanilla's armor mitigation is
        // damage-dependent (.9 -> .8442, 1.17 -> 1.103778), so post-armor health
        // deltas cannot test an exact 1.30 pre-armor weapon damage multiplier.
        baseTarget.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
        aim(player,baseTarget.getBoundingBox().getCenter());float baseBefore=baseTarget.getHealth();shoot(player,gun);float baseDamage=baseBefore-baseTarget.getHealth();
        check(baseDamage>0,"actual trace baseline accepted damage");baseTarget.discard();
        var minor=target(h,player.position().add(0,0,2),1024);var orb=spawnAndPickUp(player,gun,minor);aim(player,minor.getBoundingBox().getCenter());SourceEffigyOrbCombat.input(player,0);fixtureContact(player);
        check(minor.isAlive(),"minor survived accepted sphere contact");
        var stowed=ItemStack.parseOptional(player.registryAccess(),SourceEffigyOrbCombat.data(orb).getCompound("effigy_stowed"));
        com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.fired(player,stowed);
        near(com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.damage(ShotContext.capture(player,stowed),minor),1,"ordinary minor contact without kill cannot proc");
        com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.setRank(minor,com.atlanticpho.destiny2mod.difficulty.EnemyRank.ULTRA);
        SourceEffigyOrbCombat.input(player,2);SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        check(minor.isAlive(),"miniboss survived actual guard drain");SourceEffigyOrbCombat.clear(player);minor.discard();
        var restored=player.getMainHandItem();check(id.equals(ShotContext.weaponId(restored)),"catalyst proc through nested source retains exact gun identity");
        var boostedTarget=target(h,player.position().add(0,0,4),1024);boostedTarget.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
        aim(player,boostedTarget.getBoundingBox().getCenter());float boostedBefore=boostedTarget.getHealth();shoot(player,restored);
        float boostedDamage=boostedBefore-boostedTarget.getHealth();check(Math.abs(boostedDamage-baseDamage*1.30f)<.001,
            "actual trace applies exactly thirty percent PvE catalyst damage: baseline="+baseDamage+" boosted="+boostedDamage);
        var shot=ShotContext.capture(player,restored);var opponent=player(h);
        var pvp=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(opponent,new net.neoforged.neoforge.common.damagesource.DamageContainer(shot.damageSource(player.damageSources().playerAttack(player),false),10));
        com.atlanticpho.destiny2mod.perk.ExoticWeaponEffects.incoming(pvp);near(pvp.getAmount(),11.5f,"actual damage consumer selects fifteen percent for a player");
        var other=restored.copy();other.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),UUID.randomUUID().toString());
        com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.fired(player,other);
        near(com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.damage(ShotContext.capture(player,other),boostedTarget),1,"other Effigy instance cannot borrow source sphere's buff");
        var wrongOwner=new ShotContext(opponent.getUUID(),shot.weaponId(),shot.weaponSnapshot(),1,shot.playerLight());
        near(com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.damage(wrongOwner,boostedTarget),1,"another shooter cannot inherit captured owner state");
        h.runAfterDelay(140,()->{
            near(com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.damage(shot,boostedTarget),1,"captured window expires exactly at seven seconds");
            com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.fired(player,restored);
            near(com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.damage(ShotContext.capture(player,restored),boostedTarget),1,"future shots cannot reuse expired window");h.succeed();
        });
    }
    private static ItemStack spawnAndPickUp(ServerPlayer player,ItemStack gun,LivingEntity position){
        player.getPersistentData().remove("effigy_sphere_cooldown");var fallen=net.minecraft.world.entity.EntityType.HUSK.create(player.serverLevel());fallen.setPos(position.position());fallen.setHealth(0);
            SourceEffigyOrbCombat.spawn(player,ShotContext.capture(player,gun),fallen);
        var sphere=spheres(player).getFirst();sphere.setNoPickUpDelay();check(SourceEffigyOrbCombat.pickUp(player,sphere),"catalyst fixture actual sphere pickup");return player.getMainHandItem();
    }
    @GameTest(template="empty",timeoutTicks=65)
    public static void airContactRestoresOneOriginalAfterPhysicalLanding(GameTestHelper h){
        var p=player(h);var gun=equip(p);ShotContext.ensureWeaponId(gun);String id=ShotContext.weaponId(gun);
        var start=p.position();var target=target(h,start.add(2,0,0),1024);
        target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(Items.CARVED_PUMPKIN));
        var orb=spawnAndPickUp(p,gun,target);
        var floor=p.blockPosition().below();
        h.getLevel().setBlockAndUpdate(floor,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        p.setPos(start.add(0,3,0));p.setOnGround(false);
        SourceEffigyOrbCombat.input(p,1);
        var event=new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p);
        h.runAfterDelay(10,()->{
            SourceEffigyOrbCombat.tick(event);
            check(p.getMainHandItem()==orb&&target.getHealth()==1024,"midair: no contact or early restore");
            p.setPos(start);p.setOnGround(false);
            SourceEffigyOrbCombat.tick(event);
            float health=target.getHealth();
            check(health<1024&&orb.isEmpty(),"first supported tick dispatches before a ground packet");
            SourceEffigyOrbCombat.tick(event);
            check(health==target.getHealth(),"landing cannot dispatch twice");
            check(!id.isEmpty()&&id.equals(ShotContext.weaponId(p.getMainHandItem())),"same gun returned");
            h.getLevel().removeBlock(floor,false);target.discard();h.succeed();
        });
    }
    // Advance the unregistered fake player's contact, without moving the world's clock.
    private static void fixtureContact(ServerPlayer player){
        var orb=player.getMainHandItem();var tag=SourceEffigyOrbCombat.data(orb);
        check(tag.contains("effigy_contact"),"armed strike");
        tag.putLong("effigy_contact",player.level().getGameTime());
        orb.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));
        SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
    }
    private static ServerPlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"EffigyRelic"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setXRot(0);p.setYRot(0);p.setOnGround(true);return p;
    }
    private static ItemStack equip(ServerPlayer p){
        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_1363238943").value());
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);stack.set(ModDataComponents.GUN_AMMO.get(),94);
        p.getInventory().selected=0;p.getInventory().setItem(0,stack);return stack;
    }
    private static net.minecraft.world.entity.monster.Zombie target(GameTestHelper h,Vec3 position,float health){
        var target=h.spawn(EntityType.ZOMBIE,new BlockPos(1,22,1));target.setPos(position);target.setNoAi(true);target.setNoGravity(true);
        // Use a hostile fixture for the weapon's enemy gameplay loop.
        // Keep contact tests stationary; otherwise repeated hurt knockback
        // can carry the fixture outside the source five-metre slam radius.
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(Math.max(health,20));target.setHealth(health);return target;
    }
    private static void aim(ServerPlayer player,Vec3 point){var d=point.subtract(player.getEyePosition());player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static void shoot(ServerPlayer p,ItemStack gun){((GunItem)gun.getItem()).shoot(null,gun,p::getXRot,p::getYRot,p);}
    private static List<ItemEntity> spheres(ServerPlayer p){return p.level().getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(64),
        e->e.getItem().is(ModRegistry.EFFIGY_ORB.get())&&SourceEffigyOrbCombat.data(e.getItem()).hasUUID("effigy_creator")&&SourceEffigyOrbCombat.data(e.getItem()).getUUID("effigy_creator").equals(p.getUUID()));}
    private static void check(boolean condition,String why){if(!condition)throw new GameTestAssertException(why);}
    private static void near(float actual,float expected,String why){check(Math.abs(actual-expected)<1e-5,why+": "+actual+" != "+expected);}
}
