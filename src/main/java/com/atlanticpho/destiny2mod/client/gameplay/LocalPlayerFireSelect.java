package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.event.common.GunFireSelectEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerFireSelect;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerFireSelect 一致（1.21.1 适配）。
 * 裁剪：AbstractGunItem.fireSelect 改为项目 GunItem.fireSelect。
 */
public class LocalPlayerFireSelect {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;

    public LocalPlayerFireSelect(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void fireSelect() {
        if (this.data.clientStateLock) {
            return;
        }
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        var index=TimelessAPI.getClientGunIndex(iGun.getGunId(gunItemStack)).orElse(null);
        if(index==null||index.getGunData().getFireModeSet().size()<2)return;
        if (NeoForge.EVENT_BUS.post(new GunFireSelectEvent(this.player, gunItemStack, LogicalSide.CLIENT)).isCanceled()) {
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(display -> {
            SoundPlayManager.playFireSelectSound(this.player, display);
            NetworkHandler.sendToServer(new ClientMessagePlayerFireSelect(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(gunItemStack)));
            if (iGun instanceof com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem gunItem) {
                ShooterDataHolder dataHolder = LocalPlayerFireSelect.getDataHolder(this.player);
                gunItem.fireSelect(dataHolder, gunItemStack);
            }
            AttachmentPropertyManager.postChangeEvent(this.player, gunItemStack);
            AnimationStateMachine stateMachine = display.getAnimationStateMachine();
            if (stateMachine != null) {
                stateMachine.trigger("fire_select");
            }
        });
    }

    /** 从玩家身上取 ShooterDataHolder（IGunOperator.getDataHolder()）。 */
    private static ShooterDataHolder getDataHolder(net.minecraft.world.entity.LivingEntity player) {
        return (ShooterDataHolder) com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getDataHolder();
    }
}
