package com.atlanticpho.destiny2mod.menu;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.*;

/** Four ephemeral inputs owned by the open native menu, with vanilla recipes and remainder handling. */
public final class BackpackCrafting {
    public interface Owner { BackpackCrafting destiny2mod$crafting(); }
    private final AbstractContainerMenu owner;
    private final Player player;
    private final TransientCraftingContainer inputs;
    private final ResultContainer output=new ResultContainer();
    private boolean closing;
    public final List<Slot> slots=new ArrayList<>();
    public BackpackCrafting(AbstractContainerMenu owner,Player player){
        this.owner=owner;this.player=player;
        var listener=new AbstractContainerMenu(null,-1){
            public boolean stillValid(Player p){return false;}
            public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
            public void slotsChanged(Container c){update();}
        };
        inputs=new TransientCraftingContainer(listener,2,2);
        for(int i=0;i<4;i++)slots.add(new Slot(inputs,i,-10000,-10000));
        slots.add(new ResultSlot(player,inputs,output,0,-10000,-10000));
    }
    private void update(){
        if(closing||!(player instanceof ServerPlayer sp))return;
        ItemStack result=ItemStack.EMPTY;
        var input=inputs.asCraftInput();
        var recipe=sp.serverLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,sp.serverLevel());
        if(recipe.isPresent()&&output.setRecipeUsed(sp.serverLevel(),sp,recipe.get())){
            var value=recipe.get().value().assemble(input,sp.registryAccess());
            if(value.isItemEnabled(sp.level().enabledFeatures()))result=value;
        }
        output.setItem(0,result);
    }
    public Slot craftingSlot(int index){
        for(int i=0;i<slots.size();i++){
            Slot slot=slots.get(i);
            if(slot.index==index)return slot;
        }
        return null;
    }
    public ItemStack quickMove(Player p,Slot slot){
        if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        var source=slot.getItem();var original=source.copy();
        var destinations=owner.slots.stream().filter(s->s.container==p.getInventory()&&s.getContainerSlot()<36).toList();
        // Never partially transfer a recipe result: remainder processing consumes one recipe.
        if(slot instanceof ResultSlot){int room=0;for(var dest:destinations)if(dest.mayPlace(source)){
            var old=dest.getItem();if(old.isEmpty()||ItemStack.isSameItemSameComponents(old,source))room+=Math.max(0,Math.min(dest.getMaxStackSize(source),source.getMaxStackSize())-old.getCount());
        }if(room<source.getCount())return ItemStack.EMPTY;}
        for(int pass=0;pass<2;pass++)for(var dest:destinations){if(source.isEmpty())break;var old=dest.getItem();
            if(!dest.mayPlace(source)||old.isEmpty()!=(pass==1)||!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,source))continue;
            int n=Math.min(source.getCount(),Math.min(dest.getMaxStackSize(source),source.getMaxStackSize())-old.getCount());
            if(n<=0)continue;if(old.isEmpty())dest.set(source.split(n));else{old.grow(n);source.shrink(n);dest.setChanged();}
        }
        if(source.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onQuickCraft(source,original);
        if(source.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,original);
        if(!(slot instanceof ResultSlot)&&!source.isEmpty())update();
        return original;
    }
    public void close(){
        if(closing||player.level().isClientSide)return;closing=true;output.clearContent();
        for(int i=0;i<4;i++){var stack=inputs.removeItemNoUpdate(i);if(!stack.isEmpty()){
            if(!player.isAlive()||player instanceof ServerPlayer sp&&sp.hasDisconnected())player.drop(stack,false);
            else player.getInventory().placeItemBackInInventory(stack);
        }}
    }
}
