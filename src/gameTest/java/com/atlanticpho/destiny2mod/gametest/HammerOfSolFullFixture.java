package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket;
import com.google.gson.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Isolated setup and server assertions for normal super3 -> primary5 requests.
 * No free cast, fabricated contact, synthetic packet or injected FX is used. */
@EventBusSubscriber(modid="destiny2mod")
public final class HammerOfSolFullFixture {
    private static final long HASH=HammerOfSolLifecyclePacket.INVENTORY_HASH;
    private static final String TAG="hammer_of_sol_fixture";
    private static final class Watch {
        final String scenario;final long prepared;final Map<String,Husk> targets=new LinkedHashMap<>();
        final Set<Integer> carriers=new TreeSet<>();long cast=-1,start=-1;int chargeAfter;boolean paid,checked;JsonObject fragmentTargetSetup;
        Watch(String scenario,long prepared){this.scenario=scenario;this.prepared=prepared;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");}
    private static void say(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("[HammerOfSolFixture] "+text));}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2hammersolfull");
        for(String scenario:List.of("ground","enemy","side","far","owner","long","fragment_enemy","cover","cancel"))
            root.then(Commands.literal(scenario).executes(c->{prepare(c.getSource().getPlayerOrException(),scenario);return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));e.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String scenario){var level=p.serverLevel();GuardianAbilities.cancel(p);NativeSkillMetricChecks.check(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        var options=NativeSuperAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int choice=-1;
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)choice=i;
        if(choice<0||NativeRoamingSupers.profile(HASH)==null||FistsRules.CHARGE!=7200)
            throw new IllegalStateException("Actual Hammer of Sol selection/7200 charge contract unavailable");
        NativeSuperAnimations.select(p,choice+NativeSuperAnimations.offset(GuardianClass.TITAN,GuardianElement.SOLAR));
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-14;x<=14;x++)for(int z=-8;z<=50;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=91;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        var tags=Set.of(TAG,"native_metric_extra_fixture","hammer_fixture","hammer_strike_fixture","tripmine_fixture",
            "tripmine_construct_fixture","incendiary_fixture","fusion_fixture","thermite_fixture","swarm_fixture",
            "solar_warlock_melee_fixture","hunter_solar_knife_fixture","proximity_knife_fixture","barricade_fixture");
        for(var entity:level.getEntities((Entity)null,new AABB(-18,70,-12,18,105,55),v->
                v.getTags().stream().anyMatch(tags::contains)&&(v instanceof Mob||v instanceof net.minecraft.world.entity.item.ItemEntity)))entity.discard();
        var w=new Watch(scenario,level.getGameTime());
        if(scenario.equals("far")||scenario.equals("owner")||cancelAfterChildren(scenario)){
            // Actual longer transport, independent of the source R3.3 blast.
            // The original two history strips need at least two real records.
            target(p,w,"direct",new Vec3(.5,80,20));target(p,w,"near",new Vec3(1.8,80,19.5));target(p,w,"outside",new Vec3(7,80,19.5));
        }else if(scenario.equals("long")){
            target(p,w,"near",new Vec3(1.8,80,43.8));target(p,w,"outside",new Vec3(7,80,43.8));
        }else if(scenario.equals("enemy")||scenario.equals("side")){
            target(p,w,"direct",new Vec3(.5,80,6));target(p,w,"near",new Vec3(1.8,80,5.5));target(p,w,"outside",new Vec3(7,80,5.5));
        }else if(scenario.equals("cover")){
            for(int x=-2;x<=2;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,7),Blocks.STONE.defaultBlockState(),2);
            target(p,w,"near",new Vec3(1.8,80,5.5));target(p,w,"cover",new Vec3(.5,80,8.5));target(p,w,"outside",new Vec3(7,80,6));
        }else if(scenario.equals("ground")||scenario.equals("fragment_enemy")){
            target(p,w,"near",new Vec3(1.8,80,2.2));target(p,w,"outside",new Vec3(7,80,2.2));
        }
        // A real mob and a one-block reference remain outside the damage corridor.
        target(p,w,"reference",new Vec3(-4.5,80,4));level.setBlock(new BlockPos(-3,80,4),Blocks.STONE.defaultBlockState(),2);
        for(int x=-8;x<=8;x++)for(int y=80;y<=91;y++)level.setBlock(new BlockPos(x,y,45),Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(level,.5,80,.5,0,scenario.equals("ground")||scenario.equals("fragment_enemy")?35:scenario.equals("long")?-10:0);p.setDeltaMovement(Vec3.ZERO);
        p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);WATCHES.put(p.getUUID(),w);GuardianAbilities.sync(p);say(p,"READY "+scenario);
    }
    private static void target(ServerPlayer p,Watch w,String key,Vec3 at){var mob=Objects.requireNonNull(EntityType.HUSK.create(p.serverLevel()));
        mob.addTag(TAG);mob.setNoAi(true);mob.setPersistenceRequired();Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(100);
        mob.setHealth(100);mob.moveTo(at.x,at.y,at.z,180,0);p.serverLevel().addFreshEntity(mob);w.targets.put(key,mob);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){if(!enabled())return;
        for(var p:event.getServer().getPlayerList().getPlayers()){
            var w=WATCHES.get(p.getUUID());if(w==null||w.checked)continue;
            if(w.cast<0){var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
                if(a==null||a.action()!=86||a.start()<w.prepared)continue;
                var accepted=NativeHammerOfSolEvents.diagnosticPackets(a.instance()).stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.CAST).findFirst().orElse(null);
                if(accepted==null)continue;
                w.cast=a.instance();w.start=a.start();w.chargeAfter=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());
                // The normal kernel spends exactly FistsRules.CHARGE before publishing CAST.
                // Record the actual post-tick attachment separately: regeneration is not a refund.
                w.paid=w.chargeAfter>=0&&w.chargeAfter<8&&accepted.ownerId()==p.getId()&&accepted.serverTick()==w.start;
                if(!w.paid)throw new IllegalStateException("Normal paid Hammer of Sol did not consume its 7200-charge kernel cost");
                say(p,"PAID "+w.cast+" "+w.start+" "+w.chargeAfter);
            }
            if(w.scenario.equals("fragment_enemy")&&w.cast>0&&w.fragmentTargetSetup==null){
                for(var entity:p.serverLevel().getAllEntities())if(entity instanceof com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity f&&f.ownerId()==p.getId()&&f.castIdentity()==w.cast&&f.fragmentOrdinal()==0&&f.tickCount<=2&&f.getDeltaMovement().lengthSqr()>1e-10){
                    // Only diagnostic setup: a real visible no-gravity Husk is
                    // placed ahead of an already real child; no hit is injected.
                    double n=12,g=NativeSkillMetric.blocks(NativeHammerOfSolFragmentSource.MC_HOST_GRAVITY)/400.;var future=f.position().add(f.getDeltaMovement().scale(n)).add(0,-.5*g*n*n,0);
                    target(p,w,"fragment_direct",future.add(0,-.8,0));w.targets.get("fragment_direct").setNoGravity(true);
                    w.fragmentTargetSetup=new JsonObject();w.fragmentTargetSetup.addProperty("policy","MC_DIAGNOSTIC_REAL_HUSK_12T_AHEAD_OF_ACTUAL_CHILD");w.fragmentTargetSetup.addProperty("actual_created_tick",p.serverLevel().getGameTime());w.fragmentTargetSetup.addProperty("actual_child_id",f.getId());w.fragmentTargetSetup.addProperty("actual_child_position",f.position().toString());w.fragmentTargetSetup.addProperty("actual_child_velocity",f.getDeltaMovement().toString());w.fragmentTargetSetup.addProperty("forecast_point",future.toString());w.fragmentTargetSetup.addProperty("target_id",w.targets.get("fragment_direct").getId());break;
                }
            }
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH
                    &&g.getOwner()==p&&g.castIdentity()==w.cast&&w.carriers.add(g.getId()))say(p,"CARRIER "+w.cast+" "+g.getId()+" "+g.birthGameTime());
        }
    }
    private static HammerOfSolLifecyclePacket phase(List<HammerOfSolLifecyclePacket> packets,int phase){return packets.stream().filter(p->p.phase()==phase).findFirst().orElse(null);}
    private static boolean cancelAfterChildren(String scenario){return enabled()&&scenario.equals("cancel")&&Boolean.getBoolean("destiny2mod.hammerOfSolCancelAfterChildren");}
    private static int requestedPrimaries(Watch w){int count=Integer.getInteger("destiny2mod.hammerOfSolPrimaryCount",1);
        if(count<1||count>3||count>1&&!w.scenario.equals("owner"))throw new IllegalArgumentException("Repeated primary fixture is owner-only 2|3");return count;}
    private static void check(ServerPlayer p){var w=Objects.requireNonNull(WATCHES.get(p.getUUID()));
        if(!w.paid||w.cast<=0||NativeRoamingSupers.owns(p))throw new IllegalStateException("Paid super has not ended");
        var packets=NativeHammerOfSolEvents.diagnosticPackets(w.cast);var cast=phase(packets,0);var held=phase(packets,1);var end=phase(packets,6);
        var attack=phase(packets,2);var release=phase(packets,3);var contact=phase(packets,4);var removed=phase(packets,5);
        if(cast==null||held==null||end==null||cast.ownerId()!=p.getId()||cast.maximumBudget()!=320||held.maximumBudget()!=320)
            throw new IllegalStateException("Actual CAST/HELD/END packet identity or budget incomplete");
        var profile=Objects.requireNonNull(NativeRoamingSupers.profile(HASH));
        if(w.scenario.equals("cancel")&&!cancelAfterChildren(w.scenario)){
            if(attack!=null||release!=null||contact!=null||!NativeHammerOfSolDamage.diagnosticAttempts(w.cast).isEmpty()
                    ||end.serverTick()-held.serverTick()>=profile.durationTicks())throw new IllegalStateException("Canceled held super leaked an attack or did not end early");
        }else if(requestedPrimaries(w)>1){checkRepeatedPrimaries(p,w,packets,held,end,profile);}else{
            if(attack==null||release==null||contact==null||removed==null||release.ordinal()!=attack.ordinal()
                    ||release.serverTick()-attack.serverTick()!=6
                    ||contact.projectileId()!=release.projectileId()||removed.projectileId()!=release.projectileId()
                    ||attack.actionIdentity()<=0||release.actionIdentity()!=attack.actionIdentity()
                    ||contact.actionIdentity()!=attack.actionIdentity()||removed.actionIdentity()!=attack.actionIdentity())
                throw new IllegalStateException("Same real primary/carrier/contact/remove flow incomplete");
            if(attack.remainingBudget()!=held.remainingBudget()-(attack.serverTick()-held.serverTick())-profile.primaryCost())
                throw new IllegalStateException("Normal primary budget was not spent exactly once");
            long expectedEnd=held.serverTick()+profile.durationTicks()-profile.primaryCost();
            if(cancelAfterChildren(w.scenario)){
                if(end.serverTick()<contact.serverTick()||end.serverTick()>=expectedEnd||packets.stream().anyMatch(v->v.phase()==HammerOfSolLifecyclePacket.STOP)
                    ||packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.ATTACK).count()!=1||packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.RELEASE).count()!=1)
                    throw new IllegalStateException("Normal post-child cancellation requires one paid primary and early END, never STOP/natural budget expiry");
            }else if(end.serverTick()<expectedEnd||end.serverTick()>expectedEnd+1)throw new IllegalStateException("Natural roaming budget end was truncated or delayed");
            var attempts=NativeHammerOfSolDamage.diagnosticAttempts(w.cast);
            for(var a:attempts)if(a.event().inventoryHash()!=HASH||a.event().cast()!=w.cast||a.event().projectile()!=release.projectileId()
                    ||a.event().tick()!=contact.serverTick()||a.event().source()!=(a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT?0x80C2FAB1:0x80C3D664)
                    ||a.event().work()!=(a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT?-1:0)
                    ||a.event().component()!=(a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT?0x80C2FAAF:0x80C36DC8))
                throw new IllegalStateException("Foreign/generic source damage event in Hammer of Sol flow");
            for(var a:attempts)if(a.event().kind()==NativeHammerOfSolDamage.Kind.REGION
                    &&Math.abs(a.weight()-NativeHammerOfSolDamage.weight(a.distanceSource()/NativeHammerOfSolDamage.REGION_RADIUS_SOURCE))>1e-5)
                throw new IllegalStateException("Own region curve did not use the actual normalized source distance");
            var near=w.targets.get("near");
            if(attempts.stream().noneMatch(a->a.target()==near.getId()&&a.event().kind()==NativeHammerOfSolDamage.Kind.REGION
                    &&a.visible()&&a.accepted()&&a.after()<a.before()&&a.distanceSource()<=NativeHammerOfSolDamage.REGION_RADIUS_SOURCE))
                throw new IllegalStateException("Own source R3.3 region did not damage the real near target");
            if(attempts.stream().anyMatch(a->a.target()==w.targets.get("outside").getId())||w.targets.get("outside").getHealth()!=100&&!HammerOfSolFragmentFixtureChecks.changedByOwnDirect(w.cast,w.targets.get("outside").getId()))
                throw new IllegalStateException("Own region crossed the source R3.3/Metric boundary");
            if(w.targets.containsKey("direct")&&attempts.stream().noneMatch(a->a.target()==w.targets.get("direct").getId()
                    &&a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT&&a.accepted()&&a.after()<a.before()))
                throw new IllegalStateException("Independent source direct event did not hit the actual enemy");
            if(w.targets.containsKey("cover")&&(attempts.stream().noneMatch(a->a.target()==w.targets.get("cover").getId()
                    &&a.event().kind()==NativeHammerOfSolDamage.Kind.REGION&&!a.visible()&&!a.accepted())||w.targets.get("cover").getHealth()!=100&&!HammerOfSolFragmentFixtureChecks.changedByOwnDirect(w.cast,w.targets.get("cover").getId())))
                throw new IllegalStateException("Actual region LOS did not preserve the occluded target");
        }
        for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH&&g.castIdentity()==w.cast)
            throw new IllegalStateException("Real Hammer of Sol carrier survived the endpoint");
        var fragments=HammerOfSolFragmentFixtureChecks.check(p,cancelAfterChildren(w.scenario)?"cancel_after_children":w.scenario,w.cast,packets);
        if(cancelAfterChildren(w.scenario)){
            var childPackets=NativeHammerOfSolFragmentEvents.diagnosticPackets(w.cast);var births=childPackets.stream().filter(v->v.phase()==com.atlanticpho.destiny2mod.network.HammerOfSolFragmentPacket.BORN).toList();
            if(births.size()!=4||births.stream().anyMatch(v->v.serverTick()>end.serverTick())||childPackets.stream().filter(v->v.phase()==com.atlanticpho.destiny2mod.network.HammerOfSolFragmentPacket.REMOVED).anyMatch(v->v.serverTick()<=end.serverTick()))throw new IllegalStateException("Normal early END did not preserve all already born independent children");
        }
        if(w.targets.containsKey("outside"))HammerOfSolFragmentFixtureChecks.requireBoundaryHealth(w.cast,w.targets.get("outside"));if(w.targets.containsKey("cover"))HammerOfSolFragmentFixtureChecks.requireBoundaryHealth(w.cast,w.targets.get("cover"));
        if(w.scenario.equals("fragment_enemy")&&(w.fragmentTargetSetup==null||!HammerOfSolFragmentFixtureChecks.changedByOwnDirect(w.cast,w.targets.get("fragment_direct").getId())))throw new IllegalStateException("Actual independent child C304BF did not hurt its separately created real test enemy");
        var row=new JsonObject();row.add("actual_fragment_source_and_lifecycle",fragments);if(w.fragmentTargetSetup!=null)row.add("diagnostic_fragment_target_setup",w.fragmentTargetSetup);row.addProperty("case",w.scenario);row.addProperty("cast",w.cast);row.addProperty("start",w.start);
        row.addProperty("cancel_after_children_mode",cancelAfterChildren(w.scenario));row.addProperty("normal_slot3_uses_END_not_STOP",cancelAfterChildren(w.scenario));
        row.addProperty("requested_primary_count",requestedPrimaries(w));row.addProperty("actual_paid_primary_count",packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.ATTACK).count());
        row.addProperty("normal_kernel_super_cost",FistsRules.CHARGE);row.addProperty("actual_post_paid_charge",w.chargeAfter);
        row.addProperty("source_region_radius",NativeHammerOfSolDamage.REGION_RADIUS_SOURCE);row.addProperty("mc_region_radius",NativeHammerOfSolDamage.REGION_RADIUS_BLOCKS);
        row.add("actual_packets",new Gson().toJsonTree(packets));row.add("actual_own_damage_attempts",new Gson().toJsonTree(NativeHammerOfSolDamage.diagnosticAttempts(w.cast)));
        row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        Destiny2Mod.LOGGER.info("[HammerOfSolFixture] {}",row);w.checked=true;
        for(var target:w.targets.values())if(!target.isRemoved())target.discard();
        say(p,"CHECK "+w.cast+" PASS");
    }
    private static void checkRepeatedPrimaries(ServerPlayer p,Watch w,List<HammerOfSolLifecyclePacket> packets,HammerOfSolLifecyclePacket held,HammerOfSolLifecyclePacket end,NativeRoamingSupers.Profile profile){
        int count=requestedPrimaries(w);var attacks=packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.ATTACK).sorted(Comparator.comparingInt(HammerOfSolLifecyclePacket::ordinal)).toList();
        if(attacks.size()!=count||packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.RELEASE).count()!=count||packets.stream().anyMatch(v->v.phase()==HammerOfSolLifecyclePacket.STOP))throw new IllegalStateException("Repeated owner attack/release count or natural-end identity differs");
        var action=Objects.requireNonNull(NativeSequenceAnimations.action(181));var actionIds=new HashSet<Long>();var parents=new HashSet<Integer>();
        var attempts=NativeHammerOfSolDamage.diagnosticAttempts(w.cast);
        for(int i=0;i<count;i++){
            var attack=attacks.get(i);int ordinal=i;
            if(attack.ordinal()!=i||!com.atlanticpho.destiny2mod.network.GuardianActionIdentity.valid(attack.actionIdentity())||attack.actionIdentity()==w.cast||!actionIds.add(attack.actionIdentity()))throw new IllegalStateException("Repeated primary reused or lost its own real action identity");
            if(i>0&&attack.serverTick()-attacks.get(i-1).serverTick()<Math.max(profile.primaryCooldown(),action.duration()))throw new IllegalStateException("Diagnostic next C2S interrupted the prior authored attack or MC cooldown");
            if(attack.remainingBudget()!=held.remainingBudget()-(attack.serverTick()-held.serverTick())-(i+1)*profile.primaryCost())throw new IllegalStateException("Actual repeated primary cost was missing or paid twice");
            var releases=packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.RELEASE&&v.ordinal()==ordinal&&v.actionIdentity()==attack.actionIdentity()).toList();
            if(releases.size()!=1||!parents.add(releases.getFirst().projectileId()))throw new IllegalStateException("Repeated primary lacks a unique own released carrier");var release=releases.getFirst();
            if(release.serverTick()-attack.serverTick()!=6)throw new IllegalStateException("Repeated Hammer primary release missed its source deadline");
            var contacts=packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.CONTACT&&v.ordinal()==ordinal&&v.actionIdentity()==attack.actionIdentity()&&v.projectileId()==release.projectileId()).toList();
            var removed=packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.REMOVED&&v.ordinal()==ordinal&&v.actionIdentity()==attack.actionIdentity()&&v.projectileId()==release.projectileId()).toList();
            var complete=packets.stream().filter(v->v.phase()==HammerOfSolLifecyclePacket.REGION_COMPLETED&&v.ordinal()==ordinal&&v.actionIdentity()==attack.actionIdentity()&&v.projectileId()==release.projectileId()).toList();
            if(contacts.size()!=1||removed.size()!=1||complete.size()!=1||contacts.getFirst().serverTick()<release.serverTick()||removed.getFirst().serverTick()<contacts.getFirst().serverTick()||complete.getFirst().serverTick()<contacts.getFirst().serverTick())throw new IllegalStateException("Repeated parent lost its independent true collision/completion/removal");
            var contact=contacts.getFirst();var own=attempts.stream().filter(a->a.event().projectile()==release.projectileId()).toList();
            for(var a:own)if(a.event().inventoryHash()!=HASH||a.event().cast()!=w.cast||a.event().tick()!=contact.serverTick()
                ||!Set.of(NativeHammerOfSolDamage.Kind.DIRECT,NativeHammerOfSolDamage.Kind.REGION).contains(a.event().kind())
                ||a.event().source()!=(a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT?0x80C2FAB1:0x80C3D664)
                ||a.event().work()!=(a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT?-1:0)
                ||a.event().component()!=(a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT?0x80C2FAAF:0x80C36DC8))throw new IllegalStateException("Repeated parent borrowed another source/contact damage identity");
            for(var a:own)if(a.event().kind()==NativeHammerOfSolDamage.Kind.REGION&&Math.abs(a.weight()-NativeHammerOfSolDamage.weight(a.distanceSource()/NativeHammerOfSolDamage.REGION_RADIUS_SOURCE))>1e-5)throw new IllegalStateException("Repeated region lost its own source falloff");
            if(own.stream().noneMatch(a->a.target()==w.targets.get("near").getId()&&a.event().kind()==NativeHammerOfSolDamage.Kind.REGION&&a.visible()&&a.accepted()&&a.after()<a.before()&&a.distanceSource()<=NativeHammerOfSolDamage.REGION_RADIUS_SOURCE))throw new IllegalStateException("A repeated own region did not actually damage its near target");
            if(own.stream().anyMatch(a->a.target()==w.targets.get("outside").getId()))throw new IllegalStateException("Repeated parent crossed the independent R3.3 source boundary");
            if(w.targets.containsKey("direct")&&own.stream().noneMatch(a->a.target()==w.targets.get("direct").getId()&&a.event().kind()==NativeHammerOfSolDamage.Kind.DIRECT&&a.accepted()&&a.after()<a.before()))throw new IllegalStateException("A repeated own direct event failed its actual enemy collision");
        }
        if(attempts.stream().anyMatch(a->!parents.contains(a.event().projectile())))throw new IllegalStateException("Unknown parent damaged an entity in repeated-owner flow");
        long expectedEnd=held.serverTick()+profile.durationTicks()-(long)count*profile.primaryCost();
        if(end.serverTick()<expectedEnd||end.serverTick()>expectedEnd+1)throw new IllegalStateException("Natural repeated budget END did not use the actual total paid primary cost");
    }
    private HammerOfSolFullFixture(){}
}
