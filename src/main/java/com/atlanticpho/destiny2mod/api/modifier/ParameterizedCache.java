package com.atlanticpho.destiny2mod.api.modifier;

import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.google.common.collect.ImmutableList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

/**
 * 与 TACZ com.tacz.guns.api.modifier.ParameterizedCache 一致。
 * 裁剪：functionEval（Lua）按项目决定直接返回数值（AttachmentPropertyManager.functionEval 未移植）。
 */
public class ParameterizedCache<T> {
    private final T defaultValue;
    private final List<String> scripts;
    private final double addend;
    private final double percent;
    private final double multiplier;

    public ParameterizedCache(List<Modifier> modifiers, T defaultValue) {
        double addend = 0.0;
        double percent = 1.0;
        double multiplier = 1.0;
        ImmutableList.Builder<String> builder = new ImmutableList.Builder<>();
        for (Modifier modifier : modifiers) {
            addend += modifier.getAddend();
            percent += modifier.getPercent();
            multiplier *= Math.max(modifier.getMultiplier(), 0.0);
            if (StringUtils.isNotEmpty(modifier.getFunction())) {
                builder.add(modifier.getFunction());
            }
        }
        this.defaultValue = defaultValue;
        this.scripts = builder.build();
        this.addend = addend;
        this.percent = Math.max(percent, 0.0);
        this.multiplier = Math.max(multiplier, 0.0);
    }

    public T getDefaultValue() {
        return this.defaultValue;
    }

    public double eval(double x) {
        double value=x;
        for(String script:scripts)value=AttachmentPropertyManager.functionEval(value,addend+x,script);
        return (value+addend)*percent*multiplier;
    }

    public static <T> ParameterizedCache<T> of(T defaultValue) {
        return new ParameterizedCache<>(List.of(), defaultValue);
    }

    public static <T> ParameterizedCache<T> of(List<Modifier> modifiers, T defaultValue) {
        return new ParameterizedCache<>(modifiers, defaultValue);
    }
}
