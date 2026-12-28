package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Shared sword traits plus the Lament's fixed identity. Native source sweeps
 * stay intact; three independent MC damage instances share an accepted contact.
 * Native timing between instances remains unbound. */
public final class ExoticSwordEffects {
    private ExoticSwordEffects() {}
    public static boolean lament(ItemStack gun){return SharedPerkEffects.has(gun,"banshees_wail",2179914730L);}
    /** Banshee's Wail belongs to the active combo; releasing block alone does
     * not convert its finishing heavy into the unrevved source selector. */
    public static boolean revved(ItemStack gun,boolean guardRequested,double energy,boolean activeCombo) {
        if(!lament(gun))return guardRequested;
        return guardRequested||energy>0&&activeCombo&&SharedPerkEffects.state(gun).getInt("batch_lament_stacks")>0;
    }
    public static double energyCost(ItemStack gun,boolean guarded,boolean heavy,double capacity,double available) {
        return lament(gun)&&guarded?(heavy?available:capacity*.2):0;
    }
    public static void started(ItemStack gun,boolean guarded,boolean heavy,boolean continued,boolean powered) {
        var state=SourcePerkEffects.selected(gun);state.putBoolean("batch_sword_powered",powered);
        state.putBoolean("batch_lament_revved",lament(gun)&&guarded);state.putBoolean("batch_lament_heavy",heavy);
        state.putBoolean("batch_lament_continued",continued);
        int stacks=guarded?Math.max(1,state.getInt("batch_lament_stacks")):0;
        // Preserve the accepted Clarity-reference aggregate. The immutable
        // damage plan distributes the continuation bonus to its main hit only.
        double scale=guarded&&continued&&!heavy?1+.33*539/(539+135+135):1;
        if(guarded&&heavy)scale=stacks>=7?2.09:stacks>=4?1.54:1;
        state.putDouble("batch_lament_action_scale",scale);
        state.putInt("batch_lament_stacks",heavy||!guarded?0:stacks);
        gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    public static void idle(ItemStack gun,boolean guardHeld,double energy,double time,double lastCompleted,double reset) {
        if(!lament(gun))return;
        var state=SharedPerkEffects.state(gun);int stacks=state.getInt("batch_lament_stacks");
        int next=energy<=0?0:time-lastCompleted>reset?(guardHeld?1:0):guardHeld?Math.max(1,stacks):stacks;
        if(next!=stacks){state.putInt("batch_lament_stacks",next);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);}
    }
    public static void stopped(ItemStack gun) {
        if(!lament(gun))return;
        var state=SharedPerkEffects.state(gun);
        if(state.getInt("batch_lament_stacks")==0&&!state.getBoolean("batch_lament_revved"))return;
        state.putInt("batch_lament_stacks",0);state.putBoolean("batch_lament_revved",false);
        gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    public static float damage(ItemStack snapshot) {
        var state=SharedPerkEffects.state(snapshot);
        return lament(snapshot)&&state.contains("batch_lament_action_scale")?(float)state.getDouble("batch_lament_action_scale"):1;
    }
    /** Accepted-action snapshot only; holding block or a live stack count is
     * insufficient. Applies to MC shields; Champion consumers remain unbound. */
    public static boolean shieldPiercing(ItemStack snapshot) {
        return lament(snapshot) && SharedPerkEffects.state(snapshot).getBoolean("batch_lament_revved");
    }
    public static com.atlanticpho.destiny2mod.combat.SourceSwordDamageInstances instances(ItemStack snapshot) {
        var state=SharedPerkEffects.state(snapshot);
        return com.atlanticpho.destiny2mod.combat.SourceSwordDamageInstances.plan(
            lament(snapshot)&&state.getBoolean("batch_lament_revved"),state.getBoolean("batch_lament_heavy"),
            state.getBoolean("batch_lament_continued"),damage(snapshot));
    }
    /** Called once per accepted hurt, including the lethal instance. Rejected
     * or skipped instances cannot award stacks or healing. */
    public static void hit(ServerPlayer player,ShotContext shot) {
        var gun=shot.findWeapon(player);if(gun.isEmpty())return;
        var snapshot=SharedPerkEffects.state(shot.weaponSnapshot());
        if(lament(shot.weaponSnapshot())&&snapshot.getBoolean("batch_lament_revved")&&!snapshot.getBoolean("batch_lament_heavy")) {
            var state=SharedPerkEffects.state(gun);state.putInt("batch_lament_stacks",Math.min(9,Math.max(1,state.getInt("batch_lament_stacks"))+1));
            gun.set(ModDataComponents.PERK_ACTIVE.get(),state);shot.persistWeapon(player,gun);
        }
        if(SharedPerkEffects.has(shot.weaponSnapshot(),"revved_consumption",290014589L)) {
            // Healing uses current MC max health / Destiny's 200 reference HP,
            // independent of the user-selected weapon rarity damage multipliers.
            player.heal(player.getMaxHealth()*(7f/200));
        }
    }
    public static void kill(ServerPlayer player,ShotContext shot) {
        if(!SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_sword_powered")
                ||!SharedPerkEffects.has(shot.weaponSnapshot(),"tireless_blade",2590710093L,4183521337L))return;
        var gun=shot.findWeapon(player);if(gun.isEmpty())return;
        var state=SharedPerkEffects.state(gun);int kills=state.getInt("batch_tireless_kills");
        if((kills&1)!=0)AmmoEconomy.refundReserve(gun,1);
        state.putInt("batch_tireless_kills",kills+1);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);shot.persistWeapon(player,gun);
        // Enhanced's undocumented extra-ammo chance is deliberately not fabricated.
    }
}
