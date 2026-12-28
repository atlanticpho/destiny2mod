package com.atlanticpho.destiny2mod.client.render;

import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4fc;

/** Adjacent-frame history for an actual owner/weapon/mesh draw, never a shared model pose. */
public final class WeaponMeshTemporalHistory {
    private final Map<Key, Entry> states = new HashMap<>();
    private Object world;
    private long frame = Long.MIN_VALUE;
    private long conflictedFrame = Long.MIN_VALUE;

    public WeaponHandTemporalState capture(long now, Object level, Object owner, Object mesh,
                                          int slot, String weapon, boolean firstPerson, Matrix4fc clip) {
        if (level != world || now < frame) clear();
        world = level;
        if (now != frame) {
            states.values().removeIf(s -> s.frame < now - 2);
            frame = now;
        }
        var key = new Key(owner, mesh, slot, weapon, firstPerson);
        var entry=states.get(key);
        if(entry==null){
            entry=new Entry();
            states.put(key,entry);
        }
        if (entry.frame == now) {
            if (entry.pose == null || clip == null || !entry.pose.equals(clip)) {
                entry.state.clear(); entry.conflicted = true; conflictedFrame = now;
            }
            return entry.state;
        }
        // A conflicting visible pose cannot become the next frame's previous pose.
        if (entry.conflicted) { entry.state.clear(); entry.conflicted = false; }
        entry.frame = now;
        if(clip==null)entry.pose=null;
        else if(entry.pose==null)entry.pose=new org.joml.Matrix4f(clip);
        else entry.pose.set(clip);
        entry.state.capture(now, level, owner, mesh, mesh, slot, weapon, clip);
        return entry.state;
    }

    public int size() { return states.size(); }
    public boolean conflicted(long now) { return conflictedFrame == now; }
    public void clear() { states.clear(); world = null; frame = conflictedFrame = Long.MIN_VALUE; }

    private static final class Entry {
        final WeaponHandTemporalState state = new WeaponHandTemporalState();
        long frame = Long.MIN_VALUE;
        org.joml.Matrix4f pose;
        boolean conflicted;
    }

    private record Key(Object owner, Object mesh, int slot, String weapon, boolean firstPerson) {
        @Override public boolean equals(Object other) {
            return other instanceof Key k && owner == k.owner && mesh == k.mesh && slot == k.slot
                && firstPerson == k.firstPerson && java.util.Objects.equals(weapon, k.weapon);
        }
        @Override public int hashCode() {
            int h=31+System.identityHashCode(owner);
            h=31*h+System.identityHashCode(mesh);
            h=31*h+slot;
            h=31*h+java.util.Objects.hashCode(weapon);
            return 31*h+Boolean.hashCode(firstPerson);
        }
    }
}
