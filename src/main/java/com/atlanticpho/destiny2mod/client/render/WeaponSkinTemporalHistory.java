package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** Captured palettes, never previous bytes from a VBO shared by multiple owners. */
public final class WeaponSkinTemporalHistory {
    /** Previous buffers are borrowed by the current draw through the end of this frame. */
    public record Sample(float[] previousPalette, Matrix4fc previousClip, boolean valid, boolean conflicted, boolean repeated) {}
    private static final Sample INVALID = new Sample(null, null, false, false, false);
    private final Map<Key, Entry> states = new HashMap<>();
    private Object world;
    private long frame = Long.MIN_VALUE;

    public Sample capture(long now, Object level, Object owner, Object mesh, int slot, String weapon,
                          boolean firstPerson, float[] palette, Matrix4fc posedClip) {
        if (world != level || now < frame) clear();
        world = level;
        if (now != frame) { states.values().removeIf(s -> s.frame < now - 2); frame = now; }
        var key = new Key(owner, mesh, slot, weapon, firstPerson);
        if (now <= 0 || level == null || owner == null || mesh == null || slot < 0 || weapon == null
            || weapon.isEmpty() || palette == null || palette.length == 0 || palette.length % 32 != 0
            || posedClip == null || !posedClip.isFinite()) { states.remove(key); return INVALID; }
        for (float value : palette) if (!Float.isFinite(value)) { states.remove(key); return INVALID; }
        var entry=states.get(key);
        if(entry==null){
            entry=new Entry();
            states.put(key,entry);
        }
        if (entry.frame == now) {
            if (!Arrays.equals(entry.palette, palette) || !entry.clip.equals(posedClip)) entry.conflicted = true;
            return entry.conflicted ? new Sample(null,null,false,true,true)
                : new Sample(entry.sample.previousPalette,entry.sample.previousClip,entry.sample.valid,false,true);
        }
        boolean valid = !entry.conflicted && entry.frame == now - 1 && entry.palette != null
            && entry.palette.length == palette.length;
        var oldPalette=entry.palette;
        var oldClip=entry.clip;
        entry.sample=valid?new Sample(oldPalette,oldClip,true,false,false):INVALID;
        entry.palette=entry.spare!=null&&entry.spare.length==palette.length?entry.spare:new float[palette.length];
        System.arraycopy(palette,0,entry.palette,0,palette.length);
        entry.clip=(entry.spareClip==null?new Matrix4f():entry.spareClip).set(posedClip);
        entry.spare=oldPalette;entry.spareClip=oldClip;
        entry.frame = now; entry.conflicted = false;
        return entry.sample;
    }

    /** A prepared draw that never reached the admitted actual shader cannot seed history. */
    public void invalidate(Object owner, Object mesh, int slot, String weapon, boolean firstPerson) {
        states.remove(new Key(owner, mesh, slot, weapon, firstPerson));
    }
    public int size() { return states.size(); }
    public void clear() { states.clear(); world = null; frame = Long.MIN_VALUE; }
    private static final class Entry {
        long frame = Long.MIN_VALUE;
        float[] palette,spare;
        Matrix4f clip,spareClip;
        boolean conflicted;
        Sample sample = INVALID;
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
