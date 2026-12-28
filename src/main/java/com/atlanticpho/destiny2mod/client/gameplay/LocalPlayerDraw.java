package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.client.other.KeepingItemRenderer;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunDrawEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerDrawGun;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerDraw 一致（1.21.1 适配）。
 */
public class LocalPlayerDraw {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;

    public LocalPlayerDraw(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void draw(ItemStack previousGunItem) {
        this.data.retireActions();
        this.resetData();
        // 泵动枪：切枪后直接可射（不再强制先拉栓）
        this.data.pumpNeedsBolt = false;
        this.data.isBolting = false;
        ItemStack currentGunItem = this.player.getMainHandItem();
        long drawTime = System.currentTimeMillis() - this.data.clientDrawTimestamp;
        IGun currentGun = IGun.getIGunOrNull(currentGunItem);
        IGun previousGun = IGun.getIGunOrNull(previousGunItem);
        if (drawTime >= 0) {
            drawTime = this.getDrawTime(previousGunItem, previousGun, drawTime);
        }
        if (currentGun != null && previousGun != null) {
            var currentDisplay = TimelessAPI.getGunDisplay(currentGunItem).orElse(null);
            if (currentDisplay != null && currentDisplay == TimelessAPI.getGunDisplay(previousGunItem).orElse(null)) {
                // Identical models share one controller. Keeping the old
                // instance would overwrite the new context during rendering.
                drawTime = 0L;
                this.data.clientDrawTimestamp = System.currentTimeMillis();
            }
        }
        long time = Math.abs(drawTime);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode != null) {
            minecraft.gameMode.stopDestroyBlock();
            // Hotbar keys are processed after vanilla's gameMode.tick(). Flush
            // the new selection first so server draw observes the same item.
            ((com.atlanticpho.destiny2mod.mixin.client.MultiPlayerGameModeAccessor) minecraft.gameMode)
                .destiny2mod$ensureHasSentCarriedItem();
        }
        NetworkHandler.sendToServer(new ClientMessagePlayerDrawGun(this.data.reloadIntent.equipment(),this.player.getInventory().selected));
        NeoForge.EVENT_BUS.post(new GunDrawEvent(this.player, previousGunItem, currentGunItem, LogicalSide.CLIENT));
        if (drawTime >= 0) {
            this.doPutAway(previousGunItem, previousGun, time);
        }
        if (currentGun != null) {
            // 本地切枪冷却：draw_time（毫秒）后禁止射击，避免同步延迟下客户端已播开枪动画但服务端拒绝
            ResourceLocation currentGunId = currentGun.getGunId(currentGunItem);
            float drawMs = TimelessAPI.getClientGunIndex(currentGunId)
                .map(index -> index.getGunData().getDrawTime() * 1000.0f * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(currentGunItem,"draw")).orElse(0.0f);
            this.data.clientShootReadyTimestamp = System.currentTimeMillis() + time + (long) drawMs;
            com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.draw(this.player,currentGunItem,time);
            this.doDraw(currentGunItem, time);
            AttachmentPropertyManager.postChangeEvent(this.player, currentGunItem);
        }
    }

    private void doDraw(ItemStack currentGunItem, long time) {
        TimelessAPI.getGunDisplay(currentGunItem).ifPresent(display -> {
            AnimationStateMachine stateMachine = display.getAnimationStateMachine();
            if (stateMachine == null) {
                return;
            }
            if (stateMachine.isInitialized()) {
                stateMachine.exit();
            }
            GunAnimationStateContext context = GunAnimationStateContext.takeForDraw();
            context.setCurrentGunItem(currentGunItem);
            stateMachine.setContext(context);
            stateMachine.initialize();
            int selectedSlot = this.player.getInventory().selected;
            long scheduledGeneration=this.data.actionGeneration;
            String requestedId=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(currentGunItem);
            if (this.data.drawFuture != null) {
                this.data.drawFuture.cancel(false);
            }
            this.data.drawFuture = LocalPlayerDataHolder.SCHEDULED_EXECUTOR_SERVICE.schedule(() -> {
                Minecraft.getInstance().submitAsync(() -> {
                    ItemStack held = this.player.getMainHandItem();
                    IGun heldGun = IGun.getIGunOrNull(held);
                    IGun drawnGun = IGun.getIGunOrNull(currentGunItem);
                    // The server can assign an instance ID to a fresh gun
                    // during put-away. Do not lose its pending ready clip.
                    if (scheduledGeneration!=this.data.actionGeneration || Minecraft.getInstance().player != this.player || heldGun == null || drawnGun == null
                        || this.player.getInventory().selected != selectedSlot
                        || !heldGun.getGunId(held).equals(drawnGun.getGunId(currentGunItem))
                        || (!requestedId.isEmpty()&&!requestedId.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held)))
                        || stateMachine.getContext() != context || !stateMachine.isInitialized()) return;
                    if (com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.scheduledDraw(this.player, stateMachine)) return;
                    context.setCurrentGunItem(held);
                    stateMachine.trigger("draw");
                    SoundPlayManager.stopPlayGunSound();
                    SoundPlayManager.playDrawSound(this.player, display);
                });
            }, time, TimeUnit.MILLISECONDS);
        });
    }

    private void doPutAway(ItemStack previousGunItem, IGun previousGun, long time) {
        if (previousGun == null) {
            return;
        }
        TimelessAPI.getGunDisplay(previousGunItem).ifPresent(display -> {
            if (display == TimelessAPI.getGunDisplay(this.player.getMainHandItem()).orElse(null)) return;
            long requested = this.data.actionGeneration;
            Minecraft.getInstance().submitAsync(() -> {
                if(requested!=this.data.actionGeneration||Minecraft.getInstance().player!=this.player)return;
                SoundPlayManager.stopPlayGunSound();
                SoundPlayManager.playPutAwaySound(this.player, display);
            });
            AnimationStateMachine<GunAnimationStateContext> stateMachine = display.getAnimationStateMachine();
            if (stateMachine != null) {
                stateMachine.processContextIfExist(context -> {
                    context.setPutAwayTime(time / 1000.0f);
                    context.setCurrentGunItem(previousGunItem);
                });
                // The tick driver may already have detached this machine after
                // a menu click. Re-enter with the previous weapon snapshot so
                // its real put-away clip can still render during keep().
                if (stateMachine.getContext() != null && !stateMachine.isInitialized()) stateMachine.initialize();
                stateMachine.trigger("put_away");
                KeepingItemRenderer.getRenderer().keep(previousGunItem, time);
                if (stateMachine.isInitialized()) {
                    stateMachine.exit();
                }
            }
        });
    }

    private long getDrawTime(ItemStack previousGunItem, IGun previousGun, long drawTime) {
        if (previousGun != null) {
            ResourceLocation gunId = previousGun.getGunId(previousGunItem);
            float putAwayTime = TimelessAPI.getClientGunIndex(gunId).map(index -> index.getGunData().getPutAwayTime() * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(previousGunItem,"put_away")).orElse(0.0f);
            if (drawTime > putAwayTime * 1000.0f) {
                drawTime = (long) (putAwayTime * 1000.0f);
            }
            this.data.clientDrawTimestamp = System.currentTimeMillis() + drawTime;
        } else {
            drawTime = 0L;
            this.data.clientDrawTimestamp = System.currentTimeMillis();
        }
        return drawTime;
    }

    private void resetData() {
        com.atlanticpho.destiny2mod.client.render.NativeSpinUpInput.clear(this.player);
        com.atlanticpho.destiny2mod.client.sound.NativeWeaponSequenceAudio.stop(this.player);
        this.player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get(), 0L);
        this.player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get(), 0L);
        this.data.lockState(operator -> operator.getSynDrawCoolDown() > 0);
        this.data.isShootRecorded = true;
        this.data.clientShootTimestamp = -1L;
        this.data.clientIsAiming = false;
        this.data.clientAimingProgress = 0.0f;
        this.data.clientAimingTimestamp = System.currentTimeMillis();
        LocalPlayerDataHolder.oldAimingProgress = 0.0f;
        this.data.isBolting = false;
        this.data.clientReloading = false;
        this.data.reloadIntent.clear();
    }
}
