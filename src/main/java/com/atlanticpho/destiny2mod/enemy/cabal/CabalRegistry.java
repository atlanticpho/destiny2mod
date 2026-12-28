package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;
import java.util.*;

@EventBusSubscriber(modid=Destiny2Mod.MODID,bus=EventBusSubscriber.Bus.MOD)
public final class CabalRegistry {
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,Destiny2Mod.MODID);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,Destiny2Mod.MODID);
    public static final Map<String,DeferredHolder<EntityType<?>,EntityType<CabalEntity>>> ALL=new LinkedHashMap<>();
    public static final Map<String,Profile> PROFILES=new LinkedHashMap<>();

    // Collision, health, engagement range and cadence are encounter tuning in Minecraft units.
    public enum Kind {
        LEGIONARY(1.22,2.52,40,.26,18,22),
        PHALANX(1.34,2.68,52,.21,13,27),
        PSION(.66,1.9,22,.29,30,43),
        CENTURION(1.55,3.06,74,.25,21,32),
        GLADIATOR(1.35,2.22,68,.33,2.6,30),
        COLOSSUS(1.65,2.88,115,.18,25,5),
        INCENDIOR(1.25,2.64,62,.23,9,9),
        WAR_BEAST(.93,1.48,25,.37,1.8,18),
        SCORPIUS(1.44,1.68,40,0,30,5),
        BARRIER_COLOSSUS(1.65,3.25,165,.18,25,5),
        UNSTOPPABLE_INCENDIOR(1.42,2.85,145,.29,8,8),
        BRACUS_ZAHN(1.9,3.96,480,.23,38,42),
        GOLIATH(8.7,6.28,420,.12,44,66),
        DROP_POD(6.75,6.85,800,0,0,0),
        HARVESTER(22,10.8,800,0,48,0);
        public final float width,height;
        final double hp,speed,range;
        final int delay;
        Kind(double w,double h,double hp,double speed,double range,int delay){
            width=(float)w;height=(float)h;this.hp=hp;this.speed=speed;this.range=range;this.delay=delay;
        }
    }
    public record Profile(String key,Kind kind,int rank){
        EntityType<CabalEntity> build(){
            return EntityType.Builder.<CabalEntity>of((t,l)->new CabalEntity(t,l,this),MobCategory.MONSTER)
                    .sized(kind.width,kind.height).clientTrackingRange(kind.width>4?16:10).updateInterval(2).build(key);
        }
    }
    static {
        String[] ranks={"_base","_elite","_miniboss","_boss"};
        for(var kind:Kind.values()){
            boolean unique=kind==Kind.BRACUS_ZAHN||kind==Kind.GOLIATH||kind==Kind.HARVESTER||kind==Kind.DROP_POD;
            for(int rank=0;rank<(unique?1:ranks.length);rank++){
                String key="cabal_"+kind.name().toLowerCase(Locale.ROOT)+(unique?"":ranks[rank]);
                var p=new Profile(key,kind,rank);
                PROFILES.put(key,p);
                var type=TYPES.register(key,p::build);
                ALL.put(key,type);
                ITEMS.register(key+"_spawn_egg",()->new DeferredSpawnEggItem(type,0x882824,
                        switch(p.rank){case 0->0xCDC3B0;case 1->0xDA8840;case 2->0xE9BD4A;default->0x35231E;},new Item.Properties()));
            }
        }
    }
    public static void register(IEventBus bus){TYPES.register(bus);ITEMS.register(bus);}
    @SubscribeEvent public static void attributes(EntityAttributeCreationEvent event){
        PROFILES.forEach((k,p)->event.put(ALL.get(k).get(),CabalEntity.attributes(p).build()));
    }
    @SubscribeEvent public static void creative(BuildCreativeModeTabContentsEvent event){
        if(event.getTabKey()==CreativeModeTabs.SPAWN_EGGS||event.getTab()==ModRegistry.MOD_TAB.get())
            ITEMS.getEntries().forEach(i->event.accept(i.get()));
    }
}