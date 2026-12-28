package com.atlanticpho.destiny2mod.client.input;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.client.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ArmorInput {
    public static final KeyMapping KEY=new KeyMapping("key.destiny2mod.armor",GLFW.GLFW_KEY_H,"key.categories.destiny2mod");
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();while(KEY.consumeClick())if(mc.player!=null && mc.screen==null)mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen());
    }
}
