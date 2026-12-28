package com.atlanticpho.destiny2mod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.*;

/** UI-only selection; execution uses Traveler's original trash action packet. */
final class TravelerTrashSelection {
    private final AbstractContainerMenu menu;
    private final Map<Slot,ItemStack> items=new IdentityHashMap<>();
    private final Map<Integer,FluidStack> fluids=new HashMap<>();
    private boolean available,selecting;
    private Object tanks;
    TravelerTrashSelection(AbstractContainerMenu menu){this.menu=menu;}
    boolean active(){return selecting;}
    boolean selected(Slot slot){return items.containsKey(slot);}
    private Object wrapper(){return BackpackFunctions.invoke(menu,"getWrapper");}
    private boolean owner(){var mc=Minecraft.getInstance();return available&&mc.player!=null&&mc.player.containerMenu==menu&&(Boolean)BackpackFunctions.invoke(wrapper(),"isOwner",mc.player);}
    private boolean canOperate(){return owner()&&menu.getCarried().isEmpty();}
    private boolean selectable(Slot slot){
        var player=Minecraft.getInstance().player;
        return slot.index>=0&&slot.index<menu.slots.size()&&menu.slots.get(slot.index)==slot&&slot.isActive()&&slot.hasItem()&&slot.mayPickup(player)
            &&(slot.index<(Integer)BackpackFunctions.field(menu,"BACKPACK_INV_END")||slot.container==player.getInventory());
    }
    private FluidStack fluid(int index){if(tanks==null)return FluidStack.EMPTY;return (FluidStack)BackpackFunctions.invoke(BackpackFunctions.invoke(tanks,index==0?"getLeftTank":"getRightTank"),"getFluid");}
    void refresh(boolean available,Object tanks){this.available=available;this.tanks=tanks;
        if(!canOperate()){cancel();return;}
        items.entrySet().removeIf(e->!selectable(e.getKey())||!ItemStack.matches(e.getValue(),e.getKey().getItem()));
        fluids.entrySet().removeIf(e->{var now=fluid(e.getKey());return now.getAmount()!=e.getValue().getAmount()||!FluidStack.isSameFluidSameComponents(now,e.getValue());});
    }
    void cancel(){selecting=false;items.clear();fluids.clear();}
    void choose(Slot slot,int button){if(!selecting||!canOperate())return;if(button==1)items.remove(slot);else if(button==0&&selectable(slot))items.put(slot,slot.getItem().copy());}
    private void chooseTank(int index){if(!selecting||!canOperate()||fluid(index).isEmpty())return;if(fluids.containsKey(index))fluids.remove(index);else fluids.put(index,fluid(index).copy());}
    private String tankLabel(int index){return (index==0?"左罐：":"右罐：")+(fluids.containsKey(index)?"已选":fluid(index).isEmpty()?"空":"未选");}
    private void apply(){
        refresh(available,tanks);if(!selecting)return;
        for(var slot:List.copyOf(items.keySet()))send(0,slot.index);
        for(int index:List.copyOf(fluids.keySet()))send(1,index);
        cancel();
    }
    private static void send(int type,int index){BackpackFunctions.travelerAction(16,type,ItemStack.EMPTY,index);}
    List<BackpackFunctions.Control> controls(){
        var result=new ArrayList<BackpackFunctions.Control>();
        result.add(new BackpackFunctions.Control(0,0,78,()->selecting?"取消选择":"选择清理",()->{if(selecting)cancel();else if(canOperate())selecting=true;},this::canOperate));
        result.add(new BackpackFunctions.Control(82,0,78,()->"清理已选 "+(items.size()+fluids.size()),this::apply,()->selecting&&canOperate()&&(!items.isEmpty()||!fluids.isEmpty())));
        if(tanks!=null)for(int index=0;index<2;index++){int i=index;result.add(new BackpackFunctions.Control(i*82,19,78,()->tankLabel(i),()->chooseTank(i),()->selecting&&canOperate()&&!fluid(i).isEmpty()));}
        return result;
    }
}
