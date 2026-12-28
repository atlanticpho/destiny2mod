package com.atlanticpho.destiny2mod.perk;

import static com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shared conditional plug rules, not per-weapon templates. Current published
 * records: batch-perks/shared-followup-research.json (2026-10-08).
 * Unknown native cone growth and enhanced Sympathetic duration are not invented. */
public final class SourceConditionalPerks {
    private SourceConditionalPerks(){}
    private static void save(ItemStack gun,CompoundTag state){gun.set(ModDataComponents.PERK_ACTIVE.get(),state);}
    private static boolean same(ItemStack gun,ShotContext shot){return TraitEffects.sameSelection(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()));}
    public static void tick(ServerPlayer player,ItemStack gun,CompoundTag state,long now,boolean held) {
        state.putBoolean("batch_crouched",held&&player.isCrouching());
        state.putBoolean("batch_hip_firing",held&&com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getSynAimingProgress()<=.5f);
        if(!held) {
            state.remove("batch_tally");state.remove("batch_fury_precision");state.remove("batch_duelist");
        }
        if(has(gun,1771339417L,395388285L)) {
            int allies=0;
            if(held)for(var other:player.serverLevel().players()){
                if(other!=player&&other.isAlive()&&!other.isSpectator()&&other.distanceToSqr(player)<=225
                    &&(player.isAlliedTo(other)||!player.canHarmPlayer(other)||!player.getServer().isPvpAllowed())&&++allies==2)break;
            }
            state.putBoolean("batch_firing_line",allies>=2);
        }
    }
    public static double stat(ItemStack gun,CompoundTag state,String stat) {
        double result=0;
        if(state.getBoolean("batch_hip_firing")&&has(gun,1866048759L,3118144663L))
            result+=stat.equals("155624089")?25:stat.equals("1345609583")?15:0;
        if(has(gun,280464955L,3920370755L)&&state.getBoolean("batch_crouched")) {
            int value=stat.equals("943549884")?(has(gun,3920370755L)?35:30):stat.equals("155624089")?(has(gun,3920370755L)?25:20):0;
            result+=SharedPerkEffects.type(gun)==WeaponType.FUSION_RIFLE?Math.ceil(value*.5):value;
        }
        if(stat.equals("943549884")&&has(gun,395388285L)&&state.getBoolean("batch_firing_line"))result+=10;
        if(has(gun,3705817207L,1646437399L)&&state.getBoolean("batch_duelist")
                &&(stat.equals("155624089")||stat.equals("1931675084")||stat.equals("2961396640")))result+=has(gun,1646437399L)?65:60;
        // Sympathetic's passive +20 is already part of NativePerkStats investments.
        return result;
    }
    public static float accuracy(Player player,ItemStack gun) {
        float result=player.isCrouching()&&has(gun,280464955L,3920370755L)?SharedPerkEffects.type(gun)==WeaponType.FUSION_RIFLE?.8f:.6f:1;
        if(has(gun,1866048759L,3118144663L)
                &&com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getSynAimingProgress()<=.5f)result*=.7f;
        return result;
    }
    /** Published hip-fire damage falloff distance, captured with the fired item.
     * Precision aim cone and aim-assist falloff need distinct native consumers;
     * increasing MC hitbox tolerance is not a substitute for either one. */
    public static float rangeScalar(ItemStack gun) {
        float expanded=SourceExpandedPerks.range(gun);
        if(!has(gun,1866048759L,3118144663L)||!RollEffects.state(gun).getBoolean("batch_hip_firing"))return expanded;
        var type=SharedPerkEffects.type(gun);
        // Fan Fire is the source intrinsic identity of The Last Word.
        return type==WeaponType.SHOTGUN||type==WeaponType.SNIPER_RIFLE||type==WeaponType.FUSION_RIFLE
                ||has(gun,2770223582L)?expanded:1.2f*expanded;
    }
    public static float horizontalRecoil(ItemStack gun) {
        return RollEffects.state(gun).getBoolean("batch_crouched")&&has(gun,280464955L,3920370755L)?SharedPerkEffects.type(gun)==WeaponType.FUSION_RIFLE?.6f:.2f:1;
    }
    /** Target-dependent damage is evaluated from the captured shot, never the live gun. */
    public static float damage(ShotContext shot,LivingEntity target,boolean precision,long now) {
        var gun=shot.weaponSnapshot();var state=RollEffects.state(gun);float result=1;
        if(has(gun,557221067L,2782457288L,2896748467L))result*=1+Math.clamp(state.getInt("batch_tally"),0,3)*(target instanceof Player?.05f:.1f);
        boolean secondary=state.getBoolean("batch_exotic_secondary")||state.getBoolean("batch_perk_splash");
        if(!secondary&&has(gun,2896038713L,2402480669L)&&state.getLong("batch_fury_until")>now)result*=1.25f;
        if(!secondary&&precision&&has(gun,1771339417L,395388285L)&&state.getBoolean("batch_firing_line"))result*=1.2f;
        return result;
    }
    public static void hit(ServerPlayer player,ShotContext shot,boolean precision) {
        if(!precision||RollEffects.state(shot.weaponSnapshot()).getBoolean("batch_exotic_secondary"))return;
        var gun=shot.findWeapon(player);if(gun.isEmpty()||!same(gun,shot))return;
        boolean fourth=has(gun,1354429876L,848860060L),triple=has(gun,3400784728L,573122728L);
        boolean fury=shot.isHeldBy(player)&&has(gun,2896038713L,2402480669L);
        if(!fourth&&!triple&&!fury)return;
        var state=SourcePerkEffects.selected(gun);long now=player.level().getGameTime();
        if(fourth)precisionReturn(gun,state,now,"fourth",has(gun,848860060L)?60:40,4,2);
        if(triple)precisionReturn(gun,state,now,"triple",has(gun,573122728L)?60:40,3,1);
        if(fury){
            int hits=state.getInt("batch_fury_precision")+1;
            if(hits>=Math.max(1,(int)Math.ceil(GunDataAccess.magazineSize(gun)*.35))) {
                state.putLong("batch_fury_until",now+(has(gun,2402480669L)?240:220));hits=0;
            }
            state.putInt("batch_fury_precision",hits);
        }
        save(gun,state);shot.persistWeapon(player,gun);
    }
    private static void precisionReturn(ItemStack gun,CompoundTag state,long now,String kind,int window,int threshold,int amount) {
        String count="batch_"+kind+"_hits",last="batch_"+kind+"_last";
        int hits=state.contains(last)&&now-state.getLong(last)<=window?state.getInt(count)+1:1;
        if(hits>=threshold) {
            int cap=GunDataAccess.magazineSize(gun),current=gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
            // These two traits explicitly create ammunition, unlike ordinary
            // reloads/holster traits that transfer their own finite reserves.
            if(current<cap)gun.set(ModDataComponents.GUN_AMMO.get(),Math.min(cap,current+amount));hits=0;
        }
        state.putInt(count,hits);state.putLong(last,now);
    }
    public static void kill(ServerPlayer player,ShotContext shot) {
        var gun=shot.findWeapon(player);if(gun.isEmpty()||!same(gun,shot))return;
        boolean held=shot.isHeldBy(player);
        boolean tally=held&&has(gun,557221067L,2782457288L,2896748467L);
        boolean duelist=held&&has(gun,3705817207L,1646437399L)&&SharedPerkEffects.type(gun)==WeaponType.SWORD;
        boolean sympathetic=has(gun,3350417888L,1537607344L);
        if(tally||duelist||sympathetic){
            var state=SourcePerkEffects.selected(gun);
            if(tally)state.putInt("batch_tally",Math.min(3,state.getInt("batch_tally")+1));
            if(duelist)state.putBoolean("batch_duelist",true);
            if(sympathetic)state.putLong("batch_sympathetic_until",player.level().getGameTime()+72);
            save(gun,state);shot.persistWeapon(player,gun);
        }
        if(has(gun,2726471870L,1172413778L)) {
            var type=SharedPerkEffects.type(gun);boolean special=type==WeaponType.SNIPER_RIFLE||type==WeaponType.SHOTGUN||type==WeaponType.FUSION_RIFLE;
            double percent=has(gun,1172413778L)?special?.02:.0133:special?.015:.01;
            var data=player.getPersistentData();double exact=com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE*percent+data.getDouble("d2_perk_thresh_fraction");
            int amount=(int)Math.floor(exact+1e-10),value=Math.min(com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE,player.getData(ModAttachmentTypes.SUPER_CHARGE.get())+amount);
            player.setData(ModAttachmentTypes.SUPER_CHARGE.get(),value);data.putDouble("d2_perk_thresh_fraction",value==com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE?0:exact-amount);
            com.atlanticpho.destiny2mod.ability.FistsAbilities.sync(player);
        }
    }
    /** Only the real completed-reload hook calls this; auto-loading is not a reload. */
    public static void reloaded(ServerPlayer player,ItemStack gun) {
        var state=SourcePerkEffects.selected(gun);long now=player.level().getGameTime();
        state.remove("batch_tally");state.remove("batch_fury_precision");
        if(has(gun,3350417888L,1537607344L)&&state.getLong("batch_sympathetic_until")>now) {
            for(var other:AmmoEconomy.carriedWeapons(player))if(other!=gun&&other!=player.getMainHandItem()) {
                int cap=GunDataAccess.magazineSize(other);SharedPerkEffects.refill(other,cap,cap);
            }
            state.remove("batch_sympathetic_until");
        }
        save(gun,state);
    }
}
