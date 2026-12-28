package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.custom.RpmModifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Decoded gun definition. */
public class GunData {
    public void prepare() {
        var defaults = InaccuracyType.getDefaultInaccuracy();
        if (inaccuracy != null) defaults.putAll(inaccuracy);
        inaccuracy = defaults;
        if(sourceAccuracy!=null)sourceAccuracy.bind(nativePerkStats);
        if(sourceSword!=null&&sourceSword.locomotion!=null)sourceSword.locomotion.prepare();
    }
    @SerializedName("heat_weapon") private com.atlanticpho.destiny2mod.combat.HeatWeaponProfile heatWeapon;
    public com.atlanticpho.destiny2mod.combat.HeatWeaponProfile getHeatWeapon(){
        return heatWeapon;
    }
    @com.google.gson.annotations.JsonAdapter(com.atlanticpho.destiny2mod.combat.RarityDamageConversion.Reader.class)
    @SerializedName("damage_conversion") private com.atlanticpho.destiny2mod.combat.RarityDamageConversion damageConversion;
    @SerializedName("source_gameplay") private SourceGameplayDamage sourceGameplayDamage;
    private static final class SourceGameplayDamage {
        @com.google.gson.annotations.JsonAdapter(com.atlanticpho.destiny2mod.combat.RarityDamageConversion.Reader.class)
        @SerializedName("damage_conversion") private com.atlanticpho.destiny2mod.combat.RarityDamageConversion damageConversion;
    }
    public com.atlanticpho.destiny2mod.combat.RarityDamageConversion getDamageConversion() {
        return damageConversion != null ? damageConversion : sourceGameplayDamage == null ? null : sourceGameplayDamage.damageConversion;
    }
    @SerializedName("source_bow") private com.atlanticpho.destiny2mod.combat.SourceBowProfile sourceBow;
    public com.atlanticpho.destiny2mod.combat.SourceBowProfile getSourceBow() {
        return sourceBow;
    }
    @SerializedName("source_rocket_tracking") private com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile sourceRocketTracking;
    public com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile getSourceRocketTracking() {
        return sourceRocketTracking;
    }
    @SerializedName("source_charge_grenade") private com.atlanticpho.destiny2mod.combat.SourceChargeGrenade sourceChargeGrenade;
    public com.atlanticpho.destiny2mod.combat.SourceChargeGrenade getSourceChargeGrenade() {
        return sourceChargeGrenade;
    }
    @SerializedName("source_sword") private com.atlanticpho.destiny2mod.combat.SourceSwordProfile sourceSword;
    public com.atlanticpho.destiny2mod.combat.SourceSwordProfile getSourceSword() {
        if (sourceSword != null && sourceSword.enabled()) return sourceSword;
        return null;
    }
    @SerializedName("source_rocket_volley") private com.atlanticpho.destiny2mod.combat.SourceRocketVolley sourceRocketVolley;
    public com.atlanticpho.destiny2mod.combat.SourceRocketVolley getSourceRocketVolley() {
        return sourceRocketVolley;
    }
    @SerializedName("timed_volley") private com.atlanticpho.destiny2mod.combat.WeaponVolleyProfile timedVolley;
    public com.atlanticpho.destiny2mod.combat.WeaponVolleyProfile getTimedVolley() {
        return timedVolley;
    }
    @SerializedName("charge_trigger") private com.atlanticpho.destiny2mod.combat.WeaponChargeProfile chargeTrigger;
    public com.atlanticpho.destiny2mod.combat.WeaponChargeProfile getChargeTrigger() {
        return chargeTrigger;
    }
    @SerializedName("segmented_reload") private com.atlanticpho.destiny2mod.combat.SegmentedReload segmentedReload;
    public com.atlanticpho.destiny2mod.combat.SegmentedReload getSegmentedReload() {
        return segmentedReload;
    }
    @SerializedName("target_damage") private com.atlanticpho.destiny2mod.combat.TargetDamageProfile targetDamage;
    public com.atlanticpho.destiny2mod.combat.TargetDamageProfile getTargetDamage(){return targetDamage;}
    @SerializedName("projectile_muzzle") private com.atlanticpho.destiny2mod.combat.WeaponMuzzleProfile projectileMuzzle;
    public com.atlanticpho.destiny2mod.combat.WeaponMuzzleProfile getProjectileMuzzle(){return projectileMuzzle;}
    @SerializedName("grenade") private com.atlanticpho.destiny2mod.combat.GrenadeProfile grenade;
    @SerializedName("native_camera_relative") private boolean nativeCameraRelative;
    @SerializedName("native_fire_recovery_ticks") private int nativeFireRecoveryTicks;
    public com.atlanticpho.destiny2mod.combat.GrenadeProfile getGrenadeProfile(){return grenade;}
    public boolean isNativeCameraRelative(){return nativeCameraRelative;}
    public int getNativeFireRecoveryTicks(){return Math.clamp(nativeFireRecoveryTicks,0,100);}
    @SerializedName("source_stats") private Map<String, Integer> sourceStats = Map.of();
    @SerializedName("source_perk_stats") private com.atlanticpho.destiny2mod.perk.NativePerkStats nativePerkStats;
    public com.atlanticpho.destiny2mod.perk.NativePerkStats getNativePerkStats() { return nativePerkStats; }
    @SerializedName("source_recoil") private com.atlanticpho.destiny2mod.resource.pojo.data.gun.SourceRecoil sourceRecoil;
    public SourceRecoil getSourceRecoil() { return sourceRecoil; }
    @SerializedName("source_reload_timing") private com.atlanticpho.destiny2mod.perk.SourceReloadTiming sourceReloadTiming;
    public com.atlanticpho.destiny2mod.perk.SourceReloadTiming getSourceReloadTiming() { return sourceReloadTiming; }
    /** True only after own source property14==15 and property30==31 were
     * proven by exact f32 literals. Null means not proven, never nativefalse.
     * This suppresses an authored shot-only HUD addition; it does not claim
     * the native camera/airborne inputs or full accuracy runtime are bound. */
    @SerializedName("source_accuracy_shot_fraction_independent")
    @Nullable private Boolean sourceAccuracyShotFractionIndependent;
    public Boolean getSourceAccuracyShotFractionIndependent(){return sourceAccuracyShotFractionIndependent;}
    @SerializedName("source_accuracy") private SourceAccuracy sourceAccuracy;
    public SourceAccuracy getSourceAccuracy(){return sourceAccuracy;}
    @SerializedName("source_inventory_hash") private long sourceInventoryHash;
    @SerializedName("source_equipment_bucket") private long sourceEquipmentBucket;
    public Map<String,Integer> getSourceStats(){return sourceStats==null?Map.of():sourceStats;}
    public long getSourceInventoryHash(){return sourceInventoryHash;}
    public long getSourceEquipmentBucket(){return sourceEquipmentBucket;}
    @SerializedName("reserve_ammo") private int reserveAmmo = -1;
    @SerializedName("ammo_per_pickup") private int ammoPerPickup = -1;
    @SerializedName("ammo_profile") private String ammoProfile = "";
    public int getReserveAmmo(){return reserveAmmo;}
    public int getAmmoPerPickup(){return ammoPerPickup;}
    public String getAmmoProfile(){return ammoProfile==null?"":ammoProfile;}

    @SerializedName("element")
    private String element = "kinetic";
    public com.atlanticpho.destiny2mod.component.WeaponElement getElement() {
        return com.atlanticpho.destiny2mod.component.WeaponElement.byName(element);
    }
    @SerializedName("ammo")
    private ResourceLocation ammoId = null;
    @SerializedName("ammo_amount")
    private int ammoAmount = 30;
    @SerializedName("extended_mag_ammo_amount")
    @Nullable
    private int[] extendedMagAmmoAmount = null;
    @SerializedName("bolt")
    private Bolt bolt = Bolt.OPEN_BOLT;
    @SerializedName("rpm")
    private int roundsPerMinute = 300;
    @SerializedName("bullet")
    private BulletData bulletData = new BulletData();
    @SerializedName("draw_time")
    private float drawTime = 0.4f;
    @SerializedName("put_away_time")
    private float putAwayTime = 0.4f;
    @SerializedName("sprint_time")
    private float sprintTime = 0.2f;
    @SerializedName("aim_time")
    private float aimTime = 0.2f;
    @SerializedName("bolt_action_time")
    private float boltActionTime = 0.0f;
    @SerializedName("bolt_feed_time")
    private float boltFeedTime = -1.0f;
    @SerializedName("heat")
    private HeatData heatData = new HeatData();
    @SerializedName("reload")
    private GunReloadData reloadData = new GunReloadData();
    /** 连射加速（如转管机枪）：按住扳机 time 秒后射速从 base_rpm 线性升至 roundsPerMinute。null=无此机制。 */
    @SerializedName("spin_up")
    @Nullable
    private SpinUpData spinUp = null;
    @SerializedName("source_spin_up_native")
    @Nullable
    private com.atlanticpho.destiny2mod.combat.SourceSpinUpMath.Profile sourceSpinUpNative;
    public com.atlanticpho.destiny2mod.combat.SourceSpinUpMath.Profile getSourceSpinUpNative(){return sourceSpinUpNative;}
    @SerializedName("fire_mode")
    private List<FireMode> fireModeSet = Collections.singletonList(FireMode.UNKNOWN);
    @SerializedName("fire_mode_adjust")
    private EnumMap<FireMode, GunFireModeAdjustData> fireModeAdjust = Maps.newEnumMap(FireMode.class);
    @SerializedName("burst_data")
    private BurstData burstData = new BurstData();
    @SerializedName("crawl_recoil_multiplier")
    private float crawlRecoilMultiplier = 0.5f;
    @SerializedName("recoil")
    private GunRecoil recoil = new GunRecoil();
    @SerializedName("hurt_bob_tweak_multiplier")
    private float hurtBobTweakMultiplier = 0.05f;
    @SerializedName("inaccuracy")
    private Map<InaccuracyType, Float> inaccuracy = null;
    @SerializedName("movement_speed")
    private MoveSpeed moveSpeed = new MoveSpeed();
    @SerializedName("melee")
    private GunMeleeData gunMeleeData = new GunMeleeData();
    @SerializedName("allow_attachment_types")
    private List<AttachmentType> allowAttachments = Lists.newArrayList();
    @SerializedName("exclusive_attachments")
    private Map<ResourceLocation, AttachmentData> exclusiveAttachments = Maps.newHashMap();
    @SerializedName("weight")
    private float weight = 0.0f;
    @SerializedName("builtin_attachments")
    private Map<AttachmentType, ResourceLocation> builtInAttachments = Maps.newHashMap();
    @SerializedName("script")
    private ResourceLocation script = null;
    @SerializedName("script_param")
    private Map<String, Object> scriptParam = null;

    public ResourceLocation getAmmoId() {
        return this.ammoId;
    }

    public int getAmmoAmount() {
        return this.ammoAmount;
    }

    @Nullable
    public int[] getExtendedMagAmmoAmount() {
        return this.extendedMagAmmoAmount;
    }

    public Bolt getBolt() {
        return this.bolt;
    }

    public int getRoundsPerMinute() {
        return this.roundsPerMinute;
    }

    public int getRoundsPerMinute(FireMode fireMode) {
        int rpm = this.roundsPerMinute;
        GunFireModeAdjustData fireModeAdjustData = this.getFireModeAdjustData(fireMode);
        if (fireModeAdjustData != null) {
            rpm += fireModeAdjustData.getRoundsPerMinute();
        }
        if (rpm <= 0) {
            return 300;
        }
        return rpm;
    }

    public BulletData getBulletData() {
        return this.bulletData;
    }

    public float getDrawTime() {
        return this.drawTime;
    }

    public float getPutAwayTime() {
        return this.putAwayTime;
    }

    public float getAimTime() {
        return this.aimTime;
    }

    public float getSprintTime() {
        return this.sprintTime;
    }

    public float getBoltActionTime() {
        return this.boltActionTime;
    }

    public float getBoltFeedTime() {
        return this.boltFeedTime;
    }

    public HeatData getHeatData() {
        return this.heatData;
    }

    public GunReloadData getReloadData() {
        return this.reloadData;
    }

    @Nullable
    public SpinUpData getSpinUp() {
        return this.spinUp;
    }

    /** 连射加速参数（spin_up 块）。 */
    public static class SpinUpData {
        @SerializedName("time")
        private float time = 3.0f;
        @SerializedName("base_rpm")
        private int baseRpm = 300;

        /** 达到满速（roundsPerMinute）所需连射时长（秒）。 */
        public float getTime() {
            return this.time;
        }

        /** 起步射速。 */
        public int getBaseRpm() {
            return this.baseRpm;
        }
    }

    public List<FireMode> getFireModeSet() {
        return this.fireModeSet;
    }

    public BurstData getBurstData() {
        return this.burstData;
    }

    public float getWeight() {
        return this.weight;
    }

    @Nullable
    public GunFireModeAdjustData getFireModeAdjustData(FireMode fireMode) {
        if (this.fireModeAdjust != null && this.fireModeAdjust.containsKey(fireMode)) {
            return this.fireModeAdjust.get(fireMode);
        }
        return null;
    }

    public float getCrawlRecoilMultiplier() {
        return this.crawlRecoilMultiplier;
    }

    public GunRecoil getRecoil() {
        return this.recoil;
    }

    public float getHurtBobTweakMultiplier() {
        return this.hurtBobTweakMultiplier;
    }

    public Map<InaccuracyType, Float> getInaccuracy() {
        return this.inaccuracy;
    }

    public void setInaccuracy(Map<InaccuracyType, Float> inaccuracy) {
        this.inaccuracy = inaccuracy;
    }

    public float getInaccuracy(InaccuracyType type) {
        return Math.max(this.inaccuracy.get(type), 0.0f);
    }

    public float getInaccuracy(InaccuracyType type, float addend) {
        return Math.max(this.inaccuracy.get(type) + addend, 0.0f);
    }

    public MoveSpeed getMoveSpeed() {
        return this.moveSpeed;
    }

    public GunMeleeData getMeleeData() {
        return this.gunMeleeData;
    }

    @Nullable
    public List<AttachmentType> getAllowAttachments() {
        return this.allowAttachments;
    }

    public Map<AttachmentType, ResourceLocation> getBuiltInAttachments() {
        return this.builtInAttachments;
    }

    public Map<ResourceLocation, AttachmentData> getExclusiveAttachments() {
        return this.exclusiveAttachments;
    }

    @Nullable
    public ResourceLocation getScript() {
        return this.script;
    }

    @Nullable
    public Map<String, Object> getScriptParam() {
        return this.scriptParam;
    }

    public long getShootInterval(LivingEntity shooter, FireMode fireMode) {
        int rpm = this.getRoundsPerMinute(fireMode);
        AttachmentCacheProperty cacheProperty = IGunOperator.fromLivingEntity(shooter).getCacheProperty();
        if (cacheProperty != null) {
            rpm = Mth.clamp(cacheProperty.getCache(RpmModifier.ID), 1, 1200);
        }
        if(sourceSpinUpNative!=null){
            float fraction=com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(shooter,shooter.getMainHandItem());
            double rate=com.atlanticpho.destiny2mod.combat.SourceSpinUpMath.ratePerSecond(sourceSpinUpNative,fraction)
                *rpm/Math.max(1,this.getRoundsPerMinute(fireMode));
            return Math.max(1L,Math.round(1000./rate/com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(shooter.getMainHandItem(),"fire_rate")
                *com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fireInterval(shooter.getMainHandItem())));
        }
        // 连射加速（spin_up，Sweet Business）：按住扳机期间射速从 base_rpm 线性升至 roundsPerMinute。
        // 服务端（LivingEntityShoot）与客户端（LocalPlayerShoot）的射击冷却链均读取此间隔；
        // GUN_SPINUP_MS 由各自射击入口（GunItem.shoot / LocalPlayerShoot.doShoot）按发射间隔推进。
        if (this.spinUp != null) {
            long spinupTime = Math.max(1L, (long) (this.spinUp.getTime() * 1000f));
            long spinupMs = Math.min(shooter.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get()), spinupTime);
            double baseRate = Math.max(1, this.spinUp.getBaseRpm());
            double rate = baseRate + (Math.max(1, rpm) - baseRate) * spinupMs / spinupTime;
            return Math.max(1L, Math.round(60000.0 / rate / com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(shooter.getMainHandItem(), "fire_rate")*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fireInterval(shooter.getMainHandItem())));
        }
        return Math.max(1L, Math.round(60000.0 / Math.max(1, rpm) / com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(shooter.getMainHandItem(), "fire_rate")*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fireInterval(shooter.getMainHandItem())));
    }

    public long getBurstShootInterval() {
        if (this.burstData == null || this.burstData.getBpm() <= 0) {
            return 300L;
        }
        return Math.max(1L, 60000L / (long) this.burstData.getBpm());
    }
}
