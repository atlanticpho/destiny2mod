package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.TargetDamageProfile;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.Gson;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.gametest.*;

/** Synthetic arithmetic fixtures only. These numbers are NOT Destiny damage data. */
@GameTestHolder("destiny2mod_target_damage")
@PrefixGameTestTemplate(false)
public final class TargetDamageTests {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void near(float actual,float expected){check(Math.abs(actual-expected)<.001f,actual+" != "+expected);}
    private static TargetDamageProfile fixture(){
        var rows=new HashMap<String,TargetDamageProfile.Response>();
        String[] targets={"player","minor","major","ultra","boss"};
        for(int i=0;i<targets.length;i++)rows.put(targets[i],new TargetDamageProfile.Response(10+i*10,30+i*10,5+i*5));
        return new TargetDamageProfile(1,"SYNTHETIC_TEST_ONLY","test",rows);
    }
    private static ServerPlayer player(GameTestHelper h){
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"DamageTest")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setGameMode(GameType.SURVIVAL);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get()));
        return p;
    }
    private static ShotContext shot(ServerPlayer p,int light){
        var captured=ShotContext.capture(p,p.getMainHandItem());
        return new ShotContext(p.getUUID(),captured.weaponId(),captured.weaponSnapshot(),99,light,fixture(),10,5,.1f);
    }
    private static LivingEntity cow(GameTestHelper h){return h.spawn(EntityType.COW,new BlockPos(2,2,2));}
    private static void rejects(Runnable action){
        try{action.run();}catch(IllegalArgumentException expected){return;}
        throw new AssertionError("Invalid source profile was accepted");
    }
    @GameTest(template="empty")
    public static void sameShotSelectsPlayerAndAllEnemyRanks(GameTestHelper h){
        var p=player(h);var s=shot(p,0);var target=cow(h);
        near(s.impactDamage(p,10,false),1);near(s.impactDamage(p,10,true),3);
        int i=0;
        for(var rank:EnemyRank.values()){
            EnemyAttachmentTypes.setRank(target,rank);
            near(s.impactDamage(target,10,false),2+i);
            near(s.impactDamage(target,10,true),4+i);
            near(s.blastDamage(target,5),1+i*.5f);i++;
        }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void modifiersAndPrecisionAppliedOnce(GameTestHelper h){
        var p=player(h);var s=shot(p,0);var target=cow(h);
        // 1.5 perk * .5 range / 3 pellets = .25, not a second head multiplier.
        near(s.impactDamage(target,10*1.5f*.5f/3,true),1);
        near(s.blastDamage(target,5*.5f),.5f);
        near(s.impactDamage(target,0,true),0);
        h.succeed();
    }
    private static final class Bullet extends DestinyBullet {
        Bullet(ServerPlayer p){super(p.level(),p,10,1,0,20);}
        void impact(LivingEntity target){onHitEntity(new EntityHitResult(target,target.position().add(0,target.getBbHeight()*.9,0)));}
    }
    @GameTest(template="empty")
    public static void projectileKeepsProfileAfterWeaponSwap(GameTestHelper h){
        var p=player(h);var s=shot(p,0);var target=cow(h);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        var bullet=new Bullet(p);bullet.setShotContext(s);
        float before=target.getHealth();bullet.impact(target);near(before-target.getHealth(),4);
        h.succeed();
    }
    @GameTest(template="empty")
    public static void lightScalingHappensOnceAfterNativeResponse(GameTestHelper h){
        var p=player(h);var s=shot(p,100);var target=cow(h);
        EnemyAttachmentTypes.setLight(target,120);
        float before=target.getHealth();
        target.hurt(s.damageSource(p.damageSources().playerAttack(p),false),s.impactDamage(target,10,false));
        near(before-target.getHealth(),2*DamageScaler.dealMultiplier(-20));
        h.succeed();
    }
    @GameTest(template="empty")
    public static void legacyDamageRemainsUnchanged(GameTestHelper h){
        var p=player(h);var s=new ShotContext(p.getUUID(),"test",p.getMainHandItem().copy(),2.3f,0);
        near(s.impactDamage(cow(h),7,true),16.1f);near(s.impactDamage(p,7,false),7);near(s.blastDamage(p,4),4);
        h.succeed();
    }
    @GameTest(template="empty")
    public static void oneGrenadeResolvesDirectAndBlastPerVictim(GameTestHelper h) throws Exception {
        var p=player(h);
        p.setPos(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(1,12,1))));
        var gun=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,gun);
        var captured=ShotContext.capture(p,gun);
        var s=new ShotContext(p.getUUID(),captured.weaponId(),captured.weaponSnapshot(),99,0,
            fixture(),captured.referenceBody(),captured.referenceBlast(),.1f);
        var minor=cow(h);var boss=cow(h);EnemyAttachmentTypes.setRank(boss,EnemyRank.BOSS);
        var grenade=com.atlanticpho.destiny2mod.entity.MountaintopGrenade.launch(p,gun,s);
        float minorBefore=minor.getHealth(),bossBefore=boss.getHealth();
        var detonate=grenade.getClass().getDeclaredMethod("detonate",net.minecraft.world.phys.HitResult.class);
        detonate.setAccessible(true);
        detonate.invoke(grenade,new EntityHitResult(minor,minor.getBoundingBox().getCenter()));
        near(minorBefore-minor.getHealth(),3); // 2 direct + 1 blast; no legacy player scalar.
        near(bossBefore-boss.getHealth(),2.5f); // same explosion, boss blast response only.
        check(grenade.isRemoved(),"grenade did not terminate");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void deserializationIsImmutableAndRejectsPartialProfiles(GameTestHelper h){
        Gson gson=new Gson();var profile=fixture();
        var copy=gson.fromJson(gson.toJson(profile),TargetDamageProfile.class);
        near(copy.impact("minor",true,.1f,1),4);
        try{copy.targets().clear();throw new AssertionError("Mutable shot profile");}catch(UnsupportedOperationException expected){}
        var partial=new HashMap<>(profile.targets());partial.remove("boss");
        rejects(()->new TargetDamageProfile(1,"test","test",partial));
        rejects(()->new TargetDamageProfile.Response(Float.NaN,1,0));
        rejects(()->new TargetDamageProfile.Response(1,1,-1));
        rejects(()->copy.impact("player",false,0,1));
        rejects(()->copy.blast("minor",.1f,-1));
        rejects(()->copy.impact("player",false,Float.MAX_VALUE,Float.MAX_VALUE));
        h.succeed();
    }
}

