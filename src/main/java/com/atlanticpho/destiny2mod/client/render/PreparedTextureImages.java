package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.lang.ref.Cleaner;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** One CPU preparation transaction for actual SimpleTexture consumers. The
 * original MC image includes its PNG codec, metadata and IOException result;
 * original SimpleTexture.load keeps all upload and successful image ownership. */
public final class PreparedTextureImages {
    private static final ThreadLocal<Scope> CURRENT=new ThreadLocal<>();
    private PreparedTextureImages(){}

    public static Scope prepare(ResourceManager resources,Executor executor,ResourceLocation... locations){
        var scope=new Scope(resources);
        scope.prepare(executor,locations);
        return scope;
    }
    /** Detached CPU ownership. Preparing a batch does not install a thread-local
     * reader or borrow an image from an unrelated short-lived scope. */
    public static Batch prepareBatch(ResourceManager resources,Executor executor,ResourceLocation... locations){
        var batch=new Batch(resources);
        batch.prepare(executor,locations);
        return batch;
    }
    /**
     * For reload-owned, not-yet-uploaded surfaces only. The next version can
     * share an unclaimed pixel allocation. It always gets its own metadata,
     * handoff and retirement. No TextureManager/GL objects are shared here.
     */
    public static Batch preparePending(ResourceManager resources,Batch previous,ResourceLocation... locations){
        var batch=new Batch(resources);
        try{
            for(var id:locations){
                if(batch.images.containsKey(id))continue;
                var old=previous==null?null:previous.pixels(id);
                var image=new Image(resources,id,old);
                batch.images.put(id,image);
            }
            return batch;
        }catch(RuntimeException|Error failure){
            batch.close();
            throw failure;
        }
    }

    // Reload listeners receive the pack set, while TextureManager keeps the
    // reloadable facade. Snapshot the actual owner at preparation, including
    // when the caller only has the facade. Never match a different generation.
    private static ResourceManager generation(ResourceManager manager){
        return manager instanceof com.atlanticpho.destiny2mod.mixin.client.ActiveResourcePackAccess facade
                ?facade.destiny2mod$activePacks():manager;
    }

    // TextureManager resets already registered SimpleTextures before the
    // display listeners apply. Only transport unclaimed images across that
    // barrier. A cancelled preparation must not retain either pack or batch.
    private static final Map<ResourceManager,Map<ResourceLocation,java.lang.ref.WeakReference<Batch>>> resets
            = new java.util.WeakHashMap<>();

    public static void stageResets(ResourceManager resources,Map<ResourceLocation,Batch> batches){
        synchronized(resets){
            var staged=resets.computeIfAbsent(generation(resources),ignored->new java.util.HashMap<>());
            batches.forEach((id,batch)->staged.put(id,new java.lang.ref.WeakReference<>(batch)));
        }
    }

    public static void finishResets(ResourceManager resources,Map<ResourceLocation,Batch> batches){
        synchronized(resets){
            var owner=generation(resources);
            var staged=resets.get(owner);
            if(staged!=null){
                batches.forEach((id,batch)->{
                    var ref=staged.get(id);
                    if(ref!=null&&ref.get()==batch)staged.remove(id);
                });
                if(staged.isEmpty())resets.remove(owner);
            }
        }
        var textures=net.minecraft.client.Minecraft.getInstance().getTextureManager();
        batches.entrySet().removeIf(entry->{
            var id=entry.getKey();var batch=entry.getValue();
            var installed=textures.getTexture(id,null);
            if(installed==null||installed.getClass()!=SimpleTexture.class)return false;
            // Keep separate Iris companions available until their own handoff.
            // A registered base image has no subsequent CPU consumer.
            if(!batch.discardRegistered(id))return false;
            batch.close();return true;
        });
    }

    /** Null leaves the original SimpleTexture image reader in control. */
    public static Object take(ResourceManager resources,ResourceLocation location){
        var image=find(resources,location);
        return image==null?null:image.take();
    }

    public static boolean loadModel(ResourceManager resources,ResourceLocation location,
                                    java.util.function.IntSupplier name,java.util.function.IntPredicate active,java.util.function.BooleanSupplier registered){
        if(!location.getNamespace().equals("destiny2mod")||!location.getPath().startsWith("textures/"))return false;
        var image=find(resources,location);
        if(image==null||image.pixels==null)return false;
        var blocks=image.pixels.blocks;
        if(blocks==null||!image.claim())return false;
        try{
            var meta=(TextureMetadataSection)image.ready.join().image();
            boolean blur=meta!=null&&meta.isBlur(),clamp=meta!=null&&meta.isClamp();
            if(com.mojang.blaze3d.systems.RenderSystem.isOnRenderThreadOrInit()){
                int texture=name.getAsInt();
                var batch=PreparedTextureUploads.current();
                if(batch==null)blocks.install(texture,blur,clamp);
                else batch.model(blocks,texture,blur,clamp,()->active.test(texture));
            }else{
                var pack=generation(resources);
                com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(()->{
                if(generation(net.minecraft.client.Minecraft.getInstance().getResourceManager())==pack&&registered.getAsBoolean())
                        blocks.install(name.getAsInt(),blur,clamp);
                });
            }
            image.handedOff=true;
            return true;
        }finally{image.lease.clean();}
    }

    private static Image find(ResourceManager resources,ResourceLocation location){
        for(var scope=CURRENT.get();scope!=null;scope=scope.previous){
            if(scope.resources!=generation(resources))continue;
            var image=scope.images.get(location);
            // The nearest matching request owns the read even when consumed.
            // Do not steal a different pending image through a claimed child.
            if(image!=null)return image;
        }
        Batch batch;
        synchronized(resets){
            var staged=resets.get(generation(resources));
            var ref=staged==null?null:staged.get(location);
            batch=ref==null?null:ref.get();
        }
        if(batch==null&&location.getNamespace().equals("destiny2mod")&&location.getPath().startsWith("textures/skill_meshes/"))
            batch=NativeSkillMeshAssets.pendingColor(location);
        return batch==null?null:batch.takeForReset(resources,location);
    }

    /** A finite set of submitted reads, owned by the caller's actual demand.
     * Binding is temporary; retirement does not wait for a pending decoder. */
    public static final class Batch implements AutoCloseable {
        private ResourceManager resources;
        private Map<ResourceLocation,Image> images=new LinkedHashMap<>();
        private final CompletableFuture<Void> retired=new CompletableFuture<>();
        private boolean closed;
        private Batch(ResourceManager resources){this.resources=generation(resources);}
        private void prepare(Executor executor,ResourceLocation[] locations){
            try{
                for(var location:locations)if(!images.containsKey(location))
                    images.put(location,new Image(resources,location,executor));
            }catch(RuntimeException|Error failure){
                try{close();}catch(RuntimeException|Error cleanup){failure.addSuppressed(cleanup);}
                throw failure;
            }
        }
        /** Completion is not success: the original consumer still receives an
         * IOException image or the exact original unchecked failure. */
        private synchronized Pixels pixels(ResourceLocation id){
            var image=images.get(id);
            return image==null?null:image.pixels;
        }
        private synchronized Image takeForReset(ResourceManager manager,ResourceLocation id){
            if(closed||resources!=generation(manager))return null;
            return images.get(id);
        }
        // Multi-surface owners (props, vehicles) bind a single batch. Join
        // the same reload barrier without installing any unused GL textures.
        public Batch stageForReset(){
            synchronized(resets){
                var staged=resets.computeIfAbsent(resources,ignored->new java.util.HashMap<>());
                var ref=new java.lang.ref.WeakReference<>(this);
                for(var id:images.keySet())staged.put(id,ref);
            }
            return this;
        }
        public void finishReset(){
            var manager=net.minecraft.client.Minecraft.getInstance().getTextureManager();
            synchronized(resets){
                var staged=resets.get(resources);
                if(staged!=null){
                    for(var id:images.keySet()){
                        var ref=staged.get(id);
                        if(ref!=null&&ref.get()==this)staged.remove(id);
                    }
                    if(staged.isEmpty())resets.remove(resources);
                }
            }
            for(var id:new ArrayList<>(images.keySet())){
                var installed=manager.getTexture(id,null);
                if(installed!=null&&installed.getClass()==SimpleTexture.class)discardRegistered(id);
            }
        }
        private synchronized boolean discardRegistered(ResourceLocation id){
            var image=images.remove(id);
            if(image!=null)image.discard();
            return images.isEmpty();
        }
        public synchronized boolean ready(){
            for(var image:images.values())if(!image.ready.isDone())return false;
            return true;
        }
        public Scope bind(){
            synchronized(this){
                if(closed)throw new IllegalStateException("Image preparation batch is closed");
                var scope=new Scope(resources,images);
                CURRENT.set(scope);
                return scope;
            }
        }
        /** Observes disposal of unused images, including cleanup failures.
         * Images already handed to MC are outside this retirement boundary. */
        public CompletionStage<Void> retirement(){return retired;}
        @Override public void close(){
            synchronized(this){
                if(closed)return;
                closed=true;
                resources=null;
            }
            var disposal=new CompletableFuture<?>[images.size()];
            int index=0;
            for(var image:images.values())disposal[index++]=image.retire();
            CompletableFuture.allOf(disposal).whenComplete((ignored,failure)->{
                // Keep pending submissions observable through ready() until
                // their decoders actually retire. Do not retain the results.
                synchronized(this){images=Map.of();}
                if(failure==null)retired.complete(null);else retired.completeExceptionally(failure);
            });
        }
    }

    public static final class Scope implements AutoCloseable {
        private final Scope previous;
        private final ResourceManager resources;
        private Map<ResourceLocation,Image> images;
        private ArrayList<Image> owned;
        private boolean closed;
        private Scope(ResourceManager resources){
            this(generation(resources),new LinkedHashMap<>());
            owned=new ArrayList<>();
        }
        // Binding an upload does not copy every image slot into each consumer.
        // Only request() owns additional reads and needs a mutable local map.
        private Scope(ResourceManager resources,Map<ResourceLocation,Image> images){
            this.resources=resources;this.images=images;previous=CURRENT.get();
        }
        private Image preparedBefore(ResourceLocation location){
            for(var parent=previous;parent!=null;parent=parent.previous){
                if(parent.resources!=resources)continue;
                var image=parent.images.get(location);if(image!=null)return image.claimed?null:image;
            }
            return null;
        }
        private void prepare(Executor executor,ResourceLocation[] locations){
            try{request(executor,locations);}
            catch(RuntimeException|Error failure){closed=true;throw failure;}
            CURRENT.set(this);
        }
        /** Add only this owner's actual pending reads. It can be below a
         * temporary Iris child; adding work never changes the active scope. */
        public void request(Executor executor,ResourceLocation... locations){
            if(closed)throw new IllegalStateException("Image preparation scope is closed");
            if(owned==null){
                images=new LinkedHashMap<>(images);
                owned=new ArrayList<>();
            }
            int firstOwned=owned.size();var replaced=new LinkedHashMap<ResourceLocation,Image>();
            try{
                for(var location:locations){
                    var current=images.get(location);
                    if(current!=null&&!current.claimed)continue;
                    replaced.putIfAbsent(location,current);
                    var image=preparedBefore(location);
                    if(image==null){image=new Image(resources,location,executor);owned.add(image);}
                    images.put(location,image);
                }
            }catch(RuntimeException|Error failure){
                try{discard(owned.subList(firstOwned,owned.size()));}
                catch(RuntimeException|Error cleanup){failure.addSuppressed(cleanup);}
                finally{
                    owned.subList(firstOwned,owned.size()).clear();
                    replaced.forEach((location,image)->{if(image==null)images.remove(location);else images.put(location,image);});
                }
                throw failure;
            }
        }
        /** Observation for the actual material owner, without exposing pixels. */
        public boolean handedOff(ResourceLocation location){
            var image=images.get(location);return image!=null&&image.handedOff;
        }
        @Override public void close(){
            if(closed)return;closed=true;
            try{discardOwned();}
            finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
        }
        private void discardOwned(){if(owned!=null)discard(owned);}
        private static void discard(java.util.List<Image> images){
            Throwable failed=null;
            for(var image:images){
                try{image.discard();}
                catch(RuntimeException|Error failure){if(failed==null)failed=failure;else failed.addSuppressed(failure);}
            }
            if(failed instanceof RuntimeException runtime)throw runtime;
            if(failed instanceof Error error)throw error;
        }
    }
    static Cleaner imageCleaner(){return Pixels.CLEANER;}
    private static final class Pixels {
        // Normal retirement is explicit. An aborted reload may never reach apply.
        static final Cleaner CLEANER=Cleaner.create();
        final boolean installed;
        private NativeImage data;
        private PendingRgba pending;
        private volatile ModelBlocks blocks;
        Pixels(ModelBlocks blocks){this.installed=false;this.blocks=blocks;}
        private int owners=1;

        Pixels(net.minecraft.server.packs.resources.Resource resource)throws IOException{
            // NativeImage consumes and closes the stream, including on decode failure.
            var image=NativeImage.read(resource.open());
            try{
                pending=PendingRgba.prepareForManager(image);
                if(pending==null)data=image;
            }finally{if(data==null)image.close();}
            installed=ModelBlocks.installed(resource);
        }
        synchronized boolean retain(ModelBlocks model){
            if(blocks!=model||(model==null&&(!installed||data==null&&pending==null)))return false;
            owners++;
            return true;
        }
        synchronized NativeImage transfer(){
            if(pending!=null)return pending.transfer();
            if(owners==1){
                var result=data;
                data=null;
                return result;
            }
            // A render request raced with preparation of the other version.
            // MC takes ownership and closes its upload, so it needs a private image.
            var copy=new NativeImage(data.format(),data.getWidth(),data.getHeight(),false);
            try{copy.copyFrom(data);return copy;}
            catch(RuntimeException|Error failure){copy.close();throw failure;}
        }
        synchronized void release(){
            if(--owners!=0)return;
            blocks=null;
            if(data!=null){data.close();data=null;}
            if(pending!=null){pending.close();pending=null;}
        }
    }

    private static final class Image {
        private final CompletableFuture<Decoded> ready;
        private volatile boolean claimed,handedOff;
        private final Pixels pixels;
        private final Cleaner.Cleanable lease;
        private Image(ResourceManager resources,ResourceLocation id,Pixels previous){
            Pixels pending=null;
            Decoded decoded;
            try{
                var binding=ModelBlocks.builtIn(resources,id);
                TextureMetadataSection metadata;
                if(binding!=null){
                    metadata=ModelBlocks.metadata(resources,id,null);
                    var blocks=binding.prepare(resources);
                    pending=previous!=null&&previous.retain(blocks)?previous:new Pixels(blocks);
                }else{
                    var resource=resources.getResourceOrThrow(id);
                    metadata=ModelBlocks.metadata(resources,id,resource);
                    pending=previous!=null&&ModelBlocks.installed(resource)&&previous.retain(null)?previous:new Pixels(resource);
                }
                decoded=new Decoded(metadata,null);
            }catch(IOException error){decoded=new Decoded(ImageAccess.failed(error),null);}
            pixels=pending;
            lease=pixels==null?null:Pixels.CLEANER.register(this,pixels::release);
            ready=CompletableFuture.completedFuture(decoded);
        }
        private Image(ResourceManager resources,ResourceLocation location,Executor executor){
            pixels=null;lease=null;
            ready=CompletableFuture.supplyAsync(()->{
                try{return new Decoded(ImageAccess.loadImage(resources,location),null);}
                catch(RuntimeException|Error failure){return new Decoded(null,failure);}
            },executor);
        }
        private synchronized boolean claim(){
            if(claimed)return false;
            claimed=true;return true;
        }
        private Object take(){
            if(!claim())return null;
            var decoded=ready.join();
            if(decoded.failure() instanceof RuntimeException runtime)throw runtime;
            if(decoded.failure() instanceof Error error)throw error;
            if(pixels!=null){
                try{
                    var image=ImageAccess.wrap((TextureMetadataSection)decoded.image(),pixels.transfer());
                    handedOff=true;
                    return image;
                }finally{lease.clean();}
            }
            handedOff=true;return decoded.image();
        }
        private void discard(){
            if(!claim())return;
            if(lease!=null){lease.clean();return;}
            // A decode never requested by the original consumer has no error
            // to surface. Release its image while preserving any caller error.
            var decoded=ready.join();
            if(decoded.image()!=null)ImageAccess.closeImage(decoded.image());
        }
        private CompletableFuture<Void> retire(){
            if(!claim())return CompletableFuture.completedFuture(null);
            if(lease!=null){lease.clean();return CompletableFuture.completedFuture(null);}
            return ready.thenAccept(decoded->{if(decoded.image()!=null)ImageAccess.closeImage(decoded.image());});
        }
    }
    private record Decoded(Object image,Throwable failure){}
    /** Protected MC type access; never instantiated and never creates a GL ID. */
    private static final class ImageAccess extends SimpleTexture {
        private ImageAccess(ResourceLocation location){super(location);}
        private static Object wrap(TextureMetadataSection metadata,NativeImage pixels){return new TextureImage(metadata,pixels);}
        private static Object failed(IOException error){return new TextureImage(error);}
        private static Object loadImage(ResourceManager resources,ResourceLocation location){return TextureImage.load(resources,location);}
        private static void closeImage(Object image){((TextureImage)image).close();}
    }
}
