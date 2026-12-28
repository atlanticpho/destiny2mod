package com.atlanticpho.destiny2mod.loot;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import java.util.UUID;

/** World presentation is a sealed reward; the backing stack keeps its exact roll and identity.
 * Ordinary mob drops stay in vanilla's capture/cancellation/hopper pipeline. */
public final class LootDrops {
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"destiny2mod");
    public static final DeferredHolder<EntityType<?>,EntityType<LootItemEntity>> ITEM=TYPES.register("loot_engram",
        ()->EntityType.Builder.<LootItemEntity>of(LootItemEntity::new,MobCategory.MISC).sized(.25f,.25f).clientTrackingRange(8).updateInterval(3).build("loot_engram"));
    public static final DeferredHolder<EntityType<?>,EntityType<GlimmerPickupEntity>> GLIMMER=TYPES.register("glimmer_pickup",
        ()->EntityType.Builder.<GlimmerPickupEntity>of(GlimmerPickupEntity::new,MobCategory.MISC).sized(.25f,.25f).clientTrackingRange(8).updateInterval(3).build("glimmer_pickup"));
    public static void register(IEventBus bus){TYPES.register(bus);}
    public static boolean equipment(ItemStack stack){
        return stack.getItem() instanceof LegendaryEngramItem || stack.getItem() instanceof GunItem || stack.getItem() instanceof DestinyEquipmentItem || stack.has(ModDataComponents.ARMOR_DATA.get());
    }
    private static final class Materials {static final java.util.Set<net.minecraft.world.item.Item> ITEMS=ModRegistry.WORKSHOP_ITEMS.values().stream().map(item->(net.minecraft.world.item.Item)item.get()).collect(java.util.stream.Collectors.toUnmodifiableSet());}
    public static boolean material(ItemStack stack){return Materials.ITEMS.contains(stack.getItem());}
    public static boolean represented(ItemEntity entity){return entity instanceof LootItemEntity || equipment(entity.getItem()) || material(entity.getItem());}
    public static boolean engram(ItemEntity entity){
        var item=entity.getItem().getItem();
        return equipment(entity.getItem()) || entity instanceof LootItemEntity && (item instanceof net.minecraft.world.item.Equipable
            || item instanceof net.minecraft.world.item.SwordItem || item instanceof net.minecraft.world.item.ProjectileWeaponItem || item instanceof net.minecraft.world.item.TridentItem);
    }
    public static void mob(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event,ItemStack stack,UUID owner){
        if(stack.isEmpty())return;
        var source=event.getEntity();var drop=new LootItemEntity(ITEM.get(),source.level());drop.setPos(source.position().add(0,.2,0));
        drop.setItem(stack.copy());drop.setTarget(owner);drop.setDefaultPickUpDelay();drop.setDeltaMovement(ejection((ServerLevel)source.level()));event.getDrops().add(drop);
    }
    /** Called inside a mob's normal captured-drop hook, so LivingDropsEvent cancellation still applies. */
    public static void captured(LivingEntity source,ItemStack stack){
        if(source.level().isClientSide()||stack.isEmpty())return;
        var drop=new LootItemEntity(ITEM.get(),source.level());drop.setPos(source.position().add(0,.2,0));drop.setItem(stack.copy());drop.setDefaultPickUpDelay();
        drop.setDeltaMovement(ejection((ServerLevel)source.level()));
        if(source.captureDrops()!=null)source.captureDrops().add(drop);else source.level().addFreshEntity(drop);
    }
    public static Vec3 ejection(ServerLevel level){
        double angle=level.random.nextDouble()*Math.PI*2,speed=.12+level.random.nextDouble()*.10;
        return new Vec3(Math.cos(angle)*speed,.25+level.random.nextDouble()*.10,Math.sin(angle)*speed);
    }
    /** Caller removes its saved entitlement only after this succeeds. */
    public static boolean item(ServerLevel level,Vec3 origin,ItemStack stack,UUID owner){
        if(stack.isEmpty())return true;
        var drop=new LootItemEntity(ITEM.get(),level);drop.setPos(origin);drop.setItem(stack.copy());
        drop.setTarget(owner);drop.setPickUpDelay(20);drop.setDeltaMovement(ejection(level));
        return level.addFreshEntity(drop);
    }
    public static boolean glimmer(ServerLevel level,Vec3 origin,int amount,UUID owner){
        if(amount<=0)return true;
        var drop=new GlimmerPickupEntity(GLIMMER.get(),level);drop.configure(amount,owner);drop.setPos(origin);drop.setDeltaMovement(ejection(level));
        return level.addFreshEntity(drop);
    }
    private LootDrops(){}
}
