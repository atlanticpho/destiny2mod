package com.atlanticpho.destiny2mod.client.animation;

import net.minecraft.client.CameraType;

/** One local cast owns the camera until completion; duplicate packets cannot overwrite its origin. */
public final class CastCameraState {
    private CameraType previous;
    public CameraType begin(CameraType current) {
        if(previous==null)previous=current;
        return previous.isFirstPerson()?CameraType.THIRD_PERSON_BACK:previous;
    }
    public CameraType end() {var restore=previous;previous=null;return restore;}
}
