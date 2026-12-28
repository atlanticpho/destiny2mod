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

/** Native filter packets, real pickup events and magnet world ticks in an isolated test world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackCollectionSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] UPGRADES={"pickup_upgrade","advanced_pickup_upgrade","magnet_upgrade","advanced_magnet_upgrade"};
    private static final BlockPos ORIGIN=new BlockPos(180,201,180);
    private static ItemEntity apple,carrot;
    private static ExperienceOrb orb;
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
        upgrades.setStackInSlot(1,item("sophisticatedbackpacks:crafting_upgrade"));if(index>=2)upgrades.setStackInSlot(2,item("sophisticatedbackpacks:tank_upgrade"));
        p.getInventory().setItem(9,bag);p.getInventory().setItem(10,new ItemStack(Items.APPLE,2));p.getInventory().setItem(11,new ItemStack(Items.CARROT,2));p.inventoryMenu.broadcastChanges();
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
    private static void filterType(String type)throws Exception{for(int n=0;n<3&&!call(filter(Minecraft.getInstance().player.containerMenu),"getFilterType").toString().equals(type);n++)press("过滤：");check(call(filter(Minecraft.getInstance().player.containerMenu),"getFilterType").toString().equals(type),"select type "+type);}
    private static Slot playerSlot(int n){var mc=Minecraft.getInstance();return ((GuardianBackpackScreen)mc.screen).displayedSlots().stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==n).findFirst().orElseThrow();}
    private static void click(Slot slot){var mc=Minecraft.getInstance();check(((GuardianBackpackScreen)mc.screen).isSlotVisible(slot),"visible slot "+slot.index);mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot.index,0,ClickType.PICKUP,mc.player);}
    private static void sample(int n)throws Exception{click(playerSlot(n));click(slots().getFirst());click(playerSlot(n));}
    private static void shot(String name){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"collection-"+UPGRADES[index]+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static int count(IItemHandlerModifiable inv,Item item){int n=0;for(int i=0;i<inv.getSlots();i++)if(inv.getStackInSlot(i).is(item))n+=inv.getStackInSlot(i).getCount();return n;}
    private static ItemEntity drop(ServerPlayer p,Item item,int count){var e=new ItemEntity(p.serverLevel(),183.5,201,180.5,new ItemStack(item,count));e.setDeltaMovement(Vec3.ZERO);e.setNoGravity(true);e.setNoPickUpDelay();p.serverLevel().addFreshEntity(e);return e;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackCollectionSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>6500)failure=new IllegalStateException("timeout "+index+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[CollectionSmoke] FAIL index {} phase {}",index,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.framerateLimit().set(60);server(mc,BackpackCollectionSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index%2==0?2:3);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");select(kind());filterType("ALLOW");sample(10);next(3);}
                case 3->{server(mc,p->{check(matches(logic(p),Items.APPLE)&&!matches(logic(p),Items.CARROT),"allow filter");check(p.getInventory().getItem(10).getCount()==2,"sample not consumed");});if(index%2==0)check(mc.screen.children().stream().noneMatch(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith("匹配：")),"basic has no advanced controls");filterType("BLOCK");next(4);}
                case 4->{server(mc,p->{check(!matches(logic(p),Items.APPLE)&&matches(logic(p),Items.CARROT),"block filter");storage(p).setStackInSlot(0,new ItemStack(Items.CARROT));});filterType("STORAGE");next(5);}
                case 5->{check(slots().isEmpty(),"storage mode hides samples");server(mc,p->{check(!matches(logic(p),Items.APPLE)&&matches(logic(p),Items.CARROT),"storage matches current content");storage(p).setStackInSlot(0,new ItemStack(Items.APPLE));check(matches(logic(p),Items.APPLE)&&!matches(logic(p),Items.CARROT),"storage matches changed content");storage(p).setStackInSlot(0,ItemStack.EMPTY);});shot("storage");mc.screen.onClose();next(6);}
                case 6->{open();next(7);}
                case 7->{select(kind());check(call(filter(mc.player.containerMenu),"getFilterType").toString().equals("STORAGE")&&slots().isEmpty(),"storage persists after reopen");if(index%2==1){press("匹配：");press("匹配：");next(8);}else{filterType("ALLOW");next(11);}}
                case 8->{check(call(filter(mc.player.containerMenu),"getPrimaryMatch").toString().equals("TAGS")&&call(filter(mc.player.containerMenu),"getFilterType").toString().equals("ALLOW"),"entering tags exits storage");press("过滤：");press("过滤：");next(9);}
                case 9->{server(mc,p->check(call(filter(p.containerMenu),"getPrimaryMatch").toString().equals("TAGS")&&call(filter(p.containerMenu),"getFilterType").toString().equals("ALLOW"),"tags cycle skips storage on server"));shot("tags");press("匹配：");next(90);}
                case 90->{press("匹配耐久");press("匹配组件");next(10);}
                case 10->{server(mc,p->check((Boolean)call(filter(p.containerMenu),"shouldMatchDurability")&&(Boolean)call(filter(p.containerMenu),"shouldMatchNbt"),"advanced flags packets"));press("匹配耐久");press("匹配组件");next(11);}
                case 11->{select(kind());check(!slots().isEmpty()&&slots().getFirst().isActive(),"leaving storage enables sample");sample(11);next(12);}
                case 12->{server(mc,p->check(!matches(logic(p),Items.APPLE)&&matches(logic(p),Items.CARROT),"sample editable after storage reopen"));sample(10);next(13);}
                case 13->{shot("filters");if(index<2){server(mc,p->{var yes=drop(p,Items.APPLE,3);yes.playerTouch(p);check(count(storage(p),Items.APPLE)==3,"real pickup event deposits allowed item in bag");var no=drop(p,Items.CARROT,4);no.playerTouch(p);check(count(storage(p),Items.CARROT)==0&&p.getInventory().countItem(Items.CARROT)==6,"rejected pickup stays in normal inventory");});next(30);}else{select("magnet");press("收集物品");press("收集经验");next(20);}}
                case 20->{server(mc,p->{check(!(Boolean)call(nativeUpgrade(p.containerMenu),"shouldPickupItems")&&!(Boolean)call(nativeUpgrade(p.containerMenu),"shouldPickupXp"),"magnet switches packets");apple=drop(p,Items.APPLE,3);carrot=drop(p,Items.CARROT,4);p.takeXpDelay=1000;orb=new ExperienceOrb(p.serverLevel(),183.5,201,180.5,7);orb.setNoGravity(true);orb.setDeltaMovement(Vec3.ZERO);p.serverLevel().addFreshEntity(orb);});next(21);}
                case 21->{if(tick-start<80)break;server(mc,p->{check(apple.isAlive()&&carrot.isAlive()&&count(storage(p),Items.APPLE)==0,"disabled item magnet leaves drops");check(orb.isAlive()&&tank(p).getFluidInTank(0).isEmpty(),"disabled XP magnet leaves orb and tank unchanged");});press("收集物品");next(22);}
                case 22->{if(tick-start<80)break;server(mc,p->{check(count(storage(p),Items.APPLE)==3&&(!apple.isAlive()||apple.getItem().isEmpty()),"real world magnet collects allowed items");check(carrot.isAlive()&&carrot.getItem().getCount()==4&&count(storage(p),Items.CARROT)==0,"magnet respects item filter");check(orb.isAlive()&&tank(p).getFluidInTank(0).isEmpty(),"XP independently disabled");});press("收集经验");next(23);}
                case 23->{if(tick-start<80)break;server(mc,p->{int expected=(Integer)Class.forName("net.p3pp3rf1y.sophisticatedcore.util.XpHelper").getMethod("experienceToLiquid",float.class).invoke(null,7f);check(!orb.isAlive()&&tank(p).getFluidInTank(0).getAmount()==expected,"real XP orb stored as exact native liquid XP");p.takeXpDelay=0;carrot.discard();});shot("magnet");next(30);}
                case 30->{Destiny2Mod.LOGGER.info("[CollectionSmoke] verified {}",UPGRADES[index]);mc.screen.onClose();if(++index==UPGRADES.length){Destiny2Mod.LOGGER.info("[CollectionSmoke] PASS basic/advanced pickup and magnet; native allow/block/storage; dynamic contents; non-consuming sample edit after reopen; advanced settings and TAGS/STORAGE exclusion; real pickup routing, item magnet and exact XP tank transfer; GUI 2/3");mc.stop();}else{server(mc,BackpackCollectionSmoke::setup);next(0);}}
            }
        }catch(Throwable e){failure=e;}
    }
}
