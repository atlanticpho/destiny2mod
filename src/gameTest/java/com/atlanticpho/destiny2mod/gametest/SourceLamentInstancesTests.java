package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.*;

/** Actual registered sword -> accepted attack -> production contact -> actual
 * LivingEntity.hurt/events. Contact is explicitly positioned for deterministic
 * combat checks; original animation contact timing is covered by client smoke. */
@GameTestHolder("destiny2mod_lament_instances") @PrefixGameTestTemplate(false)
public final class SourceLamentInstancesTests {
    @GameTest(template="empty") public static void existingLamentTraitRegression(GameTestHelper h) {
        SourceBatchPerkTests.sourceLamentIndependentInstancesAndHealing(h);
    }
    @GameTest(template="empty") public static void threeAcceptedInstancesAndNoRepeatedContact(GameTestHelper h) {
        try(var f=new Fixture(h,"3487253372",true,false)) {
            f.contact();check(f.target.attempts==3&&f.target.accepted==3,"three actual hurts accepted despite vanilla cooldown");
            check(stacks(f.gun)==4,"one stack for each of three actual hits");near(f.player.getHealth()-f.health,3*f.player.getMaxHealth()*7/200,"three separate heals");
            f.contact();check(f.target.attempts==3,"later sweep of the same target does not repeat any instance");
            check(AmmoEconomy.count(f.gun)==19,"one accepted attack consumes one round");
            near(f.target.amounts.get(0)/f.target.amounts.get(1),539f/135,"reference main/secondary share");
            check(f.target.sources.stream().allMatch(s->s instanceof ShotContext.GunDamageSource shot&&shot.shot().weaponId().equals(ShotContext.weaponId(f.gun))),"all instances retain weapon attribution");
        }h.succeed();
    }
    @GameTest(template="empty") public static void incomingCancellationDoesNotHealOrStack(GameTestHelper h) {
        try(var f=new Fixture(h,"3487253372",true,false)) {
            int[] events={0};Consumer<LivingIncomingDamageEvent> cancel=e->{if(e.getEntity()==f.target&&++events[0]==2)e.setCanceled(true);};
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingIncomingDamageEvent.class,cancel);
            try{f.contact();}finally{NeoForge.EVENT_BUS.unregister(cancel);}
            check(events[0]==3&&f.target.attempts==3&&f.target.accepted==2,"one cancelled hurt is not a successful instance");
            check(stacks(f.gun)==3,"only two successful instances stack");near(f.player.getHealth()-f.health,2*f.player.getMaxHealth()*7/200,"only two successful instances heal");
        }h.succeed();
    }
    @GameTest(template="empty") public static void preZeroDamageFollowsActualHurtAcceptance(GameTestHelper h) {
        try(var f=new Fixture(h,"3487253372",true,false)) {
            int[] events={0};float hp=f.target.getHealth();Consumer<LivingDamageEvent.Pre> zero=e->{if(e.getEntity()==f.target){events[0]++;e.setNewDamage(0);}};
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingDamageEvent.Pre.class,zero);
            try{f.contact();}finally{NeoForge.EVENT_BUS.unregister(zero);}
            check(events[0]==3,"each original hurt reaches real Pre event");near(f.target.getHealth(),hp,"Pre zero removes health damage");
            check(stacks(f.gun)==1+f.target.accepted,"onHit follows actual hurt return, not speculative Pre semantics");
            near(f.player.getHealth()-f.health,f.target.accepted*f.player.getMaxHealth()*7/200,"heal matches actual accepted count");
        }h.succeed();
    }
    @GameTest(template="empty") public static void lethalMainStopsSecondaryAndKillsOnce(GameTestHelper h) { lethal(h,false); }
    @GameTest(template="empty") public static void lethalSecondaryStopsLastAndKillsOnce(GameTestHelper h) { lethal(h,true); }
    private static void lethal(GameTestHelper h,boolean second) {
        try(var f=new Fixture(h,"3487253372",true,false)) {
            f.target.setHealth(second?1.5f:1);int[] kills={0},incoming={0};
            Consumer<LivingIncomingDamageEvent> amount=e->{if(e.getEntity()==f.target&&++incoming[0]==1&&second)e.setAmount(1);};
            Consumer<LivingDeathEvent> death=e->{if(e.getEntity()==f.target){kills[0]++;check(e.getSource() instanceof ShotContext.GunDamageSource s&&s.shot().weaponId().equals(ShotContext.weaponId(f.gun)),"lethal original weapon attribution");}};
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingIncomingDamageEvent.class,amount);
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingDeathEvent.class,death);
            try{f.contact();f.contact();}finally{NeoForge.EVENT_BUS.unregister(amount);NeoForge.EVENT_BUS.unregister(death);}
            int expected=second?2:1;check(f.target.accepted==expected&&f.target.attempts==expected,"death stops later instances immediately");
            check(kills[0]==1,"one actual death event");check(stacks(f.gun)==1+expected,"lethal hit still awards exactly one stack");
            near(f.player.getHealth()-f.health,expected*f.player.getMaxHealth()*7/200,"lethal instance heals once");
        }h.succeed();
    }
    @GameTest(template="empty") public static void heavyCapturesTierBeforeConsumingStacks(GameTestHelper h) {
        var f=new Fixture(h,"3487253372",true,false);
        try {
            f.contact();check(stacks(f.gun)==4,"real revved light earned four stacks");
            check(SourceSwordCombat.attack(f.player,true),"heavy actually queued in live combo");
            var action=(SourceSwordProfile.Action)field(f.state,"action");
            long delay=(long)Math.ceil(action.durationSeconds*(Double)field(f.state,"timeScale")*20)+2;
            // Keep the live target in ticking chunks, outside the queued light's reach.
            f.target.setPos(f.player.position().add(0,0,6));
            h.runAfterDelay(delay,()->{
                try(f) {
                    // Actual server game time advances; guard dispatch completes
                    // the original light clock and starts the queued heavy.
                    SourceSwordCombat.guard(f.player,false);
                    check(stacks(f.gun)==0,"heavy consumed four earned stacks at action start");
                    var state=SharedPerkEffects.state(f.gun);state.putInt("batch_lament_stacks",9);f.gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
                    f.target.attempts=0;f.target.accepted=0;f.target.amounts.clear();f.target.sources.clear();
                    f.target.setPos(f.player.position().add(0,0,1.5));
                    f.contact();check(f.target.accepted==3,"special heavy has three accepted instances: attempts="+f.target.attempts+" accepted="+f.target.accepted+" removed="+f.target.isRemoved()+" health="+f.target.getHealth()+" plan="+field(f.state,"damageInstances"));
                    near(f.target.amounts.get(0)/f.target.amounts.get(1),1054f/198,"heavy reference shares");
                    var plan=(SourceSwordDamageInstances)field(f.state,"damageInstances");near(plan.main()+2*plan.secondary(),1.54f,"heavy retains four-stack snapshot after live changes");
                    check(stacks(f.gun)==9,"heavy hits do not grant light stacks");check(AmmoEconomy.count(f.gun)==18,"light and heavy each spend ammo once");
                    check("native.80a8ab7e".equals(SourceSwordCombat.actionState(f.player).clip()),"unchanged original special-heavy clip");
                }h.succeed();
            });
        }catch(RuntimeException|Error failure){f.close();throw failure;}
    }
    @GameTest(template="empty") public static void ordinaryThreeSwordsKeepSingleDamageInstance(GameTestHelper h) {
        for(String id:List.of("1270948323","3487253372","3366545721"))try(var f=new Fixture(h,id,false,false)) {
            f.contact();check(f.target.accepted==1,"ordinary sword stays one damage instance: "+id);
            check(AmmoEconomy.count(f.gun)==19,"ordinary sword spends one round: "+id);
            check("native.80a8a909".equals(SourceSwordCombat.actionState(f.player).clip()),"ordinary first light original clip: "+id);
        }h.succeed();
    }
    @GameTest(template="empty") public static void holsterDuringInstanceStopsRemainingDamage(GameTestHelper h) {
        try(var f=new Fixture(h,"3487253372",true,false)) {
            Consumer<LivingDamageEvent.Post> swap=e->{if(e.getEntity()==f.target)f.player.getInventory().selected=1;};
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingDamageEvent.Post.class,swap);
            try{f.contact();}finally{NeoForge.EVENT_BUS.unregister(swap);}
            check(f.target.attempts==1&&f.target.accepted==1,"identity invalidation stops remaining instances");
        }h.succeed();
    }
    private static int stacks(ItemStack gun){return SharedPerkEffects.state(gun).getInt("batch_lament_stacks");}
    private static Object field(Object object,String name){try{var f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}catch(Exception e){throw new AssertionError(e);}}
    private static final class Fixture implements AutoCloseable {
        final ServerPlayer player;final ItemStack gun;final Target target;final Object state;final float health;
        Fixture(GameTestHelper h,String id,boolean revved,boolean heavy) {
            player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"LamentInstances"));
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));player.setYRot(0);player.setXRot(0);player.setOnGround(true);
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_"+id+"_gun"));
            check(item instanceof SourceSwordItem,"real registered sword");gun=new ItemStack(item);((SourceSwordItem)item).initializeStoredComponents(gun);
            gun.set(ModDataComponents.GUN_RESERVE.get(),20);ShotContext.ensureWeaponId(gun);player.getInventory().setItem(0,gun);player.getInventory().selected=0;
            player.setHealth(player.getMaxHealth()/2);health=player.getHealth();
            SourceSwordCombat.guard(player,revved);check(SourceSwordCombat.attack(player,heavy),"actual attack accepted");
            try{var states=SourceSwordCombat.class.getDeclaredField("STATES");states.setAccessible(true);state=((Map<?,?>)states.get(null)).get(player.getUUID());}catch(Exception e){throw new AssertionError(e);}
            target=new Target(h);target.setPos(player.position().add(0,0,1.5));h.getLevel().addFreshEntity(target);
        }
        void contact(){
            var c=new SourceSwordProfile.Contact();c.damage=20;c.reachBlocks=3;c.hitPaddingBlocks=.2;c.maxTargets=1;
            try{var method=SourceSwordCombat.class.getDeclaredMethod("contact",ServerPlayer.class,state.getClass(),SourceSwordProfile.Contact.class,Vec3.class,float.class);method.setAccessible(true);method.invoke(null,player,state,c,player.position(),player.getYRot());}catch(Exception e){throw new AssertionError(e);}
        }
        public void close(){SourceSwordCombat.logout(new PlayerEvent.PlayerLoggedOutEvent(player));target.discard();}
    }
    private static final class Target extends Zombie {
        int attempts,accepted;final List<Float> amounts=new ArrayList<>();final List<DamageSource> sources=new ArrayList<>();
        Target(GameTestHelper h){super(EntityType.ZOMBIE,h.getLevel());setNoAi(true);setNoGravity(true);setSilent(true);
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);getAttribute(Attributes.ARMOR).setBaseValue(0);getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);setHealth(1000);}
        @Override public boolean hurt(DamageSource source,float amount){attempts++;amounts.add(amount);sources.add(source);boolean result=super.hurt(source,amount);if(result)accepted++;return result;}
    }
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static void near(float actual,float expected,String why){check(Math.abs(actual-expected)<.0001f,why+": "+actual+" != "+expected);}
}
