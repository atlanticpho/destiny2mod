package com.atlanticpho.destiny2mod.client.sound;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Owns a requested decoder until its host channel closes it. In particular,
 * ChannelHandle.execute silently drops an attach callback after release, so a
 * published stream must remain owned across that asynchronous handoff. */
public final class NativeFutzBoxLease<T extends Closeable> {
    private static final Object LOCK=new Object();
    // Only real source requests enter this set, after the effect pool allocates
    // their channel. Close, cancellation and failed decode all remove them.
    private static final Set<NativeFutzBoxLease<?>> OWNED=Collections.newSetFromMap(new IdentityHashMap<>());
    private static long generation;
    private final Consumer<Throwable> closeFailure;
    private T ready;
    private boolean started,cancelled;
    private long openedGeneration;

    public NativeFutzBoxLease(Consumer<Throwable> closeFailure){this.closeFailure=closeFailure;}

    public <D extends Closeable> CompletableFuture<T> open(Supplier<CompletableFuture<D>> request,Function<D,T> wrap){
        synchronized(LOCK){
            if(started)throw new IllegalStateException("Tail decoder requested twice");
            started=true;
            if(cancelled)return CompletableFuture.failedFuture(new CancellationException("Tail sound stopped"));
            openedGeneration=generation;OWNED.add(this);
        }
        CompletableFuture<D> decoded;
        try{decoded=request.get();}
        catch(RuntimeException failure){released();return CompletableFuture.failedFuture(failure);}
        CompletableFuture<T> result=decoded.thenApply(source->{
            RuntimeException failure=null;
            synchronized(LOCK){
                if(cancelled||openedGeneration!=generation)failure=new CancellationException("Tail sound stopped before attachment");
                else try{ready=wrap.apply(source);return ready;}
                catch(RuntimeException error){failure=error;}
                OWNED.remove(this);
            }
            close(source);throw failure;
        });
        result.whenComplete((value,failure)->{
            if(result.isCancelled())cancel();
            else if(failure!=null)released();
        });
        return result;
    }

    /** Called by the actual stream's close, including the normal EOF path. */
    public void released(){synchronized(LOCK){ready=null;OWNED.remove(this);}}

    public void cancel(){
        T stream;
        synchronized(LOCK){cancelled=true;stream=ready;ready=null;OWNED.remove(this);}
        if(stream!=null)close(stream);
    }

    /** stopAll covers both pending futures and already published streams. No
     * stream is closed under LOCK: close also serializes with the PCM reader. */
    public static void stopAll(){
        var closing=new ArrayList<NativeFutzBoxLease<?>>();
        synchronized(LOCK){
            generation++;
            for(var lease:OWNED){lease.cancelled=true;closing.add(lease);}
            OWNED.clear();
        }
        closing.forEach(NativeFutzBoxLease::cancel);
    }

    private void close(Closeable stream){
        try{stream.close();}catch(Exception failure){closeFailure.accept(failure);}
    }
}
