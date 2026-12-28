package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.*;

/** Actual server clock and accepted registered sword inputs. Fake players are
 * advanced explicitly, allowing a truly late update without sleeping the server. */
@GameTestHolder("destiny2mod_lament_instances") @PrefixGameTestTemplate(false)
public final class SourceSwordWindowTests {
    @GameTest(template="empty") public static void threeSwordsTransitionAtOriginalDeadline(GameTestHelper h) {
        var all=List.of(new Fixture(h,"1270948323",false),new Fixture(h,"3366545721",true),new Fixture(h,"3487253372",false));
        all.getFirst().later(.30,()->{
            for(var f:all){check(f.attack(false),"real in-window follow-up accepted");check(f.ammo()==19,"no early charge");}
            all.getFirst().later(.55,()->{
                try {
                    for(var f:all){var old=f.timeline();f.advance();var t=SourceSwordCombat.followUpTransition(f.player);
                        check(t!=null&&"light_2".equals(f.action()),"grounded original next node on every sword: "+f.describe()+", transition="+t);
                        check(t.deadlineTick()==t.fromTick()+10,"0.466 source deadline rounds to tick10");
                        check(t.oldContactsConsumed()<t.oldContactCount()&&old.consumed()==t.oldContactsConsumed(),"old tail excluded");
                        check(f.ammo()==18,"one round per actual action");}
                }finally{all.forEach(Fixture::close);}h.succeed();
            });
        });
    }
    @GameTest(template="empty") public static void strykerFollowupUsesOwnWindowAndAmmo(GameTestHelper h) {
        var f=new Fixture(h,"2490460292",false);
        f.later(.35,()->{
            check(f.attack(true)&&f.ammo()==19,"Stryker queues with no early ammo charge");
            f.later(.65,()->{
                f.advance();
                check("light_1".equals(f.action())&&f.ammo()==19,"Still in light at tick 13");
                f.later(.70,()->{
                    try{
                        f.advance();
                        var t=SourceSwordCombat.followUpTransition(f.player);
                        check(t!=null&&t.deadlineTick()==t.fromTick()+14&&"heavy".equals(f.action()),"Stryker heavy follows on tick 14 "+f.describe());
                        check(f.ammo()==18,"Charge only the two accepted swings");
                    }finally{f.close();}
                    h.succeed();
                });
            });
        });
    }
    @GameTest(template="empty") public static void strykerEmptyUsesUnpoweredAttack(GameTestHelper h) {
        var f=new Fixture(h,"2490460292",false);
        f.ammo(0);
        f.later(2.0,()->{
            try{
                f.advance();
                check(f.attack(true)&&"empty".equals(f.action())&&f.ammo()==0,"Stryker empty heavy uses source empty clip "+f.describe());
            }finally{f.close();}
            h.succeed();
        });
    }
    @GameTest(template="empty") public static void outsideWindowsKeepFullClipQueue(GameTestHelper h) {
        var early=new Fixture(h,"1270948323",false);var late=new Fixture(h,"3366545721",false);
        check(early.attack(false),"pre-window request retained");
        late.later(.75,()->{
            check(late.attack(false),"post-window request retained");early.advance();
            check("light_1".equals(early.action())&&"light_1".equals(late.action()),"neither outside click truncates original clip");
            early.later(1.30,()->{try{early.advance();late.advance();
                check("light_2".equals(early.action())&&"light_2".equals(late.action()),"both full queues execute once");
                check(SourceSwordCombat.followUpTransition(early.player)==null&&SourceSwordCombat.followUpTransition(late.player)==null,"outside queue never reported as early");
                check(early.ammo()==18&&late.ammo()==18,"outside queue costs preserved");
            }finally{early.close();late.close();}h.succeed();});
        });
    }
    @GameTest(template="empty") public static void lateUpdateDoesNotDrainOldContactTail(GameTestHelper h) {
        var f=new Fixture(h,"1270948323",false);
        f.later(.30,()->{f.attack(false);var old=f.timeline();f.later(1.40,()->{try{
            f.advance();var t=SourceSwordCombat.followUpTransition(f.player);check(t!=null,"late selected window still executes");
            check(t.executedTick()>t.deadlineTick(),"fixture actually delivers a late server update");
            check(t.oldContactsConsumed()==old.consumed()&&old.consumed()<t.oldContactCount(),"late tick stops at original accepted boundary");
            int ammo=f.ammo();f.advance();check(f.ammo()==ammo&&ammo==18,"same late tick cannot duplicate next action");
        }finally{f.close();}h.succeed();});});
    }
    @GameTest(template="empty") public static void insufficientAmmoAtClickCannotReserveEarlyWindow(GameTestHelper h) {
        var f=new Fixture(h,"1270948323",false);
        f.later(.30,()->{f.ammo(0);f.attack(false);f.ammo(19);f.later(.60,()->{try{
            f.advance();check("light_1".equals(f.action())&&SourceSwordCombat.followUpTransition(f.player)==null,"click preflight rejects early reservation before later replenishment");
            check(f.ammo()==19,"failed reservation never charges");
        }finally{f.close();}h.succeed();});});
    }
    @GameTest(template="empty") public static void executionFailureKeepsAndDrainsOldTimeline(GameTestHelper h) {
        var f=new Fixture(h,"1270948323",false);
        f.later(.30,()->{f.attack(false);var old=f.timeline();f.later(.65,()->{
            f.ammo(0);f.advance();check("light_1".equals(f.action()),"execution preflight failure retains activity");
            check(old.consumed()==f.expectedContacts(),"failed transition drains all currently due old samples");
            f.ammo(19);f.later(.80,()->{f.advance();check("light_1".equals(f.action()),"failed early reservation does not revive after replenishment");
                f.later(1.30,()->{try{f.advance();check("light_2".equals(f.action())&&f.ammo()==18,"original full queue can run later");
                    check(old.consumed()==f.original.contacts.size(),"no original contact lost through failure");
                }finally{f.close();}h.succeed();});
            });
        });});
    }
    @GameTest(template="empty") public static void airborneAndHolsterInvalidatePendingEarlyTransition(GameTestHelper h) {
        var air=new Fixture(h,"1270948323",false);var holster=new Fixture(h,"3366545721",false);
        air.later(.30,()->{air.attack(false);holster.attack(false);air.player.setOnGround(false);holster.player.getInventory().selected=1;
            air.later(.60,()->{try{air.advance();holster.advance();
                check("light_1".equals(air.action())&&air.ammo()==19,"airborne executes no grounded early branch");
                check(SourceSwordCombat.actionState(holster.player)==null&&holster.ammo()==19,"holster clears bound pending action");
            }finally{air.close();holster.close();}h.succeed();});
        });
    }
    @GameTest(template="empty") public static void newGuardContextRetainsOriginalFullQueueChoices(GameTestHelper h) {
        var light=new Fixture(h,"3487253372",false);var heavy=new Fixture(h,"3487253372",false);
        light.later(.30,()->{light.guard(true);heavy.guard(true);light.attack(false);heavy.attack(true);
            light.later(.60,()->{light.advance();heavy.advance();
                check("light_1".equals(light.action())&&"light_1".equals(heavy.action()),"new guarded input does not misuse ordinary node windows");
                light.later(1.30,()->{try{light.advance();heavy.advance();
                    check("powered_light_1".equals(light.action())&&"powered_heavy".equals(heavy.action()),"original accepted guarded context selects powered clips at completion");
                    check(light.ammo()==18&&heavy.ammo()==18,"guarded queues charged once");
                }finally{light.close();heavy.close();}h.succeed();});
            });
        });
    }
    @GameTest(template="empty") public static void poweredLoopUsesOriginalTwoThreeNodesAfterGuardRelease(GameTestHelper h) {
        var f=new Fixture(h,"3487253372",true);
        f.later(.50,()->{f.attack(false);check("powered_light_2".equals(f.action()),"powered1 immediate source deadline to2");
            f.later(.40,()->{f.guard(false);f.attack(false);f.later(.55,()->{f.advance();check("powered_light_3".equals(f.action()),"released guard retains live Banshee next3");
                f.later(.40,()->{f.attack(false);f.later(.55,()->{try{f.advance();
                    check("powered_light_2".equals(f.action()),"original third returns to second, never modulo first");
                    check(f.ammo()==16,"four powered actions cost four rounds");
                }finally{f.close();}h.succeed();});});
            });});
        });
    }
    @GameTest(template="empty") public static void contactCallbackFailureRestoresRemainingOldSamples(GameTestHelper h) {
        // Use the template's already entity-ticking column for this live contact.
        // A newly forced distant platform can expose blocks before its entities.
        var f=new Fixture(h,"1270948323",false,false,h.absolutePos(new BlockPos(1,0,1)).atY(100));
        f.later(.30,()->{f.attack(false);var old=f.timeline();
            var target=new CountedTarget(h);target.setPos(f.player.position().add(0,0,1));
            check(h.getLevel().addFreshEntity(target),"contact fixture target accepted by entity manager");
            f.later(.65,()->{
            target.setBoundingBox(f.player.getBoundingBox().inflate(4));
            int enumerated=h.getLevel().getEntitiesOfClass(CountedTarget.class,target.getBoundingBox()).size();
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SwordWindowTest] callback fixture before target={} enumerated={} box={} oldConsumed={} state={}",target.getId(),enumerated,target.getBoundingBox(),old.consumed(),f.describe());
            check(enumerated==1,"contact target is actually enumerable before production sweep");
            Consumer<LivingDamageEvent.Post> removeAmmo=e->{if(e.getEntity()==target&&e.getSource() instanceof com.atlanticpho.destiny2mod.combat.SourceSwordDamageSource)f.ammo(0);};
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingDamageEvent.Post.class,removeAmmo);
            try{f.advance();com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SwordWindowTest] callback fixture after accepted={} ammo={} oldConsumed={} state={} motion={}",target.accepted,f.ammo(),old.consumed(),f.describe(),SourceSwordCombat.actorMotion(f.player));
                check(target.accepted==1,"real accepted old contact invokes side effect exactly once: accepted="+target.accepted+", ammo="+f.ammo()+", consumed="+old.consumed());
                check("light_1".equals(f.action())&&f.ammo()==0,"post-contact preflight failure retains old action");
                check(old.consumed()==f.expectedContacts(),"remaining old samples drain after failed new action");
                f.advance();check(target.accepted==1,"retry does not duplicate old contact");
            }finally{NeoForge.EVENT_BUS.unregister(removeAmmo);target.discard();f.close();}h.succeed();
        });});
    }
    @GameTest(template="empty") public static void releasedHeavyEndsIntoOriginalOrdinaryLightThree(GameTestHelper h) {
        var f=new Fixture(h,"3487253372",true,true);
        check("powered_heavy".equals(f.action()),"accepted revved overhead starts original heavy");
        check((Double)field(f.state,"energy")==0,"existing MC special heavy consumes all sword energy");
        f.later(.30,()->{f.guard(false);f.attack(false);var old=f.timeline();
            var window=f.original.followUps.getFirst();
            check("light_3".equals(window.nextAction)&&"light".equals(window.nextChain),"actual original window points to normal third light");
            f.later(.90,()->{try{f.advance();var t=SourceSwordCombat.followUpTransition(f.player);
                check(t!=null&&"light_3".equals(f.action()),"released heavy transitions to original normal light3");
                long deadline=(long)Math.ceil(t.fromTick()+window.transitionSeconds*t.timeScale()*20-1e-8);
                check(t.deadlineTick()==deadline&&t.deadlineTick()<t.fromTick()+f.original.durationSeconds*t.timeScale()*20,"exact source .8 window precedes full 1.5 clip");
                check(old.consumed()==t.oldContactsConsumed()&&old.consumed()<t.oldContactCount(),"heavy tail stops at selected source boundary");
                check("native.80a8a90e".equals(SourceSwordCombat.actionState(f.player).clip()),"original ordinary third-light clip");
                var shot=(ShotContext)field(f.state,"shot");var plan=(SourceSwordDamageInstances)field(f.state,"damageInstances");
                check(plan.count()==1&&!com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.shieldPiercing(shot.weaponSnapshot()),"normal next node has one ordinary instance and no shield piercing");
                check(!com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_lament_revved"),"accepted next action is not relabeled revved");
                check(f.ammo()==18&&(Double)field(f.state,"energy")==0,"two actual actions consume two ammo without additional heavy energy spend");
            }finally{f.close();}h.succeed();});
        });
    }
    @GameTest(template="empty") public static void releasedHeavyKeepsOnlyTheRemainingInputWindow(GameTestHelper h) {
        var first=new Fixture(h,"3487253372",true,true);
        var last=new Fixture(h,"3487253372",true,true);
        var after=new Fixture(h,"3487253372",true,true);
        var cases=List.of(first,last,after);
        for(var f:cases)f.guard(false);
        first.later(1.50,()->{
            for(var f:cases){
                f.advance();
                check(f.timeline()==null,"heavy playback ended before the late input");
                check(f.ammo()==19,"no automatic second spend");
            }
        });
        for(int i=0;i<cases.size();i++){
            var f=cases.get(i);
            int offset=31+i;
            f.later(offset/20.0,()->{
                try{
                    // FakePlayer has no gravity ticks. Let the MC collider resolve the
                    // final vertical sample against the platform before grounded input.
                    f.player.move(net.minecraft.world.entity.MoverType.SELF,new Vec3(0,-f.player.getGravity(),0));
                    check(f.player.onGround(),"grounded input requires real platform contact");
                    check(f.attack(false),"light accepted after playback "+offset);
                    var t=SourceSwordCombat.followUpTransition(f.player);
                    if(offset<=32){
                        check(t!=null&&"powered_heavy".equals(t.fromAction())&&"light_3".equals(f.action()),"late follow-up at tick "+offset+": "+f.describe());
                        check(t.receivedTick()-t.fromTick()==offset&&t.executedTick()==t.receivedTick(),"exact late transition clock");
                        check(t.oldContactsConsumed()==t.oldContactCount(),"no discarded late contacts");
                    }else{
                        check(t==null&&"light_1".equals(f.action()),"expired window must start a fresh chain: "+f.describe());
                    }
                    check(f.ammo()==18,"single ammo charge for late input");
                }finally{f.close();}
                if(f==after)h.succeed();
            });
        }
    }
    @GameTest(template="empty") public static void heldGuardCannotRelabelHeavyNextOrdinaryNode(GameTestHelper h) {
        var f=new Fixture(h,"3487253372",true,true);
        f.later(.30,()->{f.attack(false);f.later(.90,()->{try{f.advance();
            check("powered_heavy".equals(f.action())&&SourceSwordCombat.followUpTransition(f.player)==null,"held guard context refuses ordinary original next node");
            check(SourceSwordCombat.actionState(f.player).queued(),"original full-length queue remains the explicit MC fallback");
            check(f.ammo()==19&&(Double)field(f.state,"energy")==0,"rejected early transition costs no extra ammo or energy");
        }finally{f.close();}h.succeed();});});
    }
    private static final class CountedTarget extends Zombie {
        int accepted;
        CountedTarget(GameTestHelper h){super(EntityType.ZOMBIE,h.getLevel());setNoAi(true);setNoGravity(true);getAttribute(Attributes.MAX_HEALTH).setBaseValue(10000);setHealth(10000);}
        @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){boolean result=super.hurt(source,amount);if(result){
            if(source instanceof com.atlanticpho.destiny2mod.combat.SourceSwordDamageSource)accepted++;
            else com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SwordWindowTest] unrelated fixture damage {}",source);
        }return result;}
    }
    private static final class Fixture implements AutoCloseable {
        private static int arena;
        final List<net.minecraft.world.level.ChunkPos> forcedChunks=new ArrayList<>();boolean closed;
        final GameTestHelper helper;final ServerPlayer player;final ItemStack gun;final Object state;final SourceSwordProfile.Action original;boolean guarded;
        Fixture(GameTestHelper h,String id,boolean guard){this(h,id,guard,false);}
        Fixture(GameTestHelper h,String id,boolean guard,boolean heavy) {
            this(h,id,guard,heavy,new BlockPos(2000+48*arena++,100,2000));
        }
        Fixture(GameTestHelper h,String id,boolean guard,boolean heavy,BlockPos origin) {
            helper=h;player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SwordWindow"));
            // Each fake player gets a real flat platform long enough for the
            // original lunge chain. It is not ticked by vanilla gravity; merely
            // setting onGround in an empty template would leave it floating.
            // Platforms are deliberately isolated from other parallel tests;
            // load their entity sections as well as their block chunks.
            for(int x=(origin.getX()-4)>>4;x<=(origin.getX()+8)>>4;x++)for(int z=(origin.getZ()-4)>>4;z<=(origin.getZ()+28)>>4;z++) {
                var chunk=new net.minecraft.world.level.ChunkPos(x,z);forcedChunks.add(chunk);h.getLevel().setChunkForced(x,z,true);
            }
            for(int x=-4;x<=8;x++)for(int z=-4;z<=28;z++)
                h.getLevel().setBlockAndUpdate(origin.offset(x,-1,z),net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
            player.setPos(Vec3.atBottomCenterOf(origin));player.setYRot(0);player.setXRot(0);player.setOnGround(true);
            check(!player.level().noCollision(player,player.getBoundingBox().move(0,-1e-5,0)),"fixture has real floor collision before initial attack");
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_"+id+"_gun"));check(item instanceof SourceSwordItem,"registered sword");
            gun=new ItemStack(item);((SourceSwordItem)item).initializeStoredComponents(gun);ammo(20);ShotContext.ensureWeaponId(gun);
            player.getInventory().setItem(0,gun);player.getInventory().selected=0;guard(guard);check(attack(heavy),"initial actual action");
            try{var map=SourceSwordCombat.class.getDeclaredField("STATES");map.setAccessible(true);state=((Map<?,?>)map.get(null)).get(player.getUUID());}
            catch(Exception e){throw new AssertionError(e);}original=(SourceSwordProfile.Action)field(state,"action");
        }
        int ammo(){return AmmoEconomy.count(gun);}void ammo(int value){gun.set(ModDataComponents.GUN_RESERVE.get(),value);}
        boolean attack(boolean heavy){boolean accepted=SourceSwordCombat.attack(player,heavy);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SwordWindowTest] input heavy={} accepted={} ground={} floor={} pos={} state={}",heavy,accepted,player.onGround(),!player.level().noCollision(player,player.getBoundingBox().move(0,-1e-5,0)),player.position(),SourceSwordCombat.actionState(player));
            return accepted;}
        void guard(boolean value){guarded=value;SourceSwordCombat.guard(player,value);}void advance(){SourceSwordCombat.guard(player,guarded);}
        String action(){var s=SourceSwordCombat.actionState(player);return s==null?null:s.action();}
        SourceSwordTimeline timeline(){return (SourceSwordTimeline)field(state,"timeline");}
        String describe(){return "action="+action()+", ground="+player.onGround()+", floor="+!player.level().noCollision(player,player.getBoundingBox().move(0,-1e-5,0))+", tick="+player.level().getGameTime()+", started="+field(state,"actionStarted")+", scale="+field(state,"timeScale")+", chain="+field(state,"chain")+", pendingWindow="+field(state,"pendingFollowUp");}
        int expectedContacts(){double seconds=(player.level().getGameTime()/20.0-(Double)field(state,"actionStarted"))/(Double)field(state,"timeScale");return (int)original.contacts.stream().filter(c->c.timeSeconds<=seconds+1e-9).count();}
        void later(double sourceSeconds,Runnable task){
            long target=(long)Math.ceil(((Double)field(state,"actionStarted")+sourceSeconds*(Double)field(state,"timeScale"))*20-1e-8);
            helper.runAfterDelay(Math.max(1,target-player.level().getGameTime()),()->{try{task.run();}catch(RuntimeException|Error e){close();throw e;}});
        }
        public void close(){if(closed)return;closed=true;SourceSwordCombat.logout(new PlayerEvent.PlayerLoggedOutEvent(player));
            for(var chunk:forcedChunks)helper.getLevel().setChunkForced(chunk.x,chunk.z,false);}
    }
    private static Object field(Object owner,String name){try{var f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);}catch(Exception e){throw new AssertionError(e);}}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
}
