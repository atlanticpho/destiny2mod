package com.atlanticpho.destiny2mod.api.entity;

import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.entity.IGunOperator 逐字一致。 */
public interface IGunOperator {
    static IGunOperator fromLivingEntity(LivingEntity entity) {
        return (IGunOperator) entity;
    }

    long getSynShootCoolDown();

    /** Server checks must not use a last-tick synchronized cooldown snapshot. */
    default long getChargeStartCoolDown() {
        return Math.max(getSynShootCoolDown(),Math.max(getSynDrawCoolDown(),getSynMeleeCoolDown()));
    }

    long getSynMeleeCoolDown();

    long getSynDrawCoolDown();

    boolean getSynIsBolting();

    ReloadState getSynReloadState();

    float getSynAimingProgress();

    boolean getSynIsAiming();

    float getSynSprintTime();

    void initialData();

    void draw(Supplier<ItemStack> var1);

    void bolt();

    void reload();

    void cancelReload();

    void fireSelect();

    void zoom();

    void melee();

    ShootResult shoot(Supplier<Float> var1, Supplier<Float> var2);

    ShootResult shoot(Supplier<Float> var1, Supplier<Float> var2, long var3);

    /** Server ingress only. The timestamp must be from this JVM's monotonic clock. */
    ShootResult shootReceived(Supplier<Float> pitch,Supplier<Float> yaw,long receivedAt);
    boolean needCheckAmmo();

    boolean consumesAmmoOrNot();

    boolean getProcessedSprintStatus(boolean var1);

    void aim(boolean var1);

    void crawl(boolean var1);

    void updateCacheProperty(AttachmentCacheProperty var1);

    @Nullable
    AttachmentCacheProperty getCacheProperty();

    ShooterDataHolder getDataHolder();

    boolean nextBulletIsTracer(int var1);
}
