package com.atlanticpho.destiny2mod.client.sound;

import java.util.IdentityHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Main-thread ownership of actual sound requests while the audio executor
 * allocates their channels. No idle channel reserve, timeout or replay of
 * completed sounds. The ordinary engine consumes each ready channel once. */
public final class NativeSoundStartQueue<S,H> {
    private static final class Request<H> {
        CompletableFuture<H> future;
        boolean ready,consumed;
    }
    private final IdentityHashMap<S,Request<H>> pending=new IdentityHashMap<>();

    public boolean hasRequest(S sound){return pending.containsKey(sound);}
    public boolean ready(S sound){var request=pending.get(sound);return request!=null&&request.ready;}

    public void submit(S sound,Supplier<CompletableFuture<H>> acquire,Consumer<Runnable> main,
            Predicate<S> valid,Consumer<S> replay,Consumer<H> release,BiConsumer<S,Throwable> failure){
        if(pending.containsKey(sound))return;
        var request=new Request<H>();pending.put(sound,request);
        try{request.future=java.util.Objects.requireNonNull(acquire.get());}
        catch(RuntimeException|Error ex){pending.remove(sound,request);throw ex;}
        request.future.whenComplete((handle,error)->main.accept(()->{
            if(pending.get(sound)!=request){if(handle!=null)release.accept(handle);return;}
            if(error!=null){pending.remove(sound);failure.accept(sound,error);return;}
            try{
                if(!valid.test(sound))return;
                request.ready=true;
                replay.accept(sound);
            }
            finally{
                pending.remove(sound,request);
                if(!request.consumed&&handle!=null)release.accept(handle);
            }
        }));
    }

    /** A null result means this is not a resumed request. A completed future
     * containing null preserves the engine's real channel-capacity failure. */
    public CompletableFuture<H> take(S sound){
        var request=pending.get(sound);
        if(request==null||!request.ready||request.consumed)return null;
        request.consumed=true;return request.future;
    }
    public void cancel(S sound){pending.remove(sound);}
    public void cancelMatching(Predicate<S> selected){pending.keySet().removeIf(selected);}
    public void clear(){pending.clear();}
}
