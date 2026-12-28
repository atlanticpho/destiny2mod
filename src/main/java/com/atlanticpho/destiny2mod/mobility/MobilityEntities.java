package com.atlanticpho.destiny2mod.mobility;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
public final class MobilityEntities {
 private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"destiny2mod");
 public static final DeferredHolder<EntityType<?>,EntityType<SparrowEntity>> SPARROW=TYPES.register("sparrow",()->EntityType.Builder.<SparrowEntity>of(SparrowEntity::new,MobCategory.MISC).sized(1.1f,.85f).clientTrackingRange(12).updateInterval(1).noSave().build("sparrow"));
 public static final DeferredHolder<EntityType<?>,EntityType<PikeEntity>> PIKE=pike("pike",false);
 public static final DeferredHolder<EntityType<?>,EntityType<PikeEntity>> HEAVY_PIKE=pike("heavy_pike",true);
 private static DeferredHolder<EntityType<?>,EntityType<PikeEntity>> pike(String id,boolean heavy){
  return TYPES.register(id,()->EntityType.Builder.<PikeEntity>of((type,level)->new PikeEntity(type,level,heavy),MobCategory.MISC)
      .sized(heavy?2.55f:1.25f,1.5f).clientTrackingRange(12).updateInterval(1).build(id));
 }
 public static void register(IEventBus bus){TYPES.register(bus);}
}
