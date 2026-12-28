package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class ArmorEffects {
 public static int value(LivingEntity p,ArmorStat stat){return ArmorEquipment.stat(p,stat);}
 public static int step(Player p,ArmorStat stat){return ArmorStatRules.recoveryStep(value(p,stat),p.tickCount);}
 public static int superGain(Player p,int base){return superGain(base,value(p,ArmorStat.SUPER));}
 static int superGain(int base,int stat){return (int)Math.round(base*(1+.5*ArmorStatRules.low(stat)));}
 public static int rechargeDelay(Player p){return (int)Math.round(100*(1-.25*ArmorStatRules.high(value(p,ArmorStat.HEALTH))));}
 public static float rechargeRate(Player p){return (float)(.5*(1+ArmorStatRules.high(value(p,ArmorStat.HEALTH))));}
 public static void classCast(ServerPlayer p){ArmorModEvents.classUsed(p);com.atlanticpho.destiny2mod.ability.ArcPassives.classCast(p);com.atlanticpho.destiny2mod.ability.SolarPassives.classCast(p);com.atlanticpho.destiny2mod.ability.StasisPassives.classCast(p);float shield=(float)(4*ArmorStatRules.high(value(p,ArmorStat.CLASS)));if(shield>0){float prior=p.getAbsorptionAmount();p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,100,0,false,false,true));p.setAbsorptionAmount(Math.max(prior,shield));}}
 public static ArmorStat meleeKind(ServerPlayer p){return p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0?ArmorStat.SUPER:ArmorStat.MELEE;}
 public static boolean hurt(ServerPlayer p,LivingEntity target,ArmorStat stat,float amount,DamageSource original){
  return hurt(p,target,stat,amount,original,true);
 }
 public static boolean hurt(ServerPlayer p,LivingEntity target,ArmorStat stat,float amount,DamageSource original,boolean powered){
  boolean accepted=target.hurt(new AbilityDamageSource(original,stat,powered),amount);
  if(accepted)com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityHit(p,target,stat,powered);
  return accepted;
 }
 public static final class AbilityDamageSource extends DamageSource {
  public final ArmorStat stat;
  public final boolean powered;
  public final com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.Event grenadeEvent;
  public final com.atlanticpho.destiny2mod.ability.NativeThrowingHammerDamage.Event hammerEvent;
  public final com.atlanticpho.destiny2mod.ability.NativeHammerStrikeDamage.Event hammerStrikeEvent;
  public final com.atlanticpho.destiny2mod.ability.NativeProximityKnifeDamage.Event proximityKnifeEvent;
  public final com.atlanticpho.destiny2mod.ability.NativeHunterSolarKnifeDamage.Event hunterSolarKnifeEvent;
  public final com.atlanticpho.destiny2mod.ability.NativeHammerOfSolDamage.Event hammerOfSolEvent;
  public final com.atlanticpho.destiny2mod.ability.NativeBurningMaulHitActions.Event burningMaulEvent;
  public AbilityDamageSource(DamageSource s,ArmorStat stat){this(s,stat,true);}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered){this(s,stat,powered,(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.Event)null);}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.Event grenadeEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=grenadeEvent;this.hammerEvent=null;this.hammerStrikeEvent=null;this.proximityKnifeEvent=null;this.hunterSolarKnifeEvent=null;this.hammerOfSolEvent=null;this.burningMaulEvent=null;}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeThrowingHammerDamage.Event hammerEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=null;this.hammerEvent=hammerEvent;this.hammerStrikeEvent=null;this.proximityKnifeEvent=null;this.hunterSolarKnifeEvent=null;this.hammerOfSolEvent=null;this.burningMaulEvent=null;}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeHammerStrikeDamage.Event hammerStrikeEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=null;this.hammerEvent=null;this.hammerStrikeEvent=hammerStrikeEvent;this.proximityKnifeEvent=null;this.hunterSolarKnifeEvent=null;this.hammerOfSolEvent=null;this.burningMaulEvent=null;}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeProximityKnifeDamage.Event proximityKnifeEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=null;this.hammerEvent=null;this.hammerStrikeEvent=null;this.proximityKnifeEvent=proximityKnifeEvent;this.hunterSolarKnifeEvent=null;this.hammerOfSolEvent=null;this.burningMaulEvent=null;}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeHunterSolarKnifeDamage.Event hunterSolarKnifeEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=null;this.hammerEvent=null;this.hammerStrikeEvent=null;this.proximityKnifeEvent=null;this.hunterSolarKnifeEvent=hunterSolarKnifeEvent;this.hammerOfSolEvent=null;this.burningMaulEvent=null;}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeHammerOfSolDamage.Event hammerOfSolEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=null;this.hammerEvent=null;this.hammerStrikeEvent=null;this.proximityKnifeEvent=null;this.hunterSolarKnifeEvent=null;this.hammerOfSolEvent=hammerOfSolEvent;this.burningMaulEvent=null;}
  public AbilityDamageSource(DamageSource s,ArmorStat stat,boolean powered,com.atlanticpho.destiny2mod.ability.NativeBurningMaulHitActions.Event burningMaulEvent){super(s.typeHolder(),s.getDirectEntity(),s.getEntity(),s.getSourcePosition());this.stat=stat;this.powered=powered;this.grenadeEvent=null;this.hammerEvent=null;this.hammerStrikeEvent=null;this.proximityKnifeEvent=null;this.hunterSolarKnifeEvent=null;this.hammerOfSolEvent=null;this.burningMaulEvent=burningMaulEvent;}
 }
 @SubscribeEvent public static void damage(LivingIncomingDamageEvent e){
  if(!(e.getSource().getEntity() instanceof ServerPlayer p))return;
  ArmorStat kind=e.getSource() instanceof AbilityDamageSource a?a.stat:e.getSource() instanceof ShotContext.GunDamageSource?ArmorStat.WEAPONS:null;
  if(kind!=null){float scale=ArmorStatRules.damage(kind,value(p,kind));if(kind==ArmorStat.WEAPONS&&e.getSource() instanceof ShotContext.GunDamageSource g&&ActiumEffect.buff(p)&&ActiumEffect.weapon(g.shot().weaponSnapshot()))scale*=1.10f;if(kind==ArmorStat.WEAPONS&&p.getPersistentData().getLong("d2_empowered_until")>p.level().getGameTime())scale*=1.2f;e.setAmount(e.getAmount()*scale);}
 }
}
