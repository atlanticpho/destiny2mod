package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation;
import com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.MaterialSet;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.Request;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.opengl.*;
import java.util.*;

/** Render-thread ownership of synthesised sets only. Factory sources and per-view
 * MRTs have independent owners. Their allocations also reduce driver headroom. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class DyeResidency {
    private DyeResidency(){}
    private static final long MIB=1L<<20;
    private record Allocation(MaterialSet owner,long bytes){}
    private static final Map<ResourceLocation,Allocation> resident=new LinkedHashMap<>(16,.75f,true);
    private static final Set<Request> used=new HashSet<>();
    private static long bytes,reservation,evictions,budget,available=-1,lastSample;
    private static boolean pressure,dirty;
    private static String sensor="unknown";
    private static final long cap=Math.clamp(Long.getLong("destiny2mod.dyeBudgetMiB",Long.MAX_VALUE),0,Long.MAX_VALUE/MIB)*MIB;

    public static Map<String,Object> snapshot(){
        return Map.of("resident",bytes,"reserved",reservation,"budget",budget,"available",available,
            "sets",resident.size(),"evictions",evictions,"sensor",sensor,"over",Math.max(0,bytes+reservation-budget));
    }
    static void use(MaterialSet set){
        if(set!=null&&resident.get(set.color())!=null)used.add(set.key().request());
    }
    static void published(MaterialSet set,long size){
        var previous=resident.put(set.color(),new Allocation(set,size));
        if(previous!=null&&previous.owner()!=set)SkinApplier.releasePlates(previous.owner());
        bytes+=size-(previous==null?0:previous.bytes());
        use(set);dirty=true;
    }
    static void removed(MaterialSet set){
        var entry=resident.get(set.color());
        if(entry==null||entry.owner()!=set)return;
        SkinApplier.releasePlates(set);
        resident.remove(set.color());bytes-=entry.bytes();
        ArmorDyes.unbind(set.key().request());
    }
    static void reserve(long incoming){
        reservation=incoming;
        dirty=true;
        if(incoming>0)sample();
    }
    /** A soft share of currently usable memory, not a limit on rendering. NVX
     * and ATI counters are KiB, not an accurate per-process allocation total.
     * Unknown devices get a bounded spare cache. No memory queries in draw. */
    private static void sample(){
        lastSample=System.nanoTime();
        var gl=GL.getCapabilities();
        long free=-1;
        if(gl.GL_NVX_gpu_memory_info){
            free=1024L*GL11.glGetInteger(NVXGPUMemoryInfo.GL_GPU_MEMORY_INFO_CURRENT_AVAILABLE_VIDMEM_NVX);
            sensor="NVX";
        }else if(gl.GL_ATI_meminfo){
            int[] values=new int[4];
            GL11.glGetIntegerv(ATIMeminfo.GL_TEXTURE_FREE_MEMORY_ATI,values);
            free=1024L*values[0];sensor="ATI";
        }
        available=free;
        // Leave at least a quarter of the observed pool to other allocations.
        // One quarter for dyes normally, less when other workloads grow.
        long pool=bytes+Math.max(0,free);
        long share=free<0?512*MIB:Math.min(pool/4,Math.max(0,pool-Math.max(512*MIB,pool/4)));
        budget=Math.min(cap,share);
        pressure=bytes+reservation>budget;
        dirty=true;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void end(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.getOverlay()!=null)return;
        // During transfer the provisional allocation is already reserved.
        // A mid-upload query would count the same bytes against headroom twice.
        if(reservation==0&&!resident.isEmpty()&&System.nanoTime()-lastSample>=1_000_000_000L)sample();
        if(pressure||dirty)trim();

    }
    private static void trim(){
        dirty=false;
        pressure=bytes+reservation>budget;
        if(!pressure)return;
        for(var entry:resident.values()){
            var material=entry.owner();
            var request=material.key().request();
            if(ArmorDyes.worn(request)||used.contains(request)||WeaponResourcePreparation.usesDye(request))continue;
            // At most one retirement per preparation turn. Drop borrowers first.
            SourceOpaquePbrAtlas.retireSource(material.color());
            WeaponResourcePreparation.retireDye(request);
            ClientSkinManager.discard(material);
            evictions++;
            pressure=bytes+reservation>budget;
            break;
        }
    }
    @SubscribeEvent(priority=EventPriority.NORMAL)
    public static void frame(RenderFrameEvent.Pre event){
        if(Minecraft.getInstance().getOverlay()!=null)return;
        used.clear();
        SkinApplier.advanceUploads();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        used.clear();dirty=true;
    }
    static void reset(){
        SkinApplier.cancelUploads();
        resident.values().forEach(entry->SkinApplier.releasePlates(entry.owner()));
        resident.clear();used.clear();bytes=reservation=budget=lastSample=evictions=0;
        available=-1;sensor="unknown";
        pressure=dirty=false;
    }
}
