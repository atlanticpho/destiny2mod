package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import java.util.*;

/** Original Traveler slots, packets, sleep placement and wake cleanup in the isolated smoke world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class TravelerToolsSmoke {
    private static int tick,start,phase;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final BlockPos ORIGIN=new BlockPos(200,201,200),RESPAWN=new BlockPos(10,201,10);
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static Object call(Object o,String name,Object... args)throws Exception{for(var m:o.getClass().getMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length){m.setAccessible(true);return m.invoke(o,args);}throw new NoSuchMethodException(name);}
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));}
    private interface Work{void run(ServerPlayer p)throws Exception;}
    private static void server(Minecraft mc,Work work){ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int n){phase=n;start=tick;}
    private static Object wrapper(AbstractContainerMenu m)throws Exception{return call(m,"getWrapper");}
    private static Object config(String key)throws Exception{var config=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);var settings=config.getClass().getField("backpackSettings").get(config);return settings.getClass().getField(key).get(settings);}
    private static void setup(ServerPlayer p)throws Exception{
        call(config("allowOpeningFromSlot"),"set",true);call(config("allowOnlyEquippedBackpack"),"set",false);call(config("toolSlotsAcceptEverything"),"set",false);call(config("quickSleepingBag"),"set",true);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,ItemStack.EMPTY);
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
        for(var pos:BlockPos.betweenClosed(ORIGIN.offset(-5,-1,-5),ORIGIN.offset(5,3,5)))p.serverLevel().setBlockAndUpdate(pos,pos.getY()==200?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
        p.connection.teleport(200.5,201,200.5,0,0);p.getFoodData().setFoodLevel(20);
        var bag=item("travelersbackpack:standard");var w=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(bag,1,p,p.level());call(w,"setSleepingBagColor",14);p.getInventory().setItem(9,bag);
        var pick=new ItemStack(Items.DIAMOND_PICKAXE);pick.setDamageValue(17);pick.set(DataComponents.CUSTOM_NAME,Component.literal("tool-fixture"));p.getInventory().setItem(10,pick);p.getInventory().setItem(11,new ItemStack(Items.STONE,8));p.getInventory().setItem(12,new ItemStack(Items.IRON_SHOVEL));p.getInventory().setItem(13,new ItemStack(Items.IRON_AXE));p.inventoryMenu.broadcastChanges();
    }
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static Button button(String prefix){return (Button)Minecraft.getInstance().screen.children().stream().filter(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith(prefix)).findFirst().orElseThrow(()->new IllegalStateException("visible control "+prefix));}
    private static void press(String prefix){var mc=Minecraft.getInstance();var b=button(prefix);mc.screen.mouseClicked(b.getX()+b.getWidth()/2.,b.getY()+9,0);mc.screen.mouseReleased(b.getX()+b.getWidth()/2.,b.getY()+9,0);}
    private static void select(String kind){((GuardianBackpackScreen)Minecraft.getInstance().screen).scrollToUpgrade(kind);}
    private static Slot playerSlot(int n){var mc=Minecraft.getInstance();return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();}
    private static void click(Slot s,ClickType type){var mc=Minecraft.getInstance();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(s),"visible slot");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,s.index,0,type,mc.player);}
    private static List<Slot> tools()throws Exception{var menu=Minecraft.getInstance().player.containerMenu;int start=menu.getClass().getField("TOOL_START").getInt(menu),end=menu.getClass().getField("TOOL_END").getInt(menu);return new ArrayList<>(menu.slots.subList(start,end));}
    private static boolean hasPanel(String kind)throws Exception{for(var panel:(List<?>)field(field(Minecraft.getInstance().screen,"functions"),"panels"))if(call(panel,"kind").equals(kind))return true;return false;}
    private static IItemHandler tools(ServerPlayer p)throws Exception{return (IItemHandler)call(wrapper(p.containerMenu),"getTools");}
    private static int count(IItemHandler inv,Item item){int n=0;for(int i=0;i<inv.getSlots();i++)if(inv.getStackInSlot(i).is(item))n+=inv.getStackInSlot(i).getCount();return n;}
    private static int sleepBlocks(ServerPlayer p){int n=0;for(var pos:BlockPos.betweenClosed(ORIGIN.offset(-3,0,-3),ORIGIN.offset(3,1,3)))if(BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(pos).getBlock()).getPath().endsWith("sleeping_bag"))n++;return n;}
    private static void shot(String name){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"traveler-tools-"+name+".png",mc.getMainRenderTarget(),m->{});}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.travelerToolsSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>4000)failure=new IllegalStateException("timeout "+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[TravelerToolsSmoke] FAIL phase {}",phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);server(mc,TravelerToolsSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified menu");check(!hasPanel("sleeping"),"sleep not exposed on unequipped bag");select("tools");check(!(Boolean)call(wrapper(mc.player.containerMenu),"showToolSlots"),"native hidden default preserved");press("工具槽：");next(3);}
                case 3->{check(tools().stream().allMatch(s->s.isActive()&&((GuardianBackpackScreen)mc.screen).isSlotVisible(s)),"tools expanded inline");check(!tools().getFirst().mayPlace(new ItemStack(Items.STONE)),"native tool predicate rejects stone");click(playerSlot(11),ClickType.PICKUP);click(tools().getFirst(),ClickType.PICKUP);check(mc.player.containerMenu.getCarried().getCount()==8,"invalid input conserved");click(playerSlot(11),ClickType.PICKUP);click(playerSlot(10),ClickType.PICKUP);click(tools().getFirst(),ClickType.PICKUP);click(playerSlot(12),ClickType.QUICK_MOVE);next(4);}
                case 4->{server(mc,p->{var inv=tools(p);check(count(inv,Items.DIAMOND_PICKAXE)==1&&count(inv,Items.IRON_SHOVEL)==1,"manual and quick transfer into native tools");var pick=inv.getStackInSlot(0);check(pick.getDamageValue()==17&&pick.getHoverName().getString().equals("tool-fixture"),"components preserved");check(p.getInventory().getItem(11).getCount()==8,"stone unchanged");});shot("expanded");press("工具槽：");next(5);}
                case 5->{check(tools().stream().noneMatch(s->((GuardianBackpackScreen)mc.screen).isSlotVisible(s)),"collapsed tools not visible");click(playerSlot(13),ClickType.QUICK_MOVE);next(6);}
                case 6->{server(mc,p->{check(count(tools(p),Items.IRON_AXE)==0,"collapsed tools excluded from quick move");check(count((IItemHandler)call(wrapper(p.containerMenu),"getStorage"),Items.IRON_AXE)==1,"axe goes into storage");});shot("collapsed");mc.screen.onClose();next(7);}
                case 7->{open();next(8);}
                case 8->{select("tools");check(!(Boolean)call(wrapper(mc.player.containerMenu),"showToolSlots"),"collapse state persists");press("工具槽：");next(9);}
                case 9->{click(tools().getFirst(),ClickType.QUICK_MOVE);next(10);}
                case 10->{server(mc,p->{check(count(tools(p),Items.DIAMOND_PICKAXE)==0&&p.getInventory().countItem(Items.DIAMOND_PICKAXE)==1,"tool returns exactly once");});mc.screen.onClose();next(11);}
                case 11->{server(mc,p->{var bag=p.getInventory().removeItemNoUpdate(9);top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,bag);p.inventoryMenu.broadcastChanges();});mc.options.guiScale().set(3);mc.resizeDisplay();next(12);}
                case 12->{open();next(13);}
                case 13->{check(hasPanel("sleeping"),"worn owner sleeping controls");select("sleeping");shot("equipped");call(config("quickSleepingBag"),"set",false);next(14);}
                case 14->{check(!hasPanel("sleeping"),"server config hides sleeping controls");call(config("quickSleepingBag"),"set",true);server(mc,p->{p.connection.teleport(200.5,201,200.5,0,0);p.serverLevel().setBlockAndUpdate(ORIGIN.south(),Blocks.STONE.defaultBlockState());});next(15);}
                case 15->{select("sleeping");press("使用睡袋");next(16);}
                case 16->{server(mc,p->{check(!p.isSleeping()&&sleepBlocks(p)==0&&p.level().getBlockState(ORIGIN.south()).is(Blocks.STONE),"blocked deployment does not overwrite terrain or leave sleeping bag");check(p.containerMenu==p.inventoryMenu,"native failure closes container");p.serverLevel().setBlockAndUpdate(ORIGIN.south(),Blocks.AIR.defaultBlockState());p.serverLevel().setDayTime(18000);p.serverLevel().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,p.server);p.serverLevel().getGameRules().getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(101,p.server);p.setRespawnPosition(p.level().dimension(),RESPAWN,0,true,false);p.connection.teleport(200.5,201,200.5,0,0);});next(17);}
                case 17->{open();next(18);}
                case 18->{select("sleeping");press("使用睡袋");next(19);}
                case 19->{server(mc,p->{check(p.isSleeping()&&sleepBlocks(p)==2,"native two-part sleeping bag and actual sleep");check(RESPAWN.equals(p.getRespawnPosition()),"sleeping bag does not change respawn");p.stopSleepInBed(true,true);});shot("sleeping");next(20);}
                case 20->{server(mc,p->{check(!p.isSleeping()&&sleepBlocks(p)==0,"wake removes temporary sleeping bag");p.serverLevel().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true,p.server);p.serverLevel().getGameRules().getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(100,p.server);});next(21);}
                case 21->{open();next(22);}
                case 22->{select("sleeping");press("卸下睡袋");next(23);}
                case 23->{server(mc,p->{check(p.getInventory().countItem(item("travelersbackpack:red_sleeping_bag").getItem())==1,"detach returns one actual sleeping bag");check(p.containerMenu==p.inventoryMenu,"detach closes native container");});open();next(24);}
                case 24->{check(!hasPanel("sleeping"),"detached bag cannot be detached again");server(mc,p->{check((Integer)call(wrapper(p.containerMenu),"getSleepingBagColor")==-1,"removed color persists");check(count(tools(p),Items.IRON_SHOVEL)==1,"tools survive equip sleep and detach");});select("tools");next(25);}
                case 25->{shot("after-detach");Destiny2Mod.LOGGER.info("[TravelerToolsSmoke] PASS same-page native tool slots, invalid rejection, exact manual/quick transfers and components; collapsed routing and reopen persistence; equipped owner/config restrictions; blocked sleep preserves terrain, actual night sleep, respawn unchanged, wake cleanup, one-time detach; GUI 2/3");mc.screen.onClose();mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
