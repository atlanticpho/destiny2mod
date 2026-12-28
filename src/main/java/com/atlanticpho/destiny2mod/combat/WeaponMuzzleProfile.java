package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.phys.Vec3;

/** Optional, weapon-owned neutral anchors; live animated samples always take precedence. */
public final class WeaponMuzzleProfile {
    public double[] hip,ads;
    private transient Vec3 neutral,aimed;
    public void prepare(){neutral=point(hip);aimed=point(ads);}
    public Vec3 offset(boolean aiming){return aiming?aimed:neutral;}
    private static Vec3 point(double[] a){
        var point=a!=null&&a.length==3?new Vec3(a[0],a[1],a[2]):null;
        return ProjectileMuzzle.valid(point)?point:null;
    }
}
