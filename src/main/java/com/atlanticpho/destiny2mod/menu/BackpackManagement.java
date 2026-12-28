package com.atlanticpho.destiny2mod.menu;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentType;
import java.util.*;

/** Native settings adapter; samples never become real inventory items. */
public final class BackpackManagement {
    private static final String CORE="net.p3pp3rf1y.sophisticatedcore.";
    public enum Action { MEMORY_SET, MEMORY_CLEAR, MEMORY_ALL, MEMORY_NONE, MEMORY_MATCH, NO_SORT_SET, NO_SORT_CLEAR, NO_SORT_ALL, NO_SORT_NONE }
    public static Object call(Object target,String name,Object... args){
        for(var m:target.getClass().getMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length){
            var types=m.getParameterTypes();boolean matches=true;
            for(int i=0;i<args.length;i++)if(args[i]!=null&&!box(types[i]).isInstance(args[i])){matches=false;break;}
            if(!matches)continue;
            try{m.setAccessible(true);return m.invoke(target,args);}catch(ReflectiveOperationException e){throw new IllegalStateException(name,e);}
        }
        throw new IllegalStateException("Missing native method: "+name);
    }
    private static Class<?> box(Class<?> c){return c==int.class?Integer.class:c==boolean.class?Boolean.class:c;}
    public static boolean sophisticated(AbstractContainerMenu menu){return menu.getClass().getName().equals("net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer");}
    public static boolean supported(AbstractContainerMenu menu){return sophisticated(menu)||menu.getClass().getName().equals("com.tiviacz.travelersbackpack.inventory.menu.BackpackItemMenu");}
    public static Object wrapper(AbstractContainerMenu menu){return call(menu,sophisticated(menu)?"getStorageWrapper":"getWrapper");}
    public static boolean placed(AbstractContainerMenu menu){
        if(sophisticated(menu))return call(call(menu,"getBackpackContext"),"getType").toString().contains("BLOCK");
        if(menu.getClass().getName().startsWith("com.tiviacz.travelersbackpack.inventory.menu."))return ((Number)call(call(menu,"getWrapper"),"getScreenID")).intValue()==3;
        return false;
    }
    public static int size(AbstractContainerMenu menu){return ((Number)call(call(wrapper(menu),sophisticated(menu)?"getInventoryHandler":"getStorage"),"getSlots")).intValue();}
    private static Object category(AbstractContainerMenu menu,String name){try{return call(call(wrapper(menu),"getSettingsHandler"),"getTypeCategory",Class.forName(CORE+"settings."+name));}catch(ClassNotFoundException e){throw new IllegalStateException(e);}}
    @SuppressWarnings("unchecked") private static List<Pair<Integer,Pair<ItemStack,Boolean>>> memories(AbstractContainerMenu menu){return (List<Pair<Integer,Pair<ItemStack,Boolean>>>)call(wrapper(menu),"getMemorySlots");}
    public static ItemStack memory(AbstractContainerMenu menu,int slot){
        if(sophisticated(menu)){var value=(Optional<?>)call(category(menu,"memory.MemorySettingsCategory"),"getSlotFilterStack",slot,false);return value.isPresent()?(ItemStack)value.get():ItemStack.EMPTY;}
        return memories(menu).stream().filter(p->p.getFirst()==slot).map(p->p.getSecond().getFirst()).findFirst().orElse(ItemStack.EMPTY);
    }
    public static boolean noSort(AbstractContainerMenu menu,int slot){return sophisticated(menu)?(Boolean)call(category(menu,"nosort.NoSortSettingsCategory"),"isSlotSelected",slot):((List<?>)call(wrapper(menu),"getUnsortableSlots")).contains(slot);}
    public static boolean match(AbstractContainerMenu menu){if(sophisticated(menu))return !(Boolean)call(category(menu,"memory.MemorySettingsCategory"),"ignoresNbt");var entries=memories(menu);return !entries.isEmpty()&&entries.stream().allMatch(p->p.getSecond().getSecond());}
    public static void apply(AbstractContainerMenu menu,Action action,int slot,boolean match,ItemStack sample){
        if(!supported(menu)||placed(menu))return;
        int count=size(menu);boolean single=action==Action.MEMORY_SET||action==Action.MEMORY_CLEAR||action==Action.NO_SORT_SET||action==Action.NO_SORT_CLEAR;
        if(single&&(slot<0||slot>=count))return;
        if(sophisticated(menu)){
            boolean memory=action.name().startsWith("MEMORY");Object cat=category(menu,memory?"memory.MemorySettingsCategory":"nosort.NoSortSettingsCategory");
            switch(action){
                case MEMORY_SET->{if(menu.getSlot(slot).hasItem())call(cat,"selectSlot",slot);else if(!sample.isEmpty()){call(cat,"unselectSlot",slot);call(cat,"setFilter",slot,sample.copyWithCount(1));}}
                case MEMORY_CLEAR,NO_SORT_CLEAR->call(cat,"unselectSlot",slot);
                case NO_SORT_SET->call(cat,"selectSlot",slot);
                case MEMORY_ALL,NO_SORT_ALL->call(cat,"selectSlots",0,count);
                case MEMORY_NONE,NO_SORT_NONE->call(cat,"unselectAllSlots");
                case MEMORY_MATCH->call(cat,"setIgnoreNbt",!match);
            }
            if(memory){
                Object inventory=call(wrapper(menu),"getInventoryHandler");
                try{
                    var changed=inventory.getClass().getMethod("onSlotFilterChanged",int.class);
                    changed.setAccessible(true);
                    int from=single?slot:0,to=single?slot+1:count;
                    for(int i=from;i<to;i++)changed.invoke(inventory,i);
                }catch(ReflectiveOperationException e){throw new IllegalStateException("onSlotFilterChanged",e);}
                call(category(menu,"itemdisplay.ItemDisplaySettingsCategory"),"itemsChanged");
            }
            call(menu,"syncClientStorageContentsToClient");
        }else{
            Object wrapper=wrapper(menu);
            if(action.name().startsWith("MEMORY")){
                var list=new ArrayList<>(memories(menu));
                if(action==Action.MEMORY_NONE)list.clear();
                else if(action==Action.MEMORY_MATCH){for(int i=0;i<list.size();i++){var old=list.get(i);var stack=menu.getSlot(old.getFirst()).getItem();if(stack.isEmpty())stack=old.getSecond().getFirst();list.set(i,Pair.of(old.getFirst(),Pair.of(match?stack.copyWithCount(1):stack.getItem().getDefaultInstance(),match)));}}
            else if(action==Action.MEMORY_ALL){
                var existing=new HashMap<Integer,ItemStack>();
                for(var old:list)existing.putIfAbsent(old.getFirst(),old.getSecond().getFirst());
                list.removeIf(row->row.getFirst()>=0&&row.getFirst()<count);
                for(int i=0;i<count;i++){
                    var stack=menu.getSlot(i).getItem();
                    if(stack.isEmpty())stack=existing.getOrDefault(i,ItemStack.EMPTY);
                    if(!stack.isEmpty())list.add(Pair.of(i,Pair.of(match?stack.copyWithCount(1):stack.getItem().getDefaultInstance(),match)));
                }
            }else if(action==Action.MEMORY_CLEAR){
                    list.removeIf(p->p.getFirst()==slot);
                }else{
                    var stack=menu.getSlot(slot).getItem();
                    if(stack.isEmpty()){
                        if(action==Action.MEMORY_SET&&!sample.isEmpty())stack=sample;
                        else for(var old:list)if(old.getFirst()==slot){stack=old.getSecond().getFirst();break;}
                    }
                    if(!stack.isEmpty()){
                        list.removeIf(p->p.getFirst()==slot);
                        list.add(Pair.of(slot,Pair.of(match?stack.copyWithCount(1):stack.getItem().getDefaultInstance(),match)));
                    }
                }
                call(wrapper,"setMemorySlots",list);
            }else{
                @SuppressWarnings("unchecked") var list=new ArrayList<>((List<Integer>)call(wrapper,"getUnsortableSlots"));
                switch(action){case NO_SORT_NONE->list.clear();case NO_SORT_ALL->{list.clear();for(int i=0;i<count;i++)list.add(i);}case NO_SORT_SET->{if(!list.contains(slot))list.add(slot);}case NO_SORT_CLEAR->list.remove(Integer.valueOf(slot));default->{}}
                call(wrapper,"setUnsortableSlots",list);
            }
            try{Object component=Class.forName("com.tiviacz.travelersbackpack.init.ModDataComponents").getField("SLOTS").get(null);call(wrapper,"sendDataToClients",(Object)new DataComponentType<?>[]{(DataComponentType<?>)call(component,"get")});}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        }
        menu.broadcastChanges();
    }
}
