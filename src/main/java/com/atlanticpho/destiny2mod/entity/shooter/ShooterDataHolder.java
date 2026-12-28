package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.ShooterDataHolder 一致。
 * 裁剪：scriptData（Lua 字段，本 mod 不用 Lua）。
 */
public class ShooterDataHolder {
    @Nullable public com.atlanticpho.destiny2mod.combat.WeaponVolleyService.Session volleySession;
    @Nullable public com.atlanticpho.destiny2mod.combat.WeaponChargeService.Session chargeSession;
    /** Authoritative charge fraction only during the accepted synchronous shot. */
    public double shotChargeFraction;
    public long acceptedShotInterval;
    public final com.atlanticpho.destiny2mod.combat.WeaponAccuracy.State accuracy=new com.atlanticpho.destiny2mod.combat.WeaponAccuracy.State();
    /** Only populated for the synchronous processing of one shoot packet. */
    @Nullable public net.minecraft.world.phys.Vec3 shotMuzzleViewOffset;
    public boolean shotMuzzleThirdPerson;
    public long baseTimestamp = System.currentTimeMillis();
    public long shootTimestamp = -1L;
    public long lastShootTimestamp = -1L;
    public long meleeTimestamp = -1L;
    public int meleePrepTickCount = -1;
    public long drawTimestamp = -1L;
    public long boltTimestamp = -1L;
    public boolean isBolting = false;
    public float aimingProgress = 0.0f;
    public long aimingTimestamp = -1L;
    public boolean isAiming = false;
    public long reloadTimestamp = -1L;
    @Nonnull
    public ReloadState.StateType reloadStateType = ReloadState.StateType.NOT_RELOADING;
    @Nullable
    public Supplier<ItemStack> currentGunItem = null;
    public float currentPutAwayTimeS = 0.0f;
    public float sprintTimeS = 0.0f;
    public long sprintTimestamp = -1L;
    public double knockbackStrength = -1.0;
    public int shootCount = 0;
    public boolean isCrawling = false;
    @Nullable
    public AttachmentCacheProperty cacheProperty = null;

    public void initialData() {
        this.cacheProperty=null;
        this.volleySession=null;
        this.chargeSession=null;
        this.shotChargeFraction=0;
        this.acceptedShotInterval=0;
        this.accuracy.clear();
        this.shotMuzzleViewOffset=null;
        this.shotMuzzleThirdPerson=false;
        this.shootTimestamp = -1L;
        this.meleeTimestamp = -1L;
        this.meleePrepTickCount = -1;
        this.isAiming = false;
        this.aimingProgress = 0.0f;
        this.reloadTimestamp = -1L;
        this.reloadStateType = ReloadState.StateType.NOT_RELOADING;
        this.sprintTimestamp = -1L;
        this.sprintTimeS = 0.0f;
        this.boltTimestamp = -1L;
        this.isBolting = false;
        this.shootCount = 0;
    }
}
