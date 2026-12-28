package com.atlanticpho.destiny2mod.ability;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;

/** Thread-confined weak keys compared by object identity, rather than a mutable entity ID. */
public final class WeakIdentityMap<K,V> {
    private static final class Key<K> extends WeakReference<K> {
        private final int hash;
        Key(K value,ReferenceQueue<K> queue){super(value,queue);hash=System.identityHashCode(value);}
        @Override public int hashCode(){return hash;}
        @Override public boolean equals(Object other){
            if(this==other)return true;
            var value=get();return value!=null&&other instanceof Key<?> key&&value==key.get();
        }
    }
    private final ReferenceQueue<K> queue=new ReferenceQueue<>();
    private final HashMap<Key<K>,V> values=new HashMap<>();
    private void drain(){for(var key=queue.poll();key!=null;key=queue.poll())values.remove(key);}
    public V get(K key){return key==null?null:values.get(new Key<>(key,null));}
    public V getOrDefault(K key,V fallback){var value=get(key);return value==null?fallback:value;}
    public V put(K key,V value){
        drain();return values.put(new Key<>(Objects.requireNonNull(key),queue),Objects.requireNonNull(value));
    }
    public V remove(K key){drain();return key==null?null:values.remove(new Key<>(key,null));}
    public V computeIfAbsent(K key,Function<? super K,? extends V> factory){
        Objects.requireNonNull(key);var value=get(key);
        if(value==null){value=factory.apply(key);if(value!=null)put(key,value);}
        return value;
    }
    public void forEach(BiConsumer<? super K,? super V> consumer){
        drain();values.forEach((key,value)->{var actor=key.get();if(actor!=null)consumer.accept(actor,value);});
    }
    public void removeIf(BiPredicate<? super K,? super V> predicate){
        drain();values.entrySet().removeIf(entry->{var actor=entry.getKey().get();return actor==null||predicate.test(actor,entry.getValue());});
    }
    public void clear(){values.clear();drain();}
}
