package com.atlanticpho.destiny2mod.sanctuary.quest;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.menu.GuardianMenuData;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** One server-side quote per open NPC view. The network caller owns entity and distance checks. */
public final class ArmorFocus {
    private static final int DECODE_COST=500, FOCUS_COST=1000;
    private record Quote(UUID request, UUID player, String vendor, GuardianClass guardian,
                         ArmorFocusCatalog.Snapshot catalog,int tier,List<ArmorFocusCatalog.Offer> offers){}
    private Quote quote;

    private static int light(ServerPlayer p){
        return Math.max(0,Math.min(PlayerLightData.getCap(p),LightLevelCalculator.computeLightLevel(p)));
    }
    public static int tier(int light){return light<500?1:light<1000?2:3;}

    // Preserve paid bytes when the corresponding item or schema is unavailable.
    // Only a decodable v1 order may occupy the active claim slot.
    private static CompoundTag recoverOrder(ServerPlayer p,String vendor,QuestSavedData.Account account){
        var orders=account.focusOrders;
        var order=orders.get(vendor);
        var prefix=vendor+"/pending/";
        var save=QuestSavedData.get(p.serverLevel());
        if(order!=null&&!claimable(p,order)){
            orders.put(prefix+UUID.randomUUID(),order);
            orders.remove(vendor);
            order=null;
            save.setDirty();
        }
        if(order==null){
            for(var key:List.copyOf(orders.keySet())){
                if(!key.startsWith(prefix)||!claimable(p,orders.get(key)))continue;
                order=orders.remove(key);
                orders.put(vendor,order);
                save.setDirty();
                break;
            }
        }
        if(order!=null&&!order.hasUUID("Id")){
            order.putUUID("Id",UUID.randomUUID());
            save.setDirty();
        }
        return order;
    }
    private static boolean claimable(ServerPlayer p,CompoundTag order){
        return order.getInt("Version")==1&&paidItem(p,order).isPresent();
    }
    private static Optional<ItemStack> paidItem(ServerPlayer p,CompoundTag order){
        return ItemStack.CODEC.parse(p.registryAccess().createSerializationContext(NbtOps.INSTANCE),order.getCompound("Item"))
                .result().filter(stack->!stack.isEmpty());
    }

    public void append(ServerPlayer p,String vendor,CompoundTag page){
        var account=QuestSavedData.get(p.serverLevel()).account(p.getUUID());
        if(!account.met.contains(vendor))return;
        // This is a preview-vendor inventory, not a list of bounty cards.
        var entries=new ListTag();
        page.put("ArmorOffers",entries);
        var order=recoverOrder(p,vendor,account);
        if(order!=null){
            quote=null;

            var row=row(vendor,order.getUUID("Id")+"/claim","领取聚焦装备",0);
            row.putBoolean("CanClaim",true);row.putString("Status","complete");
            var item=order.getCompound("Item");
            row.put("Rewards",reward(item.getString("id"),order.getInt("Tier")));
            entries.add(row);
            return;
        }
        var catalog=ArmorFocusCatalog.current();
        var guardian=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        int tier=tier(light(p));
        if(quote==null||quote.catalog!=catalog||quote.tier!=tier||quote.guardian!=guardian
                ||!quote.player.equals(p.getUUID())||!quote.vendor.equals(vendor)){
            var offers=catalog.regular(vendor,guardian);
            if(offers.isEmpty()){quote=null;return;}
            quote=new Quote(UUID.randomUUID(),p.getUUID(),vendor,guardian,catalog,tier,offers);
        }
        var offers=quote.offers;
        var random=row(vendor,quote.request+"/random","随机解码",DECODE_COST);
        random.putString("Kind","decode");
        entries.add(random);
        for(var offer:offers){
            int offeredTier=offer.slot()==null?0:tier;
            var tag=row(vendor,quote.request+"/"+offer.id(),offer.slot()==null?"指定物品聚焦":offer.slot().label+"聚焦",FOCUS_COST);
            tag.putInt("EngramCost",1);
            tag.putString("Definition",offer.slot()==null?offer.id().getNamespace():offer.style());
            tag.put("Rewards",reward(offer.id().toString(),offeredTier));entries.add(tag);
        }
    }
    private static CompoundTag row(String vendor,String id,String title,int price){
        var n=new CompoundTag();
        n.putString("Id",id);n.putString("Vendor",vendor);n.putString("Kind","focus");
        n.putString("Title",title);n.putString("Status","available");
        n.putInt("Price",price);n.putBoolean("CanAccept",price>0);
        return n;
    }
    private static ListTag reward(String id,int tier){
        var line=new CompoundTag();line.putString("Item",id);line.putString("Text",id);
        line.putInt("Count",1);line.putInt("Tier",tier);
        var rows=new ListTag();rows.add(line);return rows;
    }

    public void confirm(ServerPlayer p,String vendor,String selection){
        if(!p.isAlive()||p.isSpectator())return;
        var save=QuestSavedData.get(p.serverLevel());
        var account=save.account(p.getUUID());
        if(!account.met.contains(vendor))return;
        var pending=account.focusOrders.get(vendor);
        if(pending!=null){
            if(!pending.hasUUID("Id")||!selection.equals(pending.getUUID("Id")+"/claim"))return;
            if(pending.getInt("Version")!=1)return;
            var item=paidItem(p,pending);
            if(item.isEmpty())return;
            deliver(p,vendor,save,account,pending,item.get());
            return;
        }
        var q=quote;
        int split=selection.indexOf('/');
        if(q==null||split<0||!selection.substring(0,split).equals(q.request.toString())
                ||!q.player.equals(p.getUUID())||!q.vendor.equals(vendor)||q.catalog!=ArmorFocusCatalog.current()
                ||q.guardian!=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())||q.offers.isEmpty())return;
        int light=light(p);
        if(tier(light)!=q.tier)return;
        String choice=selection.substring(split+1);
        boolean decode=choice.equals("random");
        int price=decode?DECODE_COST:FOCUS_COST;
        int balance=PlayerWallet.glimmer(p);
        if(balance<price||(!decode&&account.engrams(vendor)==0))return;
        Random random=new Random();
        var offer=decode?q.offers.get(random.nextInt(q.offers.size())):
                q.offers.stream().filter(o->o.id().toString().equals(choice)).findFirst().orElse(null);
        if(offer==null)return;
        var result=offer.roll(p,q.tier,light,random);
        if(result.isEmpty()||!result.is(offer.item()))return;
        var order=new CompoundTag();order.putInt("Version",1);order.putUUID("Id",q.request);
        order.putString("Source","destiny2mod:rewards/npc/"+vendor+"/regular");
        order.putInt("Price",price);order.putInt("Tier",result.getOrDefault(ModDataComponents.TIER.get(),0));
        order.put("Item",result.save(p.registryAccess()));
        // Debit only after validating the offer and serializing its exact roll.
        // A full inventory keeps a paid order. Its claim branch above never pays again.
        if(!decode&&!account.spendEngram(vendor))return;
        quote=null;
        account.focusOrders.put(vendor,order);save.setDirty();
        PlayerWallet.setGlimmer(p,balance-price);
        deliver(p,vendor,save,account,order,result);
    }

    private static void deliver(ServerPlayer p,String vendor,QuestSavedData save,QuestSavedData.Account account,
                                  CompoundTag order,ItemStack result){
        var inventory=p.getInventory();
        if(inventory.getFreeSlot()<0&&inventory.getSlotWithRemainingSpace(result)<0)
            return;
        var before=result.copy();
        inventory.add(result);
        if(result.getCount()==before.getCount())return;
        if(result.isEmpty())account.focusOrders.remove(vendor);
        else order.put("Item",result.save(p.registryAccess()));
        save.setDirty();GuardianMenuData.discover(p,before);
        inventory.setChanged();p.inventoryMenu.broadcastChanges();
    }
}
