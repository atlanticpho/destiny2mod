package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.gameplay.GunAnimationStateMachineDriver;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerAim;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerBolt;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerCrawl;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerDataHolder;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerDraw;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerFireSelect;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerInspect;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerMelee;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerReload;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerShoot;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerSprint;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 与 TACZ com.tacz.guns.mixin.client.LocalPlayerMixin 一致（1.21.1 适配）。
 * 仅注入 IClientPlayerGunOperator（与 TACZ 一致）；IGunOperator 由 LivingEntityMixin（继承）提供。
 */
@Mixin(LocalPlayer.class)
@Implements({
    @Interface(iface = IClientPlayerGunOperator.class, prefix = "icp$")
})
public abstract class LocalPlayerMixin {
    @Unique
    private final LocalPlayerDataHolder tacz$data = new LocalPlayerDataHolder((LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerAim tacz$aim = new LocalPlayerAim(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerBolt tacz$bolt = new LocalPlayerBolt(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerCrawl tacz$crawl = new LocalPlayerCrawl((LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerDraw tacz$draw = new LocalPlayerDraw(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerFireSelect tacz$fireSelect = new LocalPlayerFireSelect(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerInspect tacz$inspect = new LocalPlayerInspect(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerMelee tacz$melee = new LocalPlayerMelee(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerReload tacz$reload = new LocalPlayerReload(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerShoot tacz$shoot = new LocalPlayerShoot(this.tacz$data, (LocalPlayer) (Object) this);
    @Unique
    private final LocalPlayerSprint tacz$sprint = new LocalPlayerSprint(this.tacz$data, (LocalPlayer) (Object) this);

    // ---- IClientPlayerGunOperator（icp$ prefix，全部委托 gameplay 类）----

    public ShootResult icp$shoot() {
        // The shared shoot admission owns reload interruption for every gun.
        // Never cancel mandatory loading before it has checked the ready ammo.
        return this.tacz$shoot.shoot();
    }

    public void icp$draw(ItemStack previousGunItem) {
        this.tacz$draw.draw(previousGunItem);
    }

    public void icp$bolt() {
        this.tacz$bolt.bolt();
    }

    public void icp$reload() {
        this.tacz$reload.reload();
    }

    public void icp$inspect() {
        this.tacz$inspect.inspect();
    }

    public void icp$fireSelect() {
        this.tacz$fireSelect.fireSelect();
    }

    public void icp$aim(boolean isAim) {
        this.tacz$aim.aim(isAim);
    }

    public void icp$crawl(boolean isCrawl) {
        this.tacz$crawl.crawl(isCrawl);
    }

    public void icp$melee() {
        this.tacz$melee.melee();
    }

    public boolean icp$isAim() {
        return this.tacz$aim.isAim();
    }

    public boolean icp$isCrawl() {
        return this.tacz$crawl.isCrawling();
    }

    public LocalPlayerDataHolder icp$getDataHolder() {
        return this.tacz$data;
    }

    public float icp$getClientAimingProgress(float partialTicks) {
        return this.tacz$aim.getClientAimingProgress(partialTicks);
    }

    public long icp$getClientShootCoolDown() {
        return this.tacz$shoot.getClientShootCoolDown();
    }

    public void icp$tickAimingProgress() {
        this.tacz$aim.tickAimingProgress();
    }

    // ---- 与 TACZ 一致：sprint 状态处理 / respawn 重置 ----

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V"))
    public void swapSprintStatus(LocalPlayer player, boolean sprintStatus, Operation<Void> original) {
        boolean approved=this.tacz$sprint.getProcessedSprintStatus(sprintStatus);
        if(approved)this.tacz$reload.cancelReload();
        original.call(player,approved);
    }

    @Inject(method = "respawn", at = @At("RETURN"))
    public void onRespawn(CallbackInfo ci) {
        this.tacz$data.reset();
        this.icp$draw(ItemStack.EMPTY);
    }

    // ---- tick：状态锁 / 爬行 / 自动拉栓 / 动画状态机 ----

    @Inject(method = "aiStep", at = @At("TAIL"))
    public void onTickClientSide(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        this.tacz$data.tickStateLock();
        this.tacz$crawl.tickCrawl();
        this.tacz$bolt.tickAutoBolt();
        GunAnimationStateMachineDriver.tick(player);
    }
}
