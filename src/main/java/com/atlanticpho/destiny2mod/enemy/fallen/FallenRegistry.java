package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;
import java.util.*;
import java.util.function.Supplier;

@EventBusSubscriber(modid=Destiny2Mod.MODID,bus=EventBusSubscriber.Bus.MOD)
public final class FallenRegistry {
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,Destiny2Mod.MODID);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,Destiny2Mod.MODID);
    public static final Map<String,DeferredHolder<EntityType<?>,EntityType<FallenInfantryEntity>>> SPECIES=new LinkedHashMap<>();
    public static final Map<ShankEntity.Kind,DeferredHolder<EntityType<?>,EntityType<ShankEntity>>> SHANKS=new EnumMap<>(ShankEntity.Kind.class);
    public static final Map<String,Supplier<? extends Item>> EGGS=new LinkedHashMap<>();
    public static final DeferredHolder<EntityType<?>,EntityType<FallenPortalEntity>> PORTAL=TYPES.register("fallen_portal",()->EntityType.Builder.<FallenPortalEntity>of(FallenPortalEntity::new,MobCategory.MISC).sized(3,3).clientTrackingRange(12).updateInterval(1).build("fallen_portal"));
    public static final Map<FallenUnitEntity.Kind,DeferredHolder<EntityType<?>,EntityType<FallenUnitEntity>>> UNITS=new EnumMap<>(FallenUnitEntity.Kind.class);
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity>> SCORN=
        TYPES.register("fallen_scorn_walker",com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity::createType);
    static {
        for(var kind:FallenUnitEntity.Kind.values()){
            var type=TYPES.register("fallen_"+kind.key(),kind::type);
            UNITS.put(kind,type);
            String egg="fallen_"+kind.key()+"_spawn_egg";
            EGGS.put(egg,ITEMS.register(egg,()->new DeferredSpawnEggItem(type,0x675348,0x73cfda,new Item.Properties())));
        }
        EGGS.put("fallen_scorn_walker_spawn_egg",ITEMS.register("fallen_scorn_walker_spawn_egg",()->new DeferredSpawnEggItem(SCORN,0x584435,0xd9bc45,new Item.Properties())));
        for(var v:FallenVariant.ALL.values()) {
            SPECIES.computeIfAbsent(v.species(),s->TYPES.register("fallen_"+s,()->FallenInfantryEntity.createType(s)));
            String name="fallen_"+v.id()+"_spawn_egg";
            EGGS.put(name,ITEMS.register(name,()->{
                var data=new CompoundTag();data.putString("id","destiny2mod:fallen_"+v.species());data.putString("Variant",v.id());
                int color=switch(v.species()){case "captain"->0x77523c;case "dreg"->0x806441;case "marauder"->0x536875;case "vandal"->0x775950;default->0x777f73;};
                return new DeferredSpawnEggItem(type(v.species()),color,v.melee()?0xc5c8ca:v.heavy()?0x995ad1:0x64bcd7,new Item.Properties().component(DataComponents.ENTITY_DATA,CustomData.of(data)));
            }));
        }
        for(var kind:ShankEntity.Kind.values()){
            var type=TYPES.register(kind.id(),()->ShankEntity.createType(kind));
            SHANKS.put(kind,type);
            String egg=kind.id()+"_spawn_egg";
            EGGS.put(egg,ITEMS.register(egg,()->new DeferredSpawnEggItem(type,0x544666,
                    kind==ShankEntity.Kind.EXPLODER?0xdc482c:0x9a8669,new Item.Properties())));
        }
        EGGS.put("fallen_walker_spawn_egg",ITEMS.register("fallen_walker_spawn_egg",()->new DeferredSpawnEggItem(EnemyEntities.FALLEN_WALKER,0x645546,0x53b7f0,new Item.Properties())));
        EGGS.put("fallen_skiff_spawn_egg",ITEMS.register("fallen_skiff_spawn_egg",()->new DeliveryEgg(FallenDeployment.Mode.SHIP)));
        EGGS.put("fallen_portal_spawn_egg",ITEMS.register("fallen_portal_spawn_egg",()->new DeliveryEgg(FallenDeployment.Mode.GROUND)));
    }
    public static DeferredHolder<EntityType<?>,EntityType<FallenInfantryEntity>> type(String species){return Objects.requireNonNull(SPECIES.get(species),species);}
    public static void register(IEventBus bus){TYPES.register(bus);ITEMS.register(bus);}
    @SubscribeEvent public static void attributes(EntityAttributeCreationEvent event){
        event.put(SCORN.get(),com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity.createAttributes().build());
        UNITS.forEach((kind,type)->event.put(type.get(),kind.attributes().build()));
        SPECIES.values().forEach(t->event.put(t.get(),FallenInfantryEntity.attributes().build()));
        SHANKS.forEach((kind,type)->event.put(type.get(),ShankEntity.attributes(kind).build()));
    }
    @SubscribeEvent public static void creative(BuildCreativeModeTabContentsEvent event){if(event.getTabKey()==CreativeModeTabs.SPAWN_EGGS||event.getTab()==ModRegistry.MOD_TAB.get())EGGS.values().forEach(i->event.accept(i.get()));}
    private static final class DeliveryEgg extends Item {
        private final FallenDeployment.Mode mode;
        DeliveryEgg(FallenDeployment.Mode mode){super(new Item.Properties());this.mode=mode;}
        @Override public InteractionResult useOn(UseOnContext ctx){
            if(!(ctx.getLevel() instanceof ServerLevel level))return InteractionResult.SUCCESS;
            Vec3 p=Vec3.atBottomCenterOf(ctx.getClickedPos().relative(ctx.getClickedFace()));float yaw=ctx.getPlayer()==null?0:ctx.getPlayer().getYRot();
            int result=FallenDeployment.deploy(level,FallenVariant.defaultFor("dreg"),p,yaw,3,mode);
            if(result==0)return InteractionResult.FAIL;
            if(ctx.getPlayer()==null||!ctx.getPlayer().getAbilities().instabuild)ctx.getItemInHand().shrink(1);return InteractionResult.CONSUME;
        }
    }
    private FallenRegistry(){}
}
