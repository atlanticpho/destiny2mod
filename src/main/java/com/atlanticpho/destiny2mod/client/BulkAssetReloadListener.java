package com.atlanticpho.destiny2mod.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.resource.ContextAwareReloadListener;

/** Avoid overlapping the large DDS, preview, control and triangle workspaces.
 * Only prepare is ordered. Never wait for MC's apply barrier on the worker. */
public abstract class BulkAssetReloadListener<T> extends ContextAwareReloadListener implements PreparableReloadListener {
    private static CompletableFuture<Void> tail=CompletableFuture.completedFuture(null);

    protected abstract T prepare(ResourceManager manager,ProfilerFiller profiler);
    protected abstract void apply(T result,ResourceManager manager,ProfilerFiller profiler);

    @Override public final CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager manager,
            ProfilerFiller preparation,ProfilerFiller application,Executor background,Executor game){
        CompletableFuture<T> data;
        synchronized(BulkAssetReloadListener.class){
            data=tail.thenApplyAsync(unused->prepare(manager,preparation),background);
            // The owner's future propagates failures. Drop both payload and exception
            // on the ordering edge so later reloads cannot retain an old generation.
            tail=data.handle((result,error)->null);
        }
        return data.thenCompose(barrier::wait).thenAcceptAsync(result->apply(result,manager,application),game);
    }
}
