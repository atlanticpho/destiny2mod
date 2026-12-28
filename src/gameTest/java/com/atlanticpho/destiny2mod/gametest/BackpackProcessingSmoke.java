package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;

/** Exercises original optional-mod slots, packets, recipe timers and exact material counts. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackProcessingSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] UPGRADES={"smelting_upgrade","smoking_upgrade","blasting_upgrade","furnace_upgrade","smoker_upgrade","blast_furnace_upgrade"};
    private static final Item[] INPUT={Items.COBBLESTONE,Items.BEEF,Items.RAW_IRON};
    private static final Item[] OUTPUT={Items.STONE,Items.COOKED_BEEF,Items.IRON_INGOT};
    private static boolean sb(){return index<3;}
    private static void check(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    private static Object call(Object o,String name,Object... args)throws Exception{
        var methods=new ArrayList<>(Arrays.asList(o.getClass().getMethods()));methods.addAll(Arrays.asList(o.getClass().getDeclaredMethods()));
        for(var m:methods)if(m.getName().equals(name)&&m.getParameterCount()==args.length){
            boolean matches=true;for(int i=0;i<args.length;i++){var t=m.getParameterTypes()[i];if(t==int.class)t=Integer.class;if(t==boolean.class)t=Boolean.class;if(t==long.class)t=Long.class;if(!t.isInstance(args[i]))matches=false;}
            if(matches){m.setAccessible(true);return m.invoke(o,args);}
        }throw new NoSuchMethodException(name);
    }
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static ItemStack item(String id){var s=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));check(!s.isEmpty(),id);return s;}
    private interface Work {void run(ServerPlayer p)throws Exception;}
    private static void server(Minecraft mc,Work work){ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int value){phase=value;start=tick;}
    private static void setup(ServerPlayer p)throws Exception{
        Object cfg=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);
        Object settings=cfg.getClass().getField("backpackSettings").get(cfg);
        ((net.neoforged.neoforge.common.ModConfigSpec.BooleanValue)settings.getClass().getField("allowOpeningFromSlot").get(settings)).set(true);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").ifPresent(h->h.getStacks().setStackInSlot(0,ItemStack.EMPTY));
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
        String mod=sb()?"sophisticatedbackpacks:":"travelersbackpack:";
        var bag=item(mod+(sb()?"diamond_backpack":"standard"));
        if(sb()){
            var wrapper=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);
            call(wrapper,"setContentsUuid",UUID.randomUUID());var upgrades=(IItemHandlerModifiable)call(wrapper,"getUpgradeHandler");
            upgrades.setStackInSlot(0,item(mod+"crafting_upgrade"));upgrades.setStackInSlot(1,item(mod+UPGRADES[index]));
        }else{
            var wrapper=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(bag,1,p,p.level());
            call(wrapper,"setStarterUpgrade",item(mod+"crafting_upgrade"));call(wrapper,"setStarterUpgrade",item(mod+UPGRADES[index]));
        }
        if(sb())p.getInventory().setItem(9,bag);else top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,bag);
        p.getInventory().setItem(10,new ItemStack(INPUT[index%3]));p.getInventory().setItem(11,new ItemStack(Items.COAL));p.getInventory().setItem(12,new ItemStack(Items.OAK_PLANKS,8));p.inventoryMenu.broadcastChanges();
    }
    private static Object panel(String kind)throws Exception{
        var functions=field(Minecraft.getInstance().screen,"functions");
        for(var p:(List<?>)field(functions,"panels"))if(call(p,"kind").equals(kind))return p;
        throw new IllegalStateException("Missing panel "+kind);
    }
    @SuppressWarnings("unchecked") private static List<Slot> slots(String kind)throws Exception{return (List<Slot>)call(panel(kind),"slots");}
    private static Object nativeUpgrade(AbstractContainerMenu menu,String kind)throws Exception{
        Collection<?> values;
        if(sb())values=((Map<?,?>)call(menu,"getUpgradeContainers")).values();
        else values=((Map<?,?>)menu.getClass().getField("mappedSlots").get(menu)).keySet().stream().map(k->((Optional<?>)k).orElse(null)).filter(Objects::nonNull).toList();
        return values.stream().filter(o->o.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(kind)).findFirst().orElseThrow();
    }
    private static void select(String kind){((GuardianBackpackScreen)Minecraft.getInstance().screen).scrollToUpgrade(kind);}
    private static void press(String prefix){var s=Minecraft.getInstance().screen;var b=(Button)s.children().stream().filter(c->c instanceof Button v&&v.visible&&v.getMessage().getString().startsWith(prefix)).findFirst().orElseThrow();b.onPress();}
    private static Slot playerSlot(int n){var mc=Minecraft.getInstance();return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();}
    private static void hit(Slot slot,int button){var screen=(GuardianBackpackScreen)Minecraft.getInstance().screen;check(screen.isSlotVisible(slot),"hidden slot "+slot.index);screen.mouseClicked(slot.x+8,slot.y+8,button);screen.mouseReleased(slot.x+8,slot.y+8,button);}
    private static void quick(Slot slot){var mc=Minecraft.getInstance();mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,ClickType.QUICK_MOVE,mc.player);}
    private static void shot(Minecraft mc,String suffix){mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"processing-"+UPGRADES[index]+"-"+suffix+".png",mc.getMainRenderTarget(),m->{});}
    private static int storedCount(Minecraft mc,Item item)throws Exception{
        var layout=field(mc.screen,"layout");@SuppressWarnings("unchecked") var slots=(List<Slot>)field(layout,"storage");return slots.stream().filter(s->s.getItem().is(item)).mapToInt(s->s.getItem().getCount()).sum();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackProcessingSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>4000)failure=new IllegalStateException("timeout "+index+" phase "+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[ProcessingSmoke] FAIL",failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.setScreen(null);server(mc,BackpackProcessingSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index%3==2?3:2);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{var entries=GuardianBackpacks.entries(mc.player);check(entries.size()==1,"one fixture backpack");GuardianBackpacks.open(entries.getFirst(),session);next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");select("crafting");var p=panel("crafting");var v=call(p,"value");boolean dest=sb()?(Boolean)call(v,"shouldShiftClickIntoStorage"):(Boolean)call(v,"shiftClickToBackpack",call(v,"getDataHolderStack"));if(!dest)press("快速产物");if(sb()&&!(Boolean)call(v,"shouldRefillCraftingGrid"))press("自动补料");next(3);}
                case 3->{server(mc,p->{var v=nativeUpgrade(p.containerMenu,"crafting");check(sb()?(Boolean)call(v,"shouldShiftClickIntoStorage"):(Boolean)call(v,"shiftClickToBackpack",call(v,"getDataHolderStack")),"native destination packet");if(sb())check((Boolean)call(v,"shouldRefillCraftingGrid"),"native refill packet");});shot(mc,"craft-settings");hit(playerSlot(12),0);for(int i:new int[]{0,1,3,4})hit(slots("crafting").get(i),1);hit(playerSlot(12),0);next(30);}
                case 30->{var craft=slots("crafting");check(craft.get(9).getItem().is(Items.CRAFTING_TABLE),"native recipe preview");if(sb()){hit(craft.get(9),0);hit(playerSlot(13),0);}else quick(craft.get(9));next(31);}
                case 31->{var craft=slots("crafting");if(sb()){check(craft.subList(0,9).stream().filter(Slot::hasItem).count()==4&&mc.player.getInventory().getItem(12).isEmpty(),"refill keeps ingredients from inventory");press("自动补料");next(32);}else{check(storedCount(mc,Items.CRAFTING_TABLE)==1,"TB quick result stored in backpack");select("cooking");next(4);}}
                case 32->{quick(slots("crafting").get(9));next(33);}
                case 33->{check(storedCount(mc,Items.CRAFTING_TABLE)==1&&mc.player.getInventory().getItem(13).is(Items.CRAFTING_TABLE),"SB normal result plus storage quick result");check(slots("crafting").subList(0,9).stream().noneMatch(Slot::hasItem),"refill off consumes final four ingredients");select("cooking");next(4);}
                case 4->{var cook=slots("cooking");check(cook.size()==3,"three processing slots");hit(playerSlot(10),0);hit(cook.get(0),0);hit(playerSlot(11),0);hit(cook.get(1),0);next(5);}
                case 5->{var f=field(mc.screen,"functions");var progress=call(f,"cooking",panel("cooking"),mc.level.getGameTime());float amount=(Float)call(progress,"progress"),fuel=(Float)call(progress,"fuel");check(amount>0&&amount<1&&fuel>0,"live native progress: "+amount+" fuel "+fuel);shot(mc,"running");next(6);}
                case 6->{var result=slots("cooking").get(2);if(!result.hasItem()){check(tick-start<500,"processing timeout");break;}check(result.getItem().is(OUTPUT[index%3])&&result.getItem().getCount()==1,"exact cooked output");shot(mc,"complete");hit(result,0);hit(playerSlot(14),0);next(7);}
                case 7->{check(mc.player.getInventory().getItem(14).is(OUTPUT[index%3])&&mc.player.getInventory().getItem(14).getCount()==1,"output pickup");check(!slots("cooking").get(0).hasItem()&&!slots("cooking").get(1).hasItem()&&!slots("cooking").get(2).hasItem(),"input/fuel consumed and output emptied");Destiny2Mod.LOGGER.info("[ProcessingSmoke] verified {}",UPGRADES[index]);mc.screen.onClose();if(++index==6){Destiny2Mod.LOGGER.info("[ProcessingSmoke] PASS six native processing upgrades, real progress, exact ingredients/fuel/output; craft destination and refill on/off, GUI 2/3");mc.stop();}else{server(mc,BackpackProcessingSmoke::setup);next(0);}}
            }
        }catch(Throwable e){failure=e;}
    }
}
