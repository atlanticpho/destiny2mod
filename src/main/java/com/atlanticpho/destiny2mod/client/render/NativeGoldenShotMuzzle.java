package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A birth snapshot of the real Golden held model, never a camera offset. */
final class NativeGoldenShotMuzzle {
    record Accepted(int owner,long inventory,long parent,long shot,long start) {}
    record Event(int owner,long inventory,long start) {}
    record Capture(int owner,long family,long parent,long shot,long shotStart,int action,long frame,boolean firstPerson) {}
    record Snapshot(Accepted accepted,long frame,boolean firstPerson,Vec3 point) {}

    static boolean matches(Accepted accepted,Event event,Capture capture,long currentFrame,boolean firstPerson){
        return accepted!=null&&event!=null&&capture!=null&&accepted.parent()>0&&accepted.shot()>0
            &&(accepted.inventory()==375052468L||accepted.inventory()==375052469L)
            &&accepted.owner()==event.owner()&&accepted.inventory()==event.inventory()&&accepted.start()==event.start()
            &&capture.owner()==accepted.owner()&&capture.family()==375052468L&&capture.parent()==accepted.parent()
            &&capture.shot()==accepted.shot()&&capture.shotStart()==accepted.start()
            &&capture.action()==187&&capture.frame()==currentFrame&&capture.firstPerson()==firstPerson;
    }
    /** Exact E042 row816/name60FECDD4, already used by the actual held FX.
     * Apply its original point through this draw's bone0, which includes the
     * selected palette and the FP/TP metric bridge exactly once. */
    private static final float[] LOCAL=NativeHunterGoldenFxRouteSources.SOCKETS.named(0x60FECDD4,0).local().positionScale();
    static Vector3f sourceSU(){
        return new Vector3f(LOCAL[0],LOCAL[1],LOCAL[2]);
    }
    static Vec3 point(Matrix4f bone0,NativeSolarMcSpace space){
        var p=bone0.transformPosition(sourceSU());
        if(!p.isFinite())throw new IllegalArgumentException("Nonfinite actual Golden muzzle");
        return space.positionToMc(new Vec3(p.x,p.y,p.z));
    }
    private NativeGoldenShotMuzzle(){}
}
