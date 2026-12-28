package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_ntte") @PrefixGameTestTemplate(false)
public final class SourceAlliedHealingTests {
    private static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    private static ServerPlayer player(GameTestHelper h){return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Heal"+UUID.randomUUID().toString().substring(0,8)));}
    private static void ally(ServerPlayer a,ServerPlayer b){var scoreboard=a.getScoreboard();var team=scoreboard.addPlayerTeam("heal_"+UUID.randomUUID().toString().substring(0,8));team.setAllowFriendlyFire(false);scoreboard.addPlayerToTeam(a.getScoreboardName(),team);scoreboard.addPlayerToTeam(b.getScoreboardName(),team);}
    private static ItemStack sword(ServerPlayer p,String id){
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1270948323_gun"));check(item instanceof SourceSwordItem,"installed source sword");
        var gun=new ItemStack(item);((SourceSwordItem)item).initializeStoredComponents(gun);gun.set(ModDataComponents.GUN_RESERVE.get(),20);
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,List.of(ResourceLocation.parse(id)),0,List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of()));
        ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;p.setHealth(1);return gun;
    }
    private static void reset(ItemStack gun){gun.remove(ModDataComponents.PERK_ACTIVE.get());}
    @GameTest(template="empty") public static void allyHealRequiresActualGuardAndRejectsUnownedSelfEnemy(GameTestHelper h){
        try(var d=new Definition(4274614370L)){
            var p=player(h);var friend=player(h);ally(p,friend);var gun=sword(p,d.id());
            SourceHealing.heal(friend,p,1);check(SourceExpandedPerks.lunge(gun)==1,"ally healing without accepted guard cannot activate");
            SourceSwordCombat.guard(p,true);check(SourceSwordCombat.guarding(p),"source sword accepts real guard context");
            SourceHealing.heal(p,p,1);p.heal(1);SourceHealing.heal(null,p,1);SourceHealing.heal(EntityType.ZOMBIE.create(h.getLevel()),p,1);
            check(SourceExpandedPerks.lunge(gun)==1,"self, generic, unknown and hostile healing cannot impersonate an ally");
            SourceHealing.heal(friend,p,1);check(SourceExpandedPerks.lunge(gun)==1.8f,"actual allied healing while guarding grants the existing eighty-percent lunge");
            check(SharedPerkEffects.state(gun).getLong("batch_x_valiant_until")==p.level().getGameTime()+20,"ordinary existing one-second window");
            reset(gun);p.heal(1);check(SourceExpandedPerks.lunge(gun)==1,"later unattributed healing cannot reuse a finished owner scope");
            SourceSwordCombat.guard(p,false);h.succeed();
        }
    }
    @GameTest(template="empty") public static void canceledHealAndStowedSwordCannotActivate(GameTestHelper h){
        try(var d=new Definition(4274614370L)){
            var p=player(h);var friend=player(h);ally(p,friend);var gun=sword(p,d.id());SourceSwordCombat.guard(p,true);
            java.util.function.Consumer<LivingHealEvent> cancel=e->{if(e.getEntity()==p)e.setCanceled(true);};
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);
            try{SourceHealing.heal(friend,p,1);}finally{NeoForge.EVENT_BUS.unregister(cancel);}
            check(SourceExpandedPerks.lunge(gun)==1&&p.getHealth()==1,"canceled healing awards neither health nor lunge");
            p.getInventory().selected=1;SourceHealing.heal(friend,p,1);check(SourceExpandedPerks.lunge(gun)==1,"stowed weapon cannot borrow previous accepted guard");h.succeed();
        }
    }
    @GameTest(template="empty") public static void delayedCureRetainsHealerAndEnhancedWindow(GameTestHelper h){
        try(var d=new Definition(4274613598L)){
            var p=player(h);var friend=player(h);ally(p,friend);var gun=sword(p,d.id());SourceSwordCombat.guard(p,true);
            var bridge=new SourcePerkBridge();bridge.cure(friend,p,1);SourcePerkBridge.tickPlayer(p);
            check(p.getHealth()>1&&SourceExpandedPerks.lunge(gun)==1.8f,"scheduled shared Cure heals and retains its actual allied source");
            check(SharedPerkEffects.state(gun).getLong("batch_x_valiant_until")==p.level().getGameTime()+30,"enhanced existing one-and-a-half-second window");
            reset(gun);SourcePerkBridge.clear(p);SourceSwordCombat.guard(p,false);bridge.cure(friend,p,1);SourcePerkBridge.tickPlayer(p);
            check(SourceExpandedPerks.lunge(gun)==1,"scheduled Cure with released guard cannot activate");
            SourcePerkBridge.clear(p);h.succeed();
        }
    }
    private static final class Definition implements AutoCloseable{
        final String name="healing_test_"+UUID.randomUUID().toString().replace("-","");final Map<String,WeaponPerk> registry;
        @SuppressWarnings("unchecked") Definition(long hash){try{var f=WeaponPerkRegistry.class.getDeclaredField("PERKS");f.setAccessible(true);registry=(Map<String,WeaponPerk>)f.get(null);registry.put(name,new WeaponPerk(name,name,WeaponPerkSlot.PERK3,"SOURCE_METADATA",Map.of(),"test",hash));}catch(ReflectiveOperationException e){throw new AssertionError(e);}}
        String id(){return "destiny2mod:"+name;}public void close(){registry.remove(name);}
    }
}
