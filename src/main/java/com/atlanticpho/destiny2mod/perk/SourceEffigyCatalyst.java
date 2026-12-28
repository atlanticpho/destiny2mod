package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.workshop.Catalyst;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Clarity 5d5b7e3 / plug 1206010521: sphere kill or miniboss/boss
 * damage grants this source Effigy 30% PvE / 15% PvP for seven seconds.
 * ULTRA is this MOD's miniboss adapter; MAJOR is not a Champion proxy.
 * Sphere identity is serialized; short combat windows are world/owner/instance
 * scoped and captured at firing, never inherited by a different held gun. */
@EventBusSubscriber(modid="destiny2mod")
public final class SourceEffigyCatalyst {
    public static final int DURATION_TICKS=140;
    private static final net.minecraft.resources.ResourceLocation GUN=net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:weapon_1363238943");
    private record Key(UUID owner,String instance){}
    private record Window(net.minecraft.world.level.Level level,long until){}
    private record Owned(ItemStack gun,java.util.function.Consumer<ItemStack> commit){}
    private static final Map<Key,Window> WINDOWS=new HashMap<>();
    private SourceEffigyCatalyst(){}
    public static boolean isEffigy(ItemStack stack){var gun=IGun.getIGunOrNull(stack);return gun!=null&&GUN.equals(gun.getGunId(stack));}
    private static boolean qualifies(LivingEntity target){
        var rank=EnemyAttachmentTypes.getRank(target);
        return !target.isAlive()||!(target instanceof Player)&&(rank==EnemyRank.ULTRA||rank==EnemyRank.BOSS);
    }
    /** Call only after hurt accepted actual sphere contact. Ally pickup retains
     * the creator/source-weapon identity; it cannot buff the ally's other gun. */
    public static void contact(ServerPlayer wielder,ItemStack orb,LivingEntity target){
        if(!(orb.getItem() instanceof SourceEffigyOrbItem)||target.getTags().contains("D2RangeTarget")||!qualifies(target))return;
        var tag=SourceEffigyOrbCombat.data(orb);if(!tag.hasUUID("effigy_creator"))return;
        UUID creator=tag.getUUID("effigy_creator");String instance=tag.getString("effigy_source_weapon");
        if(instance.isEmpty())return;
        var owner=creator.equals(wielder.getUUID())?wielder:wielder.serverLevel().getServer().getPlayerList().getPlayer(creator);
        if(owner==null||!owner.isAlive()||owner.isSpectator()||owner.level()!=wielder.level())return;
        // Exactly one owned source instance, including a gun temporarily
        // serialized inside the wielder's relic. Ambiguous creative copies fail.
        var candidates=new ArrayList<Owned>();
        for(int i=0;i<owner.getInventory().getContainerSize();i++){
            if(candidates.size()>1)return;
            var item=owner.getInventory().getItem(i);final int slot=i;
            if(instance.equals(ShotContext.weaponId(item)))candidates.add(new Owned(item,changed->owner.getInventory().setItem(slot,changed)));
            if(item.getItem() instanceof SourceEffigyOrbItem){
                var encoded=item.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).getUnsafe().getCompound("effigy_stowed");
                if(!instance.equals(encoded.getCompound("components").getString("destiny2mod:weapon_instance_id")))continue;
                var stowed=ItemStack.parseOptional(owner.registryAccess(),encoded);
                if(instance.equals(ShotContext.weaponId(stowed)))candidates.add(new Owned(stowed,changed->{
                    var latest=SourceEffigyOrbCombat.data(item);latest.put("effigy_stowed",changed.save(owner.registryAccess()));
                    item.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(latest));
                }));
            }
        }
        var stored=owner.getData(ModAttachmentTypes.ARMORY.get());
        for(String key:stored.getAllKeys()){
            if(candidates.size()>1)return;
            var encoded=stored.getCompound(key);
            if(!instance.equals(encoded.getCompound("components").getString("destiny2mod:weapon_instance_id")))continue;
            var item=ItemStack.parseOptional(owner.registryAccess(),encoded);
            if(instance.equals(ShotContext.weaponId(item)))candidates.add(new Owned(item,changed->{
                var latest=owner.getData(ModAttachmentTypes.ARMORY.get()).copy();latest.put(key,changed.save(owner.registryAccess()));owner.setData(ModAttachmentTypes.ARMORY.get(),latest);
            }));
        }
        if(candidates.size()!=1||!isEffigy(candidates.getFirst().gun))return;
        var source=candidates.getFirst();
        // Relic shots intentionally have no gun perk pool. Award only this
        // catalyst's challenge to its unique original source, once per death;
        // do not run unrelated gun kill perks through the serialized item.
        if(!target.isAlive()&&Catalyst.installed(source.gun)&&!Catalyst.active(source.gun)){
            String award=creator+"/"+instance;var death=target.getPersistentData();
            if(!death.contains("effigy_catalyst_progress_awarded")){
                source.gun.set(ModDataComponents.CATALYST_KILLS.get(),(int)Math.min(Catalyst.goal(source.gun),(long)Catalyst.progress(source.gun)+1));
                source.commit.accept(source.gun);death.putString("effigy_catalyst_progress_awarded",award);
                owner.getInventory().setChanged();owner.inventoryMenu.broadcastChanges();
            }
        }
        if(!Catalyst.active(source.gun))return;
        long now=owner.level().getGameTime();WINDOWS.entrySet().removeIf(e->e.getValue().level==owner.level()&&e.getValue().until<=now);
        WINDOWS.put(new Key(creator,instance),new Window(owner.level(),now+DURATION_TICKS));
    }
    /** Capture the accepted shot's exact buff window before ShotContext copies it. */
    public static void fired(ServerPlayer player,ItemStack gun){
        if(!isEffigy(gun))return;
        var state=SharedPerkEffects.state(gun);state.remove("effigy_catalyst_until");state.remove("effigy_catalyst_owner");state.remove("effigy_catalyst_instance");state.remove("effigy_catalyst_dimension");
        String instance=ShotContext.weaponId(gun);var window=WINDOWS.get(new Key(player.getUUID(),instance));
        if(Catalyst.active(gun)&&window!=null&&window.level==player.level()&&window.until>player.level().getGameTime()){
            state.putLong("effigy_catalyst_until",window.until);state.putUUID("effigy_catalyst_owner",player.getUUID());
            state.putString("effigy_catalyst_instance",instance);state.putString("effigy_catalyst_dimension",player.level().dimension().location().toString());
        }
        gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    public static float damage(ShotContext shot,LivingEntity target){
        var gun=shot.weaponSnapshot();
        if(!isEffigy(gun)||!Catalyst.active(gun))return 1;
        var state=RollEffects.state(gun);
        if(state.getBoolean("batch_exotic_secondary")
            ||!state.hasUUID("effigy_catalyst_owner")||!state.getUUID("effigy_catalyst_owner").equals(shot.shooterId())
            ||!shot.weaponId().equals(state.getString("effigy_catalyst_instance"))
            ||!shot.weaponId().equals(ShotContext.weaponId(gun))
            ||!target.level().dimension().location().toString().equals(state.getString("effigy_catalyst_dimension"))
            ||state.getLong("effigy_catalyst_until")<=target.level().getGameTime())return 1;
        return target instanceof Player?1.15f:1.30f;
    }
    public static void clear(ServerPlayer player){WINDOWS.keySet().removeIf(key->key.owner.equals(player.getUUID()));}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){WINDOWS.clear();}
}
