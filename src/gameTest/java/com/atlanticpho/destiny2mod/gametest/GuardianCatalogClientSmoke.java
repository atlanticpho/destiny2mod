package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.GuardianSkillCatalogScreen;
import java.nio.file.Files;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Isolated, opt-in real client GUI capture. No world or animation acceptance. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianCatalogClientSmoke {
    private static boolean started,finished;
    private static int stage,frames,startup;
    private static final ArrayList<String> captures=new ArrayList<>();
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.guardianCatalogSmoke")||finished)return;
        var mc=Minecraft.getInstance();
        try{
            if(++startup>6000)throw new IllegalStateException("Catalogue smoke startup timeout");
            if(mc.getOverlay()!=null)return;
            if(!started){
                if(mc.screen==null)return;
                Destiny2Mod.LOGGER.info("[GuardianCatalogSmoke] startup screen {}",mc.screen.getClass().getName());
                mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);
                mc.setScreen(new GuardianSkillCatalogScreen(null));started=true;
            }
            if(!(mc.screen instanceof GuardianSkillCatalogScreen screen))throw new IllegalStateException("Catalogue screen unexpectedly closed");
            if(frames++==0){
                int cls=stage<12?stage/4:2,element=stage%4;
                screen.mouseClicked(22+cls*80,64,0);screen.mouseClicked(20+element*((screen.width-32)/4),39,0);
                if(stage>=12){
                    screen.mouseClicked(20+6*((screen.width-32)/7),89,0);
                    screen.mouseScrolled(20,140,0,-20);
                }
            }
            if(frames<12)return;
            String name=String.format("catalog-%02d.png",stage);
            var dir=mc.gameDirectory.toPath().resolve("screenshots");Files.createDirectories(dir);
            try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(dir.resolve(name));}
            captures.add(name);frames=0;
            if(++stage==16){
                Files.writeString(mc.gameDirectory.toPath().resolve("catalog-smoke.json"),
                    new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(java.util.Map.of(
                        "passed",true,"captures",captures,"scope","12 branch super pages and 4 fragment scroll pages",
                        "world_started",false,"skill_animation_verified",false,"multiplayer_verified",false)));
                Destiny2Mod.LOGGER.info("[GuardianCatalogSmoke] PASS 16 real client page captures");finished=true;mc.stop();
            }
        }catch(Throwable e){finished=true;Destiny2Mod.LOGGER.error("[GuardianCatalogSmoke] FAIL",e);mc.stop();}
    }
}
