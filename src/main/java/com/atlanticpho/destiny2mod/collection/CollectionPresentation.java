package com.atlanticpho.destiny2mod.collection;
/** Dist-safe presentation hook. Network identity changes admit GPU resources
 * before the entity's next tick/draw; servers never load client classes. */
public final class CollectionPresentation {
    public static java.util.function.BiConsumer<net.minecraft.world.entity.Entity,String> prepareClient=(entity,id)->{};
    private CollectionPresentation(){}
}
