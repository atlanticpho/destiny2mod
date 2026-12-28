package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.*;
import java.util.function.Supplier;

/** One registry-wide pass after all mappings are implemented; real optional jars and native packets. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class BackpackAllUpgradesSmoke {
    private static final List<String> IDS=new ArrayList<>();
    private static final List<String> FAILURES=new ArrayList<>();
    private static final Set<String> NEW_KINDS=Set.of("io_filter","restock","deposit","sb_refill","toolswapper","inception","converter","anvil","smithing","battery","alchemy","jukebox","traveler_jukebox","lantern","passive");
    private static final String[] GETTERS={"getDirection","getInventoryOrder","shouldSwapWeapon","getToolSwapMode","shouldShiftClickIntoStorage","shouldRefillInput","isShuffleEnabled","getRepeatMode","shouldMatchAll","shouldMatchDuration","shouldMatchAmplifier","getEntityMatch","getFilterType","getDepositFilterType","isAllowList","getPrimaryMatch","shouldMatchDurability","shouldMatchNbt","shouldMatchAnyTag"};
    private static int tick,start,phase,index;private static boolean prepared;private static volatile boolean ready;private static volatile Throwable failure;
    private static GuardianMenuSession session;private static Map<String,String> expected=Map.of();private static ItemStack expectedOutput=ItemStack.EMPTY;
    private static volatile int expectedEnergy;
    private static Object call(Object o,String name,Object...args)throws Exception{
        var methods=new ArrayList<>(Arrays.asList(o.getClass().getMethods()));methods.addAll(Arrays.asList(o.getClass().getDeclaredMethods()));
        for(var m:methods)if(m.getName().equals(name)&&m.getParameterCount()==args.length){boolean matches=true;for(int i=0;i<args.length;i++){var c=m.getParameterTypes()[i];if(c==int.class)c=Integer.class;if(c==boolean.class)c=Boolean.class;if(c==float.class)c=Float.class;if(!c.isInstance(args[i]))matches=false;}if(matches){m.setAccessible(true);return m.invoke(o,args);}}
        throw new NoSuchMethodException(name);
    }
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static ItemStack item(String id){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));check(!stack.isEmpty(),id);return stack;}
    private static boolean sb(){return IDS.get(index).startsWith("sophisticatedbackpacks:");}
    private static String id(){return IDS.get(index);}
    private static void next(int n){phase=n;start=tick;}
    private interface Work{void run(ServerPlayer p)throws Exception;}
    private static void server(Work task){var mc=Minecraft.getInstance();ready=false;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{task.run(mc.getSingleplayerServer().getPlayerList().getPlayer(uuid));ready=true;}catch(Throwable e){failure=e;}});}
    private static Object wrapper(ItemStack bag)throws Exception{return Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod("fromStack",ItemStack.class).invoke(null,bag);}
    private static Object nativeUpgrade(AbstractContainerMenu menu)throws Exception{
        if(sb())return ((Map<?,?>)call(menu,"getUpgradeContainers")).get(0);
        var manager=call(call(menu,"getWrapper"),"getUpgradeManager");return ((Optional<?>)((Map<?,?>)manager.getClass().getField("mappedUpgrades").get(manager)).get(0)).orElseThrow();
    }
    private static void inventoryTypes()throws Exception{
        var type=Class.forName("net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem");
        for(var v:BuiltInRegistries.ITEM){var key=BuiltInRegistries.ITEM.getKey(v);if(key.getNamespace().equals("sophisticatedbackpacks")&&type.isInstance(v))IDS.add(key.toString());}
        Collections.sort(IDS);
        for(String path:List.of("tanks","crafting","furnace","smoker","blast_furnace","pickup","magnet","jukebox","void","feeding","refill","lantern"))IDS.add("travelersbackpack:"+path+"_upgrade");
        check(IDS.size()>50,"registry audit unexpectedly small");
        String filter=System.getProperty("destiny2mod.backpackUpgradeFilter","");if(!filter.isBlank()){var requested=Set.of(filter.split(","));IDS.removeIf(id->!requested.contains(id.substring(id.indexOf(':')+1)));check(!IDS.isEmpty(),"requested regression types");}
    }
    private static void setup(ServerPlayer p)throws Exception{
        p.closeContainer();p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.setExperienceLevels(50);
        var back=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks();back.setStackInSlot(0,ItemStack.EMPTY);
        for(var pos:BlockPos.betweenClosed(new BlockPos(174,200,174),new BlockPos(186,204,186)))p.serverLevel().setBlockAndUpdate(pos,pos.getY()==200?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
        p.connection.teleport(180.5,201,180.5,0,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        if(sb()){
            var bag=item("sophisticatedbackpacks:diamond_backpack");var w=wrapper(bag);call(w,"setContentsUuid",UUID.randomUUID());
            ((IItemHandlerModifiable)call(w,"getUpgradeHandler")).setStackInSlot(0,item(id()));p.getInventory().setItem(9,bag);
            if(id().contains("mob_catcher")){
                var cow=EntityType.COW.create(p.serverLevel());cow.setHealth(10);var tag=new net.minecraft.nbt.CompoundTag();cow.saveWithoutId(tag);
                var captured=Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.upgrades.mobcatcher.CapturedMob").getConstructors()[0].newInstance(UUID.randomUUID(),ResourceLocation.parse("minecraft:cow"),tag,0,2,3,6,false,"测试奶牛",10,10);
                Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.upgrades.mobcatcher.MobCatcherStorage").getMethod("addCapturedMob",Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper"),captured.getClass()).invoke(null,w,captured);
            }
        }else{
            var bag=item("travelersbackpack:standard");var w=Class.forName("com.tiviacz.travelersbackpack.inventory.BackpackWrapper").getConstructor(ItemStack.class,int.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.level.Level.class).newInstance(bag,1,p,p.level());call(w,"setStarterUpgrade",item(id()));back.setStackInSlot(0,bag);
        }
        p.inventoryMenu.broadcastChanges();
    }
    private static Object functions()throws Exception{return field(Minecraft.getInstance().screen,"functions");}
    private static List<?> panels()throws Exception{return (List<?>)field(functions(),"panels");}
    private static Object mainPanel()throws Exception{for(var p:panels())if(((String)call(p,"key")).startsWith("upgrade:0")&&!((String)call(p,"key")).contains(":filter:")&&!Set.of("item_filter","fuel_filter","basic_filter").contains(call(p,"kind")))return p;for(var p:panels())if(call(p,"kind").equals("passive"))return p;throw new IllegalStateException("main panel "+id());}
    private static Map<String,String> snapshot(AbstractContainerMenu menu)throws Exception{
        Map<String,String> values=new TreeMap<>();var v=nativeUpgrade(menu);if(v==null)return values;snapshotObject(values,"upgrade.",v);
        try{snapshotObject(values,"filter.",call(v,"getFilterLogicContainer"));}catch(NoSuchMethodException ignored){}
        if(v.getClass().getSimpleName().equals("RefillUpgradeContainer"))values.put("target",call(v,"getTargetSlot",0).toString());
        if(v.getClass().getSimpleName().equals("AlchemyUpgradeContainer")){values.put("condition",call(v,"getCondition",0).toString());values.put("value",call(v,"getValue",0).toString());}
        return values;
    }
    private static void snapshotObject(Map<String,String> values,String prefix,Object v)throws Exception{for(var getter:GETTERS)try{values.put(prefix+getter,String.valueOf(call(v,getter)));}catch(NoSuchMethodException ignored){}}
    @SuppressWarnings("unchecked") private static void fixtures(ServerPlayer p)throws Exception{
        var v=nativeUpgrade(p.containerMenu);if(v==null)return;var name=v.getClass().getSimpleName();var slots=sb()?(List<Slot>)call(v,"getSlots"):List.<Slot>of();
        switch(name){
            case "StonecutterUpgradeContainer"->slots.get(0).set(new ItemStack(Items.STONE,4));
            case "AnvilUpgradeContainer"->{slots.get(0).set(new ItemStack(Items.DIAMOND_SWORD));call(v,"setItemName","Mapped Blade");}
            case "SmithingUpgradeContainer"->{slots.get(0).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));slots.get(1).set(new ItemStack(Items.DIAMOND_SWORD));slots.get(2).set(new ItemStack(Items.NETHERITE_INGOT));}
            case "JukeboxUpgradeContainer"->slots.get(0).set(new ItemStack(Items.MUSIC_DISC_CAT));
            case "JukeboxUpgrade"->((IItemHandlerModifiable)v.getClass().getField("diskHandler").get(v)).setStackInSlot(0,new ItemStack(Items.MUSIC_DISC_CAT));
            case "AlchemyUpgradeContainer"->slots.get(0).set(new ItemStack(Items.MILK_BUCKET));
            case "RefillUpgradeContainer"->((List<Slot>)call(call(v,"getFilterLogicContainer"),"getFilterSlots")).getFirst().set(new ItemStack(Items.COBBLESTONE));
            case "BatteryUpgradeContainer"->{expectedEnergy=(Integer)call(call(v,"getUpgradeWrapper"),"receiveEnergy",12345,false);check(expectedEnergy>0,"native energy accepted");}
        }
        p.containerMenu.broadcastChanges();
    }
    private static void audit()throws Exception{
        var mc=Minecraft.getInstance();var screen=(GuardianBackpackScreen)mc.screen;check(!(Boolean)field(screen,"failed"),"layout failed");
        for(var p:panels()){
            var kind=(String)call(p,"kind");check(!kind.equals("other"),"unmapped native upgrade "+id());
            for(var slot:(List<?>)call(p,"slots"))check(screen.displayedSlots().contains(slot),"non-native slot");
            for(var c:(List<?>)call(functions(),"controls",p)){check(((Supplier<?>)call(c,"label")).get()!=null,"label");((Supplier<?>)call(c,"active")).get();}
        }
        var p=mainPanel();String kind=(String)call(p,"kind");screen.scrollToUpgrade(kind);
        if(NEW_KINDS.contains(kind))for(var panel:panels()){
            if(!((Integer)call(panel,"id")).equals(0)||call(panel,"kind").equals("trash"))continue;
            for(var c:(List<?>)call(functions(),"controls",panel)){
                String label=(String)((Supplier<?>)call(c,"label")).get();
                if(label.startsWith("卸下")||label.equals("播放")||label.equals("停止")||label.equals("上一首")||label.equals("下一首")||label.startsWith("功能")||label.startsWith("候选")||label.equals("添加")||label.equals("移除")||label.startsWith("已选"))continue;
                if((Boolean)((Supplier<?>)call(c,"active")).get())((Runnable)call(c,"action")).run();
            }
        }
        if(kind.equals("alchemy")){
            var v=call(p,"value");for(int i=0;i<9&&!call(v,"getCondition",0).toString().equals("HURT");i++)call(v,"toggleCondition",0);
            check(call(v,"getCondition",0).toString().equals("HURT"),"all alchemy conditions reachable");
            for(var c:(List<?>)call(functions(),"controls",p))if(((String)((Supplier<?>)call(c,"label")).get()).equals("+")&&(Boolean)((Supplier<?>)call(c,"active")).get()){((Runnable)call(c,"action")).run();break;}
            check(Math.abs(((Number)call(v,"getValue",0)).floatValue()-.8f)<.001,"alchemy threshold control");
        }
        expected=snapshot(mc.player.containerMenu);
    }
    private static void action(String prefix)throws Exception{for(var p:panels())for(var c:(List<?>)call(functions(),"controls",p))if(((String)((Supplier<?>)call(c,"label")).get()).startsWith(prefix)&&(Boolean)((Supplier<?>)call(c,"active")).get()){((Runnable)call(c,"action")).run();return;}throw new IllegalStateException("action "+prefix);}
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.backpackAllUpgradesSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>16000)failure=new IllegalStateException("timeout "+index+"/"+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[AllUpgradesSmoke] CASE_FAIL {} phase {}",IDS.isEmpty()?"init":id(),phase,failure);FAILURES.add((IDS.isEmpty()?"init":id())+" phase "+phase+" "+failure);failure=null;if(IDS.isEmpty()||++index==IDS.size()){Destiny2Mod.LOGGER.error("[AllUpgradesSmoke] FAIL {}",FAILURES);mc.stop();return;}try{if(mc.screen!=null)mc.screen.onClose();server(BackpackAllUpgradesSmoke::setup);next(0);}catch(Throwable e){failure=e;}return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;inventoryTypes();mc.options.framerateLimit().set(60);mc.setScreen(null);server(BackpackAllUpgradesSmoke::setup);next(0);return;}
            if(!ready||tick-start<10)return;
            switch(phase){
                case 0->{mc.options.guiScale().set(index%2==0?2:3);mc.resizeDisplay();session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");server(BackpackAllUpgradesSmoke::fixtures);next(3);}
                case 3->{audit();next(4);}
                case 4->{server(p->check(snapshot(p.containerMenu).equals(expected),"native settings mismatch expected "+expected+" got "+snapshot(p.containerMenu)));var p=mainPanel();String kind=(String)call(p,"kind");
                    if(kind.equals("converter")){var v=call(p,"value");var rc=call(v,"getRecipeContainer");check(!((List<?>)call(rc,"getRecipeList")).isEmpty(),"recipes");call(rc,"selectRecipe",0);}
                    if(kind.equals("anvil")){var edit=(EditBox)mc.screen.children().stream().filter(EditBox.class::isInstance).findFirst().orElseThrow();edit.setFocused(true);edit.setValue("AD E H mapped");check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_A,0,0)&&mc.screen instanceof GuardianBackpackScreen,"typing must not navigate");edit.setFocused(false);}
                    if(kind.equals("jukebox")||kind.equals("traveler_jukebox"))action("播放");
                    if(kind.equals("lantern"))action("功能：");
                    next(5);
                }
                case 5->{var p=mainPanel();String kind=(String)call(p,"kind");
                    check(!(Boolean)field(mc.screen,"failed"),"screen survives dynamic settings");
                    if(kind.equals("alchemy")||kind.equals("sb_refill"))for(var slot:(List<?>)call(p,"slots")){
                        var s=(Slot)slot;if(!((GuardianBackpackScreen)mc.screen).isSlotVisible(s))continue;
                        for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.Button b&&b.visible)check(!(b.getX()<s.x+16&&b.getX()+b.getWidth()>s.x&&b.getY()<s.y+16&&b.getY()+b.getHeight()>s.y),"control overlaps native slot");
                    }
                    if(kind.equals("battery"))check((Integer)call(call(p,"value"),"getEnergyStored")==expectedEnergy,"live FE display equals native rate-limited input "+expectedEnergy);
                    if(Set.of("converter","anvil","smithing").contains(kind)){
                        var v=nativeUpgrade(mc.player.containerMenu);@SuppressWarnings("unchecked")var slots=(List<Slot>)call(v,"getSlots");var result=slots.getLast();check(result.hasItem(),"native processing result");expectedOutput=result.getItem().copy();
                        if(kind.equals("anvil"))check(result.getItem().getHoverName().getString().equals("AD E H mapped"),"rename synchronized");
                        mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,result.index,0,ClickType.PICKUP,mc.player);
                    }
                    if(kind.equals("jukebox")||kind.equals("traveler_jukebox")){server(player->{var v=nativeUpgrade(player.containerMenu);check(kind.equals("jukebox")?(Boolean)call(call(v,"getUpgradeWrapper"),"isPlaying"):(Boolean)call(v,"isPlayingRecord"),"native play");});action("停止");}
                    if(kind.equals("lantern"))server(player->check(!(Boolean)call(nativeUpgrade(player.containerMenu),"isEnabled",nativeUpgrade(player.containerMenu)),"lantern toggle"));
                    if(id().contains("mob_catcher")){check(panels().stream().anyMatch(v->{try{return call(v,"kind").equals("captured_mob");}catch(Exception e){throw new RuntimeException(e);}}),"captured mob panel");((GuardianBackpackScreen)mc.screen).scrollToUpgrade("captured_mob");}
                    if(NEW_KINDS.contains(kind)&&(!id().contains("advanced_")||id().contains("alchemy")||id().contains("refill")))Screenshot.grab(mc.gameDirectory,"all-upgrades-"+id().replace(':','-')+".png",mc.getMainRenderTarget(),m->{});
                    next(6);
                }
                case 6->{String kind=(String)call(mainPanel(),"kind");
                    if(kind.equals("jukebox")||kind.equals("traveler_jukebox"))server(player->{var v=nativeUpgrade(player.containerMenu);check(kind.equals("jukebox")?!(Boolean)call(call(v,"getUpgradeWrapper"),"isPlaying"):!(Boolean)call(v,"isPlayingRecord"),"native stop");});
                    if(kind.equals("lantern"))server(player->{var info=(net.minecraft.nbt.CompoundTag)call(call(call(player.containerMenu,"getWrapper"),"getRenderInfo"),"compoundTag");check(!info.contains("Lantern"),"native lamp render state off");});
                    if(Set.of("converter","anvil","smithing").contains(kind)){var expectedStack=expectedOutput.copy();server(p->check(ItemStack.matches(p.containerMenu.getCarried(),expectedStack),"server output transaction"));mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,mc.player.containerMenu.slots.stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==10).findFirst().orElseThrow().index,0,ClickType.PICKUP,mc.player);}
                    if(id().contains("mob_catcher"))action("释放生物");
                    next(7);
                }
                case 7->{if(id().contains("mob_catcher"))check(panels().stream().noneMatch(v->{try{return call(v,"kind").equals("captured_mob");}catch(Exception e){throw new RuntimeException(e);}}),"release sync");mc.screen.onClose();next(8);}
                case 8->{open();next(9);}
                case 9->{check(mc.screen instanceof GuardianBackpackScreen&&!(Boolean)field(mc.screen,"failed"),"reopen");check(snapshot(mc.player.containerMenu).equals(expected),"settings persistence expected "+expected+" got "+snapshot(mc.player.containerMenu));Destiny2Mod.LOGGER.info("[AllUpgradesSmoke] verified {}",id());mc.screen.onClose();
                    if(++index==IDS.size()){if(FAILURES.isEmpty())Destiny2Mod.LOGGER.info("[AllUpgradesSmoke] PASS {} registered upgrades; no fallback panels; native control packets and settings persistence; processing outputs; rename focus; music; lantern; captured mobs; GUI 2/3",IDS.size());else Destiny2Mod.LOGGER.error("[AllUpgradesSmoke] FAIL {}",FAILURES);mc.stop();}
                    else{server(BackpackAllUpgradesSmoke::setup);next(0);}
                }
            }
        }catch(Throwable e){failure=e;}
    }
}
