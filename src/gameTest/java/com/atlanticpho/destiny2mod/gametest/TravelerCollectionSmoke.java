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

/** Native Traveler filters and real pickup, magnet and refill behavior in an isolated world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class TravelerCollectionSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] UPGRADES={"pickup_upgrade","magnet_upgrade","refill_upgrade"};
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
    private static ItemEntity apple,carrot,blocked;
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
        call(w,"setStarterUpgrade",item("travelersbackpack:"+UPGRADES[index]));back.setStackInSlot(0,bag);
        p.getInventory().setItem(10,new ItemStack(Items.APPLE,8));p.getInventory().setItem(11,new ItemStack(Items.CARROT,4));p.getInventory().setItem(12,new ItemStack(Items.QUARTZ,8));p.inventoryMenu.broadcastChanges();
    }
    private static String kind(){return index==2?"refill":"traveler_collection";}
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
    private static ItemEntity drop(ServerPlayer p,Item item,int count){var e=new ItemEntity(p.serverLevel(),183.5,201,180.5,new ItemStack(item,count));e.setDeltaMovement(Vec3.ZERO);e.setNoGravity(true);e.setNoPickUpDelay();p.serverLevel().addFreshEntity(e);return e;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.travelerCollectionSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>7500)failure=new IllegalStateException("timeout "+index+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[TravelerCollectionSmoke] FAIL index {} phase {}",index,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.framerateLimit().set(60);server(mc,TravelerCollectionSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index==0?2:3);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");select();if(index==2){sample(10);next(40);break;}if(!ensureMode(0,0))break;sample(10);next(3);}
                case 3->{server(mc,p->{check(matches(p,new ItemStack(Items.APPLE))&&!matches(p,new ItemStack(Items.CARROT)),"allow filter");check(p.getInventory().getItem(10).getCount()==8,"sample not consumed");});press("过滤：");next(4);}
                case 4->{server(mc,p->check(!matches(p,new ItemStack(Items.APPLE))&&matches(p,new ItemStack(Items.CARROT)),"block filter"));if(index==0){press("过滤：");next(5);}else next(6);}
                case 5->{check(slots().isEmpty(),"storage mode hides samples");server(mc,p->{storage(p).setStackInSlot(0,new ItemStack(Items.APPLE));check(matches(p,new ItemStack(Items.APPLE))&&!matches(p,new ItemStack(Items.CARROT)),"storage filter");storage(p).setStackInSlot(0,new ItemStack(Items.CARROT));check(!matches(p,new ItemStack(Items.APPLE))&&matches(p,new ItemStack(Items.CARROT)),"dynamic storage contents");clearStorage(p);});shot("storage");next(6);}
                case 6->{if(!ensureMode(0,0))break;press("匹配：");next(7);}
                case 7->{check(mode(1)==1,"MOD mode");server(mc,p->check(matches(p,new ItemStack(Items.CARROT))&&!matches(p,item("travelersbackpack:refill_upgrade")),"creator MOD matching"));press("匹配：");next(8);}
                case 8->{check(mode(1)==2&&mode(0)==0&&slots().size()==1,"native tag slot and allow mode");sample(12);next(9);}
                case 9->{for(int n=0;n<30&&!button("候选：").getMessage().getString().contains("c:gems/quartz");n++){press("候选：");select();}check(button("候选：").getMessage().getString().contains("c:gems/quartz"),"select quartz tag");press("添加");next(10);}
                case 10->{server(mc,p->check(matches(p,new ItemStack(Items.QUARTZ))&&!matches(p,new ItemStack(Items.APPLE)),"tag actually filters"));if(index==0){press("过滤：");next(101);}else{shot("tags");mc.screen.onClose();next(11);}}
                case 101->{check(mode(0)==1&&mode(1)==2,"tag block mode");press("过滤：");next(102);}
                case 102->{check(mode(0)==0&&mode(1)==2,"tags exclude storage mode");shot("tags");mc.screen.onClose();next(11);}
                case 11->{open();next(12);}
                case 12->{select();check(mode(1)==2&&slots().getFirst().getItem().is(Items.QUARTZ),"tag mode and sample persisted");check(button("已选：").getMessage().getString().contains("c:gems/quartz"),"tag persisted");press("移除");next(13);}
                case 13->{server(mc,p->check(!matches(p,new ItemStack(Items.QUARTZ)),"removed tag stops matching"));press("匹配：");next(14);}
                case 14->{check(mode(1)==0&&slots().size()>1,"restore item sample slots");sample(10);press("匹配组件：");next(15);}
                case 15->{server(mc,p->{var named=new ItemStack(Items.APPLE);named.set(DataComponents.CUSTOM_NAME,Component.literal("different"));check(matches(p,new ItemStack(Items.APPLE))&&!matches(p,named),"component matching");});shot("filters");press("匹配组件：");press("功能：");next(16);}
                case 16->{server(mc,p->{check(!(Boolean)call(upgrade(p.containerMenu),"isEnabled",upgrade(p.containerMenu)),"disable packet");apple=drop(p,Items.APPLE,3);carrot=drop(p,Items.CARROT,4);if(index==0){apple.playerTouch(p);check(count(storage(p),Items.APPLE)==0&&p.getInventory().countItem(Items.APPLE)==11,"disabled pickup falls through to normal inventory");apple=drop(p,Items.APPLE,3);}});next(17);}
                case 17->{if(tick-start<80)break;server(mc,p->check(apple.isAlive()&&carrot.isAlive(),"disabled magnet leaves world drops"));press("功能：");next(18);}
                case 18->{server(mc,p->{if(index==0){apple.playerTouch(p);carrot.playerTouch(p);check(count(storage(p),Items.APPLE)==3&&count(storage(p),Items.CARROT)==0&&p.getInventory().countItem(Items.CARROT)==8,"real pickup event routes only matching item to bag");}else{blocked=drop(p,Items.APPLE,2);blocked.getPersistentData().putBoolean("PreventRemoteMovement",true);}});next(19);}
                case 19->{if(tick-start<100)break;server(mc,p->{if(index==1){check(!apple.isAlive()&&p.getInventory().countItem(Items.APPLE)==11,"native magnet moves item to player for normal pickup");check(carrot.isAlive()&&carrot.getItem().getCount()==4,"magnet respects filter");check(blocked.isAlive()&&blocked.position().distanceTo(p.position())>2,"remote movement opt-out respected");}for(var e:p.serverLevel().getEntities(p,p.getBoundingBox().inflate(10)))if(e instanceof ItemEntity)e.discard();});next(50);}
                case 40->{server(mc,p->{check(p.getInventory().getItem(10).getCount()==8,"refill sample not consumed");storage(p).setStackInSlot(0,new ItemStack(Items.APPLE,60));storage(p).setStackInSlot(1,new ItemStack(Items.CARROT,12));});next(41);}
                case 41->{if(tick-start<120)break;server(mc,p->{check(p.getInventory().countItem(Items.APPLE)==64&&count(storage(p),Items.APPLE)==4,"refill exact stack deficit");check(p.getInventory().countItem(Items.CARROT)==4&&count(storage(p),Items.CARROT)==12,"refill ignores unsampled items");});shot("refill");press("功能：");next(42);}
                case 42->{server(mc,p->{p.getInventory().setItem(10,new ItemStack(Items.APPLE,20));storage(p).setStackInSlot(0,new ItemStack(Items.APPLE,60));p.containerMenu.broadcastChanges();});next(43);}
                case 43->{if(tick-start<120)break;server(mc,p->check(p.getInventory().countItem(Items.APPLE)==20&&count(storage(p),Items.APPLE)==60,"disabled refill remains unchanged"));mc.screen.onClose();next(44);}
                case 44->{open();next(45);}
                case 45->{select();check(button("功能：").getMessage().getString().endsWith("关")&&slots().getFirst().getItem().is(Items.APPLE),"refill disabled state and sample persisted");server(mc,p->{for(int n=0;n<36;n++)p.getInventory().setItem(n,new ItemStack(Items.OBSIDIAN,64));p.containerMenu.broadcastChanges();});press("功能：");next(46);}
                case 46->{if(tick-start<120)break;server(mc,p->{check(p.getInventory().countItem(Items.APPLE)==0&&count(storage(p),Items.APPLE)==60,"full inventory does not lose refill stock");p.getInventory().setItem(10,ItemStack.EMPTY);p.containerMenu.broadcastChanges();});next(47);}
                case 47->{if(tick-start<120)break;server(mc,p->check(p.getInventory().countItem(Items.APPLE)==60&&count(storage(p),Items.APPLE)==0,"free slot receives only available supply"));next(50);}
                case 50->{Destiny2Mod.LOGGER.info("[TravelerCollectionSmoke] verified {}",UPGRADES[index]);mc.screen.onClose();if(++index==UPGRADES.length){Destiny2Mod.LOGGER.info("[TravelerCollectionSmoke] PASS native pickup/magnet allow-block-content MOD/components/tags, samples and reopen; enabled/disabled actual pickup and world magnet with remote-movement exclusion; real worn refill tick with exact deficits, exclusions, capacity and persistence; GUI 2/3");mc.stop();}else{server(mc,TravelerCollectionSmoke::setup);next(0);}}
            }
        }catch(Throwable e){failure=e;}
    }
}
