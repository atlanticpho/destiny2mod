package com.atlanticpho.destiny2mod.client.sanctuary;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcRegistry;
import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Immutable 30 Hz actions. No clip decoding or texture registration on the render path. */
@EventBusSubscriber(modid=Destiny2Mod.MODID, value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
public final class NpcActionAssets extends SimplePreparableReloadListener<NpcActionAssets.Prepared> {
    record Mesh(RenderType type, FixedMesh geometry) {}
    record Prop(Mesh mesh, int start, int frames, int variant, float[] transforms) {}
    record Clip(String id, float event, float unlock, int frames, float[] poses, Prop[] props) {
        float duration() { return (frames-1)/30f; }
    }
    record Branch(String sequence, float rise, float fall, float reenter, float timeout,
                  Clip[] idle, Clip[] aware, Clip[] enter, Clip[] exit, Clip[] shop) {}
    record Rig(String[] names, Branch[] branches) {}
    record Prepared(Map<String,Rig> rigs, PreparedTextureImages.Batch images, Set<ResourceLocation> textures) {}
    private static Map<String,Rig> current=Map.of();
    static Rig get(String id) { return current.get(id); }

    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new NpcActionAssets());
    }
    private static int count(DataInputStream in,int min,int max) throws IOException {
        int n=in.readInt();
        if(n<min || n>max) throw new IOException("Invalid NPC action field "+n);
        return n;
    }
    private static float[] samples(DataInputStream in,int frames,int stride) throws IOException {
        float[] data=new float[frames*stride];
        for(int i=0;i<data.length;i++) data[i]=in.readFloat();
        return data;
    }
    private static Clip[] group(DataInputStream in,Clip[] clips,boolean optional) throws IOException {
        Clip[] result=new Clip[count(in,optional?0:1,clips.length)];
        for(int i=0;i<result.length;i++) {
            Clip clip=clips[count(in,0,clips.length-1)];
            result[i]=clip;
        }
        return result;
    }
    private static Rig read(DataInputStream in, Set<ResourceLocation> textures) throws IOException {
        in.readInt(); // NPC2 header
        String[] names=new String[count(in,16,16)];
        for(int i=0;i<names.length;i++) names[i]=in.readUTF();
        Mesh[] meshes=new Mesh[count(in,0,16)];
        for(int i=0;i<meshes.length;i++) {
            var id=NpcTextures.texture("prop_"+in.readUTF());
            textures.add(id);
            int size=count(in,3,120000);
            if(size%3!=0) throw new IOException("Bad prop mesh");
            meshes[i]=new Mesh(RenderType.entityCutoutNoCull(id),FixedMesh.prop(samples(in,size,9)));
        }
        Branch[] branches=new Branch[count(in,1,8)];
        for(int b=0;b<branches.length;b++) {
            String key=in.readUTF();
            float rise=in.readFloat(),fall=in.readFloat(),reenter=in.readFloat(),timeout=in.readFloat();
            Clip[] clips=new Clip[count(in,1,128)];
            for(int i=0;i<clips.length;i++) {
                String tag=in.readUTF();
                float event=in.readFloat(),unlock=in.readFloat();
                int frames=count(in,2,3600);
                float[] poses=samples(in,frames,3+4*names.length);
                Prop[] props=new Prop[count(in,0,32)];
                for(int s=0;s<props.length;s++) {
                    Mesh mesh=meshes[count(in,0,meshes.length-1)];
                    int start=count(in,0,frames-1),len=count(in,1,frames-start),variant=count(in,0,5);
                    props[s]=new Prop(mesh,start,len,variant,samples(in,len,7));
                }
                clips[i]=new Clip(tag,event,unlock,frames,poses,props);
            }
            branches[b]=new Branch(key,rise,fall,reenter,timeout,group(in,clips,false),group(in,clips,false),
                    group(in,clips,false),group(in,clips,false),group(in,clips,true));
        }
        return new Rig(names,branches);
    }
    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler) {
        var textures=new HashSet<ResourceLocation>();
        var rigs=new HashMap<String,Rig>();
        for(String name:SanctuaryNpcRegistry.IDS) {
            var key=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"sanctuary/actions/"+name+".bin");
            try(var in=new DataInputStream(new BufferedInputStream(manager.getResourceOrThrow(key).open()))) {
                rigs.put(name,read(in,textures));
            } catch(IOException e) { throw new UncheckedIOException("Reading "+key,e); }
        }
        return new Prepared(Map.copyOf(rigs),PreparedTextureImages.preparePending(manager,null,
                textures.toArray(ResourceLocation[]::new)).stageForReset(),Set.copyOf(textures));
    }
    @Override protected void apply(Prepared data,ResourceManager manager,ProfilerFiller profiler) {
        data.images.finishReset();
        try(var images=data.images; var scope=images.bind()) {
            for(var key:data.textures) Minecraft.getInstance().getTextureManager().getTexture(key);
        }
        current=data.rigs;
        NpcPerformance.reset();
        Destiny2Mod.LOGGER.info("[NPC actions] loaded {} performers, {} prop textures",current.size(),data.textures.size());
    }
}
