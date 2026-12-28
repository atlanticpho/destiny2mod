package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MoveSpeed;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.ExtraMovementModifier 一致。
 */
public class ExtraMovementModifier implements IAttachmentModifier<MoveSpeed, MoveSpeed> {
    public static final String ID = GunProperties.EXTRA_MOVEMENT.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getOptionalFields() {
        return "move_speed";
    }

    @Override
    public JsonProperty<MoveSpeed> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new ExtraSpeedJsonProperty(data.getMoveSpeed());
    }

    @Override
    public CacheValue<MoveSpeed> initCache(ItemStack gunItem, GunData gunData) {
        return new CacheValue<>(gunData.getMoveSpeed());
    }

    @Override
    public void eval(List<MoveSpeed> modifiers, CacheValue<MoveSpeed> cache) {
        cache.setValue(MoveSpeed.of(cache.getValue(), modifiers));
    }

    /** 与 TACZ ExtraMovementModifier$ExtraSpeedJsonProperty 一致。 */
    public static class ExtraSpeedJsonProperty extends JsonProperty<MoveSpeed> {
        public ExtraSpeedJsonProperty(MoveSpeed value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ ExtraMovementModifier$Data 一致。 */
    public static class Data {
        @SerializedName("move_speed")
        private MoveSpeed moveSpeed;

        public MoveSpeed getMoveSpeed() {
            return this.moveSpeed;
        }
    }
}
