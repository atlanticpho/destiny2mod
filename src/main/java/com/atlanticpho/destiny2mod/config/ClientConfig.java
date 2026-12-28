package com.atlanticpho.destiny2mod.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.util.EnumMap;
import java.util.Map;

/**
 * 与 TACZ com.tacz.guns.config.ClientConfig 一致。
 * 1.21.1 适配：ForgeConfigSpec → NeoForge ModConfigSpec。
 * 裁剪：KeyConfig/ZoomConfig（键位映射走 RegisterKeyMappingsEvent，缩放配置未移植）。
 */
public class ClientConfig {
    // These are local input bindings. An empty direction performs no action.
    public enum EmoteDirection { UP, RIGHT, DOWN, LEFT }
    private static final Map<GuardianClass,Map<EmoteDirection,ModConfigSpec.ConfigValue<String>>> emotes=
            new EnumMap<>(GuardianClass.class);
    public static ModConfigSpec.ConfigValue<String> emote(GuardianClass kind,EmoteDirection direction){
        return emotes.get(kind).get(direction);
    }
    public static ModConfigSpec init() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("emotes");
        for(var kind:GuardianClass.values()){
            builder.push(kind.getSerializedName());
            var directions=new EnumMap<EmoteDirection,ModConfigSpec.ConfigValue<String>>(EmoteDirection.class);
            for(var direction:EmoteDirection.values())
                directions.put(direction,builder.define(direction.name().toLowerCase(java.util.Locale.ROOT),""));
            emotes.put(kind,directions);
            builder.pop();
        }
        builder.pop();
        return builder.build();
    }
}
