package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Real character-grid swap and appearance-page hold clicks, using the actual network/server transactions. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SelectedWeaponClientSmoke {
    private static final String SHADER="destiny2_shared:2357830697";
    private static final Map<String,Object> receipt=new LinkedHashMap<>();
    private static int phase,age,startup,sourceIndex;
    private static boolean prepared,finished;
    private static volatile boolean ready,verified;
    private static volatile String failure;
    private static ItemStack originalHeld,incoming,inventoryOriginal,otherOne,otherTwo;
    private static ArmorOverviewScreen character;
    private static long pressedAt;
    private SelectedWeaponClientSmoke(){}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Selected weapon UI: "+why);}
    private static void next(int value){phase=value;age=0;}
    private static String key(){return sourceIndex==0?"i9":"r0";}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);check(p!=null,"integrated-server player exists");task.accept(p);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SelectedWeaponClientSmoke] SERVER_FAIL",error);}
        });
    }
    private static ItemStack init(ItemStack stack,String name){
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal(name));
        // A real selected inventory tick initializes missing provenance. Own this
        // permanent component before taking expected snapshots, not after equip.
        stack.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:selected_weapon_client_smoke");
        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),29);return stack;
    }
    private static ItemStack group(int group){
        if(group==1){
            var current=ModRegistry.GENERATED_GUNS.get("weapon_2907129557");check(current!=null,"current generated Sunshot exists");
            var stack=new ItemStack(current.value());check(ArmoryService.group(stack)==group,"current Sunshot belongs to energy slot");return init(stack,"occupied-slot-"+group);
        }
        for(var item:net.minecraft.core.registries.BuiltInRegistries.ITEM)if(item instanceof GunItem
            &&item!=ModRegistry.SUNSHOT_GUN.get()&&item!=ModRegistry.SWEET_BUSINESS_GUN.get()
            &&ArmoryService.group(new ItemStack(item))==group)return init(new ItemStack(item),"occupied-slot-"+group);
        throw new AssertionError("Registered gun for group "+group);
    }
    private static ItemStack selected(Minecraft mc){return sourceIndex==0?mc.player.getInventory().getItem(9):ArmoryClient.stack("r0");}
    private static void same(ItemStack expected,ItemStack actual,String why){
        var a=expected.copy();var b=actual.copy();a.remove(ModDataComponents.PERK_ACTIVE.get());b.remove(ModDataComponents.PERK_ACTIVE.get());
        if(!ItemStack.matches(a,b)){
            var registry=Minecraft.getInstance().getSingleplayerServer().registryAccess();
            receipt.put("component_mismatch",Map.of("assertion",why,"expected",a.save(registry).toString(),"actual",b.save(registry).toString()));
            check(false,why);
        }
    }
    private static double x(Screen screen,int x){float scale=Math.min(screen.width/640f,screen.height/360f);return Math.round((screen.width-640*scale)/2)+Math.round(x*scale);}
    private static double y(Screen screen,int y){float scale=Math.min(screen.width/640f,screen.height/360f);return Math.round((screen.height-360*scale)/2)+Math.round(y*scale);}
    private static void click(Screen screen,int x,int y){double xx=x(screen,x),yy=y(screen,y);check(screen.mouseClicked(xx,yy,0),"real left-click at "+x+","+y);screen.mouseReleased(xx,yy,0);}
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->{});receipt.put(name,"screenshots/"+name);}
    private static void write(Minecraft mc,String status){
        receipt.put("status",status);receipt.put("phase",phase);receipt.put("source",key());
        try{Files.writeString(mc.gameDirectory.toPath().resolve("selected-weapon-client-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    private static void prepare(Minecraft mc){
        prepared=true;mc.options.guiScale().set(3);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.setScreen(null);ArmoryClient.clear();
        mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        server(mc,p->{
            p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.getInventory().clearContent();p.getInventory().selected=0;
            IGunOperator.fromLivingEntity(p).initialData();p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);p.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(),-1L);p.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(),-100L);
            var held=init(new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()),"original-equipped-weapon");held.set(ModDataComponents.GUN_SKIN.get(),SHADER);originalHeld=held.copy();
            incoming=init(new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()),"selected-nine-grid-weapon");otherOne=group(1);otherTwo=group(2);
            var nonheld=init(new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()),"selected-nonheld-inventory-weapon");nonheld.set(ModDataComponents.GUN_SKIN.get(),SHADER);inventoryOriginal=nonheld.copy();
            p.getInventory().setItem(0,held);p.getInventory().setItem(1,otherOne.copy());p.getInventory().setItem(2,otherTwo.copy());p.getInventory().setItem(9,nonheld);
            var data=new CompoundTag();data.put("r0",incoming.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
            p.inventoryMenu.broadcastFullState();ArmoryService.sync(p,"");ready=true;
        });next(1);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.selectedWeaponClientSmoke")||finished)return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        try{
            if(failure!=null)throw new AssertionError(failure);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup timeout");return;}
            if(!prepared){prepare(mc);return;}check(++age<1200,"phase timeout; notice="+ArmoryClient.notice());mc.getToasts().clear();
            switch(phase){
                case 1->{if(ready&&age>90&&ArmoryClient.ready()){character=new ArmorOverviewScreen();mc.setScreen(character);next(2);}}
                case 2->{if(age>60&&ArmoryClient.ready()){
                    for(int i=0;i<3;i++)check(!mc.player.getInventory().getItem(i).isEmpty(),"all three weapon slots are occupied");
                    click(character,189,155);next(3);
                }}
                case 3->{if(age>35&&ArmoryClient.ready()){capture(mc,"selected-weapon-full-slots-nine-grid.png");click(character,58,169);next(4);}}
                case 4->{if(age>20&&ShotContext.weaponId(incoming).equals(ShotContext.weaponId(mc.player.getInventory().getItem(0)))&&ArmoryClient.ready()){
                    verified=false;server(mc,p->{same(incoming,p.getInventory().getItem(0),"nine-grid candidate equips into occupied first slot");same(originalHeld,ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),"r0"),"old weapon returns to same grid source");same(otherOne,p.getInventory().getItem(1),"second equipped gun unchanged");same(otherTwo,p.getInventory().getItem(2),"third equipped gun unchanged");verified=true;});next(5);
                }}
                case 5->{if(verified&&age>15&&ArmoryClient.ready()){
                    receipt.put("all_three_occupied_character_grid_swap",true);
                    mc.setScreen(new GunRefitScreen(selected(mc),character,key()));next(6);
                }}
                case 6->{if(age>20&&ArmoryClient.ready()){
                    check(mc.screen instanceof GunRefitScreen,"selected non-main-hand detail screen");click(mc.screen,243,325);check(mc.screen instanceof GunShaderScreen,"appearance page enabled without equipping selected weapon");next(7);
                }}
                case 7->{if(age>20){
                    var screen=mc.screen;check(screen instanceof GunShaderScreen,"selected-source appearance remains open while main hand is another weapon");
                    capture(mc,"selected-weapon-"+key()+"-appearance.png");screen.mouseMoved(x(screen,54),y(screen,232));screen.mouseMoved(x(screen,107),y(screen,230));
                    check(screen.mouseClicked(x(screen,107),y(screen,230),0),"held apply on factory shader tile");pressedAt=System.currentTimeMillis();next(8);
                }}
                case 8->{if(System.currentTimeMillis()-pressedAt>900){mc.screen.mouseReleased(x(mc.screen,107),y(mc.screen,230),0);next(9);}}
                case 9->{if(age>15&&ArmoryClient.ready()&&!selected(mc).has(ModDataComponents.GUN_SKIN.get())){
                    verified=false;String source=key();int index=sourceIndex;server(mc,p->{
                        var actual=index==0?p.getInventory().getItem(9):ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),source);
                        var expected=(index==0?inventoryOriginal:originalHeld).copy();expected.remove(ModDataComponents.GUN_SKIN.get());same(expected,actual,"only selected source loses installed shader");same(incoming,p.getMainHandItem(),"shader transaction leaves unrelated main hand untouched");verified=true;
                    });next(10);
                }}
                case 10->{if(verified&&age>10){
                    receipt.put(key()+"_real_ui_shader_apply",true);capture(mc,"selected-weapon-"+key()+"-applied.png");
                    if(sourceIndex++==0){next(5);}else{receipt.put("unrelated_main_hand_preserved",true);receipt.put("real_mouse_hold_and_network",true);write(mc,"PASS");Destiny2Mod.LOGGER.info("[SelectedWeaponClientSmoke] PASS {}",receipt);finished=true;mc.stop();}
                }}
                default->throw new AssertionError("Unexpected selected-weapon phase "+phase);
            }
        }catch(Throwable error){receipt.put("failure",error.toString());write(mc,"FAIL");Destiny2Mod.LOGGER.error("[SelectedWeaponClientSmoke] FAIL",error);finished=true;mc.stop();}
    }
}
