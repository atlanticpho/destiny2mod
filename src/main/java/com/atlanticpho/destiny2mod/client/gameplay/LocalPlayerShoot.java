package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.index.ClientGunIndex;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerCancelReload;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot;
import com.atlanticpho.destiny2mod.resource.modifier.custom.SilenceModifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.sound.SoundManager;
import it.unimi.dsi.fastutil.Pair;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerShoot 一致（1.21.1 适配）。
 * 裁剪：TACZ 在定时任务里用 ((ScheduledFuture) Thread.currentThread()).cancel 取消，本项目改为持有 future 显式取消（语义等价）。
 */
public class LocalPlayerShoot {
    private static final Predicate<IGunOperator> SHOOT_LOCKED_CONDITION = operator -> operator.getSynShootCoolDown() > 0;
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;
    private long burstReadyAt;
    // Render callbacks can only dispatch on a frame boundary. Keep the ideal
    // phase for this held trigger without shifting animation or network stamps.
    private long autoPhase,autoStamp,autoTrigger;
    private String autoWeapon;
    private boolean continuingAuto(ItemStack stack,long stamp){
        return stamp>0&&stamp==autoStamp&&autoTrigger==com.atlanticpho.destiny2mod.client.input.ShootInputHandler.triggerSequence()
            &&autoWeapon!=null&&autoWeapon.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack));
    }

    public LocalPlayerShoot(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public ShootResult shoot() {
        ShootResult result = shootInternal();
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Shoot] result={}", result);
        return result;
    }

    private ShootResult shootInternal() {
        if (System.currentTimeMillis() < burstReadyAt) return ShootResult.COOL_DOWN;
        if(com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy())return ShootResult.COOL_DOWN;
        if (System.currentTimeMillis() - LocalPlayerDataHolder.clientClickButtonTimestamp < 50L) {
            return ShootResult.COOL_DOWN;
        }
        if (!this.data.isShootRecorded) {
            return ShootResult.COOL_DOWN;
        }
        if (this.data.clientStateLock && !this.data.clientReloading) {
            if (this.data.lockedCondition != null && this.data.lockedCondition != SHOOT_LOCKED_CONDITION) {
                this.data.isShootRecorded = true;
                return ShootResult.IS_DRAWING;
            }
        }
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return ShootResult.NOT_GUN;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        Optional<ClientGunIndex> gunIndexOptional = TimelessAPI.getClientGunIndex(gunId);
        GunDisplayInstance display = TimelessAPI.getGunDisplay(gunItemStack).orElse(null);
        if (gunIndexOptional.isEmpty() || display == null) {
            return ShootResult.ID_NOT_EXIST;
        }
        ClientGunIndex gunIndex = gunIndexOptional.get();
        GunData gunData = gunIndex.getGunData();
        boolean wantsReloadInterrupt = false;
        // Ready ammunition, not bolt type or an arbitrary 400ms delay, decides
        // whether firing may interrupt an optional continuation/visual tail.
        // An empty magazine must keep its required feed, including bow re-nock.
        if (this.data.clientReloading
                || IGunOperator.fromLivingEntity(this.player).getSynReloadState().getStateType().isReloading()) {
            if (iGun.getCurrentAmmoCount(gunItemStack) <= 0) return ShootResult.IS_RELOADING;
            // Native insertion may precede fire readiness. Neither a freshly
            // filled magazine nor the still-playing visual tail is that gate.
            if (com.atlanticpho.destiny2mod.item.GunDataAccess.hasNativeMagazineCompletion(gunItemStack)
                    && (this.data.clientReloadReadyTimestamp <= 0
                        || System.currentTimeMillis() < this.data.clientReloadReadyTimestamp))
                return ShootResult.IS_RELOADING;
            wantsReloadInterrupt = true;
        }
        long coolDown = this.getCoolDown(iGun, gunItemStack, gunData);
        if (coolDown >= 50L) {
            return ShootResult.COOL_DOWN;
        }
        IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
        if (iGun.isUseHeat(gunItemStack) && iGun.isOverHeat(gunItemStack)) {
            SoundPlayManager.playDryFireSound(this.player, display);
            return ShootResult.OVER_HEAT;
        }
        // 泵动枪换弹中允许射击打断（服务端已放行并清装填会话）；其他枪型换弹中禁止射击
        if (operator.getSynReloadState().getStateType().isReloading()
            && !wantsReloadInterrupt
            && gunData.getBolt() != Bolt.MANUAL_ACTION && gunData.getSegmentedReload() == null) {
            return ShootResult.IS_RELOADING;
        }
        // 本地切枪冷却检查：同步 getSynDrawCoolDown 有延迟，可能客户端已放行播动画但服务端拒绝。
        // 用切枪时记录的 clientShootReadyTimestamp 兜底：未到时刻直接 IS_DRAWING，不播开枪动画。
        if (operator.getSynDrawCoolDown() > 0 || System.currentTimeMillis() < this.data.clientShootReadyTimestamp) {
            return ShootResult.IS_DRAWING;
        }
        if (operator.getSynIsBolting()) {
            return ShootResult.IS_BOLTING;
        }
        if (operator.getSynMeleeCoolDown() > 0) {
            return ShootResult.IS_MELEE;
        }
        Bolt boltType = gunData.getBolt();
        boolean reloading = operator.getSynReloadState().getStateType().isReloading();
        boolean hasBulletInBarrel = iGun.hasBulletInBarrel(gunItemStack) && boltType != Bolt.OPEN_BOLT;
        boolean hasAmmo = iGun.hasInventoryAmmo(this.player, gunItemStack, operator.needCheckAmmo()) || hasBulletInBarrel;
        int ammoCount = iGun.getCurrentAmmoCount(gunItemStack) + (hasBulletInBarrel ? 1 : 0);
        boolean canShoot = iGun instanceof com.atlanticpho.destiny2mod.item.GunItem
            ? iGun.getCurrentAmmoCount(gunItemStack) > 0
            : hasAmmo || ammoCount > 0 || iGun.isInfiniteAmmo(gunItemStack);
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack))
            canShoot=com.atlanticpho.destiny2mod.combat.HeatWeapons.canShoot(this.player,gunItemStack);
        if(com.atlanticpho.destiny2mod.combat.RenegadesExotics.healingTarget(this.player,gunItemStack)!=null)canShoot=true;
        if (!canShoot) {
            SoundPlayManager.playDryFireSound(this.player, display);
            return ShootResult.NO_AMMO;
        }
        // 换弹中射击 = 打断换弹（泵动枪专用），跳过拉栓检查直接射击；服务端清装填会话保留已装发数
        if (boltType == Bolt.MANUAL_ACTION && this.data.pumpNeedsBolt && !reloading && !wantsReloadInterrupt) {
            IClientPlayerGunOperator.fromLocalPlayer(this.player).bolt();
            return ShootResult.NEED_BOLT;
        }
        if (operator.getSynSprintTime() > 0.0f) {
            return ShootResult.IS_SPRINTING;
        }
        // Failed cooldown/draw/sprint admission must leave the reload intact.
        // A charge may start only after those checks; starting it legitimately
        // interrupts an optional continuation once a round is actually ready.
        var chargeProfile=com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.active(gunItemStack,player);
        boolean charged=chargeProfile!=null;
        if (wantsReloadInterrupt && charged) {
            if (!com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.pollHeld(gunItemStack,chargeProfile)) return ShootResult.COOL_DOWN;
            interruptReload(gunItemStack, display);
        }
        if (!com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.permit(gunItemStack)) return ShootResult.COOL_DOWN;
        if (NeoForge.EVENT_BUS.post(new GunShootEvent(this.player, gunItemStack, LogicalSide.CLIENT)).isCanceled()) {
            return ShootResult.FORGE_EVENT_CANCEL;
        }
        if (wantsReloadInterrupt && !charged) interruptReload(gunItemStack, display);
        this.data.lockState(SHOOT_LOCKED_CONDITION);
        this.data.isShootRecorded = false;
        this.doShoot(display, iGun, gunItemStack, gunData, coolDown);
        return ShootResult.SUCCESS;
    }

    private void interruptReload(ItemStack stack, GunDisplayInstance display) {
        this.data.clientStateLock = false;
        this.data.lockedCondition = null;
        this.data.clientReloading = false;
        NetworkHandler.sendToServer(new ClientMessagePlayerCancelReload(
            com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.of(stack, this.player.getInventory().selected),this.data.reloadIntent.cancel()));
        if (display.getAnimationStateMachine() != null) display.getAnimationStateMachine().trigger("cancel_reload");
        // A ready segmented round is already chambered. Do not manufacture a
        // second manual bolt before the server's matching ready-round shot.
        this.data.pumpNeedsBolt = false;
    }

    private void doShoot(GunDisplayInstance display, IGun iGun, ItemStack gunItemStack, GunData gunData, long coolDown) {
        final long queuedGeneration=++this.data.shotGeneration;
        final long trigger=com.atlanticpho.destiny2mod.client.input.ShootInputHandler.triggerSequence();
        var queuedCharge=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(gunItemStack);
        String queuedChargeToken=queuedCharge==null?null:queuedCharge.token();
        FireMode fireMode = iGun.getFireMode(gunItemStack);
        Bolt boltType = gunData.getBolt();
        IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
        boolean consumesAmmo = operator.consumesAmmoOrNot();
        boolean hasBulletInBarrel = iGun.hasBulletInBarrel(gunItemStack) && boltType != Bolt.OPEN_BOLT;
        int bulletCount = consumesAmmo ? iGun.getCurrentAmmoCount(gunItemStack) + (hasBulletInBarrel ? 1 : 0) : Integer.MAX_VALUE;
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack))
            bulletCount=com.atlanticpho.destiny2mod.combat.HeatWeapons.available(this.player,gunItemStack);
        long burstInterval = fireMode == FireMode.BURST ? gunData.getBurstShootInterval() : 1L;
        int shootCount = Math.min(bulletCount, fireMode == FireMode.BURST ? gunData.getBurstData().getCount() : 1);
        if (shootCount <= 0) {
            this.data.isShootRecorded = true;
            com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.discharged(gunItemStack,queuedChargeToken);
            return;
        }
        var shotGunId=iGun.getGunId(gunItemStack);
        String shotInstance=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(gunItemStack);
        int shotSlot=this.player.getInventory().selected;
        if (fireMode == FireMode.BURST) {
            burstReadyAt = System.currentTimeMillis() + coolDown + Math.max(0, shootCount - 1) * burstInterval
                + (long) (gunData.getBurstData().getMinInterval() * 1000.0d);
        }
        // Chain from actual render-thread dispatch. Fixed absolute timers can
        // all queue during a stalled frame and send a whole burst at once,
        // making the server correctly reject its later rounds as too early.
        java.util.function.IntConsumer[] dispatchNext = new java.util.function.IntConsumer[1];
        dispatchNext[0] = round -> {
            if (round >= shootCount || queuedGeneration != this.data.shotGeneration) return;
            final int shotIndex = round;
            this.data.shotFuture = LocalPlayerDataHolder.SCHEDULED_EXECUTOR_SERVICE.schedule(() -> {
            Minecraft.getInstance().submitAsync(() -> {
            try {
            // A retired callback still finishes its own request, but cannot
            // release a newer queue's pending-shot flag after draw/cancel.
            var client = Minecraft.getInstance();
            if (queuedGeneration != this.data.shotGeneration || client.player != this.player
                    || client.getConnection() != this.player.connection || this.player.isRemoved()) return;
            if (shotIndex == 0) {
                this.data.isShootRecorded = true;
            }
            var current=this.player.getMainHandItem();var currentGun=IGun.getIGunOrNull(current);
            if(currentGun==null||this.player.getInventory().selected!=shotSlot||!shotGunId.equals(currentGun.getGunId(current))
                ||!shotInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(current)))return;
            if(shotIndex==0&&queuedChargeToken!=null
                    &&!com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.permitQueuedDispatch(current,queuedChargeToken))return;
            if (this.player.isUsingItem()) return;
            if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(current)
                &&!com.atlanticpho.destiny2mod.combat.HeatWeapons.canShoot(this.player,current))return;
            if (shotIndex != 0 && this.data.clientStateLock && this.data.lockedCondition != null && this.data.lockedCondition != SHOOT_LOCKED_CONDITION) {
                return;
            }
            // The native profile owns a continuous rise/fall clock, independent
            // of successful-shot count. Only legacy guns accumulate here.
            long spinNowMs = System.currentTimeMillis();
            long spinLastMs = this.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get());
            long spinupMs = this.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get());
            long spinBaseInterval = 60000L / Math.max(1, gunData.getSpinUp() != null ? gunData.getSpinUp().getBaseRpm() : 650);
            long spinupTime = gunData.getSpinUp() != null ? Math.max(1L, (long) (gunData.getSpinUp().getTime() * 1000f)) : 1L;
            if(gunData.getSourceSpinUpNative()==null){
                if (spinLastMs > 0 && spinNowMs - spinLastMs <= spinBaseInterval * 2) {
                    spinupMs = Math.min(spinupMs + (spinNowMs - spinLastMs), spinupTime);
                } else {
                    spinupMs = 0L;
                }
                this.player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get(), spinupMs);
            }
            this.player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get(), spinNowMs);
            this.data.clientLastShootTimestamp = this.data.clientShootTimestamp;
            this.data.clientShootTimestamp = System.currentTimeMillis();
            long interval=fireMode==FireMode.BURST?burstInterval:gunData.getShootInterval(this.player,fireMode);
            if(fireMode==FireMode.AUTO&&queuedChargeToken==null){
                long now=System.nanoTime();
                long target=continuingAuto(current,this.data.clientLastShootTimestamp)?autoPhase+interval*1_000_000L:now;
                // Keep at most one tick of phase. A stalled frame cannot bank a burst.
                long lateness=now-target;
                autoPhase=lateness>=0&&lateness<com.atlanticpho.destiny2mod.combat.ServerShotClock.ARRIVAL_TOLERANCE_NANOS
                    ?target:now;
                autoStamp=this.data.clientShootTimestamp;
                autoWeapon=shotInstance;
                autoTrigger=trigger;
            }else autoWeapon=null;
            if (fireMode == FireMode.BURST) {
                burstReadyAt = this.data.clientShootTimestamp + Math.max(0, shootCount-shotIndex-1)*burstInterval
                    + (long)(gunData.getBurstData().getMinInterval()*1000.0d);
            }
            // 泵动枪：每发射出后需要再拉栓（本地节奏状态，bolt 动画完成后解除）。
            // 打空时服务端自动换弹 → 不记账 bolt（避免抢在换弹动画之前），换弹结束直接可射。
            if (boltType == Bolt.MANUAL_ACTION) {
                this.data.pumpNeedsBolt = iGun.getCurrentAmmoCount(gunItemStack) > 0;
                // 立即解除射击锁：射击包已发出，锁的使命完成——保证 bolt 动画无延迟衔接
                this.data.clientStateLock = false;
                this.data.lockedCondition = null;
            }
            long packetTime=Math.max(lastRequest+1,this.data.clientShootTimestamp-this.data.clientBaseTimestamp);
            lastRequest=packetTime;
                LocalPlayerRecoil.beforeShot(this.player);
                // Same connection, same thread: authoritative facing arrives before the shot.
                this.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot(
                    this.player.getX(),this.player.getY(),this.player.getZ(),this.player.getYRot(),this.player.getXRot(),this.player.onGround()));
                NetworkHandler.sendToServer(new ClientMessagePlayerShoot(packetTime,
                    com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.forShot(current),
                    !Minecraft.getInstance().options.getCameraType().isFirstPerson(),shotGunId,shotSlot,shotInstance));
                // A source rocket trigger requests one server-owned volley. Its
                // actual bolt notifications own all six shot presentations; the
                // request must not manufacture a seventh muzzle/recoil event.
                if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(current)==null)
                    presentLocalShot(this.player,current,gunData,display,packetTime,interval);
            dispatchNext[0].accept(shotIndex + 1);
            } finally {
                // Keep the released absolute draw pose until the actual shot
                // replaces/freezes its old runner. Clear this request once,
                // including canceled first dispatches, never a later request.
                if(shotIndex==0)com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.discharged(gunItemStack,queuedChargeToken);
            }
            });
        }, round == 0 ? coolDown : burstInterval, TimeUnit.MILLISECONDS);
        };
        dispatchNext[0].accept(0);
    }

    private static long lastRequest;
    /** Shared accepted discharge presentation. Source volleys call this for
     * each authoritative bolt, ordinary weapons for their admitted dispatch. */
    public static boolean presentLocalShot(LocalPlayer player,ItemStack stack,GunData gunData,
                                           GunDisplayInstance display,long acceptedInterval) {
        return presentLocalShot(player,stack,gunData,display,0,acceptedInterval);
    }
    private static boolean presentLocalShot(LocalPlayer player,ItemStack stack,GunData gunData,
                                            GunDisplayInstance display,long request,long acceptedInterval) {
        if(NeoForge.EVENT_BUS.post(new GunFireEvent(player,stack,LogicalSide.CLIENT)).isCanceled())return false;
        com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput.acceptedShot(player,stack,acceptedInterval);
        LocalPlayerRecoil.predicted(player,stack,gunData,acceptedInterval,request);
        com.atlanticpho.destiny2mod.client.render.ReticleBloomInput.fired(stack,acceptedInterval);
        com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.fired(stack);
        AnimationStateMachine stateMachine=display.getAnimationStateMachine();
        if(stateMachine!=null){
            stateMachine.trigger("shoot");
            if(stateMachine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine source)
                source.confirmedLocalShot(acceptedInterval);
        }
        SoundPlayManager.stopPlayGunSound(display,SoundManager.INSPECT_SOUND);
        if(useSilenceSound(player))SoundPlayManager.playSilenceSound(player,display);
        else SoundPlayManager.playShootSound(player,display,stack);
        return true;
    }

    private static boolean useSilenceSound(LocalPlayer player) {
        IGunOperator operator = IGunOperator.fromLivingEntity(player);
        if (operator.getCacheProperty() != null) {
            Pair<Integer, Boolean> pair = operator.getCacheProperty().getCache(SilenceModifier.ID);
            return pair.right();
        }
        return false;
    }

    private long getCoolDown(IGun iGun, ItemStack gunItemStack, GunData gunData) {
        FireMode fireMode = iGun.getFireMode(gunItemStack);
        long coolDown;
        if (fireMode == FireMode.BURST) {
            coolDown = (long) (gunData.getBurstData().getMinInterval() * 1000.0d) - (System.currentTimeMillis() - this.data.clientShootTimestamp);
        } else if(fireMode==FireMode.AUTO&&continuingAuto(gunItemStack,this.data.clientShootTimestamp)){
            long remaining=autoPhase+gunData.getShootInterval(this.player,fireMode)*1_000_000L-System.nanoTime();
            coolDown=remaining<=0?0:(remaining+999_999L)/1_000_000L;
        } else {
            coolDown = gunData.getShootInterval(this.player, fireMode) - (System.currentTimeMillis() - this.data.clientShootTimestamp);
        }
        return Math.max(coolDown, 0L);
    }

    public long getClientShootCoolDown() {
        ItemStack gunItemStack = this.player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunItemStack);
        if (iGun == null) {
            return -1L;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        return TimelessAPI.getCommonGunIndex(gunId).map(index -> this.getCoolDown(iGun, gunItemStack, index.getGunData())).orElse(-1L);
    }
}
