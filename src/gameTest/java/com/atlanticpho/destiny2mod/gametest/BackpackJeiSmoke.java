package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.compat.GuardianJeiPlugin;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.*;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;

public final class BackpackJeiSmoke {
    private static int tick,start,phase,mode;private static boolean prepared;
    private static volatile boolean ready;private static volatile Throwable failure;
    private static GuardianMenuSession session;private static AbstractContainerScreen<?> parent;
    private static final String[] BAGS={"sophisticatedbackpacks:diamond_backpack","travelersbackpack:standard"};
    private static void check(boolean ok,String msg){if(!ok)throw new IllegalStateException(msg);}
    private static Object call(Object o,String name,Object...args)throws Exception{for(var m:o.getClass().getMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length){m.setAccessible(true);return m.invoke(o,args);}throw new NoSuchMethodException(name);}
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private interface Work{void run(ServerPlayer p)throws Exception;}
    private static void server(Minecraft mc,Work work){ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int n){phase=n;start=tick;}
    private static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));}
    private static void setup(ServerPlayer p)throws Exception{
        var config=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);var settings=config.getClass().getField("backpackSettings").get(config);call(settings.getClass().getField("allowOpeningFromSlot").get(settings),"set",true);call(settings.getClass().getField("allowOnlyEquippedBackpack").get(settings),"set",false);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,ItemStack.EMPTY);
        p.getInventory().clearContent();p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        if(mode==4){p.getInventory().setItem(10,new ItemStack(Items.OAK_PLANKS,12));p.inventoryMenu.broadcastChanges();return;}
        var bag=item(BAGS[mode%2]);IItemHandlerModifiable storage;
        if(mode%2==0){var w=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);call(w,"setContentsUuid",UUID.randomUUID());storage=(IItemHandlerModifiable)call(w,"getInventoryHandler");if(mode>=2)((IItemHandlerModifiable)call(w,"getUpgradeHandler")).setStackInSlot(0,item("sophisticatedbackpacks:crafting_upgrade"));}
        else{var w=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(bag,1,p,p.level());storage=(IItemHandlerModifiable)call(w,"getStorage");if(mode>=2)call(w,"setStarterUpgrade",item("travelersbackpack:crafting_upgrade"));}
        storage.setStackInSlot(storage.getSlots()-1,new ItemStack(Items.OAK_PLANKS,12));p.getInventory().setItem(9,bag);p.inventoryMenu.broadcastChanges();
    }
    @SuppressWarnings("unchecked") private static RecipeHolder<CraftingRecipe> recipe(String id){return (RecipeHolder<CraftingRecipe>)(RecipeHolder<?>)Minecraft.getInstance().level.getRecipeManager().byKey(ResourceLocation.withDefaultNamespace(id)).orElseThrow();}
    private static String recipeId(){return mode==2||mode==3?"chest":"crafting_table";}
    private static IRecipeTransferError transfer(String id,boolean max,boolean doit){var mc=Minecraft.getInstance();var runtime=GuardianJeiPlugin.runtime();var category=runtime.getRecipeManager().getRecipeCategory(RecipeTypes.CRAFTING);var value=recipe(id);var layout=runtime.getRecipeManager().createRecipeLayoutDrawable(category,value,runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup()).orElseThrow();var handler=runtime.getRecipeTransferManager().getRecipeTransferHandler(mc.player.containerMenu,category).orElseThrow();return handler.transferRecipe(mc.player.containerMenu,value,layout.getRecipeSlotsView(),mc.player,max,doit);}
    private static void show(String id){var runtime=GuardianJeiPlugin.runtime();runtime.getRecipesGui().showRecipes(runtime.getRecipeManager().getRecipeCategory(RecipeTypes.CRAFTING),List.of(recipe(id)),List.of());}
    private static void clickTransfer()throws Exception{
        var mc=Minecraft.getInstance();var list=(List<?>)field(field(mc.screen,"layouts"),"recipeLayoutsWithButtons");var layout=(IRecipeLayoutDrawable<?>)call(list.getFirst(),"getRecipeLayout");var button=layout.getRecipeTransferButtonArea();var rect=layout.getRect();double x=rect.getX()+button.getX()+button.getWidth()/2.,y=rect.getY()+button.getY()+button.getHeight()/2.;mc.screen.mouseClicked(x,y,0);mc.screen.mouseReleased(x,y,0);
    }
    private static List<Slot> all(AbstractContainerMenu menu)throws Exception{if(menu.getClass().getName().startsWith("net.p3pp3rf1y.")){int count=(Integer)call(menu,"getTotalSlotsNumber");var result=new ArrayList<Slot>();for(int i=0;i<count;i++)result.add(menu.getSlot(i));return result;}return menu.slots;}
    private static int total(AbstractContainerMenu menu,Item item)throws Exception{return all(menu).stream().filter(s->s.getItem().is(item)&&!(s instanceof ResultSlot)).mapToInt(s->s.getItem().getCount()).sum();}
    private static void shot(String suffix){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"backpack-jei-"+mode+"-"+suffix+".png",mc.getMainRenderTarget(),m->{});}
    private static void boundaryTests(ServerPlayer p)throws Exception{
        var menu=p.containerMenu;var craft=((BackpackCrafting.Owner)menu).destiny2mod$crafting();var grid=craft.slots;var table=(CraftingRecipe)p.serverLevel().getRecipeManager().byKey(ResourceLocation.withDefaultNamespace("crafting_table")).orElseThrow().value();
        // A full inventory must not lose a component-bearing old input or any source stack.
        for(var s:all(menu))if(!grid.contains(s)&&s.mayPickup(p)&&s.mayPlace(new ItemStack(Items.COBBLESTONE)))s.set(new ItemStack(Items.COBBLESTONE,s.getMaxStackSize(new ItemStack(Items.COBBLESTONE))));
        var source=menu.slots.stream().filter(s->s.container==p.getInventory()&&s.getContainerSlot()==10).findFirst().orElseThrow();source.set(new ItemStack(Items.OAK_PLANKS,64));
        for(int i=0;i<4;i++)grid.get(i).set(ItemStack.EMPTY);var named=new ItemStack(Items.DIAMOND);named.set(DataComponents.CUSTOM_NAME,Component.literal("preserve-jei"));grid.get(0).set(named);
        var before=all(menu).stream().map(s->s.getItem().copy()).toList();var full=BackpackRecipeTransfer.plan(menu,p,table,false);check(full.error()==BackpackRecipeTransfer.Error.NO_ROOM,"full inventory rejects without room");for(int i=0;i<before.size();i++)check(ItemStack.matches(before.get(i),all(menu).get(i).getItem()),"failed planning has no mutation");
        source.set(new ItemStack(Items.OAK_PLANKS,4));var fits=BackpackRecipeTransfer.plan(menu,p,table,false);check(fits.error()==BackpackRecipeTransfer.Error.NONE,"consumed materials free a slot for old input");fits.apply();check(source.getItem().is(Items.DIAMOND)&&source.getItem().getHoverName().getString().equals("preserve-jei"),"old input name and exact count preserved");
        for(int i=0;i<4;i++)grid.get(i).set(ItemStack.EMPTY);source.set(new ItemStack(Items.OAK_PLANKS,3));check(BackpackRecipeTransfer.plan(menu,p,table,false).error()==BackpackRecipeTransfer.Error.MISSING,"missing material rejected");
        menu.broadcastChanges();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackJeiSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>6500)failure=new IllegalStateException("timeout mode "+mode+" phase "+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[BackpackJeiSmoke] FAIL mode {} phase {}",mode,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||GuardianJeiPlugin.runtime()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.guiScale().set(3);mc.resizeDisplay();mc.options.framerateLimit().set(60);server(mc,BackpackJeiSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{if(mode<4)GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);next(2);}
                case 2->{parent=(AbstractContainerScreen<?>)mc.screen;check(mode==4?mc.screen instanceof GuardianInventoryScreen:mc.screen instanceof GuardianBackpackScreen,"unified screen");var area=mode==4?((GuardianInventoryScreen)parent).recipeArea():((GuardianBackpackScreen)parent).recipeArea();check(GuardianJeiPlugin.runtime().getScreenHelper().getGuiClickableArea(parent,area.getX()+2,area.getY()+2).findAny().isPresent(),"dynamic arrow recipe entry registered");check(transfer(recipeId(),false,false)==null,"live JEI handler accepts stocked recipe");if(mode<2)check(transfer("chest",false,false)!=null,"2x2 rejects 3x3 recipe");show(recipeId());next(3);}
                case 3->{check(GuardianJeiPlugin.runtime().getRecipesGui().getParentScreen().orElseThrow()==parent,"recipe viewer retains inventory parent");shot("recipe");clickTransfer();next(4);}
                case 4->{check(mc.screen==parent,"actual JEI plus returns to same screen");var result=all(mc.player.containerMenu).stream().filter(s->s.getItem().is(mode==2||mode==3?Items.CHEST:Items.CRAFTING_TABLE)).findFirst().orElseThrow();shot("filled");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,result.index,0,ClickType.QUICK_MOVE,mc.player);next(5);}
                case 5->{server(mc,p->{int consumed=mode==2||mode==3?8:4;check(total(p.containerMenu,Items.OAK_PLANKS)==12-consumed,"native result consumes exact materials");check(total(p.containerMenu,mode==2||mode==3?Items.CHEST:Items.CRAFTING_TABLE)==1,"one actual crafted output in native configured destination");});next(6);}
                case 6->{if(mode<2){check(transfer("crafting_table",true,true)==null,"max transfer accepted");next(7);}else next(10);}
                case 7->{server(mc,p->{var c=((BackpackCrafting.Owner)p.containerMenu).destiny2mod$crafting();check(c.slots.subList(0,4).stream().allMatch(s->s.getItem().is(Items.OAK_PLANKS)&&s.getItem().getCount()==2),"maximum distributes two complete recipes");});next(8);}
                case 8->{server(mc,BackpackJeiSmoke::boundaryTests);next(9);}
                case 9->{check(transfer("crafting_table",false,false)!=null,"JEI missing materials shown");PacketDistributor.sendToServer(new BackpackRecipePacket(mc.player.containerMenu.containerId+1,ResourceLocation.withDefaultNamespace("crafting_table"),false));PacketDistributor.sendToServer(new BackpackRecipePacket(mc.player.containerMenu.containerId,ResourceLocation.withDefaultNamespace("chest"),false));next(90);}
                case 90->{server(mc,p->check(((BackpackCrafting.Owner)p.containerMenu).destiny2mod$crafting().slots.subList(0,4).stream().allMatch(s->s.getItem().isEmpty()),"stale container and oversized recipe packets ignored"));next(10);}
                case 10->{mc.screen.onClose();if(++mode==5){next(12);return;}server(mc,BackpackJeiSmoke::setup);mc.options.guiScale().set(mode%2==0?2:3);mc.resizeDisplay();next(0);}
                case 12->{Destiny2Mod.LOGGER.info("[BackpackJeiSmoke] PASS actual JEI recipe screen and plus-button transfers for both native 3x3 menus, both fallback 2x2 menus and vanilla inventory; exact server crafting and max fill; off-page storage sources; full inventory safe rejection, freed-space return and component preservation; missing/oversized/stale requests rejected; GUI 2/3");mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
