package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class ActiumEffect {
 private static final String BUFF="d2_actium_buff";
 public static final TagKey<Item> WEAPONS=TagKey.create(Registries.ITEM,ResourceLocation.parse("destiny2mod:actium_weapons"));
 public static boolean equipped(LivingEntity p){
        var stack=ArmorEquipment.get(p,ArmorSlot.CHEST);
        if(!stack.is(ModRegistry.GUARDIAN_ARMOR.get("actium_war_rig/chest").get())||!ArmorEquipment.matches(p,ArmorSlot.CHEST,stack))return false;
        var head=ArmorEquipment.get(p,ArmorSlot.HEAD);
        return !ArmorEquipment.exotic(head)||!ArmorEquipment.matches(p,ArmorSlot.HEAD,head);
    }
 public static boolean weapon(ItemStack s){return s.getItem() instanceof GunItem&&s.is(WEAPONS);}
 private static boolean active(ServerPlayer p){return p.getPersistentData().getLong(BUFF)>p.level().getGameTime();}
    public static boolean buff(ServerPlayer p){return active(p)&&equipped(p);}
    public static float accuracy(ServerPlayer p,ItemStack s){return weapon(s)&&equipped(p)?(active(p)?.8f:1f)*(p.onGround()?1f:.85f):1f;}
    static void restore(ServerPlayer p){if(active(p)&&equipped(p))sync(p);}
 @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var data=p.getPersistentData();
        boolean refill=p.tickCount%30==0;
        if(!refill&&!data.contains(BUFF))return;
        if(data.contains(BUFF)&&!active(p)){data.remove(BUFF);if(!refill)return;}
        if(!p.isAlive()||!equipped(p)){if(data.contains(BUFF)){data.remove(BUFF);sync(p);}return;}
  if(!refill||p.isSpectator()||p.containerMenu!=p.inventoryMenu||p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>p.level().getGameTime())return;
  var s=p.getMainHandItem();if(!weapon(s))return;
  int current=((GunItem)s.getItem()).getCurrentAmmoCount(s),take=ArmorStatRules.refill(current,GunDataAccess.magazineSize(s),AmmoEconomy.count(s));if(take<=0)return;
  AmmoEconomy.consume(s,take);
  s.set(ModDataComponents.GUN_AMMO.get(),current+take);p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
 }
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void kill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){
  if(e.getSource() instanceof ShotContext.GunDamageSource g&&e.getSource().getEntity() instanceof ServerPlayer p&&equipped(p)&&weapon(g.shot().weaponSnapshot())&&e.getEntity()!=p&&!p.isAlliedTo(e.getEntity())&&(!(e.getEntity() instanceof net.minecraft.world.entity.player.Player other)||p.canHarmPlayer(other))){
   var original=g.shot().findWeapon(p);reward(p,original);g.shot().persistWeapon(p,original);
  }
 }
 private static void sync(ServerPlayer p){com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.ArmorBuffPacket((int)Math.clamp(p.getPersistentData().getLong(BUFF)-p.level().getGameTime(),0,120)),p);}
 private static void reward(ServerPlayer p,ItemStack s){p.getPersistentData().putLong(BUFF,p.level().getGameTime()+120);sync(p);
  if(!s.isEmpty())AmmoEconomy.addReserve(s,Math.max(1,(int)Math.ceil(GunDataAccess.magazineSize(s)*.02)));
  p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
 }
}
