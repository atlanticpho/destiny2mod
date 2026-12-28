package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

/** Axis bridge to source Z-up: (x,y,z) = (MC x,-MC z,MC y).
 * The cast origin keeps source floats local. Production families share the
 * character metric in NativeSkillMetric; the camera remains MC-owned. */
final class NativeSolarMcSpace implements NativeSolarMcActorGraphBridge.Space {
    private final Vec3 origin;
    private final double unitsPerBlock;
    NativeSolarMcSpace(Vec3 actualCastOrigin,double mcSourceUnitsPerBlock) {
        origin=Objects.requireNonNull(actualCastOrigin);
        if(!Double.isFinite(mcSourceUnitsPerBlock)||mcSourceUnitsPerBlock<=0)
            throw new IllegalArgumentException("Positive MC/source scale required");
        unitsPerBlock=mcSourceUnitsPerBlock;
    }
    void putPositionFromMc(java.nio.ByteBuffer out,double x,double y,double z){
        out.putFloat((float)((x-origin.x)*unitsPerBlock))
           .putFloat((float)(-(z-origin.z)*unitsPerBlock))
           .putFloat((float)((y-origin.y)*unitsPerBlock));
    }
    @Override public Vec3 positionFromMc(Vec3 value) { return vectorFromMc(value.subtract(origin)); }
    @Override public Vec3 vectorFromMc(Vec3 value) { return new Vec3(value.x,-value.z,value.y).scale(unitsPerBlock); }
    @Override public Vec3 directionFromMc(Vec3 value) { return new Vec3(value.x,-value.z,value.y); }
    @Override public Vec3 positionToMc(Vec3 value) { return positionToMc(value.x,value.y,value.z); }
    Vec3 positionToMc(double x,double y,double z) {
        double factor=1.0/unitsPerBlock;
        return new Vec3(x*factor+origin.x,z*factor+origin.y,-y*factor+origin.z);
    }
    @Override public Vec3 vectorToMc(Vec3 value) { return vectorToMc(value.x,value.y,value.z); }
    Vec3 vectorToMc(double x,double y,double z) {
        double k=1.0/unitsPerBlock;
        return new Vec3(x*k,z*k,-y*k);
    }
    Vec3 vectorToMc(double x,double y,double z,double scale) {
        double k=1.0/unitsPerBlock;
        return new Vec3(x*k*scale,z*k*scale,-y*k*scale);
    }
    // Transform the source origin directly, without temporary world-space vectors.
    float[] offsetFrom(NativeSolarMcSpace source) {
        Vec3 o=source.origin;
        return new float[]{(float)((o.x-origin.x)*unitsPerBlock),
                (float)(-(o.z-origin.z)*unitsPerBlock),(float)((o.y-origin.y)*unitsPerBlock)};
    }
    double unitsPerBlock(){return unitsPerBlock;}
    float scaleTo(NativeSolarMcSpace destination){return (float)(destination.unitsPerBlock/unitsPerBlock);}
}
