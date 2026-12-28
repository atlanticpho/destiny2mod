package com.atlanticpho.destiny2mod.client.gui;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.*;
import java.util.function.Supplier;

/** Version-audited native controls: setters send the owning mod's normal packets. */
final class BackpackFunctions {
    record Panel(String key,String title,String kind,int id,Object value,List<Slot> slots){}
    record Control(int x,int y,int width,Supplier<String> label,Runnable action,Supplier<Boolean> active){
        Control(int x,int y,int width,Supplier<String> label,Runnable action){this(x,y,width,label,action,()->true);}
    }
    record Caption(int x,int y,int width,Supplier<String> text){}
    record Tank(FluidStack fluid,int capacity){}
    record Cooking(float progress,float fuel){}
    final AbstractContainerMenu menu;final boolean sophisticated;final TravelerTrashSelection trash;
    private Object memoryCategory,noSortCategory;
    private net.minecraft.core.component.DataComponentType<?> travelerUpgrades;
    List<Panel> panels=List.of();
    BackpackFunctions(AbstractContainerMenu menu,boolean sophisticated){
        this.menu=menu;this.sophisticated=sophisticated;trash=new TravelerTrashSelection(menu);
        BackpackClientAccess.prepare(()->{
            BackpackClientAccess.bind(menu);
            if(sophisticated){
                for(String type:List.of("upgrades.mobcatcher.MobCatcherStorage","backpack.wrapper.IBackpackWrapper","backpack.BackpackStorage","network.MobCatcherReleasePayload"))BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedbackpacks."+type);
                for(String type:List.of("settings.memory.MemorySettingsCategory","settings.nosort.NoSortSettingsCategory","settings.memory.MemorySettingsTab","client.gui.controls.ButtonDefinitions","common.gui.IFilterSlot","compat.recipeviewers.common.SetGhostSlotPayload"))BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedcore."+type);
            }else{
                for(String type:List.of("inventory.upgrades.IEnable","common.BackpackAbilities","config.TravelersBackpackConfig","init.ModDataComponents","inventory.menu.slot.FilterSlotItemHandler","network.ServerboundActionTagPacket","network.ServerboundFilterSettingsPacket","network.ServerboundFilterTagsPacket"))BackpackClientAccess.type("com.tiviacz.travelersbackpack."+type);
                travelerUpgrades=(net.minecraft.core.component.DataComponentType<?>)invoke(field(BackpackClientAccess.type("com.tiviacz.travelersbackpack.init.ModDataComponents"),"UPGRADES"),"get");
            }
            refreshSettings();
        });
    }
    static Object invoke(Object target,String method){return BackpackClientAccess.call(target,method);}
    static Object invoke(Object target,String method,Object...args){return BackpackClientAccess.call(target,method,args);}
    static Object field(Object target,String name){return BackpackClientAccess.field(target,name);}
    static void travelerAction(int action,int slot,boolean value,int type){
        var tag=new CompoundTag();tag.putInt("ActionType",action);tag.putInt("Arg0",slot);tag.putBoolean("Arg1",value);tag.putInt("Arg2",type);tag.putBoolean("Arg3",true);
        PacketDistributor.sendToServer((CustomPacketPayload)BackpackClientAccess.construct(BackpackClientAccess.type("com.tiviacz.travelersbackpack.network.ServerboundActionTagPacket"),tag));
    }
    static void travelerAction(int action,Object... args){invoke(BackpackClientAccess.type("com.tiviacz.travelersbackpack.network.ServerboundActionTagPacket"),"create",action,args);}
    Object wrapper(){return invoke(menu,sophisticated?"getStorageWrapper":"getWrapper");}
    Object upgradeRevision(){return sophisticated?null:((ItemStack)invoke(wrapper(),"getBackpackStack")).get(travelerUpgrades);}
    Object capturedRevision(){
        if(!sophisticated)return null;
        var uuid=(Optional<?>)invoke(wrapper(),"getContentsUuid");if(uuid.isEmpty())return null;
        var storage=invoke(BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage"),"get");
        return ((net.minecraft.nbt.CompoundTag)invoke(storage,"getOrCreateBackpackContents",uuid.get())).get("capturedMobs");
    }
    boolean toolSlotsShown(){return !sophisticated&&(Boolean)invoke(wrapper(),"showToolSlots");}
    int sleepingBagColor(){return sophisticated?-1:(Integer)invoke(wrapper(),"getSleepingBagColor");}
    private void refreshSettings(){
        var wrapped=wrapper();
        if(sophisticated){var settings=invoke(wrapped,"getSettingsHandler");
            memoryCategory=invoke(settings,"getTypeCategory",BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedcore.settings.memory.MemorySettingsCategory"));
            noSortCategory=invoke(settings,"getTypeCategory",BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedcore.settings.nosort.NoSortSettingsCategory"));
        }
    }
    @SuppressWarnings("unchecked") private List<Pair<Integer,Pair<ItemStack,Boolean>>> memories(){return (List<Pair<Integer,Pair<ItemStack,Boolean>>>)invoke(wrapper(),"getMemorySlots");}
    boolean match(){
        if(sophisticated)return !(Boolean)invoke(memoryCategory,"ignoresNbt");
        var slots=memories();
        for(var slot:slots)if(!slot.getSecond().getSecond())return false;
        return !slots.isEmpty();
    }
    // Vanilla invokes renderSlot separately. Borrow the two live Traveler lists
    // only across those callbacks and the tooltip in the same render.
    private List<Pair<Integer,Pair<ItemStack,Boolean>>> drawnMemories;
    private List<?> drawnUnsortable;
    @SuppressWarnings("unchecked") void beginSlotDraw(){
        var bag=wrapper();
        drawnMemories=(List<Pair<Integer,Pair<ItemStack,Boolean>>>)invoke(bag,"getMemorySlots");
        drawnUnsortable=(List<?>)invoke(bag,"getUnsortableSlots");
    }
    void endSlotDraw(){drawnMemories=null;drawnUnsortable=null;}
    ItemStack memory(int slot){
        if(sophisticated){var stack=(Optional<?>)invoke(memoryCategory,"getSlotFilterStack",slot,false);return stack.isPresent()?(ItemStack)stack.get():ItemStack.EMPTY;}
        for(var row:drawnMemories)if(row.getFirst()==slot)return row.getSecond().getFirst();
        return ItemStack.EMPTY;
    }
    boolean noSort(int slot){return sophisticated?(Boolean)invoke(noSortCategory,"isSlotSelected",slot):drawnUnsortable.contains(slot);}
    void prepareDisplayAccess(List<Slot> storage){
        for(var panel:panels){
            for(var control:controls(panel)){control.label().get();control.active().get();}
            for(var caption:captions(panel))caption.text().get();
            if(panel.kind().equals("cooking"))cooking(panel,net.minecraft.client.Minecraft.getInstance().level.getGameTime());
            if(panel.kind().equals("tank"))tanks(panel);
        }
        if(sophisticated){if(!storage.isEmpty()){memory(storage.getFirst().index);noSort(storage.getFirst().index);}}
        else{memories();invoke(wrapper(),"getUnsortableSlots");}
    }
    @SuppressWarnings("unchecked") void refresh(){
        refreshSettings();
        var list=new ArrayList<Panel>();list.add(new Panel("storage","储物 / 合成","storage",-1,null,List.of()));
        var upgrades=new ArrayList<Slot>();var nativePanels=new ArrayList<Panel>();
        if(sophisticated){
            int start=(Integer)invoke(menu,"getInventorySlotsSize"),count=(Integer)invoke(menu,"getNumberOfUpgradeSlots");
            for(int i=0;i<count;i++)upgrades.add(menu.getSlot(start+i));
            for(var e:((Map<Integer,?>)invoke(menu,"getUpgradeContainers")).entrySet()){
                var obj=e.getValue();var p=panel(e.getKey(),obj,(List<Slot>)invoke(obj,"getSlots"));nativePanels.add(p);
                if(autoCooking(obj)){
                    nativePanels.add(filterPanel(p,"input","原料过滤","item_filter",invoke(obj,"getInputFilterLogicContainer")));
                    nativePanels.add(filterPanel(p,"fuel","燃料过滤","fuel_filter",invoke(obj,"getFuelFilterLogicContainer")));
                }else if(advancedFeeding(obj))nativePanels.add(filterPanel(p,"food","食物过滤","item_filter",invoke(obj,"getFilterLogicContainer")));
                else if(pickupOrMagnet(obj))nativePanels.add(filterPanel(p,"collection","收集过滤",upgradePath(obj).startsWith("advanced_")?"item_filter":"basic_filter",invoke(obj,"getFilterLogicContainer")));
                else if(voiding(obj))nativePanels.add(filterPanel(p,"void","销毁过滤",upgradePath(obj).startsWith("advanced_")?"item_filter":"basic_filter",invoke(obj,"getFilterLogicContainer")));
                else if(compacting(obj))nativePanels.add(filterPanel(p,"compacting","压缩过滤",upgradePath(obj).startsWith("advanced_")?"item_filter":"basic_filter",invoke(obj,"getFilterLogicContainer")));
                else if(Set.of("io_filter","restock","deposit","toolswapper").contains(p.kind))nativePanels.add(filterPanel(p,"filter","物品过滤",upgradePath(obj).startsWith("advanced_")?"item_filter":"basic_filter",invoke(obj,"getFilterLogicContainer")));
            }
            var wrappers=(Map<Integer,?>)invoke(invoke(invoke(menu,"getStorageWrapper"),"getUpgradeHandler"),"getSlotWrappers");
            var containers=(Map<Integer,?>)invoke(menu,"getUpgradeContainers");
            for(var e:wrappers.entrySet())if(!containers.containsKey(e.getKey())){
                var stack=(ItemStack)invoke(e.getValue(),"getUpgradeStack");
                nativePanels.add(new Panel("passive:"+e.getKey(),stack.getHoverName().getString(),"passive",e.getKey(),e.getValue(),List.of()));
            }
            for(var mob:BackpackUpgradeExtras.capturedMobs(menu))nativePanels.add(new Panel("mob:"+invoke(mob,"id"),(String)invoke(mob,"displayName"),"captured_mob",-5,mob,List.of()));
        }else{
            var wrapper=invoke(menu,"getWrapper");
            if(hasWornAbility(wrapper))list.add(new Panel("ability","背包能力","ability",-4,wrapper,List.of()));
            int toolStart=(Integer)field(menu,"TOOL_START"),toolEnd=(Integer)field(menu,"TOOL_END");
            if(toolEnd>toolStart)list.add(new Panel("tools","工具槽","tools",-2,wrapper,(Boolean)invoke(wrapper,"showToolSlots")?java.util.stream.IntStream.range(toolStart,toolEnd).mapToObj(menu::getSlot).toList():List.of()));
            if(canUseSleepingBag(wrapper))list.add(new Panel("sleeping","睡袋","sleeping",-3,wrapper,List.of()));
            upgrades.addAll((List<Slot>)field(menu,"upgradeSlot"));
            for(var e:((Map<Optional<?>,List<Integer>>)field(menu,"mappedSlots")).entrySet())if(e.getKey().isPresent()){
                var obj=e.getKey().get();int id=(Integer)invoke(obj,"getDataHolderSlot");nativePanels.add(panel(id,obj,e.getValue().stream().map(menu::getSlot).toList()));
                if(travelerVoid(obj))nativePanels.add(new Panel("trash:"+id,"手动清理","trash",id,obj,List.of()));
            }
        }
        list.add(new Panel("upgrades","升级插槽","upgrades",-1,null,upgrades));
        trash.refresh(!sophisticated&&nativePanels.stream().anyMatch(p->p.kind.equals("trash")),nativePanels.stream().filter(p->p.kind.equals("tank")).map(Panel::value).findFirst().orElse(null));
        nativePanels.sort(Comparator.comparingInt(Panel::id));list.addAll(nativePanels);panels=list;
    }
    private Panel panel(int id,Object value,List<Slot> slots){
        var name=value.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        boolean cooking=name.equals("cookingupgradecontainer")||autoCooking(value)||inherits(value,"com.tiviacz.travelersbackpack.inventory.upgrades.smelting.AbstractSmeltingUpgrade");
        String kind=cooking?"cooking":!sophisticated&&travelerCollection(value)?"traveler_collection":!sophisticated&&name.equals("refillupgrade")?"refill":sophisticated&&compacting(value)?"compacting":sophisticated&&voiding(value)?"voiding":sophisticated&&pickupOrMagnet(value)?(name.equals("magnetupgradecontainer")?"magnet":"pickup"):name.contains("feeding")?"feeding":name.contains("xppump")?"xp":name.equals("pumpupgradecontainer")?"pump":name.contains("tank")?"tank":name.contains("crafting")?"crafting":BackpackUpgradeExtras.kind(value);
        var stack=(ItemStack)invoke(value,sophisticated?"getUpgradeStack":"getDataHolderStack");
        if(kind.equals("feeding")&&sophisticated){@SuppressWarnings("unchecked") var filters=(List<Slot>)invoke(invoke(value,"getFilterLogicContainer"),"getFilterSlots");slots=filters;}
        if(autoCooking(value)){@SuppressWarnings("unchecked") var cookingSlots=(List<Slot>)invoke(invoke(value,"getCookingLogicContainer"),"getCookingSlots");slots=cookingSlots;}
        if(sophisticated&&advancedFeeding(value))slots=List.of();
        if(sophisticated&&pickupOrMagnet(value))slots=List.of();
        if(sophisticated&&voiding(value))slots=List.of();
        if(sophisticated&&compacting(value))slots=List.of();
        if(kind.equals("sb_refill")){@SuppressWarnings("unchecked") var samples=(List<Slot>)invoke(invoke(value,"getFilterLogicContainer"),"getFilterSlots");slots=samples;}
        if(Set.of("io_filter","restock","deposit","toolswapper").contains(kind))slots=List.of();
        if(kind.equals("traveler_collection")&&setting(value,0)==2)slots=List.of();
        String mode=kind.equals("traveler_collection")?":"+setting(value,0)+":"+setting(value,1):"";
        if(kind.equals("alchemy")){
            var key=new StringBuilder("upgrade:").append(id);
            for(int i=0;i<slots.size();i++)key.append(':').append(invoke(value,"getCondition",i)).append(':').append(slots.get(i).hasItem());
            return new Panel(key.toString(),stack.getHoverName().getString(),kind,id,value,slots);
        }
        return new Panel("upgrade:"+id+mode,stack.getHoverName().getString(),kind,id,value,slots);
    }
    private static boolean autoCooking(Object value){return value.getClass().getSimpleName().equals("AutoCookingUpgradeContainer");}
    private static boolean voiding(Object value){return value.getClass().getSimpleName().equals("VoidUpgradeContainer");}
    private static boolean compacting(Object value){return value.getClass().getSimpleName().equals("CompactingUpgradeContainer");}
    private static boolean travelerVoid(Object value){return value.getClass().getSimpleName().equals("VoidUpgrade");}
    private static boolean travelerCollection(Object value){return Set.of("AutoPickupUpgrade","MagnetUpgrade","VoidUpgrade").contains(value.getClass().getSimpleName());}
    private static String upgradePath(Object value){return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(((ItemStack)invoke(value,"getUpgradeStack")).getItem()).getPath();}
    private static boolean pickupOrMagnet(Object value){return Set.of("ContentsFilteredUpgradeContainer","MagnetUpgradeContainer").contains(value.getClass().getSimpleName())&&Set.of("pickup_upgrade","advanced_pickup_upgrade","magnet_upgrade","advanced_magnet_upgrade").contains(upgradePath(value));}
    private static boolean contentsFilter(Object filter){return filter.getClass().getSimpleName().equals("ContentsFilterLogicContainer");}
    private static boolean depositFilter(Object filter){return filter.getClass().getSimpleName().equals("DepositFilterLogicContainer");}
    static boolean storageFilter(Object filter){return contentsFilter(filter)&&invoke(filter,"getFilterType").toString().equals("STORAGE")||depositFilter(filter)&&invoke(filter,"getDepositFilterType").toString().equals("INVENTORY");}
    private boolean advancedFeeding(Object value){return sophisticated&&value.getClass().getSimpleName().equals("FeedingUpgradeContainer")&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(((ItemStack)invoke(value,"getUpgradeStack")).getItem()).getPath().equals("advanced_feeding_upgrade");}
    @SuppressWarnings("unchecked") private Panel filterPanel(Panel owner,String key,String title,String kind,Object filter){
        var samples=(List<Slot>)invoke(filter,"getFilterSlots");
        boolean stored=storageFilter(filter),tags=tagMode(filter);
        if(contentsFilter(filter)||depositFilter(filter))for(var slot:samples)invoke(slot,"setEnabled",!stored);
        var slots=stored?List.<Slot>of():tags?List.of((Slot)invoke(filter,"getTagSelectionSlot")):samples;
        return new Panel(owner.key+":"+key+":"+stored+":"+tags,title,kind,owner.id,filter,slots);
    }
    static boolean tagMode(Object filter){return invoke(filter,"getPrimaryMatch").toString().equals("TAGS");}
    private static boolean filterPanel(Panel p){return p.kind.equals("item_filter")||p.kind.equals("fuel_filter")||p.kind.equals("basic_filter");}
    private static boolean inherits(Object value,String name){for(var type=value.getClass();type!=null;type=type.getSuperclass())if(type.getName().equals(name))return true;return false;}
    private final Set<Object> openedInline=Collections.newSetFromMap(new IdentityHashMap<>());
    void openInline(){
        stale: for(var it=openedInline.iterator();it.hasNext();){
            var value=it.next();
            for(int i=0;i<panels.size();i++)if(Objects.equals(value,panels.get(i).value))continue stale;
            it.remove();
        }
        for(var p:panels){if(p.value==null||p.kind.equals("passive")||p.kind.equals("captured_mob")||p.kind.equals("crafting")||p.kind.equals("tools")||p.kind.equals("sleeping")||p.kind.equals("ability")||p.kind.equals("trash")||filterPanel(p)||!openedInline.add(p.value))continue;
        if(sophisticated)invoke(p.value,"setIsOpen",true);
        else if((Boolean)invoke(p.value,"hasTab")&&!(Boolean)invoke(p.value,"isTabOpened"))travelerAction(0,p.id,true,0);
    }}
    private boolean enabled(Panel p){if(sophisticated)return (Boolean)invoke(menu,"getUpgradeEnabled",p.id);
        return (Boolean)invoke(p.value,"isEnabled",p.value);
    }
    private boolean toggleable(Panel p){if(sophisticated)return (Boolean)invoke(p.kind.equals("passive")?p.value:invoke(p.value,"getUpgradeWrapper"),"canBeDisabled");
        return BackpackClientAccess.type("com.tiviacz.travelersbackpack.inventory.upgrades.IEnable").isInstance(p.value);
    }
    private void toggle(Panel p){if(sophisticated)invoke(menu,"setUpgradeEnabled",p.id,!enabled(p));else travelerAction(0,p.id,!enabled(p),1);}
    List<Control> controls(Panel p){
        if(p.value==null||p.kind.equals("fuel_filter"))return List.of();
        var v=p.value;
        if(p.kind.equals("trash"))return trash.controls();
        if(p.kind.equals("ability"))return List.of(new Control(0,0,160,()->"特殊能力："+((Boolean)invoke(v,"isAbilityEnabled")?"开":"关"),()->{if(hasWornAbility(v)&&abilityAllowed(v))travelerPacket(14,!(Boolean)invoke(v,"isAbilityEnabled"));},()->hasWornAbility(v)&&abilityAllowed(v)));
        if(p.kind.equals("tools"))return List.of(new Control(0,0,160,()->"工具槽："+((Boolean)invoke(v,"showToolSlots")?"展开":"收起"),()->travelerPacket(8,!(Boolean)invoke(v,"showToolSlots"))));
        if(p.kind.equals("sleeping"))return List.of(new Control(0,0,78,()->"使用睡袋",()->sleepingBag(v,false)),new Control(82,0,78,()->"卸下睡袋",()->sleepingBag(v,true)));
        var controls=new ArrayList<Control>();
        if(p.kind.equals("captured_mob")){
            BackpackUpgradeExtras.appendControls(p,menu,controls);
            return controls;
        }
        if(p.kind.equals("item_filter")||p.kind.equals("basic_filter")){
            boolean advanced=p.kind.equals("item_filter");
            if(contentsFilter(v))controls.add(new Control(0,0,advanced?78:160,()->"过滤："+label(invoke(v,"getFilterType")),()->cycleContentsFilter(v)));
            else if(depositFilter(v))controls.add(new Control(0,0,advanced?78:160,()->"过滤："+label(invoke(v,"getDepositFilterType")),()->cycleEnum(v,"getDepositFilterType","setDepositFilterType")));
            else controls.add(new Control(0,0,advanced?78:160,()->"过滤："+((Boolean)invoke(v,"isAllowList")?"白名单":"黑名单"),()->invoke(v,"setAllowList",!(Boolean)invoke(v,"isAllowList"))));
            if(!advanced)return controls;
            controls.add(new Control(82,0,78,()->"匹配："+label(invoke(v,"getPrimaryMatch")),()->{cycleEnum(v,"getPrimaryMatch","setPrimaryMatch");if(contentsFilter(v)&&tagMode(v)&&storageFilter(v))cycleContentsFilter(v);}));
            if(tagMode(v)){
                controls.add(new Control(0,19,160,()->"标签："+((Boolean)invoke(v,"shouldMatchAnyTag")?"满足任意":"满足全部"),()->invoke(v,"setMatchAnyTag",!(Boolean)invoke(v,"shouldMatchAnyTag"))));
                controls.add(new Control(0,38,119,()->"候选："+selectedTag(v,true),()->invoke(v,"selectNextTagToAdd")));
                controls.add(new Control(123,38,37,()->"添加",()->invoke(v,"addSelectedTag")));
                controls.add(new Control(0,57,119,()->"已选："+selectedTag(v,false),()->invoke(v,"selectNextTagToRemove")));
                controls.add(new Control(123,57,37,()->"移除",()->invoke(v,"removeSelectedTag")));
            }else{
                controls.add(bool(v,"shouldMatchDurability","setMatchDurability","匹配耐久",0,19,78));
                controls.add(bool(v,"shouldMatchNbt","setMatchNbt","匹配组件",82,19,78));
            }
            return controls;
        }
        if(toggleable(p))controls.add(new Control(0,0,78,()->enabled(p)?"功能：开":"功能：关",()->toggle(p)));
        if(!sophisticated)controls.add(new Control(82,0,78,()->"卸下升级",()->travelerAction(9,p.id,false,0)));
        
        if(p.kind.equals("traveler_collection")){
            controls.add(new Control(0,19,78,()->switch(setting(v,0)){case 0->"过滤：白名单";case 1->"过滤：黑名单";default->"过滤：背包内容";},()->travelerCollectionMode(v,0,v.getClass().getSimpleName().equals("MagnetUpgrade")?2:3)));
            controls.add(new Control(82,19,78,()->switch(setting(v,1)){case 0->"匹配：物品";case 1->"匹配：MOD";default->"匹配：标签";},()->travelerCollectionMode(v,1,3)));
            if(setting(v,1)==2){
                controls.add(new Control(0,38,119,()->"候选："+travelerTagLabel(p,true),()->cycleTravelerTag(p,true)));
                controls.add(new Control(123,38,37,()->"添加",()->editTravelerTag(p,true),()->!travelerTags(p,true).isEmpty()));
                controls.add(new Control(0,57,119,()->"已选："+travelerTagLabel(p,false),()->cycleTravelerTag(p,false)));
                controls.add(new Control(123,57,37,()->"移除",()->editTravelerTag(p,false),()->!travelerTags(p,false).isEmpty()));
            }else controls.add(new Control(0,38,160,()->"匹配组件："+(setting(v,2)==0?"开":"关"),()->filter(v,2,2)));
        }else if(p.kind.equals("compacting")){
            controls.add(bool(v,"shouldWorkInGUI","setShouldWorkdInGUI","界面内生效",0,19,160));
            controls.add(new Control(0,38,160,()->"压缩："+((Boolean)invoke(v,"shouldCompactNonUncraftable")?"包括不可还原":"仅可还原"),()->invoke(v,"setCompactNonUncraftable",!(Boolean)invoke(v,"shouldCompactNonUncraftable"))));
        }else if(p.kind.equals("voiding")){
            controls.add(bool(v,"shouldWorkInGUI","setShouldWorkdInGUI","界面内生效",0,19,160));
            controls.add(new Control(0,38,160,()->"销毁："+voidMode(v),()->cycleVoidMode(v)));
        }else if(p.kind.equals("magnet")){
            controls.add(bool(v,"shouldPickupItems","setPickupItems","收集物品",0,19,78));
            controls.add(bool(v,"shouldPickupXp","setPickupXp","收集经验",82,19,78));
        }else if(p.kind.equals("crafting")){
            controls.add(new Control(0,19,160,()->"快速产物："+(toStorage(p)?"背包":"物品栏"),()->setToStorage(p,!toStorage(p))));
            if(sophisticated)controls.add(bool(v,"shouldRefillCraftingGrid","setRefillCraftingGrid","自动补料",0,38,160));
        }else if(p.kind.equals("cooking")){
            if(!sophisticated)controls.add(new Control(0,19,160,()->"快速产物："+(toStorage(p)?"背包":"物品栏"),()->setToStorage(p,!toStorage(p))));
        }else if(p.kind.equals("pump")){
            controls.add(new Control(0,19,160,()->"方向："+((Boolean)invoke(v,"isInput")?"抽入背包":"排出背包"),()->invoke(v,"setIsInput",!(Boolean)invoke(v,"isInput"))));
            if(advancedPump(p)){
                controls.add(bool(v,"shouldInteractWithFluidHandlers","setInteractWithFluidHandlers","储罐 / 管道",0,38,160));
                controls.add(bool(v,"shouldInteractWithWorld","setInteractWithWorld","周围流体",0,57,78));
                controls.add(bool(v,"shouldInteractWithHand","setInteractWithHand","手持容器",82,57,78));
            }
        }else if(p.kind.equals("feeding")){
            if(sophisticated){
                controls.add(new Control(0,19,160,()->"进食："+label(invoke(v,"getFeedAtHungerLevel")),()->cycleEnum(v,"getFeedAtHungerLevel","setFeedAtHungerLevel")));
                controls.add(bool(v,"shouldFeedImmediatelyWhenHurt","setFeedImmediatelyWhenHurt","受伤立即进食",0,38,160));
                var filter=invoke(v,"getFilterLogicContainer");
                if(!advancedFeeding(v)){
                    controls.add(bool(filter,"isAllowList","setAllowList","白名单",0,57,78));
                    controls.add(bool(filter,"shouldMatchNbt","setMatchNbt","匹配组件",82,57,78));
                }
            }else{
                controls.add(new Control(0,19,160,()->"过滤："+(setting(v,0)==0?"仅允许列表":"排除列表"),()->filter(v,0,2)));
                controls.add(new Control(0,38,160,()->switch(setting(v,1)){case 0->"进食：饥饿即进食";case 1->"进食：缺半份营养";default->"进食：缺整份营养";},()->filter(v,1,3)));
                controls.add(new Control(0,57,160,()->"负面食物："+(setting(v,2)==0?"禁止":"允许"),()->filter(v,2,2)));
            }
        }else if(p.kind.equals("xp")){
            controls.add(new Control(0,19,160,()->"自动："+label(invoke(v,"getDirection")),()->cycleEnum(v,"getDirection","setDirection")));
            controls.add(number(v,"getLevel","setLevel","保留等级",98,38,-1,0));controls.add(number(v,"getLevel","setLevel","保留等级",140,38,1,0));
            controls.add(number(v,"getLevelsToStore","setLevelsToStore","存入量",98,57,-1,1));controls.add(number(v,"getLevelsToStore","setLevelsToStore","存入量",140,57,1,1));
            controls.add(number(v,"getLevelsToTake","setLevelsToTake","取出量",98,76,-1,1));controls.add(number(v,"getLevelsToTake","setLevelsToTake","取出量",140,76,1,1));
            controls.add(action(v,"storeLevels","存入经验",0,95));controls.add(action(v,"takeLevels","取出经验",82,95));
            controls.add(action(v,"storeAllExperience","全部存入",0,114));controls.add(action(v,"takeAllExperience","全部取出",82,114));
            controls.add(bool(v,"shouldMendItems","setMendItems","经验修补",0,133,160));
        }
        BackpackUpgradeExtras.appendControls(p,menu,controls);
        return controls;
    }
    private boolean toStorage(Panel p){return sophisticated?(Boolean)invoke(p.value,"shouldShiftClickIntoStorage"):(Boolean)invoke(p.value,"shiftClickToBackpack",invoke(p.value,"getDataHolderStack"));}
    private static void travelerPacket(int type,Object...args){travelerAction(type,args);}
    private static boolean hasWornAbility(Object wrapper){
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if(player==null||(Integer)invoke(wrapper,"getScreenID")!=2||!(Boolean)invoke(wrapper,"isOwner",player))return false;
        return ((List<?>)field(BackpackClientAccess.type("com.tiviacz.travelersbackpack.common.BackpackAbilities"),"ITEM_ABILITIES_LIST")).contains(((ItemStack)invoke(wrapper,"getBackpackStack")).getItem());
    }
    private static boolean abilityAllowed(Object wrapper){
        return (Boolean)invoke(BackpackClientAccess.type("com.tiviacz.travelersbackpack.common.BackpackAbilities"),"isAbilityEnabledInConfig",invoke(wrapper,"getBackpackStack"));
    }
    private static String abilityStatus(Object wrapper){
        if(!abilityAllowed(wrapper))return "服务器已禁用此能力";
        int ticks=(Integer)invoke(wrapper,"getCooldown");
        if(ticks>0){int seconds=ticks/20;return "冷却 "+seconds/60+":"+String.format(Locale.ROOT,"%02d",seconds%60);}
        return (Boolean)invoke(wrapper,"isAbilityEnabled")?"已启用":"已关闭";
    }
    private static boolean canUseSleepingBag(Object wrapper){
        if((Integer)invoke(wrapper,"getScreenID")!=2||(Integer)invoke(wrapper,"getSleepingBagColor")==-1)return false;
        var player=net.minecraft.client.Minecraft.getInstance().player;if(player==null||!(Boolean)invoke(wrapper,"isOwner",player))return false;
        var config=field(BackpackClientAccess.type("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig"),"SERVER");return (Boolean)invoke(field(field(config,"backpackSettings"),"quickSleepingBag"),"get");
    }
    private static void sleepingBag(Object wrapper,boolean detach){if(canUseSleepingBag(wrapper))travelerPacket(4,net.minecraft.client.Minecraft.getInstance().player.blockPosition(),true,detach);}
    private boolean advancedPump(Panel p){return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(((ItemStack)invoke(p.value,"getUpgradeStack")).getItem()).getPath().equals("advanced_pump_upgrade");}
    int fluidFilterCount(Panel p){return p.kind.equals("pump")&&advancedPump(p)?(Integer)invoke(invoke(p.value,"getFluidFilterContainer"),"getNumberOfFluidFilters"):0;}
    FluidStack filterFluid(Panel p,int index){return (FluidStack)invoke(invoke(p.value,"getFluidFilterContainer"),"getFluid",index);}
    void clickFluidFilter(Panel p,int index){invoke(invoke(p.value,"getFluidFilterContainer"),"slotClick",index);}
    Panel voidFilterOwner(Panel filter){
        if(filterPanel(filter))for(var owner:panels)
            if(owner.id==filter.id&&owner.kind.equals("voiding"))return owner;
        return null;
    }
    boolean clickMixedFluidFilter(Panel owner,int index){return (Boolean)invoke(invoke(owner.value,"getFluidFilterContainer"),"slotClick",index);}
    private static String voidMode(Object container){return switch(invoke(container,"getVoidType").toString()){case "ALWAYS"->"始终";case "SLOT_OVERFLOW"->"槽位溢出";case "STORAGE_OVERFLOW"->"背包溢出";default->throw new IllegalStateException("Unknown native void mode");};}
    private static void cycleVoidMode(Object container){
        var current=(Enum<?>)invoke(container,"getVoidType");var values=current.getDeclaringClass().getEnumConstants();int next=(current.ordinal()+1)%values.length;
        if(((Enum<?>)values[next]).name().equals("ALWAYS")&&!(Boolean)invoke(invoke(container,"getUpgradeWrapper"),"isVoidAlwaysEnabled"))next=(next+1)%values.length;
        invoke(container,"setVoidType",values[next]);
    }
    private void setToStorage(Panel p,boolean value){if(sophisticated)invoke(p.value,"setShiftClickIntoStorage",value);else travelerAction(0,p.id,value,2);}
    boolean cookingRequiresWear(){return !sophisticated&&(Integer)invoke(invoke(menu,"getWrapper"),"getScreenID")==1;}
    Cooking cooking(Panel p,long gameTime){
        Object logic=sophisticated?invoke(p.value,autoCooking(p.value)?"getCookingLogicContainer":"getSmeltingLogicContainer"):p.value;
        long finish=((Number)invoke(logic,sophisticated?"getCookTimeFinish":"getCookingFinishTime")).longValue();
        int total=((Number)invoke(logic,sophisticated?"getCookTimeTotal":"getCookingTotalTime")).intValue();
        long burnFinish=((Number)invoke(logic,sophisticated?"getBurnTimeFinish":"getBurnFinishTime")).longValue();
        int burnTotal=((Number)invoke(logic,sophisticated?"getBurnTimeTotal":"getBurnTotalTime")).intValue();
        return new Cooking(total<=0||finish<=0?0:Math.clamp(1-(finish-gameTime)/(float)total,0,1),burnTotal<=0?0:Math.clamp((burnFinish-gameTime)/(float)burnTotal,0,1));
    }
    List<Caption> captions(Panel panel){
        if(panel.kind.equals("ability"))return List.of(new Caption(0,19,160,()->abilityStatus(panel.value)));
        if(!panel.kind.equals("xp"))return BackpackUpgradeExtras.captions(panel);var v=panel.value;
        return List.of(new Caption(0,38,94,()->"保留等级"),new Caption(121,38,17,()->invoke(v,"getLevel").toString()),new Caption(0,57,94,()->"存入等级"),new Caption(121,57,17,()->invoke(v,"getLevelsToStore").toString()),new Caption(0,76,94,()->"取出等级"),new Caption(121,76,17,()->invoke(v,"getLevelsToTake").toString()));
    }
    private static Control action(Object v,String method,String label,int x,int y){return new Control(x,y,78,()->label,()->invoke(v,method));}
    private static Control bool(Object v,String get,String set,String label,int x,int y,int width){return new Control(x,y,width,()->label+((Boolean)invoke(v,get)?"：开":"：关"),()->invoke(v,set,!(Boolean)invoke(v,get)));}
    private static Control number(Object v,String get,String set,String label,int x,int y,int delta,int min){return new Control(x,y,20,()->delta<0?"−":"+",()->invoke(v,set,Math.max(min,(Integer)invoke(v,get)+delta)));}
    private static void cycleEnum(Object v,String get,String set){var current=(Enum<?>)invoke(v,get);var values=current.getDeclaringClass().getEnumConstants();invoke(v,set,values[(current.ordinal()+1)%values.length]);}
    private static void cycleContentsFilter(Object filter){cycleEnum(filter,"getFilterType","setFilterType");if(tagMode(filter)&&storageFilter(filter))cycleEnum(filter,"getFilterType","setFilterType");}
    private static String selectedTag(Object filter,boolean add){
        var tags=(Set<?>)invoke(filter,add?"getTagsToAdd":"getTagNames");int index=(Integer)invoke(filter,add?"getSelectedTagToAdd":"getSelectedTagToRemove");
        return tags.stream().skip(Math.max(0,index)).findFirst().map(t->((net.minecraft.tags.TagKey<?>)t).location().toString()).orElse("无");
    }
    private static String label(Object value){return switch(value.toString()){case "ALLOW"->"白名单";case "BLOCK"->"黑名单";case "STORAGE"->"背包内容";case "INVENTORY"->"目标容器内容";case "ITEM"->"物品";case "MOD"->"MOD";case "TAGS"->"标签";case "ANY"->"饥饿即进食";case "HALF"->"缺半份营养";case "FULL"->"缺整份营养";case "INPUT"->"存入";case "OUTPUT"->"取出";case "KEEP"->"保持等级";case "OFF"->"关闭";default->value.toString();};}
    @SuppressWarnings("unchecked") private static int setting(Object v,int index){return ((List<Integer>)invoke(v,"getFilter")).get(index);}
    @SuppressWarnings("unchecked") private static void filter(Object v,int index,int count){
        var settings=new ArrayList<>((List<Integer>)invoke(v,"getFilter"));settings.set(index,(settings.get(index)+1)%count);sendTravelerFilter(v,settings);
    }
    @SuppressWarnings("unchecked") private static void travelerCollectionMode(Object v,int index,int count){
        var settings=new ArrayList<>((List<Integer>)invoke(v,"getFilter"));settings.set(index,(settings.get(index)+1)%count);
        // The native widget excludes matching storage contents while selecting tags.
        if(settings.get(1)==2&&settings.get(0)==2)settings.set(0,0);
        sendTravelerFilter(v,settings);
    }
    private static void sendTravelerFilter(Object v,List<Integer> settings){
        PacketDistributor.sendToServer((CustomPacketPayload)BackpackClientAccess.construct(BackpackClientAccess.type("com.tiviacz.travelersbackpack.network.ServerboundFilterSettingsPacket"),(Integer)invoke(v,"getDataHolderSlot"),settings));
    }
    private final Map<Integer,int[]> travelerTagCursors=new HashMap<>();
    @SuppressWarnings("unchecked") private List<String> travelerTags(Panel p,boolean add){return (List<String>)invoke(invoke(p.value,"getFilterSettings"),add?"getAddableTags":"getFilterTags");}
    private int travelerTagIndex(Panel p,boolean add){var cursors=travelerTagCursors.computeIfAbsent(p.id,k->new int[2]);int i=add?0:1;return cursors[i]=Math.clamp(cursors[i],0,Math.max(0,travelerTags(p,add).size()-1));}
    private String travelerTagLabel(Panel p,boolean add){var tags=travelerTags(p,add);return tags.isEmpty()?"无":tags.get(travelerTagIndex(p,add));}
    private void cycleTravelerTag(Panel p,boolean add){int index=travelerTagIndex(p,add);travelerTagCursors.get(p.id)[add?0:1]=(index+1)%Math.max(1,travelerTags(p,add).size());}
    private void editTravelerTag(Panel p,boolean add){
        var choices=travelerTags(p,add);if(choices.isEmpty())return;var selected=choices.get(travelerTagIndex(p,add));var tags=new ArrayList<>(travelerTags(p,false));
        if(add){if(!tags.contains(selected))tags.add(selected);}else tags.remove(selected);
        PacketDistributor.sendToServer((CustomPacketPayload)BackpackClientAccess.construct(BackpackClientAccess.type("com.tiviacz.travelersbackpack.network.ServerboundFilterTagsPacket"),p.id,tags));
    }
    String travelerSampleLabel(Panel p){return p.kind.equals("refill")?"补货样本":setting(p.value,0)==2?"匹配背包内已有物品":setting(p.value,1)==2?"标签样本":"物品样本";}
    List<Tank> tanks(Panel p){if(!p.kind.equals("tank"))return List.of();
        if(sophisticated)return List.of(new Tank((FluidStack)invoke(p.value,"getContents"),(Integer)invoke(p.value,"getTankCapacity")));
        return List.of(tank(p.value,"getLeftTank"),tank(p.value,"getRightTank"));
    }
    private static Tank tank(Object wrapper,String getter){
        var tank=(net.neoforged.neoforge.fluids.capability.templates.FluidTank)invoke(wrapper,getter);
        return new Tank(tank.getFluid(),tank.getCapacity());
    }
}
