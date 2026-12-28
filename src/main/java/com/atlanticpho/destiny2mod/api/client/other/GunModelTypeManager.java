package com.atlanticpho.destiny2mod.api.client.other;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/** 与 TACZ com.tacz.guns.api.client.other.GunModelTypeManager 逐字一致。 */
public class GunModelTypeManager {
    private static final Map<String, BiFunction<BedrockModelPOJO, BedrockVersion, ? extends BedrockGunModel>> GUN_MODEL_TYPE_MAP = new HashMap<>();

    public static synchronized void registerModelType(String typeName, BiFunction<BedrockModelPOJO, BedrockVersion, ? extends BedrockGunModel> constructor) {
        GUN_MODEL_TYPE_MAP.put(java.util.Objects.requireNonNull(typeName), java.util.Objects.requireNonNull(constructor));
    }

    public static synchronized BiFunction<BedrockModelPOJO, BedrockVersion, ? extends BedrockGunModel> getModelInstanceConstructor(String typeName) {
        return GUN_MODEL_TYPE_MAP.getOrDefault(typeName, BedrockGunModel::new);
    }
}
