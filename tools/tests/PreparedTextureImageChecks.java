package com.atlanticpho.destiny2mod.client.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;

/** Real original PNG/TextureImage codec and CPU ownership checks. No GL context
 * or Minecraft bootstrap. Mixin transformation/upload is a separate check. */
public final class PreparedTextureImageChecks {
    private static int checks;
    private static final ResourceLocation C=id("textures/factory.png"),N=id("textures/factory_n.png"),S=id("textures/factory_s.png");
    private static final Executor DIRECT=Runnable::run;
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("test",path);}
    private static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    record Document(byte[] png,String metadata){}
    static final class Resources implements ResourceManager {
        private String packId="test/texture";
        private final PackResources pack=(PackResources)java.lang.reflect.Proxy.newProxyInstance(
                PackResources.class.getClassLoader(),new Class<?>[]{PackResources.class},
                (proxy,method,args)->packId);
        final Map<ResourceLocation,Document> documents;
        final AtomicInteger opens=new AtomicInteger();
        ResourceLocation failed;
        RuntimeException runtime;
        Error error;
        CountDownLatch entered,release;
        Resources(Map<ResourceLocation,Document> documents){this.documents=documents;}
        @Override public Optional<Resource> getResource(ResourceLocation location){
            if(location.equals(failed)){
                if(runtime!=null)throw runtime;
                if(error!=null)throw error;
            }
            var document=documents.get(location);
            return document==null?Optional.empty():Optional.of(new Resource(pack,()->{
                opens.incrementAndGet();
                if(entered!=null){entered.countDown();try{if(!release.await(5,TimeUnit.SECONDS))throw new IOException("decode start barrier timed out");}
                    catch(InterruptedException failure){Thread.currentThread().interrupt();throw new IOException(failure);}}
                return new ByteArrayInputStream(document.png());
            },()->document.metadata()==null?ResourceMetadata.EMPTY:ResourceMetadata.fromJsonStream(
                new ByteArrayInputStream(document.metadata().getBytes(StandardCharsets.UTF_8)))));
        }
        @Override public Set<String> getNamespaces(){return Set.of("test");}
        @Override public List<Resource> getResourceStack(ResourceLocation location){return getResource(location).map(List::of).orElse(List.of());}
        @Override public Map<ResourceLocation,Resource> listResources(String path,Predicate<ResourceLocation> filter){throw new AssertionError("scope must not discover/preload resources");}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String path,Predicate<ResourceLocation> filter){throw new AssertionError("scope must not discover/preload resources");}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    /** Same protected-type access as production, without constructing textures. */
    static final class Access extends SimpleTexture {
        private Access(ResourceLocation location){super(location);}
        static Object load(ResourceManager resources,ResourceLocation location){return TextureImage.load(resources,location);}
        static NativeImage pixels(Object image)throws IOException{return ((TextureImage)image).getImage();}
        static void valid(Object image)throws IOException{((TextureImage)image).throwIfError();}
        static boolean[] metadata(Object image){var metadata=((TextureImage)image).getTextureMetadata();return metadata==null?null:new boolean[]{metadata.isBlur(),metadata.isClamp()};}
        static void close(Object image){((TextureImage)image).close();}
        /** Original MC image ownership with an observable close, no GL ID. */
        static final class CountedImage extends TextureImage {
            final AtomicInteger closes=new AtomicInteger();
            final RuntimeException closeFailure;
            CountedImage(RuntimeException closeFailure){super(null,new NativeImage(1,1,false));this.closeFailure=closeFailure;}
            @Override public void close(){closes.incrementAndGet();super.close();if(closeFailure!=null)throw closeFailure;}
        }
    }
    static Document document(int type,String metadata)throws Exception{
        var image=new BufferedImage(3,2,type);
        int[] pixels={0x00123456,0x7f2468ac,0x80abcdef,0xfe0102ff,0xffffffff,0xff000000};
        for(int y=0;y<2;y++)for(int x=0;x<3;x++)image.setRGB(x,y,pixels[y*3+x]);
        var bytes=new ByteArrayOutputStream();check(ImageIO.write(image,"png",bytes),"fixture PNG encoder");
        return new Document(bytes.toByteArray(),metadata);
    }
    private static PreparedTextureImages.Scope scope(Resources resources,Executor executor){
        return PreparedTextureImages.prepare(resources,executor,N,S);
    }
    private static PreparedTextureImages.Scope colorScope(Resources resources,Executor executor){
        return PreparedTextureImages.prepare(resources,executor,C,N,S);
    }
    private static ResourceLocation path(String name){return switch(name){case "color"->C;case "normal"->N;case "specular"->S;default->throw new IllegalArgumentException(name);};}
    private static Object slot(PreparedTextureImages.Scope scope,String name)throws Exception{
        return slot(scope,path(name));
    }
    private static Object slot(PreparedTextureImages.Scope scope,ResourceLocation location)throws Exception{
        var field=scope.getClass().getDeclaredField("images");field.setAccessible(true);
        return ((Map<?,?>)field.get(scope)).get(location);
    }
    private static Object pending(PreparedTextureImages.Scope scope,String name)throws Exception{
        return pendingImage(slot(scope,name));
    }
    private static Object pendingImage(Object slot)throws Exception{
        var ready=slot.getClass().getDeclaredField("ready");ready.setAccessible(true);
        var decoded=((CompletableFuture<?>)ready.get(slot)).join();
        var image=decoded.getClass().getDeclaredMethod("image");image.setAccessible(true);
        return image.invoke(decoded);
    }
    private static boolean handedOff(PreparedTextureImages.Scope scope,String name){return scope.handedOff(path(name));}
    private static void closed(NativeImage image,String name){
        try{image.getPixelRGBA(0,0);throw new AssertionError(name+" remains allocated");}
        catch(IllegalStateException expected){checks++;}
    }
    private static void parity()throws Exception{
        int[] types={BufferedImage.TYPE_INT_ARGB,BufferedImage.TYPE_3BYTE_BGR,BufferedImage.TYPE_BYTE_GRAY,
            BufferedImage.TYPE_USHORT_GRAY,BufferedImage.TYPE_BYTE_INDEXED,BufferedImage.TYPE_INT_ARGB_PRE};
        for(int type:types){
            var resources=new Resources(Map.of(C,document(type,null),N,document(type,"{\"texture\":{\"blur\":true,\"clamp\":false}}"),
                S,document(type,"{\"texture\":{\"blur\":false,\"clamp\":true}}")));
            try(var scope=colorScope(resources,DIRECT)){
                for(var id:List.of(C,N,S)){
                    Object prepared=PreparedTextureImages.take(resources,id),original=Access.load(resources,id);
                    try{
                        Access.valid(prepared);Access.valid(original);
                        var actual=Access.pixels(prepared);var expected=Access.pixels(original);
                        check(actual.getWidth()==3&&actual.getHeight()==2,"non-square PNG dimensions");
                        for(int y=0;y<2;y++)for(int x=0;x<3;x++)check(actual.getPixelRGBA(x,y)==expected.getPixelRGBA(x,y),"original PNG channel parity type="+type+" "+id+" pixel="+x+","+y);
                        check(java.util.Arrays.equals(Access.metadata(prepared),Access.metadata(original)),"original texture metadata parity");
                        check(java.util.Arrays.equals(Access.metadata(prepared),id.equals(C)?null:id.equals(N)?new boolean[]{true,false}:new boolean[]{false,true}),"blur/clamp retained");
                        check(PreparedTextureImages.take(resources,id)==null,"one-time handoff");
                        check(handedOff(scope,id.equals(C)?"color":id.equals(N)?"normal":"specular"),"successful handoff observation");
                    }finally{Access.close(prepared);Access.close(original);}
                }
            }
            check(PreparedTextureImages.take(resources,N)==null,"no result retained after loader scope");
        }
        var resources=new Resources(Map.of(S,document(BufferedImage.TYPE_INT_ARGB,null)));
        try(var scope=scope(resources,DIRECT)){
            var missing=PreparedTextureImages.take(resources,N);
            try{Access.valid(missing);throw new AssertionError("missing normal became success");}
            catch(IOException expected){checks++;}finally{Access.close(missing);}
            var specular=PreparedTextureImages.take(resources,S);
            try{Access.valid(specular);check(Access.metadata(specular)==null,"missing metadata keeps vanilla defaults");}
            finally{Access.close(specular);}
        }
    }
    private static void ownership()throws Exception{
        var documents=Map.of(N,document(BufferedImage.TYPE_INT_ARGB,null),S,document(BufferedImage.TYPE_INT_ARGB,null));
        var resources=new Resources(documents);var other=new Resources(documents);
        var scope=scope(resources,DIRECT);
        var unusedN=Access.pixels(pending(scope,"normal"));var acceptedS=Access.pixels(pending(scope,"specular"));
        check(PreparedTextureImages.take(other,N)==null,"same RL from different resource manager cannot claim");
        check(PreparedTextureImages.take(resources,id("textures/unrelated.png"))==null,"unrelated RL unchanged");
        var transferred=PreparedTextureImages.take(resources,S);
        scope.close();scope.close();closed(unusedN,"unclaimed normal");
        check(!handedOff(scope,"normal")&&handedOff(scope,"specular"),"discard is not reported as successful handoff");
        check(acceptedS.getPixelRGBA(0,0)==Access.pixels(transferred).getPixelRGBA(0,0),"scope does not close claimed image");
        Access.close(transferred);closed(acceptedS,"original consumer owns transferred image");
        try(var outer=scope(resources,DIRECT)){
            var outerN=pending(outer,"normal");
            try(var inner=scope(other,DIRECT)){
                check(PreparedTextureImages.take(resources,N)==outerN,"different-RM child can reach exact-RM ancestor image");
                check(PreparedTextureImages.take(resources,N)==null,"ancestor handoff remains single-use through child");
                var innerN=Access.pixels(pending(inner,"normal"));
                inner.close();closed(innerN,"nested unclaimed normal");
            }
            check(PreparedTextureImages.take(resources,N)==null,"nested close does not reset completed ancestor transfer");
            var outerS=pending(outer,"specular");
            check(PreparedTextureImages.take(resources,S)==outerS,"nested close restores previous scope for remaining channel");
            Access.close(outerS);
            Access.close(outerN);
        }
        for(boolean error:List.of(false,true)){
            var broken=new Resources(documents);broken.failed=N;
            var runtime=new IllegalArgumentException("original decode runtime");var fatal=new AssertionError("original decode error");
            if(error)broken.error=fatal;else broken.runtime=runtime;
            try(var failed=scope(broken,DIRECT)){
                var remaining=Access.pixels(pending(failed,"specular"));
                try{PreparedTextureImages.take(broken,N);throw new AssertionError("decode failure became null/success");}
                catch(RuntimeException failure){check(!error&&failure==runtime,"original RuntimeException identity/type");}
                catch(Error failure){check(error&&failure==fatal,"original Error identity/type");}
                check(!handedOff(failed,"normal"),"throwing take is not reported as successful handoff");
                failed.close();closed(remaining,"failure still closes other unclaimed channel");
            }
            try(var unclaimed=scope(broken,DIRECT)){
                var remaining=Access.pixels(pending(unclaimed,"specular"));
                unclaimed.close();closed(remaining,"unclaimed failed future does not prevent other cleanup");
            }
            check(PreparedTextureImages.take(broken,S)==null,"exceptional scope removed");
        }
        var exceptional=new Resources(documents);exceptional.failed=N;
        exceptional.runtime=new CompletionException(new IllegalStateException("original provider completion"));
        try(var failed=scope(exceptional,DIRECT)){
            try{PreparedTextureImages.take(exceptional,N);throw new AssertionError("original CompletionException lost");}
            catch(CompletionException failure){check(failure==exceptional.runtime,"provider CompletionException is not mistaken for task wrapper");}
        }

    }
    private static void rejectedSubmissions()throws Exception{
        var outerPath=id("textures/outer.png");
        var image=document(BufferedImage.TYPE_INT_ARGB,null);
        var resources=new Resources(Map.of(C,image,N,image,S,image,outerPath,image));
        for(boolean color:List.of(false,true))for(int rejectAt=1;rejectAt<=(color?3:2);rejectAt++){
            int rejectedIndex=rejectAt;var submitted=new AtomicInteger();var rejected=new RejectedExecutionException("channel submission "+rejectAt);
            try(var outer=PreparedTextureImages.prepare(resources,DIRECT,outerPath)){
                var outerImage=pendingImage(slot(outer,outerPath));
                var constructor=PreparedTextureImages.Scope.class.getDeclaredConstructor(ResourceManager.class);constructor.setAccessible(true);
                var failed=(PreparedTextureImages.Scope)constructor.newInstance(resources);
                var allocated=new java.util.ArrayList<NativeImage>();
                Executor executor=task->{
                    if(submitted.incrementAndGet()==rejectedIndex){
                        try{for(String name:List.of("color","normal","specular"))if(slot(failed,name)!=null)allocated.add(Access.pixels(pending(failed,name)));}
                        catch(Exception failure){throw new AssertionError("cannot observe allocated original image",failure);}
                        throw rejected;
                    }
                    task.run();
                };
                var prepare=PreparedTextureImages.Scope.class.getDeclaredMethod("prepare",Executor.class,ResourceLocation[].class);prepare.setAccessible(true);
                try{prepare.invoke(failed,executor,(Object)(color?new ResourceLocation[]{C,N,S}:new ResourceLocation[]{N,S}));throw new AssertionError("submission unexpectedly succeeded");}
                catch(InvocationTargetException failure){check(failure.getCause()==rejected,"submission keeps original rejection");}
                check(submitted.get()==rejectAt,"requested submit actually rejected");
                for(var allocatedImage:allocated)closed(allocatedImage,"prepared original after submission rejection");
                check(allocated.size()==rejectAt-1,"all earlier decoded images released");failed.close();
                check(PreparedTextureImages.take(resources,outerPath)==outerImage,"failed initial preparation leaves previous scope current");
                check(Access.pixels(outerImage).getWidth()==3,"failed child retains outer transferred image");Access.close(outerImage);
            }
            check(PreparedTextureImages.take(resources,S)==null,"rejected preparation leaves no scope");
        }
    }
    private static void colorFailures()throws Exception{
        var documents=Map.of(N,document(BufferedImage.TYPE_INT_ARGB,null),S,document(BufferedImage.TYPE_INT_ARGB,null));
        for(boolean error:List.of(false,true)){
            var resources=new Resources(documents);resources.failed=C;
            var runtime=new IllegalArgumentException("original color runtime");var fatal=new AssertionError("original color error");
            if(error)resources.error=fatal;else resources.runtime=runtime;
            try(var scope=colorScope(resources,DIRECT)){
                var n=Access.pixels(pending(scope,"normal"));var s=Access.pixels(pending(scope,"specular"));
                try{PreparedTextureImages.take(resources,C);throw new AssertionError("color failure became success");}
                catch(RuntimeException failure){check(!error&&failure==runtime,"original color RuntimeException preserved");}
                catch(Error failure){check(error&&failure==fatal,"original color Error preserved");}
                check(!handedOff(scope,"color"),"throwing color take is not handed off");
                scope.close();closed(n,"color failure releases normal");closed(s,"color failure releases specular");
            }
        }
        var resources=new Resources(documents);
        try(var scope=colorScope(resources,DIRECT)){
            var n=Access.pixels(pending(scope,"normal"));var s=Access.pixels(pending(scope,"specular"));
            var missing=PreparedTextureImages.take(resources,C);
            try{Access.valid(missing);throw new AssertionError("missing color became valid");}
            catch(IOException expected){checks++;}finally{Access.close(missing);}
            scope.close();closed(n,"missing color releases normal");closed(s,"missing color releases specular");
        }
    }
    private static void parallelStart()throws Exception{
        var resources=new Resources(Map.of(C,document(BufferedImage.TYPE_INT_ARGB,null),N,document(BufferedImage.TYPE_INT_ARGB,null),S,document(BufferedImage.TYPE_INT_ARGB,null)));
        resources.entered=new CountDownLatch(3);resources.release=new CountDownLatch(1);
        try(var executor=Executors.newFixedThreadPool(3)){
            try(var scope=colorScope(resources,executor)){
                try{check(resources.entered.await(5,TimeUnit.SECONDS),"all three original PNG decodes start before any handoff");}
                finally{resources.release.countDown();}
                var c=Access.pixels(pending(scope,"color"));var n=Access.pixels(pending(scope,"normal"));var s=Access.pixels(pending(scope,"specular"));
                check(resources.opens.get()==3,"one resource open per real channel");
                scope.close();closed(c,"parallel unused color");closed(n,"parallel unused normal");closed(s,"parallel unused specular");
            }finally{resources.release.countDown();}
        }
    }
    private static void consumedParentGetsFreshImage()throws Exception{
        var resources=new Resources(Map.of(C,document(BufferedImage.TYPE_INT_ARGB,null)));var jobs=new AtomicInteger();Executor executor=task->{jobs.incrementAndGet();task.run();};
        try(var outer=PreparedTextureImages.prepare(resources,executor,C)){
            var first=PreparedTextureImages.take(resources,C);Access.valid(first);Access.close(first);check(outer.handedOff(C),"parent records its original transfer");
            try(var child=PreparedTextureImages.prepare(resources,executor,C)){
                check(jobs.get()==2&&!child.handedOff(C),"claimed parent is not reused or reported as child handoff");
                var second=PreparedTextureImages.take(resources,C);check(second!=first,"child receives a fresh original TextureImage");Access.valid(second);
                check(child.handedOff(C),"child records only its own actual handoff");Access.close(second);
            }
            check(outer.handedOff(C)&&PreparedTextureImages.take(resources,C)==null,"fresh child did not reset parent's completed transfer");
        }
    }
    private static void incrementalFrameRequests()throws Exception{
        var image=document(BufferedImage.TYPE_INT_ARGB,"{\"texture\":{\"blur\":true,\"clamp\":true}}");
        var resources=new Resources(Map.of(C,image,N,image,S,image));var other=new Resources(Map.of(C,image));
        var queued=new java.util.ArrayList<Runnable>();Executor executor=queued::add;
        var frame=PreparedTextureImages.prepare(resources,executor);
        check(queued.isEmpty()&&resources.opens.get()==0,"empty frame scope submits no image work");
        frame.request(executor,N,N);
        check(queued.size()==1&&resources.opens.get()==0,"duplicate incremental requests share one genuinely pending task");
        frame.request(executor,N);
        check(queued.size()==1,"requesting already pending image submits no duplicate task");
        queued.removeFirst().run();
        var first=pending(frame,"normal");
        check(java.util.Arrays.equals(Access.metadata(first),new boolean[]{true,true}),"incremental request retains original metadata");
        NativeImage unusedS;
        try(var child=PreparedTextureImages.prepare(other,DIRECT,C)){
            var childC=pending(child,"color");
            frame.request(executor,N,S,S);
            check(queued.size()==1,"parent request below active child adds only absent channel");
            queued.removeFirst().run();unusedS=Access.pixels(pending(frame,"specular"));
            check(PreparedTextureImages.take(other,C)==childC,"parent request does not replace current child scope");
            check(PreparedTextureImages.take(resources,N)==first,"child consumes newly prepared exact-RM ancestor image");
            check(PreparedTextureImages.take(resources,N)==null&&frame.handedOff(N),"ancestor is transferred once and reports its own handoff");
            Access.close(childC);Access.close(first);
        }
        check(PreparedTextureImages.take(other,C)==null,"child close removes its own resource manager view");
        frame.request(executor,N);
        check(queued.size()==1&&!frame.handedOff(N),"explicit request replaces consumed slot with pending fresh image");
        queued.removeFirst().run();
        var fresh=PreparedTextureImages.take(resources,N);
        check(fresh!=first&&resources.opens.get()==3,"fresh request decodes one new original image after prior handoff");
        Access.valid(fresh);
        frame.close();closed(unusedS,"frame close releases incremental unclaimed channel");
        check(Access.pixels(fresh).getWidth()==3,"frame close preserves image already transferred to actual consumer");
        Access.close(fresh);
        check(PreparedTextureImages.take(resources,N)==null&&PreparedTextureImages.take(resources,S)==null,"frame close removes all incremental results");
        int jobs=queued.size(),opens=resources.opens.get();
        try{frame.request(executor,C);throw new AssertionError("closed frame accepted incremental work");}
        catch(IllegalStateException expected){checks++;}
        check(queued.size()==jobs&&resources.opens.get()==opens,"closed frame rejection submits no work");
        frame.close();
    }
    private static void nearestClaimedMasksAncestor()throws Exception{
        var image=document(BufferedImage.TYPE_INT_ARGB,null);var resources=new Resources(Map.of(C,image));
        var jobs=new AtomicInteger();Executor executor=task->{jobs.incrementAndGet();task.run();};
        try(var frame=PreparedTextureImages.prepare(resources,executor,C)){
            var first=pending(frame,"color");
            try(var child=PreparedTextureImages.prepare(resources,executor,C)){
                check(jobs.get()==1&&pending(child,"color")==first,"child initially borrows nearest unclaimed original");
                check(PreparedTextureImages.take(resources,C)==first,"child takes borrowed image once");Access.close(first);
                frame.request(executor,C);
                var fresh=pending(frame,"color");
                check(jobs.get()==2&&fresh!=first&&!frame.handedOff(C),"parent explicit refresh can prepare while child holds old claimed slot");
                check(child.handedOff(C)&&PreparedTextureImages.take(resources,C)==null,"nearest claimed slot masks older ancestor fresh image");
                try(var leaf=PreparedTextureImages.prepare(resources,executor,C)){
                    var own=pending(leaf,"color");
                    check(jobs.get()==3&&own!=first&&own!=fresh,"new scope does not skip nearest claimed ancestor to borrow older fresh slot");
                    check(PreparedTextureImages.take(resources,C)==own,"leaf owns its distinct explicit request");Access.close(own);
                }
                check(PreparedTextureImages.take(resources,C)==null&&!frame.handedOff(C),"closing leaf restores claimed child without stealing parent refresh");
            }
            var fresh=pending(frame,"color");
            check(PreparedTextureImages.take(resources,C)==fresh,"child retirement exposes untouched refreshed parent image");Access.close(fresh);
        }
        check(jobs.get()==3&&resources.opens.get()==3,"each explicit fresh request opens exactly one original PNG");
    }
    private static void incrementalSubmissionRollback()throws Exception{
        var document=document(BufferedImage.TYPE_INT_ARGB,null);
        for(boolean replacingClaimed:List.of(false,true)){
            var resources=new Resources(Map.of(C,document,N,document,S,document));var other=new Resources(Map.of(C,document));
            try(var frame=PreparedTextureImages.prepare(resources,DIRECT,C)){
                var originalC=pending(frame,"color");Object priorSlot=null;
                if(replacingClaimed){
                    frame.request(DIRECT,N);priorSlot=slot(frame,"normal");
                    var consumed=PreparedTextureImages.take(resources,N);Access.valid(consumed);Access.close(consumed);
                }
                var submissions=new AtomicInteger();var rejected=new RejectedExecutionException("incremental second submission");
                var allocated=new java.util.ArrayList<NativeImage>();
                Executor rejectSecond=task->{
                    if(submissions.incrementAndGet()==2){
                        try{allocated.add(Access.pixels(pending(frame,"normal")));}
                        catch(Exception failure){throw new AssertionError("cannot observe incremental original image",failure);}
                        throw rejected;
                    }
                    task.run();
                };
                NativeImage retriedN,retriedS;
                try(var child=PreparedTextureImages.prepare(other,DIRECT,C)){
                    var childC=pending(child,"color");
                    try{frame.request(rejectSecond,N,S);throw new AssertionError("incremental partial submission succeeded");}
                    catch(RejectedExecutionException failure){check(failure==rejected,"incremental submission preserves original rejection object");}
                    check(submissions.get()==2&&allocated.size()==1,"incremental failure follows one real successful decode");
                    closed(allocated.getFirst(),"only newly allocated incremental image after rollback");
                    check(slot(frame,"normal")==priorSlot&&slot(frame,"specular")==null,"failed request restores prior exact slots and removes new entries");
                    check(frame.handedOff(N)==replacingClaimed&&PreparedTextureImages.take(resources,N)==null,"rollback preserves previous claimed state without exposing retired new image");
                    check(Access.pixels(originalC).getWidth()==3&&!frame.handedOff(C),"failed addition leaves old frame image owned and open");
                    frame.request(DIRECT,N,S);
                    retriedN=Access.pixels(pending(frame,"normal"));retriedS=Access.pixels(pending(frame,"specular"));
                    check(!frame.handedOff(N)&&!frame.handedOff(S),"same active frame can retry actual failed dependencies");
                    check(PreparedTextureImages.take(other,C)==childC,"failed and retried parent additions preserve active child scope");Access.close(childC);
                }
                check(PreparedTextureImages.take(resources,C)==originalC,"child close restores old frame after transactional failure");Access.close(originalC);
                frame.close();closed(retriedN,"retried unclaimed normal");closed(retriedS,"retried unclaimed specular");
            }
            check(PreparedTextureImages.take(resources,C)==null,"rollback frame ultimately retires its active view");
        }
    }
    private static Object batchSlot(PreparedTextureImages.Batch batch,ResourceLocation location)throws Exception{
        var field=batch.getClass().getDeclaredField("images");field.setAccessible(true);
        return ((Map<?,?>)field.get(batch)).get(location);
    }
    private static Object batchImage(PreparedTextureImages.Batch batch,ResourceLocation location)throws Exception{
        return pendingImage(batchSlot(batch,location));
    }
    /** Complete a queued original-image result to count disposal precisely.
     * Running its queued AsyncSupply afterward must not decode another image. */
    private static void completeImage(PreparedTextureImages.Batch batch,ResourceLocation location,Object image)throws Exception{
        var slot=batchSlot(batch,location);
        var ready=slot.getClass().getDeclaredField("ready");ready.setAccessible(true);
        @SuppressWarnings("unchecked") var future=(CompletableFuture<Object>)ready.get(slot);
        var decoded=Class.forName(PreparedTextureImages.class.getName()+"$Decoded").getDeclaredConstructor(Object.class,Throwable.class);
        decoded.setAccessible(true);
        check(future.complete(decoded.newInstance(image,null)),"fixture completes a genuinely pending original-image result");
    }
    private static void drain(ConcurrentLinkedQueue<Runnable> queued){
        for(Runnable task;(task=queued.poll())!=null;)task.run();
    }
    private static void retired(PreparedTextureImages.Batch batch)throws Exception{
        batch.retirement().toCompletableFuture().get(5,TimeUnit.SECONDS);
    }
    private static void rejectsBind(PreparedTextureImages.Batch batch){
        try(var ignored=batch.bind()){throw new AssertionError("retired batch accepted a new binding");}
        catch(IllegalStateException expected){checks++;}
    }
    private static void batchBindingAndReuse()throws Exception{
        var image=document(BufferedImage.TYPE_INT_ARGB,"{\"texture\":{\"blur\":true,\"clamp\":true}}");
        var resources=new Resources(Map.of(C,image,N,image));var other=new Resources(Map.of(C,image));
        var jobs=new AtomicInteger();Executor executor=task->{jobs.incrementAndGet();task.run();};
        PreparedTextureImages.Batch batch;
        try(var outer=PreparedTextureImages.prepare(resources,executor,C)){
            var original=pending(outer,"color");
            batch=PreparedTextureImages.prepareBatch(resources,executor,C,N,N);
            check(jobs.get()==3&&resources.opens.get()==3,"detached batch deduplicates its own RLs but never borrows short-scope ownership");
            check(batchImage(batch,C)!=original,"detached batch owns a distinct original image");
            check(PreparedTextureImages.take(resources,C)==original,"creating a detached batch preserves the active short scope");
            Access.close(original);
        }
        try(batch){
            check(batch.ready(),"direct original PNG batch is ready before binding");
            check(PreparedTextureImages.take(resources,C)==null,"detached batch is not visible outside a binding");
            var c=batchImage(batch,C);var n=batchImage(batch,N);
            check(java.util.Arrays.equals(Access.metadata(c),new boolean[]{true,true}),"detached original PNG preserves metadata");
            try(var binding=batch.bind()){
                check(PreparedTextureImages.take(other,C)==null&&PreparedTextureImages.take(resources,S)==null,"batch binding keeps exact resource-manager and location matching");
                try(var nested=PreparedTextureImages.prepare(resources,executor,C,N)){
                    check(jobs.get()==3&&pending(nested,"color")==c&&pending(nested,"normal")==n,"old nested prepare borrows the bound batch without duplicate decodes");
                }
                check(Access.pixels(c).getWidth()==3&&Access.pixels(n).getHeight()==2,"nested scope close cannot dispose borrowed batch images");
                check(!binding.handedOff(C)&&!binding.handedOff(N),"borrow-only scope close is not a transfer");
            }
            check(PreparedTextureImages.take(resources,C)==null&&!batch.retirement().toCompletableFuture().isDone(),"short binding close removes TLS but leaves batch ownership active");
            try(var binding=batch.bind()){
                check(PreparedTextureImages.take(resources,C)==c&&binding.handedOff(C),"batch can bind again and hand off its same unclaimed original image");
                check(PreparedTextureImages.take(resources,C)==null,"batch handoff is single-use across bindings");
            }
            batch.close();retired(batch);
            closed(Access.pixels(n),"unused batch normal after retirement");
            check(Access.pixels(c).getWidth()==3,"retiring batch cannot close an image already handed to MC");
            Access.close(c);
            rejectsBind(batch);
        }
        check(PreparedTextureImages.take(resources,C)==null,"batch retirement leaves no active TLS view");
    }
    private static void batchPendingRetirement()throws Exception{
        var image=document(BufferedImage.TYPE_INT_ARGB,null);
        var resources=new Resources(Map.of(C,image));
        resources.entered=new CountDownLatch(1);resources.release=new CountDownLatch(1);
        try(var decoder=Executors.newSingleThreadExecutor();var closer=Executors.newSingleThreadExecutor()){
            var batch=PreparedTextureImages.prepareBatch(resources,decoder,C);
            try{
                var issued=batchSlot(batch,C);
                check(resources.entered.await(5,TimeUnit.SECONDS)&&!batch.ready(),"actual original PNG decode is pending before retirement");
                try{
                    CompletableFuture.runAsync(batch::close,closer).get(1,TimeUnit.SECONDS);
                    check(!batch.retirement().toCompletableFuture().isDone(),"close returns while actual PNG decode remains blocked");
                    rejectsBind(batch);
                }finally{resources.release.countDown();}
                retired(batch);
                check(batch.ready()&&resources.opens.get()==1,"retired pending batch completes its one original decoder");
                check(batchSlot(batch,C)==null,"retired batch drops completed images");
                closed(Access.pixels(pendingImage(issued)),"original image completed after nonblocking retirement");
                batch.close();retired(batch);
                check(PreparedTextureImages.take(resources,C)==null,"asynchronous retirement never installs a TLS reader");
            }finally{resources.release.countDown();batch.close();}
        }
        var queued=new ConcurrentLinkedQueue<Runnable>();var counted=new Access.CountedImage(null);var pendingResources=new Resources(Map.of());
        var batch=PreparedTextureImages.prepareBatch(pendingResources,queued::add,C);
        try(var closer=Executors.newSingleThreadExecutor()){
            try{
                check(!batch.ready(),"queued image is genuinely pending before close");
                var borrowedPending=CompletableFuture.supplyAsync(()->{
                    boolean pending;
                    try(var binding=batch.bind();var child=PreparedTextureImages.prepare(pendingResources,queued::add,C)){
                        pending=!batch.ready();
                    }
                    return pending&&PreparedTextureImages.take(pendingResources,C)==null;
                },closer).get(1,TimeUnit.SECONDS);
                check(borrowedPending&&queued.size()==1,"pending batch binding and nested old prepare borrow one job and close without waiting or leaking TLS");
                CompletableFuture.runAsync(batch::close,closer).get(1,TimeUnit.SECONDS);
                check(counted.closes.get()==0&&!batch.retirement().toCompletableFuture().isDone(),"retirement does not join or invent a completed pending image");
                completeImage(batch,C,counted);drain(queued);retired(batch);
                check(counted.closes.get()==1,"image arriving after retirement is closed exactly once");
                batch.close();retired(batch);
                check(counted.closes.get()==1,"repeated retirement cannot close the original image twice");
            }finally{drain(queued);batch.close();}
        }
    }
    private static void batchCountedOwnershipAndCleanupFailure()throws Exception{
        var resources=new Resources(Map.of());var queued=new ConcurrentLinkedQueue<Runnable>();
        var failure=new IllegalStateException("original image disposal failure");
        var c=new Access.CountedImage(null);var n=new Access.CountedImage(failure);var s=new Access.CountedImage(null);
        var batch=PreparedTextureImages.prepareBatch(resources,queued::add,C,N,S);
        try{
            completeImage(batch,C,c);completeImage(batch,N,n);completeImage(batch,S,s);
            check(batch.ready(),"ready means all submitted decode futures have completed");
            try(var binding=batch.bind()){
                check(PreparedTextureImages.take(resources,C)==c,"ready binding transfers the exact original TextureImage");
            }
            check(c.closes.get()==0&&n.closes.get()==0&&s.closes.get()==0,"closing a borrowed view owns none of the batch images");
            batch.close();
            try{retired(batch);throw new AssertionError("asynchronous image cleanup failure was hidden");}
            catch(java.util.concurrent.ExecutionException expected){
                Throwable cause=expected;while(cause!=null&&cause!=failure)cause=cause.getCause();
                check(cause==failure,"retirement exposes the original cleanup failure identity");
            }
            check(c.closes.get()==0&&n.closes.get()==1&&s.closes.get()==1,"one failed cleanup cannot prevent remaining unused images from closing once");
            check(Access.pixels(c).getWidth()==1,"successfully handed-off original remains owned by MC after failed cleanup");
            batch.close();
            check(n.closes.get()==1&&s.closes.get()==1,"failed retirement remains idempotent");
            Access.close(c);check(c.closes.get()==1,"actual consumer performs the only close of its handed-off original image");
            drain(queued);
            check(resources.opens.get()==0,"completed queued image fixtures cannot trigger a second decode");
        }finally{drain(queued);batch.close();}
    }
    private static void batchOriginalFailures()throws Exception{
        var image=document(BufferedImage.TYPE_INT_ARGB,null);
        for(Throwable original:List.of(new IllegalArgumentException("batch original runtime"),new AssertionError("batch original error"),
                new CompletionException(new IllegalStateException("batch original completion")))){
            var resources=new Resources(Map.of(N,image));resources.failed=C;
            if(original instanceof RuntimeException runtime)resources.runtime=runtime;else resources.error=(Error)original;
            try(var batch=PreparedTextureImages.prepareBatch(resources,DIRECT,C,N)){
                check(batch.ready(),"unchecked decode failure is completed work, not perpetual pending");
                var unused=Access.pixels(batchImage(batch,N));
                try(var binding=batch.bind()){
                    try{PreparedTextureImages.take(resources,C);throw new AssertionError("batch original decode failure became null/success");}
                    catch(RuntimeException|Error actual){check(actual==original,"batch preserves exact original unchecked exception identity");}
                    check(!binding.handedOff(C)&&PreparedTextureImages.take(resources,C)==null,"failed take is claimed once and is not a successful handoff");
                }
                batch.close();retired(batch);closed(unused,"unclaimed batch channel after consumer decode failure");
            }
            try(var unused=PreparedTextureImages.prepareBatch(resources,DIRECT,C,N)){
                var pixels=Access.pixels(batchImage(unused,N));unused.close();retired(unused);
                closed(pixels,"unused failed decode never masks disposal of a successful original image");
            }
        }
        var resources=new Resources(Map.of(N,image));
        try(var batch=PreparedTextureImages.prepareBatch(resources,DIRECT,C,N)){
            var original=batchImage(batch,C);IOException expected;
            check(original!=null&&batch.ready(),"original missing-resource IOException remains a non-null completed MC image");
            try{Access.valid(original);throw new AssertionError("missing original image unexpectedly succeeded");}
            catch(IOException failure){expected=failure;}
            try(var binding=batch.bind()){
                var transferred=PreparedTextureImages.take(resources,C);
                check(transferred==original,"batch transfers the original MC IOException image without replacing it");
                try{Access.valid(transferred);throw new AssertionError("missing batch image became valid");}
                catch(IOException failure){check(failure==expected,"original IOException identity remains owned by the original TextureImage");}
                finally{Access.close(transferred);}
            }
            var normal=Access.pixels(batchImage(batch,N));batch.close();retired(batch);closed(normal,"IOException batch releases other unused channels");
        }
    }
    private static void batchReplacementIsolation()throws Exception{
        var oldDocument=document(BufferedImage.TYPE_INT_ARGB,"{\"texture\":{\"blur\":true,\"clamp\":false}}");
        var newDocument=document(BufferedImage.TYPE_INT_ARGB,"{\"texture\":{\"blur\":false,\"clamp\":true}}");
        var oldResources=new Resources(Map.of(C,oldDocument,N,oldDocument));var newResources=new Resources(Map.of(C,newDocument,N,newDocument));
        var queued=new ConcurrentLinkedQueue<Runnable>();var old=PreparedTextureImages.prepareBatch(oldResources,queued::add,C,N);
        var oldColorSlot=batchSlot(old,C);var oldNormalSlot=batchSlot(old,N);
        try(var closer=Executors.newSingleThreadExecutor()){
            try{
                CompletableFuture.runAsync(old::close,closer).get(1,TimeUnit.SECONDS);
                check(!old.retirement().toCompletableFuture().isDone(),"retired old owner can remain pending while a new owner prepares");
                try(var next=PreparedTextureImages.prepareBatch(newResources,DIRECT,C,N)){
                    var newColor=batchImage(next,C);var newNormal=Access.pixels(batchImage(next,N));
                    try(var binding=next.bind()){
                        check(PreparedTextureImages.take(oldResources,C)==null,"replacement binding cannot claim a retired resource manager's image");
                        check(PreparedTextureImages.take(newResources,C)==newColor,"new owner transfers its own exact original image");
                        check(java.util.Arrays.equals(Access.metadata(newColor),new boolean[]{false,true}),"new resource manager's metadata cannot be contaminated by old work");
                        drain(queued);retired(old);
                        closed(Access.pixels(pendingImage(oldColorSlot)),"old color completed after owner replacement");
                        closed(Access.pixels(pendingImage(oldNormalSlot)),"old normal completed after owner replacement");
                        check(!binding.handedOff(N)&&Access.pixels(newColor).getWidth()==3,"old retirement leaves active new binding and handed-off image intact");
                    }
                    next.close();retired(next);closed(newNormal,"new owner retires only its unclaimed normal");
                    check(Access.pixels(newColor).getWidth()==3,"new handed-off image survives both owners' retirement");Access.close(newColor);
                }
                check(oldResources.opens.get()==2&&newResources.opens.get()==2,"two resource owners each decode exactly their own requested channels");
                rejectsBind(old);
                check(PreparedTextureImages.take(newResources,C)==null,"replacement scope closes without leaking TLS state");
            }finally{drain(queued);old.close();}
        }
    }
    private static void batchRejectedSubmissions()throws Exception{
        var image=document(BufferedImage.TYPE_INT_ARGB,null);var outerPath=id("textures/batch-outer.png");
        var resources=new Resources(Map.of(outerPath,image));
        var constructor=PreparedTextureImages.Batch.class.getDeclaredConstructor(ResourceManager.class);constructor.setAccessible(true);
        var prepare=PreparedTextureImages.Batch.class.getDeclaredMethod("prepare",Executor.class,ResourceLocation[].class);prepare.setAccessible(true);
        for(int rejectAt=1;rejectAt<=3;rejectAt++){
            int rejectedIndex=rejectAt;var submissions=new AtomicInteger();var rejected=new RejectedExecutionException("batch rejection "+rejectAt);
            var queued=new ConcurrentLinkedQueue<Runnable>();var allocated=new ArrayList<Access.CountedImage>();
            var failed=(PreparedTextureImages.Batch)constructor.newInstance(resources);
            Executor executor=task->{if(submissions.incrementAndGet()==rejectedIndex)throw rejected;queued.add(task);};
            try(var outer=PreparedTextureImages.prepare(resources,DIRECT,outerPath);var caller=Executors.newSingleThreadExecutor()){
                var outerImage=pendingImage(slot(outer,outerPath));int opensBefore=resources.opens.get();
                try{
                    var result=CompletableFuture.supplyAsync(()->{
                        try{prepare.invoke(failed,executor,(Object)new ResourceLocation[]{C,N,S});return null;}
                        catch(InvocationTargetException failure){return failure.getCause();}
                        catch(ReflectiveOperationException failure){throw new CompletionException(failure);}
                    },caller).get(1,TimeUnit.SECONDS);
                    check(result==rejected&&submissions.get()==rejectAt,"batch partial submission preserves rejection identity without waiting for earlier queued jobs");
                    check(queued.size()==rejectAt-1,"rejected batch owns only the earlier accepted decode jobs");
                    check(failed.retirement().toCompletableFuture().isDone()==(rejectAt==1),"partial rejection retires immediately only when no prior job is pending");
                    for(var location:List.of(C,N,S))if(batchSlot(failed,location)!=null){
                        var counted=new Access.CountedImage(null);allocated.add(counted);completeImage(failed,location,counted);
                    }
                    drain(queued);retired(failed);
                    check(allocated.size()==rejectAt-1&&allocated.stream().allMatch(value->value.closes.get()==1),"partial rejection disposes each previously submitted image exactly once on completion");
                    check(resources.opens.get()==opensBefore,"rejected queued test work performs no duplicate original image read");
                    check(PreparedTextureImages.take(resources,outerPath)==outerImage,"detached rejected preparation cannot replace the caller's current short scope");
                    Access.close(outerImage);rejectsBind(failed);failed.close();
                    check(allocated.stream().allMatch(value->value.closes.get()==1),"failed batch's repeated retirement remains one-time");
                }finally{drain(queued);failed.close();}
            }
            check(PreparedTextureImages.take(resources,outerPath)==null,"failed detached preparation leaves no TLS state after the caller scope");
        }
    }
    private static void pendingReload()throws Exception{
        var oldDoc=document(BufferedImage.TYPE_INT_ARGB,null);
        var old=new Resources(Map.of(C,oldDoc));
        var changed=new Resources(Map.of(C,new Document(oldDoc.png(),"{\"texture\":{\"blur\":true,\"clamp\":false}}")));
        old.packId=changed.packId="mod/destiny2mod";
        var first=PreparedTextureImages.preparePending(old,null,C);
        var next=PreparedTextureImages.preparePending(changed,first,C);
        var pixels=batchSlot(first,C).getClass().getDeclaredField("pixels");
        pixels.setAccessible(true);
        check(pixels.get(batchSlot(first,C))==pixels.get(batchSlot(next,C)),"unchanged pixel lease");
        var data=pixels.get(batchSlot(first,C)).getClass().getDeclaredField("data");
        data.setAccessible(true);
        var original=(NativeImage)data.get(pixels.get(batchSlot(first,C)));
        try(var active=first.bind()){
            var image=PreparedTextureImages.take(old,C);
            check(Access.pixels(image)!=original,"old handoff owns separate copy");
            Access.close(image);
        }
        first.close();first.retirement().toCompletableFuture().join();
        var owner=first.getClass().getDeclaredField("resources");owner.setAccessible(true);
        check(owner.get(first)==null,"retired batch released pack");
        var other=new Resources(Map.of(C,document(BufferedImage.TYPE_BYTE_GRAY,null)));
        try(var replacement=PreparedTextureImages.preparePending(other,next,C)){
            check(pixels.get(batchSlot(next,C))!=pixels.get(batchSlot(replacement,C)),"changed input decoded");
        }
        try(next;var active=next.bind()){
            var image=PreparedTextureImages.take(changed,C);
            check(Access.pixels(image)==original,"last lease transfers original");
            check(java.util.Arrays.equals(Access.metadata(image),new boolean[]{true,false}),"fresh metadata");
            Access.close(image);
        }
        closed(original,"final pending texture");
    }
    public static void main(String[] args)throws Exception{
        pendingReload();
        // The old Atlas inline C owner was removed. Detached batches and the
        // Atlas preparation checks cover its replacement, not an unused wrapper.
        parity();ownership();rejectedSubmissions();colorFailures();parallelStart();consumedParentGetsFreshImage();
        incrementalFrameRequests();nearestClaimedMasksAncestor();incrementalSubmissionRollback();
        int legacyChecks=checks;
        batchBindingAndReuse();batchPendingRetirement();batchCountedOwnershipAndCleanupFailure();batchOriginalFailures();batchReplacementIsolation();batchRejectedSubmissions();
        System.out.println("PreparedTextureImageChecks PASS checks="+checks+" legacy_checks="+legacyChecks+" batch_checks="+(checks-legacyChecks)+" actual_original_PNG=true actual_GL_upload=false actual_mixin_transformation=false");
    }
}
