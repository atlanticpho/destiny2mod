package com.atlanticpho.destiny2mod.client.render;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** Render-thread history of the actual rigid root, independent of Minecraft/Iris classes. */
public final class WeaponHandTemporalState {
    private long frame = Long.MIN_VALUE;
    private Object world, owner, model, root;
    private int slot;
    private String identity = "";
    private Matrix4f current;
    private final Matrix4f currentToPrevious = new Matrix4f();
    private boolean valid;
    private long suppressedOffhandFrame = Long.MIN_VALUE;
    private Object suppressedOffhandWorld, suppressedOffhandOwner;

    public void capture(long nextFrame, Object nextWorld, Object nextOwner, Object nextModel,
                        Object nextRoot, int nextSlot, String nextIdentity, Matrix4fc nextClip) {
        float determinant=nextClip==null?0:nextClip.determinant();
        if (nextFrame <= 0 || nextWorld == null || nextOwner == null || nextModel == null
            || nextRoot == null || nextSlot < 0 || nextIdentity == null || nextIdentity.isEmpty()
            || nextClip == null || !nextClip.isFinite() || !Float.isFinite(determinant)
            || Math.abs(determinant) < 1e-10f) { clear(); return; }
        boolean same = world == nextWorld && owner == nextOwner && model == nextModel
            && root == nextRoot && slot == nextSlot && identity.equals(nextIdentity);
        if (nextFrame == frame) {
            // The normal path captures once. A distinct second draw must not silently reuse the first pose.
            if (!same || current == null || !current.equals(nextClip)) { valid = false; current = null; currentToPrevious.identity(); }
            return;
        }
        valid = same && nextFrame == frame + 1 && current != null;
        if (valid) {
            currentToPrevious.set(nextClip).invert();
            current.mul(currentToPrevious,currentToPrevious);
            valid = currentToPrevious.isFinite();
        } else currentToPrevious.identity();
        if(current==null)current=new Matrix4f();
        current.set(nextClip);
        frame = nextFrame; world = nextWorld; owner = nextOwner; model = nextModel; root = nextRoot;
        slot = nextSlot; identity = nextIdentity;
    }

    public boolean valid(long requestedFrame) { return valid && frame == requestedFrame; }
    public boolean matches(Object nextWorld, Object nextOwner, int nextSlot, String nextIdentity) {
        return world == nextWorld && owner == nextOwner && slot == nextSlot && identity.equals(nextIdentity);
    }
    java.nio.FloatBuffer writeMatrix(java.nio.FloatBuffer target){return currentToPrevious.get(target);}
    public Matrix4fc matrix() { return new Matrix4f(currentToPrevious); }
    public long frame() { return frame; }
    /** Record only after the actual offhand render event was cancelled, never from item type. */
    public void markOffhandSuppressed(long currentFrame, Object currentWorld, Object currentOwner) {
        if (currentFrame <= 0 || currentWorld == null || currentOwner == null) return;
        suppressedOffhandFrame = currentFrame;
        suppressedOffhandWorld = currentWorld;
        suppressedOffhandOwner = currentOwner;
    }
    public boolean offhandSuppressed(long currentFrame, Object currentWorld, Object currentOwner) {
        return currentFrame > 0 && currentFrame == suppressedOffhandFrame
            && currentWorld != null && currentOwner != null
            && currentWorld == suppressedOffhandWorld && currentOwner == suppressedOffhandOwner;
    }
    public boolean offhandAllowed(long currentFrame, Object currentWorld, Object currentOwner, boolean empty) {
        return empty || offhandSuppressed(currentFrame, currentWorld, currentOwner);
    }
    public long offhandSuppressedFrame() { return suppressedOffhandFrame; }
    public void clear() {
        frame = Long.MIN_VALUE; world = owner = model = root = null; identity = "";
        current = null; currentToPrevious.identity(); valid = false;
        suppressedOffhandFrame = Long.MIN_VALUE;
        suppressedOffhandWorld = suppressedOffhandOwner = null;
    }
}
