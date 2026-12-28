package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.render.AdsReticleMotion;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import java.nio.file.*;
import java.lang.management.ManagementFactory;

/** Records actual stationary ADS frames, including stalls, without filtering poses. */
final class NativeIdleMotionSmoke {
    private static final JsonArray frames=new JsonArray();
    private static long previous;
    private static JsonObject pending;
    static void tick(Minecraft mc,int tick) {
        if(tick==90)IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(true);
        if(tick==125)FirstPersonRenderGunEvent.posedModelProbe=model->{
            var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow();
            var runner=display.getAnimationStateMachine().getAnimationController().getAnimation(0);
            while(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
            var node=model.getNode("native_4a0810c4");if(node==null)node=model.getRootNode();var q=node.additionalQuaternion;
            var row=new JsonObject();row.addProperty("phase",runner.getProgressNs()/1e9);
            row.addProperty("clip",runner.getAnimation().name);
            var pose=new JsonArray();for(float v:new float[]{node.offsetX,node.offsetY,node.offsetZ,q.x,q.y,q.z,q.w})pose.add(v);
            row.add("root",pose);pending=row;
        };
        if(tick==355) {
            FirstPersonRenderGunEvent.posedModelProbe=null;
            if(frames.size()<100)throw new AssertionError("Too few stationary ADS frames: "+frames.size());
            try {
                var report=new JsonObject();report.addProperty("weapon",System.getProperty("destiny2mod.sourceSmokeWeapon"));
                report.add("frames",frames);var gc=new JsonArray();
                for(var bean:ManagementFactory.getGarbageCollectorMXBeans()){
                    var row=new JsonObject();row.addProperty("name",bean.getName());row.addProperty("count",bean.getCollectionCount());row.addProperty("millis",bean.getCollectionTime());gc.add(row);
                }
                report.add("gc",gc);
                var out=Path.of("idle-motion-"+System.getProperty("destiny2mod.sourceSmokeWeapon")+".json");
                Files.writeString(out,new GsonBuilder().setPrettyPrinting().create().toJson(report));
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] IDLE_MOTION_CAPTURE {} frames={}",out,frames.size());
            }catch(Exception e){throw new AssertionError(e);}
            mc.stop();
        }
    }
    static void frame(Minecraft mc) {
        if(pending==null)return;long now=System.nanoTime();
        pending.addProperty("nanos",now);pending.addProperty("frame_ms",previous==0?0:(now-previous)/1e6);previous=now;
        var offset=AdsReticleMotion.offset(1);
        if(offset!=null){pending.addProperty("x",offset.x*mc.getWindow().getGuiScaledWidth()*.5);pending.addProperty("y",-offset.y*mc.getWindow().getGuiScaledHeight()*.5);}
        pending.addProperty("used_heap",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());
        frames.add(pending);pending=null;
    }
}
