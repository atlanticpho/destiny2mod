package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import net.minecraft.world.item.ItemStack;

/** Replaces the conversion baked by the exporter, rather than multiplying it
 * a second time. Unverified and legacy MC damage is intentionally unchanged. */
public final class RarityDamageConversion {
    @SerializedName("policy") private String policy;
    @SerializedName("installed") private Boolean installed;
    @SerializedName("api_tier") private int apiTier;
    @SerializedName("multiplier") private float multiplier;
    @SerializedName("source_base") private JsonObject sourceBase;
    @SerializedName("source_channel") private String sourceChannel;

    private transient boolean applied;
    public static final class Reader implements com.google.gson.JsonDeserializer<RarityDamageConversion>{
        @Override public RarityDamageConversion deserialize(com.google.gson.JsonElement json,java.lang.reflect.Type type,
                                                            com.google.gson.JsonDeserializationContext context){
            RarityDamageConversion conversion=context.deserialize(json,RarityDamageConversion.class);
            conversion.applied=conversion.resolve();
            return conversion;
        }
    }
    public boolean applied(){return applied;}
    private boolean resolve() {
        if (!"rarity_damage_v1".equals(policy) || !Float.isFinite(multiplier) || multiplier <= 0) return false;
        if (Boolean.TRUE.equals(installed)) return true;
        // Original sword schema predates the installed/api_tier fields. Its
        // named evaluated damage column, not a display label, admits conversion.
        if(installed!=null||!"6A807A1A".equals(sourceChannel)||sourceBase==null||!sourceBase.has("status")
                ||!"evaluated".equals(sourceBase.get("status").getAsString())||!sourceBase.has("value"))return false;
        double value=sourceBase.get("value").getAsDouble();
        return Double.isFinite(value)&&value>0;
    }

    public float ratio(Rarity fallback) {
        if (!applied()) return 1;
        Rarity rarity = switch (apiTier) {
            case 2 -> Rarity.COMMON; case 3 -> Rarity.UNCOMMON; case 4 -> Rarity.RARE;
            case 5 -> Rarity.LEGENDARY; case 6 -> Rarity.EXOTIC; default -> fallback;
        };
        return RarityDamageConfig.multiplier(rarity) / multiplier;
    }

    public static Rarity rarity(ItemStack stack) {
        return stack.getItem() instanceof GunItem gun ? gun.getFixedRarity()
            : stack.getOrDefault(ModDataComponents.RARITY.get(), Rarity.COMMON);
    }

    public static float ratio(ItemStack stack) {
        GunData data = GunDataAccess.gunData(stack).orElse(null);
        return ratio(data, rarity(stack));
    }

    public static float ratio(GunData data, Rarity rarity) {
        var conversion = data == null ? null : data.getDamageConversion();
        return conversion == null ? 1 : conversion.ratio(rarity);
    }
}
