package com.atlanticpho.destiny2mod.api;

import com.atlanticpho.destiny2mod.api.modifier.ParameterizedCachePair;
import com.atlanticpho.destiny2mod.resource.modifier.custom.ExplosionModifier.ExplosionModifierValue;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Ignite;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MoveSpeed;
import com.google.gson.reflect.TypeToken;
import it.unimi.dsi.fastutil.Pair;
import java.util.Map;

/**
 * 与 TACZ com.tacz.guns.api.GunProperties 一致。
 */
public class GunProperties {
    public static final GunProperty<Float> ADS_TIME = GunProperty.of("ads", Float.class);
    public static final GunProperty<Map<InaccuracyType, Float>> AIM_INACCURACY = GunProperty.of("aim_inaccuracy", new TypeToken<Map<InaccuracyType, Float>>() {
    });
    public static final GunProperty<Float> DAMAGE = GunProperty.of("damage", Float.class);
    public static final GunProperty<ExplosionModifierValue> EXPLOSION = GunProperty.of("explosion", ExplosionModifierValue.class);
    public static final GunProperty<Ignite> IGNITE = GunProperty.of("ignite", Ignite.class);
    public static final GunProperty<Map<InaccuracyType, Float>> INACCURACY = GunProperty.of("inaccuracy", new TypeToken<Map<InaccuracyType, Float>>() {
    });
    public static final GunProperty<ParameterizedCachePair<Float, Float>> RECOIL = GunProperty.of("recoil", new TypeToken<ParameterizedCachePair<Float, Float>>() {
    });
    public static final GunProperty<Float> AMMO_SPEED = GunProperty.of("ammo_speed", Float.class);
    public static final GunProperty<Float> ARMOR_IGNORE = GunProperty.of("armor_ignore", Float.class);
    public static final GunProperty<Float> EFFECTIVE_RANGE = GunProperty.of("effective_range", Float.class);
    public static final GunProperty<Float> HEADSHOT_MULTIPLIER = GunProperty.of("head_shot", Float.class);
    public static final GunProperty<Float> KNOCKBACK = GunProperty.of("knockback", Float.class);
    public static final GunProperty<Integer> PIERCE = GunProperty.of("pierce", Integer.class);
    public static final GunProperty<Integer> ROUNDS_PER_MINUTE = GunProperty.of("rpm", Integer.class);
    public static final GunProperty<Pair<Integer, Boolean>> SILENCE = GunProperty.of("silence", new TypeToken<Pair<Integer, Boolean>>() {});
    public static final GunProperty<Float> WEIGHT = GunProperty.of("weight_modifier", Float.class);
    public static final GunProperty<MoveSpeed> EXTRA_MOVEMENT = GunProperty.of("extra_movement_modifier", MoveSpeed.class);

    private GunProperties() {
    }
}
