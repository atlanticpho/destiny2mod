package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;
import java.util.function.Function;

/** Per-profile lazy sampler resolution. Access stays on the owning render thread.
 * A resource reload discards the profile, hence these bindings as well. Values
 * are texture resource names, never GL IDs that may be replaced by a reload.
 */
final class NativeEffectSamplerBindings<S,T> {
    private final S[] sources;
    private final Object[] resolved;
    private final Function<S,T> resolver;
    private int resolutions;

    NativeEffectSamplerBindings(S[] sources,Function<S,T> resolver) {
        this.sources=sources.clone();
        this.resolved=new Object[sources.length];
        this.resolver=Objects.requireNonNull(resolver);
    }

    @SuppressWarnings("unchecked")
    T get(int index) {
        T value=(T)resolved[index];
        if(value==null){
            value=Objects.requireNonNull(resolver.apply(sources[index]));
            resolved[index]=value;
            resolutions++;
        }
        return value;
    }

    int resolutions(){return resolutions;}
}
