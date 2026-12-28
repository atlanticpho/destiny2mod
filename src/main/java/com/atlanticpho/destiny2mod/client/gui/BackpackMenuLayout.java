package com.atlanticpho.destiny2mod.client.gui;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import java.util.*;

/** Read native slot identities, never copy inventories or change a menu's slot list. */
final class BackpackMenuLayout {
    final AbstractContainerMenu menu;
    final boolean sophisticated;
    NonNullList<Slot> all=NonNullList.create();
    List<Slot> storage=List.of(),crafting=List.of();
    Slot result;
    private Object openedCraft;
    boolean activateCraft=true;
    BackpackMenuLayout(AbstractContainerMenu menu){this.menu=menu;sophisticated=menu.getClass().getName().startsWith("net.p3pp3rf1y.");}
    static Object call(Object target,String method)throws ReflectiveOperationException{return BackpackClientAccess.call(target,method);}
    void refresh()throws ReflectiveOperationException{
        all=NonNullList.create();crafting=List.of();result=null;if(!activateCraft)openedCraft=null;
        if(sophisticated){
            int count=(Integer)call(menu,"getTotalSlotsNumber"),storageCount=(Integer)call(menu,"getNumberOfStorageInventorySlots");
            for(int i=0;i<count;i++)all.add(menu.getSlot(i));
            storage=List.copyOf(all.subList(0,Math.min(storageCount,all.size())));
            var containers=(Map<?,?>)call(menu,"getUpgradeContainers");
            for(var e:containers.entrySet())if(e.getValue().getClass().getName().equals("net.p3pp3rf1y.sophisticatedcore.upgrades.crafting.CraftingUpgradeContainer")){
                if(!(Boolean)BackpackClientAccess.call(menu,"getUpgradeEnabled",(Integer)e.getKey()))continue;
                @SuppressWarnings("unchecked") var slots=(List<Slot>)call(e.getValue(),"getSlots");
                if(slots.size()!=10)continue;
                crafting=List.copyOf(slots.subList(0,9));result=slots.get(9);
                if(activateCraft&&openedCraft!=e.getValue()){
                    BackpackClientAccess.call(menu,"setOpenTabId",(Integer)e.getKey());
                    BackpackClientAccess.call(e.getValue(),"setIsOpen",true);openedCraft=e.getValue();
                }
                break;
            }
        }else{
            all.addAll(menu.slots);int count=(Integer)BackpackClientAccess.field(menu,"BACKPACK_INV_END");storage=List.copyOf(all.subList(0,count));
            var mapped=(Map<?,?>)BackpackClientAccess.field(menu,"mappedSlots");
            upgrades: for(var e:mapped.entrySet()){
                var optional=(Optional<?>)e.getKey();if(optional.isEmpty())continue;var upgrade=optional.get();
                if(!upgrade.getClass().getName().equals("com.tiviacz.travelersbackpack.inventory.upgrades.crafting.CraftingUpgrade"))continue;
                @SuppressWarnings("unchecked") var indices=(List<Integer>)e.getValue();if(indices.size()!=10)continue;
                for(int index:indices)if(index<0||index>=all.size())continue upgrades;
                var slots=new ArrayList<Slot>(9);
                for(int i=0;i<9;i++)slots.add(menu.getSlot(indices.get(i)));
                crafting=slots;result=menu.getSlot(indices.get(9));
                if(activateCraft&&openedCraft!=upgrade){
                    // Use the mod's own tab-open packet; output pickup checks this on the server.
                    if(!(Boolean)call(upgrade,"isTabOpened")){
                        BackpackFunctions.travelerAction(0,(Integer)call(upgrade,"getDataHolderSlot"),true,0);
                    }
                    openedCraft=upgrade;
                }
                break;
            }
        }
        if(result==null){openedCraft=null;
            if(menu instanceof com.atlanticpho.destiny2mod.menu.BackpackCrafting.Owner owner&&owner.destiny2mod$crafting()!=null){
                var slots=owner.destiny2mod$crafting().slots;crafting=List.copyOf(slots.subList(0,4));result=slots.get(4);
            }
        }
    }
}
