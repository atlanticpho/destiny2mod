package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Owners register only live work at Pre HIGH/NORMAL. Resolve in the same
 * Pre phase before rendering. Never move a resource or its lifetime here. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class RenderUploads {
    public enum Lane { WEAPON, COLLECTION, DYE, ENTITY, MESH }
    private static long meshBytes;
    private static final FrameUploadBudget BUDGET=new FrameUploadBudget(Lane.values().length,
        System::nanoTime,RenderUploads::submitted);
    private RenderUploads(){}
    public static long submitted(){return meshBytes+PreparedTextureUploads.submittedBytes();}
    public static void meshUploaded(long bytes){meshBytes+=bytes;}
    public static void chargeSince(long start,long before){
        BUDGET.charge(System.nanoTime()-start,submitted()-before);
    }
    public static void offer(Lane lane,FrameUploadBudget.Work work){BUDGET.offer(lane.ordinal(),work);}

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void begin(RenderFrameEvent.Pre event){BUDGET.reset();}

    @SubscribeEvent(priority=EventPriority.LOW)
    public static void flush(RenderFrameEvent.Pre event){
        if(!BUDGET.active())return;
        var mc=Minecraft.getInstance();
        int target=mc.options.framerateLimit().get();
        if(mc.options.enableVsync().get()){
            int refresh=mc.getWindow().getRefreshRate();
            if(refresh>0)target=Math.min(target,refresh);
        }
        BUDGET.drain(target);
    }

    public record Stats(long turns,long overruns,long peakNs,long lastBytes,long meshBytes){}
    public static Stats stats(){
        return new Stats(BUDGET.turns(),BUDGET.overruns(),BUDGET.maxFrameNs(),BUDGET.lastBytes(),meshBytes);
    }
}
