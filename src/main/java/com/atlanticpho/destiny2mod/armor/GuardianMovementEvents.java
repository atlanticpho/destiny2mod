package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Server authority for shield and air-jump charges; numeric values retain the initial prototype. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class GuardianMovementEvents {
    public static final float MAX_SHIELD=50f, RECHARGE_PER_TICK=0.5f;
    public static final int RECHARGE_DELAY=100;
    public static int maxAirJumps(Player p){return p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER?2:1;}
    public static double jumpVelocity(Player p){return switch(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())){case HUNTER->0.52;case TITAN->0.78;case WARLOCK->0.38;};}
    public static boolean canAirJump(Player p){
        return !p.onGround() && canMaintainAirAction(p);
    }
    /** Continuing an accepted action shares all start guards except ground.
     * Only callers with an independently bounded accepted clock may use it. */
    public static boolean canMaintainAirAction(Player p){
        return p.isAlive() && p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()) && !p.isSpectator() && !p.getAbilities().flying
            && !p.isInWaterOrBubble() && !p.isInLava() && !p.onClimbable() && !p.isPassenger() && !p.isFallFlying();
    }
    public static void requestJump(ServerPlayer p){
        if(!com.atlanticpho.destiny2mod.ability.GuardianActionAuthority.mayPublish(p))return;
        if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0&&com.atlanticpho.destiny2mod.ability.GuardianLoadouts.isArc(p)
            &&!com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.owns(p)
            &&com.atlanticpho.destiny2mod.ability.ArcClassAbilities.jump(p))return;
        com.atlanticpho.destiny2mod.ability.GuardianMobility.request(p);
    }
    public static void sync(ServerPlayer p,String notice){
        NetworkHandler.sendToClientPlayer(new GuardianStatePacket(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),
            p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()),p.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),p.getData(ModAttachmentTypes.AIR_JUMPS.get()),notice),p);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive())return;
        boolean changed=false;
        if((p.onGround() || p.isInWaterOrBubble() || p.isInLava() || p.onClimbable()) && p.getData(ModAttachmentTypes.AIR_JUMPS.get())!=0){
            p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);changed=true;
        }
        int delay=p.getData(ModAttachmentTypes.SHIELD_RECHARGE_DELAY.get());
        if(delay>0)p.setData(ModAttachmentTypes.SHIELD_RECHARGE_DELAY.get(),delay-1);
        else if(p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())<MAX_SHIELD){
            p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),Math.min(MAX_SHIELD,p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())+ArmorEffects.rechargeRate(p)));
            changed=p.tickCount%5==0 || p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())>=MAX_SHIELD || changed;
        }
        if(changed || p.tickCount%100==0)sync(p,"");
    }
    // Apply after armor/difficulty mitigation; do not consume shield for cancelled/blocked hits.
    @SubscribeEvent(priority=EventPriority.LOW)
    public static void damage(LivingDamageEvent.Pre event){
        if(!(event.getEntity() instanceof ServerPlayer p) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        float damage=event.getNewDamage();if(!Float.isFinite(damage) || damage<=0)return;
        float shield=Math.max(0,Math.min(MAX_SHIELD,p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())));
        float shieldDamage=com.atlanticpho.destiny2mod.combat.SourcePerkBridge.shieldDamage(event.getSource(),p,damage);
        float scale=shieldDamage/damage;
        float absorbed=Math.min(shield,shieldDamage);
        p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),shield-absorbed);
        p.setData(ModAttachmentTypes.SHIELD_RECHARGE_DELAY.get(),ArmorEffects.rechargeDelay(p));
        if(shield>0&&absorbed>=shield)com.atlanticpho.destiny2mod.ability.ArmorModEvents.emergency(p);
        event.setNewDamage(damage-absorbed/Math.max(.0001f,scale));
        com.atlanticpho.destiny2mod.combat.SourcePerkBridge.shieldHit(p,event.getSource(),absorbed,shield,shield-absorbed,false);
        sync(p,"");
    }
    private GuardianMovementEvents(){}
}
