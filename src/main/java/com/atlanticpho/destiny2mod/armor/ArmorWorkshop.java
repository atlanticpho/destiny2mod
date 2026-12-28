package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import java.util.*;
public final class ArmorWorkshop {
 public static ItemStack stack(ServerPlayer p,int slot){return slot==-1?p.getMainHandItem():slot>=0&&slot<5?ArmorEquipment.get(p,ArmorSlot.values()[slot]):ItemStack.EMPTY;}
 public static boolean eligible(ServerPlayer p,ItemStack s){return p.isAlive()&&!p.isSpectator()&&p.containerMenu==p.inventoryMenu&&s.getCount()==1&&s.getItem() instanceof D2ArmorPiece piece&&ArmorEquipment.validIdentity(piece.armorSlot(),s);}
 public static String identity(ItemStack s){return s.getOrDefault(ModDataComponents.ARMOR_INSTANCE.get(),"");}
 public static String execute(ServerPlayer p,int slot,String id,int rev,int op,int arg,int donor){
  var s=stack(p,slot);if(!eligible(p,s))return "请选取已装备或主手中的有效护甲";
  if(op==ArmorGrowth.QUERY){if(identity(s).isEmpty()){s.set(ModDataComponents.ARMOR_INSTANCE.get(),UUID.randomUUID().toString());p.inventoryMenu.broadcastChanges();}return "";}
  int current=s.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0);
  if(id.isEmpty()||!id.equals(identity(s))||rev!=current||current<0||current==Integer.MAX_VALUE)return "装备或配置已改变，请重新选择";
  // Reject cloned instance IDs, including curio slots. Identity-based set avoids counting mainhand twice.
  Set<ItemStack> owned=Collections.newSetFromMap(new IdentityHashMap<>());
  for(int i=0;i<p.getInventory().getContainerSize();i++)owned.add(p.getInventory().getItem(i));
  for(var sl:ArmorSlot.values())owned.add(ArmorEquipment.get(p,sl));
  if(owned.stream().filter(x->identity(x).equals(id)).count()!=1)return "检测到重复护甲标识，请重新获取装备";
  var q=ArmorGrowth.quote(s.get(ModDataComponents.ARMOR_DATA.get()),op,arg,donor,((D2ArmorPiece)s.getItem()).armorSlot());if(!q.allowed())return q.notice();
  if(op==ArmorGrowth.UPGRADE&&!Workshop.nearStation(p))return "升级需要站在锻造台 4 格内";
  var costs=Map.of(Workshop.material("enhancement_core"),q.cores(),Workshop.material("enhancement_prism"),q.prisms(),Workshop.material("ascendant_alloy"),q.alloys());
  if(Workshop.balance(p)<q.glimmer()||costs.entrySet().stream().anyMatch(e->Workshop.count(p,e.getKey())<e.getValue()))return "微光或材料不足，未扣费";
  PlayerWallet.setGlimmer(p,Workshop.balance(p)-q.glimmer());
  costs.forEach((item,amount)->{int left=amount;for(int i=0;i<p.getInventory().getContainerSize()&&left>0;i++){var material=p.getInventory().getItem(i);if(material.is(item)){int take=Math.min(left,material.getCount());material.shrink(take);left-=take;}}});
  ArmorItems.write(s,q.next());s.set(ModDataComponents.WORKSHOP_REVISION.get(),current+1);p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();return "已应用 · "+q.cost();
 }
}
