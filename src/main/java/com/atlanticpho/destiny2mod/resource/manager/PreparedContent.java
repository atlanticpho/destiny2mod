package com.atlanticpho.destiny2mod.resource.manager;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Content index for one fixed decoder. Only published/preparing generations and
 * live consumers own the values. Failed preparations cannot publish a binding or
 * pin abandoned data. Keys must cover every input that affects the result.
 */
public final class PreparedContent<T> {
    @FunctionalInterface public interface Decoder<T, X extends Exception> { T decode() throws X; }

    private static final class Entry<T> extends WeakReference<T> {
        final String key;
        final boolean preparing;
        Entry(String key, T value, ReferenceQueue<T> queue) {
            super(value, queue);
            this.key = key;
            preparing = value == null;
        }
    }

    private final ReferenceQueue<T> retired = new ReferenceQueue<>();
    private final Map<String, Entry<T>> entries = new HashMap<>();
    private long hits, builds;

    /** Look up a prepared definition using its immutable binding. */
    public synchronized T find(String key) {
        for (var old = retired.poll(); old != null; old = retired.poll()) {
            entries.remove(((Entry<?>) old).key, old);
        }
        var entry = entries.get(key);
        T value = entry == null ? null : entry.get();
        if (value != null) hits++;
        return value;
    }

    // The entry itself serializes same-key decodes. Never run a decoder under the index lock.
    public <X extends Exception> T resolve(String key, Decoder<T, X> decoder) throws X {
        for (;;) {
            Entry<T> slot;
            synchronized (this) {
                T value = find(key);
                if (value != null) return value;
                slot = entries.get(key);
                if (slot == null || !slot.preparing) {
                    slot = new Entry<>(key, null, retired);
                    entries.put(key, slot);
                }
            }
            synchronized (slot) {
                synchronized (this) {
                    if (entries.get(key) != slot) continue;
                }
                T value = null;
                try {
                    value = Objects.requireNonNull(decoder.decode());
                    return value;
                } finally {
                    synchronized (this) {
                        if (value == null) entries.remove(key, slot);
                        else { entries.put(key, new Entry<>(key, value, retired)); builds++; }
                    }
                }
            }
        }
    }

    public synchronized long hits() { return hits; }
    public synchronized long builds() { return builds; }

}
