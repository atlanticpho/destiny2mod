package com.atlanticpho.destiny2mod.menu;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import java.util.*;

/** Plans the added 2x2 grid using copies; native 3x3 upgrades keep their own transfer handlers. */
public final class BackpackRecipeTransfer {
    public enum Error { NONE, UNAVAILABLE, TOO_LARGE, MISSING, NO_ROOM }
    public record Plan(Error error,List<Slot> slots,List<ItemStack> values){
        public void apply(){if(error==Error.NONE)for(int i=0;i<slots.size();i++)if(!ItemStack.matches(slots.get(i).getItem(),values.get(i)))slots.get(i).set(values.get(i).copy());}
    }
    private static Plan error(Error e){return new Plan(e,List.of(),List.of());}
    private static Object call(Object o,String method)throws ReflectiveOperationException{return o.getClass().getMethod(method).invoke(o);}
    public static boolean available(AbstractContainerMenu menu){
        if(!(menu instanceof BackpackCrafting.Owner owner)||owner.destiny2mod$crafting()==null)return false;
        try{
            if(menu.getClass().getName().startsWith("net.p3pp3rf1y.sophisticatedbackpacks.")){
                for(var entry:((Map<?,?>)call(menu,"getUpgradeContainers")).entrySet())if(entry.getValue().getClass().getSimpleName().equals("CraftingUpgradeContainer")&&(Boolean)menu.getClass().getMethod("getUpgradeEnabled",int.class).invoke(menu,entry.getKey()))return false;
                return true;
            }
            if(menu.getClass().getName().equals("com.tiviacz.travelersbackpack.inventory.menu.BackpackItemMenu")){
                for(var optional:((Map<?,?>)menu.getClass().getField("mappedSlots").get(menu)).keySet())if(((Optional<?>)optional).filter(v->v.getClass().getSimpleName().equals("CraftingUpgrade")).isPresent())return false;
                return true;
            }
        }catch(ReflectiveOperationException ignored){return false;}
        return false;
    }
    private static List<Slot> sources(AbstractContainerMenu menu,Player player)throws ReflectiveOperationException{
        int count=menu.getClass().getName().startsWith("net.p3pp3rf1y.")?(Integer)call(menu,"getNumberOfStorageInventorySlots"):menu.getClass().getField("BACKPACK_INV_END").getInt(menu);
        var slots=new ArrayList<Slot>();
        for(var slot:menu.slots)if(slot.container==player.getInventory()&&slot.getContainerSlot()<36&&slot.isActive()&&slot.mayPickup(player))slots.add(slot);
        for(int i=0;i<count;i++){var slot=menu.getSlot(i);if(slot.isActive()&&slot.mayPickup(player)&&!slots.contains(slot))slots.add(slot);}
        return slots;
    }
    public static Plan plan(AbstractContainerMenu menu,Player player,CraftingRecipe recipe,boolean maximum){
        if(!available(menu)||!menu.getCarried().isEmpty())return error(Error.UNAVAILABLE);
        if(!recipe.canCraftInDimensions(2,2))return error(Error.TOO_LARGE);
        var ingredients=new ArrayList<>(Collections.nCopies(4,Ingredient.EMPTY));
        if(recipe instanceof ShapedRecipe shaped){
            if(shaped.getWidth()>2||shaped.getHeight()>2)return error(Error.TOO_LARGE);
            for(int y=0;y<shaped.getHeight();y++)for(int x=0;x<shaped.getWidth();x++)ingredients.set(y*2+x,shaped.getIngredients().get(y*shaped.getWidth()+x));
        }else{
            var nonEmpty=recipe.getIngredients().stream().filter(i->!i.isEmpty()).toList();
            if(nonEmpty.size()>4)return error(Error.TOO_LARGE);
            for(int i=0;i<nonEmpty.size();i++)ingredients.set(i,nonEmpty.get(i));
        }
        if(ingredients.stream().allMatch(Ingredient::isEmpty))return error(Error.UNAVAILABLE);
        try{
            var source=sources(menu,player);var grid=((BackpackCrafting.Owner)menu).destiny2mod$crafting().slots.subList(0,4);
            if(grid.stream().anyMatch(s->!s.mayPickup(player)))return error(Error.UNAVAILABLE);
            var all=new ArrayList<>(source);all.addAll(grid);
            var original=all.stream().map(s->s.getItem().copy()).toList();
            var search=new Search(all,source.size(),ingredients,recipe,player);
            var output=new ArrayList<>(Collections.nCopies(4,ItemStack.EMPTY));
            for(int count=maximum?64:1;count>0;count--){
                search.attempts=0;
                var result=search.assign(0,count,original,output);
                if(result!=null)return new Plan(Error.NONE,List.copyOf(all),result);
            }
            return error(search.hadIngredients?Error.NO_ROOM:Error.MISSING);
        }catch(ReflectiveOperationException e){return error(Error.UNAVAILABLE);}
    }
    private static final class Search {
        final List<Slot> slots;final int sourceCount;final List<Ingredient> ingredients;final CraftingRecipe recipe;final Player player;
        int attempts;boolean hadIngredients;
        Search(List<Slot> slots,int sourceCount,List<Ingredient> ingredients,CraftingRecipe recipe,Player player){this.slots=slots;this.sourceCount=sourceCount;this.ingredients=ingredients;this.recipe=recipe;this.player=player;}
        List<ItemStack> assign(int index,int count,List<ItemStack> stock,List<ItemStack> output){
            if(++attempts>16384)return null;
            if(index==4){
                if(!recipe.matches(CraftingInput.of(2,2,output),player.level()))return null;
                hadIngredients=true;var result=new ArrayList<ItemStack>();stock.forEach(s->result.add(s.copy()));
                for(int i=sourceCount;i<result.size();i++){
                    var left=result.get(i).copy();
                    for(int pass=0;pass<2;pass++)for(int j=0;j<sourceCount&&!left.isEmpty();j++){
                        boolean empty=pass==1;
                        var dest=slots.get(j);var old=result.get(j);
                        if(old.isEmpty()!=empty||!dest.mayPlace(left)||!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,left))continue;
                        int n=Math.min(left.getCount(),Math.max(0,Math.min(left.getMaxStackSize(),dest.getMaxStackSize(left))-old.getCount()));
                        if(n==0)continue;if(old.isEmpty())result.set(j,left.split(n));else{old.grow(n);left.shrink(n);}
                    }
                    if(!left.isEmpty())return null;
                }
                for(int i=0;i<4;i++)result.set(sourceCount+i,output.get(i));
                return result;
            }
            if(ingredients.get(index).isEmpty())return assign(index+1,count,stock,output);
            var tried=new ArrayList<ItemStack>();
            candidates: for(var candidate:stock){
                if(candidate.isEmpty()||!ingredients.get(index).test(candidate))continue;
                for(var prior:tried)if(ItemStack.isSameItemSameComponents(prior,candidate))continue candidates;
                tried.add(candidate);var dest=slots.get(sourceCount+index);
                if(!dest.mayPlace(candidate)||count>Math.min(candidate.getMaxStackSize(),dest.getMaxStackSize(candidate)))continue;
                long total=0;
                for(var item:stock)if(ItemStack.isSameItemSameComponents(item,candidate))total+=item.getCount();
                if(total<count)continue;
                var next=new ArrayList<ItemStack>(stock.size());
                for(var item:stock)next.add(item.copy());
                int needed=count;
                for(var s:next)if(needed>0&&ItemStack.isSameItemSameComponents(s,candidate)){int n=Math.min(needed,s.getCount());s.shrink(n);needed-=n;}
                output.set(index,candidate.copyWithCount(count));var result=assign(index+1,count,next,output);if(result!=null)return result;
            }
            output.set(index,ItemStack.EMPTY);return null;
        }
    }
}
