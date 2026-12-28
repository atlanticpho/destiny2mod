package com.atlanticpho.destiny2mod.client.render;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/** Immutable frame bindings. A pass owns only its overrides; the already
 * published parent frame stays shared until the frame is retired. Values
 * retain their existing ownership (this is not a mutable-array copy API). */
final class NativeRenderBindings<V> extends AbstractMap<String,V> {
    private final Map<String,V> parent, overrides;
    private int size=-1;
    private final boolean borrowed;
    private NativeRenderBindings(Map<String,V> parent, Map<String,V> overrides,boolean borrowed) {
        this.borrowed=borrowed;
        this.parent=borrowed?parent:snapshot(parent);
        this.overrides=borrowed?overrides:snapshot(overrides);
    }
    static <V> Map<String,V> snapshot(Map<String,V> values) {
        return values instanceof NativeRenderBindings<?> view&&!view.borrowed ? values : Map.copyOf(values);
    }
    /** Arrays acquired by the frame never escape via a snapshot accessor.
     * Command builders may borrow them for read-only lookup within this frame. */
    static Map<String,float[]> copyRows(Map<String,float[]> source){
        var rows=new java.util.HashMap<String,float[]>(source.size()*2);
        source.forEach((key,value)->rows.put(key,value.clone()));
        return Map.copyOf(rows);
    }

    static <V> Map<String,V> overlay(Map<String,V> parent,Map<String,V> overrides) {
        if(overrides.isEmpty())return snapshot(parent);
        if(parent.isEmpty())return snapshot(overrides);
        return new NativeRenderBindings<>(parent,overrides,false);
    }
    /** For synchronous consumption inside bind only. Never publish a borrowed
     * view to a frame or command. snapshot() detaches even a borrowed view. */
    static <V> Map<String,V> duringBind(Map<String,V> parent,Map<String,V> overrides) {
        return new NativeRenderBindings<>(parent,overrides,true);
    }
    @Override public V get(Object key) {V value=overrides.get(key);return value!=null?value:parent.get(key);}
    @Override public boolean containsKey(Object key){return overrides.containsKey(key)||parent.containsKey(key);}
    // Most shader bindings only look up a few keys. Count distinct names
    // only when a consumer actually enumerates the map.
    @Override public boolean isEmpty(){return overrides.isEmpty()&&parent.isEmpty();}
    @Override public int size(){
        if(size>=0)return size;
        int count=parent.size();
        for(String key:overrides.keySet())if(!parent.containsKey(key))count++;
        if(!borrowed)size=count;
        return count;
    }
    @Override public Set<Entry<String,V>> entrySet(){return new Entries();}
    private final class Entries extends AbstractSet<Entry<String,V>> {
        @Override public int size(){return NativeRenderBindings.this.size();}
        @Override public Iterator<Entry<String,V>> iterator(){return new Cursor();}
    }
    private final class Cursor implements Iterator<Entry<String,V>> {
        private final Iterator<Entry<String,V>> added=overrides.entrySet().iterator(),base=parent.entrySet().iterator();
        private Entry<String,V> next;
        @Override public boolean hasNext(){
            if(next!=null)return true;
            if(added.hasNext()){next=added.next();return true;}
            while(base.hasNext()){var entry=base.next();if(!overrides.containsKey(entry.getKey())){next=entry;return true;}}
            return false;
        }
        @Override public Entry<String,V> next(){if(!hasNext())throw new NoSuchElementException();var result=next;next=null;return result;}
    }
}
