package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.entity.LivingEntity;

/** Scoped to the entity's held-item layer, excluding GUI previews and dropped items. */
public final class HeldWeaponRenderContext implements AutoCloseable {
    public record Frame(LivingEntity owner,float partialTick) {}
    private static Frame current;
    private final Frame previous;
    private HeldWeaponRenderContext(LivingEntity owner,float partial) {previous=current;current=new Frame(owner,partial);}
    public static HeldWeaponRenderContext begin(LivingEntity owner,float partial) {return new HeldWeaponRenderContext(owner,partial);}
    public static Frame current() {return current;}
    @Override public void close() {current=previous;}
}
