package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.enemy.fallen.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.SourceExpandedPerks;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.gametest.*;

/** Real damage events plus the explicitly bounded published-point PvP adapter. */
@GameTestHolder("destiny2mod_perks") @PrefixGameTestTemplate(false)
public final class SourceScorchTests {
    @GameTest(template="empty") public static void pvpPointsInterpolateWithoutPveMultipliers(GameTestHelper h){
        int[] stacks={1,30,50,60,80,81,99};float[] values={3,5,6.5f,7.21f,8.64f,8.64f,8.64f};
        for(int i=0;i<stacks.length;i++)near(SourcePerkBridge.scorchPvpTick(stacks[i]),values[i],"published PvP endpoint or explicit upper clamp "+stacks[i]);
        near(SourcePerkBridge.scorchPvpTick(0),0,"no stacks means no tick");
        near(SourcePerkBridge.scorchPvpTick(15),3+2f*14/29,"first-segment MC interpolation");
        near(SourcePerkBridge.scorchPvpTick(40),5.75f,"middle-segment MC interpolation");
        near(SourcePerkBridge.scorchPvpTick(55),6.855f,"60-stack threshold has no extra PvE multiplier");
        near(SourcePerkBridge.scorchPvpTick(70),7.925f,"last-segment MC interpolation");
        near(SourceExpandedPerks.scorchPveTick(40,false),11.64f,"PvE non-boss formula unchanged");
        near(SourceExpandedPerks.scorchPveTick(80,true),17.1175f,"PvE boss and >=60 modifier unchanged");
        h.succeed();
    }
    @GameTest(template="empty") public static void actualBurnSurvivesIncomingAndFinalDamageAmplification(GameTestHelper h){
        var p=player(h);var shot=shot(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));target.setNoAi(true);target.setHealth(.5f);
        boolean[] observed={false,false};
        Consumer<LivingIncomingDamageEvent> amplify=e->{if(e.getEntity()==target&&e.getSource() instanceof SourcePerkBridge.ScorchDamageSource){observed[0]=true;e.setAmount(e.getAmount()*20);}};
        Consumer<LivingDamageEvent.Pre> finalAmplify=e->{if(e.getEntity()==target&&e.getSource() instanceof SourcePerkBridge.ScorchDamageSource scorch){
            check(scorch.shot().weaponId().equals(shot.weaponId()),"burn preserves original weapon attribution");
            observed[1]=true;e.setNewDamage(e.getNewDamage()*10);
        }};
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingIncomingDamageEvent.class,amplify);
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingDamageEvent.Pre.class,finalAmplify);
        new SourcePerkBridge().scorch(p,shot,target,80);
        h.runAfterDelay(11,()->{try {
            check(observed[0]&&observed[1],"real delayed scorch traversed both damage amplification stages");
            check(target.isAlive(),"200-fold amplified scorch cannot kill");near(target.getHealth(),.001f,"clamp applies to final health damage");
            h.succeed();
        }finally{NeoForge.EVENT_BUS.unregister(amplify);NeoForge.EVENT_BUS.unregister(finalAmplify);SourcePerkBridge.clear(p);target.discard();}});
    }
    @GameTest(template="empty") public static void scorchConsumesBothPlayerShieldsBeforeHealthClamp(GameTestHelper h){
        var attacker=player(h);var target=player(h);var shot=shot(attacker);target.setHealth(.5f);
        target.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),7f);new SourcePerkBridge().overshield(target,5,200);
        var server=h.getLevel().getServer();boolean priorPvp=server.isPvpAllowed();
        float voidBefore=SourcePerkBridge.overshieldAmount(target);
        float[] damage={Float.NaN,Float.NaN,Float.NaN};int[] events={0,0,0};
        Consumer<LivingIncomingDamageEvent> incoming=e->{if(e.getEntity()==target)events[0]++;};
        Consumer<LivingDamageEvent.Pre> capture=e->{if(e.getEntity()==target){events[1]++;damage[0]=e.getNewDamage();}};
        Consumer<LivingDamageEvent.Pre> afterVoid=e->{if(e.getEntity()==target)damage[1]=e.getNewDamage();};
        Consumer<LivingDamageEvent.Post> post=e->{if(e.getEntity()==target){events[2]++;damage[2]=e.getNewDamage();}};
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,LivingIncomingDamageEvent.class,incoming);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,LivingDamageEvent.Pre.class,capture);
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingDamageEvent.Pre.class,afterVoid);
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingDamageEvent.Post.class,post);
        try {
            // GameTestServer never enables MinecraftServer's default-false PvP
            // flag. Prove that gate first, then enable PvP only for this real hit.
            server.setPvpAllowed(false);
            boolean denied=target.hurt(new SourcePerkBridge.ScorchDamageSource(attacker.damageSources().indirectMagic(attacker,attacker),shot),20);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("SOURCE_SCORCH_SHIELD_GATE pvp=false accepted={} incoming={} pre={} post={} void={} shield={} health={}",denied,events[0],events[1],events[2],SourcePerkBridge.overshieldAmount(target),target.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),target.getHealth());
            check(!denied&&events[0]==0&&events[1]==0&&events[2]==0,"disabled PvP rejects before incoming/pre/post events");
            near(SourcePerkBridge.overshieldAmount(target),voidBefore,"PvP gate leaves overshield untouched");near(target.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),7,"PvP gate leaves guardian shield untouched");near(target.getHealth(),.5f,"PvP gate leaves health untouched");
            server.setPvpAllowed(true);check(target.canHarmPlayer(attacker),"fixture explicitly permits actual PvP damage");
            boolean accepted=target.hurt(new SourcePerkBridge.ScorchDamageSource(attacker.damageSources().indirectMagic(attacker,attacker),shot),20);
            String diagnostics="accepted="+accepted+", incoming/pre/post="+java.util.Arrays.toString(events)+", beforeShield/afterVoid/finalHealthDamage="+java.util.Arrays.toString(damage)+", void="+SourcePerkBridge.overshieldAmount(target)+", shield="+target.getData(ModAttachmentTypes.PLAYER_SHIELD.get())+", health="+target.getHealth();
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("SOURCE_SCORCH_SHIELD_ACCEPT pvp=true {}",diagnostics);
            check(accepted&&events[0]==1&&events[1]==1&&events[2]==1,"one actual accepted damage traverses all event stages: "+diagnostics);
            check(damage[0]>8,"actual mitigated damage can deplete both shields: "+diagnostics);
            near(damage[1],damage[0]-voidBefore,"HIGH overshield consumes exactly its PvP share before NORMAL capture");
            near(SourcePerkBridge.overshieldAmount(target),0,"HIGH overshield consumes before nonlethal clamp");
            near(target.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),0,"LOW guardian shield consumes before nonlethal clamp");
            near(damage[2],.499f,"Post contains only capped final health damage");
            check(target.isAlive(),"shield overflow burn remains nonlethal");near(target.getHealth(),.001f,"only remaining health damage is capped");
        }finally{server.setPvpAllowed(priorPvp);NeoForge.EVENT_BUS.unregister(incoming);NeoForge.EVENT_BUS.unregister(capture);NeoForge.EVENT_BUS.unregister(afterVoid);NeoForge.EVENT_BUS.unregister(post);SourcePerkBridge.clear(attacker);SourcePerkBridge.clear(target);}
        h.succeed();
    }
    @GameTest(template="empty") public static void scorchConsumesCaptainShieldBeforeHealthClamp(GameTestHelper h){
        var p=player(h);var shot=shot(p);var target=FallenRegistry.type("captain").get().create(h.getLevel());
        target.setVariant(FallenVariant.defaultFor("captain"));target.setNoAi(true);target.getAttribute(Attributes.ARMOR).setBaseValue(0);target.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);
        target.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));h.getLevel().addFreshEntity(target);target.setHealth(.5f);
        try {
            check(target.hurt(new SourcePerkBridge.ScorchDamageSource(p.damageSources().indirectMagic(p,p),shot),100),"actual Captain burn accepted");
            near(target.shield(),0,"LOW Fallen shield fully depleted before final health clamp");
            check(target.isAlive(),"Captain survives burn spill");near(target.getHealth(),.001f,"Captain remaining health receives only capped spill");
        }finally{SourcePerkBridge.clear(p);target.discard();}
        h.succeed();
    }
    @GameTest(template="empty") public static void ignitionStillKillsAfterOneHundredStacks(GameTestHelper h){
        var p=player(h);var shot=shot(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));target.setNoAi(true);target.setHealth(.5f);
        boolean[] ordinaryWeaponExplosion={false};
        Consumer<LivingIncomingDamageEvent> capture=e->{if(e.getEntity()==target){ordinaryWeaponExplosion[0]=e.getSource() instanceof ShotContext.GunDamageSource&&!(e.getSource() instanceof SourcePerkBridge.ScorchDamageSource);}};
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingIncomingDamageEvent.class,capture);
        try {
            new SourcePerkBridge().scorch(p,shot,target,100);
            check(ordinaryWeaponExplosion[0],"ignition retains weapon attribution without burn marker");check(!target.isAlive(),"100-stack ignition remains lethal");
        }finally{NeoForge.EVENT_BUS.unregister(capture);SourcePerkBridge.clear(p);target.discard();}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=120) public static void acquiredSpeedBoosterPersistsWhileSprintingAfterAmplifiedExpires(GameTestHelper h){
        var p=player(h);var neverAmplified=player(h);var bridge=new SourcePerkBridge();p.setSprinting(true);neverAmplified.setSprinting(true);
        p.setData(ModAttachmentTypes.AMPLIFIED.get(),51);
        for(int i=0;i<50;i++){SourcePerkBridge.tickPlayer(p);SourcePerkBridge.tickPlayer(neverAmplified);}
        check(bridge.speedBooster(p),"2.5-second amplified sprint acquires booster");check(!bridge.speedBooster(neverAmplified),"unamplified sprint cannot acquire booster");
        SourcePerkBridge.tickPlayer(p);check(!bridge.amplified(p),"amplified expires while sprinting");
        for(int tick=1;tick<=45;tick++)h.runAfterDelay(tick,()->{SourcePerkBridge.tickPlayer(p);check(bridge.speedBooster(p),"acquired booster refreshes during continuous sprint without amplified");});
        h.runAfterDelay(46,()->{p.setSprinting(false);SourcePerkBridge.tickPlayer(p);check(bridge.speedBooster(p),"stopping begins existing two-second linger");});
        h.runAfterDelay(84,()->check(bridge.speedBooster(p),"booster remains before forty ticks since last sprint"));
        h.runAfterDelay(86,()->{try {
            check(!bridge.speedBooster(p),"booster expires after stopping for forty ticks");p.setSprinting(true);SourcePerkBridge.tickPlayer(p);
            check(!bridge.speedBooster(p),"expired booster cannot reactivate without amplified");h.succeed();
        }finally{SourcePerkBridge.clear(p);SourcePerkBridge.clear(neverAmplified);}});
    }
    private static ServerPlayer player(GameTestHelper h){
        var profile=new GameProfile(UUID.randomUUID(),"SourceScorch");var transport=new FakePlayer(h.getLevel(),profile);
        var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),profile,net.minecraft.server.level.ClientInformation.createDefault());
        p.connection=transport.connection;p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        try{var immunity=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");immunity.setAccessible(true);immunity.setInt(p,0);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
        p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),0f);p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));return p;
    }
    private static ShotContext shot(ServerPlayer p){
        var gun=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());((GunItem)gun.getItem()).initializeStoredComponents(gun);ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;return ShotContext.capture(p,gun);
    }
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static void near(float value,float expected,String why){check(Math.abs(value-expected)<.0001f,why+": "+value+" != "+expected);}
}
