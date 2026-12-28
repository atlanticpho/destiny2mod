package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.gui.ArmorWorkshopScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class EquipmentPolicySmoke {
    private static int ticks,phase,started;private static volatile boolean ready,done;private static volatile String failure;
    private static ItemStack original;private static ArmorWorkshopScreen screen;
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static Button button(String label){return Minecraft.getInstance().screen.children().stream().filter(w->w instanceof Button b&&b.getMessage().getString().equals(label)).map(w->(Button)w).findFirst().orElseThrow();}
    private static void next(int value){phase=value;started=ticks;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.equipmentPolicySmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.screen.onClose();
        if(++ticks>1100)failure="timeout at phase "+phase;
        if(failure!=null){Destiny2Mod.LOGGER.error("[EquipmentPolicySmoke] FAIL {}",failure);mc.stop();return;}
        if(mc.player==null||mc.getSingleplayerServer()==null)return;
        try{
            if(phase==0){mc.options.guiScale().set(2);mc.resizeDisplay();mc.getToasts().clear();mc.setScreen(null);
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{
                    var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);original=ArmorEquipment.get(player,ArmorSlot.HEAD).copy();
                    var armor=ArmorItems.create("brave_titan",ArmorSlot.HEAD,2,215,new java.util.Random(3));
                    armor.enchant(player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.RESPIRATION),3);
                    armor.enchant(player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.AQUA_AFFINITY),1);
                    ArmorEquipment.set(player,ArmorSlot.HEAD,armor);player.inventoryMenu.broadcastChanges();ready=true;
                }catch(Throwable e){failure=e.toString();}});next(1);
            }else if(phase==1&&ready&&ticks-started>25){screen=new ArmorWorkshopScreen(null,ArmorSlot.HEAD.ordinal());mc.setScreen(screen);next(2);
            }else if(phase==2&&ticks-started>30){check(mc.screen==screen,"armor screen open");button("附魔").onPress();check(button("装备模组")!=null,"enchantment tab");next(3);
            }else if(phase==3&&ticks-started>15){Screenshot.grab(mc.gameDirectory,"equipment-enchantments.png",mc.getMainRenderTarget(),m->{});mc.options.guiScale().set(3);mc.resizeDisplay();next(4);
            }else if(phase==4&&ticks-started>15){Screenshot.grab(mc.gameDirectory,"equipment-enchantments-compact.png",mc.getMainRenderTarget(),m->{});button("装备模组").onPress();check(button("附魔")!=null,"return to mods");mc.screen.onClose();
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);check(ArmorEquipment.get(player,ArmorSlot.HEAD).getTagEnchantments().size()==2,"view changed enchantments");ArmorEquipment.set(player,ArmorSlot.HEAD,original);player.inventoryMenu.broadcastChanges();done=true;}catch(Throwable e){failure=e.toString();}});next(5);
            }else if(phase==5&&done){Destiny2Mod.LOGGER.info("[EquipmentPolicySmoke] PASS actual armor enchantment snapshot, tab round trip, no mutation, GUI scales 2/3");mc.stop();}
        }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[EquipmentPolicySmoke] failed",e);}
    }
}
