package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;

/** Native Traveler automatic void filters and same-page manual trash transactions. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class TravelerVoidSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] UPGRADES={"void_upgrade"};
    private static final BlockPos ORIGIN=new BlockPos(180,201,180);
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
    
    private static Object wrapper(AbstractContainerMenu m)throws Exception{return call(m,"getWrapper");}
    private static Object upgrade(AbstractContainerMenu m)throws Exception{var manager=call(wrapper(m),"getUpgradeManager");return ((Optional<?>)((Map<?,?>)manager.getClass().getField("mappedUpgrades").get(manager)).get(0)).orElseThrow();}
    private static IItemHandlerModifiable storage(ServerPlayer p)throws Exception{return (IItemHandlerModifiable)call(wrapper(p.containerMenu),"getStorage");}
    private static Object settings(AbstractContainerMenu m)throws Exception{return call(upgrade(m),"getFilterSettings");}
    @SuppressWarnings("unchecked") private static int mode(int n)throws Exception{return ((List<Integer>)call(upgrade(Minecraft.getInstance().player.containerMenu),"getFilter")).get(n);}
    private static boolean matches(ServerPlayer p,ItemStack stack)throws Exception{return (Boolean)call(settings(p.containerMenu),"matchesFilter",p,stack);}
    private static void setup(ServerPlayer p)throws Exception{
        var back=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks();back.setStackInSlot(0,ItemStack.EMPTY);
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getFoodData().setFoodLevel(20);
        for(var pos:BlockPos.betweenClosed(ORIGIN.offset(-6,-1,-6),ORIGIN.offset(6,3,6)))p.serverLevel().setBlockAndUpdate(pos,pos.getY()==200?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
        p.connection.teleport(180.5,201,180.5,0,0);p.setDeltaMovement(Vec3.ZERO);
        for(var e:p.serverLevel().getEntities(p,p.getBoundingBox().inflate(10)))if(e instanceof ItemEntity||e instanceof ExperienceOrb)e.discard();
        var bag=item("travelersbackpack:standard");var w=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(bag,1,p,p.level());
        call(w,"setStarterUpgrade",item("travelersbackpack:"+UPGRADES[index]));call(w,"setStarterUpgrade",item("travelersbackpack:tanks_upgrade"));back.setStackInSlot(0,bag);
        p.getInventory().setItem(10,new ItemStack(Items.APPLE,8));p.getInventory().setItem(11,new ItemStack(Items.CARROT,4));p.getInventory().setItem(12,new ItemStack(Items.QUARTZ,8));p.inventoryMenu.broadcastChanges();
    }
    private static String kind(){return "traveler_collection";}
    private static Object panel()throws Exception{for(var p:(List<?>)field(field(Minecraft.getInstance().screen,"functions"),"panels"))if(call(p,"kind").equals(kind()))return p;throw new IllegalStateException("panel "+kind());}
    @SuppressWarnings("unchecked") private static List<Slot> slots()throws Exception{return (List<Slot>)call(panel(),"slots");}
    private static void select(){((GuardianBackpackScreen)Minecraft.getInstance().screen).scrollToUpgrade(kind());}
    private static Button button(String prefix){return (Button)Minecraft.getInstance().screen.children().stream().filter(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith(prefix)).findFirst().orElseThrow(()->new IllegalStateException("visible control "+prefix));}
    private static void press(String prefix){var mc=Minecraft.getInstance();var b=button(prefix);check(b.active,"active control "+prefix);mc.screen.mouseClicked(b.getX()+b.getWidth()/2.,b.getY()+9,0);mc.screen.mouseReleased(b.getX()+b.getWidth()/2.,b.getY()+9,0);}
    private static boolean ensureMode(int n,int target)throws Exception{if(mode(n)==target)return true;press(n==0?"过滤：":"匹配：");next(phase);return false;}
    private static Slot playerSlot(int n){var mc=Minecraft.getInstance();return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();}
    private static void click(Slot slot){var mc=Minecraft.getInstance();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"visible slot "+slot.index);mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,ClickType.PICKUP,mc.player);}
    private static void sample(int n)throws Exception{select();if(slots().getFirst().hasItem())click(slots().getFirst());click(playerSlot(n));click(slots().getFirst());click(playerSlot(n));}
    private static void shot(String name){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"traveler-"+UPGRADES[index]+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static int count(IItemHandlerModifiable inv,Item item){int n=0;for(int i=0;i<inv.getSlots();i++)if(inv.getStackInSlot(i).is(item))n+=inv.getStackInSlot(i).getCount();return n;}
    private static void clearStorage(ServerPlayer p)throws Exception{var inv=storage(p);for(int i=0;i<inv.getSlots();i++)inv.setStackInSlot(i,ItemStack.EMPTY);}
    private static ItemStack insert(ServerPlayer p,ItemStack stack,boolean simulate)throws Exception{return net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked((net.neoforged.neoforge.items.IItemHandler)call(wrapper(p.containerMenu),"getStorageForInputOutput"),stack,simulate);}
    private static Slot bagSlot(int n){return Minecraft.getInstance().player.containerMenu.getSlot(n);}
    private static void trash(){((GuardianBackpackScreen)Minecraft.getInstance().screen).scrollToUpgrade("trash");}
    private static void hit(Slot slot,int b){var mc=Minecraft.getInstance();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"visible trash target");mc.screen.mouseClicked(slot.x+8,slot.y+8,b);mc.screen.mouseReleased(slot.x+8,slot.y+8,b);}
    private static void drag(Slot a,Slot b){var mc=Minecraft.getInstance();mc.screen.mouseClicked(a.x+8,a.y+8,0);mc.screen.mouseDragged(b.x+8,b.y+8,0,b.x-a.x,b.y-a.y);mc.screen.mouseReleased(b.x+8,b.y+8,0);}
    private static Object tankUpgrade(ServerPlayer p)throws Exception{var manager=call(wrapper(p.containerMenu),"getUpgradeManager");return ((Optional<?>)((Map<?,?>)manager.getClass().getField("mappedUpgrades").get(manager)).get(1)).orElseThrow();}
    private static net.neoforged.neoforge.fluids.capability.templates.FluidTank tank(ServerPlayer p,boolean left)throws Exception{return (net.neoforged.neoforge.fluids.capability.templates.FluidTank)call(tankUpgrade(p),left?"getLeftTank":"getRightTank");}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.travelerVoidSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>6000)failure=new IllegalStateException("timeout "+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[TravelerVoidSmoke] FAIL phase {}",phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.framerateLimit().set(60);server(mc,TravelerVoidSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(2);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{select();check(mode(0)==0,"native empty allow list default preserved");server(mc,p->{insert(p,new ItemStack(Items.APPLE,2),false);check(count(storage(p),Items.APPLE)==2,"empty allow list does not destroy items");clearStorage(p);});sample(10);next(3);}
                case 3->{server(mc,p->{check(matches(p,new ItemStack(Items.APPLE))&&!matches(p,new ItemStack(Items.CARROT)),"allow filter");check(p.getInventory().getItem(10).getCount()==8,"sample not consumed");storage(p).setStackInSlot(0,new ItemStack(Items.APPLE,5));insert(p,new ItemStack(Items.APPLE,7),true);check(count(storage(p),Items.APPLE)==5,"simulation does not alter existing stack");check(insert(p,new ItemStack(Items.APPLE,7),false).isEmpty()&&count(storage(p),Items.APPLE)==5,"native I/O voids incoming matches only");insert(p,new ItemStack(Items.CARROT,3),false);check(count(storage(p),Items.CARROT)==3,"nonmatching items stored");clearStorage(p);});press("过滤：");next(4);}
                case 4->{server(mc,p->{check(!matches(p,new ItemStack(Items.APPLE))&&matches(p,new ItemStack(Items.CARROT)),"block mode");insert(p,new ItemStack(Items.APPLE,7),false);insert(p,new ItemStack(Items.CARROT,4),false);check(count(storage(p),Items.APPLE)==7&&count(storage(p),Items.CARROT)==0,"blacklist affects actual voiding");clearStorage(p);});press("过滤：");next(5);}
                case 5->{check(slots().isEmpty(),"contents mode hides samples");server(mc,p->{storage(p).setStackInSlot(0,new ItemStack(Items.APPLE,5));insert(p,new ItemStack(Items.APPLE,8),false);check(count(storage(p),Items.APPLE)==5,"content matches discarded on input");insert(p,new ItemStack(Items.CARROT,3),false);insert(p,new ItemStack(Items.CARROT,4),false);check(count(storage(p),Items.CARROT)==3,"content mode follows newly stored type");clearStorage(p);});shot("storage");next(6);}
                case 6->{if(!ensureMode(0,0))break;press("匹配：");next(7);}
                case 7->{server(mc,p->check(matches(p,new ItemStack(Items.CARROT))&&!matches(p,item("travelersbackpack:refill_upgrade")),"MOD mode"));press("匹配：");next(8);}
                case 8->{check(mode(1)==2&&slots().size()==1,"native tag slot");sample(12);next(9);}
                case 9->{for(int n=0;n<30&&!button("候选：").getMessage().getString().contains("c:gems/quartz");n++){press("候选：");select();}check(button("候选：").getMessage().getString().contains("c:gems/quartz"),"quartz tag");press("添加");next(10);}
                case 10->{server(mc,p->{insert(p,new ItemStack(Items.QUARTZ,8),false);insert(p,new ItemStack(Items.APPLE,3),false);check(count(storage(p),Items.QUARTZ)==0&&count(storage(p),Items.APPLE)==3,"tag actual voiding");clearStorage(p);});press("过滤：");next(101);}
                case 101->{press("过滤：");next(102);}
                case 102->{check(mode(0)==0&&mode(1)==2,"tag mode skips content filtering");shot("tags");mc.screen.onClose();next(11);}
                case 11->{open();next(12);}
                case 12->{select();check(mode(1)==2&&slots().getFirst().getItem().is(Items.QUARTZ)&&button("已选：").getMessage().getString().contains("c:gems/quartz"),"tag and sample persisted");press("移除");next(13);}
                case 13->{server(mc,p->check(!matches(p,new ItemStack(Items.QUARTZ)),"tag removed"));press("匹配：");next(14);}
                case 14->{sample(10);press("匹配组件：");next(15);}
                case 15->{server(mc,p->{var named=new ItemStack(Items.APPLE,2);named.set(DataComponents.CUSTOM_NAME,Component.literal("keep"));insert(p,named,false);insert(p,new ItemStack(Items.APPLE,4),false);check(count(storage(p),Items.APPLE)==2&&storage(p).getStackInSlot(0).getHoverName().getString().equals("keep"),"components protected by original matching");clearStorage(p);});shot("filters");press("功能：");next(16);}
                case 16->{server(mc,p->{insert(p,new ItemStack(Items.APPLE,7),false);check(count(storage(p),Items.APPLE)==7,"disabled void stores incoming items");clearStorage(p);});press("功能：");next(17);}
                case 17->{server(mc,p->{var inv=storage(p);for(int n=0;n<inv.getSlots();n++)inv.setStackInSlot(n,new ItemStack(Items.OBSIDIAN,64));var fullMatch=insert(p,new ItemStack(Items.APPLE,6),false);check(fullMatch.is(Items.APPLE)&&fullMatch.getCount()==6,"native stacked helper returns input when full with no matching slots");var cap=(net.neoforged.neoforge.items.IItemHandler)call(wrapper(p.containerMenu),"getStorageForInputOutput");check(cap.insertItem(0,new ItemStack(Items.APPLE,6),false).isEmpty(),"direct native I/O still applies void before capacity");var rest=insert(p,new ItemStack(Items.CARROT,5),false);check(rest.is(Items.CARROT)&&rest.getCount()==5,"full bag returns nonmatching stack");clearStorage(p);});mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,playerSlot(10).index,0,ClickType.QUICK_MOVE,mc.player);next(18);}
                case 18->{server(mc,p->{check(count(storage(p),Items.APPLE)==8,"manual GUI transfer follows native storage bypass");clearStorage(p);storage(p).setStackInSlot(0,new ItemStack(Items.DIAMOND,5));storage(p).setStackInSlot(1,new ItemStack(Items.GOLD_INGOT,7));p.getInventory().setItem(10,new ItemStack(Items.APPLE,8));tank(p,true).fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);tank(p,false).fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.LAVA,1000),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);p.containerMenu.broadcastChanges();});mc.options.guiScale().set(3);mc.resizeDisplay();next(19);}
                case 19->{trash();press("选择清理");drag(bagSlot(0),playerSlot(10));hit(bagSlot(0),1);next(20);}
                case 20->{check(button("清理已选").getMessage().getString().endsWith("1"),"right click removes one selection");press("取消选择");next(21);}
                case 21->{server(mc,p->check(count(storage(p),Items.DIAMOND)==5&&p.getInventory().getItem(10).getCount()==8,"cancel preserves items"));press("选择清理");hit(bagSlot(0),0);hit(playerSlot(10),0);trash();press("左罐：");next(22);}
                case 22->{check(button("清理已选").getMessage().getString().endsWith("3"),"items plus tank selected");shot("manual-selected");press("清理已选");next(23);}
                case 23->{server(mc,p->{check(storage(p).getStackInSlot(0).isEmpty()&&p.getInventory().getItem(10).isEmpty(),"native selected stacks cleared");check(count(storage(p),Items.GOLD_INGOT)==7&&p.getInventory().getItem(11).getCount()==4,"unselected stacks retained");check(tank(p,true).isEmpty()&&tank(p,false).getFluidAmount()==1000,"only selected tank drained");storage(p).setStackInSlot(0,new ItemStack(Items.DIAMOND,5));p.containerMenu.broadcastChanges();});next(24);}
                case 24->{press("选择清理");hit(bagSlot(0),0);trash();press("右罐：");server(mc,p->{storage(p).setStackInSlot(0,new ItemStack(Items.EMERALD,3));tank(p,false).drain(250,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);p.containerMenu.broadcastChanges();});next(25);}
                case 25->{check(!button("清理已选").active,"changed item and changed tank automatically deselected");hit(bagSlot(0),0);mc.screen.onClose();next(26);}
                case 26->{open();next(27);}
                case 27->{trash();check(!button("清理已选").active&&button("选择清理").active,"close clears selection");server(mc,p->check(count(storage(p),Items.EMERALD)==3,"close does not delete selection"));next(28);}
                case 28->{shot("manual-finished");Destiny2Mod.LOGGER.info("[TravelerVoidSmoke] PASS native default allow filter, automatic I/O and simulation, block/contents/MOD/components/tags, persistence and full-bag rejection; native GUI bypass retained; same-page select/deselect/cancel and exact manual item/tank cleanup, changed-item deselection and close cancellation; GUI 2/3");mc.screen.onClose();mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
