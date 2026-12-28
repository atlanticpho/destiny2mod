package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

/** 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerDataHolder 逐字一致（1.21.1 无 @OnlyIn）。 */
public class LocalPlayerDataHolder {
    public static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newScheduledThreadPool(2, Thread.ofPlatform().daemon().name("D2-input-",0).factory());
    public long clientBaseTimestamp = -1L;
    public static float oldAimingProgress = 0.0f;
    public static long clientClickButtonTimestamp = -1L;
    private final LocalPlayer player;
    public volatile long clientShootTimestamp = -1L;
    public volatile long clientLastShootTimestamp = -1L;
    public volatile boolean isShootRecorded = true;
    public volatile boolean clientStateLock = false;
    public boolean isBolting = false;
    public float clientAimingProgress = 0.0f;
    public long clientAimingTimestamp = -1L;
    public boolean clientIsAiming = false;
    public long clientDrawTimestamp = -1L;
    /** 本地切枪冷却结束时刻（毫秒）：切枪后到该时刻前禁止射击，避免同步延迟下播放了开枪动画但服务端拒绝。 */
    public volatile long clientShootReadyTimestamp = -1L;
    /** 泵动枪（manual_action）本地节奏状态：true = 需要拉栓（切枪/射击后置位，bolt 动画时长后解除）。
     *  纯客户端状态，不落物品数据——服务端射速冷却（rpm 间隔 ≥ bolt 时长）已保证权威性。 */
    public volatile boolean pumpNeedsBolt = true;
    public volatile long pumpBoltStartMs = 0L;
    /** Reload prediction; required empty-magazine feeding cannot be canceled by attack input. */
    public volatile boolean clientReloading = false;
    public final com.atlanticpho.destiny2mod.combat.ReloadIntent.Client reloadIntent = new com.atlanticpho.destiny2mod.combat.ReloadIntent.Client();
    /** Prediction/acknowledgement observation time; never an arbitrary cancel window. */
    public volatile long clientReloadingSinceMs = 0L;
    /** Frozen native fire-readiness deadline, independent of visual clip end. */
    public volatile long clientReloadReadyTimestamp = 0L;
    @Nullable
    public ScheduledFuture<?> drawFuture = null;
    ScheduledFuture<?> shotFuture;
    long actionGeneration, shotGeneration;

    void retireActions() {
        actionGeneration++;
        shotGeneration++;
        if (drawFuture != null) drawFuture.cancel(false);
        if (shotFuture != null) shotFuture.cancel(false);
        drawFuture = shotFuture = null;
    }
    @Nullable
    public Predicate<IGunOperator> lockedCondition = null;
    public long lockTimestamp = -1L;

    public LocalPlayerDataHolder(LocalPlayer player) {
        this.player = player;
    }

    public void lockState(@Nullable Predicate<IGunOperator> lockedCondition) {
        this.clientStateLock = true;
        this.lockTimestamp = System.currentTimeMillis();
        this.lockedCondition = lockedCondition;
    }

    public void tickStateLock() {
        IGunOperator gunOperator = IGunOperator.fromLivingEntity(this.player);
        ReloadState reloadState = gunOperator.getSynReloadState();
        // 状态锁时长与切枪冷却 draw_time(150ms) 对齐：若保留 250ms，draw 冷却 150ms 结束后仍会被锁
        // 到 250ms，客户端无法在 150ms 后射击（服务端已允许）。
        long maxLockTime = 150L;
        long lockTime = System.currentTimeMillis() - this.lockTimestamp;
        if (lockTime < maxLockTime && this.lockedCondition != null && !this.lockedCondition.test(gunOperator)) {
            return;
        }
        this.lockedCondition = null;
        long shootCoolDown = gunOperator.getSynShootCoolDown();
        long drawCoolDown = gunOperator.getSynDrawCoolDown();
        if (reloadState.getStateType().isReloading()) {
            if (com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.isTraceEnabled())
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.trace("[StateLock] reloading: {}", reloadState.getStateType());
            return;
        }
        if (shootCoolDown > 0L) {
            if (com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.isTraceEnabled())
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.trace("[StateLock] shootCoolDown={}", shootCoolDown);
            return;
        }
        if (drawCoolDown > 0L) {
            if (com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.isTraceEnabled())
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.trace("[StateLock] drawCoolDown={}", drawCoolDown);
            return;
        }
        if (gunOperator.getSynIsBolting()) {
            if (com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.isTraceEnabled())
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.trace("[StateLock] bolting");
            return;
        }
        if (gunOperator.getSynMeleeCoolDown() > 0L) {
            if (com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.isTraceEnabled())
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.trace("[StateLock] meleeCoolDown={}", gunOperator.getSynMeleeCoolDown());
            return;
        }
        this.clientStateLock = false;
    }

    public void reset() {
        retireActions();
        this.lockedCondition = null;
        this.pumpNeedsBolt = false;
        this.clientDrawTimestamp = this.clientShootReadyTimestamp = -1L;
        this.reloadIntent.clear();
        this.clientReloading = false;
        this.clientReloadReadyTimestamp = 0L;
        this.isShootRecorded = true;
        this.clientShootTimestamp = -1L;
        this.clientIsAiming = false;
        this.clientAimingProgress = 0.0f;
        oldAimingProgress = 0.0f;
        this.isBolting = false;
        this.clientStateLock = false;
    }
}
