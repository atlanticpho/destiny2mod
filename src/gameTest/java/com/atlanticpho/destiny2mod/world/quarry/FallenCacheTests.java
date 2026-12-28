package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class FallenCacheTests {
    @GameTest(template="empty")
    public static void contents(GameTestHelper h){
        var l=h.getLevel();
        var player=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"CacheProbe"));
        var params=new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN,player.position())
                .create(LootContextParamSets.CHEST);
        for(boolean cabal:new boolean[]{false,true})for(var size:List.of("small","medium","large")){
            String name=cabal?"cabal_"+switch(size){case "small" -> "field";case "medium" -> "station";default -> "outpost";}:"patrol_fallen_"+size;
            int drives=0;
            var key=ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.parse("destiny2mod:chests/"+name));
            var table=l.getServer().reloadableRegistries().getLootTable(key);
            boolean small=size.equals("small"),large=size.equals("large");
            for(int seed=1;seed<=64;seed++){
                var items=table.getRandomItems(params,(long)seed);
                if(cabal&&items.removeIf(s->net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("destiny2mod:cabal_door_drive")))drives++;
                h.assertTrue(items.size()==(small?2:large?7:5),"loot count "+size+" "+items);
                h.assertTrue(items.stream().anyMatch(s->s.has(net.minecraft.core.component.DataComponents.FOOD))!=large,"food "+size);
                if(small){
                    h.assertTrue(items.stream().anyMatch(s->s.getItem() instanceof BlockItem),"ore");
                    continue;
                }
                h.assertTrue(items.stream().anyMatch(s->s.is(ModRegistry.LEGENDARY_LOOT_ENGRAM.get())),"purple engram");
                h.assertTrue(items.stream().anyMatch(s->s.isEnchanted()&&s.getItem() instanceof ArmorItem armor&&
                    (armor.getMaterial()==ArmorMaterials.IRON||armor.getMaterial()==(large?ArmorMaterials.DIAMOND:ArmorMaterials.GOLD))),"armor "+items);
                if(large){
                    h.assertTrue(items.stream().anyMatch(s->s.is(Items.EXPERIENCE_BOTTLE))&&items.stream().anyMatch(s->s.is(Items.ENCHANTED_BOOK)),"book & xp");
                }
            }
            if(cabal)h.assertTrue(drives>0&&drives<64,"drive roll "+name);
            System.out.println("[Cache] "+size+" 64 loot seeds passed, table="+name+" drives="+drives);
        }
        for(int i=0;i<16;i++){
            var stack=new ItemStack(ModRegistry.LEGENDARY_LOOT_ENGRAM.get());
            player.setItemInHand(InteractionHand.MAIN_HAND,stack);
            var loot=stack.use(l,player,InteractionHand.MAIN_HAND).getObject();
            h.assertTrue(loot.getItem()!=stack.getItem()&&loot.get(ModDataComponents.RARITY.get())==Rarity.LEGENDARY,"decoded "+loot);
        }
        h.succeed();
    }
}
