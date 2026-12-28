package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Test sourceSet only. Prepares a complete cast arena, never plays any effect.
 * The real client ability request must pass the production server path. */
@EventBusSubscriber(modid="destiny2mod")
public final class SolarGrenadeFullFixture {
    private record Watch(ServerPlayer player,String scenario,long started,int lastProjectiles,int lastCooldown,long actualCast) {}
    private static final Map<Long,java.util.Set<UUID>> completed=new LinkedHashMap<>();
    private static final Map<UUID,Watch> watches=new LinkedHashMap<>();
    private static final Map<UUID,Watch> fusionHistory=new LinkedHashMap<>();
    private record FusionAttachment(int projectile,Vec3 offset,float yaw,int moves) {}
    private static final Map<UUID,FusionAttachment> fusionAttachments=new LinkedHashMap<>();
    private static final class FusionConstruct {
        final BarricadeEntity front,rear;final float initial,rearInitial;float last;long contact=-1;int changes;boolean paid;
        FusionConstruct(BarricadeEntity front,BarricadeEntity rear){this.front=front;this.rear=rear;initial=last=front.health();rearInitial=rear.health();}
    }
    private static final Map<UUID,FusionConstruct> fusionConstructs=new LinkedHashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.solarGrenadeFullFixture")
            ||Boolean.getBoolean("destiny2mod.solarGrenadeFullHarness")&&System.getProperty("destiny2mod.solarGrenadeFullRole","caster").equals("caster");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        if(!enabled())return;
        var root=Commands.literal("d2solarfull");
        for(String scenario:List.of("fp","tp","steps","near","fusion_ground","fusion_entity","fusion_wall","fusion_cancel","fusion_death","fusion_barrier"))root.then(Commands.literal(scenario).executes(c->{prepare(c.getSource().getPlayerOrException(),scenario);return 1;}));
        root.then(Commands.literal("observer").executes(c->{var p=c.getSource().getPlayerOrException();diagnosticAllies(p);
            p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();p.teleportTo(p.serverLevel(),-4.5,80,-3.5,-35,0);
            GuardianAbilities.sync(p);p.sendSystemMessage(Component.literal("[SolarFullFixture] OBSERVER_CONFIGURED "+p.getGameProfile().getName()));return 1;}));
        root.then(Commands.literal("observer_ready").executes(c->{var p=c.getSource().getPlayerOrException();
            if(!p.getGameProfile().getName().equals("SolarObserver")||!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()))throw new IllegalStateException("Observer configuration was not accepted");
            for(var viewer:p.server.getPlayerList().getPlayers())viewer.sendSystemMessage(Component.literal("[SolarFullFixture] OBSERVER_READY "+p.getGameProfile().getName()));return 1;}));
        root.then(Commands.literal("diagnostic_side_view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),4.5,80,0.5,0,0);return 1;}));
        root.then(Commands.literal("diagnostic_fusion_view").executes(c->{var p=c.getSource().getPlayerOrException();
            p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.sendSystemMessage(Component.literal("[SolarFullFixture] FUSION_VIEW_READY"));return 1;}));
        root.then(Commands.literal("diagnostic_death").executes(c->{var p=c.getSource().getPlayerOrException();
            p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);
            if(p.isAlive())throw new IllegalStateException("Diagnostic lethal damage did not kill the actual caster");return 1;}));
        root.then(Commands.literal("diagnostic_thermite_hits").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{
            var p=c.getSource().getPlayerOrException();var w=watches.get(p.getUUID());long cast=LongArgumentType.getLong(c,"cast");
            if(w==null||w.actualCast()!=cast||!w.scenario().equals("near"))throw new IllegalStateException("Hit check did not name the actual near cast");
            var targets=p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,34),e->e.getTags().contains("solar_full_fixture"));
            int inside=0,outside=0;for(var target:targets){boolean center=target.getTags().contains("thermite_inside");
                if(center){inside++;if(target.getHealth()>=target.getMaxHealth())throw new IllegalStateException("Actual line center was not hit");}
                else{outside++;if(target.getHealth()!=target.getMaxHealth())throw new IllegalStateException("Actual wave damaged a side/out-of-range target");}
                Destiny2Mod.LOGGER.info("[ThermiteHitDiagnostic] cast={} center={} position={} health={}/{}",cast,center,target.position(),target.getHealth(),target.getMaxHealth());}
            if(inside!=1||outside!=3)throw new IllegalStateException("Actual combat fixture membership changed");
            p.sendSystemMessage(Component.literal("[SolarFullFixture] THERMITE_HITS "+cast+" PASS"));return 1;
        })));
        root.then(Commands.literal("diagnostic_fusion_hits").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{
            var p=c.getSource().getPlayerOrException();var w=watches.getOrDefault(p.getUUID(),fusionHistory.get(p.getUUID()));long cast=LongArgumentType.getLong(c,"cast");
            if(w==null||w.actualCast()!=cast)throw new IllegalStateException("Not the real Fusion cast");
            var targets=p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,34),e->e.getTags().contains("solar_full_fixture"));
            boolean interrupted=w.scenario().contains("cancel")||w.scenario().contains("death");
            if(targets.size()!=3)throw new IllegalStateException("Actual Fusion fixture must contain exactly three recipients: "+targets.size());
            for(var target:targets){boolean shouldHit=!interrupted&&target.getTags().contains("fusion_inside");
                Destiny2Mod.LOGGER.info("[FusionHitDiagnostic] cast={} expectedHit={} position={} health={}/{}",cast,shouldHit,target.position(),target.getHealth(),target.getMaxHealth());
                if((target.getHealth()<target.getMaxHealth())!=shouldHit)throw new IllegalStateException("Fusion damage/cover boundary differs: "+target.getTags());
            }
            if(w.scenario().equals("fusion_barrier")){
                var watch=fusionConstructs.get(p.getUUID());var events=NativeSolarGrenadeConstructDamage.diagnosticEvents(cast);
                if(watch==null||!watch.paid||watch.contact<0||watch.changes!=1||watch.front.health()!=0||events.size()!=1||watch.rear.health()!=watch.rearInitial)
                    throw new IllegalStateException("Fusion actual front contact/event or rear-barrier occlusion snapshot differs");
                var seen=events.getFirst();
                if(seen.target()!=watch.front.getId()||seen.event().kind()!=NativeSolarGrenadeDamage.Kind.FUSION||!seen.accepted()
                        ||seen.event().tick()!=watch.contact+18||seen.before()!=watch.initial||seen.after()!=0||seen.weight()!=1)
                    throw new IllegalStateException("Fusion construct used early/direct/duplicate damage or another source event");
                Destiny2Mod.LOGGER.info("[FusionConstructDiagnostic] cast={} owner={} front={} rear={} contactTick={} ownEventTick={} changes={} before={} after={} rearHealth={} weight={}",cast,watch.front.owner,watch.front.getId(),watch.rear.getId(),watch.contact,seen.event().tick(),watch.changes,seen.before(),seen.after(),watch.rear.health(),seen.weight());
            }
            p.sendSystemMessage(Component.literal("[SolarFullFixture] FUSION_HITS "+cast+" PASS"));return 1;
        })));
        root.then(Commands.literal("done").then(Commands.argument("cast",LongArgumentType.longArg(1)).then(Commands.argument("scenario",StringArgumentType.word()).executes(c->{
            var p=c.getSource().getPlayerOrException();long cast=LongArgumentType.getLong(c,"cast");String scenario=StringArgumentType.getString(c,"scenario");
            var watch=watches.values().stream().filter(w->w.actualCast()==cast&&w.scenario().equals(scenario)).findFirst().orElseThrow(()->new IllegalStateException("Full-flow barrier did not name an actual server cast"));
            var observer=p.server.getPlayerList().getPlayerByName("SolarObserver");if(observer==null||p!=watch.player()&&p!=observer)throw new IllegalStateException("Unrelated player cannot acknowledge this cast");
            var done=completed.computeIfAbsent(cast,x->new java.util.HashSet<>());done.add(p.getUUID());
            if(done.contains(watch.player().getUUID())&&done.contains(observer.getUUID()))for(var viewer:p.server.getPlayerList().getPlayers())viewer.sendSystemMessage(Component.literal("[SolarFullFixture] CASE_ACK "+cast+" "+scenario));
            return 1;
        }))));
        event.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String scenario) {
        NativeSkillMetricChecks.check(p);
        diagnosticAllies(p);
        var level=p.serverLevel();GuardianAbilities.cancel(p);NativeGrenadeGameplay.clear(p);
        fusionAttachments.remove(p.getUUID());
        fusionConstructs.remove(p.getUUID());
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int index=-1;
        long diagnosticHash=diagnosticHash();
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==diagnosticHash)index=i;
        if(index<0)throw new IllegalStateException("Solar Grenade is absent from the actual basic loadout");
        NativeGrenadeAnimations.select(p,index);
        boolean reference=Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticReference");
        boolean entityHit=Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticEntityHit");
        level.setDayTime(reference||scenario.equals("near")?18000:6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        //The isolated diagnostic world is reused. Remove prior drops so the
        //next cast's framebuffer cannot be credited with old ammo/orb VFX.
        for(var entity:level.getEntities((net.minecraft.world.entity.Entity)null,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,14),e->
                e instanceof net.minecraft.world.entity.item.ItemEntity||e instanceof net.minecraft.world.entity.ExperienceOrb
                        ||e instanceof com.atlanticpho.destiny2mod.entity.AmmoPickupEntity
                        ||e instanceof com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity))entity.discard();
        boolean flight=Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticFlight");
        for(int x=-8;x<=8;x++)for(int z=-6;z<=(flight?36:diagnosticHash==3969294337L?40:13);z++) {
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=86;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        //FP throws onto the real floor;TP uses a real wall impact. All three
        //targets are actual server LivingEntities and receive ordinary damage.
        if(scenario.equals("tp")||scenario.equals("fusion_wall"))for(int x=-4;x<=4;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,7),Blocks.STONE.defaultBlockState(),2);
        // Continue the top landing beyond the complete common-metric travel;
        // the old z24 landing ended in a three-block cliff inside the new range.
        if(scenario.equals("steps")&&diagnosticHash==3969294337L)for(int x=-4;x<=4;x++)for(int z=10;z<=40;z++)
            for(int y=80;y<=80+Math.min(2,(z-10)/3);y++)level.setBlock(new BlockPos(x,y,z),Blocks.STONE.defaultBlockState(),2);
        if(reference)for(int x=-4;x<=4;x++) {
            for(int z=4;z<=12;z++)for(int y=80;y<=Math.min(82,76+z);y++)level.setBlock(new BlockPos(x,y,z),Blocks.STONE.defaultBlockState(),2);
            for(int z=2;z<=12;z++)level.setBlock(new BlockPos(x,85,z),Blocks.STONE.defaultBlockState(),2);
        }
        NativeSolarDiagnosticFixtureCleanup.clear(level,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,50));
        boolean thermiteNear=diagnosticHash==3969294337L&&scenario.equals("near");
        boolean fusion=diagnosticHash==1013086087L;
        for(int x:fusion?new int[]{0,5,-4}:entityHit?new int[]{-2,0,2}:thermiteNear?new int[]{-1,0,1,3}:new int[]{-2,1,2}) {
            Zombie target=EntityType.HUSK.create(level);if(target==null)throw new IllegalStateException("Actual fixture target allocation failed");
            target.addTag("solar_full_fixture");target.setNoAi(true);target.setPersistenceRequired();
            if(thermiteNear&&x==0)target.addTag("thermite_inside");
            if(fusion&&x==0&&!scenario.equals("fusion_wall")&&!scenario.equals("fusion_ground")&&!scenario.equals("fusion_barrier"))target.addTag("fusion_inside");
            if(fusion&&x==0)target.addTag("fusion_anchor");
            if(fusion&&x==5)target.addTag("fusion_outside");
            if(fusion&&scenario.equals("fusion_entity")&&x==-4)target.addTag("fusion_inside");
            target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(10000);target.setHealth(target.getMaxHealth());
            double fusionOutside=NativeGrenadeGameplay.profile(1013086087L).radius()+1;
            double targetX=fusion?(x==5?.5+fusionOutside:x==-4?(scenario.equals("fusion_entity")?-.5:.5-fusionOutside):.5)
                :thermiteNear?(x==3||x==0?.5:.5+Math.signum(x)*(ThermiteWaveMotion.DAMAGE_HALF_WIDTH+.6)):x+.5;
            target.moveTo(targetX,reference?83:80,fusion?(scenario.equals("fusion_wall")?8.5:scenario.equals("fusion_ground")?NativeGrenadeGameplay.profile(1013086087L).radius()*2+3.5:6.5):thermiteNear&&x==3?ThermiteWaveMotion.RANGE+3.5:entityHit&&x==0?3.5:reference?6.1:scenario.equals("tp")?6.1:9.5,180,0);level.addFreshEntity(target);
        }
        p.teleportTo(level,0.5,80,0.5,0,fusion?(scenario.equals("fusion_ground")?35:0):flight?-8:scenario.equals("near")?35:reference?0:scenario.equals("tp")?0:8);p.setDeltaMovement(Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        if(scenario.equals("fusion_barrier")){
            var front=new BarricadeEntity(ModRegistry.BARRICADE.get(),level);front.owner=p.getUUID();front.addTag("fusion_construct_fixture");front.setYRot(0);front.setPos(.5,80,2.5);front.refreshBox();level.addFreshEntity(front);
            // Diagnostic setup only: a real low-health front pane must be
            // destroyed without retroactively exposing the rear recipient
            // during the very same explosion's already-sampled LOS phase.
            front.hurt(p.damageSources().generic(),front.health()-5);
            var rear=new BarricadeEntity(ModRegistry.BARRICADE.get(),level);rear.owner=p.getUUID();rear.addTag("fusion_construct_fixture");rear.setYRot(0);rear.setPos(.5,80,3.5);rear.refreshBox();level.addFreshEntity(rear);
            fusionConstructs.put(p.getUUID(),new FusionConstruct(front,rear));
        }
        p.inventoryMenu.broadcastFullState();GuardianAbilities.sync(p);
        watches.put(p.getUUID(),new Watch(p,scenario,level.getGameTime(),-1,-1,-1));
        p.sendSystemMessage(Component.literal("[SolarFullFixture] READY "+scenario+" "+level.getGameTime()));
        Destiny2Mod.LOGGER.info("[SolarFullServer] prepared scenario={} owner={} tick={} hash={} targets={}; awaiting real AbilityRequestPacket(1)",scenario,p.getUUID(),level.getGameTime(),diagnosticHash,thermiteNear?4:3);
    }
    private static void diagnosticAllies(ServerPlayer p) {
        if(!Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticShared"))return;
        var board=p.server.getScoreboard();
        if(Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticHostileObserver")&&p.getGameProfile().getName().equals("SolarObserver")) {
            //Exercise the real viewer relationship getter by changing only the
            //test world's MC team. Never force an original material/group.
            if(board.getPlayersTeam(p.getScoreboardName())!=null)board.removePlayerFromTeam(p.getScoreboardName());
            return;
        }
        var team=board.getPlayerTeam("solar_diag_allies");
        if(team==null)team=board.addPlayerTeam("solar_diag_allies");board.addPlayerToTeam(p.getScoreboardName(),team);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void tick(ServerTickEvent.Post event) {
        if(!enabled())return;
        for(var row:List.copyOf(watches.entrySet())) {
            var w=row.getValue();var p=w.player();if(p.isRemoved()||p.hasDisconnected()){watches.remove(row.getKey());continue;}
            long diagnosticHash=diagnosticHash();
            int projectiles=0;for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity projectile&&projectile.getOwner()==p&&projectile.inventoryHash()==diagnosticHash)projectiles++;
            if(diagnosticHash==1013086087L&&w.scenario().equals("fusion_entity")) {
                var projectile=p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,34),g->g.getOwner()==p&&g.inventoryHash()==1013086087L&&g.isResting()).stream().findFirst().orElse(null);
                var target=p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,34),z->z.getTags().contains("fusion_anchor")).stream().findFirst().orElse(null);
                if(projectile!=null&&target!=null){var a=fusionAttachments.computeIfAbsent(p.getUUID(),k->new FusionAttachment(projectile.getId(),projectile.position().subtract(target.position()),target.getYRot(),0));
                    if(a.projectile()!=projectile.getId())throw new IllegalStateException("Attachment diagnostic crossed casts");
                    Vec3 expected=target.position().add(a.offset().yRot((float)Math.toRadians(a.yaw()-target.getYRot())));double error=expected.distanceTo(projectile.position());
                    if(error>.02)throw new IllegalStateException("Fusion attachment lost actual surface offset: "+error);
                    Destiny2Mod.LOGGER.info("[FusionAttachmentDiagnostic] tick={} projectile={} moves={} point={} target={} error={}",p.level().getGameTime(),projectile.getId(),a.moves(),projectile.position(),target.position(),error);
                    if(a.moves()<8){target.setPos(target.position().add(.12,0,0));target.setYRot(target.getYRot()+5);target.setYBodyRot(target.getYRot());fusionAttachments.put(p.getUUID(),new FusionAttachment(a.projectile(),a.offset(),a.yaw(),a.moves()+1));}
                    // Keep this boundary sample outside the actual moving
                    // attachment, rather than outside its obsolete start point.
                    // Half a block covers the next fixture movement/rotation;
                    // it is a test margin, not an ability radius adjustment.
                    var outside=p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,34),z->z.getTags().contains("fusion_outside")).stream().findFirst().orElseThrow();
                    outside.setPos(projectile.getX()+NativeGrenadeGameplay.profile(1013086087L).radius()+outside.getBbWidth()/2+.5,80,projectile.getZ());}
            }
            int cooldown=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());
            var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
            long actualCast=action==null?w.actualCast():action.instance();
            if(actualCast>0&&actualCast!=w.actualCast())for(var viewer:p.server.getPlayerList().getPlayers())viewer.sendSystemMessage(Component.literal("[SolarFullFixture] CAST_ID "+actualCast+" "+w.scenario()));
            if(projectiles!=w.lastProjectiles()||cooldown>w.lastCooldown()) {
                Destiny2Mod.LOGGER.info("[SolarFullServer] scenario={} tick={} projectiles={} paidCooldown={} sourceAction={}",w.scenario(),p.level().getGameTime(),projectiles,cooldown,GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW));
            }
            watches.put(row.getKey(),new Watch(p,w.scenario(),w.started(),projectiles,cooldown,actualCast));
            if(diagnosticHash==1013086087L&&w.scenario().equals("fusion_barrier")){
                var construct=fusionConstructs.get(p.getUUID());construct.paid|=actualCast>0&&cooldown>0;
                for(var projectile:p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,new net.minecraft.world.phys.AABB(-8,79,-6,9,87,34),g->g.getOwner()==p&&g.inventoryHash()==1013086087L&&g.castIdentity()==actualCast&&g.isResting())){
                    if(construct.contact<0){
                        var closest=NativeSolarGrenadeConstructDamage.closestPoint(construct.front,projectile.position());
                        if(closest.distanceTo(projectile.position())>.1)throw new IllegalStateException("Paid Fusion did not actually attach to the front pane: projectile="+projectile.getId()+" cast="+actualCast+" position="+projectile.position()+" closest="+closest+" distance="+closest.distanceTo(projectile.position())+" frontPosition="+construct.front.position()+" frontHealth="+construct.front.health()+" rearHealth="+construct.rear.health());
                        construct.contact=p.level().getGameTime();
                    }
                }
                var events=NativeSolarGrenadeConstructDamage.diagnosticEvents(actualCast);float health=construct.front.health();
                if(events.isEmpty()&&health!=construct.initial)throw new IllegalStateException("Fusion physical barrier attachment still caused generic direct damage");
                if(health!=construct.last){construct.changes++;construct.last=health;
                    if(events.size()!=1||events.getFirst().event().tick()!=p.level().getGameTime())throw new IllegalStateException("Fusion construct health changed outside its independent event tick");}
                if(construct.rear.health()!=construct.rearInitial)throw new IllegalStateException("Fusion destroyed its front shield and incorrectly resampled rear LOS in the same event");
            }
            if(diagnosticHash==1013086087L)fusionHistory.put(row.getKey(),watches.get(row.getKey()));
            if(p.level().getGameTime()-w.started()>3600)watches.remove(row.getKey());
        }
    }
    private static long diagnosticHash(){return Boolean.getBoolean("destiny2mod.fusionGrenadeFullHarness")?1013086087L:Boolean.getBoolean("destiny2mod.thermiteGrenadeFullHarness")?3969294337L:2216698406L;}
    @SubscribeEvent public static void fusionDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if(enabled()&&Boolean.getBoolean("destiny2mod.fusionGrenadeFullHarness")&&e.getEntity().getTags().contains("solar_full_fixture"))
            Destiny2Mod.LOGGER.info("[FusionDamageCause] tick={} target={} source={} amount={}",e.getEntity().level().getGameTime(),e.getEntity().position(),e.getSource().getMsgId(),e.getAmount());
    }
    private SolarGrenadeFullFixture(){}
}
