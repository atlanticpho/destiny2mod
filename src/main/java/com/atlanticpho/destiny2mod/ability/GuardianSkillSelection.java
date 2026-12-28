package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerPlayer;
public final class GuardianSkillSelection {
 public static void sync(ServerPlayer p){GuardianLoadoutStatePacket.send(p,"");}
 /** Read saved choices without equipping another branch or invoking any ability preparation. */
 public static GuardianLoadoutStatePacket snapshot(ServerPlayer p,String notice){
  var current=GuardianLoadouts.current(p);
  var elements=GuardianElement.values();
  var branches=new java.util.ArrayList<GuardianLoadoutStatePacket.Branch>(elements.length);
  for(var element:elements){
   var configuration=element==current.element()?current:GuardianLoadouts.saved(p.getPersistentData(),current.guardianClass(),element);
   branches.add(new GuardianLoadoutStatePacket.Branch(configuration,slots(p,configuration)));
  }
  return new GuardianLoadoutStatePacket(current.element(),branches,notice);
 }
 private static SkillLoadoutPacket slots(ServerPlayer p,GuardianLoadout l){
  if(l.element().previewOnly())return GuardianBranchPreview.snapshot(p.getPersistentData(),l);
  var kind=l.guardianClass();var element=l.element();boolean titan=kind==GuardianClass.TITAN;
  int melee=NativeMeleeAnimations.available(kind,element)?NativeMeleeAnimations.choice(p,l):titan?ArcLoadout.melee(p).ordinal():ArcClassAbilities.choice(p,"melee",l);
  int superChoice=NativeSuperAnimations.available(kind,element)?NativeSuperAnimations.choice(p,l):ArcSuperSelection.selected(p);
  int classChoice=NativeClassAnimations.available(kind,element)?NativeClassAnimations.choice(p,l):titan?(p.getData(ModAttachmentTypes.THRUSTER.get())?2:p.getData(ModAttachmentTypes.RALLY_BARRICADE.get())?1:0):ArcClassAbilities.choice(p,"class",l);
  int grenade=NativeGrenadeAnimations.available(kind,element)?NativeGrenadeAnimations.choice(p,l):ArcLoadout.grenade(p).ordinal();
  return new SkillLoadoutPacket(kind.ordinal(),superChoice,classChoice,GuardianMobility.choice(p,l),melee,grenade);
 }
 static void copySelections(net.minecraft.nbt.CompoundTag from,net.minecraft.nbt.CompoundTag to){
  var elements=GuardianElement.values();
  for(var kind:GuardianClass.values())for(var element:elements){
   var l=GuardianLoadout.empty(kind,element);
   NativeClassAnimations.copySelection(from,to,l);NativeMeleeAnimations.copySelection(from,to,l);
   NativeGrenadeAnimations.copySelection(from,to,l);GuardianMobility.copySelection(from,to,l);
   ArcClassAbilities.copySelections(from,to,l);
  }
 }
 public static boolean select(ServerPlayer p,int slot,int choice){
  var loadout=GuardianLoadouts.current(p);
  if(loadout.element().previewOnly()){
   if(p.isAlive()&&!p.isSpectator()&&p.containerMenu==p.inventoryMenu&&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
       &&GuardianBranchPreview.select(p.getPersistentData(),loadout,slot,choice))sync(p);
   return false;
  }
  if(slot==8){NativeSequenceAnimations.preview(p,choice);return false;}
  boolean titan=ArcClassAbilities.kind(p)==GuardianClass.TITAN,hunter=ArcClassAbilities.kind(p)==GuardianClass.HUNTER;
  boolean nativeMelee=slot==3&&NativeMeleeAnimations.available(p);
  boolean nativeSuper=slot==0&&NativeSuperAnimations.available(p);
  boolean nativeGrenade=slot==4&&NativeGrenadeAnimations.available(p);
  boolean nativeClass=slot==1&&NativeClassAnimations.available(p);
  boolean movement=slot==2;
  if(!GuardianLoadouts.isArc(p)&&!(hunter&&slot==1)&&!nativeMelee&&!nativeSuper&&!nativeGrenade&&!nativeClass&&!movement)return false;
  if(!p.isAlive()||p.isSpectator()||p.containerMenu!=p.inventoryMenu||!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
      ||(nativeMelee?(choice<0||choice>=NativeMeleeAnimations.options(ArcClassAbilities.kind(p),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()).size()):nativeSuper?!NativeSuperAnimations.valid(ArcClassAbilities.kind(p),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element(),choice):nativeGrenade?(choice<0||choice>=NativeGrenadeAnimations.options(ArcClassAbilities.kind(p),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()).size()):nativeClass?!NativeClassAnimations.valid(p,choice):movement?!GuardianMobility.valid(ArcClassAbilities.kind(p),GuardianLoadouts.current(p).element(),choice):!GuardianSkillOptions.valid(ArcClassAbilities.kind(p),slot,choice)))return false;
  if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0){sync(p);return false;}
  if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.allowSelection(p,slot,choice)){GuardianLoadoutStatePacket.send(p,"请先向艾寇拉学习该能力");return false;}
  boolean changed=nativeClass&&choice!=NativeClassAnimations.choice(p)||nativeMelee&&choice!=NativeMeleeAnimations.choice(p)||nativeGrenade&&choice!=NativeGrenadeAnimations.choice(p)||nativeSuper&&choice!=NativeSuperAnimations.choice(p);
  if(changed){VoidHunterAbilities.cancel(p);NativeMeleeGameplay.clear(p);NativeSolarWarlockMeleeEvents.clear(p);NativeGrenadeGameplay.clear(p);NativeClassGameplay.clear(p);NativeSuperGameplay.clear(p);NativeRoamingSupers.clear(p);GuardianElementFx.clear(p);}
  switch(slot){
   case 0->{if(nativeSuper)NativeSuperAnimations.select(p,choice);else if(titan)ArcSuperSelection.select(p,choice);}
   case 1->{if(nativeClass)NativeClassAnimations.select(p,choice);else if(titan){p.setData(ModAttachmentTypes.THRUSTER.get(),choice==2);p.setData(ModAttachmentTypes.RALLY_BARRICADE.get(),choice==1);}else ArcClassAbilities.choose(p,"class",choice);}
   case 2->{if(!p.onGround())return false;GuardianMobility.cancel(p);GuardianMobility.select(p,choice);}
   case 3->{if(nativeMelee)NativeMeleeAnimations.select(p,choice);else if(titan)ArcLoadout.select(p,false,choice);else ArcClassAbilities.choose(p,"melee",choice);}
   case 4->{if(nativeGrenade)NativeGrenadeAnimations.select(p,choice);else ArcLoadout.select(p,true,choice);}
  }
  sync(p);GuardianAbilities.sync(p);return true;
 }
}
