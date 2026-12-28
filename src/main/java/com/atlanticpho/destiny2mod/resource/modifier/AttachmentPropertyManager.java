package com.atlanticpho.destiny2mod.resource.modifier;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.AdsModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.AimInaccuracyModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.AmmoSpeedModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.ArmorIgnoreModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.DamageModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.EffectiveRangeModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.ExplosionModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.ExtraMovementModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.HeadShotModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.IgniteModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.InaccuracyModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.KnockbackModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.PierceModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.RecoilModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.RpmModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.SilenceModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.WeightModifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.AttachmentPropertyManager 一致。
 * 裁剪：postChangeEvent 不触发事件总线（AttachmentPropertyEvent/KubeJS 未移植）；
 * functionEval 的 Lua 脚本评估移除（Lua 未移植），直接返回 value。
 */
public class AttachmentPropertyManager {
    private static final Map<String, IAttachmentModifier<?, ?>> MODIFIERS = Maps.newLinkedHashMap();

    /**
     * 与 TACZ functionEval 一致。TACZ 用 LUAJ 引擎执行 Modifier.function 的 Lua 表达式；
     * 项目按「Lua 转 Java 实现」决定未引入 luaj，此处保留结构并安全降级返回 value。
     */
    public static double functionEval(double addend, double value, String function) {
        return value;
    }

    public static void registerModifier() {
        MODIFIERS.put(AdsModifier.ID, new AdsModifier());
        MODIFIERS.put(AimInaccuracyModifier.ID, new AimInaccuracyModifier());
        MODIFIERS.put(AmmoSpeedModifier.ID, new AmmoSpeedModifier());
        MODIFIERS.put(ArmorIgnoreModifier.ID, new ArmorIgnoreModifier());
        MODIFIERS.put(DamageModifier.ID, new DamageModifier());
        MODIFIERS.put(EffectiveRangeModifier.ID, new EffectiveRangeModifier());
        MODIFIERS.put(ExplosionModifier.ID, new ExplosionModifier());
        MODIFIERS.put(ExtraMovementModifier.ID, new ExtraMovementModifier());
        MODIFIERS.put(HeadShotModifier.ID, new HeadShotModifier());
        MODIFIERS.put(IgniteModifier.ID, new IgniteModifier());
        MODIFIERS.put(InaccuracyModifier.ID, new InaccuracyModifier());
        MODIFIERS.put(KnockbackModifier.ID, new KnockbackModifier());
        MODIFIERS.put(PierceModifier.ID, new PierceModifier());
        MODIFIERS.put(RecoilModifier.ID, new RecoilModifier());
        MODIFIERS.put(RpmModifier.ID, new RpmModifier());
        MODIFIERS.put(SilenceModifier.ID, new SilenceModifier());
        MODIFIERS.put(WeightModifier.ID, new WeightModifier());
    }

    public static Map<String, IAttachmentModifier<?, ?>> getModifiers() {
        return MODIFIERS;
    }

    public static void postChangeEvent(LivingEntity shooter, ItemStack gunItem) {
        var operator=IGunOperator.fromLivingEntity(shooter);
        var index=gunItem.getItem() instanceof IGun gun
            ? TimelessAPI.getCommonGunIndex(gun.getGunId(gunItem)).orElse(null):null;
        if(index==null){operator.updateCacheProperty(null);return;}
        var cacheProperty=new AttachmentCacheProperty();
        cacheProperty.eval(gunItem,index.getGunData());
        operator.updateCacheProperty(cacheProperty);
    }

    public static double eval(Modifier modifier, double defaultValue) {
        return AttachmentPropertyManager.eval(Collections.singletonList(modifier), defaultValue);
    }

    public static double eval(List<Modifier> modifiers, double defaultValue) {
        double addend = defaultValue;
        double percent = 1.0;
        double multiplier = 1.0;
        for (Modifier modifier : modifiers) {
            addend += modifier.getAddend();
            percent += modifier.getPercent();
            multiplier *= Math.max(modifier.getMultiplier(), 0.0);
        }
        percent = Math.max(percent, 0.0);
        return addend * percent * multiplier;
    }

    public static boolean eval(List<Boolean> modified, boolean defaultValue) {
        if (defaultValue) {
            return modified.stream().allMatch(s -> s);
        }
        return modified.stream().anyMatch(s -> s);
    }
}
