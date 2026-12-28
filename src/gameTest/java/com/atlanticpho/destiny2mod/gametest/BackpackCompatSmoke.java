package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.ClickType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.lwjgl.glfw.GLFW;
import com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;

/** Exercises the actual optional jars, their packets and menus, never emulated storage. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackCompatSmoke {
    private static int tick,phase,start;private static boolean prepared;private static volatile boolean ready;private static volatile Throwable failure;
    private static GuardianMenuSession session;private static Item creativeItem;
    private static final java.util.Map<KeyMapping,InputConstants.Key> oldKeys=new java.util.IdentityHashMap<>();
    private static KeyMapping sbKey()throws Exception{return (KeyMapping)Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler").getField("BACKPACK_OPEN_KEYBIND").get(null);}
    private static KeyMapping tbKey()throws Exception{return (KeyMapping)Class.forName("com.tiviacz.travelersbackpack.handlers.ModClientEventHandler").getField("OPEN_BACKPACK").get(null);}
    private static void rebind(KeyMapping binding,int code){oldKeys.putIfAbsent(binding,binding.getKey());binding.setKey(InputConstants.Type.KEYSYM.getOrCreate(code));KeyMapping.resetMapping();}
    private static void pressShortcut(KeyMapping binding){KeyMapping.click(binding.getKey());net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.InputEvent.Key(binding.getKey().getValue(),0,GLFW.GLFW_PRESS,0));}
    private static void restoreKeys(){oldKeys.forEach((binding,key)->{binding.setKey(key);binding.setDown(false);});oldKeys.clear();KeyMapping.resetMapping();}
    private static boolean unified(){return Boolean.getBoolean("destiny2mod.backpackUnifiedSmoke");}
    private static ItemStack item(String id){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));check(!stack.isEmpty(),"fixture missing "+id);return stack;}
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static void next(int n){phase=n;start=tick;}
    private static void setup(ServerPlayer p)throws Exception{
        Object config=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);
        Object settings=config.getClass().getField("backpackSettings").get(config);
        ((net.neoforged.neoforge.common.ModConfigSpec.BooleanValue)settings.getClass().getField("allowOpeningFromSlot").get(settings)).set(true);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").ifPresent(h->h.getStacks().setStackInSlot(0,ItemStack.EMPTY));
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
        var bag=item("sophisticatedbackpacks:diamond_backpack");
        Object wrapper=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);
        wrapper.getClass().getMethod("setContentsUuid",java.util.UUID.class).invoke(wrapper,java.util.UUID.randomUUID());
        var upgrades=(IItemHandlerModifiable)wrapper.getClass().getMethod("getUpgradeHandler").invoke(wrapper);
        String[] ids={"crafting_upgrade","feeding_upgrade","tank_upgrade","xp_pump_upgrade"};
        for(int i=0;i<ids.length;i++)upgrades.setStackInSlot(i,item("sophisticatedbackpacks:"+ids[i]));
        wrapper.getClass().getMethod("setOpenTabId",int.class).invoke(wrapper,0);
        var storage=(IItemHandlerModifiable)wrapper.getClass().getMethod("getInventoryHandler").invoke(wrapper);
        storage.setStackInSlot(storage.getSlots()-1,new ItemStack(Items.DIAMOND,5));
        var traveler=item("travelersbackpack:standard");
        Object travelerWrapper=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(traveler,1,p,p.level());
        var crafting=item("travelersbackpack:crafting_upgrade");
        @SuppressWarnings("unchecked") var tabOpen=(net.minecraft.core.component.DataComponentType<Boolean>)((java.util.function.Supplier<?>)Class.forName("com.tiviacz.travelersbackpack.init.ModDataComponents").getField("TAB_OPEN").get(null)).get();
        crafting.set(tabOpen,!unified());
        travelerWrapper.getClass().getMethod("setStarterUpgrade",ItemStack.class).invoke(travelerWrapper,crafting);
        travelerWrapper.getClass().getMethod("setStarterUpgrade",ItemStack.class).invoke(travelerWrapper,item("travelersbackpack:tanks_upgrade"));
        p.getInventory().setItem(9,bag);p.getInventory().setItem(10,traveler);
        p.getInventory().setItem(11,new ItemStack(Items.OAK_PLANKS,17));p.getInventory().setItem(12,new ItemStack(Items.COBBLESTONE,23));p.inventoryMenu.broadcastChanges();
    }
    private static void open(Minecraft mc,String prefix){var found=GuardianBackpacks.entries(mc.player);check(found.size()==2,"both backpacks listed exactly once: "+found.size());var entry=found.stream().filter(e->e.key().startsWith(prefix)).findFirst().orElseThrow();if(unified())GuardianBackpacks.open(entry,session);else GuardianBackpacks.openNative(entry,session);}
    private static void nativeMenu(Minecraft mc,String prefix){check(unified()?mc.screen instanceof GuardianBackpackScreen:mc.screen!=null&&mc.screen.getClass().getName().startsWith(prefix),"native menu opened: "+mc.screen);check(mc.player.containerMenu!=mc.player.inventoryMenu,"real server menu");}
    private static void move(Minecraft mc,int playerSlot){var menu=mc.player.containerMenu;var slot=menu.slots.stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==playerSlot).findFirst().orElseThrow();mc.gameMode.handleInventoryMouseClick(menu.containerId,slot.index,0,ClickType.QUICK_MOVE,mc.player);}
    private static void back(Minecraft mc){if(mc.screen instanceof GuardianBackpackScreen){mc.screen.keyPressed(GLFW.GLFW_KEY_ESCAPE,0,0);return;}var button=(net.minecraft.client.gui.components.Button)mc.screen.children().stream().filter(v->v instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().contains("返回物品栏")).findFirst().orElseThrow();button.onPress();}
    private static java.util.List<net.minecraft.world.inventory.Slot> craftSlots(Minecraft mc)throws Exception{
        var screen=(GuardianBackpackScreen)mc.screen;var f=GuardianBackpackScreen.class.getDeclaredField("layout");f.setAccessible(true);var layout=f.get(screen);var c=layout.getClass().getDeclaredField("crafting");c.setAccessible(true);
        @SuppressWarnings("unchecked") var slots=(java.util.List<net.minecraft.world.inventory.Slot>)c.get(layout);check(slots.size()==9||slots.size()==4,"native craft input slots");return slots;
    }
    private static net.minecraft.world.inventory.Slot result(Minecraft mc)throws Exception{var f=GuardianBackpackScreen.class.getDeclaredField("layout");f.setAccessible(true);var layout=f.get(mc.screen);var r=layout.getClass().getDeclaredField("result");r.setAccessible(true);return (net.minecraft.world.inventory.Slot)r.get(layout);}
    private static void hit(Minecraft mc,net.minecraft.world.inventory.Slot slot,int button){check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"actual visible slot "+slot.index);mc.screen.mouseClicked(slot.x+8,slot.y+8,button);mc.screen.mouseReleased(slot.x+8,slot.y+8,button);}
    private static void craft(Minecraft mc,Item ingredient)throws Exception{var screen=(GuardianBackpackScreen)mc.screen;var source=screen.displayedSlots().stream().filter(s->s.getItem().is(ingredient)).findFirst().orElseThrow();hit(mc,source,0);var slots=craftSlots(mc);for(int i:new int[]{0,1,2,3,5,6,7,8})hit(mc,slots.get(i),1);hit(mc,source,0);}
    private static void takeResult(Minecraft mc)throws Exception{var slot=result(mc);mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,ClickType.QUICK_MOVE,mc.player);}
    private static int total(Minecraft mc,Item item)throws Exception{var result=result(mc);return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s!=result&&s.getItem().is(item)).mapToInt(s->s.getItem().getCount()).sum();}
    private static void press(Minecraft mc,String label){var b=(net.minecraft.client.gui.components.Button)mc.screen.children().stream().filter(v->v instanceof net.minecraft.client.gui.components.Button button&&button.getMessage().getString().equals(label)).findFirst().orElseThrow();b.onPress();}
    private static void leaveIngredient(Minecraft mc,Item item)throws Exception{var s=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(v->v.getItem().is(item)).findFirst().orElseThrow();hit(mc,s,0);hit(mc,craftSlots(mc).getFirst(),1);hit(mc,s,0);}
    private static void shot(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,(unified()?"backpacks-unified-":"backpacks-")+name+".png",mc.getMainRenderTarget(),m->{});}
    private static Object call(Object target,String name,Object... args)throws Exception{for(var m:target.getClass().getMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length)return m.invoke(target,args);throw new NoSuchMethodException(name);}
    private static Object upgrade(Object menu,String kind)throws Exception{
        java.util.Collection<?> values;
        if(menu.getClass().getName().startsWith("net.p3pp3rf1y"))values=((java.util.Map<?,?>)call(menu,"getUpgradeContainers")).values();
        else values=((java.util.Map<?,?>)menu.getClass().getField("mappedSlots").get(menu)).keySet().stream().map(k->((java.util.Optional<?>)k).orElse(null)).filter(java.util.Objects::nonNull).toList();
        return values.stream().filter(v->v.getClass().getSimpleName().toLowerCase().contains(kind)).findFirst().orElseThrow();
    }
    private static String functionKind="upgrades";
    private static void select(Minecraft mc,String kind)throws Exception{
        functionKind=kind;var screen=(GuardianBackpackScreen)mc.screen;screen.scrollToUpgrade(kind);
        check(craftSlots(mc).stream().allMatch(screen::isSlotVisible),"crafting remains visible while using "+kind);
        check(screen.displayedSlots().stream().anyMatch(v->v.container!=mc.player.getInventory()&&screen.isSlotVisible(v)),"backpack stays on the same page");
    }
    private static void pressStart(Minecraft mc,String prefix)throws Exception{
        for(int i=0;i<20;i++){
            var found=mc.screen.children().stream().filter(v->v instanceof net.minecraft.client.gui.components.Button button&&button.getMessage().getString().startsWith(prefix)).findFirst();
            if(found.isPresent()){var b=(net.minecraft.client.gui.components.Button)found.get();if(b.visible){b.onPress();return;}}
            mc.screen.mouseScrolled(mc.screen.width-16,mc.screen.height/2,0,-1);
            var method=GuardianBackpackScreen.class.getDeclaredMethod("reflow");method.setAccessible(true);method.invoke(mc.screen);
        }throw new IllegalStateException("inline control missing: "+prefix);
    }
    @SuppressWarnings("unchecked") private static java.util.List<net.minecraft.world.inventory.Slot> functionSlots(Minecraft mc)throws Exception{
        var sf=GuardianBackpackScreen.class.getDeclaredField("functions");sf.setAccessible(true);var f=sf.get(mc.screen);var field=f.getClass().getDeclaredField("panels");field.setAccessible(true);
        for(var p:(java.util.List<?>)field.get(f)){var kind=p.getClass().getDeclaredMethod("kind");kind.setAccessible(true);if(kind.invoke(p).equals(functionKind)){var slots=p.getClass().getDeclaredMethod("slots");slots.setAccessible(true);return (java.util.List<net.minecraft.world.inventory.Slot>)slots.invoke(p);}}
        throw new IllegalStateException("inline slots missing: "+functionKind);
    }
    private static void nativeRoundTrip(Minecraft mc)throws Exception{var field=GuardianBackpackScreen.class.getDeclaredField("entry");field.setAccessible(true);GuardianBackpacks.openNative((GuardianBackpacks.Entry)field.get(mc.screen),session);}
    private interface ServerCheck{void run(ServerPlayer p)throws Exception;}
    private static void server(Minecraft mc,ServerCheck action){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{action.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));}catch(Throwable e){failure=e;}});}
    private static void putBucket(Minecraft mc,int source)throws Exception{var slot=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(v->v.container==mc.player.getInventory()&&v.getContainerSlot()==source).findFirst().orElseThrow();hit(mc,slot,0);hit(mc,functionSlots(mc).getFirst(),0);}
    private static void finish(Minecraft mc){restoreKeys();mc.screen.keyPressed(GLFW.GLFW_KEY_H,0,0);check(mc.screen==null,"inventory closes");check(mc.player.inventoryMenu.getSlot(9).x==8,"vanilla slot positions restored");Destiny2Mod.LOGGER.info("[BackpackSmoke] PASS mode={} installed jars, exact transfers, reopen persistence, GUI 2/3, default restriction, equipped Curios; unified mode verifies both 3x3 recipes, closed tab activation, function round trips, saved craft inputs, last-page transfer and direct 2x2 and input return; embedded feeding/XP/tanks server mutations, E routing and creative inventory; native/shared/rebound backpack keys, mouse bindings, live hints and rebound quick-move",unified()?"unified":"native");mc.stop();}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackCompatSmoke")&&!unified())return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.screen.onClose();
        if(++tick>3600)failure=new IllegalStateException("timeout phase "+phase);
        if(failure!=null){restoreKeys();Destiny2Mod.LOGGER.error("[BackpackSmoke] FAIL",failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.setScreen(null);var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{setup(mc.getSingleplayerServer().getPlayerList().getPlayer(uuid));ready=true;}catch(Throwable e){failure=e;}});next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{var screen=new ArmorOverviewScreen();mc.setScreen(screen);session=screen.session();session.open(1);next(1);}
                case 1->{shot(mc,"inventory");open(mc,"sophisticatedbackpacks:");next(2);}
                case 2->{nativeMenu(mc,"net.p3pp3rf1y.sophisticatedbackpacks.");shot(mc,"sophisticated-functions");move(mc,11);next(3);}
                case 3->{check(mc.player.getInventory().getItem(11).isEmpty(),"SB quick move removes source");check(mc.player.containerMenu.slots.stream().filter(s->s.container!=mc.player.getInventory()&&s.getItem().is(Items.OAK_PLANKS)).mapToInt(s->s.getItem().getCount()).sum()==17,"SB exact storage count");back(mc);next(4);}
                case 4->{check(mc.screen instanceof GuardianInventoryScreen,"return to same inventory");open(mc,"travelersbackpack:");next(5);}
                case 5->{nativeMenu(mc,"com.tiviacz.travelersbackpack.");shot(mc,"travelers-functions");move(mc,12);next(6);}
                case 6->{check(mc.player.getInventory().getItem(12).isEmpty(),"TB quick move removes source");check(mc.player.containerMenu.slots.stream().filter(s->s.container!=mc.player.getInventory()&&s.getItem().is(Items.COBBLESTONE)).mapToInt(s->s.getItem().getCount()).sum()==23,"TB exact storage count");back(mc);mc.options.guiScale().set(3);mc.resizeDisplay();next(7);}
                case 7->{shot(mc,"inventory-compact");open(mc,"sophisticatedbackpacks:");next(8);}
                case 8->{nativeMenu(mc,"net.p3pp3rf1y.sophisticatedbackpacks.");check(mc.player.containerMenu.slots.stream().anyMatch(s->s.getItem().is(Items.OAK_PLANKS)&&s.getItem().getCount()==17),"SB persisted after other backpack");shot(mc,"sophisticated-compact");if(unified()){craft(mc,Items.OAK_PLANKS);next(81);}else{back(mc);next(9);}}
                case 81->{check(result(mc).getItem().is(Items.CHEST),"SB real 3x3 chest recipe output");shot(mc,"sophisticated-crafting");takeResult(mc);next(82);}
                case 82->{check(total(mc,Items.OAK_PLANKS)==9&&total(mc,Items.CHEST)==1,"SB craft consumes exactly eight planks");leaveIngredient(mc,Items.OAK_PLANKS);nativeRoundTrip(mc);next(83);}
                case 83->{check(mc.screen.getClass().getName().startsWith("net.p3pp3rf1y.sophisticatedbackpacks."),"SB real function panel");shot(mc,"sophisticated-native");press(mc,"‹ 返回背包");next(84);}
                case 84->{check(craftSlots(mc).getFirst().getItem().is(Items.OAK_PLANKS)&&total(mc,Items.OAK_PLANKS)==9,"SB crafting input survives native round trip");var s=(GuardianBackpackScreen)mc.screen;var last=s.displayedSlots().stream().filter(v->v.getItem().is(Items.DIAMOND)).findFirst().orElseThrow();check(!s.isSlotVisible(last),"last storage page initially hidden");s.mouseScrolled(s.width/2.0,s.height-60,0,-100);next(85);}
                case 85->{var s=(GuardianBackpackScreen)mc.screen;for(int i=0;i<8;i++)s.mouseScrolled(s.width/2.0,s.height-60,0,-1);next(86);}
                case 86->{var s=(GuardianBackpackScreen)mc.screen;var last=s.displayedSlots().stream().filter(v->v.getItem().is(Items.DIAMOND)).findFirst().orElseThrow();check(s.isSlotVisible(last),"last storage page accessible");shot(mc,"sophisticated-last-page");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,last.index,0,ClickType.QUICK_MOVE,mc.player);next(87);}
                case 87->{check(mc.player.getInventory().countItem(Items.DIAMOND)==5,"last page transfer exact");back(mc);next(9);}
                case 9->{open(mc,"travelersbackpack:");next(10);}
                case 10->{nativeMenu(mc,"com.tiviacz.travelersbackpack.");check(mc.player.containerMenu.slots.stream().anyMatch(s->s.getItem().is(Items.COBBLESTONE)&&s.getItem().getCount()==23),"TB persisted after other backpack");shot(mc,"travelers-compact");if(unified()){craft(mc,Items.COBBLESTONE);next(101);}else{back(mc);next(11);}}
                case 101->{check(result(mc).getItem().is(Items.FURNACE),"TB native recipe packet displays 3x3 furnace output");shot(mc,"travelers-crafting");takeResult(mc);next(102);}
                case 102->{check(total(mc,Items.COBBLESTONE)==15&&total(mc,Items.FURNACE)==1,"TB craft consumes exactly eight cobblestone");leaveIngredient(mc,Items.COBBLESTONE);nativeRoundTrip(mc);next(103);}
                case 103->{check(mc.screen.getClass().getName().startsWith("com.tiviacz.travelersbackpack."),"TB real tank/function panel");shot(mc,"travelers-native");press(mc,"‹ 返回背包");next(104);}
                case 104->{check(craftSlots(mc).getFirst().getItem().is(Items.COBBLESTONE)&&total(mc,Items.COBBLESTONE)==15,"TB craft input survives native round trip");back(mc);next(11);}
                case 11->{
                    Object config=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);Object settings=config.getClass().getField("backpackSettings").get(config);
                    ((net.neoforged.neoforge.common.ModConfigSpec.BooleanValue)settings.getClass().getField("allowOpeningFromSlot").get(settings)).set(false);
                    var restricted=GuardianBackpacks.entries(mc.player).stream().filter(e->e.key().startsWith("travelersbackpack:")).findFirst().orElseThrow();check(!restricted.unavailableReason().isEmpty(),"default TB restriction explained");var screen=mc.screen;GuardianBackpacks.open(restricted,session);check(mc.screen==screen,"restricted entry does not close or open a container");
                    var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var stack=p.getInventory().removeItemNoUpdate(10);top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,stack);p.inventoryMenu.broadcastChanges();}catch(Throwable e){failure=e;}});next(12);
                }
                case 12->{open(mc,"travelersbackpack:equipped");next(13);}
                case 13->{nativeMenu(mc,"com.tiviacz.travelersbackpack.");shot(mc,"travelers-equipped");back(mc);next(14);}
                case 14->{check(mc.screen instanceof GuardianInventoryScreen,"final return");if(unified()){
                    var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);p.getInventory().setItem(13,item("sophisticatedbackpacks:backpack"));p.getInventory().setItem(14,new ItemStack(Items.OAK_PLANKS,8));p.inventoryMenu.broadcastChanges();});next(140);
                }else finish(mc);}
                case 140->{var e=GuardianBackpacks.entries(mc.player).stream().filter(v->v.key().endsWith(":13")).findFirst().orElseThrow();GuardianBackpacks.open(e,session);next(141);}
                case 141->{check(mc.screen instanceof GuardianBackpackScreen&&craftSlots(mc).size()==4,"plain bag has direct 2x2 inputs");var source=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(v->v.container==mc.player.getInventory()&&v.getContainerSlot()==14).findFirst().orElseThrow();hit(mc,source,0);for(var slot:craftSlots(mc))hit(mc,slot,1);hit(mc,source,0);next(142);}
                case 142->{check(result(mc).getItem().is(Items.CRAFTING_TABLE),"real 2x2 recipe response");shot(mc,"direct-2x2");takeResult(mc);next(143);}
                case 143->{check(total(mc,Items.CRAFTING_TABLE)==1,"2x2 shift craft result");leaveIngredient(mc,Items.OAK_PLANKS);back(mc);next(144);}
                case 144->{check(mc.screen instanceof GuardianInventoryScreen&&mc.player.getInventory().countItem(Items.OAK_PLANKS)==4,"2x2 closes returning remaining inputs exactly");var entry=GuardianBackpacks.entries(mc.player).stream().filter(v->v.key().endsWith(":13")).findFirst().orElseThrow();GuardianBackpacks.open(entry,session);next(1441);}
                case 1441->{select(mc,"upgrades");server(mc,p->{p.getInventory().setItem(16,item("sophisticatedbackpacks:crafting_upgrade"));p.containerMenu.broadcastChanges();});next(1442);}
                case 1442->{var source=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(v->v.container==mc.player.getInventory()&&v.getContainerSlot()==16).findFirst().orElseThrow();hit(mc,source,0);hit(mc,functionSlots(mc).getFirst(),0);next(1443);}
                case 1443->{select(mc,"storage");next(1444);}
                case 1444->{check(craftSlots(mc).size()==9,"installing crafting upgrade switches 2x2 to 3x3");shot(mc,"installed-crafting");select(mc,"upgrades");next(1445);}
                case 1445->{hit(mc,functionSlots(mc).getFirst(),0);var target=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(v->v.container==mc.player.getInventory()&&v.getContainerSlot()==16).findFirst().orElseThrow();hit(mc,target,0);next(1446);}
                case 1446->{select(mc,"storage");next(1447);}
                case 1447->{check(craftSlots(mc).size()==4,"removing crafting upgrade restores 2x2");back(mc);next(145);}
                case 145->{mc.options.guiScale().set(2);mc.resizeDisplay();server(mc,p->{setup(p);p.setExperienceLevels(30);p.setExperiencePoints(0);p.getInventory().setItem(14,new ItemStack(Items.WATER_BUCKET));p.getInventory().setItem(15,new ItemStack(Items.WATER_BUCKET));
                    var sb=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,p.getInventory().getItem(9));var wrappers=(java.util.Map<?,?>)call(call(sb,"getUpgradeHandler"),"getSlotWrappers");var xp=wrappers.values().stream().filter(v->v.getClass().getSimpleName().contains("XpPump")).findFirst().orElseThrow();var dir=call(xp,"getDirection");var off=java.util.Arrays.stream(dir.getClass().getEnumConstants()).filter(v->v.toString().equals("OFF")).findFirst().orElseThrow();call(xp,"setDirection",off);
                    var tb=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(p.getInventory().getItem(10),1,p,p.level());((IItemHandlerModifiable)call(tb,"getUpgrades")).setStackInSlot(0,item("travelersbackpack:feeding_upgrade"));p.inventoryMenu.broadcastChanges();});next(200);}
                case 200->{open(mc,"sophisticatedbackpacks:");next(201);}
                case 201->{select(mc,"feeding");next(202);}
                case 202->{shot(mc,"feeding-controls");pressStart(mc,"受伤立即进食");next(203);}
                case 203->{server(mc,p->check(!(Boolean)call(upgrade(p.containerMenu,"feeding"),"shouldFeedImmediatelyWhenHurt"),"feeding setting reached server"));select(mc,"xp");next(204);}
                case 204->{shot(mc,"xp-controls");pressStart(mc,"全部存入");next(205);}
                case 205->{server(mc,p->check(p.experienceLevel==0,"XP store consumes real player experience"));pressStart(mc,"全部取出");next(206);}
                case 206->{server(mc,p->check(p.experienceLevel==30,"XP withdrawal restores original levels"));select(mc,"tank");next(207);}
                case 207->{putBucket(mc,14);next(208);}
                case 208->{server(mc,p->check(((net.neoforged.neoforge.fluids.FluidStack)call(upgrade(p.containerMenu,"tank"),"getContents")).getAmount()==1000,"SB tank receives real bucket"));shot(mc,"tank-controls");back(mc);next(209);}
                case 209->{open(mc,"travelersbackpack:");next(210);}
                case 210->{check(craftSlots(mc).size()==4,"TB without craft upgrade has direct 2x2");var source=((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(v->v.getItem().is(Items.OAK_PLANKS)).findFirst().orElseThrow();hit(mc,source,0);for(var slot:craftSlots(mc))hit(mc,slot,1);hit(mc,source,0);next(2101);}
                case 2101->{check(result(mc).getItem().is(Items.CRAFTING_TABLE),"TB direct 2x2 output synchronized");shot(mc,"traveler-direct-2x2");takeResult(mc);next(2102);}
                case 2102->{check(total(mc,Items.CRAFTING_TABLE)==1&&total(mc,Items.OAK_PLANKS)==13,"TB direct 2x2 transaction exact");select(mc,"feeding");next(211);}
                case 211->{pressStart(mc,"负面食物");shot(mc,"traveler-feeding-controls");next(212);}
                case 212->{server(mc,p->check(((java.util.List<?>)call(upgrade(p.containerMenu,"feeding"),"getFilter")).get(2).equals(1),"TB feeding setting reached server"));select(mc,"tank");next(213);}
                case 213->{putBucket(mc,15);next(214);}
                case 214->{server(mc,p->check(((net.neoforged.neoforge.fluids.capability.templates.FluidTank)call(upgrade(p.containerMenu,"tank"),"getLeftTank")).getFluidAmount()==1000,"TB tank receives real bucket"));shot(mc,"traveler-tank-controls");mc.options.guiScale().set(3);mc.resizeDisplay();next(215);}
                case 215->{shot(mc,"traveler-controls-compact");back(mc);next(216);}
                case 216->{mc.screen.onClose();net.minecraft.client.KeyMapping.click(com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT.getKey());next(217);}
                case 217->{check(mc.screen instanceof GuardianInventoryScreen,"E opens inventory without Ghost");mc.screen.onClose();server(mc,p->p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));next(218);}
                case 218->{net.minecraft.client.KeyMapping.click(com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT.getKey());next(219);}
                case 219->{check(mc.screen instanceof GuardianCreativeInventoryScreen,"E opens native creative tabs");shot(mc,"creative-inventory");var cs=(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)mc.screen;var source=cs.getMenu().slots.getFirst();creativeItem=source.getItem().getItem();for(var slot:new net.minecraft.world.inventory.Slot[]{source,cs.getMenu().slots.get(53)}){mc.screen.mouseClicked(cs.getGuiLeft()+slot.x+8,cs.getGuiTop()+slot.y+8,0);mc.screen.mouseReleased(cs.getGuiLeft()+slot.x+8,cs.getGuiTop()+slot.y+8,0);}next(2191);}
                case 2191->{server(mc,p->check(p.getInventory().getItem(8).is(creativeItem),"creative catalog item reaches server hotbar"));var select=net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab",net.minecraft.world.item.CreativeModeTab.class);select.setAccessible(true);select.invoke(mc.screen,net.minecraft.world.item.CreativeModeTabs.searchTab());mc.screen.keyPressed(GLFW.GLFW_KEY_A,0,0);mc.screen.charTyped('a',0);mc.screen.keyPressed(GLFW.GLFW_KEY_D,0,0);mc.screen.charTyped('d',0);check(mc.screen instanceof GuardianCreativeInventoryScreen,"creative search A/D does not navigate");var search=((com.atlanticpho.destiny2mod.mixin.client.GuardianCreativeAccessor)(Object)mc.screen).destiny2mod$searchBox();check(search.getValue().equals("ad"),"creative search text preserved");next(2192);}
                case 2192->{shot(mc,"creative-search");var access=(com.atlanticpho.destiny2mod.mixin.client.GuardianCreativeAccessor)(Object)mc.screen;access.destiny2mod$selectTab(net.minecraft.world.item.CreativeModeTabs.allTabs().stream().filter(t->t.getType()==CreativeModeTab.Type.INVENTORY).findFirst().orElseThrow());next(2193);}
                case 2193->{shot(mc,"creative-player-inventory");var cs=(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)mc.screen;for(int index:new int[]{44,46}){var slot=cs.getMenu().getSlot(index);mc.screen.mouseClicked(cs.getGuiLeft()+slot.x+8,cs.getGuiTop()+slot.y+8,0);mc.screen.mouseReleased(cs.getGuiLeft()+slot.x+8,cs.getGuiTop()+slot.y+8,0);}next(2194);}
                case 2194->{server(mc,p->check(p.getInventory().getItem(8).isEmpty(),"creative destroy slot clears server hotbar"));press(mc,CreativeModeTabs.getDefaultTab().getDisplayName().getString());mc.options.guiScale().set(2);mc.resizeDisplay();next(2195);}
                case 2195->{shot(mc,"creative-wide");press(mc,"随身物品与背包");next(220);}
                case 220->{check(mc.screen instanceof GuardianInventoryScreen,"creative player can reach crafting and bags");mc.screen.onClose();server(mc,p->p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL));next(221);}
                case 221->{net.minecraft.client.KeyMapping.click(com.atlanticpho.destiny2mod.client.ghost.GhostClient.SUMMON.getKey());next(222);}
                case 222->{check(com.atlanticpho.destiny2mod.client.ghost.GhostClient.ownGhost()!=null,"TAB still summons Ghost");net.minecraft.client.KeyMapping.click(com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT.getKey());next(223);}
                case 223->{check(mc.screen==null,"TAB then E remains world interaction");new ArmorOverviewScreen().session().open(1);next(224);}
                case 224->{mc.screen.onClose();rebind(sbKey(),GLFW.GLFW_KEY_J);rebind(tbKey(),GLFW.GLFW_KEY_K);pressShortcut(sbKey());next(225);}
                case 225->{check(mc.screen instanceof GuardianInventoryScreen,"SB rebound native shortcut opens unified inventory");check(mc.player.containerMenu==mc.player.inventoryMenu,"SB shortcut does not send native open request");mc.screen.onClose();pressShortcut(tbKey());next(226);}
                case 226->{check(mc.screen instanceof GuardianInventoryScreen,"TB rebound native shortcut opens unified inventory: "+mc.screen);check(mc.player.containerMenu==mc.player.inventoryMenu,"TB shortcut does not send native open request");mc.screen.onClose();rebind(sbKey(),GLFW.GLFW_KEY_B);rebind(tbKey(),GLFW.GLFW_KEY_B);pressShortcut(sbKey());next(227);}
                case 227->{check(mc.screen instanceof GuardianInventoryScreen,"shared B key opens once without closing or duplicating containers");rebind(GuardianMenuKeys.PREVIOUS,GLFW.GLFW_KEY_LEFT);rebind(GuardianMenuKeys.NEXT,GLFW.GLFW_KEY_RIGHT);rebind(GuardianMenuKeys.BACK,GLFW.GLFW_KEY_BACKSPACE);rebind(GuardianMenuKeys.QUICK_MOVE,GLFW.GLFW_KEY_R);rebind(com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT,GLFW.GLFW_KEY_Y);rebind(com.atlanticpho.destiny2mod.client.input.ArmorInput.KEY,GLFW.GLFW_KEY_U);mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0);next(228);}
                case 228->{check(mc.screen instanceof GuardianRecordsScreen,"rebound next page works");mc.screen.keyPressed(GLFW.GLFW_KEY_LEFT,0,0);check(mc.screen instanceof GuardianInventoryScreen,"rebound previous page works");check(GuardianMenuKeys.label(GuardianMenuKeys.QUICK_MOVE).equals(GuardianMenuKeys.QUICK_MOVE.getTranslatedKeyMessage().getString()),"hint uses live binding");server(mc,p->{p.getInventory().setItem(20,new ItemStack(Items.APPLE,7));p.inventoryMenu.broadcastChanges();});next(229);}
                case 229->{shot(mc,"rebound-key-hints");var screen=(GuardianInventoryScreen)mc.screen;var slot=screen.getMenu().getSlot(20);GuardianMenuKeys.QUICK_MOVE.setDown(true);screen.mouseClicked(screen.getGuiLeft()+slot.x+8,screen.getGuiTop()+slot.y+8,0);screen.mouseReleased(screen.getGuiLeft()+slot.x+8,screen.getGuiTop()+slot.y+8,0);GuardianMenuKeys.QUICK_MOVE.setDown(false);next(230);}
                case 230->{server(mc,p->{check(p.getInventory().getItem(20).isEmpty(),"rebound quick-move changes server slot");check(p.getInventory().countItem(Items.APPLE)==7,"rebound quick-move preserves exact count");});mc.screen.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);check(mc.screen==null,"rebound back key works");GuardianBackpacks.openFromShortcut();mc.screen.keyPressed(GLFW.GLFW_KEY_Y,0,0);check(mc.screen==null,"rebound inventory close works");GuardianBackpacks.openFromShortcut();next(231);}
                case 231->{
                    oldKeys.putIfAbsent(GuardianMenuKeys.NEXT,GuardianMenuKeys.NEXT.getKey());GuardianMenuKeys.NEXT.setKey(InputConstants.Type.MOUSE.getOrCreate(4));KeyMapping.resetMapping();
                    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre(mc.screen,0,0,4));check(mc.screen instanceof GuardianRecordsScreen,"mouse-bound next page works");mc.screen.keyPressed(GLFW.GLFW_KEY_LEFT,0,0);check(mc.screen instanceof GuardianInventoryScreen,"return after mouse page");
                    mc.screen.onClose();tbKey().setKey(InputConstants.Type.MOUSE.getOrCreate(3));KeyMapping.resetMapping();net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre(3,GLFW.GLFW_PRESS,0));check(mc.screen instanceof GuardianInventoryScreen,"mouse-bound native backpack shortcut works");
finish(mc);}


            }
        }catch(Throwable e){failure=e;}
    }
}
