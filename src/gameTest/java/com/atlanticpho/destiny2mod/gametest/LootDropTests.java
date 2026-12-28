package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.loot.*;
import com.atlanticpho.destiny2mod.workshop.*;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class LootDropTests {
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    private static FakePlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"LootTest"));p.setGameMode(GameType.SURVIVAL);
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,5,1))));p.getInventory().clearContent();return p;
    }
    @GameTest(template="empty") public static void exactGunRollSurvivesSaveAndFullCreativeBag(GameTestHelper h){
        var p=player(h);p.setGameMode(GameType.CREATIVE);
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        var original=WorkshopLoot.adeptGun(123,ResourceLocation.parse("destiny2mod:loot_test"));
        // Guns now enter reserve/vault first; a full MC bag alone must not prevent collection.
        int group=ArmoryService.group(original);var storage=new CompoundTag();
        for(int i=0;i<SyncConfig.RESERVE_CAPACITY.get();i++)storage.put("r"+(group*27+i),original.save(p.registryAccess()));
        for(int i=0;i<SyncConfig.VAULT_CAPACITY.get();i++)storage.put("v"+i,original.save(p.registryAccess()));
        p.setData(ModAttachmentTypes.ARMORY.get(),storage);
        var source=new LootItemEntity(LootDrops.ITEM.get(),h.getLevel());source.setItem(original.copy());source.setTarget(p.getUUID());source.setNoPickUpDelay();
        var restored=new LootItemEntity(LootDrops.ITEM.get(),h.getLevel());restored.load(source.saveWithoutId(new CompoundTag()));
        restored.playerTouch(p);check(!restored.isRemoved()&&ItemStack.matches(original,restored.getItem()),"full reserve/vault preserves all components and count");
        var other=player(h);restored.playerTouch(other);check(!restored.isRemoved()&&other.getInventory().isEmpty()&&other.getData(ModAttachmentTypes.ARMORY.get()).isEmpty(),"owner survives serialization");
        String free="r"+(group*27);storage=p.getData(ModAttachmentTypes.ARMORY.get()).copy();storage.remove(free);p.setData(ModAttachmentTypes.ARMORY.get(),storage);restored.playerTouch(p);
        check(restored.isRemoved()&&ItemStack.matches(original,ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),free)),"exact gun UUID/light/perks delivered to reserve without reroll");h.succeed();
    }
    @GameTest(template="empty") public static void partialMaterialPickupKeepsRemainder(GameTestHelper h){
        var p=player(h);for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        p.getInventory().setItem(0,new ItemStack(Items.COPPER_INGOT,63));
        var e=new LootItemEntity(LootDrops.ITEM.get(),h.getLevel());e.setItem(new ItemStack(Items.COPPER_INGOT,5));e.setNoPickUpDelay();e.playerTouch(p);
        check(p.getInventory().getItem(0).getCount()==64&&e.getItem().getCount()==4&&!e.isRemoved(),"partial insertion retains four on ground");
        e.playerTouch(p);check(e.getItem().getCount()==4,"repeat full pickup cannot consume remainder");h.succeed();
    }
    @GameTest(template="empty") public static void ordinaryMonsterGunUsesSamePickupPath(GameTestHelper h){
        var p=player(h);var gun=WorkshopLoot.adeptGun(99,ResourceLocation.parse("minecraft:zombie"));
        var e=new ItemEntity(h.getLevel(),0,0,0,gun.copy());e.setNoPickUpDelay();check(LootDrops.represented(e),"ordinary ItemEntity from mob loot uses engram");e.playerTouch(p);
        check(e.isRemoved()&&ItemStack.matches(gun,ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),"r"+(ArmoryService.group(gun)*27))),"original world drop becomes exact carried weapon in reserve");
        check(!LootDrops.represented(new ItemEntity(h.getLevel(),0,0,0,new ItemStack(Items.DIAMOND_SWORD))),"unrelated vanilla gear untouched");h.succeed();
    }
    @GameTest(template="empty") public static void glimmerRequiresTouchOwnerDelayAndSurvivesReload(GameTestHelper h){
        var p=player(h);var e=new GlimmerPickupEntity(LootDrops.GLIMMER.get(),h.getLevel());e.configure(150,p.getUUID());e.setPos(p.position());e.setNoGravity(true);
        for(var pos:BlockPos.betweenClosed(p.blockPosition().offset(-1,0,-1),p.blockPosition().offset(1,3,1)))h.getLevel().setBlock(pos,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),2);
        check(!e.tryPickup(p)&&Workshop.balance(p)==0,"ejection cannot immediately credit");
        for(int i=0;i<20;i++)e.tick();
        var restored=new GlimmerPickupEntity(LootDrops.GLIMMER.get(),h.getLevel());restored.load(e.saveWithoutId(new CompoundTag()));e.discard();
        check(!restored.tryPickup(player(h)),"other player cannot steal owned currency");
        p.setPos(p.position().add(5,0,0));check(!restored.tryPickup(p),"distance required");p.setPos(restored.position());
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        boolean picked=restored.tryPickup(p);
        check(picked&&Workshop.balance(p)==150&&restored.isRemoved(),"full bag allows wallet pickup: picked="+picked+" balance="+Workshop.balance(p)+" removed="+restored.isRemoved()+" data="+restored.saveWithoutId(new CompoundTag())+" eye="+p.getEyePosition()+" alive="+p.isAlive()+" bounds="+p.getBoundingBox());
        check(!restored.tryPickup(p)&&Workshop.balance(p)==150,"currency pickup exactly once");h.succeed();
    }
    @GameTest(template="empty") public static void lateDropCancellationSuppressesCurrency(GameTestHelper h){
        var p=player(h);var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position());
        var event=new LivingDropsEvent(mob,p.damageSources().playerAttack(p),new ArrayList<>(),true);
        WorkshopLoot.onKill(event);event.setCanceled(true);WorkshopLoot.flush(new ServerTickEvent.Post(()->true,h.getLevel().getServer()));
        check(h.getLevel().getEntitiesOfClass(GlimmerPickupEntity.class,p.getBoundingBox().inflate(2),e->p.getUUID().equals(e.owner())).isEmpty()&&Workshop.balance(p)==0,"late cancellation creates no currency");
        event=new LivingDropsEvent(mob,p.damageSources().playerAttack(p),new ArrayList<>(),true);WorkshopLoot.onKill(event);WorkshopLoot.flush(new ServerTickEvent.Post(()->true,h.getLevel().getServer()));
        var drops=h.getLevel().getEntitiesOfClass(GlimmerPickupEntity.class,p.getBoundingBox().inflate(2),e->p.getUUID().equals(e.owner()));
        check(drops.size()==1&&drops.getFirst().amount()==WorkshopRules.server.killGlimmer()&&Workshop.balance(p)==0,"accepted kill drops currency without direct credit");drops.forEach(e->e.discard());h.succeed();
    }
}
