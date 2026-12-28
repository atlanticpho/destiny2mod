package com.atlanticpho.destiny2mod.perk;

import static com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import com.atlanticpho.destiny2mod.difficulty.EnemyRank;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Shared plug rules, independent of a weapon's name or exported mesh.
 * Numbers: current Clarity records captured in batch-perks/perk-research.json.
 * Ability fractions use this MOD's existing single-charge cooldown units; native
 * Destiny ability chunk scalars and untyped vanilla ability kills are not inferred. */
@EventBusSubscriber(modid="destiny2mod")
public final class SourcePerkEffects {
    private static final int[] CHARGED_STABILITY={0,5,15,25};
    private static final int[] CHARGED_HANDLING={0,5,25,60};
    private static final int[] CHARGED_RELOAD={0,10,25,60};
    private static final int[] ENHANCED_FEEDING_RELOAD={0,13,55,65,85,100};
    private static final int[] FEEDING_RELOAD={0,8,50,60,75,100};
    private static final double[] FEEDING_TIME={1,.975,.9,.87,.84,.8};
    private SourcePerkEffects() {}
    private static void save(ItemStack gun,CompoundTag state) {gun.set(ModDataComponents.PERK_ACTIVE.get(),state);}
    /** Changing selected plugs cannot transfer the previous selection's accumulated buffs. */
    public static CompoundTag selected(ItemStack gun) {
        var state=SharedPerkEffects.state(gun);
        select(gun,state);
        return state;
    }
    private static void select(ItemStack gun,CompoundTag state){
        String selection=TraitEffects.selectionText(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()));
        if(!selection.equals(state.getString("batch_selection"))) {
            state.getAllKeys().removeIf(key->key.startsWith("batch_"));
            state.putString("batch_selection",selection);
        }
    }
    private static boolean same(ItemStack gun,ShotContext shot) {
        return TraitEffects.sameSelection(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),
            shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()));
    }
    /** Accepted firing commits the next-shot charge before ShotContext captures its immutable copy. */
    public static void fired(ServerPlayer player,ItemStack gun) {
        if(!has(gun,1523832109L,461595545L,469285294L,3335686050L))return;
        var state=selected(gun);long now=player.level().getGameTime();
        state.putLong("batch_fired",now);state.putLong("batch_reconstruction_next",now+reconstructionTicks(gun));
        state.putInt("batch_recombination_shot",state.getInt("batch_recombination"));
        state.putInt("batch_recombination",0);save(gun,state);
    }
    public static int reconstructionTicks(ItemStack gun) {return has(gun,461595545L)?110:120;}
    public static int autoLoadingTicks(ItemStack gun) {return has(gun,3528046508L)?66:70;}
    public static void tick(ServerPlayer player,ItemStack gun,CompoundTag state,long now,boolean held) {
        select(gun,state);
        boolean reloading=held&&player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>now;
        if(held)state.remove("batch_stowed");
        else if(has(gun,3300816228L,3528046508L)){
            if(!state.contains("batch_stowed")&&(!state.contains("batch_x_held")||state.getBoolean("batch_x_held")))state.putLong("batch_stowed",now);
            else if(state.contains("batch_stowed")&&now-state.getLong("batch_stowed")>=autoLoadingTicks(gun)&&AmmoEconomy.count(gun)>0){
                int cap=GunDataAccess.magazineSize(gun);
                int loaded=gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
                if(loaded>=cap||loaded+SharedPerkEffects.refill(gun,cap,cap)>=cap)state.remove("batch_stowed");
            }
        }
        if(has(gun,1523832109L,461595545L)) {
            int interval=reconstructionTicks(gun);
            if(!state.contains("batch_reconstruction_next"))state.putLong("batch_reconstruction_next",now+interval);
            if(now>=state.getLong("batch_reconstruction_next")) {
                int cap=GunDataAccess.magazineSize(gun);
                if(!reloading)SharedPerkEffects.refill(gun,(int)Math.ceil(cap*.25),cap*2);
                state.putLong("batch_reconstruction_next",now+interval);
            }
        }
        if(has(gun,4104185692L,3007133316L)) {
            long last=player.getPersistentData().getLong("d2_perk_combat_last");
            long gap=has(gun,3007133316L)?110:100;
            boolean combat=player.getPersistentData().contains("d2_perk_combat_last")&&now-last<=gap;
            if(!combat)state.remove("batch_combat_since");
            else {
                if(!state.contains("batch_combat_since"))state.putLong("batch_combat_since",last);
                if(now-state.getLong("batch_combat_since")>=240)state.putLong("batch_frenzy_until",now+144);
            }
        }
        int charges=(player.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0?1:0)
            +(player.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0?1:0)
            +(player.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0?1:0);
        state.putInt("batch_charged_abilities",charges);
    }
    /** Added to original investment points by SharedPerkEffects before native curve evaluation. */
    public static double stat(ItemStack gun,CompoundTag state,long now,String stat) {
        double value=0;
        if(has(gun,3436462433L,2658083589L)) {
            int count=Math.clamp(state.getInt("batch_charged_abilities"),0,3);
            value+=switch(stat) {
                case "155624089"->CHARGED_STABILITY[count];
                case "943549884"->CHARGED_HANDLING[count];
                case "4188031367"->CHARGED_RELOAD[count];default->0;};
        }
        if(stat.equals("4188031367")&&has(gun,2779035018L,1171147302L)&&state.getLong("batch_feeding_until")>now) {
            int count=Math.clamp(state.getInt("batch_feeding"),0,5);
            value+=(has(gun,1171147302L)?ENHANCED_FEEDING_RELOAD:FEEDING_RELOAD)[count];
        }
        if(has(gun,4104185692L,3007133316L)&&state.getLong("batch_frenzy_until")>now
                &&(stat.equals("4188031367")||stat.equals("943549884")))value+=100;
        return value;
    }
    public static double reloadScalar(ItemStack gun,CompoundTag state,long now) {
        return has(gun,2779035018L,1171147302L)&&state.getLong("batch_feeding_until")>now
            ?FEEDING_TIME[Math.clamp(state.getInt("batch_feeding"),0,5)]:1;
    }
    public static float damage(ItemStack gun,long now) {
        var state=RollEffects.state(gun);
        float scale=has(gun,4104185692L,3007133316L)&&state.getLong("batch_frenzy_until")>now?1.15f:1;
        if(has(gun,4049631843L,859780267L)&&state.getLong("batch_one_for_all_until")>now)scale*=1.35f;
        return scale;
    }
    public static void kill(ServerPlayer player,ShotContext shot) {
        var original=shot.findWeapon(player);long now=player.level().getGameTime();
        if(!original.isEmpty()&&same(original,shot)&&has(original,2779035018L,1171147302L)) {
            var state=selected(original);
            int count=state.getLong("batch_feeding_until")>now?state.getInt("batch_feeding"):0;
            state.putInt("batch_feeding",Math.min(5,count+1));state.putLong("batch_feeding_until",now+70);
            save(original,state);shot.persistWeapon(player,original);
        }
        if(!original.isEmpty()&&same(original,shot)&&has(original,3592538738L,2675361166L)) {
            int uncharged=(player.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0?1:0)
                +(player.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0?1:0)
                +(player.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0?1:0);
            if(uncharged>0)abilityEnergy(player,(has(original,2675361166L)?.09:.08)/uncharged,true);
        }
        if(GunDataAccess.element(shot.weaponSnapshot())!=WeaponElement.KINETIC)for(var gun:AmmoEconomy.carriedWeapons(player)) {
            if(!has(gun,469285294L,3335686050L))continue;
            var state=selected(gun);int cap=has(gun,3335686050L)?8:10;
            state.putInt("batch_recombination",Math.min(cap,state.getInt("batch_recombination")+1));save(gun,state);
        }
    }
    public static void hit(ServerPlayer player,ShotContext shot){hit(player,shot,null);}
    public static void hit(ServerPlayer player,ShotContext shot,LivingEntity target) {
        var gun=shot.weaponSnapshot();
        if(target!=null&&has(gun,4049631843L,859780267L)) {
            var original=shot.findWeapon(player);long now=player.level().getGameTime();
            if(!original.isEmpty()&&same(original,shot)) {
                var state=selected(original);
                if(state.getLong("batch_one_for_all_until")<=now) {
                    var targets=state.getLong("batch_one_for_all_window")>now?state.getCompound("batch_one_for_all_targets"):new CompoundTag();
                    targets.putBoolean(target.getUUID().toString(),true);state.putLong("batch_one_for_all_window",now+60);
                    if(targets.size()>=3){state.putLong("batch_one_for_all_until",now+(has(gun,859780267L)?220:200));targets=new CompoundTag();}
                    state.put("batch_one_for_all_targets",targets);save(original,state);shot.persistWeapon(player,original);
                }
            }
        }
        if(target!=null&&!(target instanceof Player)&&EnemyAttachmentTypes.getRank(target)==EnemyRank.MINOR&&has(gun,3201496230L,1545231802L)) {
            var original=shot.findWeapon(player);
            if(!original.isEmpty()&&same(original,shot)) {
                var state=selected(original);state.putInt("batch_redirection",Math.min(30,state.getInt("batch_redirection")+2));
                save(original,state);shot.persistWeapon(player,original);
            }
        }
        if(!has(gun,766321425L,1501421141L))return;
        double fraction=switch(SharedPerkEffects.type(gun)) {
            case SCOUT_RIFLE->.0035;case HAND_CANNON->.0045;case MACHINE_GUN->.004;
            case SHOTGUN->.0085;case SNIPER_RIFLE->.015;case SWORD->.02;default->0;};
        if(fraction>0)abilityEnergy(player,fraction,SharedPerkEffects.type(gun)!=WeaponType.SWORD);
    }
    private static void abilityEnergy(ServerPlayer player,double fraction,boolean melee) {
        reduce(player,"grenade",ModAttachmentTypes.GRENADE_COOLDOWN.get(),com.atlanticpho.destiny2mod.ability.ArcLoadout.grenade(player).cooldown,fraction);
        if(melee)reduce(player,"melee",ModAttachmentTypes.MELEE_COOLDOWN.get(),com.atlanticpho.destiny2mod.ability.ArcAbilityRules.MELEE_COOLDOWN,fraction);
        int total=player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER
            ?(com.atlanticpho.destiny2mod.ability.ArcClassAbilities.choice(player,"class")==0?360:440)
            :player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK?900
            :player.getData(ModAttachmentTypes.THRUSTER.get())?com.atlanticpho.destiny2mod.ability.ArcMobilityRules.THRUST_COOLDOWN
            :com.atlanticpho.destiny2mod.ability.AbilityRules.COOLDOWN;
        reduce(player,"class",ModAttachmentTypes.ABILITY_COOLDOWN.get(),total,fraction);
        com.atlanticpho.destiny2mod.ability.GuardianAbilities.sync(player);
    }
    private static void reduce(ServerPlayer player,String slot,net.neoforged.neoforge.attachment.AttachmentType<Integer> key,int total,double fraction) {
        int current=player.getData(key);if(current<=0)return;
        var tag=player.getPersistentData();String carryKey="d2_perk_energy_fraction_"+slot;
        double exact=total*fraction*SourceAbilityEnergy.scalar(player,slot)+tag.getDouble(carryKey);int amount=(int)Math.floor(exact+1e-10);
        int result=Math.max(0,current-amount);player.setData(key,result);
        tag.putDouble(carryKey,result==0?0:exact-amount);
    }
    @SubscribeEvent public static void combat(LivingDamageEvent.Post event) {
        if(event.getNewDamage()<=0||!(event.getSource().getEntity() instanceof LivingEntity attacker)||attacker==event.getEntity())return;
        long now=event.getEntity().level().getGameTime();
        if(attacker instanceof ServerPlayer player)player.getPersistentData().putLong("d2_perk_combat_last",now);
        if(event.getEntity() instanceof ServerPlayer player)player.getPersistentData().putLong("d2_perk_combat_last",now);
    }
    /** Target-specific perks are evaluated after the projectile has retained its actual shot snapshot. */
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent event) {
        if(event.isCanceled()||!(event.getSource() instanceof ShotContext.GunDamageSource source))return;
        var shot=source.shot();var gun=shot.weaponSnapshot();var target=event.getEntity();float scale=SourceConditionalPerks.damage(shot,target,
            ExoticWeaponEffects.precision(shot,target,source.precision()),target.level().getGameTime());
        scale*=SourceExpandedPerks.damage(shot,target,ExoticWeaponEffects.precision(shot,target,source.precision()),target.level().getGameTime(),source.explosiveFraction());
        if(RollEffects.state(gun).getBoolean("time_slip_projectile")&&target instanceof Player)scale*=10.2f/49.1f;
        if(has(gun,1546637391L,3418165135L)) {
            var rank=EnemyAttachmentTypes.getRank(target);
            boolean superPlayer=target instanceof ServerPlayer player&&player.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0;
            if(superPlayer||!(target instanceof Player)&&(rank==EnemyRank.ULTRA||rank==EnemyRank.BOSS)) {
                scale*=1+switch(GunDataAccess.ammoType(gun)) {
                    case PRIMARY->superPlayer?.60f:.20f;case SPECIAL->superPlayer?.20f:.15f;case HEAVY->superPlayer?.20f:.10f;};
            }
        }
        if(has(gun,469285294L,3335686050L)) {
            int count=RollEffects.state(gun).getInt("batch_recombination_shot");
            scale*=1+count*(has(gun,3335686050L)?(target instanceof Player?.0625f:.125f):(target instanceof Player?.05f:.1f));
        }
        if(!(target instanceof Player)&&EnemyAttachmentTypes.getRank(target)!=EnemyRank.MINOR&&has(gun,3201496230L,1545231802L)
                &&source.getEntity() instanceof ServerPlayer player) {
            var original=shot.findWeapon(player);
            if(!original.isEmpty()&&same(original,shot)) {
                var state=selected(original);int spent=Math.min(state.getInt("batch_redirection"),has(gun,1545231802L)?2:3);
                scale*=1+spent*(has(gun,1545231802L)?.5f:.33f);state.putInt("batch_redirection",state.getInt("batch_redirection")-spent);
                save(original,state);shot.persistWeapon(player,original);
            }
        }
        if(scale!=1)event.setAmount(event.getAmount()*scale);
    }
}
