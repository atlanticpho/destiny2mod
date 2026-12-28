package com.atlanticpho.destiny2mod.creativebench;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.perk.WeaponPerkEvents;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Creative-only, server-owned compare-and-swap transaction. No economic bypass
 * is added to the ordinary workshop, loot generator or refit service. */
public final class CreativeWeaponBenchService {
    private CreativeWeaponBenchService() {}
    public static final int QUERY=0,APPLY=1,COLUMNS=5;
    private static String notice(String value){return "creative_bench.destiny2mod."+value;}

    public static WeaponPerkRegistry.PerkPool pool(ItemStack stack){
        if(!(stack.getItem() instanceof GunItem gun))return null;
        var id=gun.getGunId(stack);
        return WeaponPerkRegistry.getPools().get(id);
    }
    public static List<ResourceLocation> choices(ItemStack stack,int column){
        return choices(stack,column,pool(stack));
    }
    private static List<ResourceLocation> choices(ItemStack stack,int column,WeaponPerkRegistry.PerkPool pool){
        if(pool==null||column<0||column>=COLUMNS)return List.of();
        boolean exotic=((GunItem)stack.getItem()).getFixedRarity()==Rarity.EXOTIC;
        List<String> ids=switch(column){
            case 0->pool.barrels();case 1->pool.magazines();
            case 2->exotic?(pool.fixedTraits().isEmpty()?List.of():java.util.Collections.singletonList(pool.fixedTraits().getFirst())):pool.trait1();
            case 3->exotic?(pool.fixedTraits().size()<2?List.of():java.util.Collections.singletonList(pool.fixedTraits().get(1))):pool.trait2();
            default->pool.origin();
        };
        return ids.stream().map(CreativeWeaponBenchService::parse).filter(java.util.Objects::nonNull)
            .filter(id->id.getNamespace().equals("destiny2mod")&&WeaponPerkRegistry.getPerk(id.getPath())!=null).distinct().toList();
    }
    public static int limit(ItemStack stack,int column,int tier){
        var pool=pool(stack);
        return limit(stack,column,tier,pool,choices(stack,column,pool).size());
    }
    private static int limit(ItemStack stack,int column,int tier,WeaponPerkRegistry.PerkPool pool,int count){
        if(count==0||tier<1||tier>5)return 0;
        if(column<2)return 1;
        if(column==4)return Math.min(2,count);
        if(((GunItem)stack.getItem()).getFixedRarity()==Rarity.EXOTIC)return 1;
        int fallback=tier==5?3:tier>=3?2:1;
        return Math.min(count,Math.clamp(pool.traitCandidates().getOrDefault("tier"+tier,fallback),1,3));
    }
    public static List<ResourceLocation> candidates(WeaponPerkData data,int column){
        if(data==null)return List.of();
        return switch(column){case 0->data.barrel()==null?List.of():List.of(data.barrel());
            case 1->data.magazine()==null?List.of():List.of(data.magazine());case 2->data.trait1();case 3->data.trait2();default->data.originTrait();};
    }
    public static ResourceLocation active(WeaponPerkData data,int column){
        if(data==null)return null;
        return switch(column){case 0->data.barrel();case 1->data.magazine();case 2->data.selectedTrait1();case 3->data.selectedTrait2();default->data.selectedOrigin();};
    }
    private static ResourceLocation parse(String value){
        if(value==null||value.isEmpty()||value.length()>128)return null;
        return ResourceLocation.tryParse(value.indexOf(':')<0?"destiny2mod:"+value:value);
    }
    private static boolean unique(ServerPlayer player,ItemStack weapon,String id){
        int count=1;
        for(var other:AmmoEconomy.carriedWeapons(player))if(other!=weapon&&id.equals(ShotContext.weaponId(other)))count++;
        var carried=player.containerMenu.getCarried();
        if(carried!=weapon&&!carried.isEmpty()&&id.equals(ShotContext.weaponId(carried)))count++;
        var stored=player.getData(ModAttachmentTypes.ARMORY.get());
        for(String key:stored.getAllKeys())if((key.startsWith("r")||key.startsWith("v"))
                &&id.equals(ShotContext.weaponId(ArmoryService.read(player,stored,key))))count++;
        return count==1;
    }
    public static String execute(ServerPlayer player,CompoundTag request){
        if(!player.isCreative()||player.isSpectator()||!player.isAlive())return notice("creative_only");
        if(!(player.containerMenu instanceof CreativeWeaponBenchMenu menu)||!menu.stillValid(player)
                ||!request.contains("menu",Tag.TAG_INT)||request.getInt("menu")!=menu.containerId)return notice("invalid_session");
        int operation=request.getInt("operation");
        if(operation==QUERY)return "";
        if(operation!=APPLY)return notice("invalid_request");
        var stack=menu.weapon();var pool=pool(stack);
        if(!(stack.getItem() instanceof GunItem gun)||stack.getCount()!=1||pool==null)return notice("insert_gun");
        String id=ShotContext.weaponId(stack);
        if(id.isEmpty()||!id.equals(request.getString("weapon"))||!menu.token().equals(request.getString("token"))
                ||!unique(player,stack,id))return notice("weapon_changed");
        int revision=stack.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0);
        if(!request.contains("revision",Tag.TAG_INT)||revision<0||revision==Integer.MAX_VALUE||request.getInt("revision")!=revision)return notice("stale");
        if(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>player.level().getGameTime())return notice("reloading");
        int tier=request.getInt("tier");if(!request.contains("tier",Tag.TAG_INT)||tier<1||tier>5)return notice("invalid_tier");
        var data=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());if(data==null)return notice("insert_gun");
        var columns=new ArrayList<List<ResourceLocation>>();var selected=new ArrayList<ResourceLocation>();
        for(int column=0;column<COLUMNS;column++){
            String key="column"+column,activeKey="active"+column;
            if(!request.contains(key,Tag.TAG_LIST)||!request.contains(activeKey,Tag.TAG_STRING))return notice("invalid_pool");
            var allowed=choices(stack,column,pool);
            var raw=request.getList(key,Tag.TAG_STRING);int limit=limit(stack,column,tier,pool,allowed.size());
            if(raw.size()>limit||(limit>0&&raw.isEmpty()))return notice("invalid_candidates");
            var values=new ArrayList<ResourceLocation>();
            for(int i=0;i<raw.size();i++){
                var value=parse(raw.getString(i));
                if(value==null||!allowed.contains(value)||values.contains(value))return notice("invalid_pool");
                values.add(value);
            }
            var active=parse(request.getString(activeKey));
            if((values.isEmpty()&&active!=null)||(!values.isEmpty()&&(active==null||!values.contains(active))))return notice("invalid_candidates");
            columns.add(values);selected.add(active);
        }
        var next=new WeaponPerkData(data.archetype(),selected.get(0),selected.get(1),columns.get(2),selection(columns.get(2),selected.get(2)),
            columns.get(3),selection(columns.get(3),selected.get(3)),columns.get(4),selection(columns.get(4),selected.get(4)),
            data.masterworkTier(),data.masterworkProgress(),data.masterworkKills(),data.masterworkStat(),data.mods());
        // Build off-stack until every validation and derived stat lookup has passed.
        int ammo=gun.getCurrentAmmoCount(stack);var changed=stack.copy();
        changed.set(ModDataComponents.WEAPON_PERK_DATA.get(),next);changed.set(ModDataComponents.TIER.get(),tier);
        // A bench stack is outside carriedWeapons(), so player cleanup cannot
        // clear its mutable trigger timers. Derive the new cap from clean state.
        changed.remove(ModDataComponents.PERK_ACTIVE.get());
        int cap=GunDataAccess.magazineSize(changed);
        changed.set(ModDataComponents.GUN_AMMO.get(),Math.min(ammo,cap));
        if(ammo>cap)AmmoEconomy.refundReserve(changed,ammo-cap);
        changed.set(ModDataComponents.WORKSHOP_REVISION.get(),revision+1);
        menu.applyResult(changed);WeaponPerkEvents.clear(player);SharedPerkEffects.clear(player);
        player.getInventory().setChanged();
        return notice("applied");
    }
    public static CompoundTag state(CreativeWeaponBenchMenu menu,String message){
        var result=new CompoundTag();result.putString("token",menu.token());result.putString("notice",message);
        var stack=menu.weapon();result.putString("weapon",ShotContext.weaponId(stack));
        var pool=pool(stack);boolean ready=pool!=null&&stack.has(ModDataComponents.WEAPON_PERK_DATA.get());
        result.putBoolean("ready",ready);if(!ready)return result;
        var data=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());int tier=Math.clamp(stack.getOrDefault(ModDataComponents.TIER.get(),1),1,5);
        result.putInt("tier",tier);result.putInt("revision",stack.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0));result.putString("name",stack.getHoverName().getString());
        result.putString("archetype",data.archetype()==null?"":data.archetype().toString());
        var names=new CompoundTag();var descriptions=new CompoundTag();
        for(int column=0;column<COLUMNS;column++){
            var allowed=choices(stack,column,pool);result.put("choices"+column,strings(allowed));
            int[] limits=new int[5];
            for(int t=1;t<=5;t++)limits[t-1]=limit(stack,column,t,pool,allowed.size());
            result.putIntArray("limits"+column,limits);
            var current=new ArrayList<ResourceLocation>();
            for(var candidate:candidates(data,column)){
                if(current.size()==limits[tier-1])break;
                if(allowed.contains(candidate)&&!current.contains(candidate))current.add(candidate);
            }
            if(current.isEmpty()&&!allowed.isEmpty())current.add(allowed.getFirst());
            result.put("column"+column,strings(current));var active=active(data,column);
            result.putString("active"+column,active!=null&&current.contains(active)?active.toString():current.isEmpty()?"":current.getFirst().toString());
            for(var id:allowed){var perk=WeaponPerkRegistry.getPerk(id.getPath());names.putString(id.toString(),perk.name()==null?id.toString():perk.name());
                descriptions.putString(id.toString(),perk.description()==null?"":perk.description());}
        }
        result.put("names",names);result.put("descriptions",descriptions);return result;
    }
    public static ListTag strings(List<ResourceLocation> values){var list=new ListTag();values.forEach(id->list.add(StringTag.valueOf(id.toString())));return list;}
    private static int selection(List<ResourceLocation> values,ResourceLocation active){return active==null?0:Math.max(0,values.indexOf(active));}
    public static void sendState(ServerPlayer player,CreativeWeaponBenchMenu menu,String notice){
        if(player.containerMenu==menu&&menu.stillValid(player))NetworkHandler.sendToClientPlayer(new CreativeWeaponBenchState(menu.containerId,state(menu,notice)),player);
    }
}
