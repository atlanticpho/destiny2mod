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
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;

/** Native compaction controls, menu transactions, real output and conservation checks. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackCompactingSmoke {
    private static int tick,start,phase,index;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static final String[] UPGRADES={"compacting_upgrade","advanced_compacting_upgrade"};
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
    private static void setup(ServerPlayer p)throws Exception{
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").ifPresent(h->h.getStacks().setStackInSlot(0,ItemStack.EMPTY));
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getFoodData().setFoodLevel(20);
        for(var pos:BlockPos.betweenClosed(ORIGIN.offset(-6,-1,-6),ORIGIN.offset(6,3,6)))p.serverLevel().setBlockAndUpdate(pos,pos.getY()==200?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
        p.teleportTo(180.5,201,180.5);p.setDeltaMovement(Vec3.ZERO);
        for(var e:p.serverLevel().getEntities(p,p.getBoundingBox().inflate(10)))if(e instanceof ItemEntity||e instanceof ExperienceOrb)e.discard();
        var bag=item("sophisticatedbackpacks:diamond_backpack");var w=wrapper(bag);call(w,"setContentsUuid",UUID.randomUUID());
        var upgrades=(IItemHandlerModifiable)call(w,"getUpgradeHandler");upgrades.setStackInSlot(0,item("sophisticatedbackpacks:"+UPGRADES[index]));
        upgrades.setStackInSlot(1,item("sophisticatedbackpacks:crafting_upgrade"));
        p.getInventory().setItem(9,bag);p.getInventory().setItem(10,new ItemStack(Items.QUARTZ,8));p.getInventory().setItem(11,new ItemStack(Items.IRON_INGOT,18));p.inventoryMenu.broadcastChanges();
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
    private static void shot(String name){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"compacting-"+UPGRADES[index]+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static int count(IItemHandlerModifiable inv,Item item){int n=0;for(int i=0;i<inv.getSlots();i++)if(inv.getStackInSlot(i).is(item))n+=inv.getStackInSlot(i).getCount();return n;}
    private static void clearStorage(ServerPlayer p)throws Exception{var inv=storage(p);for(int i=0;i<inv.getSlots();i++)inv.setStackInSlot(i,ItemStack.EMPTY);}
    private static ItemStack insert(ServerPlayer p,Item item,int count,boolean simulate)throws Exception{return (ItemStack)call(call(wrapper(p.getInventory().getItem(9)),"getInventoryForInputOutput"),"insertItem",new ItemStack(item,count),simulate);}
    private static void quick(int n){var mc=Minecraft.getInstance();mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,playerSlot(n).index,0,ClickType.QUICK_MOVE,mc.player);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackCompactingSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>5000)failure=new IllegalStateException("timeout "+index+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[CompactingSmoke] FAIL index {} phase {}",index,phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.framerateLimit().set(60);server(mc,BackpackCompactingSmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index==0?2:3);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");select("compacting");check(!(Boolean)call(nativeUpgrade(mc.player.containerMenu),"shouldWorkInGUI")&&!(Boolean)call(nativeUpgrade(mc.player.containerMenu),"shouldCompactNonUncraftable"),"opening preserves native defaults");server(mc,p->{check(insert(p,Items.QUARTZ,8,true).isEmpty()&&count(storage(p),Items.QUARTZ)==0,"simulation unchanged");check(insert(p,Items.QUARTZ,8,false).isEmpty(),"insert quartz");check(count(storage(p),Items.QUARTZ)==8&&count(storage(p),Items.QUARTZ_BLOCK)==0,"irreversible excluded by default");clearStorage(p);check(insert(p,Items.IRON_INGOT,18,false).isEmpty(),"insert iron");check(count(storage(p),Items.IRON_BLOCK)==(index==0?0:2)&&count(storage(p),Items.IRON_INGOT)==(index==0?18:0),"native basic 2x2 versus advanced 3x3 range");clearStorage(p);});press("压缩：");next(3);}
                case 3->{server(mc,p->{check((Boolean)call(nativeUpgrade(p.containerMenu),"shouldCompactNonUncraftable"),"mode packet");});shot("controls");quick(10);next(4);}
                case 4->{server(mc,p->check(count(storage(p),Items.QUARTZ)==8&&count(storage(p),Items.QUARTZ_BLOCK)==0,"GUI mode off leaves manually moved quartz"));press("界面内生效");next(5);}
                case 5->{server(mc,p->{check((Boolean)call(nativeUpgrade(p.containerMenu),"shouldWorkInGUI"),"GUI setting packet");clearStorage(p);p.getInventory().setItem(10,new ItemStack(Items.QUARTZ,8));p.containerMenu.broadcastChanges();});next(6);}
                case 6->{quick(10);next(7);}
                case 7->{server(mc,p->{check(count(storage(p),Items.QUARTZ_BLOCK)==2&&count(storage(p),Items.QUARTZ)==0&&p.getInventory().getItem(10).isEmpty(),"GUI compacts exact 8 quartz to 2 blocks");clearStorage(p);p.getInventory().setItem(10,new ItemStack(Items.QUARTZ,8));p.containerMenu.broadcastChanges();});select(kind());if(!(Boolean)call(filter(mc.player.containerMenu),"isAllowList"))press("过滤：");next(8);}
                case 8->{sample(10);next(9);}
                case 9->{server(mc,p->{check(p.getInventory().getItem(10).getCount()==8,"sample not consumed");check(matches(logic(p),Items.QUARTZ)&&!matches(logic(p),Items.IRON_INGOT),"allow filter");insert(p,Items.QUARTZ,8,false);insert(p,Items.IRON_INGOT,18,false);check(count(storage(p),Items.QUARTZ_BLOCK)==2&&count(storage(p),Items.IRON_INGOT)==18&&count(storage(p),Items.IRON_BLOCK)==0,"real compaction honors allow list");clearStorage(p);});press("过滤：");next(10);}
                case 10->{server(mc,p->{check(!matches(logic(p),Items.QUARTZ)&&matches(logic(p),Items.IRON_INGOT),"block filter");insert(p,Items.QUARTZ,8,false);check(count(storage(p),Items.QUARTZ)==8&&count(storage(p),Items.QUARTZ_BLOCK)==0,"blocked ingredient retained");clearStorage(p);});press("过滤：");if(index==1){press("匹配耐久");press("匹配组件");}else check(mc.screen.children().stream().noneMatch(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith("匹配：")),"basic does not expose advanced rules");next(11);}
                case 11->{shot("filters");mc.screen.onClose();next(12);}
                case 12->{open();next(13);}
                case 13->{select(kind());check((Boolean)call(nativeUpgrade(mc.player.containerMenu),"shouldWorkInGUI")&&(Boolean)call(nativeUpgrade(mc.player.containerMenu),"shouldCompactNonUncraftable")&&(Boolean)call(filter(mc.player.containerMenu),"isAllowList"),"modes persisted after reopen");check(slots().getFirst().getItem().is(Items.QUARTZ),"sample persisted");if(index==1){check((Boolean)call(filter(mc.player.containerMenu),"shouldMatchDurability")&&(Boolean)call(filter(mc.player.containerMenu),"shouldMatchNbt"),"advanced flags persisted");press("匹配：");press("匹配：");next(14);}else next(17);}
                case 14->{check(call(filter(mc.player.containerMenu),"getPrimaryMatch").toString().equals("TAGS")&&slots().size()==1,"native tags sample panel");sample(10);next(15);}
                case 15->{press("添加");press("标签：");next(16);}
                case 16->{server(mc,p->check(!((Set<?>)call(filter(p.containerMenu),"getTagNames")).isEmpty(),"tag selection sent to server"));shot("tags");press("匹配：");next(160);}
                case 160->{press("匹配耐久");press("匹配组件");next(17);}
                case 17->{select("compacting");press("功能：");next(18);}
                case 18->{server(mc,p->{check(!(Boolean)call(p.containerMenu,"getUpgradeEnabled",0),"upgrade disabled packet");insert(p,Items.QUARTZ,8,false);check(count(storage(p),Items.QUARTZ)==8&&count(storage(p),Items.QUARTZ_BLOCK)==0,"disabled upgrade leaves input untouched");clearStorage(p);});press("功能：");next(19);}
                case 19->{server(mc,p->{var inv=storage(p);for(int i=0;i<inv.getSlots();i++)inv.setStackInSlot(i,new ItemStack(Items.OBSIDIAN,64));inv.setStackInSlot(0,new ItemStack(Items.QUARTZ,8));check(insert(p,Items.QUARTZ,4,false).isEmpty(),"merge into full inventory");check(count(inv,Items.QUARTZ)==12&&count(inv,Items.QUARTZ_BLOCK)==0,"no room retains ingredients");inv.setStackInSlot(1,ItemStack.EMPTY);insert(p,Items.QUARTZ,4,false);check(count(inv,Items.QUARTZ_BLOCK)==4&&count(inv,Items.QUARTZ)==0,"compaction resumes with space; exact total conserved");clearStorage(p);});next(20);}
                case 20->{Destiny2Mod.LOGGER.info("[CompactingSmoke] verified {}",UPGRADES[index]);mc.screen.onClose();if(++index==UPGRADES.length){Destiny2Mod.LOGGER.info("[CompactingSmoke] PASS basic/advanced native recipe range; reversible policy; GUI off/on; exact outputs; allow/block samples; advanced flags/tags; reopen persistence; enable switch; simulated transfer and full-storage conservation; GUI 2/3");mc.stop();}else{server(mc,BackpackCompactingSmoke::setup);next(0);}}
            }
        }catch(Throwable e){failure=e;}
    }
}
