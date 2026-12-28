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
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;

/** Real optional jars, UI clicks and server ticks; isolated client-smoke world only. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackPumpSmoke {
    private static int tick,start,phase;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final BlockPos ORIGIN=new BlockPos(160,201,160), SOURCE=ORIGIN.east(2), TARGET=ORIGIN.west();
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static Object call(Object value,String name,Object... args)throws Exception{
        for(var m:value.getClass().getMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length)return m.invoke(value,args);
        throw new NoSuchMethodException(name);
    }
    private static ItemStack item(String id){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));check(!stack.isEmpty(),id);return stack;}
    private static Object wrapper(ItemStack stack)throws Exception{return Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,stack);}
    private static ItemStack bag(String... upgradeIds)throws Exception{
        var stack=item("sophisticatedbackpacks:diamond_backpack");var wrapper=wrapper(stack);call(wrapper,"setContentsUuid",UUID.randomUUID());
        var upgrades=(IItemHandlerModifiable)call(wrapper,"getUpgradeHandler");
        for(int i=0;i<upgradeIds.length;i++)upgrades.setStackInSlot(i,item("sophisticatedbackpacks:"+upgradeIds[i]));
        return stack;
    }
    private interface Work{void run(ServerPlayer player)throws Exception;}
    private static void server(Minecraft mc,Work work){ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int n){phase=n;start=tick;}
    private static void setup(ServerPlayer p,boolean advanced)throws Exception{
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").ifPresent(h->h.getStacks().setStackInSlot(0,ItemStack.EMPTY));
        p.getInventory().clearContent();p.getInventory().selected=0;
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int y=-1;y<=3;y++)p.serverLevel().setBlock(ORIGIN.offset(x,y,z),(y==-1?Blocks.STONE:Blocks.AIR).defaultBlockState(),3);
        p.teleportTo(ORIGIN.getX()+.5,ORIGIN.getY(),ORIGIN.getZ()+.5);
        p.getInventory().setItem(9,bag(advanced?"advanced_pump_upgrade":"pump_upgrade","tank_upgrade","crafting_upgrade"));
        p.getInventory().setItem(10,new ItemStack(Items.WATER_BUCKET));p.getInventory().setItem(11,new ItemStack(Items.LAVA_BUCKET));p.getInventory().setItem(12,new ItemStack(Items.STONE,7));p.inventoryMenu.broadcastChanges();
    }
    private static Object upgrade(Object menu,String kind)throws Exception{
        return ((Map<?,?>)call(menu,"getUpgradeContainers")).values().stream().filter(v->v.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(kind)).findFirst().orElseThrow();
    }
    private static FluidStack contents(ServerPlayer p)throws Exception{return (FluidStack)call(upgrade(p.containerMenu,"tank"),"getContents");}
    private static Button button(Minecraft mc,String prefix){return (Button)mc.screen.children().stream().filter(v->v instanceof Button b&&b.visible&&b.getMessage().getString().startsWith(prefix)).findFirst().orElseThrow(()->new IllegalStateException("Missing visible "+prefix));}
    private static void press(Minecraft mc,String prefix){var b=button(mc,prefix);mc.screen.mouseClicked(b.getX()+b.getWidth()/2.,b.getY()+9,0);mc.screen.mouseReleased(b.getX()+b.getWidth()/2.,b.getY()+9,0);}
    // Cursor preparation uses the native inventory transaction, avoiding same-frame double-click collection.
    // The filter controls themselves are always exercised through actual screen mouse events.
    private static void hit(Minecraft mc,int n){Slot slot=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"visible player slot");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,net.minecraft.world.inventory.ClickType.PICKUP,mc.player);}
    private static void shot(Minecraft mc,String name){mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"pump-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void open(Minecraft mc){var entries=GuardianBackpacks.entries(mc.player);check(entries.size()==1,"one fixture bag");GuardianBackpacks.open(entries.getFirst(),session);}
    private static void hand(ServerPlayer p,Item item){p.getInventory().setItem(0,new ItemStack(item));p.containerMenu.broadcastChanges();}
    private static void assertFlags(ServerPlayer p,boolean input,boolean handlers,boolean world,boolean hand)throws Exception{
        var v=upgrade(p.containerMenu,"pump");check(call(v,"isInput").equals(input)&&call(v,"shouldInteractWithFluidHandlers").equals(handlers)&&call(v,"shouldInteractWithWorld").equals(world)&&call(v,"shouldInteractWithHand").equals(hand),"native pump flags");
    }
    private static IFluidHandler target(ServerPlayer p)throws Exception{return (IFluidHandler)((Optional<?>)call(call(p.serverLevel().getBlockEntity(TARGET),"getBackpackWrapper"),"getFluidHandler")).orElseThrow();}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackPumpSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>3800)failure=new IllegalStateException("timeout phase "+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[PumpSmoke] FAIL phase {}",phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.setScreen(null);server(mc,p->setup(p,true));next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open(mc);next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");((GuardianBackpackScreen)mc.screen).scrollToUpgrade("pump");check(mc.screen.children().stream().filter(v->v instanceof Button b&&b.getMessage().getString().startsWith("流体过滤 ")).count()==4,"four native filters");for(String prefix:List.of("方向：","储罐 / 管道","周围流体","手持容器"))press(mc,prefix);next(3);}
                case 3->{server(mc,p->assertFlags(p,false,false,true,false));for(String prefix:List.of("方向：","周围流体","手持容器"))press(mc,prefix);next(4);}
                case 4->{server(mc,p->assertFlags(p,true,false,false,true));shot(mc,"advanced-controls");hit(mc,10);press(mc,"流体过滤 1");check(mc.player.containerMenu.getCarried().is(Items.WATER_BUCKET),"sample keeps bucket");hit(mc,10);hit(mc,11);press(mc,"流体过滤 2");hit(mc,11);hit(mc,12);press(mc,"流体过滤 1");hit(mc,12);press(mc,"流体过滤 2");next(5);}
                case 5->{server(mc,p->{var filter=call(upgrade(p.containerMenu,"pump"),"getFluidFilterContainer");check(((FluidStack)call(filter,"getFluid",0)).is(Fluids.WATER),"water filter packet; invalid stone sample ignored");check(((FluidStack)call(filter,"getFluid",1)).isEmpty(),"empty cursor clears filter");check(p.getInventory().getItem(10).is(Items.WATER_BUCKET)&&p.getInventory().getItem(11).is(Items.LAVA_BUCKET)&&p.getInventory().getItem(12).getCount()==7,"filter does not consume items");hand(p,Items.LAVA_BUCKET);});shot(mc,"water-filter");next(6);}
                case 6->{if(tick-start<80)break;server(mc,p->{check(contents(p).isEmpty()&&p.getMainHandItem().is(Items.LAVA_BUCKET),"water whitelist rejects lava");hand(p,Items.WATER_BUCKET);});next(7);}
                case 7->{if(tick-start<80)break;server(mc,p->check(contents(p).is(Fluids.WATER)&&contents(p).getAmount()==1000&&p.getMainHandItem().is(Items.BUCKET),"native hand input exactly 1000mB"));press(mc,"方向：");next(8);}
                case 8->{if(tick-start<80)break;server(mc,p->check(contents(p).isEmpty()&&p.getMainHandItem().is(Items.WATER_BUCKET),"native hand output exactly 1000mB"));press(mc,"功能：");press(mc,"方向：");next(9);}
                case 9->{if(tick-start<80)break;server(mc,p->check(contents(p).isEmpty()&&p.getMainHandItem().is(Items.WATER_BUCKET),"disabled pump stops transfers"));press(mc,"功能：");next(10);}
                case 10->{if(tick-start<80)break;server(mc,p->{check(contents(p).getAmount()==1000&&p.getMainHandItem().is(Items.BUCKET),"re-enabled pump resumes");p.getInventory().setItem(0,ItemStack.EMPTY);});mc.screen.onClose();next(11);}
                case 11->{mc.options.guiScale().set(3);mc.resizeDisplay();open(mc);next(12);}
                case 12->{((GuardianBackpackScreen)mc.screen).scrollToUpgrade("pump");server(mc,p->{assertFlags(p,true,false,false,true);check(((FluidStack)call(call(upgrade(p.containerMenu,"pump"),"getFluidFilterContainer"),"getFluid",0)).is(Fluids.WATER),"filter survives reopen");});next(120);}
                case 120->{shot(mc,"compact-persistent");press(mc,"流体过滤 1");press(mc,"手持容器");server(mc,p->{for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL)p.serverLevel().setBlock(SOURCE.relative(dir),Blocks.STONE.defaultBlockState(),3);p.serverLevel().setBlock(SOURCE,Blocks.WATER.defaultBlockState(),3);});next(13);}
                case 13->{press(mc,"周围流体");next(14);}
                case 14->{if(tick-start<120)break;server(mc,p->{check(contents(p).getAmount()==2000&&p.serverLevel().getFluidState(SOURCE).isEmpty(),"native world source input exactly 1000mB");check(((FluidStack)call(call(upgrade(p.containerMenu,"pump"),"getFluidFilterContainer"),"getFluid",0)).isEmpty(),"cleared filter persisted");});press(mc,"周围流体");next(15);}
                case 15->{mc.screen.onClose();server(mc,p->setup(p,false));next(16);}
                case 16->{open(mc);next(17);}
                case 17->{((GuardianBackpackScreen)mc.screen).scrollToUpgrade("pump");check(mc.screen.children().stream().noneMatch(v->v instanceof Button b&&(b.getMessage().getString().startsWith("流体过滤 ")||b.getMessage().getString().startsWith("手持容器"))),"basic pump has only native basic controls");shot(mc,"basic-controls");server(mc,p->{assertFlags(p,true,true,false,false);var tankBag=bag("tank_upgrade");p.serverLevel().setBlock(TARGET,BuiltInRegistries.BLOCK.get(ResourceLocation.parse("sophisticatedbackpacks:diamond_backpack")).defaultBlockState(),3);call(p.serverLevel().getBlockEntity(TARGET),"setBackpack",tankBag);check(target(p).fill(new FluidStack(Fluids.WATER,1000),IFluidHandler.FluidAction.EXECUTE)==1000,"adjacent native tank fixture");});next(18);}
                case 18->{if(tick-start<80)break;server(mc,p->check(contents(p).getAmount()==1000&&target(p).getFluidInTank(0).isEmpty(),"basic pump native adjacent tank input"));press(mc,"方向：");next(19);}
                case 19->{if(tick-start<80)break;server(mc,p->check(contents(p).isEmpty()&&target(p).getFluidInTank(0).getAmount()==1000,"basic pump native adjacent tank output"));mc.screen.onClose();next(20);}
                case 20->{open(mc);next(21);}
                case 21->{((GuardianBackpackScreen)mc.screen).scrollToUpgrade("pump");server(mc,p->assertFlags(p,false,true,false,false));next(22);}
                case 22->{Destiny2Mod.LOGGER.info("[PumpSmoke] PASS native basic/advanced packets; sample/clear/reject filters without item consumption; hand and adjacent tank input/output 1000mB; disabled pump; world source; settings persistence; GUI 2/3");mc.screen.onClose();mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
