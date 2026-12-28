package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;

/** Gameplay uses MC distances, damage and durations. All grants belong to the
 * receiving player instance, never to a reconnected player sharing its UUID. */
@EventBusSubscriber(modid="destiny2mod")
public final class VoidKeywords {
    public static final long DILATION=2272984656L;
    static final long DOMINEERING=2272984657L,INSTABILITY=2661180600L,HARVEST=2661180601L,STARVATION=2661180603L;
    static final long STYLISH=187655374L,BULWARK=1602994570L,CHILD=2321824287L;
    private static final Map<ServerPlayer,Long> ROUNDS=new IdentityHashMap<>();
    private static final AttributeModifier REACH=new AttributeModifier(ResourceLocation.parse("destiny2mod:void_bulwark"),1.5,AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier SNEAK=new AttributeModifier(ResourceLocation.parse("destiny2mod:void_dilation"),.20,AttributeModifier.Operation.ADD_VALUE);
    private static final Set<ServerPlayer> MODIFIED=Collections.newSetFromMap(new IdentityHashMap<>());

    static boolean weakened(LivingEntity target){
        return VoidHunterAbilities.standardWeakened(target)||NativeSuperGameplay.weakened(target)||SourceDivinityCombat.active(target);
    }
    static boolean melee(DamageSource source){
        return source instanceof ArmorEffects.AbilityDamageSource a?a.stat==ArmorStat.MELEE:source.is(DamageTypes.PLAYER_ATTACK);
    }
    static boolean bulwark(GuardianLoadout l){
        return l!=null&&l.guardianClass()==GuardianClass.TITAN&&l.element()==GuardianElement.VOID&&l.aspects().contains(BULWARK);
    }
    private static boolean reinforced(ServerPlayer p,GuardianLoadout l){
        return bulwark(l)&&(SourcePerkBridge.overshieldAmount(p)>0||NativeRoamingSupers.inWard(p));
    }
    private static void modify(AttributeInstance attribute,AttributeModifier mod,boolean enabled){
        if(attribute==null)return;
        if(enabled){if(!attribute.hasModifier(mod.id()))attribute.addTransientModifier(mod);}
        else attribute.removeModifier(mod.id());
    }
    static void tick(ServerPlayer p){
        var until=ROUNDS.get(p);
        if(until!=null&&until<=p.level().getGameTime())ROUNDS.remove(p);
        var loadout=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(loadout.element()!=GuardianElement.VOID&&!MODIFIED.contains(p))return;
        var l=VoidPassives.active(p);
        boolean reach=reinforced(p,l),sneak=l!=null&&l.fragments().contains(DILATION);
        if(!reach&&!sneak&&!MODIFIED.remove(p))return;
        if(reach||sneak)MODIFIED.add(p);
        modify(p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE),REACH,reach);
        modify(p.getAttribute(Attributes.SNEAKING_SPEED),SNEAK,sneak);
    }
    static void changed(ServerPlayer p,GuardianLoadout next){
        if(!next.fragments().contains(INSTABILITY))ROUNDS.remove(p);
        if(!next.fragments().contains(DOMINEERING))p.removeEffect(VoidStatusEffects.DOMINANCE);
        if(!next.aspects().contains(STYLISH))p.removeEffect(VoidStatusEffects.SIGHT);
        if(!next.aspects().contains(CHILD))VoidSoul.clear(p);
        tick(p);
    }
    static void clear(ServerPlayer p){
        ROUNDS.remove(p);
        p.removeEffect(VoidStatusEffects.DOMINANCE);p.removeEffect(VoidStatusEffects.SIGHT);
        if(MODIFIED.remove(p)){
            modify(p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE),REACH,false);
            modify(p.getAttribute(Attributes.SNEAKING_SPEED),SNEAK,false);
        }
        SkillElementCombat.clear(p,ArmorStat.WEAPONS);
        SkillElementCombat.clear(p,ArmorStat.CLASS);
        VoidSoul.clear(p);
    }
    static void stopped(){ROUNDS.clear();MODIFIED.clear();VoidSoul.stopped();}
    static int kill(ServerPlayer owner,LivingEntity victim,GuardianLoadout l,DamageSource source,boolean grenade,boolean melee){
        var f=l.fragments();
        boolean weakened=(f.contains(HARVEST)||l.aspects().contains(STYLISH))&&weakened(victim);
        boolean suppressed=(f.contains(DOMINEERING)||l.aspects().contains(STYLISH))&&SourcePerkBridge.suppressed(victim);
        if(weakened&&f.contains(HARVEST)||suppressed&&f.contains(DOMINEERING)
            ||f.contains(VoidFinisher.CESSATION)&&SkillElementCombat.volatileAtDeath(victim,source))OrbEvents.breach(owner,victim.position());
        VoidFinisher.killed(owner,victim,source,l);
        if(l.aspects().contains(STYLISH)&&(weakened||suppressed||SkillElementCombat.volatileAtDeath(victim,source)))
            VoidPassives.invisible(owner,true);
        if(grenade&&f.contains(INSTABILITY))ROUNDS.put(owner,owner.level().getGameTime()+200);
        VoidSoul.killed(owner,victim);
        if(!reinforced(owner,l))return 0;
        NativeMeleeGameplay.refundTicks(owner,60);
        if(melee)SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.MELEE,10,200);
        return 60;
    }
    public static boolean volatileRounds(ServerPlayer p){return Math.max(ROUNDS.getOrDefault(p,0L),
                    p.getPersistentData().getLong("d2_x_volatile_rounds"))>p.level().getGameTime();}
    public static void suppressed(ServerPlayer p){
        var l=VoidPassives.active(p);
        if(l==null||!l.fragments().contains(DOMINEERING))return;
        p.addEffect(new MobEffectInstance(VoidStatusEffects.DOMINANCE,200,0,false,false,false));
        var stack=p.getMainHandItem();
        if(!(stack.getItem() instanceof GunItem gun))return;
        int current=gun.getCurrentAmmoCount(stack),missing=GunDataAccess.magazineSize(stack)-current;
        if(missing<=0)return;
        int taken=AmmoEconomy.consume(stack,missing);
        if(taken<=0)return;
        var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
        if(p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>0||operator.getSynReloadState().getStateType().isReloading()){
            operator.cancelReload();GunItem.clearReloadSession(p);p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
        }
        gun.setCurrentAmmoCount(stack,current+taken);
        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
    }
    @SubscribeEvent public static void attacking(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getSource().getEntity() instanceof ServerPlayer p)||!melee(event.getSource()))return;
        if(reinforced(p,VoidPassives.active(p))&&MeleeCombat.enemy(p,event.getEntity()))event.setAmount(event.getAmount()*1.35f);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damaged(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0||!(event.getSource().getEntity() instanceof ServerPlayer p))return;
        var target=event.getEntity();
        if(target.level()!=p.level()||!MeleeCombat.enemy(p,target))return;
        if(event.getSource() instanceof ShotContext.GunDamageSource gun){
            if(!gun.shot().shooterId().equals(p.getUUID()))return;
            if(gun.element()==WeaponElement.VOID&&volatileRounds(p))
                SkillElementCombat.volatileMark(p,target,120,ArmorStat.WEAPONS);
            VoidSoul.launch(p,target);
        }else if(melee(event.getSource())&&p.hasEffect(VoidStatusEffects.SIGHT)&&p.hasEffect(MobEffects.INVISIBILITY)){
            p.removeEffect(VoidStatusEffects.SIGHT);
            SkillElementCombat.weaken(p,target,ArmorStat.MELEE,100);
        }
    }
    private VoidKeywords(){}
}
