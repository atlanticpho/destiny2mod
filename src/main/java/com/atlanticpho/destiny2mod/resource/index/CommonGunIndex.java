package com.atlanticpho.destiny2mod.resource.index;

import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import com.atlanticpho.destiny2mod.resource.pojo.GunIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.BulletData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.common.base.Preconditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 与 TACZ com.tacz.guns.resource.index.CommonGunIndex 一致。
 * 裁剪：Lua 脚本（checkScript）、log4j Marker 日志。
 */
public class CommonGunIndex {
    private GunData gunData;
    private String type;
    private GunIndexPOJO pojo;
    private int sort;

    private CommonGunIndex() {
    }

    public static CommonGunIndex getInstance(GunIndexPOJO gunIndexPOJO) throws IllegalArgumentException {
        return getInstance(gunIndexPOJO, CommonAssetsManager.get());
    }

    public static CommonGunIndex getInstance(GunIndexPOJO gunIndexPOJO, ICommonResourceProvider provider) throws IllegalArgumentException {
        CommonGunIndex index = new CommonGunIndex();
        index.pojo = gunIndexPOJO;
        CommonGunIndex.checkIndex(gunIndexPOJO, index);
        CommonGunIndex.checkData(gunIndexPOJO, index, provider);
        return index;
    }

    private static void checkIndex(GunIndexPOJO gunIndexPOJO, CommonGunIndex index) {
        Preconditions.checkArgument(gunIndexPOJO != null, "index object file is empty");
        Preconditions.checkArgument(gunIndexPOJO.getType()!=null&&!gunIndexPOJO.getType().isBlank(), "index object missing type field");
        index.type = gunIndexPOJO.getType();
        index.sort = Mth.clamp(gunIndexPOJO.getSort(), 0, 65536);
    }

    private static void checkData(GunIndexPOJO gunIndexPOJO, CommonGunIndex index, ICommonResourceProvider provider) {
        ResourceLocation pojoData = gunIndexPOJO.getData();
        Preconditions.checkArgument(pojoData != null, "index object missing pojoData field");
        GunData data = provider.getGunData(pojoData);
        Preconditions.checkArgument(data != null, "there is no corresponding data file");
        if(data.getGrenadeProfile()!=null)Preconditions.checkArgument(data.getGrenadeProfile().valid(),"Invalid grenade profile");
        if(data.getProjectileMuzzle()!=null)data.getProjectileMuzzle().prepare();
        Preconditions.checkArgument(data.getAmmoId() != null, "ammo id is empty");
        boolean sword = "sword".equals(index.type);
        if (sword) {
            Preconditions.checkArgument(data.getSourceSword()!=null,"sword requires an enabled original action profile");
            Preconditions.checkArgument(data.getChargeTrigger()==null && data.getTimedVolley()==null
                && data.getSourceRocketVolley()==null && data.getGrenadeProfile()==null,
                "sword melee cannot inherit gun projectile triggers");
        } else Preconditions.checkArgument(data.getSourceSword()==null,"sword profile requires sword item type");
        if ("destiny2_gunpack".equals(pojoData.getNamespace()) && !"trace_rifle".equals(index.type) && !sword) {
            float speed = data.getBulletData().getSpeed();
            Preconditions.checkArgument(Float.isFinite(speed) && speed > 0,
                "non-trace weapons require a positive projectile speed; hitscan fallback is not allowed");
        }
        if(data.getHeatWeapon()!=null){
            Preconditions.checkArgument(!sword&&data.getAmmoAmount()==0&&data.getSegmentedReload()==null,
                "heat weapons use direct reserves and must not declare a magazine or insertion reload");
        }else Preconditions.checkArgument(data.getAmmoAmount() >= 1, "ammo count must >= 1");
        int[] extendedMagAmmoAmount = data.getExtendedMagAmmoAmount();
        Preconditions.checkArgument(extendedMagAmmoAmount == null || extendedMagAmmoAmount.length >= 3, "extended_mag_ammo_amount size must is 3");
        Preconditions.checkArgument(data.getRoundsPerMinute() >= 1, "rpm count must >= 1");
        Preconditions.checkArgument(data.getBolt() != null, "bolt type is error");
        Preconditions.checkArgument(data.getReloadData().getType() != null, "reload type is error");
        Preconditions.checkArgument(!data.getFireModeSet().isEmpty(), "fire mode is empty");
        Preconditions.checkArgument(!data.getFireModeSet().contains(null) && !data.getFireModeSet().contains(FireMode.UNKNOWN), "fire mode is error");
        if(data.getChargeTrigger()!=null) {
            Preconditions.checkArgument(!data.getFireModeSet().contains(FireMode.BURST),
                "charged volleys require a per-charge ammo adapter; ordinary burst consumes ammo per round");
        }
        if(data.getTimedVolley()!=null) {
            Preconditions.checkArgument(!"trace_rifle".equals(index.type) && Float.isFinite(data.getBulletData().getSpeed())
                && data.getBulletData().getSpeed()>0,"timed volley requires physical projectiles");
            Preconditions.checkArgument(data.getChargeTrigger()!=null && data.getBolt()==com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.OPEN_BOLT,
                "timed volley currently requires a charged open-bolt trigger");
            Preconditions.checkArgument(data.getBulletData().getBulletAmount()==1 && data.getGrenadeProfile()==null
                && (data.getBulletData().getExplosionData()==null || !data.getBulletData().getExplosionData().isExplode()),
                "timed volley cannot combine with simultaneous pellets or explosive ammunition");
        }
        if(data.getSourceRocketVolley()!=null) {
            Preconditions.checkArgument("rocket_launcher".equals(index.type)
                && data.getTimedVolley()==null && data.getChargeTrigger()==null,
                "source rocket volley requires its own uncharged rocket trigger");
            Preconditions.checkArgument(data.getGrenadeProfile()!=null
                && data.getGrenadeProfile().projectiles==1 && data.getBulletData().getBulletAmount()==1
                && data.getBulletData().getExplosionData()!=null && data.getBulletData().getExplosionData().isExplode(),
                "source rocket volley requires one explosive entity at each source deadline");
        }
        if(data.getSourceChargeGrenade()!=null) {
            Preconditions.checkArgument("grenade_launcher".equals(index.type)
                && data.getChargeTrigger()!=null && data.getChargeTrigger().fireOnRelease
                && data.getTimedVolley()==null && data.getSourceRocketVolley()==null
                && data.getGrenadeProfile()!=null
                && data.getGrenadeProfile().projectiles==1 && !data.getGrenadeProfile().remoteRelease,
                "charge grenade requires release-trigger and one physical impact projectile");
        }
        if(data.getSourceRocketTracking()!=null) {
            Preconditions.checkArgument(data.getSourceRocketVolley()!=null
                &&data.getSourceRocketTracking().maximumTargets<=data.getSourceRocketVolley().projectileCount,
                "multitarget guidance requires a decoded physical rocket volley");
        }
        index.gunData = data;
    }

    public GunData getGunData() {
        return this.gunData;
    }

    public BulletData getBulletData() {
        return this.gunData.getBulletData();
    }

    public String getType() {
        return this.type;
    }

    public GunIndexPOJO getPojo() {
        return this.pojo;
    }

    public int getSort() {
        return this.sort;
    }
}
