package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.client.ghost.GhostClient;
import com.atlanticpho.destiny2mod.client.input.ArmorInput;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianMenuSmoke {
    private static int ticks,phase,started;private static boolean prepared;
    private static volatile boolean ready;private static volatile String failure;
    private static ArmorOverviewScreen character;
    private static volatile boolean catalogReloaded;
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static void next(int p){phase=p;started=ticks;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> work){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id));}catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[MenuSmoke] server failed",e);}});}
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"menu-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void click(Minecraft mc,int slot,int button,ClickType type){mc.gameMode.handleInventoryMouseClick(0,slot,button,type,mc.player);}
    private static void point(Minecraft mc,int x,int y){float s=Math.min(mc.screen.width/640f,mc.screen.height/360f);check(mc.screen.mouseClicked((mc.screen.width-640*s)/2+x*s,(mc.screen.height-360*s)/2+y*s,0),"record action hit "+x+","+y);}
    private static Object field(Object target,String name)throws Exception{var field=target.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(target);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        boolean persistence=Boolean.getBoolean("destiny2mod.guardianMenuPersistenceSmoke");
        if(!Boolean.getBoolean("destiny2mod.guardianMenuSmoke")&&!persistence)return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.getWindow().getWidth()<640||mc.getWindow().getHeight()<360){GLFW.glfwRestoreWindow(mc.getWindow().getWindow());GLFW.glfwSetWindowSize(mc.getWindow().getWindow(),1280,720);mc.resizeDisplay();return;}
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.screen.onClose();
        if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen){
            // This harness only runs in disposable build directories; keep the backup enabled.
            var path=mc.gameDirectory.toPath().toAbsolutePath().normalize().toString().replace('\\','/');
            if(path.endsWith("/validation/runs/ghost-client-smoke")||path.endsWith("/build/catalog-compat/client"))
                mc.screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinConfirmButton").getString())).findFirst().ifPresent(c->((net.minecraft.client.gui.components.Button)c).onPress());
        }
        if(++ticks>1600){failure="timeout phase "+phase;}
        if(ticks==400&&mc.player==null){Destiny2Mod.LOGGER.info("[MenuSmoke] waiting for world; screen={}",mc.screen==null?"none":mc.screen.getClass().getName());capture(mc,"startup-wait");}
        if(failure!=null){Destiny2Mod.LOGGER.error("[MenuSmoke] FAIL {}",failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        if(persistence){
            if(!prepared){prepared=true;server(mc,p->{
                check(p.getData(ModAttachmentTypes.GLIMMER.get())==12399&&p.getData(ModAttachmentTypes.BRIGHT_DUST.get())==67,"wallet restored from disk");
                check(p.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get()).contains("destiny2mod:sunshot_gun"),"discovery restored without possessing item");
                check(p.getInventory().countItem(Items.OAK_PLANKS)==4&&p.getInventory().countItem(Items.CRAFTING_TABLE)==1&&p.getInventory().countItem(Items.COBBLESTONE)==4,"inventory saved without loss or duplication");
                Destiny2Mod.LOGGER.info("[MenuSmoke] PASS separate-process save reload: currency, discovery and exact crafted inventory");ready=true;
            });}else if(ready)mc.stop();return;
        }
        mc.getToasts().clear();
        try{
            if(!prepared){prepared=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.options.hideGui=false;mc.player.getInventory().selected=0;mc.setScreen(null);
                server(mc,p->{
                    for(var e:p.serverLevel().getAllEntities())if(e instanceof com.atlanticpho.destiny2mod.ghost.GhostEntity)e.discard();
                    p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setInvulnerable(true);p.getInventory().clearContent();p.getInventory().selected=0;
                    p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GLIMMER.get(),12345);p.setData(ModAttachmentTypes.BRIGHT_DUST.get(),67);
                    p.setData(ModAttachmentTypes.DISCOVERED_ITEMS.get(),java.util.List.of());
                    p.getInventory().setItem(0,new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()));p.getInventory().setItem(1,new ItemStack(ModRegistry.SUNSHOT_GUN.get()));
                    p.getInventory().setItem(9,new ItemStack(Items.OAK_PLANKS,8));p.getInventory().setItem(10,new ItemStack(Items.COBBLESTONE,4));p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));
                    var advancement=p.server.getAdvancements().get(ResourceLocation.parse("minecraft:story/root"));
                    if(advancement!=null)for(String criterion:p.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria())p.getAdvancements().award(advancement,criterion);
                    CatalogSourceChecks.run(p);p.inventoryMenu.broadcastChanges();ready=true;
                });next(0);return;
            }
            if(!ready)return;int elapsed=ticks-started;
            if(phase==0&&elapsed>35){KeyMapping.click(ArmorInput.KEY.getKey());next(1);}
            else if(phase==1&&elapsed>25){
                check(mc.screen instanceof ArmorOverviewScreen,"H opens character");character=(ArmorOverviewScreen)mc.screen;
                check(character.session().data()!=null&&character.session().data().getInt("Glimmer")==12345&&character.session().data().getInt("Dust")==67,"real wallet sync");
                capture(mc,"character");float s=Math.min(mc.screen.width/640f,mc.screen.height/360f);
                mc.screen.mouseClicked((mc.screen.width-640*s)/2+185*s,(mc.screen.height-360*s)/2+196*s,1);next(2);
            }else if(phase==2&&elapsed>12){
                check(mc.screen instanceof GunRefitScreen,"right click non-mainhand opens actual gun details");capture(mc,"weapon-detail");mc.screen.onClose();check(mc.screen==character,"detail returns same page");
                mc.screen.keyPressed(GLFW.GLFW_KEY_D,0,0);next(3);
            }else if(phase==3&&elapsed>12){
                check(mc.screen instanceof GuardianInventoryScreen,"D opens inventory");capture(mc,"inventory");
                check(mc.screen.children().stream().noneMatch(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals("保险库")),"no vault entry button");
                check(((java.util.List<?>)field(mc.screen,"backpackButtons")).isEmpty(),"no empty backpack widgets");
                click(mc,9,0,ClickType.PICKUP);click(mc,1,1,ClickType.PICKUP);click(mc,9,0,ClickType.PICKUP);
                mc.screen.keyPressed(GLFW.GLFW_KEY_S,0,0);next(31);
            }else if(phase==31&&elapsed>12){
                check(mc.screen instanceof ArmoryScreen,"S opens lower vault page");capture(mc,"vault-lower");
                server(mc,p->{check(p.inventoryMenu.getSlot(1).getItem().isEmpty(),"vault flip returns crafting input");check(p.getInventory().countItem(Items.OAK_PLANKS)==8,"vault flip preserves materials");});
                var search=(EditBox)mc.screen.children().stream().filter(c->c instanceof EditBox).findFirst().orElseThrow();mc.screen.setFocused(search);var before=mc.screen;mc.screen.keyPressed(GLFW.GLFW_KEY_W,0,0);mc.screen.charTyped('w',0);check(mc.screen==before&&search.getValue().equals("w"),"vault search W remains text");search.setValue("");mc.screen.setFocused(null);
                mc.screen.keyPressed(GLFW.GLFW_KEY_W,0,0);check(mc.screen instanceof GuardianInventoryScreen,"W returns to inventory");
                var down=com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.VAULT;var up=com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.RETURN_UP;var oldDown=down.getKey();var oldUp=up.getKey();
                try{down.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_V));up.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_U));KeyMapping.resetMapping();mc.screen.keyPressed(GLFW.GLFW_KEY_V,0,0);check(mc.screen==before,"vault page reused after rebind");mc.screen.keyPressed(GLFW.GLFW_KEY_U,0,0);check(mc.screen instanceof GuardianInventoryScreen,"rebound up returns inventory");}finally{down.setKey(oldDown);up.setKey(oldUp);KeyMapping.resetMapping();}
                next(32);
            }else if(phase==32&&elapsed>12){
                KeyMapping.click(GhostClient.SUMMON.getKey());
                click(mc,9,0,ClickType.PICKUP);for(int i=1;i<=4;i++)click(mc,i,1,ClickType.PICKUP);click(mc,9,0,ClickType.PICKUP);next(4);
            }else if(phase==4&&elapsed>15){
                check(GhostClient.ownGhost()==null,"menu Tab never summons Ghost");check(mc.player.inventoryMenu.getSlot(0).getItem().is(Items.CRAFTING_TABLE),"actual 2x2 recipe output");
                capture(mc,"crafting");click(mc,0,0,ClickType.QUICK_MOVE);next(5);
            }else if(phase==5&&elapsed>15){
                click(mc,9,0,ClickType.PICKUP);click(mc,1,1,ClickType.PICKUP);click(mc,9,0,ClickType.PICKUP);click(mc,10,0,ClickType.PICKUP);
                mc.screen.keyPressed(GLFW.GLFW_KEY_D,0,0);next(6);
            }else if(phase==6&&elapsed>20){
                check(mc.screen instanceof GuardianRecordsScreen,"progress page");capture(mc,"progress");
                server(mc,p->{
                    check(p.inventoryMenu.getCarried().isEmpty(),"cursor returned on page switch");for(int i=1;i<=4;i++)check(p.inventoryMenu.getSlot(i).getItem().isEmpty(),"craft inputs returned");
                    check(p.getInventory().countItem(Items.OAK_PLANKS)==4&&p.getInventory().countItem(Items.CRAFTING_TABLE)==1&&p.getInventory().countItem(Items.COBBLESTONE)==4,"craft and page switch preserve exact counts");
                    p.getInventory().setItem(1,ItemStack.EMPTY);p.setData(ModAttachmentTypes.GLIMMER.get(),12399);p.inventoryMenu.broadcastChanges();
                });point(mc,315,110);next(61);
            }else if(phase==61&&elapsed>8){
                check((Integer)field(mc.screen,"category")==0,"progress category opened");point(mc,80,122);next(62);
            }else if(phase==62&&elapsed>8){
                check(field(mc.screen,"selectedAdvance")!=null,"actual advancement selected");capture(mc,"progress-detail");point(mc,365,289);mc.screen.keyPressed(GLFW.GLFW_KEY_ESCAPE,0,0);next(63);
            }else if(phase==63&&elapsed>8){
                check((Integer)field(mc.screen,"category")==-1&&((java.util.Set<?>)field(mc.screen,"tracked")).size()==1,"Esc overview and tracking preserved");capture(mc,"progress-tracked");mc.screen.keyPressed(GLFW.GLFW_KEY_D,0,0);next(7);
            }else if(phase==7&&elapsed>35){
                check(character.session().data().getInt("Glimmer")==12399,"wallet updates while browsing");
                check(character.session().data().getList("Discovered",8).stream().anyMatch(t->t.getAsString().equals("destiny2mod:sunshot_gun")),"discovery persists after item leaves inventory");
                capture(mc,"catalog");point(mc,70,130);next(71);
            }else if(phase==71&&elapsed>8){
                check((Integer)field(mc.screen,"category")==0,"weapon catalog category");point(mc,40,130);next(72);
            }else if(phase==72&&elapsed>20){
                check(!((ItemStack)field(mc.screen,"selectedItem")).isEmpty(),"catalog selected actual item");check(((CatalogSources)field(mc.screen,"sources")).total()>=0,"source query completed, including honest empty result");capture(mc,"catalog-detail");mc.screen.keyPressed(GLFW.GLFW_KEY_ESCAPE,0,0);
                var search=(EditBox)mc.screen.children().stream().filter(c->c instanceof EditBox).findFirst().orElseThrow();mc.screen.setFocused(search);
                var before=mc.screen;mc.screen.keyPressed(GLFW.GLFW_KEY_A,0,0);mc.screen.charTyped('a',0);check(mc.screen==before&&search.getValue().equals("a"),"search typing does not turn pages");
                mc.screen.setFocused(null);mc.screen.keyPressed(GLFW.GLFW_KEY_A,0,0);mc.screen.keyPressed(GLFW.GLFW_KEY_D,0,0);
                var returned=(EditBox)mc.screen.children().stream().filter(c->c instanceof EditBox).findFirst().orElseThrow();check(returned.getValue().equals("a"),"search survives round trip");returned.setValue("");
                mc.options.guiScale().set(3);mc.resizeDisplay();next(8);
            }else if(phase==8&&elapsed>12){capture(mc,"catalog-compact");character.session().open(1);next(9);}
            else if(phase==9&&elapsed>12){
                capture(mc,"inventory-compact");mc.screen.keyPressed(GLFW.GLFW_KEY_H,0,0);check(mc.screen==null,"H closes all menu pages");
                check(mc.player.inventoryMenu.getSlot(9).x==8&&mc.player.inventoryMenu.getSlot(9).y==84,"original slot coordinates restored");
                server(mc,p->{
                    p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);
                    for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())com.atlanticpho.destiny2mod.armor.ArmorEquipment.set(p,slot,com.atlanticpho.destiny2mod.armor.ArmorItems.create("brave_titan",slot,1,100,new java.util.Random(4)));
                    p.inventoryMenu.broadcastChanges();
                });KeyMapping.click(ArmorInput.KEY.getKey());next(10);
            }else if(phase==10&&elapsed>25){
                check(mc.screen instanceof ArmorOverviewScreen,"reopen character with D2 armor");capture(mc,"character-equipped-compact");
                mc.screen.onClose();mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.CharacterCollectionScreen(character));next(11);
            }else if(phase==11&&elapsed>12){
                capture(mc,"emotes-compact");mc.options.guiScale().set(2);mc.resizeDisplay();next(12);
            }else if(phase==12&&elapsed>12){
                capture(mc,"emotes");
                var key=com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.BACK;var old=key.getKey();
                try{key.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_BACKSPACE));KeyMapping.resetMapping();mc.screen.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);check(mc.screen==character,"emote uses rebound back");}finally{key.setKey(old);KeyMapping.resetMapping();}
                mc.setScreen(new com.atlanticpho.destiny2mod.client.mobility.MobilityScreen(character));next(13);
            }else if(phase==13&&elapsed>12){
                capture(mc,"sparrow");mc.screen.onClose();character.session().open(3);next(14);
            }else if(phase==14&&elapsed>12){
                var field=mc.screen.getClass().getDeclaredField("selectedItem");field.setAccessible(true);field.set(mc.screen,new ItemStack(com.atlanticpho.destiny2mod.workshop.Workshop.material("enhancement_core")));
                var category=mc.screen.getClass().getDeclaredField("category");category.setAccessible(true);category.setInt(mc.screen,3);next(15);
            }else if(phase==15&&elapsed>20){
                var sources=(CatalogSources)field(mc.screen,"sources");check(sources.total()>=5&&sources.rows().size()==3,"server source pagination populated");capture(mc,"catalog-sources");point(mc,604,316);next(16);
            }else if(phase==16&&elapsed>15){
                var sources=(CatalogSources)field(mc.screen,"sources");check(sources.page()==1,"actual source next-page click");capture(mc,"catalog-sources-page2");
                var itemField=mc.screen.getClass().getDeclaredField("selectedItem");itemField.setAccessible(true);itemField.set(mc.screen,new ItemStack(ModRegistry.SUNSHOT_GUN.get()));next(17);
            }else if(phase==17&&elapsed>15){
                var sources=(CatalogSources)field(mc.screen,"sources");check(sources.page()==0&&sources.rows().stream().anyMatch(r->r.reference().equals("destiny2mod:monster_equipment")),"new item resets source page");
                var stale=new net.minecraft.nbt.CompoundTag();stale.putString("Item","destiny2mod:enhancement_core");stale.putInt("Sequence",-1);stale.putInt("Total",999);CatalogSources.receive(stale);check(sources.total()!=999,"stale reply ignored");
                server(mc,p->p.server.reloadResources(p.server.getPackRepository().getSelectedIds()).whenComplete((unused,error)->{if(error!=null)failure=error.toString();else p.server.execute(()->{try{CatalogSourceChecks.afterReload(p);catalogReloaded=true;}catch(Throwable e){failure=e.toString();}});}));next(18);
            }else if(phase==18&&catalogReloaded&&elapsed>10){
                var itemField=mc.screen.getClass().getDeclaredField("selectedItem");itemField.setAccessible(true);itemField.set(mc.screen,new ItemStack(ModRegistry.GUARDIAN_ARMOR.get("brave_titan/chest").get()));
                var category=mc.screen.getClass().getDeclaredField("category");category.setAccessible(true);category.setInt(mc.screen,1);next(19);
            }else if(phase==19&&elapsed>20){
                capture(mc,"catalog-armor-sources");mc.options.guiScale().set(3);mc.resizeDisplay();next(20);
            }else if(phase==20&&elapsed>20){
                capture(mc,"catalog-armor-sources-compact");
                var search=(EditBox)mc.screen.children().stream().filter(c->c instanceof EditBox).findFirst().orElseThrow();
                search.setValue("abcdef");point(mc,428,65);check(search.isFocused()&&search.getCursorPosition()<=2,"scaled search mouse and cursor hit");
                mc.screen.charTyped('z',0);check(search.getValue().contains("z"),"scaled search accepts input");
                mc.screen.onClose();
                Destiny2Mod.LOGGER.info("[MenuSmoke] PASS H/four tabs, secondary gun detail return, real wallet, discovery persistence, crafting, carried/input return, search focus, GUI scales and slot restoration; empty inventory layout, S/W vault navigation and rebinds, search focus, crafting return");mc.stop();
            }
        }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[MenuSmoke] failed",e);}
    }
}
