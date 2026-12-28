package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.event.WeaponAmmoPickupEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.*;
import java.util.*;
import com.atlanticpho.destiny2mod.ability.ArmorModEvents;

/** Magazines and reserves belong to the actual weapon stack. No player-wide pool. */
@EventBusSubscriber(modid="destiny2mod")
public final class AmmoEconomy {
    public static boolean infinite(AmmoType type){return type==AmmoType.PRIMARY;}
    public static int cap(ItemStack weapon){return WeaponReserveRules.forWeapon(weapon).capacity();}
    public static int count(ItemStack weapon){
        if(!(weapon.getItem() instanceof GunItem))return 0;
        return infinite(GunDataAccess.ammoType(weapon))?Integer.MAX_VALUE:Math.max(0,weapon.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0));
    }
    public static int addReserve(ItemStack weapon,int amount){
        if(!(weapon.getItem() instanceof GunItem)||infinite(GunDataAccess.ammoType(weapon)))return 0;
        int current=count(weapon),added=Math.min(Math.max(0,amount),Math.max(0,cap(weapon)-current));
        if(added>0)weapon.set(ModDataComponents.GUN_RESERVE.get(),current+added);
        return added;
    }
    /** Only returns already loaded rounds after a capacity reduction. Temporary excess is
     * preserved and spent first; pickups cannot increase it until below the normal cap. */
    public static void refundReserve(ItemStack weapon,int amount){
        if(weapon.getItem() instanceof GunItem&&!infinite(GunDataAccess.ammoType(weapon))&&amount>0)
            weapon.set(ModDataComponents.GUN_RESERVE.get(),(int)Math.min(Integer.MAX_VALUE,(long)count(weapon)+amount));
    }
    public static int consume(ItemStack weapon,int requested){
        if(!(weapon.getItem() instanceof GunItem)||requested<=0)return 0;
        if(infinite(GunDataAccess.ammoType(weapon)))return requested;
        int current=count(weapon),taken=Math.min(current,requested);
        if(taken>0)weapon.set(ModDataComponents.GUN_RESERVE.get(),current-taken);
        return taken;
    }
    /** Vanilla inventory includes hotbar, main storage, armor slots and offhand. Containers
     * inside stacks and external chests are deliberately not traversed. Identity, not gun ID,
     * prevents counting the selected main-hand slot twice without merging identical guns. */
    public static List<ItemStack> carriedWeapons(ServerPlayer player){
        var result=new ArrayList<ItemStack>();var seen=Collections.newSetFromMap(new IdentityHashMap<ItemStack,Boolean>());
        for(int i=0;i<player.getInventory().getContainerSize();i++){
            var stack=player.getInventory().getItem(i);
            if(stack.getItem() instanceof GunItem&&seen.add(stack))result.add(stack);
        }
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).ifPresent(handler->{
            handler.getCurios().forEach((name,slots)->{
                for(int i=0;i<slots.getStacks().getSlots();i++){
                    var stack=slots.getStacks().getStackInSlot(i);
                    if(handler.isSlotActive(name,i)&&stack.getItem() instanceof GunItem&&seen.add(stack))result.add(stack);
                }
            });
        });
        return result;
    }
    public static boolean pickup(ServerPlayer player,AmmoType type,float strength){
        if(player.isSpectator()||!player.isAlive()||type==AmmoType.PRIMARY||!Float.isFinite(strength)||strength<=0)return false;
        boolean changed=false;
        var weapons=carriedWeapons(player);
        var legs=ArmorModEvents.legs(player);
        for(var weapon:weapons){
            if(GunDataAccess.ammoType(weapon)!=type)continue;
            var profile=WeaponReserveRules.forWeapon(weapon);
            int amount=Math.max(0,Math.round(profile.pickup()*strength));
            if(amount>0) amount+=ArmorModEvents.scavenger(player,legs,weapon,profile.capacity());
            var event=new WeaponAmmoPickupEvent(player,weapon,type,amount);NeoForge.EVENT_BUS.post(event);
            changed|=addReserve(weapon,event.getAmount())>0;
        }
        // An active Payday weapon can benefit even when special/heavy reserves are full.
        changed|=GunItem.paydayRefill(player,player.getMainHandItem());
        changed|=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.ammoPickup(weapons);
        changed|=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.ammoPickup(weapons,type);
        if(changed){com.atlanticpho.destiny2mod.perk.RollEffects.collected(player,type);player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();if(player.containerMenu!=player.inventoryMenu)player.containerMenu.broadcastChanges();}
        return changed;
    }
    // Only the bonus needs attribution. Keep no shots, inventories or entity
    // references alive between damage and death. One contribution per attacker.
    private static final Map<net.minecraft.world.entity.LivingEntity,Map<ServerPlayer,Integer>> ASSISTS=new WeakHashMap<>();
    private record PendingDrop(LivingDropsEvent event,int credit,Map<ServerPlayer,Integer> assists){}
    @SubscribeEvent public static void engagement(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event){
        var mob=event.getEntity();
        // Check health BEFORE the hit. Overkill damage cannot tell us the old health.
        if(mob instanceof Enemy&&!mob.level().isClientSide()&&mob.getHealth()>=mob.getMaxHealth())ASSISTS.remove(mob);
    }
    @SubscribeEvent public static void damage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event){
        var mob=event.getEntity();
        if(!(mob instanceof Enemy)||mob.level().isClientSide()||event.getNewDamage()<=0)return;
        if(!mob.isAlive()||!(event.getSource() instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource source)
                ||!(source.getEntity() instanceof ServerPlayer p)||!source.shot().shooterId().equals(p.getUUID())
                ||p.isAlliedTo(mob)||p.isSpectator())return;
        int points=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.ammoGeneration(source.shot().weaponSnapshot());
        if(points>0)ASSISTS.computeIfAbsent(mob,key->new WeakHashMap<>()).put(p,points);
    }
    @SubscribeEvent public static void removed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
        if(!e.getLevel().isClientSide()&&e.getEntity() instanceof Enemy)ASSISTS.remove(e.getEntity());
    }
    private static int progress(ServerPlayer player,int points){
        if(points<=0)return 0;
        var tag=player.getPersistentData();
        int total=tag.getInt("d2_ammo_generation_progress")+points;
        tag.putInt("d2_ammo_generation_progress",total%100);
        return total/100;
    }
    private static final List<PendingDrop> PENDING=new ArrayList<>();
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent event){
        if(event.getEntity().level().isClientSide())return;
        var assists=ASSISTS.remove(event.getEntity());
        if(event.isCanceled())return;
        if(event.getEntity() instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
            &&!com.atlanticpho.destiny2mod.enemy.walker.WalkerRewards.allowsSharedRewards(walker,event.getSource()))return;
        if(event.getSource().getEntity() instanceof ServerPlayer player&&event.getEntity() instanceof Enemy&&!player.isAlliedTo(event.getEntity())){
            // One extra kill of progress, not a second roll or an unconditional item.
            int credit=com.atlanticpho.destiny2mod.ability.ArcClassAbilities.grantsAmmoCredit(player,event.getEntity())?2:1;
            if(assists!=null)assists.remove(player);
            PENDING.add(new PendingDrop(event,credit+com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.ammoCredit(player),
                    assists==null?Map.of():Map.copyOf(assists)));
        }
    }
    // An ammo entity cannot be inserted into the ItemEntity drop collection. Defer until
    // dispatch finishes so cancellation by another listener still suppresses ammo rewards.
    @SubscribeEvent public static void flush(ServerTickEvent.Post tick){
        var iterator=PENDING.iterator();
        while(iterator.hasNext()){
            var pending=iterator.next();var event=pending.event();if(event.getEntity().getServer()!=tick.getServer())continue;iterator.remove();
            if(event.isCanceled()||!event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))continue;
            var mob=event.getEntity();
            for(var entry:pending.assists().entrySet()){
                var helper=entry.getKey();
                if(!helper.isAlive()||helper.isRemoved()||helper.isSpectator()||helper.level()!=mob.level()
                        ||helper.isAlliedTo(mob)||carriedWeapons(helper).isEmpty())continue;
                int extra=progress(helper,entry.getValue());
                if(extra>0)award(helper,mob,extra,false);
            }
            var player=(ServerPlayer)event.getSource().getEntity();if(carriedWeapons(player).isEmpty())continue;
            int credit=pending.credit();
            // MC progress units. Apply once per accepted drop event, using the firing roll.
            if(event.getSource() instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource source){
                int points=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.ammoGeneration(source.shot().weaponSnapshot());
                credit+=progress(player,points);
            }
            award(player,mob,credit,true);
        }
    }
    // Assists apply the perk bonus to the existing meters without a second
    // random drop roll or an additional base kill.
    // Keep fractional credit separate. Neither a random drop nor progress
    // on the other meter should become an extra full kill.
    private static int adjustedCredit(ServerPlayer player,int credit,AmmoType type,String carry){
        int percent=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.impromptuPercent(player,type);
        percent+=ArmorModEvents.finder(player,type==AmmoType.HEAVY);
        if(percent==0)return credit;
        var tag=player.getPersistentData();
        int points=tag.getInt(carry)+credit*percent;
        tag.putInt(carry,points%100);
        return credit+points/100;
    }
    private static void award(ServerPlayer player,net.minecraft.world.entity.LivingEntity mob,int credit,boolean roll){
        var tag=player.getPersistentData();
        int green=tag.getInt("d2_special_drought")+adjustedCredit(player,credit,AmmoType.SPECIAL,"d2_special_carry");
        int purple=tag.getInt("d2_heavy_drought")+adjustedCredit(player,credit,AmmoType.HEAVY,"d2_heavy_carry");
        boolean special=green>=6||(roll&&player.getRandom().nextFloat()<.20f),heavy=purple>=18||(roll&&player.getRandom().nextFloat()<.05f);
        boolean givenSpecial=special&&AmmoPickupEntity.spawn(mob.level(),mob.position().add(0,.2,0),AmmoType.SPECIAL,1);
        boolean givenHeavy=heavy&&AmmoPickupEntity.spawn(mob.level(),mob.position().add(0,.2,0),AmmoType.HEAVY,1);
        tag.putInt("d2_special_drought",givenSpecial?0:green);
        tag.putInt("d2_heavy_drought",givenHeavy?0:purple);
        if(givenSpecial&&green>=6)scout(player,mob,AmmoType.SPECIAL);
        if(givenHeavy&&purple>=18)scout(player,mob,AmmoType.HEAVY);
    }
    private static void scout(ServerPlayer owner,net.minecraft.world.entity.LivingEntity target,AmmoType type){
        int copies=ArmorModEvents.scout(owner,type==AmmoType.HEAVY);
        if(copies==0)return;
        for(var p:owner.serverLevel().players())if(ArmorModEvents.ally(owner,p))
            AmmoPickupEntity.personal(p,target.position(),type,copies==1?.5f:copies==2?.75f:1);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){
        PENDING.clear();ASSISTS.clear();
    }
    public static AmmoType legacyType(ItemStack stack){
        for(var type:AmmoType.values())if(stack.is(GunItem.ammoItemFor(type)))return type;
        return null;
    }
    /** Convert old saves in bounded brick sizes, retaining the original stack if spawning fails. */
    public static void convertLegacy(net.minecraft.world.level.Level level,net.minecraft.world.phys.Vec3 pos,ItemStack stack){
        var type=legacyType(stack);if(type==null)return;
        if(type==AmmoType.PRIMARY){stack.setCount(0);return;} // Primary reserves are already infinite.
        int unit=type==AmmoType.SPECIAL?4:2;
        while(!stack.isEmpty()){
            int n=Math.min(unit,stack.getCount());
            if(!AmmoPickupEntity.spawn(level,pos,type,n/(float)unit))break;
            stack.shrink(n);
        }
    }
    @SubscribeEvent public static void migrateInventory(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player)||player.tickCount%20!=0||!player.isAlive()||player.isSpectator())return;
        boolean changed=false;
        for(int i=0;i<player.getInventory().getContainerSize();i++){
            var stack=player.getInventory().getItem(i);if(legacyType(stack)==null)continue;
            int before=stack.getCount();convertLegacy(player.level(),player.position().add(0,.2,0),stack);changed|=before!=stack.getCount();
        }
        if(changed){player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();}
    }
    @SubscribeEvent public static void legacyPickup(ItemEntityPickupEvent.Pre event){
        if(!(event.getPlayer() instanceof ServerPlayer player))return;
        var entity=event.getItemEntity();var stack=entity.getItem();if(legacyType(stack)==null)return;
        event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
        if(entity.hasPickUpDelay()||!player.isAlive()||player.isSpectator())return;
        // Preserve vanilla ownership protection on legacy drops.
        if(entity.getTarget()!=null&&!entity.getTarget().equals(player.getUUID()))return;
        convertLegacy(entity.level(),entity.position(),stack);
        if(stack.isEmpty())entity.discard();else entity.setItem(stack);
    }
    private AmmoEconomy(){}
}
