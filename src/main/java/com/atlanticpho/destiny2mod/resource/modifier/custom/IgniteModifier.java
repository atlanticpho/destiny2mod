package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Ignite;
import com.google.common.collect.Lists;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.IgniteModifier 一致。
 */
public class IgniteModifier implements IAttachmentModifier<Ignite, Ignite> {
    public static final String ID = GunProperties.IGNITE.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Ignite> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new IgniteJsonProperty(data.getIgnite());
    }

    @Override
    public CacheValue<Ignite> initCache(ItemStack gunItem, GunData gunData) {
        Ignite ignite = gunData.getBulletData().getIgnite();
        return new CacheValue<>(ignite);
    }

    @Override
    public void eval(List<Ignite> modifiedValues, CacheValue<Ignite> cache) {
        Ignite ignite = cache.getValue();
        boolean isIgniteEntity=ignite!=null&&ignite.isIgniteEntity();
        boolean isIgniteBlock=ignite!=null&&ignite.isIgniteBlock();
        for(var value:modifiedValues){
            isIgniteEntity|=value.isIgniteEntity();
            isIgniteBlock|=value.isIgniteBlock();
        }
        cache.setValue(new Ignite(isIgniteEntity, isIgniteBlock));
    }

    /** 与 TACZ IgniteModifier$IgniteJsonProperty 一致。 */
    public static class IgniteJsonProperty extends JsonProperty<Ignite> {
        public IgniteJsonProperty(Ignite value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ IgniteModifier$Data 一致。 */
    public static class Data {
        @SerializedName("ignite")
        private Ignite ignite;

        public Ignite getIgnite() {
            return this.ignite;
        }
    }
}
