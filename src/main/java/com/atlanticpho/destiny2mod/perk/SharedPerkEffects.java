package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Shared native plug identities, per-instance transient state, and published perk rules.
 * Research provenance and conflict choices: docs/perk-runtime-20261004.json.
 * Stat points are evaluated through each weapon's original curves, never as percentages. */
@EventBusSubscriber(modid="destiny2mod")
public final class SharedPerkEffects {
    private static final double[] RAMPAGE_DAMAGE={0,.1,.21,.331};
    private static final double[] MULTI_KILL_DAMAGE={0,.17,.33,.5};
    private static final int[] RAPID_RELOAD={0,5,30,35,42,60};
    private static final int[] RAPID_STABILITY={0,2,12,14,18,25};
    private static final double[] RAPID_RELOAD_TIME={1,.99,.96,.95,.945,.92};
    private SharedPerkEffects() {}
    static boolean has(ItemStack gun, long a) {
        return has(gun, "", a);
    }
    public static boolean has(ItemStack gun, String legacy, long a) {
        return TraitEffects.identity(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()), legacy, a);
    }
    static boolean has(ItemStack gun, long a, long b) {
        return has(gun, "", a, b);
    }
    public static boolean has(ItemStack gun, String legacy, long a, long b) {
        return TraitEffects.identity(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()), legacy, a, b);
    }
    static boolean has(ItemStack gun, long a, long b, long c) {
        return has(gun, "", a, b, c);
    }
    public static boolean has(ItemStack gun, String legacy, long a, long b, long c) {
        return TraitEffects.identity(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()), legacy, a, b, c);
    }
    static boolean has(ItemStack gun, long a, long b, long c, long d) {
        return has(gun, "", a, b, c, d);
    }
    public static boolean has(ItemStack gun, String legacy, long a, long b, long c, long d) {
        return TraitEffects.identity(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()), legacy, a, b, c, d);
    }
    public static boolean has(ItemStack gun, String legacy, long... hashes) {
        var d=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        return TraitEffects.identity(d,legacy,hashes);
    }
    // Reissued plugs retain their own roll IDs but use the same event and stat path.
    private static boolean rapidHit(ItemStack gun){return has(gun,"rapid_hit",247725512L,2938480696L,2578928835L);}
    public static boolean firefly(ItemStack gun){return has(gun,"firefly",3824105627L,1183436451L,1561789734L);}
    public static CompoundTag state(ItemStack gun) {
        var value=gun.get(ModDataComponents.PERK_ACTIVE.get());
        return value==null?new CompoundTag():value.copy();
    }
    private static void save(ItemStack gun,CompoundTag state) {
        if(!state.equals(gun.get(ModDataComponents.PERK_ACTIVE.get()))) gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    private static boolean sameSelection(ItemStack gun,ShotContext shot) {
        return TraitEffects.sameSelection(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),
            shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()));
    }
    public static WeaponType type(ItemStack gun) {
        var stored=gun.get(ModDataComponents.WEAPON_TYPE.get());
        if(stored!=null)return stored;
        var item=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun);
        return item==null?WeaponType.AUTO_RIFLE:com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(item.getGunId(gun))
            .map(index->WeaponType.byName(index.getType())).orElse(WeaponType.AUTO_RIFLE);
    }
    public static int refill(ItemStack gun,int requested,int capacity) {
        int current=gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        int added=AmmoEconomy.consume(gun,Math.max(0,Math.min(requested,capacity-current)));
        if(added>0)gun.set(ModDataComponents.GUN_AMMO.get(),current+added);
        return added;
    }
    public static boolean ammoPickup(ServerPlayer player) {
        return ammoPickup(AmmoEconomy.carriedWeapons(player));
    }
    public static boolean ammoPickup(java.util.List<ItemStack> weapons) {
        boolean changed=false;
        for(var gun:weapons) if(has(gun,"overflow",3643424744L,2682205016L)) {
            int cap=(int)Math.ceil(GunDataAccess.magazineSize(gun)*(has(gun,"",2682205016L)?2.2:2));
            changed|=refill(gun,cap,cap)>0;
        }
        return changed;
    }
    public static void hit(ServerPlayer p,ShotContext shot,boolean precision) {
        var gun=shot.findWeapon(p);
        if(gun.isEmpty()||!sameSelection(gun,shot)||!precision||!rapidHit(gun))return;
        var s=state(gun);long now=p.level().getGameTime();
        s.putInt("rapid",Math.min(5,(s.getLong("rapid_until")>now?s.getInt("rapid"):0)+1));
        s.putLong("rapid_until",now+40);attributes(p,gun,s,now,shot.isHeldBy(p));save(gun,s);shot.persistWeapon(p,gun);
    }
    public static void kill(ServerPlayer p,ShotContext shot,boolean precision) {
        var gun=shot.findWeapon(p);if(gun.isEmpty()||!sameSelection(gun,shot))return;
        var s=state(gun);long now=p.level().getGameTime();boolean held=shot.isHeldBy(p);
        if(has(gun,"subsistence",1820235745L,4245865861L)) {
            double fraction=has(gun,"",4245865861L)?.2:(type(gun)==WeaponType.AUTO_RIFLE||type(gun)==WeaponType.SMG)?.17:.1;
            int cap=GunDataAccess.magazineSize(gun);refill(gun,(int)Math.ceil(cap*fraction),cap);
        }
        if(has(gun,"rampage",3425386926L,288411554L)) {
            decayRampage(s,now,has(gun,"",288411554L)?100:90);
            s.putInt("rampage",Math.min(3,s.getInt("rampage")+1));s.putLong("rampage_until",now+(has(gun,"",288411554L)?100:90));
        }
        if(held&&precision&&has(gun,"outlaw",1168162263L,1347741687L))s.putLong("outlaw_until",now+(has(gun,"",1347741687L)?140:120));
        if(precision&&firefly(gun))s.putLong("firefly_until",now+120);
        if(held&&has(gun,"kill_clip",1015611457L,2923251173L))s.putLong("kill_ready",now+72);
        if(held&&has(gun,"multikill_clip",2458213969L,2570477205L)) {
            s.putInt("multi_kills",Math.min(3,(s.getLong("last_kill")+70>=now?s.getInt("multi_kills"):0)+1));
            s.putLong("last_kill",now);s.putLong("multi_ready",now+72);
        }
        if(has(gun,"origin_gun_and_run",515704826L)) {
            s.putInt("run",s.getLong("run_until")<=now&&s.getInt("run_remember")>0?s.getInt("run_remember"):Math.min(3,s.getInt("run")+1));
            s.putInt("run_remember",s.getInt("run"));s.putLong("run_until",now+200);
        }
        if(has(gun,"demolitionist",3523296417L,1906147653L)) {
            boolean twice=type(gun)==WeaponType.SNIPER_RIFLE||type(gun)==WeaponType.SHOTGUN||type(gun)==WeaponType.FUSION_RIFLE;
            double fraction=(has(gun,"",1906147653L)?.11:.1)*(twice?2:1);
            var key=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GRENADE_COOLDOWN.get();
            int total=com.atlanticpho.destiny2mod.ability.ArcLoadout.grenade(p).cooldown;
            var energy=p.getPersistentData();double exact=total*fraction*SourceAbilityEnergy.scalar(p,"grenade")+energy.getDouble("d2_perk_demo_fraction");int amount=(int)Math.floor(exact+1e-10),remaining=Math.max(0,p.getData(key)-amount);
            p.setData(key,remaining);energy.putDouble("d2_perk_demo_fraction",remaining==0?0:exact-amount);
            com.atlanticpho.destiny2mod.ability.ArcAbilities.sync(p);
        }
        attributes(p,gun,s,now,held);save(gun,s);shot.persistWeapon(p,gun);
    }
    public static void reloaded(ServerPlayer p,ItemStack gun) {
        var s=state(gun);long now=p.level().getGameTime();
        if(has(gun,"kill_clip",1015611457L,2923251173L)&&s.getLong("kill_ready")>now) {
            s.putLong("kill_until",now+(has(gun,"",2923251173L)?110:100));s.remove("kill_ready");
        }
        if(has(gun,"multikill_clip",2458213969L,2570477205L)&&s.getLong("multi_ready")>now) {
            s.putInt("multi",s.getInt("multi_kills"));s.putLong("multi_until",now+(has(gun,"",2570477205L)?110:100));
            s.remove("multi_kills");s.remove("multi_ready");
        }
        save(gun,s);
        SourceConditionalPerks.reloaded(p,gun);
        SourceExpandedPerks.reloaded(p,gun);
    }
    public static void grenadeUsed(ServerPlayer p) {
        SourceExpandedPerks.abilityUsed(p,"grenade",com.atlanticpho.destiny2mod.component.WeaponElement.ARC);
        var gun=p.getMainHandItem();if(!has(gun,"demolitionist",3523296417L,1906147653L))return;
        var s=state(gun);long now=p.level().getGameTime();if(s.getLong("demo_ready")>now)return;
        int cap=GunDataAccess.magazineSize(gun);
        if(refill(gun,cap,cap)>0){s.putLong("demo_ready",now+60);save(gun,s);}
    }
    public static void fired(ServerPlayer p,ItemStack gun) {
        SourcePerkEffects.fired(p,gun);
        ExoticWeaponEffects.fired(p,gun);
        SourceExpandedPerks.fired(p,gun);
        {
            var state=SourcePerkEffects.selected(gun);boolean aim=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5f;
            // Freeze actual discharge state before ShotContext.capture; a
            // same-tick ADS transition must not use the previous perk tick.
            state.putBoolean("aim",aim);state.putBoolean("batch_hip_firing",!aim);
            attributes(p,gun,state,p.level().getGameTime(),true);save(gun,state);
        }
        if(!has(gun,"business_time",1853177948L))return;
        var s=state(gun);int interval=com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(p,gun)>=1?8:18;
        int count=s.getInt("business_shots")+1;
        s.putBoolean("business_explosive",count>=interval);s.putInt("business_shots",count>=interval?0:count);save(gun,s);
    }
    public static void decayRampage(CompoundTag s,long now,int duration) {
        int stacks=s.getInt("rampage");long until=s.getLong("rampage_until");
        while(stacks>0&&until<=now){stacks--;until+=duration;}
        s.putInt("rampage",stacks);s.putLong("rampage_until",until);
    }
    public static float damage(ItemStack gun,long now) {
        var s=state(gun);double multiplier=1;
        if(has(gun,"rampage",3425386926L,288411554L)) {
            decayRampage(s,now,has(gun,"",288411554L)?100:90);
            multiplier*=1+RAMPAGE_DAMAGE[Math.clamp(s.getInt("rampage"),0,3)];
        }
        if(has(gun,"kill_clip",1015611457L,2923251173L)&&s.getLong("kill_until")>now)multiplier*=1.25;
        if(has(gun,"multikill_clip",2458213969L,2570477205L)&&s.getLong("multi_until")>now)
            multiplier*=1+MULTI_KILL_DAMAGE[Math.clamp(s.getInt("multi"),0,3)];
        return (float)multiplier*SourcePerkEffects.damage(gun,now)*ExoticWeaponEffects.damage(gun,now);
    }
    /** Cached live attributes are replaced each tick, synchronized with the item to both sides. */
    public static double stat(ItemStack gun,String name) {var s=RollEffects.state(gun);return s.getDouble("stat_"+name)+s.getInt("mod_"+name)+com.atlanticpho.destiny2mod.workshop.WeaponMods.investment(gun,name);}
    public static float time(ItemStack gun,String action) {
        var s=RollEffects.state(gun);String key="time_"+action;double scale=s.contains(key)?s.getDouble(key):1;
        if(action.equals("aim")&&has(gun,"snapshot",957782887L,4116820839L))
            scale*=GunDataAccess.ammoType(gun)==AmmoType.PRIMARY?.5:GunDataAccess.ammoType(gun)==AmmoType.SPECIAL?.8:1;
        int reduction=s.getInt("mod_"+(action.equals("put_away")?"draw":action));
        if(reduction>0)scale*=reduction*.01;
        return (float)scale*WeaponModEffects.timing(gun,s,action)*com.atlanticpho.destiny2mod.workshop.WeaponMods.timing(gun,action)*SourceExpandedPerks.time(gun,s,action,s.getLong("batch_x_now"));
    }
    public static float reloadScalar(ItemStack gun) {
        float result=time(gun,"reload");
        // Only the empty-magazine condition. The weapon profile already owns
        // fire mode, reserve counts and the base tactical/empty timing curves.
        if(gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==0){
            if(has(gun,"rapid_frame",3364911712L,3920852688L,996573084L))result*=.90f;
            else if(has(gun,"",2353477480L,806997698L,878286503L))result*=.95f;
        }
        if(has(gun,"alloy_magazine",1431678320L,550838496L)) {
            double remaining=gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)/(double)Math.max(1,GunDataAccess.magazineSize(gun));
            if(remaining<=.5)result*= (has(gun,"",550838496L)?.75:.8)+.2*remaining;
        }
        return result;
    }
    public static float accuracy(net.minecraft.world.entity.player.Player p,ItemStack gun) {
        boolean aim=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5;
        float scale=1;
        int cone=RollEffects.state(gun).getInt("mod_cone");if(cone>0)scale*=cone*.01f;
        scale*=WeaponModEffects.accuracy(gun,aim,!p.onGround());
        if(aim&&has(gun,"high_impact_frame",1019291327L)&&p.getDeltaMovement().horizontalDistance()<=.14)scale*=.8f;
        if(aim&&type(gun)==WeaponType.SHOTGUN&&has(gun,"full_choke",1047830412L,3311319252L))scale*=.95f;
        return scale*SourceConditionalPerks.accuracy(p,gun)*SourceExpandedPerks.accuracy(gun,aim);
    }
    public static float coneGrowth(net.minecraft.world.entity.player.Player p,ItemStack gun){
        boolean steady=has(gun,"high_impact_frame",1019291327L)&&p.getDeltaMovement().horizontalDistance()<=.14
                &&com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5;
        return SourceExpandedPerks.coneGrowth(gun)*(steady?.8f:1);
    }
    public static float aimAssistFalloff(ItemStack gun){return SourceExpandedPerks.aimAssistFalloff(gun)*(has(gun,"",1866048759L,3118144663L)&&RollEffects.state(gun).getBoolean("batch_hip_firing")?1.2f:1);}
    public static float precisionConeBonus(net.minecraft.world.entity.player.Player p,ItemStack gun){boolean aim=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5;boolean alreadyNative=java.util.Set.of(WeaponType.SMG,WeaponType.SIDEARM,WeaponType.BOW,WeaponType.MACHINE_GUN,WeaponType.LINEAR_FUSION_RIFLE).contains(type(gun));return SourceExpandedPerks.precisionConeBonus(gun,aim)+(!aim&&!alreadyNative&&has(gun,"",1866048759L,3118144663L)?2.7f:0);}
    public static float aimAssistCone(ItemStack gun){return SourceExpandedPerks.aimAssistCone(gun)*WeaponModEffects.assist(gun);}
    public static float flinch(net.minecraft.world.entity.player.Player p,ItemStack gun){int mod=RollEffects.state(gun).getInt("mod_flinch");return (mod>0?mod*.01f:1)*SourceExpandedPerks.flinch(gun)*(com.atlanticpho.destiny2mod.workshop.WeaponMods.active(gun,3159358855L)?.85f:WeaponModEffects.key(gun)==967505927L?.75f:1);}
    public static float visualShake(ItemStack gun){return SourceExpandedPerks.visualShake(gun);}
    public static float fireInterval(ItemStack gun){return SourceExpandedPerks.fireInterval(gun);}
    public static int reloadRounds(ItemStack gun,int base){return SourceExpandedPerks.reloadRounds(gun,base);}
    public static float grenadeImpact(ItemStack gun) {
        float scale=has(gun,"spike_grenades",3301904089L)?(GunDataAccess.ammoType(gun)==AmmoType.HEAVY?1.125f:1.1212f):1;
        if(has(gun,"",3796465595L,274905539L))scale*=1.1f;
        return scale*(has(gun,"sticky_grenades",3373736292L)?.15f:1);
    }
    public static float horizontalRecoil(ItemStack gun) {
        return (has(gun,"precision_frame",1636108362L,918679156L,1322370662L)?(type(gun)==WeaponType.FUSION_RIFLE?.9f:.8f):1)*SourceConditionalPerks.horizontalRecoil(gun)*WeaponModEffects.horizontal(gun);
    }
    public static boolean lightweight(ItemStack gun) {
        return has(gun,"lightweight_frame",1458010786L,2108556049L)||(type(gun)==WeaponType.GRENADE_LAUNCHER&&GunDataAccess.ammoType(gun)==AmmoType.SPECIAL&&has(gun,"micro_missile",3758615625L));
    }
    private static final net.minecraft.resources.ResourceLocation MOVE_ID=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","lightweight_perk");
    private static final net.minecraft.resources.ResourceLocation EXPANDED_MOVE_ID=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","source_movement_perks");
    private static void attributes(ServerPlayer p,ItemStack gun,CompoundTag s,long now,boolean held) {
        double reload=0,stability=0,handling=0,reloadTime=1,handlingTime=1;
        // Enhanced passive investments are already included by the socket curves.
        if(rapidHit(gun)&&s.getLong("rapid_until")>now) {
            int n=Math.clamp(s.getInt("rapid"),0,5);
            reload+=RAPID_RELOAD[n];stability+=RAPID_STABILITY[n];
            reloadTime*=RAPID_RELOAD_TIME[n];
        }
        if(held&&has(gun,"outlaw",1168162263L,1347741687L)&&s.getLong("outlaw_until")>now){reload+=70;reloadTime*=.9;}
        if(firefly(gun)&&s.getLong("firefly_until")>now)reload+=has(gun,"",1183436451L)?55:50;
        if(has(gun,"perpetual_motion",1428297954L,2014892510L)) {
            int n=s.getInt("motion");reload+=10*n;stability+=10*n;handling+=10*n;
        }
        int threat=held?s.getInt("threat"):0;
        if(has(gun,"threat_detector",4071163871L,494941759L)&&threat>0) {
            boolean enhanced=has(gun,"",494941759L);
            reload+=threat==1?(enhanced?19:18):(enhanced?63:60);
            stability+=threat==1?(enhanced?19:15):(enhanced?44:40);
            handling+=threat==1?(enhanced?28:25):100;handlingTime*=threat==1?.9:.81;
        }
        handling+=SourcePerkEffects.stat(gun,s,now,"943549884");stability+=SourcePerkEffects.stat(gun,s,now,"155624089");reload+=SourcePerkEffects.stat(gun,s,now,"4188031367");
        handling+=SourceConditionalPerks.stat(gun,s,"943549884");stability+=SourceConditionalPerks.stat(gun,s,"155624089");
        handling+=SourceExpandedPerks.stat(gun,s,now,"943549884");stability+=SourceExpandedPerks.stat(gun,s,now,"155624089");reload+=SourceExpandedPerks.stat(gun,s,now,"4188031367");
        // MC investment bonuses. Rebuild from the active wall at every
        // normal stat update and shot capture, without modifying static rolls.
        boolean rally=held&&com.atlanticpho.destiny2mod.ability.BarricadeEntity.rallyCover(p);
        if(rally){stability+=20;reload+=30;}
        if(held){
            stability+=com.atlanticpho.destiny2mod.ability.ArcPassives.weaponBonus(p,false);
            reload+=com.atlanticpho.destiny2mod.ability.ArcPassives.weaponBonus(p,true);
            reload+=com.atlanticpho.destiny2mod.ability.SolarPassives.reload(p);
            handling+=com.atlanticpho.destiny2mod.ability.StasisPassives.handling(p);
            if(!p.onGround())stability+=com.atlanticpho.destiny2mod.ability.SolarPassives.airborne(p);
        }
        reloadTime*=SourcePerkEffects.reloadScalar(gun,s,now);
        s.putDouble("stat_943549884",handling);s.putDouble("stat_155624089",stability);s.putDouble("stat_4188031367",reload);
        s.putDouble("stat_1931675084",SourceConditionalPerks.stat(gun,s,"1931675084"));
        s.putDouble("stat_2961396640",SourceConditionalPerks.stat(gun,s,"2961396640"));
        s.putDouble("stat_1345609583",(s.getBoolean("aim")&&has(gun,"moving_target",588594999L,2717805783L)?(has(gun,"",2717805783L)?11:10):0)
                +SourceConditionalPerks.stat(gun,s,"1345609583")+SourceExpandedPerks.stat(gun,s,now,"1345609583"));
        s.putDouble("stat_1240592695",(rally?15:0)+(s.getBoolean("aim")&&has(gun,"rangefinder",2846385770L,509594246L)?10:0)+SourceExpandedPerks.stat(gun,s,now,"1240592695"));
        s.putDouble("stat_2714457168",SourceExpandedPerks.stat(gun,s,now,"2714457168"));
        s.putDouble("stat_2715839340",SourceExpandedPerks.stat(gun,s,now,"2715839340"));
        s.putDouble("time_reload",reloadTime);s.putDouble("time_aim",handlingTime);s.putDouble("time_draw",handlingTime);s.putDouble("time_put_away",handlingTime);
    }
    // Movement comes from authoritative horizontal displacement, including while stowed.
    public static void motion(ItemStack gun,CompoundTag s,long now,double distance){
        if(!has(gun,"perpetual_motion",1428297954L,2014892510L))return;
        if(distance>=.1&&distance<5){
            if(!s.contains("moving_since"))s.putLong("moving_since",now);
            s.putLong("moving_last",now);
            long elapsed=now-s.getLong("moving_since");
            s.putInt("motion",elapsed>=(has(gun,"",2014892510L)?180:200)?2:elapsed>=40?1:0);
        }else if(!s.contains("moving_last")||now-s.getLong("moving_last")>=10){
            s.remove("moving_since");s.remove("moving_last");s.remove("motion");
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var carried=AmmoEconomy.carriedWeapons(p);
        com.atlanticpho.destiny2mod.combat.HeatWeapons.tick(p,carried);
        com.atlanticpho.destiny2mod.combat.RenegadesExotics.charge(p,carried);
        if(!p.isAlive()||p.isSpectator()){WeaponPerkEvents.clear(p);clear(p,carried);return;}
        long now=p.level().getGameTime();var tag=p.getPersistentData();
        double distance=tag.contains("perk_x")?Math.hypot(p.getX()-tag.getDouble("perk_x"),p.getZ()-tag.getDouble("perk_z")):0;
        tag.putDouble("perk_x",p.getX());tag.putDouble("perk_z",p.getZ());
        var speed=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(speed!=null) {
            boolean forward=p.getDeltaMovement().dot(p.getLookAngle())>0;
            boolean active=lightweight(p.getMainHandItem())&&forward;
            if(active&&speed.getModifier(MOVE_ID)==null)speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(MOVE_ID,.0625,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else if(!active)speed.removeModifier(MOVE_ID);
        }
        WeaponModEffects.movement(p);
        var kit=com.atlanticpho.destiny2mod.ability.ArmorModEvents.loadout(p);
        int threats=-1;
        for(var gun:carried) {
            if(gun.get(ModDataComponents.WEAPON_PERK_DATA.get())==null)continue;
            boolean held=gun==p.getMainHandItem();var s=state(gun);
            boolean aim=held&&com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5;
            s.putBoolean("aim",aim);
            s.putDouble("stat_1240592695",aim&&has(gun,"rangefinder",2846385770L,509594246L)?10:0);
            if(!held){s.remove("outlaw_until");s.remove("kill_ready");s.remove("kill_until");s.remove("multi_ready");s.remove("multi_until");s.remove("multi_kills");}
            motion(gun,s,now,distance);
            if(held&&has(gun,"threat_detector",4071163871L,494941759L)) {
                if(threats<0)threats=Math.min(2,p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(15),
                    e->e!=p&&e.isAlive()&&!e.isSpectator()&&!p.isAlliedTo(e)&&e.distanceToSqr(p)<=225&&(e instanceof Enemy||(e instanceof net.minecraft.world.entity.player.Player other&&p.canHarmPlayer(other)))).size());
                s.putInt("threat",threats);
            }else s.remove("threat");
            if(has(gun,"origin_gun_and_run",515704826L)) {
                if(s.getLong("run_until")<=now)s.putInt("run",0);
                int cap=GunDataAccess.magazineSize(gun);
                if(held&&p.isSprinting()&&gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)<cap) {
                    if(!s.contains("sprint_since"))s.putLong("sprint_since",now);
                    if(now-s.getLong("sprint_since")>=15&&now>=s.getLong("run_next")&&s.getInt("run")>0
                        &&refill(gun,(int)Math.ceil(cap*.25),cap)>0) {
                        s.putInt("run",s.getInt("run")-1);s.putInt("run_remember",s.getInt("run"));s.putLong("run_next",now+17);s.putLong("run_until",now+200);
                    }
                }else s.remove("sprint_since");
            }
            SourcePerkEffects.tick(p,gun,s,now,held);SourceConditionalPerks.tick(p,gun,s,now,held);SourceExpandedPerks.tick(p,gun,s,now,held);attributes(p,gun,s,now,held);
            com.atlanticpho.destiny2mod.ability.ArmorModEvents.weapon(p,kit,gun,s,held,now);
            WeaponModEffects.tick(p,gun,s,now,held);
            if(s.getBoolean("socket_jump"))s.putDouble("stat_1345609583",s.getDouble("stat_1345609583")+20);
            save(gun,s);
        }
        if(speed!=null){
            double bonus=SourceExpandedPerks.movementScalar(p,p.getMainHandItem())-1;var current=speed.getModifier(EXPANDED_MOVE_ID);
            if(current!=null&&Math.abs(current.amount()-bonus)>1e-9){speed.removeModifier(EXPANDED_MOVE_ID);current=null;}
            if(bonus>1e-9&&current==null)speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(EXPANDED_MOVE_ID,bonus,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else if(bonus<=1e-9)speed.removeModifier(EXPANDED_MOVE_ID);
        }
    }
    public static void clear(ServerPlayer p){clear(p,AmmoEconomy.carriedWeapons(p));}
    private static void clear(ServerPlayer p,java.util.List<ItemStack> carried){for(var gun:carried)gun.remove(ModDataComponents.PERK_ACTIVE.get());var speed=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);if(speed!=null){speed.removeModifier(MOVE_ID);speed.removeModifier(EXPANDED_MOVE_ID);}}
}
