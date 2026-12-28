package com.atlanticpho.destiny2mod.client.render;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** Executable component factories are bound with the source generation. A real
 * episode supplies only its host and receives independent mutable instances.
 * Components absent from the selected source program are never constructed. */
final class NativeSkillInstancePlan<H> {
    static final class Component<H,T> {
        private final Set<Integer> kinds;
        private final Function<H,T> factory;
        Component(Set<Integer> kinds,Function<H,T> factory){
            this.kinds=Set.copyOf(kinds);this.factory=factory;
        }
    }
    static final class Instances<H> {
        private final IdentityHashMap<Component<H,?>,Object> values=new IdentityHashMap<>();
        @SuppressWarnings("unchecked")
        <T> T get(Component<H,T> component){return (T)values.get(component);}
    }
    private final List<Component<H,?>> components;
    NativeSkillInstancePlan(Set<Integer> sourceKinds,List<Component<H,?>> registered){
        var selected=new java.util.ArrayList<Component<H,?>>();
        for(var component:registered)for(int kind:component.kinds)if(sourceKinds.contains(kind)){
            selected.add(component);break;
        }
        components=List.copyOf(selected);
    }
    Instances<H> bind(H actualHost){
        var result=new Instances<H>();
        for(var component:components)result.values.put(component,component.factory.apply(actualHost));
        return result;
    }
}
