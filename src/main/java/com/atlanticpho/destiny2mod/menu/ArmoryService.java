package com.atlanticpho.destiny2mod.menu;

import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.armor.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.common.util.TriState;

/** Items have one owner. Server snapshots are single-use compare-and-swap capabilities. */
@EventBusSubscriber(modid="destiny2mod")
public final class ArmoryService {
    public static final String[] GROUPS={"动能 / 冰影 / 缚丝","能量武器","威能武器"};
    public static int group(ItemStack s){
        if(!(s.getItem() instanceof GunItem))return -1;
        long bucket=GunDataAccess.gunData(s).map(g->g.getSourceEquipmentBucket()).orElse(0L);
        if(bucket==1498876634L)return 0;
        if(bucket==2465295065L)return 1;
        if(bucket==953998645L)return 2;
        if(GunDataAccess.ammoType(s)==AmmoType.HEAVY)return 2;
        return switch(GunDataAccess.element(s)){case KINETIC,STASIS,STRAND->0;default->1;};
    }
    public static boolean gear(ItemStack s){return !s.isEmpty()&&(s.getItem() instanceof GunItem||s.getItem() instanceof ArmorItem||s.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2CurioItem);}
    public static ItemStack armor(LivingEntity p,int slot){return slot==5?p.getItemBySlot(EquipmentSlot.FEET):ArmorEquipment.get(p,ArmorSlot.values()[slot]);}
    public static boolean armorCandidate(LivingEntity p,ItemStack stack,int slot){
        if(slot<0||slot>5||stack.isEmpty())return false;
        if(stack.getItem() instanceof D2ArmorPiece)return slot<5&&ArmorEquipment.matches(p,ArmorSlot.values()[slot],stack);
        return stack.getItem() instanceof ArmorItem a&&a.getEquipmentSlot()==(slot==5?EquipmentSlot.FEET:ArmorSlot.values()[slot].vanilla);
    }
    private static boolean equipArmor(ServerPlayer p,int slot,ItemStack stack){
        if(!armorCandidate(p,stack,slot)||stack.getCount()!=1)return false;
        var old=armor(p,slot);
        if(!p.isCreative()&&net.minecraft.world.item.enchantment.EnchantmentHelper.has(old,net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE))return false;
        if(stack.getItem() instanceof D2ArmorPiece&&!ArmorEquipment.canEquip(p,ArmorSlot.values()[slot],stack))return false;
        if(slot<5&&ArmorSlot.values()[slot].vanilla==null){
            String id=ArmorSlot.values()[slot].curio;
            var inventory=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElse(null);
            if(inventory==null||!inventory.isSlotActive(id,0))return false;
            var handler=inventory.getStacksHandler(id).orElse(null);
            if(handler==null||handler.getStacks().getSlots()==0||!handler.getStacks().isItemValid(0,stack))return false;
            var context=new top.theillusivec4.curios.api.SlotContext(id,p,0,false,true);
            if(!top.theillusivec4.curios.api.CuriosApi.getCurio(old).map(c->c.canUnequip(context)).orElse(true))return false;
        }
        return true;
    }
    public static boolean locked(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean("ArmoryLocked");}
    public static ItemStack read(ServerPlayer p,CompoundTag data,String key){return ItemStack.parseOptional(p.registryAccess(),data.getCompound(key));}
    private static void put(ServerPlayer p,CompoundTag data,String key,ItemStack s){if(s.isEmpty())data.remove(key);else data.put(key,s.save(p.registryAccess()));}
    private static boolean valid(String key){try{int n=Integer.parseInt(key.substring(1));return n>=0&&switch(key.charAt(0)){case 'i'->n<36;case 'r'->n<81;case 'v'->n<540;default->false;};}catch(RuntimeException e){return false;}}
    private static ItemStack current(ServerPlayer p,CompoundTag data,String key){if(key.startsWith("a"))return armor(p,Integer.parseInt(key.substring(1)));return key.startsWith("i")?p.getInventory().getItem(Integer.parseInt(key.substring(1))):read(p,data,key);}
    private static void assign(ServerPlayer p,CompoundTag data,String key,ItemStack s){
        if(key.startsWith("a")){int n=Integer.parseInt(key.substring(1));if(n==5)p.setItemSlot(EquipmentSlot.FEET,s);else ArmorEquipment.set(p,ArmorSlot.values()[n],s);}
        else if(key.startsWith("i"))p.getInventory().setItem(Integer.parseInt(key.substring(1)),s);
        else put(p,data,key,s);
        GuardianMenuData.discover(p,s);
    }
    private static String empty(ServerPlayer p,CompoundTag data,boolean vault,int group){
        for(int n=0;n<(vault?SyncConfig.VAULT_CAPACITY.get():SyncConfig.RESERVE_CAPACITY.get());n++){String k=vault?"v"+n:"r"+(group*27+n);if(read(p,data,k).isEmpty())return k;}return null;
    }
    /** Summary never copies vault NBT. Each response is a self-contained view. */
    static CompoundTag storageSnapshot(CompoundTag storage,int scope){
        var snapshot=new CompoundTag();
        for(String key:storage.getAllKeys())if(valid(key)&&(key.startsWith("r")||scope==1&&key.startsWith("v")))
            snapshot.put(key,storage.get(key).copy());
        return snapshot;
    }
    static CompoundTag serverView(CompoundTag snapshot,CompoundTag previous){
        var result=snapshot.copy();
        if(snapshot.getInt("Scope")==previous.getInt("Scope")&&!previous.getString("Token").isEmpty()){
            var retained=new CompoundTag();
            for(String key:previous.getAllKeys())if(!key.equals("Previous")
                &&(snapshot.getInt("Scope")==1||!key.startsWith("v")))retained.put(key,previous.get(key).copy());
            result.put("Previous",retained);
        }
        return result;
    }
    /** Scope survives consumption; the old token and its predecessor do not. */
    static CompoundTag consumedView(CompoundTag view){
        var consumed=new CompoundTag();consumed.putInt("Scope",view.getInt("Scope"));return consumed;
    }
    public static void sync(ServerPlayer p,String notice){sync(p,notice,GuardianMenuData.visibleScope(p));}
    public static void sync(ServerPlayer p,String notice,int requestedScope){
        sync(p,notice,requestedScope,null);
    }
    private static void sync(ServerPlayer p,String notice,int requestedScope,CompoundTag actionResult){
        int scope=requestedScope==1?1:0;
        var snapshot=storageSnapshot(p.getData(ModAttachmentTypes.ARMORY.get()),scope);
        for(int i=0;i<36;i++)put(p,snapshot,"i"+i,p.getInventory().getItem(i));
        for(int i=0;i<6;i++)put(p,snapshot,"a"+i,armor(p,i));
        snapshot.putInt("Scope",scope);
        snapshot.putString("Token",java.util.UUID.randomUUID().toString());snapshot.putString("Notice",notice);
        snapshot.putInt("VaultCapacity",SyncConfig.VAULT_CAPACITY.get());snapshot.putInt("ReserveCapacity",SyncConfig.RESERVE_CAPACITY.get());
        p.setData(ModAttachmentTypes.ARMORY_VIEW.get(),serverView(snapshot,p.getData(ModAttachmentTypes.ARMORY_VIEW.get())));
        // The result belongs to this response, not the retained CAS capability.
        if(actionResult!=null)snapshot.put("ActionResult",actionResult);
        NetworkHandler.sendToClientPlayer(new ArmoryPacket(snapshot),p);
    }
    private static void reply(ServerPlayer p,ArmoryPacket.Action request,String notice){reply(p,request,notice,null);}
    private static void reply(ServerPlayer p,ArmoryPacket.Action request,String notice,String equippedTarget){
        var result=new CompoundTag();result.putString("Token",request.token());
        if(equippedTarget!=null&&(request.operation().equals("equip")||request.operation().startsWith("armor:"))){
            result.putString("Source",request.source());result.putString("Target",equippedTarget);
        }
        sync(p,notice,GuardianMenuData.visibleScope(p),result);
    }
    private static boolean busy(ServerPlayer p){
        var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
        if(operator.getSynShootCoolDown()>0||operator.getSynDrawCoolDown()>0||operator.getSynIsBolting()||operator.getSynReloadState().getStateType()!=com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.NOT_RELOADING)return true;
        long now=p.level().getGameTime();
        return p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>now||p.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get())>=0
            ||now-p.getData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get())<10||p.isUsingItem();
    }
    /** Live perk telemetry changes every tick; all permanent components remain CAS protected. */
    public static boolean matchesPerkSnapshot(ItemStack current,ItemStack snapshot){
        var live=current.copy();var expected=snapshot.copy();
        live.remove(ModDataComponents.PERK_ACTIVE.get());expected.remove(ModDataComponents.PERK_ACTIVE.get());
        return ItemStack.matches(live,expected);
    }
    public static void action(ServerPlayer p,ArmoryPacket.Action request){
        action(p,request,null);
    }
    /** A selected inventory/storage shader uses the same single-use source capability as refitting. */
    public static void applyShader(ServerPlayer p,String token,String source,String weaponId,String shader){
        if(weaponId==null||weaponId.isEmpty()||!WeaponShaderService.valid(shader))return;
        action(p,new ArmoryPacket.Action(token,"shader:"+shader,source),weaponId);
    }
    private static void action(ServerPlayer p,ArmoryPacket.Action request,String shaderWeaponId){
        var view=p.getData(ModAttachmentTypes.ARMORY_VIEW.get());
        if(!request.token().equals(view.getString("Token"))&&request.token().equals(view.getCompound("Previous").getString("Token")))view=view.getCompound("Previous");
        if(!p.isAlive()||p.isSpectator()||!valid(request.source())||request.token().isEmpty()||!request.token().equals(view.getString("Token"))){
            reply(p,request,"");return;
        }
        p.setData(ModAttachmentTypes.ARMORY_VIEW.get(),consumedView(view));
        if(p.containerMenu!=p.inventoryMenu||!p.inventoryMenu.getCarried().isEmpty()){reply(p,request,"请先关闭其他容器并放下鼠标中的物品");return;}
        if(busy(p)){reply(p,request,"开火、换弹或使用物品期间不能存取装备");return;}
        var data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();String source=request.source();
        var item=current(p,data,source);String operation=request.operation(),target=null;
        var expected=read(p,view,source);
        boolean liveTelemetry=operation.startsWith("perk:")||operation.startsWith("shader:")||operation.equals("equip");
        boolean matches=liveTelemetry?matchesPerkSnapshot(item,expected):ItemStack.matches(item,expected);
        if(!gear(item)||item.getCount()!=1||!matches){reply(p,request,"物品已改变，请重新选择");return;}
        if(operation.startsWith("shader:")){
            if(source.startsWith("v")&&!SyncConfig.REMOTE_VAULT.get()){reply(p,request,"服务器已关闭远程保险库存取");return;}
            if(shaderWeaponId==null||!shaderWeaponId.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(item))){reply(p,request,"物品已改变，请重新选择");return;}
            item=item.copy();
            if(WeaponShaderService.applyToStack(item,operation.substring(7))){
                assign(p,data,source,item);p.setData(ModAttachmentTypes.ARMORY.get(),data);p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
            }
            reply(p,request,"");return;
        }
        if(operation.startsWith("perk:")){
            if(source.startsWith("v")&&!SyncConfig.REMOTE_VAULT.get()){reply(p,request,"");return;}
            String[] parts=operation.split(":");boolean changed=false;
            try{if(parts.length==4){item=item.copy();changed=com.atlanticpho.destiny2mod.network.RefitRequestPacket.change(p,item,Integer.parseInt(parts[1]),Integer.parseInt(parts[2]),Integer.parseInt(parts[3]));}}catch(NumberFormatException ignored){}
            if(changed){assign(p,data,source,item);p.setData(ModAttachmentTypes.ARMORY.get(),data);p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();}
            reply(p,request,"");return;
        }
        String returned=source;ItemStack previous=ItemStack.EMPTY;
        if(operation.equals("lock")){
            item=item.copy();var custom=item.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();custom.putBoolean("ArmoryLocked",!locked(item));item.set(DataComponents.CUSTOM_DATA,CustomData.of(custom));assign(p,data,source,item);
        }else{
            boolean usesVault=source.startsWith("v")||operation.equals("vault");
            if(usesVault&&!SyncConfig.REMOTE_VAULT.get()){reply(p,request,"服务器已关闭远程保险库存取");return;}
            if(operation.startsWith("armor:")){
                int slot;try{slot=Integer.parseInt(operation.substring(6));}catch(NumberFormatException e){reply(p,request,"");return;}
                if(!equipArmor(p,slot,item)){reply(p,request,"无法装备到此槽位");return;}target="a"+slot;
            }else if(operation.equals("equip")){
                int g=group(item);if(g<0){reply(p,request,"护甲请先取回物品栏，再穿戴");return;}target="i"+g;
                if(source.equals(target)){reply(p,request,"");return;}
                var old=current(p,data,target);
                if(!old.isEmpty()&&group(old)<0){reply(p,request,"请先移走快捷栏 "+(g+1)+" 中的非武器物品");return;}
        }else if(operation.equals("vault")){if(source.startsWith("v")){reply(p,request,"");return;}target=empty(p,data,true,0);}
        else if(operation.equals("reserve")){int g=group(item);if(g<0){reply(p,request,"仅武器可转入备用位");return;}target=empty(p,data,false,g);}
        else if(operation.equals("inventory")){
            if(source.startsWith("i")){reply(p,request,"");return;}
            for(int i=3;i<36;i++)if(p.getInventory().getItem(i).isEmpty()){target="i"+i;break;}
        }else {reply(p,request,"");return;}
            if(target==null){reply(p,request,"目标空间已满，装备保持原位");return;}
            previous=current(p,data,target);
            boolean destinationMatches=operation.equals("equip")?matchesPerkSnapshot(previous,read(p,view,target)):ItemStack.matches(previous,read(p,view,target));
            if(!destinationMatches){reply(p,request,"目标物品已改变，请重新选择");return;}
            // No side effects before both source and destination have passed validation.
            var incoming=item.copy();
            if(operation.equals("equip")&&target.equals("i"+p.getInventory().selected)&&incoming.getItem() instanceof GunItem gun)
                gun.initializeSelectedProvenance(incoming);
            // Vanilla allows any weapon in any hotbar position. A displaced
            // weapon may only return to its own reserve group.

            if(operation.equals("equip")&&source.startsWith("r")&&!previous.isEmpty()&&group(previous)!=group(item)){
                returned=empty(p,data,false,group(previous));
                if(returned==null){reply(p,request,"原武器所属的备用栏已满，装备保持原位");return;}
                assign(p,data,source,ItemStack.EMPTY);
            }
            assign(p,data,returned,previous.copy());assign(p,data,target,incoming);
        }
        p.setData(ModAttachmentTypes.ARMORY.get(),data);
        if(target!=null){
            if(!returned.equals(source))WeaponResourceOwnership.storageChanged(p,source,ItemStack.EMPTY);
            WeaponResourceOwnership.storageChanged(p,returned,previous);
            WeaponResourceOwnership.storageChanged(p,target,item);
        }
        p.getInventory().setChanged();p.inventoryMenu.broadcastFullState();ArmorEvents.sync(p);
        reply(p,request,operation.equals("lock")?(locked(item)?"已锁定":"已解锁"):"装备已更新",target);
    }
    /** Called only after world pickup ownership/delay rules pass; never replaces an equipped gun. */
    public static boolean collect(ServerPlayer p,ItemStack stack){
        int g=group(stack);if(g<0||stack.getCount()!=1)return false;
        var data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();String key=empty(p,data,false,g);boolean vault=key==null;
        if(vault)key=empty(p,data,true,g);
        if(key==null){if(p.tickCount%40==0)p.displayClientMessage(Component.literal("随身武器栏和保险库已满"),true);return false;}
        var stored=stack.copy();((GunItem)stored.getItem()).initializeStoredComponents(stored);
        put(p,data,key,stored);p.setData(ModAttachmentTypes.ARMORY.get(),data);WeaponResourceOwnership.storageChanged(p,key,stored);
        GuardianMenuData.discover(p,stored);
        GuardianMenuData.storageChanged(p);
        if(vault)p.displayClientMessage(Component.literal("已自动存入保险库：").append(stack.getHoverName()),true);
        return true;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void pickup(ItemEntityPickupEvent.Pre event){
        if(!(event.getPlayer() instanceof ServerPlayer p)||!(event.getItemEntity().getItem().getItem() instanceof GunItem))return;
        if(event.canPickup().isFalse())return;
        var entity=event.getItemEntity();
        if(entity.hasPickUpDelay()||entity.getTarget()!=null&&!entity.getTarget().equals(p.getUUID()))return;
        event.setCanPickup(TriState.FALSE);
        var original=entity.getItem().copy();
        if(collect(p,original)){
            entity.getItem().shrink(1);net.neoforged.neoforge.event.EventHooks.fireItemPickupPost(entity,p,original);
            p.take(entity,1);p.awardStat(net.minecraft.stats.Stats.ITEM_PICKED_UP.get(original.getItem()),1);p.onItemPickup(entity);entity.discard();
        }
    }
    private ArmoryService(){}
}
