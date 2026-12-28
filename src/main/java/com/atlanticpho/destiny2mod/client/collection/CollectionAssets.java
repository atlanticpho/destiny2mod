package com.atlanticpho.destiny2mod.client.collection;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.atlanticpho.destiny2mod.client.render.BlockTexture;

import com.atlanticpho.destiny2mod.collection.CollectionCatalogue;
import com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets;
import com.atlanticpho.destiny2mod.client.render.MeshRenderTypes;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import com.atlanticpho.destiny2mod.client.shader.CollectionDyes;
import com.google.gson.JsonDeserializer;
import com.mojang.blaze3d.platform.NativeImage;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureUploads;
import com.atlanticpho.destiny2mod.client.render.UploadState;
import com.atlanticpho.destiny2mod.client.render.FrameUploadBudget;
import com.atlanticpho.destiny2mod.client.render.RenderUploads;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Vector3f;
import java.util.*;
import com.atlanticpho.destiny2mod.client.ghost.GhostEyeMaterial;

/** CPU data belongs to the resource version. GPU pages are admitted for actual
 * display/entity owners and retained until capacity pressure or version change. */
public final class CollectionAssets extends SimplePreparableReloadListener<CollectionAssets.Prepared> {
    public record Part(ResourceLocation texture,float[][] vertices,int[][] triangles,ResourceLocation emission,boolean eye) implements FixedMesh.TriangleInput {}
    private record SourceModel(Part[] parts,float extent,String kind){}
    public record Layer(ResourceLocation texture,ResourceLocation emission,boolean eye,FixedMesh.Range range){}
    public record Model(FixedMesh.RigidSkin skin,Layer[] layers,FixedMesh.Chart[] fixed,float extent,String kind,float[] boneRadii,Set<ResourceLocation> inputs,Map<String,CollectionDyes.Paint> paint){
        // Rigid vertices are bone-local. A local bounding box has no information
        // about separation between bones once an idle pose is applied.
        public float previewDiameter(GhostNativeAssets.Pose skin,Vector3f center){
            if(skin==null)return extent;
            skin.transforms()[4].getTranslation(center); // core used by GhostWorldPose
            var origin=new Vector3f();
            float radius=0;
            for(int bone=0;bone<boneRadii.length;bone++){
                if(boneRadii[bone]<0)continue;
                var transform=skin.transforms()[bone];
                float offset=transform.getTranslation(origin).distance(center);
                transform.getScale(origin);
                float factor=origin.get(origin.maxComponent());
                radius=Math.max(radius,offset+factor*boneRadii[bone]);
            }
            center.set(center.y,center.z,center.x);
            return 2*radius;
        }
    }
    // GPU textures borrow these pixels. A failed reload may never reach apply.
    private static final java.lang.ref.Cleaner CLEANER=java.lang.ref.Cleaner.create();
    // One lease per generation. An aborted preparation cannot close a live
    // generation's upload source, and the last lease retires both mip sizes.
    private static final class SharedImage implements Runnable {
        final NativeImage image,small;
        private int owners=1;
        SharedImage(NativeImage image,NativeImage small){this.image=image;this.small=small;}
        synchronized boolean retain(){
            if(owners==0)return false;
            owners++;
            return true;
        }
        @Override public synchronized void run(){
            if(--owners==0){image.close();if(small!=null)small.close();}
        }
    }
    private static final class Pixels implements AutoCloseable {
        final SharedImage owned;
        final boolean installed;
        private Pixels(Pixels original){
            owned=original.owned;installed=original.installed;
            image=original.image;small=original.small;blocks=original.blocks;
            cleanup=owned==null?null:CLEANER.register(this,owned);
        }
        static Pixels read(Resource resource,boolean dds,Pixels previous,BlockTexture.Reader reader)throws IOException{
            boolean fixed=com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource);
            if(fixed&&previous!=null&&previous.installed&&(previous.blocks!=null)==dds
                    &&(previous.owned==null||previous.owned.retain()))return new Pixels(previous);
            if(dds)try(var input=resource.open()){
                reader.read(input);
                return new Pixels(reader.prepared(),fixed);
            }
            return new Pixels(NativeImage.read(resource.open()),fixed);
        }
        final NativeImage image,small;
        final com.atlanticpho.destiny2mod.client.render.BlockTexture blocks;
        Pixels(com.atlanticpho.destiny2mod.client.render.BlockTexture blocks,boolean installed){
            this.installed=installed;owned=null;
            this.blocks=blocks;image=small=null;cleanup=null;
        }
        final java.lang.ref.Cleaner.Cleanable cleanup;
        Pixels(NativeImage image,boolean installed){
            this.installed=installed;
            this.image=image;blocks=null;
            int n=0;
            while((Math.max(image.getWidth(),image.getHeight())>>n)>128)n++;
            int level=n;
            NativeImage mip=null;
            try{
                if(level>0){
                    mip=new NativeImage(image.format(),Math.max(1,image.getWidth()>>n),Math.max(1,image.getHeight()>>n),false);
                    image.resizeSubRectTo(0,0,image.getWidth(),image.getHeight(),mip);
                }
            }catch(RuntimeException|Error e){if(mip!=null)mip.close();image.close();throw e;}
            small=mip;
            owned=new SharedImage(image,mip);
            cleanup=CLEANER.register(this,owned);
        }
        long bytes(){return blocks!=null?blocks.size():4L*image.getWidth()*image.getHeight()+(small==null?0:4L*small.getWidth()*small.getHeight());}
        @Override public void close(){if(cleanup!=null)cleanup.clean();}
    }
    private static class Storage extends AbstractTexture {
        @Override public void load(ResourceManager resources){}
        void allocate(NativeImage image){
            TextureUtil.prepareImage(getId(),image.getWidth(),image.getHeight());
        }
        void swap(Storage next){
            int old=id;id=next.id;next.id=old;
        }
    }
    private static final class Page extends Storage {
        final PreparedTextureUploads.Batch transfers=new PreparedTextureUploads.Batch();
        final Storage staging=new Storage();
        void upload(ResourceLocation location,Pixels pixels){
            // Both stores have complete level-zero images. Keep the displayed
            // page unchanged while uploading rows into independent storage.
            if(pixels.blocks!=null){
                pixels.blocks.uploadCollection(getId(),transfers);
                return;
            }
            NativeImage initial=pixels.small==null?pixels.image:pixels.small;
            allocate(initial);
            bind();
            initial.upload(0,0,0,0,0,initial.getWidth(),initial.getHeight(),false,false,false,false);
            if(pixels.small!=null){
                transfers.after(()->staging.allocate(pixels.image));
                transfers.rows(pixels.image,staging.getId(),0,false,false,false);
                transfers.after(()->{
                    swap(staging);
                    staging.releaseId();
                    long freed=4L*pixels.small.getWidth()*pixels.small.getHeight();
                    resident.computeIfPresent(location,(key,size)->size-freed);
                    residentBytes-=freed;
                });
            }
        }
        @Override public void close(){transfers.close();staging.releaseId();}
    }
    // Budget the maximum static mesh footprint alongside the texture which
    // owns it. Reservations do not upload charts for unseen models or Iris.
    private record Source(boolean installed,int vertices){}
    record Prepared(Map<String,Model> models,Map<ResourceLocation,Pixels> images,Map<ResourceLocation,Long> meshBytes,
                    Map<String,Source> sources){
        long reservation(ResourceLocation id){return images.get(id).bytes()+meshBytes.getOrDefault(id,0L);}
    }
    private static volatile Prepared current=new Prepared(Map.of(),Map.of(),Map.of(),Map.of());
    private static final LinkedHashMap<ResourceLocation,Long> resident=new LinkedHashMap<>(16,.75f,true);
    private static Set<String> owners=Set.of();
    private static final Map<ResourceLocation,Page> refining=new LinkedHashMap<>();
    private static Set<ResourceLocation> visible=Set.of();
    public static void advanceUploads(){
        if(refining.isEmpty()||visible.isEmpty())return;
        RenderUploads.offer(RenderUploads.Lane.COLLECTION,CollectionAssets::advanceFrame);
    }
    private static void advanceFrame(FrameUploadBudget budget){
        var it=refining.entrySet().iterator();
        while(it.hasNext()){
            var row=it.next();
            if(!visible.contains(row.getKey()))continue;
            var batch=row.getValue().transfers;
            batch.advanceWithin(budget);
            if(!batch.pending())it.remove();
            if(!budget.more())return;
        }
    }
    private static final long CAPACITY=256L*1024*1024;
    private static long residentBytes;
    public static Model model(String id){return current.models().get(id);}
    static FixedMesh.Chart[] bakeCharts(Part[] parts){
        var charts=new ArrayList<FixedMesh.Chart>();
        int offset=0;
        for(int i=0;i<parts.length;){
            var first=parts[i];
            int end=i+1;
            while(end<parts.length&&first.texture().equals(parts[end].texture())
                &&Objects.equals(first.emission(),parts[end].emission()))end++;
            var mesh=FixedMesh.triangles(parts,i,end);
            charts.add(new FixedMesh.Chart(mesh,first.texture(),first.emission(),offset));
            offset+=mesh.vertexCount();
            i=end;
        }
        return charts.toArray(FixedMesh.Chart[]::new);
    }
    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        var old=current;
        var sources=new HashMap<String,Source>();
        var models=new LinkedHashMap<String,Model>();var images=new LinkedHashMap<ResourceLocation,Pixels>();var gson=ResourceNumbers.arrays(new GsonBuilder())
            .registerTypeAdapter(ResourceLocation.class,(JsonDeserializer<ResourceLocation>)
                (value,type,context)->ResourceLocation.parse(value.getAsString())).create();
        try{
            var dyes=new CollectionDyes(manager);
            for(var entry:CollectionCatalogue.ENTRIES.values()){
                if(entry.model().isEmpty())continue;
                var resource=manager.getResourceOrThrow(ResourceLocation.parse(entry.model()));
                var prior=old.sources().get(entry.id());
                boolean fixed=com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource);
                if(prior!=null&&prior.installed()&&fixed){
                        // Only CPU geometry is borrowed. Every resident chart, dye
                        // binding and texture owner belongs to the new generation.
                        var base=old.models().get(entry.id());
                        var charts=base.fixed()==null?null:Arrays.stream(base.fixed())
                            .map(c->new FixedMesh.Chart(c.geometry(),c.color(),c.emission(),c.firstVertex()))
                            .toArray(FixedMesh.Chart[]::new);
                        models.put(entry.id(),new Model(base.skin(),base.layers(),charts,base.extent(),
                            base.kind(),base.boneRadii(),base.inputs(),dyes.prepare(entry.id(),prior.vertices())));
                        sources.put(entry.id(),prior);
                        continue;
                    }
                SourceModel model;
                try(var reader=resource.openAsReader()){
                    model=gson.fromJson(reader,SourceModel.class);
                }
                if(model.parts()==null||model.parts().length==0||!Float.isFinite(model.extent())||model.extent()<=0)throw new IllegalArgumentException("Invalid collection model "+entry.id());
                float[] radii=new float[model.kind().equals("ghost")?13:0];
                Arrays.fill(radii,-1);
                Set<ResourceLocation> inputs=new LinkedHashSet<>();
                inputs.add(CollectionDyes.SUBSTRATE);
                for(var part:model.parts()){
                    if(part.eye()&&(radii.length==0||part.emission()!=null))throw new IllegalArgumentException("Unexpected eye surface");
                    if(part.eye())inputs.addAll(GhostEyeMaterial.INPUTS);
                    else inputs.add(Objects.requireNonNull(part.texture(),entry.id()));
                    if(part.emission()!=null)inputs.add(part.emission());
                    for(var v:part.vertices()){
                        if(v.length!=(part.eye()?13:9))throw new IllegalArgumentException("Collection vertex stride");
                        if(radii.length>0){
                            int bone=(int)v[8];
                            if(v[8]!=bone||bone<0||bone>=radii.length)throw new IllegalArgumentException("Ghost host bone");
                            radii[bone]=Math.max(radii[bone],Vector3f.length(v[0],v[1],v[2]));
                        }
                    }
                }
                var parts=model.parts();
                boolean rigid=radii.length==0;
                var charts=rigid?bakeCharts(parts):null;
                int offset=Arrays.stream(parts).mapToInt(part->part.vertices().length).sum();
                sources.put(entry.id(),new Source(fixed,offset));
                var skin=rigid?null:new FixedMesh.RigidSkin(parts);
                var layers=new Layer[rigid?0:parts.length];
                for(int i=0,start=0;i<layers.length;i++){
                    var part=parts[i];
                    int length=3*part.triangles().length;
                    layers[i]=new Layer(part.texture(),part.emission(),part.eye(),new FixedMesh.Range(start,length));
                    start+=length;
                }
                models.put(entry.id(),new Model(skin,layers,charts,model.extent(),model.kind(),radii,
                    Collections.unmodifiableSet(inputs),dyes.prepare(entry.id(),offset)));
            }
            var reader=new BlockTexture.Reader();
            for(var model:models.values())for(var location:model.inputs()){
                if(images.containsKey(location))continue;
                ResourceLocation asset=location.equals(CollectionDyes.SUBSTRATE)
                    ?ResourceLocation.parse("destiny2mod:textures/effigy/white.png"):location;
                images.put(location,Pixels.read(manager.getResourceOrThrow(asset),location.getPath().endsWith(".dds"),
                    old.images().get(location),reader));
            }
            var meshBytes=new HashMap<ResourceLocation,Long>();
            for(var model:models.values())if(model.fixed()!=null)
                for(var chart:model.fixed())meshBytes.merge(chart.color(),chart.bytes(),Long::sum);
            return new Prepared(Map.copyOf(models),Map.copyOf(images),Map.copyOf(meshBytes),Map.copyOf(sources));
        }catch(Exception e){
            images.values().forEach(Pixels::close);
            throw new IllegalStateException("Collection resource preparation failed",e);
        }
    }
    @Override protected void apply(Prepared value,ResourceManager manager,ProfilerFiller profiler){
        releaseGpu();
        current.images().values().forEach(Pixels::close);
        current=value;
        activate(owners);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CollectionAssets] models={} images={} decodedBytes={}",
            current.models().size(),current.images().size(),current.images().values().stream().mapToLong(Pixels::bytes).sum());
    }
    public static void releaseGpu(){
        var textures=Minecraft.getInstance().getTextureManager();for(var id:resident.keySet())textures.release(id);
        for(var model:current.models().values())if(model.fixed()!=null)for(var chart:model.fixed())chart.close();
        resident.clear();refining.clear();visible=Set.of();residentBytes=0;
    }
    /** Explicit residency phase, called before publishing a new preview/owner set. */
    public static void activate(Set<String> ids){
        var demand=new LinkedHashSet<ResourceLocation>();
        for(String id:ids){var m=model(id);if(m!=null)demand.addAll(m.inputs());}
        long size=0,missing=0;
        for(var id:demand){
            Long bytes=resident.get(id);
            if(bytes==null){bytes=current.reservation(id);missing+=bytes;}
            size+=bytes;
        }
        long budget=Math.max(CAPACITY,size);
        var textures=Minecraft.getInstance().getTextureManager();
        var iterator=resident.entrySet().iterator();
        boolean evicted=false;
        while(residentBytes+missing>budget&&iterator.hasNext()){
            var row=iterator.next();if(demand.contains(row.getKey()))continue;
            refining.remove(row.getKey());textures.release(row.getKey());residentBytes-=row.getValue();iterator.remove();evicted=true;
        }
        // Retain a vehicle VBO as long as its own chart remains resident.
        // A preview closing or an owner leaving does not evict a warm chart.
        if(evicted)for(var model:current.models().values())if(model.fixed()!=null)
            for(var chart:model.fixed())if(!resident.containsKey(chart.color())&&!demand.contains(chart.color()))chart.close();
        if(missing>0)try(var state=UploadState.textures()){
            for(var id:demand){
                if(resident.containsKey(id))continue;
                var pixels=current.images().get(id);
                var page=new Page();
                try{page.upload(id,pixels);textures.register(id,page);if(page.transfers.pending())refining.put(id,page);}
                catch(RuntimeException|Error failure){page.close();page.releaseId();throw failure;}
                long bytes=current.reservation(id);resident.put(id,bytes);residentBytes+=bytes;
            }
        }
        owners=Set.copyOf(ids);visible=Set.copyOf(demand);
    }
    public static void draw(String id,PoseStack pose,MultiBufferSource buffers,int light,GhostNativeAssets.Pose skin){
        draw(id,pose,buffers,light,skin,0);
    }
    public static boolean fullResolution(String id){
        return model(id).inputs().stream().allMatch(key->resident.containsKey(key)&&!refining.containsKey(key));
    }
    public static void draw(String id,PoseStack pose,MultiBufferSource buffers,int light,GhostNativeAssets.Pose skin,int eyelid){
        var model=model(CollectionCatalogue.base(id));if(model==null)throw new IllegalArgumentException("Uninstalled collection model "+id);
        var paint=model.paint().get(CollectionCatalogue.dye(id));
        if(model.fixed()!=null){
            FixedMesh.drawCharts(model.fixed(),pose.last(),buffers,light,paint==null?null:paint.color(),
                paint==null?null:paint.emission(),paint==null?null:paint.reflected(),CollectionDyes.SUBSTRATE);
            return;
        }
        try(var frame=model.skin().pose(pose.last(),skin==null?null:skin.transforms(),skin==null?null:skin.normals(),false)){
            for(int pass=0;pass<(paint==null?2:3);pass++){
                for(var layer:model.layers()){
                    if(layer.eye()){
                        if(pass==1)frame.eye(buffers.getBuffer(GhostEyeMaterial.TYPE),layer.range(),eyelid);
                        continue;
                    }
                    if(pass==1&&layer.emission()==null)continue;
                    var type=switch(pass){
                        case 0 -> MeshRenderTypes.entityCutoutTriangles(layer.texture());
                        case 1 -> MeshRenderTypes.emissiveTriangles(layer.emission());
                        default -> MeshRenderTypes.entityTranslucentTriangles(CollectionDyes.SUBSTRATE);
                    };
                    var palette=paint==null?null:pass==0?paint.color():pass==1?paint.emission():paint.reflected();
                    frame.emit(buffers.getBuffer(type),palette,0,-1,OverlayTexture.NO_OVERLAY,pass==1?0xf000f0:light,layer.range());
                }
            }
        }
    }
}
