package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerBoltGun;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerBolt 一致（1.21.1 适配）。
 */
public class LocalPlayerBolt {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;
    private long boltStartMs = 0L;

    public LocalPlayerBolt(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void bolt() {
        if (this.data.clientStateLock) {
            return;
        }
        if (this.data.isBolting) {
            return;
        }
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        GunData gunData = TimelessAPI.getClientGunIndex(gunId).map(index -> index.getGunData()).orElse(null);
        if (gunData == null) {
            return;
        }
        if (iGun.isOverHeat(gunItemStack)) {
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(display -> this.doBolt(iGun, gunItemStack, gunData, display));
    }

    private void doBolt(IGun iGun, ItemStack gunItemStack, GunData gunData, GunDisplayInstance display) {
        IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
        Bolt boltType = gunData.getBolt();
        if (boltType != Bolt.MANUAL_ACTION) {
            return;
        }
        if (!this.data.pumpNeedsBolt) {
            return; // 本地节奏状态：无需拉栓
        }
        this.data.lockState(IGunOperator::getSynIsBolting);
        this.data.isBolting = true;
        // 时点判断：bolt 开始播放即还清欠账。否则换弹取消包处理的空窗期里
        // isBolting 被重置 + pumpNeedsBolt 残留 → 主轨道空闲时重复触发第二次 bolt。
        this.data.pumpNeedsBolt = false;
        this.boltStartMs = System.currentTimeMillis();
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.chamber(this.player,gunItemStack);
        this.data.pumpBoltStartMs = this.boltStartMs;
        NetworkHandler.sendToServer(new ClientMessagePlayerBoltGun());
        AnimationStateMachine stateMachine = display.getAnimationStateMachine();

        if (stateMachine != null) {
            SoundPlayManager.playBoltSound(this.player, display);
            stateMachine.trigger("bolt");
        }
    }

    public void tickAutoBolt() {
        if(!data.isBolting&&!data.pumpNeedsBolt)return;
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            this.data.isBolting = false;
            return;
        }
        // 仅泵动枪参与本地节奏
        var index=TimelessAPI.getClientGunIndex(iGun.getGunId(gunItemStack)).orElse(null);
        if(index==null||index.getGunData().getBolt()!=Bolt.MANUAL_ACTION){
            return;
        }
        long now = System.currentTimeMillis();
        // 换弹中：MAIN 轨道让位给换弹动画（bolt 暂停钉制），pumpNeedsBolt 保留——
        // 换弹结束后在此处自动补播 bolt（欠账）。
        // 判定用本地换弹意图：RELOAD_STATE 的客户端同步不可靠（synReloading 恒 false）。
        if (this.data.clientReloading) {
            this.data.isBolting = false;
            return;
        }
        // 拉栓进行中：bolt 动画进度钉制跟随射速间隔（与服务端冷却链同源 getShootInterval，
        // perk/技能加射速时动画自动加速），动画播完（= 间隔结束）即完成本轮，可立即开下一枪
        if (this.data.isBolting) {
            long intervalMs = Math.max(100L,(long)index.getGunData().getShootInterval(player,iGun.getFireMode(gunItemStack)));
            long elapsed = now - this.boltStartMs;
            AnimationStateMachine stateMachine = TimelessAPI.getGunDisplay(gunItemStack)
                .map(GunDisplayInstance::getAnimationStateMachine).orElse(null);
            if (stateMachine != null && stateMachine.getContext() != null) {
                int track = stateMachine.getContext().getTrack(0, 4); // STATIC_TRACK_LINE, MAIN_TRACK
                if (track >= 0) {
                    float progress = Math.min(1.0f, elapsed / (float) Math.max(1L, intervalMs));
                    stateMachine.getContext().setAnimationProgress(track, progress, true);
                }
            }
            if (elapsed >= intervalMs) {
                this.data.isBolting = false;
                this.data.pumpNeedsBolt = false;
            }
            return;
        }
        // 射击后立即自动泵动：shoot 动画在独立 GUN_KICK 轨道，与 MAIN 轨道的 bolt 动画互不冲突；
        // 主轨道被换弹等占用时等待，动画结束后自动补播 bolt
        if (this.data.pumpNeedsBolt && mainTrackIdle()) {
            this.bolt();
        }
    }

    /** 主轨道（bolt 动画所在轨道）是否空闲：空闲 = 上一段动画已播完/被 hold。 */
    private boolean mainTrackIdle() {
        return TimelessAPI.getGunDisplay(this.player.getMainHandItem()).map(display -> {
            AnimationStateMachine stateMachine = display.getAnimationStateMachine();
            if (stateMachine == null || stateMachine.getContext() == null) {
                return true;
            }
            int track = stateMachine.getContext().getTrack(0, 4); // STATIC_TRACK_LINE, MAIN_TRACK
            if (track < 0) {
                return true;
            }
            return stateMachine.getContext().isStopped(track) || stateMachine.getContext().isHolding(track);
        }).orElse(true);
    }


}
