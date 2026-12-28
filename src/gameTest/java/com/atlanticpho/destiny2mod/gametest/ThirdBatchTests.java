package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.workshop.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("destiny2mod")
@PrefixGameTestTemplate(false)
public final class ThirdBatchTests {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static ServerPlayer player(GameTestHelper h){
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"WorkshopTest")) {
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setPos(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(1,2,1))));
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);return p;
    }
    private static ItemStack gun(ServerPlayer p,boolean exotic,boolean adept){
        var stack=adept?WorkshopLoot.adeptGun(1200,ResourceLocation.parse("destiny2mod:test")):
            new ItemStack(exotic?ModRegistry.SWEET_BUSINESS_GUN.get():ModRegistry.MINDBENDERS_GUN.get());
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkRegistry.firstSlots(((GunItem)stack.getItem()).getGunId(stack),exotic?Rarity.EXOTIC:Rarity.LEGENDARY));
        stack.set(ModDataComponents.TIER.get(),5);ShotContext.ensureWeaponId(stack);p.getInventory().setItem(p.getInventory().selected,stack);return stack;
    }
    private static int rev(ItemStack s){return s.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0);}
    private static String act(ServerPlayer p,int op,int arg){return Workshop.execute(p,ShotContext.weaponId(p.getMainHandItem()),rev(p.getMainHandItem()),op,arg);}
    private static void give(ServerPlayer p,String name,int count){Workshop.give(p,new ItemStack(Workshop.material(name),count));}
    private static void station(GameTestHelper h){h.setBlock(new BlockPos(2,2,1),Blocks.SMITHING_TABLE);}
    private static void kill(GameTestHelper h,ServerPlayer p,ShotContext shot){
        var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
        check(target.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),10000),"real gun damage accepted");
        check(!target.isAlive(),"target died");
    }
    @GameTest(template="empty")
    public static void modPaymentReplacementAndReplay(GameTestHelper h){
        var p=player(h);var g=gun(p,false,false);Workshop.credit(p,5000);
        check(act(p,Workshop.INSTALL_MOD,1588595445).equals("操作完成"),"install");
        check(WeaponMods.investment(g,"2715839340")==15,"native recoil investment");
        check(!Workshop.execute(p,ShotContext.weaponId(g),0,Workshop.INSTALL_MOD,1334978104).equals("操作完成"),"stale revision");
        check(act(p,Workshop.INSTALL_MOD,1334978104).equals("操作完成"),"replace");
        check(WeaponMods.investment(g,"2715839340")==0 && WeaponMods.timing(g,"draw")==.9f,"replace, no stacking");
        check(act(p,Workshop.REMOVE_MOD,0).equals("操作完成")&&Workshop.balance(p)==5000,"free removal");
        check(g.get(ModDataComponents.WEAPON_PERK_DATA.get()).mods().isEmpty(),"reusable plug cannot mint items");h.succeed();
    }
    @GameTest(template="empty")
    public static void adeptSlotGateAndPersistence(GameTestHelper h){
        var p=player(h);var normal=gun(p,false,false);
        check(!act(p,Workshop.INSTALL_MOD,3).equals("操作完成"),"legacy index rejected");
        check(act(p,Workshop.INSTALL_MOD,1334978104).equals("操作完成"),"native slot");
        var restored=ItemStack.parseOptional(p.level().registryAccess(),(net.minecraft.nbt.CompoundTag)normal.save(p.level().registryAccess()));
        check(WeaponMods.active(restored,1334978104L),"NBT preserves native mod");
        var exotic=gun(p,true,false);exotic.set(ModDataComponents.ADEPT.get(),true);
        check(!WeaponMods.isAdept(exotic),"exotic cannot become adept by flag alone");h.succeed();
    }
    @GameTest(template="empty")
    public static void magazineChangesConserveRounds(GameTestHelper h){
        var p=player(h);var g=gun(p,false,false);int before=((GunItem)g.getItem()).getCurrentAmmoCount(g);
        Workshop.credit(p,5000);act(p,Workshop.INSTALL_MOD,(int)3336648220L);
        check(((GunItem)g.getItem()).getCurrentAmmoCount(g)==before,"install never grants rounds even when ammo component absent");
        int cap=GunDataAccess.magazineSize(g);g.set(ModDataComponents.GUN_AMMO.get(),cap);
        int ammoBefore=AmmoEconomy.count(g);act(p,Workshop.REMOVE_MOD,0);
        check(((GunItem)g.getItem()).getCurrentAmmoCount(g)==GunDataAccess.magazineSize(g),"shrunk mag bounded");
        check(AmmoEconomy.count(g)-ammoBefore==cap-GunDataAccess.magazineSize(g),"overflow refunded exactly");h.succeed();
    }
    @GameTest(template="empty")
    public static void reshapePreservesInvestmentAndRequiresStation(GameTestHelper h){
        var p=player(h);var g=gun(p,false,true);var d=g.get(ModDataComponents.WEAPON_PERK_DATA.get()).withMasterwork(6,217,903);g.set(ModDataComponents.WEAPON_PERK_DATA.get(),d);
        Workshop.credit(p,10000);give(p,"enhancement_core",2);var identity=ShotContext.weaponId(g);var source=g.get(ModDataComponents.WEAPON_SOURCE.get());
        check(!act(p,Workshop.RESHAPE,0).equals("操作完成") && Workshop.balance(p)==10000,"no station no charge");station(h);
        check(act(p,Workshop.RESHAPE,0).equals("操作完成"),"part reshape");var next=g.get(ModDataComponents.WEAPON_PERK_DATA.get());
        check(!Objects.equals(d.barrel(),next.barrel()),"another barrel");
        check(d.masterworkTier()==next.masterworkTier() && d.masterworkProgress()==next.masterworkProgress() && d.masterworkKills()==next.masterworkKills() && d.masterworkStat()==next.masterworkStat(),"growth untouched");
        check(d.trait1().equals(next.trait1()) && d.originTrait().equals(next.originTrait()) && d.mods().equals(next.mods()),"unrequested columns untouched");
        check(identity.equals(ShotContext.weaponId(g)) && source.equals(g.get(ModDataComponents.WEAPON_SOURCE.get())) && WeaponMods.isAdept(g),"identity source tier quality retained");
        check(Workshop.balance(p)==10000-WorkshopRules.server.partCost() && Workshop.count(p,Workshop.material("enhancement_core"))==1,"part cost once");h.succeed();
    }
    @GameTest(template="empty")
    public static void costlyReshapeRejectsMissingMaterialsAndStaleRequests(GameTestHelper h){
        var p=player(h);var g=gun(p,false,false);station(h);Workshop.credit(p,10000);give(p,"enhancement_prism",1);
        var saved=g.copy();check(!act(p,Workshop.RESHAPE,2).equals("操作完成"),"T5 needs alloy");
        check(ItemStack.isSameItemSameComponents(saved,g) && Workshop.balance(p)==10000,"failed transaction untouched");give(p,"ascendant_alloy",1);
        for(int i=0;i<10 && rev(g)==0;i++)act(p,Workshop.RESHAPE,2);
        check(rev(g)==1,"trait reroll applied");check(Workshop.balance(p)==10000-WorkshopRules.server.traitCost(),"one charge");
        check(Workshop.count(p,Workshop.material("ascendant_alloy"))==0 && Workshop.count(p,Workshop.material("enhancement_prism"))==0,"materials paid");
        check(!Workshop.execute(p,ShotContext.weaponId(g),0,Workshop.RESHAPE,2).equals("操作完成"),"paid replay rejected");h.succeed();
    }
    @GameTest(template="empty")
    public static void catalystChallengeAndActivation(GameTestHelper h){
        var p=player(h);var g=gun(p,true,false);var beforeInstall=ShotContext.capture(p,g);give(p,"sweetbusiness_catalyst",1);
        check(act(p,Workshop.INSTALL_CATALYST,0).equals("操作完成"),"install catalyst");
        Catalyst.onKill(g,beforeInstall);check(Catalyst.progress(g)==0,"in-flight preinstallation shot does not count");
        check(!act(p,Workshop.ACTIVATE_CATALYST,0).equals("操作完成"),"cannot activate early");
        g.set(ModDataComponents.CATALYST_KILLS.get(),Catalyst.goal(g)-1);kill(h,p,ShotContext.capture(p,g));
        check(Catalyst.progress(g)==Catalyst.goal(g) && !Catalyst.active(g),"threshold requires confirmation");
        check(act(p,Workshop.ACTIVATE_CATALYST,0).equals("操作完成") && Catalyst.active(g),"explicit activation");
        check(g.get(ModDataComponents.WEAPON_PERK_DATA.get()).masterworkKills()==1,"masterwork grows independently");
        var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)g.save(h.getLevel().registryAccess()));
        check(Catalyst.active(restored) && Catalyst.goal(restored)==Catalyst.goal(g),"catalyst survives save");h.succeed();
    }
    @GameTest(template="empty")
    public static void catalystDelayedKillUsesOriginalGun(GameTestHelper h){
        var p=player(h);var a=gun(p,true,false);give(p,"sweetbusiness_catalyst",1);act(p,Workshop.INSTALL_CATALYST,0);var shot=ShotContext.capture(p,a);
        p.getInventory().selected=1;var b=gun(p,true,false);kill(h,p,shot);
        check(Catalyst.progress(a)==1 && Catalyst.progress(b)==0,"original gun gets delayed kill");
        var cow=h.spawn(EntityType.COW,new BlockPos(2,2,2));cow.hurt(p.damageSources().playerAttack(p),10000);
        check(Catalyst.progress(a)==1 && Catalyst.progress(b)==0,"melee excluded");h.succeed();
    }
    @GameTest(template="empty")
    public static void catalystEffectRequiresActiveContinuousFullSpin(GameTestHelper h){
        var p=player(h);var g=gun(p,true,false);give(p,"sweetbusiness_catalyst",1);act(p,Workshop.INSTALL_CATALYST,0);
        long spin=(long)(GunDataAccess.gunData(g).orElseThrow().getSpinUp().getTime()*1000);
        check(Catalyst.flinch(g,spin,1000,1050)==1,"inactive has no effect");g.set(ModDataComponents.CATALYST_KILLS.get(),Catalyst.goal(g));act(p,Workshop.ACTIVATE_CATALYST,0);
        check(Catalyst.flinch(g,spin,1000,1050)==WorkshopRules.server.flinchMultiplier(),"full spin bonus");
        check(Catalyst.flinch(g,spin-1,1000,1050)==1 && Catalyst.flinch(g,spin,1000,1351)==1,"spin and continuous fire gates");
        check(Catalyst.flinch(gun(p,false,false),spin,1000,1050)==1,"swap clears effective benefit");h.succeed();
    }
    @GameTest(template="empty")
    public static void invalidTransactionsDoNotConsume(GameTestHelper h){
        var p=player(h);var g=gun(p,false,false);Workshop.credit(p,5000);String id=ShotContext.weaponId(g);
        p.getInventory().setItem(8,g.copy());check(!act(p,Workshop.INSTALL_MOD,(int)3336648220L).equals("操作完成"),"duplicate instance");p.getInventory().setItem(8,ItemStack.EMPTY);
        p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),p.level().getGameTime()+100);
        check(!act(p,Workshop.INSTALL_MOD,(int)3336648220L).equals("操作完成"),"reload transaction locked");
        check(!Workshop.execute(p,"wrong",0,Workshop.INSTALL_MOD,(int)3336648220L).equals("操作完成"),"wrong weapon");
        check(Workshop.balance(p)==5000 && rev(g)==0,"all rejections side-effect free");h.succeed();
    }
    @GameTest(template="empty")
    public static void materialsAndRecipesAreAvailable(GameTestHelper h){
        for(var id:ModRegistry.WORKSHOP_ITEMS.keySet())check(h.getLevel().getRecipeManager().byKey(ResourceLocation.parse("destiny2mod:"+id)).isPresent(),"recipe loaded: "+id);
        var p=player(h);Workshop.credit(p,Integer.MAX_VALUE);Workshop.credit(p,1000);check(Workshop.balance(p)==Integer.MAX_VALUE,"wallet saturation");
        var tag=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=player(h);restored.load(tag);check(Workshop.balance(restored)==Integer.MAX_VALUE,"wallet persistence");h.succeed();
    }
    @GameTest(template="empty")
    public static void hostileKillFundsWorkshop(GameTestHelper h){
        var p=player(h);var target=h.spawn(EntityType.ZOMBIE,new BlockPos(2,2,2));target.setNoAi(true);target.hurt(p.damageSources().playerAttack(p),10000);
        WorkshopLoot.flush(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,h.getLevel().getServer()));
        var currency=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,target.getBoundingBox().inflate(3),e->p.getUUID().equals(e.owner()));
        check(!target.isAlive()&&Workshop.balance(p)==0&&currency.size()==1&&currency.getFirst().amount()==WorkshopRules.server.killGlimmer(),"hostile kill drops glimmer without wallet credit");
        var cow=h.spawn(EntityType.COW,new BlockPos(2,2,2));cow.hurt(p.damageSources().playerAttack(p),10000);
        WorkshopLoot.flush(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,h.getLevel().getServer()));
        check(Workshop.balance(p)==0&&h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,target.getBoundingBox().inflate(3),e->p.getUUID().equals(e.owner())).size()==1,"livestock not currency source");currency.forEach(e->e.discard());
        check(WorkshopLoot.adeptSource(EntityType.WITHER) && WorkshopLoot.adeptSource(EntityType.ENDER_DRAGON) && !WorkshopLoot.adeptSource(EntityType.ZOMBIE),"boss source gate");h.succeed();
    }
    @GameTest(template="empty")
    public static void drawResetsSpinForAnotherInstance(GameTestHelper h) {
        var p=player(h);gun(p,true,false);var next=gun(p,true,false);
        var spin=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get();
        var last=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get();
        p.setData(spin,10000L);p.setData(last,System.currentTimeMillis());
        new com.atlanticpho.destiny2mod.entity.shooter.LivingEntityDrawGun(p,
            new com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder()).draw(()->next);
        check(p.getData(spin)==0L && p.getData(last)==0L,"draw clears previous instance spin");h.succeed();
    }
    @GameTest(template="empty")
    public static void witherDeathAwardsAdeptAndAlloy(GameTestHelper h) {
        var p=player(h);var boss=h.spawn(EntityType.WITHER,new BlockPos(2,2,2));
        boss.setNoAi(true);boss.setInvulnerableTicks(0);boss.hurt(p.damageSources().playerAttack(p),10000);
        check(!boss.isAlive(),"wither died");
        WorkshopLoot.flush(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,h.getLevel().getServer()));
        var currency=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,boss.getBoundingBox().inflate(3),e->p.getUUID().equals(e.owner()));
        check(Workshop.balance(p)==0&&currency.size()==1&&currency.getFirst().amount()==WorkshopRules.server.bossGlimmer(),"boss currency drops before credit");
        var drops=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,boss.getBoundingBox().inflate(3));
        check(drops.stream().filter(e->e.getItem().is(Workshop.material("ascendant_alloy"))).mapToInt(e->e.getItem().getCount()).sum()==1,"boss alloy on ground");
        check(drops.stream().filter(e->WeaponMods.isAdept(e.getItem())).count()==1,"one adept engram on ground");currency.forEach(e->e.discard());drops.forEach(e->e.discard());h.succeed();
    }
    @GameTest(template="empty")
    public static void fullInventoryReplacesReusableMod(GameTestHelper h){
        var p=player(h);var stack=gun(p,false,false);
        for(int i=1;i<36;i++)p.getInventory().setItem(i,new ItemStack(net.minecraft.world.item.Items.STONE,64));
        check(act(p,Workshop.INSTALL_MOD,1588595445).equals("操作完成"),"initial install");
        check(act(p,Workshop.INSTALL_MOD,1334978104).equals("操作完成"),"replace with full inventory");
        check(WeaponMods.active(stack,1334978104L)&&stack.get(ModDataComponents.WEAPON_PERK_DATA.get()).mods().size()==1,"one reusable mod");
        h.succeed();
    }
}
