package com.atlanticpho.destiny2mod.sanctuary.quest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.range.RangeService;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Counts real completed server events; no client progress input or training-target farming. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class QuestEvents {
    private static final List<LivingDeathEvent> deaths=new ArrayList<>();
    private static final List<LivingShieldBlockEvent> blocks=new ArrayList<>();
    private static final List<BlockEvent> changes=new ArrayList<>();
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent event){
        if(event.getSource().getEntity() instanceof ServerPlayer&&!event.isCanceled())deaths.add(event);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void shield(LivingShieldBlockEvent event){
        if(event.getEntity() instanceof ServerPlayer&&!event.isCanceled())blocks.add(event);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void broken(BlockEvent.BreakEvent event){
        if(event.getPlayer() instanceof ServerPlayer&&!event.isCanceled())changes.add(event);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void placed(BlockEvent.EntityPlaceEvent event){
        if(event.getEntity() instanceof ServerPlayer&&!event.isCanceled())changes.add(event);
    }
    @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent event){
        if(event.getEntity() instanceof ServerPlayer p&&!event.getCrafting().isEmpty())
            QuestService.record(p,"craft",event.getCrafting().getCount(),Set.of(BuiltInRegistries.ITEM.getKey(event.getCrafting().getItem()).toString()),"",0,p.getBlockY());
    }
    @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent event){
        if(event.getEntity() instanceof ServerPlayer p&&!event.getSmelting().isEmpty())
            QuestService.record(p,"smelt",event.getSmelting().getCount(),Set.of(BuiltInRegistries.ITEM.getKey(event.getSmelting().getItem()).toString()),"",0,p.getBlockY());
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post tick){
        for(var event:List.copyOf(deaths)){
            if(event.getEntity().getServer()!=tick.getServer())continue;deaths.remove(event);
            var victim=event.getEntity();if(event.isCanceled()||!victim.isDeadOrDying()||RangeService.training(victim))continue;
            if(!(victim instanceof Enemy)&&victim.getType()!=EntityType.WITHER&&victim.getType()!=EntityType.ENDER_DRAGON)continue;
            var p=(ServerPlayer)event.getSource().getEntity();if(p==null||p.isRemoved())continue;
            var tags=new LinkedHashSet<String>();tags.add("hostile");tags.add(BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString());
            var source=event.getSource();ItemStack weapon=p.getMainHandItem();String family="";
            if(source instanceof ShotContext.GunDamageSource gun){weapon=gun.shot().weaponSnapshot();var type=weapon.get(ModDataComponents.WEAPON_TYPE.get());
                if(type!=null)family=type.getSerializedName();else if(weapon.getItem() instanceof com.atlanticpho.destiny2mod.item.GunItem item)
                    family=com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(item.getGunId(weapon)).map(index->index.getType()).orElse("");
                tags.add("element:"+gun.element().id);if(family.equals("sword"))tags.add("melee");}
            else if(source.getDirectEntity() instanceof AbstractArrow)family="bow";
            else if(source.getDirectEntity()==p&&(weapon.getItem() instanceof SwordItem||weapon.getItem() instanceof AxeItem)){family="melee";tags.add("melee");}
            var skillElement=com.atlanticpho.destiny2mod.combat.SkillElementCombat.sourceElement(source);
            if(skillElement!=null)tags.add("element:"+skillElement.name().toLowerCase(java.util.Locale.ROOT));
            if(!family.isBlank())tags.add("family:"+family);
            if(source instanceof ShotContext.GunDamageSource?!family.equals("sword"):source.getDirectEntity() instanceof AbstractArrow)tags.add("ranged");
            String key=BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString();
            QuestService.noteWeaponKill(p,family,victim);
            QuestService.record(p,"kill",1,tags,key,p.distanceTo(victim),victim.getBlockY());
        }
        for(var event:List.copyOf(blocks)){
            if(event.getEntity().getServer()!=tick.getServer())continue;blocks.remove(event);
            if(event.isCanceled()||!event.getBlocked()||event.getBlockedDamage()<=0||RangeService.training(event.getDamageSource().getEntity()))continue;
            if(!(event.getDamageSource().getEntity() instanceof Enemy))continue;
            var p=(ServerPlayer)event.getEntity();QuestService.record(p,"shield",1,Set.of("hostile"),"",0,p.getBlockY());
        }
        for(var change:List.copyOf(changes)){
            if(!(change.getLevel() instanceof net.minecraft.server.level.ServerLevel level)||level.getServer()!=tick.getServer())continue;
            changes.remove(change);
            if(change instanceof BlockEvent.EntityPlaceEvent event){
                if(event.isCanceled())continue;
                var p=(ServerPlayer)event.getEntity();var state=event.getPlacedBlock();var d=QuestSavedData.get(p.serverLevel());
                if(ore(state)){d.placedOres.computeIfAbsent(level.dimension().location().toString(),ignored->new HashSet<>()).add(event.getPos().asLong());d.setDirty();}
                var tags=new HashSet<String>();tags.add(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
                if(state.getBlock() instanceof CropBlock)tags.add("crop");
                if(state.getLightEmission()>0)tags.add("light");
                QuestService.record(p,"place",1,tags,level.dimension().location()+":"+event.getPos().asLong(),0,event.getPos().getY());
            }else if(change instanceof BlockEvent.BreakEvent event){
                if(event.isCanceled())continue;
                var p=(ServerPlayer)event.getPlayer();var state=event.getState();var d=QuestSavedData.get(p.serverLevel());
                var placed=d.placedOres.get(level.dimension().location().toString());boolean playerPlaced=placed!=null&&placed.remove(event.getPos().asLong());
                if(playerPlaced)d.setDirty();
                if(ore(state)&&!playerPlaced){
                    var tags=Set.of(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(),"ore");
                    QuestService.record(p,"mine",1,tags,level.dimension().location()+":"+event.getPos().asLong(),0,event.getPos().getY());
                }
                if(state.getBlock() instanceof CropBlock crop&&crop.isMaxAge(state))
                    QuestService.record(p,"harvest",1,Set.of("crop"),level.dimension().location()+":"+event.getPos().asLong(),0,event.getPos().getY());
            }
        }
        if(tick.getServer().overworld().getGameTime()%20==0)for(var player:tick.getServer().getPlayerList().getPlayers()){
            var d=QuestSavedData.get(player.serverLevel());QuestService.calendar(player,d);
        }
    }
    private static boolean ore(net.minecraft.world.level.block.state.BlockState state){
        return state.is(BlockTags.COAL_ORES)||state.is(BlockTags.IRON_ORES)||state.is(BlockTags.COPPER_ORES)||state.is(BlockTags.GOLD_ORES)
            ||state.is(BlockTags.REDSTONE_ORES)||state.is(BlockTags.LAPIS_ORES)||state.is(BlockTags.DIAMOND_ORES)||state.is(BlockTags.EMERALD_ORES);
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){deaths.clear();blocks.clear();changes.clear();QuestCatalog.clear();}
    private QuestEvents(){}
}

