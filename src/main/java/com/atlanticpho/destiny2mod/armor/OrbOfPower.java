package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.ability.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import java.util.*;
/** Not an XP orb or an inventory item. Each ally may collect this tracked entity once. */
public final class OrbOfPower extends Entity {
 private int modEnergy;
 void energy(int amount){modEnergy= Math.clamp(amount,0,FistsRules.CHARGE);}
 private UUID creator;private String team="";private boolean superOrb;private int age;private final Set<UUID> collected=new HashSet<>();
 com.atlanticpho.destiny2mod.component.WeaponElement element;
 public OrbOfPower(EntityType<? extends OrbOfPower> type,Level level){super(type,level);}
 public void configure(ServerPlayer p,boolean superOrb){creator=p.getUUID();team=p.getTeam()==null?"":p.getTeam().getName();this.superOrb=superOrb;}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
 @Override public boolean isPickable(){return false;}
 @Override public boolean canBeCollidedWith(){return false;}
 @Override public void tick(){super.tick();if(level().isClientSide)return;if(++age>=OrbRules.LIFETIME){discard();return;}
  setDeltaMovement(getDeltaMovement().add(0,-.03,0));move(MoverType.SELF,getDeltaMovement());setDeltaMovement(getDeltaMovement().multiply(.85,.6,.85));
  if(age<OrbRules.PICKUP_DELAY)return;
  for(var p:level().getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(.75)))if(tryCollect(p)&&(breach()||element!=null))break;
 }
 @Override public boolean broadcastToPlayer(ServerPlayer viewer){
  return (element==null&&!breach()||viewer.getUUID().equals(creator))&&super.broadcastToPlayer(viewer);
 }
 public boolean breach(){return getType()==com.atlanticpho.destiny2mod.registry.ModRegistry.VOID_BREACH.get();}
 public boolean tryCollect(ServerPlayer p){return collect(p,false);}
 public boolean tryShotPickup(ServerPlayer p){return !breach()&&collect(p,true);}
 private boolean collect(ServerPlayer p,boolean shot){
  if(isRemoved()||p.level()!=level()||p.hasDisconnected()||!shot&&!p.getBoundingBox().intersects(getBoundingBox().inflate(.75)))return false;
  boolean own=p.getUUID().equals(creator),allied=own||team.isEmpty()||p.getTeam()!=null&&team.equals(p.getTeam().getName());
  if(!OrbRules.eligible(p.isAlive(),p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()),p.isSpectator(),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0,own,superOrb,allied,collected.contains(p.getUUID()),age))return false;
  if(!p.hasLineOfSight(this))return false;
  if(element!=null){
   if(!own)return false;
   com.atlanticpho.destiny2mod.ability.ArmorModEvents.collectElement(p,element);
   discard();return true;
  }
  boolean devour=VoidPassives.starvation(p);
  if(breach()){
   if(!own||!VoidPassives.collectBreach(p,devour))return false;
   discard();return true;
  }
  int charge=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());
        boolean wounded=p.getHealth()<p.getMaxHealth();
        var stats=wounded?ArmorEquipment.stats(p):null;
        float heal=wounded?(float)(10*ArmorStatRules.low(stats.get(ArmorStat.HEALTH.ordinal()))):0;
  var legs=com.atlanticpho.destiny2mod.ability.ArmorModEvents.legs(p);
  if(!devour&&charge>=FistsRules.CHARGE&&heal<=0
      &&!com.atlanticpho.destiny2mod.ability.ArmorModEvents.canBenefit(p,legs)
      &&!com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.canUseOrb(p))return false;
  if(collected.size()>=128){discard();return false;}collected.add(p.getUUID());
  if(charge<FistsRules.CHARGE){
            int base=superOrb?OrbRules.SUPER_ENERGY:modEnergy>0?modEnergy:OrbRules.NORMAL_ENERGY;
            int bonus=stats==null?ArmorEffects.superGain(p,base):ArmorEffects.superGain(base,stats.get(ArmorStat.SUPER.ordinal()));
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,charge+bonus));
        }
        if(heal>0)p.heal(heal);
  com.atlanticpho.destiny2mod.ability.ArmorModEvents.orbCollected(p,legs);
  com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.orbPickup(p);
  if(devour)VoidPassives.orbCollected(p);
  FistsAbilities.sync(p);
  p.playNotifySound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,net.minecraft.sounds.SoundSource.PLAYERS,.5f,1.4f);
  com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.OrbCollectedPacket(getUUID()),p);
  return true;
 }
 @Override protected void addAdditionalSaveData(CompoundTag t){if(element!=null)t.putString("PickupElement",element.id);if(creator!=null)t.putUUID("Creator",creator);t.putString("Team",team);t.putBoolean("Super",superOrb);t.putInt("Age",age);t.putInt("ModEnergy",modEnergy);var list=new ListTag();collected.forEach(id->list.add(StringTag.valueOf(id.toString())));t.put("Collected",list);}
 @Override protected void readAdditionalSaveData(CompoundTag t){element=t.contains("PickupElement")?com.atlanticpho.destiny2mod.component.WeaponElement.byName(t.getString("PickupElement")):null;creator=t.hasUUID("Creator")?t.getUUID("Creator"):null;team=t.getString("Team");superOrb=t.getBoolean("Super");energy(t.getInt("ModEnergy"));age=Math.clamp(t.getInt("Age"),0,OrbRules.LIFETIME);var list=t.getList("Collected",Tag.TAG_STRING);for(int i=0;i<Math.min(128,list.size());i++)try{collected.add(UUID.fromString(list.getString(i)));}catch(IllegalArgumentException ignored){}}
 public boolean collected(UUID id){return collected.contains(id);}
 public UUID creator(){return creator;}
}
