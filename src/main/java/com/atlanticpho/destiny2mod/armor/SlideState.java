package com.atlanticpho.destiny2mod.armor;

/** Transient attachment: never persisted or copied on death. */
public final class SlideState {
    public boolean active,observed;
    public long start=-1000,lastStart=-1000,lastSprint=-1000;
    public double dx,dz,lastX,lastZ,observedSpeed;
}
