package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig;
import com.atlanticpho.destiny2mod.entity.*;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.PerkBallistics;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.*;
import com.google.gson.Gson;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_target_damage") @PrefixGameTestTemplate(false)
public final class RarityDamageConfigTests {
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static void near(double actual, double expected) { check(Math.abs(actual-expected)<.0001, actual+" != "+expected); }
    private static GunData data(String conversion) {
        return new Gson().fromJson("{\"bullet\":{\"damage\":5},\"damage_conversion\":"+conversion+"}", GunData.class);
    }
    private static ItemStack weapon(String id) { return new ItemStack(ModRegistry.GENERATED_GUNS.get(id).value()); }
    private static ServerPlayer player(GameTestHelper h, ItemStack stack) {
        var p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "RarityDamage"));
        p.setGameMode(GameType.CREATIVE); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        p.setPos(h.absoluteVec(new Vec3(2,2,2))); return p;
    }

    @GameTest(template="empty")
    public static void eachRarityConfigMapsSourceApiTierAndReplacesBakedFactor(GameTestHelper h) {
        var values=List.of(RarityDamageConfig.BASIC,RarityDamageConfig.COMMON,RarityDamageConfig.RARE,RarityDamageConfig.LEGENDARY,RarityDamageConfig.EXOTIC);
        var previous=values.stream().map(v->v.get()).toList();
        double[] baked={.1,.2,.3,.5,.7};
        try {
            for(int i=0;i<values.size();i++) values.get(i).set(baked[i]*2);
            for(int i=0;i<values.size();i++) {
                var d=data("{\"policy\":\"rarity_damage_v1\",\"installed\":true,\"api_tier\":"+(i+2)+",\"multiplier\":"+baked[i]+"}");
                near(RarityDamageConversion.ratio(d,Rarity.EXOTIC),2);
                near(d.getBulletData().getDamageAmount(),5);
                near(RarityDamageConfig.multiplier(Rarity.values()[i]),baked[i]*2);
            }
        } finally { for(int i=0;i<values.size();i++) values.get(i).set(previous.get(i)); }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void unknownSourceAndLegacyStayUnchangedAndNestedMetadataLoads(GameTestHelper h) {
        double previous=RarityDamageConfig.COMMON.get();
        try {
            RarityDamageConfig.COMMON.set(.8);
            near(RarityDamageConversion.ratio(data("{\"policy\":\"rarity_damage_v1\",\"installed\":false,\"api_tier\":3,\"multiplier\":0.2}"),Rarity.UNCOMMON),1);
            near(RarityDamageConversion.ratio(new GunData(),Rarity.UNCOMMON),1);
            var nested=new Gson().fromJson("{\"source_gameplay\":{\"damage_conversion\":{\"policy\":\"rarity_damage_v1\",\"installed\":true,\"api_tier\":3,\"multiplier\":0.2}}}",GunData.class);
            near(RarityDamageConversion.ratio(nested,Rarity.EXOTIC),4);
            var sword=data("{\"policy\":\"rarity_damage_v1\",\"source_channel\":\"6A807A1A\",\"source_base\":{\"status\":\"evaluated\",\"value\":27.9},\"multiplier\":0.2}");
            near(RarityDamageConversion.ratio(sword,Rarity.UNCOMMON),4);
            check(!data("{\"policy\":\"rarity_damage_v1\",\"multiplier\":0.2}").getDamageConversion().applied(),"no source base must not opt in");
        } finally { RarityDamageConfig.COMMON.set(previous); }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void importedGunAndPerkUseLiveConfigButFixedRarity(GameTestHelper h) {
        double previous=RarityDamageConfig.COMMON.get();
        try {
            var stack=weapon("weapon_1310413524");
            RarityDamageConfig.COMMON.set(.2);
            float raw=GunDataAccess.exportedBaseDamage(stack); near(GunDataAccess.baseDamage(stack),raw);
            float perk=PerkBallistics.units(stack,100);
            RarityDamageConfig.COMMON.set(.4);
            stack.set(ModDataComponents.RARITY.get(),Rarity.EXOTIC);
            stack.set(ModDataComponents.TIER.get(),5);
            near(GunDataAccess.baseDamage(stack),raw*2); near(PerkBallistics.units(stack,100),perk*2);
            near(GunDataAccess.exportedBaseDamage(stack),raw);
            var unknown=weapon("weapon_2694044460"); near(GunDataAccess.baseDamage(unknown),GunDataAccess.exportedBaseDamage(unknown));
        } finally { RarityDamageConfig.COMMON.set(previous); }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void grenadeDirectAndBlastScaleOnceAndRemainSnapshot(GameTestHelper h) throws Exception {
        double previous=RarityDamageConfig.COMMON.get();
        MountaintopGrenade first=null,second=null;
        try {
            var stack=weapon("weapon_2037589099");var p=player(h,stack);
            var direct=MountaintopGrenade.class.getDeclaredField("directDamage");direct.setAccessible(true);
            var blast=MountaintopGrenade.class.getDeclaredField("blastDamage");blast.setAccessible(true);
            RarityDamageConfig.COMMON.set(.2); first=MountaintopGrenade.launch(p,stack,ShotContext.capture(p,stack));
            check(first!=null,"actual rocket launch"); float oldDirect=direct.getFloat(first),oldBlast=blast.getFloat(first);
            check(oldDirect>0&&oldBlast>0,"separate verified channels");
            RarityDamageConfig.COMMON.set(.4); second=MountaintopGrenade.launch(p,stack,ShotContext.capture(p,stack));
            near(direct.getFloat(second),oldDirect*2);near(blast.getFloat(second),oldBlast*2);
            near(direct.getFloat(first),oldDirect);near(blast.getFloat(first),oldBlast);
        } finally { if(first!=null)first.discard();if(second!=null)second.discard();RarityDamageConfig.COMMON.set(previous); }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void projectileFalloffRetainsExportedReferenceAndZeroConfigIsFinite(GameTestHelper h) throws Exception {
        double previous=RarityDamageConfig.COMMON.get();
        try {
            var stack=weapon("weapon_1310413524");var p=player(h,stack);
            float raw=GunDataAccess.exportedBaseDamage(stack);
            var points=new LinkedList<ExtraDamage.DistanceDamagePair>(); points.add(new ExtraDamage.DistanceDamagePair(10,raw*.5f));
            RarityDamageConfig.COMMON.set(.4);
            var bullet=new DestinyBullet(h.getLevel(),p,GunDataAccess.baseDamage(stack),1,0,40);
            bullet.setFalloff(Vec3.ZERO,raw,0,false,points);bullet.setPos(0,0,10);
            var falloff=DestinyBullet.class.getDeclaredMethod("applyFalloff");falloff.setAccessible(true);
            near((float)falloff.invoke(bullet),raw);
            RarityDamageConfig.COMMON.set(0d);
            near((float)falloff.invoke(bullet),raw); // already launched damage is frozen
            var zero=new DestinyBullet(h.getLevel(),p,GunDataAccess.baseDamage(stack),1,0,40);
            zero.setFalloff(Vec3.ZERO,raw,0,false,points);zero.setPos(0,0,10);
            near((float)falloff.invoke(zero),0);
        } finally { RarityDamageConfig.COMMON.set(previous); }
        h.succeed();
    }
}
