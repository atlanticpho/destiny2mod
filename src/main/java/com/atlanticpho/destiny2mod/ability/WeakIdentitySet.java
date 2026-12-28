package com.atlanticpho.destiny2mod.ability;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;

/** Weak membership by object identity, even when an entity reuses another entity's ID. */
public final class WeakIdentitySet<T> {
    private static final class Key<T> extends WeakReference<T> {
        private final int hash;
        Key(T value,ReferenceQueue<T> queue){super(value,queue);hash=System.identityHashCode(value);}
        @Override public int hashCode(){return hash;}
        @Override public boolean equals(Object other){
            if(this==other)return true;
            var value=get();return value!=null&&other instanceof Key<?> key&&value==key.get();
        }
    }
    private final ReferenceQueue<T> queue=new ReferenceQueue<>();
    private final Set<Key<T>> values=new HashSet<>();
    private void drain(){for(var key=queue.poll();key!=null;key=queue.poll())values.remove(key);}
    public void add(T value){drain();values.add(new Key<>(java.util.Objects.requireNonNull(value),queue));}
    public boolean contains(T value){drain();return value!=null&&values.contains(new Key<>(value,null));}
    public void clear(){values.clear();drain();}
}
