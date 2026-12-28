package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.compat.GuardianJeiPlugin;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.menu.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;
import static com.atlanticpho.destiny2mod.menu.BackpackManagement.call;

/** One consolidated native-menu/JEI integration suite, run after completing all mappings. */
public final class BackpackManagementSmoke {
    private static int tick,start,phase,mode,filterIndex,ghostMemory;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] BAGS={"sophisticatedbackpacks:diamond_backpack","travelersbackpack:standard"};
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));}
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private interface Work{void run(ServerPlayer p)throws Exception;}
    private static void server(Work work){var mc=Minecraft.getInstance();ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int n){phase=n;start=tick;}
    private static GuardianBackpackScreen screen(){return (GuardianBackpackScreen)Minecraft.getInstance().screen;}
    @SuppressWarnings("unchecked") private static void press(int index)throws Exception{var b=((List<Button>)field(screen(),"managementButtons")).get(index);check(b.active,"toolbar active "+index);screen().mouseClicked(b.getX()+2,b.getY()+2,0);screen().mouseReleased(b.getX()+2,b.getY()+2,0);}
    @SuppressWarnings("unchecked") private static void verifyToolbar()throws Exception{
        var buttons=((List<Button>)field(screen(),"managementButtons")).stream().filter(b->b.visible).toList();
        check(buttons.size()==6,"six native toolbar icons");
        int storageY=(int)field(screen(),"storageY");
        for(var b:buttons){check(b.getWidth()==18&&b.getHeight()==18,"compact native icon dimensions");check(b.getY()+b.getHeight()<=storageY,"toolbar above storage");check(b.getTooltip()!=null,"native tooltip");check(!b.getMessage().getString().contains("screen.travelersbackpack.")&&!b.getMessage().getString().contains("gui.sophisticatedcore."),"native translations resolve");
            for(var other:buttons)if(b!=other)check(b.getX()+18<=other.getX()||other.getX()+18<=b.getX()||b.getY()+18<=other.getY()||other.getY()+18<=b.getY(),"toolbar hitboxes do not overlap");}
    }
    private static void clickSlot(int index,int button){var s=screen().getMenu().getSlot(index);check(screen().isSlotVisible(s),"visible storage "+index);screen().mouseClicked(s.x+8,s.y+8,button);screen().mouseReleased(s.x+8,s.y+8,button);}
    private static void shot(String suffix){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"backpack-management-"+mode+"-"+suffix+".png",mc.getMainRenderTarget(),m->{});}
    private static IItemHandlerModifiable storage(AbstractContainerMenu menu){return (IItemHandlerModifiable)call(BackpackManagement.wrapper(menu),mode==0?"getInventoryHandler":"getStorage");}
    private static void setup(ServerPlayer p)throws Exception{
        p.closeContainer();p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        var config=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);var settings=config.getClass().getField("backpackSettings").get(config);call(settings.getClass().getField("allowOpeningFromSlot").get(settings),"set",true);call(settings.getClass().getField("allowOnlyEquippedBackpack").get(settings),"set",false);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,ItemStack.EMPTY);
        p.getInventory().clearContent();var bag=item(BAGS[mode]);Object wrapper;
        if(mode==0){wrapper=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);call(wrapper,"setContentsUuid",UUID.randomUUID());var upgrades=(IItemHandlerModifiable)call(wrapper,"getUpgradeHandler");upgrades.setStackInSlot(0,item("sophisticatedbackpacks:advanced_pickup_upgrade"));upgrades.setStackInSlot(1,item("sophisticatedbackpacks:advanced_pump_upgrade"));upgrades.setStackInSlot(2,item("sophisticatedbackpacks:advanced_void_upgrade"));}
        else{wrapper=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(bag,1,p,p.level());call(wrapper,"setStarterUpgrade",item("travelersbackpack:pickup_upgrade"));}
        var storage=(IItemHandlerModifiable)call(wrapper,mode==0?"getInventoryHandler":"getStorage");storage.setStackInSlot(0,new ItemStack(Items.GOLD_INGOT,7));storage.setStackInSlot(1,new ItemStack(Items.STONE,11));storage.setStackInSlot(storage.getSlots()-1,new ItemStack(Items.DIAMOND,3));
        p.getInventory().setItem(9,bag);p.getInventory().setItem(10,new ItemStack(Items.STONE,5));p.getInventory().setItem(11,new ItemStack(Items.APPLE,2));p.inventoryMenu.broadcastChanges();
        var pos=new BlockPos(180,201,180);for(var q:BlockPos.betweenClosed(pos.offset(-2,-1,-2),pos.offset(3,3,3)))p.serverLevel().setBlockAndUpdate(q,q.getY()==200?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());p.connection.teleport(180.5,201,180.5,0,0);
    }
    static void ghostFixture(ServerPlayer player,int bagMode)throws Exception{mode=bagMode;setup(player);}
    private static <I> List<IGhostIngredientHandler.Target<I>> targets(mezz.jei.api.ingredients.IIngredientType<I> type,I value){var runtime=GuardianJeiPlugin.runtime();var handlers=runtime.getScreenHelper().getGhostIngredientHandlers(screen());check(!handlers.isEmpty(),"actual JEI registration");var typed=runtime.getIngredientManager().createTypedIngredient(type,value).orElseThrow();return handlers.stream().flatMap(h->h.getTargetsTyped(screen(),typed,true).stream()).filter(t->t.getArea().getWidth()>0).toList();}
    private static void itemGhost(){var value=new ItemStack(Items.APPLE);var targets=targets(VanillaTypes.ITEM_STACK,value);check(!targets.isEmpty(),"visible item ghost targets");var t=targets.getFirst();filterIndex=screen().displayedSlots().stream().filter(s->s.x==t.getArea().getX()&&s.y==t.getArea().getY()).findFirst().orElseThrow().index;t.accept(value);}
    private static void fluidGhost(){var value=new FluidStack(Fluids.WATER,1000);var targets=targets(NeoForgeTypes.FLUID_STACK,value);check(!targets.isEmpty(),"visible fluid ghost targets");var chosen=phase==15?targets.stream().filter(t->screen().displayedSlots().stream().anyMatch(s->s.x==t.getArea().getX()&&s.y==t.getArea().getY())).min(Comparator.comparingInt(t->t.getArea().getY()*10000+t.getArea().getX())).orElseThrow():targets.getFirst();chosen.accept(value);}
    private static void conservation(ServerPlayer p){int gold=0,stone=0,diamond=0,apple=0;var storage=storage(p.containerMenu);var stacks=new ArrayList<ItemStack>();for(int i=0;i<storage.getSlots();i++)stacks.add(storage.getStackInSlot(i));stacks.addAll(p.getInventory().items);for(var stack:stacks){if(stack.is(Items.GOLD_INGOT))gold+=stack.getCount();if(stack.is(Items.STONE))stone+=stack.getCount();if(stack.is(Items.DIAMOND))diamond+=stack.getCount();if(stack.is(Items.APPLE))apple+=stack.getCount();check(!stack.is(Items.EMERALD),"memory ghost never creates item");}check(gold==7&&stone==16&&diamond==3&&apple==2,"sorting/transfers conserve inventory "+gold+"/"+stone+"/"+diamond+"/"+apple);}
    private static void placeGround(ServerPlayer p)throws Exception{
        p.closeContainer();p.connection.teleport(180.5,201,180.5,0,0);var pos=new BlockPos(181,201,180);var block=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(BAGS[mode]));check(block!=Blocks.AIR,"native block registry");p.serverLevel().setBlockAndUpdate(pos,block.defaultBlockState());var be=p.serverLevel().getBlockEntity(pos);
        if(mode==0)call(be,"setBackpack",item(BAGS[mode]));else call(be,"setBackpack",item(BAGS[mode]),p.registryAccess());
        be.setChanged();p.serverLevel().sendBlockUpdated(pos,block.defaultBlockState(),block.defaultBlockState(),3);
    }
    private static void openGround(ServerPlayer p)throws Exception{
        var pos=new BlockPos(181,201,180);var block=p.level().getBlockState(pos).getBlock();var be=p.level().getBlockEntity(pos);
        if(mode==0)call(block,"useWithoutItem",block.defaultBlockState(),p.level(),pos,p,new net.minecraft.world.phys.BlockHitResult(pos.getCenter(),net.minecraft.core.Direction.UP,pos,false));else call(be,"openBackpack",p,be,pos);
        check(p.containerMenu!=p.inventoryMenu&&p.containerMenu.stillValid(p),"ground native menu opens and remains valid at "+p.position());
    }
    public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>7500)failure=new IllegalStateException("timeout "+mode+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[BackpackManagementSmoke] FAIL mode {} phase {}",mode,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||GuardianJeiPlugin.runtime()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);server(BackpackManagementSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{session=new ArmorOverviewScreen().session();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);next(1);}
                case 1->{check(mc.screen instanceof GuardianBackpackScreen,"unified item bag");check(!(Boolean)field(screen(),"failed"),"layout works");check(GuardianJeiPlugin.runtime().getIngredientListOverlay().isListDisplayed()&&!GuardianJeiPlugin.runtime().getIngredientListOverlay().getVisibleIngredients(VanillaTypes.ITEM_STACK).isEmpty(),"JEI source list visible beside controls");verifyToolbar();shot("toolbar");press(5);next(2);}
                case 2->{clickSlot(0,0);var a=screen().getMenu().getSlot(1);var b=screen().getMenu().getSlot(2);screen().mouseClicked(a.x+8,a.y+8,0);screen().mouseDragged(b.x+8,b.y+8,0,1,0);screen().mouseReleased(b.x+8,b.y+8,0);var value=new ItemStack(Items.EMERALD);var t=targets(VanillaTypes.ITEM_STACK,value).getFirst();ghostMemory=screen().displayedSlots().stream().filter(s->s.x==t.getArea().getX()&&s.y==t.getArea().getY()).findFirst().orElseThrow().index;t.accept(value);press(6);next(3);}
                case 3->{server(p->{check(BackpackManagement.memory(p.containerMenu,0).is(Items.GOLD_INGOT),"native memory saved");check(BackpackManagement.memory(p.containerMenu,1).is(Items.STONE),"drag memory saved");check(BackpackManagement.memory(p.containerMenu,ghostMemory).is(Items.EMERALD),"JEI memory sample");conservation(p);});shot("memory");press(9);next(4);}
                case 4->{clickSlot(0,0);PacketDistributor.sendToServer(new BackpackManagementPacket(mc.player.containerMenu.containerId+1,3,-1,false,ItemStack.EMPTY));PacketDistributor.sendToServer(new BackpackManagementPacket(mc.player.containerMenu.containerId,5,999999,false,ItemStack.EMPTY));next(5);}
                case 5->{server(p->{check(BackpackManagement.noSort(p.containerMenu,0),"native no-sort saved");check(!BackpackManagement.memory(p.containerMenu,0).isEmpty(),"stale packet ignored");});shot("no-sort");press(9);next(6);}
                case 6->{press(0);if(mode==0)press(1);else Class.forName("com.tiviacz.travelersbackpack.network.ServerboundActionTagPacket").getMethod("create",int.class,Object[].class).invoke(null,3,new Object[]{0,true});next(7);}
                case 7->{server(p->{check(p.containerMenu.getSlot(0).getItem().is(Items.GOLD_INGOT)&&p.containerMenu.getSlot(0).getItem().getCount()==7,"sort preserves no-sort slot");conservation(p);});press(mode==0?3:2);next(8);}
                case 8->{server(BackpackManagementSmoke::conservation);press(3);next(9);}
                case 9->{server(BackpackManagementSmoke::conservation);press(4);next(10);}
                case 10->{server(BackpackManagementSmoke::conservation);screen().scrollToUpgrade(mode==0?"item_filter":"traveler_collection");next(11);}
                case 11->{itemGhost();next(12);}
                case 12->{server(p->{check(p.containerMenu.getSlot(filterIndex).getItem().is(Items.APPLE),"native JEI item filter saved");conservation(p);});shot("item-filter");if(mode==0){screen().scrollToUpgrade("pump");next(13);}else next(16);}
                case 13->{fluidGhost();next(14);}
                case 14->{server(p->{Object c=((Map<?,?>)call(p.containerMenu,"getUpgradeContainers")).get(1);check(!((FluidStack)call(call(c,"getFluidFilterContainer"),"getFluid",0)).isEmpty(),"native pump fluid saved");});shot("fluid-filter");var sections=(List<?>)field(screen(),"panels");for(var s:sections){var panel=call(s,"panel");if(call(panel,"kind").equals("item_filter")&&((Number)call(panel,"id")).intValue()==2){var f=screen().getClass().getDeclaredField("functionScroll");f.setAccessible(true);f.setInt(screen(),((Number)call(s,"y")).intValue());break;}}next(15);}
                case 15->{fluidGhost();next(151);}
                case 151->{server(p->{Object c=((Map<?,?>)call(p.containerMenu,"getUpgradeContainers")).get(2);check(!((FluidStack)call(call(c,"getFluidFilterContainer"),"getFluid",0)).isEmpty(),"native void fluid saved");});shot("void-fluid");next(16);}
                case 16->{mc.screen.onClose();next(17);}
                case 17->{GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);next(18);}
                case 18->{check(BackpackManagement.noSort(screen().getMenu(),0),"no-sort reopen");check(BackpackManagement.memory(screen().getMenu(),ghostMemory).is(Items.EMERALD),"memory reopen");check(screen().getMenu().getSlot(filterIndex).getItem().is(Items.APPLE),"filter reopen");press(5);next(19);}
                case 19->{clickSlot(ghostMemory,1);press(8);next(20);}
                case 20->{server(p->{for(int i=0;i<BackpackManagement.size(p.containerMenu);i++)check(BackpackManagement.memory(p.containerMenu,i).isEmpty(),"clear all memories");});press(9);next(21);}
                case 21->{press(7);next(22);}
                case 22->{server(p->{for(int i=0;i<BackpackManagement.size(p.containerMenu);i++)check(BackpackManagement.noSort(p.containerMenu,i),"all pages selected");});press(8);next(23);}
                case 23->{server(p->{for(int i=0;i<BackpackManagement.size(p.containerMenu);i++)check(!BackpackManagement.noSort(p.containerMenu,i),"all no-sort cleared");conservation(p);});mc.screen.onClose();next(24);}
                case 24->{server(BackpackManagementSmoke::placeGround);next(241);}
                case 241->{var be=mc.level.getBlockEntity(new BlockPos(181,201,180));check(be!=null,"placed block synced before interaction");var wrapper=call(be,mode==0?"getBackpackWrapper":"getWrapper");check(((Number)call(call(wrapper,mode==0?"getInventoryHandler":"getStorage"),"getSlots")).intValue()>0,"placed contents synced before interaction");server(BackpackManagementSmoke::openGround);next(25);}
                case 25->{check(!(mc.screen instanceof GuardianBackpackScreen)&&mc.screen.getClass().getSimpleName().equals("BackpackScreen"),"ground bag stays native");check(mc.screen.children().stream().noneMatch(w->w instanceof Button b&&b.getMessage().getString().contains("返回背包")),"ground screen receives no return buttons");shot("ground-native");mc.screen.onClose();Destiny2Mod.LOGGER.info("[BackpackManagementSmoke] verified {}",BAGS[mode]);if(++mode==2){next(26);break;}mc.options.guiScale().set(3);mc.resizeDisplay();server(BackpackManagementSmoke::setup);next(0);}
                case 26->{Destiny2Mod.LOGGER.info("[BackpackManagementSmoke] PASS native sorting, sort modes, bulk transfers, memory editing and drag, no-sort, all-pages selection/clear, real JEI item/fluid/memory targets, persistence and ground native screens; exact inventory conservation; stale and out-of-range requests; GUI 2/3");mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
