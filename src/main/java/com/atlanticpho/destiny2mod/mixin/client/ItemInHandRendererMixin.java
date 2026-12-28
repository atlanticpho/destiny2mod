package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.api.client.event.BeforeRenderHandEvent;
import com.atlanticpho.destiny2mod.api.client.other.KeepingItemRenderer;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 与 TACZ com.tacz.guns.mixin.client.ItemInHandRendererMixin 逐字一致（1.21.1 适配 renderHandsWithItems 签名/NeoForge 事件总线）。 */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin implements KeepingItemRenderer {
    @Shadow
    private float mainHandHeight;
    @Shadow
    private float oMainHandHeight;
    @Shadow
    private ItemStack mainHandItem;
    @Unique
    private ItemStack tacz$KeepItem;
    @Unique private LocalPlayer tacz$keepOwner;
    @Unique
    private long tacz$KeepTimeMs;
    @Unique
    private long tacz$KeepTimestamp;

    @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
    public void beforeHandRender(float pPartialTicks, PoseStack pMatrixStack, MultiBufferSource.BufferSource pBuffer, LocalPlayer pPlayerEntity, int pCombinedLight, CallbackInfo ci) {
        com.atlanticpho.destiny2mod.client.render.NativeSongOfFlamePresentation.captureFirstPersonParent(pMatrixStack,pPlayerEntity,pPartialTicks);
        NeoForge.EVENT_BUS.post(new BeforeRenderHandEvent(pMatrixStack));
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void cancelEquippedProgress(CallbackInfo ci) {
        long time;
        var player=Minecraft.getInstance().player;
        if(player!=this.tacz$keepOwner){
            if(this.tacz$KeepItem!=null&&this.mainHandItem==this.tacz$KeepItem)this.mainHandItem=ItemStack.EMPTY;
            this.tacz$KeepItem=null;this.tacz$keepOwner=null;
        }
        if(player==null)return;
        if (this.tacz$KeepItem != null && (time = System.currentTimeMillis() - this.tacz$KeepTimestamp) < this.tacz$KeepTimeMs) {
            this.mainHandHeight = 1.0f;
            this.oMainHandHeight = 1.0f;
            this.mainHandItem = this.tacz$KeepItem;
            return;
        }
        this.tacz$KeepItem=null;this.tacz$keepOwner=null;
        ItemStack itemStack = Minecraft.getInstance().player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(itemStack);
        if (iGun != null) {
            this.mainHandHeight = 1.0f;
            this.oMainHandHeight = 1.0f;
            this.mainHandItem = itemStack;
        }
    }

    @Unique
    @Override
    public void keep(ItemStack itemStack, long timeMs) {
        long time = System.currentTimeMillis() - this.tacz$KeepTimestamp;
        if(this.tacz$KeepItem!=null&&this.tacz$keepOwner==Minecraft.getInstance().player&&time < this.tacz$KeepTimeMs) {
            return;
        }
        this.tacz$keepOwner=Minecraft.getInstance().player;
        this.tacz$KeepItem=itemStack;
        this.mainHandItem = itemStack;
        this.tacz$KeepTimeMs = timeMs;
        this.tacz$KeepTimestamp = System.currentTimeMillis();
    }

    @Override
    public ItemStack getCurrentItem() {
        return this.mainHandItem;
    }
}
