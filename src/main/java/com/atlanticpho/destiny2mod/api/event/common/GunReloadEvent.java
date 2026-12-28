package com.atlanticpho.destiny2mod.api.event.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;

/**
 * 与 TACZ com.tacz.guns.api.event.common.GunReloadEvent 一致。
 * NeoForge 1.21.1 用 ICancellableEvent 接口替代 Forge 的 isCancelable() 覆写。
 */
public class GunReloadEvent extends Event implements KubeJSGunEventPoster<GunReloadEvent>, net.neoforged.bus.api.ICancellableEvent {
    private final LivingEntity entity;
    private final ItemStack gunItemStack;
    private final LogicalSide logicalSide;

    public GunReloadEvent(LivingEntity entity, ItemStack gunItemStack, LogicalSide logicalSide) {
        this.entity = entity;
        this.gunItemStack = gunItemStack;
        this.logicalSide = logicalSide;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    public ItemStack getGunItemStack() {
        return this.gunItemStack;
    }

    public LogicalSide getLogicalSide() {
        return this.logicalSide;
    }
}
