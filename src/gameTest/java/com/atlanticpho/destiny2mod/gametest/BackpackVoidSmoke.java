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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;

/** Native void filters, shared item/fluid samples, GUI transactions and real capability transfers. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackVoidSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] UPGRADES={"void_upgrade","advanced_void_upgrade"};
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
    private static Object wrapper(ItemStack bag)throws Exception{return Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);}
    private static IItemHandlerModifiable storage(ServerPlayer p)throws Exception{return (IItemHandlerModifiable)call(wrapper(p.getInventory().getItem(9)),"getInventoryHandler");}
    private static IFluidHandler tank(ServerPlayer p)throws Exception{return (IFluidHandler)((Optional<?>)call(wrapper(p.getInventory().getItem(9)),"getFluidHandler")).orElseThrow();}
    private static void setup(ServerPlayer p)throws Exception{
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").ifPresent(h->h.getStacks().setStackInSlot(0,ItemStack.EMPTY));
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getFoodData().setFoodLevel(20);
        for(var pos:BlockPos.betweenClosed(ORIGIN.offset(-6,-1,-6),ORIGIN.offset(6,3,6)))p.serverLevel().setBlockAndUpdate(pos,pos.getY()==200?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
        p.teleportTo(180.5,201,180.5);p.setDeltaMovement(Vec3.ZERO);
        for(var e:p.serverLevel().getEntities(p,p.getBoundingBox().inflate(10)))if(e instanceof ItemEntity||e instanceof ExperienceOrb)e.discard();
        var bag=item("sophisticatedbackpacks:diamond_backpack");var w=wrapper(bag);call(w,"setContentsUuid",UUID.randomUUID());
        var upgrades=(IItemHandlerModifiable)call(w,"getUpgradeHandler");upgrades.setStackInSlot(0,item("sophisticatedbackpacks:"+UPGRADES[index]));
        upgrades.setStackInSlot(1,item("sophisticatedbackpacks:crafting_upgrade"));upgrades.setStackInSlot(2,item("sophisticatedbackpacks:tank_upgrade"));
        p.getInventory().setItem(9,bag);p.getInventory().setItem(10,new ItemStack(Items.APPLE,2));p.getInventory().setItem(11,new ItemStack(Items.CARROT,2));p.getInventory().setItem(12,new ItemStack(Items.WATER_BUCKET));p.getInventory().setItem(13,new ItemStack(Items.LAVA_BUCKET));p.inventoryMenu.broadcastChanges();
    }
    private static Object nativeUpgrade(AbstractContainerMenu m)throws Exception{return ((Map<?,?>)call(m,"getUpgradeContainers")).get(0);}
    private static Object filter(AbstractContainerMenu m)throws Exception{return call(nativeUpgrade(m),"getFilterLogicContainer");}
    private static Object logic(ServerPlayer p)throws Exception{return call(call(nativeUpgrade(p.containerMenu),"getUpgradeWrapper"),"getFilterLogic");}
    private static boolean matches(Object logic,Item item)throws Exception{return (Boolean)call(logic,"matchesFilter",new ItemStack(item));}
    private static String kind(){return index%2==0?"basic_filter":"item_filter";}
    private static Object panel()throws Exception{for(var p:(List<?>)field(field(Minecraft.getInstance().screen,"functions"),"panels"))if(call(p,"kind").equals(kind()))return p;throw new IllegalStateException("filter panel");}
    @SuppressWarnings("unchecked") private static List<Slot> slots()throws Exception{return (List<Slot>)call(panel(),"slots");}
    private static void select(String kind){((GuardianBackpackScreen)Minecraft.getInstance().screen).scrollToUpgrade(kind);}
    private static Button button(String prefix){return (Button)Minecraft.getInstance().screen.children().stream().filter(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith(prefix)).findFirst().orElseThrow(()->new IllegalStateException("visible control "+prefix));}
    private static void press(String prefix){var mc=Minecraft.getInstance();var b=button(prefix);mc.screen.mouseClicked(b.getX()+b.getWidth()/2.,b.getY()+9,0);mc.screen.mouseReleased(b.getX()+b.getWidth()/2.,b.getY()+9,0);}
    private static Slot playerSlot(int n){var mc=Minecraft.getInstance();return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();}
    private static void click(Slot slot){var mc=Minecraft.getInstance();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"visible slot "+slot.index);mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,ClickType.PICKUP,mc.player);}
    private static void sample(int n)throws Exception{click(playerSlot(n));click(slots().getFirst());click(playerSlot(n));}
    private static void shot(String name){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"void-"+UPGRADES[index]+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static int count(IItemHandlerModifiable inv,Item item){int n=0;for(int i=0;i<inv.getSlots();i++)if(inv.getStackInSlot(i).is(item))n+=inv.getStackInSlot(i).getCount();return n;}
    private static void mode(String mode)throws Exception{for(int i=0;i<3&&!call(nativeUpgrade(Minecraft.getInstance().player.containerMenu),"getVoidType").toString().equals(mode);i++)press("销毁：");check(call(nativeUpgrade(Minecraft.getInstance().player.containerMenu),"getVoidType").toString().equals(mode),"void mode "+mode);}
    private static void clearStorage(ServerPlayer p)throws Exception{var inv=storage(p);for(int i=0;i<inv.getSlots();i++)inv.setStackInSlot(i,ItemStack.EMPTY);}
    private static ItemStack insert(ServerPlayer p,Item item,int count,boolean simulate)throws Exception{return (ItemStack)call(call(wrapper(p.getInventory().getItem(9)),"getInventoryForInputOutput"),"insertItem",new ItemStack(item,count),simulate);}
    private static net.neoforged.neoforge.fluids.FluidStack fluid(ServerPlayer p)throws Exception{return (net.neoforged.neoforge.fluids.FluidStack)call(call(nativeUpgrade(p.containerMenu),"getFluidFilterContainer"),"getFluid",0);}
    private static void sampleMouse(int playerIndex,int button)throws Exception{click(playerSlot(playerIndex));hitSample(button);click(playerSlot(playerIndex));}
    private static void hitSample(int button)throws Exception{var mc=Minecraft.getInstance();var s=slots().getFirst();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(s),"sample visible");mc.screen.mouseClicked(s.x+8,s.y+8,button);mc.screen.mouseReleased(s.x+8,s.y+8,button);}
    private static void quick(int n){var mc=Minecraft.getInstance();mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,playerSlot(n).index,0,ClickType.QUICK_MOVE,mc.player);}
    private static Object alwaysConfig()throws Exception{var cfg=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.Config").getField("SERVER").get(null);return cfg.getClass().getField(index==0?"voidUpgrade":"advancedVoidUpgrade").get(cfg).getClass().getField("voidAlwaysEnabled").get(cfg.getClass().getField(index==0?"voidUpgrade":"advancedVoidUpgrade").get(cfg));}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackVoidSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>6500)failure=new IllegalStateException("timeout "+index+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[VoidSmoke] FAIL index {} phase {}",index,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.framerateLimit().set(60);server(mc,BackpackVoidSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index==0?2:3);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");select("voiding");check(!(Boolean)call(nativeUpgrade(mc.player.containerMenu),"shouldWorkInGUI"),"GUI voiding stays native default off");mode("ALWAYS");select(kind());if(!(Boolean)call(filter(mc.player.containerMenu),"isAllowList"))press("过滤：");sample(10);next(3);}
                case 3->{server(mc,p->{check(matches(logic(p),Items.APPLE)&&!matches(logic(p),Items.CARROT),"allow filter");check(p.getInventory().getItem(10).getCount()==2,"item sample conserved");});press("过滤：");next(4);}
                case 4->{server(mc,p->check(!matches(logic(p),Items.APPLE)&&matches(logic(p),Items.CARROT),"block filter"));press("过滤：");sampleMouse(12,1);next(5);}
                case 5->{server(mc,p->{check(fluid(p).is(net.minecraft.world.level.material.Fluids.WATER),"right click sets water filter");check(((List<Slot>)call(filter(p.containerMenu),"getFilterSlots")).getFirst().getItem().isEmpty(),"water clears shared item sample");check(p.getInventory().getItem(12).is(Items.WATER_BUCKET),"fluid sample does not consume bucket");});shot("fluid-filter");sampleMouse(11,0);next(6);}
                case 6->{server(mc,p->check(fluid(p).isEmpty()&&matches(logic(p),Items.CARROT),"left click item clears shared fluid sample"));sampleMouse(12,1);next(7);}
                case 7->{mc.screen.onClose();next(8);}
                case 8->{open();next(9);}
                case 9->{select(kind());server(mc,p->check(fluid(p).is(net.minecraft.world.level.material.Fluids.WATER),"shared fluid persists after reopen"));hitSample(0);next(10);}
                case 10->{server(mc,p->check(fluid(p).isEmpty(),"empty cursor clears shared fluid via native slot callback"));sample(10);if(index==1){press("匹配耐久");press("匹配组件");next(11);}else{check(mc.screen.children().stream().noneMatch(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith("匹配：")),"basic hides advanced controls");next(20);}}
                case 11->{server(mc,p->check((Boolean)call(filter(p.containerMenu),"shouldMatchDurability")&&(Boolean)call(filter(p.containerMenu),"shouldMatchNbt"),"advanced filter packets"));press("匹配耐久");press("匹配组件");sampleMouse(12,1);press("匹配：");press("匹配：");next(12);}
                case 12->{check(((Map<?,?>)field(mc.screen,"mixedFilters")).isEmpty(),"tags hides fluid overlay and click interception");sampleMouse(12,1);next(13);}
                case 13->{server(mc,p->{check(fluid(p).is(net.minecraft.world.level.material.Fluids.WATER),"tag sample keeps stored fluid filter");check(call(filter(p.containerMenu),"getPrimaryMatch").toString().equals("TAGS"),"tag mode packet");});shot("tags");press("匹配：");next(14);}
                case 14->{sample(10);next(20);}
                case 20->{shot("filter-controls");quick(10);next(21);}
                case 21->{server(mc,p->{check(count(storage(p),Items.APPLE)==2,"GUI off retains matching quick-moved items");clearStorage(p);p.getInventory().setItem(14,new ItemStack(Items.APPLE,3));p.getInventory().setItem(15,new ItemStack(Items.CARROT,4));p.containerMenu.broadcastChanges();});select("voiding");press("界面内生效");next(22);}
                case 22->{quick(14);quick(15);next(23);}
                case 23->{server(mc,p->{check(count(storage(p),Items.APPLE)==0&&count(storage(p),Items.CARROT)==4,"GUI on voids matching items only");check(p.getInventory().getItem(14).isEmpty()&&p.getInventory().getItem(15).isEmpty(),"actual shift transfer consumed exact inputs");});shot("void-controls");press("界面内生效");next(24);}
                case 24->{server(mc,p->{clearStorage(p);check(insert(p,Items.APPLE,5,true).isEmpty()&&count(storage(p),Items.APPLE)==0,"ALWAYS simulated acceptance without inventory mutation");check(insert(p,Items.APPLE,5,false).isEmpty()&&count(storage(p),Items.APPLE)==0,"ALWAYS external insertion voids matching items");check(insert(p,Items.CARROT,4,false).isEmpty()&&count(storage(p),Items.CARROT)==4,"nonmatching external insertion retained");clearStorage(p);storage(p).setStackInSlot(0,new ItemStack(Items.APPLE,64));});mode("SLOT_OVERFLOW");next(25);}
                case 25->{server(mc,p->{check(insert(p,Items.APPLE,5,false).isEmpty()&&count(storage(p),Items.APPLE)==64,"SLOT overflow keeps existing stack and voids excess");check(insert(p,Items.CARROT,4,false).isEmpty()&&count(storage(p),Items.CARROT)==4,"slot overflow ignores nonmatching item");clearStorage(p);});mode("STORAGE_OVERFLOW");next(26);}
                case 26->{server(mc,p->{check(insert(p,Items.APPLE,5,false).isEmpty()&&count(storage(p),Items.APPLE)==5,"STORAGE overflow retains items while room exists");var inv=storage(p);for(int i=0;i<inv.getSlots();i++)inv.setStackInSlot(i,new ItemStack(Items.STONE,64));inv.setStackInSlot(0,new ItemStack(Items.APPLE,64));check(insert(p,Items.APPLE,5,false).isEmpty()&&count(inv,Items.APPLE)==64,"full bag voids matching overflow");check(insert(p,Items.CARROT,5,false).getCount()==5,"full bag returns nonmatching overflow");clearStorage(p);});mode("ALWAYS");select(kind());sampleMouse(12,1);next(27);}
                case 27->{server(mc,p->{var tank=tank(p);var water=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,1000);var lava=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.LAVA,1000);check(tank.fill(water,IFluidHandler.FluidAction.SIMULATE)==1000&&tank.getFluidInTank(0).isEmpty(),"fluid simulate unchanged");check(tank.fill(water,IFluidHandler.FluidAction.EXECUTE)==1000&&tank.getFluidInTank(0).isEmpty(),"ALWAYS water void via real tank capability");check(tank.fill(lava,IFluidHandler.FluidAction.EXECUTE)==1000&&tank.getFluidInTank(0).getAmount()==1000,"nonmatching lava stored");tank.drain(Integer.MAX_VALUE,IFluidHandler.FluidAction.EXECUTE);});select("voiding");mode("STORAGE_OVERFLOW");next(28);}
                case 28->{server(mc,p->{var tank=tank(p);int capacity=tank.getTankCapacity(0);var water=new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER,capacity);for(int n=0;n<capacity;n+=1000)check(tank.fill(water.copyWithAmount(Math.min(1000,capacity-n)),IFluidHandler.FluidAction.EXECUTE)==Math.min(1000,capacity-n),"fill within native transfer limit");check(tank.getFluidInTank(0).getAmount()==capacity,"fluid fills capacity before overflow");check(tank.fill(water.copyWithAmount(500),IFluidHandler.FluidAction.EXECUTE)==500&&tank.getFluidInTank(0).getAmount()==capacity,"matching fluid overflow voided");check(tank.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.LAVA,500),IFluidHandler.FluidAction.EXECUTE)==0,"nonmatching fluid overflow rejected");});call(alwaysConfig(),"set",false);press("销毁：");next(29);}
                case 29->{server(mc,p->check(call(nativeUpgrade(p.containerMenu),"getVoidType").toString().equals("SLOT_OVERFLOW"),"disabled ALWAYS skipped on wrap"));press("销毁：");next(30);}
                case 30->{server(mc,p->check(call(nativeUpgrade(p.containerMenu),"getVoidType").toString().equals("STORAGE_OVERFLOW"),"overflow-only modes continue cycling"));call(alwaysConfig(),"set",true);mc.screen.onClose();next(31);}
                case 31->{open();next(32);}
                case 32->{select("voiding");server(mc,p->{check(call(nativeUpgrade(p.containerMenu),"getVoidType").toString().equals("STORAGE_OVERFLOW")&&!(Boolean)call(nativeUpgrade(p.containerMenu),"shouldWorkInGUI"),"mode and GUI flag persist");check(fluid(p).is(net.minecraft.world.level.material.Fluids.WATER),"fluid still persists after transfer");});next(33);}
                case 33->{shot("persistent");Destiny2Mod.LOGGER.info("[VoidSmoke] verified {}",UPGRADES[index]);mc.screen.onClose();if(++index==UPGRADES.length){Destiny2Mod.LOGGER.info("[VoidSmoke] PASS basic/advanced same-page void; native allow/block; shared item/fluid exclusivity and sample conservation; tags hide fluid overlay; GUI off/on exact transfers; simulated and executed item/fluid capability insertion, slot/storage overflow, nonmatching remainders; server ALWAYS restriction and reopen persistence; GUI 2/3");mc.stop();}else{server(mc,BackpackVoidSmoke::setup);next(0);}}
            }
        }catch(Throwable e){failure=e;}
    }
}
