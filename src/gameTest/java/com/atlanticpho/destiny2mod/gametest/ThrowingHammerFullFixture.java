package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.ThrowingHammerLifecyclePacket;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Paid real slot2 casts in a dedicated development world. No fake hit,
 * synthetic lifecycle packet, particle injection or free preview is admitted. */
@EventBusSubscriber(modid="destiny2mod")
public final class ThrowingHammerFullFixture {
    private static final class Watch {
        final String scenario;long cast=-1,start=-1;boolean paid,aborted,seeded;
        BlockPos reference=new BlockPos(-3,80,4);
        final Map<String,net.minecraft.world.entity.monster.Husk> targets=new LinkedHashMap<>();
        Watch(String name){scenario=name;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.throwingHammerFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2hammerfull");for(var scenario:List.of("ground","enemy","pickup","cancel","late","side"))root.then(Commands.literal(scenario).executes(c->{prepare(c.getSource().getPlayerOrException(),scenario);return 1;}));
        root.then(Commands.literal("abort").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);NativeMeleeAnimations.cancel(p);w.aborted=true;return 1;}));
        root.then(Commands.literal("pickup_now").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);var hit=packet(w,2);if(hit==null)throw new IllegalStateException("No actual Hammer rest point");p.teleportTo(p.serverLevel(),hit.position().x,hit.position().y+.1,hit.position().z,0,10);return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));e.getDispatcher().register(root);
    }
    private static Watch required(ServerPlayer p){return Objects.requireNonNull(WATCHES.get(p.getUUID()),"Missing Hammer development fixture");}
    private static ThrowingHammerLifecyclePacket packet(Watch w,int phase){return NativeThrowingHammerEvents.diagnosticPacket(w.cast,phase);}
    private static net.minecraft.world.entity.monster.Husk target(ServerPlayer p,Watch w,String key,Vec3 point){
        var mob=Objects.requireNonNull(EntityType.HUSK.create(p.serverLevel()));mob.addTag("hammer_fixture");mob.setNoAi(true);mob.setPersistenceRequired();mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);mob.moveTo(point.x,point.y,point.z,180,0);p.serverLevel().addFreshEntity(mob);w.targets.put(key,mob);return mob;
    }
    private static void prepare(ServerPlayer p,String scenario){var level=p.serverLevel();GuardianAbilities.cancel(p);
        NativeSkillMetricChecks.check(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeMeleeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==852252789L)selected=i;
        if(selected<0)throw new IllegalStateException("Missing Throwing Hammer actual action");NativeMeleeAnimations.select(p,selected);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-16;x<=16;x++)for(int z=-12;z<=65;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=100;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        for(var entity:level.getEntities((Entity)null,new AABB(-20,79,-20,20,110,70),x->x.getTags().contains("hammer_fixture")||x.getTags().contains("barricade_fixture")||x instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==852252789L))entity.discard();
        var w=new Watch(scenario);if(scenario.equals("enemy"))target(p,w,"direct",new Vec3(.5,80,5));
        level.setBlock(w.reference,Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(level,.5,80,.5,0,scenario.equals("late")?-70:scenario.equals("enemy")||scenario.equals("side")?0:35);p.setDeltaMovement(Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        WATCHES.put(p.getUUID(),w);GuardianAbilities.sync(p);p.sendSystemMessage(Component.literal("[HammerFixture] READY "+scenario));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){
        var w=WATCHES.get(p.getUUID());if(w==null)continue;var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(w.cast<0&&action!=null){w.cast=action.instance();w.start=action.start();w.paid=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0;if(!w.paid)throw new IllegalStateException("Hammer cast did not spend actual melee energy");p.sendSystemMessage(Component.literal("[HammerFixture] PAID "+w.cast+" "+w.start));}
        var contact=packet(w,2);if(contact!=null&&!w.seeded){w.seeded=true;var point=contact.position();
            target(p,w,"near",point.add(1.5,.025,0));target(p,w,"outside",point.add(NativeThrowingHammerDamage.TERMINAL_RADIUS_BLOCKS+.7,.025,0));
            if(w.scenario.equals("side")){
                // A real one-block scale reference follows the real contact, away from the +X recipient rays.
                p.serverLevel().setBlock(w.reference,Blocks.AIR.defaultBlockState(),2);
                w.reference=BlockPos.containing(point.add(-3,0,2));
                p.serverLevel().setBlock(w.reference,Blocks.STONE.defaultBlockState(),2);
                Destiny2Mod.LOGGER.info("[HammerSideReference] cast={} actualContact={} reference={}",w.cast,point,w.reference);
            }
            if(w.scenario.equals("ground")){target(p,w,"cover",point.add(-1.8,.025,0));var block=BlockPos.containing(point.add(-.9,0,0));for(int y=0;y<3;y++)for(int z=-1;z<=1;z++)p.serverLevel().setBlock(block.offset(0,y,z),Blocks.STONE.defaultBlockState(),2);}
        }
    }}
    private static void check(ServerPlayer p){var w=required(p);if(w.cast<=0||!w.paid)throw new IllegalStateException("No real paid Hammer cast");
        for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.castIdentity()==w.cast&&g.inventoryHash()==852252789L)throw new IllegalStateException("Hammer carrier survived endpoint/pickup");
        var release=packet(w,1);var hit=packet(w,2);
        if(w.scenario.equals("cancel")){if(!w.aborted||release!=null||hit!=null||packet(w,7)!=null)throw new IllegalStateException("Pre-release cancellation leaked Hammer gameplay");}
        else {if(release==null||hit==null||release.serverTick()!=w.start+6||packet(w,6)==null)throw new IllegalStateException("Hammer actual release/contact/marker incomplete");
            if(packet(w,6).serverTick()!=hit.serverTick()+20)throw new IllegalStateException("Source1s child did not follow actual contact");
            if(w.scenario.equals("pickup")){if(packet(w,5)==null||packet(w,7)!=null||packet(w,8)!=null||packet(w,9)!=null||!NativeThrowingHammerDamage.diagnosticEvents(w.cast).isEmpty())throw new IllegalStateException("Pickup failed to cancel delayed burst");}
            else {if(packet(w,7)==null||packet(w,8)==null||packet(w,9)==null||packet(w,7).serverTick()!=hit.serverTick()+190||packet(w,8).serverTick()!=hit.serverTick()+200||packet(w,9).serverTick()!=hit.serverTick()+200)throw new IllegalStateException("Independent source parallel clocks wrong");
                if(w.scenario.equals("late")&&packet(w,9).serverTick()<=release.serverTick()+240)throw new IllegalStateException("Late-contact case did not cross old launch lifetime");
                var damage=NativeThrowingHammerDamage.diagnosticEvents(w.cast);if(damage.stream().noneMatch(r->r.target()==w.targets.get("near").getId()&&r.accepted()&&r.event().kind()==NativeThrowingHammerDamage.Kind.TERMINAL&&r.event().tick()==hit.serverTick()+200))throw new IllegalStateException("Own terminal event failed near recipient");
                if(damage.stream().anyMatch(r->r.target()==w.targets.get("outside").getId()||w.targets.containsKey("cover")&&r.target()==w.targets.get("cover").getId()))throw new IllegalStateException("Terminal event crossed radius/cover");
            }
            if(w.scenario.equals("enemy")&&(w.targets.get("direct").getHealth()>=100||!hit.entityContact()))throw new IllegalStateException("Real direct enemy contact absent");
        }
        Destiny2Mod.LOGGER.info("[HammerLifecycleDiagnostic] scenario={} cast={} accepted={} release={} contact={} terminal={} sourceDamage={}",w.scenario,w.cast,w.start,release,hit,packet(w,9),NativeThrowingHammerDamage.diagnosticEvents(w.cast));
        p.sendSystemMessage(Component.literal("[HammerFixture] CHECK "+w.cast+" PASS"));
    }
    private ThrowingHammerFullFixture(){}
}
