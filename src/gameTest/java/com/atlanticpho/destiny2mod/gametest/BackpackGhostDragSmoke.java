package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.compat.GuardianJeiPlugin;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.menu.BackpackManagement;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import static com.atlanticpho.destiny2mod.menu.BackpackManagement.call;

/** Exercises the real JEI event router, from a displayed ingredient through release and server persistence. */
public final class BackpackGhostDragSmoke {
    private interface Work {void run() throws Exception;}
    private interface ServerWork {void run(ServerPlayer p) throws Exception;}
    private record Step(String name,Work work){}
    private static final Deque<Step> steps=new ArrayDeque<>();
    private static volatile Throwable failure;
    private static volatile boolean ready=true;
    private static int tick,last,run,filterIndex,memoryIndex,crossedIndex;
    private static boolean prepared;
    private static String stepName="startup";
    private static GuardianMenuSession session;
    private static GuardianBackpackScreen.GhostTarget target;
    private static Rect2i cachedArea;
    private static int oldX,oldY,scrolls;
    private static double sourceX,sourceY;
    private static GuardianBackpackScreen screen(){return (GuardianBackpackScreen)Minecraft.getInstance().screen;}
    private static Object field(Object object,String name)throws Exception{var f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
    private static void check(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
    private static void add(String name,Work work){steps.add(new Step(name,work));}
    private static void server(ServerWork work){var mc=Minecraft.getInstance();var id=mc.player.getUUID();ready=false;mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    @SuppressWarnings("unchecked") private static List<GuardianBackpackScreen.GhostTarget> dragTargets()throws Exception{return (List<GuardianBackpackScreen.GhostTarget>)field(screen(),"dragGhostTargets");}
    private static void search(Item item){GuardianJeiPlugin.runtime().getIngredientFilter().setFilterText(new ItemStack(item).getHoverName().getString());}
    private static void move(double x,double y)throws Exception{
        var mc=Minecraft.getInstance();var mouse=mc.mouseHandler;
        for(var v:Map.of("xpos",x*mc.getWindow().getScreenWidth()/mc.getWindow().getGuiScaledWidth(),"ypos",y*mc.getWindow().getScreenHeight()/mc.getWindow().getGuiScaledHeight()).entrySet()){var f=mouse.getClass().getDeclaredField(v.getKey());f.setAccessible(true);f.setDouble(mouse,v.getValue());}
        var event=new ScreenEvent.MouseDragged.Pre(screen(),x,y,0,x-sourceX,y-sourceY);NeoForge.EVENT_BUS.post(event);if(!event.isCanceled())screen().mouseDragged(x,y,0,x-sourceX,y-sourceY);
    }
    private static void begin(Predicate<ITypedIngredient<?>> matches)throws Exception{
        var screen=screen();Object overlay=GuardianJeiPlugin.runtime().getIngredientListOverlay();var method=overlay.getClass().getMethod("getDraggableIngredientUnderMouse",double.class,double.class);
        var controller=field(field(overlay,"contents"),"controller");
        for(int page=0;page<Math.max(1,((Number)call(controller,"getPageCount")).intValue());page++){
        for(int x=screen.contentWidth();x<screen.width;x+=4)for(int y=(int)(screen.height*.15);y<screen.height*.94;y+=4){
            try(var source=(Stream<?>)method.invoke(overlay,(double)x,(double)y)){
                var ingredient=source.findFirst();if(ingredient.isEmpty()||!matches.test((ITypedIngredient<?>)call(ingredient.get(),"getTypedIngredient")))continue;
                sourceX=x;sourceY=y;var event=new ScreenEvent.MouseButtonPressed.Pre(screen,x,y,0);NeoForge.EVENT_BUS.post(event);
                if(!event.isCanceled())screen.mouseClicked(x,y,0);
                check(event.isCanceled(),"JEI consumed ingredient press");check((Boolean)field(screen,"ghostDragging"),"JEI started registered ghost handler");return;
            }
        }
        call(controller,"nextPage");
        }
        throw new IllegalStateException("requested ingredient is not visible in JEI sidebar");
    }
    private static void beginItem(Item item)throws Exception{begin(i->i.getItemStack().filter(s->s.is(item)).isPresent());}
    private static void chooseVisible()throws Exception{target=dragTargets().stream().filter(t->t.area().getWidth()>0).min(Comparator.comparingInt(t->t.area().getY()*10000+t.area().getX())).orElseThrow();cachedArea=target.area();oldX=cachedArea.getX();oldY=cachedArea.getY();}
    private static void release(double x,double y)throws Exception{
        var s=screen();move(x,y);var event=new ScreenEvent.MouseButtonReleased.Pre(s,x,y,0);NeoForge.EVENT_BUS.post(event);if(!event.isCanceled())s.mouseReleased(x,y,0);
        check(!(Boolean)field(s,"ghostDragging"),"release cleans drag state");check(s.getMenu().getCarried().isEmpty(),"ghost drag never puts an item on cursor");
    }
    private static void drop()throws Exception{check(target.area().getWidth()>0,"drop area visible");release(target.area().getX()+8,target.area().getY()+8);check(Minecraft.getInstance().screen==screen(),"drop remains in unified screen");}
    @SuppressWarnings("unchecked") private static void toolbar(int i)throws Exception{var b=((List<Button>)field(screen(),"managementButtons")).get(i);screen().mouseClicked(b.getX()+2,b.getY()+2,0);screen().mouseReleased(b.getX()+2,b.getY()+2,0);}
    private static void wheel(double delta)throws Exception{int x=(Integer)field(screen(),"controlsX")+3,y=(Integer)field(screen(),"contentTop")+25;var event=new ScreenEvent.MouseScrolled.Pre(screen(),x,y,0,delta);NeoForge.EVENT_BUS.post(event);if(!event.isCanceled())screen().mouseScrolled(x,y,0,delta);}
    private static void conservation(ServerPlayer p){
        var inventory=(IItemHandlerModifiable)call(BackpackManagement.wrapper(p.containerMenu),run<2?"getInventoryHandler":"getStorage");var stacks=new ArrayList<ItemStack>(p.getInventory().items);for(int i=0;i<inventory.getSlots();i++)stacks.add(inventory.getStackInSlot(i));
        for(var e:Map.of(Items.GOLD_INGOT,7,Items.STONE,16,Items.DIAMOND,3,Items.APPLE,2,Items.EMERALD,0,Items.WATER_BUCKET,0).entrySet())check(stacks.stream().filter(s->s.is(e.getKey())).mapToInt(ItemStack::getCount).sum()==e.getValue(),"ghost operation conserves real "+e.getKey());
        check(p.containerMenu.getCarried().isEmpty(),"server cursor empty");
    }
    private static void assertItem(Item expected){server(p->{var sample=p.containerMenu.getSlot(filterIndex).getItem();check(sample.is(expected)&&sample.getCount()==1,"native item sample persisted: "+expected+" actual "+sample+" slot "+filterIndex);conservation(p);});}
    private static void shot(String name){var mc=Minecraft.getInstance();Screenshot.grab(mc.gameDirectory,"backpack-ghost-drag-"+run+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void plan(){
        add("fixture",()->{var mc=Minecraft.getInstance();mc.setScreen(null);mc.options.guiScale().set(2+run%2);mc.resizeDisplay();server(p->BackpackManagementSmoke.ghostFixture(p,run/2));});
        add("open",()->{session=new ArmorOverviewScreen().session();GuardianBackpacks.open(GuardianBackpacks.entries(Minecraft.getInstance().player).getFirst(),session);});
        add("search apple",()->{screen().scrollToUpgrade(run<2?"item_filter":"traveler_collection");search(Items.APPLE);});
        add("press ingredient",()->{beginItem(Items.APPLE);chooseVisible();filterIndex=screen().displayedSlots().stream().filter(s->s.x==oldX&&s.y==oldY).findFirst().orElseThrow().index;move(oldX+8,oldY+8);});
        add("release sample",BackpackGhostDragSmoke::drop);
        add("verify and search replacement",()->{assertItem(Items.APPLE);search(Items.DIAMOND);});
        add("replacement press",()->{beginItem(Items.DIAMOND);chooseVisible();});
        add("replacement release",BackpackGhostDragSmoke::drop);
        add("replacement persisted",()->{assertItem(Items.DIAMOND);search(Items.APPLE);});
        add("invalid real storage press",()->beginItem(Items.APPLE));
        add("invalid real storage release",()->{var slot=screen().getMenu().getSlot(0);release(slot.x+8,slot.y+8);});
        add("invalid drop conserved",()->{assertItem(Items.DIAMOND);});
        add("stationary press",()->beginItem(Items.APPLE));
        add("stationary release",()->{release(sourceX,sourceY);var mc=Minecraft.getInstance();if(!(mc.screen instanceof GuardianBackpackScreen))mc.screen.onClose();});
        add("memory mode",()->{toolbar(5);search(Items.EMERALD);});
        add("memory drag crosses another slot",()->{beginItem(Items.EMERALD);chooseVisible();memoryIndex=screen().displayedSlots().stream().filter(s->s.x==oldX&&s.y==oldY).findFirst().orElseThrow().index;crossedIndex=memoryIndex+1;var crossed=screen().getMenu().getSlot(crossedIndex);move(crossed.x+8,crossed.y+8);});
        add("memory release",BackpackGhostDragSmoke::drop);
        add("memory is a single sample",()->{server(p->{check(BackpackManagement.memory(p.containerMenu,memoryIndex).is(Items.EMERALD),"memory sample saved");check(BackpackManagement.memory(p.containerMenu,crossedIndex).isEmpty(),"JEI drag did not paint crossed slot");conservation(p);});shot("memory");toolbar(5);toolbar(5);search(Items.APPLE);});
        if(run<2){
            add("scrolling drag press",()->{screen().scrollToUpgrade("item_filter");beginItem(Items.APPLE);chooseVisible();wheel(-1);});
            add("cached highlight follows scroll",()->{check(cachedArea==target.area(),"same Rect2i cached by JEI");check(cachedArea.getWidth()==0||cachedArea.getY()!=oldY,"cached highlight moved or hidden");screen().scrollToUpgrade("item_filter");});
            add("scrolled item drop",BackpackGhostDragSmoke::drop);
            add("fluid search",()->{assertItem(Items.APPLE);GuardianJeiPlugin.runtime().getIngredientFilter().setFilterText(net.minecraft.network.chat.Component.translatable("block.minecraft.water").getString());});
            add("pure fluid drag begins above hidden controls",()->{begin(i->i.getType()==NeoForgeTypes.FLUID_STACK&&((FluidStack)i.getIngredient()).getFluid()==Fluids.WATER);target=dragTargets().getFirst();cachedArea=target.area();check(cachedArea.getWidth()==0,"pump begins offscreen");scrolls=0;});
            add("wheel reveals hidden pump target",BackpackGhostDragSmoke::revealPump);
            add("fluid release",BackpackGhostDragSmoke::drop);
            add("pump fluid persisted",()->{server(p->{var c=((Map<?,?>)call(p.containerMenu,"getUpgradeContainers")).get(1);check(((FluidStack)call(call(c,"getFluidFilterContainer"),"getFluid",0)).getFluid()==Fluids.WATER,"pump native water filter");conservation(p);});shot("fluid");search(Items.WATER_BUCKET);});
            add("bucket as fluid press",()->{beginItem(Items.WATER_BUCKET);target=dragTargets().stream().filter(t->t.area().getWidth()==18).findFirst().orElseThrow();});
            add("bucket as fluid release",BackpackGhostDragSmoke::drop);
            add("void controls",()->{for(var p:(List<?>)field(screen(),"panels")){var panel=call(p,"panel");if(call(panel,"kind").equals("item_filter")&&((Number)call(panel,"id")).intValue()==2){var f=screen().getClass().getDeclaredField("functionScroll");f.setAccessible(true);f.setInt(screen(),((Number)call(p,"y")).intValue());break;}}search(Items.APPLE);});
            add("void item press",()->{beginItem(Items.APPLE);chooseVisible();});
            add("void item release",BackpackGhostDragSmoke::drop);
            add("void fluid search",()->GuardianJeiPlugin.runtime().getIngredientFilter().setFilterText(net.minecraft.network.chat.Component.translatable("block.minecraft.water").getString()));
            add("void fluid press",()->{begin(i->i.getType()==NeoForgeTypes.FLUID_STACK&&((FluidStack)i.getIngredient()).getFluid()==Fluids.WATER);chooseVisible();});
            add("void fluid release",BackpackGhostDragSmoke::drop);
            add("void mutual exclusion",()->{server(p->{var c=((Map<?,?>)call(p.containerMenu,"getUpgradeContainers")).get(2);check(((FluidStack)call(call(c,"getFluidFilterContainer"),"getFluid",0)).getFluid()==Fluids.WATER,"void fluid saved");check(((net.minecraft.world.inventory.Slot)((List<?>)call(call(c,"getFilterLogicContainer"),"getFilterSlots")).getFirst()).getItem().isEmpty(),"fluid sample clears item counterpart");conservation(p);});search(Items.APPLE);});
            add("void replace fluid with item press",()->{beginItem(Items.APPLE);chooseVisible();});
            add("void replace fluid with item release",BackpackGhostDragSmoke::drop);
            add("void reverse exclusion",()->server(p->{var c=((Map<?,?>)call(p.containerMenu,"getUpgradeContainers")).get(2);check(((FluidStack)call(call(c,"getFluidFilterContainer"),"getFluid",0)).isEmpty(),"item sample clears fluid counterpart");check(((net.minecraft.world.inventory.Slot)((List<?>)call(call(c,"getFilterLogicContainer"),"getFilterSlots")).getFirst()).getItem().is(Items.APPLE),"void item counterpart saved; actual "+((List<?>)call(c,"getSlots")).stream().map(s->((net.minecraft.world.inventory.Slot)s).getItem().toString()).toList());conservation(p);}));
        }
        add("resize cancels pending target",()->{search(Items.EMERALD);screen().scrollToUpgrade(run<2?"item_filter":"traveler_collection");});
        add("drag before resize",()->{beginItem(Items.EMERALD);chooseVisible();Minecraft.getInstance().resizeDisplay();check(cachedArea.getWidth()==0,"resize invalidated old cached area");});
        add("stale target rejected",()->{target.accept().run();server(BackpackGhostDragSmoke::conservation);screen().onClose();});
        add("reopen",()->GuardianBackpacks.open(GuardianBackpacks.entries(Minecraft.getInstance().player).getFirst(),session));
        add("persistence",()->{check(BackpackManagement.memory(screen().getMenu(),memoryIndex).is(Items.EMERALD),"memory survives reopen");check(screen().getMenu().getSlot(filterIndex).getItem().is(run<2?Items.APPLE:Items.DIAMOND),"item filter survives reopen");shot("persisted");screen().onClose();Destiny2Mod.LOGGER.info("[BackpackGhostDragSmoke] verified bag {} GUI {}",run/2,2+run%2);});
    }
    private static void revealPump()throws Exception{if(cachedArea.getWidth()>0){check(cachedArea==target.area(),"hidden target kept cached rectangle");return;}check(++scrolls<70,"pump becomes visible through wheel");wheel(-1);steps.addFirst(new Step("wheel reveals hidden pump target",BackpackGhostDragSmoke::revealPump));}
    public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>10000)failure=new IllegalStateException("timeout");
        if(failure!=null){shot("failure");Destiny2Mod.LOGGER.error("[BackpackGhostDragSmoke] FAIL run {} step {}",run,stepName,failure);mc.stop();return;}
        if(mc.player==null||mc.getSingleplayerServer()==null||GuardianJeiPlugin.runtime()==null||!ready||tick-last<12)return;
        try{if(!prepared){prepared=true;mc.options.framerateLimit().set(60);plan();}if(steps.isEmpty()){if(++run==4){Destiny2Mod.LOGGER.info("[BackpackGhostDragSmoke] PASS real JEI press/drag/release, replacement, invalid drops, short clicks, scrolling cached targets, item/fluid filters, memory crossing, resize cancellation, persistence, conservation; both backpacks GUI 2/3");mc.stop();return;}plan();}var step=steps.removeFirst();stepName=step.name();Destiny2Mod.LOGGER.info("[BackpackGhostDragSmoke] {}: {}",run,stepName);step.work().run();last=tick;}catch(Throwable e){failure=e;}
    }
}
