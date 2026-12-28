package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;

/** Native ghost slots, settings packets and actual auto-processing/feeding, isolated world only. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackFilterSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static TagKey<Item> appleTag,carrotTag;
    private static final String[] UPGRADES={"auto_smelting_upgrade","auto_smoking_upgrade","auto_blasting_upgrade","advanced_feeding_upgrade"};
    private static final Item[] INPUT={Items.COBBLESTONE,Items.BEEF,Items.RAW_IRON},OTHER={Items.SAND,Items.PORKCHOP,Items.RAW_GOLD},OUTPUT={Items.STONE,Items.COOKED_BEEF,Items.IRON_INGOT};
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static Object call(Object o,String name,Object... args)throws Exception{
        var methods=new ArrayList<>(Arrays.asList(o.getClass().getMethods()));methods.addAll(Arrays.asList(o.getClass().getDeclaredMethods()));
        for(var m:methods)if(m.getName().equals(name)&&m.getParameterCount()==args.length){m.setAccessible(true);return m.invoke(o,args);}throw new NoSuchMethodException(name);
    }
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static ItemStack item(String id){var v=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));check(!v.isEmpty(),id);return v;}
    private interface Work{void run(ServerPlayer p)throws Exception;}
    private static void server(Minecraft mc,Work work){ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int n){phase=n;start=tick;}
    private static Object wrapper(ItemStack bag)throws Exception{return Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);}
    private static IItemHandlerModifiable storage(ServerPlayer p)throws Exception{return (IItemHandlerModifiable)call(wrapper(p.getInventory().getItem(9)),"getInventoryHandler");}
    private static void setup(ServerPlayer p)throws Exception{
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").ifPresent(h->h.getStacks().setStackInSlot(0,ItemStack.EMPTY));
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getFoodData().setFoodLevel(20);
        var bag=item("sophisticatedbackpacks:diamond_backpack");var w=wrapper(bag);call(w,"setContentsUuid",UUID.randomUUID());
        var upgrades=(IItemHandlerModifiable)call(w,"getUpgradeHandler");upgrades.setStackInSlot(0,item("sophisticatedbackpacks:"+UPGRADES[index]));upgrades.setStackInSlot(1,item("sophisticatedbackpacks:crafting_upgrade"));
        p.getInventory().setItem(9,bag);
        p.getInventory().setItem(10,new ItemStack(index<3?INPUT[index]:Items.APPLE,index<3?2:1));p.getInventory().setItem(11,new ItemStack(index<3?OTHER[index]:Items.CARROT,index<3?2:1));
        p.getInventory().setItem(12,new ItemStack(Items.COAL,2));p.getInventory().setItem(13,new ItemStack(Items.CHARCOAL,2));p.inventoryMenu.broadcastChanges();
    }
    private static Object nativeUpgrade(AbstractContainerMenu menu)throws Exception{return ((Map<?,?>)call(menu,"getUpgradeContainers")).get(0);}
    private static Object filter(AbstractContainerMenu menu)throws Exception{return call(nativeUpgrade(menu),index<3?"getInputFilterLogicContainer":"getFilterLogicContainer");}
    private static Object logic(ServerPlayer p)throws Exception{return call(call(nativeUpgrade(p.containerMenu),"getUpgradeWrapper"),index<3?"getInputFilterLogic":"getFilterLogic");}
    private static boolean matches(Object logic,Item item)throws Exception{return (Boolean)call(logic,"matchesFilter",new ItemStack(item));}
    private static Object panel(String kind)throws Exception{for(var p:(List<?>)field(field(Minecraft.getInstance().screen,"functions"),"panels"))if(call(p,"kind").equals(kind))return p;throw new IllegalStateException("panel "+kind);}
    @SuppressWarnings("unchecked") private static List<Slot> slots(String kind)throws Exception{return (List<Slot>)call(panel(kind),"slots");}
    private static void select(String kind){((GuardianBackpackScreen)Minecraft.getInstance().screen).scrollToUpgrade(kind);}
    private static Button button(String prefix){return (Button)Minecraft.getInstance().screen.children().stream().filter(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith(prefix)).findFirst().orElseThrow(()->new IllegalStateException("visible control "+prefix));}
    private static void press(String prefix){var mc=Minecraft.getInstance();var b=button(prefix);mc.screen.mouseClicked(b.getX()+b.getWidth()/2.,b.getY()+9,0);mc.screen.mouseReleased(b.getX()+b.getWidth()/2.,b.getY()+9,0);}
    private static Slot playerSlot(int n){var mc=Minecraft.getInstance();return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();}
    private static void click(Slot slot,ClickType type){var mc=Minecraft.getInstance();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"visible slot "+slot.index);mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,type,mc.player);}
    private static void sample(int playerSlot,String kind)throws Exception{click(playerSlot(playerSlot),ClickType.PICKUP);click(slots(kind).getFirst(),ClickType.PICKUP);click(playerSlot(playerSlot),ClickType.PICKUP);}
    private static void shot(String name){var mc=Minecraft.getInstance();Screenshot.grab(mc.gameDirectory,"filters-"+UPGRADES[index]+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static int count(IItemHandlerModifiable inv,Item item){int n=0;for(int i=0;i<inv.getSlots();i++)if(inv.getStackInSlot(i).is(item))n+=inv.getStackInSlot(i).getCount();return n;}
    private static int countActual(ServerPlayer p,Item item)throws Exception{int n=count(storage(p),item);for(var s:(List<?>)call(call(nativeUpgrade(p.containerMenu),"getCookingLogicContainer"),"getCookingSlots")){var slot=(Slot)s;if(slot.getItem().is(item))n+=slot.getItem().getCount();}return n;}
    private static int storedClient(Item item)throws Exception{int n=0;for(var s:(List<?>)field(field(Minecraft.getInstance().screen,"layout"),"storage")){var slot=(Slot)s;if(slot.getItem().is(item))n+=slot.getItem().getCount();}return n;}
    private static void chooseTag(TagKey<Item> tag,boolean add)throws Exception{
        var f=filter(Minecraft.getInstance().player.containerMenu);
        for(int i=0;i<100;i++){
            var tags=(Set<?>)call(f,add?"getTagsToAdd":"getTagNames");int selected=(Integer)call(f,add?"getSelectedTagToAdd":"getSelectedTagToRemove");
            if(tags.stream().skip(Math.max(0,selected)).findFirst().filter(tag::equals).isPresent()){press(add?"添加":"移除");return;}
            press(add?"候选：":"已选：");
        }throw new IllegalStateException("tag not selectable "+tag);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackFilterSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>6000)failure=new IllegalStateException("timeout "+index+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[FilterSmoke] FAIL index {} phase {}",index,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.framerateLimit().set(60);server(mc,BackpackFilterSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index%2==0?2:3);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");select("item_filter");if(index==3){next(100);break;}sample(10,"item_filter");press("匹配耐久");press("匹配组件");press("匹配：");next(3);}
                case 3->{server(mc,p->{var f=filter(p.containerMenu);check(call(f,"getPrimaryMatch").toString().equals("MOD")&&(Boolean)call(f,"shouldMatchDurability")&&(Boolean)call(f,"shouldMatchNbt"),"advanced setting packets");check(matches(logic(p),INPUT[index])&&matches(logic(p),OTHER[index]),"native MOD match");});press("匹配：");press("匹配：");press("过滤：");next(4);}
                case 4->{server(mc,p->{check(!matches(logic(p),INPUT[index])&&matches(logic(p),OTHER[index]),"blacklist excludes sampled ingredient");check(p.getInventory().getItem(10).getCount()==2,"ghost sample does not consume input");});press("过滤：");press("匹配耐久");press("匹配组件");next(5);}
                case 5->{shot("input-controls");select("fuel_filter");sample(12,"fuel_filter");next(6);}
                case 6->{server(mc,p->{var fuel=call(call(nativeUpgrade(p.containerMenu),"getUpgradeWrapper"),"getFuelFilterLogic");check(matches(fuel,Items.COAL)&&!matches(fuel,Items.CHARCOAL),"native fuel sample rejects charcoal");check(p.getInventory().getItem(12).getCount()==2,"fuel sample conserved");});shot("fuel-filter");for(int n=10;n<=13;n++)click(playerSlot(n),ClickType.QUICK_MOVE);select("cooking");next(7);}
                case 7->{var f=field(mc.screen,"functions");var progress=call(f,"cooking",panel("cooking"),mc.level.getGameTime());if((Float)call(progress,"progress")<=0){check(tick-start<200,"auto processing did not start");break;}check((Float)call(progress,"fuel")>0,"native fuel progress");next(70);}
                case 70->{shot("running");next(8);}
                case 8->{if(storedClient(OUTPUT[index])<2){check(tick-start<900,"native auto-output timeout");break;}server(mc,p->{check(countActual(p,OUTPUT[index])==2&&countActual(p,INPUT[index])==0,"two inputs become exactly two outputs");check(countActual(p,OTHER[index])==2&&countActual(p,Items.CHARCOAL)==2,"disallowed material and fuel untouched");check(countActual(p,Items.COAL)==1,"exactly one coal consumed");check(count(storage(p),OUTPUT[index])==2,"output automatically returned to bag");});next(9);}
                case 9->{Destiny2Mod.LOGGER.info("[FilterSmoke] verified {}",UPGRADES[index]);mc.screen.onClose();index++;server(mc,BackpackFilterSmoke::setup);next(0);}
                case 100->{var f=filter(mc.player.containerMenu);if(!(Boolean)call(f,"isAllowList"))press("过滤：");press("匹配：");press("匹配：");next(101);}
                case 101->{select("item_filter");sample(10,"item_filter");appleTag=new ItemStack(Items.APPLE).getTags().filter(t->!new ItemStack(Items.CARROT).is(t)).findFirst().orElseThrow();carrotTag=new ItemStack(Items.CARROT).getTags().filter(t->!new ItemStack(Items.APPLE).is(t)).findFirst().orElseThrow();chooseTag(appleTag,true);next(102);}
                case 102->{server(mc,p->check(matches(logic(p),Items.APPLE)&&!matches(logic(p),Items.CARROT),"apple tag matches native filter"));sample(11,"item_filter");chooseTag(carrotTag,true);next(103);}
                case 103->{var f=filter(mc.player.containerMenu);if((Boolean)call(f,"shouldMatchAnyTag"))press("标签：");next(104);}
                case 104->{server(mc,p->check(!matches(logic(p),Items.APPLE)&&!matches(logic(p),Items.CARROT),"all-tags intersection rejects single-tag foods"));press("标签：");next(105);}
                case 105->{server(mc,p->check(matches(logic(p),Items.APPLE)&&matches(logic(p),Items.CARROT),"any-tag union accepts both foods"));chooseTag(carrotTag,false);next(106);}
                case 106->{server(mc,p->{check(matches(logic(p),Items.APPLE)&&!matches(logic(p),Items.CARROT),"tag removal updated server");check(p.getInventory().getItem(10).getCount()==1&&p.getInventory().getItem(11).getCount()==1,"tag samples conserved");});shot("tag-controls");click(playerSlot(10),ClickType.QUICK_MOVE);click(playerSlot(11),ClickType.QUICK_MOVE);server(mc,p->p.getFoodData().setFoodLevel(10));next(107);}
                case 107->{if(tick-start<150)break;server(mc,p->{check(count(storage(p),Items.APPLE)==0&&count(storage(p),Items.CARROT)==1&&p.getFoodData().getFoodLevel()>10,"native feeding consumes only matching tagged food");p.getFoodData().setFoodLevel(20);});mc.screen.onClose();next(108);}
                case 108->{open();next(109);}
                case 109->{select("item_filter");server(mc,p->{check(((Set<?>)call(filter(p.containerMenu),"getTagNames")).contains(appleTag),"tag persists after reopen");check(call(filter(p.containerMenu),"getPrimaryMatch").toString().equals("TAGS"),"mode persists after reopen");});next(110);}
                case 110->{shot("tags-persistent");chooseTag(appleTag,false);next(111);}
                case 111->{server(mc,p->check(((Set<?>)call(filter(p.containerMenu),"getTagNames")).isEmpty(),"last tag removed"));next(112);}
                case 112->{Destiny2Mod.LOGGER.info("[FilterSmoke] PASS three auto-processing recipes, exact conservation, real progress/output return; independent input/fuel filters; advanced setting packets, blacklist/MOD/tag any/all matching; non-consuming samples, selective feeding and persistent tags, GUI 2/3");mc.screen.onClose();mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
