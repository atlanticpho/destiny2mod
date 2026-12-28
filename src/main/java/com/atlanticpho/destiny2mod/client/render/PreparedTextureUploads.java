package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL44;
import com.atlanticpho.destiny2mod.mixin.client.PreparedImageAccess;

/** A material's pending transfers, not a second texture cache. Original texture
 * objects keep their IDs, formats and lifetime; only their transfer is staged.
 * The resource coordinator admits each step before drawing the ready material. */
public final class PreparedTextureUploads {
    private static final ThreadLocal<Batch> CURRENT=new ThreadLocal<>();
    private static final Map<Object,ArrayList<Flight>> IN_FLIGHT=new IdentityHashMap<>();
    // A transfer size, independent of weapon IDs, texture paths or dimensions.
    static final int SLICE_BYTES=512*1024;
    // A bounded pixel queue shared by consecutive weapon/mesh batches. Only
    // the render thread writes it. Never wait on a fence or wrap over live data.
    // Six slices cover the 90 FPS frame quota with a partial final slice.
    private static final int SLOTS=6;
    private static final long[] fences=new long[SLOTS];
    private static int unpack,slot;
    private static java.nio.ByteBuffer mapped;
    private static final int TARGET=GL21.GL_PIXEL_UNPACK_BUFFER;
    private static final int WRITE=GL30.GL_MAP_WRITE_BIT|GL44.GL_MAP_PERSISTENT_BIT|GL44.GL_MAP_COHERENT_BIT;

    // Inside UploadState, which unbinds any external unpack buffer on entry.
    private static void preparePixels(){
        if(unpack!=0)return;
        var caps=org.lwjgl.opengl.GL.getCapabilities();
        if(!caps.OpenGL44&&!caps.GL_ARB_buffer_storage)return;
        unpack=GL15.glGenBuffers();
        GL15.glBindBuffer(TARGET,unpack);
        try{
            GL44.glBufferStorage(TARGET,(long)SLOTS*SLICE_BYTES,WRITE);
            mapped=GL30.glMapBufferRange(TARGET,0,(long)SLOTS*SLICE_BYTES,WRITE);
        }finally{GL15.glBindBuffer(TARGET,0);}
    }
    static void releasePixels(){
        if(unpack==0)return;
        RenderSystem.assertOnRenderThreadOrInit();
        for(int i=0;i<SLOTS;i++)if(fences[i]!=0){
            GL32.glDeleteSync(fences[i]);fences[i]=0;
        }
        // Deletion implicitly unmaps and defers storage retirement until the
        // driver has consumed the last submitted transfer.
        GL15.glDeleteBuffers(unpack);mapped=null;unpack=slot=0;
    }
    private static boolean writable(){
        if(mapped==null)return false;
        long fence=fences[slot];
        if(fence==0)return true;
        int status=GL32.glClientWaitSync(fence,0,0L);
        if(status!=GL32.GL_CONDITION_SATISFIED&&status!=GL32.GL_ALREADY_SIGNALED)return false;
        GL32.glDeleteSync(fence);fences[slot]=0;
        return true;
    }

    private static void submitRows(long address,int level,int row,int width,int height){
        long bytes=4L*width*height;
        if(bytes>SLICE_BYTES||!writable()){
            // No free ring segment or legacy GL. Submit the exact same rows
            // directly rather than delaying the consumer or allocating memory.
            GlStateManager._texSubImage2D(GL11.GL_TEXTURE_2D,level,0,row,width,height,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,address);
            return;
        }
        long offset=(long)slot*SLICE_BYTES;
        org.lwjgl.system.MemoryUtil.memCopy(address,org.lwjgl.system.MemoryUtil.memAddress(mapped)+offset,bytes);
        GL15.glBindBuffer(TARGET,unpack);
        try{
            GlStateManager._texSubImage2D(GL11.GL_TEXTURE_2D,level,0,row,width,height,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,offset);
            fences[slot]=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);
            if(fences[slot]==0){releasePixels();return;}
            slot=(slot+1)%SLOTS;
        }finally{GL15.glBindBuffer(TARGET,0);}
    }
    private static long submittedBytes;
    static void recordTransfer(long bytes){submittedBytes+=bytes;}
    public static long submittedBytes(){return submittedBytes;}
    private PreparedTextureUploads(){}
    public static Batch current(){return CURRENT.get();}
    public static int rowsForSlice(int width,int components){return Math.max(1,SLICE_BYTES/Math.multiplyExact(width,components));}
    public static boolean ready(Object texture){
        var flights=IN_FLIGHT.get(texture);
        return flights==null||flights.stream().allMatch(flight->flight.remaining==0);
    }

    public static final class Batch implements AutoCloseable {
        private final ArrayDeque<Queued> steps=new ArrayDeque<>();
        private final Set<Flight> owned=new LinkedHashSet<>(),dependencies=new LinkedHashSet<>();
        private Flight active;
        private boolean closed;
        private long slices,bytes,maxStepNs;
        public Scope bind(){
            if(closed)throw new IllegalStateException("Texture transfer batch is closed");
            return new Scope(this);
        }
        /** SimpleTexture.doLoad's original allocation and metadata. It passes
         * autoClose=true; this owner closes that same decoded image once. */
    public void simple(NativeImage image,int texture,boolean blur,boolean clamp,java.util.function.BooleanSupplier alive){
        enqueue(new Step(){
            final Rows rows=new Rows(image,texture,0,blur,clamp,true);
            boolean allocated;
            public boolean advance(UploadState state){
                if(!alive.getAsBoolean())return true;
                if(!allocated){
                    TextureUtil.prepareImage(texture,0,image.getWidth(),image.getHeight());
                    allocated=true;
                    return false;
                }
                return rows.advance(state);
            }
            public void close(){rows.close();}
        });
        }
        /** Authored mip storage keeps its original internal format. The caller
         * retains image ownership until all queued levels have completed. */
        public void image(NativeImage image,int texture,int level,int internalFormat,boolean blur,boolean clamp,boolean autoClose){
            after(()->{
                GlStateManager._bindTexture(texture);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,level,internalFormat,image.getWidth(),image.getHeight(),0,
                    image.format().glFormat(),GL11.GL_UNSIGNED_BYTE,(java.nio.ByteBuffer)null);
            });
            rows(image,texture,level,blur,clamp,autoClose);
        }
        /** Fill level zero while the existing source mip remains sampleable. Publish
         * only after the final row, on the same texture and Iris holder. */
        public void model(ModelBlocks source,int texture,boolean blur,boolean clamp,java.util.function.BooleanSupplier alive){
            enqueue(new Step(){
                int chunk;
                public boolean advance(UploadState state){
                    if(!alive.getAsBoolean())return true;
                    state.beginPackedRows(this);
                    if(chunk==0)source.allocate(texture);
                    bytes+=source.upload(texture,chunk++);
                    slices++;
                    if(chunk<source.chunks())return false;
                    ModelBlocks.publish(texture,blur,clamp);
                    return true;
                }
                public void close(){}
            });
        }
        public void refine(NativeImage image,int texture,boolean blur,boolean clamp,java.util.function.BooleanSupplier alive){
            refineRows(image.getWidth(),image.getHeight(),image.format().glFormat(),texture,alive,
                    new Rows(image,texture,0,blur,clamp,true));
        }
        public void refine(PendingRgba source,int texture,boolean blur,boolean clamp,java.util.function.BooleanSupplier alive){
            refineRows(source.width,source.height,GL11.GL_RGBA,texture,alive,new Step(){
                private NativeImage scratch;
                private int row;
                private boolean released;
                public boolean advance(UploadState state){
                    int count=Math.min(source.rows,source.height-row);
                    if(scratch==null)scratch=new NativeImage(source.width,count,false);
                    source.slice(scratch,row/source.rows);
                    GlStateManager._bindTexture(texture);
                    scratch.upload(0,0,row,0,0,source.width,count,blur,clamp,false,false);
                    long size=4L*source.width*count;
                    row+=count;slices++;bytes+=size;submittedBytes+=size;
                    return row==source.height;
                }
                public void close(){
                    if(released)return;
                    released=true;
                    if(scratch!=null)scratch.close();
                    source.close();
                }
            });
        }
        private void refineRows(int width,int height,int format,int texture,java.util.function.BooleanSupplier alive,Step rows){
            after(()->{
                if(!alive.getAsBoolean())return;
                GlStateManager._bindTexture(texture);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,width,height,0,
                    format,GL11.GL_UNSIGNED_BYTE,(java.nio.ByteBuffer)null);
            });
            enqueue(new Step(){
                public boolean advance(UploadState state){return !alive.getAsBoolean()||rows.advance(state);}
                public void close(){rows.close();}
            });
            after(()->{
                if(!alive.getAsBoolean())return;
                GlStateManager._bindTexture(texture);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,org.lwjgl.opengl.GL12.GL_TEXTURE_BASE_LEVEL,0);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,org.lwjgl.opengl.GL12.GL_TEXTURE_MAX_LEVEL,0);
            });
        }
        /** Storage already allocated by the original dynamic texture owner. */
        void dynamic(PreparedDynamicTexture owner, NativeImage image,int texture){
            var rows=new Rows(image,texture,0,false,false,false);
            rows.owner=owner;
            enqueue(rows);
        }
        public void rows(NativeImage image,int texture,int level,boolean blur,boolean clamp,boolean autoClose){
            enqueue(new Rows(image,texture,level,blur,clamp,autoClose));
        }
        // Staging storage stays with the publication until its last row.
        // One cursor per image, including maps spread across many budgets.
        void floatMap(int texture,int width,int height,java.nio.FloatBuffer pixels){
            enqueue(new Step(){
                final int chunk=rowsForSlice(width,16);
                final java.nio.FloatBuffer data=pixels.duplicate();
                int row=-1;
                @Override public boolean advance(UploadState state){
                    state.beginPackedRows(this);
                    GlStateManager._bindTexture(texture);
                    if(row<0){
                        NativeFloatMapTexture.allocate(width,height,null);
                        row=0;
                        return false;
                    }
                    int count=Math.min(chunk,height-row);
                    data.limit((row+count)*width*4).position(row*width*4);
                    GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,row,width,count,GL11.GL_RGBA,GL11.GL_FLOAT,data);
                    long size=(long)width*count*16;
                    row+=count;
                    slices++;
                    bytes+=size;
                    recordTransfer(size);
                    return row==height;
                }
                @Override public void close(){}
            });
        }
        public void after(Runnable action){
            enqueue(new Step(){public boolean advance(UploadState state){action.run();return true;}public void close(){}});
        }
        private void enqueue(Step step){
            if(closed){step.close();throw new IllegalStateException("Texture transfer batch is closed");}
            if(active==null||active.remaining==0){active=new Flight();owned.add(active);}
            active.remaining++;steps.add(new Queued(step,active));
        }
        /** TM/holder registration can precede transfer completion. Depend on
         * the actual shared texture's transfer, never on a numeric GL ID. The
         * original resource owner supplies exact retirement of partial storage. */
        public void texture(Object texture,Runnable retire){
            var flights=IN_FLIGHT.computeIfAbsent(texture,ignored->new ArrayList<>());
            flights.removeIf(flight->flight.remaining==0);
            for(var flight:flights)if(flight!=active)dependencies.add(flight);
            if(active!=null&&active.remaining>0&&!flights.contains(active)){
                flights.add(active);active.textures.put(texture,retire);
            }
            if(flights.isEmpty())IN_FLIGHT.remove(texture);
        }
        public boolean advance(UploadState state){
            if(steps.isEmpty())return false;
            RenderSystem.assertOnRenderThreadOrInit();
            var queued=steps.getFirst();long began=System.nanoTime();
            try{if(queued.step.advance(state)){steps.removeFirst();queued.step.close();if(--queued.flight.remaining==0)queued.flight.finished();}}
            catch(RuntimeException|Error failure){close();throw failure;}
            maxStepNs=Math.max(maxStepNs,System.nanoTime()-began);
            return true;
        }
        /** Capture GL state once per run of rows, never per 512 KiB slice. */
        public int advanceWithin(FrameUploadBudget budget){
            if(steps.isEmpty())return 0;
            int steps=0;
            try(var state=new UploadState()){
                while(advance(state)){
                    steps++;
                    if(!budget.more())break;
                }
            }
            return steps;
        }
        public boolean pending(){
            dependencies.removeIf(flight->flight.remaining==0);
            for(var flight:dependencies)if(flight.canceled)throw new IllegalStateException("Shared texture transfer was retired");
            return !steps.isEmpty()||!dependencies.isEmpty();
        }
        public long slices(){return slices;}
        public long bytes(){return bytes;}
        public long maxStepNs(){return maxStepNs;}
        @Override public void close(){
            if(closed)return;closed=true;
            Throwable failure=null;
            while(!steps.isEmpty()){
                try{steps.removeFirst().step.close();}
                catch(RuntimeException|Error e){if(failure==null)failure=e;else if(e!=failure)failure.addSuppressed(e);}
            }
            for(var flight:owned)if(flight.remaining>0){
                flight.canceled=true;flight.finished();
                for(var retire:flight.textures.values()){
                    try{retire.run();}
                    catch(RuntimeException|Error e){if(failure==null)failure=e;else if(e!=failure)failure.addSuppressed(e);}
                }
                flight.textures.clear();
            }
            owned.clear();dependencies.clear();active=null;
            if(failure instanceof RuntimeException e)throw e;
            if(failure instanceof Error e)throw e;
        }
        private final class Rows implements Step {
            final NativeImage image;final int texture,level;final boolean blur,clamp,owned;
            PreparedDynamicTexture owner;
            int row;boolean released;
            Rows(NativeImage image,int texture,int level,boolean blur,boolean clamp,boolean owned){
                this.image=image;this.texture=texture;this.level=level;this.blur=blur;this.clamp=clamp;this.owned=owned;
            }
            @Override public boolean advance(UploadState state){
                if(owner!=null&&!owner.owns(image,texture))return true;
                int rowBytes=Math.multiplyExact(image.getWidth(),image.format().components());
                int height=Math.min(image.getHeight()-row,rowsForSlice(image.getWidth(),image.format().components()));
                GlStateManager._bindTexture(texture);
                // Let MC install the real filter and wrap state once. Remaining
                // full-width rows have the same format and no horizontal skip.
                if(row==0||image.format()!=NativeImage.Format.RGBA
                        ||!((Object)image instanceof PreparedImageAccess access)){
                    image.upload(level,0,row,0,row,image.getWidth(),height,blur,clamp,false,false);
                    if(row==0&&height<image.getHeight()&&image.format()==NativeImage.Format.RGBA
                            &&(Object)image instanceof PreparedImageAccess)preparePixels();
                }else{
                    long base=access.destiny2mod$rgbaAddress();
                    if(base==0)throw new IllegalStateException("Closed upload source");
                    try{
                        state.beginPackedRows(this);
                        submitRows(base+(long)rowBytes*row,level,row,image.getWidth(),height);
                    }finally{java.lang.ref.Reference.reachabilityFence(image);}
                }
                row+=height;slices++;bytes+=(long)rowBytes*height;submittedBytes+=(long)rowBytes*height;
                return row==image.getHeight();
            }
            @Override public void close(){if(owned&&!released){released=true;image.close();}}
        }
    }
    private record Queued(Step step,Flight flight){}
    private static final class Flight {
        int remaining;boolean canceled;
        final Map<Object,Runnable> textures=new IdentityHashMap<>();
        void finished(){
            for(var texture:textures.keySet()){
                var flights=IN_FLIGHT.get(texture);
                if(flights!=null){flights.remove(this);if(flights.isEmpty())IN_FLIGHT.remove(texture);}
            }
            if(remaining==0)textures.clear();
        }
    }
    private interface Step extends AutoCloseable {boolean advance(UploadState state);void close();}
    public static final class Scope implements AutoCloseable {
        private final Batch batch,previous;private final Flight previousFlight;private boolean closed;
        private Scope(Batch batch){
            this.batch=batch;previous=CURRENT.get();previousFlight=batch.active;
            batch.active=new Flight();batch.owned.add(batch.active);CURRENT.set(batch);
        }
        @Override public void close(){if(closed)return;closed=true;batch.active=previousFlight;if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
    }
}
