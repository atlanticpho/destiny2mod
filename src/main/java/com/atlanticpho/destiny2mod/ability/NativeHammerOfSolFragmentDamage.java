package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

/** Own C310C3+1D0 C304BF direct event, never the parent FAAF event.
 * The authored vector [0,7,7,0], mode0 and BCC56192/EA1E336D labels
 * do not establish MC health units. The independent MC base health4 budget
 * permits at most16 across four actual children; no unknown AOE/status is added. */
public final class NativeHammerOfSolFragmentDamage {
 public static final float FRAGMENT_DIRECT_HEALTH_MAX=4f;
 public record Attempt(long cast,int parentOrdinal,int parent,int ordinal,int child,int selectedWork,int target,
        NativeHammerOfSolDamage.Event event,Vec3 actualSegmentFrom,Vec3 actualContactPoint,float MCBaseHealth,Float healthBefore,Float healthAfter,boolean accepted){}
 private static final Set<NativeHammerOfSolFragmentEntity> CONTACTED=Collections.newSetFromMap(new WeakHashMap<>());

 static void clear(){CONTACTED.clear();}
 public static void impact(NativeHammerOfSolFragmentEntity child,ServerPlayer owner,Entity direct,Vec3 from,Vec3 point){
  if(child.level().isClientSide||owner.level()!=child.level()||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected()
       ||child.ownerId()!=owner.getId()||!NativeHammerOfSolFragmentEvents.active(owner,child.castIdentity())||!CONTACTED.add(child))return;
  if(direct instanceof LivingEntity target&&MeleeCombat.enemy(owner,target)){
   SkillElementCombat.hurt(owner,target,ArmorStat.SUPER,GuardianElement.SOLAR,FRAGMENT_DIRECT_HEALTH_MAX,child,event(child));
  }else if(direct instanceof BarricadeEntity wall&&wall.isAlive()){
   wall.hurt(new ArmorEffects.AbilityDamageSource(owner.damageSources().indirectMagic(child,owner),ArmorStat.SUPER,true,event(child)),FRAGMENT_DIRECT_HEALTH_MAX);
  }
 }
 private static NativeHammerOfSolDamage.Event event(NativeHammerOfSolFragmentEntity child){
  return new NativeHammerOfSolDamage.Event(NativeHammerOfSolDamage.Kind.FRAGMENT_DIRECT,child.castIdentity(),child.level().getGameTime(),child.getId());
 }
 private NativeHammerOfSolFragmentDamage(){}
}
