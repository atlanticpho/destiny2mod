package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.api.item.IAmmo;
import com.atlanticpho.destiny2mod.api.item.IAmmoBox;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.api.util.LuaNbtAccessor;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.functional.ShellRender;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.index.ClientGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.util.AttachmentDataUtils;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;

/** 与 TACZ com.tacz.guns.client.animation.statemachine.GunAnimationStateContext 逐字一致（1.21.1 适配）。
 * 裁剪：getStateMachineParams 返回 Map（不使用 LuaTable）。 */
public class GunAnimationStateContext extends ItemAnimationStateContext {
    // Client thread only. A pending context has no item, player, tracks or machine.
    // Once taken it belongs exclusively to the state machine and is never recycled.
    private static GunAnimationStateContext pending;
    public static void prepareDraw(){
        if(pending==null)pending=new GunAnimationStateContext();
    }
    public static GunAnimationStateContext takeForDraw(){
        var next=pending;
        pending=null;
        return next==null?new GunAnimationStateContext():next;
    }
    public static void releasePrepared(){pending=null;}

    private ItemStack currentGunItem;
    private IGun iGun;
    private GunDisplayInstance display;
    private GunData gunData;
    private float partialTicks;
    private float walkDistAnchor = 0.0f;
    private LuaNbtAccessor nbtUtil;

    @Override
    public void runAnimation(String name, int track, boolean blending, int playType, float transitionTime) {
        super.runAnimation(name, track, blending, playType, transitionTime);
        if(("inspect".equals(name)||"inspect_empty".equals(name))&&display!=null&&gunData!=null&&hasAnimationPrototype(name)){
            var player=Minecraft.getInstance().player;
            if(player==null)return;
            boolean empty=gunData.getBolt()==Bolt.OPEN_BOLT?getAmmoCount()<=0:!hasBulletInBarrel();
            com.atlanticpho.destiny2mod.client.sound.SoundPlayManager.stopPlayGunSound();
            com.atlanticpho.destiny2mod.client.sound.SoundPlayManager.playInspectSound(player,display,empty);
        }
    }

    /** Shared camera cleanup for legacy weapon-state exits. */
    void resetCameraRotation() {
        try {
            var stack = getCurrentGunItem();
            if (stack == null) {
                return;
            }
            var display = com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(stack).orElse(null);
            if (display == null || display.getGunModel() == null) {
                return;
            }
            display.getGunModel().getCameraAnimationObject().rotationQuaternion.identity();
        } catch (Exception ignored) {
        }
    }

    private <T> Optional<T> processGunData(BiFunction<IGun, GunDisplayInstance, T> processor) {
        if (this.iGun != null && this.display != null) {
            return Optional.ofNullable(processor.apply(this.iGun, this.display));
        }
        return Optional.empty();
    }

    private <T> Optional<T> processGunOperator(Function<IClientPlayerGunOperator, T> processor) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            return Optional.ofNullable(processor.apply(IClientPlayerGunOperator.fromLocalPlayer(player)));
        }
        return Optional.empty();
    }

    private <T> Optional<T> processRemoteGunOperator(Function<IGunOperator, T> processor) {
        return this.processCameraEntity(entity -> {
            if (entity instanceof LivingEntity) {
                IGunOperator gunOperator = IGunOperator.fromLivingEntity((LivingEntity) entity);
                return processor.apply(gunOperator);
            }
            return null;
        });
    }

    private <T> Optional<T> processCameraEntity(Function<Entity, T> processor) {
        Entity entity = Minecraft.getInstance().cameraEntity;
        if (entity != null) {
            return Optional.ofNullable(processor.apply(entity));
        }
        return Optional.empty();
    }

    public boolean hasBulletInBarrel() {
        return this.processGunData((iGun, gunIndex) -> {
            Bolt boltType = this.gunData.getBolt();
            return boltType != Bolt.OPEN_BOLT && iGun.hasBulletInBarrel(this.currentGunItem);
        }).orElse(false);
    }

    public boolean isOverHeat() {
        return this.iGun.isOverHeat(this.currentGunItem);
    }

    public float getHeatProgress() {
        return Mth.clamp((float) this.iGun.getHeatCount(this.currentGunItem) / (float) this.iGun.getUpperLimit(this.currentGunItem), 0.0f, 1.0f);
    }

    public long getShootInterval() {
        return this.processCameraEntity(entity -> {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                FireMode fireMode = this.iGun.getFireMode(this.currentGunItem);
                if (fireMode == FireMode.BURST) {
                    long coolDown = (long) (this.gunData.getBurstData().getMinInterval() * 1000.0);
                    return Math.max(coolDown, 0L);
                }
                long coolDown = this.gunData.getShootInterval(livingEntity, fireMode);
                return Math.max(coolDown, 0L);
            }
            return 0L;
        }).orElse(0L);
    }

    public long getLastShootTimestamp() {
        return this.processGunOperator(operator -> operator.getDataHolder().clientLastShootTimestamp).orElse(-1L);
    }

    public long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    public void adjustClientShootInterval(long alpha) {
        this.processGunOperator(operator -> {
            long timestamp = operator.getDataHolder().clientShootTimestamp;
            operator.getDataHolder().clientShootTimestamp = timestamp + alpha;
            return null;
        });
    }

    public int getAmmoCount() {
        return this.processGunData((iGun, gunIndex) -> iGun.getCurrentAmmoCount(this.currentGunItem)).orElse(0);
    }

    public int getMaxAmmoCount() {
        return this.processGunData((iGun, gunIndex) -> AttachmentDataUtils.getAmmoCountWithAttachment(this.currentGunItem, this.gunData)).orElse(0);
    }

    public boolean hasAmmoToConsume() {
        if (!this.processRemoteGunOperator(IGunOperator::needCheckAmmo).orElse(true)) {
            return true;
        }
        if (this.iGun.useDummyAmmo(this.currentGunItem)) {
            return this.iGun.getDummyAmmoAmount(this.currentGunItem) > 0;
        }
        return this.processCameraEntity(entity -> {
            net.neoforged.neoforge.items.IItemHandler cap = entity.getCapability(Capabilities.ItemHandler.ENTITY);
            if (cap == null) {
                return false;
            }
            for (int i = 0; i < cap.getSlots(); ++i) {
                ItemStack checkAmmoStack = cap.getStackInSlot(i);
                Item patt6905 = checkAmmoStack.getItem();
                if (patt6905 instanceof IAmmo iAmmo && iAmmo.isAmmoOfGun(this.currentGunItem, checkAmmoStack)) {
                    return true;
                }
                if (patt6905 instanceof IAmmoBox iAmmoBox && iAmmoBox.isAmmoBoxOfGun(this.currentGunItem, checkAmmoStack)) {
                    return true;
                }
            }
            return false;
        }).orElse(false);
    }

    public int getMagExtentLevel() {
        return this.processGunData((iGun, gunIndex) -> AttachmentDataUtils.getMagExtendLevel(this.currentGunItem, this.gunData)).orElse(0);
    }

    public int getFireMode() {
        return this.processGunData((iGun, gunIndex) -> iGun.getFireMode(this.currentGunItem).ordinal()).orElse(0);
    }

    public float getAimingProgress() {
        return this.processGunOperator(operator -> operator.getClientAimingProgress(this.partialTicks)).orElse(0.0f);
    }

    /** Apply the source animation curve once. HUD thresholds and zoom use the raw clock. */
    public float getAimingPoseProgress() {
        float raw = getAimingProgress();
        var camera = display == null ? null : display.getNativeHandFov();
        return camera == null ? raw : camera.poseProgress(raw);
    }

    public boolean isAiming() {
        return this.processGunOperator(IClientPlayerGunOperator::isAim).orElse(false);
    }

    public long getShootCoolDown() {
        return this.processGunOperator(IClientPlayerGunOperator::getClientShootCoolDown).orElse(0L);
    }

    public int getReloadStateType() {
        return this.processCameraEntity(entity -> {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                return IGunOperator.fromLivingEntity(livingEntity).getSynReloadState().getStateType().ordinal();
            }
            return ReloadState.StateType.NOT_RELOADING.ordinal();
        }).orElse(ReloadState.StateType.NOT_RELOADING.ordinal());
    }

    public boolean isInputUp() {
        return Optional.ofNullable(Minecraft.getInstance().player).map(player -> player.input.up).orElse(false);
    }

    public boolean isInputDown() {
        return Optional.ofNullable(Minecraft.getInstance().player).map(player -> player.input.down).orElse(false);
    }

    public boolean isInputLeft() {
        return Optional.ofNullable(Minecraft.getInstance().player).map(player -> player.input.left).orElse(false);
    }

    public boolean isInputRight() {
        return Optional.ofNullable(Minecraft.getInstance().player).map(player -> player.input.right).orElse(false);
    }

    public boolean isInputJumping() {
        return Optional.ofNullable(Minecraft.getInstance().player).map(player -> player.input.jumping).orElse(false);
    }

    public boolean isCrawl() {
        return this.processGunOperator(IClientPlayerGunOperator::isCrawl).orElse(false);
    }

    public boolean isOnGround() {
        return this.processCameraEntity(Entity::onGround).orElse(false);
    }

    public boolean isCrouching() {
        return this.processCameraEntity(Entity::isCrouching).orElse(false);
    }

    public void anchorWalkDist() {
        this.processCameraEntity(entity -> {
            this.walkDistAnchor = entity.walkDistO + (entity.walkDist - entity.walkDistO) * this.partialTicks;
            return null;
        });
    }

    public float getWalkDist() {
        return this.processCameraEntity(entity -> {
            float currentWalkDist = entity.walkDistO + (entity.walkDist - entity.walkDistO) * this.partialTicks;
            return currentWalkDist - this.walkDistAnchor;
        }).orElse(0.0f);
    }

    public void popShellFrom(int index) {
        ShellRender shellRender;
        BedrockGunModel gunModel = this.display.getGunModel();
        if (this.display.getShellEjection() != null && gunModel != null && (shellRender = gunModel.getShellRender(index)) != null) {
            shellRender.addShell(this.display.getShellEjection());
        }
    }

    public Map<String, Object> getStateMachineParams() {
        Map<String, Object> param = this.display.getStateMachineParam();
        return param == null ? Map.of() : param;
    }

    public LuaNbtAccessor getNbtAccessor() {
        return this.nbtUtil;
    }

    public String getAttachment(String type) {
        try {
            AttachmentType t = AttachmentType.valueOf(type);
            return this.iGun.getAttachmentId(this.currentGunItem, t).toString();
        } catch (IllegalArgumentException e) {
            return DefaultAssets.EMPTY_ATTACHMENT_ID.toString();
        }
    }

    public ItemStack getCurrentGunItem() {
        return this.currentGunItem;
    }

    public void setCurrentGunItem(ItemStack currentGunItem) {
        this.currentGunItem = currentGunItem;
        this.iGun = IGun.getIGunOrNull(currentGunItem);
        this.display = null;
        this.gunData = null;
        this.nbtUtil = null;
        if (this.iGun != null) {
            this.display = TimelessAPI.getGunDisplay(currentGunItem).orElse(null);
            this.gunData = TimelessAPI.getClientGunIndex(this.iGun.getGunId(currentGunItem)).map(ClientGunIndex::getGunData).orElse(null);
        }
        if (currentGunItem.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
            this.nbtUtil = LuaNbtAccessor.from(currentGunItem);
        }
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public void setPartialTicks(float partialTicks) {
        this.partialTicks = partialTicks;
    }
}
