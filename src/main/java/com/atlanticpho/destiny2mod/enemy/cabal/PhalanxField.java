package com.atlanticpho.destiny2mod.enemy.cabal;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** One immutable indexed surface for the server's ray and the client's energy layer. */
public final class PhalanxField {
    public static com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.FieldHit intercept(
            net.minecraft.world.entity.projectile.Projectile bullet,Vec3 from,Vec3 step,java.util.function.Predicate<net.minecraft.world.entity.Entity> hittable){
        var end=from.add(step);
        var bounds=bullet.getBoundingBox().expandTowards(step).inflate(3.6);
        double best=2;
        CabalEntity owner=null;
        for(var mob:bullet.level().getEntitiesOfClass(CabalEntity.class,bounds)){
            var field=mob.field();
            if(field==null||!bounds.contains(mob.position())||!hittable.test(mob))continue;
            double t=field.clip(mob,from,end);
            if(t>=0&&t<best){best=t;owner=mob;}
        }
        if(owner==null)return null;
        var point=from.lerp(end,best);
        if(!com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules.clearRay(bullet.level(),bullet,from,point))return null;
        var first=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(bullet.level(),bullet,from,point,bounds,hittable);
        return first!=null&&first.getEntity()!=owner?null:new com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.FieldHit(owner,point);
    }
    private final float[] xyzuv;
    private final int[] triangles;
    PhalanxField(float[] data,int[] indices){
        xyzuv=data;
        triangles=indices;
    }
    PhalanxField follow(float xx,float xy,float xz,float tx,
                        float yx,float yy,float yz,float ty,
                        float zx,float zy,float zz,float tz){
        float[] data=new float[xyzuv.length];
        for(int i=0;i<data.length;i+=5){
            float x=xyzuv[i],y=xyzuv[i+1],z=xyzuv[i+2];
            data[i]=xx*x+xy*y+xz*z+tx;
            data[i+1]=yx*x+yy*y+yz*z+ty;
            data[i+2]=zx*x+zy*y+zz*z+tz;
            data[i+3]=xyzuv[i+3];
            data[i+4]=xyzuv[i+4];
        }
        return new PhalanxField(data,triangles);
    }
    public int count(){return triangles.length;}
    public int index(int i){return triangles[i];}
    public float value(int i){return xyzuv[i];}

    // Segment parameter. The deployed field curves back at its ends.
    public double clip(CabalEntity bearer,Vec3 a,Vec3 b){
        float angle=bearer.yBodyRot*Mth.DEG_TO_RAD;
        double sn=Mth.sin(angle),cs=Mth.cos(angle);
        double ax=a.x-bearer.getX(),az=a.z-bearer.getZ();
        double x=ax*cs+az*sn,y=a.y-bearer.getY(),z=az*cs-ax*sn;
        double dx=(b.x-a.x)*cs+(b.z-a.z)*sn,dy=b.y-a.y,dz=(b.z-a.z)*cs-(b.x-a.x)*sn;
        if(dz>=0||z<-.2||z+dz>1.6||Math.min(y,y+dy)>2.9||Math.max(y,y+dy)<-.02)return -1;
        double best=Double.POSITIVE_INFINITY;
        float[] v=xyzuv;
        for(int n=0;n<triangles.length;n+=3){
            int i=5*triangles[n],j=5*triangles[n+1],k=5*triangles[n+2];
            double ux=v[j]-v[i],uy=v[j+1]-v[i+1],uz=v[j+2]-v[i+2];
            double vx=v[k]-v[i],vy=v[k+1]-v[i+1],vz=v[k+2]-v[i+2];
            double px=dy*vz-dz*vy,py=dz*vx-dx*vz,pz=dx*vy-dy*vx;
            double det=ux*px+uy*py+uz*pz;
            if(Math.abs(det)<1e-9)continue;
            double tx=x-v[i],ty=y-v[i+1],tz=z-v[i+2];
            double u=(tx*px+ty*py+tz*pz)/det;
            if(u<0||u>1)continue;
            double qx=ty*uz-tz*uy,qy=tz*ux-tx*uz,qz=tx*uy-ty*ux;
            double w=(dx*qx+dy*qy+dz*qz)/det;
            if(w<0||u+w>1)continue;
            double t=(vx*qx+vy*qy+vz*qz)/det;
            if(t>=0&&t<=1.000001&&t<best)best=t;
        }
        return best<=1.000001?Math.min(1,best):-1;
    }
}