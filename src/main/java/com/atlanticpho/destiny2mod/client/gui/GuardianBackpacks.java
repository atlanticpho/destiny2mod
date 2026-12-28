package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.input.ArmorInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.lang.reflect.Proxy;
import java.util.*;

/** Optional, version-audited bridges. The owning mod remains responsible for every inventory operation. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod", value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class GuardianBackpacks {
    private static final String SB="net.p3pp3rf1y.sophisticatedbackpacks.";
    private static final String TB="com.tiviacz.travelersbackpack.";
    private static final Set<String> failed=new HashSet<>();
    private static GuardianMenuSession returnSession;
    private static String expectedMod;
    private static long requestedAt;
    private static Entry currentEntry;
    private static boolean requestedNative;
    public record Entry(String key,ItemStack icon,String location,CustomPacketPayload request,String unavailableReason) {}

    public static List<Entry> entries(Player player){
        var entries=new ArrayList<Entry>();
        if(ModList.get().isLoaded("sophisticatedbackpacks")&&!failed.contains("sophisticatedbackpacks"))try{
            Class<?> provider=Class.forName(SB+"util.PlayerInventoryProvider");
            Class<?> consumer=Class.forName(SB+"util.PlayerInventoryProvider$BackpackInventorySlotConsumer");
            var packet=Class.forName(SB+"network.BackpackOpenPayload").getConstructor(int.class,String.class,String.class);
            Object callback=Proxy.newProxyInstance(consumer.getClassLoader(),new Class<?>[]{consumer},(proxy,method,args)->{
                if(!method.getName().equals("accept"))return switch(method.getName()){case "toString"->"GuardianBackpackCollector";case "hashCode"->System.identityHashCode(proxy);case "equals"->proxy==args[0];default->null;};
                String handler=(String)args[1],identifier=(String)args[2];int slot=(Integer)args[3];
                // BackpackOpenPayload uses vanilla absolute indices for these two handlers.
                int packetSlot=handler.equals("armor")?38:handler.equals("offhand")?40:slot;
                entries.add(new Entry("sophisticatedbackpacks:"+handler+":"+identifier+":"+slot,((ItemStack)args[0]).copy(),
                    handler.equals("main")?"背包槽 "+(slot+1):handler.equals("offhand")?"副手":"已装备",
                    (CustomPacketPayload)packet.newInstance(packetSlot,identifier,handler),""));
                return false;
            });
            provider.getMethod("runOnBackpacks",Player.class,consumer).invoke(provider.getMethod("get").invoke(null),player,callback);
        }catch(ReflectiveOperationException|LinkageError e){unavailable("sophisticatedbackpacks",e);}
        if(ModList.get().isLoaded("travelersbackpack")&&!failed.contains("travelersbackpack"))try{
            Class<?> item=Class.forName(TB+"items.TravelersBackpackItem");
            var packet=Class.forName(TB+"network.ServerboundActionTagPacket").getConstructor(CompoundTag.class);
            Object config=Class.forName(TB+"config.TravelersBackpackConfig").getField("SERVER").get(null);
            Object settings=config.getClass().getField("backpackSettings").get(config);
            boolean equippedOnly=((net.neoforged.neoforge.common.ModConfigSpec.BooleanValue)settings.getClass().getField("allowOnlyEquippedBackpack").get(settings)).get();
            boolean fromSlot=((net.neoforged.neoforge.common.ModConfigSpec.BooleanValue)settings.getClass().getField("allowOpeningFromSlot").get(settings)).get();
            String restriction=equippedOnly?"服务器仅允许使用已装备的旅行者背包":!fromSlot?"旅行者背包未允许从物品栏开启；请先装备背包":"";
            for(int slot=0;slot<player.getInventory().items.size();slot++)if(item.isInstance(player.getInventory().getItem(slot).getItem())){
                var tag=new CompoundTag();tag.putInt("ActionType",2);tag.putInt("Arg0",slot);tag.putBoolean("Arg1",true);
                entries.add(new Entry("travelersbackpack:main:"+slot,player.getInventory().getItem(slot).copy(),"背包槽 "+(slot+1),(CustomPacketPayload)packet.newInstance(tag),restriction));
            }
            var utils=Class.forName(TB+"capability.AttachmentUtils");
            if((Boolean)utils.getMethod("isWearingBackpack",Player.class).invoke(null,player)){
                var tag=new CompoundTag();tag.putInt("ActionType",1);
                entries.add(new Entry("travelersbackpack:equipped",((ItemStack)utils.getMethod("getWearingBackpack",Player.class).invoke(null,player)).copy(),"已装备",(CustomPacketPayload)packet.newInstance(tag),""));
            }
        }catch(ReflectiveOperationException|LinkageError e){unavailable("travelersbackpack",e);}
        return List.copyOf(entries);
    }
    private static void unavailable(String mod,Throwable error){if(failed.add(mod))Destiny2Mod.LOGGER.error("Guardian backpack adapter unavailable for {}",mod,error);}
    public static void open(Entry entry,GuardianMenuSession session){
        open(entry,session,false);
    }
    public static void openNative(Entry entry,GuardianMenuSession session){open(entry,session,true);}
    private static void open(Entry entry,GuardianMenuSession session,boolean nativeMode){
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        if(!entry.unavailableReason.isEmpty()){mc.player.displayClientMessage(Component.literal(entry.unavailableReason),true);return;}
        // Resolve again after returning crafting inputs: a slot may have moved since the button was drawn.
        mc.player.closeContainer();
        var fresh=entries(mc.player).stream().filter(e->e.key.equals(entry.key)&&e.icon.is(entry.icon.getItem())).findFirst();
        if(fresh.isEmpty()){mc.player.displayClientMessage(Component.literal("背包位置已变化，请重新选择。"),true);return;}
        returnSession=session;currentEntry=fresh.get();requestedNative=nativeMode;expectedMod=entry.key.substring(0,entry.key.indexOf(':'));requestedAt=System.currentTimeMillis();
        PacketDistributor.sendToServer(fresh.get().request);
    }
    /** Shared by both mods' own open bindings; idempotent when both are bound to the same key. */
    public static boolean openFromShortcut(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.gameMode==null)return false;
        if(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.typing(mc.screen))return true;
        if(mc.screen instanceof GuardianInventoryScreen||mc.screen instanceof GuardianCreativeInventoryScreen)return true;
        if(mc.screen!=null&&!(mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)&&!com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.isMenu(mc.screen))return false;
        mc.player.closeContainer();clear();new ArmorOverviewScreen().session().open(1);return true;
    }
    private static boolean shortcut(com.mojang.blaze3d.platform.InputConstants.Key key){
        for(var binding:Minecraft.getInstance().options.keyMappings){String name=binding.getName();
            if((name.equals("key.travelersbackpack.inventory")||name.equals("key.sophisticatedbackpacks.open_backpack"))&&binding.isActiveAndMatches(key))return openFromShortcut();
        }
        return false;
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void worldShortcut(net.neoforged.neoforge.client.event.InputEvent.Key event){
        if(Minecraft.getInstance().screen==null&&event.getAction()==org.lwjgl.glfw.GLFW.GLFW_PRESS)shortcut(com.mojang.blaze3d.platform.InputConstants.getKey(event.getKey(),event.getScanCode()));
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void worldMouseShortcut(net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre event){
        if(Minecraft.getInstance().screen==null&&event.getAction()==org.lwjgl.glfw.GLFW.GLFW_PRESS&&shortcut(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(event.getButton())))event.setCanceled(true);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void backpackShortcut(ScreenEvent.KeyPressed.Pre event){
        if(!com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.typing(event.getScreen())&&shortcut(com.mojang.blaze3d.platform.InputConstants.getKey(event.getKeyCode(),event.getScanCode())))event.setCanceled(true);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void backpackMouseShortcut(ScreenEvent.MouseButtonPressed.Pre event){
        if(!com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.typing(event.getScreen())&&shortcut(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(event.getButton())))event.setCanceled(true);
    }
    private static boolean nativeScreen(net.minecraft.client.gui.screens.Screen screen){
        if(screen==null||returnSession==null)return false;
        String name=screen.getClass().getName();
        String mod=expectedMod!=null?expectedMod:currentEntry==null?null:currentEntry.key.split(":",2)[0];
        return "sophisticatedbackpacks".equals(mod)&&name.startsWith(SB+"client.gui.")
                ||"travelersbackpack".equals(mod)&&name.startsWith(TB+"client.screens.");
    }
    public static void clear(){returnSession=null;expectedMod=null;currentEntry=null;requestedNative=false;}
    private static void back(){var session=returnSession;clear();var mc=Minecraft.getInstance();if(mc.player!=null)mc.player.closeContainer();if(session!=null)session.open(1);}
    // JEI does not call onComplete when a press is released before its drag threshold.
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST,receiveCanceled=true)
    public static void finishGhostDrag(ScreenEvent.MouseButtonReleased.Pre event){
        if(event.getButton()==0&&event.getScreen() instanceof GuardianBackpackScreen screen)screen.endGhostDrag();
    }
    @SubscribeEvent public static void init(ScreenEvent.Init.Post event){
        if(!nativeScreen(event.getScreen()))return;
        var screen=event.getScreen();
        // Outside the native upgrades, tank and scrolling regions; no foreign slot mutation.
        event.addListener(Button.builder(Component.literal("‹ 返回背包"),b->{if(currentEntry!=null)open(currentEntry,returnSession);else back();}).bounds(4,screen.height-42,64,18)
            .tooltip(Tooltip.create(Component.literal("返回守护者物品栏；保留背包自身的全部功能与设置"))).build());
        event.addListener(Button.builder(Component.literal("返回物品栏"),b->back()).bounds(4,screen.height-22,64,18).build());
        expectedMod=null;
    }
    @SubscribeEvent public static void key(ScreenEvent.KeyPressed.Pre event){
        var focused=event.getScreen().getFocused();
        boolean typing=focused instanceof EditBox||focused!=null&&isSophisticatedTextBox(focused.getClass());
        if(nativeScreen(event.getScreen())&&!typing&&ArmorInput.KEY.matches(event.getKeyCode(),event.getScanCode())){back();event.setCanceled(true);}
    }
    private static boolean isSophisticatedTextBox(Class<?> type){for(var c=type;c!=null;c=c.getSuperclass())if(c.getName().equals("net.p3pp3rf1y.sophisticatedcore.client.gui.controls.TextBox"))return true;return false;}
    @SubscribeEvent public static void opening(ScreenEvent.Opening event){
        // A placed bag always belongs to its native screen, including a delayed/failed item-open request.
        if(event.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> container&&com.atlanticpho.destiny2mod.menu.BackpackManagement.placed(container.getMenu())){clear();return;}
        if(returnSession==null)return;
        if(event.getNewScreen() instanceof GuardianBackpackScreen)return;
        if(nativeScreen(event.getNewScreen())){
            if(expectedMod!=null&&!requestedNative&&currentEntry!=null&&event.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen&&screen.getClass().getSimpleName().equals("BackpackScreen")){
                event.setNewScreen(new GuardianBackpackScreen(screen.getMenu(),screen.getTitle(),returnSession,currentEntry));expectedMod=null;
            }
            return;
        }
        if(expectedMod!=null&&System.currentTimeMillis()-requestedAt<4000)return;
        clear();
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        if(expectedMod!=null&&System.currentTimeMillis()-requestedAt>4000){
            var mc=Minecraft.getInstance();if(mc.player!=null)mc.player.displayClientMessage(Component.literal("背包未打开，请检查该 MOD 的装备要求或服务器开启限制。"),false);clear();
        }
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){clear();}
}
