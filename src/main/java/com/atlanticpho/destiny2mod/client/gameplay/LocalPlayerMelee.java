package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunMeleeEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerMelee;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.MeleeData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunDefaultMeleeData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunMeleeData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerMelee 一致（1.21.1 适配）。
 */
public class LocalPlayerMelee {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;

    public LocalPlayerMelee(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void melee() {
        if (this.data.clientStateLock) {
            return;
        }
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        GunDisplayInstance display = TimelessAPI.getGunDisplay(gunItemStack).orElse(null);
        if (display == null) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        ResourceLocation muzzleId = iGun.getAttachmentId(gunItemStack, AttachmentType.MUZZLE);
        MeleeData muzzleMelee = this.getMeleeData(muzzleId);
        if (muzzleMelee != null) {
            this.doMuzzleMelee(display);
            return;
        }
        ResourceLocation stockId = iGun.getAttachmentId(gunItemStack, AttachmentType.STOCK);
        MeleeData stockMelee = this.getMeleeData(stockId);
        if (stockMelee != null) {
            this.doStockMelee(display);
            return;
        }
        TimelessAPI.getClientGunIndex(gunId).ifPresent(index -> {
            GunMeleeData meleeData = index.getGunData().getMeleeData();
            if (meleeData == null) {
                return;
            }
            GunDefaultMeleeData defaultMeleeData = meleeData.getDefaultMeleeData();
            if (defaultMeleeData == null) {
                return;
            }
            String animationType = defaultMeleeData.getAnimationType();
            if ("melee_stock".equals(animationType)) {
                this.doStockMelee(display);
            } else {
                this.doPushMelee(display);
            }
        });
    }

    private boolean prepareMelee() {
        if (NeoForge.EVENT_BUS.post(new GunMeleeEvent(this.player, this.player.getMainHandItem(), LogicalSide.CLIENT)).isCanceled()) return false;
        this.data.lockState(operator -> operator.getSynMeleeCoolDown() > 0);
        return true;
    }

    private void doMuzzleMelee(GunDisplayInstance display) {
        if (!prepareMelee()) {
            return;
        }
        SoundPlayManager.playMeleeBayonetSound(this.player, display);
        NetworkHandler.sendToServer(new ClientMessagePlayerMelee());
        AnimationStateMachine stateMachine = display.getAnimationStateMachine();
        if (stateMachine != null) {
            stateMachine.trigger("bayonet_muzzle");
        }
    }

    private void doStockMelee(GunDisplayInstance display) {
        if (!prepareMelee()) {
            return;
        }
        SoundPlayManager.playMeleeStockSound(this.player, display);
        NetworkHandler.sendToServer(new ClientMessagePlayerMelee());
        AnimationStateMachine stateMachine = display.getAnimationStateMachine();
        if (stateMachine != null) {
            stateMachine.trigger("bayonet_stock");
        }
    }

    private void doPushMelee(GunDisplayInstance display) {
        if (!prepareMelee()) {
            return;
        }
        SoundPlayManager.playMeleePushSound(this.player, display);
        NetworkHandler.sendToServer(new ClientMessagePlayerMelee());
        AnimationStateMachine stateMachine = display.getAnimationStateMachine();
        if (stateMachine != null) {
            stateMachine.trigger("bayonet_push");
        }
    }

    private MeleeData getMeleeData(ResourceLocation attachmentId) {
        if (DefaultAssets.isEmptyAttachmentId(attachmentId)) {
            return null;
        }
        return TimelessAPI.getClientAttachmentIndex(attachmentId).map(ClientAttachmentIndex::getData).map(AttachmentData::getMeleeData).orElse(null);
    }
}
