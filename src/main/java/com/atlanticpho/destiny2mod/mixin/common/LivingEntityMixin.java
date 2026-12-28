package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.KnockBackModifier;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityAim;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityAmmoCheck;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityBolt;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityCrawl;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityDrawGun;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityFireSelect;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityMelee;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityReload;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityShoot;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntitySpeedModifier;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntitySprint;
import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
import com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 与 TACZ com.tacz.guns.mixin.common.LivingEntityMixin 一致（1.21.1 适配）。
 * 服务端 gameplay 已升级为 entity/shooter 包 11 个类（LivingEntityAim/Crawl/AmmoCheck/DrawGun/FireSelect/Melee/Shoot/Bolt/Reload/SpeedModifier/Sprint），
 * 全部委托给这些类，替换原内联简化实现。
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements IGunOperator, KnockBackModifier {
    @Unique
    private final LivingEntity tacz$shooter = (LivingEntity) (Object) this;
    @Unique
    private final ShooterDataHolder tacz$data = new ShooterDataHolder();
    @Unique
    private LivingEntityDrawGun tacz$draw;
    @Unique private LivingEntityDrawGun tacz$draw(){
        if(tacz$draw==null)tacz$draw=new LivingEntityDrawGun(this.tacz$shooter, this.tacz$data);
        return tacz$draw;
    }
    @Unique
    private LivingEntityAim tacz$aim;
    @Unique private LivingEntityAim tacz$aim(){
        if(tacz$aim==null)tacz$aim=new LivingEntityAim(this.tacz$shooter, this.tacz$data);
        return tacz$aim;
    }
    @Unique
    private LivingEntityCrawl tacz$crawl;
    @Unique private LivingEntityCrawl tacz$crawl(){
        if(tacz$crawl==null)tacz$crawl=new LivingEntityCrawl(this.tacz$shooter, this.tacz$data);
        return tacz$crawl;
    }
    @Unique
    private LivingEntityAmmoCheck tacz$ammoCheck;
    @Unique private LivingEntityAmmoCheck tacz$ammoCheck(){
        if(tacz$ammoCheck==null)tacz$ammoCheck=new LivingEntityAmmoCheck(this.tacz$shooter);
        return tacz$ammoCheck;
    }
    @Unique
    private LivingEntityFireSelect tacz$fireSelect;
    @Unique private LivingEntityFireSelect tacz$fireSelect(){
        if(tacz$fireSelect==null)tacz$fireSelect=new LivingEntityFireSelect(this.tacz$shooter, this.tacz$data);
        return tacz$fireSelect;
    }
    @Unique
    private LivingEntityMelee tacz$melee;
    @Unique private LivingEntityMelee tacz$melee(){
        if(tacz$melee==null)tacz$melee=new LivingEntityMelee(this.tacz$shooter, this.tacz$data, this.tacz$draw());
        return tacz$melee;
    }
    @Unique
    private LivingEntityShoot tacz$shoot;
    @Unique private LivingEntityShoot tacz$shoot(){
        if(tacz$shoot==null)tacz$shoot=new LivingEntityShoot(this.tacz$shooter, this.tacz$data, this.tacz$draw());
        return tacz$shoot;
    }
    @Unique
    private LivingEntityBolt tacz$bolt;
    @Unique private LivingEntityBolt tacz$bolt(){
        if(tacz$bolt==null)tacz$bolt=new LivingEntityBolt(this.tacz$data, this.tacz$shooter, this.tacz$draw(), this.tacz$shoot());
        return tacz$bolt;
    }
    @Unique
    private LivingEntityReload tacz$reload;
    @Unique private LivingEntityReload tacz$reload(){
        if(tacz$reload==null)tacz$reload=new LivingEntityReload(this.tacz$shooter, this.tacz$data, this.tacz$draw(), this.tacz$shoot());
        return tacz$reload;
    }
    @Unique
    private LivingEntitySpeedModifier tacz$speed;
    @Unique private LivingEntitySpeedModifier tacz$speed(){
        if(tacz$speed==null)tacz$speed=new LivingEntitySpeedModifier(this.tacz$shooter, this.tacz$data);
        return tacz$speed;
    }
    @Unique
    private LivingEntitySprint tacz$sprint;
    @Unique private LivingEntitySprint tacz$sprint(){
        if(tacz$sprint==null)tacz$sprint=new LivingEntitySprint(this.tacz$shooter, this.tacz$data);
        return tacz$sprint;
    }

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    // ===== IGunOperator：同步数据读取（ModSyncedEntityData） =====

    @Override
    @Unique
    public long getSynShootCoolDown() {
        return ModSyncedEntityData.SHOOT_COOL_DOWN_KEY.getValue(this.tacz$shooter);
    }

    @Override
    @Unique
    public long getChargeStartCoolDown() {
        return Math.max(this.tacz$shoot().getShootCoolDown(),
            Math.max(this.tacz$draw().getDrawCoolDown(),this.tacz$melee().getMeleeCoolDown()));
    }

    @Override
    @Unique
    public long getSynMeleeCoolDown() {
        return ModSyncedEntityData.MELEE_COOL_DOWN_KEY.getValue(this.tacz$shooter);
    }

    @Override
    @Unique
    public long getSynDrawCoolDown() {
        return ModSyncedEntityData.DRAW_COOL_DOWN_KEY.getValue(this.tacz$shooter);
    }

    @Override
    @Unique
    public boolean getSynIsBolting() {
        return ModSyncedEntityData.IS_BOLTING_KEY.getValue(this.tacz$shooter);
    }

    @Override
    @Unique
    public ReloadState getSynReloadState() {
        return ModSyncedEntityData.RELOAD_STATE_KEY.getValue(this.tacz$shooter);
    }

    @Override
    @Unique
    public float getSynAimingProgress() {
        return ModSyncedEntityData.AIMING_PROGRESS_KEY.getValue(this.tacz$shooter).floatValue();
    }

    @Override
    @Unique
    public float getSynSprintTime() {
        return ModSyncedEntityData.SPRINT_TIME_KEY.getValue(this.tacz$shooter).floatValue();
    }

    @Override
    @Unique
    public boolean getSynIsAiming() {
        return ModSyncedEntityData.IS_AIMING_KEY.getValue(this.tacz$shooter);
    }

    // ===== IGunOperator：委托 entity/shooter gameplay 类 =====

    @Override
    @Unique
    public void initialData() {
        this.tacz$draw().draw(() -> this.tacz$shooter.getMainHandItem());
    }

    @Override
    @Unique
    public void draw(Supplier<ItemStack> gunItemSupplier) {
        this.tacz$draw().draw(gunItemSupplier);
    }

    @Override
    @Unique
    public void bolt() {
        this.tacz$bolt().bolt();
    }

    @Override
    @Unique
    public void reload() {
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[ServerReload] mixin reload entered, serverSide={}", !this.tacz$shooter.level().isClientSide);
        this.tacz$reload().reload();
    }

    @Override
    @Unique
    public void cancelReload() {
        this.tacz$reload().cancelReload();
    }

    @Override
    @Unique
    public void melee() {
        this.tacz$melee().melee();
    }

    @Override
    @Unique
    public ShootResult shoot(Supplier<Float> pitch, Supplier<Float> yaw) {
        return this.shoot(pitch, yaw, System.currentTimeMillis() - this.tacz$data.baseTimestamp);
    }

    @Override
    @Unique
    public ShootResult shoot(Supplier<Float> pitch, Supplier<Float> yaw, long timestamp) {
        return this.tacz$shoot().shoot(pitch, yaw, timestamp);
    }

    @Override
    @Unique
    public ShootResult shootReceived(Supplier<Float> pitch,Supplier<Float> yaw,long receivedAt) {
        return this.tacz$shoot().shootReceived(pitch,yaw,receivedAt);
    }

    @Override
    @Unique
    public boolean needCheckAmmo() {
        return this.tacz$ammoCheck().needCheckAmmo();
    }

    @Override
    @Unique
    public boolean consumesAmmoOrNot() {
        return this.tacz$ammoCheck().consumesAmmoOrNot();
    }

    @Override
    @Unique
    public boolean getProcessedSprintStatus(boolean sprint) {
        return this.tacz$sprint().getProcessedSprintStatus(sprint);
    }

    @Override
    @Unique
    public void aim(boolean isAim) {
        this.tacz$aim().aim(isAim);
    }

    @Override
    @Unique
    public void crawl(boolean isCrawl) {
        this.tacz$crawl().crawl(isCrawl);
    }

    @Override
    @Unique
    public void updateCacheProperty(AttachmentCacheProperty cacheProperty) {
        this.tacz$data.cacheProperty = cacheProperty;
    }

    @Override
    @Unique
    @Nullable
    public AttachmentCacheProperty getCacheProperty() {
        return this.tacz$data.cacheProperty;
    }

    @Override
    @Unique
    public ShooterDataHolder getDataHolder() {
        return this.tacz$data;
    }

    @Override
    @Unique
    public boolean nextBulletIsTracer(int tracerCountInterval) {
        ++this.tacz$data.shootCount;
        if (tracerCountInterval == -1) {
            return false;
        }
        return this.tacz$data.shootCount % (tracerCountInterval + 1) == 0;
    }

    @Override
    @Unique
    public void fireSelect() {
        this.tacz$fireSelect().fireSelect();
    }

    @Override
    @Unique
    public void zoom() {
        this.tacz$aim().zoom();
    }

    // ===== KnockBackModifier =====

    @Override
    @Unique
    public void resetKnockBackStrength() {
        this.tacz$data.knockbackStrength = -1.0;
    }

    @Override
    @Unique
    public double getKnockBackStrength() {
        return this.tacz$data.knockbackStrength;
    }

    @Override
    @Unique
    public void setKnockBackStrength(double strength) {
        this.tacz$data.knockbackStrength = strength;
    }

    // ===== 服务端 tick：委托各 gameplay 类的 tick 方法 + 同步数据写入 =====

    @Inject(method = "tick", at = @At("RETURN"))
    private void onTickServerSide(CallbackInfo ci) {
        if (!this.tacz$shooter.level().isClientSide) {
            if(tacz$draw==null&&tacz$aim==null&&tacz$crawl==null&&tacz$reload==null&&tacz$shoot==null
                    &&tacz$melee==null&&tacz$bolt==null&&tacz$data.currentGunItem==null
                    &&!(tacz$shooter.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.api.item.IGun))return;
            ReloadState reloadState = this.tacz$reload().tickReloadState();
            this.tacz$aim().tickAimingProgress();
            this.tacz$aim().tickSprint();
            this.tacz$crawl().tickCrawling();
            this.tacz$bolt().tickBolt();
            this.tacz$melee().scheduleTickMelee();
            this.tacz$speed().updateSpeedModifier();
            this.tacz$shooter.setSprinting(this.tacz$sprint().getProcessedSprintStatus(this.tacz$shooter.isSprinting()));
            ModSyncedEntityData.SHOOT_COOL_DOWN_KEY.setValue(this.tacz$shooter, this.tacz$shoot().getShootCoolDown());
            ModSyncedEntityData.MELEE_COOL_DOWN_KEY.setValue(this.tacz$shooter, this.tacz$melee().getMeleeCoolDown());
            ModSyncedEntityData.DRAW_COOL_DOWN_KEY.setValue(this.tacz$shooter, this.tacz$draw().getDrawCoolDown());
            ModSyncedEntityData.IS_BOLTING_KEY.setValue(this.tacz$shooter, this.tacz$data.isBolting);
            ModSyncedEntityData.RELOAD_STATE_KEY.setValue(this.tacz$shooter, reloadState);
            ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(this.tacz$shooter, this.tacz$data.aimingProgress);
            ModSyncedEntityData.IS_AIMING_KEY.setValue(this.tacz$shooter, this.tacz$data.isAiming);
            ModSyncedEntityData.SPRINT_TIME_KEY.setValue(this.tacz$shooter, this.tacz$data.sprintTimeS);
        }
    }
}
