package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExplosionData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.common.collect.Lists;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.ExplosionModifier 一致。
 */
public class ExplosionModifier implements IAttachmentModifier<ExplosionModifier.ExplosionModifierValue, ExplosionData> {
    public static final String ID = GunProperties.EXPLOSION.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<ExplosionModifierValue> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new ExplosionJsonProperty(data.getExplosion());
    }

    @Override
    public CacheValue<ExplosionData> initCache(ItemStack gunItem, GunData gunData) {
        ExplosionData explosionData = gunData.getBulletData().getExplosionData();
        if (explosionData == null) {
            explosionData = new ExplosionData(false, 0.5f, 2.0f, false, 30, false);
        }
        return new CacheValue<>(explosionData);
    }

    @Override
    public void eval(List<ExplosionModifierValue> modifiedValues, CacheValue<ExplosionData> cache) {
        ExplosionData explosionData = cache.getValue();
        List<Boolean> explode = Lists.newArrayList();
        List<Modifier> radius = Lists.newArrayList();
        List<Modifier> damage = Lists.newArrayList();
        List<Boolean> knockback = Lists.newArrayList();
        List<Boolean> destroyBlock = Lists.newArrayList();
        List<Modifier> delay = Lists.newArrayList();
        modifiedValues.forEach(value -> {
            explode.add(value.explode);
            if(value.radius!=null)radius.add(value.radius);
            if(value.damage!=null)damage.add(value.damage);
            knockback.add(value.knockback);
            destroyBlock.add(value.destroyBlock);
            if(value.delay!=null)delay.add(value.delay);
        });
        boolean isExplode = explosionData.isExplode() || AttachmentPropertyManager.eval(explode, false);
        if (!isExplode) {
            return;
        }
        float newRadius = (float) AttachmentPropertyManager.eval(radius, (double) explosionData.getRadius());
        float newDamage = (float) AttachmentPropertyManager.eval(damage, (double) explosionData.getDamage());
        boolean newKnockback = AttachmentPropertyManager.eval(knockback, false);
        boolean newDestroyBlock = AttachmentPropertyManager.eval(destroyBlock, false);
        int newDelay = (int) AttachmentPropertyManager.eval(delay, (double) explosionData.getDelay());
        cache.setValue(new ExplosionData(true, newRadius, newDamage, newKnockback, newDelay, newDestroyBlock));
    }

    /** 与 TACZ ExplosionModifier$ExplosionModifierValue 一致。 */
    public static class ExplosionModifierValue {
        @SerializedName("explode")
        private boolean explode;
        @SerializedName("radius")
        private Modifier radius;
        @SerializedName("damage")
        private Modifier damage;
        @SerializedName("knockback")
        private boolean knockback;
        @SerializedName("destroy_block")
        private boolean destroyBlock;
        @SerializedName("delay")
        private Modifier delay;

        public boolean isExplode() {
            return this.explode;
        }

        public Modifier getRadius() {
            return this.radius;
        }

        public Modifier getDamage() {
            return this.damage;
        }

        public boolean isKnockback() {
            return this.knockback;
        }

        public boolean isDestroyBlock() {
            return this.destroyBlock;
        }

        public Modifier getDelay() {
            return this.delay;
        }
    }

    /** 与 TACZ ExplosionModifier$ExplosionJsonProperty 一致。 */
    public static class ExplosionJsonProperty extends JsonProperty<ExplosionModifierValue> {
        public ExplosionJsonProperty(ExplosionModifierValue value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ ExplosionModifier$Data 一致。 */
    public static class Data {
        @SerializedName("explosion")
        private ExplosionModifierValue explosion;

        public ExplosionModifierValue getExplosion() {
            return this.explosion;
        }
    }
}
