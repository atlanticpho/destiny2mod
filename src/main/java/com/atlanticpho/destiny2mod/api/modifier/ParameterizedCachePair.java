package com.atlanticpho.destiny2mod.api.modifier;

import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import it.unimi.dsi.fastutil.Pair;
import java.util.List;

/**
 * 与 TACZ com.tacz.guns.api.modifier.ParameterizedCachePair 一致。
 */
public class ParameterizedCachePair<L, R> implements Pair<ParameterizedCache<L>, ParameterizedCache<R>> {
    private final ParameterizedCache<L> left;
    private final ParameterizedCache<R> right;

    public ParameterizedCachePair(ParameterizedCache<L> left, ParameterizedCache<R> right) {
        this.left = left;
        this.right = right;
    }

    public static <L, R> ParameterizedCachePair<L, R> of(L defaultValueLeft, R defaultValueRight) {
        return new ParameterizedCachePair<>(ParameterizedCache.of(defaultValueLeft), ParameterizedCache.of(defaultValueRight));
    }

    public static <L, R> ParameterizedCachePair<L, R> of(List<Modifier> modifiersLeft, List<Modifier> modifiersRight, L defaultValueLeft, R defaultValueRight) {
        return new ParameterizedCachePair<>(ParameterizedCache.of(modifiersLeft, defaultValueLeft), ParameterizedCache.of(modifiersRight, defaultValueRight));
    }

    @Override
    public ParameterizedCache<L> left() {
        return this.left;
    }

    @Override
    public ParameterizedCache<R> right() {
        return this.right;
    }
}
